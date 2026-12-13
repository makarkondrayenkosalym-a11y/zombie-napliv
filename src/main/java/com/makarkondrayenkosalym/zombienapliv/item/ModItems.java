package com.makarkondrayenkosalym.zombienapliv.item;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import com.makarkondrayenkosalym.zombienapliv.logic.SurvivorPerks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ZombieNapliv.MOD_ID);

    public static final RegistryObject<Item> STEEL_INGOT =
            ITEMS.register("steel_ingot", () -> new Item(new Item.Properties()));

    private static final Tier STEEL_TIER = new Tier() {
        @Override public int getUses() { return 600; }
        @Override public float getSpeed() { return 7.5F; }
        @Override public float getAttackDamageBonus() { return 2.5F; }
        @Override public int getLevel() { return 2; }
        @Override public int getEnchantmentValue() { return 15; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(STEEL_INGOT.get()); }
    };

    public static final RegistryObject<Item> STEEL_SWORD =
            ITEMS.register("steel_sword", () -> new SwordItem(STEEL_TIER, 3, -2.4F, new Item.Properties()));

    // A deliberately weak wooden sword with a separate wide-area sweep handler.
    public static final RegistryObject<Item> CLUB =
            ITEMS.register("club", () -> new SwordItem(Tiers.WOOD, 1, -2.4F, new Item.Properties()));

    // Uses vanilla ShieldItem blocking logic and rendering; only durability is increased.
    public static final RegistryObject<Item> RIOT_SHIELD =
            ITEMS.register("riot_shield", () -> new ShieldItem(new Item.Properties().durability(600)));

    // An axe-like melee tool: useful for cutting wood and fast enough for close combat.
    public static final RegistryObject<Item> CHAINSAW =
            ITEMS.register("chainsaw", () -> new AxeItem(
                    Tiers.IRON, 5.0F, -2.4F, new Item.Properties().durability(520)));

    public static final RegistryObject<Item> FIELD_MEDKIT =
            ITEMS.register("field_medkit", () -> new FieldMedkitItem(new Item.Properties().stacksTo(8)));

    // A hand-built vanilla-textured melee weapon with a reliable knockback hit.
    public static final RegistryObject<Item> BASEBALL_BAT =
            ITEMS.register("baseball_bat", () -> new SwordItem(
                    Tiers.IRON, 2, -3.0F, new Item.Properties().durability(420)));

    public static final RegistryObject<Item> MACHETE =
            ITEMS.register("machete", () -> new SwordItem(Tiers.IRON, 3, -1.9F, new Item.Properties()));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addCreative);
        MinecraftForge.EVENT_BUS.register(new ChainsawCombatHandler());
        MinecraftForge.EVENT_BUS.register(new BaseballBatCombatHandler());
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(STEEL_INGOT);
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(STEEL_SWORD);
            event.accept(CLUB);
            event.accept(RIOT_SHIELD);
            event.accept(CHAINSAW);
            event.accept(BASEBALL_BAT);
            event.accept(MACHETE);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FIELD_MEDKIT);
        }
    }

    private static final class FieldMedkitItem extends Item {
        private FieldMedkitItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }

            boolean needsHealing = player.getHealth() < player.getMaxHealth();
            boolean needsCleansing = player.hasEffect(MobEffects.POISON)
                    || player.hasEffect(MobEffects.WITHER)
                    || player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (!needsHealing && !needsCleansing) {
                return InteractionResultHolder.fail(stack);
            }

            if (!level.isClientSide) {
                player.heal(7.0F + SurvivorPerks.getMedkitBonus(player));
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                player.getCooldowns().addCooldown(this, SurvivorPerks.getMedkitCooldown(player));

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.75F, 1.25F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            8, 0.25D, 0.35D, 0.25D, 0.02D);
                }
            }

            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    private static final class ChainsawCombatHandler {
        @SubscribeEvent
        public void onLivingHurt(LivingHurtEvent event) {
            if (event.getEntity().level().isClientSide
                    || !(event.getSource().getEntity() instanceof ServerPlayer player)
                    || event.getSource().getDirectEntity() != player
                    || !player.getMainHandItem().is(ModItems.CHAINSAW.get())
                    || event.getEntity().getMobType() != MobType.UNDEAD
                    || !(player.level() instanceof ServerLevel level)) {
                return;
            }

            event.setAmount(event.getAmount() + 2.0F);
            level.playSound(null, event.getEntity().blockPosition(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS,
                    0.35F, 0.65F + level.random.nextFloat() * 0.12F);
            level.sendParticles(ParticleTypes.CRIT,
                    event.getEntity().getX(),
                    event.getEntity().getY() + event.getEntity().getBbHeight() * 0.5D,
                    event.getEntity().getZ(), 4, 0.18D, 0.18D, 0.18D, 0.01D);
        }
    }

    private static final class BaseballBatCombatHandler {
        @SubscribeEvent
        public void onLivingHurt(LivingHurtEvent event) {
            if (event.getEntity().level().isClientSide
                    || !(event.getSource().getEntity() instanceof ServerPlayer player)
                    || event.getSource().getDirectEntity() != player
                    || !player.getMainHandItem().is(ModItems.BASEBALL_BAT.get())
                    || event.getEntity().getMobType() != MobType.UNDEAD) {
                return;
            }

            // A heavy wooden hit creates space instead of adding excessive damage.
            event.getEntity().knockback(0.72D,
                    player.getX() - event.getEntity().getX(),
                    player.getZ() - event.getEntity().getZ());
            if (player.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT,
                        event.getEntity().getX(), event.getEntity().getY() + 0.8D,
                        event.getEntity().getZ(), 5, 0.2D, 0.25D, 0.2D, 0.02D);
                level.playSound(null, event.getEntity().blockPosition(),
                        SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.8F, 0.85F);
            }
        }
    }

    private ModItems() {
    }
}

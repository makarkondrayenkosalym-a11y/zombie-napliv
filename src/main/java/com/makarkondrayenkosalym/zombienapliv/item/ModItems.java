package com.makarkondrayenkosalym.zombienapliv.item;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import com.makarkondrayenkosalym.zombienapliv.logic.SurvivorPerks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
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

import java.util.List;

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
    // Right-click and hold to engage the saw; it deals repeated close-range hits
    // instead of relying on the ordinary sword cooldown/one-hit rhythm.
    public static final RegistryObject<Item> CHAINSAW =
            ITEMS.register("chainsaw", () -> new ChainsawItem(
                    Tiers.IRON, 1.0F, -3.2F, new Item.Properties().durability(650)));

    public static final RegistryObject<Item> FIELD_MEDKIT =
            ITEMS.register("field_medkit", () -> new FieldMedkitItem(new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> PHOENIX_MEDKIT =
            ITEMS.register("phoenix_medkit", () -> new PhoenixMedkitItem(new Item.Properties().stacksTo(1)));

    // Reusable tactical scanner: outlines hostile mobs through walls for 10 seconds.
    public static final RegistryObject<Item> SCOUT_GOGGLES =
            ITEMS.register("scout_goggles", () -> new ScoutGogglesItem(new Item.Properties().stacksTo(1)));

    // A hand-built vanilla-textured melee weapon with a reliable knockback hit.
    public static final RegistryObject<Item> BASEBALL_BAT =
            ITEMS.register("baseball_bat", () -> new SwordItem(
                    Tiers.IRON, 2, -3.0F, new Item.Properties().durability(420)));

    public static final RegistryObject<Item> MACHETE =
            ITEMS.register("machete", () -> new SwordItem(Tiers.IRON, 2, -2.1F, new Item.Properties().durability(520)));

    public static final RegistryObject<Item> SLEDGEHAMMER =
            ITEMS.register("sledgehammer", () -> new SwordItem(
                    Tiers.NETHERITE, 7, -3.4F, new Item.Properties().durability(900)));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addCreative);
        MinecraftForge.EVENT_BUS.register(new ChainsawCombatHandler());
        MinecraftForge.EVENT_BUS.register(new BaseballBatCombatHandler());
        MinecraftForge.EVENT_BUS.register(new SledgehammerCombatHandler());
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
            event.accept(SLEDGEHAMMER);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FIELD_MEDKIT);
            event.accept(PHOENIX_MEDKIT);
            event.accept(SCOUT_GOGGLES);
        }
    }

    private static final class PhoenixMedkitItem extends Item {
        private PhoenixMedkitItem(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.zombie_napliv.phoenix_medkit.tooltip.full_heal"));
            tooltip.add(Component.translatable("item.zombie_napliv.phoenix_medkit.tooltip.cleanse"));
            tooltip.add(Component.translatable("item.zombie_napliv.phoenix_medkit.tooltip.buffs"));
            tooltip.add(Component.translatable("item.zombie_napliv.phoenix_medkit.tooltip.cooldown"));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }
            boolean needsHelp = player.getHealth() < player.getMaxHealth()
                    || player.hasEffect(MobEffects.POISON)
                    || player.hasEffect(MobEffects.WITHER)
                    || player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                    || player.hasEffect(MobEffects.WEAKNESS)
                    || player.hasEffect(MobEffects.BLINDNESS)
                    || player.hasEffect(MobEffects.HUNGER)
                    || player.hasEffect(MobEffects.CONFUSION)
                    || player.hasEffect(MobEffects.DIG_SLOWDOWN)
                    || player.isOnFire();
            if (!needsHelp) {
                return InteractionResultHolder.fail(stack);
            }

            if (!level.isClientSide) {
                player.setHealth(player.getMaxHealth());
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                player.removeEffect(MobEffects.WEAKNESS);
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(MobEffects.DIG_SLOWDOWN);
                player.removeEffect(MobEffects.HUNGER);
                player.removeEffect(MobEffects.CONFUSION);
                player.extinguishFire();
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
                player.getCooldowns().addCooldown(this, 1_200);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable(
                        "item.zombie_napliv.phoenix_medkit.used"), true);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            20, 0.5D, 0.7D, 0.5D, 0.08D);
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            12, 0.55D, 0.6D, 0.55D, 0.03D);
                    serverLevel.sendParticles(ParticleTypes.FLAME,
                            player.getX(), player.getY() + 0.8D, player.getZ(),
                            16, 0.38D, 0.5D, 0.38D, 0.015D);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    private static final class ScoutGogglesItem extends Item {
        private static final double SCAN_RADIUS = 48.0D;
        private static final double SCAN_RADIUS_SQR = SCAN_RADIUS * SCAN_RADIUS;
        private static final int GLOW_DURATION_TICKS = 200; // 10 seconds
        private static final int COOLDOWN_TICKS = 600; // 30 seconds

        private ScoutGogglesItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }

            // Client predicts the use animation; the server performs the scan
            // and applies the synced vanilla Glowing effect to every target.
            if (level.isClientSide) {
                return InteractionResultHolder.sidedSuccess(stack, true);
            }

            AABB scanArea = player.getBoundingBox().inflate(SCAN_RADIUS, 24.0D, SCAN_RADIUS);
            List<LivingEntity> threats = level.getEntitiesOfClass(LivingEntity.class, scanArea,
                    entity -> entity instanceof Enemy && entity.isAlive()
                            && player.distanceToSqr(entity) <= SCAN_RADIUS_SQR);
            if (threats.isEmpty()) {
                player.displayClientMessage(Component.translatable(
                        "item.zombie_napliv.scout_goggles.scan.none"), true);
                return InteractionResultHolder.fail(stack);
            }

            int highlighted = 0;
            for (LivingEntity threat : threats) {
                threat.addEffect(new MobEffectInstance(
                        MobEffects.GLOWING, GLOW_DURATION_TICKS, 0, false, false, false));
                highlighted++;
            }

            // The scanner is reusable: it has a cooldown instead of consuming
            // itself. No durability is spent, and it never damages or slows mobs.
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, 1.0F, 0.72F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        22, 0.7D, 0.55D, 0.7D, 0.035D);
            }
            player.displayClientMessage(Component.translatable(
                    "item.zombie_napliv.scout_goggles.scan.success", highlighted), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.zombie_napliv.scout_goggles.tooltip.range"));
            tooltip.add(Component.translatable("item.zombie_napliv.scout_goggles.tooltip.cooldown"));
        }
    }

    private static final class FieldMedkitItem extends Item {
        private FieldMedkitItem(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.zombie_napliv.field_medkit.tooltip.heal"));
            tooltip.add(Component.translatable("item.zombie_napliv.field_medkit.tooltip.cleanse"));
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

    private static final class ChainsawItem extends AxeItem {
        private ChainsawItem(Tier tier, float damage, float speed, Properties properties) {
            super(tier, damage, speed, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.BLOCK;
        }

        @Override
        public int getUseDuration(ItemStack stack) {
            return 72_000;
        }
    }

    private static final class ChainsawCombatHandler {
        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END
                    || event.player.level().isClientSide
                    || !(event.player instanceof ServerPlayer player)
                    || !player.isUsingItem()
                    || !player.getUseItem().is(ModItems.CHAINSAW.get())
                    || player.tickCount % 8 != 0
                    || !(player.level() instanceof ServerLevel level)) {
                return;
            }

            Vec3 look = player.getLookAngle();
            LivingEntity target = level.getEntitiesOfClass(LivingEntity.class,
                            player.getBoundingBox().inflate(3.0D, 1.4D, 3.0D),
                            entity -> entity != player && entity.isAlive()
                                    && entity.getMobType() == MobType.UNDEAD
                                    && player.distanceToSqr(entity) <= 9.0D
                                    && player.hasLineOfSight(entity)
                                    && look.dot(entity.getEyePosition().subtract(player.getEyePosition()).normalize()) > 0.25D)
                    .stream()
                    .min(java.util.Comparator.comparingDouble(player::distanceToSqr))
                    .orElse(null);

            Vec3 bladePoint = player.getEyePosition().add(look.scale(1.7D));
            level.sendParticles(ParticleTypes.SMOKE, bladePoint.x, bladePoint.y, bladePoint.z,
                    2, 0.12D, 0.10D, 0.12D, 0.01D);
            if (target == null) {
                if (player.tickCount % 24 == 0) {
                    level.playSound(null, player.blockPosition(), SoundEvents.WOOD_HIT,
                            SoundSource.PLAYERS, 0.22F, 0.65F);
                }
                return;
            }

            if (target.hurt(level.damageSources().playerAttack(player), 4.0F)) {
                target.knockback(0.18D,
                        player.getX() - target.getX(), player.getZ() - target.getZ());
                level.sendParticles(ParticleTypes.CRIT,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                        5, 0.20D, 0.18D, 0.20D, 0.03D);
                level.playSound(null, target.blockPosition(), SoundEvents.WOOD_BREAK,
                        SoundSource.PLAYERS, 0.65F, 0.72F + level.random.nextFloat() * 0.15F);
            }
        }
    }

    private static final class SledgehammerCombatHandler {
        private static final String COOLDOWN_KEY = "ZombieNaplivSledgehammerShockwaveReady";
        private static final ThreadLocal<Boolean> APPLYING_SWEEP = ThreadLocal.withInitial(() -> false);

        @SubscribeEvent
        public void onLivingHurt(LivingHurtEvent event) {
            if (APPLYING_SWEEP.get()
                    || event.getEntity().level().isClientSide
                    || !(event.getSource().getEntity() instanceof ServerPlayer player)
                    || event.getSource().getDirectEntity() != player
                    || !player.getMainHandItem().is(ModItems.SLEDGEHAMMER.get())
                    || !(player.level() instanceof ServerLevel level)
                    || !(event.getEntity() instanceof Enemy)) {
                return;
            }

            long now = level.getGameTime();
            if (now < player.getPersistentData().getLong(COOLDOWN_KEY)) {
                return;
            }
            player.getPersistentData().putLong(COOLDOWN_KEY, now + 14L);

            LivingEntity primary = event.getEntity();
            AABB area = player.getBoundingBox().inflate(3.25D, 1.25D, 3.25D);
            var nearby = level.getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != player && entity != primary && entity.isAlive()
                            && entity instanceof Enemy
                            && player.distanceToSqr(entity) <= 10.56D
                            && player.hasLineOfSight(entity));
            float splashDamage = Math.min(8.0F, Math.max(3.0F, event.getAmount() * 0.55F));

            APPLYING_SWEEP.set(true);
            try {
                for (LivingEntity enemy : nearby) {
                    if (enemy.hurt(level.damageSources().playerAttack(player), splashDamage)) {
                        enemy.knockback(0.92D,
                                player.getX() - enemy.getX(), player.getZ() - enemy.getZ());
                    }
                }
            } finally {
                APPLYING_SWEEP.set(false);
            }

            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND,
                    SoundSource.PLAYERS, 0.9F, 0.72F + level.random.nextFloat() * 0.1F);
            level.sendParticles(ParticleTypes.EXPLOSION,
                    player.getX(), player.getY() + 0.25D, player.getZ(),
                    1, 0.1D, 0.05D, 0.1D, 0.0D);
            for (int i = 0; i < 14; i++) {
                double angle = Math.PI * 2.0D * i / 14.0D;
                double x = player.getX() + Math.cos(angle) * 2.1D;
                double z = player.getZ() + Math.sin(angle) * 2.1D;
                level.sendParticles(ParticleTypes.CLOUD, x, player.getY() + 0.15D, z,
                        2, 0.12D, 0.08D, 0.12D, 0.015D);
            }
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

package com.makarkondrayenkosalym.zombienapliv.logic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.function.Supplier;
import java.util.Comparator;

/**
 * Optional TaCZ integration for horde gunners.
 *
 * The mod is intentionally linked through reflection so Zombie Napliv remains
 * loadable when TaCZ is not installed. When present, TaCZ's own LivingEntity
 * gun operator creates and synchronizes its real kinetic bullet entities.
 */
public final class TaczMobWeaponLogic {
    public static final String GUNNER_TAG = "ZombieNaplivTaczGunner";
    private static final String GUN_ID_KEY = "ZombieNaplivTaczGunId";
    private static final String NEXT_SHOT_KEY = "ZombieNaplivTaczNextShot";
    private static final String FAILED_SHOTS_KEY = "ZombieNaplivTaczFailedShots";

    private static final String GUN_API = "com.tacz.guns.api.item.IGun";
    private static final String OPERATOR_API = "com.tacz.guns.api.entity.IGunOperator";
    private static final String FIRE_MODE_API = "com.tacz.guns.api.item.gun.FireMode";

    private record Api(
            ClassLoader loader,
            Class<?> gunApi,
            Class<?> operatorApi,
            Class<?> fireModeApi,
            Method setGunId,
            Method setFireMode,
            Method setCurrentAmmoCount,
            Method setBulletInBarrel,
            Method setDummyAmmoAmount,
            Method setHeatAmount,
            Method fromLivingEntity,
            Method draw,
            Method shoot,
            Method bolt
    ) {
    }

    private static volatile Api cachedApi;

    /** Lazily resolve TaCZ's optional API and cache method handles per class loader. */
    private static Api apiFor(ClassLoader loader) throws ReflectiveOperationException {
        Api cached = cachedApi;
        if (cached != null && cached.loader() == loader) {
            return cached;
        }
        synchronized (TaczMobWeaponLogic.class) {
            cached = cachedApi;
            if (cached != null && cached.loader() == loader) {
                return cached;
            }

            Class<?> gunApi = Class.forName(GUN_API, false, loader);
            Class<?> operatorApi = Class.forName(OPERATOR_API, false, loader);
            Class<?> fireModeApi = Class.forName(FIRE_MODE_API, false, loader);
            Api resolved = new Api(
                    loader, gunApi, operatorApi, fireModeApi,
                    gunApi.getMethod("setGunId", ItemStack.class, ResourceLocation.class),
                    gunApi.getMethod("setFireMode", ItemStack.class, fireModeApi),
                    gunApi.getMethod("setCurrentAmmoCount", ItemStack.class, int.class),
                    gunApi.getMethod("setBulletInBarrel", ItemStack.class, boolean.class),
                    gunApi.getMethod("setDummyAmmoAmount", ItemStack.class, int.class),
                    gunApi.getMethod("setHeatAmount", ItemStack.class, float.class),
                    operatorApi.getMethod("fromLivingEntity", LivingEntity.class),
                    operatorApi.getMethod("draw", Supplier.class),
                    operatorApi.getMethod("shoot", Supplier.class, Supplier.class),
                    operatorApi.getMethod("bolt")
            );
            cachedApi = resolved;
            return resolved;
        }
    }

    private TaczMobWeaponLogic() {
    }

    /** Equips a fully initialized TaCZ gun and tells the TaCZ operator to draw it. */
    public static boolean equip(Zombie zombie, String gunId, boolean automatic, int magazineSize) {
        if (!ModList.get().isLoaded("tacz")) {
            return false;
        }

        Item gunItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "modern_kinetic_gun"));
        if (gunItem == null || gunItem == Items.AIR) {
            return false;
        }

        try {
            Api api = apiFor(gunItem.getClass().getClassLoader());
            if (!api.gunApi().isInstance(gunItem) || !api.operatorApi().isInstance(zombie)) {
                return false;
            }

            ItemStack stack = new ItemStack(gunItem);
            ResourceLocation id = new ResourceLocation("tacz", gunId);
            Object fireMode = Enum.valueOf((Class<? extends Enum>) api.fireModeApi().asSubclass(Enum.class),
                    automatic ? "AUTO" : "SEMI");

            api.setGunId().invoke(gunItem, stack, id);
            api.setFireMode().invoke(gunItem, stack, fireMode);
            int clipSize = magazineSizeFor(gunId, magazineSize);
            api.setCurrentAmmoCount().invoke(gunItem, stack, clipSize);
            api.setBulletInBarrel().invoke(gunItem, stack, true);
            // Dummy ammo also supports inventory-fed TaCZ weapons used by mobs.
            api.setDummyAmmoAmount().invoke(gunItem, stack, Math.max(120, clipSize * 3));
            api.setHeatAmount().invoke(gunItem, stack, 0.0F);

            zombie.setItemSlot(EquipmentSlot.MAINHAND, stack);
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            zombie.getPersistentData().putBoolean(GUNNER_TAG, true);
            zombie.getPersistentData().putString(GUN_ID_KEY, gunId);
            zombie.getPersistentData().putLong(NEXT_SHOT_KEY, 0L);
            zombie.getPersistentData().putInt(FAILED_SHOTS_KEY, 0);

            Object operator = api.fromLivingEntity().invoke(null, zombie);
            // draw() initializes TaCZ's per-living-entity shooter state and
            // broadcasts the weapon draw to clients tracking this zombie.
            api.draw().invoke(operator, (Supplier<ItemStack>) zombie::getMainHandItem);
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            zombie.getPersistentData().putBoolean(GUNNER_TAG, false);
            return false;
        }
    }

    /**
     * Server-side fire loop. Returns true when the mob is a TaCZ gunner, even
     * when it currently has no target, so the vanilla bow path is not invoked.
     */
    public static boolean tick(Zombie zombie) {
        if (!zombie.getPersistentData().getBoolean(GUNNER_TAG)) {
            return false;
        }
        if (zombie.level().isClientSide || !(zombie.level() instanceof ServerLevel level)) {
            return true;
        }
        if (!ModList.get().isLoaded("tacz")) {
            fallbackToCrossbow(zombie);
            return false;
        }

        // Armed infected deliberately engage visible players, not only villagers.
        // This makes the late-game gunner roles readable and actually dangerous in combat.
        if (zombie.tickCount % 20 == Math.floorMod(zombie.getId(), 20)) {
            ServerPlayer visiblePlayer = level.getEntitiesOfClass(ServerPlayer.class,
                            zombie.getBoundingBox().inflate(32.0D),
                            player -> player.isAlive() && !player.isSpectator() && zombie.hasLineOfSight(player))
                    .stream()
                    .min(Comparator.comparingDouble(zombie::distanceToSqr))
                    .orElse(null);
            if (visiblePlayer != null) {
                zombie.setTarget(visiblePlayer);
            }
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) {
            return true;
        }
        if (!zombie.hasLineOfSight(target)) {
            // Keep advancing around cover until the gunner can see the target.
            zombie.getNavigation().moveTo(target, 1.0D);
            return true;
        }

        double distanceSqr = zombie.distanceToSqr(target);
        if (distanceSqr > 576.0D) {
            zombie.getNavigation().moveTo(target, 1.0D);
            return true;
        }

        // Maintain a firing lane instead of endlessly trying to melee with a gun.
        zombie.setSprinting(false);
        zombie.getNavigation().stop();
        if (distanceSqr < 25.0D) {
            Vec3 away = zombie.position().subtract(target.position());
            Vec3 horizontal = new Vec3(away.x, 0.0D, away.z);
            if (horizontal.lengthSqr() > 0.001D) {
                horizontal = horizontal.normalize().scale(0.28D);
                zombie.setDeltaMovement(zombie.getDeltaMovement().x * 0.35D + horizontal.x,
                        zombie.getDeltaMovement().y,
                        zombie.getDeltaMovement().z * 0.35D + horizontal.z);
            }
        }

        double dx = target.getX() - zombie.getX();
        double dz = target.getZ() - zombie.getZ();
        double horizontalDistance = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        double dy = target.getY(target.getBbHeight() * 0.55D)
                - (zombie.getY() + zombie.getBbHeight() * 0.70D);
        float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) (-Math.atan2(dy, horizontalDistance) * (180.0D / Math.PI));
        zombie.setYRot(yaw);
        zombie.setYHeadRot(yaw);
        zombie.setYBodyRot(yaw);
        zombie.setXRot(pitch);

        long now = level.getGameTime();
        long nextShot = zombie.getPersistentData().getLong(NEXT_SHOT_KEY);
        if (now < nextShot) {
            return true;
        }

        try {
            Api api = apiFor(zombie.getMainHandItem().getItem().getClass().getClassLoader());
            Object operator = api.fromLivingEntity().invoke(null, zombie);
            Object result = api.shoot().invoke(operator, (Supplier<Float>) zombie::getXRot,
                    (Supplier<Float>) zombie::getYRot);
            String resultName = result instanceof Enum<?> value ? value.name() : String.valueOf(result);

            if ("SUCCESS".equals(resultName)) {
                // TaCZ itself enforces each weapon's RPM/cooldown. Poll once
                // per tick so fast weapons (minigun/SMGs) keep their real cadence.
                zombie.getPersistentData().putInt(FAILED_SHOTS_KEY, 0);
                zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 1L);
            } else if ("NO_AMMO".equals(resultName)) {
                refillGun(zombie, api);
                zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 12L);
            } else if ("NEED_BOLT".equals(resultName)) {
                api.bolt().invoke(operator);
                zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 8L);
            } else if ("UNKNOWN_FAIL".equals(resultName) || "NOT_DRAW".equals(resultName)
                    || "NOT_GUN".equals(resultName) || "ID_NOT_EXIST".equals(resultName)) {
                int failures = zombie.getPersistentData().getInt(FAILED_SHOTS_KEY) + 1;
                zombie.getPersistentData().putInt(FAILED_SHOTS_KEY, failures);
                if (failures >= 30) {
                    // Unsupported content IDs or incompatible optional APIs should
                    // never leave an enemy in an endless failed-shoot loop.
                    fallbackToCrossbow(zombie);
                } else {
                    zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 4L);
                }
            } else if ("COOL_DOWN".equals(resultName)) {
                // Retry on the next game tick; TaCZ decides when the next shot is valid.
                zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 1L);
            } else {
                // TaCZ maintains the authoritative draw/bolt state.
                zombie.getPersistentData().putLong(NEXT_SHOT_KEY, now + 2L);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            fallbackToCrossbow(zombie);
        }
        return true;
    }

    private static int magazineSizeFor(String gunId, int fallback) {
        return switch (gunId) {
            case "glock_17", "m9a4" -> 17;
            case "m1911", "deagle" -> 7;
            case "p320" -> 12;
            case "b93r" -> 20;
            case "cz75" -> 16;
            case "hk_mk23" -> 12;
            case "p90" -> 50;
            case "hk_mp5a5" -> 30;
            case "hk_mp7a1", "uzi", "tec_9" -> 20;
            case "ump45" -> 25;
            case "vector45" -> 20;
            case "ak47", "m4a1", "ak12", "mk18", "aug", "g36k", "hk416d", "scar_l",
                    "qbz_95", "qbz_191" -> 30;
            case "fn_fal", "scar_h" -> 20;
            case "m700", "kar98" -> 5;
            case "svd", "m107", "mrad", "m95", "mk14" -> 10;
            case "springfield1873" -> 1;
            case "spr15hb" -> 15;
            case "m870", "spas_12" -> 5;
            case "m1014" -> 6;
            case "aa12" -> 8;
            case "m249", "pkm", "fn_evolys" -> 75;
            case "rpk" -> 40;
            // The default pack does not specify a minigun clip count; 60 is a
            // conservative, predictable magazine size for this NPC loadout.
            case "minigun" -> 60;
            default -> Math.max(1, fallback);
        };
    }

    private static void refillGun(Zombie zombie, Api api) throws ReflectiveOperationException {
        ItemStack stack = zombie.getMainHandItem();
        Object gun = stack.getItem();
        int clipSize = magazineSizeFor(zombie.getPersistentData().getString(GUN_ID_KEY), 60);
        api.setCurrentAmmoCount().invoke(gun, stack, clipSize);
        api.setDummyAmmoAmount().invoke(gun, stack, Math.max(120, clipSize * 3));
        api.setBulletInBarrel().invoke(gun, stack, true);
    }

    private static void fallbackToCrossbow(Zombie zombie) {
        zombie.getPersistentData().putBoolean(GUNNER_TAG, false);
        zombie.getPersistentData().remove(GUN_ID_KEY);
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
        zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }
}

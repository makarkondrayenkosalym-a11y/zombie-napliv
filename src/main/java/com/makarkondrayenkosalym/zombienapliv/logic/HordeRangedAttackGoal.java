package com.makarkondrayenkosalym.zombienapliv.logic;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Items;

import java.util.EnumSet;

public final class HordeRangedAttackGoal extends Goal {
    private final Zombie zombie;
    private int attackCooldown;

    public HordeRangedAttackGoal(Zombie zombie) {
        this.zombie = zombie;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = zombie.getTarget();
        return isRangedWeapon() && target != null && target.isAlive()
                && zombie.distanceToSqr(target) > 16.0D
                && zombie.distanceToSqr(target) < 576.0D
                && zombie.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = zombie.getTarget();
        return isRangedWeapon() && target != null && target.isAlive()
                && zombie.distanceToSqr(target) > 9.0D
                && zombie.distanceToSqr(target) < 900.0D;
    }

    @Override
    public void start() {
        attackCooldown = 20;
    }

    @Override
    public void tick() {
        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        zombie.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (attackCooldown > 0) {
            attackCooldown--;
        }

        if (attackCooldown <= 0 && zombie.hasLineOfSight(target)) {
            fireArrow(target);
            attackCooldown = zombie.getMainHandItem().is(Items.CROSSBOW) ? 52 : 36;
        }
    }

    private boolean isRangedWeapon() {
        return zombie.getMainHandItem().is(Items.BOW) || zombie.getMainHandItem().is(Items.CROSSBOW);
    }

    private void fireArrow(LivingEntity target) {
        boolean crossbow = zombie.getMainHandItem().is(Items.CROSSBOW);
        Arrow arrow = new Arrow(zombie.level(), zombie);
        double dx = target.getX() - zombie.getX();
        double dz = target.getZ() - zombie.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY(0.3333333333333333D) - arrow.getY() + horizontal * 0.20D;
        arrow.setBaseDamage(crossbow ? 3.0D : 2.0D);
        arrow.shoot(dx, dy, dz, crossbow ? 1.85F : 1.55F, crossbow ? 2.0F : 4.5F);
        zombie.level().addFreshEntity(arrow);
        zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.ARROW_SHOOT,
                SoundSource.HOSTILE, 0.85F, crossbow ? 0.85F : 1.05F);
    }
}

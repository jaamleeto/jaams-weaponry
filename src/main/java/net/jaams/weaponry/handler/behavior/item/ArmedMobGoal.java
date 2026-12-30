package net.jaams.weaponry.handler.behavior.item;

import java.util.EnumSet;
import net.jaams.weaponry.compat.epicfight.EpicFightMobs;
import net.jaams.weaponry.configuration.common.MobBehaviorConfig;
import net.jaams.weaponry.handler.behavior.item.MobTraitBehaviorHandler.Mode;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public class ArmedMobGoal extends Goal {
    private static final double FAR = 14.0D;
    private static final double NEAR = 5.0D;

    private final PathfinderMob mob;
    private int pathTicks;
    private int strafeTicks;
    private float side = 1.0F;

    public ArmedMobGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public static int getPriority() {
        return EpicFightMobs.isLoaded() ? 0 : 1;
    }

    public static boolean isInCharge(Mob mob) {
        return MobTraitBehaviorHandler.getMode(mob) != Mode.NONE
                || mob.goalSelector.getRunningGoals().anyMatch(running -> running.getGoal() instanceof ArmedMobGoal);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive())
            return false;
        return MobTraitBehaviorHandler.getMode(this.mob) != Mode.NONE || isGunman();
    }

    private boolean isGunman() {
        return MobBehaviorConfig.GUN_MOBS_SHOOT.get() && MobBehaviorConfig.GUN_MOBS_KEEP_DISTANCE.get()
                && !this.mob.isUsingItem() && MobGunShootBehaviorHandler.getGunHand(this.mob) != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.pathTicks = 0;
        this.strafeTicks = 0;
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.mob.setZza(0.0F);
        this.mob.setXxa(0.0F);
        if (this.mob.getTarget() == null)
            this.mob.setAggressive(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null)
            return;
        switch (MobTraitBehaviorHandler.getMode(this.mob)) {
            case CHARGE -> this.mob.getNavigation().stop();
            case GUARD -> chase(target, 0.55D, 2.5D);
            case WHIRL -> chase(target, 0.95D, 1.3D);
            case NONE -> aim(target);
            case DASH -> {
            }
        }
    }

    private void chase(LivingEntity target, double speed, double until) {
        if (this.mob.distanceTo(target) - target.getBbWidth() * 0.5D <= until) {
            this.mob.getNavigation().stop();
        } else if (--this.pathTicks <= 0) {
            this.pathTicks = 6;
            this.mob.getNavigation().moveTo(target, speed);
        }
    }

    private void aim(LivingEntity target) {
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = this.mob.distanceTo(target);
        if (distance > FAR || !this.mob.getSensing().hasLineOfSight(target)) {
            if (--this.pathTicks <= 0) {
                this.pathTicks = 10;
                this.mob.getNavigation().moveTo(target, 1.0D);
            }
            return;
        }
        this.pathTicks = 0;
        this.mob.getNavigation().stop();
        if (--this.strafeTicks <= 0) {
            this.strafeTicks = 25 + this.mob.getRandom().nextInt(35);
            this.side = this.mob.getRandom().nextBoolean() ? 1.0F : -1.0F;
        }
        this.mob.lookAt(target, 30.0F, 30.0F);
        this.mob.getMoveControl().strafe(distance < NEAR ? -0.7F : 0.0F, this.side * 0.35F);
    }
}

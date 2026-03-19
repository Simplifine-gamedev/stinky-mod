package com.stinkymod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class FlyEntity extends AmbientEntity {
    private PlayerEntity targetPlayer;
    private int lifespan = 600; // 30 seconds

    public FlyEntity(EntityType<? extends AmbientEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createFlyAttributes() {
        return AmbientEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 1.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3);
    }

    public void setTargetPlayer(PlayerEntity player) {
        this.targetPlayer = player;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new BuzzAroundPlayerGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        lifespan--;
        if (lifespan <= 0) {
            this.discard();
            return;
        }

        // Remove if target player is gone or cleaned up
        if (targetPlayer == null || targetPlayer.isRemoved() || targetPlayer.isTouchingWater()) {
            this.discard();
        }
    }

    @Override
    public boolean cannotDespawn() {
        return false;
    }

    private static class BuzzAroundPlayerGoal extends Goal {
        private final FlyEntity fly;
        private Vec3d targetPos;
        private int changeDirCooldown = 0;

        public BuzzAroundPlayerGoal(FlyEntity fly) {
            this.fly = fly;
            this.setControls(EnumSet.of(Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return fly.targetPlayer != null && !fly.targetPlayer.isRemoved();
        }

        @Override
        public void tick() {
            if (fly.targetPlayer == null) return;

            changeDirCooldown--;

            if (changeDirCooldown <= 0 || targetPos == null || fly.squaredDistanceTo(targetPos) < 0.5) {
                // Pick new random position around player
                double angle = fly.getRandom().nextDouble() * Math.PI * 2;
                double radius = 0.5 + fly.getRandom().nextDouble() * 1.5;
                double height = fly.getRandom().nextDouble() * 2;

                targetPos = fly.targetPlayer.getPos().add(
                    Math.cos(angle) * radius,
                    height,
                    Math.sin(angle) * radius
                );
                changeDirCooldown = 10 + fly.getRandom().nextInt(20);
            }

            // Move towards target
            Vec3d direction = targetPos.subtract(fly.getPos()).normalize();
            fly.setVelocity(direction.multiply(0.1));
            fly.velocityModified = true;

            // Look at player
            fly.lookAtEntity(fly.targetPlayer, 360, 360);
        }
    }
}

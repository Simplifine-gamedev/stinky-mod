package com.stinkymod.mixin;

import com.stinkymod.StinkManager;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public class MobAvoidStinkyMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        MobEntity mob = (MobEntity)(Object)this;
        World world = mob.getWorld();

        if (world.isClient) return;
        if (!(mob instanceof VillagerEntity) && !(mob instanceof AnimalEntity)) return;
        if (!(mob instanceof PathAwareEntity pathMob)) return;
        if (world.getTime() % 15 != 0) return;

        PlayerEntity nearestPlayer = world.getClosestPlayer(mob, 10.0);
        if (nearestPlayer == null) return;

        float stinkLevel = StinkManager.getStinkLevel(nearestPlayer);

        if (stinkLevel >= 50) {
            double dx = mob.getX() - nearestPlayer.getX();
            double dz = mob.getZ() - nearestPlayer.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);

            if (dist < 8 && dist > 0.1) {
                // Calculate flee position away from player
                double fleeX = mob.getX() + (dx / dist) * 5;
                double fleeZ = mob.getZ() + (dz / dist) * 5;

                // Make mob navigate away
                pathMob.getNavigation().startMovingTo(fleeX, mob.getY(), fleeZ, 1.5);
            }
        }
    }
}

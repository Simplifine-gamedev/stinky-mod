package com.stinkymod.mixin;

import com.stinkymod.StinkManager;
import com.stinkymod.StinkyMod;
import com.stinkymod.entity.FlyEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerTickMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity)(Object)this;
        World world = player.getWorld();

        // Only run on server side
        if (world.isClient) return;

        // Update stink level
        StinkManager.updateStink(player);

        float stinkLevel = StinkManager.getStinkLevel(player);

        // Spawn flies based on stink level (every 2 seconds check)
        if (world.getTime() % 40 == 0) {
            int desiredFlies = StinkManager.getFlyCount(stinkLevel);
            int currentFlies = (int) world.getEntitiesByClass(
                FlyEntity.class,
                player.getBoundingBox().expand(5),
                fly -> true
            ).stream().count();

            // Spawn more flies if needed
            if (currentFlies < desiredFlies) {
                FlyEntity fly = new FlyEntity(StinkyMod.FLY_ENTITY, world);
                double angle = world.random.nextDouble() * Math.PI * 2;
                double radius = 1 + world.random.nextDouble();
                fly.setPosition(
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 1 + world.random.nextDouble(),
                    player.getZ() + Math.sin(angle) * radius
                );
                fly.setTargetPlayer(player);
                world.spawnEntity(fly);
            }
        }
    }
}

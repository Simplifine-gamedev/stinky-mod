package com.stinkymod.particle;

import com.stinkymod.StinkManager;
import com.stinkymod.StinkyModClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;

public class FlyParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;
    private int dirChangeTimer = 0;
    private double offsetX, offsetY, offsetZ; // Fixed offset from player

    protected FlyParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider) {
        super(world, x, y, z);
        this.spriteProvider = spriteProvider;

        // Random offset from player head that stays fixed
        this.offsetX = (random.nextDouble() - 0.5) * 1.2;
        this.offsetY = 1.6 + random.nextDouble() * 0.5;
        this.offsetZ = (random.nextDouble() - 0.5) * 1.2;

        // Dark fly color
        this.red = 0.1f;
        this.green = 0.08f;
        this.blue = 0.05f;

        this.scale = 0.12f;
        this.maxAge = 2000; // Very long life - will be killed when stink goes away
        this.gravityStrength = 0;
        this.setSpriteForAge(spriteProvider);
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;

        if (this.age++ >= this.maxAge) {
            this.markDead();
            return;
        }

        // Die if stink is gone
        if (StinkyModClient.getClientStinkLevel() < 20) {
            this.markDead();
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            this.markDead();
            return;
        }

        // Base position is player + fixed offset
        double baseX = client.player.getX() + offsetX;
        double baseY = client.player.getY() + offsetY;
        double baseZ = client.player.getZ() + offsetZ;

        // Add small buzzing movement around the fixed position
        dirChangeTimer--;
        if (dirChangeTimer <= 0) {
            dirChangeTimer = 3 + random.nextInt(5);
            // Small random velocity for buzzing
            this.velocityX = (random.nextDouble() - 0.5) * 0.06;
            this.velocityY = (random.nextDouble() - 0.5) * 0.04;
            this.velocityZ = (random.nextDouble() - 0.5) * 0.06;
        }

        // Move towards base position + apply buzzing
        double dx = baseX - this.x;
        double dy = baseY - this.y;
        double dz = baseZ - this.z;

        // Smoothly follow player
        this.x += dx * 0.3 + this.velocityX;
        this.y += dy * 0.3 + this.velocityY;
        this.z += dz * 0.3 + this.velocityZ;

        this.setSpriteForAge(this.spriteProvider);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_OPAQUE;
    }

    public static class Factory implements ParticleFactory<FlyParticleEffect> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(FlyParticleEffect effect, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new FlyParticle(world, x, y, z, this.spriteProvider);
        }
    }
}

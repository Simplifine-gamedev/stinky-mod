package com.stinkymod.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;

public class StinkParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;

    protected StinkParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, SpriteProvider spriteProvider, float intensity) {
        super(world, x, y, z);
        this.spriteProvider = spriteProvider;

        // Green color
        this.red = 0.4f + (float)Math.random() * 0.2f;
        this.green = 0.75f + (float)Math.random() * 0.25f;
        this.blue = 0.2f + (float)Math.random() * 0.15f;

        // Size
        this.scale = 0.12f + intensity * 0.1f + (float)Math.random() * 0.05f;

        // Lifetime
        this.maxAge = 30 + (int)(Math.random() * 20);

        // Velocity - STRAIGHT UP, slight random drift
        this.velocityX = (Math.random() - 0.5) * 0.005;
        this.velocityY = vy + 0.01 + Math.random() * 0.015;
        this.velocityZ = (Math.random() - 0.5) * 0.005;

        // No gravity - float up
        this.gravityStrength = -0.002f;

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

        // Simple upward movement - no swirling
        this.x += this.velocityX;
        this.y += this.velocityY;
        this.z += this.velocityZ;

        // Slight slow down over time
        this.velocityY *= 0.98;

        // Fade out as it rises
        float lifeRatio = (float)this.age / this.maxAge;
        this.alpha = 1.0f - lifeRatio * lifeRatio;

        // Grow slightly as it rises
        this.scale += 0.002f;

        this.setSpriteForAge(this.spriteProvider);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Factory implements ParticleFactory<StinkParticleEffect> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(StinkParticleEffect effect, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new StinkParticle(world, x, y, z, vx, vy, vz, this.spriteProvider, effect.intensity());
        }
    }
}

package com.stinkymod.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stinkymod.StinkyMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public record FlyParticleEffect(float targetX, float targetY, float targetZ) implements ParticleEffect {
    public static final MapCodec<FlyParticleEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Codec.FLOAT.fieldOf("targetX").forGetter(FlyParticleEffect::targetX),
            Codec.FLOAT.fieldOf("targetY").forGetter(FlyParticleEffect::targetY),
            Codec.FLOAT.fieldOf("targetZ").forGetter(FlyParticleEffect::targetZ)
        ).apply(instance, FlyParticleEffect::new)
    );

    public static final PacketCodec<RegistryByteBuf, FlyParticleEffect> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.FLOAT, FlyParticleEffect::targetX,
        PacketCodecs.FLOAT, FlyParticleEffect::targetY,
        PacketCodecs.FLOAT, FlyParticleEffect::targetZ,
        FlyParticleEffect::new
    );

    @Override
    public ParticleType<?> getType() {
        return StinkyMod.FLY_PARTICLE;
    }
}

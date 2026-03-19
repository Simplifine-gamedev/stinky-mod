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

public record StinkParticleEffect(float intensity) implements ParticleEffect {
    public static final MapCodec<StinkParticleEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Codec.FLOAT.fieldOf("intensity").forGetter(StinkParticleEffect::intensity)
        ).apply(instance, StinkParticleEffect::new)
    );

    public static final PacketCodec<RegistryByteBuf, StinkParticleEffect> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.FLOAT, StinkParticleEffect::intensity,
        StinkParticleEffect::new
    );

    @Override
    public ParticleType<?> getType() {
        return StinkyMod.STINK_PARTICLE;
    }
}

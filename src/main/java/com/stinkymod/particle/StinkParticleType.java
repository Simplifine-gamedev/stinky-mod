package com.stinkymod.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public class StinkParticleType extends ParticleType<StinkParticleEffect> {
    public StinkParticleType(boolean alwaysShow) {
        super(alwaysShow);
    }

    @Override
    public MapCodec<StinkParticleEffect> getCodec() {
        return StinkParticleEffect.CODEC;
    }

    @Override
    public PacketCodec<? super RegistryByteBuf, StinkParticleEffect> getPacketCodec() {
        return StinkParticleEffect.PACKET_CODEC;
    }
}

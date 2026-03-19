package com.stinkymod.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleType;

public class FlyParticleType extends ParticleType<FlyParticleEffect> {
    public FlyParticleType(boolean alwaysShow) {
        super(alwaysShow);
    }

    @Override
    public MapCodec<FlyParticleEffect> getCodec() {
        return FlyParticleEffect.CODEC;
    }

    @Override
    public PacketCodec<? super RegistryByteBuf, FlyParticleEffect> getPacketCodec() {
        return FlyParticleEffect.PACKET_CODEC;
    }
}

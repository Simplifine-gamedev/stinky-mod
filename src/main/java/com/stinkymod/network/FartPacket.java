package com.stinkymod.network;

import com.stinkymod.StinkManager;
import com.stinkymod.StinkyMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

public record FartPacket() implements CustomPayload {
    public static final Id<FartPacket> ID = new Id<>(Identifier.of(StinkyMod.MOD_ID, "fart"));
    public static final PacketCodec<RegistryByteBuf, FartPacket> CODEC = PacketCodec.unit(new FartPacket());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(ID, CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                float stinkLevel = StinkManager.getStinkLevel(player);
                if (stinkLevel >= 60) {
                    StinkManager.triggerFart(player);

                    // Apply slowness AND damage to nearby mobs
                    Box area = player.getBoundingBox().expand(6);
                    player.getWorld().getEntitiesByClass(MobEntity.class, area, mob -> true).forEach(mob -> {
                        // Slowness for all mobs
                        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 2));
                        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 60, 0));

                        // Damage hostile mobs
                        if (mob instanceof net.minecraft.entity.mob.HostileEntity) {
                            mob.damage(player.getDamageSources().magic(), 4.0f); // 2 hearts damage
                        }

                        // Knockback away from player
                        double dx = mob.getX() - player.getX();
                        double dz = mob.getZ() - player.getZ();
                        double dist = Math.sqrt(dx * dx + dz * dz);
                        if (dist > 0.1) {
                            mob.setVelocity((dx / dist) * 0.5, 0.3, (dz / dist) * 0.5);
                            mob.velocityModified = true;
                        }
                    });
                }
            });
        });
    }
}

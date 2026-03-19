package com.stinkymod;

import com.stinkymod.entity.FlyEntity;
import com.stinkymod.network.FartPacket;
import com.stinkymod.particle.FlyParticleEffect;
import com.stinkymod.particle.FlyParticleType;
import com.stinkymod.particle.StinkParticleEffect;
import com.stinkymod.particle.StinkParticleType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StinkyMod implements ModInitializer {
    public static final String MOD_ID = "stinkymod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<FlyEntity> FLY_ENTITY = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(MOD_ID, "fly"),
        EntityType.Builder.create(FlyEntity::new, SpawnGroup.AMBIENT)
            .dimensions(0.3f, 0.3f)
            .build()
    );

    public static final ParticleType<StinkParticleEffect> STINK_PARTICLE = Registry.register(
        Registries.PARTICLE_TYPE,
        Identifier.of(MOD_ID, "stink"),
        new StinkParticleType(false)
    );

    public static final ParticleType<FlyParticleEffect> FLY_PARTICLE = Registry.register(
        Registries.PARTICLE_TYPE,
        Identifier.of(MOD_ID, "fly"),
        new FlyParticleType(false)
    );

    // Fly sounds
    public static final Identifier FLIES_SOUND_ID = Identifier.of(MOD_ID, "flies");
    public static final SoundEvent FLIES_SOUND = Registry.register(
        Registries.SOUND_EVENT,
        FLIES_SOUND_ID,
        SoundEvent.of(FLIES_SOUND_ID)
    );

    public static final Identifier FLIES_SOUND2_ID = Identifier.of(MOD_ID, "flies2");
    public static final SoundEvent FLIES_SOUND2 = Registry.register(
        Registries.SOUND_EVENT,
        FLIES_SOUND2_ID,
        SoundEvent.of(FLIES_SOUND2_ID)
    );

    // Fart sounds
    public static final Identifier FART1_SOUND_ID = Identifier.of(MOD_ID, "fart1");
    public static final SoundEvent FART1_SOUND = Registry.register(
        Registries.SOUND_EVENT,
        FART1_SOUND_ID,
        SoundEvent.of(FART1_SOUND_ID)
    );

    public static final Identifier FART2_SOUND_ID = Identifier.of(MOD_ID, "fart2");
    public static final SoundEvent FART2_SOUND = Registry.register(
        Registries.SOUND_EVENT,
        FART2_SOUND_ID,
        SoundEvent.of(FART2_SOUND_ID)
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Stinky Mod initialized!");
        FabricDefaultAttributeRegistry.register(FLY_ENTITY, FlyEntity.createFlyAttributes());
        FartPacket.register();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}

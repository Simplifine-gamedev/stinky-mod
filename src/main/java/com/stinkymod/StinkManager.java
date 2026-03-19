package com.stinkymod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StinkManager {
    private static final Map<UUID, Float> playerStinkLevels = new HashMap<>();
    private static final Map<UUID, Integer> playerFartCloud = new HashMap<>();

    public static void triggerFart(PlayerEntity player) {
        playerFartCloud.put(player.getUuid(), 60); // 3 seconds
    }

    public static boolean hasFartCloud(PlayerEntity player) {
        return playerFartCloud.getOrDefault(player.getUuid(), 0) > 0;
    }

    public static void tickFartCloud(PlayerEntity player) {
        int timer = playerFartCloud.getOrDefault(player.getUuid(), 0);
        if (timer > 0) {
            playerFartCloud.put(player.getUuid(), timer - 1);
        }
    }

    // Stink builds up 2% per second when not in water (noticeable but not instant)
    public static final float STINK_RATE = 0.1f; // per tick (20 ticks/sec) = 2%/sec
    // Stink decreases 10% per second when in water (washing is faster)
    public static final float WASH_RATE = 0.5f; // per tick = 10%/sec
    // Max stink level
    public static final float MAX_STINK = 100f;

    public static float getStinkLevel(PlayerEntity player) {
        return playerStinkLevels.getOrDefault(player.getUuid(), 0f);
    }

    public static void setStinkLevel(PlayerEntity player, float level) {
        playerStinkLevels.put(player.getUuid(), Math.max(0, Math.min(MAX_STINK, level)));
    }

    public static void updateStink(PlayerEntity player) {
        float currentStink = getStinkLevel(player);

        // Check if player is in water
        boolean inWater = player.isSubmergedIn(FluidTags.WATER) || player.isTouchingWater();

        if (inWater) {
            // Wash off the stink!
            currentStink -= WASH_RATE;
        } else {
            // Get stinkier...
            currentStink += STINK_RATE;
        }

        setStinkLevel(player, currentStink);
    }

    public static int getFlyCount(float stinkLevel) {
        // Max 5 flies
        if (stinkLevel < 20) return 0;
        if (stinkLevel < 40) return 1;
        if (stinkLevel < 60) return 2;
        if (stinkLevel < 80) return 3;
        return 5; // Max 5 flies at very high stink
    }

    public static float getParticleIntensity(float stinkLevel) {
        // 0-10: no particles, 10-100: increasing intensity (start earlier)
        if (stinkLevel < 10) return 0;
        return (stinkLevel - 10) / 90f;
    }

    public static void removePlayer(UUID uuid) {
        playerStinkLevels.remove(uuid);
    }
}

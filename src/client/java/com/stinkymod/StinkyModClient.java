package com.stinkymod;

import com.stinkymod.particle.FlyParticle;
import com.stinkymod.particle.FlyParticleEffect;
import com.stinkymod.particle.StinkParticle;
import com.stinkymod.particle.StinkParticleEffect;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.stinkymod.network.FartPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.lwjgl.glfw.GLFW;

public class StinkyModClient implements ClientModInitializer {
    private static float clientStinkLevel = 0;
    private static final Random random = Random.create();
    private static boolean fliesSpawned = false;
    private static int currentFlyCount = 0;
    private static int soundTimer = 0;
    private static boolean useSound1 = true;

    // Fart ability
    private static KeyBinding fartKey;
    private static int fartCooldown = 0;
    private static boolean useFart1 = true;
    public static int fartCloudTimer = 0; // Public so mixin can access

    // Stink meter textures
    private static final Identifier STINK_BAR_BG = Identifier.of(StinkyMod.MOD_ID, "textures/gui/stink_bar_bg.png");
    private static final Identifier STINK_BAR_FILL = Identifier.of(StinkyMod.MOD_ID, "textures/gui/stink_bar_fill.png");
    private static final Identifier STINK_ICON = Identifier.of(StinkyMod.MOD_ID, "textures/gui/stink_icon.png");

    private static final int BAR_WIDTH = 62;
    private static final int BAR_HEIGHT = 9;
    private static final int FILL_WIDTH = 60;
    private static final int FILL_HEIGHT = 7;
    private static final int ICON_SIZE = 9;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(FlyEntityRenderer.FLY_LAYER, FlyEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(StinkyMod.FLY_ENTITY, FlyEntityRenderer::new);

        ParticleFactoryRegistry.getInstance().register(StinkyMod.STINK_PARTICLE, StinkParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(StinkyMod.FLY_PARTICLE, FlyParticle.Factory::new);

        // Register fart keybind (K key)
        fartKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.stinkymod.fart",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "category.stinkymod.keys"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            // Update stink
            boolean inWater = client.player.isTouchingWater();
            if (inWater) {
                clientStinkLevel = Math.max(0, clientStinkLevel - StinkManager.WASH_RATE);
            } else {
                clientStinkLevel = Math.min(StinkManager.MAX_STINK, clientStinkLevel + StinkManager.STINK_RATE);
            }

            // Cooldowns
            if (fartCooldown > 0) fartCooldown--;
            if (fartCloudTimer > 0) fartCloudTimer--;

            // FART ABILITY - K key, requires 60% stink
            if (fartKey.wasPressed() && clientStinkLevel >= 60 && fartCooldown == 0) {
                fartCooldown = 40; // 2 second cooldown
                fartCloudTimer = 60; // 3 second cloud duration

                // Send packet to server to apply slowness
                ClientPlayNetworking.send(new FartPacket());

                // Play fart sound
                SoundEvent fartSound = useFart1 ? StinkyMod.FART1_SOUND : StinkyMod.FART2_SOUND;
                client.world.playSound(client.player, client.player.getBlockPos(), fartSound, SoundCategory.PLAYERS, 1.0f, 1.0f);
                useFart1 = !useFart1;

                // EXPLOSIVE FART BURST - particles fly outward!
                double px = client.player.getX();
                double py = client.player.getY() + 1.0;
                double pz = client.player.getZ();

                // Initial explosion burst - particles flying outward
                for (int i = 0; i < 60; i++) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    double vertAngle = (random.nextDouble() - 0.3) * Math.PI; // More horizontal
                    double speed = 0.3 + random.nextDouble() * 0.4;

                    double vx = Math.cos(angle) * Math.cos(vertAngle) * speed;
                    double vy = Math.sin(vertAngle) * speed * 0.5 + 0.1;
                    double vz = Math.sin(angle) * Math.cos(vertAngle) * speed;

                    client.world.addParticle(new StinkParticleEffect(1.0f), px, py, pz, vx, vy, vz);
                }

                // Add some vanilla explosion particles for impact
                for (int i = 0; i < 20; i++) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    double radius = random.nextDouble() * 2;
                    client.world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        px + Math.cos(angle) * radius,
                        py + random.nextDouble(),
                        pz + Math.sin(angle) * radius,
                        Math.cos(angle) * 0.1, 0.05, Math.sin(angle) * 0.1);
                }
            }

            // Ongoing fart cloud particles
            if (fartCloudTimer > 0) {
                double px = client.player.getX();
                double py = client.player.getY();
                double pz = client.player.getZ();
                for (int i = 0; i < 5; i++) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    double radius = random.nextDouble() * 2.5;
                    client.world.addParticle(new StinkParticleEffect(0.8f),
                        px + Math.cos(angle) * radius,
                        py + 0.3 + random.nextDouble() * 1.2,
                        pz + Math.sin(angle) * radius,
                        0, 0.02, 0);
                }
            }

            float intensity = StinkManager.getParticleIntensity(clientStinkLevel);
            double px = client.player.getX();
            double py = client.player.getY();
            double pz = client.player.getZ();

            // STINK PARTICLES
            if (intensity > 0) {
                if (random.nextFloat() < intensity * 0.5f) {
                    client.world.addParticle(new StinkParticleEffect(intensity),
                        px + (random.nextDouble() - 0.5) * 0.4,
                        py + 0.5 + random.nextDouble() * 0.8,
                        pz + (random.nextDouble() - 0.5) * 0.4,
                        0, 0.03, 0);
                }
                if (random.nextFloat() < intensity * 0.4f) {
                    client.world.addParticle(new StinkParticleEffect(intensity),
                        px - 0.35, py + 1.2 + random.nextDouble() * 0.2, pz + (random.nextDouble() - 0.5) * 0.2,
                        0, 0.025, 0);
                }
                if (random.nextFloat() < intensity * 0.4f) {
                    client.world.addParticle(new StinkParticleEffect(intensity),
                        px + 0.35, py + 1.2 + random.nextDouble() * 0.2, pz + (random.nextDouble() - 0.5) * 0.2,
                        0, 0.025, 0);
                }
            }

            // FLIES
            int desiredFlies = StinkManager.getFlyCount(clientStinkLevel);
            if (desiredFlies > 0) {
                if (!fliesSpawned || currentFlyCount != desiredFlies) {
                    fliesSpawned = true;
                    currentFlyCount = desiredFlies;
                    for (int i = 0; i < desiredFlies; i++) {
                        double angle = (Math.PI * 2 / desiredFlies) * i;
                        double radius = 0.5;
                        client.world.addParticle(
                            new FlyParticleEffect((float)px, (float)py + 1.8f, (float)pz),
                            px + Math.cos(angle) * radius, py + 1.8 + random.nextDouble() * 0.3, pz + Math.sin(angle) * radius,
                            0, 0, 0);
                    }
                }

                soundTimer++;
                if (soundTimer >= 80) {
                    soundTimer = 0;
                    SoundEvent sound = useSound1 ? StinkyMod.FLIES_SOUND : StinkyMod.FLIES_SOUND2;
                    client.world.playSound(client.player, client.player.getBlockPos(), sound, SoundCategory.AMBIENT, 0.4f, 1.0f);
                    useSound1 = !useSound1;
                }
            } else {
                fliesSpawned = false;
                currentFlyCount = 0;
                soundTimer = 0;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            renderStinkMeter(drawContext, client);
        });
    }

    private void renderStinkMeter(DrawContext context, MinecraftClient client) {
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        int barX = screenWidth / 2 - BAR_WIDTH / 2;
        int barY = screenHeight - 39 - BAR_HEIGHT - 4;

        context.drawTexture(STINK_ICON, barX - ICON_SIZE - 2, barY, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        context.drawTexture(STINK_BAR_BG, barX, barY, 0, 0, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);

        if (clientStinkLevel > 0) {
            int fillPixels = (int)(FILL_WIDTH * (clientStinkLevel / StinkManager.MAX_STINK));
            if (fillPixels > 0) {
                context.drawTexture(STINK_BAR_FILL, barX + 1, barY + 1, 0, 0, fillPixels, FILL_HEIGHT, FILL_WIDTH, FILL_HEIGHT);
            }
        }

        if (clientStinkLevel >= 5) {
            String label = (int)clientStinkLevel + "%";
            int color = clientStinkLevel >= 75 ? 0xFF5555 : clientStinkLevel >= 50 ? 0xFFAA00 : clientStinkLevel >= 25 ? 0xAAAA00 : 0x88AA55;
            context.drawText(client.textRenderer, label, barX + BAR_WIDTH + 3, barY + 1, color, true);
        }

        // Show fart hint when available
        if (clientStinkLevel >= 60 && fartCooldown == 0) {
            context.drawText(client.textRenderer, "[K] Fart", barX + BAR_WIDTH + 30, barY + 1, 0x55FF55, true);
        }
    }

    public static float getClientStinkLevel() {
        return clientStinkLevel;
    }

    public static boolean isFartCloudActive() {
        return fartCloudTimer > 0;
    }
}

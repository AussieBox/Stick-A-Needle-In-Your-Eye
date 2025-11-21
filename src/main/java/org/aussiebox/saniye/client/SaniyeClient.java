package org.aussiebox.saniye.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.aussiebox.saniye.client.config.ClientConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

public class SaniyeClient implements ClientModInitializer {
    public static final String MOD_ID = "saniye";
    public static final Logger LOGGER = LoggerFactory.getLogger("saniye");
    public static SoundEvent LOBOTOMIZE;
    static Identifier IMAGE;
    static int lobotomyTicks = 0;
    static int flashbangTicks = 0;
    static boolean hasPlayedSound = false;
    static float previousHealth = 0;

    public static final Identifier FLASHBANG = Identifier.of(MOD_ID, "textures/flashbang.png");

    @Override
    public void onInitializeClient() {
        ClientConfig.HANDLER.load();
        LOBOTOMIZE = Registry.register(Registries.SOUND_EVENT, Identifier.of(MOD_ID, "lobotomize"), SoundEvent.of(Identifier.of(MOD_ID, "lobotomize")));
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.of(MOD_ID, "lobotomy"), SaniyeClient::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (lobotomyTicks > 0) {
                lobotomyTicks--;
                if (flashbangTicks > 0) {
                    flashbangTicks--;
                }
            } else {
                hasPlayedSound = false;
                if (ClientConfig.modEnabled) {
                    if (ClientConfig.onTickEnabled) {
                        if (ThreadLocalRandom.current().nextInt(0, ClientConfig.chancePerTick) == 0) {
                            IMAGE = Identifier.of(ClientConfig.imagePool.get(ThreadLocalRandom.current().nextInt(0, ClientConfig.imagePool.toArray().length)));
                            lobotomyTicks = 120;
                            flashbangTicks = 100;
                        }
                    }
                }
            }
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ClientConfig.HANDLER.save();
        });
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        if (player != null) {
            float health = player.getHealth();
            if (ClientConfig.modEnabled) {
                if (ClientConfig.onDamageEnabled) {
                    if (health < previousHealth) {
                        if (lobotomyTicks <= 0) {
                            if (ThreadLocalRandom.current().nextInt(0, ClientConfig.chanceOnDamage) == 0) {
                                hasPlayedSound = false;
                                IMAGE = Identifier.of(ClientConfig.imagePool.get(ThreadLocalRandom.current().nextInt(0, ClientConfig.imagePool.toArray().length)));
                                lobotomyTicks = 120;
                                flashbangTicks = 100;
                            }
                        }
                    }
                }
            }
            if (lobotomyTicks == 120 && !hasPlayedSound) {
                hasPlayedSound = true;
                player.playSound(LOBOTOMIZE, 0.05F, 1.0F);
            }
            if (lobotomyTicks > 20) {
                context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        IMAGE,
                        0,
                        0,
                        0,
                        0,
                        width,
                        height,
                        width,
                        height
                );
            }
            if (lobotomyTicks <= 20 && lobotomyTicks > 0) {
                context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        IMAGE,
                        0,
                        0,
                        0,
                        0,
                        width,
                        height,
                        width,
                        height,
                        ColorHelper.lerp(1-((float) lobotomyTicks /20), 0xFFFFFFFF, 0x00FFFFFF)
                );
            }
            if (flashbangTicks > 0) {
                context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        FLASHBANG,
                        0,
                        0,
                        0,
                        0,
                        width,
                        height,
                        width,
                        height,
                        ColorHelper.lerp(1-((float) flashbangTicks/100), 0xFFFFFFFF, 0x00FFFFFF)
                );
            }
            previousHealth = health;
        }
    }
}

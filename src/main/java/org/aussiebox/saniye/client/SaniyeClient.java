package org.aussiebox.saniye.client;

import net.fabricmc.api.ClientModInitializer;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

public class SaniyeClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("saniye");
    public static SoundEvent LOBOTOMIZE;
    static Identifier IMAGE;
    static int lobotomyTicks = 0;
    static int flashbangTicks = 0;
    static boolean hasPlayedSound = false;

    public static final Identifier FLASHBANG = Identifier.of("saniye:textures/flashbang.png");
    public static final Identifier[] IMAGE_POOL = {
            Identifier.of("saniye:textures/images/sometimes_i_ponder.png"),
            Identifier.of("saniye:textures/images/bart.png"),
            Identifier.of("saniye:textures/images/jermbo.png"),
            Identifier.of("saniye:textures/images/winter_blast.png")
    };

    @Override
    public void onInitializeClient() {
        LOBOTOMIZE = Registry.register(Registries.SOUND_EVENT, Identifier.of("saniye:lobotomize"), SoundEvent.of(Identifier.of("saniye:lobotomize")));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, Identifier.of("saniye:lobotomy"), SaniyeClient::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (lobotomyTicks > 0) {
                lobotomyTicks--;
                if (flashbangTicks > 0) {
                    flashbangTicks--;
                }
            } else {
                hasPlayedSound = false;
                if (ThreadLocalRandom.current().nextInt(0, 1000) == 0) {
                    IMAGE = IMAGE_POOL[ThreadLocalRandom.current().nextInt(0, IMAGE_POOL.length)];
                    lobotomyTicks = 150;
                    flashbangTicks = 100;
                }
            }
        });
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        if (player != null) {
            if (lobotomyTicks == 150 && !hasPlayedSound) {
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
        }
    }
}

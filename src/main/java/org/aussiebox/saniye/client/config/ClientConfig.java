package org.aussiebox.saniye.client.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.aussiebox.saniye.client.SaniyeClient;

import java.util.List;

public class ClientConfig {
    public static ConfigClassHandler<ClientConfig> HANDLER = ConfigClassHandler.createBuilder(ClientConfig.class)
            .id(Identifier.of(SaniyeClient.MOD_ID, "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("saniye/config.json5"))
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry(comment = "Enables or disables the mod. When false, the mod cannot affect your game at all.")
    public static boolean modEnabled = true;

    @SerialEntry(comment = "Enables or disables the chance for a flashbang each tick.")
    public static boolean onTickEnabled = true;

    @SerialEntry(comment = "Enables or disables the chance for a flashbang upon taking damage.")
    public static boolean onDamageEnabled = true;

    @SerialEntry(comment = "The chance of a flashbang happening each client tick.")
    public static int chancePerTick = 1000;

    @SerialEntry(comment = "The chance of a flashbang happening upon the player taking damage.")
    public static int chanceOnDamage = 50;

    public static List<String> defaultImagePool = List.of(new String[]{
            "saniye:textures/images/sometimes_i_ponder.png",
            "saniye:textures/images/bart.png",
            "saniye:textures/images/jermbo.png",
            "saniye:textures/images/bird_cat.png",
            "saniye:textures/images/nothing_like_yall.png",
            "saniye:textures/images/suspicion.png",
            "saniye:textures/images/sunset.png",
            "saniye:textures/images/pancakes.png"
    });

    @SerialEntry(comment = "A list of strings pointing toward textures used as the flashbang image pool.")
    public static List<String> imagePool = defaultImagePool;

    public static YetAnotherConfigLib getLibConfig() {
        return YetAnotherConfigLib.createBuilder()
                .title(Text.literal("Stick A Needle In Your Eye's Client Configuration."))
                .category(ConfigCategory.createBuilder()
                        .name(Text.translatable("saniye.config.tab.general"))
                        .tooltip(Text.translatable("saniye.config.tab.general.tooltip"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Text.translatable("saniye.config.general.mod_enabled"))
                                        .description(OptionDescription.of(Text.translatable("saniye.config.general.mod_enabled.description")))
                                        .binding(true, () -> modEnabled, newVal -> modEnabled = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .group(OptionGroup.createBuilder()
                                        .name(Text.translatable("saniye.config.general.group.ticking"))
                                        .description(OptionDescription.of(Text.translatable("saniye.config.general.group.ticking.description")))
                                        .option(Option.<Boolean>createBuilder()
                                                .name(Text.translatable("saniye.config.general.ticking.on_tick_enabled"))
                                                .description(OptionDescription.of(Text.translatable("saniye.config.general.ticking.on_tick_enabled.description")))
                                                .binding(true, () -> onTickEnabled, newVal -> onTickEnabled = newVal)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build())
                                        .option(Option.<Integer>createBuilder()
                                                .name(Text.translatable("saniye.config.general.ticking.chance_per_tick"))
                                                .description(OptionDescription.of(Text.translatable("saniye.config.general.ticking.chance_per_tick.description")))
                                                .binding(1000, () -> chancePerTick, newVal -> chancePerTick = newVal)
                                                .controller(integerOption -> IntegerFieldControllerBuilder.create(integerOption).range(1, 1000000000))
                                                .build())
                                        .build())
                                .group(OptionGroup.createBuilder()
                                        .name(Text.translatable("saniye.config.general.group.damage"))
                                        .description(OptionDescription.of(Text.translatable("saniye.config.general.group.damage.description")))
                                        .option(Option.<Boolean>createBuilder()
                                                .name(Text.translatable("saniye.config.general.damage.on_damage_enabled"))
                                                .description(OptionDescription.of(Text.translatable("saniye.config.general.damage.on_damage_enabled.description")))
                                                .binding(true, () -> onDamageEnabled, newVal -> onDamageEnabled = newVal)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build())
                                        .option(Option.<Integer>createBuilder()
                                                .name(Text.translatable("saniye.config.general.damage.chance_on_damage"))
                                                .description(OptionDescription.of(Text.translatable("saniye.config.general.damage.chance_on_damage.description")))
                                                .binding(50, () -> chanceOnDamage, newVal -> chanceOnDamage = newVal)
                                                .controller(integerOption -> IntegerFieldControllerBuilder.create(integerOption).range(1, 1000000000))
                                                .build())
                                        .build())
                                .group(ListOption.<String>createBuilder()
                                        .name(Text.translatable("saniye.config.general.image_pool"))
                                        .description(OptionDescription.of(Text.translatable("saniye.config.general.image_pool.description")))
                                        .binding(defaultImagePool, () -> imagePool, newList -> imagePool = newList)
                                        .controller(StringControllerBuilder::create)
                                        .initial("")
                                        .build())
                                .build())
                .build();
    }

}

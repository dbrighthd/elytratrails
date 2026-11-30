package dbrighthd.elytratrails.config;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dbrighthd.elytratrails.ElytraTrailsKeybind;
import dbrighthd.elytratrails.config.pack.TrailPackConfigManager;
import dbrighthd.elytratrails.network.GetAllRequestC2SPayload;
import dbrighthd.elytratrails.network.PlayerConfigC2SPayload;
import dbrighthd.elytratrails.network.RemoveFromStoreC2SPayload;
import dbrighthd.elytratrails.rendering.TrailSystem;
import dbrighthd.elytratrails.twirling.EaseTypes;
import me.shedaniel.clothconfig2.api.*;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;

import java.util.*;

import static dbrighthd.elytratrails.ElytraTrailsClient.getConfig;
import static dbrighthd.elytratrails.ElytraTrailsClient.refreshConfig;
import static dbrighthd.elytratrails.config.pack.TrailPackConfigManager.exportTrailPresetToDisk;
import static dbrighthd.elytratrails.config.pack.TrailPackConfigManager.withAlphaAndColor;
import static dbrighthd.elytratrails.handler.ParticleHandler.decodeParticle;
import static dbrighthd.elytratrails.handler.ParticleHandler.encodeParticle;
import static dbrighthd.elytratrails.network.ClientPlayerConfigStore.*;

/**
 * Config screen built using cloth config
 */
public class ConfigScreenBuilder {

    private static final ModConfig defaultModConfig = new ModConfig();
    private static final ClientConfig defaultConfig = defaultModConfig.clientPlayerConfig;

    public static Screen buildConfigScreen(Screen parent, ModConfig config) {
        decodeConfigColors(config.clientPlayerConfig);
        decodeConfigColors(config.otherPlayerConfig);


        TrailPackConfigManager.reloadDiskPresets();
        String presetDefault = "";
        config.Preset = presetDefault;
        config.PresetOthers = presetDefault;
        List<String> presetNames = new ArrayList<>(TrailPackConfigManager.getPresets().keySet());
        Collections.sort(presetNames);
        presetNames.addFirst(presetDefault);
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("text.elytratrails.title"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.general"));
        ConfigCategory elytra = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.elytra"));
        ConfigCategory server = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.server"));
        ConfigCategory others = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.others"));
        ConfigCategory twirling = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.twirling"));
        ConfigCategory particles = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.particles"));
        ConfigCategory presets = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.presets"));
        ConfigCategory keybinds = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.keybinds"));
        ConfigCategory debug = builder.getOrCreateCategory(Component.translatable("text.elytratrails.category.debug"));

        SubCategoryBuilder advanced = entryBuilder.startSubCategory(Component.translatable("text.elytratrails.category.elytra.advanced"));


        SubCategoryBuilder advancedOthers = entryBuilder.startSubCategory(Component.translatable("text.elytratrails.category.elytra.advancedOthers"));


        general.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.general.desc"))
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.enableAllTrails"), config.enableAllTrails)
                .setDefaultValue(defaultModConfig.enableAllTrails)
                .setTooltip(Component.translatable("text.elytratrails.option.enableAllTrails.@Tooltip"))
                .setSaveConsumer(newValue -> config.enableAllTrails = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.alwaysSnapTrail"), config.alwaysSnapTrail)
                .setDefaultValue(defaultModConfig.alwaysSnapTrail)
                .setTooltip(Component.translatable("text.elytratrails.option.alwaysSnapTrail.@Tooltip"))
                .setSaveConsumer(newValue -> config.alwaysSnapTrail = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.cameraDistanceFade"), config.tryNearTrailFade)
                .setDefaultValue(defaultModConfig.tryNearTrailFade)
                .setTooltip(Component.translatable("text.elytratrails.option.cameraDistanceFade.@Tooltip"))
                .setSaveConsumer(newValue -> config.tryNearTrailFade = newValue)
                .build());
        general.addEntry(entryBuilder.startIntField(Component.translatable("text.elytratrails.option.maxSamplePerSecond"), config.maxSamplePerSecond)
                .setDefaultValue(defaultModConfig.maxSamplePerSecond)
                .setTooltip(Component.translatable("text.elytratrails.option.maxSamplePerSecond.@Tooltip"))
                .setSaveConsumer(newValue -> config.maxSamplePerSecond = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.useSplines"), config.useSplines)
                .setDefaultValue(defaultModConfig.useSplines)
                .setTooltip(Component.translatable("text.elytratrails.option.useSplines.@Tooltip"))
                .setSaveConsumer(newValue -> config.useSplines = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.fadeFirstPersonTrail"), config.fadeFirstPersonTrail)
                .setDefaultValue(defaultModConfig.fadeFirstPersonTrail)
                .setTooltip(Component.translatable("text.elytratrails.option.fadeFirstPersonTrail.@Tooltip"))
                .setSaveConsumer(newValue -> config.fadeFirstPersonTrail = newValue)
                .build());
        general.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.firstPersonFadeTime"), config.firstPersonFadeTime)
                .setDefaultValue(defaultModConfig.firstPersonFadeTime)
                .setTooltip(Component.translatable("text.elytratrails.option.firstPersonFadeTime.@Tooltip"))
                .setSaveConsumer(newValue -> config.firstPersonFadeTime = newValue)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.applyWind"), config.applyWind)
                .setDefaultValue(defaultModConfig.applyWind)
                .setTooltip(Component.translatable("text.elytratrails.option.applyWind.@Tooltip"))
                .setSaveConsumer(newValue -> config.applyWind = newValue)
                .build());
        general.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.windScale"), config.windScale)
                .setDefaultValue(defaultModConfig.windScale)
                .setTooltip(Component.translatable("text.elytratrails.option.windScale.@Tooltip"))
                .setSaveConsumer(newValue -> config.windScale = newValue)
                .build());

        general.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.windSpeed"), config.windSpeed)
                .setDefaultValue(defaultModConfig.windSpeed)
                .setTooltip(Component.translatable("text.elytratrails.option.windSpeed.@Tooltip"))
                .setSaveConsumer(newValue -> config.windSpeed = newValue)
                .build());
        general.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.windTimeScale"), config.windTimeScale)
                .setDefaultValue(defaultModConfig.windTimeScale)
                .setTooltip(Component.translatable("text.elytratrails.option.windTimeScale.@Tooltip"))
                .setSaveConsumer(newValue -> config.windTimeScale = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.disableArrowCritParticles"), config.disableArrowCritParticles)
                .setDefaultValue(defaultModConfig.disableArrowCritParticles)
                .setTooltip(Component.translatable("text.elytratrails.option.disableArrowCritParticles.@Tooltip"))
                .setSaveConsumer(newValue -> config.disableArrowCritParticles = newValue)
                .build());
        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.arrowOvershoot"), config.arrowOvershoot)
                .setDefaultValue(defaultModConfig.arrowOvershoot)
                .setTooltip(Component.translatable("text.elytratrails.option.arrowOvershoot.@Tooltip"))
                .setSaveConsumer(newValue -> config.arrowOvershoot = newValue)
                .build());

        general.addEntry(entryBuilder.startEnumSelector(
                        Component.translatable("text.elytratrails.option.clearTrails"),
                        ModConfig.ClearTrails.class,
                        config.clearTrailsOption)
                .setTooltip(Component.translatable("text.elytratrails.option.clearTrails.@Tooltip"))
                .setSaveConsumer(newValue -> {
                    if (newValue == ModConfig.ClearTrails.CLEAR)
                        TrailSystem.getTrailManager().removeAllTrails();
                })
                .build());

        twirling.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.twirling.desc"))
                .build());
        twirling.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.enableTwirls"), config.enableTwirls)
                .setDefaultValue(defaultModConfig.enableTwirls)
                .setTooltip(Component.translatable("text.elytratrails.option.enableTwirls.@Tooltip"))
                .setSaveConsumer(newValue -> config.enableTwirls = newValue)
                .build());
        twirling.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.alwaysShowTrailDuringTwirl"), config.clientPlayerConfig.alwaysShowTrailDuringTwirl)
                .setDefaultValue(defaultConfig.alwaysShowTrailDuringTwirl)
                .setTooltip(Component.translatable("text.elytratrails.option.alwaysShowTrailDuringTwirl.@Tooltip"))
                .setSaveConsumer(newValue -> config.clientPlayerConfig.alwaysShowTrailDuringTwirl = newValue)
                .build());
        twirling.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.firstPersonTwirlCamera"), config.fishysStupidCameraRoll)
                .setDefaultValue(defaultModConfig.fishysStupidCameraRoll)
                .setTooltip(Component.translatable("text.elytratrails.option.firstPersonTwirlCamera.@Tooltip"))
                .setSaveConsumer(newValue -> config.fishysStupidCameraRoll = newValue)
                .build());
        twirling.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.thirdPersonTwirlCamera"), config.fishysStupidThirdPersonCameraRoll)
                .setDefaultValue(defaultModConfig.fishysStupidThirdPersonCameraRoll)
                .setTooltip(Component.translatable("text.elytratrails.option.thirdPersonTwirlCamera.@Tooltip"))
                .setSaveConsumer(newValue -> config.fishysStupidThirdPersonCameraRoll = newValue)
                .build());
        twirling.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.twirlTime1"), config.twirlOneTime)
                .setDefaultValue(defaultModConfig.twirlOneTime)
                .setTooltip(Component.translatable("text.elytratrails.option.twirlTime1.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlOneTime = newValue)
                .build());
        twirling.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.twirlTime2"), config.twirlTwoTime)
                .setDefaultValue(defaultModConfig.twirlTwoTime)
                .setTooltip(Component.translatable("text.elytratrails.option.twirlTime2.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlTwoTime = newValue)
                .build());

        twirling.addEntry(entryBuilder.startSelector(
                        Component.translatable("text.elytratrails.option.easeType1"),
                        EaseTypes.getTypes().toArray(),
                        config.twirlOneEaseType)
                .setDefaultValue(defaultModConfig.twirlOneEaseType)
                .setTooltip(Component.translatable("text.elytratrails.option.easeType1.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlOneEaseType = (String)newValue)
                .build());
        twirling.addEntry(entryBuilder.startSelector(
                        Component.translatable("text.elytratrails.option.easeType2"),
                        EaseTypes.getTypes().toArray(),
                        config.twirlTwoEaseType)
                .setDefaultValue(defaultModConfig.twirlTwoEaseType)
                .setTooltip(Component.translatable("text.elytratrails.option.easeType2.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlTwoEaseType = (String)newValue)
                .build());


        twirling.addEntry(entryBuilder.startEnumSelector(
                        Component.translatable("text.elytratrails.option.axis1"),
                        EaseTypes.AxisType.class,
                        config.twirlOneAxis)
                .setDefaultValue(defaultModConfig.twirlOneAxis)
                .setTooltip(Component.translatable("text.elytratrails.option.axis1.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlOneAxis = newValue)
                .build());
        twirling.addEntry(entryBuilder.startEnumSelector(
                        Component.translatable("text.elytratrails.option.axis2"),
                        EaseTypes.AxisType.class,
                        config.twirlTwoAxis)
                .setDefaultValue(defaultModConfig.twirlTwoAxis)
                .setTooltip(Component.translatable("text.elytratrails.option.axis2.@Tooltip"))
                .setSaveConsumer(newValue -> config.twirlTwoAxis = newValue)
                .build());

        keybinds.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.keybinds.desc"))
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_r_continuous_key"),
                        ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_ONE.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_ONE.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_r_continuous_key.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_ONE.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_l_continuous_key"),
                        ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_ONE.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_ONE.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_l_continuous_key.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_ONE.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_random_key"),
                        ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_ONE.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_ONE.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_random_key.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_ONE.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_r_continuous_key_two"),
                        ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_TWO.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_TWO.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_r_continuous_key_two.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_TWIRL_R_TWO.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_l_continuous_key_two"),
                        ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_TWO.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_TWO.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_l_continuous_key_two.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_TWIRL_L_TWO.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.twirl_random_key_two"),
                        ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_TWO.key
                )
                .setDefaultValue(ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_TWO.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.twirl_random_key_two.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.DO_A_LIL_ALTERNATING_TWIRL_TWO.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.toggle_trails_key"),
                        ElytraTrailsKeybind.TOGGLE_TRAILS.key
                )
                .setDefaultValue(ElytraTrailsKeybind.TOGGLE_TRAILS.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.toggle_trails_key.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.TOGGLE_TRAILS.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());
        keybinds.addEntry(entryBuilder.startKeyCodeField(
                        Component.translatable("text.elytratrails.option.open_settings_key"),
                        ElytraTrailsKeybind.OPEN_SETTINGS.key
                )
                .setDefaultValue(ElytraTrailsKeybind.OPEN_SETTINGS.getDefaultKey())
                .setTooltip(Component.translatable("text.elytratrails.option.open_settings_key.@Tooltip"))
                .setKeySaveConsumer(newKey -> {
                    ElytraTrailsKeybind.OPEN_SETTINGS.setKey(newKey);
                    KeyMapping.resetMapping();
                })
                .build());


        elytra.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.elytra.desc"))
                .build());

        addSharedTrailEntries(
                elytra,
                entryBuilder,
                config.clientPlayerConfig,
                advanced,
                ""
        );

        elytra.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.elytra.desc.export"))
                .build());

        elytra.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.export"), config.exportPreset)
                .setDefaultValue(defaultModConfig.exportPreset)
                .setTooltip(Component.translatable("text.elytratrails.option.export.@Tooltip"))
                .setSaveConsumer(newValue -> config.exportPreset = newValue)
                .build());

        elytra.addEntry(entryBuilder.startStrField(Component.translatable("text.elytratrails.option.exportPresetName"), config.exportPresetName)
                .setDefaultValue(defaultModConfig.exportPresetName)
                .setTooltip(Component.translatable("text.elytratrails.option.exportPresetName.@Tooltip"))
                .setSaveConsumer(newValue -> config.exportPresetName = newValue)
                .build());


        server.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.server.desc"))
                .build());
        server.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.syncWithServer"), config.syncWithServer)
                .setDefaultValue(defaultModConfig.syncWithServer)
                .setTooltip(Component.translatable("text.elytratrails.option.syncWithServer.@Tooltip"))
                .setSaveConsumer(newValue -> config.syncWithServer = newValue)
                .build());
        server.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.shareTrail"), config.shareTrail)
                .setDefaultValue(defaultModConfig.shareTrail)
                .setTooltip(Component.translatable("text.elytratrails.option.shareTrail.@Tooltip[0]"), Component.translatable("text.elytratrails.option.shareTrail.@Tooltip[1]"))
                .setSaveConsumer(newValue -> config.shareTrail = newValue)
                .build());
        server.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.showTrailToOtherPlayers"), config.showTrailToOtherPlayers)
                .setDefaultValue(defaultModConfig.showTrailToOtherPlayers)
                .setTooltip(Component.translatable("text.elytratrails.option.showTrailToOtherPlayers.@Tooltip"))
                .setSaveConsumer(newValue -> config.showTrailToOtherPlayers = newValue)
                .build());
        server.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.maxOnlineWidth"), config.maxOnlineWidth)
                .setDefaultValue(defaultModConfig.maxOnlineWidth)
                .setTooltip(Component.translatable("text.elytratrails.option.maxOnlineWidth.@Tooltip"))
                .setSaveConsumer(newValue -> config.maxOnlineWidth = newValue)
                .build());
        server.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.maxOnlineLifetime"), config.maxOnlineLifetime)
                .setDefaultValue(defaultModConfig.maxOnlineLifetime)
                .setTooltip(Component.translatable("text.elytratrails.option.maxOnlineLifetime.@Tooltip"))
                .setSaveConsumer(newValue -> config.maxOnlineLifetime = newValue)
                .build());

        others.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.others.desc"))
                .build());

        others.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.useSameDefaultsforOthers"), config.useSameDefaultsForOthers)
                .setDefaultValue(defaultModConfig.useSameDefaultsForOthers)
                .setTooltip(Component.translatable("text.elytratrails.option.useSameDefaultsforOthers.@Tooltip"))
                .setSaveConsumer(newValue -> config.useSameDefaultsForOthers = newValue)
                .build());

        addSharedTrailEntries(
                others,
                entryBuilder,
                config.otherPlayerConfig,
                advancedOthers,
                "OthersDefault"
        );



        String encodedParticle = encodeParticle(config.particle);
        HolderLookup.Provider lookup = VanillaRegistries.createWorldLookup();
        particles.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.particles.desc"))
                .build());
        particles.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.enableParticles"), config.enableParticles)
                .setDefaultValue(defaultModConfig.enableParticles)
                .setTooltip(Component.translatable("text.elytratrails.option.enableParticles.@Tooltip"))
                .setSaveConsumer(newValue -> config.enableParticles = newValue)
                .build());
        particles.addEntry(entryBuilder.startStrField(Component.translatable("text.elytratrails.option.particle"), encodedParticle)
                .setErrorSupplier(s -> {
                    try {
                        ParticleOptions ignored = ParticleArgument.readParticle(new StringReader(s), lookup);
                        return Optional.empty();
                    } catch (CommandSyntaxException exception) {
                        return Optional.of(Component.translatable(exception.getLocalizedMessage()));
                    }
                })
                .setDefaultValue(encodedParticle)
                .setTooltip(Component.translatable("text.elytratrails.option.particle.@Tooltip"))
                .setSaveConsumer(newValue -> config.particle = decodeParticle(newValue))
                .build());

        particles.addEntry(entryBuilder.startIntField(Component.translatable("text.elytratrails.option.particleSpawnsPerTick"), config.particleSpawnsPerTick)
                .setDefaultValue(defaultModConfig.particleSpawnsPerTick)
                .setTooltip(Component.translatable("text.elytratrails.option.particleSpawnsPerTick.@Tooltip"))
                .setSaveConsumer(newValue -> config.particleSpawnsPerTick = newValue)
                .build());
        particles.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.particlesBlockRadius"), config.particlesBlockRadius)
                .setDefaultValue(defaultModConfig.particlesBlockRadius)
                .setTooltip(Component.translatable("text.elytratrails.option.particlesBlockRadius.@Tooltip"))
                .setSaveConsumer(newValue -> config.particlesBlockRadius = newValue)
                .build());
        particles.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.particlesVelocityAhead"), config.particlesVelocityAhead)
                .setDefaultValue(defaultModConfig.particlesVelocityAhead)
                .setTooltip(Component.translatable("text.elytratrails.option.particlesVelocityAhead.@Tooltip"))
                .setSaveConsumer(newValue -> config.particlesVelocityAhead = newValue)
                .build());
        particles.addEntry(entryBuilder.startDoubleField(Component.translatable("text.elytratrails.option.particlesVelocityBackwards"), config.particlesVelocityBackwards)
                .setDefaultValue(defaultModConfig.particlesVelocityBackwards)
                .setTooltip(Component.translatable("text.elytratrails.option.particlesVelocityBackwards.@Tooltip"))
                .setSaveConsumer(newValue -> config.particlesVelocityBackwards = newValue)
                .build());

        presets.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.presets.desc"))
                .build());
        presets.addEntry(
                entryBuilder.startDropdownMenu(
                                Component.translatable("text.elytratrails.option.Preset"),
                                config.Preset,
                                s -> s,
                                Component::nullToEmpty
                        )
                        .setSelections(presetNames)
                        .setDefaultValue(presetDefault)
                        .setTooltip(Component.translatable("text.elytratrails.option.Preset.@Tooltip"))
                        .setSaveConsumer(newValue -> config.Preset = newValue)
                        .build()
        );
        presets.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.presets.desc.others"))
                .build());
        presets.addEntry(
                entryBuilder.startDropdownMenu(
                                Component.translatable("text.elytratrails.option.PresetOthers"),
                                config.PresetOthers,
                                s -> s,
                                Component::nullToEmpty
                        )
                        .setSelections(presetNames)
                        .setDefaultValue(presetDefault)
                        .setTooltip(Component.translatable("text.elytratrails.option.PresetOthers.@Tooltip"))
                        .setSaveConsumer(newValue -> config.PresetOthers = newValue)
                        .build()
        );

        debug.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.debug.desc"))
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.simplifyLighting"), config.simplifyLighting)
                .setDefaultValue(defaultModConfig.simplifyLighting)
                .setTooltip(Component.translatable("text.elytratrails.option.simplifyLighting.@Tooltip"))
                .setSaveConsumer(newValue -> config.simplifyLighting = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.useVanillaRendertypes"), config.useVanillaRendertypes)
                .setDefaultValue(defaultModConfig.useVanillaRendertypes)
                .setTooltip(Component.translatable("text.elytratrails.option.useVanillaRendertypes.@Tooltip"))
                .setSaveConsumer(newValue -> config.useVanillaRendertypes = newValue)
                .requireRestart()
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.firstFourLinear"), config.firstFourLinear)
                .setDefaultValue(defaultModConfig.firstFourLinear)
                .setTooltip(Component.translatable("text.elytratrails.option.firstFourLinear.@Tooltip"))
                .setSaveConsumer(newValue -> config.firstFourLinear = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.fixFallFlyingCrouchBug"), config.fixFallFlyingCrouchBug)
                .setDefaultValue(defaultModConfig.fixFallFlyingCrouchBug)
                .setTooltip(Component.translatable("text.elytratrails.option.fixFallFlyingCrouchBug.@Tooltip"))
                .setSaveConsumer(newValue -> config.fixFallFlyingCrouchBug = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.disableFallFlyingCrouching"), config.disableFallFlyingCrouching)
                .setDefaultValue(defaultModConfig.disableFallFlyingCrouching)
                .setTooltip(Component.translatable("text.elytratrails.option.disableFallFlyingCrouching.@Tooltip"))
                .setSaveConsumer(newValue -> config.disableFallFlyingCrouching = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.debugRender"), config.debugRender)
                .setDefaultValue(defaultModConfig.debugRender)
                .setTooltip(Component.translatable("text.elytratrails.option.debugRender.@Tooltip"))
                .setSaveConsumer(newValue -> config.debugRender = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.hideTrailDuringDebugRender"), config.hideTrailDuringDebugRender)
                .setDefaultValue(defaultModConfig.hideTrailDuringDebugRender)
                .setTooltip(Component.translatable("text.elytratrails.option.hideTrailDuringDebugRender.@Tooltip"))
                .setSaveConsumer(newValue -> config.hideTrailDuringDebugRender = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.resourcePackOverride"), config.resourcePackOverride)
                .setDefaultValue(defaultModConfig.resourcePackOverride)
                .setTooltip(Component.translatable("text.elytratrails.option.resourcePackOverride.@Tooltip"))
                .setSaveConsumer(newValue -> config.resourcePackOverride = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.emfSupport"), config.emfSupport)
                .setDefaultValue(defaultModConfig.emfSupport)
                .setTooltip(Component.translatable("text.elytratrails.option.emfSupport.@Tooltip"))
                .setSaveConsumer(newValue -> config.emfSupport = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.extendedEmfSupport"), config.extendedEmfSupport)
                .setDefaultValue(defaultModConfig.extendedEmfSupport)
                .setTooltip(Component.translatable("text.elytratrails.option.extendedEmfSupport.@Tooltip"))
                .setSaveConsumer(newValue -> config.extendedEmfSupport = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.tryWithoutEmf"), config.tryWithoutEmf)
                .setDefaultValue(defaultModConfig.tryWithoutEmf)
                .setTooltip(Component.translatable("text.elytratrails.option.tryWithoutEmf.@Tooltip"))
                .setSaveConsumer(newValue -> config.tryWithoutEmf = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.logTrails"), config.logTrails)
                .setDefaultValue(defaultModConfig.logTrails)
                .setTooltip(Component.translatable("text.elytratrails.option.logTrails.@Tooltip"))
                .setSaveConsumer(newValue -> config.logTrails = newValue)
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.shaderOverride"), config.alwaysGlowWhenShaderTranslucent)
                .setDefaultValue(defaultModConfig.alwaysGlowWhenShaderTranslucent)
                .setTooltip(Component.translatable("text.elytratrails.option.shaderOverride.@Tooltip"))
                .setSaveConsumer(newValue -> config.alwaysGlowWhenShaderTranslucent = newValue)
                .requireRestart()
                .build());
        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.elytratrails.option.skipLengthCheck"), config.skipLengthCheck)
                .setDefaultValue(defaultModConfig.skipLengthCheck)
                .setTooltip(Component.translatable("text.elytratrails.option.skipLengthCheck.@Tooltip"))
                .setSaveConsumer(newValue -> config.skipLengthCheck = newValue)
                .build());

        builder.setSavingRunnable(() -> {
            encodeConfigColors(config.clientPlayerConfig);
            encodeConfigColors(config.otherPlayerConfig);
            Minecraft.getInstance().options.save();
            exportPreset(config);
            applyPresetsToConfig(config);
            refreshConfig();
            ConfigManager.save();
            var mc = Minecraft.getInstance();
            refreshLocalConfigs();
            if (mc.getConnection() != null && mc.player != null && mc.level != null) {
                TrailSystem.getTrailManager().stopTrail(mc.player.getId());
                TrailSystem.getWingtipSampler().removeAllEmfCache();

                if (getConfig().shareTrail || !getConfig().showTrailToOtherPlayers) {
                    ClientPlayNetworking.send(new PlayerConfigC2SPayload(getLocalPlayerConfigToSend().toTag()));
                } else {
                    ClientPlayNetworking.send(new RemoveFromStoreC2SPayload());
                }
                if (!getConfig().syncWithServer) {
                    CLIENT_PLAYER_CONFIGS.clear();
                } else if (CLIENT_PLAYER_CONFIGS.isEmpty()) {
                    ClientPlayNetworking.send(new GetAllRequestC2SPayload());
                }
            }
        });
        return builder.build();
    }

    private static void exportPreset(ModConfig config) {
        if (config.exportPreset) {
            exportTrailPresetToDisk(config.exportPresetName, config);
        }
        config.exportPresetName = "";
        config.exportPreset = false;
    }

    private static int encodeColor(int alpha, int color) {
        return withAlphaAndColor(alpha, color);
    }

    private static int decodeColors(int color) {
        return TrailPackConfigManager.getColorRgb(color);
    }

    private static int decodeAlpha(int color) {
        return TrailPackConfigManager.getAlpha(color);
    }

    private static void applyPresetsToConfig(ModConfig config) {

        if (!config.PresetOthers.isEmpty()) {
            TrailPackConfigManager.applyPreset(false, config.PresetOthers, config);
            decodeConfigColors(config.otherPlayerConfig);
        }
        if (!config.Preset.isEmpty()) {
            TrailPackConfigManager.applyPreset(true, config.Preset, config);
            decodeConfigColors(config.clientPlayerConfig);
        }
        config.Preset = "";
        config.PresetOthers = "";
    }

    private static void decodeConfigColors(ClientConfig config) {
        config.justColor = decodeColors(config.color);
        config.justAlpha = decodeAlpha(config.color);
        config.justColorRight = decodeColors(config.colorRight);
        config.justAlphaRight = decodeAlpha(config.colorRight);
    }

    private static void encodeConfigColors(ClientConfig config) {
        config.color = encodeColor(config.justAlpha, config.justColor);
        config.colorRight = encodeColor(config.justAlphaRight, config.justColorRight);
    }

    private static void addSharedTrailEntries(
            ConfigCategory category,
            ConfigEntryBuilder entryBuilder,
            ClientConfig targetConfig,
            SubCategoryBuilder advancedOptions,
            String suffix
    ) {

        category.addEntry(entryBuilder.startBooleanToggle(option("enableTrail", suffix), targetConfig.enableTrail)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.enableTrail)
                .setTooltip(tooltip("enableTrail", suffix))
                .setSaveConsumer(newValue -> targetConfig.enableTrail = newValue)
                .build());

        category.addEntry(entryBuilder.startBooleanToggle(option("translucentTrails", suffix), targetConfig.translucentTrails)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.translucentTrails)
                .setTooltip(tooltip("translucentTrails", suffix))
                .setSaveConsumer(newValue -> targetConfig.translucentTrails = newValue)
                .build());

        category.addEntry(entryBuilder.startBooleanToggle(option("glowingTrails", suffix), targetConfig.glowingTrails)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.glowingTrails)
                .setTooltip(tooltip("glowingTrails", suffix))
                .setSaveConsumer(newValue -> targetConfig.glowingTrails = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("wireframeTrails", suffix), targetConfig.wireframeTrails)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.wireframeTrails)
                .setTooltip(tooltip("wireframeTrails", suffix))
                .setRequirement(() -> !getConfig().useVanillaRendertypes)
                .setSaveConsumer(newValue -> targetConfig.wireframeTrails = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("trailMovesWithElytraAngle", suffix), targetConfig.trailMovesWithElytraAngle)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.trailMovesWithElytraAngle)
                .setTooltip(tooltip("trailMovesWithElytraAngle", suffix))
                .setSaveConsumer(newValue -> targetConfig.trailMovesWithElytraAngle = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("trailMovesWithAngleOfAttack", suffix), targetConfig.trailMovesWithAngleOfAttack)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.trailMovesWithAngleOfAttack)
                .setTooltip(tooltip("trailMovesWithAngleOfAttack", suffix))
                .setSaveConsumer(newValue -> targetConfig.trailMovesWithAngleOfAttack = newValue)
                .build());
        advancedOptions.add(entryBuilder.startDoubleField(option("wingtipVerticalPosition", suffix), targetConfig.wingtipVerticalPosition)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.wingtipVerticalPosition)
                .setTooltip(tooltip("wingtipVerticalPosition", suffix))
                .setSaveConsumer(newValue -> targetConfig.wingtipVerticalPosition = newValue)
                .build());
        advancedOptions.add(entryBuilder.startDoubleField(option("wingtipHorizontalPosition", suffix), targetConfig.wingtipHorizontalPosition)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.wingtipHorizontalPosition)
                .setTooltip(tooltip("wingtipHorizontalPosition", suffix))
                .setSaveConsumer(newValue -> targetConfig.wingtipHorizontalPosition = newValue)
                .build());
        advancedOptions.add(entryBuilder.startDoubleField(option("wingtipDepthPosition", suffix), targetConfig.wingtipDepthPosition)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.wingtipDepthPosition)
                .setTooltip(tooltip("wingtipDepthPosition", suffix))
                .setSaveConsumer(newValue -> targetConfig.wingtipDepthPosition = newValue)
                .build());
        category.addEntry(entryBuilder.startDoubleField(option("width", suffix), targetConfig.maxWidth)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.maxWidth)
                .setTooltip(tooltip("width", suffix))
                .setSaveConsumer(newValue -> targetConfig.maxWidth = newValue)
                .build());

        category.addEntry(entryBuilder.startBooleanToggle(option("enableRandomWidth", suffix), targetConfig.enableRandomWidth)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.enableRandomWidth)
                .setTooltip(tooltip("enableRandomWidth", suffix))
                .setSaveConsumer(newValue -> targetConfig.enableRandomWidth = newValue)
                .build());
        category.addEntry(entryBuilder.startDoubleField(option("trailLifetime", suffix), targetConfig.trailLifetime)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.trailLifetime)
                .setTooltip(tooltip("trailLifetime", suffix))
                .setSaveConsumer(newValue -> targetConfig.trailLifetime = newValue)
                .build());

        category.addEntry(entryBuilder.startBooleanToggle(option("speedDependentTrail", suffix), targetConfig.speedDependentTrail)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.speedDependentTrail)
                .setTooltip(tooltip("speedDependentTrail", suffix))
                .setSaveConsumer(newValue -> targetConfig.speedDependentTrail = newValue)
                .build());

        category.addEntry(entryBuilder.startDoubleField(option("trailMinSpeed", suffix), targetConfig.trailMinSpeed)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.trailMinSpeed)
                .setTooltip(tooltip("trailMinSpeed", suffix))
                .setSaveConsumer(newValue -> targetConfig.trailMinSpeed = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("startRampDistance", suffix), targetConfig.startRampDistance)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.startRampDistance)
                .setTooltip(tooltip("startRampDistance", suffix))
                .setSaveConsumer(newValue -> targetConfig.startRampDistance = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("endRampDistance", suffix), targetConfig.endRampDistance)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.endRampDistance)
                .setTooltip(tooltip("endRampDistance", suffix))
                .setSaveConsumer(newValue -> targetConfig.endRampDistance = newValue)
                .build());
        category.addEntry(entryBuilder.startStrField(option("prideTrail", suffix), targetConfig.prideTrail)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.prideTrail)
                .setTooltip(tooltip("prideTrail", suffix))
                .setSaveConsumer(newValue -> targetConfig.prideTrail = newValue)
                .build());

        category.addEntry(entryBuilder.startStrField(option("prideTrailRight", suffix), targetConfig.prideTrailRight)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.prideTrailRight)
                .setTooltip(tooltip("prideTrailRight", suffix))
                .setSaveConsumer(newValue -> targetConfig.prideTrailRight = newValue)
                .build());
        category.addEntry(entryBuilder.startColorField(option("color", suffix), targetConfig.justColor)
                .setDefaultValue(0xFFFFFF)
                .setTooltip(tooltip("color", suffix))
                .setSaveConsumer(newValue -> targetConfig.justColor = newValue)
                .build());

        category.addEntry(entryBuilder.startIntField(option("alpha", suffix), targetConfig.justAlpha)
                .setDefaultValue(255)
                .setTooltip(tooltip("alpha", suffix))
                .setSaveConsumer(newValue -> targetConfig.justAlpha = newValue)
                .build());

        category.addEntry(entryBuilder.startBooleanToggle(option("useColorBoth", suffix), targetConfig.useColorBoth)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.useColorBoth)
                .setTooltip(tooltip("useColorBoth", suffix))
                .setSaveConsumer(newValue -> targetConfig.useColorBoth = newValue)
                .build());

        category.addEntry(entryBuilder.startColorField(option("colorRight", suffix), targetConfig.justColorRight)
                .setDefaultValue(0xFFFFFF)
                .setTooltip(tooltip("colorRight", suffix))
                .setSaveConsumer(newValue -> targetConfig.justColorRight = newValue)
                .build());

        category.addEntry(entryBuilder.startIntField(option("alphaRight", suffix), targetConfig.justAlphaRight)
                .setDefaultValue(255)
                .setTooltip(tooltip("alphaRight", suffix))
                .setSaveConsumer(newValue -> targetConfig.justAlphaRight = newValue)
                .build());
        category.addEntry(entryBuilder.startBooleanToggle(option("edgeFade", suffix), targetConfig.edgeFade)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.edgeFade)
                .setTooltip(tooltip("edgeFade", suffix))
                .setSaveConsumer(newValue -> targetConfig.edgeFade = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("randomWidthVariation", suffix), targetConfig.randomWidthVariation)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.randomWidthVariation)
                .setTooltip(tooltip("randomWidthVariation", suffix))
                .setSaveConsumer(newValue -> targetConfig.randomWidthVariation = newValue)
                .build());


        advancedOptions.add(entryBuilder.startBooleanToggle(option("fadeStart", suffix), targetConfig.fadeStart)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.fadeStart)
                .setTooltip(tooltip("fadeStart", suffix))
                .setSaveConsumer(newValue -> targetConfig.fadeStart = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("fadeStartDistance", suffix), targetConfig.fadeStartDistance)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.fadeStartDistance)
                .setTooltip(tooltip("fadeStartDistance", suffix))
                .setSaveConsumer(newValue -> targetConfig.fadeStartDistance = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("endDistanceFade", suffix), targetConfig.endDistanceFade)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.endDistanceFade)
                .setTooltip(tooltip("endDistanceFade", suffix))
                .setSaveConsumer(newValue -> targetConfig.endDistanceFade = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("endDistanceFadeAmount", suffix), targetConfig.endDistanceFadeAmount)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.endDistanceFadeAmount)
                .setTooltip(tooltip("endDistanceFadeAmount", suffix))
                .setSaveConsumer(newValue -> targetConfig.endDistanceFadeAmount = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("lifeTimeFade", suffix), targetConfig.lifeTimeFade)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.lifeTimeFade)
                .setTooltip(tooltip("lifeTimeFade", suffix))
                .setSaveConsumer(newValue -> targetConfig.lifeTimeFade = newValue)
                .build());


        advancedOptions.add(entryBuilder.startBooleanToggle(option("increaseWidthOverTime", suffix), targetConfig.increaseWidthOverTime)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.increaseWidthOverTime)
                .setTooltip(tooltip("increaseWidthOverTime", suffix))
                .setSaveConsumer(newValue -> targetConfig.increaseWidthOverTime = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("startingWidthMultiplier", suffix), targetConfig.startingWidthMultiplier)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.startingWidthMultiplier)
                .setTooltip(tooltip("startingWidthMultiplier", suffix))
                .setSaveConsumer(newValue -> targetConfig.startingWidthMultiplier = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("endingWidthMultiplier", suffix), targetConfig.endingWidthMultiplier)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.endingWidthMultiplier)
                .setTooltip(tooltip("endingWidthMultiplier", suffix))
                .setSaveConsumer(newValue -> targetConfig.endingWidthMultiplier = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("distanceTillTrailStart", suffix), targetConfig.distanceTillTrailStart)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.distanceTillTrailStart)
                .setTooltip(tooltip("distanceTillTrailStart", suffix))
                .setSaveConsumer(newValue -> targetConfig.distanceTillTrailStart = newValue)
                .build());
        advancedOptions.add(entryBuilder.startDoubleField(option("distanceTillTrailEnd", suffix), targetConfig.distanceTillTrailEnd)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.distanceTillTrailEnd)
                .setTooltip(tooltip("distanceTillTrailEnd", suffix))
                .setSaveConsumer(newValue -> targetConfig.distanceTillTrailEnd = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("speedBasedAlpha", suffix), targetConfig.speedBasedAlpha)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.speedBasedAlpha)
                .setTooltip(tooltip("speedBasedAlpha", suffix))
                .setSaveConsumer(newValue -> targetConfig.speedBasedAlpha = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("minAlphaSpeed", suffix), targetConfig.minAlphaSpeed)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.minAlphaSpeed)
                .setTooltip(tooltip("minAlphaSpeed", suffix))
                .setSaveConsumer(newValue -> targetConfig.minAlphaSpeed = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("maxAlphaSpeed", suffix), targetConfig.maxAlphaSpeed)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.maxAlphaSpeed)
                .setTooltip(tooltip("maxAlphaSpeed", suffix))
                .setSaveConsumer(newValue -> targetConfig.maxAlphaSpeed = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("speedBasedWidth", suffix), targetConfig.speedBasedWidth)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.speedBasedWidth)
                .setTooltip(tooltip("speedBasedWidth", suffix))
                .setSaveConsumer(newValue -> targetConfig.speedBasedWidth = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("minWidthSpeed", suffix), targetConfig.minWidthSpeed)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.minWidthSpeed)
                .setTooltip(tooltip("minWidthSpeed", suffix))
                .setSaveConsumer(newValue -> targetConfig.minWidthSpeed = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("maxWidthSpeed", suffix), targetConfig.maxWidthSpeed)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.maxWidthSpeed)
                .setTooltip(tooltip("maxWidthSpeed", suffix))
                .setSaveConsumer(newValue -> targetConfig.maxWidthSpeed = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("aoaBasedAlpha", suffix), targetConfig.aoaBasedAlpha)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.aoaBasedAlpha)
                .setTooltip(tooltip("aoaBasedAlpha", suffix))
                .setSaveConsumer(newValue -> targetConfig.aoaBasedAlpha = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("minAlphaAOA", suffix), targetConfig.minAlphaAOA)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.minAlphaAOA)
                .setTooltip(tooltip("minAlphaAOA", suffix))
                .setSaveConsumer(newValue -> targetConfig.minAlphaAOA = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("maxAlphaAOA", suffix), targetConfig.maxAlphaAOA)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.maxAlphaAOA)
                .setTooltip(tooltip("maxAlphaAOA", suffix))
                .setSaveConsumer(newValue -> targetConfig.maxAlphaAOA = newValue)
                .build());

        advancedOptions.add(entryBuilder.startBooleanToggle(option("aoaBasedWidth", suffix), targetConfig.aoaBasedWidth)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.aoaBasedWidth)
                .setTooltip(tooltip("aoaBasedWidth", suffix))
                .setSaveConsumer(newValue -> targetConfig.aoaBasedWidth = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("minWidthAOA", suffix), targetConfig.minWidthAOA)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.minWidthAOA)
                .setTooltip(tooltip("minWidthAOA", suffix))
                .setSaveConsumer(newValue -> targetConfig.minWidthAOA = newValue)
                .build());

        advancedOptions.add(entryBuilder.startDoubleField(option("maxWidthAOA", suffix), targetConfig.maxWidthAOA)
                .setDefaultValue(ConfigScreenBuilder.defaultConfig.maxWidthAOA)
                .setTooltip(tooltip("maxWidthAOA", suffix))
                .setSaveConsumer(newValue -> targetConfig.maxWidthAOA = newValue)
                .build());

        category.addEntry(entryBuilder.startTextDescription(
                        Component.translatable("text.elytratrails.category.advanced"))
                .build());
        category.addEntry(advancedOptions.build());
    }

    private static Component option(String baseKey, String suffix) {
        return Component.translatable("text.elytratrails.option." + baseKey + suffix);
    }

    private static Component tooltip(String baseKey, String suffix) {
        return Component.translatable("text.elytratrails.option." + baseKey + suffix + ".@Tooltip");
    }
}
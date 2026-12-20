package dbrighthd.elytratrails.config.pack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dbrighthd.elytratrails.network.PlayerConfig;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import static dbrighthd.elytratrails.config.pack.TrailPackConfigManager.parseHexColor;

/**
 * TrailOverrides store a json object that can have any or none of the properties in ResolvedTrailSettings, or ResolvedSampleSettings.
 * these exists to have stuff override eachother
 * useful for presets and also resource packs.
 */
public record TrailOverrides(JsonObject values) {
    public TrailOverrides(@Nullable JsonObject values) {
        this.values = values == null ? new JsonObject() : values.deepCopy();
    }

    /**
     * I know reflection is slow but i kept forgetting to add stuff from PlayerConfig to every single usage of TrailOverrides so this was easier for expandablity
     */
    public static TrailOverrides fromBase(PlayerConfig baseConfig) {
        JsonObject json = new JsonObject();

        try {
            for (java.lang.reflect.RecordComponent component : PlayerConfig.class.getRecordComponents()) {
                String name = component.getName();
                Object value = component.getAccessor().invoke(baseConfig);
                switch (value) {
                    case Boolean b -> json.addProperty(name, b);
                    case Number n -> json.addProperty(name, n);
                    case Character c -> json.addProperty(name, c);
                    case String s -> json.addProperty(name, s);
                    case Enum<?> e -> json.addProperty(name, e.name());
                    case null, default -> {
                    }
                }

            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to copy PlayerConfig into TrailOverrides", e);
        }

        return new TrailOverrides(json);
    }
    public static TrailOverrides fromBaseResolvedTrailSettings(ResolvedTrailSettings baseConfig) {
        JsonObject json = new JsonObject();

        try {
            for (java.lang.reflect.RecordComponent component : ResolvedTrailSettings.class.getRecordComponents()) {
                String name = component.getName();
                Object value = component.getAccessor().invoke(baseConfig);
                switch (value) {
                    case Boolean b -> json.addProperty(name, b);
                    case Number n -> json.addProperty(name, n);
                    case Character c -> json.addProperty(name, c);
                    case String s -> json.addProperty(name, s);
                    case Enum<?> e -> json.addProperty(name, e.name());
                    case null, default -> {
                    }
                }

            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to copy PlayerConfig into TrailOverrides", e);
        }

        return new TrailOverrides(json);
    }

    public static TrailOverrides fromBaseSampleSettings(ResolvedSampleSettings baseConfig) {
        JsonObject json = new JsonObject();

        try {
            for (java.lang.reflect.RecordComponent component : ResolvedSampleSettings.class.getRecordComponents()) {
                String name = component.getName();
                Object value = component.getAccessor().invoke(baseConfig);
                switch (value) {
                    case Boolean b -> json.addProperty(name, b);
                    case Number n -> json.addProperty(name, n);
                    case Character c -> json.addProperty(name, c);
                    case String s -> json.addProperty(name, s);
                    case Enum<?> e -> json.addProperty(name, e.name());
                    case null, default -> {
                    }
                }

            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to copy PlayerConfig into TrailOverrides", e);
        }

        return new TrailOverrides(json);
    }

    @SuppressWarnings("unused")
    public static JsonObject getBaseJson()
    {
        return getBase().values();
    }

    public static TrailOverrides getBase()
    {
        return TrailOverrides.fromBaseResolvedTrailSettings(ResolvedTrailSettings.defaults(true)).with(fromBaseSampleSettings(ResolvedSampleSettings.defaults()));
    }

    public static @Nullable TrailOverrides fromJson(@Nullable JsonObject json) {
        if (json == null) return null;
        return new TrailOverrides(json);
    }

    @SuppressWarnings("unused")
    public boolean has(String key) {
        return values.has(key);
    }

    public Boolean getBoolean(String key) {
        if (!values.has(key) || !values.get(key).isJsonPrimitive() || !values.get(key).getAsJsonPrimitive().isBoolean()) {
            return false;
        }
        return values.get(key).getAsBoolean();
    }

    public Double getDouble(String key) {
        if (!values.has(key) || !values.get(key).isJsonPrimitive() || !values.get(key).getAsJsonPrimitive().isNumber()) {
            return 0.0;
        }
        return values.get(key).getAsDouble();
    }

    public @Nullable String getString(String key) {
        if (!values.has(key) || !values.get(key).isJsonPrimitive() || !values.get(key).getAsJsonPrimitive().isString()) {
            return "";
        }
        return values.get(key).getAsString();
    }

    @Override
    public JsonObject values() {
        return values.deepCopy();
    }

    public boolean isEmpty() {
        return values.entrySet().isEmpty();
    }

    public TrailOverrides with(@Nullable TrailOverrides other) {
        if (other == null) return this;

        JsonObject merged = this.values.deepCopy();
        JsonObject otherValues = other.values;
        for (String key : otherValues.keySet()) {
            merged.add(key, otherValues.get(key));
        }
        return new TrailOverrides(merged);
    }

    public ResolvedTrailSettings resolvedTrailSettings(boolean isLeftWing) {
        return resolvedTrailSettings(isLeftWing, null);
    }

    public ResolvedTrailSettings resolvedTrailSettings(boolean isLeftWing, @Nullable Supplier<@Nullable String> textureVariant) {
        return new ResolvedTrailSettings(
                getBoolean("enableTrail"),
                getBoolean("enableRandomWidth"),
                getBoolean("speedDependentTrail"),
                getDouble("maxWidth"),
                getDouble("trailLifetime"),
                getDouble("trailMinSpeed"),
                getDouble("startRampDistance"),
                getDouble("endRampDistance"),
                getDouble("randomWidthVariation"),
                getTrailColor(isLeftWing, textureVariant),
                getTexture(isLeftWing),
                getBoolean("fadeStart"),
                getDouble("fadeStartDistance"),
                getBoolean("lifeTimeFade"),
                getBoolean("glowingTrails"),
                getBoolean("translucentTrails"),
                getBoolean("wireframeTrails"),
                getBoolean("alwaysShowTrailDuringTwirl"),
                getBoolean("increaseWidthOverTime"),
                getDouble("startingWidthMultiplier"),
                getDouble("endingWidthMultiplier"),
                getDouble("distanceTillTrailStart"),
                getBoolean("endDistanceFade"),
                getDouble("endDistanceFadeAmount"),
                getBoolean("speedBasedAlpha"),
                getDouble("minAlphaSpeed"),
                getDouble("maxAlphaSpeed"),
                getBoolean("speedBasedWidth"),
                getDouble("minWidthSpeed"),
                getDouble("maxWidthSpeed"),
                getDouble("distanceTillTrailEnd"),
                getBoolean("aoaBasedAlpha"),
                getDouble("minAlphaAOA"),
                getDouble("maxAlphaAOA"),
                getBoolean("aoaBasedWidth"),
                getDouble("minWidthAOA"),
                getDouble("maxWidthAOA"),
                getBoolean("edgeFade")
        );
    }

    public ResolvedSampleSettings resolvedSampleSettings() {
        return new ResolvedSampleSettings(
                getBoolean("useWithoutEmf"),
                getBoolean("speedDependentTrail"),
                getDouble("trailMinSpeed"),
                getDouble("xOffset"),
                getDouble("yOffset"),
                getDouble("zOffset"),
                getDouble("xOffsetPostBillboard"),
                getDouble("yOffsetPostBillboard"),
                getDouble("zOffsetPostBillboard"),
                getBoolean("billBoarded"),
                getBoolean("useColorOverride"));
    }

    private int resolveColorValue(JsonElement value) {
        if (value instanceof JsonPrimitive primitive) {
            if (primitive.isNumber()) return value.getAsInt();
            if (primitive.isString()) return parseHexColor(value.getAsString());
        }
        return -1; //white
    }

    private int resolveColor(String key) {
        return resolveColorValue(values.get(key));
    }

    private String getTexture(boolean isLeftWing) {
        String prideTrailRight = getString("prideTrailRight");
        if (!isLeftWing && (!(prideTrailRight == null || prideTrailRight.isEmpty()))) {
            return prideTrailRight;
        }
        return getString("prideTrail");
    }

    private int getTrailColor(boolean isLeftWing, @Nullable Supplier<@Nullable String> textureVariant) {
        if (textureVariant == null || !(values.get("colors") instanceof JsonObject colorsJson)) {
            return getDefaultTrailColor(isLeftWing);
        }

        var variant = textureVariant.get();
        if (variant == null) {
            return getDefaultTrailColor(isLeftWing);
        }

        var color = colorsJson.get(variant);
        if (color == null) {
            return getDefaultTrailColor(isLeftWing);
        }

        return resolveColorValue(color);
    }

    private int getDefaultTrailColor(boolean isLeftWing) {
        return getBoolean("useColorBoth")
                ? resolveColor("color")
                : resolveColor(isLeftWing ? "color" : "colorRight");
    }
}

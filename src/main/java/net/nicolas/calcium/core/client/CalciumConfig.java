package net.nicolas.calcium.core.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.GsonHelper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CalciumConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String HAND_RETRACTION_KEY = "hand_retraction";
    private static final String SIMPLIFY_DISTANT_FOLIAGE_KEY = "simplify_distant_foliage";

    private static boolean handRetraction = true;
    private static boolean simplifyDistantFoliage = true;

    private CalciumConfig() {}

    public static boolean handRetraction() {
        return handRetraction;
    }

    public static void setHandRetraction(boolean enabled) {
        handRetraction = enabled;
    }

    public static boolean simplifyDistantFoliage() {
        return simplifyDistantFoliage;
    }

    public static void setSimplifyDistantFoliage(boolean enabled) {
        simplifyDistantFoliage = enabled;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("calcium.json");
    }

    public static void load() {
        Path path = path();
        if (!Files.exists(path)) {
            save();
            return;
        }
        try {
            JsonObject json = GSON.fromJson(Files.readString(path), JsonObject.class);
            if (json != null) {
                handRetraction = GsonHelper.getAsBoolean(json, HAND_RETRACTION_KEY, handRetraction);
                simplifyDistantFoliage = GsonHelper.getAsBoolean(json, SIMPLIFY_DISTANT_FOLIAGE_KEY, simplifyDistantFoliage);
            }
        } catch (IOException | RuntimeException ignored) {}
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty(HAND_RETRACTION_KEY, handRetraction);
        json.addProperty(SIMPLIFY_DISTANT_FOLIAGE_KEY, simplifyDistantFoliage);
        try {
            Files.writeString(path(), GSON.toJson(json));
        } catch (IOException ignored) {}
    }

}
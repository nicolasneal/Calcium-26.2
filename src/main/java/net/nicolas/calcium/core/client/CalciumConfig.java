package net.nicolas.calcium.core.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CalciumConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String HAND_RETRACTION_KEY = "hand_retraction";

    private static boolean handRetraction = true;

    private CalciumConfig() {
    }

    public static boolean handRetraction() {
        return handRetraction;
    }

    public static void setHandRetraction(boolean enabled) {
        handRetraction = enabled;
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
            if (json != null && json.has(HAND_RETRACTION_KEY)) {
                handRetraction = json.get(HAND_RETRACTION_KEY).getAsBoolean();
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty(HAND_RETRACTION_KEY, handRetraction);
        try {
            Files.writeString(path(), GSON.toJson(json));
        } catch (IOException ignored) {
        }
    }

}
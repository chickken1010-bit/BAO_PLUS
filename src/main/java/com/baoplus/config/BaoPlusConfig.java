package com.baoplus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BaoPlusConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("baoplus.json");

    public static boolean enabled = false;
    public static double triggerHp = 10.0;
    public static int equipDelayMs = 100;
    public static int switchDelayMs = 50;
    public static int retryDelayMs = 500;
    public static boolean pingMode = true;
    public static boolean inventoryMove = true;
    public static boolean inventoryPriority = false;
    public static boolean offhandCheck = true;
    public static boolean ghostTotemProtection = true;
    public static boolean emergencyMode = true;
    public static boolean damagePrediction = false;
    public static boolean packetSync = true;
    public static int retryCount = 2;
    public static boolean showTotemCount = true;
    public static boolean showInventoryHud = true;
    public static int preset = 0;

    private BaoPlusConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            enabled = bool(json, "enabled", enabled);
            triggerHp = clamp(number(json, "triggerHp", triggerHp), 1.0, 20.0);
            equipDelayMs = clamp(integer(json, "equipDelayMs", equipDelayMs), 0, 2000);
            switchDelayMs = clamp(integer(json, "switchDelayMs", switchDelayMs), 0, 2000);
            retryDelayMs = clamp(integer(json, "retryDelayMs", retryDelayMs), 100, 5000);
            pingMode = bool(json, "pingMode", pingMode);
            inventoryMove = bool(json, "inventoryMove", inventoryMove);
            inventoryPriority = bool(json, "inventoryPriority", inventoryPriority);
            offhandCheck = bool(json, "offhandCheck", offhandCheck);
            ghostTotemProtection = bool(json, "ghostTotemProtection", ghostTotemProtection);
            emergencyMode = bool(json, "emergencyMode", emergencyMode);
            damagePrediction = bool(json, "damagePrediction", damagePrediction);
            packetSync = bool(json, "packetSync", packetSync);
            retryCount = clamp(integer(json, "retryCount", retryCount), 0, 8);
            showTotemCount = bool(json, "showTotemCount", showTotemCount);
            showInventoryHud = bool(json, "showInventoryHud", showInventoryHud);
            preset = clamp(integer(json, "preset", preset), 0, 2);
        } catch (Exception ignored) {
            save();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("triggerHp", triggerHp);
        json.addProperty("equipDelayMs", equipDelayMs);
        json.addProperty("switchDelayMs", switchDelayMs);
        json.addProperty("retryDelayMs", retryDelayMs);
        json.addProperty("pingMode", pingMode);
        json.addProperty("inventoryMove", inventoryMove);
        json.addProperty("inventoryPriority", inventoryPriority);
        json.addProperty("offhandCheck", offhandCheck);
        json.addProperty("ghostTotemProtection", ghostTotemProtection);
        json.addProperty("emergencyMode", emergencyMode);
        json.addProperty("damagePrediction", damagePrediction);
        json.addProperty("packetSync", packetSync);
        json.addProperty("retryCount", retryCount);
        json.addProperty("showTotemCount", showTotemCount);
        json.addProperty("showInventoryHud", showInventoryHud);
        json.addProperty("preset", preset);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException ignored) {
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }

    private static int integer(JsonObject json, String key, int fallback) {
        return json.has(key) ? json.get(key).getAsInt() : fallback;
    }

    private static double number(JsonObject json, String key, double fallback) {
        return json.has(key) ? json.get(key).getAsDouble() : fallback;
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static void applyPreset(int selected) {
        preset = clamp(selected, 0, 2);
        switch (preset) {
            case 0 -> {
                triggerHp = 10.0;
                equipDelayMs = 100;
                switchDelayMs = 50;
                retryDelayMs = 500;
                retryCount = 2;
                pingMode = true;
                emergencyMode = true;
            }
            case 1 -> {
                triggerHp = 14.0;
                equipDelayMs = 180;
                switchDelayMs = 100;
                retryDelayMs = 800;
                retryCount = 1;
                pingMode = true;
                emergencyMode = false;
            }
            case 2 -> {
                triggerHp = 8.0;
                equipDelayMs = 50;
                switchDelayMs = 25;
                retryDelayMs = 350;
                retryCount = 3;
                pingMode = false;
                emergencyMode = true;
            }
        }
        save();
    }
}

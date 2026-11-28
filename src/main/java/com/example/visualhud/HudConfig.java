package com.example.visualhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;

import java.nio.file.Files;
import java.nio.file.Path;

public final class HudConfig {
    public static final int KEYS = 0, CPS = 1, FPS = 2, COORDS = 3, LIST = 4;

    public static final String[] NAMES = {"Keystrokes", "CPS Counter", "FPS Counter", "Coordinates", "Module List"};
    public static final String[] DESCS = {
            "WASD and mouse button overlay",
            "Clicks per second on the mouse keys",
            "Show your current frame rate",
            "Show your XYZ position",
            "List of enabled overlays, top right"};

    public static boolean[] enabled = {true, true, true, false, true};
    public static float opacity = 0.55f;
    public static float hue = 0.62f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data {
        boolean[] enabled;
        float opacity;
        float hue;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visualhud.json");
    }

    public static int accent() {
        return MathHelper.hsvToRgb(hue, 0.65f, 1.0f) & 0xFFFFFF;
    }

    public static void reset() {
        enabled = new boolean[]{true, true, true, false, true};
        opacity = 0.55f;
        hue = 0.62f;
    }

    public static void load() {
        try {
            Path p = file();
            if (!Files.exists(p)) return;
            Data d = GSON.fromJson(Files.readString(p), Data.class);
            if (d == null) return;
            if (d.enabled != null && d.enabled.length == NAMES.length) enabled = d.enabled;
            opacity = MathHelper.clamp(d.opacity, 0f, 1f);
            hue = MathHelper.clamp(d.hue, 0f, 1f);
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled;
            d.opacity = opacity;
            d.hue = hue;
            Files.writeString(file(), GSON.toJson(d));
        } catch (Exception ignored) {
        }
    }
}

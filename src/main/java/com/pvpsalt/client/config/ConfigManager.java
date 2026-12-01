package com.pvpsalt.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.gui.Theme;
import com.pvpsalt.client.module.Module;
import com.pvpsalt.client.setting.Setting;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient.json"); }

    private static Path profilesDir() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("configs");
    }

    private static String clean(String name) {
        String n = name == null ? "" : name.trim().replaceAll("[^A-Za-z0-9 _-]", "_");
        if (n.length() > 32) n = n.substring(0, 32);
        return n;
    }

    private static Path profile(String name) { return profilesDir().resolve(clean(name) + ".json"); }

    // ---- snapshot / apply -------------------------------------------------
    public static JsonObject snapshot() {
        JsonObject root = new JsonObject();
        for (Module m : PvpSaltClient.modules.modules) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", !m.hold && m.enabled);
            o.addProperty("key", m.key);
            JsonObject s = new JsonObject();
            for (Setting st : m.settings) s.add(st.name, st.save());
            o.add("settings", s);
            root.add(m.name, o);
        }
        return root;
    }

    public static void apply(JsonObject root) {
        for (Module m : PvpSaltClient.modules.modules) {
            if (!root.has(m.name) || !root.get(m.name).isJsonObject()) continue;
            JsonObject o = root.getAsJsonObject(m.name);
            if (o.has("key")) m.key = o.get("key").getAsInt();
            if (o.has("settings") && o.get("settings").isJsonObject()) {
                JsonObject s = o.getAsJsonObject("settings");
                for (Setting st : m.settings) {
                    JsonElement e = s.get(st.name);
                    if (e != null) { try { st.load(e); } catch (Exception ignored) {} }
                }
            }
            if (o.has("enabled") && !m.hold) m.setEnabled(o.get("enabled").getAsBoolean());
        }
    }

    // ---- main config ------------------------------------------------------
    public static void save() {
        try {
            JsonObject root = snapshot();
            JsonObject gui = new JsonObject();
            gui.addProperty("theme", Theme.index);
            gui.addProperty("showDesc", Theme.showDesc);
            gui.addProperty("dim", Theme.dim);
            gui.addProperty("grid", Theme.grid);
            root.add("_gui", gui);
            Files.writeString(file(), GSON.toJson(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) { save(); return; }
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            apply(root);
            if (root.has("_gui")) {
                JsonObject gui = root.getAsJsonObject("_gui");
                if (gui.has("theme")) Theme.index = gui.get("theme").getAsInt();
                if (gui.has("showDesc")) Theme.showDesc = gui.get("showDesc").getAsBoolean();
                if (gui.has("dim")) Theme.dim = gui.get("dim").getAsBoolean();
                if (gui.has("grid")) Theme.grid = gui.get("grid").getAsBoolean();
                else Theme.index = Theme.GOLD; // configs saved before the gold card style existed
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---- saved profiles (Configs page) -------------------------------------
    public static List<String> listProfiles() {
        List<String> out = new ArrayList<>();
        try {
            if (!Files.isDirectory(profilesDir())) return out;
            try (Stream<Path> s = Files.list(profilesDir())) {
                s.forEach(p -> {
                    String n = p.getFileName().toString();
                    if (n.endsWith(".json")) out.add(n.substring(0, n.length() - 5));
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public static boolean saveProfile(String name) {
        try {
            if (clean(name).isEmpty()) return false;
            Files.createDirectories(profilesDir());
            Files.writeString(profile(name), GSON.toJson(snapshot()));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean loadProfile(String name) {
        try {
            apply(JsonParser.parseString(Files.readString(profile(name))).getAsJsonObject());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteProfile(String name) {
        try { return Files.deleteIfExists(profile(name)); } catch (Exception e) { return false; }
    }

    public static String exportProfile(String name) {
        try { return Files.readString(profile(name)); } catch (Exception e) { return ""; }
    }

    public static boolean importJson(String json, String name) {
        try {
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            if (clean(name).isEmpty()) return false;
            Files.createDirectories(profilesDir());
            Files.writeString(profile(name), GSON.toJson(o));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String profileDate(String name) {
        try {
            long t = Files.getLastModifiedTime(profile(name)).toMillis();
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date(t));
        } catch (Exception e) {
            return "";
        }
    }
}

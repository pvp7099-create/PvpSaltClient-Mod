package com.pvpsalt.client.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/**
 * Texture styles are PNG files in config/pvpsaltclient/textures/<category>/.
 * "Set active" copies the PNG into a generated resource pack (resourcepacks/PvpSaltTextures), enables it and reloads.
 */
public final class TextureStore {
    public record Category(String id, String label, String[] targets) {}
    public record Style(String name, Path file, long modified) {}

    public static final class Preview {
        public final int sw, sh, lw, lh;
        public final int[] small, large;
        Preview(int sw, int sh, int[] small, int lw, int lh, int[] large) {
            this.sw = sw; this.sh = sh; this.small = small; this.lw = lw; this.lh = lh; this.large = large;
        }
    }

    private static final String T = "assets/minecraft/textures/";
    public static final Category[] CATS = {
        new Category("crystal", "Crystal", new String[] {T + "entity/end_crystal/end_crystal.png"}),
        new Category("anchor", "Anchor", new String[] {T + "block/respawn_anchor_top.png"}),
        new Category("obsidian", "Obsidian", new String[] {T + "block/obsidian.png"}),
        new Category("totem", "Totem", new String[] {T + "item/totem_of_undying.png"}),
        new Category("pearl", "Pearl", new String[] {T + "item/ender_pearl.png"}),
        new Category("gapple", "Gapple", new String[] {T + "item/golden_apple.png", T + "item/enchanted_golden_apple.png"}),
        new Category("sword", "Sword", new String[] {T + "item/netherite_sword.png", T + "item/diamond_sword.png"}),
        new Category("axe", "Axe", new String[] {T + "item/netherite_axe.png", T + "item/diamond_axe.png"}),
        new Category("mace", "Mace", new String[] {T + "item/mace.png"}),
        new Category("spear", "Spear", new String[] {T + "item/netherite_spear.png", T + "item/diamond_spear.png"}),
    };

    private static final String PACK = "PvpSaltTextures";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<Path, Preview> CACHE = new HashMap<>();
    private static final Map<String, String> ACTIVE = new HashMap<>();
    private static final Set<String> FAVS = new HashSet<>();

    private TextureStore() {}

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("textures"); }
    private static Path state() { return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("textures.json"); }

    // ---- state --------------------------------------------------------------
    public static void load() {
        try {
            if (!Files.exists(state())) return;
            JsonObject o = JsonParser.parseString(Files.readString(state())).getAsJsonObject();
            ACTIVE.clear();
            FAVS.clear();
            if (o.has("active")) o.getAsJsonObject("active").entrySet().forEach(e -> ACTIVE.put(e.getKey(), e.getValue().getAsString()));
            if (o.has("favorites")) o.getAsJsonArray("favorites").forEach(e -> FAVS.add(e.getAsString()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        try {
            JsonObject o = new JsonObject();
            JsonObject a = new JsonObject();
            ACTIVE.forEach(a::addProperty);
            o.add("active", a);
            JsonArray f = new JsonArray();
            FAVS.forEach(f::add);
            o.add("favorites", f);
            Files.createDirectories(state().getParent());
            Files.writeString(state(), GSON.toJson(o));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String active(Category c) { return ACTIVE.get(c.id()); }
    public static boolean isFav(Category c, String name) { return FAVS.contains(c.id() + "/" + name); }

    public static void toggleFav(Category c, String name) {
        String k = c.id() + "/" + name;
        if (!FAVS.remove(k)) FAVS.add(k);
        save();
    }

    // ---- styles -------------------------------------------------------------
    public static List<Style> styles(Category c) {
        List<Style> out = new ArrayList<>();
        try {
            Path d = dir().resolve(c.id());
            Files.createDirectories(d);
            try (Stream<Path> s = Files.list(d)) {
                s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".png")).forEach(p -> {
                    String n = p.getFileName().toString();
                    n = n.substring(0, n.length() - 4);
                    long mod = 0;
                    try { mod = Files.getLastModifiedTime(p).toMillis(); } catch (Exception ignored) {}
                    out.add(new Style(n, p, mod));
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        out.sort(Comparator.comparing(Style::name, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    public static int count(Category c) { return styles(c).size(); }

    public static Preview preview(Path file) {
        Preview p = CACHE.get(file);
        if (p != null) return p;
        try {
            BufferedImage img = ImageIO.read(file.toFile());
            if (img == null) return null;
            int[] sd = new int[2], ld = new int[2];
            int[] small = sample(img, 24, sd);
            int[] large = sample(img, 48, ld);
            p = new Preview(sd[0], sd[1], small, ld[0], ld[1], large);
            CACHE.put(file, p);
            return p;
        } catch (Exception e) {
            return null;
        }
    }

    private static int[] sample(BufferedImage img, int max, int[] dim) {
        int w = img.getWidth(), h = img.getHeight();
        double scale = Math.max(1.0, Math.max(w, h) / (double) max);
        int ow = (int) Math.max(1, Math.round(w / scale)), oh = (int) Math.max(1, Math.round(h / scale));
        int[] out = new int[ow * oh];
        for (int y = 0; y < oh; y++) {
            for (int x = 0; x < ow; x++) {
                int sx = Math.min(w - 1, (int) (x * scale)), sy = Math.min(h - 1, (int) (y * scale));
                out[y * ow + x] = img.getRGB(sx, sy);
            }
        }
        dim[0] = ow;
        dim[1] = oh;
        return out;
    }

    // ---- apply --------------------------------------------------------------
    public static void setActive(Category c, String nameOrNull) {
        if (nameOrNull == null) ACTIVE.remove(c.id()); else ACTIVE.put(c.id(), nameOrNull);
        save();
        apply();
    }

    private static void apply() {
        Minecraft mc = Minecraft.getInstance();
        try {
            Path pack = mc.getResourcePackDirectory().resolve(PACK);
            Files.createDirectories(pack);
            Files.writeString(pack.resolve("pack.mcmeta"),
                "{\"pack\":{\"description\":\"PvpSaltClient textures\",\"min_format\":75,\"max_format\":75}}");
            boolean any = false;
            for (Category c : CATS) {
                String active = ACTIVE.get(c.id());
                Path src = active == null ? null : dir().resolve(c.id()).resolve(active + ".png");
                boolean ok = src != null && Files.exists(src);
                for (String target : c.targets()) {
                    Path dst = pack.resolve(target);
                    if (ok) {
                        Files.createDirectories(dst.getParent());
                        Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
                        any = true;
                    } else {
                        Files.deleteIfExists(dst);
                    }
                }
            }
            final boolean enable = any;
            mc.execute(() -> {
                var repo = mc.getResourcePackRepository();
                repo.reload();
                String id = "file/" + PACK;
                List<String> ids = new ArrayList<>(repo.getSelectedIds());
                ids.remove(id);
                if (enable && repo.isAvailable(id)) ids.add(id);
                repo.setSelected(ids);
                mc.options.updateResourcePacks(repo);
                mc.reloadResourcePacks();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

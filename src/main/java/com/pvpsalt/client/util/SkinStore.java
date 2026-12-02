package com.pvpsalt.client.util;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.module.SkinChanger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Skins are 64x64 PNG files in config/pvpsaltclient/skins/. The chosen one is copied into the generated resource pack
 * (assets/pvpsaltclient/textures/skin/custom.png) and used for YOUR player only; other players still see your real skin.
 */
public final class SkinStore {
    public record Skin(String name, Path file) {}

    private static String selected;

    private SkinStore() {}

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("skins"); }
    private static Path state() { return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("skin.txt"); }

    public static void load() {
        try {
            if (Files.exists(state())) {
                String s = Files.readString(state()).trim();
                selected = s.isEmpty() ? null : s;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        try {
            Files.createDirectories(state().getParent());
            Files.writeString(state(), selected == null ? "" : selected);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Skin> skins() {
        List<Skin> out = new ArrayList<>();
        try {
            Files.createDirectories(dir());
            try (Stream<Path> s = Files.list(dir())) {
                s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".png")).forEach(p -> {
                    String n = p.getFileName().toString();
                    out.add(new Skin(n.substring(0, n.length() - 4), p));
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        out.sort(Comparator.comparing(Skin::name, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    public static String selected() { return selected; }

    public static void select(String nameOrNull) {
        selected = nameOrNull;
        save();
        TextureStore.reapply();
    }

    /** True when the Skin Changer module is on and a skin is chosen. */
    public static boolean active() {
        if (selected == null || PvpSaltClient.modules == null) return false;
        SkinChanger m = PvpSaltClient.modules.get(SkinChanger.class);
        return m != null && m.enabled && Files.exists(dir().resolve(selected + ".png"));
    }

    /** Called while the resource pack is generated. Returns true when the skin file was written. */
    public static boolean writeInto(Path pack) {
        try {
            Path dst = pack.resolve("assets/pvpsaltclient/textures/skin/custom.png");
            if (!active()) { Files.deleteIfExists(dst); return false; }
            Files.createDirectories(dst.getParent());
            Files.copy(dir().resolve(selected + ".png"), dst, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Used by the mixin: swaps the body texture of your own player skin. */
    public static PlayerSkin override(PlayerSkin orig) {
        if (orig == null || !active()) return orig;
        Identifier tex = Identifier.fromNamespaceAndPath("pvpsaltclient", "textures/skin/custom.png");
        Identifier id = Identifier.fromNamespaceAndPath("pvpsaltclient", "skin/custom");
        return new PlayerSkin(new ClientAsset.ResourceTexture(id, tex), orig.cape(), orig.elytra(), orig.model(), orig.secure());
    }

    public static boolean isLocal(Object player) { return player == Minecraft.getInstance().player; }
}

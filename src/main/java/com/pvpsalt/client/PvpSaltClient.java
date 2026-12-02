package com.pvpsalt.client;

import com.pvpsalt.client.config.ConfigManager;
import com.pvpsalt.client.module.ClientName;
import com.pvpsalt.client.module.ModuleManager;
import com.pvpsalt.client.module.NickHider;
import com.pvpsalt.client.util.CombatStats;
import com.pvpsalt.client.util.CrystalStats;
import com.pvpsalt.client.util.ItemUtil;
import com.pvpsalt.client.util.MusicPlayer;
import com.pvpsalt.client.util.TextureStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public class PvpSaltClient implements ClientModInitializer {
    public static final String NAME = "PvpSaltClient";
    public static ModuleManager modules;

    /** The client name shown in menus (changeable in the Live category). */
    public static String clientName() {
        if (modules != null) {
            ClientName c = modules.get(ClientName.class);
            if (c != null && !c.value().isBlank()) return c.value();
        }
        return NAME;
    }

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        ConfigManager.load();
        MusicPlayer.refresh();
        TextureStore.installBuiltins();
        TextureStore.load();
        com.pvpsalt.client.util.SkinStore.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> modules.tick());
        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
            modules.render(graphics, tickCounter.getGameTimeDeltaPartialTick(false)));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof LocalPlayer) {
                CombatStats.onAttack(player, entity);
                modules.onAttack(entity);
                if (entity instanceof EndCrystal) CrystalStats.broken();
            }
            return InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player instanceof LocalPlayer && ItemUtil.path(player.getItemInHand(hand)).equals("end_crystal")) {
                CrystalStats.placed();
            }
            return InteractionResult.PASS;
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> NickHider.intercept(message, overlay));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> NickHider.intercept(message, false));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            modules.shutdown();
            ConfigManager.save();
        });
    }
}

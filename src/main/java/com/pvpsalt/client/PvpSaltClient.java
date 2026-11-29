package com.pvpsalt.client;

import com.pvpsalt.client.config.ConfigManager;
import com.pvpsalt.client.module.ModuleManager;
import com.pvpsalt.client.util.CombatStats;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;

public class PvpSaltClient implements ClientModInitializer {
    public static final String NAME = "PvpSaltClient";
    public static ModuleManager modules;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        ConfigManager.load();
        com.pvpsalt.client.util.MusicPlayer.refresh();
        com.pvpsalt.client.util.TextureStore.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> modules.tick());
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> modules.render(graphics, tickCounter.getGameTimeDeltaPartialTick(false)));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof LocalPlayer) CombatStats.onAttack(player, entity);
            return InteractionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            modules.shutdown();
            ConfigManager.save();
        });
    }
}

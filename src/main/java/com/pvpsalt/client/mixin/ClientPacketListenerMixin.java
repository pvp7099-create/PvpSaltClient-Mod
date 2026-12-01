package com.pvpsalt.client.mixin;

import com.pvpsalt.client.util.VanishScan;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleCommandSuggestions", at = @At("HEAD"), require = 0)
    private void salt$suggestions(ClientboundCommandSuggestionsPacket packet, CallbackInfo ci) {
        VanishScan.onSuggestions(packet.id(), packet.suggestions());
    }
}

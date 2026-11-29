package com.pvpsalt.client.mixin;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.module.DropPrevention;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void salt$blockDrop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        if (PvpSaltClient.modules == null) return;
        DropPrevention dp = PvpSaltClient.modules.get(DropPrevention.class);
        if (dp != null && dp.enabled && dp.shouldBlock((LocalPlayer) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}

package com.pvpsalt.client.mixin;

import com.pvpsalt.client.util.CameraControl;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
    private void salt$turn(double yRot, double xRot, CallbackInfo ci) {
        if ((CameraControl.freelook || CameraControl.freecam) && (Object) this == Minecraft.getInstance().player) {
            CameraControl.turn(yRot, xRot);
            ci.cancel();
        }
    }
}

package com.pvpsalt.client.mixin;

import com.pvpsalt.client.util.CameraControl;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"), require = 0)
    private void salt$setup(CallbackInfo ci) {
        if (CameraControl.freecam) {
            float pt = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            setPosition(CameraControl.px + (CameraControl.x - CameraControl.px) * pt,
                        CameraControl.py + (CameraControl.y - CameraControl.py) * pt,
                        CameraControl.pz + (CameraControl.z - CameraControl.pz) * pt);
            setRotation(CameraControl.yaw, CameraControl.pitch);
        } else if (CameraControl.freelook) {
            setRotation(CameraControl.yaw, CameraControl.pitch);
        }
    }
}

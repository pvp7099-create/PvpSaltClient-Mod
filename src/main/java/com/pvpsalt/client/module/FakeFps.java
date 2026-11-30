package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import java.util.Random;

/** Makes the FPS HUD show a number you choose (it does not change your real FPS). */
public class FakeFps extends Module {
    private final Setting.Num fps = add(new Setting.Num("Fake FPS (right-click to type)", 240, 1, 9999, 1));
    private final Setting.Num jitter = add(new Setting.Num("Jitter +/-", 3, 0, 50, 1));
    private final Random rnd = new Random();
    private int current = 240, timer;

    public FakeFps() { super("Fake FPS", "The FPS display shows the number you choose.", Category.LIVE); }

    public int value() { return current; }

    @Override
    public void onTick() {
        if (++timer < 5) return;
        timer = 0;
        int j = jitter.i();
        current = Math.max(1, fps.i() + (j == 0 ? 0 : rnd.nextInt(j * 2 + 1) - j));
    }
}

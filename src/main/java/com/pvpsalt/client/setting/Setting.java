package com.pvpsalt.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    public abstract JsonElement save();
    public abstract void load(JsonElement e);

    public static class Bool extends Setting {
        public boolean value;
        public Bool(String name, boolean def) { super(name); this.value = def; }
        @Override public JsonElement save() { return new JsonPrimitive(value); }
        @Override public void load(JsonElement e) { value = e.getAsBoolean(); }
    }

    public static class Num extends Setting {
        public double value;
        public final double min, max, step;
        public Num(String name, double def, double min, double max, double step) {
            super(name); this.value = def; this.min = min; this.max = max; this.step = step;
        }
        public void set(double v) {
            v = Math.max(min, Math.min(max, v));
            if (step > 0) v = Math.round(v / step) * step;
            value = v;
        }
        public int i() { return (int) Math.round(value); }
        @Override public JsonElement save() { return new JsonPrimitive(value); }
        @Override public void load(JsonElement e) { set(e.getAsDouble()); }
    }

    public static class Mode extends Setting {
        public int index;
        public final String[] modes;
        public Mode(String name, int def, String... modes) { super(name); this.index = def; this.modes = modes; }
        public String get() { return modes[index]; }
        public void cycle(int dir) { index = Math.floorMod(index + dir, modes.length); }
        @Override public JsonElement save() { return new JsonPrimitive(get()); }
        @Override public void load(JsonElement e) {
            String s = e.getAsString();
            for (int i = 0; i < modes.length; i++) if (modes[i].equals(s)) index = i;
        }
    }

    /** Text setting. Edit it in config/pvpsaltclient.json. */
    public static class Text extends Setting {
        public String value;
        public Text(String name, String def) { super(name); this.value = def; }
        @Override public JsonElement save() { return new JsonPrimitive(value); }
        @Override public void load(JsonElement e) { value = e.getAsString(); }
    }

    /** A button row in the GUI that runs an action when clicked. */
    public static class Button extends Setting {
        public final Runnable action;
        public Button(String name, Runnable action) { super(name); this.action = action; }
        @Override public JsonElement save() { return com.google.gson.JsonNull.INSTANCE; }
        @Override public void load(JsonElement e) { }
    }
}

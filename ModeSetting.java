package dev.kivi.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name);
        this.modes = modes;
        this.index = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(defaultMode)) {
                this.index = i;
                break;
            }
        }
    }

    public String get() {
        return modes[index];
    }

    public boolean is(String mode) {
        return modes[index].equalsIgnoreCase(mode);
    }

    public void cycle(int direction) {
        index = Math.floorMod(index + direction, modes.length);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(modes[index]);
    }

    @Override
    public void fromJson(JsonElement element) {
        String wanted = element.getAsString();
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(wanted)) {
                index = i;
                return;
            }
        }
    }
}

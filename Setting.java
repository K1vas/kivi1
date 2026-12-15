package dev.kivi.client.setting;

import com.google.gson.JsonElement;

/** Base class for a configurable value of a module. */
public abstract class Setting {
    private final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement element);
}

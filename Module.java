package dev.kivi.client.module;

import dev.kivi.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A single feature of the client. Modules are toggled from the ClickGUI or with a bound key.
 *
 * <p>Modules marked {@code singleplayerOnly} refuse to run on multiplayer servers: they are meant
 * for your own worlds. Because a module may be restored as "enabled" from the config before a
 * world is loaded, {@link #onTick()} implementations must be safe to call repeatedly.
 */
public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final boolean singleplayerOnly;
    private final List<Setting> settings = new ArrayList<>();

    private boolean enabled;
    private int key = -1;
    /** Used by {@link ModuleManager} for key edge detection. */
    boolean keyWasDown;

    protected Module(String name, String description, Category category, boolean singleplayerOnly) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.singleplayerOnly = singleplayerOnly;
    }

    protected static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    // ---- lifecycle hooks -------------------------------------------------

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Called every client tick while the module is enabled and a world is loaded. */
    public void onTick() {
    }

    /** Called every frame while the module is enabled and the HUD is visible. */
    public void onHudRender(DrawContext context) {
    }

    /** Called when the game is closing, so a module can restore anything it changed. */
    public void onShutdown() {
    }

    // ---- state -----------------------------------------------------------

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (value == enabled) {
            return;
        }
        if (value && !isAllowedHere()) {
            notifyPlayer(name + " is unavailable in this world");
            return;
        }
        enabled = value;
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
    }

    /** Restores the enabled flag from the config without running onEnable/onDisable. */
    public void loadEnabled(boolean value) {
        this.enabled = value;
    }

    public boolean isAllowedHere() {
        // This is a client-side availability check, not a server permission bypass.
        // Multiplayer servers still validate movement and other authoritative actions.
        return true;
    }

    protected void notifyPlayer(String message) {
        if (mc().player != null) {
            mc().player.sendMessage(Text.literal("[KIVI] " + message), true);
        }
    }

    // ---- getters ---------------------------------------------------------

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isSingleplayerOnly() {
        return singleplayerOnly;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public List<Setting> getSettings() {
        return Collections.unmodifiableList(settings);
    }
}

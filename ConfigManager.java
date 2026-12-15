package dev.kivi.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.kivi.client.KiviClient;
import dev.kivi.client.module.Module;
import dev.kivi.client.module.ModuleManager;
import dev.kivi.client.ui.Theme;
import dev.kivi.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves and loads module states, key binds and settings as JSON in the Fabric config folder. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("kivi-client.json");
    }

    public static void load(ModuleManager manager) {
        Path path = path();
        if (!Files.exists(path)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("theme")) {
                Theme.set(root.get("theme").getAsInt());
            }
            if (!root.has("modules")) {
                return;
            }
            JsonObject modules = root.getAsJsonObject("modules");
            for (Module module : manager.all()) {
                if (!modules.has(module.getName())) {
                    continue;
                }
                JsonObject entry = modules.getAsJsonObject(module.getName());
                if (entry.has("enabled")) {
                    module.loadEnabled(entry.get("enabled").getAsBoolean());
                }
                if (entry.has("key")) {
                    module.setKey(entry.get("key").getAsInt());
                }
                if (entry.has("settings")) {
                    JsonObject values = entry.getAsJsonObject("settings");
                    for (Setting setting : module.getSettings()) {
                        if (!values.has(setting.getName())) {
                            continue;
                        }
                        try {
                            setting.fromJson(values.get(setting.getName()));
                        } catch (RuntimeException e) {
                            KiviClient.LOGGER.warn("Bad value for setting {}.{}, using default",
                                    module.getName(), setting.getName());
                        }
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            KiviClient.LOGGER.warn("Could not read KIVI config: {}", e.toString());
        }
    }

    public static void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        root.addProperty("version", KiviClient.VERSION);
        root.addProperty("theme", Theme.index());

        JsonObject modules = new JsonObject();
        for (Module module : manager.all()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.isEnabled());
            entry.addProperty("key", module.getKey());
            JsonObject values = new JsonObject();
            for (Setting setting : module.getSettings()) {
                values.add(setting.getName(), setting.toJson());
            }
            entry.add("settings", values);
            modules.add(module.getName(), entry);
        }
        root.add("modules", modules);

        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            KiviClient.LOGGER.warn("Could not save KIVI config: {}", e.toString());
        }
    }
}

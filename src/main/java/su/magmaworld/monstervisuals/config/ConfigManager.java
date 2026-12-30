package su.magmaworld.monstervisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import su.magmaworld.monstervisuals.i18n.LanguageManager;
import su.magmaworld.monstervisuals.module.Module;
import su.magmaworld.monstervisuals.module.ModuleManager;
import su.magmaworld.monstervisuals.theme.ThemeManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configDir;

    public ConfigManager() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("monstervisuals/configs");
        try {
            Files.createDirectories(configDir);
        } catch (IOException ignored) {
        }
    }

    public List<String> listConfigs() {
        if (!Files.exists(configDir)) return Collections.emptyList();
        try (Stream<Path> s = Files.list(configDir)) {
            return s.filter(p -> p.toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString().replace(".json", ""))
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public void save(String name, ModuleManager modules, ThemeManager themes) {
        JsonObject root = new JsonObject();
        root.addProperty("language", LanguageManager.getLang());
        root.addProperty("theme", themes.getActive().id());
        root.addProperty("rainbow", themes.isRainbow());
        root.addProperty("gradients", themes.isGradients());

        JsonObject modsObj = new JsonObject();
        for (Module m : modules.getAll()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", m.isEnabled());
            entry.addProperty("bind", m.getKeyBind());
            modsObj.add(m.getId(), entry);
        }
        root.add("modules", modsObj);

        Path target = configDir.resolve(name + ".json");
        try {
            Files.writeString(target, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public void load(String name, ModuleManager modules, ThemeManager themes) {
        Path target = configDir.resolve(name + ".json");
        if (!Files.exists(target)) return;
        try {
            String raw = Files.readString(target, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();

            if (root.has("language")) LanguageManager.setLang(root.get("language").getAsString());
            if (root.has("theme")) themes.setActive(root.get("theme").getAsString());
            if (root.has("rainbow")) themes.setRainbow(root.get("rainbow").getAsBoolean());
            if (root.has("gradients")) themes.setGradients(root.get("gradients").getAsBoolean());

            if (root.has("modules") && root.get("modules").isJsonObject()) {
                JsonObject modsObj = root.getAsJsonObject("modules");
                for (Module m : modules.getAll()) {
                    if (!modsObj.has(m.getId())) continue;
                    JsonObject entry = modsObj.getAsJsonObject(m.getId());
                    if (entry.has("bind")) m.setKeyBind(entry.get("bind").getAsInt());
                    if (entry.has("enabled")) m.setEnabled(entry.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception ignored) {
        }
    }
}

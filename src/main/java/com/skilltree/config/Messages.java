package com.skilltree.config;

import com.skilltree.SkillTreePlugin;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Тексты из messages.yml: чат и GUI. Плейсхолдеры в формате {name}.
 */
public final class Messages {

    private final SkillTreePlugin plugin;
    private YamlConfiguration yaml;

    public Messages(SkillTreePlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        this.yaml = YamlConfiguration.loadConfiguration(file);

        // дефолты из jar, чтобы не падать на отсутствующих ключах
        InputStream stream = plugin.getResource("messages.yml");
        if (stream != null) {
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            this.yaml.setDefaults(defaults);
        }
    }

    public String raw(String key) {
        String value = yaml.getString(key);
        return value == null ? key : value;
    }

    public String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public String get(String key) {
        return color(prefix() + raw(key));
    }

    public String gui(String key) {
        return color(raw("gui." + key));
    }

    public String gui(String key, Map<String, String> placeholders) {
        return color(fill(raw("gui." + key), placeholders));
    }

    /** Строка с &-кодами -> Component: в компонентах & и § сами по себе не красят. */
    public Component component(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(color(text));
    }

    public Component guiComponent(String key) {
        return component(raw("gui." + key));
    }

    public Component guiComponent(String key, Map<String, String> placeholders) {
        return component(fill(raw("gui." + key), placeholders));
    }

    public String get(String key, Map<String, String> placeholders) {
        return color(prefix() + fill(raw(key), placeholders));
    }

    public String prefix() {
        return yaml.getString("prefix", "");
    }

    public static String fill(String text, Map<String, String> placeholders) {
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    public static Map<String, String> map(String... pairs) {
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(pairs[i], pairs[i + 1]);
        }
        return result;
    }

    public void warn(String message, Exception exception) {
        plugin.getLogger().log(Level.WARNING, message, exception);
    }
}

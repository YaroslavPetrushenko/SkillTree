package com.skilltree.data;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Хранилище прогресса в playerdata.yml.
 * Кэш держит загруженные профили, сохраняем при выходе и на выключении плагина.
 */
public final class PlayerDataStore {

    private final SkillTreePlugin plugin;
    private final File file;
    private final Map<UUID, PlayerSkills> cache = new HashMap<>();
    private YamlConfiguration yaml;

    public PlayerDataStore(SkillTreePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.yml");
        load();
    }

    private void load() {
        if (!file.exists()) {
            try {
                if (plugin.getDataFolder().mkdirs() || file.createNewFile()) {
                    plugin.getLogger().info("Создан playerdata.yml");
                }
            } catch (IOException exception) {
                plugin.getLogger().log(Level.SEVERE, "Не удалось создать playerdata.yml", exception);
            }
        }
        this.yaml = YamlConfiguration.loadConfiguration(file);
    }

    public PlayerSkills get(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> {
            PlayerSkills data = new PlayerSkills();
            ConfigurationSection section = yaml.getConfigurationSection(id.toString());
            if (section != null) {
                for (Skill skill : Skill.values()) {
                    data.setXp(skill, section.getInt(skill.id() + ".xp", 0));
                    data.setLevel(skill, section.getInt(skill.id() + ".level", 0));
                }
            }
            return data;
        });
    }

    public void save(UUID uuid) {
        PlayerSkills data = cache.get(uuid);
        if (data == null) {
            return;
        }
        String path = uuid.toString();
        for (Skill skill : Skill.values()) {
            yaml.set(path + "." + skill.id() + ".xp", data.xp(skill));
            yaml.set(path + "." + skill.id() + ".level", data.level(skill));
        }
        flush();
    }

    private void flush() {
        try {
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Не удалось сохранить playerdata.yml", exception);
        }
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            PlayerSkills data = cache.get(uuid);
            String path = uuid.toString();
            for (Skill skill : Skill.values()) {
                yaml.set(path + "." + skill.id() + ".xp", data.xp(skill));
                yaml.set(path + "." + skill.id() + ".level", data.level(skill));
            }
        }
        flush();
    }

    public void unload(UUID uuid) {
        save(uuid);
        cache.remove(uuid);
    }

    public void reload() {
        saveAll();
        load();
        cache.clear();
    }
}

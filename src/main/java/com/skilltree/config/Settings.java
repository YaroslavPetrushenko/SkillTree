package com.skilltree.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Настройки плагина из config.yml: экономика очков, награды XP, тумблеры бафов.
 */
public final class Settings {

    private int xpPerPoint;
    private int costPerLevel;
    private int maxLevel;

    private int xpKillMob;
    private int xpBreakBlock;
    private int xpBreakLog;
    private int xpHarvCrop;
    private int xpCatchFish;
    private int xpCraftItem;
    private double globalMultiplier;
    private int cooldownTicks;

    private FileConfiguration raw;

    public Settings(FileConfiguration config) {
        load(config);
    }

    public void load(FileConfiguration config) {
        this.raw = config;
        this.xpPerPoint = Math.max(1, config.getInt("points.xp-per-point", 500));
        this.costPerLevel = Math.max(1, config.getInt("points.cost-per-level", 1));
        this.maxLevel = Math.max(1, config.getInt("points.max-level", 5));

        this.xpKillMob = config.getInt("xp.kill-mob", 10);
        this.xpBreakBlock = config.getInt("xp.break-block", 2);
        this.xpBreakLog = config.getInt("xp.break-log", 2);
        this.xpHarvCrop = config.getInt("xp.harvest-crop", 3);
        this.xpCatchFish = config.getInt("xp.catch-fish", 20);
        this.xpCraftItem = config.getInt("xp.craft-item", 5);
        this.globalMultiplier = config.getDouble("xp.global-multiplier", 1.0);
        this.cooldownTicks = config.getInt("xp.cooldown-ticks", 0);
    }

    public int xpPerPoint() {
        return xpPerPoint;
    }

    public int costPerLevel() {
        return costPerLevel;
    }

    public int maxLevel() {
        return maxLevel;
    }

    public int xpKillMob() {
        return xpKillMob;
    }

    public int xpBreakBlock() {
        return xpBreakBlock;
    }

    public int xpBreakLog() {
        return xpBreakLog;
    }

    public int xpHarvCrop() {
        return xpHarvCrop;
    }

    public int xpCatchFish() {
        return xpCatchFish;
    }

    public int xpCraftItem() {
        return xpCraftItem;
    }

    public double globalMultiplier() {
        return globalMultiplier;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    /** Множитель XP конкретного навыка, 1.0 если не задан. */
    public double skillMultiplier(String skillId) {
        ConfigurationSection section = raw.getConfigurationSection("skill-multipliers");
        if (section == null) {
            return 1.0;
        }
        return section.getDouble(skillId, 1.0);
    }

    public boolean buffEnabled(String configKey) {
        return raw.getBoolean("buffs." + configKey, true);
    }
}

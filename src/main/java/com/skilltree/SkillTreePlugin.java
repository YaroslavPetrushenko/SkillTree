package com.skilltree;

import com.skilltree.buff.BuffService;
import com.skilltree.command.SkillCommand;
import com.skilltree.config.Messages;
import com.skilltree.config.Settings;
import com.skilltree.data.PlayerDataStore;
import com.skilltree.gui.MenuListener;
import com.skilltree.gui.SkillMenu;
import com.skilltree.listener.CombatListener;
import com.skilltree.listener.PlayerLifecycleListener;
import com.skilltree.listener.XpListener;
import com.skilltree.skill.SkillRegistry;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkillTreePlugin extends JavaPlugin {

    private Settings settings;
    private Messages messages;
    private PlayerDataStore data;
    private BuffService buffs;
    private final SkillRegistry registry = new SkillRegistry();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);

        this.settings = new Settings(getConfig());
        this.messages = new Messages(this);
        this.data = new PlayerDataStore(this);
        this.buffs = new BuffService(this);

        PluginCommand command = getCommand("skilltree");
        if (command != null) {
            SkillCommand executor = new SkillCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getServer().getPluginManager().registerEvents(new XpListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerLifecycleListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);

        for (Player player : getServer().getOnlinePlayers()) {
            this.buffs.apply(player);
        }

        // Живое обновление открытого дерева: очки и шкала меняются без переоткрытия
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                if (player.getOpenInventory().getTopInventory().getHolder(false) instanceof com.skilltree.gui.SkillMenu menu) {
                    menu.refresh();
                }
            }
        }, 20L, 20L);

        getLogger().info("SkillTree включён: навыков " + registry.all().size()
                + ", XP на очко " + settings.xpPerPoint()
                + ", максимум уровня " + settings.maxLevel());
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.saveAll();
        }
        getLogger().info("SkillTree выключен, прогресс сохранён");
    }

    /** /skilltree reload: конфиг, тексты, данные и пересчёт бафов. */
    public void reloadAll() {
        reloadConfig();
        settings.load(getConfig());
        messages.reload();
        data.reload();
        for (Player player : getServer().getOnlinePlayers()) {
            buffs.apply(player);
        }
        getLogger().info("Конфиг перезагружен");
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public PlayerDataStore data() {
        return data;
    }

    public BuffService buffs() {
        return buffs;
    }

    public SkillRegistry registry() {
        return registry;
    }
}

package com.skilltree.listener;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Пересчёт бафов на входе, респавне и смене мира:
 * атрибуты (макс. здоровье, урон) не переживают смерть, поэтому их надо вешать заново.
 */
public final class PlayerLifecycleListener implements Listener {

    private final SkillTreePlugin plugin;

    public PlayerLifecycleListener(SkillTreePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.data().get(player.getUniqueId());
        plugin.buffs().apply(player);
        plugin.getServer().getScheduler().runTaskLater(plugin,
                () -> player.sendMessage(plugin.messages().get("hint")), 40L);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin,
                () -> plugin.buffs().apply(player), 2L);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        plugin.buffs().apply(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        plugin.data().save(event.getEntity().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.data().unload(player.getUniqueId());
    }
}

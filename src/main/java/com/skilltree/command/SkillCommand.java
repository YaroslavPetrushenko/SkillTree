package com.skilltree.command;

import com.skilltree.SkillTreePlugin;
import com.skilltree.gui.SkillMenu;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/**
 * /skilltree — открыть дерево; reload, give, reset, info — для админов.
 */
public final class SkillCommand implements CommandExecutor, TabCompleter {

    private final SkillTreePlugin plugin;

    public SkillCommand(SkillTreePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(plugin.messages().get("player-only"));
                return true;
            }
            if (!player.hasPermission("skilltree.use")) {
                player.sendMessage(plugin.messages().get("no-permission"));
                return true;
            }
            new SkillMenu(plugin, player).open(com.skilltree.skill.Branch.COMBAT);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                if (!requireAdmin(sender)) {
                    return true;
                }
                plugin.reloadAll();
                sender.sendMessage(plugin.messages().get("reloaded"));
            }
            case "info" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.messages().get("player-only"));
                    return true;
                }
                sendInfo(player);
            }
            case "give" -> {
                if (!requireAdmin(sender)) {
                    return true;
                }
                if (args.length < 4) {
                    sender.sendMessage(plugin.messages().get("unknown-subcommand"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                Skill skill = Skill.byId(args[2]);
                if (skill == null) {
                    sender.sendMessage(plugin.messages().get("unknown-subcommand"));
                    return true;
                }
                int points;
                try {
                    points = Integer.parseInt(args[3]);
                } catch (NumberFormatException exception) {
                    sender.sendMessage(plugin.messages().get("unknown-subcommand"));
                    return true;
                }
                PlayerSkills data = plugin.data().get(target.getUniqueId());
                data.addXp(skill, (double) points * plugin.settings().xpPerPoint() * plugin.settings().costPerLevel());
                plugin.data().save(target.getUniqueId());
                sender.sendMessage(plugin.messages().get("points-given", Map.of(
                        "player", target.getName() == null ? args[1] : target.getName(),
                        "amount", String.valueOf(points))));
                reapply(target.getUniqueId());
            }
            case "reset" -> {
                if (!requireAdmin(sender)) {
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(plugin.messages().get("unknown-subcommand"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                PlayerSkills data = plugin.data().get(target.getUniqueId());
                for (Skill skill : Skill.values()) {
                    data.setLevel(skill, 0);
                    data.setXp(skill, 0);
                }
                plugin.data().save(target.getUniqueId());
                Player online = target.getPlayer();
                if (online != null) {
                    plugin.buffs().clear(online);
                }
                sender.sendMessage(plugin.messages().get("reset-done", Map.of(
                        "player", target.getName() == null ? args[1] : target.getName())));
            }
            default -> sender.sendMessage(plugin.messages().get("unknown-subcommand"));
        }
        return true;
    }

    private void sendInfo(Player player) {
        player.sendMessage(plugin.messages().get("info-header"));
        for (Skill skill : Skill.values()) {
            PlayerSkills data = plugin.data().get(player.getUniqueId());
            player.sendMessage(plugin.messages().get("info-line", Map.of(
                    "skill", skill.displayName(),
                    "level", String.valueOf(data.level(skill)),
                    "max", String.valueOf(plugin.settings().maxLevel()),
                    "available", String.valueOf(data.availablePoints(skill,
                            plugin.settings().xpPerPoint(), plugin.settings().costPerLevel())))));
        }
    }

    private void reapply(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            plugin.buffs().apply(online);
        }
    }

    private boolean requireAdmin(CommandSender sender) {
        if (!sender.hasPermission("skilltree.admin")) {
            sender.sendMessage(plugin.messages().get("no-permission"));
            return false;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            for (String sub : List.of("reload", "info", "give", "reset")) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    result.add(sub);
                }
            }
            return result;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (Skill skill : Skill.values()) {
                if (skill.id().startsWith(args[2].toLowerCase())) {
                    result.add(skill.id());
                }
            }
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("reset"))) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    result.add(player.getName());
                }
            }
        }
        return result;
    }
}

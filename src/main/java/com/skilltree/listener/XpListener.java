package com.skilltree.listener;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.BuffSpec;
import com.skilltree.skill.BuffType;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Начисление XP навыков и шансы на дополнительный дроп.
 */
public final class XpListener implements Listener {

    private final SkillTreePlugin plugin;
    private final Random random = new Random();
    private final Map<UUID, Long> lastGain = new HashMap<>();

    public XpListener(SkillTreePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        Material type = event.getBlock().getType();

        if (Tag.LOGS.isTagged(type)) {
            grant(player, Skill.WOODCUTTING, plugin.settings().xpBreakLog());
            if (chance(player, Skill.WOODCUTTING, BuffType.EXTRA_LOG)) {
                dropExtra(event.getBlock().getLocation(), new ItemStack(type));
            }
            return;
        }

        if (isOre(type)) {
            grant(player, Skill.MINING_SPEED, plugin.settings().xpBreakBlock());
            grant(player, Skill.MINING, plugin.settings().xpBreakBlock());
            if (chance(player, Skill.MINING_SPEED, BuffType.EXTRA_ORE)) {
                for (ItemStack drop : event.getBlock().getDrops(player.getInventory().getItemInMainHand(), player)) {
                    dropExtra(event.getBlock().getLocation(), drop);
                }
            }
            return;
        }

        if (isCrop(type)) {
            grant(player, Skill.FARMING, plugin.settings().xpHarvCrop());
            if (chance(player, Skill.FARMING, BuffType.EXTRA_CROP)) {
                dropExtra(event.getBlock().getLocation(), new ItemStack(type));
            }
            return;
        }

        if (isForage(type)) {
            grant(player, Skill.FORAGING, plugin.settings().xpBreakBlock());
            if (chance(player, Skill.FORAGING, BuffType.EXTRA_PLANT)) {
                dropExtra(event.getBlock().getLocation(), new ItemStack(type));
            }
            return;
        }

        grant(player, Skill.MINING, plugin.settings().xpBreakBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || killer.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        if (event.getEntity() instanceof Monster) {
            grant(killer, Skill.FIGHTING, plugin.settings().xpKillMob());
            if (chance(killer, Skill.LUCK, BuffType.EXTRA_MOB_DROP) && !event.getDrops().isEmpty()) {
                ItemStack extra = event.getDrops().get(random.nextInt(event.getDrops().size())).clone();
                event.getDrops().add(extra);
            }
        } else if (event.getEntity() instanceof Animals) {
            grant(killer, Skill.HUSBANDRY, plugin.settings().xpKillMob() / 2.0);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }
        Player player = event.getPlayer();
        grant(player, Skill.FISHING, plugin.settings().xpCatchFish());
        if (chance(player, Skill.FISHING, BuffType.EXTRA_FISH)) {
            giveOrDrop(player, new ItemStack(random.nextBoolean() ? Material.COD : Material.SALMON));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        grant(player, Skill.HUSBANDRY, 2);
        if (chance(player, Skill.HUSBANDRY, BuffType.EXTRA_WOOL)) {
            giveOrDrop(player, new ItemStack(Material.WHITE_WOOL, 1));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        grant(player, Skill.CRAFTING, plugin.settings().xpCraftItem());
        if (!event.isShiftClick() && chance(player, Skill.CRAFTING, BuffType.EXTRA_CRAFT)) {
            ItemStack result = event.getRecipe().getResult().clone();
            player.getWorld().dropItemNaturally(player.getLocation(), result);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent event) {
        Player player = event.getPlayer();
        int level = level(player, Skill.REPAIR);
        if (plugin.settings().buffEnabled("durability-save") && level > 0) {
            double reduction = Math.min(0.8, 0.10 * level);
            int reduced = (int) Math.round(event.getDamage() * (1.0 - reduction));
            event.setDamage(Math.max(0, reduced));
        }
    }

    // ------------------------------------------------------------------

    private void grant(Player player, Skill skill, double baseAmount) {
        if (baseAmount <= 0) {
            return;
        }
        double amount = baseAmount
                * plugin.settings().skillMultiplier(skill.configKey())
                * plugin.settings().globalMultiplier();
        plugin.data().get(player.getUniqueId()).addXp(skill, amount);
    }

    private int level(Player player, Skill skill) {
        return plugin.data().get(player.getUniqueId()).level(skill);
    }

    /** Шанс бонуса: perLevel × уровень навыка, но не больше 100%. */
    private boolean chance(Player player, Skill skill, BuffType type) {
        if (!plugin.settings().buffEnabled(type.configKey())) {
            return false;
        }
        int level = level(player, skill);
        if (level <= 0) {
            return false;
        }
        double perLevel = 0.0;
        for (BuffSpec spec : skill.buffs()) {
            if (spec.type() == type) {
                perLevel = spec.perLevel();
            }
        }
        if (perLevel <= 0.0) {
            return false;
        }
        return random.nextDouble() < Math.min(1.0, perLevel * level);
    }

    private void dropExtra(Location location, ItemStack stack) {
        if (location.getWorld() != null) {
            location.getWorld().dropItemNaturally(location, stack);
        }
    }

    private void giveOrDrop(Player player, ItemStack stack) {
        Map<Integer, ItemStack> left = player.getInventory().addItem(stack);
        for (ItemStack item : left.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
    }

    private boolean isCrop(Material type) {
        return type == Material.WHEAT || type == Material.CARROTS || type == Material.POTATOES
                || type == Material.BEETROOTS || type == Material.NETHER_WART || type == Material.PUMPKIN
                || type == Material.MELON || type == Material.SUGAR_CANE;
    }

    private boolean isForage(Material type) {
        return type == Material.SHORT_GRASS || type == Material.TALL_GRASS || type == Material.FERN
                || type == Material.LARGE_FERN || type == Material.DANDELION || type == Material.POPPY
                || type == Material.BROWN_MUSHROOM || type == Material.RED_MUSHROOM
                || type == Material.SWEET_BERRY_BUSH;
    }

    private boolean isOre(Material type) {
        return type.name().endsWith("_ORE") || type == Material.ANCIENT_DEBRIS;
    }
}

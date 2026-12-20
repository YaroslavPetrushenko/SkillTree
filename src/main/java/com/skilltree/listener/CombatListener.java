package com.skilltree.listener;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.Skill;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

/**
 * Боевые и бытовые бафы: урон мечом и стрелами, урон от падения,
 * сохранение зелья, время горения топлива.
 */
public final class CombatListener implements Listener {

    private final SkillTreePlugin plugin;
    private final Random random = new Random();

    public CombatListener(SkillTreePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        // Меч: +5% урона за уровень
        if (event.getDamager() instanceof Player player) {
            int level = level(player, Skill.SWORDSMANSHIP);
            if (level > 0 && plugin.settings().buffEnabled("sword-damage") && isSword(player.getInventory().getItemInMainHand())) {
                event.setDamage(event.getDamage() * (1.0 + 0.05 * level));
            }
            return;
        }

        // Стрелы: +10% урона за уровень
        if (event.getDamager() instanceof AbstractArrow arrow
                && arrow.getShooter() instanceof Player shooter) {
            int level = level(shooter, Skill.ARCHERY);
            if (level > 0 && plugin.settings().buffEnabled("arrow-damage")) {
                event.setDamage(event.getDamage() * (1.0 + 0.10 * level));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFall(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        int level = level(player, Skill.EXPLORATION);
        if (level > 0 && plugin.settings().buffEnabled("fall-reduction")) {
            double reduction = Math.min(0.9, 0.10 * level);
            event.setDamage(event.getDamage() * (1.0 - reduction));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        if (!isPotion(event.getItem())) {
            return;
        }
        int level = level(player, Skill.ALCHEMY);
        if (level <= 0 || !plugin.settings().buffEnabled("potion-save")) {
            return;
        }
        double chance = Math.min(1.0, 0.10 * level);
        if (random.nextDouble() < chance) {
            player.getInventory().addItem(event.getItem().clone());
            player.sendActionBar(net.kyori.adventure.text.Component.text("Зелье сохранено"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnaceBurn(FurnaceBurnEvent event) {
        if (!(event.getBlock().getWorld() != null)) {
            return;
        }
        int bestLevel = 0;
        for (Player player : event.getBlock().getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(event.getBlock().getLocation()) <= 4096) {
                bestLevel = Math.max(bestLevel, level(player, Skill.FUEL_EFFICIENCY));
            }
        }
        if (bestLevel > 0 && plugin.settings().buffEnabled("fuel-efficiency")) {
            double bonus = 1.0 + 0.10 * bestLevel;
            event.setBurnTime((int) Math.round(event.getBurnTime() * bonus));
        }
    }

    private int level(Player player, Skill skill) {
        return plugin.data().get(player.getUniqueId()).level(skill);
    }

    private boolean isSword(ItemStack stack) {
        return stack != null && stack.getType().name().endsWith("_SWORD");
    }

    private boolean isPotion(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Material type = stack.getType();
        return type == Material.POTION || type == Material.SPLASH_POTION || type == Material.LINGERING_POTION;
    }
}

package com.skilltree.buff;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Настоящие бафы: модификаторы атрибутов и бесконечные эффекты.
 * Модификаторы снимаются по ключу, поэтому безопасно пересчитывать сколько угодно раз.
 */
public final class BuffService {

    private final SkillTreePlugin plugin;
    private final NamespacedKey healthKey;
    private final NamespacedKey damageKey;

    public BuffService(SkillTreePlugin plugin) {
        this.plugin = plugin;
        this.healthKey = new NamespacedKey(plugin, "skill_health");
        this.damageKey = new NamespacedKey(plugin, "skill_attack_damage");
    }

    public void apply(Player player) {
        PlayerSkills data = plugin.data().get(player.getUniqueId());
        int healthLevel = data.level(Skill.DEFENSE);
        int combatLevel = data.level(Skill.FIGHTING);

        removeAttributes(player);

        if (plugin.settings().buffEnabled("max-health") && healthLevel > 0) {
            addModifier(player, Attribute.GENERIC_MAX_HEALTH, healthKey, 2.0 * healthLevel);
        }
        if (plugin.settings().buffEnabled("attack-damage") && combatLevel > 0) {
            addModifier(player, Attribute.GENERIC_ATTACK_DAMAGE, damageKey, 1.0 * combatLevel);
        }

        applyEffect(player, PotionEffectType.HASTE, data.level(Skill.MINING), plugin.settings().buffEnabled("haste"));
        applyEffect(player, PotionEffectType.SPEED, data.level(Skill.SPEED), plugin.settings().buffEnabled("speed"));
        applyEffect(player, PotionEffectType.JUMP_BOOST, data.level(Skill.JUMP), plugin.settings().buffEnabled("jump"));
        applyEffect(player, PotionEffectType.REGENERATION, data.level(Skill.VITALITY), plugin.settings().buffEnabled("regeneration"));
    }

    /** Снять всё, что выдал плагин (сброс прогресса, выключение). */
    public void clear(Player player) {
        removeAttributes(player);
        player.removePotionEffect(PotionEffectType.HASTE);
        player.removePotionEffect(PotionEffectType.SPEED);
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
        player.removePotionEffect(PotionEffectType.REGENERATION);
    }

    private void removeAttributes(Player player) {
        removeModifier(player, Attribute.GENERIC_MAX_HEALTH, healthKey);
        removeModifier(player, Attribute.GENERIC_ATTACK_DAMAGE, damageKey);
    }

    private void removeModifier(Player player, Attribute attribute, NamespacedKey key) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && instance.getModifier(key) != null) {
            instance.removeModifier(key);
        }
    }

    private void addModifier(Player player, Attribute attribute, NamespacedKey key, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(key);
        instance.addModifier(new AttributeModifier(key, amount, AttributeModifier.Operation.ADD_NUMBER));
    }

    private void applyEffect(Player player, PotionEffectType type, int level, boolean enabled) {
        if (!enabled || level <= 0) {
            return;
        }
        int amplifier = Math.max(0, level - 1);
        player.addPotionEffect(new PotionEffect(type, -1, amplifier, true, false, false));
    }
}

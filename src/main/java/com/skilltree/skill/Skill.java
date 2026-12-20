package com.skilltree.skill;

import java.util.List;
import org.bukkit.Material;

/**
 * Реестр навыков: id, ветвь, иконка, описание и бафы.
 * Все бафы реальные: атрибуты, зелья или шансы в обработчиках событий.
 */
public enum Skill {

    // --- Бой ---
    FIGHTING("fighting", Branch.COMBAT, Material.IRON_SWORD, "Бой",
            "+1 урон в ближнем бою за уровень",
            List.of(new BuffSpec(BuffType.ATTACK_DAMAGE, 1.0))),

    SWORDSMANSHIP("swordsmanship", Branch.COMBAT, Material.DIAMOND_SWORD, "Мечник",
            "+5% урона мечом за уровень",
            List.of(new BuffSpec(BuffType.SWORD_DAMAGE, 0.05))),

    ARCHERY("archery", Branch.COMBAT, Material.BOW, "Стрельба",
            "+10% урона стрел за уровень",
            List.of(new BuffSpec(BuffType.ARROW_DAMAGE, 0.10))),

    DEFENSE("defense", Branch.COMBAT, Material.SHIELD, "Защита",
            "+1 сердце здоровья за уровень",
            List.of(new BuffSpec(BuffType.MAX_HEALTH, 2.0))),

    // --- Добыча ---
    MINING("mining", Branch.GATHERING, Material.IRON_PICKAXE, "Добыча",
            "+скорость копания за уровень",
            List.of(new BuffSpec(BuffType.HASTE, 1.0))),

    WOODCUTTING("woodcutting", Branch.GATHERING, Material.IRON_AXE, "Лесоруб",
            "+10% шанс двойного бревна за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_LOG, 0.10))),

    FISHING("fishing", Branch.GATHERING, Material.FISHING_ROD, "Рыбалка",
            "+10% шанс двойного улова за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_FISH, 0.10))),

    FORAGING("foraging", Branch.GATHERING, Material.FERN, "Собиратель",
            "+10% шанс двойного растения за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_PLANT, 0.10))),

    HUSBANDRY("animal_husbandry", Branch.GATHERING, Material.SHEARS, "Животновод",
            "+10% шанс двойной шерсти за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_WOOL, 0.10))),

    // --- Крафт ---
    FARMING("farming", Branch.CRAFTING, Material.WHEAT, "Фермер",
            "+10% шанс двойного урожая за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_CROP, 0.10))),

    CRAFTING("crafting", Branch.CRAFTING, Material.CRAFTING_TABLE, "Ремесло",
            "+8% шанс двойного крафта за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_CRAFT, 0.08))),

    REPAIR("repair", Branch.CRAFTING, Material.ANVIL, "Починка",
            "-10% износа инструмента за уровень",
            List.of(new BuffSpec(BuffType.DURABILITY_SAVE, 0.10))),

    ALCHEMY("alchemy", Branch.CRAFTING, Material.BREWING_STAND, "Алхимия",
            "+10% шанс сохранить выпитое зелье",
            List.of(new BuffSpec(BuffType.POTION_SAVE, 0.10))),

    FUEL_EFFICIENCY("fuel_efficiency", Branch.CRAFTING, Material.BLAST_FURNACE, "Топливо",
            "+10% времени горения топлива за уровень",
            List.of(new BuffSpec(BuffType.FUEL_EFFICIENCY, 0.10))),

    // --- Выживание ---
    SPEED("speed", Branch.SURVIVAL, Material.FEATHER, "Скорость",
            "+скорость бега за уровень",
            List.of(new BuffSpec(BuffType.SPEED, 1.0))),

    VITALITY("healing", Branch.SURVIVAL, Material.GOLDEN_APPLE, "Живучесть",
            "постоянная регенерация за уровень",
            List.of(new BuffSpec(BuffType.REGENERATION, 1.0))),

    JUMP("jump", Branch.SURVIVAL, Material.RABBIT_FOOT, "Прыгучесть",
            "+высота прыжка за уровень",
            List.of(new BuffSpec(BuffType.JUMP, 1.0))),

    EXPLORATION("exploration", Branch.SURVIVAL, Material.COMPASS, "Исследователь",
            "-10% урона от падения за уровень",
            List.of(new BuffSpec(BuffType.FALL_REDUCTION, 0.10))),

    LUCK("taming", Branch.SURVIVAL, Material.BONE, "Удача",
            "+10% шанс двойного дропа с моба за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_MOB_DROP, 0.10))),

    MINING_SPEED("mining_speed", Branch.GATHERING, Material.GOLDEN_PICKAXE, "Быстрая добыча",
            "+5% шанс двойной руды за уровень",
            List.of(new BuffSpec(BuffType.EXTRA_ORE, 0.05)));

    private final String id;
    private final Branch branch;
    private final Material icon;
    private final String displayName;
    private final String description;
    private final List<BuffSpec> buffs;

    Skill(String id, Branch branch, Material icon, String displayName, String description, List<BuffSpec> buffs) {
        this.id = id;
        this.branch = branch;
        this.icon = icon;
        this.displayName = displayName;
        this.description = description;
        this.buffs = buffs;
    }

    public String id() {
        return id;
    }

    public Branch branch() {
        return branch;
    }

    public Material icon() {
        return icon;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public List<BuffSpec> buffs() {
        return buffs;
    }

    public String configKey() {
        return id;
    }

    public static Skill byId(String id) {
        for (Skill skill : values()) {
            if (skill.id.equalsIgnoreCase(id)) {
                return skill;
            }
        }
        return null;
    }
}

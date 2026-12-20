package com.skilltree.skill;

/**
 * Тип бафа. Часть бафов — модификаторы атрибутов (сердце, урон),
 * часть — бесконечные зелья, часть — шансы и поправки в обработчиках событий.
 */
public enum BuffType {

    MAX_HEALTH("max-health", "+2 HP за уровень"),
    ATTACK_DAMAGE("attack-damage", "+1 урон за уровень"),
    SWORD_DAMAGE("sword-damage", "+5% урона мечом за уровень"),
    HASTE("haste", "скорость копания"),
    SPEED("speed", "скорость бега"),
    JUMP("jump", "высота прыжка"),
    REGENERATION("regeneration", "регенерация"),
    ARROW_DAMAGE("arrow-damage", "+10% урона стрел за уровень"),
    FALL_REDUCTION("fall-reduction", "-10% урона от падения за уровень"),
    EXTRA_LOG("extra-log", "+10% шанс двойного бревна"),
    EXTRA_ORE("extra-ore", "+5% шанс двойной руды"),
    EXTRA_CROP("extra-crop", "+10% шанс двойного урожая"),
    EXTRA_FISH("extra-fish", "+10% шанс двойного улова"),
    EXTRA_CRAFT("extra-craft", "+8% шанс двойного крафта"),
    EXTRA_PLANT("extra-plant", "+10% шанс двойного растения"),
    EXTRA_WOOL("extra-wool", "+10% шанс двойной шерсти"),
    EXTRA_MOB_DROP("extra-mob-drop", "+10% шанс двойного дропа с моба"),
    DURABILITY_SAVE("durability-save", "-10% износа инструмента за уровень"),
    POTION_SAVE("potion-save", "+10% шанс сохранить зелье"),
    FUEL_EFFICIENCY("fuel-efficiency", "+10% времени горения топлива");

    private final String configKey;
    private final String description;

    BuffType(String configKey, String description) {
        this.configKey = configKey;
        this.description = description;
    }

    public String configKey() {
        return configKey;
    }

    public String description() {
        return description;
    }
}

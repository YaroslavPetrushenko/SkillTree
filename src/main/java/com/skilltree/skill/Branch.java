package com.skilltree.skill;

import org.bukkit.Material;

/**
 * Ветвь дерева навыков. Верхняя строка GUI — навигация по ветвям.
 */
public enum Branch {

    COMBAT("branch-combat", Material.IRON_SWORD),
    GATHERING("branch-gathering", Material.IRON_PICKAXE),
    CRAFTING("branch-crafting", Material.CRAFTING_TABLE),
    SURVIVAL("branch-survival", Material.SHIELD);

    private final String messageKey;
    private final Material icon;

    Branch(String messageKey, Material icon) {
        this.messageKey = messageKey;
        this.icon = icon;
    }

    public String messageKey() {
        return messageKey;
    }

    public Material icon() {
        return icon;
    }
}

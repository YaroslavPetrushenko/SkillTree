package com.skilltree.gui;

import com.skilltree.SkillTreePlugin;
import com.skilltree.skill.Branch;
import com.skilltree.skill.PlayerSkills;
import com.skilltree.skill.Skill;
import com.skilltree.skill.SkillState;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * GUI дерева навыков: 54 слота, верхняя строка — ветви, центр — навыки, низ — статус.
 * Все тексты берутся из messages.yml и переводятся в Component, чтобы &-коды красили.
 */
public final class SkillMenu implements InventoryHolder {

    public static final int SIZE = 54;
    private static final int SKILL_START = 10;
    private static final int STATUS_SLOT = 49;
    private static final int MAX_SKILLS_ON_PAGE = 14;
    private static final int CLOSE_SLOT = 8;

    private final SkillTreePlugin plugin;
    private final Player player;
    private Branch branch = Branch.COMBAT;
    private Inventory inventory;

    public SkillMenu(SkillTreePlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void open(Branch target) {
        this.branch = target;
        rebuild();
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    private void rebuild() {
        this.inventory = Bukkit.createInventory(this, SIZE, plugin.messages().guiComponent("title"));
        fill(this.inventory);
    }

    /** Перерисовать открытое окно без закрытия: живые очки и шкала прогресса. */
    public void refresh() {
        if (this.inventory != null) {
            fill(this.inventory);
        }
    }

    private void fill(Inventory inv) {
        ItemStack filler = nameOnly(Material.GRAY_STAINED_GLASS_PANE, Component.empty());
        for (int i = 0; i < SIZE; i++) {
            inv.setItem(i, filler);
        }

        for (Branch value : Branch.values()) {
            inv.setItem(value.ordinal(), branchIcon(value));
        }
        inv.setItem(4, pointsIcon());

        List<Skill> skills = plugin.registry().byBranch(branch);
        for (int i = 0; i < skills.size() && i < MAX_SKILLS_ON_PAGE; i++) {
            inv.setItem(slotFor(i), skillIcon(skills.get(i)));
        }
        inv.setItem(STATUS_SLOT, statusIcon());
        inv.setItem(CLOSE_SLOT, closeIcon());
    }

    private int slotFor(int index) {
        return SKILL_START + (index % 7) + (index / 7) * 9;
    }

    private ItemStack branchIcon(Branch value) {
        ItemStack stack = new ItemStack(value.icon());
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (value == branch) {
                meta.displayName(plugin.messages().guiComponent("branch-active",
                        Map.of("name", plugin.messages().gui(value.messageKey()))));
                meta.setEnchantmentGlintOverride(true);
            } else {
                meta.displayName(plugin.messages().guiComponent(value.messageKey()));
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack closeIcon() {
        ItemStack stack = new ItemStack(Material.BARRIER);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.messages().guiComponent("close"));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack pointsIcon() {
        ItemStack stack = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta meta = stack.getItemMeta();
        PlayerSkills data = data();
        String value = String.valueOf(data.globalAvailable(
                plugin.settings().xpPerPoint(), plugin.settings().costPerLevel()));
        if (meta != null) {
            meta.displayName(plugin.messages().guiComponent("branch-info", Map.of("points", value)));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack statusIcon() {
        ItemStack stack = new ItemStack(Material.BOOK);
        ItemMeta meta = stack.getItemMeta();
        PlayerSkills data = data();
        int available = data.globalAvailable(plugin.settings().xpPerPoint(), plugin.settings().costPerLevel());
        int total = data.globalEarned(plugin.settings().xpPerPoint());
        if (meta != null) {
            meta.displayName(plugin.messages().guiComponent("status-points",
                    Map.of("available", String.valueOf(available), "total", String.valueOf(total))));
            var cfg = plugin.settings();
            List<Component> lore = new ArrayList<>();
            lore.add(plugin.messages().guiComponent("status-hint"));
            lore.add(plugin.messages().guiComponent("status-separator"));
            lore.add(plugin.messages().guiComponent("status-earn-header"));
            lore.add(plugin.messages().guiComponent("status-earn-mobs", Map.of(
                    "kill", String.valueOf(cfg.xpKillMob()),
                    "block", String.valueOf(cfg.xpBreakBlock()))));
            lore.add(plugin.messages().guiComponent("status-earn-crops", Map.of(
                    "crop", String.valueOf(cfg.xpHarvCrop()),
                    "fish", String.valueOf(cfg.xpCatchFish()))));
            lore.add(plugin.messages().guiComponent("status-earn-craft", Map.of(
                    "craft", String.valueOf(cfg.xpCraftItem()))));
            lore.add(plugin.messages().guiComponent("status-separator"));
            lore.add(plugin.messages().guiComponent("status-point-price", Map.of(
                    "xp", String.valueOf(cfg.xpPerPoint()))));
            lore.add(plugin.messages().guiComponent("status-spend-hint"));
            meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack skillIcon(Skill skill) {
        SkillState state = state(skill);
        PlayerSkills data = data();
        int level = data.level(skill);
        int max = plugin.settings().maxLevel();
        int xpPerPoint = plugin.settings().xpPerPoint();
        int cost = plugin.settings().costPerLevel();
        int available = data.globalAvailable(xpPerPoint, cost);

        String nameKey = switch (state) {
            case LOCKED -> "locked-name";
            case MAXED -> "maxed-name";
            case AVAILABLE -> "available-name";
            case NO_POINTS -> "no-points-name";
            case PROGRESS -> "progress-name";
        };

        ItemStack stack = new ItemStack(state == SkillState.LOCKED ? Material.BARRIER : skill.icon());
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }

        meta.displayName(plugin.messages().guiComponent(nameKey, Map.of(
                "skill", skill.displayName(),
                "level", String.valueOf(level),
                "max", String.valueOf(max))));

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.messages().guiComponent("lore-description",
                Map.of("description", skill.description())));

        double progress = data.progressToNextPoint(skill, xpPerPoint, cost, available);
        int remainder = data.xp(skill) % Math.max(1, xpPerPoint);
        lore.add(plugin.messages().guiComponent("lore-progress", Map.of(
                "bar", bar(progress),
                "percent", String.valueOf(Math.round(progress * 100)),
                "xp", String.valueOf(remainder),
                "next", String.valueOf(Math.max(1, xpPerPoint)))));

        if (state == SkillState.MAXED) {
            lore.add(plugin.messages().guiComponent("lore-max"));
        } else if (state == SkillState.LOCKED) {
            lore.add(plugin.messages().guiComponent("locked-lore"));
        } else {
            String pointsKey = available >= cost ? "lore-points-ready" : "lore-points-missing";
            lore.add(plugin.messages().guiComponent(pointsKey, Map.of(
                    "available", String.valueOf(available),
                    "cost", String.valueOf(cost))));
            lore.add(plugin.messages().guiComponent("status-level", Map.of(
                    "level", String.valueOf(level),
                    "max", String.valueOf(max))));
        }
        meta.lore(lore);


        stack.setItemMeta(meta);
        return stack;
    }

    /** Шкала прогресса: 10 делений, заполнение зелёным, остаток тёмно-серым. */
    private String bar(double progress) {
        int filled = (int) Math.round(Math.max(0, Math.min(1, progress)) * 10);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            if (i == filled) {
                builder.append("&8");
            }
            builder.append(i < filled ? '\u25A0' : '\u25A1');
        }
        return builder.toString();
    }

    private SkillState state(Skill skill) {
        if (!enabled(skill)) {
            return SkillState.LOCKED;
        }
        PlayerSkills data = data();
        if (data.level(skill) >= plugin.settings().maxLevel()) {
            return SkillState.MAXED;
        }
        int available = data.globalAvailable(plugin.settings().xpPerPoint(), plugin.settings().costPerLevel());
        if (available >= plugin.settings().costPerLevel()) {
            return SkillState.AVAILABLE;
        }
        if (data.xp(skill) > 0) {
            return SkillState.PROGRESS;
        }
        return SkillState.NO_POINTS;
    }

    private boolean enabled(Skill skill) {
        for (var spec : skill.buffs()) {
            if (plugin.settings().buffEnabled(spec.type().configKey())) {
                return true;
            }
        }
        return false;
    }

    private PlayerSkills data() {
        return plugin.data().get(player.getUniqueId());
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= SIZE) {
            return;
        }
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot < Branch.values().length) {
            open(Branch.values()[slot]);
            return;
        }
        List<Skill> skills = plugin.registry().byBranch(branch);
        for (int i = 0; i < skills.size() && i < MAX_SKILLS_ON_PAGE; i++) {
            if (slotFor(i) != slot) {
                continue;
            }
            Skill skill = skills.get(i);
            if (event.getClick() == ClickType.RIGHT) {
                player.sendMessage(plugin.messages().get("info-line", Map.of(
                        "skill", skill.displayName(),
                        "level", String.valueOf(data().level(skill)),
                        "max", String.valueOf(plugin.settings().maxLevel()),
                        "available", String.valueOf(data().globalAvailable(
                                plugin.settings().xpPerPoint(), plugin.settings().costPerLevel())))));
                return;
            }
            levelUp(skill);
            return;
        }
    }

    public void levelUp(Skill skill) {
        SkillState state = state(skill);
        if (state == SkillState.LOCKED) {
            player.sendMessage(plugin.messages().get("skill-disabled"));
            return;
        }
        if (state == SkillState.MAXED) {
            player.sendMessage(plugin.messages().get("max-level"));
            return;
        }
        PlayerSkills data = data();
        int cost = plugin.settings().costPerLevel();
        int available = data.globalAvailable(plugin.settings().xpPerPoint(), cost);
        if (available < cost) {
            player.sendMessage(plugin.messages().get("no-points", Map.of(
                    "cost", String.valueOf(cost),
                    "available", String.valueOf(available))));
            return;
        }
        data.setLevel(skill, data.level(skill) + 1);
        plugin.data().save(player.getUniqueId());
        plugin.buffs().apply(player);
        player.sendMessage(plugin.messages().get("level-up", Map.of(
                "skill", skill.displayName(),
                "level", String.valueOf(data.level(skill)))));
        rebuild();
    }

    private static ItemStack nameOnly(Material material, Component name) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}

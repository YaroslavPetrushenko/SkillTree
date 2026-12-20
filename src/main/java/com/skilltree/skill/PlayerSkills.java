package com.skilltree.skill;

import java.util.EnumMap;
import java.util.Map;

/**
 * Прогресс одного игрока: накопленный XP и купленные уровни по каждому навыку.
 * Очки навыка считаются из XP, поэтому отдельный счётчик не нужен.
 */
public final class PlayerSkills {

    private final Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
    private final Map<Skill, Integer> levels = new EnumMap<>(Skill.class);

    public int xp(Skill skill) {
        return xp.getOrDefault(skill, 0);
    }

    public void setXp(Skill skill, int value) {
        xp.put(skill, Math.max(0, value));
    }

    public int level(Skill skill) {
        return levels.getOrDefault(skill, 0);
    }

    public void setLevel(Skill skill, int value) {
        levels.put(skill, Math.max(0, value));
    }

    public void addXp(Skill skill, double amount) {
        int gained = (int) Math.round(amount);
        if (gained <= 0) {
            return;
        }
        xp.put(skill, xp(skill) + gained);
    }

    /** Сколько очков этого навыка ещё не потрачено. */
    public int availablePoints(Skill skill, int xpPerPoint, int costPerLevel) {
        int earned = xp(skill) / Math.max(1, xpPerPoint);
        int spent = level(skill) * Math.max(1, costPerLevel);
        return Math.max(0, earned - spent);
    }

    public int totalEarned(Skill skill, int xpPerPoint) {
        return xp(skill) / Math.max(1, xpPerPoint);
    }

    /** Сумма доступных очков по всем навыкам — для статуса в GUI. */
    public int totalAvailable(int xpPerPoint, int costPerLevel) {
        int sum = 0;
        for (Skill skill : Skill.values()) {
            sum += availablePoints(skill, xpPerPoint, costPerLevel);
        }
        return sum;
    }

    /**
     * Общий пул очков: сколько очков игрок заработал за всё время минус потраченные
     * на любые навыки. Тратить можно куда угодно — это одна валюта на всё дерево.
     */
    public int globalAvailable(int xpPerPoint, int costPerLevel) {
        int pointCost = Math.max(1, xpPerPoint);
        int levelCost = Math.max(1, costPerLevel);
        int earned = 0;
        int spent = 0;
        for (Skill skill : Skill.values()) {
            earned += xp(skill) / pointCost;
            spent += level(skill) * levelCost;
        }
        return Math.max(0, earned - spent);
    }

    /** Сколько очков игрок заработал всего (без вычета потраченных). */
    public int globalEarned(int xpPerPoint) {
        int pointCost = Math.max(1, xpPerPoint);
        int sum = 0;
        for (Skill skill : Skill.values()) {
            sum += xp(skill) / pointCost;
        }
        return sum;
    }

    /** Прогресс до следующего очка: 100%, если очко уже можно тратить. */
    public double progressToNextPoint(Skill skill, int xpPerPoint, int costPerLevel, int globalAvailable) {
        if (globalAvailable >= Math.max(1, costPerLevel)) {
            return 1.0;
        }
        int pointCost = Math.max(1, xpPerPoint);
        return (double) (xp(skill) % pointCost) / pointCost;
    }

    public int totalEarnedAll(int xpPerPoint) {
        int sum = 0;
        for (Skill skill : Skill.values()) {
            sum += totalEarned(skill, xpPerPoint);
        }
        return sum;
    }

    /** Сколько XP внутри текущего очка — для полоски прогресса. */
    public double progressToNextPoint(Skill skill, int xpPerPoint) {
        int remainder = xp(skill) % Math.max(1, xpPerPoint);
        return (double) remainder / Math.max(1, xpPerPoint);
    }

    public Map<Skill, Integer> xpView() {
        return Map.copyOf(xp);
    }

    public Map<Skill, Integer> levelView() {
        return Map.copyOf(levels);
    }
}

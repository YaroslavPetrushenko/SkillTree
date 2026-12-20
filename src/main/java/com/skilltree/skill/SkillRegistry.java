package com.skilltree.skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Реестр навыков для GUI и команд: выборки по ветви и по id.
 */
public final class SkillRegistry {

    private final List<Skill> all = List.of(Skill.values());

    public List<Skill> all() {
        return Collections.unmodifiableList(all);
    }

    public List<Skill> byBranch(Branch branch) {
        List<Skill> result = new ArrayList<>();
        for (Skill skill : all) {
            if (skill.branch() == branch) {
                result.add(skill);
            }
        }
        return result;
    }

    public Skill byId(String id) {
        return Skill.byId(id);
    }

    public int maxLevel() {
        return all.size() == 0 ? 0 : 5;
    }
}

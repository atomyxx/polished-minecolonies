package dev.afana.minecoloniesbeauty.skills;

import java.util.ArrayList;
import java.util.List;

/** Ordered, two-skill selection; the newest click replaces the oldest selection. */
public final class SkillSelection {
    private final List<String> selected = new ArrayList<>();
    public void toggle(String skill) {
        if (selected.remove(skill)) return;
        if (selected.size() == 2) selected.remove(0);
        selected.add(skill);
    }
    public List<String> selected() { return List.copyOf(selected); }
    public List<ProfessionSkills.Entry> entries(String hovered) {
        List<String> filter = selected.isEmpty() ? List.of(hovered) : selected;
        return ProfessionSkills.all().stream().filter(entry -> filter.stream().allMatch(entry::uses)).toList();
    }
}

package dev.afana.minecoloniesbeauty.skills;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SkillSelectionTest {
    @Test void thirdClickReplacesOldestAndClickingSelectedRemovesIt() {
        var selection = new SkillSelection();
        selection.toggle("agility"); selection.toggle("dexterity"); selection.toggle("focus");
        assertEquals(List.of("dexterity", "focus"), selection.selected());
        selection.toggle("dexterity");
        assertEquals(List.of("focus"), selection.selected());
        selection.toggle("focus");
        assertTrue(selection.selected().isEmpty());
    }
    @Test void pairMatchesBothOrdersAndIgnoresUnrelatedHoveredSkill() {
        var selection = new SkillSelection();
        selection.toggle("agility"); selection.toggle("dexterity");
        var entries = selection.entries("strength");
        assertTrue(entries.stream().anyMatch(e -> e.translationKey().endsWith(".planter")));
        assertTrue(entries.stream().anyMatch(e -> e.translationKey().endsWith(".florist")));
        assertTrue(entries.stream().allMatch(e -> e.uses("agility") && e.uses("dexterity")));
        selection.toggle("agility");
        assertEquals(ProfessionSkills.forSkill("dexterity"), selection.entries("focus"));
    }
}


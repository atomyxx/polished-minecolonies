package dev.afana.minecoloniesbeauty.skills;

import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class ProfessionSkillsTest {
    @Test void agilityIncludesPrimaryAndSecondaryProfessionsInCorrectOrder() {
        var rows = ProfessionSkills.forSkill("agility").stream()
            .collect(Collectors.toMap(ProfessionSkills.Entry::translationKey, e -> e));
        assertEquals("agility", rows.get("com.minecolonies.job.deliveryman").primary());
        assertEquals("adaptability", rows.get("com.minecolonies.job.deliveryman").secondary());
        assertEquals("agility", rows.get("com.minecolonies.job.planter").primary());
        assertEquals("dexterity", rows.get("com.minecolonies.job.planter").secondary());
        assertEquals("dexterity", rows.get("com.minecolonies.job.florist").primary());
        assertEquals("agility", rows.get("com.minecolonies.job.florist").secondary());
        assertEquals("focus", rows.get("com.minecolonies.job.fisherman").primary());
        assertEquals("agility", rows.get("com.minecolonies.job.fisherman").secondary());
        assertFalse(rows.containsKey("com.minecolonies.job.miner"));
    }
    @Test void catalogHasUniqueJobsAndValidSkills() {
        Set<String> skills = Set.of("athletics", "dexterity", "strength", "agility", "stamina", "mana",
            "adaptability", "focus", "creativity", "knowledge", "intelligence");
        var all = ProfessionSkills.all();
        assertEquals(49, all.size());
        assertEquals(all.size(), all.stream().map(ProfessionSkills.Entry::translationKey).distinct().count());
        for (var entry : all) {
            assertTrue(skills.contains(entry.primary()), entry.toString());
            assertTrue(skills.contains(entry.secondary()), entry.toString());
        }
        for (String skill : skills) assertFalse(ProfessionSkills.forSkill(skill).isEmpty(), skill);
    }
    @Test void identicalPrimaryAndSecondaryDoesNotDuplicateProfession() {
        assertEquals(1, ProfessionSkills.forSkill("intelligence").stream()
            .filter(e -> e.translationKey().equals("com.minecolonies.job.student")).count());
        assertTrue(ProfessionSkills.forSkill("unknown").isEmpty());
    }
}

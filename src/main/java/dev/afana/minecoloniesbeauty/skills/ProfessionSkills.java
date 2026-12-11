package dev.afana.minecoloniesbeauty.skills;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/** Version-specific facts isolated from the GUI adapter to simplify future ports. */
public final class ProfessionSkills {
    public record Entry(String translationKey, String primary, String secondary) {
        public boolean uses(String skill) {
            return primary.equals(skill) || secondary.equals(skill);
        }
    }
    private static final List<Entry> ENTRIES = load();

    public static List<Entry> all() { return ENTRIES; }
    public static List<Entry> forSkill(String skill) {
        return ENTRIES.stream().filter(entry -> entry.uses(skill)).toList();
    }
    private static List<Entry> load() {
        try (var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                ProfessionSkills.class.getResourceAsStream("/data/polishedminecolonies/profession_skills.csv")),
                StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> !line.isBlank() && !line.startsWith("#"))
                .map(line -> {
                    String[] columns = line.split(",");
                    if (columns.length != 3) throw new IllegalArgumentException("Invalid skill row: " + line);
                    return new Entry(columns[0], columns[1], columns[2]);
                }).toList();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to load profession skills", e);
        }
    }
    private ProfessionSkills() { }
}

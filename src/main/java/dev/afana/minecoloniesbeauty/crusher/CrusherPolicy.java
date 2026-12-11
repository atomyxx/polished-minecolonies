package dev.afana.minecoloniesbeauty.crusher;

import dev.afana.minecoloniesbeauty.composter.StockRules;
import net.minecraft.nbt.CompoundTag;
import java.util.HashMap;
import java.util.Map;

/** Additive data only: never replaces the original mode or daily limit. */
public final class CrusherPolicy {
    public record Rule(boolean enabled, int reserve) { }
    public boolean initialized;
    public int general;
    public final Map<String, Rule> rules = new HashMap<>();
    public Rule rule(String id) { return rules.getOrDefault(id, new Rule(false, -1)); }
    public int reserve(String id) { return StockRules.effective(rule(id).reserve(), general); }
    public CompoundTag save() {
        var tag = new CompoundTag();
        tag.putBoolean("initialized", initialized); tag.putInt("general", general);
        var entries = new CompoundTag();
        rules.forEach((id, rule) -> {
            var entry = new CompoundTag(); entry.putBoolean("enabled", rule.enabled()); entry.putInt("reserve", rule.reserve());
            entries.put(id, entry);
        });
        tag.put("recipes", entries); return tag;
    }
    public void load(CompoundTag tag) {
        initialized = tag.getBoolean("initialized"); general = Math.max(0, Math.min(StockRules.MAX, tag.getInt("general")));
        rules.clear(); var entries = tag.getCompound("recipes");
        for (String id : entries.getAllKeys()) {
            if (rules.size() >= 4096) break;
            var entry = entries.getCompound(id);
            int reserve = entry.contains("reserve", 3) ? entry.getInt("reserve") : -1;
            if (id.matches("[a-f0-9]{64}") && StockRules.valid(reserve)) rules.put(id, new Rule(entry.getBoolean("enabled"), reserve));
        }
    }
}

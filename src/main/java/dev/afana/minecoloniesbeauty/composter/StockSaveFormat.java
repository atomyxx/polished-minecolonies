package dev.afana.minecoloniesbeauty.composter;

import net.minecraft.nbt.CompoundTag;

public final class StockSaveFormat {
    public static void write(CompoundTag tag, int fallback, int override) {
        if (fallback < 0) return;
        tag.putInt("leftover", fallback);
        tag.putInt("minecoloniesbeauty_override", override);
    }
    public static int readOverride(CompoundTag tag) {
        if (!tag.contains("minecoloniesbeauty_override", 3)) return -1;
        int value = tag.getInt("minecoloniesbeauty_override");
        return value >= 0 && StockRules.valid(value) ? value : -1;
    }
    private StockSaveFormat() { }
}

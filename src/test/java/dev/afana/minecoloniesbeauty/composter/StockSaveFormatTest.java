package dev.afana.minecoloniesbeauty.composter;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StockSaveFormatTest {
    @Test void vanillaReaderGetsGeneralReserveAndAddonCanRestoreOverride() {
        for (int override : new int[]{0, 4, 64}) {
            CompoundTag tag = new CompoundTag();
            StockSaveFormat.write(tag, 16, override);
            assertEquals(16, tag.getInt("leftover"));
            assertEquals(override, StockSaveFormat.readOverride(tag));
        }
    }
    @Test void ordinaryAndMalformedRequestsAreNotOverridden() {
        CompoundTag tag = new CompoundTag(); tag.putInt("leftover", 24);
        StockSaveFormat.write(tag, -1, 0);
        assertEquals(24, tag.getInt("leftover"));
        assertEquals(-1, StockSaveFormat.readOverride(tag));
        tag.putInt("minecoloniesbeauty_override", -123);
        assertEquals(-1, StockSaveFormat.readOverride(tag));
    }
    @Test void blankFieldMeansInheritAndZeroIsAnExplicitOverride() {
        assertEquals(-1, StockInput.parse(""));
        assertEquals(0, StockInput.parse("0"));
        assertEquals(9999, StockInput.parse("9999"));
        assertEquals("", StockInput.display(-1));
        assertThrows(IllegalArgumentException.class, () -> StockInput.parse("-1"));
        assertThrows(IllegalArgumentException.class, () -> StockInput.parse("3.5"));
    }
}

package dev.afana.minecoloniesbeauty.students;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Optional citizen metadata; removing the addon leaves native assignments intact. */
public record PreviousWorkplace(BlockPos position, String job) {
    public interface Access {
        PreviousWorkplace beauty$previousWorkplace();
        void beauty$previousWorkplace(PreviousWorkplace value);
    }
    public CompoundTag save() {
        var tag = new CompoundTag(); tag.putLong("position",position.asLong()); tag.putString("job",job); return tag;
    }
    public static PreviousWorkplace load(CompoundTag tag) {
        return tag.contains("position") && !tag.getString("job").isBlank()
            ? new PreviousWorkplace(BlockPos.of(tag.getLong("position")),tag.getString("job")) : null;
    }
}

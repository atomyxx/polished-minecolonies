package dev.afana.minecoloniesbeauty.students;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PreviousWorkplaceTest {
    @Test void persistsPositionAndJobWithoutDependingOnHistory(){
        var before=new PreviousWorkplace(new BlockPos(-47,65,120),"minecolonies:builder");
        assertEquals(before,PreviousWorkplace.load(before.save()));
    }
    @Test void absentOrIncompleteMetadataDoesNotInventAWorkplace(){
        assertNull(PreviousWorkplace.load(new CompoundTag()));
        var tag=new CompoundTag();tag.putString("job","minecolonies:builder");assertNull(PreviousWorkplace.load(tag));
        tag=new CompoundTag();tag.putLong("position",0);assertNull(PreviousWorkplace.load(tag));
    }
}

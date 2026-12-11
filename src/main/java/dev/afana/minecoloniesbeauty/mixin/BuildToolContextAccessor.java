package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.structurize.client.gui.WindowExtendedBuildTool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=WindowExtendedBuildTool.class,remap=false)
public interface BuildToolContextAccessor {
    @Accessor("depth") static String beauty$depth(){throw new AssertionError();}
    @Accessor("currentBlueprintCat") static String beauty$category(){throw new AssertionError();}
}

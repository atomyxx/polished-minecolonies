package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.ScrollingList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value = ScrollingList.class, remap = false)
public interface RecipeListProviderAccessor {
    @Accessor("dataProvider") ScrollingList.DataProvider beauty$provider();
    @Accessor("childSpacing") int beauty$childSpacing();
}

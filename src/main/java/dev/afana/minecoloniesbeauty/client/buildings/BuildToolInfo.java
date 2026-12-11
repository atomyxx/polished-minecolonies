package dev.afana.minecoloniesbeauty.client.buildings;
import com.ldtteam.blockui.BOScreen;
import com.ldtteam.blockui.controls.ButtonVanilla;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.structurize.client.gui.WindowExtendedBuildTool;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.mixin.BuildToolContextAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="polishedminecolonies",value=Dist.CLIENT)
public final class BuildToolInfo {
    @SubscribeEvent public static void init(ScreenEvent.Init.Post event){
        if(!ClientConfig.BUILDING_SCROLL.get() || !(event.getScreen() instanceof BOScreen screen)
            || !(screen.getWindow() instanceof WindowExtendedBuildTool tool) || tool.findPaneByID("beautyBuildingsInfo")!=null)return;
        var button=new ButtonVanilla();button.setID("beautyBuildingsInfo");button.setPosition(tool.getWidth()-25,5);button.setSize(18,18);
        button.setText(Component.literal("i"));button.setHandler(b->{
            var blueprint=tool.selectedBlueprint;
            String[] category=BuildToolContextAccessor.beauty$category().split(":");
            var block=category.length<2?null:net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValues().stream()
                .filter(value->value.getDescriptionId().equals(category[1])).findFirst().orElse(null);
            if(block==null && category.length>=2 && blueprint!=null)block=blueprint.getBlockState(blueprint.getPrimaryBlockOffset()).getBlock();
            Minecraft.getInstance().setScreen(new BuildingScrollScreen(screen,BuildToolContextAccessor.beauty$depth(),block));
        });tool.addChild(button);
        PaneBuilders.tooltipBuilder().hoverPane(button).append(Component.literal("Buildings info")).build();
    }
}

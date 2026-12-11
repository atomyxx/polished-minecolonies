package dev.afana.minecoloniesbeauty.map;
import com.minecolonies.core.tileentities.TileEntityColonyBuilding;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import java.util.List;
public final class TeleportMapItem extends Item {
    public static final String DIMENSION="beauty_dimension";
    public TeleportMapItem(Properties properties){super(properties);}
    @Override public boolean isFoil(ItemStack stack){return true;}
    @Override public InteractionResult onItemUseFirst(ItemStack stack,UseOnContext context){
        // Hut blocks consume normal right-clicks before Item.useOn; bind before opening their GUI.
        return context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TileEntityColonyBuilding
            ? useOn(context) : InteractionResult.PASS;
    }
    @Override public InteractionResult useOn(UseOnContext context){
        var player=context.getPlayer();if(player==null)return InteractionResult.PASS;
        var world=context.getLevel();var stack=context.getItemInHand();
        if(world.getBlockEntity(context.getClickedPos()) instanceof TileEntityColonyBuilding building&&building.getColonyId()>0){
            var tag=stack.getOrCreateTag();tag.putInt("colony",building.getColonyId());tag.putString(DIMENSION,world.dimension().location().toString());
            if(!world.isClientSide)player.displayClientMessage(Component.literal("Colony Map 2 linked to this colony."),true);
        }else if(world.isClientSide)ColonyMapItems.openClient.accept(stack);
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);if(world.isClientSide)ColonyMapItems.openClient.accept(stack);
        return InteractionResultHolder.sidedSuccess(stack,world.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> lines,TooltipFlag flag){
        lines.add(Component.literal("Use on a colony building to link this map."));
        lines.add(Component.literal("Select a building or citizen on the map, then click Teleport."));
    }
}

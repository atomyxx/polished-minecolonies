package dev.afana.minecoloniesbeauty.client.map;
import com.ldtteam.blockui.BOScreen;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.map.WindowColonyMap;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.map.*;
import dev.afana.minecoloniesbeauty.mixin.ColonyMapAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
@net.neoforged.fml.common.EventBusSubscriber(modid="polishedminecolonies",value=Dist.CLIENT)
public final class TeleportColonyMap extends WindowColonyMap {
    private final int colonyId;
    private Button teleport;
    private boolean citizen;
    private int citizenId;
    private BlockPos building=BlockPos.ZERO;
    private long pending;
    private boolean waiting;
    private double pressX,pressY;
    private boolean selecting,dragged;
    private TeleportColonyMap(com.minecolonies.api.colony.buildings.workerbuildings.ITownHallView hall){super(false,hall);colonyId=hall.getColony().getID();}
    public static void open(ItemStack stack){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        var tag=com.minecolonies.api.items.component.ColonyId.readFromItemStack(stack);
        if(!tag.hasColonyId()){mc.player.displayClientMessage(Component.literal("Use Colony Map 2 on a colony building to link it first."),true);return;}
        if(!mc.level.dimension().equals(tag.dimension())){mc.player.displayClientMessage(Component.literal("This map is linked to a different dimension."),true);return;}
        var colony=IColonyManager.getInstance().getColonyView(tag.id(),mc.level.dimension());
        if(colony==null||colony.getClientBuildingManager().getTownHall()==null){mc.player.displayClientMessage(Component.literal("Colony map data is unavailable. Visit the colony and try again."),true);return;}
        MapTeleportNetwork.receiver=TeleportColonyMap::receive;
        new TeleportColonyMap(colony.getClientBuildingManager().getTownHall()).open();
    }
    @SubscribeEvent public static void click(ScreenEvent.MouseButtonPressed.Pre event){
        if(!(event.getScreen() instanceof BOScreen screen)||!(screen.getWindow() instanceof TeleportColonyMap window))return;
        if(window.teleport!=null&&window.teleport.mouseClicked(event.getMouseX(),event.getMouseY(),event.getButton())){event.setCanceled(true);return;}
        window.teleport=null;
        window.selecting=event.getButton()==0;window.dragged=false;window.pressX=event.getMouseX();window.pressY=event.getMouseY();
    }
    @SubscribeEvent public static void drag(ScreenEvent.MouseDragged.Pre event){
        if(event.getScreen() instanceof BOScreen screen&&screen.getWindow() instanceof TeleportColonyMap window&&window.selecting
            &&Math.hypot(event.getMouseX()-window.pressX,event.getMouseY()-window.pressY)>4)window.dragged=true;
    }
    @SubscribeEvent public static void release(ScreenEvent.MouseButtonReleased.Pre event){
        if(!(event.getScreen() instanceof BOScreen screen)||!(screen.getWindow() instanceof TeleportColonyMap window))return;
        boolean click=window.selecting&&!window.dragged&&Math.hypot(event.getMouseX()-window.pressX,event.getMouseY()-window.pressY)<=4;
        window.selecting=false;
        if(!click)return;
        if(event.getButton()!=0||!dev.afana.minecoloniesbeauty.ServerConfig.SPEC.isLoaded()
            ||!dev.afana.minecoloniesbeauty.ServerConfig.COLONY_MAP_TELEPORT.get()||window.waiting)return;
        var access=(ColonyMapAccessor)(Object)window;boolean found=false;
        for(var entry:access.beauty$citizens().entrySet())if(entry.getValue().isVisible()&&entry.getValue().wasCursorInPane()){
            window.citizen=true;window.citizenId=entry.getKey().getId();found=true;break;
        }
        if(!found)for(var entry:access.beauty$buildings().entrySet())if(entry.getValue().icon.isVisible()&&entry.getValue().icon.wasCursorInPane()){
            window.citizen=false;window.building=entry.getKey().getID();found=true;break;
        }
        if(found){
            var mc=Minecraft.getInstance();int width=mc.getWindow().getGuiScaledWidth(),height=mc.getWindow().getGuiScaledHeight();
            window.teleport=Button.builder(Component.literal("Teleport"),b->window.send()).bounds(Math.max(0,Math.min(width-84,(int)event.getMouseX()+10)),Math.max(0,Math.min(height-22,(int)event.getMouseY()+10)),84,20).build();
        }
    }
    @SubscribeEvent public static void render(ScreenEvent.Render.Post event){
        if(!(event.getScreen() instanceof BOScreen screen)||!(screen.getWindow() instanceof TeleportColonyMap window)||window.teleport==null)return;
        var g=event.getGuiGraphics();g.flush();com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        g.pose().pushPose();g.pose().translate(0,0,500);window.teleport.render(g,event.getMouseX(),event.getMouseY(),event.getPartialTick());g.pose().popPose();
    }
    @SubscribeEvent public static void scroll(ScreenEvent.MouseScrolled.Pre event){
        if(event.getScreen() instanceof BOScreen screen&&screen.getWindow() instanceof TeleportColonyMap window)window.teleport=null;
    }
    @SubscribeEvent public static void escape(ScreenEvent.KeyPressed.Pre event){
        if(event.getKeyCode()==256 && event.getScreen() instanceof BOScreen screen && screen.getWindow() instanceof TeleportColonyMap window){
            com.ldtteam.blockui.Pane.clearFocus(); window.close(); event.setCanceled(true);
        }
    }
    private void send(){
        var connection=Minecraft.getInstance().getConnection();
        if(connection==null||!MapTeleportNetwork.CHANNEL.isRemotePresent(connection.getConnection())){message("Install the addon on the server to teleport.");return;}
        waiting=true;teleport.active=false;pending=java.util.concurrent.ThreadLocalRandom.current().nextLong();
        MapTeleportNetwork.CHANNEL.sendToServer(new MapTeleportNetwork.Request(colonyId,citizen,citizenId,building,pending));
    }
    private static void receive(MapTeleportNetwork.Result result){
        if(Minecraft.getInstance().screen instanceof BOScreen screen&&screen.getWindow() instanceof TeleportColonyMap window&&window.waiting&&window.pending==result.token()){
            window.waiting=false;window.teleport=null;if(result.success())window.close();else window.message(result.message());
        }
    }
    private void message(String text){var player=Minecraft.getInstance().player;if(player!=null)player.displayClientMessage(Component.literal(text),true);}
}


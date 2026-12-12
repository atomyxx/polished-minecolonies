package dev.afana.minecoloniesbeauty.client.warehouse;
import dev.afana.minecoloniesbeauty.warehouse.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public final class WarehouseEquipmentScreen extends AbstractContainerScreen<WarehouseEquipmentMenu> implements WarehouseInventoryScreenMarker {
    private com.ldtteam.blockui.BOScreen frame;
    private Button open;
    private double contentScale=1;
    public WarehouseEquipmentScreen(WarehouseEquipmentMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=190;imageHeight=244;}
    @Override protected void init(){
        int actualWidth=minecraft.getWindow().getGuiScaledWidth(),actualHeight=minecraft.getWindow().getGuiScaledHeight();
        var building=com.minecolonies.api.colony.IColonyManager.getInstance().getBuildingView(minecraft.level.dimension(),menu.pos);
        if(building!=null){frame=new WarehouseInventoryWindow(building,false).getScreen();frame.init(minecraft,actualWidth,actualHeight);frame.tick();contentScale=frame.getWindow().getRenderType().calcRenderScale(minecraft.getWindow(),frame.getWindow())/minecraft.getWindow().getGuiScale();}
        width=(int)Math.round(actualWidth/contentScale);height=(int)Math.round(actualHeight/contentScale);super.init();
        open=addRenderableWidget(Button.builder(Component.literal("Open storage"),b->WarehouseIntegration.CHANNEL.sendToServer(new WarehouseIntegration.Open(menu.pos)))
            .bounds(leftPos+30,topPos+107,130,18).build());
    }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderBg(g, partial, mx, my);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        g.drawWordWrap(font,Component.literal("Place a Storage Inventory and a Storage Network Root in their slots."),leftPos+20,topPos+30,150,0x302918);
        for (var slot : menu.slots) {
            int x = leftPos + slot.x, y = topPos + slot.y;
            boolean ready = slot.index < 2 && WarehouseEquipment.matches(slot.index, slot.getItem());
            int border = ready ? 2 : 1;
            g.fill(x-border, y-border, x+16+border, y+16+border, ready ? 0xFF419525 : 0xFF514A3C);
            g.fill(x, y, x+16, y+16, 0xFFB5AA91);
        }
        for(int i=0;i<2;i++)if(!menu.getSlot(i).hasItem()){
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("storagenetwork",i==0?"inventory":"master"));
            if(item!=null){int x=leftPos+menu.getSlot(i).x,y=topPos+menu.getSlot(i).y;g.renderItem(new ItemStack(item),x,y);g.fill(x,y,x+16,y+16,0x99B5AA91);}
        }
        g.drawString(font,"Inventory",leftPos+14,topPos+130,0x302918,false);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        open.active=menu.getSlot(0).hasItem()&&menu.getSlot(1).hasItem();
        WarehouseFramePass.background(frame, g, mx, my, partial);
        g.pose().pushPose();g.pose().scale((float)contentScale,(float)contentScale,1);
        int nativeX=(int)(mx/contentScale),nativeY=(int)(my/contentScale);
        super.render(g,nativeX,nativeY,partial);renderTooltip(g,nativeX,nativeY);
        for(int i=0;i<2;i++){var slot=menu.getSlot(i);if(!slot.hasItem()&&isHovering(slot.x,slot.y,16,16,nativeX,nativeY))g.renderTooltip(font,Component.literal(i==0?"Storage Inventory":"Storage Network Root"),nativeX,nativeY);}
        g.flush();g.pose().popPose();
        if(frame!=null){g.flush();com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT,net.minecraft.client.Minecraft.ON_OSX);WarehouseFramePass.render(frame,g,mx,my,partial,true);}
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(frame!=null&&(x/contentScale<leftPos||x/contentScale>=leftPos+imageWidth||y/contentScale<topPos||y/contentScale>=topPos+imageHeight)){
            boolean handled=frame.mouseClicked(x,y,button);
            if(minecraft.screen!=this){WarehouseFramePass.leaveContainer(minecraft, menu);return true;}
            if(handled)return true;
        }return super.mouseClicked(x/contentScale,y/contentScale,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){return super.mouseReleased(x/contentScale,y/contentScale,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){return super.mouseDragged(x/contentScale,y/contentScale,button,dx/contentScale,dy/contentScale);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double delta){return super.mouseScrolled(x/contentScale,y/contentScale,horizontal,delta);}
    @Override protected void containerTick(){super.containerTick();if(frame!=null)frame.tick();}
    @Override public void removed(){if(frame!=null)frame.removed();super.removed();}
}

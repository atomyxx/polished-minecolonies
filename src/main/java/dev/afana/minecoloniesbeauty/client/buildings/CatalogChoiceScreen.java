package dev.afana.minecoloniesbeauty.client.buildings;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

/** Searchable picker for potentially large pack, blueprint and recipe collections. */
final class CatalogChoiceScreen extends Screen {
    private final Screen parent;
    private final List<String> values;
    private final IntConsumer choose;
    private List<net.minecraft.world.item.ItemStack> icons=List.of();
    private String query="";
    private int offset;
    private EditBox search;
    CatalogChoiceScreen(Screen parent,String title,List<String> values,IntConsumer choose){super(Component.literal(title));this.parent=parent;this.values=values;this.choose=choose;}
    CatalogChoiceScreen(Screen parent,String title,List<String> values,List<net.minecraft.world.item.ItemStack> icons,IntConsumer choose){this(parent,title,values,choose);this.icons=icons;}
    // Leave search unfocused until the user clicks it or navigates with Tab.
    @Override protected void setInitialFocus() { }
    @Override protected void init(){
        search=new EditBox(font,30,32,width-60,20,Component.literal("Search"));search.setValue(query);
        search.setHint(Component.literal("Search").withStyle(s->s.withColor(0x888888)));
        search.setResponder(s->{query=s;offset=0;});addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(width-80,height-25,60,20).build());
    }
    private List<Integer> matching(){return IntStream.range(0,values.size()).filter(i->values.get(i).toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT))).boxed().toList();}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g,mx,my,partial);g.drawCenteredString(font,title,width/2,14,0xFFFFFF);
        var list=matching();int rows=Math.max(1,(height-92)/22);offset=Math.min(offset,Math.max(0,list.size()-rows));
        for(int i=0;i<rows&&offset+i<list.size();i++) {int y=60+i*22;
            g.fill(30,y,width-30,y+20,mx>=30&&mx<width-30&&my>=y&&my<y+20?0xFFB4A075:0xFF74654B);
            int textX=36;
            if(!icons.isEmpty()){g.renderItem(icons.get(list.get(offset+i)),36,y+2);textX=56;}
            g.drawString(font,font.plainSubstrByWidth(values.get(list.get(offset+i)),width-textX-36),textX,y+6,0xFFFFFF,false);
        }
        g.drawString(font,list.size()+" results",30,height-20,0xAAAAAA,false);for (var widget : renderables) widget.render(g,mx,my,partial);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(super.mouseClicked(x,y,button))return true;
        int row=(int)(y-60)/22,rows=Math.max(1,(height-92)/22);var list=matching();
        if(button==0&&x>=30&&x<width-30&&y>=60&&row<rows&&offset+row<list.size()){
            int selection=list.get(offset+row);minecraft.setScreen(parent);choose.accept(selection);return true;
        }return false;
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double delta){offset=Math.max(0,offset-(int)(delta*3));return true;}
    @Override public boolean keyPressed(int key,int scan,int mods){if(key==256){onClose();return true;}return super.keyPressed(key,scan,mods);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}

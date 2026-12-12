package dev.afana.minecoloniesbeauty.client.citizen;
import com.ldtteam.blockui.*;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.core.client.gui.citizen.AbstractWindowCitizen;
import dev.afana.minecoloniesbeauty.history.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
public final class CitizenHistoryWindow extends AbstractWindowCitizen {
    private List<List<HistoryLine>> groups=List.of();
    private int page,day,pages=1;
    private final ScrollingList list;
    public CitizenHistoryWindow(ICitizenDataView citizen){
        super(citizen,ResourceLocation.fromNamespaceAndPath("polishedminecolonies","gui/citizen_history.xml"));setSize(210,244);
        text("heading",citizen.getName()+" - History");list=findPaneOfTypeByID("history",ScrollingList.class);
        list.setDataProvider(new ScrollingList.DataProvider(){
            public int getElementCount(){return groups.size();}
            @Override public void modifyRowSize(int index, com.ldtteam.blockui.views.ScrollingListContainer.RowSizeModifier size) {
                size.setHeight((groups.get(index).size()+1)*8);
            }
            public void updateElement(int index,Pane row){
                var card=row.findPaneOfTypeByID("group",HistoryCard.class);
                if(card==null){card=new HistoryCard();card.setID("group");((com.ldtteam.blockui.views.View)row).addChild(card);}
                card.lines=groups.get(index);card.setSize(row.getWidth(),row.getHeight());
            }
        });
        findPaneOfTypeByID("previous",Button.class).setHandler(b->{if(page>0)request(page-1);});
        findPaneOfTypeByID("next",Button.class).setHandler(b->{if(page+1<pages)request(page+1);});
        HistoryNetwork.receiver=CitizenHistoryWindow::receive;
    }
    @Override public void onOpened(){super.onOpened();request(page);}
    private void request(int next){
        var c=Minecraft.getInstance().getConnection();
        if(c==null||!HistoryNetwork.CHANNEL.isRemotePresent(c.getConnection())){text("notice","Install the addon on the server to record and view citizen history.");return;}
        HistoryNetwork.CHANNEL.sendToServer(new HistoryNetwork.Query(colony.getID(),citizen.getId(),next));
    }
    private static void receive(HistoryNetwork.Snapshot s){
        if(Minecraft.getInstance().screen instanceof BOScreen screen&&screen.getWindow() instanceof CitizenHistoryWindow w
            &&w.colony.getID()==s.colony()&&w.citizen.getId()==s.citizen()){
            w.page=s.page();w.day=s.day();w.groups=w.layout(s.entries());w.list.setScrollY(0);w.list.refreshElementPanes();
            w.text("notice",s.started()<0?s.message():s.started()>1 ? "History recorded since day "+s.started()+"." : "");
            w.text("status",s.started()<0?"":s.message());w.text("page","Page "+(s.page()+1)+" / "+s.pages());
            w.pages=s.pages();
        }
    }
    private record HistoryLine(net.minecraft.util.FormattedCharSequence text,int color) { }
    private List<List<HistoryLine>> layout(List<HistoryTimeline.Entry> entries) {
        var result=new java.util.ArrayList<List<HistoryLine>>();
        for(var group:HistoryPresentation.groups(entries,day)) {
            var lines=new java.util.ArrayList<HistoryLine>();
            addLines(lines,"Day "+group.day(),0x3030AA);
            for(var e:group.entries()) {
                String label=translateKeys(e.text()).replace("Home when recording started:", "New Home:")
                    .replace("Home:", "New Home:").replace("New New Home:", "New Home:")
                    .replace("Moved to ", "New Home: ").replaceAll("; [^\\]]+\\]", "]");
                if(e.kind().equals("job"))label=translateKeys(HistoryPresentation.jobLabel(e.text()));
                if(e.kind().equals("home_upgrade"))label=label.replaceAll("\\s*\\[level (\\d+)\\]$", " $1");
                // Intervals belong to their event, since other events on this day may end at a different time.
                if(e.end()<0)label+=" (until now, day "+day+")";
                else if(e.end()>e.start())label+=" (until day "+e.end()+")";
                addLines(lines,label,e.kind().equals("legacy")?0x8C591F:0x302918);
            }
            result.add(List.copyOf(lines));
        }
        return List.copyOf(result);
    }
    private void addLines(java.util.List<HistoryLine> lines,String text,int color) {
        for(var line:Minecraft.getInstance().font.split(Component.literal(text),200))lines.add(new HistoryLine(line,color));
    }
    private static final class HistoryCard extends Pane {
        private List<HistoryLine> lines=List.of();
        @Override public void drawSelf(BOGuiGraphics g,double mx,double my) {
            for(int i=0;i<lines.size();i++) {
                var line=lines.get(i);
                g.pose().pushPose();g.pose().translate(getX()+1,getY()+i*8,0);g.pose().scale(.75f,.75f,1);
                g.drawString(Minecraft.getInstance().font,line.text(),0,0,line.color(),false);
                g.flush();g.pose().popPose();
            }
        }
    }
    private static String translateKeys(String text){
        var matcher=java.util.regex.Pattern.compile("[a-z][a-z0-9_]*(?:\\.[a-z0-9_]+){2,}").matcher(text);
        return matcher.replaceAll(m->java.util.regex.Matcher.quoteReplacement(Component.translatable(m.group()).getString()));
    }
    private void text(String id,String value){findPaneOfTypeByID(id,Text.class).setText(Component.literal(value));}
}

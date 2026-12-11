package dev.afana.minecoloniesbeauty.history;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.*;
import java.util.function.Consumer;
public final class HistoryNetwork {
    public record Query(int colony,int citizen,int page) { }
    public record Snapshot(int colony,int citizen,int day,int started,int page,int pages,String message,List<HistoryTimeline.Entry> entries) { }
    public static Consumer<Snapshot> receiver=s->{};
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("polishedminecolonies","history"),()->"1",HistoryNetwork::compatible,HistoryNetwork::compatible);
    private static boolean compatible(String v){return v.equals("1")||v.equals(NetworkRegistry.ABSENT.version())||v.equals(NetworkRegistry.ACCEPTVANILLA);}
    private static final dev.afana.minecoloniesbeauty.network.RequestCooldown<net.minecraft.server.level.ServerPlayer> QUERIES =
        new dev.afana.minecoloniesbeauty.network.RequestCooldown<>(5);
    public static void register(){
        CHANNEL.messageBuilder(Query.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b)->{b.writeInt(m.colony());b.writeInt(m.citizen());b.writeInt(m.page());})
            .decoder(b->new Query(b.readInt(),b.readInt(),b.readInt()))
            .consumerMainThread((m,ctx)->{
                var player=ctx.get().getSender(); if(player==null)return;
                if (!QUERIES.allow(player, player.serverLevel().getGameTime())) return;
                var colony=IColonyManager.getInstance().getColonyByWorld(m.colony(),player.level());
                var citizen=colony==null?null:colony.getCitizenManager().getCivilian(m.citizen());
                String message="Colony access is required."; int day=0,started=-1,page=0,pages=1; List<HistoryTimeline.Entry> entries=List.of();
                if(player.isAlive()&&citizen!=null&&colony.getPermissions().hasPermission(player,Action.ACCESS_HUTS)) {
                    day=colony.getDay(); HistoryStore.observe(citizen);
                    var journal=HistoryStore.get(player.serverLevel()).find(m.colony(),m.citizen());
                    if(journal!=null) {
                        // Existing wire convention: zero suppresses the partial-history notice.
                        // Retain the actual start day in saved data and event dates.
                        started=journal.recordedFromArrival && journal.started >= 0 ? 0 : journal.started;
                        var historyPages=HistoryPresentation.pages(journal.entries,day);
                        pages=historyPages.size(); page=Math.max(0,Math.min(pages-1,m.page()));
                        entries=historyPages.get(page);
                        message=journal.paused?"Recording is disabled on this server.":"";
                    } else message="History recording is disabled on this server.";
                }
                CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Snapshot(m.colony(),m.citizen(),day,started,page,pages,message,entries));
            }).add();
        CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((m,b)->{
                b.writeInt(m.colony());b.writeInt(m.citizen());b.writeInt(m.day());b.writeInt(m.started());b.writeInt(m.page());b.writeInt(m.pages());b.writeUtf(m.message(),256);b.writeVarInt(m.entries().size());
                for(var e:m.entries()){b.writeUtf(e.kind(),32);b.writeInt(e.start());b.writeInt(e.end());b.writeUtf(e.text(),2048);b.writeBoolean(e.initial());}
            }).decoder(b->{
                int colony=b.readInt(),citizen=b.readInt(),day=b.readInt(),started=b.readInt(),page=b.readInt(),pages=b.readInt();String message=b.readUtf(256);int size=b.readVarInt();
                if(size<0||size>40)throw new IllegalArgumentException("Invalid history page");
                List<HistoryTimeline.Entry> entries=new ArrayList<>();
                for(int i=0;i<size;i++)entries.add(new HistoryTimeline.Entry(b.readUtf(32),b.readInt(),b.readInt(),b.readUtf(2048),b.readBoolean()));
                return new Snapshot(colony,citizen,day,started,page,pages,message,List.copyOf(entries));
            }).consumerMainThread((m,ctx)->receiver.accept(m)).add();
    }
    private HistoryNetwork(){}
}

package dev.afana.minecoloniesbeauty.map;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.*;
import java.util.function.Consumer;
public final class MapTeleportNetwork {
    public record Request(int colony,boolean citizen,int citizenId,BlockPos building,long token){}
    public record Result(long token,boolean success,String message){}
    public static Consumer<Result> receiver=r->{};
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("polishedminecolonies","map_teleport"),()->"1",MapTeleportNetwork::compatible,MapTeleportNetwork::compatible);
    private static boolean compatible(String s){return s.equals("1")||s.equals(NetworkRegistry.ABSENT.version())||s.equals(NetworkRegistry.ACCEPTVANILLA);}
    private static final Map<ServerPlayer,Long> LAST=new WeakHashMap<>();
    public static void register(){
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((r,b)->{b.writeInt(r.colony());b.writeBoolean(r.citizen());b.writeInt(r.citizenId());b.writeBlockPos(r.building());b.writeLong(r.token());})
            .decoder(b->new Request(b.readInt(),b.readBoolean(),b.readInt(),b.readBlockPos(),b.readLong()))
            .consumerMainThread((r,ctx)->{
                var p=ctx.get().getSender();if(p==null)return;
                String failure=teleport(p,r);
                CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Result(r.token(),failure==null,failure==null?"Teleported.":failure));
            }).add();
        CHANNEL.messageBuilder(Result.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((r,b)->{b.writeLong(r.token());b.writeBoolean(r.success());b.writeUtf(r.message(),256);})
            .decoder(b->new Result(b.readLong(),b.readBoolean(),b.readUtf(256))).consumerMainThread((r,ctx)->receiver.accept(r)).add();
    }
    private static boolean bound(ItemStack stack,ServerPlayer player,int colony){
        if(!stack.is(ColonyMapItems.MAP.get())||!stack.hasTag())return false;
        return MapBinding.matches(stack.getTag(),colony,player.level().dimension().location().toString());
    }
    private static String teleport(ServerPlayer player,Request r){
        if(!ServerConfig.COLONY_MAP_TELEPORT.get())return "Map teleportation is disabled on this server.";
        if(!player.isAlive()||player.isSleeping())return "You cannot teleport right now.";
        if(!bound(player.getMainHandItem(),player,r.colony())&&!bound(player.getOffhandItem(),player,r.colony()))return "Hold the Colony Map 2 linked to this colony.";
        var world=player.serverLevel();var colony=IColonyManager.getInstance().getColonyByWorld(r.colony(),world);
        if(colony==null||(!colony.getPermissions().hasPermission(player,Action.TELEPORT_TO_COLONY)||!colony.getPermissions().hasPermission(player,Action.RIGHTCLICK_BLOCK)))return "You need permission to teleport to this colony.";
        long now=world.getGameTime();var previous=LAST.get(player);if(previous!=null&&now>=previous&&now-previous<20)return "Please wait a moment before teleporting again.";
        LAST.put(player,now);BlockPos target;
        if(r.citizen()){
            var citizen=colony.getCitizenManager().getCivilian(r.citizenId());
            if(citizen==null)return "This citizen is no longer available.";
            var entity=citizen.getEntity();if(entity.isPresent()&&!entity.get().isAlive())return "This citizen is no longer alive.";
            target=entity.isPresent()?entity.get().blockPosition():citizen.getLastPosition();
        }else{
            var building=colony.getServerBuildingManager().getBuilding(r.building());
            if(building==null)return "This building no longer exists.";
            target=building.getPosition();
        }
        if(target==null)return "The target location is unavailable.";
        var landing=MapLanding.find(world,player,target);
        if(landing.isEmpty())return "No safe landing spot was found near this target.";
        var pos=landing.get();player.stopRiding();player.teleportTo(world,pos.getX()+.5,pos.getY(),pos.getZ()+.5,player.getYRot(),player.getXRot());player.fallDistance=0;
        return null;
    }
    private MapTeleportNetwork(){}
}

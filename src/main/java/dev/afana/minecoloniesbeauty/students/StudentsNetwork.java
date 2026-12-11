package dev.afana.minecoloniesbeauty.students;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.api.colony.buildings.ModBuildings;
import com.minecolonies.api.colony.buildings.registry.BuildingEntry;
import com.minecolonies.api.entity.citizen.Skill;
import com.minecolonies.core.colony.buildings.modules.WorkerBuildingModule;
import com.minecolonies.core.util.ExperienceUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.*;
import java.util.function.Consumer;

public final class StudentsNetwork {
    private static final dev.afana.minecoloniesbeauty.network.RequestCooldown<net.minecraft.server.level.ServerPlayer> QUERIES =
        new dev.afana.minecoloniesbeauty.network.RequestCooldown<>(5);
    private static final dev.afana.minecoloniesbeauty.network.RequestCooldown<net.minecraft.server.level.ServerPlayer> RETURNS =
        new dev.afana.minecoloniesbeauty.network.RequestCooldown<>(10);
    public static boolean supports(BuildingEntry type) { return type == ModBuildings.library.get() || type == ModBuildings.archery.get() || type == ModBuildings.combatAcademy.get(); }
    public record Query(BlockPos pos) { }
    public record Progress(Skill skill, int level, double xp, double required, String limit) { }
    public record Student(int id, String name, List<Progress> progress, boolean canReturn) { }
    public record ReturnToWork(BlockPos pos, int citizen) { }
    public record Snapshot(BlockPos pos, List<Student> students, String message) { }
    public static Consumer<Snapshot> receiver = s -> { };
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("polishedminecolonies","students"),
        () -> "2", StudentsNetwork::compatible, StudentsNetwork::compatible);
    private static boolean compatible(String v) { return v.equals("2") || v.equals(NetworkRegistry.ABSENT.version()) || v.equals(NetworkRegistry.ACCEPTVANILLA); }
    public static void register() {
        CHANNEL.messageBuilder(Query.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b) -> b.writeBlockPos(m.pos())).decoder(b -> new Query(b.readBlockPos()))
            .consumerMainThread((m,ctx) -> {
                var player = ctx.get().getSender(); if (player == null) return;
                if (!QUERIES.allow(player, player.serverLevel().getGameTime())) return;
                if (!dev.afana.minecoloniesbeauty.ServerConfig.STUDENT_PROGRESS.get()) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new Snapshot(m.pos(), List.of(), "Student progress is disabled by the server."));
                    return;
                }
                var building = IColonyManager.getInstance().getBuilding(player.level(),m.pos());
                List<Student> rows = new ArrayList<>(); String message = "Move closer to the building. Colony access is required.";
                if (building != null && supports(building.getBuildingType()) && player.isAlive() && player.blockPosition().distSqr(m.pos()) <= 64 * 64
                    && building.getColony().getPermissions().hasPermission(player,Action.ACCESS_HUTS)) {
                    boolean library = building.getBuildingType() == ModBuildings.library.get();
                    Set<Integer> seen = new HashSet<>();
                    for (var module : building.getModulesByType(WorkerBuildingModule.class)) for (var citizen : module.getAssignedCitizen()) {
                        if (rows.size() >= 512 || !seen.add(citizen.getId())) continue;
                        List<Progress> progress = new ArrayList<>();
                        var skills = library ? List.of(Skill.Intelligence) : java.util.stream.Stream.of(module.getPrimarySkill(),module.getSecondarySkill()).distinct().toList();
                        for (var skill : skills) {
                            var data = citizen.getCitizenSkillHandler().getSkills().get(skill);
                            if (data == null) continue;
                            int level = data.getLevel(); String limit = "";
                            var home = citizen.getHomeBuilding();
                            int homeLevel = home == null ? 0 : home.getBuildingLevelEquivalent();
                            int homeMax = home == null ? 5 : home.getMaxBuildingLevel();
                            if (level >= 99) limit = "Maximum level: 99";
                            else if ((homeLevel < homeMax || homeMax < 5) && (homeLevel + 1) * 10 <= level) limit = "Housing limit: " + ((homeLevel + 1) * 10);
                            else if (library && level >= (int)citizen.getCitizenHappinessHandler().getHappiness(building.getColony(),citizen) * 9) limit = "Happiness limit: " + ((int)citizen.getCitizenHappinessHandler().getHappiness(building.getColony(),citizen) * 9);
                            progress.add(new Progress(skill,level,data.getExperience(),ExperienceUtils.getXPNeededForNextLevel(level),limit));
                        }
                        rows.add(new Student(citizen.getId(),citizen.getName(),List.copyOf(progress),StudentReturn.target(citizen)!=null));
                    }
                    rows.sort(Comparator.comparing(Student::name).thenComparingInt(Student::id));
                    message = "";
                }
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),new Snapshot(m.pos(),rows,message));
            }).add();
        CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((m,b) -> {
                b.writeBlockPos(m.pos()); b.writeUtf(m.message(),256); b.writeVarInt(m.students().size());
                for (var s : m.students()) {
                    b.writeInt(s.id()); b.writeUtf(s.name(),256); b.writeBoolean(s.canReturn()); b.writeVarInt(s.progress().size());
                    for (var p : s.progress()) { b.writeEnum(p.skill()); b.writeInt(p.level()); b.writeDouble(p.xp()); b.writeDouble(p.required()); b.writeUtf(p.limit(),64); }
                }
            }).decoder(b -> {
                var pos = b.readBlockPos(); var message = b.readUtf(256); int count = b.readVarInt();
                if (count < 0 || count > 512) throw new IllegalArgumentException("Invalid student count");
                List<Student> rows = new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    int id = b.readInt(); String name = b.readUtf(256); boolean canReturn=b.readBoolean(); int skills = b.readVarInt();
                    if (skills < 0 || skills > 2) throw new IllegalArgumentException("Invalid skill count");
                    List<Progress> progress = new ArrayList<>();
                    for (int j = 0; j < skills; j++) progress.add(new Progress(b.readEnum(Skill.class),b.readInt(),b.readDouble(),b.readDouble(),b.readUtf(64)));
                    rows.add(new Student(id,name,progress,canReturn));
                }
                return new Snapshot(pos,rows,message);
            }).consumerMainThread((m,ctx) -> receiver.accept(m)).add();
        CHANNEL.messageBuilder(ReturnToWork.class,2,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b)->{b.writeBlockPos(m.pos());b.writeInt(m.citizen());})
            .decoder(b->new ReturnToWork(b.readBlockPos(),b.readInt()))
            .consumerMainThread((m,ctx)->{
                var player=ctx.get().getSender();
                if(player==null || !player.isAlive() || !dev.afana.minecoloniesbeauty.ServerConfig.STUDENT_PROGRESS.get()
                    || player.blockPosition().distSqr(m.pos())>64*64) return;
                if(!RETURNS.allow(player,player.serverLevel().getGameTime()))return;
                var school=IColonyManager.getInstance().getBuilding(player.level(),m.pos());
                if(school==null || !supports(school.getBuildingType())
                    || !school.getColony().getPermissions().hasPermission(player,Action.ACCESS_HUTS)
                    || !school.getColony().getPermissions().hasPermission(player,Action.MANAGE_HUTS))return;
                var citizen=school.getColony().getCitizenManager().getCivilian(m.citizen());
                if(citizen==null)return;
                for(var module:school.getModulesByType(WorkerBuildingModule.class))if(module.hasAssignedCitizen(citizen)) {
                    StudentReturn.restore(citizen,module); break;
                }
            }).add();
    }
    private StudentsNetwork() { }
}


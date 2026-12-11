package dev.afana.minecoloniesbeauty.history;
import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IVisitorData;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;
public final class HistoryStore extends SavedData {
    private final Map<String,HistoryTimeline> journals = new HashMap<>();
    public static HistoryStore get(ServerLevel world) {
        return world.getDataStorage().computeIfAbsent(HistoryStore::load,HistoryStore::new,"minecoloniesbeauty_citizen_history");
    }
    public HistoryTimeline find(int colony, int citizen) { return journals.get(colony + ":" + citizen); }
    HistoryTimeline journal(int colony, int citizen) { return journals.computeIfAbsent(colony + ":" + citizen,key -> new HistoryTimeline()); }
    /** MineColonies reuses citizen IDs. Keep the previous journal, but never attach it to a new citizen. */
    HistoryTimeline beginCitizen(int colony, int citizen, boolean recording) {
        String key = colony + ":" + citizen;
        var previous = journals.get(key);
        if (previous != null) journals.put(key + ":archived:" + UUID.randomUUID(),previous);
        var journal = new HistoryTimeline();
        journal.recordedFromArrival = recording;
        journals.put(key,journal);
        setDirty();
        return journal;
    }
    public static void created(ICitizenData citizen) {
        if (citizen instanceof IVisitorData || !(citizen.getColony().getWorld() instanceof ServerLevel world)) return;
        if (citizen.getColony().getCitizenManager().getCivilian(citizen.getId()) != citizen) return;
        // Defer the first snapshot until initialization/recruitment has finished.
        get(world).beginCitizen(citizen.getColony().getID(),citizen.getId(),ServerConfig.CITIZEN_HISTORY.get());
    }
    public static void observe(ICitizenData citizen) {
        if (citizen instanceof IVisitorData || !(citizen.getColony().getWorld() instanceof ServerLevel world)) return;
        // Exclude loading/transient data which has not yet been registered with the colony.
        if (citizen.getColony().getCitizenManager().getCivilian(citizen.getId()) != citizen) return;
        var store = get(world); int day = citizen.getColony().getDay();
        String id = citizen.getColony().getID() + ":" + citizen.getId();
        if (!ServerConfig.CITIZEN_HISTORY.get()) {
            var old = store.journals.get(id);
            if (old != null) {
                if (old.started < 0 && old.recordedFromArrival) { old.recordedFromArrival=false; store.setDirty(); }
                if (old.pause(day)) store.setDirty();
            }
            return;
        }
        var journal = store.journal(citizen.getColony().getID(),citizen.getId());
        if (journal.started < 0 && !journal.recordedFromArrival && citizen.getColony().getEventDescriptionManager() instanceof dev.afana.minecoloniesbeauty.mixin.HistoryEventsAccessor events) {
            for (var event : events.beauty$events())
                if (event instanceof com.minecolonies.api.colony.colonyEvents.descriptions.ICitizenEventDescription old
                    && old.getCitizenName().equals(citizen.getName()) && old.getDay() < day)
                    journal.entries.add(new HistoryTimeline.Entry("legacy",old.getDay(),old.getDay(),
                        "Earlier colony record (name match; unverified): " + old.getName(),false));
        }
        var home = citizen.getHomeBuilding();
        String homeId = home == null ? "none" : home.getPosition().toShortString();
        String homeName = "no home";
        if (home != null) {
            String custom = home.getCustomName();
            homeName = custom == null || custom.isBlank() ? home.getBuildingDisplayName() : custom;
            // Keep localization keys for client-side translation, with coordinates identifying the actual building.
            homeName += " [level " + home.getBuildingLevel() + "; " + homeId + "]";
        }
        String job = citizen.isChild() ? "Child" : citizen.getJob() == null ? "Unemployed" : citizen.getJob().getJobRegistryEntry().getTranslationKey();
        var workplace = citizen.getWorkBuilding();
        if (citizen.getJob() != null && workplace != null
            && dev.afana.minecoloniesbeauty.students.StudentsNetwork.supports(workplace.getBuildingType()))
            job = "Student at " + workplace.getBuildingDisplayName();
        if (journal.observe(day,new HistoryTimeline.State(job,homeId,homeName,citizen.getCitizenDiseaseHandler().isSick(),home == null ? -1 : home.getBuildingLevel()))) store.setDirty();
    }
    static HistoryStore load(CompoundTag root) {
        var store = new HistoryStore();
        var rows = root.getList("citizens",Tag.TAG_COMPOUND);
        for (int i=0; i<rows.size(); i++) {
            var tag=rows.getCompound(i); var j=new HistoryTimeline(); j.started=tag.getInt("started"); j.paused=tag.getBoolean("paused");
            j.recordedFromArrival=tag.getBoolean("recordedFromArrival");
            j.state=new HistoryTimeline.State(tag.getString("job"),tag.getString("homeId"),tag.getString("home"),tag.getBoolean("sick"));
            if(tag.contains("homeLevel"))j.state=new HistoryTimeline.State(j.state.job(),j.state.homeId(),j.state.home(),j.state.sick(),tag.getInt("homeLevel"));
            var events=tag.getList("events",Tag.TAG_COMPOUND);
            for(int n=0;n<events.size();n++) { var e=events.getCompound(n); j.entries.add(new HistoryTimeline.Entry(e.getString("kind"),e.getInt("start"),e.getInt("end"),e.getString("text"),e.getBoolean("initial"))); }
            store.journals.put(tag.getString("id"),j);
        }
        return store;
    }
    @Override public CompoundTag save(CompoundTag root) {
        var rows=new ListTag();
        journals.forEach((id,j) -> {
            var tag=new CompoundTag(); tag.putString("id",id); tag.putInt("started",j.started); tag.putBoolean("paused",j.paused);
            tag.putBoolean("recordedFromArrival",j.recordedFromArrival);
            if(j.state != null) { tag.putString("job",j.state.job()); tag.putString("homeId",j.state.homeId()); tag.putString("home",j.state.home()); tag.putBoolean("sick",j.state.sick()); tag.putInt("homeLevel",j.state.homeLevel()); }
            var events=new ListTag();
            for(var e:j.entries) { var t=new CompoundTag(); t.putString("kind",e.kind()); t.putInt("start",e.start()); t.putInt("end",e.end()); t.putString("text",e.text()); t.putBoolean("initial",e.initial()); events.add(t); }
            tag.put("events",events); rows.add(tag);
        });
        root.put("citizens",rows); return root;
    }
}

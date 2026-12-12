package dev.afana.minecoloniesbeauty.history;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HistoryPersistenceTest {
    @Test void reusedCitizenNumberStartsFreshAndArchivesPreviousHistory(){
        var store=new HistoryStore();
        var old=store.journal(1,7);
        old.observe(700,new HistoryTimeline.State("Builder","A","Residence 3",false));
        old.observe(701,new HistoryTimeline.State("Builder","none","no home",false));
        var fresh=store.beginCitizen(1,7,true);
        assertTrue(fresh.recordedFromArrival);
        assertEquals(-1,fresh.started);
        fresh.observe(714,new HistoryTimeline.State("Chef","B","Residence 4",false));
        var saved=store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY);
        assertEquals(2,saved.getList("citizens",10).size());
        var restored=HistoryStore.load(saved);
        var current=restored.find(1,7);
        assertTrue(current.recordedFromArrival);
        assertEquals(714,current.started);
        assertTrue(current.entries.stream().allMatch(e->e.start()==714));
        assertEquals("Chef",current.state.job());
        assertEquals(2,restored.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY).getList("citizens",10).size());
    }
    @Test void newlyCreatedCitizenWhileDisabledDoesNotClaimCompleteHistory(){
        var store=new HistoryStore();
        store.beginCitizen(1,2,false);
        var loaded=HistoryStore.load(store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY)).find(1,2);
        assertFalse(loaded.recordedFromArrival);
        loaded.observe(800,new HistoryTimeline.State("Chef","B","Residence 4",false));
        assertEquals(800,loaded.started);
        assertFalse(loaded.recordedFromArrival);
    }
    @Test void oldSaveWithoutArrivalMarkerKeepsPartialHistoryNotice(){
        var store=new HistoryStore();
        store.journal(1,7).observe(700,new HistoryTimeline.State("Builder","A","Residence 3",false));
        var saved=store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY);
        saved.getList("citizens",10).getCompound(0).remove("recordedFromArrival");
        var loaded=HistoryStore.load(saved).find(1,7);
        assertFalse(loaded.recordedFromArrival);
        assertEquals(700,loaded.started);
    }
    @Test void saveReloadPreservesOpenIntervalsAndDoesNotDuplicateInitialSnapshot(){
        var store=new HistoryStore();var j=store.journal(1,7);
        var state=new HistoryTimeline.State("Builder","12, 64, 9","Residence 3",true);
        j.observe(202,state);j.observe(210,new HistoryTimeline.State("Chef",state.homeId(),state.home(),true));
        var restored=HistoryStore.load(store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY));var loaded=restored.find(1,7);
        assertEquals(j.entries,loaded.entries);assertEquals(j.state,loaded.state);assertEquals(202,loaded.started);
        assertFalse(loaded.observe(211,j.state));
        assertEquals(1,loaded.entries.stream().filter(e->e.kind().equals("job")&&e.end()<0).count());
        assertEquals(1,loaded.entries.stream().filter(e->e.kind().equals("illness")&&e.end()<0).count());
    }
    @Test void sameCitizenIdInDifferentColoniesStaysSeparate(){
        var store=new HistoryStore();store.journal(1,7).observe(10,new HistoryTimeline.State("Builder","A","A",false));
        store.journal(2,7).observe(30,new HistoryTimeline.State("Chef","B","B",false));
        var restored=HistoryStore.load(store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY));
        assertEquals("Builder",restored.find(1,7).state.job());assertEquals("Chef",restored.find(2,7).state.job());
    }
    @Test void pauseSurvivesRestart(){
        var store=new HistoryStore();var j=store.journal(1,1);j.observe(10,new HistoryTimeline.State("Builder","A","A",false));j.pause(20);
        var loaded=HistoryStore.load(store.save(new CompoundTag(),net.minecraft.core.RegistryAccess.EMPTY)).find(1,1);assertTrue(loaded.paused);assertEquals(20,loaded.entries.get(0).end());
    }
}

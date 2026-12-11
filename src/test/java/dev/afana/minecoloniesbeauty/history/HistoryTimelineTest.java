package dev.afana.minecoloniesbeauty.history;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
class HistoryTimelineTest {
    @Test void sameHouseUpgradeIsRecordedOnceAndOldSavedLevelIsRecognized(){
        var j=new HistoryTimeline();
        j.observe(700,new HistoryTimeline.State("Chef","1, 2, 3","Residence [level 3; 1, 2, 3]",false));
        var upgraded=new HistoryTimeline.State("Chef","1, 2, 3","Residence [level 4; 1, 2, 3]",false,4);
        j.observe(725,upgraded);assertFalse(j.observe(726,upgraded));
        var upgrades=j.entries.stream().filter(e->e.kind().equals("home_upgrade")).toList();
        assertEquals(1,upgrades.size());assertEquals(725,upgrades.get(0).start());
        assertEquals("Home upgraded: Residence [level 4; 1, 2, 3]",upgrades.get(0).text());
        assertEquals(1,j.entries.stream().filter(e->e.kind().equals("home")).count());
    }
    @Test void renameOrMoveOrUnknownLevelDoesNotInventUpgrade(){
        var j=new HistoryTimeline();
        j.observe(1,new HistoryTimeline.State("Chef","A","House",false));
        j.observe(2,new HistoryTimeline.State("Chef","A","House",false,3));
        j.observe(3,new HistoryTimeline.State("Chef","A","Renamed",false,3));
        j.observe(4,new HistoryTimeline.State("Chef","B","Other",false,4));
        j.observe(5,new HistoryTimeline.State("Chef","B","Other",false,3));
        assertTrue(j.entries.stream().noneMatch(e->e.kind().equals("home_upgrade")));
        assertTrue(j.entries.stream().anyMatch(e->e.text().equals("Moved to Other")));
    }
    private HistoryTimeline.State state(String job,String home,boolean sick){return new HistoryTimeline.State(job,home,home,sick);}
    @Test void initialSnapshotNeverInventsEarlierDates(){
        var j=new HistoryTimeline();assertTrue(j.observe(202,state("Builder","Residence 3",false)));
        assertEquals(202,j.started);assertEquals(2,j.entries.size());assertTrue(j.entries.get(0).initial());
        assertEquals(-1,j.entries.get(0).end());assertEquals(202,j.entries.get(0).start());
        assertFalse(j.observe(203,state("Builder","Residence 3",false)));assertEquals(2,j.entries.size());
    }
    @Test void careersAndIllnessOverlapWithoutSplittingOneAnother(){
        var j=new HistoryTimeline();j.observe(1,state("Unemployed","none",false));
        j.observe(18,state("Unemployed","Residence 3",false));
        j.observe(23,state("Builder","Residence 3",false));
        j.observe(56,state("Builder","Residence 3",true));
        j.observe(58,state("Builder","Residence 3",false));
        j.observe(84,state("Chef","Residence 3",false));
        var jobs=j.entries.stream().filter(e->e.kind().equals("job")).toList();
        assertEquals(3,jobs.size());assertEquals(23,jobs.get(0).end());assertEquals(23,jobs.get(1).start());assertEquals(84,jobs.get(1).end());assertEquals(-1,jobs.get(2).end());
        var sick=j.entries.stream().filter(e->e.kind().equals("illness")).findFirst().orElseThrow();assertEquals(56,sick.start());assertEquals(58,sick.end());
    }
    @Test void disabledRecordingCreatesAnExplicitGap(){
        var j=new HistoryTimeline();j.observe(10,state("Builder","A",true));assertTrue(j.pause(20));assertFalse(j.pause(21));
        j.observe(50,state("Chef","B",false));assertFalse(j.paused);assertEquals(10,j.started);
        assertTrue(j.entries.stream().anyMatch(e->e.text().contains("gap")));
        var jobs=j.entries.stream().filter(e->e.kind().equals("job")).toList();assertEquals(20,jobs.get(0).end());assertEquals(50,jobs.get(1).start());assertTrue(jobs.get(1).initial());
    }
    @Test void repeatedChangesOnOneDayAreRetainedAndNeverGiveNegativeIntervals(){
        var j=new HistoryTimeline();j.observe(5,state("Builder","A",false));j.observe(5,state("Chef","A",false));
        assertEquals(5,j.entries.get(0).end());assertEquals(3,j.entries.size());
    }

}

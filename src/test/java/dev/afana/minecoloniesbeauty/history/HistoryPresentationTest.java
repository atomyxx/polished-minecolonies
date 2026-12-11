package dev.afana.minecoloniesbeauty.history;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class HistoryPresentationTest {
    @Test void trainingAndUnemploymentAreNotCalledNewJobs(){
        assertEquals("Became unemployed",HistoryPresentation.jobLabel("Unemployed"));
        assertEquals("Became a student at block.minecolonies.blockhutlibrary",HistoryPresentation.jobLabel("com.minecolonies.job.student"));
        assertEquals("Became a student at block.minecolonies.blockhutarchery",HistoryPresentation.jobLabel("com.minecolonies.job.archertraining"));
        assertEquals("Became a student at block.minecolonies.blockhutcombatacademy",HistoryPresentation.jobLabel("com.minecolonies.job.combattraining"));
        assertEquals("Became a student at Library",HistoryPresentation.jobLabel("Student at Library"));
        assertEquals("New Job: Builder",HistoryPresentation.jobLabel("Builder"));
    }
    @Test void initialAndSameDayUnemploymentNeverAppearsAsANewJob(){
        var journal=new HistoryTimeline();
        journal.observe(700,new HistoryTimeline.State("Unemployed","none","no home",false));
        journal.observe(700,new HistoryTimeline.State("Builder","A","Residence",false));
        journal.observe(701,new HistoryTimeline.State("Unemployed","A","Residence",false));
        assertFalse(HistoryPresentation.groups(journal.entries,701).stream().flatMap(g->g.entries().stream()).anyMatch(HistoryPresentation::unemployed));
        assertTrue(HistoryPresentation.groups(journal.entries,702).stream().flatMap(g->g.entries().stream()).anyMatch(HistoryPresentation::unemployed));
        journal.observe(702,new HistoryTimeline.State("Chef","A","Residence",false));
        journal.observe(702,new HistoryTimeline.State("Unemployed","A","Residence",false));
        journal.observe(702,new HistoryTimeline.State("Builder","A","Residence",false));
        var shown=HistoryPresentation.groups(journal.entries,703).stream().flatMap(g->g.entries().stream()).filter(HistoryPresentation::unemployed).toList();
        assertEquals(1,shown.size());assertEquals(701,shown.get(0).start());
        assertEquals(3,journal.entries.stream().filter(HistoryPresentation::unemployed).count());
    }
    private HistoryTimeline.Entry e(String kind,int day,String text){return new HistoryTimeline.Entry(kind,day,day,text,false);}
    @Test void groupsDifferentEventsUnderOneDayAndSortsDays(){
        var groups=HistoryPresentation.groups(List.of(e("job",8,"Builder"),e("home",7,"Moved to A"),e("illness",8,"Illness")));
        assertEquals(List.of(7,8),groups.stream().map(HistoryPresentation.Day::day).toList());
        assertEquals(2,groups.get(1).entries().size());
    }
    @Test void hidesTemporaryAndInitialHomelessnessWithoutChangingJournal(){
        var events=List.of(e("home",7,"Home when recording started: no home"),e("home",7,"Became homeless"),e("illness",7,"Illness"),e("home",7,"Moved to A"));
        var shown=HistoryPresentation.groups(events).get(0).entries();
        assertEquals(List.of(events.get(2),events.get(3)),shown);assertEquals(4,events.size());
    }
    @Test void retainsFinalHomelessnessAndHomelessnessOnPreviousDay(){
        var events=List.of(e("home",6,"Became homeless"),e("home",7,"Moved to A"),e("home",7,"Became homeless"));
        assertEquals(3,HistoryPresentation.groups(events).stream().mapToInt(g->g.entries().size()).sum());
    }
    @Test void paginationKeepsDayTogetherAndFiltersBeforeSplitting(){
        var events=new ArrayList<HistoryTimeline.Entry>();
        for(int i=0;i<39;i++)events.add(e("job",i,"Builder"));
        events.add(e("home",40,"Became homeless"));events.add(e("illness",40,"Illness"));events.add(e("home",40,"Moved to A"));
        var pages=HistoryPresentation.pages(events);
        assertEquals(2,pages.size());assertEquals(39,pages.get(0).size());assertEquals(2,pages.get(1).size());
    }
    @Test void exceptionalBusyDayStillRespectsPacketLimit(){
        var events=new ArrayList<HistoryTimeline.Entry>();for(int i=0;i<85;i++)events.add(e("note",1,"Event"));
        assertEquals(List.of(40,40,5),HistoryPresentation.pages(events).stream().map(List::size).toList());
        assertEquals(List.of(List.of()),HistoryPresentation.pages(List.of()));
    }
}

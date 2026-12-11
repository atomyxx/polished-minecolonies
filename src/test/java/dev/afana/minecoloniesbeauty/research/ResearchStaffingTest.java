package dev.afana.minecoloniesbeauty.research;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ResearchStaffingTest {
    @Test void fiveStartedWithOneResearcherMeansFourWaiting(){var status=new ResearchStaffing(1,5,5);assertEquals(1,status.active());assertEquals(4,status.waiting());}
    @Test void fullStaffingAdvancesAllStartedResearch(){var status=new ResearchStaffing(5,5,5);assertEquals(5,status.active());assertEquals(0,status.waiting());}
    @Test void noWorkersMeansAllResearchWaits(){var status=new ResearchStaffing(0,5,3);assertEquals(0,status.active());assertEquals(3,status.waiting());}
    @Test void idleResearchersDoNotCountAsActiveResearch(){var status=new ResearchStaffing(5,5,2);assertEquals(2,status.active());assertEquals(0,status.waiting());}
}

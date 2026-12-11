package dev.afana.minecoloniesbeauty.students;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TrainingOrderTest {
    @Test void libraryUsesOnlyIntelligence(){assertEquals(7,StudentProgress.trainingScore(7,99,false));}
    @Test void trainingUsesWeightedSkillsWithoutIntegerTruncation(){assertEquals(5.75,StudentProgress.trainingScore(10,3,true));}
    @Test void weakerWeightedCandidateComesFirst(){assertTrue(StudentProgress.trainingScore(4,8,true)<StudentProgress.trainingScore(8,4,true));}
}

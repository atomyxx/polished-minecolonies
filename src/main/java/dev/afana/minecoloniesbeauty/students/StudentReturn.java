package dev.afana.minecoloniesbeauty.students;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.core.colony.buildings.modules.WorkerBuildingModule;
import dev.afana.minecoloniesbeauty.mixin.WorkerResearchAccessor;

public final class StudentReturn {
    public static WorkerBuildingModule target(ICitizenData citizen) {
        if(citizen.isChild() || citizen.hasQuestAssignment() || citizen.getColony().getTravellingManager().isTravelling(citizen)
            || !(citizen instanceof PreviousWorkplace.Access access))return null;
        var previous=access.beauty$previousWorkplace();
        if(previous==null)return null;
        var building=citizen.getColony().getServerBuildingManager().getBuilding(previous.position());
        if(building==null || building.getBuildingLevel()<=0 || StudentsNetwork.supports(building.getBuildingType()))return null;
        var allowed=com.minecolonies.core.util.BuildingUtils.getAllowedJobs(citizen.getColony().getWorld(),previous.position());
        return building.getModulesByType(WorkerBuildingModule.class).stream().filter(m ->
            m.getJobEntry().getKey().toString().equals(previous.job()) && allowed.test(m.getJobEntry()) && !m.isFull()).filter(m -> {
                var requirement=((WorkerResearchAccessor)m).beauty$researchRequirement();
                return requirement==null || citizen.getColony().getResearchManager().getResearchEffects().getEffectStrength(requirement)>0;
            }).findFirst().orElse(null);
    }
    public static boolean restore(ICitizenData citizen,WorkerBuildingModule school) {
        var target=target(citizen);
        if(target==null || !school.hasAssignedCitizen(citizen))return false;
        school.removeCitizen(citizen);
        try {
            if(target.assignCitizen(citizen))return true;
        } catch(RuntimeException failure) {
            if(target.hasAssignedCitizen(citizen))target.removeCitizen(citizen);
            school.assignCitizen(citizen);
            throw failure;
        }
        school.assignCitizen(citizen);
        return false;
    }
    private StudentReturn() { }
}

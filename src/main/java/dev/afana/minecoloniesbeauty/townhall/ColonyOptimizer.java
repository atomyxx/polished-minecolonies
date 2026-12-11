package dev.afana.minecoloniesbeauty.townhall;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.core.colony.buildings.modules.AbstractAssignedCitizenModule;
import com.minecolonies.core.colony.buildings.modules.LivingBuildingModule;
import com.minecolonies.core.colony.buildings.modules.WorkerBuildingModule;
import com.minecolonies.core.colony.buildings.modules.ChildrenBuildingModule;
import dev.afana.minecoloniesbeauty.mixin.WorkerResearchAccessor;
import java.util.*;

public final class ColonyOptimizer {
    private record Slot(AbstractAssignedCitizenModule module, boolean occupied) { }
    public static String run(IColony colony, boolean jobs) {
        var all = colony.getCitizenManager().getCitizens().stream().sorted(Comparator.comparingInt(ICitizenData::getId)).toList();
        List<AbstractAssignedCitizenModule> modules = new ArrayList<>();
        colony.getServerBuildingManager().getBuildings().values().stream()
            .filter(b -> b.getBuildingLevel() > 0).sorted(Comparator.comparingLong(b -> b.getPosition().asLong()))
            .forEach(b -> {
                if (jobs) modules.addAll(b.getModulesByType(WorkerBuildingModule.class).stream()
                    .filter(module -> !(module instanceof ChildrenBuildingModule)).toList());
                else modules.addAll(b.getModulesByType(LivingBuildingModule.class));
            });
        Map<ICitizenData, AbstractAssignedCitizenModule> old = new IdentityHashMap<>();
        for (var module : modules) for (var citizen : module.getAssignedCitizen()) old.put(citizen, module);
        var citizens = all.stream().filter(c -> (!jobs || !c.isChild()) && !c.hasQuestAssignment()
            && !colony.getTravellingManager().isTravelling(c)
            && (old.containsKey(c) || (jobs ? c.getJob() == null : c.getHomeBuilding() == null))).toList();
        int n = citizens.size();
        if (n == 0) return "No eligible citizens to optimize.";
        if (n > 512) return "Optimization supports up to 512 eligible citizens. No changes made.";
        Set<ICitizenData> eligible = Collections.newSetFromMap(new IdentityHashMap<>()); eligible.addAll(citizens);
        List<Slot> slots = new ArrayList<>();
        for (var module : modules) {
            var residents = module.getAssignedCitizen();
            int reserved = (int) residents.stream().filter(c -> !eligible.contains(c)).count();
            int occupied = residents.size() - reserved;
            int capacity = Math.max(0, module.getModuleMax() - reserved);
            if (capacity < occupied) return "A building is over capacity. No changes made.";
            if (jobs) {
                var requirement = ((WorkerResearchAccessor) module).beauty$researchRequirement();
                if (requirement != null && colony.getResearchManager().getResearchEffects().getEffectStrength(requirement) <= 0)
                    capacity = occupied;
            }
            for (int i = 0; i < Math.min(n, capacity); i++) slots.add(new Slot(module, i < occupied));
        }
        if (slots.isEmpty()) return "No available buildings. No changes made.";
        if (slots.size() + n > 4096) return "Too many assignment slots. No changes made.";
        long[][] cost = new long[n][slots.size() + n];
        for (int i = 0; i < n; i++) {
            var citizen = citizens.get(i);
            for (int j = 0; j < slots.size(); j++) {
                var slot = slots.get(j);
                long changed = old.get(citizen) == slot.module() ? 0 : 1;
                if (jobs) {
                    var worker = (WorkerBuildingModule) slot.module();
                    var skills = citizen.getCitizenSkillHandler();
                    long score = 2L * Math.min(1_000_000, skills.getLevel(worker.getPrimarySkill()))
                        + Math.min(1_000_000, skills.getLevel(worker.getSecondarySkill()));
                    cost[i][j] = -(slot.occupied() ? 1_000_000_000_000_000L : 0) - 1_000_000_000_000L - score * (n + 1L) + changed;
                } else {
                    var work = citizen.getWorkBuilding();
                    double distance = work == null ? 0 : Math.sqrt(work.getPosition().distSqr(slot.module().getBuilding().getPosition()));
                    cost[i][j] = HousingCost.cost(distance,
                        slot.module() instanceof com.minecolonies.core.colony.buildings.modules.TavernLivingBuildingModule, changed != 0, n);
                }
            }
            Arrays.fill(cost[i], slots.size(), cost[i].length, jobs ? 0 : 1_000_000_000_000_000L + (old.containsKey(citizen) ? 1_000_000_000_000_000L : 0));
        }
        int[] plan = AssignmentSolver.minimize(cost);
        Map<ICitizenData, AbstractAssignedCitizenModule> changes = new LinkedHashMap<>();
        int unassigned = 0;
        for (int i = 0; i < n; i++) {
            var target = plan[i] < slots.size() ? slots.get(plan[i]).module() : null;
            if (target == null) unassigned++;
            if (old.get(citizens.get(i)) != target) changes.put(citizens.get(i), target);
        }
        // The complete plan is computed before any mutation. Use normal assignment callbacks
        // so MineColonies updates jobs, beds, requests, capacities and client views.
        try {
            for (var citizen : changes.keySet()) if (old.get(citizen) != null) old.get(citizen).removeCitizen(citizen);
            for (var entry : changes.entrySet()) if (entry.getValue() != null && !entry.getValue().assignCitizen(entry.getKey()))
                throw new IllegalStateException("Assignment rejected for citizen " + entry.getKey().getId());
        } catch (RuntimeException failure) {
            // Restore placements on an unexpected rejection; this is not a user-facing undo.
            for (var entry : changes.entrySet()) if (entry.getValue() != null && entry.getValue().hasAssignedCitizen(entry.getKey())) entry.getValue().removeCitizen(entry.getKey());
            for (var citizen : changes.keySet()) if (old.get(citizen) != null && !old.get(citizen).hasAssignedCitizen(citizen)) old.get(citizen).assignCitizen(citizen);
            throw failure;
        }
        colony.getCitizenManager().markDirty();
        return (jobs ? "Jobs" : "Homes") + " optimized. Changed: " + changes.size() + ". Unassigned: " + unassigned + ". Skipped: " + (all.size() - n) + ".";
    }
    private ColonyOptimizer() { }
}


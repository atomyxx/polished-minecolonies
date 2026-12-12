package dev.afana.minecoloniesbeauty.history;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
class HistoryContractTest {
    private ClassNode read(String type) throws Exception {
        try(var jar=new ZipFile(System.getProperty("minecoloniesJar"))){var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry(type+".class")).readAllBytes()).accept(node,0);return node;}
    }
    @Test void historyHooksExistWithExpectedDescriptors() throws Exception {
        var manager=read("com/minecolonies/core/colony/managers/CitizenManager");
        assertTrue(manager.methods.stream().anyMatch(m->m.name.equals("createAndRegisterCivilianData")
            &&m.desc.equals("()Lcom/minecolonies/api/colony/ICitizenData;")));
        var recruitment=read("com/minecolonies/core/colony/interactionhandling/RecruitmentInteraction");
        assertTrue(recruitment.methods.stream().anyMatch(m->java.util.Arrays.stream(m.instructions.toArray())
            .anyMatch(i->i instanceof org.objectweb.asm.tree.MethodInsnNode call
                &&call.name.equals("createAndRegisterCivilianData")
                &&call.owner.equals("com/minecolonies/api/colony/managers/interfaces/ICitizenManager"))));
        var citizen=read("com/minecolonies/core/colony/CitizenData");
        for(String signature:new String[]{"update(I)V","deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V","setJob(Lcom/minecolonies/api/colony/jobs/IJob;Z)V","setHomeBuilding(Lcom/minecolonies/api/colony/buildings/IBuilding;)V"})
            assertTrue(citizen.methods.stream().anyMatch(m->(m.name+m.desc).equals(signature)),signature);
        var disease=read("com/minecolonies/core/entity/citizen/citizenhandlers/CitizenDiseaseHandler");
        for(String name:new String[]{"cure","onCollission","setDisease"})assertTrue(disease.methods.stream().anyMatch(m->m.name.equals(name)));
        assertTrue(disease.fields.stream().anyMatch(f->f.name.equals("citizenData")));
        var events=read("com/minecolonies/core/colony/managers/EventDescriptionManager");
        assertTrue(events.fields.stream().anyMatch(f->f.name.equals("eventDescs")&&f.desc.equals("Ljava/util/LinkedList;")));
    }
}

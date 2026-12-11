package dev.afana.minecoloniesbeauty.warehouse;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class NavigationContractTest {
    private ClassNode read(String type) throws Exception {
        try (var jar = new ZipFile(System.getProperty("minecoloniesJar"))) {
            var node = new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry(type + ".class")).readAllBytes()).accept(node,0);
            return node;
        }
    }
    @Test void warehouseDefinesTheInterceptedWindowFactory() throws Exception {
        var view = read("com/minecolonies/core/colony/buildings/workerbuildings/BuildingWareHouse$View");
        assertTrue(view.methods.stream().anyMatch(m -> m.name.equals("getWindow") && m.desc.equals("()Lcom/ldtteam/blockui/views/BOWindow;")));
    }
    @Test void colonyVisitorMapAndNativeInteractionConstructorExist() throws Exception {
        var colony = read("com/minecolonies/core/colony/ColonyView");
        assertTrue(colony.fields.stream().anyMatch(f -> f.name.equals("visitors") && f.desc.equals("Ljava/util/Map;")));
        var interaction = read("com/minecolonies/core/client/gui/WindowInteraction");
        assertTrue(interaction.methods.stream().anyMatch(m -> m.name.equals("<init>") && m.desc.equals("(Lcom/minecolonies/api/colony/ICitizenDataView;)V")));
        read("com/minecolonies/core/colony/buildings/modules/TavernBuildingModule$View");
    }
    @Test void guestNavigationHooksMatchBundledVersion() throws Exception {
        var skeleton = read("com/minecolonies/core/client/gui/AbstractWindowSkeleton");
        assertTrue(skeleton.fields.stream().anyMatch(f -> f.name.equals("parent") && f.desc.equals("Lcom/ldtteam/blockui/views/BOWindow;")));
        var dialog = read("com/minecolonies/core/client/gui/WindowInteraction");
        for (String field : new String[]{"citizen","interactions","currentInteraction"})
            assertTrue(dialog.fields.stream().anyMatch(f -> f.name.equals(field)));
        assertTrue(dialog.methods.stream().anyMatch(m -> m.name.equals("onButtonClicked") && m.desc.equals("(Lcom/ldtteam/blockui/controls/Button;)V")));
    }
}

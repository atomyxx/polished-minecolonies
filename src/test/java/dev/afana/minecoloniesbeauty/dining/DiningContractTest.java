package dev.afana.minecoloniesbeauty.dining;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class DiningContractTest {
    private static ClassNode read(String jarPath, String type) throws Exception {
        try (var jar = new ZipFile(jarPath)) {
            var node = new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry(type + ".class")).readAllBytes()).accept(node, 0);
            return node;
        }
    }
    @Test void recipeWindowAndTooltipHooksExistInBundledDependencies() throws Exception {
        var window = read(System.getProperty("minecoloniesJar"), "com/minecolonies/core/client/gui/modules/building/WindowListRecipes");
        assertTrue(window.methods.stream().anyMatch(m -> m.name.equals("<init>")
            && m.desc.equals("(Lcom/minecolonies/core/colony/buildings/moduleviews/CraftingModuleView;)V")));
        assertTrue(window.methods.stream().anyMatch(m -> m.name.equals("onOpened") && m.desc.equals("()V")));
        var icon = read(System.getProperty("blockuiJar"), "com/ldtteam/blockui/controls/ItemIcon");
        assertTrue(icon.methods.stream().anyMatch(m -> m.name.equals("onUpdate") && m.desc.equals("()V")));
        var list = read(System.getProperty("blockuiJar"), "com/ldtteam/blockui/views/ScrollingList");
        assertTrue(list.fields.stream().anyMatch(f -> f.name.equals("dataProvider")
            && f.desc.equals("Lcom/ldtteam/blockui/views/ScrollingList$DataProvider;")));
    }
    @Test void nativeMenuMessageSupportsBothOperations() throws Exception {
        var message = read(System.getProperty("minecoloniesJar"), "com/minecolonies/core/network/messages/server/colony/building/AlterRestaurantMenuItemMessage");
        for (String name : new String[]{"addMenuItem", "removeMenuItem"})
            assertTrue(message.methods.stream().anyMatch(m -> m.name.equals(name)
                && m.desc.startsWith("(Lcom/minecolonies/api/colony/buildings/views/IBuildingView;Lnet/minecraft/world/item/ItemStack;I)")));
    }
}

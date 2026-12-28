package dev.afana.minecoloniesbeauty.release;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.AnnotationNode;
import java.util.List;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class BrewingProductionContractTest {
    @Test void brewingMenuUsesBottleSlotsFirst() throws Exception {
        try (var colonies = new ZipFile(System.getProperty("minecoloniesJar"))) {
            var menu = new ClassNode();
            new ClassReader(colonies.getInputStream(colonies.getEntry(
                "com/minecolonies/api/inventory/container/ContainerCraftingBrewingstand.class"))).accept(menu, 0);
            for (String setter : List.of("setContainer", "setInput")) {
                var method = menu.methods.stream().filter(m -> m.name.equals(setter)).findFirst().orElseThrow();
                var indices = new java.util.ArrayList<Integer>();
                for (var instruction : method.instructions) {
                    if (instruction instanceof org.objectweb.asm.tree.MethodInsnNode call && call.name.equals("getSlot"))
                        indices.add(call.getPrevious().getOpcode() - org.objectweb.asm.Opcodes.ICONST_0);
                }
                assertEquals(setter.equals("setContainer") ? List.of(0, 1, 2) : List.of(3), indices, setter);
            }
        }
    }

    @Test void doneInjectionMatchesPublishedMineColoniesHandler() throws Exception {
        try (var addon = new ZipFile(System.getProperty("addonJar"));
             var colonies = new ZipFile(System.getProperty("minecoloniesJar"))) {
            var mixin = new ClassNode();
            new ClassReader(addon.getInputStream(addon.getEntry(
                "dev/afana/minecoloniesbeauty/mixin/BrewingDoneMixin.class"))).accept(mixin, 0);
            var target = new ClassNode();
            new ClassReader(colonies.getInputStream(colonies.getEntry(
                "com/minecolonies/core/client/gui/containers/WindowBrewingstandCrafting$OnButtonPress.class"))).accept(target, 0);
            var hook = mixin.methods.stream().filter(m -> m.name.equals("beauty$confirmChain")).findFirst().orElseThrow();
            AnnotationNode injection = hook.visibleAnnotations.stream().filter(a ->
                a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")).findFirst().orElseThrow();
            int index = injection.values.indexOf("method");
            assertTrue(index >= 0);
            var selectors = (List<?>) injection.values.get(index + 1);
            assertTrue(target.methods.stream().anyMatch(m -> selectors.contains(m.name)
                && m.desc.equals("(Lnet/minecraft/client/gui/components/Button;)V")),
                "Done must target the published production method, not only its development name");
            assertTrue(target.fields.stream().anyMatch(f -> f.name.equals("this$0")
                && f.desc.equals("Lcom/minecolonies/core/client/gui/containers/WindowBrewingstandCrafting;")));
        }
    }
}

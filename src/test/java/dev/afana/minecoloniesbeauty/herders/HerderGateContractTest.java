package dev.afana.minecoloniesbeauty.herders;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.util.List;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class HerderGateContractTest {
    private static final String MC = System.getProperty("minecoloniesJar");
    private ClassNode read(String jar, String name) throws Exception {
        try (var zip = new ZipFile(jar)) {
            var node = new ClassNode();
            new ClassReader(zip.getInputStream(zip.getEntry(name + ".class"))).accept(node, 0);
            return node;
        }
    }
    @Test void bothNativeGateMutationsHaveTheExpectedEntityAndPosition() throws Exception {
        var type = read(MC, "com/minecolonies/core/entity/ai/minimal/EntityAIInteractToggleAble$FenceToggle");
        String descriptor = "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V";
        for (String name : List.of("toggleBlock", "toggleBlockClosed"))
            assertEquals(1, type.methods.stream().filter(m -> m.name.equals(name) && m.desc.equals(descriptor)).count());
    }
    @Test void nativePathfinderAlreadyPermitsGatesAndDefaultsToEnabled() throws Exception {
        var options = read(MC, "com/minecolonies/core/entity/pathfinding/PathingOptions");
        boolean enabled = false;
        for (var method : options.methods) if (method.name.equals("<init>"))
            for (var insn : method.instructions)
                if (insn instanceof FieldInsnNode field && field.name.equals("enterGates") && field.getOpcode() == Opcodes.PUTFIELD)
                    enabled = insn.getPrevious().getOpcode() == Opcodes.ICONST_1;
        assertTrue(enabled);
        var path = read(MC, "com/minecolonies/core/entity/pathfinding/pathjobs/AbstractPathJob");
        boolean usesGateOption = false, checksFenceGate = false;
        for (var method : path.methods) if (method.name.equals("isPassable")) for (var insn : method.instructions) {
            if (insn instanceof MethodInsnNode call && call.name.equals("canEnterGates")) usesGateOption = true;
            if (insn instanceof TypeInsnNode type && type.desc.equals("net/minecraft/world/level/block/FenceGateBlock")) checksFenceGate = true;
        }
        assertTrue(usesGateOption && checksFenceGate);
    }
    @Test void collisionHookNamesIncludeProductionAndDevelopmentMappings() throws Exception {
        var mixin = read(System.getProperty("addonJar"), "dev/afana/minecoloniesbeauty/mixin/HerderFenceCollisionMixin");
        var method = mixin.methods.stream().filter(m -> m.name.equals("beauty$allowAssignedHerder")).findFirst().orElseThrow();
        var annotation = method.visibleAnnotations.stream().filter(a -> a.desc.endsWith("/Inject;")).findFirst().orElseThrow();
        assertEquals(List.of("getCollisionShape", "m_5939_"), annotation.values.get(annotation.values.indexOf("method") + 1));
        // The handler must use the real moving entity, never an empty or global collision context.
        boolean readsEntity = false;
        for (var insn : method.instructions) if (insn instanceof MethodInsnNode call
            && call.owner.equals("net/minecraft/world/phys/shapes/EntityCollisionContext")
            && call.desc.equals("()Lnet/minecraft/world/entity/Entity;")) readsEntity = true;
        assertTrue(readsEntity);
    }
}

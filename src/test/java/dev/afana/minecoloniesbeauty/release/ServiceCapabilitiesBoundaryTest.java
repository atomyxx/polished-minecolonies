package dev.afana.minecoloniesbeauty.release;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class ServiceCapabilitiesBoundaryTest {
    private ClassNode read(String path) throws Exception {
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            var node = new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/" + path + ".class"))).accept(node, 0);
            return node;
        }
    }

    @Test void serverAdvertisementNeverLoadsClientClasses() throws Exception {
        for (var method : read("ServiceCapabilities").methods) for (var instruction : method.instructions) {
            String owner = instruction instanceof MethodInsnNode m ? m.owner
                : instruction instanceof FieldInsnNode f ? f.owner : instruction instanceof TypeInsnNode t ? t.desc : "";
            assertFalse(owner.contains("/client/"), owner);
        }
    }

    @Test void closingScreensClearsRetainedCallbacks() throws Exception {
        for (String[] spec : new String[][] {
            {"client/recipes/RecipeMoveWindow", "reset", "recipes/RecipeOrderNetwork"},
            {"client/students/StudentsWindow", "onClosed", "students/StudentsNetwork"}
        }) {
            var method = read(spec[0]).methods.stream().filter(m -> m.name.equals(spec[1])).findFirst().orElseThrow();
            boolean clears = false;
            for (var instruction : method.instructions) if (instruction instanceof FieldInsnNode f)
                clears |= f.getOpcode() == org.objectweb.asm.Opcodes.PUTSTATIC && f.name.equals("receiver") && f.owner.endsWith(spec[2]);
            assertTrue(clears, spec[0]);
        }
    }
}

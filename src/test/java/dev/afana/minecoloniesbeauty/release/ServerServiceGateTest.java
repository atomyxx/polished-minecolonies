package dev.afana.minecoloniesbeauty.release;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class ServerServiceGateTest {
    @Test void disabledServicesReturnBeforeColonyLookupAndOnlyReadTheirOwnFlag() throws Exception {
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            for (String[] spec : new String[][] {
                {"students/StudentsNetwork", "STUDENT_PROGRESS"},
                {"recipes/RecipeOrderNetwork", "RECIPE_REORDER"}
            }) {
                var type = new ClassNode();
                new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/" + spec[0] + ".class"))).accept(type, 0);
                MethodNode handler = null;
                int gate = -1, lookup = -1;
                for (var method : type.methods) for (var instruction : method.instructions)
                    if (instruction instanceof FieldInsnNode field && field.name.equals(spec[1])) {
                        handler = method;
                        gate = method.instructions.indexOf(instruction);
                    }
                assertNotNull(handler, spec[0]);
                JumpInsnNode branch = null;
                for (var instruction : handler.instructions) {
                    int index = handler.instructions.indexOf(instruction);
                    if (instruction instanceof FieldInsnNode field && field.owner.endsWith("/ServerConfig"))
                        assertEquals(spec[1], field.name, "One service must not depend on another flag");
                    if (instruction instanceof MethodInsnNode call && call.owner.endsWith("/IColonyManager")) lookup = index;
                    if (index > gate && branch == null && instruction instanceof JumpInsnNode jump) branch = jump;
                }
                assertNotNull(branch);
                assertEquals(Opcodes.IFNE, branch.getOpcode());
                int enabled = handler.instructions.indexOf(branch.label);
                assertTrue(gate < enabled && enabled < lookup, "Gate must precede building lookup");
                boolean returns = false;
                for (int i = handler.instructions.indexOf(branch) + 1; i < enabled; i++)
                    returns |= handler.instructions.get(i).getOpcode() == Opcodes.RETURN;
                assertTrue(returns, "Disabled reply path must terminate without touching colony data");
            }
        }
    }
}

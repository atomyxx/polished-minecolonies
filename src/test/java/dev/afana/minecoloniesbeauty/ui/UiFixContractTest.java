package dev.afana.minecoloniesbeauty.ui;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
class UiFixContractTest {
    ClassNode read(String jar,String type)throws Exception{try(var zip=new ZipFile(jar)){var node=new ClassNode();new ClassReader(zip.getInputStream(zip.getEntry(type+".class"))).accept(node,0);return node;}}
    @Test void tooltipAndDiningHooksMatchBundledVersion()throws Exception{
        var pane=read(System.getProperty("blockuiJar"),"com/ldtteam/blockui/Pane");
        assertTrue(pane.fields.stream().anyMatch(f->f.name.equals("hoverSource")&&f.desc.equals("Lcom/ldtteam/blockui/Pane;")));
        assertTrue(pane.methods.stream().anyMatch(m->m.name.equals("drawLast")&&m.desc.equals("(Lcom/ldtteam/blockui/BOGuiGraphics;DD)V")));
        var window=read(System.getProperty("minecoloniesJar"),"com/minecolonies/core/client/gui/modules/building/RestaurantMenuModuleWindow");
        for(String name:new String[]{"onOpened","onUpdate"})assertTrue(window.methods.stream().anyMatch(m->m.name.equals(name)&&m.desc.equals("()V")));
    }
    @Test void visitorSyncHooksMatchBundledVersion()throws Exception{
        var manager=read(System.getProperty("minecoloniesJar"),"com/minecolonies/core/colony/managers/VisitorManager");
        assertTrue(manager.methods.stream().anyMatch(m->m.name.equals("removeCivilian")&&m.desc.equals("(Lcom/minecolonies/api/colony/ICivilianData;)V")));
        assertTrue(manager.methods.stream().anyMatch(m->m.name.equals("sendPackets")&&m.desc.equals("(Ljava/util/Set;Ljava/util/Set;)V")));
        var packet=read(System.getProperty("minecoloniesJar"),"com/minecolonies/core/network/messages/client/colony/ColonyVisitorViewDataMessage");
        assertTrue(packet.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals("(Lcom/minecolonies/api/colony/IColony;Ljava/util/Set;Z)V")));
    }
}

package dev.afana.minecoloniesbeauty.stock;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
class StockWindowContractTest {
    @Test void customWindowDoesNotRunTheNativeRowRenderer() throws Exception {
        try(var jar=new ZipFile(System.getProperty("addonJar"))){
            var node=new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/client/stock/MinimumStockWindow.class"))).accept(node,0);
            assertEquals("com/minecolonies/core/client/gui/AbstractModuleWindow",node.superName);
            var factory=javax.xml.parsers.DocumentBuilderFactory.newInstance();
            var xml=factory.newDocumentBuilder().parse(jar.getInputStream(jar.getEntry("assets/polishedminecolonies/gui/minimum_stock.xml")));
            var buttons=xml.getElementsByTagName("button");
            boolean found=false;
            for(int i=0;i<buttons.getLength();i++){
                var button=(org.w3c.dom.Element)buttons.item(i);
                if(button.getAttribute("id").equals("addStock")){found=true;assertEquals("black",button.getAttribute("color"));}
            }
            assertTrue(found);
        }
    }
}

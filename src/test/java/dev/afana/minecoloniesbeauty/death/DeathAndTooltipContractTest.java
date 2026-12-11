package dev.afana.minecoloniesbeauty.death;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
class DeathAndTooltipContractTest {
    private ClassNode read(String jarPath,String type)throws Exception{
        try(var jar=new ZipFile(jarPath)){var n=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry(type+".class"))).accept(n,0);return n;}
    }
    private Object value(AnnotationNode a,String key){int i=a.values.indexOf(key);assertTrue(i>=0,key);return a.values.get(i+1);}
    private int verify(String targetJar,String targetClass,String mixinClass)throws Exception{
        var target=read(targetJar,targetClass);var mixin=read(System.getProperty("addonJar"),"dev/afana/minecoloniesbeauty/mixin/"+mixinClass);int handlers=0;
        for(var method:mixin.methods)if(method.visibleAnnotations!=null)for(var annotation:method.visibleAnnotations){
            if(!annotation.desc.endsWith("/Redirect;")&&!annotation.desc.endsWith("/ModifyArg;"))continue;
            handlers++;
            @SuppressWarnings("unchecked") var names=(List<String>)value(annotation,"method");
            String invoke=(String)value((AnnotationNode)value(annotation,"at"),"target");int hits=0;
            for(var m:target.methods)if(names.contains(m.name))for(var ins:m.instructions)
                if(ins instanceof MethodInsnNode c&&invoke.equals("L"+c.owner+";"+c.name+c.desc))hits++;
            var at=(AnnotationNode)value(annotation,"at");
            if(at.values.contains("ordinal")) {
                assertEquals(4,hits,"Native death message append sequence changed");
                assertEquals(1,value(at,"ordinal"),"Coordinates belong after the grave direction");
            } else assertEquals(1,hits,method.name+" must select exactly one production invocation");
        }
        return handlers;
    }
    @Test void framePassHooksMatchProductionBlockUi()throws Exception{
        assertEquals(2,verify(System.getProperty("blockuiJar"),"com/ldtteam/blockui/BOScreen","WarehouseFrameMixin"));
    }
    @Test void deathCoordinatesModifyTheExistingMessageOnce()throws Exception{
        assertEquals(1,verify(System.getProperty("minecoloniesJar"),"com/minecolonies/core/entity/citizen/EntityCitizen","CitizenDeathLocationMixin"));
        var event=read(System.getProperty("minecoloniesJar"),"com/minecolonies/core/colony/eventhooks/citizenEvents/CitizenDiedEvent");
        assertTrue(event.fields.stream().anyMatch(f->f.name.equals("deathCause")));
        assertTrue(event.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/BlockPos;Ljava/lang/String;Ljava/lang/String;)V")));
    }
    @Test void coordinatesPreserveSignAndDistanceFollowsThem(){
        assertEquals("X: -123, Y: -64, Z: 456 (144 m)",DeathLocationText.grave(-123,-64,456,144));
    }
}

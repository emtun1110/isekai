import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
/** Precise call-site patch. No constructor, packet, layout, or model changes. */
public final class PatchLegacy implements Opcodes{
 static final String P="vn/isekai/",SP=P+"SmartPanel",HELP=P+"PactBossHudLegacy";
 static boolean call(AbstractInsnNode n,String owner,String name){return n instanceof MethodInsnNode m&&m.owner.equals(P+owner)&&m.name.equals(name);}
 static boolean prior(AbstractInsnNode n,String owner,String name,int limit){for(;n!=null&&limit-->0;n=n.getPrevious())if(call(n,owner,name))return true;return false;}
 static MethodInsnNode adjacent(AbstractInsnNode n,String name,boolean back,int limit){
  for(n=back?n.getPrevious():n.getNext();n!=null&&limit-->0;n=back?n.getPrevious():n.getNext())if(call(n,"SmartPanel",name))return (MethodInsnNode)n;
  throw new IllegalStateException("missing scoped "+name);
 }
 static void wrap(MethodInsnNode n,String name){
  if(n.getOpcode()!=INVOKESTATIC)n.desc="(L"+SP+";"+n.desc.substring(1);
  n.owner=HELP;n.name=name;n.setOpcode(INVOKESTATIC);n.itf=false;
 }
 public static void main(String[] args)throws Exception{
  Path dir=Path.of(args[0]);for(String owner:List.of("Overlay","SmartPanel")){
   Path file=dir.resolve(P+owner+".class");var r=new ClassReader(Files.readAllBytes(file));var c=new ClassNode();r.accept(c,0);int count=0;
   for(MethodNode method:c.methods)if(method.name.equals(owner.equals("Overlay")?"paint":"render"))for(AbstractInsnNode n:method.instructions.toArray()){
    if(owner.equals("Overlay")&&call(n,"Lantern","meter")&&prior(n,"HudLink$Frame","hp",18)&&prior(n,"HudLink$Frame","max",18)){
     MethodInsnNode phase=adjacent(n,"end",true,30),marker1=adjacent(n,"box",false,25),marker2=adjacent(marker1,"box",false,25);
     MethodInsnNode armor=adjacent(marker2,"txt",false,50),hp=adjacent(armor,"end",false,35);
     if(!prior(hp,"HudLink$Frame","hp",25)||!prior(hp,"HudLink$Frame","max",25))throw new IllegalStateException("legacy HP text signature");
     wrap(phase,"phase");wrap((MethodInsnNode)n,"meter");wrap(marker1,"oldMarker");wrap(marker2,"oldMarker");wrap(armor,"armor");wrap(hp,"hp");count+=6;
    }else if(owner.equals("SmartPanel")&&call(n,"SmartPanel","end")&&prior(n,"Gala","health",15)&&prior(n,"Compass","hp",25)&&prior(n,"Compass","max",25)){
     var detail=adjacent(n,"txt",true,35);var bar=adjacent(n,"bar",false,35);
     if(!prior(detail,"Compass","detail",20)||!prior(bar,"Compass","hp",25)||!prior(bar,"Compass","max",25))throw new IllegalStateException("compact boss signature");
     wrap(detail,"compactDetail");wrap((MethodInsnNode)n,"compactHp");wrap(bar,"compactBar");count+=3;
    }
   }
   if(count!=(owner.equals("Overlay")?6:3))throw new IllegalStateException(owner+" exact hook count "+count);
   var w=new ClassWriter(r,0);c.accept(w);Files.write(file,w.toByteArray());System.out.println("BOSS HUD CLASSIC "+owner+" HOOKS PASS "+count);
  }
 }
}

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Exact audited call sites; refuse to emit a partially transformed game. */
public final class PatchTowerVariety implements Opcodes {
 private static final String PKG="vn/isekai/", HOOK=PKG+"PactTowerVariety";
 private static final String ROOM="L"+PKG+"Isekai$Room;", CAST="L"+PKG+"Combat$Cast;";
 private static final String LEVEL="Lnet/minecraft/server/level/ServerLevel;", PLAYER="Lnet/minecraft/server/level/ServerPlayer;";
 private static final String LIST="Ljava/util/List;", STR="Ljava/lang/String;";
 private static final String TICK="("+LEVEL+ROOM+LIST+")V";
 private static void require(boolean pass,String what){if(!pass)throw new IllegalStateException("Tower hook mismatch: "+what);}
 private static MethodNode method(ClassNode c,String name,String desc){
   return c.methods.stream().filter(m->m.name.equals(name)&&m.desc.equals(desc)).findFirst().orElseThrow();
 }
 private static void site(MethodNode method,String owner,String name,String desc,Consumer<MethodInsnNode> action){
   int count=0;
   for(var insn:method.instructions.toArray())
     if(insn instanceof MethodInsnNode m&&m.getOpcode()==INVOKESTATIC&&m.owner.equals(PKG+owner)&&m.name.equals(name)&&m.desc.equals(desc)){action.accept(m);count++;}
   require(count==1,method.name+"/"+owner+"."+name+" saw "+count);
 }
 private static void patch(Path root,String name,Consumer<ClassNode> f)throws Exception{
   Path path=root.resolve(PKG+name+".class");
   var cls=new ClassNode();
   new ClassReader(Files.readAllBytes(path)).accept(cls,0);
   require(cls.name.equals(PKG+name),name);
   f.accept(cls);
   var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
   cls.accept(cw);Files.write(path,cw.toByteArray());
 }
 private static void arrayLabel(MethodNode tick,String field,String hook){
   int count=0;
   for(var insn:tick.instructions.toArray()){
     if(!(insn instanceof FieldInsnNode member)||member.getOpcode()!=GETSTATIC||!member.owner.equals(PKG+"Myth")||!member.name.equals(field))continue;
     var next=insn.getNext();
     require(next instanceof VarInsnNode&&next.getOpcode()==ILOAD&&next.getNext().getOpcode()==AALOAD,"array label "+field);
     var add=new InsnList();
     add.add(new VarInsnNode(ALOAD,1));
     add.add(new MethodInsnNode(INVOKESTATIC,HOOK,hook,"("+STR+ROOM+")"+STR,false));
     tick.instructions.insert(next.getNext(),add);
     count++;
   }
   require(count==1,"label "+field);
 }
 private static void safety(MethodNode method,int roomSlot){
   site(method,"Myth","safe","(IDDDD)Z",m->{
     var last=m.getPrevious();
     require(last instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals(PKG+"Combat$Cast")&&f.name.equals("b"),"safe arguments "+method.name);
     require(last.getPrevious() instanceof VarInsnNode v&&v.getOpcode()==ALOAD,"cast slot "+method.name);
     var add=new InsnList();
     add.add(new VarInsnNode(ALOAD,roomSlot));
     add.add(new VarInsnNode(ALOAD,((VarInsnNode)last.getPrevious()).var));
     method.instructions.insertBefore(m,add);
     m.owner=HOOK;m.desc="(IDDDD"+ROOM+CAST+")Z";
   });
 }
 public static void main(String[] args)throws Exception{
   var root=Path.of(args[0]);
   patch(root,"Isekai",c->{
     int changed=0;
     for(var ins:method(c,"pulse","("+LEVEL+ROOM+")V").instructions)
       if(ins instanceof LdcInsnNode ldc&&ldc.cst instanceof String cmd&&cmd.startsWith("effect give ")&&
          (cmd.contains("distance=..25")||cmd.contains("distance=..30"))){
         ldc.cst=cmd.replace("distance=..25","distance=..38").replace("distance=..30","distance=..38");changed++;
       }
     require(changed==4,"tower pulse radius");
   });
   patch(root,"Zones",c->site(method(c,"spawn","("+LEVEL+ROOM+"ZI)Z"),"Expedition","summon","("+LEVEL+ROOM+STR+"ZI)I",m->m.owner=HOOK));
   patch(root,"Isekai",c->site(method(c,"tick","(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V"),"Combat","tick",TICK,m->m.owner=HOOK));
   patch(root,"Isekai",c->site(method(c,"tick","(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V"),"Isekai","wave","("+LEVEL+ROOM+")Z",m->m.owner=PKG+"PactSky"));
   patch(root,"Combat",c->{
     var tick=method(c,"tick",TICK);
     site(tick,"Boss13","next","("+ROOM+CAST+")I",m->m.owner=HOOK);
     site(tick,"Boss13","show","("+LEVEL+ROOM+LIST+CAST+STR+")V",m->m.owner=HOOK);
     site(tick,"Boss13","success","("+PLAYER+ROOM+"L"+PKG+"Combat$Fighter;"+CAST+")V",m->m.owner=HOOK);
     arrayLabel(tick,"FORM","title");arrayLabel(tick,"HINT","hint");
     safety(tick,1);
     var wire=method(c,"wire","("+STR+PLAYER+ROOM+")"+STR);
     site(wire,"Readout","append","("+STR+"[I)"+STR,m->{
       wire.instructions.insertBefore(m,new VarInsnNode(ALOAD,2));
       m.owner=HOOK;m.name="readout";m.desc="("+STR+"[I"+ROOM+")"+STR;
     });
   });
   System.out.println("TOWER DIVERSITY PATCH PASS: exact wave and second tick; original damage/rewards intact");
 }
}

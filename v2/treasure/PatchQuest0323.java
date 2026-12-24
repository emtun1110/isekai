import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Exact-base injection into the existing Guild.event call site. */
public class PatchQuest0323 {
 public static void main(String[] args)throws Exception{
  var path=Path.of(args[0]);
  var cl=new ClassNode();new ClassReader(Files.readAllBytes(path)).accept(cl,0);
  int count=0;
  for(var m:cl.methods)if(m.name.equals("event")&&m.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;IILjava/lang/String;)V"))
   for(AbstractInsnNode x=m.instructions.getFirst();x!=null;x=x.getNext())
    if(x instanceof MethodInsnNode i&&i.owner.equals("vn/isekai/Agenda")&&i.name.equals("hit")&&i.desc.equals("(IILjava/lang/String;Lvn/isekai/Agenda$Notice;)V")){
     m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,0));
     i.setOpcode(Opcodes.INVOKESTATIC);i.owner="vn/isekai/TreasureQuest";i.desc="(Lvn/isekai/Agenda;IILjava/lang/String;Lvn/isekai/Agenda$Notice;Lnet/minecraft/server/level/ServerPlayer;)V";i.itf=false;count++;
    }
  if(count!=1)throw new IllegalStateException("Expected one exact Guild.event hook, got "+count);
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cl.accept(writer);Files.write(path,writer.toByteArray());
  System.out.println("TREASURE QUEST HOOK PASS");
 }
}

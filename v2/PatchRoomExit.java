import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Replace exactly the obsolete room boundary gate and its generic retreat notice. */
public final class PatchRoomExit implements Opcodes {
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]);
  var c=new ClassNode();new ClassReader(Files.readAllBytes(path)).accept(c,0);
  var m=c.methods.stream().filter(x->x.name.equals("tick")&&x.desc.equals("(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V")).findFirst().orElseThrow();
  int gate=0,notice=0;
  for(var ins:m.instructions.toArray()){
   if(ins instanceof MethodInsnNode call&&call.name.equals("m_20275_")&&call.desc.equals("(DDD)D")
      &&call.getNext() instanceof LdcInsnNode d&&Double.valueOf(625.0).equals(d.cst)){
    if(!(d.getNext().getOpcode()==DCMPL&&d.getNext().getNext().getOpcode()==IFLE))throw new IllegalStateException("bounds branch");
    var f=call.getPrevious();while(f!=null&&!(f instanceof FieldInsnNode))f=f.getPrevious();
    if(!(f instanceof FieldInsnNode x)||!x.owner.equals("vn/isekai/Isekai$Room")||!x.name.equals("x")
       ||!(f.getPrevious() instanceof VarInsnNode room)||room.getOpcode()!=ALOAD)throw new IllegalStateException("room slot");
    m.instructions.insertBefore(call,new VarInsnNode(ALOAD,room.var));
    m.instructions.set(call,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactTerrain","distanceGate","(Lnet/minecraft/server/level/ServerPlayer;DDDLvn/isekai/Isekai$Room;)D",false));
    gate++;
   }
   if(ins instanceof LdcInsnNode d&&d.cst instanceof String t&&t.contains("Đã rời thử thách.")
      &&d.getNext() instanceof MethodInsnNode say&&say.name.equals("say")){
    m.instructions.insertBefore(say,new VarInsnNode(ALOAD,0));
    m.instructions.set(say,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactTerrain","exitNotice","(Lnet/minecraft/server/level/ServerPlayer;Ljava/lang/String;Lvn/isekai/Isekai;)V",false));
    notice++;
   }
  }
  if(gate!=1||notice!=1)throw new IllegalStateException("Room guard sites "+gate+"/"+notice);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(path,out.toByteArray());
  System.out.println("ROOM BOUNDARY PATCH PASS");
 }
}

import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public class PatchLegacy implements Opcodes {
 public static void main(String[] args)throws Exception{
  var path=Path.of(args[0]);var type=new ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(type,0);
  int count=0;
  for(var m:type.methods)if(m.name.equals("join")&&m.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;Lvn/isekai/Isekai$Room;)V")){
   for(var ins:m.instructions.toArray()){
    if(ins instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("vn/isekai/Stage")&&f.name.equals("depth")){
     m.instructions.insertBefore(f,new VarInsnNode(ALOAD,1));
     m.instructions.set(f,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactHeritage","admission","(Lvn/isekai/Stage;Lnet/minecraft/server/level/ServerPlayer;)Ljava/math/BigInteger;",false));
     count++;
    }
   }
  }
  if(count!=2)throw new IllegalStateException("Unexpected join guards "+count);
  // The 128-block grid leaves 24 blocks between adjacent cleanup boxes.
  int edges=0;
  for(var m:type.methods)if(m.name.equals("clean")&&m.desc.equals("(Lnet/minecraft/server/level/ServerLevel;Lvn/isekai/Isekai$Room;)V")){
   for(var ins:m.instructions.toArray()){
    if(ins instanceof IntInsnNode i&&i.getOpcode()==BIPUSH&&i.operand==38){i.operand=52;edges++;}
    if(ins instanceof LdcInsnNode l&&l.cst instanceof Double d&&Math.abs(d)==38){l.cst=Math.copySign(52.0,d);edges++;}
   }
   var hook=new InsnList();
   hook.add(new VarInsnNode(ALOAD,0));hook.add(new VarInsnNode(ALOAD,1));
   hook.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactTerrain","retire",m.desc,false));
   m.instructions.insert(hook);
  }
  if(edges!=6)throw new IllegalStateException("Unexpected cleanup bounds "+edges);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);type.accept(out);Files.write(path,out.toByteArray());
 }
}

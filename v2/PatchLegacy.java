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
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);type.accept(out);Files.write(path,out.toByteArray());
 }
}

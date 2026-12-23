import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class PatchBossMotion implements Opcodes{
 public static void main(String[] args)throws Exception{
  var path=Path.of(args[0]);var c=new ClassNode();new ClassReader(Files.readAllBytes(path)).accept(c,0);
  int sites=0;
  for(var m:c.methods)if(m.name.equals("m_8119_")&&m.desc.equals("()V")){
   for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.name.equals("m_20334_")&&call.desc.equals("(DDD)V")){
    m.instructions.set(call,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactBossFocus","softImpulse","(Lnet/minecraft/world/entity/Mob;DDD)V",false));sites++;
   }
  }
  if(sites!=1)throw new IllegalStateException("Warden impulse sites "+sites);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(path,out.toByteArray());
  System.out.println("BOSS IMPULSE PATCH PASS");
 }
}

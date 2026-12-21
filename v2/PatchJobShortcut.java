import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Retire the legacy fixed Journey spell at its one real server entry point. */
public final class PatchJobShortcut implements Opcodes {
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]);var type=new ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(type,0);
  var descriptor="(Lnet/minecraft/server/level/ServerPlayer;)V";
  if(!type.name.equals("vn/isekai/Isekai"))throw new IllegalStateException("wrong class");
  var methods=type.methods.stream().filter(m->m.name.equals("skill")&&m.desc.equals(descriptor)&&(m.access&ACC_STATIC)==0).toList();
  if(methods.size()!=1)throw new IllegalStateException("unexpected legacy skill signature");
  var method=methods.get(0);
  method.instructions.clear();method.tryCatchBlocks.clear();
  if(method.localVariables!=null)method.localVariables.clear();
  method.instructions.add(new VarInsnNode(ALOAD,1));
  method.instructions.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactJobCombat","oldShortcut",descriptor,false));
  method.instructions.add(new InsnNode(RETURN));
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);type.accept(writer);Files.write(path,writer.toByteArray());
  System.out.println("JOB SHORTCUT PATCH PASS");
 }
}

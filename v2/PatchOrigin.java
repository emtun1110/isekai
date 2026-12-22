import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class PatchOrigin implements Opcodes {
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args[0]);
  ClassNode cls=new ClassNode();
  new ClassReader(Files.readAllBytes(file)).accept(cls,0);
  if(!cls.name.equals("vn/isekai/Titan$Life"))throw new IllegalArgumentException(cls.name);
  MethodNode take=cls.methods.stream().filter(m->m.name.equals("take")&&m.desc.equals("(I)I")).findFirst().orElseThrow();
  InsnList gate=new InsnList();
  gate.add(new VarInsnNode(ALOAD,0));
  gate.add(new VarInsnNode(ILOAD,1));
  gate.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactPantheon","limitHit","(Lvn/isekai/Titan$Life;I)I",false));
  gate.add(new VarInsnNode(ISTORE,1));
  take.instructions.insert(gate);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cls.accept(writer);
  Files.write(file,writer.toByteArray());
 }
}

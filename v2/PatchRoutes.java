import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

// Only the legacy raid liveness check consumes Life.hp directly.
public final class PatchRoutes implements Opcodes {
 public static void main(String[] args)throws Exception {
  Path file=Path.of(args[0]);
  ClassNode cls=new ClassNode();
  new ClassReader(Files.readAllBytes(file)).accept(cls,0);
  int changed=0;
  for(var method:cls.methods)for(var op:method.instructions.toArray()){
   if(op instanceof FieldInsnNode field && field.owner.equals("vn/isekai/Titan$Life")
      &&field.name.equals("hp")&&field.desc.equals("I")&&field.getOpcode()==GETFIELD){
    field.desc="J";
    InsnList compare=new InsnList();
    compare.add(new InsnNode(LCONST_0));
    compare.add(new InsnNode(LCMP));
    method.instructions.insert(field,compare);
    changed++;
   }
  }
  if(changed!=1)throw new IllegalStateException("Routes.hp reads="+changed);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cls.accept(writer);
  Files.write(file,writer.toByteArray());
 }
}

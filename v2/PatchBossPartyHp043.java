import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Exact method-only replacement of the released Titan pool; preserve every
 * other method, inner class, combat reaction and health persistence. */
public final class PatchBossPartyHp043 implements Opcodes {
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]);byte[] bytes=Files.readAllBytes(path);
  ClassReader reader=new ClassReader(bytes);ClassNode cls=new ClassNode();reader.accept(cls,0);
  if(!cls.name.equals("vn/isekai/Titan"))throw new IllegalArgumentException("expected Titan");
  int changed=0;
  for(MethodNode m:cls.methods)if(m.name.equals("pool")&&m.desc.equals("(Lvn/isekai/Stage;I)J")){
   int legacy=0,fallback=0;
   for(AbstractInsnNode it:m.instructions.toArray()){
    if(it instanceof MethodInsnNode op&&op.owner.equals("vn/isekai/PactBossScale")&&op.name.equals("total")&&op.desc.equals("(III)J"))legacy++;
    if(it instanceof LdcInsnNode ld&&ld.cst instanceof Double d&&d==.48)fallback++;
   }
   if(legacy!=1||fallback!=1)throw new IllegalStateException("unexpected Titan.pool "+legacy+"/"+fallback);
   m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
   m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
   var ins=m.instructions;
   ins.add(new VarInsnNode(ALOAD,0));
   ins.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/Titan","solo","(Lvn/isekai/Stage;)I",false));
   ins.add(new VarInsnNode(ILOAD,1));
   ins.add(new VarInsnNode(ALOAD,0));ins.add(new FieldInsnNode(GETFIELD,"vn/isekai/Stage","red","Z"));
   ins.add(new VarInsnNode(ALOAD,0));ins.add(new FieldInsnNode(GETFIELD,"vn/isekai/Stage","risk","Z"));
   ins.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactBossScale","pool","(IIZZ)J",false));
   ins.add(new InsnNode(LRETURN));m.maxLocals=2;m.maxStack=4;changed++;
  }
  if(changed!=1)throw new IllegalStateException("expected exactly one Titan pool method");
  ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);cls.accept(writer);Files.write(path,writer.toByteArray());
  System.out.println("BOSS PARTY PATCH PASS only Titan.pool changed");
 }
}

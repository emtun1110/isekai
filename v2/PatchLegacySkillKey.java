import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Remove only Alt+G's legacy command dispatch; this raw event was never a Controls binding. */
public final class PatchLegacySkillKey implements Opcodes {
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]);var type=new ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(type,0);
  if(!type.name.equals("vn/isekai/ClientHud"))throw new IllegalStateException("wrong class");
  var methods=type.methods.stream().filter(m->m.name.equals("keys")&&m.desc.equals("(Lnet/minecraftforge/client/event/InputEvent$Key;)V")&&(m.access&ACC_STATIC)!=0).toList();
  if(methods.size()!=1)throw new IllegalStateException("unexpected keyboard handler");
  var code=methods.get(0).instructions;int found=0;
  for(var insn:code.toArray()){
   if(!(insn instanceof LdcInsnNode key)||!"hoi skill".equals(key.cst))continue;
   if(!(key.getNext() instanceof MethodInsnNode call)||call.getOpcode()!=INVOKEVIRTUAL||
     !call.owner.equals("net/minecraft/client/multiplayer/ClientPacketListener")||
     !call.name.equals("m_246623_")||!call.desc.equals("(Ljava/lang/String;)V")||
     call.getNext().getOpcode()!=RETURN)throw new IllegalStateException("unexpected legacy key dispatch");
   // Discard the already loaded receiver. The original return and stack frames remain unchanged.
   code.set(key,new InsnNode(POP));
   code.remove(call);found++;
  }
  if(found!=1)throw new IllegalStateException("expected exactly one legacy key dispatch: "+found);
  var writer=new ClassWriter(0);type.accept(writer);Files.write(path,writer.toByteArray());
 }
}

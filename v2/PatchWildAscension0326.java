import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Narrow binary patch against pinned official Guild.kill. */
public final class PatchWildAscension0326 {
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]); ClassNode node=new ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(node,0);
  if(!node.name.equals("vn/isekai/Guild"))throw new IllegalArgumentException("expected Guild");
  int changed=0;
  for(MethodNode method:node.methods) if(method.name.equals("kill")&&method.desc.equals("(Lnet/minecraftforge/event/entity/living/LivingDeathEvent;)V")){
   for(AbstractInsnNode it:method.instructions.toArray())if(it instanceof MethodInsnNode op
      &&op.getOpcode()==Opcodes.INVOKESTATIC&&op.owner.equals("vn/isekai/Isekai")&&op.name.equals("xp")
      &&op.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;I)V")){
    method.instructions.insertBefore(op,new VarInsnNode(Opcodes.ALOAD,1));
    op.owner="vn/isekai/PactWild";op.name="ascensionKill";
    op.desc="(Lnet/minecraft/server/level/ServerPlayer;ILnet/minecraftforge/event/entity/living/LivingDeathEvent;)V";
    changed++;
   }
  }
  if(changed!=1)throw new IllegalStateException("Expected exactly one legacy Guild.kill XP call, found "+changed);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer); Files.write(path,writer.toByteArray());
  System.out.println("Guild managed Ascension pool redirect PASS");
 }
}

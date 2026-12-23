import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Single shared item identity for legacy Tower consumers; exact Dawn salvage guard site. */
public final class PatchGearIdentity implements Opcodes{
 public static void main(String[] args)throws Exception{
  var tower=Path.of(args[0]);var c=new ClassNode();new ClassReader(Files.readAllBytes(tower)).accept(c,0);int count=0;
  for(var m:c.methods)if(m.name.equals("tier")&&m.desc.equals("(Lnet/minecraft/world/item/ItemStack;II)I")){
   m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
   m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ILOAD,1));m.instructions.add(new VarInsnNode(ILOAD,2));
   m.instructions.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearIdentity","tier",m.desc,false));m.instructions.add(new InsnNode(IRETURN));count++;
  }
  if(count!=1)throw new IllegalStateException("Tower identity method sites "+count);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(tower,out.toByteArray());
  var dawn=Path.of(args[1]);var d=new ClassNode();new ClassReader(Files.readAllBytes(dawn)).accept(d,0);int calls=0,changed=0;
  for(var m:d.methods)if(m.name.equals("block")&&m.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;"))
   for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode x&&x.owner.equals("vn/isekai/Economy")&&x.name.equals("plus")&&x.desc.equals("(Lnet/minecraft/world/item/ItemStack;)I")){
    if(++calls==2){x.owner="vn/isekai/PactGearIdentity";x.name="salvageUpgrade";changed++;}
   }
  if(calls!=4||changed!=1)throw new IllegalStateException("Dawn salvage guard sites "+calls+"/"+changed);
  int messages=0;for(var m:d.methods)if(m.name.equals("block"))for(var ins:m.instructions.toArray())if(ins instanceof LdcInsnNode x&&"Không phân rã đồ đã rèn hoặc thức tỉnh.".equals(x.cst)){x.cst="Không phân rã đồ đã rèn, thức tỉnh hoặc mở/khảm ngọc nghề.";messages++;}
  if(messages!=1)throw new IllegalStateException("Dawn salvage warning sites "+messages);
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);d.accept(w);Files.write(dawn,w.toByteArray());System.out.println("GEAR IDENTITY AND LEGACY SALVAGE PATCH PASS");
 }
}

import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Remove precisely the old tower-only normal weapon bonus, preserve set/jewel/wings and Economy. */
public final class PatchGearWeapon implements Opcodes{
 public static void main(String[] args)throws Exception{
  var p=Path.of(args[0]);var c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);int sites=0,items=0,pools=0,stat=0,page=0;
  for(var m:c.methods)if(m.name.equals("attack")&&m.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;)D"))
   for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode x&&x.owner.equals("vn/isekai/TowerKit")&&x.name.equals("weapon")&&x.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;)I")){
    m.instructions.insertBefore(x,new InsnNode(POP));m.instructions.set(x,new InsnNode(ICONST_0));sites++;
   }
  for(var m:c.methods){
   if(m.name.equals("<clinit>"))for(var ins:m.instructions.toArray())if(ins instanceof FieldInsnNode x&&x.getOpcode()==PUTSTATIC&&x.owner.equals("vn/isekai/TowerKit")){
    if(x.name.equals("ITEMS")){m.instructions.insertBefore(x,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearLoot","append","([Lvn/isekai/TowerKit$Piece;)[Lvn/isekai/TowerKit$Piece;",false));items++;}
    if(x.name.equals("POOLS")){m.instructions.insertBefore(x,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearLoot","pools","([[I)[[I",false));pools++;}
   }
   if(m.name.equals("page"))for(var ins:m.instructions.toArray())if(ins instanceof FieldInsnNode x&&x.getOpcode()==GETSTATIC&&x.owner.equals("vn/isekai/TowerKit")&&x.name.equals("ATK")){
    var idx=ins.getNext();var load=idx.getNext();if(!(idx instanceof VarInsnNode)||load.getOpcode()!=IALOAD)throw new IllegalStateException("page weapon bonus shape");
    m.instructions.set(ins,new VarInsnNode(ALOAD,0));m.instructions.remove(idx);m.instructions.set(load,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearLoot","weaponBase","(Lnet/minecraft/server/level/ServerPlayer;)I",false));page++;
   }
   if(m.name.equals("stat")&&m.desc.equals("(II)Ljava/lang/String;")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
    m.instructions.add(new VarInsnNode(ILOAD,0));m.instructions.add(new VarInsnNode(ILOAD,1));m.instructions.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearLoot","stat","(II)Ljava/lang/String;",false));m.instructions.add(new InsnNode(ARETURN));stat++;
   }
  }
  if(items!=1||pools!=1||stat!=1||page!=1)throw new IllegalStateException("loot expansion patch sites "+items+"/"+pools+"/"+stat);
  if(sites!=1)throw new IllegalStateException("weapon attack patch sites "+sites);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(p,out.toByteArray());System.out.println("LEGACY WEAPON ATTACK PATCH PASS");
  if(args.length>1){
   var rarity=Path.of(args[1]);var rc=new ClassNode();new ClassReader(Files.readAllBytes(rarity)).accept(rc,0);
   int markers=0;
   for(var m:rc.methods)if(m.name.equals("item")&&m.desc.equals("(Lvn/isekai/Stage;I)Ljava/lang/String;"))
    for(var ins:m.instructions.toArray())if(ins.getOpcode()==ARETURN){
     m.instructions.insertBefore(ins,new VarInsnNode(ILOAD,1));
     m.instructions.insertBefore(ins,new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactGearLoot","markRelic","(Ljava/lang/String;I)Ljava/lang/String;",false));markers++;
    }
   if(markers!=1)throw new IllegalStateException("new relic marker patch sites "+markers);
   var rw=new ClassWriter(ClassWriter.COMPUTE_MAXS);rc.accept(rw);Files.write(rarity,rw.toByteArray());
   System.out.println("NEW RELIC LOOT MARKER PATCH PASS");
  }
 }
}

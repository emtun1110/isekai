import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Hooks every genuine Tower roster entry and legacy career choice without replacing persistence. */
public final class PatchPartyJobs implements Opcodes {
 static final String OWNER="vn/isekai/PactPartyJobs", P="Lnet/minecraft/server/level/ServerPlayer;";
 static void guard(MethodNode method,String name,String desc,int... locals){
  var hook=new InsnList();var ok=new LabelNode();
  for(int local:locals)hook.add(new VarInsnNode(ALOAD,local));
  hook.add(new MethodInsnNode(INVOKESTATIC,OWNER,name,desc,false));
  hook.add(new JumpInsnNode(IFNE,ok));hook.add(new InsnNode(RETURN));hook.add(ok);
  hook.add(new FrameNode(F_SAME,0,null,0,null));
  method.instructions.insert(hook);
 }
 public static void main(String[] args)throws Exception{
  Path path=Path.of(args[0]);var c=new ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(c,0);
  if(!c.name.equals("vn/isekai/Isekai"))throw new IllegalStateException("wrong class");
  int act=0,join=0,depart=0,queue=0;
  for(var m:c.methods){
   if(m.name.equals("act")&&m.desc.equals("("+P+"Ljava/lang/String;)V")){guard(m,"beforeLegacy","("+P+"Ljava/lang/String;)Z",1,2);act++;}
   if(m.name.equals("join")&&m.desc.equals("("+P+"Lvn/isekai/Isekai$Room;)V")){guard(m,"join","("+P+"Lvn/isekai/Isekai$Room;)Z",1,2);join++;}
   if(m.name.equals("depart")&&m.desc.equals("(Ljava/util/List;)V")){guard(m,"depart","(Ljava/util/List;)Z",1);depart++;}
   if(m.name.equals("gather")&&m.desc.equals("("+P+"Lvn/isekai/Squad;)V")){
    for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("vn/isekai/Squad")&&x.name.equals("add")&&x.desc.equals("(Ljava/util/UUID;J)Z")){
     m.instructions.insertBefore(x,new VarInsnNode(ALOAD,1));
     m.instructions.set(x,new MethodInsnNode(INVOKESTATIC,OWNER,"queue","(Lvn/isekai/Squad;Ljava/util/UUID;J"+P+")Z",false));queue++;
    }
   }
  }
  if(act!=1||join!=1||depart!=1||queue!=1)throw new IllegalStateException("party guard sites "+act+"/"+join+"/"+depart+"/"+queue);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(path,out.toByteArray());
  System.out.println("PARTY CAREER ROUTES PATCH PASS");
 }
}

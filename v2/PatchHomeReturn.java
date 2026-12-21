import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Split return departures from the stricter legacy placement check; do not rewrite landing or save logic. */
public final class PatchHomeReturn implements Opcodes {
 static final String PLAYER="Lnet/minecraft/server/level/ServerPlayer;";
 static AbstractInsnNode previousCode(AbstractInsnNode insn){
  do{insn=insn.getPrevious();}while(insn!=null&&insn.getOpcode()<0);
  return insn;
 }
 static AbstractInsnNode nextCode(AbstractInsnNode insn){
  do{insn=insn.getNext();}while(insn!=null&&insn.getOpcode()<0);
  return insn;
 }
 static void require(boolean condition,String label){if(!condition)throw new IllegalStateException("Unexpected Retreat.house: "+label);}
 public static void main(String[] args)throws Exception{
  Path source=Path.of(args[0]);
  var node=new ClassNode();
  new ClassReader(Files.readAllBytes(source)).accept(node,0);
  require(node.name.equals("vn/isekai/Retreat"),"class");
  var method=node.methods.stream().filter(m->m.name.equals("house")&&m.desc.equals("("+PLAYER+"Ljava/lang/String;)V")).findFirst().orElseThrow();
  var code=Arrays.asList(method.instructions.toArray());
  var realm=code.stream().filter(i->i instanceof MethodInsnNode m&&m.owner.equals(node.name)&&m.name.equals("here")&&m.desc.equals("("+PLAYER+")Z")).toList();
  require(realm.size()==3,"realm guards");
  var a=previousCode(realm.get(0));
  require(a instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==0,"guard entry");
  var split=code.stream().filter(i->i instanceof LdcInsnNode l&&"nha".equals(l.cst)&&nextCode(i) instanceof MethodInsnNode m&&m.owner.equals("java/lang/String")&&m.name.equals("equals")).toList();
  require(split.size()==1,"return command selector");
  var selector=previousCode(split.get(0));
  require(selector instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==1,"return selector operand");
  require(selector.getPrevious() instanceof FrameNode&&selector.getPrevious().getPrevious() instanceof LineNumberNode,"guard success frame");
  var passed=((LineNumberNode)selector.getPrevious().getPrevious()).start;
  var other=new LabelNode();
  var insns=new InsnList();
  insns.add(new LdcInsnNode("nha"));
  insns.add(new VarInsnNode(ALOAD,1));
  insns.add(new MethodInsnNode(INVOKEVIRTUAL,"java/lang/String","equals","(Ljava/lang/Object;)Z",false));
  insns.add(new JumpInsnNode(IFEQ,other));
  insns.add(new VarInsnNode(ALOAD,0));
  insns.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactHomeReturn","canLeave","("+PLAYER+")Z",false));
  insns.add(new JumpInsnNode(IFNE,passed));
  insns.add(new InsnNode(RETURN));
  insns.add(other);
  insns.add(new FrameNode(F_SAME,0,null,0,null));
  method.instructions.insertBefore(a,insns);
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  node.accept(writer);
  Files.write(source,writer.toByteArray());
  System.out.println("HOME RETURN PATCH PASS");
 }
}

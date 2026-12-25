import java.nio.file.*;
import org.objectweb.asm.*;
/** One checked hook in exact Isekai.eligible, leaving all route/room logic intact. */
public final class PatchTowerAdmission implements Opcodes {
 public static void main(String[] args)throws Exception{
  if(args.length!=1)throw new IllegalArgumentException("usage: PatchTowerAdmission <Isekai.class>");
  Path p=Path.of(args[0]);byte[] original=Files.readAllBytes(p);ClassReader r=new ClassReader(original);
  if(!r.getClassName().equals("vn/isekai/Isekai"))throw new IllegalArgumentException("wrong class");
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] hooks={0};
  r.accept(new ClassVisitor(ASM9,w){
   @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] ex){
    var mv=super.visitMethod(access,name,desc,sig,ex);
    if(!name.equals("eligible")||!desc.equals("(Lnet/minecraft/server/level/ServerPlayer;)Z"))return mv;
    hooks[0]++;
    return new MethodVisitor(ASM9,mv){
     @Override public void visitCode(){
      super.visitCode();super.visitVarInsn(ALOAD,1);
      super.visitMethodInsn(INVOKESTATIC,"vn/isekai/PactCheckpoint","admit","(Lnet/minecraft/server/level/ServerPlayer;)Z",false);
      Label allow=new Label();super.visitJumpInsn(IFNE,allow);super.visitInsn(ICONST_0);super.visitInsn(IRETURN);
      super.visitLabel(allow);super.visitFrame(F_SAME,0,null,0,null);
     }
     @Override public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
      if(owner.equals("vn/isekai/PactCheckpoint")&&name.equals("admit"))throw new IllegalStateException("admission already patched");
      super.visitMethodInsn(op,owner,name,desc,itf);
     }
    };
   }
  },0);
  if(hooks[0]!=1)throw new IllegalStateException("expected exactly one eligibility method, found "+hooks[0]);
  Files.write(p,w.toByteArray());System.out.println("TOWER ADMISSION HOOK PASS exactly one Isekai.eligible entry");
 }
}

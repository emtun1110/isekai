import java.nio.file.*;
import org.objectweb.asm.*;
import static org.objectweb.asm.Opcodes.*;
public class PatchSignature {
 public static void main(String[] a)throws Exception{
  ClassReader cr=new ClassReader(Files.readAllBytes(Path.of(a[0])));ClassWriter cw=new ClassWriter(cr,0);
  cr.accept(new ClassVisitor(ASM9,cw){int count=0,access;String sig;String[] exceptions;
    final String desc="(Lvn/isekai/PactCareerMeshPlan$V;DIIILjava/lang/String;Z)V";
    @Override public MethodVisitor visitMethod(int acc,String name,String descriptor,String signature,String[] ex){
      if(name.equals("signature")&&descriptor.equals(desc)){count++;access=acc;sig=signature;exceptions=ex;return super.visitMethod(acc,"signatureOriginal",descriptor,signature,ex);}
      return super.visitMethod(acc,name,descriptor,signature,ex);
    }
    void load(MethodVisitor mv){mv.visitVarInsn(ALOAD,0);mv.visitVarInsn(ALOAD,1);mv.visitVarInsn(DLOAD,2);for(int i=4;i<=6;i++)mv.visitVarInsn(ILOAD,i);mv.visitVarInsn(ALOAD,7);mv.visitVarInsn(ILOAD,8);}
    @Override public void visitEnd(){if(count!=1)throw new IllegalStateException("signature count "+count);
      MethodVisitor mv=super.visitMethod(access,"signature",desc,sig,exceptions);mv.visitCode();load(mv);mv.visitMethodInsn(INVOKESTATIC,"vn/isekai/SignaturePolish","render","(Lvn/isekai/SigilFx;"+desc.substring(1,desc.length()-1)+"Z",false);
      Label original=new Label();mv.visitJumpInsn(IFEQ,original);mv.visitInsn(RETURN);mv.visitLabel(original);mv.visitFrame(F_SAME,0,null,0,null);load(mv);mv.visitMethodInsn(INVOKEVIRTUAL,"vn/isekai/SigilFx","signatureOriginal",desc,false);mv.visitInsn(RETURN);mv.visitMaxs(9,9);mv.visitEnd();super.visitEnd();}
   },0);Files.write(Path.of(a[1]),cw.toByteArray());
 }
}

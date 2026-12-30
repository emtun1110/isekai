import java.nio.file.*;
import org.objectweb.asm.*;
import static org.objectweb.asm.Opcodes.*;
public class PatchRibbon {
 public static void main(String[] a)throws Exception{
  ClassReader cr=new ClassReader(Files.readAllBytes(Path.of(a[0])));ClassWriter cw=new ClassWriter(cr,0);
  cr.accept(new ClassVisitor(ASM9,cw){int count=0,access;String sig;String[] exceptions;
    final String desc="(Lvn/isekai/PactCareerMeshPlan$V;DIIIZ)V";
    @Override public MethodVisitor visitMethod(int acc,String name,String descriptor,String signature,String[] ex){
      if(name.equals("silk")&&descriptor.equals(desc)){count++;access=acc;sig=signature;exceptions=ex;return null;}
      return super.visitMethod(acc,name,descriptor,signature,ex);
    }
    @Override public void visitEnd(){if(count!=1)throw new IllegalStateException("silk method count "+count);
      MethodVisitor mv=super.visitMethod(access,"silk",desc,sig,exceptions);mv.visitCode();mv.visitVarInsn(ALOAD,0);mv.visitVarInsn(ALOAD,1);mv.visitVarInsn(DLOAD,2);for(int i=4;i<=7;i++)mv.visitVarInsn(ILOAD,i);mv.visitMethodInsn(INVOKESTATIC,"vn/isekai/RibbonPolish","silk","(Lvn/isekai/SigilFx;"+desc.substring(1),false);mv.visitInsn(RETURN);mv.visitMaxs(8,8);mv.visitEnd();super.visitEnd();}
   },0);Files.write(Path.of(a[1]),cw.toByteArray());
 }
}

import org.objectweb.asm.*;

/** Reuse the established visit/quest handlers but replace the old proximity pulse. */
public final class PatchNpcRoutine implements Opcodes {
 public static byte[] patch(byte[] source) {
  int[] changed={0};
  var writer=new ClassWriter(0);
  var prefix="(Lnet/minecraft/server/level/ServerPlayer;J)V";
  new ClassReader(source).accept(new ClassVisitor(ASM9,writer) {
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] exceptions) {
    var m=super.visitMethod(a,n,d,s,exceptions);
    if(!n.equals("pulse")||!d.equals(prefix))return m;
    changed[0]++;
    m.visitCode();m.visitVarInsn(ALOAD,0);m.visitVarInsn(LLOAD,1);
    m.visitMethodInsn(INVOKESTATIC,"vn/isekai/PactNpcActors","legacyPulse",d,false);
    m.visitInsn(RETURN);m.visitMaxs(3,3);m.visitEnd();
    return null;
   }
  },0);
  if(changed[0]!=1)throw new IllegalStateException("Expected exactly one Neighbors.pulse entry");
  return writer.toByteArray();
 }
 public static void main(String[] args)throws Exception{
  var source=java.nio.file.Path.of(args[0]);
  java.nio.file.Files.write(source,patch(java.nio.file.Files.readAllBytes(source)));
 }
}

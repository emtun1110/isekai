import org.objectweb.asm.*;
import java.nio.file.*;

public class Patch {
    public static void main(String[] args) throws Exception {
        ClassReader reader = new ClassReader(Files.readAllBytes(Path.of(args[0])));
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        int[] calls = {0};
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            public MethodVisitor visitMethod(int flags, String name, String desc, String sig, String[] exceptions) {
                var method = super.visitMethod(flags,name,desc,sig,exceptions);
                if (!name.equals("detail") || !desc.equals("(Lnet/minecraft/server/level/ServerPlayer;Lvn/isekai/Catalog$Goods;)V")) return method;
                return new MethodVisitor(Opcodes.ASM9, method) {
                    public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf) {
                        if (op == Opcodes.INVOKESTATIC && owner.equals("vn/isekai/Isekai") && name.equals("btn")
                            && desc.equals("(Lnet/minecraft/server/level/ServerPlayer;[Ljava/lang/String;)V") && calls[0]++ == 0) {
                            super.visitVarInsn(Opcodes.ALOAD,1);
                            super.visitMethodInsn(op,"vn/isekai/Capacity","buttons",
                                "(Lnet/minecraft/server/level/ServerPlayer;[Ljava/lang/String;Lvn/isekai/Catalog$Goods;)V",false);
                        } else super.visitMethodInsn(op,owner,name,desc,itf);
                    }
                };
            }
        },0);
        if (calls[0] != 3) throw new IllegalStateException("Unexpected detail layout");
        Files.write(Path.of(args[1]), writer.toByteArray());
    }
}

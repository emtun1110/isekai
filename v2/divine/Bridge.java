import java.nio.file.*;
import org.objectweb.asm.*;
/** Add only the new entry point. Existing patched Astral client methods stay intact. */
class Bridge {
    public static void main(String[] args)throws Exception{
        var target=Path.of(args[0]);
        var donor=new ClassReader(Files.readAllBytes(Path.of(args[1])));
        var old=new ClassReader(Files.readAllBytes(target));
        if(!old.getClassName().equals(donor.getClassName()))throw new IllegalArgumentException();
        var writer=new ClassWriter(old,0);
        int[] added={0};
        old.accept(new ClassVisitor(Opcodes.ASM9,writer){
            public MethodVisitor visitMethod(int a,String n,String d,String s,String[] t){
                if(n.equals("divine"))throw new IllegalStateException("already installed");
                return super.visitMethod(a,n,d,s,t);
            }
            public void visitEnd(){
                donor.accept(new ClassVisitor(Opcodes.ASM9){
                    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] t){
                        if(!n.equals("divine"))return null;
                        added[0]++;
                        return writer.visitMethod(a,n,d,s,t);
                    }
                },0);
                super.visitEnd();
            }
        },0);
        if(added[0]!=1)throw new IllegalStateException();
        Files.write(target,writer.toByteArray());
    }
}

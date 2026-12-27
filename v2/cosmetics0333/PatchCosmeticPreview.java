import org.objectweb.asm.*;
import java.nio.file.*;
import java.util.zip.*;
public final class PatchCosmeticPreview {
 public static void main(String[] args)throws Exception{
  try(var z=new ZipFile(args[0])){
   byte[] index=z.getInputStream(z.getEntry("vn/isekai/PactIndex.class")).readAllBytes();
   byte[] atlas=z.getInputStream(z.getEntry("vn/isekai/PactAtlas.class")).readAllBytes();
   var counts=new int[3];
   var iw=new ClassWriter(new ClassReader(index),ClassWriter.COMPUTE_MAXS);
   new ClassReader(index).accept(new ClassVisitor(Opcodes.ASM9,iw){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);if(!n.equals("<clinit>"))return m;
     return new MethodVisitor(Opcodes.ASM9,m){
      boolean pending;
      public void visitLdcInsn(Object v){super.visitLdcInsn(v);pending=v instanceof String st&&st.contains("@appraisal;Thu mua");}
      public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
       super.visitMethodInsn(op,owner,name,desc,itf);
       if(pending&&owner.equals("vn/isekai/PactIndex")&&name.equals("add")&&desc.equals("(ILjava/lang/String;)V")){
        super.visitIntInsn(Opcodes.BIPUSH,30);super.visitLdcInsn("@cosmetics58;Thiên Các Ngoại Trang");super.visitMethodInsn(Opcodes.INVOKESTATIC,owner,name,desc,false);counts[0]++;
       }pending=false;
      }
     };
    }
   },0);
   var aw=new ClassWriter(new ClassReader(atlas),ClassWriter.COMPUTE_MAXS);
   new ClassReader(atlas).accept(new ClassVisitor(Opcodes.ASM9,aw){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);if(!n.equals("pick")||!d.equals("(Lvn/isekai/PactIndex$Entry;)V"))return m;
     counts[1]++;
     return new MethodVisitor(Opcodes.ASM9,m){
      public void visitCode(){
       super.visitCode();var next=new Label();
       super.visitLdcInsn("@cosmetics58");super.visitVarInsn(Opcodes.ALOAD,1);
       super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"vn/isekai/PactIndex$Entry","cmd","()Ljava/lang/String;",false);
       super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"java/lang/String","equals","(Ljava/lang/Object;)Z",false);
       super.visitJumpInsn(Opcodes.IFEQ,next);super.visitVarInsn(Opcodes.ALOAD,0);
       super.visitMethodInsn(Opcodes.INVOKESTATIC,"vn/isekai/PactCosmeticScreen","open","(Lnet/minecraft/client/gui/screens/Screen;)V",false);super.visitInsn(Opcodes.RETURN);
       super.visitLabel(next);super.visitFrame(Opcodes.F_SAME,0,null,0,null);
      }
     };
    }
   },0);
   byte[] guild=z.getInputStream(z.getEntry("vn/isekai/Guild.class")).readAllBytes();
   var gw=new ClassWriter(new ClassReader(guild),ClassWriter.COMPUTE_MAXS);
   new ClassReader(guild).accept(new ClassVisitor(Opcodes.ASM9,gw){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);
     if(!n.equals("mine")||!d.equals("(Lnet/minecraftforge/event/level/BlockEvent$BreakEvent;)V"))return m;
     counts[2]++;
     return new MethodVisitor(Opcodes.ASM9,m){
      public void visitCode(){
       super.visitCode();var next=new Label();
       super.visitVarInsn(Opcodes.ALOAD,1);
       super.visitMethodInsn(Opcodes.INVOKESTATIC,"vn/isekai/PactGuildOreGuard","allow","(Lnet/minecraftforge/event/level/BlockEvent$BreakEvent;)Z",false);
       super.visitJumpInsn(Opcodes.IFNE,next);super.visitInsn(Opcodes.RETURN);
       super.visitLabel(next);super.visitFrame(Opcodes.F_SAME,0,null,0,null);
      }
     };
    }
   },0);
   if(counts[0]!=1||counts[1]!=1||counts[2]!=1)throw new IllegalStateException("patch counts "+java.util.Arrays.toString(counts));
   var out=Path.of(args[1]);Files.createDirectories(out.resolve("vn/isekai"));
   Files.write(out.resolve("vn/isekai/PactIndex.class"),iw.toByteArray());Files.write(out.resolve("vn/isekai/PactAtlas.class"),aw.toByteArray());
   Files.write(out.resolve("vn/isekai/Guild.class"),gw.toByteArray());
   System.out.println("Exact baseline patched 1 index, 1 route, 1 guild ore check");
  }
 }
}

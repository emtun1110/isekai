import org.objectweb.asm.*;
import java.nio.file.*;
import java.util.zip.*;
/** Minimal exact-bytecode overlay, retaining all old menu paths. */
public final class PatchWorldExplore{
 static final String ENTRY="@worldExplore0334";
 public static void main(String[] args)throws Exception{
  try(var z=new ZipFile(args[0])){
   byte[] index=z.getInputStream(z.getEntry("vn/isekai/PactIndex.class")).readAllBytes();
   byte[] atlas=z.getInputStream(z.getEntry("vn/isekai/PactAtlas.class")).readAllBytes();
   int[] count={0,0,0};
   var iw=new ClassWriter(new ClassReader(index),ClassWriter.COMPUTE_MAXS);
   new ClassReader(index).accept(new ClassVisitor(Opcodes.ASM9,iw){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);if(!n.equals("<clinit>"))return m;
     return new MethodVisitor(Opcodes.ASM9,m){
      boolean pending;
      public void visitLdcInsn(Object value){super.visitLdcInsn(value);pending=value instanceof String st&&st.contains("@appraisal;Thu mua");}
      public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
       super.visitMethodInsn(op,owner,name,desc,itf);
       if(pending&&owner.equals("vn/isekai/PactIndex")&&name.equals("add")&&desc.equals("(ILjava/lang/String;)V")){
        for(int tab:new int[]{0,17}){
         super.visitIntInsn(Opcodes.BIPUSH,tab);super.visitLdcInsn(ENTRY+";Khám Phá");super.visitMethodInsn(Opcodes.INVOKESTATIC,owner,name,desc,false);
        }count[0]++;
       }pending=false;
      }
     };
    }
   },0);
   var aw=new ClassWriter(new ClassReader(atlas),ClassWriter.COMPUTE_MAXS);
   new ClassReader(atlas).accept(new ClassVisitor(Opcodes.ASM9,aw){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);
     if(n.equals("pick")&&d.equals("(Lvn/isekai/PactIndex$Entry;)V")){
      count[1]++;
      return new MethodVisitor(Opcodes.ASM9,m){
       public void visitCode(){
        super.visitCode();var next=new Label();
        super.visitLdcInsn(ENTRY);super.visitVarInsn(Opcodes.ALOAD,1);
        super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"vn/isekai/PactIndex$Entry","cmd","()Ljava/lang/String;",false);
        super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"java/lang/String","equals","(Ljava/lang/Object;)Z",false);
        super.visitJumpInsn(Opcodes.IFEQ,next);super.visitVarInsn(Opcodes.ALOAD,0);
        super.visitMethodInsn(Opcodes.INVOKESTATIC,"vn/isekai/PactWorldExploreScreen","open","(Lnet/minecraft/client/gui/screens/Screen;)V",false);super.visitInsn(Opcodes.RETURN);
        super.visitLabel(next);super.visitFrame(Opcodes.F_SAME,0,null,0,null);
       }
      };
     }
     if(!n.equals("filter")||!d.equals("()V"))return m;
     return new MethodVisitor(Opcodes.ASM9,m){
      int pending;
      public void visitLdcInsn(Object v){super.visitLdcInsn(v);if("@giftcode3".equals(v))pending=1;}
      public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
       super.visitMethodInsn(op,owner,name,desc,itf);
       if(pending==1&&name.equals("entry")&&desc.equals("(ILjava/lang/String;Ljava/lang/String;)Lvn/isekai/PactIndex$Entry;"))pending=2;
       else if(pending==2&&name.equals("add")&&desc.equals("(Ljava/lang/Object;)Z"))pending=3;
      }
      public void visitInsn(int op){
       super.visitInsn(op);if(op==Opcodes.POP&&pending==3){
        super.visitVarInsn(Opcodes.ALOAD,0);super.visitFieldInsn(Opcodes.GETFIELD,"vn/isekai/PactAtlas","shownRows","Ljava/util/List;");
        super.visitInsn(Opcodes.ICONST_0);super.visitLdcInsn(ENTRY);super.visitLdcInsn("Khám Phá");
        super.visitMethodInsn(Opcodes.INVOKESTATIC,"vn/isekai/PactIndex","entry","(ILjava/lang/String;Ljava/lang/String;)Lvn/isekai/PactIndex$Entry;",false);
        super.visitMethodInsn(Opcodes.INVOKEINTERFACE,"java/util/List","add","(Ljava/lang/Object;)Z",true);super.visitInsn(Opcodes.POP);
        pending=0;count[2]++;
       }
      }
     };
    }
   },0);
   if(!java.util.Arrays.equals(count,new int[]{1,1,1}))throw new IllegalStateException("patch counts "+java.util.Arrays.toString(count));
   var out=Path.of(args[1]).resolve("vn/isekai");Files.createDirectories(out);
   Files.write(out.resolve("PactIndex.class"),iw.toByteArray());Files.write(out.resolve("PactAtlas.class"),aw.toByteArray());
   System.out.println("WORLD EXPLORE PATCH PASS");
  }
 }
}

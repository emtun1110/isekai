import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import static org.objectweb.asm.Opcodes.*;

/** Apply tightly scoped client hooks to the pinned 048 bytecode, preserving Forge names and stack maps. */
public class RenderPatch {
 static final String P="vn/isekai/", F=P+"Flow49";
 static final Map<String,Integer> expected=Map.of("SigilFx",1,"PactStaffClient",3,"PactCareerVisualClient",3,"ResonanceHud",1);
 public static void main(String[] args)throws Exception{
  try(ZipFile z=new ZipFile(args[0])){
   for(String cls:expected.keySet()){
    String path=P+cls+".class";
    var in=new ClassReader(z.getInputStream(z.getEntry(path)));
    ClassWriter out=new ClassWriter(in,ClassWriter.COMPUTE_MAXS);
    int[] hits={0};
    in.accept(new ClassVisitor(ASM9,out){
     public MethodVisitor visitMethod(int access,String method,String desc,String sig,String[] exceptions){
      if(cls.equals("SigilFx")&&method.equals("frameAtBase")){
       var m=super.visitMethod(access,method,desc,sig,exceptions);
       m.visitCode();int pos=0;
       for(var type:Type.getArgumentTypes(desc)){m.visitVarInsn(type.getOpcode(ILOAD),pos);pos+=type.getSize();}
       m.visitMethodInsn(INVOKESTATIC,F,"base",desc,false);m.visitInsn(ARETURN);m.visitMaxs(0,0);m.visitEnd();
       hits[0]++;return super.visitMethod(access,"oldBase",desc,sig,exceptions);
      }
      return new MethodVisitor(ASM9,super.visitMethod(access,method,desc,sig,exceptions)){
       int polygons,load=-1,nearby=-1;
       public void visitVarInsn(int op,int slot){if(op==ALOAD)load=slot;super.visitVarInsn(op,slot);}
       public void visitIntInsn(int op,int operand){
        if(cls.equals("PactStaffClient")&&method.equals("pose")&&op==BIPUSH&&operand==60){
         super.visitVarInsn(ILOAD,3);super.visitMethodInsn(INVOKESTATIC,F,"maxPose","(I)I",false);hits[0]++;return;
        }
        super.visitIntInsn(op,operand);
       }
       public void visitMethodInsn(int op,String owner,String call,String d,boolean itf){
        if(cls.equals("PactStaffClient")&&method.equals("previewCircle")&&call.equals("polygon")&&d.equals("()I")){
         polygons++;
         if(polygons==1||polygons==3){
          super.visitInsn(POP);super.visitInsn(ICONST_0);hits[0]++;return;
         }
        }
        if(cls.equals("ResonanceHud")&&method.equals("accept")&&owner.equals(P+"AstralPose")&&call.equals("dispatch")){
         super.visitInsn(DUP);super.visitMethodInsn(INVOKESTATIC,F,"packet","(Ljava/lang/String;)V",false);hits[0]++;
        }
        if(cls.equals("PactCareerVisualClient")){
         if(method.equals("sync")&&call.equals("clear")){
          super.visitMethodInsn(INVOKESTATIC,F,"reset","()V",false);hits[0]++;
         }
         if(method.equals("accept")&&call.equals("addLast")){
          super.visitInsn(DUP);
          super.visitMethodInsn(INVOKESTATIC,"net/minecraft/client/Minecraft","m_91087_","()Lnet/minecraft/client/Minecraft;",false);
          super.visitFieldInsn(GETFIELD,"net/minecraft/client/Minecraft","f_91074_","Lnet/minecraft/client/player/LocalPlayer;");
          super.visitMethodInsn(INVOKEVIRTUAL,"net/minecraft/world/entity/Entity","m_19879_","()I",false);
          super.visitMethodInsn(INVOKESTATIC,F,"track","(Ljava/lang/Object;I)V",false);hits[0]++;
         }
         if(method.equals("meshFrames")){
          if(call.equals("size"))nearby=load;
          if(call.equals("floorMod")&&d.equals("(II)I")&&nearby>=0){
           super.visitVarInsn(ALOAD,nearby);
           super.visitMethodInsn(INVOKESTATIC,F,"order","(IILjava/util/ArrayList;)I",false);hits[0]++;return;
          }
         }
        }
        super.visitMethodInsn(op,owner,call,d,itf);
       }
      };
     }
    },0);
    if(hits[0]!=expected.get(cls))throw new AssertionError(cls+" "+hits[0]);
    var file=Path.of(args[1],path);Files.createDirectories(file.getParent());Files.write(file,out.toByteArray());
   }
  }
 }
}

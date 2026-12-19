import java.nio.file.*;
import java.util.zip.*;
import org.objectweb.asm.*;

// Extend the pinned legacy classes at their return points. Keep their original logic.
public class Patch300 implements Opcodes {
 static final String NS="vn/isekai/", ST="Lvn/isekai/Stage;", ROOM="Lnet/minecraft/server/level/ServerLevel;Lvn/isekai/Isekai$Room;", DESK="Lvn/isekai/SmartDesk;", STR="Ljava/lang/String;";
 static void patch(Path root,String cls,String method,String desc,int opcode,String target,String hook,String signature,int... loads)throws Exception{
  Path p=root.resolve(NS+cls+".class");
  ClassReader r=new ClassReader(Files.readAllBytes(p));
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] count={0};
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    MethodVisitor m=super.visitMethod(a,n,d,s,e);
    if(!method.equals(n)||!desc.equals(d))return m;
    return new MethodVisitor(ASM9,m){
     public void visitInsn(int op){
      if(op==opcode){
       for(int i:loads)super.visitVarInsn(i<0?ILOAD:ALOAD,Math.abs(i));
       super.visitMethodInsn(INVOKESTATIC,NS+target,hook,signature,false);
       count[0]++;
      }
      super.visitInsn(op);
     }
    };
   }
  },0);
  if(count[0]==0)throw new IllegalStateException(cls+"."+method);
  Files.write(p,w.toByteArray());
 }
 static void adapt(Path root,String cls,String method)throws Exception{
  Path p=root.resolve(NS+cls+".class");
  ClassReader r=new ClassReader(Files.readAllBytes(p));
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] count={0};
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    MethodVisitor m=super.visitMethod(a,n,d,s,e);
    if(!n.equals(method))return m;
    return new MethodVisitor(ASM9,m){
     public void visitCode(){
      super.visitCode();
      if(cls.equals("Expedition")&&d.equals("("+ROOM+STR+"ZI)I")){
       super.visitVarInsn(ALOAD,2);super.visitVarInsn(ALOAD,1);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactSummit","elite","("+STR+"Lvn/isekai/Isekai$Room;)"+STR,false);
       super.visitVarInsn(ASTORE,2);count[0]++;
      }
     }
     public void visitLdcInsn(Object val){
      if(cls.equals("Aurora")&&"minecraft:food_level".equals(val)){val="isekai:unused_food";count[0]++;}
      super.visitLdcInsn(val);
     }
    };
   }
  },0);
  if(count[0]!=1)throw new IllegalStateException(cls+" hook "+count[0]);
  Files.write(p,w.toByteArray());
 }
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);
  String summit="PactSummit";
  adapt(root,"Aurora","overlay");
  adapt(root,"Expedition","summon");
  patch(root,"Titan","total","("+ST+"I)I",IRETURN,summit,"scale","(I"+ST+")I",0);
  patch(root,"Rift","buildRoom","("+ROOM+")V",RETURN,summit,"expand","("+ROOM+")V",0,1);
  patch(root,"Rift","title","("+ST+")"+STR,ARETURN,summit,"title","("+STR+ST+")"+STR,0);
  patch(root,"Zones","mob","("+ST+"ZII)"+STR,ARETURN,summit,"kind","("+STR+ST+"ZII)"+STR,0,-1,-2,-3);
  patch(root,"Zones","pulse","("+ROOM+"Ljava/util/List;)V",RETURN,summit,"pulse","("+ROOM+"Ljava/util/List;)V",0,1,2);
  patch(root,"Boutique","wheel","("+DESK+")Z",IRETURN,"PactWheel","decorate","(Z"+DESK+")Z",0);
  String log="(Lnet/minecraft/server/level/ServerPlayer;"+STR+"Z)V";
  patch(root,"Luck","log",log,RETURN,"PactWire","prize",log,0,1,-2);
  patch(root,"SmartDesk","m_88315_","(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",RETURN,"PactWheel","banner","("+DESK+")V",0);
 }
}

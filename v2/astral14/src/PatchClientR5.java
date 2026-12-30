import java.nio.file.*;import java.util.*;import java.util.zip.*;import org.objectweb.asm.*;
import static org.objectweb.asm.Opcodes.*;
/** Redirect only known rendering callsites in the four client classes. */
public class PatchClientR5 {
 static final String P="vn/isekai/";
 static final Map<String,Integer> EXPECT=Map.of("PactBossFxClient",2,"PactGearClient",8,"PactShadowFxClient",1,"VfxNova",1);
 public static void main(String[] args)throws Exception{
  Path out=Path.of(args[1]);try(ZipFile zip=new ZipFile(args[0])){
   for(String clazz:EXPECT.keySet()){
    String name=P+clazz;var e=zip.getEntry(name+".class");byte[] source=zip.getInputStream(e).readAllBytes();ClassReader cr=new ClassReader(source);ClassWriter cw=new ClassWriter(cr,ClassWriter.COMPUTE_MAXS);int[] changed={0};
    cr.accept(new ClassVisitor(ASM9,cw){@Override public MethodVisitor visitMethod(int access,String method,String desc,String sig,String[] ex){
      MethodVisitor delegate=super.visitMethod(access,method,desc,sig,ex);return new MethodVisitor(ASM9,delegate){
       @Override public void visitMethodInsn(int op,String owner,String call,String d,boolean itf){String target=null,newCall=call,newDesc=d;
        if(op==INVOKESTATIC&&owner.startsWith(P)){
         if(clazz.equals("PactBossFxClient")){
          if(method.equals("tick")&&owner.equals(P+"PactBossFxPlan")&&call.equals("frame"))target=P+"AstralBossPolish";
          else if(method.equals("emit")&&owner.equals(name)&&call.equals("color")&&d.equals("(IF)Lnet/minecraft/core/particles/DustParticleOptions;")){
            // static emit(Level, long, Scene, Point, boolean, boolean)
            super.visitVarInsn(ALOAD,3);super.visitVarInsn(ILOAD,5);super.visitVarInsn(ILOAD,6);super.visitVarInsn(LLOAD,1);
            target=P+"AstralBossPolish";newCall="warningDust";newDesc="(IFLvn/isekai/PactBossFxPlan$Scene;ZZJ)Lnet/minecraft/core/particles/DustParticleOptions;";
          }
         }else if(clazz.equals("PactGearClient")){
          if(owner.equals(P+"PactCinematicGearFx")&&(call.equals("scene")||call.equals("impact")))target=P+"AstralGearPolish";
          else if(owner.equals(P+"PactGearFxPlan")&&Set.of("frame","hitSparks","flightHead","trail").contains(call))target=P+"AstralGearPolish";
          else if(method.equals("render")&&owner.equals(P+"PactCinematicGearFx")&&call.equals("frame")){target=P+"AstralGearPolish";newCall="meshFrame";}
          else if(owner.equals(P+"PactStaffFx")&&call.equals("scene")){target=P+"AstralGearPolish";newCall="staffScene";}
         }else if(clazz.equals("PactShadowFxClient")&&owner.equals(P+"PactShadowFxPlan")&&call.equals("frame"))target=P+"AstralShadowPolish";
         else if(clazz.equals("VfxNova")&&method.equals("render")&&owner.equals(name)&&call.equals("stamp"))target=P+"AstralNovaPolish";
        }
        if(target!=null){changed[0]++;System.out.println(clazz+"."+method+": "+owner+"."+call+d+" -> "+target+"."+newCall+newDesc);super.visitMethodInsn(op,target,newCall,newDesc,false);}
        else super.visitMethodInsn(op,owner,call,d,itf);
       }
      };}
    },0);
    if(changed[0]!=EXPECT.get(clazz))throw new IllegalStateException(clazz+" expected "+EXPECT.get(clazz)+" got "+changed[0]);Path file=out.resolve(name+".class");Files.createDirectories(file.getParent());Files.write(file,cw.toByteArray());
   }
  }
 }
}

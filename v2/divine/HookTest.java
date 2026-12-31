package vn.isekai;

import org.objectweb.asm.*;
import java.util.zip.ZipFile;

/** Match the complete redirect descriptor against Forge's actual client instruction. */
public class HookTest {
    static final String root="net/minecraft/client/";
    static final String owner=root+"model/EntityModel";
    static int matches,handlers,dispatch,fallback;
    static String expected;
    static void inspect(String path,String cls,boolean forge)throws Exception{
        try(var zip=new ZipFile(path)){
            new ClassReader(zip.getInputStream(zip.getEntry(cls+".class"))).accept(new ClassVisitor(Opcodes.ASM9){
                public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] ex){
                    if(!name.equals(forge?"m_7392_":"isekai$body"))return null;
                    if(!forge){assert desc.equals(expected);handlers++;}
                    return new MethodVisitor(Opcodes.ASM9){
                        public void visitMethodInsn(int op,String target,String method,String args,boolean itf){
                            if(target.equals(owner)&&method.equals("m_7695_")){
                                if(forge){
                                    matches++;
                                    expected="(L"+owner+";"+args.substring(1,args.indexOf(')'))+desc.substring(1);
                                }else fallback++;
                            }
                            if(target.equals("vn/isekai/DivineBoss")&&method.equals("draw"))dispatch++;
                        }
                    };
                }
            },0);
        }
    }
    public static void main(String[] a)throws Exception{
        inspect(a[0],root+"renderer/entity/LivingEntityRenderer",true);
        inspect(a[1],"vn/isekai/mixin/PactBossPoseMixin",false);
        assert matches==1&&handlers==1&&dispatch==1&&fallback==1;
        System.out.println("PASS Forge redirect signature and original draw fallback");
    }
}

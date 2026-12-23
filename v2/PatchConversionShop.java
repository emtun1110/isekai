import java.nio.file.*;
import org.objectweb.asm.*;

/** Redirect all legacy Catalog buyback display, quote and revalidation calls.
 * Purchase prices and daily rotation remain unmodified. */
final class PatchConversionShop implements Opcodes {
 static byte[] patch(byte[] original){
  var writer=new ClassWriter(0);
  int[] count={0};
  new ClassReader(original).accept(new ClassVisitor(ASM9,writer){
   @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] ex){
    var mv=super.visitMethod(access,name,desc,sig,ex);
    return new MethodVisitor(ASM9,mv){
     @Override public void visitMethodInsn(int op,String owner,String method,String d,boolean itf){
      if(op==INVOKEVIRTUAL&&owner.equals("vn/isekai/Catalog$Goods")&&method.equals("sell")&&d.equals("()I")){
       count[0]++;
       super.visitMethodInsn(INVOKESTATIC,"vn/isekai/PactConversionCap","catalogSell","(Lvn/isekai/Catalog$Goods;)I",false);
      }else super.visitMethodInsn(op,owner,method,d,itf);
     }
    };
   }
  },0);
  if(count[0]!=6)throw new IllegalStateException("Unexpected legacy buyback call count "+count[0]);
  return writer.toByteArray();
 }
 public static void main(String[] args)throws Exception{
  if(args.length!=1)throw new IllegalArgumentException("Shop14.class required");
  var path=Path.of(args[0]);Files.write(path,patch(Files.readAllBytes(path)));
  System.out.println("CONVERSION LEGACY SHOP PATCH PASS (6 call sites)");
 }
}

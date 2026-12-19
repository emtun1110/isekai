import java.nio.file.*;
import org.objectweb.asm.*;

final class PatchDailyShop implements Opcodes {
    static final String N="vn/isekai/";
    static final String P="Lnet/minecraft/server/level/ServerPlayer;";
    static final String G="L"+N+"Catalog$Goods;";
    static final String ROUTE="("+P+"Ljava/lang/String;)";
    static final String PRICE="("+P+G+")I";
    static final String TRADE="("+P+G+"IZI)V";
    static byte[] patch(byte[] bytes){
        var writer=new ClassWriter(0);
        int[] replaced={0,0};
        new ClassReader(bytes).accept(new ClassVisitor(ASM9,writer){
            @Override public MethodVisitor visitMethod(int a,String name,String desc,String signature,String[] ex){
                var m=super.visitMethod(a,name,desc,signature,ex);
                boolean route=name.equals("route") && desc.equals(ROUTE+"Z");
                boolean trade=name.equals("trade") && desc.equals(TRADE);
                if(!route&&!trade)return m;
                return new MethodVisitor(ASM9,m){
                    @Override public void visitMethodInsn(int opcode,String owner,String meth,String d,boolean itf){
                        if(opcode==INVOKESTATIC && route && owner.equals(N+"Luck") && meth.equals("menu") && d.equals(ROUTE+"V")){
                            replaced[0]++;
                            super.visitMethodInsn(opcode,N+"PactDailyShop",meth,d,false);return;
                        }
                        if(opcode==INVOKESTATIC && trade && owner.equals(N+"Shop14") && meth.equals("price") && d.equals(PRICE)){
                            replaced[1]++;
                            super.visitMethodInsn(opcode,N+"PactDailyShop","tradePrice",d,false);return;
                        }
                        super.visitMethodInsn(opcode,owner,meth,d,itf);
                    }
                };
            }
        },0);
        if(replaced[0]!=1||replaced[1]!=1)throw new IllegalStateException("Unexpected Shop14 hook count "+java.util.Arrays.toString(replaced));
        return writer.toByteArray();
    }
    static void applyToBuild(Path root)throws Exception{
        var path=root.resolve(N+"Shop14.class");
        Files.write(path,patch(Files.readAllBytes(path)));
    }
}

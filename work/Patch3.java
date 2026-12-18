import java.util.*;
import java.nio.file.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public class Patch3 implements Opcodes {
 static final String P="vn/isekai/",F=P+"Fast",NBT="net/minecraft/nbt/CompoundTag";
 static void require(boolean ok){if(!ok)throw new IllegalStateException();}
 static MethodInsnNode call(String n,String d){return new MethodInsnNode(INVOKESTATIC,F,n,d,false);}
 static InsnList metric(int i,String op){
    var a=new InsnList();a.add(new IntInsnNode(BIPUSH,i));a.add(call(op,"(I)V"));return a;
 }
 static void measure(MethodNode m,int i){
    var a=m.instructions;
    for(var p:a.toArray()) if(p.getOpcode()>=IRETURN&&p.getOpcode()<=RETURN)a.insertBefore(p,metric(i,"end"));
    a.insert(metric(i,"begin"));
 }
 static void budget(MethodNode m,int old,int i){
    int hits=0;
    for(var p:m.instructions.toArray()) if(p instanceof IntInsnNode v&&v.getOpcode()==SIPUSH&&v.operand==old){
        v.operand=i;m.instructions.insert(p,call("budget","(I)I"));hits++;
    }
    require(hits==1);
 }
 static void hud(MethodNode m){
    var a=m.instructions;
    int idx=m.maxLocals++,hits=0;
    for(var p:a.toArray()){
        if(p instanceof FrameNode f){
            int k=0;
            for(Object x:f.local)k+=LONG.equals(x)||DOUBLE.equals(x)?2:1;
            require(k<=idx);
            while(k++<idx)f.local.add(TOP);
            f.local.add(NBT);
        }
        if(p instanceof MethodInsnNode c&&c.owner.equals(P+"Isekai")&&c.name.equals("val")){
            var v=p.getPrevious().getPrevious();
            require(p.getPrevious() instanceof LdcInsnNode && v instanceof VarInsnNode w&&w.var==0&&w.getOpcode()==ALOAD);
            a.set(v,new VarInsnNode(ALOAD,idx));
            a.set(c,new MethodInsnNode(INVOKEVIRTUAL,NBT,"m_128451_","(Ljava/lang/String;)I",false));
            hits++;
        }
    }
    System.out.println("HUD cached tag lookups: "+hits); require(hits>=5);
    var init=new InsnList();init.add(new VarInsnNode(ALOAD,0));
    init.add(new MethodInsnNode(INVOKESTATIC,P+"Isekai","data","(Lnet/minecraft/world/entity/player/Player;)L"+NBT+";",false));
    init.add(new VarInsnNode(ASTORE,idx));a.insert(init);
 }
 static byte[] patch(String name,byte[] b)throws Exception{
    var cn=new ClassNode();new ClassReader(b).accept(cn,ClassReader.EXPAND_FRAMES);
    int changes=0;
    for(var m:cn.methods){
        var a=m.instructions;
        switch(name+"."+m.name){
        case "ArenaCache.prepare":
            for(var p:a.toArray())if(p instanceof MethodInsnNode c&&c.name.equals("scan")&&c.owner.equals(P+"ArenaCache")){c.owner=F;changes++;}
            measure(m,0);changes++;break;
        case "Isekai.build":
            // prepare already obtained the exact same four chunks in this call.
            for(var p:a.toArray())if(p instanceof MethodInsnNode c&&c.name.equals("m_6325_")){
                require(c.desc.startsWith("(II)L")&&p.getNext().getOpcode()==POP);
                a.insertBefore(p,new InsnNode(POP2));a.remove(p);changes++;
            }break;
        case "Isekai.status": if(Type.getArgumentTypes(m.desc).length==4){hud(m);changes++;}break;
        case "Isekai.sync":measure(m,1);changes++;break;
        case "Isekai.report":
            var list=new InsnList();list.add(new VarInsnNode(ALOAD,1));list.add(call("report","()Ljava/lang/String;"));
            list.add(new MethodInsnNode(INVOKESTATIC,P+"Isekai","say","(Lnet/minecraft/server/level/ServerPlayer;Ljava/lang/String;)V",false));
            a.insert(list);changes++;break;
        case "Isekai.stop":a.insert(call("reset","()V"));changes++;break;
        case "MoonBuild.build":budget(m,560,2);measure(m,2);changes++;break;
        case "Sanctum.refresh":budget(m,400,3);measure(m,3);changes++;break;
        case "Retreat.buildOnce":measure(m,6);changes++;break;
        case "Keeper.check":
            for(var p:a.toArray())if(p instanceof IntInsnNode v&&v.operand==1800){
                a.insertBefore(p,new VarInsnNode(ALOAD,0));
                a.insertBefore(p,new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/server/MinecraftServer","m_129903_","()F",false));
                a.set(p,call("due","(F)I"));changes++;
            }break;
        case "Keeper.start":
            for(var p:a.toArray())if(p instanceof MethodInsnNode c){
                if(c.name.equals("m_195514_")){
                    a.insertBefore(p,metric(4,"begin"));a.insert(p,metric(4,"end"));changes++;
                }
                if(c.name.equals("supplyAsync")){
                    require(Type.getArgumentTypes(c.desc).length==1);
                    c.owner=F;c.name="background";changes++;
                }
            }break;
        case "Keeper.save":
            for(var p:a.toArray())if(p instanceof MethodInsnNode c&&c.name.equals("<init>")&&c.owner.matches("java/io/Buffered(Input|Output)Stream")){
                require(c.desc.endsWith(";)V"));c.desc=c.desc.replace(";)V",";I)V");a.insertBefore(p,new LdcInsnNode(131072));changes++;
            }break;
        }
    }
    System.out.println(name+" "+changes);
    require(changes==switch(name){case "Isekai"->5;case "ArenaCache"->3;case "Keeper"->5;default->1;});
    var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(out);
    return out.toByteArray();
 }
 static void verify(byte[] b)throws Exception{
    var c=new ClassNode();new ClassReader(b).accept(c,ClassReader.EXPAND_FRAMES);
    for(var m:c.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(c.name,m);
 }
 public static void main(String[] args)throws Exception{
    try(var z=new ZipFile(args[0])){
        for(String n:List.of("Isekai","ArenaCache","MoonBuild","Sanctum","Keeper","Retreat")){
            String key=P+n+".class";var b=patch(n,z.getInputStream(z.getEntry(key)).readAllBytes());
            verify(b);Files.write(Path.of("classes",key),b);
        }
    }
    verify(Files.readAllBytes(Path.of("classes",F+".class")));
 }
}

import java.util.zip.*;
import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
public class Patch4 implements Opcodes {
 static String p="vn/isekai/";
 public static void main(String[]args)throws Exception{
 try(var z=new ZipFile("../run/b3.jar")){
 for(String n:new String[]{"ArenaCache","Keeper"}){
  String k=p+n+".class";var c=new ClassNode();
  new ClassReader(z.getInputStream(z.getEntry(k))).accept(c,0);
  int count=0;
  for(var m:c.methods){
   var a=new InsnList();
   if(n.equals("ArenaCache")&&m.name.equals("prepare")){
     a.add(new VarInsnNode(ALOAD,0));
     a.add(new FieldInsnNode(GETFIELD,c.name,"saved","[Lvn/isekai/ArenaCache$Entry;"));
     a.add(new VarInsnNode(ALOAD,2));
     a.add(new FieldInsnNode(GETFIELD,p+"Isekai$Room","id","I"));
     a.add(new MethodInsnNode(INVOKESTATIC,p+"Warm","seed","([Ljava/lang/Object;I)V",false));
   }else if(n.equals("Keeper")&&m.name.equals("check")){
     a.add(new VarInsnNode(ALOAD,0));
     a.add(new MethodInsnNode(INVOKESTATIC,p+"Warm","drain",m.desc,false));
   }else continue;
   m.instructions.insert(a);count++;
  }
  if(count!=1)throw new IllegalStateException();
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);
  var d=new ClassNode();new ClassReader(w.toByteArray()).accept(d,0);
  for(var m:d.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(d.name,m);
  Files.write(Path.of("classes",k),w.toByteArray());
 }
 }}
}

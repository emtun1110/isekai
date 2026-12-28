import org.objectweb.asm.*;import java.nio.file.*;import java.util.zip.*;
class Patch implements Opcodes{
public static void main(String[]args)throws Exception{
var z=new ZipFile(args[0]);String f="vn/isekai/ClientHud.class";var r=new ClassReader(z.getInputStream(z.getEntry(f)));var w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
r.accept(new ClassVisitor(ASM9,w){
public MethodVisitor visitMethod(int a,String n,String d,String s,String[]e){
var m=super.visitMethod(a,n,d,s,e);if(!n.equals("render"))return m;
return new MethodVisitor(ASM9,m){public void visitCode(){super.visitCode();Label b=new Label();visitVarInsn(ALOAD,0);visitMethodInsn(INVOKESTATIC,"vn/isekai/Royal","draw",d.replace(")V",")Z"),false);visitJumpInsn(IFEQ,b);visitInsn(RETURN);visitLabel(b);visitFrame(F_SAME,0,null,0,null);}};}
},0);Files.write(Path.of(args[1]+"/"+f),w.toByteArray());
String path="vn/isekai/PactStatus.class";var sr=new ClassReader(z.getInputStream(z.getEntry(path)));var sw=new ClassWriter(sr,ClassWriter.COMPUTE_MAXS);
sr.accept(new ClassVisitor(ASM9,sw){
public MethodVisitor visitMethod(int a,String n,String d,String s,String[]e){
var m=super.visitMethod(a,n,d,s,e);if(!n.equals("summary"))return m;
return new MethodVisitor(ASM9,m){public void visitInsn(int op){if(op==ARETURN){visitVarInsn(ALOAD,0);visitMethodInsn(INVOKESTATIC,"vn/isekai/ExtraReadout32","append","(Ljava/lang/String;Lnet/minecraft/server/level/ServerPlayer;)Ljava/lang/String;",false);}super.visitInsn(op);}};}
},0);Files.write(Path.of(args[1]+"/"+path),sw.toByteArray());
String surf="vn/isekai/ClientHud$Surface.class";var tr=new ClassReader(z.getInputStream(z.getEntry(surf)));var tw=new ClassWriter(tr,ClassWriter.COMPUTE_MAXS);
tr.accept(new ClassVisitor(ASM9,tw){
public MethodVisitor visitMethod(int a,String n,String d,String s,String[]e){
var m=super.visitMethod(a,n,d,s,e);if(!n.equals("box")&&!n.equals("label"))return m;
return new MethodVisitor(ASM9,m){public void visitCode(){super.visitCode();
for(int i=5;i<=(n.equals("box")?6:5);i++){
visitVarInsn(ILOAD,i);visitMethodInsn(INVOKESTATIC,"vn/isekai/Trim33","vintage","(I)I",false);visitVarInsn(ISTORE,i);}
}};}
},0);Files.write(Path.of(args[1]+"/"+surf),tw.toByteArray());
for(String cl:new String[]{"PactKeys$Listen","PactWire"}){
 String file="vn/isekai/"+cl+".class";var rr=new ClassReader(z.getInputStream(z.getEntry(file)));var ww=new ClassWriter(rr,ClassWriter.COMPUTE_MAXS);
 rr.accept(new ClassVisitor(ASM9,ww){
 public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
 return new MethodVisitor(ASM9,super.visitMethod(a,n,d,s,e)){
 public void visitInsn(int op){
 if(n.equals("setup")&&op==RETURN)visitMethodInsn(INVOKESTATIC,"vn/isekai/Signal40","register","()V",false);
 super.visitInsn(op);}
 public void visitMethodInsn(int op,String owner,String name,String desc,boolean it){
 if(owner.equals("vn/isekai/PactPingTarget")&&name.equals("pick")||owner.equals("vn/isekai/PactPing$Mark")&&name.equals("decode")){super.visitMethodInsn(INVOKESTATIC,"vn/isekai/Smart42",name,desc,false);return;}
 if(n.equals("mapPing")&&owner.equals("vn/isekai/PactPing$Mark")&&name.equals("encode")){super.visitMethodInsn(INVOKESTATIC,"vn/isekai/Smart42",name,"(Lvn/isekai/PactPing$Mark;)Ljava/lang/String;",false);return;}
 if(cl.startsWith("PactKeys")&&name.equals("requestMapPing")){super.visitMethodInsn(INVOKESTATIC,"vn/isekai/Wheel40","press","()V",false);return;}
 super.visitMethodInsn(op,owner,name,desc,it);
 if(n.equals("mapPing")&&name.equals("getName")&&owner.equals("com/mojang/authlib/GameProfile"))super.visitMethodInsn(INVOKESTATIC,"vn/isekai/Signal40","tag","(Ljava/lang/String;)Ljava/lang/String;",false);
 }
 };}},0);
 Files.write(Path.of(args[1]+"/"+file),ww.toByteArray());
}
}}

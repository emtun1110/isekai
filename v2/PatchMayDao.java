import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;

/** Run only on a copy of the approved baseline. No gameplay or input methods are edited. */
public final class PatchMayDao implements Opcodes {
 static final String NS="vn/isekai/", D="L"+NS+"SmartDesk;", S="L"+NS+"Lantern$State;", F="L"+NS+"HudLink$Frame;", T="Ljava/lang/String;";
 record Hook(String file,String method,String desc,String target,int[] ops){}
 static final List<Hook> HOOKS=List.of(
  new Hook("SmartDesk","m_88315_","(Lnet/minecraft/client/gui/GuiGraphics;IIF)V","title",new int[]{ALOAD}),
  new Hook("Style","tile","("+D+S+"I"+T+T+T+"I"+T+")V","tile",new int[]{ALOAD,ALOAD,ILOAD,ALOAD,ALOAD,ALOAD,ILOAD,ALOAD}),
  new Hook("Lantern","status","("+D+T+"I)V","status",new int[]{ALOAD,ALOAD,ILOAD}),
  new Hook("Lantern","home","("+D+F+")V","afterHome",new int[]{ALOAD,ALOAD}),
  new Hook("Cards","row","("+D+T+T+"IIIIIIZ)V","dailyIcon",new int[]{ALOAD,ALOAD,ALOAD,ILOAD,ILOAD,ILOAD,ILOAD,ILOAD,ILOAD,ILOAD})
 );
 static byte[] patch(String owner,byte[] bytes){
  var mine=HOOKS.stream().filter(h->h.file().equals(owner)).toList();
  var found=new HashSet<Hook>();ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  new ClassReader(bytes).accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String desc,String sig,String[] e){
    var m=super.visitMethod(a,n,desc,sig,e);
    var h=mine.stream().filter(i->i.method().equals(n)&&i.desc().equals(desc)).findFirst().orElse(null);
    if(h==null)return m;
    return new MethodVisitor(ASM9,m){
     public void visitInsn(int op){
      if(op==RETURN){
       found.add(h);
       for(int i=0;i<h.ops().length;i++)super.visitVarInsn(h.ops()[i],i);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactMayDao",h.target(),h.target().equals("title")?"("+D+")V":desc,false);
      }
      super.visitInsn(op);
     }
    };
   }
  },0);
  if(found.size()!=mine.size())throw new IllegalArgumentException("Base renderer changed: "+owner+" "+found.size()+"/"+mine.size());
  return w.toByteArray();
 }
 static void applyToBuild(Path root)throws Exception{
  for(String owner:List.of("SmartDesk","Style","Lantern","Cards")){
   Path path=root.resolve(NS+owner+".class");
   Files.write(path,patch(owner,Files.readAllBytes(path)));
  }
 }
 public static void main(String[] a)throws Exception{
  var changed=Set.of(NS+"SmartDesk.class",NS+"Style.class",NS+"Lantern.class",NS+"Cards.class");
  try(var in=new ZipFile(a[0]);var out=new ZipOutputStream(Files.newOutputStream(Path.of(a[1])))){
   var entries=in.entries();
   while(entries.hasMoreElements()){
    var old=entries.nextElement();String name=old.getName();
    byte[] bytes;
    try(var s=in.getInputStream(old)){bytes=s.readAllBytes();}
    if(changed.contains(name))bytes=patch(name.substring(NS.length(),name.length()-6),bytes);
    out.putNextEntry(new ZipEntry(name));out.write(bytes);out.closeEntry();
   }
   out.putNextEntry(new ZipEntry(NS+"PactMayDao.class"));out.write(Files.readAllBytes(Path.of(a[2])));out.closeEntry();
  }
 }
}

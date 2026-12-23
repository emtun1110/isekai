import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;

/** Run only on a copy of the approved baseline. No gameplay or input methods are edited. */
public final class PatchMayDao implements Opcodes {
 static final String NS="vn/isekai/", D="L"+NS+"SmartDesk;", S="L"+NS+"Lantern$State;", F="L"+NS+"HudLink$Frame;", T="Ljava/lang/String;";
 // Replace paint calls in place. Appending paint at RETURN leaves both text
 // batches at the same depth in Minecraft, even behind an opaque rectangle.
 static byte[] patch(String owner,byte[] bytes){
  var found=new HashSet<String>();
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  new ClassReader(bytes).accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String desc,String sig,String[] e){
    var m=super.visitMethod(a,n,desc,sig,e);
    return new MethodVisitor(ASM9,m){
     public void visitMethodInsn(int op,String cls,String fn,String d,boolean itf){
      if(owner.equals("SmartDesk")){
       String hub=null;
       if(n.equals("show")&&cls.equals("net/minecraft/client/Minecraft")&&fn.equals("m_91152_"))hub="show";
       if(n.equals("m_7933_")&&cls.equals(NS+"Finder")&&fn.equals("key"))hub="key";
       if(n.equals("m_6375_")&&cls.equals(NS+"Lantern")&&fn.equals("click"))hub="click";
       if(hub!=null){
        found.add("hub:"+hub);
        super.visitMethodInsn(INVOKESTATIC,NS+"PactMenuHub",hub,op==INVOKESTATIC?d:"(L"+cls+";"+d.substring(1),false);
        return;
       }
      }
      if(owner.equals("Lantern")&&n.equals("home")&&cls.equals(NS+"Lantern")&&fn.equals("chip")){
       found.add("hub:chip");super.visitMethodInsn(INVOKESTATIC,NS+"PactMenuHub","chip",d,false);return;
      }
      if(owner.equals("SmartDesk")&&cls.equals("net/minecraft/client/gui/GuiGraphics")){
       if(n.equals("box")&&fn.equals("m_280509_")&&d.equals("(IIIII)V")){
        found.add("fill");super.visitVarInsn(ALOAD,0);
        super.visitMethodInsn(INVOKESTATIC,NS+"PactMayDao","fill","(Lnet/minecraft/client/gui/GuiGraphics;IIIII"+D+")V",false);
        return;
       }
       if((n.equals("m_88315_")||n.equals("button"))&&fn.equals("m_280024_")&&d.equals("(IIIIII)V")){
        found.add("gradient");super.visitVarInsn(ALOAD,0);
        super.visitMethodInsn(INVOKESTATIC,NS+"PactMayDao","gradient","(Lnet/minecraft/client/gui/GuiGraphics;IIIIII"+D+")V",false);
        return;
       }
      }
      String target=null;
      if(cls.equals(NS+"SmartDesk")&&fn.equals("label")&&d.equals("("+T+"IIII)V")){
       if(owner.equals("SmartDesk")&&n.equals("m_88315_"))target="header";
       if(owner.equals("Lantern")&&n.equals("home"))target="homeLabel";
       if(owner.equals("Boutique")&&n.equals("show"))target="shopLabelAt";
      }
      if(owner.equals("Lantern")&&n.equals("card")&&cls.equals(NS+"Style")&&fn.equals("tile"))target="tile";
      if(owner.equals("Lantern")&&n.equals("home")&&cls.equals(NS+"Lantern")&&fn.equals("status"))target="status";
      if(owner.equals("Boutique")&&n.equals("show")&&cls.equals(NS+"Style")&&fn.equals("glyph"))target="shopGlyph";
      if(owner.equals("SmartDesk")&&cls.equals(NS+"Cards")&&fn.equals("row"))target="row";
      if(target==null){super.visitMethodInsn(op,cls,fn,d,itf);return;}
      found.add(target);
      super.visitMethodInsn(INVOKESTATIC,NS+"PactMayDao",target,op==INVOKESTATIC?d:"("+D+d.substring(1),false);
     }
    };
   }
  },0);
  var expected=switch(owner){
   case "SmartDesk"->Set.of("header","row","fill","gradient","hub:show","hub:key","hub:click");
   case "Lantern"->Set.of("tile","status","homeLabel","hub:chip");
   case "Boutique"->Set.of("shopLabelAt","shopGlyph");
   default->throw new IllegalArgumentException(owner);
  };
  if(!found.equals(expected))throw new IllegalArgumentException(owner+" render routes "+found);
  return w.toByteArray();
 }
 static void applyToBuild(Path root)throws Exception{
  for(String owner:List.of("SmartDesk","Boutique","Lantern")){
   Path path=root.resolve(NS+owner+".class");
   Files.write(path,patch(owner,Files.readAllBytes(path)));
  }
 }
 static byte[] patchViews(String owner,byte[] bytes){
  var found=new HashSet<String>();var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  new ClassReader(bytes).accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String desc,String sig,String[] e){
    var m=super.visitMethod(a,n,desc,sig,e);
    return new MethodVisitor(ASM9,m){
     public void visitMethodInsn(int op,String cls,String fn,String d,boolean itf){
      String gfx="net/minecraft/client/gui/GuiGraphics";
      if(owner.equals("SmartDesk")&&n.equals("m_88315_")&&cls.equals(NS+"DeskGuide")&&fn.equals("results")){
       found.add("modern:results");super.visitMethodInsn(INVOKESTATIC,NS+"PactMayaViews","results",d,false);return;
      }
      if((owner.equals("JournalScreen")||owner.equals("JournalScreen$Tab"))&&cls.equals(gfx)){
       if(fn.equals("m_280509_")||fn.equals("m_280024_")){
        found.add(fn);
        super.visitMethodInsn(INVOKESTATIC,NS+"PactMayaViews",fn.equals("m_280509_")?"journalFill":"journalGradient","(L"+gfx+";"+d.substring(1),false);return;
       }
       if(owner.equals("JournalScreen")&&fn.equals("m_280137_")&&d.equals("(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V")){
        found.add("journalText");super.visitVarInsn(ALOAD,0);
        super.visitMethodInsn(INVOKESTATIC,NS+"PactMayaViews","journalText","(L"+gfx+";"+d.substring(1,d.length()-2)+"L"+NS+"JournalScreen;)V",false);return;
       }
      }
      super.visitMethodInsn(op,cls,fn,d,itf);
     }
    };
   }
  },0);
  var expected=switch(owner){
   case "SmartDesk"->Set.of("modern:results");
   case "JournalScreen"->Set.of("m_280509_","m_280024_","journalText");
   case "JournalScreen$Tab"->Set.of("m_280509_","m_280024_");
   default->throw new IllegalArgumentException(owner);
  };
  if(!found.equals(expected))throw new IllegalStateException(owner+" expected modern view call sites but found "+found);
  return w.toByteArray();
 }
 static void applyViews(Path root)throws Exception{
  for(String owner:List.of("SmartDesk","JournalScreen","JournalScreen$Tab")){
   Path p=root.resolve(NS+owner+".class");Files.write(p,patchViews(owner,Files.readAllBytes(p)));
  }
 }
 static void applyHints(Path root)throws Exception{
  for(String owner:List.of("CloudMap","SmartPanel","SmartLog","Overlay","Saga","Isekai","DeskGuide",
                           "Lantern","Retreat","Special","Plan","Spire","TowerKit","Demo")){
   Path path=root.resolve(NS+owner+".class");
   var r=new ClassReader(Files.readAllBytes(path));var w=new ClassWriter(r,0);int[] changes={0};
   r.accept(new ClassVisitor(ASM9,w){
    Object hint(Object v){
     if(!(v instanceof String s))return v;
     String t=s.replace("Alt + V","N → Mây Đào").replace("Alt+V","N → Mây Đào");
     if(!t.equals(s))changes[0]++;
     return t;
    }
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     var m=super.visitMethod(a,n,d,s,e);
     return new MethodVisitor(ASM9,m){
      public void visitLdcInsn(Object v){super.visitLdcInsn(hint(v));}
      public void visitInvokeDynamicInsn(String n,String d,Handle h,Object... a){
       Object[] copy=a.clone();for(int i=0;i<copy.length;i++)copy[i]=hint(copy[i]);
       super.visitInvokeDynamicInsn(n,d,h,copy);
      }
     };
    }
   },0);
   if(changes[0]>0)Files.write(path,w.toByteArray());
  }
 }
 public static void main(String[] a)throws Exception{
  if(a.length==2&&a[0].equals("--views")){applyViews(Path.of(a[1]));return;}
  var changed=Set.of(NS+"SmartDesk.class",NS+"Boutique.class",NS+"Lantern.class");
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

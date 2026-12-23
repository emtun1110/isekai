import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
/** Exact, display-only hooks for retained legacy gear menus. No saved key, item or calculation is edited. */
public final class PatchTierPresentation implements Opcodes {
 static final Map<String,Set<String>> LIVE=Map.of(
  "Album",Set.of("Bậc \u0001"),
  "Dawn",Set.of("Chính • \u0001  +\u0001 • Bậc \u0001","Phụ • \u0001  +\u0001 • Bậc \u0001"),
  "Exchange",Set.of("§6\u0001 +\u0001 • Bậc \u0001","\u0001 +\u0001 • Bậc \u0001"),
  "Luck",Set.of("Đã nhận trang bị bậc \u0001","Thẻ bậc 6 • \u0001    Bậc 8 • \u0001"),
  "Realm",Set.of("§b\u0001 • Bậc \u0001 +\u0001"),
  "Special",Set.of("Mua • Bậc \u0001 • \u0001","Tay chính • Bậc \u0001 • +\u0001 sao • \u0001"));
 static final Set<String> HELP=Set.of("Luck","Special","PactPark","SmartDesk");
 static String fixed(String owner,String s){
  if(owner.equals("PactPark")&&s.equals("Vào Mây Đào bằng Alt + V trước."))return "Vào Mây Đào bằng N trước.";
  if(owner.equals("SmartDesk")&&s.equals("Alt + V"))return "N";
  if(owner.equals("Luck")||owner.equals("Special")){
   for(int i=12;i>=1;i--){String r=new String[]{"","I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII"}[i];
    if(s.startsWith("Thẻ chỉ định bậc ")||s.startsWith("Trang bị • Ngẫu nhiên")||s.matches("Bậc [0-9].*"))s=s.replaceAll("(?i)(bậc )"+i+"(?![0-9])","$1"+r);
   }
   s=s.replace("Bậc I–7","Bậc I–VII").replace("bậc VI và 8","bậc VI và VIII");
  }
  return s;
 }
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);int total=0;
  var owners=new TreeSet<String>();owners.addAll(LIVE.keySet());owners.addAll(HELP);
  for(String owner:owners){
   Path path=root.resolve("vn/isekai/"+owner+".class");var r=new ClassReader(Files.readAllBytes(path));var w=new ClassWriter(r,0);int[] changed={0};
   r.accept(new ClassVisitor(ASM9,w){
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     return new MethodVisitor(ASM9,super.visitMethod(a,n,d,s,e)){
      public void visitLdcInsn(Object v){
       if(v instanceof String t&&HELP.contains(owner)){String x=fixed(owner,t);if(!x.equals(t))changed[0]++;v=x;}
       super.visitLdcInsn(v);
      }
      public void visitInvokeDynamicInsn(String n,String d,Handle h,Object... a){
       super.visitInvokeDynamicInsn(n,d,h,a);
       if(a.length>0&&a[0] instanceof String recipe&&LIVE.getOrDefault(owner,Set.of()).contains(recipe)){
        if(!d.endsWith(")Ljava/lang/String;"))throw new IllegalStateException(owner+" "+recipe);
        super.visitMethodInsn(INVOKESTATIC,"vn/isekai/PactGearDetail","legacyGearText","(Ljava/lang/String;)Ljava/lang/String;",false);changed[0]++;
       }
      }
     };
    }
   },0);
   if(changed[0]==0)throw new IllegalStateException("Missing legacy presentation hook "+owner);
   Files.write(path,w.toByteArray());total+=changed[0];System.out.println("TIER PRESENTATION "+owner+" "+changed[0]);
  }
  System.out.println("LEGACY ROMAN TIER PRESENTATION PATCH PASS "+total);
 }
}

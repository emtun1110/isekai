import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Presentation-only corrections for retained legacy HUD and guide call sites. */
public final class PatchHudHints implements Opcodes {
 static final Set<String> CLIENT=Set.of("Demo","DeskGuide","HudPrefs","Lantern","Overlay","Plan","SmartDesk","SmartLog","SmartPanel");
 static final Set<String> SERVER=Set.of("CloudMap","Isekai","PactPark","PactSearch","Retreat","Saga","Special","Spire","TowerKit");
 static final Map<String,String> EXACT=Map.ofEntries(
  Map.entry("Đã tới • Alt+V mở bản đồ","Đã tới • Sổ dị giới → Mây Đào mở bản đồ"),
  Map.entry("Kích hoạt kỹ năng nghề. Phím nhanh Alt + G.","Dùng chiêu nghề theo phím đã gán."),
  Map.entry("Đóng bảng. Dùng Alt + V để mở lại.","Đóng bảng. Mở lại từ Sổ dị giới → Mây Đào."),
  Map.entry("Đóng bảng. Dùng N → Mây Đào để mở lại.","Đóng bảng. Mở lại từ Sổ dị giới → Mây Đào."),
  Map.entry("ISEKAI HUD | Alt+H, Alt+K, Alt+J, Alt+L","ISEKAI HUD | Cá nhân > Bố cục HUD; Alt+J đổi mục theo dõi"),
  Map.entry("Alt+G để dùng","Phím chiêu đã gán"),
  Map.entry("Đóng bảng rồi bấm Alt+G để dùng nhanh.","Đóng bảng rồi dùng phím chiêu đã gán."),
  Map.entry("Đóng bảng. Alt+G dùng kỹ năng, Alt+B chọn phúc.","Đóng bảng. Dùng phím chiêu đã gán, Alt+B chọn phúc."),
  Map.entry("Alt+H đổi Đầy đủ, Gọn, Ẩn. Alt+K đổi bên.","Cá nhân > Bố cục HUD để đổi kiểu và bên."),
  Map.entry("Alt+L đổi cỡ. Alt+J đổi mục tiêu theo dõi.","Bố cục HUD đổi cỡ. Alt+J đổi mục tiêu theo dõi."),
  Map.entry("Đủ 10 điểm, Alt+G kích hoạt tuyệt kỹ đã thức tỉnh.","Dùng phím tuyệt kỹ đã gán khi đủ điều kiện."),
  Map.entry("Alt+K đổi bên. Alt+L đổi cỡ. Alt+H thu gọn.","Cá nhân > Bố cục HUD để đổi bên, cỡ và kiểu."),
  Map.entry("Alt+V   Menu    Alt+H   Gọn","Sổ dị giới • Tùy chỉnh HUD"),
  Map.entry("N → Mây Đào   Menu    Alt+H   Gọn","Sổ dị giới • Tùy chỉnh HUD"),
  Map.entry("Gợi ý Alt+V và Alt+H ở mức Người mới.","Gợi ý menu và HUD ở mức Người mới."),
  Map.entry("Gợi ý N → Mây Đào và Alt+H ở mức Người mới.","Gợi ý menu và HUD ở mức Người mới."),
  Map.entry("Chờ đội trưởng mời, rồi nhấn P → Nhận lời.","Chờ đội trưởng mời, rồi mở Sổ dị giới → Tổ đội → Nhận lời."),
  Map.entry("Vào Mây Đào bằng N trước.","Mở Sổ dị giới → Mây Đào trước."),
  Map.entry("Vào Mây Đào bằng Alt + V trước.","Mở Sổ dị giới → Mây Đào trước."),
  Map.entry("Alt+G  Kỹ năng      Alt+B  Chúc phúc","Chiêu đã gán • Alt+B Chúc phúc"),
  Map.entry("Alt+G kỹ năng   Alt+B phúc","Chiêu đã gán • Alt+B phúc"),
  Map.entry("Thưởng thêm  ·  Dùng Alt+G khi đánh","Thưởng thêm · Dùng chiêu khi đánh"),
  Map.entry("Dùng Alt+G. Đủ 10 điểm sẽ kích hoạt tuyệt kỹ.","Dùng chiêu và tuyệt kỹ đã gán khi đủ điều kiện."),
  Map.entry("§7Alt + G hoặc nhấp phải với mảnh thạch anh tím để dùng §b\u0001§7. Nhấn K để cộng chỉ số.","§7Dùng phím chiêu đã gán để thi triển §b\u0001§7. Mở Sổ dị giới để xem kỹ năng."),
  Map.entry("§dN → Mây Đào • Bến Sao & Sổ dị giới    §6Alt + N • Linh thú    §bAlt + B • Chúc phúc    §fAlt + G • Kỹ năng","§dSổ dị giới → Mây Đào • Bến Sao    §6Alt + N • Linh thú    §bAlt + B • Chúc phúc    §fKỹ năng • phím đã gán")
 );
 static String corrected(String owner,String s){
  String exact=EXACT.get(s);if(exact!=null)return exact;
  // Server cannot know the client's custom key. Use menu routes even in
  // client HUD strings; the short form fits the existing 84px hint cell.
  String route=CLIENT.contains(owner)?"Sổ → Mây Đào":"Sổ dị giới → Mây Đào";
  if(owner.equals("SmartDesk")&&s.equals("N"))return "Sổ";
  String text=s.replace("N → Mây Đào",route).replace("Alt + V",route).replace("Alt+V",route);
  // Remaining legacy status/help labels retain values/argument count, but no
  // longer instruct the player to press a disabled, non-remappable raw key.
  text=text.replace("Alt + G","Chiêu").replace("Alt+G","Chiêu");
  return text;
 }
 static byte[] patchText(String owner,byte[] data){
  var r=new ClassReader(data);var w=new ClassWriter(r,0);
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    return new MethodVisitor(ASM9,super.visitMethod(a,n,d,s,e)){
     public void visitLdcInsn(Object v){super.visitLdcInsn(v instanceof String t?corrected(owner,t):v);}
     public void visitInvokeDynamicInsn(String n,String d,Handle h,Object... a){
      Object[] copy=a.clone();for(int i=0;i<copy.length;i++)if(copy[i] instanceof String t)copy[i]=corrected(owner,t);
      super.visitInvokeDynamicInsn(n,d,h,copy);
     }
    };
   }
  },0);
  return w.toByteArray();
 }
 static AbstractInsnNode previous(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
 static byte[] reserveTowerRow(byte[] data){
  var node=new ClassNode();new ClassReader(data).accept(node,0);
  var method=node.methods.stream().filter(m->m.name.equals("paint")).findFirst().orElseThrow();
  int matches=0;
  for(var i=method.instructions.getFirst();i!=null;i=i.getNext()){
   if(!(i instanceof MethodInsnNode call)||!call.owner.equals("vn/isekai/PactAurora")||!call.name.equals("render"))continue;
   if(!call.desc.equals("(Lvn/isekai/SmartPanel;IIILvn/isekai/HudLink$Frame;IDDIIIIII)Z")||!(previous(call) instanceof VarInsnNode height)||height.getOpcode()!=ILOAD)
    throw new IllegalStateException("Unexpected Aurora render descriptor");
   // Exact existing `if (y+height <= bottom)` layout guard determines the
   // locals. No new branch/stack-map frame, no change to other HUD logic.
   VarInsnNode y=null,bottom=null;
   for(var q=previous(call);q!=null;q=previous(q))if(q.getOpcode()==IF_ICMPLE){
    var b=previous(q);var sum=previous(b);var hh=previous(sum);var yy=previous(hh);
    if(b instanceof VarInsnNode bv&&bv.getOpcode()==ILOAD&&sum.getOpcode()==IADD&&hh instanceof VarInsnNode hv&&hv.getOpcode()==ILOAD&&hv.var==height.var&&yy instanceof VarInsnNode yv&&yv.getOpcode()==ILOAD){y=yv;bottom=bv;break;}
   }
   if(y==null||bottom==null)throw new IllegalStateException("Missing Aurora layout bounds guard");
   var add=new InsnList();
   // Original old height remains on the stack for the new render overload.
   add.add(new InsnNode(DUP));add.add(new VarInsnNode(ILOAD,y.var));add.add(new VarInsnNode(ILOAD,bottom.var));add.add(new VarInsnNode(ALOAD,1));
   add.add(new MethodInsnNode(INVOKESTATIC,"vn/isekai/PactAurora","reserve","(IIILvn/isekai/HudLink$Frame;)I",false));
   add.add(new InsnNode(DUP));add.add(new VarInsnNode(ISTORE,height.var));
   method.instructions.insertBefore(call,add);call.desc="(Lvn/isekai/SmartPanel;IIILvn/isekai/HudLink$Frame;IDDIIIIIII)Z";matches++;
  }
  if(matches!=1)throw new IllegalStateException("Expected one Aurora layout hook, got "+matches);
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(w);return w.toByteArray();
 }
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);var owners=new TreeSet<String>();owners.addAll(CLIENT);owners.addAll(SERVER);
  for(String owner:owners){
   Path path=root.resolve("vn/isekai/"+owner+".class");byte[] data=patchText(owner,Files.readAllBytes(path));
   if(owner.equals("Overlay"))data=reserveTowerRow(data);
   Files.write(path,data);
  }
  System.out.println("LEGACY HUD HINTS AND AURORA ROW PATCH PASS "+owners.size());
 }
}

package vn.isekai;
import java.util.List;
final class VanMayMenuCheck {
 static void check(boolean b,String what){if(!b)throw new AssertionError(what);}
 public static void main(String... args){
  var a=new PactAtlas(null);
  a.select(0);
  var root=a.shownRows.stream().map(PactIndex.Entry::label).toList();
  check(root.containsAll(List.of("Vân Mây","Nhà của tôi")),"both travel pages must be on M's front page");
  a.pick(a.shownRows.stream().filter(e->e.label().equals("Vân Mây")).findFirst().orElseThrow());
  check(a.shownRows.stream().map(PactIndex.Entry::label).toList().containsAll(List.of("Vào Vân Mây","Về Thế giới chính","Về nhà đã lưu")),"three distinct portal actions");
  a.back();
  check(a.tab==0,"one step back to M");
  a.pick(a.shownRows.stream().filter(e->e.label().equals("Nhà của tôi")).findFirst().orElseThrow());
  check(a.shownRows.stream().map(PactIndex.Entry::label).toList().containsAll(List.of("Xem nhà đã lưu","Về nhà","Đặt hoặc đổi nhà")),"direct house actions");
  check(!PactMenuFlow.tracked("khue travel tp")&&PactMenuFlow.tracked("khue travel home"),"allow only scoped travel commands");
  System.out.println("VAN MAY MENU PASS");
 }
}

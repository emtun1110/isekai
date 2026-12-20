package vn.isekai;
final class MenuStayScreenCheck{
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[]args){
  var atlas=new PactAtlas(null);atlas.select(20);
  var season=PactIndex.all.stream().filter(e->e.cmd().equals("khue tinh33 32")).findFirst().orElseThrow();
  atlas.pick(season);
  check(atlas.choice==null&&atlas.towerTitle.contains("Tinh Vân"),"Official Tinh Vân row opens directly");
  atlas.back();check(!atlas.showingResult()&&atlas.tab==20,"Back returns to current tab");
  atlas.choice=season;atlas.pending=season.cmd();atlas.submit();
  check(atlas.choice==null&&atlas.towerTitle.contains("Tinh Vân"),"Legacy selection also stays in board");
  atlas.back();
  atlas.pick(PactIndex.entry(8,"khue hoso","Hồ sơ"));
  check(atlas.showingResult()&&atlas.menuFlow.lines(System.nanoTime()).contains("Chưa kết nối máy chủ."),"Legacy command does not close on missing connection");
  atlas.back();check(atlas.tab==20,"Regular response returns to previous list");
  atlas.pick(PactIndex.entry(20,"khue tinh33 33","Đổi ngọc"));
  check(atlas.choice!=null&&atlas.pending.equals("khue tinh33 33"),"Keep confirmation for spend");
  System.out.println("MENU STAY SCREEN PASS");
 }
}

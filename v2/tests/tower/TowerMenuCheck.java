package vn.isekai;
public final class TowerMenuCheck {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  for(int op:new int[]{19,20,30,31,32}) {
   check(PactTowerMenu.request("khue tinh33 "+op)==900+op);
   check(!PactTowerMenu.confirm(900+op));
  }
  for(int op:new int[]{17,18,33,45})check(PactTowerMenu.confirm(PactTowerMenu.request("khue tinh33 "+op)));
  for(String cmd:new String[]{"khue tinh33 20 1","trigger i2 set 20","khue tinh33 34","khue tinh33 2","khue tinh33 180","khue hoso"})
   check(PactTowerMenu.request(cmd)==0);
  check(!PactTowerMenu.valid(0)&&!PactTowerMenu.valid(934)&&PactTowerMenu.valid(920));
  check(PactTowerMenu.lines("T38\nĐợt 2\nMốc 1").size()==3);
  check(PactTowerMenu.lines("").size()==1);
  check(PactTowerMenu.wrap("Mùa này còn dài\nT38",8,String::length).equals(java.util.List.of("Mùa này","còn dài","T38")));
  check(PactTowerMenu.offset(10,4,20)==6&&PactTowerMenu.offset(10,4,-1)==0);
  check(PactTowerMenu.group("trigger i2 set 23")==1);
  check(PactTowerMenu.group("khue tinh33 17")==1);
  check(PactTowerMenu.group("khue tinh33 20")==2);
  check(PactTowerMenu.group("khue tinh33 31")==2);
  check(PactTowerMenu.group("khue tinh33 33")==3);
  check(PactTowerMenu.inGroup("khue future 123",0)&&!PactTowerMenu.inGroup("khue future 123",1));
  check(PactTowerMenu.gridTop(true)==79&&PactTowerMenu.gridTop(false)==45);
  check(PactTowerMenu.groupHit(91,92)==3&&PactTowerMenu.groupHit(92,92)==-1);
  check(PactTowerMenu.soloBlock("",1,0,false).isEmpty());
  check(PactTowerMenu.soloBlock("38",1,0,false).contains("Đang ở"));
  check(PactTowerMenu.soloBlock("",0,0,false).contains("Chọn nghề"));
  check(PactTowerMenu.soloBlock("",1,3,false).contains("chờ đội"));
  check(PactTowerMenu.soloBlock("",1,0,true).contains("tổ đội"));
  System.out.println("TOWER MENU PASS");
 }
}

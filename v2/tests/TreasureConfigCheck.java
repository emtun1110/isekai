package vn.isekai;
import java.util.*;
import java.nio.file.*;
public class TreasureConfigCheck {
 static void check(boolean pass,String why){if(!pass)throw new AssertionError(why);}
 static void rejects(Runnable test){try{test.run();throw new AssertionError("accepted invalid config");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args)throws Exception{
  var config=TreasureConfig.parse(TreasureConfig.DEFAULT);
  var gift=config.get("gift_v");
  check(gift!=null&&gift.fixed()==5&&gift.group().equals("gift2026_v")&&gift.options()==1,"gift chest");
  check(gift.pool(5).size()==36,"grade V covers all legal 36 catalog entries");
  check(config.get("grade_xii").pool(12).size()==32,"armor legacy cap X");
  check(config.get("armor_v").pool(5).size()==4,"armor chest");
  check(!config.containsKey("choice_v"),"no selectable chest definitions");
  rejects(()->TreasureConfig.parse("bad=V|options=3"));
  for(int i=1;i<=12;i++)check(config.get("grade_"+TreasureConfig.ROMAN.get(i-1).toLowerCase(Locale.ROOT)).fixed()==i,"every fixed grade");
  rejects(()->TreasureConfig.parse("bad=V|pool=armor|options=3|group=z\nbad=V|pool=all"));
  rejects(()->TreasureConfig.parse("bad=XII|pool=armor"));
  rejects(()->TreasureConfig.parse("bad=V|pool=unknown"));
  rejects(()->TreasureConfig.parse("bad=V|price=100"));
  rejects(()->TreasureConfig.parse("bad=V|options=4"));
  rejects(()->TreasureConfig.parse("bad=V|group=../x"));
  rejects(()->TreasureConfig.parse("bad=0;0;0;0;0;0;0;0;0;0;0;0"));
  var p=Files.createTempFile("treasure", ".txt");
  try{
   Files.writeString(p,TreasureConfig.DEFAULT);
   var repo=new TreasureConfig.Reload();
   check(repo.reload(p),"first load");
   var before=repo.current();
   Files.writeString(p,"bad=XII|pool=armor");
   check(!repo.reload(p)&&repo.current()==before,"invalid reload keeps snapshot");
  }finally{Files.deleteIfExists(p);}
  System.out.println("TREASURE CONFIG PASS");
 }
}

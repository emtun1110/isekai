package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public final class Tower0330MenuCheck {
 static void ok(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  int samples=0;
  for(String depth:List.of("1","99","100","499","500","501","504","505","2499","2500","2501","2505","999999999999999999999999999999999999999999999999999999")){
   var n=new BigInteger(depth);var s=new Stage(n,false,false);
   var boss=PactTowerView.nextBoss(n);ok(boss.mod(BigInteger.valueOf(5)).signum()==0&&boss.compareTo(n)>=0&&boss.subtract(n).intValue()<5,"exact BigInteger boss forecast");
   var first=TowerDirector.preview(n,1,s.waves,s.boss,false);
   StringJoiner schedule=new StringJoiner("¦");
   for(int i=1;i<=s.waves;i++){var e=TowerDirector.preview(n,i,s.waves,s.boss,false);schedule.add("Đợt "+i+": "+e.objective().name()+" • "+e.objective().goal());}
   var v=new PactTowerView.View(Journey.fmt(n),first.zone().name(),first.objective().name(),first.zone().hazard(),Journey.fmt(boss),
        PactTowerVariety.forecast(boss),0,s.waves,0,"Chưa vào",PactTowerView.reward(s,false,true),"","Ngoài phòng tháp",schedule.toString());
   var decoded=PactTowerView.decode(PactTowerView.wire(v));ok(decoded!=null&&decoded.waves()==s.waves&&decoded.zone().equals(first.zone().name()),"actual director codec "+depth);
   String text=PactTowerView.detail(decoded);ok(text.contains("Đợt "+s.waves+":")&&text.contains("Thưởng")&&text.contains("Nguy hiểm"),"full schedule and reward "+depth);
   for(int width:new int[]{188,208,228,280,360,526}){
    var lines=PactTowerMenu.wrap(text,width-28,sx->sx.length()*6);
    for(String line:lines)ok(line.length()*6<=width-28,"wrap bounds "+line);
    for(int h:new int[]{150,170,200,240,340}){
     int visible=Math.max(1,(h-77)/17),offset=PactTowerMenu.offset(lines.size(),visible,9999);
     ok(offset>=0&&offset+Math.min(visible,lines.size())<=lines.size(),"scroll viewport");samples++;
    }
   }
   ok(PactTowerView.decode(PactTowerView.wire(v).replaceFirst("^3","9"))==null,"reject incompatible schema");
  }
  ok(PactTowerView.profile(new String[30])==null&&PactTowerView.decode("malformed")==null,"cold/invalid profile is safe");
  ok(PactTowerMenu.group(PactTowerView.PREVIEW)==2&&PactTowerMenu.group(PactTowerView.RISK)==1&&PactTowerMenu.priority(PactTowerView.PREVIEW)<PactTowerMenu.priority(PactMenuHub.ENTRY),"preview/risk exact routes");
  ok(PactTowerView.riskLabel(0).contains("500")&&PactTowerView.riskLabel(1).contains("không bắt buộc"),"risk eligibility wording");
  int specialSamples=0;
  for(int[] span:new int[][]{{100,499},{500,2499},{2500,2600}}){
   boolean found=false;
   String grade=span[0]>=2500?"III":span[0]>=500?"II":"I";
   for(int floor=span[0];floor<=span[1];floor++){
    Stage s=new Stage(BigInteger.valueOf(floor),false,false);
    if(!PactTowerView.treasureScheduled(s,false,1))continue;
    found=true;specialSamples++;
    var forecast=PactTowerView.specialOffer(s,false,true,false,true);
    ok(forecast.contains("Rương đặc biệt "+grade+" (1/tầng")&&forecast.contains("nhặt ấn + đóng góp")&&forecast.contains("thắng lần đầu"),"truthful special forecast");
    ok(PactTowerView.specialOffer(s,false,true,true,false).contains("đã nhặt ấn"),"earned chest preview");
    ok(PactTowerView.specialOffer(s,true,true,true,true).isEmpty()&&PactTowerView.specialOffer(s,false,false,true,true).isEmpty()&&PactTowerView.specialOffer(s,false,true,false,false).isEmpty(),"no training/replay/unearned promises");
    break;
   }
   ok(found,"actual deterministic treasury stage "+grade);
  }
  ok(specialSamples==3,"all special grades");
  System.out.println("TOWER0330 MENU PURE PASS "+samples+" compact/large schedule layouts, all boundaries/extreme floor, strict profile, actual director/Boss forecast");
 }
}

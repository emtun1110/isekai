package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public final class DirectorCheck {
 static void req(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[]args){
  Set<String> zones=new HashSet<>(),variants=new HashSet<>();
  for(int floor=1;floor<=3600;floor++){
   int total=floor<100?5:floor<500?15:40;
   var d=BigInteger.valueOf(floor);
   var boss=floor%5==0;
   String prev="";boolean treasure=false;
   for(int wave=1;wave<=total;wave++){
    var q=TowerDirector.preview(d,wave,total,boss,false);
    req(q.equals(TowerDirector.preview(d,wave,total,boss,false)),"seed reroll");
    zones.add(q.zone().name());variants.add(q.objective().name());
    if(wave==1||wave==total&&boss)req(q.objective().family()==TowerDirector.Family.BATTLE,"boss/opener replaced");
    if(q.objective().family()!=TowerDirector.Family.BATTLE)req(!q.objective().name().equals(prev),"consecutive duplicate");
    if(q.objective().family()==TowerDirector.Family.TREASURE)treasure=true;
    if(q.objective().family()==TowerDirector.Family.TRADE)req(treasure,"merchant cannot precede token");
    prev=q.objective().name();
   }
  }
  req(zones.size()==10,"zones="+zones.size());req(variants.size()>=24,"variants="+variants.size());
  var huge=new BigInteger("1234567890123456789012345678901234567890");
  req(TowerDirector.preview(huge,40,40,true,false).objective().family()==TowerDirector.Family.BATTLE,"huge boss");
  req(TowerDirector.preview(huge,12,40,true,true).objective().family()==TowerDirector.Family.BATTLE,"practice changed");
  System.out.println("DIRECTOR PASS 3600 floors, "+zones.size()+" environments, "+variants.size()+" objective variants");
 }
}

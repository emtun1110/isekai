package vn.isekai;
import java.util.*;
public class TreasureRulesCheck {
 static void check(boolean pass,String why){if(!pass)throw new AssertionError(why);}
 public static void main(String[] args){
  var pool=TreasureRules.standard();
  check(pool.size()==36,"32 tower families and four armor slots");
  check(pool.stream().map(TreasureRules.Entry::id).distinct().count()==36,"unique family identity");
  check(pool.stream().filter(e->e.category().equals("armor")).count()==4,"all four armor slots");
  for(int n=0;n<10000;n++){
   var random=new Random(n);
   var picks=TreasureRules.draw(pool,Set.of(),3,random);
   check(picks.size()==3&&picks.stream().map(TreasureRules.Entry::id).distinct().count()==3,"three different lines");
   check(picks.stream().map(TreasureRules.Entry::type).distinct().count()==3,"three different weapon/gear types");
   int fixed=TreasureRules.grade(new int[]{0,0,0,0,1,0,0,0,0,0,0,0},random);
   check(fixed==5,"fixed V");
   int g=TreasureRules.grade(new int[]{90,8,2,0,0,0,0,0,0,0,0,0},random);
   check(g>=1&&g<=3,"mystery bound");
   var next=TreasureRules.draw(pool,Set.of(picks.get(0).type(),picks.get(1).type()),1,random);
   check(!next.get(0).type().equals(picks.get(0).type())&&!next.get(0).type().equals(picks.get(1).type()),"persisted exclusions");
  }
  rejects(()->TreasureRules.draw(pool,Set.of(),37,new Random()));
  rejects(()->TreasureRules.grade(new int[12],new Random()));
  rejects(()->TreasureRules.grade(new int[]{-1,2},new Random()));
  rejects(()->TreasureRules.draw(List.of(pool.get(0)),Set.of(pool.get(0).type()),1,new Random()));
  System.out.println("TREASURE RULES PASS 10000 seeds");
 }
 static void rejects(Runnable test){try{test.run();throw new AssertionError("invalid rule accepted");}catch(IllegalArgumentException expected){}}
}

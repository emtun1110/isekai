package vn.isekai;
import java.util.*;
public final class PactMobXpCheck {
 static void need(boolean b,String text){if(!b)throw new AssertionError(text);}
 public static void main(String[] args){
  double z=PactMobXp.species("minecraft:zombie",20,3),w=PactMobXp.species("minecraft:warden",500,30);
  need(z==1&&w>=6,"Warden is substantially harder than same-level zombie");
  need(PactMobXp.species("minecraft:wither",300,8)>w,"boss premium");
  need(PactMobXp.species("minecraft:ender_dragon",200,10)>w,"dragon premium");
  need(PactMobXp.species("custom:monster",100,5)>z,"modded threats use bounded stats");
  need(PactMobXp.species("custom:monster",Double.NaN,-1)==1,"bad stats safe");
  need(PactMobXp.amount(256,100,100)==2880,"final x5 same-level common increase");
  need(PactMobXp.boostPool(100,1,false)==1125&&PactMobXp.boostPool(100,1,true)==1526&&PactMobXp.boostPool(100,8,false)==2100,"common +50%, elite +45%, boss +40% over prior QA");
  need(PactMobXp.boostPool(100,8,true)==2100,"boss classification not stacked with elite uplift");
  need(PactMobXp.boostPool(100,1,false,false,true)==1575,"native elite receives x7 over its prior common QA pool");
  need(PactMobXp.amount(1256,500,100)>=21190&&PactMobXp.amount(1256,500,100)<=21200,"final x5 example");
  int starter=PactMobXp.amount(256,100,1);
  need(starter>=21000&&starter<=21100,"Lv1 kills Lv100 zombie -> boosted target "+starter);
  need(PactMobXp.amount(31,10,20)==89,"low-level reward discounted");
  need(PactMobXp.amount(0,90,90)==0,"no XP without contribution");
  need(PactMobXp.amount(Integer.MAX_VALUE,10000,1)==Integer.MAX_VALUE,"saturate safely");
  need(PactMobXp.overflowAtCap(499,10,100,l->50)==60,"carry all overflow beyond cap");
  need(PactMobXp.overflowAtCap(498,10,79,l->50)==0,"pre-cap only");
  need(PactMobXp.overflowAtCap(497,10,Integer.MAX_VALUE,l->50)==Integer.MAX_VALUE-140,"extreme reward exact split");
  need(PactMobXp.overflowAtCap(499,0,100,l->50.5)==49,"fractional curve rounds once as native migration");
  for(int level=1;level<=10000;level++)need(PactMobXp.levelFactor(level,90)>=PactMobXp.levelFactor(level-1,90),"monotonic");
  UUID a=new UUID(0,1),b=new UUID(0,2),idle=new UUID(0,3);
  var shares=PactMobXp.shares(2800,Map.of(a,70d,b,30d,idle,0d),b);
  need(shares.get(a)==1764&&shares.get(b)==1036&&!shares.containsKey(idle),"70/30 with finisher");
  var solo=PactMobXp.shares(2800,Map.of(a,100d),a);
  need(solo.get(a)==2800,"solo keeps full pool");
  var steal=PactMobXp.shares(2800,Map.of(a,99d,b,1d),b);
  need(steal.get(b)<=56&&steal.get(a)+steal.get(b)==2800,"token finishing hit not giant reward");
  var mixed=PactMobXp.shares(576,Map.of(a,50d,b,50d),a);
  need(PactMobXp.award(mixed.get(a),100,50,.5)==370&&PactMobXp.award(mixed.get(b),100,1,.5)==1893,"Lv50 and Lv1 equal contributions, different bonus");
  need(PactMobXp.award(10,100,1,.01)<PactMobXp.award(10,100,1,1),"tiny contribution mitigates bonus");
  for(int n=1;n<=256;n++){var m=new TreeMap<UUID,Double>();for(int j=0;j<n;j++)m.put(new UUID(1,j),j+1d);
   for(int pool:new int[]{1,5,75,2800,Integer.MAX_VALUE})need(PactMobXp.shares(pool,m,new UUID(1,n-1)).values().stream().mapToLong(Integer::longValue).sum()==pool,"exact allocation "+n+"/"+pool);}
  for(int player:new int[]{1,20,100,500,2500})for(double species:new double[]{1,2,8}){
   int last=0;
   for(int lv=1;lv<=10000;lv++){
    int raw=(int)Math.round((6+2.5*lv)*species);
    int value=PactMobXp.award(PactMobXp.boostPool(raw,species,false),lv,player,1);
    need(value>=last,"world XP monotone: "+player+"/"+lv+"/"+species);last=value;
   }
  }
  System.out.println("MOB XP MODEL PASS starter="+starter+" finish="+shares);
 }
}

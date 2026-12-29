package vn.isekai;
public final class PactMobXpCheck {
 static void need(boolean b,String text){if(!b)throw new AssertionError(text);}
 public static void main(String[] args){
  double z=PactMobXp.species("minecraft:zombie",20,3);
  double w=PactMobXp.species("minecraft:warden",500,30);
  need(z==1&&w>=6,"Warden must reward substantially more than same-level zombie");
  need(PactMobXp.species("minecraft:wither",300,8)>w,"boss premium");
  need(PactMobXp.species("minecraft:ender_dragon",200,10)>w,"dragon premium");
  need(PactMobXp.species("custom:monster",100,5)>z,"modded threats use bounded stats");
  need(PactMobXp.species("custom:monster",Double.NaN,-1)==1,"bad stats safe");
  need(PactMobXp.levelFactor(90,90)==1,"same level exactly normal");
  need(PactMobXp.levelFactor(45,90)<.5,"weak target lower reward");
  need(PactMobXp.levelFactor(1,90)>=.1,"minimum and no negative");
  need(PactMobXp.levelFactor(135,90)>1&&PactMobXp.levelFactor(10000,1)<=1.5,"strong target capped bonus");
  need(PactMobXp.amount(231,90,90)==231,"equal level XP");
  need(PactMobXp.amount(231,45,90)<231&&PactMobXp.amount(231,135,90)>231,"relative XP applied");
  need(PactMobXp.amount(0,90,90)==0,"no XP for no contribution");
  need(PactMobXp.amount(Integer.MAX_VALUE,10000,1)==Integer.MAX_VALUE,"saturate safely");
  for(int level=1;level<=10000;level++)need(PactMobXp.levelFactor(level,90)>=PactMobXp.levelFactor(level-1,90),"monotonic");
  System.out.println("MOB XP MODEL PASS");
 }
}

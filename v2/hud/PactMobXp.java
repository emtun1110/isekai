package vn.isekai;

/** RPG kill reward model. Identity and base stats only; never edits mobs or level requirements. */
final class PactMobXp {
 private PactMobXp(){}
 static double species(String id,double health,double attack){
  if(id==null)id="";
  return switch(id){
   case "minecraft:zombie","minecraft:husk","minecraft:drowned","minecraft:skeleton","minecraft:stray","minecraft:spider","minecraft:cave_spider","minecraft:pillager" -> 1;
   case "minecraft:creeper" -> 1.3;
   case "minecraft:enderman","minecraft:blaze","minecraft:ghast","minecraft:shulker" -> 1.8;
   case "minecraft:witch","minecraft:vindicator","minecraft:piglin_brute","minecraft:wither_skeleton" -> 2;
   case "minecraft:evoker","minecraft:ravager" -> 3;
   case "minecraft:elder_guardian" -> 4;
   case "minecraft:warden" -> 8;
   case "minecraft:wither" -> 10;
   case "minecraft:ender_dragon" -> 12;
   default -> {
    double h=Double.isFinite(health)&&health>0?health:20;
    double a=Double.isFinite(attack)&&attack>0?attack:3;
    yield Math.max(.6,Math.min(4.5,Math.sqrt(h/20)*Math.pow(Math.max(1,a/3),.2)));
   }
  };
 }
 static double levelFactor(int mobLevel,int playerLevel){
  if(playerLevel<=0)return 1;
  double ratio=Math.max(0,mobLevel)/(double)playerLevel;
  return ratio<1?Math.max(.1,ratio*ratio):Math.min(1.5,1+.4*(ratio-1));
 }
 static int amount(int base,int mobLevel,int playerLevel){
  if(base<=0)return 0;
  return (int)Math.min(Integer.MAX_VALUE,Math.max(1L,Math.round(base*levelFactor(mobLevel,playerLevel))));
 }
 static double champion(int tier){return 1+.2*Math.max(0,Math.min(5,tier));}
}

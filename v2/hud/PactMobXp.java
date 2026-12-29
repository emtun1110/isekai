package vn.isekai;
import java.util.*;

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
   case "minecraft:elder_guardian" -> 6;
   case "minecraft:warden" -> 8;
   case "minecraft:wither" -> 10;
   case "minecraft:ender_dragon" -> 12;
   default -> {
    double h=Double.isFinite(health)&&health>0?health:20;
    double a=Double.isFinite(attack)&&attack>0?attack:3;
    yield Math.max(.6,Math.min(h>=200&&a>=8?12:4.5,Math.sqrt(h/20)*Math.pow(Math.max(1,a/3),.2)));
   }
  };
 }
 static double levelFactor(int mobLevel,int playerLevel){
  if(playerLevel<=0)return 1;
  double ratio=Math.max(0,mobLevel)/(double)playerLevel;
  return ratio<1?Math.max(.1,ratio*ratio):1+.5*Math.pow((ratio-1)/4,.79);
 }
 static int boostPool(int base){return boostPool(base,1,false);}
 /** Raise previous QA pool by 50% common, 45% elite, 40% boss/miniboss.
  * Boss identity comes from species difficulty before star/champion scaling. */
 static int boostPool(int base,double species,boolean elite){
  return boostPool(base,species,elite,species>=6);
 }
 static int boostPool(int base,double species,boolean elite,boolean boss){
  return boostPool(base,species,elite,boss,elite);
 }
 static int boostPool(int base,double species,boolean elite,boolean boss,boolean finalElite){
  if(base<=0)return 0;
  long prior=Math.min(Integer.MAX_VALUE,Math.round(base*1.5));
  int percent=species>=6?140:elite?145:150;
  long qa=(prior*percent+50)/100;
  return (int)Math.min(Integer.MAX_VALUE,qa*(boss?10:finalElite?7:5));
 }
 static int amount(int base,int mobLevel,int playerLevel){return award(boostPool(base),mobLevel,playerLevel,1);}
 /** Over-level bonus follows meaningful effort; equal contributors in a five-player
  * party can earn full bonus; tiny hits earn only a fraction of that bonus. */
 static int award(int base,int mobLevel,int playerLevel,double participation){
  if(base<=0)return 0;
  double factor=levelFactor(mobLevel,playerLevel);
  if(factor>1)factor=1+(factor-1)*Math.min(1,Math.max(0,participation)*5);
  return (int)Math.min(Integer.MAX_VALUE,Math.max(1L,Math.round(base*factor)));
 }
 // Native RPG addXp clamps residual XP at MAX_LEVEL; split whole overflow
 // before calling it. Retain its exact curve and the existing Ascension migration.
 static int overflowAtCap(int playerLevel,double xp,int award,java.util.function.IntToDoubleFunction need){
  if(award<=0||playerLevel>=500||playerLevel<1||!Double.isFinite(xp)||xp<0)return 0;
  double available=xp+award;
  for(int lv=playerLevel;lv<500;lv++){
   double required=need.applyAsDouble(lv);
   if(!Double.isFinite(required)||required<=0||available<required)return 0;
   available-=required;
  }
  return (int)Math.min(award-1L,Math.max(0L,(long)available));
 }
 static double participation(Map<UUID,Double> weight,UUID id){
  double peak=weight.values().stream().filter(v->v>0&&Double.isFinite(v)).mapToDouble(Double::doubleValue).max().orElse(0);
  if(peak<=0)return 0;
  double total=weight.values().stream().filter(v->v>0&&Double.isFinite(v)).mapToDouble(v->v/peak).sum();
  double own=weight.getOrDefault(id,0d);
  return own>0&&Double.isFinite(own)?(own/peak)/total:0;
 }
 /** One base pool: 90% proportional contribution + up to 10% finishing bonus.
  * A last hit under 10% participation earns a proportionally smaller bonus.
  * Largest remainder rounding conserves every XP point without equal floors. */
 static Map<UUID,Integer> shares(int pool,Map<UUID,Double> weights,UUID finisher){
  var result=new TreeMap<UUID,Integer>();
  if(pool<=0)return result;
  var ids=new ArrayList<UUID>();
  for(var e:weights.entrySet())if(e.getValue()>0&&Double.isFinite(e.getValue()))ids.add(e.getKey());
  if(ids.isEmpty())return result;Collections.sort(ids);
  double peak=ids.stream().mapToDouble(weights::get).max().orElseThrow();
  double total=ids.stream().mapToDouble(i->weights.get(i)/peak).sum();
  double fin=finisher!=null&&ids.contains(finisher)?(weights.get(finisher)/peak)/total:0;
  int bonus=(int)Math.round(pool*.1*Math.min(1,fin*10));
  int remain=pool-bonus,left=remain;
  var remainder=new HashMap<UUID,Double>();
  for(var id:ids){
   double precise=remain*((weights.get(id)/peak)/total);
   int whole=(int)Math.floor(precise);left-=whole;
   result.put(id,whole+(id.equals(finisher)?bonus:0));remainder.put(id,precise-whole);
  }
  ids.sort(Comparator.<UUID>comparingDouble(remainder::get).reversed().thenComparing(Comparator.naturalOrder()));
  for(int i=0;i<left;i++)result.merge(ids.get(i%ids.size()),1,Integer::sum);
  return result;
 }
 static double champion(int tier){return 1+.2*Math.max(0,Math.min(5,tier));}
}

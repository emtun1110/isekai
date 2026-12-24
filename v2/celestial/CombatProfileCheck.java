package vn.isekai;
import java.util.*;
public final class CombatProfileCheck {
 static void ck(boolean b,String name){if(!b)throw new AssertionError(name);}
 public static void main(String[] args){
  ck(CelestialCombatProfile.EXTRA.size()==14,"14 native families");
  Set<String> labels=new HashSet<>();int evaluated=0;
  for(var entry:CelestialCombatProfile.EXTRA.entrySet()){
   ck(labels.add(entry.getValue().label()),"unique name");
   for(int g=1;g<=12;g++){
    boolean triggered=false;
    for(int hits=1;hits<=6;hits++)for(double dist:new double[]{1,9,64})for(double hp:new double[]{.2,.9}){
     var direct=new PactGearCatalog.AttackContext(hits,dist,hp,hp,false,false,false);
     var p=CelestialCombatProfile.evaluate(entry.getKey(),g,direct);evaluated++;
     ck(p.bonus()>=0&&p.bonus()<=14&&p.pierce()>=0&&p.pierce()<=10&&p.slowTicks()<=40&&p.leech()<=5,"bounds "+entry.getKey());triggered|=p.triggered();
     ck(!CelestialCombatProfile.evaluate(entry.getKey(),g,new PactGearCatalog.AttackContext(hits,dist,hp,hp,true,false,false)).triggered(),"not unverified projectiles");
     ck(!CelestialCombatProfile.evaluate(entry.getKey(),g,new PactGearCatalog.AttackContext(hits,dist,hp,hp,false,true,false)).triggered(),"not unverified spells");
    }
    ck(triggered,"reachable "+entry.getKey()+" tier "+g);
   }
  }
  ck(CelestialCombatProfile.cosmeticPremium()==0,"wardrobe has no monetary value");
  ck(!CelestialCombatProfile.eligible("shield")&&!CelestialCombatProfile.eligible("material"),"no shield G or material passives");
  for(int g=1;g<=12;g++)ck(!PactGearCatalog.hasG(12,g)&&PactGearCatalog.mana(7,g)==0,"shield passive and free G");
  var shape=PactGearCatalog.Shape.LINE;
  ck(PactGearCombat.aim(shape,1,9,.6),"center line");
  ck(!PactGearCombat.aim(shape,.9,9,.6),"reject off-axis long line");
  ck(PactGearCombat.aim(PactGearCatalog.Shape.RING,-1,4,.6),"ring still omni-directional");
  ck(PactAppraisalMath.unitCents("test",Integer.MAX_VALUE,12,180,20,100,1000000,true)==1000000,"overflow capped");
  System.out.println("CELESTIAL COMBAT PASS: 14 profiles / 12 tiers / "+evaluated+" attack contexts; no cosmetic premium; line targeting bounded");
 }
}

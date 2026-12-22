package vn.isekai;
import java.util.*;
final class CareerCatalogTenCheck {
 static void ok(boolean value,String reason){if(!value)throw new AssertionError(reason);}
 static void mainCheck(){
  var kits=new ArrayList<PactJobSkills.Kit>();
  for(int base=1;base<=6;base++)for(int j=-1;j<=2;j++)
   kits.add(PactJobSkills.kit(base,j<0?-1:(base-1)*3+j));
  for(int j=1;j<=8;j++)kits.add(PactJobSkills.journey(j));
  int rows=0,skills=0;
  var names=new HashSet<String>();
  for(var k:kits)for(int i=0;i<5;i++){
   var s=k.skills().get(i);skills++;
   ok(names.add(s.name()),"unique name: "+s.name());
   ok(s.maxRank()==10,"ten ranks "+k.name()+" "+s.name());
   for(int r=1;r<=10;r++){
    var v=s.stats(r);rows++;
    ok(s.level(r-1)==PactShadowCatalog.level(i,r-1),"shared gates");
    ok(s.cost(r-1)==PactShadowCatalog.cost(r-1),"shared SP");
    ok(v.mana()>0&&v.mana()<=200&&v.cooldown()>0&&v.cooldown()<=150&&v.power()>=0,"bounded "+s.name());
    if(k.id()==26)ok(v.equals(PactShadowCatalog.stats(i,r)),"shadow unchanged");
    else if(r>1){
     var old=s.stats(r-1);
     ok(v.mana()>=old.mana()&&v.cooldown()<=old.cooldown()&&v.power()>=old.power()&&v.seconds()>=old.seconds(),"monotone "+s.name());
    }
    ok(PactJobSkills.check(s,r-1,r-1,s.level(r-1),s.cost(r-1))==PactJobSkills.Result.OK,"exact quote");
    ok(PactJobSkills.check(s,r-1,r-1,s.level(r-1)-1,99999)==PactJobSkills.Result.LEVEL,"gate");
   }
   if(k.id()!=26){
    var v=s.stats(10);
    if(s.effect()==PactJobSkills.Effect.VEIL||s.effect()==PactJobSkills.Effect.WARD||s.effect()==PactJobSkills.Effect.RESOLVE||s.effect()==PactJobSkills.Effect.ROOT)
     ok(v.cooldown()>v.seconds()*2,"effect downtime "+s.name());
    if(s.ultimate())ok(v.cooldown()>=90&&v.mana()>=80,"ult commitment "+s.name());
    ok(!s.stats(10).equals(s.stats(1)),"endgame progression "+s.name());
   }
  }
  for(var k:kits)if(k.id()!=26){
   var ult=k.skills().get(4);var max=ult.stats(10);
   var rest=k.skills().subList(0,4);
   if(ult.targets()>0)ok(rest.stream().allMatch(q->q.stats(10).power()<max.power()),"ultimate damage strongest: "+k.name());
   else if(ult.effect()==PactJobSkills.Effect.HEAL)
    ok(rest.stream().filter(q->q.effect()==PactJobSkills.Effect.HEAL||q.effect()==PactJobSkills.Effect.CLEANSE)
      .allMatch(q->q.stats(10).power()<max.power()),"ultimate heal strongest: "+k.name());
   else ok(rest.stream().allMatch(q->q.stats(10).seconds()<max.seconds()),"ultimate protection/support longest: "+k.name());
  }
  ok(kits.size()==32&&skills==160&&rows==1600,"complete catalog");
  System.out.println("ALL CAREERS 32 KITS 160 SKILLS 1600 RANKS PASS");
 }
 public static void main(String[] args){mainCheck();}
}

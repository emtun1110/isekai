package vn.isekai;
import java.util.*;
/** Existing IDs and rarity gates are part of the saved-item contract. */
public final class WeaponIdentity045Check {
 static void ck(boolean v,String text){if(!v)throw new AssertionError(text);}
 public static void main(String[] args){
  int combat=0;
  var names=new HashSet<String>();var profiles=new HashSet<String>();
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++){
   boolean weapon=PactGearCatalog.weapon(f);
   if(weapon)combat++;
   for(int g=1;g<=12;g++){
    ck(PactGearCatalog.hasG(f,g)==(weapon&&g>=5),"G availability family="+f+" grade="+g);
    ck(PactGearCatalog.mana(f,g)==0,"G must be free");
    if(weapon&&g>=5){
     var a=PactGearCatalog.active(f,g);
     ck(a!=null&&a.range()>0&&a.targets()>0&&PactGearCatalog.cd(f,g)>=10,"valid active");
     ck(PactGearCatalog.power(f,g,0)>0,"positive G");
    }
   }
   if(weapon){var a=PactGearCatalog.active(f,12);ck(names.add(a.name()),"unique identity");ck(profiles.add(a.shape()+"/"+a.range()+"/"+a.targets()+"/"+a.powerWeight()+"/"+PactGearCatalog.cd(f,12)+"/"+PactGearCatalog.castPierce(f,12)+"/"+PactGearCatalog.castSlow(f,12)+"/"+PactGearCatalog.hits(f,12)),"unique mechanics "+f);}
  }
  ck(combat==30&&names.size()==30,"all 30 families");
  System.out.println("WEAPON IDENTITY 045 PASS "+combat);
 }
}

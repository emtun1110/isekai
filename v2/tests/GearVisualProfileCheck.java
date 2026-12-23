package vn.isekai;
import java.util.*;
final class GearVisualProfileCheck{
 static void check(boolean v,String m){if(!v)throw new AssertionError(m);}
 public static void main(String[] args){
  var models=PactGearVisualProfile.models();check(new HashSet<>(models).size()==models.size()&&models.size()>500,"all distinct rendered item models");
  for(int f=1;f<=46;f++)for(int g=1;g<=PactGearVisualProfile.maxGrade(f);g++){
   check((PactGearVisualProfile.model(f,g,0)!=null)==(g>=5||f>=35),"model grade identity");
   if(PactGearVisualProfile.bow(f)&&g>=5)check(!PactGearVisualProfile.model(f,g,0).equals(PactGearVisualProfile.model(f,g,3))&&PactGearVisualProfile.arrow(f,g)!=null,"bow drawn/arrow asset");
   if(PactGearVisualProfile.armor(f)&&g>=5)check(PactGearVisualProfile.armorTexture(f,g)!=null,"armor emissive asset");
   if(g>=5)for(int i=0;i<PactGearVisualProfile.slashPoints(g);i++){
    var pt=PactGearVisualProfile.slash(f,g,i,PactGearVisualProfile.slashPoints(g),.7);
    check(Math.abs(pt.x())<=2&&Math.abs(pt.z())<=2&&pt.y()<=2,"bounded slash");
   }
  }
  check(PactGearVisualProfile.trailPoints(4)==0&&PactGearVisualProfile.trailPoints(12)<=7,"bounded arrow trail");
  check(PactGearVisualProfile.draw(0)==0&&PactGearVisualProfile.draw(1)==1&&PactGearVisualProfile.draw(12)==2&&PactGearVisualProfile.draw(20)==3,"draw states");
  var id=UUID.randomUUID();PactGearArrowState.receive(id,12,12);check(PactGearArrowState.get(id)==null,"shield cannot mark projectile");
  PactGearArrowState.receive(id,7,7);check(PactGearArrowState.get(id).family()==7,"UUID-keyed projectile identity");
  for(int i=0;i<300;i++)PactGearArrowState.receive(UUID.randomUUID(),35,9);
  check(PactGearArrowState.marks.size()==256&&PactGearArrowState.get(id)==null,"bounded tracking cache");PactGearArrowState.clear();
  PactGearArrowState.impact(new PactGearArrowState.Impact(12,12,false,0,0,0,0));check(PactGearArrowState.nextImpact()==null,"not weapon FX");
  PactGearArrowState.impact(new PactGearArrowState.Impact(7,7,false,Double.NaN,0,0,0));check(PactGearArrowState.nextImpact()==null,"invalid position ignored");
  for(int i=0;i<50;i++)PactGearArrowState.impact(new PactGearArrowState.Impact(38,9,false,i,0,0,0));
  check(PactGearArrowState.impacts.size()==24&&PactGearArrowState.nextImpact().x()==26,"bounded visual event queue");PactGearArrowState.clear();
  System.out.println("GEAR VISUAL PROFILE PASS "+models.size()+" MODELS");
 }
}

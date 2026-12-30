package vn.isekai;
import java.util.*;
public final class StaffSpellCheck{
 static void ck(boolean yes,String s){if(!yes)throw new AssertionError(s);}
 static PactGearFxPlan.Cast cue(int kind,int f,int g,double distance){return new PactGearFxPlan.Cast(kind,1,"minecraft:overworld",f,g,false,0,80,0,0,distance,1.3,0);}
 public static void main(String[] args){
  int cases=0;var unique=new HashSet<Integer>();
  for(int f=1;f<=46;f++)for(int g=1;g<=12;g++){
   ck(PactStaffSpell.available(f,g)==PactGearVisualProfile.staff(f),"staff-only");
   if(!PactStaffSpell.available(f,g)){ck(!cue(PactGearFxPlan.STAFF_SECONDARY,f,g,3).valid(),"unrelated cue rejected");continue;}
   var profile=PactStaffSpell.profile(f);
   var prim=PactStaffSpell.primary(f);var ult=PactStaffSpell.ultimate(f);ck(profile.mana()>0&&profile.ticks()>=180&&prim.mana()>0&&prim.ticks()>=16&&PactStaffSpell.secondaryCast(f)>=40&&ult.cast()>=36&&PactGearCatalog.mana(f,g)==0&&ult.cooldown()>=38&&profile.targets()<=5&&profile.radius()<=3&&profile.power()<=2&&PactStaffSpell.recoveryTicks(f)>=prim.ticks(),"bounded secondary, free G and recovery");
   var primary=cue(PactGearFxPlan.NORMAL_LAUNCH,f,g,6);
   var secondary=cue(PactGearFxPlan.STAFF_SECONDARY,f,g,6);
   ck(primary.valid()&&secondary.valid()&&!cue(PactGearFxPlan.STAFF_SECONDARY,f,g,90).valid(),"exact finite range");
   ck(!cue(PactGearFxPlan.NORMAL_SWING,f,g,0).valid(),"not melee");
   var p=PactStaffFx.scene(primary,0,2);var q=PactStaffFx.scene(secondary,0,2);
   ck(q.parts().size()>p.parts().size()&&q.lifetime()>p.lifetime(),"stronger secondary silhouette");
   var a=PactCinematicGearFx.frame(p,3,0,128);var b=PactCinematicGearFx.frame(q,7,0,288);
   ck(!a.isEmpty()&&!b.isEmpty()&&b.size()<=288,"bounded staged meshes");
   for(var quad:b)for(var v:List.of(quad.a(),quad.b(),quad.c(),quad.d()))
    ck(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z())&&v.alpha()>=0&&v.alpha()<=1,"finite vertices");
   if(g==12)ck(unique.add(b.hashCode()),"distinct staff geometry and color");
   ck(PactCinematicGearFx.frame(q,q.lifetime(),0,288).isEmpty()&&PactStaffFx.scene(secondary,2,2).parts().isEmpty(),"expiry/minimal");
   ck(PactStaffFx.points(secondary).size()==18,"bounded fallback");
   cases++;
  }
  ck(cases==60&&unique.size()==5,"all five staff families");
  for(int f:new int[]{8,9,19,40,41}){var u=PactStaffSpell.ultimate(f);float power=0;for(int i=0;i<u.targets();i++)power+=PactStaffSpell.ultimateWeight(f,i,0);ck(power>0&&power<=2.1f&&Math.abs(PactStaffSpell.ultimateWeight(f,0,u.radius())-PactStaffSpell.ultimateWeight(f,0,0)*.5f)<.001&&PactStaffSpell.ultimateWeight(f,u.targets(),0)==0,"bounded ultimate AoE with center falloff");}
  ck(!PactStaffSpell.ready(1,2L)&&PactStaffSpell.ready(2,2L)&&PactStaffSpell.ready(1,null),"deadline");
  System.out.println("STAFF SPELL PURE PASS "+cases+" family/grade cases; spell-only inputs, distinct timed FX, limits, expiry, cooldown.");
 }
}

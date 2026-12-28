package vn.isekai;
import java.util.*;
class SkillGlyphCheck {
 public static void main(String[] args){
  Set<String> masks=new HashSet<>(); int checked=0;
  for(int k=0;k<32;k++)for(int s=0;s<5;s++){
   var sk=PactCareerFxPlan.skill(k,s);
   int[] shape=SkillGlyphRaster.pattern(k,s);
   if(shape.length!=12||Arrays.stream(shape).anyMatch(v->v<0||v>4095)||Arrays.stream(shape).map(Integer::bitCount).sum()<10||!masks.add(Arrays.toString(shape)))throw new AssertionError(k+":"+s+":"+sk.name());
   if(!Arrays.equals(shape,SkillGlyphRaster.pattern(k,s)))throw new AssertionError("unstable"); checked++;
  }
  if(checked!=160)throw new AssertionError(checked);
  masks.clear();int count=0;
  for(int f=1;f<64;f++){int[] shape=SkillGlyphRaster.weaponPattern(f);if(shape==null)continue;if(!masks.add(Arrays.toString(shape)))throw new AssertionError("weapon "+f);count++;}
  if(count<10)throw new AssertionError("missing weapon skills");
  System.out.println("160 distinct skill silhouettes and "+count+" weapon powers PASS");
 }
}

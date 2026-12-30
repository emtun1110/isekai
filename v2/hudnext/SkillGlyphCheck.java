package vn.isekai;
import java.util.*;
class SkillGlyphCheck {
 public static void main(String[] args){
  Set<String> masks=new HashSet<>(); int checked=0,minDistance=144,minCore=100;
  var prior=new java.util.ArrayList<int[]>();
  for(int k=0;k<32;k++)for(int s=0;s<5;s++){
   var sk=PactCareerFxPlan.skill(k,s);
   int[] shape=SkillGlyphRaster.pattern(k,s);
   if(shape.length!=12||Arrays.stream(shape).anyMatch(v->v<0||v>4095)||Arrays.stream(shape).map(Integer::bitCount).sum()<10||!masks.add(Arrays.toString(shape)))throw new AssertionError(k+":"+s+":"+sk.name());
   if(!Arrays.equals(shape,SkillGlyphRaster.pattern(k,s)))throw new AssertionError("unstable");
   int id=k*5+s;
   if(!SkillGlyphArt045.NAMES[id].equals(sk.name())||SkillGlyphRaster.resolve("—",sk.name())!=id||
       SkillGlyphRaster.resolve("—",sk.name()+" • Bậc 4/10")!=id||
       SkillGlyphRaster.resolve("—",sk.name()+" • Khóa Lv150")!=id)
    throw new AssertionError("canonical HUD/menu resolution "+sk.name());
   int[] highlight=SkillGlyphRaster.highlight(k,s);
   int count=0;
   for(int y=0;y<12;y++){if((highlight[y]&~shape[y])!=0)throw new AssertionError("highlight outside art");count+=Integer.bitCount(highlight[y]);}
   if(count<2||Arrays.stream(shape).map(Integer::bitCount).sum()<25)throw new AssertionError("weak silhouette "+sk.name());
   for(int[] other:prior){
    int distance=0,core=0;
    for(int y=0;y<12;y++){distance+=Integer.bitCount(shape[y]^other[y]);if(y>0&&y<11)core+=Integer.bitCount((shape[y]^other[y])&0x7fe);}
    minDistance=Math.min(minDistance,distance);minCore=Math.min(minCore,core);
    if(distance<20||core<12)throw new AssertionError("overly similar core not just rim bits: "+sk.name()+" distance="+distance+" core="+core);
   }
   prior.add(shape);checked++;
  }
  if(checked!=160||SkillGlyphRaster.resolve("Ảnh Bộ","Lướt lại • 30 MP")!=132||
   SkillGlyphRaster.resolve("Ảnh Bộ","Ẩn Thân")!=130||SkillGlyphRaster.resolve("—","unknown skill")!=-1)throw new AssertionError("alias / coverage "+checked);
  System.out.println("PROFESSION ICON MODEL PASS "+checked+" core silhouettes; minimum full distance="+minDistance+", inner 10x10 distance="+minCore);
  masks.clear();int count=0;
  for(int f=1;f<64;f++){int[] shape=SkillGlyphRaster.weaponPattern(f);if(shape==null)continue;if(!masks.add(Arrays.toString(shape)))throw new AssertionError("weapon "+f);count++;}
  if(count!=17&&count!=30)throw new AssertionError("unexpected active weapon catalogue "+count);
  var weaponShapes=new java.util.HashSet<String>();
  for(int f:SkillGlyphArt045.WEAPON_IDS){
   int[] shape=SkillGlyphArt045.weaponMask(f,false),hi=SkillGlyphArt045.weaponMask(f,true);
   if(shape==null||hi==null||!weaponShapes.add(Arrays.toString(shape)))throw new AssertionError("custom G duplicate "+f);
   for(int y=0;y<12;y++)if((hi[y]&~shape[y])!=0)throw new AssertionError("G accent outside shape "+f);
   if(PactGearCatalog.family(f).active()!=null&&!Arrays.equals(shape,SkillGlyphRaster.weaponPattern(f)))throw new AssertionError("G renderer uses old shape "+f);
  }
  if(weaponShapes.size()!=18)throw new AssertionError("expected 13 new families and five staff icons");
  System.out.println("WEAPON ICON MODEL PASS active="+count+" custom=18");
  System.out.println("160 distinct skill silhouettes and "+count+" weapon powers PASS");
 }
}

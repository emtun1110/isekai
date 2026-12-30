package vn.isekai;
import java.util.*;
/** One hand-authored, canonical pixel-art silhouette per profession move.
 * HUD names and menu IDs resolve to the same shape. Weapon glyphs are unchanged. */
final class SkillGlyphRaster {
 static final Map<String,Integer> names=new HashMap<>();
 static final Map<String,Integer> qualified=new HashMap<>();
 static final int[][] all=new int[160][],highlights=new int[160][],weaponArt=new int[64][],weaponLight=new int[64][];
 private static final String[][] motifs={
  {"..##....","..###...","...###..","....###.",".##..###","..#####.",".##.##..","##......"}, // sword HIT
  {"...###..",".##...##","##......","##...###",".##..###","..####..","....#...","...##..."}, // sweep
  {"......##",".....###","....###.","...###..","..###...",".###....","###.....","##......"}, // pierce
  {"....#...","...##...","...###..",".#.###..",".######.","###.###.",".##.##..","..###..."}, // fire
  {"...#....",".#.#.#..","..###...","###.####","..###...",".#.#.#..","...#....","......#."}, // burst
  {"#..#..#.",".#.#.#..","..###...","#######.","..###...",".#.#.#..","#..#..#.","...#...."}, // frost
  {"###...#.",".##..##.","..####..","..###...",".###....",".##..##.","#....##.","...##..."}, // shatter
  {"..####..",".######.","##.##.##","########",".######.","..#.#.#.","..#####.","........"}, // venom skull
  {"###.....",".###.##.","..#..##.","...##...","..####..","...##...",".......#",".....###"}, // corrode
  {"..####..",".######.",".##..##.",".######.","..####..","#...###.",".#...##.","..###..."}, // veil
  {".......#",".....###","....###.",".#####..","##.##...",".###....","..##....",".#......"}, // ambush
  {"...##...","....##..","######..","..###...","....##..","######..","..###...","...#...."}, // dash
  {"#######.","##...##.","##...##.","##.#.##.",".#####..","..###...","...#....","........"}, // ward
  {"...#....","...#....","..###...","..###...",".#.#.#..","#.###.#.","...#....","...#...."}, // taunt
  {"...##...","...##...","...##...","########","########","...##...","...##...","...##..."}, // heal
  {"...##...","..####..",".######.","########","###..###","##....##",".##..##.","..####.."}, // cleanse
  {"...##...","..###...",".###....","#####...","...#####","...###..","..###...","..##...."}, // haste
  {"##....##","###..###",".##..##.",".######.","..####..","...##...",".######.","########"}, // inspire
  {"##....##",".##..##.","..####..","########","...##...","...##...","..####..","...##..."}, // pull
  {"...##...","...##...","..####..","########","..####..",".##..##.","##....##","#......#"}, // push
  {"##....##",".##..##.","..####..","...##...","..####..","...##...","...##...","........"}, // weaken
  {"#######.","#.....#.","#..##.#.","#..##.#.","#..##.#.","#.....#.","#######.","..###..."}, // execute
  {"....#...","...###..","..#####.",".######.","########","########",".######.","..####.."}, // drain
  {"...##...","..####..",".######.","##....##","##....##","##....##","########","########"}, // resolve
  {"..####..",".#....#.","#..##..#","#.####.#","#.####.#","#..##..#",".#....#.","..####.."}, // mark
  {"#......#",".#....#.","..####..","..#..#..","..#..#..","..####..",".#....#.","#......#"}, // hunt
  {"....#...","...###..","#...#..#","##..#.##",".######.","...##...","...##...",".######."}, // root
  {"...##...","..####..",".##..##.","##....##","##....##",".##..##.","..####..","...##..."}, // focus
  {"##....##","###..###",".######.","##.##.##","########",".######.","..####..","..#..#.."}, // pet
  {".#...##.","###..##.",".#..##..","...##...","..##..#.",".##..###",".##...#.","...#...."}, // element
  {".##..##.","########","########",".######.","..####..","...##...","....#...","...#...."} // sacrifice
 };
 static {
  for(int k=0;k<32;k++)for(int s=0;s<5;s++){
   var skill=PactCareerFxPlan.skill(k,s); int id=k*5+s;
   names.merge(skill.name(),id,(a,b)->-1);
   qualified.put(kitName(k)+"\u0000"+skill.name(),id);
   if(!SkillGlyphArt045.NAMES[id].equals(skill.name()))throw new IllegalStateException("Profession icon catalogue mismatch "+k+":"+s);
   all[id]=SkillGlyphArt045.mask(id,false);
   highlights[id]=SkillGlyphArt045.mask(id,true);
  }
  for(int f:SkillGlyphArt045.WEAPON_IDS){weaponArt[f]=SkillGlyphArt045.weaponMask(f,false);weaponLight[f]=SkillGlyphArt045.weaponMask(f,true);}
 }
 private static String kitName(int k){return (k<6?PactJobSkills.kit(k+1,-1):k<24?PactJobSkills.kit((k-6)/3+1,k-6):PactJobSkills.journey(k-23)).name();}
 static int[] pattern(int kit,int slot){return all[kit*5+slot].clone();}
 static int[] highlight(int kit,int slot){return highlights[kit*5+slot].clone();}
 static int resolve(String role,String name){
  if(name==null||name.isBlank())return -1;
  if(name.startsWith("Lướt lại •"))name="Lướt màn đêm";
  Integer known=names.get(name);
  if(known!=null&&known>=0)return known;
  int suffix=name.indexOf(" • ");
  if(suffix>=0){
   name=name.substring(0,suffix);
   known=names.get(name);
   if(known!=null&&known>=0)return known;
  }
  return qualified.getOrDefault(role+"\u0000"+name,-1);
 }
 static int[] weaponPattern(int family){
  var weapon=PactGearCatalog.family(family);if(weapon==null||weapon.active()==null)return null;
  if(family>=0&&family<weaponArt.length&&weaponArt[family]!=null)return weaponArt[family].clone();
  int[] a=new int[12];String[] m=motifs[switch(weapon.active().shape()){case ARC->1;case FOCUS->24;case LINE->2;case RING->4;case SHIELD->12;case BURST->30;}];
  for(int r=0;r<8;r++)for(int c=0;c<8;c++)if(m[r].charAt(c)=='#')a[r+2]|=1<<(9-c);
  for(int bit=0;bit<6;bit++)if((family&(1<<bit))!=0)a[bit+2]|=2048;
  a[0]=0x408;a[11]=0x102;return a;
 }
}

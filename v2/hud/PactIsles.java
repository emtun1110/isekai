package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.state.BlockState;

/** Four chunks per destination. Never touch a site until all four pass inspection. */
final class PactIsles {
 static final String[] N=Pact.list("Linh Thảo|Nguyệt Quang|Hồ Ly|Long Cung|Bách Hoa|Vô Danh|Thiên Không");
 static final String[] THEME=Pact.list("moss_block|calcite|podzol|prismarine|grass_block|mossy_cobblestone|quartz_block");
 static final String[] MUSIC=Pact.list("music_disc.far|music_disc.chirp|music_disc.cat|music_disc.mall");
 static final int Z=-304;
 static int x(int id){return 16+id*64;}
 static BlockPos pos(int id,int dx,int dy,int dz){return new BlockPos(x(id)+dx,285+dy,Z+dz);}
 static int location(BlockPos p){
  int n=Math.floorDiv(p.m_123341_(),64);
  return n>=0&&n<12&&p.m_123341_()%64<32&&Math.abs(p.m_123343_()-Z+.5)<16&&p.m_123342_()>=274&&p.m_123342_()<=315?n:-1;
 }
 static int current(ServerPlayer p){return Retreat.here(p)?location(p.m_20183_()):-1;}
 static int state(PactBloom b,int id){return b.shared("port"+id);}
 static boolean here(ServerPlayer p){
  int i=current(p);if(i<0)return false;
  return state(new PactBloom(Pact.world(p),p.m_20148_().toString()),i)==9;
 }
 final int id;
 final Map<BlockPos,String> cells=new LinkedHashMap<>();
 PactIsles(int id){
  this.id=id;
  for(int a=-15;a<=15;a++)for(int z=-15;z<=15;z++){
   double r=Math.hypot(a,z);
   if(r>15+.55*Math.sin(3*a+z))continue;
   for(int y=-(int)(2+(15-r)*.49);y<0;y++)at(a,y,z,y==-1?"dirt":y<-5?"calcite":"stone");
   at(a,0,z,Math.abs(a)<=1||Math.abs(z)<=1?"spruce_planks":id>=7?"grass_block":THEME[id]);
   if(r>14&&a%4==0&&z%2==0)at(a,1,z,"pearlescent_froglight");
  }
  for(int d:new int[]{-1,1}){
   for(int k:new int[]{-1,1})tree(d*9,k*8);
   for(int k=-9;k<=9;k+=6){
    box(d*2,1,k,d*2,3,k,"dark_oak_fence");at(d*2,4,k,"shroomlight");
    at(d*2,5,k,"dark_prismarine_slab");
   }
  }
  if(id>=7){
   house(0,-6,0);box(5,1,2,10,1,2,"cherry_fence");at(6,1,3,"hay_block");
   for(int k=3;k<=8;k++)at(-4,1,k,"poppy");
   box(-11,1,5,-5,2,7,"glass");
   box(-10,1,6,-6,2,6,"water");
   box(6,1,9,10,1,9,"cherry_fence");box(9,1,3,9,3,3,"spruce_log");
   box(6,4,3,10,4,6,"dark_prismarine_slab");at(7,1,4,"target");
   return;
  }
  if(id==0||id==5){
   for(int a=-10;a<=-4;a+=2)for(int k=-5;k<=5;k+=2)box(a,1,k,a,3+Math.floorMod(k+a,4),k,"bamboo_block");
   house(6,-6,id==0?1:2);
  }
  if(id==1||id==5){
   // Walk down into a lit gallery; the last section is under the plaza.
   for(int k=0;k<9;k++){
    int depth=Math.min(4,k+1);
    for(int a=-1;a<=1;a++){
     for(int y=-depth+1;y<=Math.min(0,3-depth);y++)cells.remove(pos(id,a,y,6-k));
     at(a,-depth,6-k,"polished_deepslate");
    }
    at(2,1-depth,6-k,k%3==0?"sea_lantern":"amethyst_block");
   }
   box(-1,-3,-3,1,-1,-3,"amethyst_block");
  }
  if(id==2||id==4){
   for(int a=-7;a<=7;a++)for(int k=-6;k<=6;k++)if(Math.abs(k)>1&&Math.abs(a)>2)
    at(a,1,k,id==2?"flowering_azalea":(a+k)%2==0?"allium":"pink_tulip");
   box(-3,4,-5,3,4,-5,"mangrove_planks");
   for(int d:new int[]{-1,1})box(3*d,1,-5,3*d,4,-5,"red_nether_bricks");
  }
  if(id==3||id==0){
   for(int a=3;a<=9;a++)for(int k=3;k<=7;k++){
    at(a,0,k,"water");at(a,-1,k,id==0?"sea_lantern":(a+k)%3==0?"sea_lantern":"prismarine");
   }
  }
  if(id==6)house(0,-6,2);
 }
 void at(int a,int h,int z,String s){
  var q=pos(id,a,h,z);if(location(q)!=id)throw new IllegalArgumentException(q.toString());cells.put(q,s);
 }
 void box(int a,int y,int z,int r,int t,int b,String name){
  for(int h=y;h<=t;h++)for(int i=a;i<=r;i++)for(int j=z;j<=b;j++)at(i,h,j,name);
 }
 void tree(int a,int z){
  box(a,1,z,a,5,z,"cherry_log");
  for(int i=-3;i<=3;i++)for(int k=-3;k<=3;k++)for(int h=-1;h<=2;h++)
   if(i*i+k*k+h*h*3<=12&&(i!=0||k!=0||h>0))at(a+i,5+h,z+k,"cherry_leaves");
 }
 void house(int a,int z,int tier){
  box(a-4,0,z-3,a+4,0,z+3,"cherry_planks");
  for(int k:new int[]{-1,1}){
   box(a+k*4,1,z-3,a+k*4,3,z+3,"birch_planks");
   box(a+k*4,2,z-1,a+k*4,2,z+1,"white_stained_glass");
   for(int j:new int[]{-1,1})box(a+4*k,1,z+3*j,a+4*k,4,z+3*j,"stripped_dark_oak_log");
   at(a+3*k,3,z+3,"ochre_froglight");
  }
  box(a-3,1,z-3,a+3,3,z-3,"stripped_birch_log");
  for(int k=0;k<4;k++)box(a-5+k,4+k,z-4+k,a+5-k,4+k,z+4-k,k==1?"mangrove_planks":"deepslate_tiles");
  at(a-2,1,z-1,"bookshelf");at(a+2,1,z-1,id==0?"loom":"crafting_table");
  if(tier>0){box(a-2,8,z,a+2,8,z,"dark_prismarine");box(a-2,1,z+1,a+2,1,z+1,"spruce_slab");}
  if(tier>1){box(a-2,9,z-1,a+2,10,z+1,"stripped_mangrove_log");box(a-3,11,z-2,a+3,11,z+2,"dark_prismarine");at(a,12,z,"gold_block");}
 }
 static boolean clear(ServerLevel l,int id,int k){
  int a0=(k%2)*16-16,z0=(k/2)*16-16;
  for(int a=a0;a<a0+16;a++)for(int z=z0;z<z0+16;z++)for(int h=-11;h<=30;h++){
   var q=pos(id,a,h,z);
   if(!l.m_6857_().m_61937_(q)||!l.m_8055_(q).m_60795_())return false;
  }
  return true;
 }
 boolean install(ServerLevel l,int k){
  Map<BlockPos,BlockState> chunk=new LinkedHashMap<>();
  for(var e:cells.entrySet()){
   var q=e.getKey();
   if((q.m_123341_()>=x(id)?1:0)+(q.m_123343_()>=Z?2:0)!=k)continue;
   var next=Island.block(e.getValue());
   if(next.m_60795_()||!l.m_8055_(q).m_60795_())return false;
   chunk.put(q,next);
  }
  for(var e:chunk.entrySet())if(!l.m_7731_(e.getKey(),e.getValue(),2))return false;
  return true;
 }
 // Legacy template and grove are generated separately. Their overlap places original
 // vegetation inside the three-wide south lane to the bazaar, not on its guardrails.
 private record Brush(BlockPos pos,String block,boolean template){
  Brush(int x,int z,String block,boolean template){this(new BlockPos(x,286,z),block,template);}
 }
 private static final Brush[] APPROACH={
  new Brush(1,21,"flowering_azalea_leaves",true),
  new Brush(-1,25,"flowering_azalea",false),new Brush(0,25,"azalea",false),
  new Brush(1,26,"flowering_azalea",false),new Brush(0,27,"azalea",false)
 };
 private static final String APPROACH_DONE="bazaarApproach1";
 static boolean tidyApproach(ServerLevel l,PactBloom b,net.minecraft.nbt.CompoundTag grove){
  if(b.shared(APPROACH_DONE)!=0)return true;
  var stamp=new BlockPos(0,285,32);
  if(!"isekai:maydao".equals(Isekai.dim(l))||!l.m_46749_(stamp)||!Island.built(l)||
     Realm.get(grove,"c-1_1")==0||Realm.get(grove,"c0_1")==0)return false;
  // Retry after this area loads, never force a chunk or clean an ongoing build.
  for(var brush:APPROACH)if(!l.m_46749_(brush.pos())||!l.m_6857_().m_61937_(brush.pos()))return false;
  boolean done=true;
  for(var brush:APPROACH){
   var q=brush.pos();var current=l.m_8055_(q);
   var floor=l.m_8055_(q.m_7495_());
   boolean lane=floor.m_60713_(Island.block(brush.template()?"grass_block":"smooth_quartz").m_60734_())||
      !brush.template()&&floor.m_60713_(Island.block("pearlescent_froglight").m_60734_());
   if(!lane||!l.m_8055_(q.m_7494_()).m_60795_()||
      !current.m_60713_(Island.block(brush.block()).m_60734_()))continue;
   if(brush.template()&&!current.m_61143_(net.minecraft.world.level.block.LeavesBlock.f_54419_))continue;
   if(!l.m_7731_(q,Island.block("air"),2))done=false;
  }
  if(done)Realm.put(b.w,APPROACH_DONE,1);
  return done;
 }
 static void step(ServerLevel l,PactBloom b){
  if(b.shared(APPROACH_DONE)==0)tidyApproach(l,b,Realm.of(l.m_7654_()).root.m_128469_("mdGrove110"));
  int i=b.shared("building8")-1;if(i<0||i>=12)return;
  int k=state(b,i);
  boolean ok=k>=1&&k<=8&&(k<=4?clear(l,i,k-1):new PactIsles(i).install(l,k-5));
  Realm.put(b.w,"port"+i,ok?k+1:10);
  if(k>=8||!ok)Realm.put(b.w,"building8",0);
 }
 static String trip(ServerPlayer p,PactBloom b,int id){
  if(id<0||id>=12)return "Chưa có quyền vào nhà";
  if(id>=7&&id!=6+b.g("plot8"))return PactMayaAccess.sail(p,b,id);
  int k=state(b,id);
  if(k==10&&b.shared("building8")==0)k=0;
  if(k==0&&b.shared("building8")==0){
   Realm.put(b.w,"building8",id+1);Realm.put(b.w,"port"+id,1);
   return "Đang dựng đảo • bấm lại sau 4 giây";
  }
  if(k!=9)return "Đang chuẩn bị • thử lại sau";
  return sail(p,b,x(id),Z+10);
 }
 static String sail(ServerPlayer p,PactBloom b,int x,int z){
  var l=p.m_284548_();
  if(!p.m_20096_()||p.m_20160_()||Isekai.val(p,"battle")>0||Isekai.val(p,"inside")!=0||Isekai.val(p,"transit")>0||!Retreat.safe(l,x,286,z))return "Cần đứng vững và hết giao tranh";
  p.m_8999_(l,x+.5,286,z+.5,180,0);return "Đã cập bến";
 }
 static String home(ServerPlayer p,PactBloom b){
  if(b.shared("vale")==33&&Retreat.safe(p.m_284548_(),0,286,-86))return sail(p,b,0,-86);
  for(int z:new int[]{32,8,0})if(Retreat.safe(p.m_284548_(),0,286,z))return sail(p,b,0,z);
  return "Bến đang bị chắn";
 }
 static boolean improve(ServerLevel l,int id,int tier){
  var old=new PactIsles(id);var next=new PactIsles(id);
  old.house(0,-6,tier);next.house(0,-6,tier+1);
  var diff=new LinkedHashMap<BlockPos,String>();
  next.cells.forEach((q,v)->{if(!v.equals(old.cells.get(q)))diff.put(q,v);});
  if(id<7||id>11||tier<0||tier>1||diff.isEmpty())return false;
  var original=new LinkedHashMap<BlockPos,BlockState>();
  var wanted=new LinkedHashMap<BlockPos,BlockState>();
  for(var e:diff.entrySet()){
   var q=e.getKey();
   if(!editable(l,q))return false;
   var state=l.m_8055_(q);var replacement=Island.block(e.getValue());
   if(!state.m_60795_()||replacement.m_60795_())return false;
   original.put(q,state);wanted.put(q,replacement);
  }
  return writeChecked(l,original,wanted);
 }
 private static boolean editable(ServerLevel l,BlockPos q){
  return l.m_46805_(q)&&l.m_6857_().m_61937_(q)&&l.m_7702_(q)==null;
 }
 // No charge until the entire footprint reads back correctly. Never overwrite a concurrent edit.
 private static boolean writeChecked(ServerLevel l,Map<BlockPos,BlockState> before,Map<BlockPos,BlockState> after){
  var attempted=new ArrayList<BlockPos>();
  try{
   for(var e:after.entrySet()){
    var q=e.getKey();
    if(!editable(l,q)||!l.m_8055_(q).equals(before.get(q)))throw new IllegalStateException();
    attempted.add(q);
    if(!l.m_7731_(q,e.getValue(),2)||!l.m_8055_(q).equals(e.getValue()))throw new IllegalStateException();
   }
   for(var q:attempted)if(!editable(l,q)||!l.m_8055_(q).equals(after.get(q)))throw new IllegalStateException();
   return true;
  }catch(RuntimeException failure){
   Collections.reverse(attempted);
   boolean restored=true;
   for(var q:attempted)try{
    if(!editable(l,q)){restored=false;continue;}
    var now=l.m_8055_(q);
    if(now.equals(before.get(q)))continue;
    if(!now.equals(after.get(q))||!l.m_7731_(q,before.get(q),2)||!l.m_8055_(q).equals(before.get(q)))restored=false;
   }catch(RuntimeException skipped){restored=false;}
   if(!restored)System.err.println("[ISEKAI] House edit incomplete; inspect plot before retry. No materials charged.");
   return false;
  }
 }
 private static final int[] DX={4,2,-5,-2,2,0,3},DZ={4,-6,4,-6,-8,-8,-6};
 static BlockPos decorPos(int id,int j){return pos(id,DX[j],1,DZ[j]);}
 static boolean decorate(ServerLevel l,int id,int j,boolean recorded){
  if(id<7||id>11||j<0||j>=DX.length)return false;
  var pos=decorPos(id,j);
  if(!editable(l,pos))return false;
  var kind=Island.block(Pact.list("lantern|smithing_table|flowering_azalea|spruce_stairs|bookshelf|bamboo_mosaic_slab|lantern")[j]);
  var old=l.m_8055_(pos);
  if(kind.m_60795_()||(recorded?!old.equals(kind):!old.m_60795_()))return false;
  return writeChecked(l,Map.of(pos,old),Map.of(pos,recorded?Island.block("air"):kind));
 }
 static void exhibit(ServerPlayer p,PactBloom b,Set<String> keep,int ticks){
  int id=current(p);if(id<0)return;
  var l=p.m_284548_();
  int cx=x(id),cz=Z-PactVale.Z;
  if(id==2)PactEstate.actor(keep,l,"fox8","fox","Hồ ly • Rừng linh",cx+5+Math.sin(ticks*.035),cz+8.5);
  if(id==3){
   for(int k=0;k<3;k++){
    var m=PactEstate.actor(keep,l,"koi"+k,"tropical_fish","Koi "+(k+1),cx+5+k+Math.cos(ticks*.04+k),cz+5+Math.sin(ticks*.04+k));
    if(m!=null)m.m_6034_(m.m_20185_(),285.15,m.m_20189_());
   }
  }
  if(id>=7&&b.g("plot8")+6==id){
   for(int k=0;k<3;k++){
    int fish=b.g("tank"+k)-1;if(fish<0)continue;
    var m=PactEstate.actor(keep,l,"tank"+id+"-"+k+"-"+fish,fish%3==0?"salmon":fish%3==1?"cod":"tropical_fish",PactHarbor.FISH[fish],cx-9.5+2*k+.3*Math.cos(ticks*.04),cz+6.5);
    if(m!=null)m.m_6034_(m.m_20185_(),286.3,m.m_20189_());
   }
   if(b.g("free")==1){
    int t=b.g("pickPet")%14;
    if(!PactHarbor.away(b,t))PactEstate.actor(keep,l,"yard"+id+"-"+t,PactEstate.TYPES[t],Menagerie.PET[t],cx+7.5+1.5*Math.sin(ticks*.03),cz+6.5+1.5*Math.cos(ticks*.03));
   }
  }
  if(id==5&&Math.floorMod(Cycle.day(),7)%2==0)
   PactEstate.actor(keep,l,"caravan","wandering_trader","Thương đoàn • "+PactHarbor.SEASONS[PactHarbor.season(Cycle.day())],cx+6.5,cz-3.5);
 }
 static void ambient(ServerPlayer p,PactBloom b){
  int pet=b.g("pickPet")%14;if(b.g("path11"+pet)==1&&!PactHarbor.away(b,pet)&&PactHarbor.hunger(b,pet,PactHarbor.now())>=30)for(int f=0;f<3;f++)if(b.g("seed"+f)>0&&b.g("water"+f)==0)b.put("water"+f,1);
  if(b.g("auto8")>0)for(int f=0;f<3;f++)PactHarbor.harvest(b,f,PactHarbor.now(),PactBloom.rng.nextInt(1000));
  int id=current(p);if(id<0)return;
  int s=PactHarbor.season(Cycle.day());
  if(b.time()%30==1){
   String[] blossoms=Pact.list("pink_wool|lime_wool|orange_wool|white_wool");
   for(int a:new int[]{-9,9})for(int z:new int[]{-8,8})for(int dx=-1;dx<=1;dx++){
    var q=pos(id,a+dx,7,z);var l=p.m_284548_();var old=l.m_8055_(q);
    if(old.m_60734_()==Island.block("cherry_leaves").m_60734_()||Arrays.stream(blossoms).anyMatch(n->old==Island.block(n)))l.m_7731_(q,Island.block(blossoms[s]),2);
   }
   Isekai.cmd(p,"playsound minecraft:"+Pact.list("block.bamboo.hit|block.amethyst_block.chime|entity.fox.ambient|ambient.underwater.enter|block.azalea_leaves.step|block.note_block.flute|block.beacon.ambient")[Math.min(6,id)]+" ambient @s ~ ~ ~ 0.25");
  }
  if(b.time()%4==0){
   String fx=Pact.list("cherry_leaves|firework|falling_honey|snowflake")[s];
   Isekai.cmd(p,"particle minecraft:"+fx+" ~ ~4 ~ 6 2 6 0.04 24 normal @s");
   if(id==0)Isekai.cmd(p,"particle minecraft:cloud "+(x(id)+6)+" 286  "+(Z+5)+" 2 0.5 1 0.01 12 normal @s");
  }
  if(b.g("sound8")!=1&&b.g("tune8")<=b.time()){
   Isekai.cmd(p,"playsound minecraft:"+MUSIC[s]+" music @s ~ ~ ~ 0.25");
   b.put("tune8",b.time()+210);
  }
  if(b.time()%20==0&&id==0&&PactBloom.near(p,x(id)+6,Z+5))Isekai.fx(p,"regeneration",5,0);
 }
}

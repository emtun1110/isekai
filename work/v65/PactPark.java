package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.Pact.*;
import net.minecraft.world.level.ChunkPos;
import static vn.isekai.Star.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactPark {
 static final int Y=279;
 static final TicketType<Long> ticket=TicketType.m_9462_("pact_build",Long::compare);
 final List<ChunkPos> held=new ArrayList<>();
 boolean waiting,requested;
 int timeout;
 void hold(){
  int x=cx(slot)>>4;timeout=sec+90;
  for(int i=x-2;i<=x+1;i++)for(int j=-1;j<=2;j++){
   ChunkPos c=new ChunkPos(i,j);held.add(c);l.m_7726_().m_8387_(ticket,c,0,0L);
  }
 }
 void release(){for(var c:held)l.m_7726_().m_8438_(ticket,c,0,0L);held.clear();}
 static void shutdown(){for(var b:pending.values())b.release();pending.clear();}
 @SubscribeEvent public static void stopping(ServerStoppingEvent e){
  for(var g:new ArrayList<>(play.values()))g.end(null);
  shutdown();
 }
 static final Map<Integer,PactPark> pending=new LinkedHashMap<>();
 static final Map<Integer,Game> play=new HashMap<>();
 static final Set<Integer> occupied=new HashSet<>();
 static int cx(int i){return 1040+i*64;}
 static int index(int x){return Math.floorDiv(x-1040+32,64);}
 static BlockPos at(int slot,int x,int y,int z){return new BlockPos(cx(slot)+x,Y+y,16+z);}
 static final int[][] route={{-9,-9},{-6,-9},{-3,-9},{0,-9},{3,-9},{6,-9},{9,-9},{9,-6},{9,-3},{9,0},{9,3},{9,6},{9,9},{6,9},{3,9},{0,9},{-3,9},{-6,9},{-9,9},{-9,6},{-9,3},{-9,0},{-9,-3},{-9,-6}};
 final int slot;
 final ServerLevel l;final Pact db;final UUID owner;
 final LinkedHashMap<BlockPos,String> plan=new LinkedHashMap<>();
 final ArrayDeque<Map.Entry<BlockPos,String>> queue=new ArrayDeque<>();
 PactPark(ServerPlayer p,int slot,ServerLevel level){
  this.slot=slot;l=level;owner=id(p);db=db(p);
 }
 void tile(int x,int y,int z,String material){plan.put(at(slot,x,y,z),material);}
 void house(int x,int z,int k,int tier){
  String[] roof=list("prismarine_bricks|polished_blackstone|blue_terracotta|red_terracotta|moss_block|spruce_planks|gold_block|purpur_block");
  String[] station=list("lectern|anvil|bookshelf|smoker|flowering_azalea|hay_block|gold_block|lodestone");
  for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
   tile(x+i,0,z+j,"spruce_planks");
   if(Math.abs(i)==2&&Math.abs(j)==2)for(int y=1;y<=3;y++)tile(x+i,y,z+j,"stripped_spruce_log");
   tile(x+i,4,z+j,roof[k]);
   if(Math.abs(i)<2&&Math.abs(j)<2)tile(x+i,5,z+j,"dark_oak_planks");
  }
  tile(x,1,z,station[k]);tile(x,3,z,"sea_lantern");
  for(int n=0;n<tier;n++)tile(x-1+n,6,z,"sea_lantern");
 }
 void design(CompoundTag guild){
  if(!occupied.contains(slot)){
   for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
    int d=Math.max(Math.abs(x),Math.abs(z));
    String mat=d==15?"polished_deepslate":d==12||Math.abs(x)<=1||Math.abs(z)<=1?"smooth_sandstone":"moss_block";
    if(slot==6&&d<=11){mat="cyan_stained_glass";tile(x,-2,z,"smooth_quartz");if(d==11)tile(x,-1,z,"smooth_quartz");}
    tile(x,0,z,mat);
    if(d==15){tile(x,1,z,"stone_bricks");tile(x,2,z,"glass");}
    if(d==14&&(x+z)%6==0)tile(x,0,z,"sea_lantern");
   }
   if(slot==5)for(int b=-8;b<=8;b++)tile(b,1,-10,"target");
   if(slot==1)for(int i=-10;i<=10;i+=5)for(int j=-10;j<=10;j+=5){
    if(Math.abs(i)+Math.abs(j)<5)continue;
    for(int y=1;y<=3;y++)for(int b=0;b<3;b++)tile(i+b-1,y,j,y==3?"green_wool":"bricks");
   }
   if(slot==2)for(int i=-9;i<=9;i++)for(int j=-9;j<=4;j++){
    tile(i,-2,j,"prismarine");boolean rim=Math.abs(i)==9||j==-9||j==4;
    tile(i,-1,j,rim?"prismarine":"water");tile(i,0,j,rim?"sea_lantern":"water");}
   if(slot==3)for(int i=0;i<route.length;i++){
    int[] b=route[i];for(int x=0;x<2;x++)for(int z=0;z<2;z++)tile(b[0]+x,1+i/2,b[1]+z,i%6==5?"gold_block":"prismarine_bricks");}
   if(slot==0)for(int[] b:new int[][]{{12,0},{0,12},{-12,0},{0,-12}}){
    for(int k=-3;k<=3;k++)for(int h=1;h<=5;h++)if(Math.abs(k)==3||h==5)tile(b[0]==0?k:b[0],h,b[1]==0?k:b[1],h==5?"sea_lantern":"quartz_pillar");}
   if(slot==8)for(int[] b:route)tile(b[0],1,b[1],"chiseled_stone_bricks");
   if(slot==9)for(int i=-10;i<=10;i+=4){tile(i,1,5,"crafting_table");tile(i,1,-5,"crafting_table");}
   if(slot==7||slot==10)house(0,-7,0,2);
   if(slot==10)for(int i=0;i<6;i++)tile(-10+i*4,1,4,"chiseled_bookshelf");
  }
  if(slot==6&&occupied.contains(slot))for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)tile(x,0,z,"cyan_stained_glass");
  if(slot>=16)PactHall.build(this,guild);
  if(slot>=16)for(int k=0;k<8;k++){
   int tier=guild.m_128451_("b"+k);
   if(k==0||tier>0){double a=k*Math.PI/4;house((int)Math.round(10*Math.sin(a)),(int)Math.round(-10*Math.cos(a)),k,tier);}
  }
 }
 // Bound the initial 31 x 31 x 16 clearance scan as well as block placement.
 int scan;
 Iterator<Map.Entry<BlockPos,String>> entries;
 int prepare(){
  long deadline=System.nanoTime()+1000000L;
  if(!occupied.contains(slot)&&!db.root.m_128471_("building"+slot)){
   for(int budget=512;scan<31*31*16;scan++){
    if(--budget==0||System.nanoTime()>=deadline)return 0;
    if(!l.m_46859_(at(slot,scan/496-15,scan%16-2,scan/16%31-15)))return -1;
   }
  }
  if(entries==null)entries=plan.entrySet().iterator();
  while(entries.hasNext()){
   if(System.nanoTime()>=deadline)return 0;
   var en=entries.next();
   if(!l.m_6857_().m_61937_(en.getKey()))return -1;
   if(l.m_46859_(en.getKey()))queue.add(en);
  }
  return 1;
 }
 static void buildTick(){
  if(pending.isEmpty()||busy&&tick%4!=0)return;
  var it=pending.values().iterator();var b=it.next();
  if(b.waiting){
   if(!b.requested){b.hold();b.requested=true;return;}
   if(sec>b.timeout){b.release();it.remove();if(find(b.owner)!=null)say(find(b.owner),"Tải sân quá lâu, hãy thử lại.");return;}
   for(var c:b.held)if(b.l.m_7726_().m_7131_(c.f_45578_,c.f_45579_)==null)return;
   int state=b.prepare();if(state==0)return;
   if(state<0){b.release();it.remove();if(find(b.owner)!=null)say(find(b.owner),"Có công trình sẵn, giữ nguyên khu vực.");return;}
   b.db.root.m_128379_("building"+b.slot,true);b.db.m_77762_();b.waiting=false;
  }
  long deadline=System.nanoTime()+2000000L;for(int i=0;i<70&&!b.queue.isEmpty()&&System.nanoTime()<deadline;i++){
   var entry=b.queue.remove();var pos=entry.getKey();
   if(b.l.m_46859_(pos))b.l.m_7731_(pos,Island.block(entry.getValue()),2);
  }
  if(!b.queue.isEmpty())return;
  b.db.root.m_128473_("building"+b.slot);occupied.add(b.slot);b.db.root.m_128379_("park"+b.slot,true);b.db.m_77762_();it.remove();
  var p=find(b.owner);
  if(p!=null&&p.m_284548_()==b.l&&idle(p)&&(b.slot<16||group(p,true).m_128451_("site")==b.slot))land(p,b.slot);
  b.release();
 }
 static void land(ServerPlayer p,int i){
  if(!idle(p)||p.m_20159_()||p.m_20160_()||!Retreat.here(p))return;
  int z=i==2?24:i==6?29:16;int x=cx(i);
  if(!Retreat.safe(p.m_284548_(),x,Y+1,z)){say(p,"Điểm đáp bị chặn.");return;}
  if(n(p,"parkBack")==0&&Retreat.safe(p.m_284548_(),p.m_146903_(),p.m_146904_(),p.m_146907_())){
   set(p,"parkBack",1);set(p,"px",p.m_146903_());set(p,"py",p.m_146904_());set(p,"pz",p.m_146907_());}
  p.m_8999_(p.m_284548_(),x+.5,Y+1,z+.5,180,0);
  if(i==10)PactField.welcome(p);
  say(p,(i<10?minis[i]+" • /khue choi "+(i+1):i==10?"Hội quán • J nhận nhiệm vụ":"Nhà hội • G quản lý")+" • /khue vesanh");
 }
 static void back(ServerPlayer p){
  if(!idle(p)||!Retreat.here(p)||n(p,"parkBack")==0)return;
  int x=n(p,"px"),y=n(p,"py"),z=n(p,"pz");
  if(Retreat.safe(p.m_284548_(),x,y,z))p.m_8999_(p.m_284548_(),x+.5,y,z+.5,0,0);
  else Island.travel(p);
  set(p,"parkBack",0);
 }
 static void visit(ServerPlayer p,int i){
  if(!idle(p)||i<0||i>11||p.m_20159_()||p.m_20160_())return;
  if(!Retreat.here(p)){say(p,"Vào Mây Đào bằng Alt + V trước.");return;}
  var a=group(p,true);
  if(i==11){
   if(team(p,true).isEmpty()){say(p,"Hãy gia nhập bang.");return;}
   i=a.m_128451_("site");
   if(i==0){if(!leader(p,true)){say(p,"Bang chủ cần mở nhà hội trước.");return;}
    var w=world(p);i=16+w.m_128451_("sites");if(i>5000)return;
    w.m_128405_("sites",i-15);a.m_128405_("site",i);}
  }
  if(pending.containsKey(i)||play.containsKey(i)){say(p,"Sân đang bận.");return;}
  if(db(p).root.m_128471_("park"+i))occupied.add(i);
  if(pending.values().stream().anyMatch(o->o.owner.equals(id(p)))){say(p,"Đang chuẩn bị đảo trước.");return;}
  if(occupied.contains(i)&&i<11&&i!=6&&p.m_284548_().m_7726_().m_7131_(cx(i)>>4,1)!=null){land(p,i);return;}
  var b=new PactPark(p,i,p.m_284548_());b.design(a);
  b.waiting=true;
  pending.put(i,b);say(p,"Đang dựng đảo • chờ tại Mây Đào.");
 }
 static boolean protectedAt(ServerLevel l,BlockPos b){
  int i=index(b.m_123341_());
  return (occupied.contains(i)||pending.containsKey(i))&&Math.abs(b.m_123341_()-cx(i))<=15&&Math.abs(b.m_123343_()-16)<=15&&b.m_123342_()>=Y-2&&b.m_123342_()<=Y+15&&Retreat.LAND.equals(Isekai.dim(l));
 }
 @SubscribeEvent public static void load(ServerStartedEvent e){
  Pact w=e.getServer().m_129783_().m_8895_().m_164861_(t->new Pact(t.m_128469_("pact")),()->new Pact(new CompoundTag()),"isekai_pact6");
  for(String k:w.root.m_128431_())if(k.startsWith("park")&&w.root.m_128471_(k))occupied.add(num(k.substring(4)));
 }
 @SubscribeEvent public static void breaking(BlockEvent.BreakEvent e){if(e.getLevel() instanceof ServerLevel l&&protectedAt(l,e.getPos()))e.setCanceled(true);}
 @SubscribeEvent public static void placing(BlockEvent.EntityPlaceEvent e){if(e.getLevel() instanceof ServerLevel l&&protectedAt(l,e.getPos()))e.setCanceled(true);}
 @SubscribeEvent public static void blast(ExplosionEvent.Detonate e){if(e.getLevel() instanceof ServerLevel l)e.getAffectedBlocks().removeIf(b->protectedAt(l,b));}
}

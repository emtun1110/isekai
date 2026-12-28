package vn.isekai;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** One director, called by the existing Wild tick. No chunk generation/block mutations. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWorldDirector {
 static final String EVENT="ikWorldEvent0334",DIFFICULTY="ikWorldDifficulty0334",TRADER="ikWorldTrader0334";
 static final Set<String> NATURAL=Set.of("grass_block","sand","red_sand","dirt","podzol","coarse_dirt","snow_block","stone","mud","gravel","mycelium","moss_block","terracotta","white_terracotta","orange_terracotta");
 static final ArrayDeque<Path> pendingHomes=new ArrayDeque<>();
 static boolean homeScanOk;
 @SubscribeEvent public static void start(ServerStartedEvent event){
  pendingHomes.clear();homeScanOk=true;
  var server=event.getServer();Path players=server.m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).resolve("playerdata");
  if(!Files.isDirectory(players))return;
  try(var files=Files.list(players)){
   var selected=files.filter(p->p.getFileName().toString().matches("[0-9a-fA-F-]{36}[.]dat")).limit(PactWorldEventData.MAX_HOMES+1L).toList();
   if(selected.size()>PactWorldEventData.MAX_HOMES){homeScanOk=false;return;}pendingHomes.addAll(selected);
  }catch(IOException ex){homeScanOk=false;}
 }
 static void refreshHomes(ServerLevel l,PactWorldEventData data){
  // At most four old records per director tick. During migration, danger is disabled.
  for(int i=0;i<4&&!pendingHomes.isEmpty();i++){
   Path f=pendingHomes.remove();try{
    if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)||Files.size(f)>8*1024*1024){homeScanOk=false;continue;}
    UUID id=UUID.fromString(f.getFileName().toString().replace(".dat",""));
    var tag=NbtIo.m_128937_(f.toFile()).m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai");
    data.home(id,tag.m_128451_("hasHouse")==1&&tag.m_128451_("forestHouse")==0?new BlockPos(tag.m_128451_("hx"),tag.m_128451_("hy"),tag.m_128451_("hz")):null);
   }catch(Exception ex){homeScanOk=false;}
  }
  for(var p:l.m_7654_().m_6846_().m_11314_())remember(p);
 }
 static void remember(ServerPlayer p){
  var world=p.m_20194_().m_129783_();
  PactWorldEventData.get(world).home(p.m_20148_(),Isekai.val(p,"hasHouse")==1&&Isekai.val(p,"forestHouse")==0?new BlockPos(Isekai.val(p,"hx"),Isekai.val(p,"hy"),Isekai.val(p,"hz")):null);
 }
 static boolean safeGround(ServerLevel l,BlockPos p,boolean danger,PactWorldEventData data){
  if(!l.m_46805_(p)||!l.m_6857_().m_61937_(p)||p.m_123342_()<40||p.m_123342_()>180||!l.m_45527_(p)||!l.m_46859_(p)||!l.m_46859_(p.m_7494_()))return false;
  if(danger&&(!homeScanOk||!pendingHomes.isEmpty()||data.nearHome(p,96)))return false;
  for(int x=-32;x<=32;x+=16)for(int z=-32;z<=32;z+=16)if(Protection.block(l,null,p.m_7918_(x,0,z)))return false;
  var id=ForgeRegistries.BLOCKS.getKey(l.m_8055_(p.m_7495_()).m_60734_());
  return id!=null&&id.m_135827_().equals("minecraft")&&NATURAL.contains(id.m_135815_())&&PactWild.distance(l,p.m_123341_(),p.m_123343_())>=(danger?300:160);
 }
 static BlockPos surface(ServerLevel l,BlockPos p,boolean danger,PactWorldEventData data){
  if(!l.m_46805_(p))return null;
  for(int dy=8;dy>=-8;dy--){var at=p.m_7918_(0,dy,0);if(safeGround(l,at,danger,data))return at;}return null;
 }
 static BlockPos site(ServerLevel l,ServerPlayer p,PactWorldEventData data){
  for(int[] d:new int[][]{{24,0},{0,24},{-24,0},{0,-24},{17,17},{-17,17},{17,-17},{-17,-17}}){
   var pos=surface(l,p.m_20183_().m_7918_(d[0],0,d[1]),false,data);
   if(pos!=null&&PactWildEvents.monsters(l,pos,64).size()<12)return pos;
  }return null;
 }
 static boolean audience(ServerLevel l,BlockPos pos){return l.m_6907_().stream().anyMatch(p->PactWildEvents.eligible(p)&&PactWorldEventData.close(pos,p.m_20183_(),48));}
 static void notify(ServerLevel l,PactWorldEventData.Event e,String message){
  for(var p:l.m_6907_())if(PactWorldEventData.close(e.pos(),p.m_20183_(),96))p.m_213846_(Component.m_237113_(message+" • X "+e.pos().m_123341_()+" • Z "+e.pos().m_123343_()));
 }
 static String regionName(PactWorldRules.Region r){return switch(r){case DESERT->"Sa Mạc";case FROST->"Băng Nguyên";case WOOD->"Rừng Cổ";case WET->"Đầm Lầy";case MOUNTAIN->"Sơn Mạch";default->"Thảo Nguyên";};}
 static String[] family(PactWorldRules.Region r){
  return switch(r){
   case DESERT->new String[]{"husk","spider","husk"};
   case FROST->new String[]{"stray","zombie","stray"};
   case WOOD->new String[]{"witch","spider","vindicator"};
   case WET->new String[]{"witch","drowned","spider"};
   case MOUNTAIN->new String[]{"vindicator","skeleton","zombie"};
   default->new String[]{"witch","pillager","pillager"};
  };
 }
 static List<Mob> combat(ServerLevel l,PactWorldEventData data,PactWorldEventData.Event e){
  var mobs=new ArrayList<Mob>();var region=PactWorldRules.region(e.biome());var kinds=family(region);
  if(PactWildEvents.monsters(l,e.pos(),128).stream().anyMatch(m->m.m_19880_().contains(PactWildEvents.BOSS)))return mobs;
  for(int i=0;i<3;i++){
   BlockPos pos=surface(l,e.pos().m_7918_(i*2,0,0),true,data);
   if(pos==null||PactWildEvents.monsters(l,pos,64).size()>=12){if(i==0)return mobs;continue;}
   String kind=e.kind()==PactWorldRules.Kind.PORTAL?kinds[(i+1)%kinds.length]:kinds[i];
   var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",kind));if(type==null){if(i==0)return mobs;continue;}
   if(!(type.m_20615_(l) instanceof Mob m)){if(i==0)return mobs;continue;}
   m.m_7678_(pos.m_123341_()+.5,pos.m_123342_(),pos.m_123343_()+.5,0,0);
   if(!l.m_45786_(m)){if(i==0)return mobs;continue;}
   PactWild.prepare(l,m);if(!PactWild.managed(m)){if(i==0)return mobs;continue;}
   var n=m.getPersistentData();n.m_128362_(EVENT,e.id());n.m_128356_(PactWild.EXTRA,e.expires());
   int difficulty=e.difficulty(),base=Math.max(1,n.m_128451_("rpgleveling_level"));
   n.m_128405_("rpgleveling_level",Math.min(10000,base+Math.max(1,(base*(i==0?difficulty+3:difficulty))/20)));
   n.m_128405_(PactWild.STAR,i==0?Math.min(5,difficulty+1):Math.min(3,Math.max(1,difficulty-1)));
   n.m_128379_(PactWild.LEVEL_FINAL,true);
   if(i==0){m.m_19880_().add(PactWildEvents.BOSS);n.m_128405_(DIFFICULTY,difficulty);}
   PactWildEvents.armEventGuard(l,m);
   m.m_6593_(Component.m_237113_(i==0?(e.kind()==PactWorldRules.Kind.PORTAL?"Kẻ Gác Cổng":"Thủ lĩnh "+regionName(region)):"Vệ binh dị giới"));
   if(!l.m_7967_(m)){if(i==0)return mobs;continue;}mobs.add(m);
  }return mobs;
 }
 static net.minecraft.world.entity.npc.WanderingTrader trader(ServerLevel l,PactWorldEventData.Event e){
  var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","wandering_trader"));
  if(type==null||!(type.m_20615_(l) instanceof net.minecraft.world.entity.npc.WanderingTrader m))return null;
  var p=e.pos();m.m_7678_(p.m_123341_()+.5,p.m_123342_(),p.m_123343_()+.5,0,0);if(!l.m_45786_(m))return null;
  m.m_19880_().add(TRADER);m.getPersistentData().m_128362_(EVENT,e.id());m.getPersistentData().m_128356_(PactWild.EXTRA,e.expires());
  m.m_21557_(true);m.m_20331_(true);m.m_20242_(true);m.m_21530_();m.m_6593_(Component.m_237113_("Thương nhân bí ẩn"));m.m_20340_(true);
  if(m.m_6616_().isEmpty())return null;
  return l.m_7967_(m)?m:null;
 }
 static BlockPos node(ServerLevel l,PactWorldEventData data,PactWorldEventData.Event e,int i){
  int[][] d={{3,0},{-3,0},{0,3}};
  return surface(l,e.pos().m_7918_(d[i][0],0,d[i][1]),false,data);
 }
 static void tick(ServerLevel l,long now,boolean skip,boolean scheduling){
  var data=PactWorldEventData.get(l);refreshHomes(l,data);data.expire(now);
  for(var e:data.events()){
   if(!e.active()&&now>=e.due()){
    // Never spawn on a stale notice or an unloaded/dangerous site.
    if(skip||now-e.due()>100||!audience(l,e.pos())||!safeGround(l,e.pos(),e.kind().danger,data)){data.remove(e.id());continue;}
    if(e.kind().danger&&combat(l,data,e).isEmpty()){data.remove(e.id());continue;}
    if(e.kind()==PactWorldRules.Kind.MERCHANT&&trader(l,e)==null){data.remove(e.id());continue;}
    if(!e.kind().danger){boolean ok=true;for(int i=0;i<3;i++)if(node(l,data,e,i)==null)ok=false;if(!ok){data.remove(e.id());continue;}}
    data.activate(e.id(),now);notify(l,e,e.kind().label+" đã mở! "+(e.kind().danger?"Hạ thủ lĩnh cùng tổ đội.":"Tìm ba dấu sáng, bấm chuột phải để thu thập."));
   }
   if(skip||!e.active()||!audience(l,e.pos()))continue;
   if(e.kind().danger){
    var particle=ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft",e.kind()==PactWorldRules.Kind.PORTAL?"portal":"large_smoke"));
    if(particle instanceof SimpleParticleType fx){var p=e.pos();l.m_8767_(fx,p.m_123341_()+.5,p.m_123342_()+1,p.m_123343_()+.5,20,1,.4,1,.03);}continue;
   }
   var type=ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft",e.kind()==PactWorldRules.Kind.METEOR?"end_rod":"happy_villager"));
   if(type instanceof SimpleParticleType fx)for(int i=0;i<3;i++){var p=node(l,data,e,i);if(p!=null)l.m_8767_(fx,p.m_123341_()+.5,p.m_123342_()+.2,p.m_123343_()+.5,12,.15,.3,.15,.02);}
  }
  if(skip||!scheduling)return;
  for(var p:l.m_6907_()){
   if(!PactWildEvents.eligible(p)||data.events().size()>=2)continue;
   var pos=site(l,p,data);if(pos==null)continue;
   String biome=PactWildEvents.biome(l,pos);var kind=PactWorldRules.choose(biome,l.m_46468_(),ThreadLocalRandom.current().nextInt(100));
   if(!safeGround(l,pos,kind.danger,data))continue;
   int difficulty=Math.min(5,1+Math.max(0,PactWild.playerLevel(p))/50);
   var e=data.schedule(pos,biome,kind,now,difficulty);if(e!=null)notify(l,e,kind.label+" sẽ mở sau 20 giây");
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void collect(PlayerInteractEvent.RightClickBlock ev){
  if(ev.isCanceled()||ev.getHand()!=InteractionHand.MAIN_HAND||!(ev.getEntity() instanceof ServerPlayer p)||!PactWildEvents.eligible(p))return;
  var l=p.m_284548_();if(l!=l.m_7654_().m_129783_())return;var data=PactWorldEventData.get(l);
  for(var e:data.events())if(e.active()&&!e.kind().danger&&l.m_46467_()<e.expires()){
   for(int i=0;i<3;i++){var at=node(l,data,e,i);if(at==null||!ev.getPos().equals(at.m_7495_())||p.m_20183_().m_123331_(at)>36)continue;
    int before=data.progress(e.id(),p.m_20148_()),mask=data.progress(e.id(),p.m_20148_(),i);
    if(mask!=before)PactGift3.send(p,"Dấu tích: "+Integer.bitCount(mask)+"/3");
    if(mask==7)PactTreasure.earned(p,"world:event:"+e.id(),"event");
    ev.setCanceled(true);return;
   }
  }
 }
 @SubscribeEvent public static void expire(LivingEvent.LivingTickEvent e){
  if(!(e.getEntity() instanceof Mob m)||m.f_19797_%40!=0||!(m.m_9236_() instanceof ServerLevel l))return;
  var n=m.getPersistentData();if(!n.m_128403_(EVENT))return;
  var data=PactWorldEventData.get(l);var event=data.event(n.m_128342_(EVENT));
  if(event==null||!event.active()||l.m_46467_()>=event.expires()||!PactWorldEventData.close(m.m_20183_(),event.pos(),48)
    ||(event.kind().danger&&(data.nearHome(m.m_20183_(),64)||Protection.block(l,null,m.m_20183_()))))m.m_146870_();
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){pendingHomes.clear();homeScanOk=false;}
}

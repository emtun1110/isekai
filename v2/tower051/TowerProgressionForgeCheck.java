package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.*;

final class TowerProgressionForgeCheck {
 static void need(boolean value,String reason){if(!value)throw new AssertionError(reason);}
 static void prepare(ServerLevel l,Isekai.Room r,List<ServerPlayer> team){
  // Real room ID, complete arena and forced adjacent spawn chunks (including
  // negative-z spawn locations), rather than the fake center-only XP fixture.
  Isekai.at(l,r,"forceload add ~-12 ~-12 ~12 ~12");
  need(new ArenaCache().prepare(l,r),"arena prepared "+r.plan.depth);
  PactTerrain.start(l,r,team);
  for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)l.m_6325_((r.x>>4)+dx,dz);
 }
 static void close(Isekai game,ServerLevel l,Isekai.Room r,List<ServerPlayer> team){
  Isekai.clean(l,r);PactTerrain.retire(l,r);
  Isekai.at(l,r,"forceload remove ~-12 ~-12 ~12 ~12");
  PactTowerXpForgeCheck.close(game,l,r,team);
 }
 static LivingEntity spawn(ServerLevel l,Isekai.Room r,boolean elite){
  r.spire.elite=elite?1:0;
  need(Isekai.spawn(l,r,false,0),"real spawn floor="+r.plan.depth);
  var list=l.m_6443_(LivingEntity.class,new AABB(r.x-52,74,-52,r.x+52,92,52),e->e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_room_"+r.id));
  need(list.size()==1,"one actor floor="+r.plan.depth+" x="+r.x+" actors="+list.size());return list.get(0);
 }
 static void persistence(PactTowerProgressionData data){
  var floor=BigInteger.valueOf(10000);
  var compact=data.m_7176_(new CompoundTag());var copy=new PactTowerProgressionData(compact);
  need(compact.m_128451_("version")==2&&copy.checkpointCount()<=41,"compact checkpoint count");
  int before=copy.checkpointCount();
  for(int i=1;i<=10000;i+=137)need(copy.at(BigInteger.valueOf(i)).equals(data.at(BigInteger.valueOf(i))),"replay reconstructs exact stat "+i);
  for(int i:new int[]{255,256,257,511,512,513,9999,10000})
   need(copy.at(BigInteger.valueOf(i)).equals(data.at(BigInteger.valueOf(i))),"checkpoint boundary "+i);
  need(copy.checkpointCount()==before&&copy.generatedThrough().equals(data.generatedThrough()),"replay does not grow ledger");
  // Read the transitional full-row QA format unchanged.
  var full=new CompoundTag();full.m_128356_("seed",data.seed);var rows=new net.minecraft.nbt.ListTag();
  for(int i=2;i<=771;i++){
   var f=BigInteger.valueOf(i);var value=data.at(f);var n=new CompoundTag();
   n.m_128359_("floor",f.toString());n.m_128356_("hp",value.hp());n.m_128356_("atk",value.attackQuarters());n.m_128405_("armor",value.armorTenths());n.m_128405_("speed",value.speedTenths());n.m_128405_("last",value.last());n.m_128405_("streak",value.streak());rows.add(n);
  }
  full.m_128365_("floors",rows);var migrated=new PactTowerProgressionData(full);
  need(migrated.generatedThrough().equals(BigInteger.valueOf(771))&&migrated.checkpointCount()==4,"legacy exact compact conversion");
  for(int i:new int[]{2,255,256,257,511,512,513,771,772,1000})need(migrated.at(BigInteger.valueOf(i)).equals(data.at(BigInteger.valueOf(i))),"legacy migration exact "+i);
  // A forged/corrupt high-water beyond its last persisted checkpoint is
  // never trusted and cannot explode a read/reconstruction loop.
  compact.m_128359_("through",BigInteger.TEN.pow(100).toString());
  var damaged=new PactTowerProgressionData(compact);
  need(damaged.generatedThrough().equals(BigInteger.valueOf(9984))&&!damaged.ready(BigInteger.TEN.pow(100)),"invalid sparse high-water ignored");
  need(damaged.at(floor).equals(data.at(floor)),"deterministic missing suffix recovery");
 }
 static void verify(MinecraftServer s,Isekai game,ServerLevel l){
  var data=PactTowerProgressionData.get(l);
  var first=data.at(BigInteger.ONE);
  need(first.hp()==1&&first.attack()==1&&first.armor()==0&&first.speedBonus()==0,"persistent floor1");
  need(data==PactTowerProgressionData.get(s.m_129783_()),"one overworld ledger independent of dimension");
  // Exercise actual first-entry hook before the first combat wave.
  var next=data.generatedThrough().add(BigInteger.ONE);
  var visitor=PactTowerXpForgeCheck.player(s,l,10,next.intValueExact()-1,29);
  PactTowerXpForgeCheck.serial=7;var visitors=List.of(visitor);
  var waiting=PactTowerXpForgeCheck.open(game,l,next.intValueExact(),false,false,visitors);waiting.phase=0;
  try{prepare(l,waiting,visitors);need(data.generatedThrough().equals(next),"new floor persisted before combat/replay");}
  finally{close(game,l,waiting,visitors);}
  var d1000=data.at(BigInteger.valueOf(1000));var d10000=data.at(BigInteger.valueOf(10000));
  persistence(data);
  var copy=new PactTowerProgressionData(data.m_7176_(new CompoundTag()));
  need(copy.at(BigInteger.valueOf(1000)).equals(d1000)&&copy.at(BigInteger.valueOf(10000)).equals(d10000),"saved/reloaded rows identical");
  need(copy.at(BigInteger.valueOf(10001)).equals(data.at(BigInteger.valueOf(10001))),"future row deterministic after restart");
  var p=PactTowerXpForgeCheck.player(s,l,1,0,30);
  PactTowerXpForgeCheck.serial=7;var team=List.of(p);var r=PactTowerXpForgeCheck.open(game,l,1,false,false,team);
  LivingEntity actor=null;
  try{
   prepare(l,r,team);actor=spawn(l,r,false);
   var file=s.m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).resolve("data").resolve(PactTowerProgressionData.ID+".dat");
   try{
    need(java.nio.file.Files.isRegularFile(file),"first roll saved to actual overworld data");
    var disk=new PactTowerProgressionData(net.minecraft.nbt.NbtIo.m_128937_(file.toFile()).m_128469_("data"));
    need(disk.at(BigInteger.valueOf(10000)).equals(d10000),"actual disk reload identical");
   }catch(java.io.IOException error){throw new AssertionError(error);}
   need(actor.m_21233_()==1&&actor.m_21223_()==1,"actual floor1 HP "+actor.m_21233_());
   need(actor.m_21051_(Attributes.f_22281_).m_22115_()==1&&actor.m_21051_(Attributes.f_22284_).m_22115_()==0,"actual floor1 attack/armor");
  }finally{if(actor!=null)actor.m_146870_();close(game,l,r,team);}
  var veteran=PactTowerXpForgeCheck.player(s,l,100,9999,31);team=List.of(veteran);PactTowerXpForgeCheck.serial=7;r=PactTowerXpForgeCheck.open(game,l,10000,false,false,team);
  actor=null;
  try{
   prepare(l,r,team);actor=spawn(l,r,true);
   need(PactTowerStats.logical(actor),"native capped deeper elite logical HP");
   double max=actor.getPersistentData().m_128459_(PactTowerStats.MAX);
   need(Math.abs(max-d10000.hp()*2)<1e-6,"elite HP exact "+max);
   need(Math.abs(actor.getPersistentData().m_128459_(PactTowerStats.ATTACK)-d10000.attack()*1.3)<1e-6,"elite attack exact");
   need(Math.abs(actor.m_21051_(Attributes.f_22284_).m_22115_()-Math.min(30,d10000.armor()+2))<1e-6,"elite armor exact");
   var nativeHurt=new LivingHurtEvent(veteran,actor.m_269291_().m_269333_(actor),4);
   net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(nativeHurt);
   need(!nativeHurt.isCanceled()&&Math.abs(nativeHurt.getAmount()-d10000.attack()*1.3)<.01,"native elite attack follows floor, not old 10 HP cap "+nativeHurt.getAmount());
   var outsider=PactTowerXpForgeCheck.player(s,l,100,9999,32);
   outsider.m_7678_(r.x+.5,80,.5,0,0);
   var illegal=new LivingHurtEvent(outsider,actor.m_269291_().m_269333_(actor),4);
   net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(illegal);
   need(illegal.isCanceled(),"managed actor cannot hit outsiders");
   var event=new LivingDamageEvent(actor,veteran.m_269291_().m_269075_(veteran),2000);
   PactWild.damage(event);
   need(actor.getPersistentData().m_128459_(PactTowerStats.HP)==max-2000,"logical damage exact");
   need(PactWild.hits.get(actor).get(veteran.m_20148_())==2000,"XP contribution actual not capped proxy");
   actor.m_21153_(actor.m_21223_()-event.getAmount());
   var saved=actor.m_20240_(new CompoundTag());
   need(saved.m_128469_("ForgeData").m_128459_(PactTowerStats.HP)==max-2000,"saved actor logical HP");
   var restored=(LivingEntity)actor.m_6095_().m_20615_(l);restored.m_20258_(saved);
   need(PactTowerStats.logical(restored)&&restored.getPersistentData().m_128459_(PactTowerStats.HP)==max-2000,"native actor reload preserves logical HP");
   PactTowerStats.apply(l,r,restored,true,PactTowerStats.nativeSpeed(restored));
   need(restored.getPersistentData().m_128459_(PactTowerStats.HP)==max-2000,"restored actor cannot reroll/reheal");
   restored.m_146870_();
   var heal=new LivingHealEvent(actor,100);PactTowerStats.heal(heal);
   need(actor.getPersistentData().m_128459_(PactTowerStats.HP)==max-1900,"logical heal");
   actor.m_21153_(actor.m_21223_()+heal.getAmount());
   need(actor.m_6469_(veteran.m_269291_().m_269075_(veteran),(float)(max*100))&&!actor.m_6084_(),"real logical HP depletion kills");
  }finally{if(actor!=null)actor.m_146870_();close(game,l,r,team);}
  // Corrupt/huge arbitrary floor cannot loop beyond a bounded admission.
  var previous=data.generatedThrough();var huge=BigInteger.valueOf(100_000_000);
  var hugeRoom=new Isekai.Room(8,new Stage(huge,false,false),false);
  need(!PactTowerStats.reach(l,hugeRoom),"huge migration requires staged admission");
  var advanced=data.generatedThrough();
  need(advanced.equals(previous.add(BigInteger.valueOf(PactTowerProgressionData.MAX_ADVANCE))),"exact bounded migration batch");
  need(!PactSky.wave(l,hugeRoom)&&data.generatedThrough().equals(advanced),"same admission cannot advance twice or start combat");
  need(data.checkpointCount()<=1+advanced.divide(BigInteger.valueOf(256)).intValueExact(),"compact bounded storage");
  var reloaded=new PactTowerProgressionData(data.m_7176_(new CompoundTag()));
  need(reloaded.generatedThrough().equals(advanced)&&reloaded.at(advanced).equals(data.at(advanced))&&reloaded.at(BigInteger.valueOf(10000)).equals(d10000),"bounded migration restart preserves old/new stats");
  System.out.println("TOWER PROGRESSION NATIVE PASS floor1000="+d1000+" floor10000="+d10000+" through="+advanced+" checkpoints="+data.checkpointCount());
 }
}

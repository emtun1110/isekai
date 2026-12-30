package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual Forge fixture: valid TowerKit items, real hostile targets, actual outbound compact cosmetic packets. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearFreeCastForgeCheck {
 static void check(boolean b,String what){if(!b)throw new AssertionError(what);}
 static final class Wire extends Connection{
  final List<PactGearFxPlan.Cast> casts=new ArrayList<>();
  final List<PactGearArrowState.Impact> impacts=new ArrayList<>();
  final List<ClientboundLevelParticlesPacket> particles=new ArrayList<>();
  final List<net.minecraft.network.protocol.game.ClientboundSoundPacket> sounds=new ArrayList<>();
  Wire(){super(PacketFlow.SERVERBOUND);}
  @Override public void m_129512_(Packet<?> p){
   if(p instanceof ClientboundLevelParticlesPacket dust)particles.add(dust);
   if(p instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound)sounds.add(sound);
   if(p instanceof ClientboundCustomPayloadPacket payload&&payload.getName().toString().equals("isekai:pact61")){
    var b=new FriendlyByteBuf(payload.getInternalData().duplicate());int id=b.m_130242_();
    if(id==10){var impact=new PactGearArrowState.Impact(b.m_130242_(),b.m_130136_(128),b.m_130242_(),b.m_130242_(),b.readBoolean(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble());check(b.readableBytes()==0&&PactGearFxPlan.dimension(impact.dimension()),"actual impact wire");impacts.add(impact);return;}
    if(id!=12)return;
    var cast=new PactGearFxPlan.Cast(b.m_130242_(),b.m_130242_(),b.m_130136_(128),b.m_130242_(),b.m_130242_(),b.readBoolean(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble());
    check(b.readableBytes()==0&&cast.valid(),"bounded exact wire G packet");casts.add(cast);
   }
  }
  @Override public void m_243124_(Packet<?> p,net.minecraft.network.PacketSendListener callback){m_129512_(p);}
 }
 static ServerPlayer player(MinecraftServer server,Wire wire,String name){
  var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,wire,p);
  return p;
 }
 static ItemStack weapon(int f,int g){
  int piece=f<=9?f:f-10;
  var item=TowerKit.make(new Stage(BigInteger.valueOf(500),false,false),piece,g);
  check(PactGearAffixes.family(item)==f&&PactGearAffixes.grade(item)==g,"valid actual gear family="+f+" tier="+g);
  PactGearAffixes.ensure(item);return item;
 }
 static void ready(ServerPlayer p,Wire wire,ItemStack item){
  PactGearCombat.CHAINS.remove(p);Pact.d(p).m_128473_(PactGearCombat.READY);Pact.d(p).m_128473_(PactGearCooldown.LEDGER);item.m_41784_().m_128473_(PactGearCooldown.ITEM_READY);
  p.m_8061_(EquipmentSlot.MAINHAND,item);PactGearCombat.tick(p);Pact.set(p,"mana",0);io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).setMana(0);wire.particles.clear();wire.casts.clear();
 }
 static Zombie target(ServerLevel w,double x,double y,double z){
  var m=new Zombie(w);m.m_7678_(x,y,z,180,0);check(w.m_7967_(m),"spawn fixture hostile");
  m.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);m.m_21153_(5000);return m;
 }
 static boolean lockOn(int f){return f==2||f==30||f==32;}
 static int projectedEntities(ServerPlayer p){return p.m_284548_().m_6443_(Projectile.class,p.m_20191_().m_82400_(30),x->true).size();}
 static void bounds(Wire wire,ServerPlayer p,int range){
  check(wire.casts.size()==1,"one compact actual G FX payload per recipient "+wire.casts.size());
  check(wire.particles.size()<=20,"no scattered cast network burst "+wire.particles.size());
  var cast=wire.casts.get(0);check(cast.valid()&&cast.kind()==PactGearFxPlan.G&&cast.actor()==p.m_19879_()&&cast.dimension().equals(PactGearVisualFx.dimension(p)),"validated actual source/dimension G geometry");
  check(cast.x()==p.m_20185_()&&cast.y()==p.m_20186_()&&cast.z()==p.m_20189_(),"actual origin retained");
  for(var d:PactGearFxPlan.frame(cast))check(Double.isFinite(d.x())&&Double.isFinite(d.y())&&Double.isFinite(d.z())&&d.x()*d.x()+d.y()*d.y()+d.z()*d.z()<=(range+6)*(range+6),"bounded finite FX point");
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var old=Star.srv;var w=server.m_129783_();var wire=new Wire();var farWire=new Wire();
  var p=player(server,wire,"GearCastProbe");var far=player(server,farWire,"GearFarProbe");
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  try{
   for(String name:PactGearFxPlan.SOUND_IDS)check(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.containsKey(new net.minecraft.resources.ResourceLocation("isekai",name)),"actual registered original sound "+name);
   Star.srv=server;p.m_7678_(x,y,z,0,0);far.m_7678_(x+100,y,z,0,0);
   // Add only to the actual recipient list, not live player connections or worlds.
   w.m_6907_().add(p);w.m_6907_().add(far);
   int misses=0,locks=0,hits=0,profiles=0;
   for(int f=1;f<=PactGearCatalog.FAMILIES;f++)for(int g=1;g<=12;g++){
    if(!PactGearCatalog.hasG(f,g))continue;profiles++;check(PactGearCombat.requiresTarget(f,g)==lockOn(f),"catalog target rule "+f+"/"+g);
    if(f==10||f==11||f==18||f==19)continue; // ordinary generic families have no native tier V+ item
    if(PactStaffSpell.available(f,g)){ready(p,wire,weapon(f,g));check(!PactGearCombat.cast(p)&&!PactStaffMagic.ultimate(p,f,g),"staff G requires valid ground selection, tested separately");continue;}
    var item=weapon(f,g);int range=PactGearCatalog.range(f,g);
    p.m_7678_(x,y,z,0,0);ready(p,wire,item);farWire.particles.clear();farWire.casts.clear();
    check(PactGearCombat.targets(p,f,g).isEmpty(),"empty target fixture "+f+"/"+g);
    int priorProjectiles=projectedEntities(p);boolean cast=PactGearCombat.cast(p);
    if(lockOn(f)){
     check(!cast&&PactGearCombat.ready(p)==0&&wire.particles.isEmpty()&&wire.casts.isEmpty(),"true multi-hit lock-on rejects empty aim "+f+"/"+g);locks++;
    }else{
     check(cast,"directional/area G should cast without target "+f+"/"+g);
     check(PactGearCombat.ready(p)>0&&Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0,"miss starts actual G cooldown and spends no mana");
     bounds(wire,p,range);check(!PactGearCombat.CHAINS.containsKey(p),"miss creates no fake chain");
     check(projectedEntities(p)==priorProjectiles,"miss creates no fake projectile");
     check(farWire.particles.isEmpty()&&farWire.casts.isEmpty(),"FX remains within existing nearby player filter");
     int n=wire.casts.size();check(!PactGearCombat.cast(p)&&wire.casts.size()==n,"cooldown blocks repeat FX spam");misses++;
    }
    ready(p,wire,item);var mob=target(w,x,y,z+2.5);try{
     check(PactGearCombat.targets(p,f,g).contains(mob),"real target in valid shape "+f+"/"+g);
     float hp=mob.m_21223_();check(PactGearCombat.cast(p)&&PactGearCombat.ready(p)>0&&Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0,"valid hit G remains mana free");
     check(mob.m_21223_()<hp,"valid G still deals actual target damage "+f+"/"+g);
     bounds(wire,p,range);if(lockOn(f))check(PactGearCombat.CHAINS.containsKey(p),"true multi-hit chain retained");
     hits++;
    }finally{PactGearCombat.CHAINS.remove(p);mob.m_146870_();}
   }
   check(profiles==240&&misses==152&&locks==24&&hits==176,"all reachable profiles and theoretical generic staff catalog "+profiles+"/"+misses+"/"+locks+"/"+hits);
   // Charges require an actual matching target. Missing it must not consume the charge or create burst damage.
   for(int f:new int[]{7,26}){
    var item=weapon(f,5);var m=target(w,x,y,z+2.5);try{
     int grade=PactGearAffixes.grade(item);ready(p,wire,item);p.m_7678_(x,y,z,180,0);
     PactGearAffixes.COMBOS.put(p,new PactGearAffixes.Combo(m.m_20148_(),f,grade,PactGearAffixes.seed(item),3,PactGearAffixes.ticks(p)));
     float hp=m.m_21223_();check(PactGearCombat.cast(p)&&m.m_21223_()==hp,"charged but missed actual mark does not damage");check(PactGearAffixes.COMBOS.containsKey(p),"miss does not consume actual mark");
     ready(p,wire,item);p.m_7678_(x,y,z,0,0);
     check(PactGearCombat.cast(p)&&!PactGearAffixes.COMBOS.containsKey(p),"valid matching marked target consumes charged alternate");check(m.m_21223_()<hp,"charged real hit remains");check(wire.casts.size()==1&&wire.casts.get(0).charged(),"real charged cosmetic packet");
    }finally{m.m_146870_();PactGearAffixes.COMBOS.remove(p);}
   }
   // Horizontal aim into a solid wall: visual beam terminates at wall, no damage/projectile.
   p.m_7678_(x,y,z,0,0);var bow=weapon(7,5);ready(p,wire,bow);var wall=new BlockPos((int)Math.floor(x),(int)Math.floor(y+1.6),(int)Math.floor(z+3));var before=w.m_8055_(wall);
   try{w.m_7731_(wall,Island.block("stone"),3);check(PactGearCombat.cast(p),"blocked bow without target still casts");
    double furthest=PactGearFxPlan.frame(wire.casts.get(0)).stream().mapToDouble(PactGearFxPlan.Point::z).max().orElseThrow();check(furthest>=1&&furthest<=3.5,"no-target bow beam clipped to block, furthest="+furthest);
   }finally{w.m_7731_(wall,before,3);}
   // Five nearby viewers, caster always included, sixth nearby and far player excluded.
   var nearby=new ArrayList<ServerPlayer>();var captured=new ArrayList<Wire>();
   try{for(int i=0;i<5;i++){var qwire=new Wire();var q=player(server,qwire,"GearVisualViewer"+i);q.m_7678_(x+i+1,y,z,0,0);w.m_6907_().add(q);nearby.add(q);captured.add(qwire);}
    ready(p,wire,bow);check(PactGearCombat.cast(p),"five-viewer cosmetic cast");bounds(wire,p,16);
    check(captured.stream().filter(q->q.casts.size()==1).count()==4&&captured.get(4).casts.isEmpty(),"nearest five including caster only");
    for(var q:captured)q.casts.clear();Pact.set(nearby.get(0),"fps",1);Pact.set(p,"fps",1);ready(p,wire,bow);check(PactGearCombat.cast(p),"own reduced FPS keeps G");bounds(wire,p,16);
    check(captured.get(0).casts.isEmpty()&&captured.stream().filter(q->q.casts.size()==1).count()==4,"remote FPS gate and own cast retained");
    for(var q:captured)q.casts.clear();p.m_6842_(true);ready(p,wire,bow);check(PactGearCombat.cast(p),"invisible own cast still legal");bounds(wire,p,16);
    check(captured.stream().allMatch(q->q.casts.isEmpty()),"concealed G no remote spatial audio/visual leak");p.m_6842_(false);Pact.set(p,"fps",0);
    // Two distinct actual Tower room contexts share coordinates in this
    // fixture. Real cosmetic packets must never cross the room boundary.
    var r1=new Isekai.Room(9901,new Stage(BigInteger.valueOf(10),false,false),false);
    var r2=new Isekai.Room(9902,r1.plan,false);
    r1.party.add(Isekai.id(p));r1.party.add(Isekai.id(nearby.get(0)));r1.party.add(Isekai.id(nearby.get(1)));
    r2.party.add(Isekai.id(nearby.get(2)));r2.party.add(Isekai.id(nearby.get(3)));
    PactAscent.runs.put(r1,new PactAscent.Run());PactAscent.runs.put(r2,new PactAscent.Run());
    try{
     Pact.set(nearby.get(0),"fps",0);wire.casts.clear();wire.impacts.clear();for(var q:captured){q.casts.clear();q.impacts.clear();}
     var cast=new PactGearFxPlan.Cast(PactGearFxPlan.G,p.m_19879_(),PactGearVisualFx.dimension(p),7,12,false,x,y,z,0,4,0,0);
     p.m_8061_(EquipmentSlot.MAINHAND,weapon(1,12));PactGearVisualFx.cast(p,cast);PactGearVisualFx.last.remove(p);
     PactGearVisualFx.HIT_LAST.remove(p);PactGearVisualFx.ordinary(p,1,12,new net.minecraft.world.phys.Vec3(x,y,z+2),false,false);
     check(wire.casts.size()==2&&wire.casts.get(1).kind()==PactGearFxPlan.NORMAL_SWING&&wire.impacts.size()==1,"same-room caster gets G and ordinary swing + exact confirmed hit");
     for(int i=0;i<5;i++)check(captured.get(i).casts.size()==(i<2?2:0)&&captured.get(i).impacts.size()==(i<2?1:0),"party room isolation viewer "+i);
     Pact.set(nearby.get(0),"fps",1);wire.casts.clear();wire.impacts.clear();for(var q:captured){q.casts.clear();q.impacts.clear();}
     p.m_6842_(true);PactGearVisualFx.cast(p,cast);PactGearVisualFx.last.remove(p);PactGearVisualFx.HIT_LAST.remove(p);PactGearVisualFx.ordinary(p,1,12,new net.minecraft.world.phys.Vec3(x,y,z+2),false,false);
     check(wire.casts.size()==2&&wire.impacts.size()==1&&captured.stream().allMatch(q->q.casts.isEmpty()&&q.impacts.isEmpty()),"concealed actor same room no remote cue");
     System.out.println("GEAR VISUAL ROOM ISOLATION FORGE PASS TWO ROOMS OVERWORLD FPS CONCEAL G AND SWING");
    }finally{p.m_6842_(false);Pact.set(nearby.get(0),"fps",1);PactAscent.runs.remove(r1);PactAscent.runs.remove(r2);PactGearVisualFx.last.remove(p);PactGearVisualFx.HIT_LAST.remove(p);}
    // Actual Forge shield event via real LivingEntity damage on an actively used shield.
    var actualShield=TowerKit.make(new Stage(BigInteger.ONE,false,false),14,12);PactGearAffixes.ensure(actualShield);p.m_8061_(EquipmentSlot.OFFHAND,actualShield);p.m_6672_(net.minecraft.world.InteractionHand.OFF_HAND);
    var use=net.minecraft.world.entity.LivingEntity.class.getDeclaredField("f_20936_");use.setAccessible(true);use.setInt(p,actualShield.m_41779_()-7);
    var inv=ServerPlayer.class.getDeclaredField("f_8921_");inv.setAccessible(true);inv.setInt(p,0);
    check(p.m_21254_()&&PactGearAffixes.family(p.m_21211_())==12,"actual actively blocking rare shield");
    var attacker=target(w,x,y,z+2.5);try{
     var source=p.m_269291_().m_269333_(attacker);wire.casts.clear();for(var q:captured)q.casts.clear();PactGearVisualFx.GUARD_LAST.remove(p);long readyBefore=PactGearCombat.ready(p);int manaBefore=Pact.n(p,"mana");float hp=p.m_21223_();
     p.f_19802_=0;p.m_6469_(source,4f);
     check(wire.casts.size()==1&&wire.casts.get(0).kind()==PactGearFxPlan.GUARD&&wire.casts.get(0).actor()==p.m_19879_()&&wire.casts.get(0).family()==12,"real successful block emitted one guard-only cue");
     check(p.m_21223_()==hp&&Pact.n(p,"mana")==manaBefore&&PactGearCombat.ready(p)<=readyBefore,"guard cosmetic no HP/mana/G cost");
     check(captured.get(0).casts.isEmpty()&&captured.stream().filter(q->q.casts.size()==1).count()==4,"guard respects nearest/FPS audience");
     p.f_19802_=0;p.m_6469_(source,4f);check(wire.casts.size()==1,"strict same-tick guard throttle");
     // Negative/cancelled event test: no cosmetic even when throttle reset.
     PactGearVisualFx.GUARD_LAST.remove(p);var cancelled=new net.minecraftforge.event.entity.living.ShieldBlockEvent(p,source,4);if(cancelled.isCancelable()){cancelled.setCanceled(true);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(cancelled);check(wire.casts.size()==1,"cancelled shield event no cue");}var zero=new net.minecraftforge.event.entity.living.ShieldBlockEvent(p,source,0);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(zero);check(wire.casts.size()==1,"zero damage no cue");
     p.m_5810_();var inactive=new net.minecraftforge.event.entity.living.ShieldBlockEvent(p,source,4);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(inactive);check(wire.casts.size()==1,"inactive held shield no cue");
    }finally{attacker.m_146870_();p.m_5810_();p.m_8061_(EquipmentSlot.OFFHAND,net.minecraft.world.item.ItemStack.f_41583_);PactGearVisualFx.GUARD_LAST.remove(p);}

   }finally{for(var q:nearby)w.m_6907_().remove(q);}
   var shield=TowerKit.make(new Stage(BigInteger.ONE,false,false),14,12);ready(p,wire,shield);check(!PactGearCombat.cast(p)&&wire.particles.isEmpty()&&wire.casts.isEmpty(),"shield retains no G");
   System.out.println("GEAR FREE CAST FORGE PASS "+profiles+" CATALOG "+hits+" NONSTAFF ACTUAL HIT "+misses+" FREE MISS "+locks+" LOCK REJECT CHARGE WALL ZERO MANA/MP NO PROJECTILE NO SPAM 5 VIEWERS FPS CONCEAL REAL SHIELD GUARD THROTTLE 12 REGISTERED AUDIO");
  }catch(Throwable t){System.out.println("GEAR FREE CAST FORGE FAIL");t.printStackTrace();}
  finally{w.m_6907_().remove(p);w.m_6907_().remove(far);PactGearCombat.CHAINS.remove(p);PactGearAffixes.COMBOS.remove(p);Star.srv=old;}
 }
}

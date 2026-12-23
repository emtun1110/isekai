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
import net.minecraft.core.BlockPos;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual Forge fixture: valid TowerKit items, real hostile targets, actual outbound dust packets. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearFreeCastForgeCheck {
 static void check(boolean b,String what){if(!b)throw new AssertionError(what);}
 static final class Wire extends Connection{
  final List<ClientboundLevelParticlesPacket> particles=new ArrayList<>();
  Wire(){super(PacketFlow.SERVERBOUND);}
  @Override public void m_129512_(Packet<?> p){if(p instanceof ClientboundLevelParticlesPacket dust)particles.add(dust);}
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
  PactGearCombat.CHAINS.remove(p);Pact.d(p).m_128356_(PactGearCombat.READY,0);
  p.m_8061_(EquipmentSlot.MAINHAND,item);PactGearCombat.tick(p);Pact.set(p,"mana",0);wire.particles.clear();
 }
 static Zombie target(ServerLevel w,double x,double y,double z){
  var m=new Zombie(w);m.m_7678_(x,y,z,180,0);check(w.m_7967_(m),"spawn fixture hostile");
  m.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);m.m_21153_(5000);return m;
 }
 static boolean lockOn(int f){return f==2||f==32;}
 static int projectedEntities(ServerPlayer p){return p.m_284548_().m_6443_(Projectile.class,p.m_20191_().m_82400_(30),x->true).size();}
 static void bounds(Wire wire,ServerPlayer p,int range){
  check(!wire.particles.isEmpty(),"real FX packets emitted on cast");
  check(wire.particles.size()<=60,"bounded FX count "+wire.particles.size());
  for(var d:wire.particles){double x=d.m_132314_()-p.m_20185_(),y=d.m_132315_()-p.m_20186_(),z=d.m_132316_()-p.m_20189_();
   check(Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z)&&x*x+y*y+z*z<=(range+6)*(range+6),"bounded finite FX point");}
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var old=Star.srv;var w=server.m_129783_();var wire=new Wire();var farWire=new Wire();
  var p=player(server,wire,"GearCastProbe");var far=player(server,farWire,"GearFarProbe");
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  try{
   Star.srv=server;p.m_7678_(x,y,z,0,0);far.m_7678_(x+100,y,z,0,0);
   // Add only to the actual recipient list, not live player connections or worlds.
   w.m_6907_().add(p);w.m_6907_().add(far);
   int misses=0,locks=0,hits=0,profiles=0;
   for(int f=1;f<=PactGearCatalog.FAMILIES;f++)for(int g=1;g<=12;g++){
    if(!PactGearCatalog.hasG(f,g))continue;profiles++;check(PactGearCombat.requiresTarget(f,g)==lockOn(f),"catalog target rule "+f+"/"+g);
    if(f==19)continue; // no valid actual tier-V+ generic staff exists; pure catalog profile only
    var item=weapon(f,g);int range=PactGearCatalog.range(f,g);
    p.m_7678_(x,y,z,0,0);ready(p,wire,item);farWire.particles.clear();
    check(PactGearCombat.targets(p,f,g).isEmpty(),"empty target fixture "+f+"/"+g);
    int priorProjectiles=projectedEntities(p);boolean cast=PactGearCombat.cast(p);
    if(lockOn(f)){
     check(!cast&&PactGearCombat.ready(p)==0&&wire.particles.isEmpty(),"true multi-hit lock-on rejects empty aim "+f+"/"+g);locks++;
    }else{
     check(cast,"directional/area G should cast without target "+f+"/"+g);
     check(PactGearCombat.ready(p)>0&&Pact.n(p,"mana")==0,"miss starts actual G cooldown and spends no mana");
     bounds(wire,p,range);check(!PactGearCombat.CHAINS.containsKey(p),"miss creates no fake chain");
     check(projectedEntities(p)==priorProjectiles,"miss creates no fake projectile");
     check(farWire.particles.isEmpty(),"FX remains within existing nearby player filter");
     int n=wire.particles.size();check(!PactGearCombat.cast(p)&&wire.particles.size()==n,"cooldown blocks repeat FX spam");misses++;
    }
    ready(p,wire,item);var mob=target(w,x,y,z+2.5);try{
     check(PactGearCombat.targets(p,f,g).contains(mob),"real target in valid shape "+f+"/"+g);
     float hp=mob.m_21223_();check(PactGearCombat.cast(p)&&PactGearCombat.ready(p)>0&&Pact.n(p,"mana")==0,"valid hit G remains mana free");
     check(mob.m_21223_()<hp,"valid G still deals actual target damage "+f+"/"+g);
     bounds(wire,p,range);if(lockOn(f))check(PactGearCombat.CHAINS.containsKey(p),"true multi-hit chain retained");
     hits++;
    }finally{PactGearCombat.CHAINS.remove(p);mob.m_146870_();}
   }
   check(profiles==104&&misses==80&&locks==16&&hits==96,"all reachable profiles and theoretical generic staff catalog "+profiles+"/"+misses+"/"+locks+"/"+hits);
   // Charges require an actual matching target. Missing it must not consume the charge or create burst damage.
   for(int f:new int[]{7,26}){
    var item=weapon(f,5);var m=target(w,x,y,z+2.5);try{
     int grade=PactGearAffixes.grade(item);ready(p,wire,item);p.m_7678_(x,y,z,180,0);
     PactGearAffixes.COMBOS.put(p,new PactGearAffixes.Combo(m.m_20148_(),f,grade,PactGearAffixes.seed(item),3,PactGearAffixes.ticks(p)));
     float hp=m.m_21223_();check(PactGearCombat.cast(p)&&m.m_21223_()==hp,"charged but missed actual mark does not damage");check(PactGearAffixes.COMBOS.containsKey(p),"miss does not consume actual mark");
     ready(p,wire,item);p.m_7678_(x,y,z,0,0);
     check(PactGearCombat.cast(p)&&!PactGearAffixes.COMBOS.containsKey(p),"valid matching marked target consumes charged alternate");check(m.m_21223_()<hp,"charged real hit remains");
    }finally{m.m_146870_();PactGearAffixes.COMBOS.remove(p);}
   }
   // Horizontal aim into a solid wall: visual beam terminates at wall, no damage/projectile.
   p.m_7678_(x,y,z,0,0);var bow=weapon(7,5);ready(p,wire,bow);var wall=new BlockPos((int)Math.floor(x),(int)Math.floor(y+1.6),(int)Math.floor(z+3));var before=w.m_8055_(wall);
   try{w.m_7731_(wall,Island.block("stone"),3);check(PactGearCombat.cast(p),"blocked bow without target still casts");
    double furthest=wire.particles.stream().mapToDouble(d->d.m_132316_()-z).max().orElseThrow();check(furthest>=1&&furthest<=3.5,"no-target bow beam clipped to block, furthest="+furthest);
   }finally{w.m_7731_(wall,before,3);}
   var shield=TowerKit.make(new Stage(BigInteger.ONE,false,false),14,12);ready(p,wire,shield);check(!PactGearCombat.cast(p)&&wire.particles.isEmpty(),"shield retains no G");
   System.out.println("GEAR FREE CAST FORGE PASS 104 CATALOG 96 ACTUAL HIT 80 FREE MISS 16 LOCK REJECT CHARGE WALL NO MANA NO PROJECTILE NO SPAM");
  }catch(Throwable t){System.out.println("GEAR FREE CAST FORGE FAIL");t.printStackTrace();}
  finally{w.m_6907_().remove(p);w.m_6907_().remove(far);PactGearCombat.CHAINS.remove(p);PactGearAffixes.COMBOS.remove(p);Star.srv=old;}
 }
}

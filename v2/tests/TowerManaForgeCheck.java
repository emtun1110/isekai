package vn.isekai;

import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class TowerManaForgeCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static ServerPlayer actor(MinecraftServer s,ServerLevel level,GameType mode){
  var p=new ServerPlayer(s,level,new GameProfile(UUID.randomUUID(),"TowerManaProbe")){
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override protected void m_142540_(net.minecraft.world.effect.MobEffectInstance e,net.minecraft.world.entity.Entity source){}
   @Override protected void m_141973_(net.minecraft.world.effect.MobEffectInstance e,boolean reapply,net.minecraft.world.entity.Entity source){}
   @Override protected void m_7285_(net.minecraft.world.effect.MobEffectInstance e){}
  };
  // Same in-process network fixture as the existing real profession combat checks.
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_143403_(mode);
  if(level==Isekai.tower(s))Isekai.set(p,"inside",1);
  p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(500);
  return p;
 }
 static void select(ServerPlayer p,int k){
  Isekai.set(p,"job",k>=24?k-23:0);
  Pact.set(p,"base",k<6?k+1:k<24?(k-6)/3+1:1);
  Pact.set(p,"job",k<6||k>=24?0:k-5);
  check(PactJobCombat.kit(p).id()==k,"profession fixture "+k);
 }
 static void join(ServerPlayer p,Isekai.Room room){
  var u=Isekai.id(p);room.party.add(u);room.spire.runs.put(u,new Atlas.Run(0));
 }
 static int regen(ServerPlayer p){return PactShadowCatalog.regen(PactJobCombat.skillLevel(p))+(Star.sec%5==0?PactGearAffixes.total(p,PactGearCatalog.Stat.REGEN):0);}
 static void one(ServerPlayer p,int old,int expected,String why){Pact.set(p,"mana",old);Pact.pulse(p);check(Pact.n(p,"mana")==expected,why+" expected "+expected+", got "+Pact.n(p,"mana"));}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  var server=event.getServer();var previous=Star.srv;int sec=Star.sec,tick=Star.tick;
  var room=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(5),false,false),false);
  room.phase=1;PactAscent.runs.put(room,new PactAscent.Run());
  List<ServerPlayer> party=new ArrayList<>();
  try{
   Star.srv=server;Star.sec=1;
   var tower=Isekai.tower(server);check(tower!=null,"tower dimension must exist");
   // Regression: Adventure casting is legal but prior pulse returned at !free.
   var p=actor(server,tower,GameType.ADVENTURE);join(p,room);party.add(p);select(p,29);
   check(Pact.inSkillTower(p)&&PactAscent.inRoom(p,room)&&!Star.free(p),"legitimate active Adventure tower fixture");
   one(p,0,regen(p),"profession mana restoration in active Adventure Tower");
   // Every profession shares the same pool for its five spells. Test each actual
   // opening/max rank cost deficit, then normal gain and final partial/full cap.
   int costs=0;
   for(int k=0;k<32;k++){
    select(p,k);var kit=PactJobCombat.kit(p);int cap=PactJobCombat.manaCap(p);
    for(var skill:kit.skills())for(int rank:new int[]{1,skill.maxRank()}){
     int left=cap-skill.stats(rank).mana();one(p,left,Math.min(cap,left+regen(p)),"kit="+k+" skill="+skill.name()+" rank="+rank);costs++;
    }
    one(p,cap-1,cap,"partial cap");one(p,cap,cap,"full stays full");
   }
   check(costs==320,"all 32 professions and five skills at two ranks");
   check(regen(p)==5,"natural low-progress rate");
   Isekai.book(p).save("asc",java.math.BigInteger.ONE);
   Isekai.book(p).save("ascN",java.math.BigInteger.valueOf(500));
   check(regen(p)==10,"natural high-progress rate");one(p,0,10,"max progression natural regen");
   // Exact gear affix restoration remains every fifth second, with one pulse only.
   select(p,29);var gear=TowerKit.make(room.plan,8,12);PactGearAffixes.ensure(gear);
   gear.m_41784_().m_128385_(PactGearAffixes.LINES,new int[]{PactGearCatalog.Stat.REGEN.ordinal(),3});
   p.m_8061_(EquipmentSlot.MAINHAND,gear);
   int gearRegen=PactGearAffixes.total(p,PactGearCatalog.Stat.REGEN);check(gearRegen>0,"regen affix fixture");
   Star.sec=4;one(p,0,regen(p),"no affix on second four");Star.sec=5;one(p,0,regen(p),"affix on fifth second");
   one(p,PactJobCombat.manaCap(p)-1,PactJobCombat.manaCap(p),"gear cap");
   // 1..5 party members each gain independently, once per production pulse.
   Star.sec=1;
   for(int count=1;count<=5;count++){
    if(count>1){var q=actor(server,tower,GameType.ADVENTURE);join(q,room);select(q,count);party.add(q);}
    room.solo=count==1;
    for(var q:party)one(q,0,regen(q),"independent party member "+count);
   }
   // Ineligible participants and stale room/restart state must not receive mana.
   PactRescue.down.put(Isekai.id(p),new PactRescue.Down(room,p));one(p,0,0,"fallen");PactRescue.down.remove(Isekai.id(p));
   p.m_21153_(0);one(p,0,0,"dead");p.m_21153_(p.m_21233_());
   p.m_143403_(GameType.SPECTATOR);one(p,0,0,"spectator");p.m_143403_(GameType.ADVENTURE);
   room.phase=0;one(p,0,0,"lobby");room.phase=1;
   PactAscent.runs.remove(room);one(p,0,0,"restart stale inside flag");PactAscent.runs.put(room,new PactAscent.Run());one(p,0,regen(p),"fresh resumed run");
   Isekai.set(p,"inside",0);one(p,0,0,"not inside");Isekai.set(p,"inside",1);
   p.m_143403_(GameType.SURVIVAL);one(p,0,0,"invalid Tower Survival");p.m_143403_(GameType.ADVENTURE);
   Isekai.set(p,"job",0);Pact.set(p,"base",0);Pact.set(p,"job",0);check(PactJobCombat.kit(p)==null,"no profession");one(p,0,0,"no profession, even with weapon");
   // Existing overworld rates and equipment-only mana remain untouched.
   var world=actor(server,server.m_129783_(),GameType.SURVIVAL);select(world,29);world.m_8061_(EquipmentSlot.MAINHAND,gear.m_41777_());
   Star.sec=4;one(world,0,regen(world),"outside normal profession");Star.sec=5;one(world,0,regen(world),"outside gear profession");
   Isekai.set(world,"job",0);Pact.set(world,"base",0);Pact.set(world,"job",0);one(world,0,5+PactGearAffixes.total(world,PactGearCatalog.Stat.REGEN),"outside weapon-only regen retained");
   // Legacy no-kit MP restoration stays intact when this formerly passive weapon gains G.
   var passive=TowerKit.make(room.plan,3,12);world.m_8061_(EquipmentSlot.MAINHAND,passive);
   check(!PactGearCombat.selected(world).m_41619_()&&PactGearCatalog.mana(3,12)==0,"formerly passive rapier now has free G at grade XII");
   one(world,0,5+PactGearAffixes.total(world,PactGearCatalog.Stat.REGEN),"outside former passive weapon regen retained");
   var low=TowerKit.make(room.plan,1,1);world.m_8061_(EquipmentSlot.MAINHAND,low);
   check(PactGearCombat.selected(world).m_41619_(),"low rarity cannot G");
   one(world,0,5+PactGearAffixes.total(world,PactGearCatalog.Stat.REGEN),"outside low-grade regen retained");
   world.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
   world.m_8061_(EquipmentSlot.OFFHAND,TowerKit.make(room.plan,14,12));
   check(PactGearCombat.selected(world).m_41619_(),"offhand shield cannot G");
   one(world,0,5+PactGearAffixes.total(world,PactGearCatalog.Stat.REGEN),"outside shield regen retained");
   world.m_8061_(EquipmentSlot.OFFHAND,ItemStack.f_41583_);one(world,0,0,"no kit or legacy gear");
   System.out.println("LEGACY EQUIPMENT MANA INDEPENDENT OF G PASS");
   // Actual casts of all five support profession skills, then regeneration.
   select(p,29);p.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);Star.sec=1;
   var kit=PactJobCombat.kit(p);
   for(int slot=0;slot<5;slot++){
    PactCareerRuntime.clear(p);Pact.set(p,PactJobCombat.prefix(p,kit)+"r"+slot,1);Pact.set(p,"career1.cd"+slot,0);
    int cap=PactJobCombat.manaCap(p),cost=kit.skills().get(slot).stats(1).mana();Pact.set(p,"mana",cap);
    if(slot==4){PactJobCombat.cast(p,15,false,5);Star.tick+=20;PactJobCombat.pulse();}else PactJobCombat.cast(p,slot,false,slot+1);
    check(Pact.n(p,"mana")==cap-cost,"actual Tower skill paid once "+slot+" left="+Pact.n(p,"mana")+" cost="+cost);
    Pact.pulse(p);check(Pact.n(p,"mana")==Math.min(cap,cap-cost+regen(p)),"actual Tower skill regenerated "+slot);
   }
   System.out.println("TOWER MANA FORGE PASS 32 KITS 320 COST DEFICITS 5 ACTUAL CASTS PARTY 1-5");
  }catch(Throwable t){System.out.println("TOWER MANA FORGE FAIL");t.printStackTrace();}
  finally{for(var p:party){PactRescue.down.remove(Isekai.id(p));PactReturn.away.remove(Isekai.id(p));PactCareerRuntime.clear(p);}PactAscent.runs.remove(room);Star.srv=previous;Star.sec=sec;Star.tick=tick;}
 }
}

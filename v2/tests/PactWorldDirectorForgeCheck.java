package vn.isekai;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.core.BlockPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWorldDirectorForgeCheck {
 static int ticks;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,String n){
  var p=new ServerPlayer(s,l,new GameProfile(UUID.randomUUID(),n)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean b){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
   @Override public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener cb){}
  },p);
  p.m_143403_(GameType.SURVIVAL);p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(d->d.setLevel(40));return p;
 }
 static void run(MinecraftServer s)throws Exception{
  var l=s.m_129783_();var data=PactWorldEventData.get(l);
  PactWorldDirector.homeScanOk=true;PactWorldDirector.pendingHomes.clear();
  var spawn=l.m_220360_();int x=((spawn.m_123341_()+480)&~15)+8,z=(spawn.m_123343_()&~15)+8;
  var pos=new BlockPos(x,176,z);l.m_6325_(x>>4,z>>4);
  s.m_129892_().m_230957_(s.m_129893_(),"fillbiome "+(x-6)+" 168 "+(z-6)+" "+(x+6)+" 184 "+(z+6)+" minecraft:plains");
  for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){
   var p=pos.m_7918_(dx,0,dz);l.m_7731_(p.m_7495_(),Island.block("grass_block"),3);
   for(int y=0;y<=3;y++)l.m_7731_(p.m_7918_(0,y,0),Island.block("air"),3);
  }
  var a=player(s,l,"WorldQAOne");var b=player(s,l,"WorldQATwo");var idle=player(s,l,"WorldQAIdle");
  for(var p:List.of(a,b,idle))p.m_7678_(x-2,176,z,0,0);
  l.m_6907_().addAll(List.of(a,b,idle));
  List<net.minecraft.world.entity.Mob> mobs=new ArrayList<>();
  try{
   need(PactWorldDirector.safeGround(l,pos,true,data),"actual safe site");
   var fakeHome=UUID.randomUUID();data.home(fakeHome,pos);
   need(!PactWorldDirector.safeGround(l,pos,true,data),"home blocks event");data.home(fakeHome,null);
   var plots=Realm.of(s).plots();String tile=Realm.tile(pos.m_7918_(16,0,16));need(!plots.m_128441_(tile),"QA claim vacant");
   plots.m_128359_(tile,"QA");
   try{need(!PactWorldDirector.safeGround(l,pos,true,data),"actual protection recheck");}finally{plots.m_128473_(tile);}
   long now=l.m_46467_();var event=data.schedule(pos,"minecraft:plains",PactWorldRules.Kind.INVASION,now,3);need(event!=null,"schedule");
   need(data.activate(event.id(),event.due()),"activate persisted event");
   mobs=PactWorldDirector.combat(l,data,event);need(mobs.size()==3,"three native event mobs "+mobs.size());
   var boss=mobs.get(0);need(boss.m_19880_().contains(PactWildEvents.BOSS)&&boss.getPersistentData().m_128451_(PactWorldDirector.DIFFICULTY)==3,"boss identity");
   need(boss.m_21233_()>20&&boss.getPersistentData().m_128451_(PactWild.STAR)>=3,"real higher HP "+boss.m_21233_());
   for(var m:mobs)m.m_21557_(true);
   boss.f_19802_=0;need(boss.m_6469_(b.m_269291_().m_269075_(b),15f),"contributor hits");
   boss.f_19802_=0;need(boss.m_6469_(a.m_269291_().m_269075_(a),boss.m_21233_()*12),"native leader killed");
   need(boss.getPersistentData().m_128471_(PactWild.PAID),"managed XP paid");
   String source="world:boss:"+event.id();
   for(var p:List.of(a,b))need(PactTreasure.live(p).visible().stream().filter(row->row.source().equals(source)).count()==1,"one chest meaningful player");
   need(PactTreasure.live(idle).visible().stream().noneMatch(row->row.source().equals(source)),"no idle reward");
   var replay=new net.minecraftforge.event.entity.living.LivingDeathEvent(boss,a.m_269291_().m_269075_(a));
   PactWild.death(replay);TreasureDrops.death(replay);
   for(var p:List.of(a,b))need(PactTreasure.live(p).visible().stream().filter(row->row.source().equals(source)).count()==1,"idempotent");
   System.out.println("WORLD DIRECTOR FORGE PASS real mobs, home/claim, 2 contributions, zero idle, no replay");
  }finally{for(var m:mobs)m.m_146870_();l.m_6907_().removeAll(List.of(a,b,idle));}
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.worldDirectorQA")||++ticks!=100)return;
  try{run(e.getServer());}catch(Throwable t){System.out.println("WORLD DIRECTOR FORGE FAIL");t.printStackTrace();}
 }
}

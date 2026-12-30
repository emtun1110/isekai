package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai.Room;

/** Real generated blocks and actors in a disposable Forge tower. Synthetic participant movements. */
@Mod.EventBusSubscriber(modid="isekai")
public final class SideNativeProbe {
 static final UUID A=new UUID(51,1),B=new UUID(51,2),G=new UUID(51,3);
 static List<ServerPlayer> players;static Map<UUID,ServerPlayer> lookup;
 static void need(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 @SuppressWarnings("unchecked") static void bind(MinecraftServer s)throws Exception{
  var f=PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);
  var g=PlayerList.class.getDeclaredField("f_11197_");g.setAccessible(true);
  players=(List<ServerPlayer>)f.get(s.m_6846_());lookup=(Map<UUID,ServerPlayer>)g.get(s.m_6846_());
 }
 static ServerPlayer actor(MinecraftServer s,ServerLevel l,UUID id,String name){
  var p=new ServerPlayer(s,l,new GameProfile(id,name)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean overlay){}
  };
  p.f_8906_=new ServerGamePacketListenerImpl(s,new Connection(PacketFlow.SERVERBOUND){
   @Override public void m_129512_(Packet<?> x){}
   @Override public void m_243124_(Packet<?> x,PacketSendListener c){}
  },p);
  p.m_143403_(GameType.ADVENTURE);players.add(p);lookup.put(id,p);return p;
 }
 static Room find(PactSidePlan.Kind kind,int id){
  for(int n=1;n<5000;n++){
   var r=new Room(id,new Stage(BigInteger.valueOf(n),false,false),false);
   var m=new PactFrontier.MapRoll(r);
   if(m.side!=null&&m.side.kind==kind&&!r.plan.bossWave(1))return r;
  }
  throw new AssertionError("no deterministic room "+kind);
 }
 static void position(ServerPlayer p,BlockPos pos){p.m_7678_(pos.m_123341_()+.5,80,pos.m_123343_()+.5,0,0);}
 static void use(ServerPlayer p,Room r,PactFrontier.MapRoll m,int slot){
  PactSideTrial.lastClick.remove(Isekai.id(p)); // simulated elapsed input cooldown
  need(PactSideTrial.click(p,r,m,PactSideTrial.control(r,m,slot)),"physical control");
 }
 static void run(MinecraftServer s,ServerLevel l,ServerPlayer a,ServerPlayer b,ServerPlayer guest,PactSidePlan.Kind kind,int roomId){
  var r=find(kind,roomId);var m=PactFrontier.map(r);var plan=m.side;
  r.phase=1;r.seconds=30;r.expected=1;r.solo=kind==PactSidePlan.Kind.MIRRORS;
  r.party.add(A);if(!r.solo)r.party.add(B);
  PactRoomSession.game().rooms.put(roomId,r);PactAscent.runs.put(r,new PactAscent.Run());
  PactRoomSession.hold(l,r,-14,14);
  for(var chunk:PactRoomSession.leases.get(r).chunks())l.m_6325_(chunk.f_45578_,chunk.f_45579_);
  PactFrontier.build(l,r);m.built=true;
  position(a,PactSideTrial.at(r,m,0,80,0));position(b,PactSideTrial.at(r,m,0,80,0));position(guest,PactSideTrial.at(r,m,0,80,0));
  Isekai.set(a,"inside",1);Isekai.set(b,"inside",1);Isekai.set(guest,"inside",1);
  r.spire.enter(r,a);if(!r.solo)r.spire.enter(r,b);
  need(PactSideTrial.geometry(l,r,m)&&PactSideTrial.install(l,r,m),"real chamber geometry and controls "+kind);
  var ownerTag=new net.minecraft.nbt.CompoundTag();
  var stageCheck=new Stage(java.math.BigInteger.valueOf(125),false,false);
  var soloTag=new net.minecraft.nbt.CompoundTag();soloTag.m_128405_("round",1);
  ownerTag.m_128365_(PactTowerView.checkpointKey(stageCheck,true),soloTag);
  need(PactTowerView.savedRound(ownerTag,stageCheck,true)==1&&PactTowerView.savedRound(ownerTag,stageCheck,false)==0,"solo/team checkpoint preview separation");
  var coins=Isekai.book(a).read("coin");var depth=Isekai.book(a).depth();
  need(!PactSideTrial.click(guest,r,m,PactSideTrial.center(r,m)),"outsider cannot use chamber");
  if(kind==PactSidePlan.Kind.BELLS){
   for(int i=0;i<3;i++)need(PactSideTrial.block(l,PactSideTrial.control(r,m,i)).equals("bell"),"actual bell block");
   use(a,r,m,plan.pattern[0]);need(plan.progress==1,"first bell");
   for(int i=1;i<4;i++)use(b,r,m,plan.pattern[i]);
   need(plan.done&&plan.helpers.containsAll(List.of(A,B)),"correct sequence shared");
   use(a,r,m,plan.pattern[0]);need(plan.progress==4,"terminal no repeat");
  }else if(kind==PactSidePlan.Kind.MIRRORS){
   for(int i=0;i<3;i++){
    need(PactSideTrial.block(l,PactSideTrial.control(r,m,i)).equals("white_stained_glass"),"actual mirror");
    for(int tries=0;tries<4&&!plan.done&&plan.turns[i]!=plan.pattern[i];tries++)use(a,r,m,i);
   }
   need(plan.done&&plan.matched()==3,"solo simultaneous-safe mirror rotations");
  }else{
   var first=PactSideTrial.actor(l,r,m,true);need(first!=null,"actual NPC created");
   need(PactSideTrial.actor(l,r,m,true)==first,"same actor, never duplicate");
   var target=PactSideTrial.waypoint(r,m,1);
   position(a,target);PactSummit.fill(l,r,m.x-1,80,m.z+m.side.sign,m.x-1,80,m.z+m.side.sign,"stone");
   for(long tick=4;tick<200;tick+=4)PactSideTrial.escort(l,r,m,List.of(a),tick);
   need(plan.progress==0,"blocked NPC cannot falsely complete");
   PactSummit.fill(l,r,m.x-1,80,m.z+m.side.sign,m.x-1,80,m.z+m.side.sign,"air");
   for(int stage=0;stage<3;stage++){
    position(stage==0?a:b,PactSideTrial.waypoint(r,m,stage+1));
    for(long tick=4;tick<600&&plan.progress==stage;tick+=4)
     PactSideTrial.escort(l,r,m,List.of(stage==0?a:b),tick);
    need(plan.progress==stage+1,"NPC actually reached shelter "+stage);
   }
   need(plan.done&&plan.helpers.containsAll(List.of(A,B))&&PactSideTrial.actor(l,r,m,false)==null,"escort completed once and NPC retired");
  }
  need(r.phase==1&&r.expected==1&&r.dead==0&&Isekai.book(a).depth().equals(depth)&&Isekai.book(a).read("coin").equals(coins),"no main progression/economy mutation");
  var copy=new Room(r.id,r.plan,false);PactFrontier.restoreSnapshot(copy,PactFrontier.snapshot(r));
  need(PactFrontier.map(copy).side.done&&PactFrontier.map(copy).side.helpers.equals(plan.helpers),"actual NBT restore");
  need(PactSideTrial.personal(a).contains(kind.title)&&!PactSideTrial.personal(guest).contains(kind.title),"only contributing account gets saved achievement");
  PactRoomSession.retire(r);PactRoomSession.game().rooms.remove(roomId);PactAscent.runs.remove(r);PactFrontier.maps.remove(r);
  System.out.println("SIDE NATIVE "+kind+" PASS floor="+r.plan.depth);
 }
 @SubscribeEvent public static void ready(ServerStartedEvent e){
  var s=e.getServer();var l=Isekai.tower(s);
  try{
   bind(s);var a=actor(s,l,A,"SideQAOwner");var b=actor(s,l,B,"SideQAHelper");var guest=actor(s,l,G,"SideQAVisitor");
   int id=0;for(var k:PactSidePlan.Kind.values())run(s,l,a,b,guest,k,++id);
   System.out.println("SIDE NATIVE PASS");
  }catch(Throwable ex){ex.printStackTrace();System.out.println("SIDE NATIVE FAIL "+ex);throw new RuntimeException(ex);}
  finally{if(players!=null)players.removeIf(p->Set.of(A,B,G).contains(Isekai.id(p)));if(lookup!=null)for(var id:List.of(A,B,G))lookup.remove(id);}
 }
}

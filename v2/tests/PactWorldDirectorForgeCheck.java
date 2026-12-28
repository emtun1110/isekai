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
   data.remove(event.id());
   noncombat(s,l,data,x+320,z);
   if(Boolean.getBoolean("isekai.worldRestartQA")){
    var journal=data.schedule(pos.m_7918_(960,0,0),"minecraft:forest",PactWorldRules.Kind.METEOR,l.m_46467_(),2);
    need(journal!=null&&data.activate(journal.id(),journal.due()),"persist active event");
    need(data.progress(journal.id(),new UUID(334,1),0)==1,"persist progress");
   }
   System.out.println("WORLD DIRECTOR FORGE PASS real mobs, home/claim, 2 contributions, zero idle, five-player meteor, native merchant, no replay");
  }finally{for(var m:mobs)m.m_146870_();l.m_6907_().removeAll(List.of(a,b,idle));}
 }
 static BlockPos flat(ServerLevel l,int x,int z){
  var pos=new BlockPos(x,176,z);l.m_6325_(x>>4,z>>4);
  for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){
   var p=pos.m_7918_(dx,0,dz);l.m_7731_(p.m_7495_(),Island.block("grass_block"),3);
   for(int y=0;y<3;y++)l.m_7731_(p.m_7918_(0,y,0),Island.block("air"),3);
  }return pos;
 }
 static void noncombat(MinecraftServer s,ServerLevel l,PactWorldEventData data,int x,int z)throws Exception{
  var pos=flat(l,x,z);long now=l.m_46467_();
  var meteor=data.schedule(pos,"minecraft:plains",PactWorldRules.Kind.METEOR,now,1);
  need(meteor!=null&&data.activate(meteor.id(),meteor.due()),"meteor activation");
  var party=new ArrayList<ServerPlayer>();
  for(int i=0;i<5;i++)party.add(player(s,l,"WorldMeteorQA"+i));
  for(int i=0;i<3;i++){
   var node=PactWorldDirector.node(l,data,meteor,i);need(node!=null,"safe meteor node");
   var block=node.m_7495_();
   for(var p:party){
    p.m_7678_(node.m_123341_()+.5,node.m_123342_(),node.m_123343_()+.5,0,0);
    var hit=new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(block.m_123341_()+.5,block.m_123342_()+1,block.m_123343_()+.5),net.minecraft.core.Direction.UP,block,false);
    for(int repeat=0;repeat<2;repeat++){
     var click=new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p,net.minecraft.world.InteractionHand.MAIN_HAND,block,hit);
     PactWorldDirector.collect(click);need(click.isCanceled(),"meteor actual block interaction");
    }
   }
  }
  for(var p:party)need(PactTreasure.live(p).visible().stream().filter(row->row.source().equals("world:event:"+meteor.id())).count()==1,"one meteor receipt for each of five contributors");
  data.remove(meteor.id());
  var tradePos=flat(l,x+320,z);
  var merchant=data.schedule(tradePos,"minecraft:plains",PactWorldRules.Kind.MERCHANT,now,1);
  need(merchant!=null,"merchant schedule");
  var trader=PactWorldDirector.trader(l,merchant);
  need(trader!=null&&data.activate(merchant.id(),merchant.due()),"native wandering merchant created with offers");
  need(trader.m_6084_()&&trader.m_19880_().contains(PactWorldDirector.TRADER)&&!trader.m_6616_().isEmpty(),"native merchant offers");
  trader.m_146870_();data.remove(merchant.id());
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.worldDirectorQA")||++ticks!=100)return;
  try{run(e.getServer());}catch(Throwable t){System.out.println("WORLD DIRECTOR FORGE FAIL");t.printStackTrace();}
 }
}

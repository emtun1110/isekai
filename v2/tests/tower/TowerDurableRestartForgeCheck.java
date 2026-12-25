package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerDurableRestartForgeCheck {
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int tick=-1; static String mode;
 static final UUID CLAIM=UUID.fromString("33000000-0000-4000-8000-000000000099");
 static ServerPlayer p(net.minecraft.server.MinecraftServer s,ServerLevel l,UUID id,String name){
  var p=new ServerPlayer(s,l,new com.mojang.authlib.GameProfile(id,name)){
    @Override public void m_213846_(net.minecraft.network.chat.Component c){}
    @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean b){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){@Override public void m_129512_(net.minecraft.network.protocol.Packet<?> p){}@Override public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener c){}},p);
  return p;
 }
 static net.minecraft.world.level.storage.PlayerDataStorage storage(net.minecraft.server.MinecraftServer s)throws Exception{var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (net.minecraft.world.level.storage.PlayerDataStorage)f.get(s.m_6846_());}
 static UUID uid(int i){return UUID.fromString(String.format("33000000-0000-4000-8000-%012d",i));}
 static final UUID ID=UUID.fromString("33000000-0000-4000-8000-000000000001");
 @SubscribeEvent public static void start(ServerStartedEvent e){mode=System.getProperty("isekai.durableQA","");if(!mode.isEmpty())tick=0;}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){if(tick<0||e.phase!=TickEvent.Phase.END||++tick!=30)return;try{
  var s=e.getServer();var l=Isekai.tower(s);var g=PactRoomSession.game();
  if(mode.equals("seed")){
   var r=new Isekai.Room(2,new Stage(BigInteger.valueOf(25),false,false),false);r.solo=false;r.party.add(ID);for(int i=2;i<=5;i++)r.party.add(uid(i));
   g.rooms.put(r.id,r);var a=new PactAscent.Run();PactAscent.runs.put(r,a);
   var p=p(s,l,ID,"DurableQA");
   p.m_7678_(r.x+.5,80,4.5,0,0);Isekai.set(p,"inside",1);r.spire.enter(r,p);var team=new ArrayList<ServerPlayer>();team.add(p);
   for(int i=2;i<=5;i++){var q=p(s,l,uid(i),"Durable"+i);q.m_7678_(r.x+.5+i-3,80,4.5,0,0);Isekai.set(q,"inside",1);r.spire.enter(r,q);team.add(q);}
   a.count=5;
   req(new ArenaCache().prepare(l,r),"arena");PactTerrain.start(l,r,team);r.phase=r.plan.waves-1;r.seconds=61;
   req(Isekai.wave(l,r),"boss wave");var life=Titan.alive.get(r.chief);req(life!=null,"boss");life.phase=2;life.hp=life.ceiling()-1;life.turn=7;life.wait=3;r.chief.m_21153_(Titan.proxy(r.chief,life));
   for(var u:r.party){a.hits.add(u);PactReturn.away.put(u,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,12,"DurableQA",2,"25",.6f,0));}
   // A separate earned offline reward is not part of the unfinished journal.
   var won=new Isekai.Room(3,new Stage(BigInteger.valueOf(5),false,false),false);won.solo=false;
   var ref=p(s,l,uid(90),"ReceiptRef");var claimant=p(s,l,CLAIM,"ReceiptClaim");
   for(var q:List.of(ref,claimant)){q.m_7678_(won.x+.5,80,4.5,0,0);Isekai.set(q,"inside",1);Isekai.book(q).save("floor",BigInteger.valueOf(4));Isekai.book(q).save("best",BigInteger.valueOf(4));won.party.add(Isekai.id(q));won.spire.enter(won,q);}
   g.rooms.put(won.id,won);var earned=new PactAscent.Run();PactAscent.runs.put(won,earned);earned.count=2;earned.hits.addAll(won.party);
   req(new ArenaCache().prepare(l,won),"receipt arena");PactTerrain.start(l,won,List.of(ref,claimant));won.phase=won.plan.waves-1;won.seconds=62;req(Isekai.wave(l,won),"receipt native boss");
   PactReturn.logout(won,CLAIM,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(claimant));
   Titan.alive.get(won.chief).hp=0;
   for(var foe:l.m_6443_(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(won.x-52,70,-52,won.x+52,100,52),v->v.m_6084_()&&v.m_19880_().contains("ik_foe")&&v.m_19880_().contains("ik_room_"+won.id)))foe.m_6667_(foe.m_269291_().m_269075_(ref));
   req(won.dead==won.expected,"native victory slots");var online=new ArrayList<ServerPlayer>();online.add(ref);PactRescue.step(l,won,online,g);req(earned.victory,"actual victory");
   g.win(ref,won);req(PactCheckpoint.find(Pact.world(ref).m_128469_(PactCheckpoint.owner(CLAIM)),earned.ticket)!=null,"earned offline unclaimed receipt");
   storage(s).m_78433_(claimant);java.nio.file.Files.writeString(java.nio.file.Path.of("durable-receipt.txt"),earned.ticket+" "+Isekai.book(claimant).coin());
   // Deliberately leave the already-mailed offline seat in the still-live
   // room at stop, to prove the journal excludes a settled recipient even
   // before ordinary room cleanup. Its receipt remains separately durable.
   req(earned.mailedRecipients.contains(CLAIM),"receipt accepted before stop");
   java.nio.file.Files.writeString(java.nio.file.Path.of("durable-expected.txt"),Isekai.id(r.chief)+" "+life.hp+" "+life.phase+" "+a.ticket);
   System.out.println("TOWER DURABLE SEED "+Isekai.id(r.chief)+" "+life.hp+" "+a.ticket);
  }else{
   var read=java.nio.file.Files.readString(java.nio.file.Path.of("durable-expected.txt")).split(" ");
   var r=g.rooms.get(2);req(r!=null&&r.party.size()==5&&r.party.contains(ID)&&r.party.stream().allMatch(u->PactReturn.eligible(r,u)),"durable full five seats");
   req(r.chief!=null&&Isekai.id(r.chief).toString().equals(read[0]),"exact native chief UUID");
   req(l.m_6443_(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(r.x-52,70,-52,r.x+52,100,52),v->v.m_6084_()&&v.m_19880_().contains("ik_chief")&&v.m_19880_().contains("ik_room_"+r.id)).size()==1,"one native chief after disk reload");
   var life=Titan.alive.get(r.chief);req(life!=null&&life.hp==Long.parseLong(read[1])&&life.phase==2&&life.turn==7&&life.wait==3,"exact boss state");
   req(PactAscent.runs.get(r).ticket.equals(read[3])&&PactAscent.runs.get(r).hits.contains(ID),"attempt/credit identity retained");
   for(int i=1;i<=5;i++){var q=p(s,l,uid(i),"Durable"+i);Isekai.set(q,"inside",1);q.m_7678_(r.x+.5,80,4.5,0,0);g.login(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(q));req(!PactReturn.waiting(r,uid(i))&&Isekai.val(q,"inside")==1&&!g.retreat.contains(uid(i))&&r.chief!=null&&Isekai.id(r.chief).toString().equals(read[0]),"actual login resume seat "+i);}
   var receipt=java.nio.file.Files.readString(java.nio.file.Path.of("durable-receipt.txt")).split(" ");var claimant=p(s,s.m_129783_(),CLAIM,"ReceiptClaim");
   req(storage(s).m_78435_(claimant)!=null,"offline player data persisted");
   req(PactCheckpoint.find(Pact.world(claimant).m_128469_(PactCheckpoint.owner(CLAIM)),receipt[0])!=null,"unclaimed receipt persisted separately");
   var before=Isekai.book(claimant).coin();PactCheckpoint.claim(claimant);var after=Isekai.book(claimant).coin();PactCheckpoint.claim(claimant);
   req(after.compareTo(before)>0&&after.equals(Isekai.book(claimant).coin())&&Isekai.book(claimant).depth().intValue()==5,"exactly-once earned receipt");
   req(g.rooms.get(3)==null,"earned encounter not resurrected");
   Isekai.clean(l,r);g.rooms.remove(r.id);
   System.out.println("TOWER DURABLE RESTART PASS five seats exact native boss and independently earned mail once");
  }
 }catch(Throwable x){System.out.println("TOWER DURABLE FAIL "+x);x.printStackTrace();}tick=-1;}
}

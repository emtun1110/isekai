package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.PacketSendListener;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class ApprovedCatDadNativeQA {
 static int ticks;
 static void need(boolean x,String reason){if(!x)throw new AssertionError(reason);}
 @SuppressWarnings("unchecked") static void run(MinecraftServer s)throws Exception{
  var f=PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);
  var g=PlayerList.class.getDeclaredField("f_11197_");g.setAccessible(true);
  var players=(List<ServerPlayer>)f.get(s.m_6846_());var lookup=(Map<UUID,ServerPlayer>)g.get(s.m_6846_());
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"CosmeticYsmQA")){
   @Override public void m_213846_(Component x){System.out.println("QA MSG "+x.getString());}
   @Override public void m_5661_(Component x,boolean overlay){}
  };
  p.f_8906_=new ServerGamePacketListenerImpl(s,new Connection(PacketFlow.SERVERBOUND){
   @Override public void m_129512_(Packet<?> p){}
   @Override public void m_243124_(Packet<?> p,PacketSendListener c){}
  },p);
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
  players.add(p);lookup.put(p.m_20148_(),p);
  var previous=PactCosmeticServer.allowed;
  need(previous.size()==1&&previous.get("C005")!=null&&previous.get("C005").modelId().equals("C005_CatDad.ysm"),"approved exact public entry");
  need(PactCosmeticServer.personal.isEmpty(),"no private mode");
  try{
   var wallet=PactGift3.wallet(p);new Journey(wallet).save("coin",BigInteger.valueOf(100000));PactGift3.save(p,wallet);
   need(PactCosmeticServer.ysm(p),"native YSM config/root");
   need((PactCosmeticServer.availableMask(p)&1L)==1L,"authorized fixture available");
   need("UNAVAILABLE".equals(PactCosmeticServer.equip(p,0)),"unowned cannot equip");
   PactCosmeticServer.allowed=PactCosmeticAuthority.parse(List.of("C005\tmissing_model_test_9876\thttps://example.test/fixture"));
   need(PactCosmeticServer.availableMask(p)==0,"missing model hidden");
   need("UNAVAILABLE".equals(PactCosmeticServer.buy(p,0))&&Isekai.book(p).coin().equals(BigInteger.valueOf(100000))&&PactCosmeticServer.ownedMask(p)==0,"missing model never charges");
   PactCosmeticServer.allowed=previous;
   System.out.println("NATIVE YSM FIXTURE unowned blocked; result="+PactCosmeticServer.buy(p,0)+" balance="+Isekai.book(p).coin()+" owned="+PactCosmeticServer.ownedMask(p));
   need(Isekai.book(p).coin().equals(BigInteger.valueOf(50000))&&PactCosmeticServer.ownedMask(p)==1L,"actual purchase charged exactly once");
   need("OWNED".equals(PactCosmeticServer.buy(p,0)),"duplicate no charge");
   String eq=PactCosmeticServer.equip(p,0);System.out.println("NATIVE YSM FIXTURE equip "+eq);
   need("EQUIPPED".equals(eq),"native wear command accepted");
   need("RESET".equals(PactCosmeticServer.reset(p)),"native reset");
   System.out.println("NATIVE YSM FIXTURE PASS (synthetic player, real YSM server; no rendering)");
  }finally{PactCosmeticServer.allowed=previous;players.remove(p);lookup.remove(p.m_20148_());}
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.approvedCatDadQA")||++ticks!=100)return;
  try{run(e.getServer());}catch(Throwable t){System.out.println("NATIVE YSM FIXTURE FAIL");t.printStackTrace();}
 }
}


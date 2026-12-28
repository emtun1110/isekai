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
public final class PrivateYsmForgeCheck {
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
  var old=PactCosmeticServer.allowed;boolean whitelist=s.m_6846_().m_11311_();
  try{
   PactCosmeticServer.allowed=Map.of();
   need(s.m_129797_(),"online authentication");
   need(PactCosmeticServer.personal.size()==58,"exact private profile loaded");
   s.m_6846_().m_6628_(true);
   need(PactCosmeticServer.ysm(p),"native YSM root and lock");
   long mask=(1L<<58)-1;var ids=PactCosmeticServer.loadedModels(p);
   need(PactCosmeticServer.availableMask(p)==mask,"all 58 exact native IDs, loaded="+ids.size());
   var wallet=PactGift3.wallet(p);new Journey(wallet).save("coin",BigInteger.valueOf(100_000_000));PactGift3.save(p,wallet);
   int index=0;
   for(int i=0;i<58;i++)if(PactCosmeticCatalog.models().get(i).code().equals("C033"))index=i;
   var item=PactCosmeticCatalog.models().get(index);need(item.code().equals("C033"),"private noncommercial virtual progression fixture");
   need("UNAVAILABLE".equals(PactCosmeticServer.equip(p,index)),"unowned cannot equip");
   need("PURCHASED".equals(PactCosmeticServer.buy(p,index)),"native personal virtual unlock");
   need(Isekai.book(p).coin().equals(BigInteger.valueOf(100_000_000L-item.price())),"same xu price");
   need("OWNED".equals(PactCosmeticServer.buy(p,index)),"repeat no charge");
   need("EQUIPPED".equals(PactCosmeticServer.equip(p,index)),"native wear");
   need("RESET".equals(PactCosmeticServer.reset(p)),"reset");
   s.m_6846_().m_6628_(false);
   need(PactCosmeticServer.availableMask(p)==0&&"UNAVAILABLE".equals(PactCosmeticServer.equip(p,index)),"public whitelist disabled -> private unlock/equip denied");
   System.out.println("PRIVATE YSM FORGE PASS 58 native IDs, virtual purchase, equip, replay, whitelist guard; synthetic player, no Windows rendering");
  }finally{PactCosmeticServer.allowed=old;s.m_6846_().m_6628_(whitelist);players.remove(p);lookup.remove(p.m_20148_());}
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.privateYsmQA")||++ticks!=100)return;
  try{run(e.getServer());}catch(Throwable t){System.out.println("PRIVATE YSM FORGE FAIL");t.printStackTrace();}
 }
}

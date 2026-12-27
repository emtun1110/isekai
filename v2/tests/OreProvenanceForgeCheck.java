package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class OreProvenanceForgeCheck {
 static void req(boolean b,String why){if(!b)throw new AssertionError(why);}
 @SubscribeEvent public static void checkOreProvenance(ServerStartedEvent e){
  String mode=System.getenv("ISEKAI_ORE_QA");
  if(mode==null)return;
  var previous=Star.srv;Star.srv=e.getServer();
  try{
   var server=e.getServer();var level=server.m_129783_();var other=server.m_129880_(Level.f_46429_);
   var origin=new BlockPos(-17,300,-17);
   var placed=origin.m_7918_(1,0,0);var fresh=origin.m_7918_(2,0,0);
   var stone=Island.block("stone");var ore=Island.block("copper_ore");
   var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"OreQA")){
    @Override public void m_213846_(net.minecraft.network.chat.Component c){}
    @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   };
   // Synthetic player can emit genuine RPG XP sync during natural ore credit.
   // Fixture transport captures/drops packets without affecting event semantics.
   var wire=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
    @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> pkt){}
    @Override public void m_243124_(net.minecraft.network.protocol.Packet<?> pkt,net.minecraft.network.PacketSendListener cb){}
   };p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,wire,p);
   p.m_7678_(origin.m_123341_()+.5,300,origin.m_123343_()+.5,0,0);
   Isekai.set(p,"race",1);Isekai.set(p,"job",1);PactJourney.daily(p);
   Isekai.book(p).save("coin",BigInteger.valueOf(1000));
   Pact.set(p,"mission",5);Pact.set(p,"due",Star.now()+1800);Pact.set(p,"ticket",12345);PactField.begin(p,4);
   Pact.partyIndex=new HashMap<>();Pact.partyIndex.put(Pact.key(p),List.of(p));
   if("write".equals(mode)){
    level.m_7731_(placed,stone,3);var snap=BlockSnapshot.create(level.m_46472_(),level,placed);
    level.m_7731_(placed,ore,3);var event=new BlockEvent.EntityPlaceEvent(snap,stone,p);
    req(!MinecraftForge.EVENT_BUS.post(event),"successful event");
    req(PactOreProvenance.isPlaced(level,placed),"ore marked");
    req(!PactOreProvenance.isPlaced(other,placed),"dimension isolation");
    level.m_8895_().m_78151_();System.out.println("ORE PROVENANCE FORGE PASS write");
   }else if("read".equals(mode)){
    req(PactOreProvenance.isPlaced(level,placed),"mark restored after restart");
    req(!PactOreProvenance.isPlaced(other,placed),"dimension isolation after restart");
    int progress=Pact.n(p,"progress");int wallet=Isekai.book(p).coin().intValueExact();
    for(int i=0;i<36;i++){
     var fakeBreak=new BlockEvent.BreakEvent(level,placed,ore,p);req(!PactGuildOreGuard.allow(fakeBreak),"placed ore denied to guild");MinecraftForge.EVENT_BUS.post(fakeBreak);
     level.m_7731_(placed,stone,3);var snap=BlockSnapshot.create(level.m_46472_(),level,placed);
     level.m_7731_(placed,ore,3);MinecraftForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snap,stone,p));
    }
    req(Pact.n(p,"progress")==progress&&Isekai.book(p).coin().intValueExact()==wallet,"placed repeats ignored");
    req(!PactOreProvenance.isPlaced(level,fresh),"untouched source eligible");
    level.m_7731_(fresh,ore,3);var realBreak=new BlockEvent.BreakEvent(level,fresh,ore,p);req(PactGuildOreGuard.allow(realBreak),"natural ore eligible for guild");MinecraftForge.EVENT_BUS.post(realBreak);
    req(Pact.n(p,"progress")==progress+1,"natural ore credits once");
    System.out.println("ORE PROVENANCE FORGE PASS read");
   }
  }catch(Throwable t){System.out.println("ORE PROVENANCE FORGE FAIL");t.printStackTrace();}finally{Pact.partyIndex=null;Star.srv=previous;}
 }
}

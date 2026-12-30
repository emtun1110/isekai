package vn.isekai;

import java.util.*;
import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactEnergyForgeCheck {
 static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static final class Wire extends Connection{
  final List<Integer> nativeMana=new ArrayList<>();
  Wire(){super(PacketFlow.SERVERBOUND);}
  @Override public void m_129512_(Packet<?> packet){
   if(packet instanceof ClientboundCustomPayloadPacket p&&p.getName().toString().equals("irons_spellbooks:messages")){
    var payload=new FriendlyByteBuf(p.getInternalData().duplicate());
    payload.m_130242_(); // official channel message discriminator
    if(payload.readableBytes()==4)nativeMana.add(payload.readInt());
   }
  }
  @Override public void m_243124_(Packet<?> packet,net.minecraft.network.PacketSendListener callback){m_129512_(packet);}
 }
 static ServerPlayer player(MinecraftServer s,Wire wire){
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"EnergyProbe")){
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override protected void m_142540_(net.minecraft.world.effect.MobEffectInstance e,net.minecraft.world.entity.Entity source){}
   @Override protected void m_141973_(net.minecraft.world.effect.MobEffectInstance e,boolean reapply,net.minecraft.world.entity.Entity source){}
   @Override protected void m_7285_(net.minecraft.world.effect.MobEffectInstance e){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,wire,p);
  p.m_143403_(GameType.SURVIVAL);
  var spawn=s.m_129783_().m_220360_();p.m_7678_(spawn.m_123341_()+.5,309,spawn.m_123343_()+.5,0,0);
  p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(100);
  Isekai.set(p,"job",3);
  need(PactJobCombat.shadow(p),"Ảnh Bộ fixture");
  Pact.set(p,PactJobCombat.prefix(p,PactJobCombat.kit(p))+"r0",1);
  Pact.set(p,"hud",1);
  return p;
 }
 static void genericHeal(MinecraftServer s,ServerPlayer p){
  var ally=player(s,new Wire());var players=List.of(p,ally);
  p.m_19880_().add("i2den");ally.m_19880_().add("i2den");
  var state=PactNova.state(p);long time=PactNova.time(p);
  try{
   var data=MagicData.getPlayerMagicData(p);int cap=PactCharacterMana.cap(p);ally.m_21153_(5);
   Pact.set(p,"mana",100);data.setMana(0);
   need(PactNova.aid(p,state,time,players)==0&&ally.m_21223_()==5&&Pact.n(p,"mana")==100,"legacy generic heal cannot use profession MP");
   Pact.set(p,"mana",0);data.setMana(cap);
   need(PactNova.aid(p,state,time,players)==1&&ally.m_21223_()==11&&PactCharacterMana.current(p)==cap-20&&Pact.n(p,"mana")==0,"generic heal retains 6 HP and charges only Mana");
   ally.m_21153_(5);
   need(PactNova.aid(p,state,time,players)==0&&ally.m_21223_()==5&&PactCharacterMana.current(p)==cap-20,"generic heal cooldown unchanged");
  }finally{
   p.m_19880_().remove("i2den");ally.m_19880_().remove("i2den");PactNova.states.remove(Star.id(p));
  }
 }
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  var server=event.getServer();var old=Star.srv;Star.srv=server;
  var wire=new Wire();var p=player(server,wire);
  try{
   var data=MagicData.getPlayerMagicData(p);int cap=PactCharacterMana.cap(p);
   need(cap>=20,"real Iron attribute cap "+cap);data.setMana(cap);Pact.set(p,"mana",0);wire.nativeMana.clear();
   need(!PactCharacterMana.canSpend(p,-1)&&!PactCharacterMana.spend(p,cap+1),"reject invalid/insufficient");
   need(PactCharacterMana.spend(p,0)&&wire.nativeMana.isEmpty(),"zero cost sends no fake mutation");
   PactJobCombat.cast(p,0,false,1);
   need(!PactShadowVeil.active(p)&&Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==cap,"full Mana cannot fund empty profession MP");
   wire.nativeMana.clear();
   need(PactCharacterMana.canSpend(p,10)&&PactCharacterMana.spend(p,10),"real Mana with zero MP can spend");
   need(data.getMana()==cap-10&&Pact.n(p,"mana")==0,"character mana debit independent");
   need(wire.nativeMana.size()==1&&wire.nativeMana.get(0)==cap-10,"actual official SyncManaPacket payload "+wire.nativeMana);
   data.addMana(-2);need(PactCharacterMana.current(p)==cap-12,"native spell mana shared with wrapper");
   data.setMana(0);int mpCap=PactJobCombat.manaCap(p);Pact.set(p,"mana",mpCap);
   need(!PactCharacterMana.spend(p,1)&&Pact.n(p,"mana")==mpCap,"full MP cannot fund empty character Mana");
   int cost=PactJobCombat.kit(p).skills().get(0).stats(1).mana();PactJobCombat.cast(p,0,false,1);
   need(PactShadowVeil.active(p)&&Pact.n(p,"mana")==mpCap-cost&&data.getMana()==0,"actual profession cast debits only MP");
   PactCharacterMana.pulse(p);need(data.getMana()==0,"no duplicate native regeneration");
   PactShadowVeil.cancel(p);
   genericHeal(server,p);
   data.setMana(17);Pact.set(p,"mana",31);
   String[] profile=PactStatus.summary(p).substring(1).split("\n",-1);
   String[] fields=profile[0].split(" • ",-1);
   need(fields[3].equals("MP "+PactStatus.mp(p))&&fields[7].equals("Mana 17/"+cap),"separate profile and stable field positions "+profile[0]);
   String[] frame=PactWire.snapshot(p).split("\n",-1);
   need(frame.length>=16&&frame[1].equals("31/"+mpCap),"stable profession field and party/boss positions");
   need(PactEnergyWire.mp(frame,true,profile,true).current()==31&&PactEnergyWire.mana(profile,true).current()==17,"client parser reads both only");
   var nbt=new net.minecraft.nbt.CompoundTag();data.saveNBTData(nbt,p.m_284548_().m_9598_());
   var restored=player(server,new Wire());
   Isekai.data(restored).m_128391_(Isekai.data(p).m_6426_());
   MagicData.getPlayerMagicData(restored).loadNBTData(nbt,restored.m_284548_().m_9598_());
   need(PactCharacterMana.current(restored)==17&&Pact.n(restored,"mana")==31,"both native and persisted pools restore independently");
   System.out.println("ENERGY NATIVE PASS character=17 profession=31 cap="+cap+" mpCap="+mpCap+" packet="+wire.nativeMana);
  }catch(Throwable t){t.printStackTrace();System.out.println("ENERGY NATIVE FAIL "+t);}
  finally{PactShadowVeil.cancel(p);Star.srv=old;}
 }
}

package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class GearCooldownForgeCheck {
 static void check(boolean b,String what){if(!b)throw new AssertionError(what);}
 static ServerPlayer player(MinecraftServer s,UUID id){return player(s,s.m_129783_(),id);}
 static ServerPlayer player(MinecraftServer s,net.minecraft.server.level.ServerLevel level,UUID id){
  var p=new ServerPlayer(s,level,new GameProfile(id,"CooldownProbe")){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  return p;
 }
 static long deadline(ItemStack stack){return stack.m_41784_().m_128454_(PactGearCooldown.ITEM_READY);}
 static void equip(ServerPlayer p,ItemStack stack){p.m_8061_(EquipmentSlot.MAINHAND,stack);PactGearCombat.tick(p);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var old=Star.srv;
  try{
   Star.srv=server;var p=player(server,UUID.randomUUID());var w=p.m_284548_();
   var stage=new Stage(BigInteger.valueOf(500),false,false);
   var a=TowerKit.make(stage,1,12);var b=TowerKit.make(stage,8,5);PactGearAffixes.ensure(a);PactGearAffixes.ensure(b);
   var copiedBefore=a.m_41777_();
   double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;p.m_7678_(x,309,z,0,0);
   Pact.set(p,"mana",0);equip(p,a);check(PactGearCombat.cast(p),"directional A accepted");
   long aEnd=deadline(a);check(aEnd>System.currentTimeMillis()&&PactGearCombat.ready(p)>0&&Pact.n(p,"mana")==0,"A own timer no mana");
   equip(p,b);check(PactGearCombat.ready(p)==0,"unused B immediately ready");
   check(PactGearCombat.cast(p),"B can cast while A cooling");long bEnd=deadline(b);
   check(bEnd>aEnd&&deadline(a)==aEnd,"B independent, A unchanged");
   equip(p,a);check(PactGearCombat.ready(p)>0&&!PactGearCombat.cast(p),"A remains blocked when returning");
   check(deadline(a)==aEnd,"repeated attempts never extend A");
   equip(p,copiedBefore);check(PactGearCombat.ready(p)>0&&deadline(copiedBefore)==aEnd,"pre-cast inventory copy shares seed journal");
   equip(p,ItemStack.f_41583_);check(PactGearCombat.ready(p)==0&&!PactGearCombat.cast(p),"empty hand no active G");
   var shield=TowerKit.make(stage,14,12);equip(p,shield);check(PactGearCombat.ready(p)==0&&!PactGearCombat.cast(p),"passive only");
   equip(p,b);check(deadline(b)==bEnd&&PactGearCombat.ready(p)>0,"B retains separate time after passive swaps");
   // Relog/clone using actual saved player compound and actual copied weapon tag.
   var bytes=new java.io.ByteArrayOutputStream();net.minecraft.nbt.NbtIo.m_128947_(p.getPersistentData(),bytes);
   var packed=net.minecraft.nbt.NbtIo.m_128939_(new java.io.ByteArrayInputStream(bytes.toByteArray()));
   var resumed=player(server,p.m_20148_());resumed.getPersistentData().m_128365_("PlayerPersisted",packed.m_128469_("PlayerPersisted").m_6426_());
   equip(resumed,a.m_41777_());check(PactGearCombat.ready(resumed)>0,"relog A timer persists");
   equip(resumed,b.m_41777_());check(PactGearCombat.ready(resumed)>0,"relog B timer persists");
   var transfer=player(server,Isekai.tower(server),p.m_20148_());transfer.getPersistentData().m_128365_("PlayerPersisted",packed.m_128469_("PlayerPersisted").m_6426_());
   equip(transfer,a.m_41777_());check(PactGearCombat.ready(transfer)>0,"Tower transfer retains A");
   var fresh=player(server,p.m_20148_());
   net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.PlayerEvent.Clone(fresh,p,true));
   equip(fresh,copiedBefore.m_41777_());check(PactGearCombat.ready(fresh)>0,"death clone retains timer");
   var other=player(server,UUID.randomUUID());equip(other,a.m_41777_());check(PactGearCombat.ready(other)>0,"item transfer retains absolute timer");
   // Fresh weapon with failed true-target activation never starts cooldown.
   var lock=TowerKit.make(stage,2,5);equip(p,lock);check(!PactGearCombat.cast(p)&&PactGearCombat.ready(p)==0,"required target rejection does not consume");
   var migration=player(server,UUID.randomUUID());var first=TowerKit.make(stage,1,5);var second=TowerKit.make(stage,8,5);
   long legacy=System.currentTimeMillis()+5000;Pact.d(migration).m_128356_(PactGearCombat.READY,legacy);
   equip(migration,first);check(deadline(first)==legacy,"legacy deadline adopted once");
   equip(migration,second);check(PactGearCombat.ready(migration)==0,"legacy shared deadline does not spread");
   // Synthetic expiry only manipulates the test actor's copied persistent data.
   Pact.d(p).m_128473_(PactGearCooldown.LEDGER);a.m_41784_().m_128356_(PactGearCooldown.ITEM_READY,System.currentTimeMillis()-1);
   equip(p,a);check(PactGearCombat.ready(p)==0&&PactGearCombat.cast(p),"A casts after own expiry");
   // Durability is the real ItemStack wear state; reading must not mutate NBT or damage.
   var blade=new ItemStack(Economy.item("minecraft:diamond_sword"));int max=blade.m_41776_();
   blade.m_41721_(max-12);PactGearAffixes.ensure(blade);var beforeTag=blade.m_41783_().m_6426_();
   String worn=PactGearDurability.line(blade);
   check(worn.equals("Độ bền: 12/"+max+" ("+(1200/max)+"%)")&&PactGearDetail.durabilityColor(worn)==0xffff655e,"real worn item ratio and low warning: "+worn+" max="+max);
   check(beforeTag.equals(blade.m_41783_())&&blade.m_41773_()==max-12,"durability rendering is read-only");
   String[] packedProfile=new String[30];Arrays.fill(packedProfile,"");packedProfile[29]=PactStatus.gearDetails(0,blade,"");
   var profile=PactGearDetail.detail(packedProfile,0);check(profile.lines().contains(worn)&&profile.lines().stream().anyMatch(l->l.startsWith("Cơ bản:")),"N detail retains wear and existing stats");
   blade.m_41784_().m_128379_("Unbreakable",true);check(PactGearDurability.line(blade).equals("Độ bền: Vĩnh cửu"),"explicit Unbreakable");
   check(PactGearDurability.line(new ItemStack(Economy.item("minecraft:stick"))).equals("Độ bền: Không hao mòn"),"non-damageable item no false eternal wear");
   System.out.println("GEAR DURABILITY FORGE PASS");
   System.out.println("GEAR COOLDOWN FORGE PASS");
  }catch(Throwable t){System.out.println("GEAR COOLDOWN FORGE FAIL");t.printStackTrace();}finally{Star.srv=old;}
 }
}

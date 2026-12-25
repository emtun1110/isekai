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
 static long deadline(ServerPlayer p){return Pact.d(p).m_128454_(PactGearCombat.READY);}
 static void equip(ServerPlayer p,ItemStack stack){p.m_8061_(EquipmentSlot.MAINHAND,stack);PactGearCombat.tick(p);}
 static void assertFull(ServerPlayer p,ItemStack stack,long previous,String what){
  equip(p,stack);check(deadline(p)==previous,what+" exact shared deadline");
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var old=Star.srv;
  try{
   // Exact scenario requested, independent of the release's per-grade skill values.
   check(PactGearCooldown.afterChange(6000,1000,2000,15)==16000,"short to long extends original cast deadline");
   check(PactGearCooldown.afterChange(16000,1000,2000,5)==16000,"long to short cannot shorten");
   check(PactGearCooldown.afterChange(16000,1000,15900,15)==16000,"near expiry swap does not restart");
   check(PactGearCooldown.afterChange(6000,1000,7000,15)==6000,"expired timer never restarts");
   check(PactGearCooldown.afterChange(6000,1000,2000,0)==6000,"passive does not clear");
   check(PactGearCooldown.afterChange(6000,0,2000,15)==6000,"legacy deadline without cast timestamp preserved");
   Star.srv=server;var p=player(server,UUID.randomUUID());var w=p.m_284548_();
   var stage=new Stage(BigInteger.valueOf(500),false,false);
   var fast=TowerKit.make(stage,1,12);var slow=TowerKit.make(stage,8,5);PactGearAffixes.ensure(fast);PactGearAffixes.ensure(slow);
   int fastCd=PactGearCatalog.cd(PactGearAffixes.family(fast),12),slowCd=PactGearCatalog.cd(PactGearAffixes.family(slow),5);
   check(fastCd>0&&slowCd>fastCd,"fixture has distinct real cooldowns");
   double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;p.m_7678_(x,309,z,0,0);
   var mob=new net.minecraft.world.entity.monster.Zombie(w);mob.m_7678_(x,309,z+2.5,180,0);check(w.m_7967_(mob),"spawn valid target");
   try{
    mob.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);mob.m_21153_(5000);
    Pact.set(p,"mana",0);Pact.set(p,"hud",1);equip(p,fast);
    check(PactGearCombat.cast(p)&&Pact.n(p,"mana")==0,"real no-mana G cast");
    long first=deadline(p);check(PactGearCombat.ready(p)>0,"first actual cooldown");
    equip(p,slow);check(deadline(p)==first+(slowCd-fastCd)*1000L,"shorter to longer extends original cast deadline");
    check(!PactGearCombat.cast(p)&&Pact.n(p,"mana")==0,"cast blocked on swapped item");
    long extended=deadline(p);assertFull(p,fast,extended,"longer to shorter preserves cast deadline");
    long before=deadline(p);for(int i=0;i<100;i++){PactGearCombat.tick(p);PactGearCombat.ready(p);}check(deadline(p)==before,"same item repeated ticks do not extend");
    equip(p,ItemStack.f_41583_);check(deadline(p)==before&&PactGearCombat.ready(p)>0,"empty hands retain deadline");
    check(PactWire.snapshot(p).contains("G "),"shared HUD shows active cooldown even while hands empty");
    var shield=TowerKit.make(stage,14,12);equip(p,shield);check(deadline(p)==before&&!PactGearCombat.cast(p),"passive shield no reset or cast");
    p.m_8061_(EquipmentSlot.OFFHAND,slow);check(!PactGearCombat.cast(p)&&deadline(p)==before,"offhand cannot clear or cast");
    assertFull(p,slow,before,"re-equipping active weapon preserves time");
    long same=deadline(p);equip(p,slow.m_41777_());check(deadline(p)==same,"identical same-slot logical copy is not a new selection");
    var other=slow.m_41777_();other.m_41784_().m_128356_(PactGearAffixes.SEED,PactGearAffixes.seed(slow)+1);assertFull(p,other,same,"different gear identity preserves time");
    var inv=p.m_150109_();int oldSlot=inv.f_35977_;int target=(oldSlot+1)%9;inv.m_6836_(target,other.m_41777_());inv.f_35977_=target;
    long oldTime=deadline(p);PactGearCombat.tick(p);check(deadline(p)==oldTime,"hotbar slot change preserves deadline");
    // Preserve state in actual NBT, reconnect / restart actor and death Clone event.
    var bytes=new java.io.ByteArrayOutputStream();net.minecraft.nbt.NbtIo.m_128947_(p.getPersistentData(),bytes);
    var packed=net.minecraft.nbt.NbtIo.m_128939_(new java.io.ByteArrayInputStream(bytes.toByteArray()));var saved=deadline(p);var resumed=player(server,p.m_20148_());resumed.getPersistentData().m_128365_("PlayerPersisted",packed.m_128469_("PlayerPersisted").m_6426_());
    resumed.m_150109_().f_35977_=target;resumed.m_8061_(EquipmentSlot.MAINHAND,other.m_41777_());
    check(PactGearCombat.ready(resumed)>0&&deadline(resumed)==saved,"persisted relog timer retains same logical selection without restart");
    var transfer=player(server,Isekai.tower(server),p.m_20148_());
    transfer.getPersistentData().m_128365_("PlayerPersisted",packed.m_128469_("PlayerPersisted").m_6426_());
    transfer.m_150109_().f_35977_=target;transfer.m_8061_(EquipmentSlot.MAINHAND,other.m_41777_());
    check(PactGearCombat.ready(transfer)>0&&deadline(transfer)==saved,"same held selection in actual Tower dimension retains shared deadline");
    var fresh=player(server,p.m_20148_());fresh.m_150109_().f_35977_=target;fresh.m_8061_(EquipmentSlot.MAINHAND,other.m_41777_());
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.PlayerEvent.Clone(fresh,p,true));
    check(deadline(fresh)==saved&&PactGearCombat.ready(fresh)>0,"death clone preserves deadline");
    // An invalid G attempt between ticks still observes an unequip, not a reset to ready.
    p.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
    check(!PactGearCombat.cast(p)&&deadline(p)==saved,"transient empty attempt retains timer");
    assertFull(p,other,saved,"re-equip same selection after observed empty attempt");
    // Near-expiry swap/re-equip must never reset the original cast time.
    long near=System.currentTimeMillis()+900;Pact.d(p).m_128473_(PactGearCooldown.CAST_AT);Pact.d(p).m_128356_(PactGearCombat.READY,near);
    assertFull(p,fast,near,"near expiry swap");assertFull(p,slow,near,"near expiry return");
    check(PactGearCombat.ready(p)<=900,"countdown continues naturally");
    // Expired deadline: switching never invents cooldown; repeated casts still mana-free.
    Pact.d(p).m_128356_(PactGearCombat.READY,System.currentTimeMillis()-1000);equip(p,fast);check(PactGearCombat.ready(p)==0,"ready swap starts no cooldown");
    // The earlier real hit may randomly knock the fixture out of the cone.
    // Re-establish a fresh hostile target and facing before the second cast.
    p.m_7678_(x,309,z,0,0);var freshTarget=new net.minecraft.world.entity.monster.Zombie(w);freshTarget.m_7678_(x,309,z+2.5,180,0);
    check(w.m_7967_(freshTarget),"second valid target spawn");
    try{
     freshTarget.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);freshTarget.m_21153_(5000);
     check(!PactGearCombat.targets(p,PactGearAffixes.family(fast),PactGearAffixes.grade(fast)).isEmpty(),"target available for second cast");
     check(PactGearCombat.cast(p)&&Pact.n(p,"mana")==0,"cast after expiry still mana-free; busy="+PactGearCombat.busy(p)+" canCast="+PactJobCombat.canCast(p)+" selected="+PactGearAffixes.family(PactGearCombat.selected(p)));
    }finally{freshTarget.m_146870_();}
   }finally{mob.m_146870_();}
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

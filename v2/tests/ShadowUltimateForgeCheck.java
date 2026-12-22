package vn.isekai;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class ShadowUltimateForgeCheck {
 private static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 private static ServerPlayer player(ServerStartedEvent e,String name,double x){
  var w=e.getServer().m_129783_();
  var p=new ServerPlayer(e.getServer(),w,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_5661_(net.minecraft.network.chat.Component line,boolean overlay){}
   @Override public void m_213846_(net.minecraft.network.chat.Component line){}
   @Override public boolean m_20096_(){return true;}
  };
  p.m_7678_(w.m_220360_().m_123341_()+x,305,w.m_220360_().m_123343_()+.5,0,0);p.m_6858_(true);
  Isekai.set(p,"job",3);Isekai.set(p,"floor",15);
  Pact.set(p,"mana",100);
  p.m_150109_().m_6836_(0,new ItemStack(Economy.item("minecraft:iron_sword")));
  check(PactJobCombat.kit(p).id()==26&&PactJobCombat.shadowWeapon(p),"kit/weapon");
  return p;
 }
 private static Mob mob(ServerStartedEvent e,String key,double x){
  var w=e.getServer().m_129783_();
  var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:"+key)).m_20615_(w);
  m.m_7678_(w.m_220360_().m_123341_()+x,305,w.m_220360_().m_123343_()+3.5,180,0);check(w.m_7967_(m),"spawn probe target "+key);
  return m;
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  int now=Star.tick;
  try{
   var early=player(e,"ShadowEarly",.5);
   check(PactShadowUltimate.press(early,1)&&PactShadowUltimate.holding(early),"early hold");
   Star.tick=now+19;
   check(PactShadowUltimate.release(early)&&!PactShadowUltimate.active(early)&&Pact.n(early,"mana")==100
      &&PactJobCombat.shadowCooldownTicks(early,4)==60,"short hold costs zero mana, cools for 3s");
   Star.tick=now;
   var empty=player(e,"ShadowEmpty",.5);
   check(empty.m_20096_(),"grounded fixture");
   check(e.getServer().m_129783_().m_46805_(empty.m_20183_()),"anchor chunk loaded");
   var chicken=mob(e,"chicken",.5);float bird=chicken.m_21223_();
   check(PactShadowUltimate.press(empty,1),"empty press");Star.tick=now+20;
   check(PactShadowUltimate.release(empty)&&PactShadowUltimate.scene(empty)&&Pact.n(empty,"mana")==10,"empty valid release costs 90 • scene="+PactShadowUltimate.scene(empty)+" mana="+Pact.n(empty,"mana"));
   var ordinary=new LivingAttackEvent(empty,empty.m_269291_().m_269333_(chicken),5);
   PactShadowUltimate.protect(ordinary);check(!ordinary.isCanceled(),"empty scene gets no PvE immunity");
   end(empty,now+20,1500,null);
   check(chicken.m_21223_()==bird,"neutral chicken unaffected");

   Star.tick=now;
   var loaded=player(e,"ShadowLoaded",.5);
   var enemy=mob(e,"zombie",.5);enemy.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(200);enemy.m_21153_(200);float hp=enemy.m_21223_();
   check(PactShadowUltimate.press(loaded,1),"hostile press");Star.tick=now+20;
   check(PactShadowUltimate.release(loaded)&&PactShadowUltimate.scene(loaded)&&Pact.n(loaded,"mana")==10,"hostile release costs 90");
   var pve=new LivingAttackEvent(loaded,loaded.m_269291_().m_269333_(enemy),5);
   PactShadowUltimate.protect(pve);check(pve.isCanceled(),"valid target scene protects PvE");
   var pvp=new LivingAttackEvent(loaded,loaded.m_269291_().m_269075_(early),5);
   PactShadowUltimate.protect(pvp);check(!pvp.isCanceled(),"PvP not made invulnerable");
   end(loaded,now+20,3000,enemy);
   check(enemy.m_21223_()<hp&&chicken.m_21223_()==bird,"pulses reach only hostile");
   enemy.m_146870_();chicken.m_146870_();
   System.out.println("SHADOW ULTIMATE 120T FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("SHADOW ULTIMATE 120T FORGE FAIL");}
  finally{Star.tick=now;}
 }
 private static void end(ServerPlayer p,int start,int cooldown,Mob target){
  int landed=0;float last=target==null?0:target.m_21223_();
  for(int age=0;age<=120;age++){
   Star.tick=start+age;
   if(target!=null&&target.f_19802_>0)target.f_19802_--;
   PactShadowUltimate.tick(p);
   if(target!=null&&target.m_21223_()<last){
    check(age==54||age==68||age==82||age==96||age==110||age==120,"only the six agreed strike times, age "+age);
    last=target.m_21223_();landed++;
   }
   if(age<120)check(PactShadowUltimate.scene(p)&&PactJobCombat.shadowCooldownTicks(p,4)==0,"scene must last full duration: "+age);
  }
  if(target!=null)check(landed==6,"five slashes and one final seal, actual damage pulses: "+landed);
  check(!PactShadowUltimate.active(p)&&PactJobCombat.shadowCooldownTicks(p,4)==cooldown,"correct deadline at age 120");
 }
}

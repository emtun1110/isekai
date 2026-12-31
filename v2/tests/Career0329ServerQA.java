package vn.isekai;
import java.util.*;
import java.nio.file.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual server fixture only. Grant a job and arena; the physical client key
 * still must pass the real authenticated packet, cast, mana, cooldown and FX flow. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Career0329ServerQA {
 static String step="";static int kit,slot,wait;static int before,lowestMana;static boolean reported,veilSeen,markSeen;
 static double x,z;static List<Mob> targets=new ArrayList<>();static float beforeHp;
 static final Path STEP=Path.of("career-qa-step.txt");
 static void need(boolean b,String s){if(!b)throw new AssertionError("CAREER0329 "+s);}
 static void command(MinecraftServer srv,String cmd){srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),cmd);}
 static void setup(MinecraftServer srv,ServerPlayer p,String request){
  String[] a=request.split(" ");need(a.length==3,"invalid step "+request);
  kit=Integer.parseInt(a[0]);slot=Integer.parseInt(a[1]);need(kit>=0&&kit<=31&&slot>=0&&slot<=4,"bad kit/slot");
  for(var m:targets)m.m_146870_();targets.clear();
  PactCareerRuntime.clear(p);PactJobCombat.cancelCareerCharge(p);PactFlow.charging.remove(Star.id(p));
  PactShadowVeil.cancel(p);PactShadowMark.cancel(p);PactShadowUltimate.abort(p);PactShadowDash.cancel(p);
  Isekai.set(p,"job",kit>=24?kit-23:0);Pact.set(p,"base",kit<6?kit+1:kit<24?(kit-6)/3+1:1);Pact.set(p,"job",kit<6||kit>=24?0:kit-5);
  var k=PactJobCombat.kit(p);need(k!=null&&k.id()==kit,"kit selection");
  p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(500);
  Isekai.book(p).save("asc",java.math.BigInteger.ONE);Isekai.book(p).save("ascN",java.math.BigInteger.valueOf(2500));
  for(int i=0;i<5;i++){Pact.set(p,PactJobCombat.prefix(p,k)+"r"+i,10);Pact.set(p,PactJobCombat.prefix(p,k)+"key"+i,0);Pact.d(p).m_128356_("career1.cdms"+i,0);Pact.set(p,"career1.cd"+i,0);Pact.d(p).m_128359_("career1.shadow.cd"+i,"0");}
  if(kit==26)p.m_150109_().m_6836_(0,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:diamond_sword")));
  else p.m_150109_().m_6836_(0,net.minecraft.world.item.ItemStack.f_41583_);
  var w=p.m_284548_();var spawn=w.m_220360_();x=spawn.m_123341_()+.5;z=spawn.m_123343_()+.5;
  int xi=(int)Math.floor(x),zi=(int)Math.floor(z);
  command(srv,"fill "+(xi-12)+" 308 "+(zi-12)+" "+(xi+12)+" 308 "+(zi+16)+" minecraft:stone_bricks");
  // Profession casts intentionally reject creative/fake players via
  // Star.free -> Retreat.player. Use genuine survival for the physical test.
  command(srv,"gamemode survival ShieldQA");command(srv,"gamerule doMobSpawning false");command(srv,"gamerule doDaylightCycle false");
  command(srv,"time set midnight");
  p.m_8999_(w,x,309,z,0,8);
  // The fixture uses rank-10 attacks against high-HP targets. Reflected damage
  // from a naturally generated Thorny elite can otherwise kill the 20-HP test
  // actor between casts, invalidating its RPG capability. Keep real survival
  // and real damage, but give this disposable actor a large health reserve.
  p.m_21051_(Attributes.f_22276_).m_22100_(1024);
  p.m_21153_(p.m_21233_());Pact.set(p,"mana",200);before=Pact.n(p,"mana");lowestMana=before;beforeHp=0;veilSeen=false;markSeen=false;
  var shape=kit==26?PactCareerCatalog.Target.DIRECT:PactCareerCatalog.target(kit,slot);
  if(!a[2].startsWith("miss")&&shape!=PactCareerCatalog.Target.SELF&&shape!=PactCareerCatalog.Target.AID){
   for(int i=0;i<3;i++){
    var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(w);
    m.m_7678_(x+(i==0?0:i==1?1.4:-1.4),309,z+3.0+i*.45,180,0);m.m_21557_(true);
    need(w.m_7967_(m),"spawn target");m.m_21051_(Attributes.f_22276_).m_22100_(5000);m.m_21153_(5000);targets.add(m);beforeHp+=m.m_21223_();
   }
  }
  need(PactJobCombat.canCast(p),"fixture must be eligible genuine survival: mode="+p.f_8941_.m_9290_());
  need(PactJobCombat.rank(p,slot)==10&&PactJobCombat.bound(p,slot)==slot+1,"fixture rank/key slot");
  wait=0;reported=false;
  // Client/server should now sync inventory/position and visual preferences.
  System.out.println("CAREER0329 SERVER READY "+request+" mana="+before+" targets="+targets.size());
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.career0329.server"))return;
  var srv=e.getServer();var p=srv.m_6846_().m_11255_("ShieldQA");
  if(p==null||!Files.isRegularFile(STEP))return;
  try{
   String next=Files.readString(STEP).strip();if(next.isEmpty()||next.equals("done"))return;
   if(!next.equals(step)){setup(srv,p,next);step=next;return;}
   int cooldown=PactJobCombat.cooldown(p,slot),mana=Pact.n(p,"mana");
   if(!reported)lowestMana=Math.min(lowestMana,mana);
   boolean delayedVeil=kit==26&&slot==0;
   // A single mark expires after 300 ticks, counted from key receipt, not fixture setup.
   boolean delayedMark=kit==26&&slot==3;
   if(!reported&&delayedMark&&PactShadowMark.pending(p)){
    need(cooldown==0&&lowestMana<before,"mark must debit mana before cooldown");
    markSeen=true;
   }
   if(!reported&&delayedVeil&&PactShadowVeil.active(p)){
    need(cooldown==0,"veil must not start cooldown before expiry");
    if(!veilSeen){
     need(lowestMana<before,"physical stealth must actually debit mana");veilSeen=true;
     System.out.println("CAREER0329 SERVER VEIL ACTIVE "+step+" paid="+(before-lowestMana)+" cooldown=0 ticks="+PactShadowVeil.effectTicks(p));
    }
   }
   if(!reported&&cooldown==0)beforeHp=(float)targets.stream().mapToDouble(Mob::m_21223_).sum();
   if(!reported&&cooldown>0){
    need(lowestMana<before,"actual key must debit mana "+next+" min mana "+lowestMana);
    if(delayedMark)need(markSeen&&!PactShadowMark.pending(p),"mark must expire before cooldown");
    if(delayedVeil)need(veilSeen&&!PactShadowVeil.active(p),"stealth cooldown must begin after genuine veil expires");
    float hp=(float)targets.stream().mapToDouble(Mob::m_21223_).sum();
    var real= PactJobCombat.kit(p).skills().get(slot);
    if(!targets.isEmpty()&&real.targets()>0&&slot!=4&&kit!=26)need(hp<beforeHp,"actual hostile damage "+next);
    reported=true;System.out.println("CAREER0329 SERVER CAST PASS "+step+" cooldown="+cooldown+" mana="+mana+" minimumMana="+lowestMana+" targetHp="+hp);
   }
   // A max-rank stealth lasts 300 ticks and only begins cooldown when it naturally expires.
   if(++wait>(delayedVeil||delayedMark?500:300)&&!reported){reported=true;throw new AssertionError("physical key not accepted: "+step+" eligible="+PactJobCombat.canCast(p)+" mana="+mana+" minimumMana="+lowestMana+" veilSeen="+veilSeen+" cd="+cooldown+" mode="+p.f_8941_.m_9290_());}
  }catch(Throwable error){error.printStackTrace();System.out.println("CAREER0329 SERVER FAILED "+error);}
 }
}

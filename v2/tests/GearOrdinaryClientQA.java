package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.bettercombat.api.client.BetterCombatClientEvents;
import net.bettercombat.client.BetterCombatClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Test-only GUI client probe. Drive physical mouse clicks through X11;
 * never invoke the production callback or request directly from QA. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class GearOrdinaryClientQA {
 static final Path STEP=Path.of("ordinary-step.txt");
 static boolean installed;
 static String step="",ready="";
 static int ticks,actual,packets,waiting;
 static boolean mineOld,enemyOld;
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.ordinaryqa"))return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;
  if(p==null||mc.f_91073_==null||mc.f_91080_!=null)return;
  try{
   if(!installed){
    BetterCombatClientEvents.ATTACK_HIT.register((player,hand,targets,cursor)->{if(player==Minecraft.m_91087_().f_91074_&&ready.equals(step)&&!step.isEmpty())actual++;});
    installed=true;
    mineOld=BetterCombatClient.config.isMiningWithWeaponsEnabled;
    enemyOld=BetterCombatClient.config.isAttackInsteadOfMineWhenEnemiesCloseEnabled;
   }
   if(!Files.isRegularFile(STEP))return;
   String next=Files.readString(STEP).strip();
   if(!next.equals(step)){
    step=next;ready="";ticks=actual=packets=waiting=0;
    if(next.equals("done")){BetterCombatClient.config.isMiningWithWeaponsEnabled=mineOld;BetterCombatClient.config.isAttackInsteadOfMineWhenEnemiesCloseEnabled=enemyOld;return;}
    if(!next.equals("mine")&&!next.equals("attack"))throw new AssertionError("Bad ordinary QA step");
    BetterCombatClient.config.isMiningWithWeaponsEnabled=next.equals("mine");
    BetterCombatClient.config.isAttackInsteadOfMineWhenEnemiesCloseEnabled=false;
   }
   if(next.equals("done"))return;
   if(ready.isEmpty()){
    // The driver places a real target block at crosshair and a real melee sword in mainhand.
    int f=PactGearAffixes.family(p.m_21205_()),g=PactGearAffixes.grade(p.m_21205_());
    boolean owns=PactBetterCombatFx.owns(p.m_21205_());
    boolean block=mc.f_91077_!=null&&mc.f_91077_.m_6662_()==HitResult.Type.BLOCK;
    if(!PactGearFxPlan.normalMelee(f)||!PactGearCatalog.valid(f,g)||!owns||!block||p.m_6117_()){
     if(++waiting%100==0)System.out.println("ORDINARY CLIENT WAIT "+step+" item="+PactGearAffixes.id(p.m_21205_())+" f="+f+" g="+g+" owns="+owns+" hit="+mc.f_91077_+" using="+p.m_6117_());
     return;
    }
    ready=next;
    System.out.println("ORDINARY CLIENT INPUT READY "+step+" f="+f+" g="+g);
    return;
   }
   if(ticks==160)return;
   // This highest-priority tick observes inbound real network casts before the
   // ordinary client consumer runs at normal priority. Do not remove any entry.
   packets+=PactGearArrowState.casts.size();
   if(++ticks==160){
    boolean expected=step.equals("attack")?actual>0&&packets>0:actual==0&&packets==0;
    System.out.println("ORDINARY CLIENT "+step+" "+(expected?"PASS":"FAIL")+" actual attacks="+actual+" inbound casts="+packets);
    if(!expected)throw new AssertionError("Wrong ordinary attack route "+step);
   }
  }catch(Throwable ex){System.out.println("ORDINARY CLIENT QA FAIL "+ex);ex.printStackTrace();}
 }
}

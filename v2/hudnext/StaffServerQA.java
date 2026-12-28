package vn.isekai;

import java.nio.file.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative fixture observations for actual mouse/key inputs. */
@Mod.EventBusSubscriber(modid="isekai")
public final class StaffServerQA {
 static final Path CMD=Path.of("qa-staff-step.txt");
 static String stage="";
 static boolean pending,reported;
 static int previousMana;
 static long previousG,previousNormal;
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END||!Files.isRegularFile(CMD))return;
  var p=e.getServer().m_6846_().m_11255_("ShieldQA");if(p==null)return;
  String next=Files.readString(CMD).trim();
  if(!stage.equals(next)){
   stage=next;pending=reported=false;
   Pact.set(p,"mana",100);previousMana=Pact.n(p,"mana");
   previousG=PactGearCombat.ready(p);
   previousNormal=PactGearCombat.NORMAL_READY.getOrDefault(p,0L);
   System.out.println("STAFF SERVER READY "+stage+" "+previousMana);return;
  }
  if(reported)return;
  boolean charging=PactStaffMagic.pending(p),flight=PactStaffMagic.flying(p);
  if(charging&&!pending){pending=true;System.out.println("STAFF SERVER CHARGE "+stage+" "+Pact.n(p,"mana"));}
  int mana=Pact.n(p,"mana"),debit=previousMana-mana;
  long g=PactGearCombat.ready(p),normal=PactGearCombat.NORMAL_READY.getOrDefault(p,0L);
  // A positive previous-tick delta is required together with the actual
  // server-owned cast transition. Passive regeneration alone cannot pass.
  // Allow a small concurrent natural regeneration increment; exact spell
  // debits are separately asserted by StaffMagicForgeCheck.
  boolean primary=stage.equals("lmb")&&flight&&!charging&&normal>previousNormal&&debit>=5;
  boolean secondary=stage.equals("rmb")&&pending&&!charging&&flight&&normal>previousNormal&&debit>=20;
  boolean ultimate=stage.equals("g")&&pending&&!charging&&previousG==0&&g>0&&g<=50_000&&debit>=90;
  if(primary||secondary||ultimate){
   reported=true;System.out.println("STAFF SERVER CAST "+stage+" mana="+mana+" debit="+debit+" g="+g+" flight="+flight+" pending="+charging);
  }
  previousMana=mana;previousG=g;previousNormal=normal;
 }
}

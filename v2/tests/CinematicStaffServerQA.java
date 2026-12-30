package vn.isekai;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Disposable cinematic test world only: prepare real mana and observe
 * the actual server acceptance/debit of manually pressed staff G.
 * Never submit an input packet or fabricate an FX cue. */
@Mod.EventBusSubscriber(modid="isekai")
public final class CinematicStaffServerQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.menu0329qa");
 static final Path STEP=Path.of("qa-cinematic-staff.txt");
 static String stage="";
 static boolean charged,done;
 static int previousMana;
 static long previousG;
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event)throws Exception{
  if(!ENABLED||event.phase!=TickEvent.Phase.END||!Files.isRegularFile(STEP))return;
  var player=event.getServer().m_6846_().m_11255_("ShieldQA");if(player==null)return;
  String line=Files.readString(STEP).trim();
  if(line.isEmpty()||line.equals("done"))return;
  String[] part=line.split(" ");
  if(part.length!=3)throw new AssertionError("invalid cinematic staff stage "+line);
  int family=Integer.parseInt(part[1]),grade=Integer.parseInt(part[2]);
  if(PactGearAffixes.family(player.m_21205_())!=family||PactGearAffixes.grade(player.m_21205_())!=grade)return;
  if(!stage.equals(line)){
   stage=line;charged=done=false;
   if(PactGearCombat.ready(player)!=0||PactStaffMagic.pending(player)||PactStaffMagic.flying(player))
    throw new AssertionError("staff fixture must begin on fresh weapon without pending cast");
   Pact.set(player,"mana",0);io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(player).setMana(0);
   player.m_21153_(player.m_21233_());
   previousMana=PactCharacterMana.current(player);previousG=PactGearCombat.ready(player);
   System.out.println("CINEMATIC STAFF READY "+part[0]+" mana="+previousMana);
   return;
  }
  if(done)return;
  int mana=PactCharacterMana.current(player);long g=PactGearCombat.ready(player);
  var pending=PactStaffMagic.PENDING.get(player);
  if(!charged&&pending!=null&&pending.ultimate()&&pending.f()==family&&pending.g()==grade){
   charged=true;
   System.out.println("CINEMATIC STAFF CHARGING "+part[0]+" mana="+mana);
  }
  // G must start after an observed native charge and cannot debit character Mana.
  // Natural regeneration during the animation is allowed.
  int debit=previousMana-mana;
  if(charged&&pending==null&&previousG==0&&g>0&&g<=PactStaffSpell.ultimate(family).cooldown()*1000L&&debit<=0&&Pact.n(player,"mana")>=0){
   done=true;
   System.out.println("CINEMATIC STAFF CAST "+part[0]+" debit="+debit+" cooldown="+g);
  }
  previousMana=mana;previousG=g;
 }
}

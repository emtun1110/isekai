package vn.isekai;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual native SoundEngine playback selection on a disposable graphical
 * client. Does not call release code or fabricate a loaded sound event. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class GearReleaseSoundClientQA{
 static final boolean ENABLED=Boolean.getBoolean("isekai.cinematicqa");
 static final Path STEP=Path.of("qa-release-audio.txt"),OUT=Path.of("cinematic-smoke");
 static String step="",ready="";
 static CelestialFxPreferences.Value prior;
 static final List<String> sounds=new ArrayList<>();
 static int family,grade,age=-1;
 static boolean finished;
 static String expected;
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void tick(TickEvent.ClientTickEvent event){
  if(!ENABLED||event.phase!=TickEvent.Phase.END||!Files.isRegularFile(STEP))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||mc.f_91080_!=null)return;
  try{
   String request=Files.readString(STEP).trim();
   if(request.equals("done")){if(prior!=null){CelestialFxSettings.write(prior);prior=null;}ready="";return;}
   if(!request.equals(step)){String[] a=request.split(" ");if(a.length!=5)throw new AssertionError(request);
    step=request;ready="";family=Integer.parseInt(a[1]);grade=Integer.parseInt(a[2]);expected=a[4];sounds.clear();age=-1;finished=false;
    if(prior==null)prior=CelestialFxSettings.get();
    boolean desired=Boolean.parseBoolean(a[3]);var options=CelestialFxSettings.get();
    if(options.enabled(CelestialFxPreferences.Layer.AUDIO)!=desired)ck(CelestialFxSettings.write(options.toggle(CelestialFxPreferences.Layer.AUDIO)),"toggle actual settings");
   }
   if(ready.isEmpty()&&PactGearAffixes.family(mc.f_91074_.m_21205_())==family&&PactGearAffixes.grade(mc.f_91074_.m_21205_())==grade){
    ready=step;System.out.println("RELEASE AUDIO READY "+ready);
   }
   if(age>=0&&!finished&&++age>=20){
    ck(sounds.equals(List.of(expected)),"exact one actual sound engine event expected="+expected+" got="+sounds);
    Files.createDirectories(OUT);Files.writeString(OUT.resolve(step.split(" ")[0]+".ok"),"Actual sound engine event "+sounds+" through native release, no injected sound.");
    System.out.println("RELEASE AUDIO CLIENT PASS "+step+" "+sounds);finished=true;
   }
  }catch(Throwable ex){fail(ex);}
 }
 static void ck(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void sound(PlaySoundEvent event){
  if(!ENABLED||ready.isEmpty()||finished||event.getSound()==null)return;
  String id=event.getSound().m_7904_().toString();
  if(id.startsWith("isekai:gear_release_")||id.equals("minecraft:entity.arrow.shoot")||id.equals("minecraft:item.crossbow.shoot")||id.equals("isekai:gear_bow")||id.equals("isekai:gear_crossbow")){
   sounds.add(id);if(age<0)age=0;
  }
 }
}

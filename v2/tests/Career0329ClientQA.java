package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Read-only probe of actual render event. Never fabricates a spell packet or
 * calls the visual geometry manually. Driver uses physical key input. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class Career0329ClientQA {
 static final Path STEP=Path.of("career-qa-step.txt"),OUT=Path.of("career-smoke");
 static String step="",captured="";static int stable,age,frames,peak,offTicks,diagnosticTicks,seenScenes,seenFaces;static long firstTick=-1;
 static boolean ready,failed,off,pressed,minimal,balanced;static final boolean ENABLED=Boolean.getBoolean("isekai.career0329.client");
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(!ENABLED||e.phase!=TickEvent.Phase.END||failed)return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||mc.f_91080_!=null){stable=0;return;}
  try{
   if(!Files.isRegularFile(STEP))return;String next=Files.readString(STEP).strip();
   if(next.isEmpty()||next.equals("done"))return;
   if(!next.equals(step)){
    String[] a=next.split(" ");if(a.length!=3)throw new AssertionError(next);
    step=next;captured="";stable=age=frames=peak=offTicks=diagnosticTicks=seenScenes=seenFaces=0;firstTick=-1;ready=false;off=a[2].endsWith("-off");minimal=a[2].endsWith("-minimal");balanced=a[2].endsWith("-balanced");pressed=false;
    mc.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
    if(!CelestialFxSettings.write(CelestialFxSettings.get().preset(off?3:minimal?2:balanced?1:0).withMotion(2)))throw new AssertionError("FX settings");
    // Exact current Astral high preset, matching the separately verified
    // genuine synthetic scene probe. OFF remains explicitly OFF.
    PulseOptions.state[6]=off?0:3;PulseOptions.state[5]=2;
   }
   if(!ready&&++stable>=35){
    if(PactKeys.keys[6]==null||PactKeys.keys[10]==null)return;
    System.out.println("CAREER0329 CLIENT READY "+step+" keys="+PactKeys.keys[6].getKey().m_84873_()+","+PactKeys.keys[7].getKey().m_84873_()+","+PactKeys.keys[8].getKey().m_84873_()+","+PactKeys.keys[9].getKey().m_84873_()+","+PactKeys.keys[10].getKey().m_84873_());ready=true;
   }
   if(ready&&firstTick>=0)age++;
   if(ready&&pressed){
    seenScenes=Math.max(seenScenes,sceneCount());seenFaces=Math.max(seenFaces,PactCareerMeshRenderer.lastFaces);
   }
   if(ready&&pressed&&++diagnosticTicks==12){
    var serial=PactWire.class.getDeclaredField("skillSerial");serial.setAccessible(true);
    System.out.println("CAREER0329 CLIENT INPUT DIAGNOSTIC "+step+" serial="+serial.getInt(null)+" notice="+PactWire.skillPulse.notice(System.nanoTime())+" density="+PactCareerMeshRenderer.density()+" cast="+PactCareerMeshRenderer.castEnabled()+" impact="+PactCareerMeshRenderer.impactEnabled()+" actualScenes="+seenScenes+" actualFaces="+seenFaces);
   }
   if(ready&&off&&pressed&&!captured.equals(step)){
    if(PactCareerMeshRenderer.lastFaces>0||sceneCount()>0)throw new AssertionError("OFF retained a skill mesh/scene");
    if(++offTicks>=25){
     Files.createDirectories(OUT);String label=step.replace(' ','-');
     captured=step;Files.writeString(OUT.resolve(label+".ok"),"Physical skill with all local FX disabled; no career mesh across 25 ticks");
     System.out.println("CAREER0329 OFF PASS "+step);
    }
   }
  }catch(Throwable e2){fail(e2);}
 }
 @SubscribeEvent public static void key(net.minecraftforge.client.event.InputEvent.Key e){if(ENABLED&&ready&&e.getAction()==1){pressed=true;System.out.println("CAREER0329 RAW PHYSICAL "+e.getKey()+" "+step);}}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void capture(RenderGuiEvent.Post e){
  if(!ENABLED||failed||!ready||!pressed||off||captured.equals(step))return;
  try{
   var mc=Minecraft.m_91087_();if(mc.f_91080_!=null||mc.f_91073_==null)return;
   if(PactCareerMeshRenderer.lastFaces>PactCareerMeshPlan.FRAME_FACES)throw new AssertionError("mesh frame budget");
   if(minimal){
    if(PactCareerMeshRenderer.lastFaces>0)throw new AssertionError("minimal retained mesh");
    var count=PactClientFxBudget.class.getDeclaredField("generic");count.setAccessible(true);
    if(sceneCount()==0||count.getInt(null)<=0)return;
   }else if(PactCareerMeshRenderer.lastFaces<=0)return;
   if(firstTick<0)firstTick=mc.f_91073_.m_46467_();
   frames++;peak=Math.max(peak,PactCareerMeshRenderer.lastFaces);
   if(frames<2||sceneCount()==0)return;
   Files.createDirectories(OUT);String label=step.replace(' ','-');
   Path png=OUT.resolve("career-"+label+".png");
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("screenshot not written");
   captured=step;Files.writeString(OUT.resolve(label+".ok"),"Real server-accepted physical cast through actual career mesh render; peak="+peak+" frames="+frames);
   System.out.println("CAREER0329 CLIENT VISUAL PASS "+step+" faces="+peak+" frames="+frames+" "+png);
  }catch(Throwable e2){fail(e2);}
 }
 static int sceneCount()throws Exception{
  int kit=Integer.parseInt(step.split(" ")[0]),slot=Integer.parseInt(step.split(" ")[1]);
  Class<?> type=kit==26?PactShadowFxClient.class:PactCareerVisualClient.class;
  var field=type.getDeclaredField("scenes");field.setAccessible(true);
  var scenes=(java.util.Collection<?>)field.get(null);
  if(kit==26)return scenes.size();
  int count=0;
  for(var scene:scenes){
   var k=scene.getClass().getDeclaredMethod("kit");var s=scene.getClass().getDeclaredMethod("slot");k.setAccessible(true);s.setAccessible(true);
   if(((Integer)k.invoke(scene))==kit&&((Integer)s.invoke(scene))==slot){
    if(step.contains("miss-")){
     var targets=scene.getClass().getDeclaredMethod("target");targets.setAccessible(true);
     if(!((java.util.Collection<?>)targets.invoke(scene)).isEmpty())throw new AssertionError("physical miss fabricated a target");
    }
    count++;
   }
  }
  return count;
 }
 static void fail(Throwable error){failed=true;error.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),error.toString());}catch(Exception ignored){}}
}

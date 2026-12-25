package vn.isekai;

import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Test-only screenshot observer: observes ordinary native input and actual
 * server packets in the production queue, never creates or submits a cue. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class CinematicGearClientQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.cinematicqa");
 static final Path STEP=Path.of("qa-cinematic-step.txt"),OUT=Path.of("cinematic-smoke");
 static String step="",ready="";
 static int family,grade,kind;
 static Object renderScene;
 static boolean drawn;
 static double drawnAge;
 static int drawnQuads,lastPhase;
 static long baselineTick;
 static CameraType previousCamera;
 static Method cameraPosition;
 static Object field(String name)throws Exception{Field f=PactGearClient.class.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
 static Object accessor(Object o,String key)throws Exception{var f=o.getClass().getDeclaredMethod(key);f.setAccessible(true);return f.invoke(o);}
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void tick(TickEvent.ClientTickEvent event){
  if(!ENABLED||event.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||mc.f_91080_!=null||!Files.isRegularFile(STEP))return;
  try{
   String requested=Files.readString(STEP).trim();
   if(requested.equals("done")){if(previousCamera!=null){mc.f_91066_.m_92157_(previousCamera);previousCamera=null;}ready="";return;}
   if(requested.isEmpty())return;
   if(!step.equals(requested)){
    String[] q=requested.split(" ");if(q.length!=4||!q[0].matches("[a-z0-9-]{1,32}"))throw new AssertionError(requested);
    step=requested;ready="";kind=Integer.parseInt(q[1]);family=Integer.parseInt(q[2]);grade=Integer.parseInt(q[3]);renderScene=null;lastPhase=0;drawn=false;
    if(previousCamera==null)previousCamera=mc.f_91066_.m_92176_();
    mc.f_91066_.m_92157_(kind==0||kind==9?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
   }
   var p=(Player)(Object)mc.f_91074_;
   if(ready.isEmpty()&&PactGearAffixes.family(p.m_21205_())==family&&PactGearAffixes.grade(p.m_21205_())==grade){
    if(PactGearClient.density()>=2)throw new AssertionError("QA requires full/balanced effects");
    if(!CelestialFxSettings.enable(kind==0?CelestialFxPreferences.Layer.CAST:CelestialFxPreferences.Layer.IMPACT)&&kind!=9)throw new AssertionError("QA layer off");
    if(mc.f_91066_.m_92176_()!=(kind==0||kind==9?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON))throw new AssertionError("camera not applied");
    baselineTick=mc.f_91073_.m_46467_();
    ready=step;System.out.println("CINEMATIC INPUT READY "+step);
   }
  }catch(Throwable ex){fail(ex);}
 }
 // Test-only composition: use the genuine world camera at an oblique side
 // angle so the actual native geometry and caster/target are both visible.
 // The player yaw/position, crosshair targeting, network input and gameplay
 // are untouched; no visual cue or vertex is injected.
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void camera(ViewportEvent.ComputeCameraAngles event){
  if(!ENABLED||ready.isEmpty()||(kind!=0&&kind!=9))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null)return;
  try{
   if(cameraPosition==null){cameraPosition=net.minecraft.client.Camera.class.getDeclaredMethod("m_90584_",double.class,double.class,double.class);cameraPosition.setAccessible(true);}
   var p=mc.f_91074_;double x=p.m_20185_(),y=p.m_20186_(),z=p.m_20189_();
   double sx=kind==9?8.0:5.6,sz=kind==9?-2.5:-3.0,sy=kind==9?2.7:3.25;
   cameraPosition.invoke(event.getCamera(),x+sx,y+sy,z+sz);
   event.setYaw((float)Math.toDegrees(Math.atan2(sx,(kind==9?8.0:2.4)-sz)));
   event.setPitch(kind==9?7.0f:15.0f);
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderLevelStageEvent event){
  if(!ENABLED||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||ready.isEmpty()||lastPhase>=2)return;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null)return;
  try{
   long now=mc.f_91073_.m_46467_();
   int actor=((Player)(Object)mc.f_91074_).m_19879_();
   // Identify exactly the production scene created from a real network cue,
   // not a test-created instance or screenshot of a separately drawn mock.
   for(Object ribbon:(Collection<?>)field("ribbons")){
    if((int)accessor(ribbon,"actor")!=actor||(int)accessor(ribbon,"family")!=family||(int)accessor(ribbon,"kind")!=kind)continue;
    long born=(long)accessor(ribbon,"born");if(born<baselineTick)continue;
    double age=now-born+event.getPartialTick();
    var scene=(PactCinematicGearFx.Scene)accessor(ribbon,"scene");
    if(renderScene==null)renderScene=ribbon;if(renderScene!=ribbon)continue;
    int phase=kind==0?(age>=8.0?2:age>=4.9?1:0):(age>=4.3?2:age>=1.45?1:0);
    if(phase!=lastPhase+1)continue;
    var quads=PactCinematicGearFx.frame(scene,age,PactGearClient.density(),288);
    if(quads.isEmpty())continue;
    drawn=true;drawnAge=age;drawnQuads=quads.size();return;
   }
   if(kind==9&&lastPhase==0){
    // Actual native projectile: server tracking marks it, client tick caches
    // only genuine live entities and the renderer already consumed this list.
    for(Object x:(List<?>)field("meshArrows")){
     if(!(x instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)||arrow.m_19749_()!=mc.f_91074_)continue;
     var mark=PactGearArrowState.get(arrow.m_20148_());if(mark==null||mark.family()!=family||mark.grade()!=grade||arrow.f_19797_<3)continue;
     var v=arrow.m_20184_();var quads=PactCinematicGearFx.arrow(family,grade,v.f_82479_,v.f_82480_,v.f_82481_,PactGearClient.density());
     if(quads.isEmpty())continue;
     drawn=true;drawnAge=arrow.f_19797_;drawnQuads=quads.size();return;
    }
   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
  if(!ENABLED||e.phase!=TickEvent.Phase.END||!drawn||ready.isEmpty())return;
  try{
   drawn=false;int phase=++lastPhase;if(kind==9)lastPhase=2;String name=step.split(" ")[0]+"-phase"+phase;
   Files.createDirectories(OUT);Path png=OUT.resolve(name+".png");
   try(var image=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){image.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("no actual frame");
   Files.writeString(OUT.resolve(name+".ok"),"Native production render observed from real server cue. age="+drawnAge+" quads="+drawnQuads+" kind="+kind+" family="+family+" grade="+grade+" camera="+Minecraft.m_91087_().f_91066_.m_92176_()+(kind==0||kind==9?" oblique-world-camera":" native-first-person"));
   System.out.println("CINEMATIC ACTUAL FRAME "+name+" age="+drawnAge+" quads="+drawnQuads);
  }catch(Throwable ex){fail(ex);}
 }
}

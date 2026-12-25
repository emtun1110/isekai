package vn.isekai;

import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Disposable client JAR only. Exercises the actual Minecraft hand/use and camera render paths.
 * Never add this class to a distributable JAR. Inert unless -Disekai.shieldqa=true. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class Audit0326ClientQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.shieldqa");
 static final Path STEP=Path.of("qa-shield-step.txt"), OUT=Path.of("shield-smoke");
 static String requested="",saved="";
 static int stable,worldReadyTicks;
 static boolean worldReady,clearMenuReported,clearFxReported;
 static boolean ready,catalogChecked,menuSeen,fxSeen;
 static CameraType camera;
 static String itemHand="";
 static boolean block;
 static String label="";
 static void fail(Throwable ex){
  ex.printStackTrace();
  try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
  if(!ENABLED||e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;
  if(p==null||mc.f_91073_==null||mc.m_91403_()==null){worldReadyTicks=0;return;}
  if(!worldReady){
   if(mc.f_91080_==null&&PactKeys.keys[12]!=null&&CelestialFxSettings.key!=null){
    if(++worldReadyTicks>=60){worldReady=true;System.out.println("AUDIT0326 WORLD INPUT READY N="+PactKeys.keys[12].getKey().m_84873_()+" ALT_V="+CelestialFxSettings.key.getKey().m_84873_());}
   }else worldReadyTicks=0;
  }
  if(menuSeen&&mc.f_91080_==null&&!clearMenuReported){clearMenuReported=true;System.out.println("AUDIT0326 MENU CLOSED");}
  if(fxSeen&&mc.f_91080_==null&&!clearFxReported){clearFxReported=true;System.out.println("AUDIT0326 FX CLOSED");}
  if(mc.f_91080_ instanceof PactAtlas&&!menuSeen){menuSeen=true;System.out.println("AUDIT0326 PHYSICAL N MENU PASS");}
  if(mc.f_91080_ instanceof CelestialFxScreen&&!fxSeen){fxSeen=true;System.out.println("AUDIT0326 PHYSICAL ALT V PASS");}
  if(!Files.isRegularFile(STEP)){
   if(!requested.isEmpty()){
    mc.f_91066_.f_92095_.m_7249_(false);mc.f_91066_.m_92157_(CameraType.FIRST_PERSON);
    requested="";ready=false;block=false;
    System.out.println("SHIELD CLIENT INPUT RELEASED");
   }
   return;
  }
  if(mc.f_91080_!=null)return;
  try{
   if(!catalogChecked){FeatureCatalog0326Check.main(new String[0]);catalogChecked=true;}
   String cmd=Files.readString(STEP).trim();
   if(!cmd.equals(requested)){
    String[] a=cmd.split(" ");
    if(a.length!=4||!a[0].matches("[0-9]{2}")||!a[1].matches("main|off")||
       !a[3].matches("idle|block"))throw new AssertionError("Bad shield QA command");
    requested=cmd;label=String.join("-",a);itemHand=a[1];camera=CameraType.valueOf(a[2]);block=a[3].equals("block");
    stable=0;ready=false;mc.f_91066_.m_92157_(camera);
   }
   // Set the ordinary use key, not an entity's private 'active item' flag.
   // The game's next input tick sends the real use/stop packet to the local test server.
   mc.f_91066_.f_92095_.m_7249_(block);
   var stack=itemHand.equals("main")?p.m_21205_():p.m_21206_();
   if(PactGearAffixes.family(stack)!=12||!PactGearModelClient.designated(stack)||mc.f_91066_.m_92176_()!=camera){stable=0;ready=false;return;}
   boolean active=p.m_6117_()&&p.m_21254_()&&p.m_21211_()==stack;
   if(block!=active||(!block&&p.m_6117_())){stable=0;ready=false;return;}
   var key=CelestialForge.preview(stack).orElseThrow();
   if(!key.group().equals("shield"))throw new AssertionError(key);
   var loc=new ResourceLocation("isekai","item/celestial/shield/"+CelestialForge.DESIGNS.indexOf(key.design())+"_"+key.tier()+"_"+(block?1:0));
   var expected=PactGearModelClient.models.get(loc);
   if(expected==null||PactGearModelClient.model(stack,p)!=expected)throw new AssertionError("Baked/selected shield mismatch: "+loc);
   if(++stable>=12&&!saved.equals(requested)){ready=true;}
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void auditRawInput(net.minecraftforge.client.event.InputEvent.Key e){
  if(ENABLED&&e.getAction()==1&&(e.getKey()==78||e.getKey()==86))
   System.out.println("AUDIT0326 RAW KEY "+e.getKey()+" mods="+e.getModifiers());
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void capture(RenderGuiEvent.Post e){
  if(!ENABLED||!ready||saved.equals(requested))return;
  try{
   var mc=Minecraft.m_91087_();var p=mc.f_91074_;
   if(p==null||mc.f_91080_!=null||mc.f_91066_.m_92176_()!=camera)return;
   Files.createDirectories(OUT);
   Path png=OUT.resolve("shield-"+label+".png");
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("Screenshot not written "+png);
   saved=requested;ready=false;
   System.out.println("SHIELD CLIENT VISUAL PASS "+label+" "+png);
   Files.writeString(OUT.resolve(label+".ok"),"Actual selected baked model, camera and use state verified; "+png.getFileName());
  }catch(Throwable ex){fail(ex);}
 }
}

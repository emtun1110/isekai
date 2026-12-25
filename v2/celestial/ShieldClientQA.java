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
public final class ShieldClientQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.shieldqa");
 static final Path STEP=Path.of("qa-shield-step.txt"), OUT=Path.of("shield-smoke");
 static String requested="",saved="";
 static int stable;
 static boolean ready;
 static CameraType camera;
 static String itemHand="";
 static String group="",state="";
 static boolean hold;
 static String label="";
 static void fail(Throwable ex){
  ex.printStackTrace();
  try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
  if(!ENABLED||e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;
  if(p==null||mc.f_91080_!=null||!Files.isRegularFile(STEP))return;
  try{
   String cmd=Files.readString(STEP).trim();
   if(!cmd.equals(requested)){
    String[] a=cmd.split(" ");
    if(a.length!=5||!a[0].matches("[0-9]{2,3}")||!a[1].matches("main|off")||
       !a[3].matches("idle|block|draw|draw-early|draw-mid|wardrobe|wardrobe_throw|charge|loaded")||!CelestialForge.GROUPS.contains(a[4])&&!a[4].equals("vanilla_bow"))throw new AssertionError("Bad held gear QA command");
    requested=cmd;label=String.join("-",a);itemHand=a[1];camera=CameraType.valueOf(a[2]);state=a[3];group=a[4];hold=state.equals("block")||state.startsWith("draw")||state.equals("charge")||state.equals("wardrobe_throw");
    if(state.equals("block")&&!group.equals("shield")||state.startsWith("draw")&&!group.equals("bow")&&!group.equals("vanilla_bow"))throw new AssertionError("Invalid use state "+cmd);
    stable=0;ready=false;PactHeldGripClient.renderedForQA=0;PactHeldGripClient.pullsForQA=0;mc.f_91066_.m_92157_(camera);
   }
   // Real game use input only. Release immediately after capture so switching
   // held items and camera never leaves a bow/shield stuck in use.
   if(saved.equals(requested)){mc.f_91066_.f_92095_.m_7249_(false);return;}
   mc.f_91066_.f_92095_.m_7249_(hold);
   var stack=itemHand.equals("main")?p.m_21205_():p.m_21206_();
   boolean vanilla=group.equals("vanilla_bow");
   if(mc.f_91066_.m_92176_()!=camera){stable=0;ready=false;return;}
   if(vanilla){
    if(!(stack.m_41720_() instanceof net.minecraft.world.item.BowItem)||PactGearModelClient.designated(stack)||PactGearModelClient.model(stack,p)!=null){stable=0;ready=false;return;}
    boolean active=p.m_6117_()&&p.m_21211_()==stack;
    if(state.equals("draw")?(!active||p.m_21252_()<20):p.m_6117_()){stable=0;ready=false;return;}
    if(++stable>=12)ready=true;
    return;
   }
   if(state.startsWith("wardrobe")){
    String id=PactGearIdentity.key(stack);
    if(!CelestialWardrobe.EXTRA.contains(group)||!CelestialForge.category(id).equals(group)||PactGearModelClient.designated(stack)){stable=0;ready=false;return;}
    if(state.equals("wardrobe_throw")?(!p.m_6117_()||p.m_21211_()!=stack||p.m_21252_()<10):p.m_6117_()){stable=0;ready=false;return;}
    int design=6,tier=12;CelestialWardrobe.set(id,design*12+tier-1);
    var loc=new ResourceLocation("isekai","item/celestial/"+group+"/"+design+"_"+tier+"_"+(state.equals("wardrobe_throw")?1:0));
    if(PactGearModelClient.model(stack,p)!=PactGearModelClient.models.get(loc)||PactGearModelClient.models.get(loc)==null)throw new AssertionError("Wrong actual wardrobe model "+loc);
    if(++stable>=12)ready=true;
    return;
   }
   if(!PactGearModelClient.designated(stack)){stable=0;ready=false;return;}
   var opt=CelestialForge.preview(stack);
   if(opt.isEmpty()||!opt.get().group().equals(group)||opt.get().tier()!=12){stable=0;ready=false;return;}
   var key=opt.get();
   boolean active=p.m_6117_()&&p.m_21211_()==stack;
   int d=0;
   if(state.equals("block")){
    if(!active||!p.m_21254_()){stable=0;ready=false;return;}d=1;
   }else if(state.startsWith("draw")){
    int age=p.m_21252_();
    int lo=state.equals("draw-early")?3:state.equals("draw-mid")?10:20;
    int hi=lo==3?7:lo==10?14:Integer.MAX_VALUE;
    if(!active||age<lo||age>hi){stable=0;ready=false;return;}
    d=lo==3?1:lo==10?2:3;
   }else if(state.equals("charge")){
    if(!active||p.m_21252_()<11||p.m_21252_()>16){stable=0;ready=false;return;}
    d=PactGearVisualProfile.crossbowDraw(p.m_21252_(),net.minecraft.world.item.CrossbowItem.m_40939_(stack));
   }else if(state.equals("loaded")){
    if(p.m_6117_()||!net.minecraft.world.item.CrossbowItem.m_40932_(stack)){stable=0;ready=false;return;}d=itemHand.equals("main")?4:3;
   }else if(p.m_6117_()){stable=0;ready=false;return;}
   var loc=new ResourceLocation("isekai","item/celestial/"+group+"/"+CelestialForge.DESIGNS.indexOf(key.design())+"_"+key.tier()+"_"+d);
   var expected=PactGearModelClient.models.get(loc);
   if(expected==null||PactGearModelClient.model(stack,p)!=expected)throw new AssertionError("Baked/selected held model mismatch: "+loc);
   if(++stable>=(state.equals("draw-early")||state.equals("draw-mid")||state.equals("charge")?1:12)&&!saved.equals(requested)){ready=true;}
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void capture(RenderGuiEvent.Post e){
  if(!ENABLED||!ready||saved.equals(requested))return;
  try{
   var mc=Minecraft.m_91087_();var p=mc.f_91074_;
   if(p==null||mc.f_91080_!=null||mc.f_91066_.m_92176_()!=camera)return;
   if(camera==CameraType.FIRST_PERSON&&!group.equals("vanilla_bow")){
    if(PactHeldGripClient.renderedForQA<=0){
     // Early draw is captured at the first matching tick; allow the real
     // renderer to execute a frame before requiring attachment evidence.
     return;
    }
    if(group.equals("bow")&&state.startsWith("draw")&&PactHeldGripClient.pullsForQA<=0)return;
   }
   if(camera==CameraType.FIRST_PERSON&&group.equals("vanilla_bow")&&PactHeldGripClient.renderedForQA!=0)
    throw new AssertionError("Custom hand appeared on plain vanilla bow");
   Files.createDirectories(OUT);
   Path png=OUT.resolve(group+"-"+label+".png");
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("Screenshot not written "+png);
   saved=requested;ready=false;
   System.out.println("HELD CLIENT VISUAL PASS "+label+" "+png);
   Files.writeString(OUT.resolve(label+".ok"),"Actual selected baked model, camera/use state, attached skin arms verified when applicable; "+png.getFileName());
  }catch(Throwable ex){fail(ex);}
 }
}

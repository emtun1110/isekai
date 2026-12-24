package vn.isekai;

import java.nio.file.*;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Test-only class in a disposable client mod copy. Captures actual worn renders. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class WearableClientQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.wearableqa");
 static final Path STEP=Path.of("qa-wearable-step.txt"),OUT=Path.of("wearable-smoke");
 static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 static String requested="",saved="",label="",kind="",state="";
 static int grade,named,stable,attempt;
 static CameraType camera;
 static boolean ready;
 static java.lang.reflect.Field motion;
 static void fail(Throwable ex){ex.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}}
 static boolean armor(net.minecraft.world.entity.LivingEntity p){
  for(int i=0;i<4;i++){
   var x=p.m_6844_(SLOTS[i]);int f=(named==1?43:13)+i;
   if(!PactGearModelClient.designated(x)||PactGearAffixes.family(x)!=f||PactGearAffixes.grade(x)!=grade)return false;
   var base=PactGearModelClient.armorBase(x,new ResourceLocation("minecraft","textures/models/armor/diamond_layer_"+(i==2?2:1)+".png"),null);
   if(base==null||!base.equals(new ResourceLocation("isekai",PactGearVisualProfile.armorBase(f,grade))))throw new AssertionError("actual armor base lookup "+f+"/"+grade);
   var glow=PactGearModelClient.armor(p,SLOTS[i]);String path=PactGearVisualProfile.armorTexture(f,grade);
   if(path==null?glow!=null:!new ResourceLocation("isekai",path).equals(glow))throw new AssertionError("actual armor emissive lookup "+f+"/"+grade);
   if(PactGearArmorDetails.boxes(f,grade).isEmpty()!=(grade<5))throw new AssertionError("actual armor details "+f+"/"+grade);
  }
  return true;
 }
 static boolean wing(net.minecraft.world.entity.LivingEntity p)throws Exception{
  var x=p.m_6844_(EquipmentSlot.CHEST);
  if(!PactGearModelClient.designated(x)||PactGearAffixes.family(x)!=25||PactGearAffixes.grade(x)!=grade)return false;
  var base=PactGearModelClient.wings(x,new ResourceLocation("minecraft","textures/entity/elytra.png"));
  if(!new ResourceLocation("isekai",PactGearVisualProfile.wings(25,grade)).equals(base))throw new AssertionError("actual wing texture "+grade);
  // The weak motion map is populated only by the actual custom worn wing
  // renderer. The native model/texture fallback cannot fake these markers.
  if(motion==null){motion=CelestialPlumes.class.getDeclaredField("motion");motion.setAccessible(true);}
  Object value=((Map<?,?>)motion.get(null)).get(p);
  if(!(value instanceof CelestialPlumes.Motion m))return false;
  if(state.equals("glide"))return m.glide>.93f&&m.fold<.07f;
  if(state.equals("crouch"))return m.fold>.93f&&m.glide<.07f;
  return m.fold<.07f&&m.glide<.07f;
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(!ENABLED||e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;
  if(p==null||mc.f_91080_!=null||!Files.isRegularFile(STEP))return;
  try{
   String cmd=Files.readString(STEP).trim();
   if(!cmd.equals(requested)){
    String[] a=cmd.split(" ");
    if(a.length!=6||!a[0].matches("[0-9]{2}")||!a[1].matches("armor|wing")||!a[4].matches("idle|crouch|glide"))throw new AssertionError("Bad wearable QA command");
    requested=cmd;label=String.join("-",a);kind=a[1];grade=Integer.parseInt(a[2]);named=Integer.parseInt(a[3]);state=a[4];camera=CameraType.valueOf(a[5]);
    if(grade<1||grade>(kind.equals("wing")?12:10)||named<0||named>1||
       state.equals("glide")&&!kind.equals("wing")||named==1&&grade<5)throw new AssertionError("Invalid "+cmd);
    stable=attempt=0;ready=false;mc.f_91066_.m_92157_(camera);
   }
   if(saved.equals(requested)){
    mc.f_91066_.f_92089_.m_7249_(false);mc.f_91066_.f_92090_.m_7249_(false);return;
   }
   // Actual crouch and jump key states. In survival, the falling player's
   // native LocalPlayer.aiStep emits START_FALL_FLYING on a jump edge.
   mc.f_91066_.f_92090_.m_7249_(state.equals("crouch"));
   mc.f_91066_.f_92089_.m_7249_(state.equals("glide")&&!p.m_21255_()&&!p.m_20096_()&&++attempt%4==1);
   boolean inPose=state.equals("glide")?p.m_21255_():state.equals("crouch")?p.m_6047_()&&!p.m_21255_()&&p.m_20096_():!p.m_6047_()&&!p.m_21255_()&&p.m_20096_();
   boolean checked=kind.equals("armor")?armor(p):wing(p);
   if(!checked||!inPose||mc.f_91066_.m_92176_()!=camera){stable=0;ready=false;return;}
   if(++stable>=12)ready=true;
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void capture(RenderGuiEvent.Post e){
  if(!ENABLED||!ready||saved.equals(requested))return;
  try{
   var mc=Minecraft.m_91087_();var p=mc.f_91074_;
   if(p==null||mc.f_91080_!=null||mc.f_91066_.m_92176_()!=camera)return;
   if(state.equals("glide")&&!p.m_21255_())return;
   Files.createDirectories(OUT);Path png=OUT.resolve("wearable-"+label+".png");
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("Missing screenshot "+png);
   saved=requested;ready=false;
   System.out.println("WEARABLE CLIENT VISUAL PASS "+label+" "+png);
   Files.writeString(OUT.resolve(label+".ok"),"Actual wearable lookup, camera and live pose verified; "+png.getFileName());
  }catch(Throwable ex){fail(ex);}
 }
}

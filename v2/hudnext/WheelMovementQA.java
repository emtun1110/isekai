package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** QA-only, driven by physical X11 input in a disposable Forge world. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class WheelMovementQA {
 static String stage="";static boolean opened,done,forward,jump,sprint,shot,sprintDemand,nativeSprintKey;static net.minecraftforge.client.settings.IKeyConflictContext originalSprintContext;static double x,z,travel;
 static final Path CMD=Path.of("qa-wheel-step.txt");
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void movement(MovementInputUpdateEvent e){
  if(stage.isBlank()||done||!(Minecraft.m_91087_().f_91080_ instanceof Wheel40))return;
  var i=e.getInput();forward|=i.f_108567_>.5f;jump|=i.f_108572_;
  var key=Minecraft.m_91087_().f_91066_.f_92091_;
  boolean demand=Wheel40.down(key);
  if(demand&&!sprintDemand)System.out.println("WHEEL SPRINT INPUT raw=true native="+key.m_90857_()+" context="+key.getKeyConflictContext()+" food="+Minecraft.m_91087_().f_91074_.m_36324_().m_38702_());
  sprintDemand|=demand;nativeSprintKey|=demand&&key.m_90857_();
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END||!Files.isRegularFile(CMD))return;
  var mc=Minecraft.m_91087_();var player=mc.f_91074_;if(player==null)return;
  String input=Files.readString(CMD).trim();
  if(!input.equals(stage)){stage=input;opened=done=forward=jump=sprint=shot=sprintDemand=nativeSprintKey=false;originalSprintContext=mc.f_91066_.f_92091_.getKeyConflictContext();travel=0;System.out.println("WHEEL READY "+stage);}
  if(done)return;
  if(mc.f_91080_ instanceof Wheel40){
   if(!opened){opened=true;x=player.m_20185_();z=player.m_20189_();System.out.println("WHEEL OPEN "+stage);}
   travel=Math.max(travel,Math.hypot(player.m_20185_()-x,player.m_20189_()-z));sprint|=player.m_20142_();return;
  }
  if(opened){done=true;
   System.out.println("WHEEL EXIT "+stage+" active="+mc.m_91606_()+" focused="+Wheel40.focused()+" key="+Wheel40.down(PactKeys.keys[11])+" at="+System.currentTimeMillis());
   if(mc.f_91066_.f_92091_.getKeyConflictContext()!=originalSprintContext)throw new AssertionError("WHEEL sprint context leaked after "+stage);
   if(stage.equals("send")&&(!forward||!jump||!sprint||!sprintDemand||!nativeSprintKey||travel<.3||!shot))throw new AssertionError("WHEEL movement: "+travel+" forward="+forward+" jump="+jump+" sprint="+sprint+" rawSprint="+sprintDemand+" nativeSprint="+nativeSprintKey+" shot="+shot);
   System.out.println("WHEEL CLOSED "+stage+" travel="+travel+" forward="+forward+" jump="+jump+" sprint="+sprint);}
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e)throws Exception{
  if(!stage.equals("send")||shot||!(e.getScreen() instanceof Wheel40 w)||!forward||!jump||w.selected!=1)return;
  try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(Path.of("wheel-movement.png"));}shot=true;System.out.println("WHEEL SELECTED DANGER");
 }
}

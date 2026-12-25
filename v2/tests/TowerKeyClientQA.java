package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Test-only observer for real Forge client physical apostrophe and remapped Alt+F9.
 * Never invokes the menu action directly. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class TowerKeyClientQA {
 static boolean enabled=Boolean.getBoolean("isekai.towerkeyqa");
 static boolean acknowledged,opened,leftChat;
 static String step="";
 static int chatTicks,raw;
 @SubscribeEvent public static void key(InputEvent.Key e){
  if(enabled&&e.getAction()==1&&(e.getKey()==39||e.getKey()==298)){
   raw++;System.out.println("TOWER KEY RAW "+e.getKey()+" mods="+e.getModifiers());
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(TickEvent.ClientTickEvent e){
  if(!enabled||e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();var k=PactKeys.towerKey;
  if(mc.f_91074_==null||mc.f_91073_==null||k==null)return;
  try{
   var path=Path.of("tower-key-step.txt");
   if(!Files.isRegularFile(path))return;
   String next=Files.readString(path).strip();
   if(!step.equals(next)){
    step=next;acknowledged=opened=leftChat=false;chatTicks=raw=0;
    if(next.equals("remap")){k.setKeyModifierAndCode(net.minecraftforge.client.settings.KeyModifier.ALT,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.m_84895_(298));net.minecraft.client.KeyMapping.m_90854_();}
    if(!next.equals("default")&&!next.equals("chat")&&!next.equals("remap"))throw new AssertionError("Bad tower-key step "+next);
   }
   if(!acknowledged){
    if(step.equals("chat")&&!(mc.f_91080_ instanceof ChatScreen)||!step.equals("chat")&&mc.f_91080_!=null)return;
    int expected=step.equals("remap")?298:39;
    if(k.getKey().m_84873_()!=expected)throw new AssertionError("Wrong tower binding: "+k.getKey().m_84873_());
    acknowledged=true;
    System.out.println("TOWER KEY READY "+step);
    return;
   }
   if(step.equals("chat")){
    if(mc.f_91080_ instanceof PactAtlas)throw new AssertionError("Tower key opened menu from chat!");
    if(!leftChat&&mc.f_91080_==null){leftChat=true;chatTicks=0;}
    if(leftChat&&++chatTicks==10)System.out.println("TOWER KEY CHAT PASS");
   }else if(!opened&&mc.f_91080_ instanceof PactAtlas a){
    if(a.tab!=PactKeys.TOWER_TAB||!a.towerLanding())throw new AssertionError("Wrong tower destination "+a.tab);
    opened=true;System.out.println("TOWER KEY PASS "+step);
   }
  }catch(Throwable ex){System.out.println("TOWER KEY QA FAIL "+ex);ex.printStackTrace();}
 }
}

package vn.isekai;

import java.nio.file.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

/** Native-only screenshot fixture; never shipped in official mod. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class StaffVisualQA {
 static final Path CMD=Path.of("qa-staff-step.txt");
 static String stage="";
 static final HashSet<String> shots=new HashSet<>();
 static Object field(String field)throws Exception{
  Field f=PactStaffClient.class.getDeclaredField(field);f.setAccessible(true);return f.get(null);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void frame(RenderGuiEvent.Post e)throws Exception{
  if(!Files.isRegularFile(CMD))return;var mc=Minecraft.m_91087_();
  if(mc.f_91074_==null||mc.f_91080_!=null)return;
  String next=Files.readString(CMD).trim();
  if(!stage.equals(next)){stage=next;shots.clear();System.out.println("STAFF CLIENT READY "+stage);}
  if(stage.equals("g")&&Boolean.TRUE.equals(field("selecting"))&&field("preview")!=null)shot(mc,"g-preview");
  var pose=((Map<?,?>)field("poses")).get(mc.f_91074_.m_19879_());
  if(pose==null)return;
  var method=pose.getClass().getDeclaredMethod("kind");method.setAccessible(true);int kind=(Integer)method.invoke(pose);
  if(stage.equals("lmb")&&kind==1)shot(mc,"lmb-release");
  if(stage.equals("rmb")&&kind==2&&(Integer)field("chargeQuads")>0)shot(mc,"rmb-charge");
  if(stage.equals("rmb")&&kind==5)shot(mc,"rmb-release");
  if(stage.equals("g")&&kind==3&&(Integer)field("chargeQuads")>0&&(Integer)field("lockedQuads")>0)shot(mc,"g-charge");
  if(stage.equals("g")&&kind==6)shot(mc,"g-release");
 }
 static void shot(Minecraft mc,String label)throws Exception{
  if(!shots.add(label))return;
  try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(Path.of("staff-"+label+".png"));}
  System.out.println("STAFF CLIENT RENDER "+label);
 }
}

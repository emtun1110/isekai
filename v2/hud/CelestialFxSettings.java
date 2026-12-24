package vn.isekai;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class CelestialFxSettings {
 private static final Path FILE=Path.of("config","isekai-celestial-fx.properties");
 private static CelestialFxPreferences.Value value=read();
 static KeyMapping key;
 private static CelestialFxPreferences.Value read(){
  if(Files.isRegularFile(FILE))try(var in=Files.newInputStream(FILE)){var p=new Properties();p.load(in);return CelestialFxPreferences.load(p);}catch(IOException|IllegalArgumentException ex){System.err.println("ISEKAI: cannot read local FX settings: "+ex.getClass().getSimpleName());}
  return CelestialFxPreferences.DEFAULT;
 }
 static CelestialFxPreferences.Value get(){return value;}
 static boolean enable(CelestialFxPreferences.Layer l){return value.enabled(l);}
 static boolean write(CelestialFxPreferences.Value change){
  try{Files.createDirectories(FILE.getParent());var temp=Files.createTempFile(FILE.getParent(),"celestial-fx-",".tmp");
   try{try(var out=Files.newOutputStream(temp)){CelestialFxPreferences.save(change).store(out,"ISEKAI client-only effect preferences");}
    try{Files.move(temp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ex){Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING);}
   }finally{Files.deleteIfExists(temp);}
   value=change;PactGearClient.settingsChanged();return true;
  }catch(IOException ex){return false;}
 }
 @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
  e.register(key=new KeyMapping("Celestial Forge • Hiệu ứng",KeyConflictContext.IN_GAME,KeyModifier.ALT,InputConstants.Type.KEYSYM,86,"Isekai 3.0"));
 }
 // Default chord is edge-triggered even if another V mapping consumed the
 // Forge click during the same frame. Respect an explicitly rebound key.
 private static boolean chordHeld;
 static void pollDefaultChord(Minecraft mc){
  boolean active=(key==null||key.m_90864_())&&net.minecraft.client.gui.screens.Screen.m_96639_()&&org.lwjgl.glfw.GLFW.glfwGetKey(mc.m_91268_().m_85439_(),86)==org.lwjgl.glfw.GLFW.GLFW_PRESS;
  if(active&&!chordHeld)Listen.open();chordHeld=active;
 }
 @Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
 public static final class Listen {
  private static void open(){var mc=Minecraft.m_91087_();if(mc.f_91073_!=null&&mc.f_91074_!=null&&mc.f_91080_==null){mc.m_91152_(new CelestialFxScreen());System.out.println("CELESTIAL FX SCREEN OPEN");}}
  @SubscribeEvent public static void tickCelestialFx(TickEvent.ClientTickEvent e){
   if(e.phase!=TickEvent.Phase.END||key==null)return;boolean pressed=false;while(key.m_90859_())pressed=true;
   if(pressed)open();
  }
  // Forge's modifier mapping can share V with the normal profession binding.
  // Use the exact input modifier/key as a fallback; never steal unmodified V.
  // The screen check in open also prevents a second open from the tick path.
  @SubscribeEvent public static void raw(net.minecraftforge.client.event.InputEvent.Key e){
   if(e.getAction()!=org.lwjgl.glfw.GLFW.GLFW_PRESS)return;
   int modifiers=e.getModifiers();
   if(key==null){if(e.getKey()==86&&(modifiers&4)!=0)open();return;}
   if(!key.m_90832_(e.getKey(),e.getScanCode()))return;
   var modifier=key.getKeyModifier();boolean matching=switch(modifier){case ALT->(modifiers&4)!=0;case SHIFT->(modifiers&1)!=0;case CONTROL->(modifiers&2)!=0;case NONE->(modifiers&7)==0;};
   if(matching)open();
  }
 }
}

package vn.isekai;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Local, temporary render override. Never writes a player position or the user's F5 setting. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactShadowSceneClient {
 private static Object world;
 private static Entity player;
 private static int active,ticks,perspective=-1;
 private static float yaw;
 static void receive(String body){
  String[] fields=body.length()<=30?body.split("[|]",-1):new String[0];
  if(fields.length!=3)return;
  try{
   int id=Integer.parseInt(fields[0]),length=Integer.parseInt(fields[2]);
   if(id<=0)return;
   if(fields[1].equals("0")&&length==0){if(active==id)clear();return;}
   if(!fields[1].equals("1")||length<1||length>120||id==active||!enabled())return;
   var mc=Minecraft.m_91087_();
   if(mc.f_91073_==null||mc.f_91074_==null||mc.m_91403_()==null)return;
   world=mc.f_91073_;player=(Entity)(Object)mc.f_91074_;active=id;ticks=length;perspective=-1;yaw=player.m_146908_();
  }catch(NumberFormatException ignored){}
 }
 static boolean enabled(){
  try{
   // The opt-out works without changing a shared/server configuration.
   return !Files.exists(Path.of("config","isekai-disable-overview-camera"));
  }catch(SecurityException ignored){return false;}
 }
 private static boolean valid(){
  if(active==0)return false;
  var mc=Minecraft.m_91087_();
  if(mc.f_91073_!=world||(Object)mc.f_91074_!=player||mc.m_91403_()==null||!player.m_6084_()){clear();return false;}
  return true;
 }
 public static float yaw(Entity target,boolean detached,boolean mirrored){
  if(!valid())return Float.NaN;
  if(target!=player){clear();return Float.NaN;}
  int view=(detached?1:0)|(mirrored?2:0);
  if(perspective<0)perspective=view;
  else if(perspective!=view){clear();return Float.NaN;} // The player chose a different F5 view mid-cast.
  return yaw;
 }
 private static void clear(){active=ticks=0;world=null;player=null;perspective=-1;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase==TickEvent.Phase.END&&valid()&&--ticks<=0)clear();
 }
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
}

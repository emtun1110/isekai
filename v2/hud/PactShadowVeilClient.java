package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactShadowVeilClient {
 private static final PactShadowMapState state=new PactShadowMapState();
 private static Object level;
 private static void world(){
  Object next=Minecraft.m_91087_().f_91073_;
  if(level!=next){state.clear();level=next;}
 }
 static void receive(String body){world();state.receive(body);}
 public static boolean hidden(Entity entity){world();return entity!=null&&state.hidden(entity.m_19879_());}
 public static boolean hiddenUuid(UUID id){world();return state.hidden(id);}
 @SubscribeEvent public static void clientTick(TickEvent.ClientTickEvent e){if(e.phase==TickEvent.Phase.END)world();}
 @SubscribeEvent public static void leave(ClientPlayerNetworkEvent.LoggingOut e){state.clear();level=null;}
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void name(RenderNameTagEvent e){if(hidden(e.getEntity()))e.setResult(Event.Result.DENY);}
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void sound(PlayLevelSoundEvent.AtEntity e){if(hidden(e.getEntity()))e.setCanceled(true);}
}

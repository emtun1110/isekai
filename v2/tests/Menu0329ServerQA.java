package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Isolated test-only seed, never packaged in production. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Menu0329ServerQA {
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
  if(!Boolean.getBoolean("isekai.menu0329qa")||!(e.getEntity() instanceof ServerPlayer p)||!p.m_7755_().getString().equals("ShieldQA"))return;
  Realm.put(Shop14.bag(p),Luck.key[7],2);
  System.out.println("MENU0329 QA SEEDED 2 STAR CHESTS");
 }
}

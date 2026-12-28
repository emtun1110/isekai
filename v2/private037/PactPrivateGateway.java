package vn.isekai;
import java.nio.file.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerNegotiationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/** Gate before Forge handshake completes; name must belong to a live pinned TLS tunnel. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactPrivateGateway {
 private static final Path ROOT=Path.of(".");
 private static volatile PrivateTunnel.Gateway gateway;
 private static volatile MinecraftServer server;
 private static volatile boolean mandatory;
 static boolean needsGate(boolean dedicated,boolean online,boolean accessMarker,boolean modelMarker){
  return dedicated&&!online&&(accessMarker||modelMarker);
 }
 @SubscribeEvent public static void start(ServerStartingEvent e){
  stopGateway();
  server=e.getServer();
  mandatory=needsGate(server.m_6982_(),server.m_129797_(),Files.exists(ROOT.resolve(PrivateAccessConfig.HOST),LinkOption.NOFOLLOW_LINKS),Files.exists(PactCosmeticServer.PRIVATE,LinkOption.NOFOLLOW_LINKS));
  if(!mandatory)return;
  try{
   Properties p=new Properties();try(var in=Files.newInputStream(ROOT.resolve("server.properties"))){p.load(in);}
   if(!PrivateAccessConfig.ready(ROOT,p)||!server.m_6846_().m_11311_())throw new IllegalStateException("Private transport not configured");
   var h=PrivateAccessConfig.loadHost(ROOT);
   if(!"127.0.0.1".equals(server.m_130009_())||server.m_7010_()!=h.backend())throw new IllegalStateException("Backend is not loopback-only");
   var candidate=new PrivateTunnel.Gateway(PrivateTunnel.serverContext(PrivateAccessConfig.loadStore(ROOT,h),h.password().toCharArray()),
    new InetSocketAddress("0.0.0.0",h.port()),new InetSocketAddress("127.0.0.1",h.backend()),h.id(),h.keys());
   try{candidate.start();gateway=candidate;}catch(Exception fail){candidate.close();throw fail;}
   System.out.println("[ISEKAI private] TLS gateway active; direct backend login denied.");
  }catch(Exception ex){
   gateway=null;System.err.println("[ISEKAI private] Gateway unavailable. Private-mode login denied until corrected.");
  }
 }
 @SubscribeEvent public static void negotiate(PlayerNegotiationEvent e){
  if(!mandatory)return;
  var g=gateway;var s=server;var profile=e.getProfile();
  // In Forge's offline negotiation the GameProfile ID is still null.
  // Vanilla resolves its deterministic OfflinePlayer UUID at actual login.
  // Any non-null mismatching claimed UUID is rejected.
  if(g!=null&&s!=null&&s.m_6846_().m_11311_()&&profile!=null&&g.authorized(e.getConnection().m_129523_(),profile.getName(),OfflineAccess.negotiationUuid(profile.getName(),profile.getId())))return;
  // Never let an unauthorized Forge login advance, even if another channel
  // replies and disconnect is asynchronous. Future lifetime is this connection.
  e.enqueueWork(new CompletableFuture<Void>());
  var reason=Component.m_237113_("ISEKAI: truy cập qua cổng riêng với mã mời hợp lệ.");
  if(e.getConnection().m_129538_() instanceof ServerLoginPacketListenerImpl login)login.m_10053_(reason);
  else e.getConnection().m_129507_(reason);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void joined(PlayerEvent.PlayerLoggedInEvent e){
  if(mandatory&&e.getEntity() instanceof ServerPlayer p&&!allowed(p))p.f_8906_.m_9942_(Component.m_237113_("ISEKAI: xác thực cổng riêng không hợp lệ."));
 }
 static boolean allowed(ServerPlayer p){
  var g=gateway;var s=server;
  return mandatory&&g!=null&&p!=null&&p.m_20194_()==s&&s!=null&&s.m_6846_().m_11311_()&&
    p.f_8906_!=null&&g.authorized(p.f_8906_.m_264262_(),p.m_36316_().getName(),p.m_20148_());
 }
 @SubscribeEvent public static void stopped(ServerStoppedEvent e){stopGateway();mandatory=false;server=null;}
 private static void stopGateway(){var g=gateway;gateway=null;if(g!=null)g.close();}
}

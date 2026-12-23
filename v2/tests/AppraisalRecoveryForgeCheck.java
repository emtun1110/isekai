package vn.isekai;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class AppraisalRecoveryForgeCheck {
 static void check(boolean b,String what){if(!b)throw new AssertionError(what);}
 static final class Wire extends Connection {
  final List<PactAppraisalShop.Frame> frames=new ArrayList<>();
  Wire(){super(PacketFlow.SERVERBOUND);}
  @Override public void m_129512_(Packet<?> packet){
   if(packet instanceof ClientboundCustomPayloadPacket payload&&payload.m_132042_().toString().equals("isekai:pact61")){
    var b=payload.m_132045_();try{if(b.m_130242_()==11)frames.add(PactAppraisalShop.decode(b));}finally{b.release();}
   }
  }
  PactAppraisalShop.Frame last(){check(!frames.isEmpty(),"explicit modern response missing");return frames.get(frames.size()-1);}
  void clear(){frames.clear();}
 }
 static void terminal(Wire w,int client,int session,String why){var f=w.last();check(f.client()==client&&f.session()==session&&f.total()==0&&f.views().isEmpty()&&f.selected().isEmpty()&&f.quote()==0&&!f.confirm()&&f.coins()==0&&!f.message().isBlank(),why+" no inventory/quote leak: "+f);w.clear();}
 @SubscribeEvent public static void run(ServerStartedEvent e){var server=e.getServer();var prior=Star.srv;ServerPlayer p=null,other=null;
  try{
   Star.srv=server;p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"ShopRecovery"));var wire=new Wire();p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,wire,p);
   p.m_150109_().m_6836_(1,new ItemStack(Economy.item("minecraft:iron_ingot"),12));var rare=TowerKit.make(new Stage(java.math.BigInteger.ONE,false,false),1,5);p.m_150109_().m_6836_(2,rare);
   var cash=Isekai.book(p).coin();p.f_36096_=ChestMenu.m_39234_(1,p.m_150109_());
   check(Pact.action(p,"appraisal open 4001")==0&&PactAppraisalShop.frame(p)==null,"outer container denial");terminal(wire,4001,0,"container guard gives modern terminal frame");
   check(PactAppraisal.action(p,"appraisal open 4002")==0,"direct container denial");terminal(wire,4002,0,"direct denial correlated");p.f_36096_=p.f_36095_;
   Star.deals.put(Star.id(p),null);try{check(Pact.action(p,"appraisal open 4003")==0,"trade denial");terminal(wire,4003,0,"trade modern response");}finally{Star.deals.remove(Star.id(p));}
   p.m_143403_(GameType.ADVENTURE);check(Pact.action(p,"appraisal open 4004")==0,"adventure denial");terminal(wire,4004,0,"mode denial");p.m_143403_(GameType.SURVIVAL);
   check(Pact.action(p,"appraisal open 4005")==1,"safe retry opens");var opened=PactAppraisalShop.frame(p);check(wire.last().total()>=41,"full inventory reply");wire.clear();
   check(Pact.action(p,"appraisal pick "+opened.session()+" "+opened.revision()+" 2 0")==1,"rare pick");var selected=PactAppraisalShop.frame(p);
   check(Pact.action(p,"appraisal sell "+selected.session()+" "+selected.revision()+" "+selected.quote())==1,"rare confirmation begins");var warned=PactAppraisalShop.frame(p);check(warned.confirm(),"confirmation fixture");wire.clear();
   var fld=PactAppraisalShop.class.getDeclaredField("sessions");fld.setAccessible(true);@SuppressWarnings("unchecked") var sessions=(Map<ServerPlayer,PactAppraisalShop.Session>)fld.get(null);sessions.get(p).expiry=PactAppraisalShop.now(p)-1;
   check(Pact.action(p,"appraisal refresh "+warned.session()+" "+warned.revision())==0&&PactAppraisalShop.frame(p)==null,"expired refresh actively closes");terminal(wire,4005,warned.session(),"expiry correlated");
   check(Pact.action(p,"appraisal confirm "+warned.session()+" "+warned.revision()+" "+warned.quote())==0,"stale confirmation refused");terminal(wire,0,warned.session(),"missing session generic response");
   check(Isekai.book(p).coin().equals(cash)&&!rare.m_41619_(),"expiry never sells");
   check(Pact.action(p,"appraisal open 4006")==1,"retry new nonce");var fresh=PactAppraisalShop.frame(p);check(fresh.session()!=opened.session()&&fresh.quote()==0&&fresh.selected().isEmpty(),"fresh selection and quote");wire.clear();
   check(Pact.action(p,"appraisal refresh "+opened.session()+" "+opened.revision())==0,"old session ignored");terminal(wire,0,opened.session(),"stale response contains old ID only");check(PactAppraisalShop.frame(p).session()==fresh.session(),"stale request cannot close new session");
   p.f_36096_=ChestMenu.m_39234_(1,p.m_150109_());check(Pact.action(p,"appraisal refresh "+fresh.session()+" "+fresh.revision())==0&&PactAppraisalShop.frame(p)==null,"became unsafe invalidates session");terminal(wire,4006,fresh.session(),"unsafe active session closes");p.f_36096_=p.f_36095_;
   check(Pact.action(p,"appraisal open 4007")==1&&PactAppraisalShop.frame(p).quote()==0,"recovery succeeds after container closed");
   check(Pact.action(p,"appraisal abandon 4006")==0&&PactAppraisalShop.frame(p).client()==4007,"stale abandoned nonce cannot close fresh session");
   check(Pact.action(p,"appraisal abandon 4007")==1&&PactAppraisalShop.frame(p)==null,"unacknowledged open closes by exact client nonce");
   check(Pact.action(p,"appraisal open 4008")==1,"retry after abandon opens fresh");
   check(Pact.action(p,"appraisal abandon 4007")==0&&PactAppraisalShop.frame(p).client()==4008,"late old close cannot close new nonce");
   other=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"ShopOther"));var otherWire=new Wire();other.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,otherWire,other);
   check(Pact.action(other,"appraisal open 4008")==1,"different authenticated player can have the same local client nonce");
   var otherSession=PactAppraisalShop.frame(other);
   p.f_36096_=ChestMenu.m_39234_(1,p.m_150109_());
   check(Pact.action(p,"appraisal abandon 4008")==1&&PactAppraisalShop.frame(p)==null,"closing before retry acknowledgement closes exact latest nonce even when unsafe");
   check(PactAppraisalShop.frame(other).session()==otherSession.session(),"same nonce on a different player connection remains open");
   check(Pact.action(p,"appraisal abandon 4008")==0&&PactAppraisalShop.frame(other).session()==otherSession.session(),"repeated abandonment has no cross-player effect");
   check(Pact.action(other,"appraisal abandon 4008")==1&&PactAppraisalShop.frame(other)==null,"other authenticated player closes own nonce");
   p.f_36096_=p.f_36095_;
   System.out.println("APPRAISAL CORRELATED PREACK CLOSE FORGE PASS");
   System.out.println("APPRAISAL RECOVERY FORGE PASS EXPLICIT DENIAL EXPIRY STALE NO SALE");
  }catch(Throwable t){System.out.println("APPRAISAL RECOVERY FORGE FAIL");t.printStackTrace();}finally{if(p!=null){Star.deals.remove(Star.id(p));PactAppraisalShop.close(p);}if(other!=null)PactAppraisalShop.close(other);Star.srv=prior;}
 }
}

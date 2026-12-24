package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Actual Forge authority behind the bounded typed route; real client fixture tests packet and physical input. */
@Mod.EventBusSubscriber(modid="isekai")
public final class AppraisalTypedForgeCheck {
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static PactAppraisalShop.Frame f(ServerPlayer p){return Objects.requireNonNull(PactAppraisalShop.frame(p));}
 static int act(ServerPlayer p,PactUiInput.Request r){ok(r.valid(),"typed request validity");return Pact.action(p,r.command());}
 static PactUiInput.Request request(ServerPlayer p,int op,int c,int d){var f=f(p);return new PactUiInput.Request(op,f.session(),f.revision(),c,d);}
 @SubscribeEvent public static void run(ServerStartedEvent e){var server=e.getServer();var prev=Star.srv;var actors=new ArrayList<ServerPlayer>();try{
  Star.srv=server;var p=GearAffixForgeCheckSpecial.actor(server,"TypedPaid");var q=GearAffixForgeCheckSpecial.actor(server,"TypedOther");actors.add(p);actors.add(q);
  ok(!PactWire.uiCurrent(p,null)&&!PactWire.uiCurrent(p,new Object())&&!PactWire.uiCurrent(p,p.f_8906_),"unenrolled forged actor cannot be active connection");
  Star.put(p,"star",2000);Star.buy(p,0);ItemStack paid=null;
  for(int i=0;i<36;i++){var x=p.m_150109_().m_8020_(i);if(PactGearIdentity.paidArtifact(x)&&PactAppraisal.price(x,x.m_41613_())>0){paid=x;p.m_150109_().m_6836_(i,ItemStack.f_41583_);break;}}
  ok(paid!=null&&PactAppraisal.rank(paid)==0,"actual native paid purchase with real rank zero");
  var inv=p.m_150109_();inv.m_6836_(0,new ItemStack(Economy.item("minecraft:iron_ingot")));inv.m_6836_(9,paid);inv.m_6836_(10,new ItemStack(Economy.item("minecraft:dirt")));
  ok(act(p,new PactUiInput.Request(PactUiInput.OPEN,1001,0,0,0))==1&&act(q,new PactUiInput.Request(PactUiInput.OPEN,1002,0,0,0))==1,"two separate typed sessions");
  var foreign=request(p,PactUiInput.PICK,9,0);ok(act(q,foreign)==0&&f(q).selected().isEmpty(),"cross-user session cannot select");
  ok(act(p,foreign)==1,"select paid actual item");var initial=f(p);var saved=inv.m_8020_(9).m_41777_();var cash=Isekai.book(p).coin();int expected=initial.coins();ok(expected>0&&initial.views().get(9).rank()==0,"unchanged price/no invented rank");
  ok(act(p,request(p,PactUiInput.CONFIRM,initial.quote(),0))==0,"cannot pre-confirm paid" );
  var first=request(p,PactUiInput.SELL,initial.quote(),0);ok(act(p,first)==1&&f(p).confirm()&&f(p).quote()!=initial.quote()&&ItemStack.m_41728_(saved,inv.m_8020_(9))&&Isekai.book(p).coin().equals(cash),"first paid sell warns + retains exact item and coins");
  ok(act(p,first)==0&&f(p).confirm(),"first token stale");
  ok(act(p,request(p,PactUiInput.CANCEL,0,0))==1&&!f(p).confirm()&&f(p).selected().equals(List.of(9))&&ItemStack.m_41728_(saved,inv.m_8020_(9)),"cancel retains exact paid item");
  ok(act(p,request(p,PactUiInput.SELL,f(p).quote(),0))==1&&f(p).confirm(),"new warning");
  var confirm=request(p,PactUiInput.CONFIRM,f(p).quote(),0);ok(act(p,confirm)==1&&inv.m_8020_(9).m_41619_()&&Isekai.book(p).coin().equals(cash.add(BigInteger.valueOf(expected))),"fresh typed second confirm exact paid sale");
  ok(act(p,confirm)==0&&Isekai.book(p).coin().equals(cash.add(BigInteger.valueOf(expected))),"typed confirm replay no double credit");
  var lock=request(p,PactUiInput.LOCK,10,1);ok(act(p,lock)==1&&Pact.locked(inv.m_8020_(10)),"zero-value safe item explicit lock");
  ok(act(p,lock)==0&&Pact.locked(inv.m_8020_(10)),"stale lock request cannot toggle");
  int revision=f(p).revision();ok(act(p,request(p,PactUiInput.LOCK,10,1))==1&&Pact.locked(inv.m_8020_(10))&&f(p).revision()==revision,"same desired state idempotent");
  ok(act(p,request(p,PactUiInput.LOCK,10,0))==1&&!Pact.locked(inv.m_8020_(10)),"desired unlock");
  ok(act(q,new PactUiInput.Request(PactUiInput.ABANDON,1001,0,0,0))==0&&f(p).client()==1001&&f(q).client()==1002,"foreign abandon cannot close another user session");
  ok(act(p,new PactUiInput.Request(PactUiInput.ABANDON,1001,0,0,0))==1&&PactAppraisalShop.frame(p)==null,"same nonce close");
  System.out.println("APPRAISAL TYPED FORGE PASS REAL PAID TWO-STEP EXACT PRICE NBT REPLAY CROSS-PLAYER IDEMPOTENT LOCK");
 }catch(Throwable t){System.out.println("APPRAISAL TYPED FORGE FAIL");t.printStackTrace();}finally{for(var p:actors)PactAppraisalShop.close(p);Star.srv=prev;}}
}

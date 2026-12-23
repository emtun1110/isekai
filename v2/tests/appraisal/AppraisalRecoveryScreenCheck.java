package vn.isekai;
import java.util.*;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;
final class AppraisalRecoveryScreenCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static void pendingClose(){
  var mc=net.minecraft.client.Minecraft.m_91087_();var wire=mc.m_91403_();wire.commands.clear();
  PactAppraisalScreen.open(null);var screen=(PactAppraisalScreen)mc.f_91080_;int pending=screen.client;
  screen.m_7379_();check(wire.commands.equals(List.of("khue appraisal open "+pending,"khue appraisal abandon "+pending)),"close before first ACK sends exact pending nonce");
  wire.commands.clear();PactAppraisalScreen.open(null);screen=(PactAppraisalScreen)mc.f_91080_;int old=screen.client;
  screen.recover("timeout");screen.retry();int next=screen.client;screen.m_7379_();
  check(wire.commands.equals(List.of("khue appraisal open "+old,"khue appraisal abandon "+old,"khue appraisal open "+next,"khue appraisal abandon "+next)),"retry/close abandon each exact pending nonce once");
  wire.commands.clear();PactAppraisalScreen.open(null);screen=(PactAppraisalScreen)mc.f_91080_;var other=new net.minecraft.client.multiplayer.ClientPacketListener();mc.connection=other;screen.m_7379_();
  check(other.commands.isEmpty(),"never send cancellation across replacement connection");mc.connection=wire;
  PactAppraisalScreen.open(null);screen=(PactAppraisalScreen)mc.f_91080_;mc.connection=other;screen.connectionChanged(other);screen.m_7379_();
  check(other.commands.isEmpty(),"connection recovery followed by ESC never abandons on new connection");mc.connection=wire;
 }
 public static void main(String[] args){
  pendingClose();
  var labels=new ArrayList<String>();var g=new net.minecraft.client.gui.GuiGraphics(){public int m_280182_(){return 480;}public int m_280206_(){return 300;}public int m_280056_(Font f,String s,int x,int y,int c,boolean shadow){labels.add(s);return 0;}};var font=new Font(){public int m_92895_(String s){return s.length()*5;}};
  var screen=new PactAppraisalScreen(null);screen.awaiting=System.nanoTime()-10_000_000_000L;screen.render(new PactOverlay(g,font),0,0);
  check(screen.frame==null&&screen.partial==null&&screen.hits.size()>=2&&!screen.local.equals("Đang lấy túi đồ…"),"open timeout must provide clear retry and back, not stuck loading");
  check(screen.retryable&&screen.awaiting==0&&screen.slotHits.isEmpty(),"timeout invalidates frame and auto request");
  var oldClient=screen.client;String retry=screen.resetForRetry();check(!screen.retryable&&screen.client!=oldClient&&retry.equals("appraisal open "+screen.client),"manual retry rotates nonce");
  var rows=new ArrayList<PactAppraisalShop.View>();for(int i=0;i<41;i++)rows.add(new PactAppraisalShop.View(i,new ItemStack(i,1),5,5,"",""));
  var old=new PactAppraisalShop.Frame(oldClient,2,1,7,true,20,"stale",List.of(2),rows);screen.load(old);check(screen.frame==null,"late old open ignored");
  var first=new PactAppraisalShop.Frame(screen.client,3,1,0,false,0,"partial",List.of(),List.copyOf(rows.subList(0,20)),0,41);
  var last=new PactAppraisalShop.Frame(screen.client,3,1,0,false,0,"partial",List.of(),List.copyOf(rows.subList(20,41)),20,41);
  screen.load(last);check(screen.partial==null&&screen.frame==null,"out of order tail rejected");screen.load(first);long limit=screen.partialLimit;
  screen.load(first);check(screen.partialLimit==limit,"duplicate first chunk cannot extend hard timeout");screen.render(new PactOverlay(g,font),0,0);check(screen.hits.size()==1&&screen.slotHits.isEmpty(),"partial safe with back only while receiving");
  screen.partialDeadline=System.nanoTime()-1;screen.render(new PactOverlay(g,font),0,0);check(screen.retryable&&screen.partial==null&&screen.hits.size()>=2&&screen.local.contains("gián đoạn"),"missing chunk timeout recovers");
  screen.load(last);check(screen.frame==null&&screen.partial==null,"late final chunk after timeout ignored");screen.resetForRetry();
  screen.load(new PactAppraisalShop.Frame(screen.client,0,0,0,false,0,"Đóng kho rồi thử lại.",List.of(),List.of()));
  check(screen.retryable&&screen.local.contains("Đóng kho"),"explicit denied open uses actual server message");screen.resetForRetry();
  first=new PactAppraisalShop.Frame(screen.client,4,1,0,false,0,"partial",List.of(),List.copyOf(rows.subList(0,20)),0,41);
  last=new PactAppraisalShop.Frame(screen.client,4,1,0,false,0,"partial",List.of(),List.copyOf(rows.subList(20,41)),20,41);
  screen.load(first);screen.load(last);check(screen.frame!=null&&screen.frame.views().size()==41&&!screen.retryable,"slow complete response restores exact whole inventory");
  screen.load(new PactAppraisalShop.Frame(0,999,1,0,false,0,"wrong",List.of(),List.of()));check(screen.frame!=null,"unrelated terminal session ignored");
  screen.load(new PactAppraisalShop.Frame(0,4,1,0,false,0,"Phiên hết hạn.",List.of(),List.of()));check(screen.retryable&&screen.frame==null&&screen.local.contains("hết hạn"),"exact missing session terminal recovers");
  screen.resetForRetry();screen.load(new PactAppraisalShop.Frame(screen.client,5,1,22,true,20,"warning",List.of(1,2),rows));screen.render(new PactOverlay(g,font),0,0);check(screen.frame.confirm(),"rare confirm fixture");
  screen.awaiting=System.nanoTime()-1;screen.render(new PactOverlay(g,font),0,0);check(screen.retryable&&screen.frame==null&&screen.reviewed.isEmpty()&&screen.confirmToken==0&&screen.slotHits.isEmpty(),"lost confirm reply clears all sale actions without retry");
  screen.resetForRetry();screen.load(new PactAppraisalShop.Frame(screen.client,6,1,0,false,0,"ready",List.of(),rows));Object conn=new Object();screen.connectionChanged(conn);screen.connectionChanged(new Object());check(screen.retryable&&screen.frame==null,"server connection replacement invalidates stale inventory");
  screen.resetForRetry();screen.connectionChanged(null);check(screen.retryable&&screen.frame==null,"disconnect reports retry instead of hanging");
  System.out.println("APPRAISAL RECOVERY SCREEN PASS OPEN CHUNK EXPIRY CONNECTION NO AUTO SALE");
 }
}

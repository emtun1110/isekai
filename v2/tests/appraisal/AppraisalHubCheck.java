package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
/** Design regression against real screen and layout, with isolated network and stack render seams. */
final class AppraisalHubCheck {
 record Label(String s,int x,int y){}
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static final Font FONT=new Font(){public int m_92895_(String s){return s.length()*5;}};
 static final class Canvas extends GuiGraphics {
  final int w,h;final List<Label> labels=new ArrayList<>();final Map<ItemStack,Integer> icons=new IdentityHashMap<>();
  Canvas(int w,int h){this.w=w;this.h=h;}
  public int m_280182_(){return w;}public int m_280206_(){return h;}
  public void m_280509_(int x,int y,int r,int b,int c){check(x>=0&&y>=0&&r<=w&&b<=h&&r>=x&&b>=y,"draw outside screen "+x+","+y+","+r+","+b+" at "+w+"×"+h);}
  public int m_280056_(Font f,String s,int x,int y,int c,boolean shadow){check(x>=0&&y>=0&&x+f.m_92895_(s)<=w&&y+9<=h,"text outside screen: "+s);labels.add(new Label(s,x,y));return 0;}
  public void m_280153_(Font f,ItemStack i,int x,int y){labels.add(new Label("TOOLTIP:"+i.identity,x,y));}
  public void m_280480_(ItemStack i,int x,int y){check(x>=0&&y>=0&&x+16<=w&&y+16<=h,"native item outside");icons.merge(i,1,Integer::sum);}
  void draw(PactAppraisalScreen s){labels.clear();icons.clear();s.render(new PactOverlay(this,FONT),0,0);}
  boolean has(String q){return labels.stream().anyMatch(l->l.s.contains(q));}
  Label exact(String q){return labels.stream().filter(l->l.s.equals(q)).findFirst().orElseThrow(()->new AssertionError("Missing "+q+": "+labels));}
 }
 static List<PactAppraisalShop.View> rows(){
  var out=new ArrayList<PactAppraisalShop.View>();for(int i=0;i<54;i++){
   String reason=i==0?"Đang cầm trên tay":i==13?"Món đã khóa":i==14?"Chưa đủ giá trị 1 xu":i>=36?"Đang trang bị":"";
   out.add(new PactAppraisalShop.View(i,new ItemStack(i,1),i==14?0:i==9?362:840,i==9?5:i==10?8:0,reason,"B5 • bền 278/300 • nâng +3 • phù phép 2 • phẩm 20"));
  }return out;
 }
 static PactAppraisalShop.Frame frame(PactAppraisalScreen s,int rev,int quote,boolean confirm,List<Integer> sel,List<PactAppraisalShop.View> rows){return new PactAppraisalShop.Frame(s.client,5,rev,quote,confirm,sel.isEmpty()?0:1202,"Giá đã tính tự động.",sel,rows);}
 static void click(PactAppraisalScreen s,int slot,int button){var b=s.slotHits.get(slot);check(b!=null&&s.m_6375_(b.x()+b.w()/2.,b.y()+b.h()/2.,button),"slot click "+slot);}
 static boolean overlap(PactAppraisalLayout.Box a,PactAppraisalLayout.Box b){return a.x()<b.x()+b.w()&&b.x()<a.x()+a.w()&&a.y()<b.y()+b.h()&&b.y()<a.y()+a.h();}
 static void hits(PactAppraisalScreen s){for(var a:s.hits)for(var b:s.hits)if(a!=b)check(!overlap(a.box(),b.box()),"buttons overlap "+a.box()+" and "+b.box());for(var a:s.hits)for(var b:s.slotHits.values())check(!overlap(a.box(),b),"button overlaps inventory slot "+a.box()+" vs "+b);}
 static void run(){
  var l=new PactAppraisalLayout(480,270);check(l.slot(9).x()+l.slot(9).w()<240&&l.slot(17).x()+l.slot(17).w()<240,"approved wide bag occupies left panel, not old centered grid");
  check(l.sell.y()>=l.hotY+l.cell,"single sale button must stay below inventory");
  var mc=Minecraft.m_91087_();var wire=mc.m_91403_();wire.commands.clear();
  PactAppraisalScreen.open(null);var s=(PactAppraisalScreen)mc.f_91080_;var rows=rows();
  s.load(frame(s,1,0,false,List.of(),rows));var wide=new Canvas(480,270);wide.draw(s);hits(s);
  check(wide.has("TÚI ĐỒ")&&wide.has("GIÁM ĐỊNH"),"wide split headings");
  int commands=wire.commands.size();click(s,13,0);check(wire.commands.size()==commands,"protected focus is local, never server sale selection");wide.draw(s);
  check(wide.icons.getOrDefault(rows.get(13).item(),0)>=2&&wide.has("Món đã khóa"),"protected item native focus and reason");
  click(s,14,1);check(wire.commands.get(wire.commands.size()-1).endsWith("lock 5 1 14 1"),"zero-price item right click uses exact typed desired lock");
  s.load(frame(s,2,0,false,List.of(),rows));wide.draw(s);click(s,9,0);check(wire.commands.get(wire.commands.size()-1).endsWith("pick 5 2 9 0"),"normal click uses exact slot and revision");
  s.load(new PactAppraisalShop.Frame(s.client,5,3,23,false,1202,"Đã khóa món.",List.of(9,10),rows));wide.draw(s);hits(s);
  check(wide.has("Đã khóa món."),"rare warning must not hide authoritative lock acknowledgement");
  check(wide.has("1.202 xu")&&wide.has("362 xu")&&wide.has("840 xu"),"server total and exact per-stack prices visible");
  check(wide.icons.getOrDefault(rows.get(9).item(),0)>=2,"native selected focus plus exact bag item");
  var compact=new Canvas(240,170);compact.draw(s);hits(s);check(s.slotHits.size()==45,"compact maintains all 36 slots and 9 equipment slots");
  var hover=s.slotHits.get(9);mc.f_91062_=FONT;s.m_88315_(compact,hover.x()+2,hover.y()+2,0);
  check(!compact.has("TOOLTIP:9")&&compact.has("Bấm món"),"compact bounded hover not native oversized overlay");
  compact.draw(s);
  var detail=compact.labels.stream().filter(a->a.s.startsWith("Chi tiết")).findFirst().orElseThrow(()->new AssertionError("compact detail control missing"));
  var oldSell=new PactAppraisalLayout(240,170).sell;int before=wire.commands.size();
  check(s.m_6375_(detail.x+1,detail.y+1,0),"detail button click");
  s.m_6375_(oldSell.x()+3,oldSell.y()+3,0);check(wire.commands.size()==before,"detail opening immediately invalidates stale sell hit");
  compact.draw(s);
  check(s.slotHits.isEmpty()&&s.frame.selected().equals(List.of(9,10))&&compact.has("CHI TIẾT"),"detail isolated without losing server selection");
  check(compact.has("Đã chọn")&&compact.has("1.202 xu"),"detail keeps selected count and server quote accessible");
  var ordered=s.detailLines(new PactOverlay(compact,FONT),s.view(s.focusSlot),216);
  int focus=ordered.indexOf("Thông tin món đang xem"),batch=ordered.indexOf("Danh sách món đã chọn");
  check(focus>=0&&batch>focus,"focus precedes all batch detail");
  for(int p=0;p<8;p++){if(compact.has("840 xu"))break;s.m_6050_(0,0,-1);compact.draw(s);}
  check(compact.has("840 xu"),"compact selected list exposes other selected item exact price without moving grid");
  s.m_7379_();compact.draw(s);check(s.slotHits.size()==45,"Esc returns to compact bag, not abandon session");
  s.load(frame(s,4,24,true,List.of(9,10),rows));compact.draw(s);hits(s);check(s.slotHits.isEmpty(),"rare modal owns entire screen");
  check(compact.has("362 xu")&&compact.has("840 xu")&&compact.has("1.202 xu"),"rare modal shows both price rows plus current total");
  mc.f_91062_=FONT;var rarePrice=compact.exact("362 xu");s.m_88315_(compact,rarePrice.x+1,rarePrice.y+1,0);
  check(!compact.has("TOOLTIP:9"),"rare modal must not overlay native tooltip across confirmation buttons");
  var rareRow=s.reviewHits.get(9);int beforeReview=wire.commands.size();
  check(s.m_6375_(rareRow.x()+3,rareRow.y()+3,0),"rare review row opens detail");compact.draw(s);
  check(s.detailOpen&&s.slotHits.isEmpty()&&wire.commands.size()==beforeReview&&compact.has("CHI TIẾT"),"rare details scroll locally instead of hiding review modal");
  s.m_7379_();compact.draw(s);check(!s.detailOpen&&s.frame.confirm()&&s.reviewed.cardinality()==2&&wire.commands.size()==beforeReview,"return to unchanged rare quote and reviewed slots");
  s.m_7379_();check(wire.commands.get(wire.commands.size()-1).equals("khue appraisal cancel 5 4"),"Esc cancels pending rare confirmation, never sells");
  System.out.println("APPRAISAL TINH VAN HUB PASS WIDE COMPACT NATIVE FOCUS SERVER QUOTE ZERO LOCK MODAL ESC");
 }
 static void sweep(){
  int count=0;var rows=rows();
  for(int w:new int[]{200,240,320,420,480,640,854})for(int h:new int[]{170,180,220,240,270,330,480}){
   var s=new PactAppraisalScreen(null);var c=new Canvas(w,h);s.load(frame(s,1,23,false,List.of(9,10),rows));c.draw(s);hits(s);
   check(s.slotHits.size()==45,"36+9 exact slot hit regions");
   s.focus(13);c.draw(s);hits(s);
   s.openDetail();c.draw(s);hits(s);check(s.slotHits.isEmpty(),"isolated detail at all sizes");
   s.detailOpen=false;s.load(frame(s,2,24,true,List.of(9,10),rows));c.draw(s);hits(s);
   check(s.slotHits.isEmpty()&&s.reviewed.cardinality()==2,"rare cards reviewed at all sizes");count++;
  }System.out.println("APPRAISAL TINH VAN RESPONSIVE PASS "+count+" WIDE COMPACT DETAIL MODAL LAYOUTS");
 }
 public static void main(String[] args){run();sweep();}
}

package vn.isekai;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import static vn.isekai.PactMayDao.*;

final class PactMayaViews {
 private static final String[] boxes={"Gỗ","Bạc","Sao"};
 private static final Map<SmartDesk,Integer> chosen=new WeakHashMap<>();
 static boolean localClick(SmartDesk d,String action){
  if(!PactMayaData.action(SmartDesk.awaiting,action))return false;
  chosen.put(d,action.charAt(6)-'0');d.zones.clear();return true;
 }
 static void results(SmartDesk d){
  if(d.kind==2&&d.w>=210&&d.h>=145){
   String page=SmartDesk.awaiting;
   var rows=List.copyOf(SmartDesk.reply);
   var actions=rows.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList();
   if("vbboxes".equals(page)){
    if(!crate(d,rows))waiting(d,rows,"Đang tải rương Vạn Bảo","~atlasBack","‹ Menu ISEKAI");
    return;
   }
   if(chestQuote(d,rows)||chestResult(d,rows)||quote(d,rows)||("scmap".equals(page)&&floor(d,rows)))return;
   if(page.matches("vbopen[0-2]")){waiting(d,rows,"Đang chờ xác nhận từ máy chủ","vbboxes","‹ Quay lại rương");return;}
   var env=PactMayaData.envelope(actions);
   if(env!=null){generalQuote(d,env);return;}
   if(PactMayaData.expectedQuote(page)||PactMayaData.quoteHint(actions)){
    waiting(d,rows,"Đang chờ báo giá hợp lệ","~atlasBack","‹ Menu ISEKAI");return;
   }
   if(page.matches("vbbag|vbchance|vbcards|vbh[0-9]+")||
      page.matches("vbok[0-9a-f]{32}")&&rows.stream().noneMatch(r->r.label().contains("VB14#"))){serverRows(d,rows);return;}
  }
  DeskGuide.results(d);
 }
 static void button(SmartDesk d,String cmd,String label,int x,int y,int w,int h,int color){
  boolean hot=Lantern.hot(d,x,y,w,h);frame(d,x,y,w,h,hot?hoverFill:soft);
  if(!cmd.isEmpty())d.button(cmd,"",x,y,w,h,color,-1,false);
  d.label(label,x+5,y+(h-8)/2,w-10,color);
 }
 static boolean crate(SmartDesk d,List<SmartDesk.Row> rows){
  var loot=new ArrayList<PactMayaData.Crate>();
  var options=new HashMap<String,SmartDesk.Row>();
  for(var r:rows){
   if(r.id().isEmpty()){var entry=PactMayaData.crate(r.label());if(entry!=null)loot.add(entry);}
   else options.put(r.id(),r);
  }
  if(loot.size()!=8||options.size()!=4||!options.keySet().containsAll(List.of("vbopen0","vbopen1","vbopen2","vbbag")))return false;
  for(int i=0;i<3;i++){int t=i;if(loot.stream().mapToInt(x->x.rate(t)).sum()!=100)return false;}
  int selected=chosen.getOrDefault(d,0),x=d.x+9,y=d.y+26,w=d.w-18,b=d.y+d.h;
  int col=w/3;
  for(int i=0;i<3;i++){
   int xx=x+i*col,cc=i==selected?jade:dim;
   frame(d,xx,y,col-3,16,i==selected?hoverFill:soft);
   d.button("~crate"+i,"",xx,y,col-3,16,cc,-1,false);
   PactLegacyCrates.icon(d,true,i,xx+7,y+8,12);
   String count=PactLegacyCrates.count(options.get("vbopen"+i).label());
   d.label(boxes[i]+" • "+(count.isEmpty()?"?":count),xx+16,y+4,col-20,cc);
  }
  int step=Math.min(20,(b-y-32)/9);
  for(int i=0;i<8;i++){
   var row=loot.get(i);int top=y+21+i*step,rate=row.rate(selected);
   d.box(x,top,w,step-1,i%2==0?ink:soft);
   PactLegacyCrates.icon(d,false,i,x+9,top+(step-1)/2,Math.min(16,step-2));
   d.label(PactMayaData.crateLabel(row.name()),x+19,top+(step-8)/2,w-64,rate>0?white:dim);
   d.label(rate+"%",x+w-36,top+(step-8)/2,33,rate>0?jade:dim);
  }
  int bw=(w-10)/3;
  String count=PactLegacyCrates.count(options.get("vbopen"+selected).label());
  button(d,"~atlasBack","‹ Về menu",x,b-23,bw,18,dim);
  button(d,"vbbag","Kho quà",x+bw+5,b-23,bw,18,gold);
  button(d,count.isEmpty()||"0".equals(count)?"":"vbopen"+selected,count.isEmpty()?"Chờ dữ liệu":"0".equals(count)?"Hết rương":"Mở "+boxes[selected]+" • "+count,x+2*(bw+5),b-23,bw,18,jade);
  return true;
 }
 static void waiting(SmartDesk d,List<SmartDesk.Row> rows,String title,String back,String backLabel){
  int x=d.x+9,y=d.y+28,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,36,soft);
  d.label(remaining(d)>0?title:"Hết thời gian chờ • quay lại",x+6,y+7,w-12,jade);
  d.label("Chưa gửi xác nhận • có thể quay lại",x+6,y+20,w-12,dim);
  int i=0,cap=Math.max(0,(b-24-y-44)/12);
  for(var r:rows)if(r.id().isEmpty()&&i<cap){d.label(PactMayaData.clean(r.label()),x+5,y+43+12*i++,w-10,white);}
  button(d,back,backLabel,x,b-24,w,19,dim);
 }
 static void serverRows(SmartDesk d,List<SmartDesk.Row> rows){
  int x=d.x+9,y=d.y+28,w=d.w-18,b=d.y+d.h;
  // Preserve every server row and its action id. Wrapped display text is
  // only ever used for text-only rows; buttons dispatch the original ID.
  var shown=new ArrayList<SmartDesk.Row>();
  for(var r:rows){
   if(!r.id().isEmpty()){if(!r.id().startsWith("vbok"))shown.add(r);continue;}
   String label=PactMayaData.legacyText(PactMayaData.clean(r.label()));
   int room=Math.max(30,w-36)*2;
   while(d.surface.font().m_92895_(label)>room){
    int n=label.length();
    while(n>1&&d.surface.font().m_92895_(label.substring(0,n))>room)n--;
    int space=label.lastIndexOf(' ',n);
    if(space>n/2)n=space;
    shown.add(new SmartDesk.Row(label.substring(0,n),"",r.icon()));label=label.substring(n).stripLeading();
   }
   shown.add(new SmartDesk.Row(label,"",r.icon()));
  }
  int cap=Math.max(1,(b-y-30)/25);d.perPage=cap;d.pages=Math.max(1,(shown.size()+cap-1)/cap);
  d.page=Math.max(0,Math.min(d.page,d.pages-1));
  d.label((d.page+1)+" / "+d.pages,x+w-42,d.y+8,42,dim);
  if(shown.isEmpty())d.label("Đang chờ dữ liệu máy chủ…",x+8,y+18,w-16,jade);
  for(int j=d.page*cap;j<Math.min(shown.size(),(d.page+1)*cap);j++){
   var r=shown.get(j);int yy=y+(j%cap)*25;
   if(!r.id().isEmpty())Cards.row(d,r.id(),r.label(),x,yy,w,23,jade,r.icon(),false);
   else {
    frame(d,x,yy,w,23,(j&1)==0?ink:soft);
    SkyIcons.draw(d.gui,r.icon(),x+5,yy+5,13);
    d.line(r.label(),x+23,yy+1,w-29);
   }
  }
  int col=(w-9)/3;
  button(d,"~atlasBack","‹ Menu ISEKAI",x,b-24,col,19,dim);
  button(d,d.page>0?"!prev":"","‹ Trang trước",x+col+4,b-24,col,19,d.page>0?gold:dim);
  button(d,d.page+1<d.pages?"!next":"","Trang sau ›",x+(col+4)*2,b-24,col,19,d.page+1<d.pages?gold:dim);
 }
 static boolean chestQuote(SmartDesk d,List<SmartDesk.Row> rows){
  var q=PactMayaData.chestQuote(SmartDesk.awaiting,rows.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList());
  if(q==null)return false;
  int x=d.x+9,y=d.y+27,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,35,soft);
  PactLegacyCrates.icon(d,true,q.type(),x+18,y+17,20);
  d.label(q.title(),x+33,y+7,w-39,gold);
  d.label("Kiểm tra trước khi mở • 1 rương",x+33,y+20,w-39,white);
  frame(d,x,y+41,w,29,ink);
  d.label(q.wallet(),x+6,y+48,w-12,jade);
  d.label("Chỉ máy chủ xác nhận và trao quà.",x+6,y+60,w-12,dim);
  int left=remaining(d);
  quoteFooter(d,q.confirm(),q.cancel(),"Xác nhận mở","‹ Xem kho",left,x,b,w);
  return true;
 }
 static boolean chestResult(SmartDesk d,List<SmartDesk.Row> rows){
  var q=PactMayaData.chestResult(SmartDesk.awaiting,rows.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList());
  if(q==null)return false;
  int x=d.x+9,y=d.y+27,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,23,soft);
  d.label("KẾT QUẢ • RƯƠNG "+boxes[q.type()].toUpperCase(java.util.Locale.ROOT),x+6,y+7,w-12,jade);
  int height=Math.min(75,b-y-53);
  frame(d,x,y+28,w,height,ink);
  PactWheel.chestAccent(d,q.type(),x+w/2,y+43);
  PactLegacyCrates.icon(d,false,q.loot(),x+w/2,y+43,22);
  d.label(q.name(),x+6,y+57,w-12,gold);
  d.label("Phần thưởng do máy chủ trao.",x+6,y+70,w-12,white);
  int col=(w-10)/3;
  for(int i=0;i<q.links().size();i++){
   var link=q.links().get(i);
   button(d,link.id(),link.label(),x+i*(col+5),b-24,col,19,i==0?jade:dim);
  }
  return true;
 }
 static int remaining(SmartDesk d){return PactMayaData.remaining(d.opened,SmartLog.now());}
 static void quoteFooter(SmartDesk d,String confirm,String cancel,String yes,String no,int left,int x,int b,int w){
  d.label(left>0?"Còn tối đa "+left+" giây • máy chủ quyết định":"Báo giá hết hạn • chọn lại",x+4,b-37,w-8,left>0?dim:gold);
  button(d,cancel,no,x,b-24,w/2-3,19,dim);
  button(d,left>0?confirm:"",left>0?yes:"Hết hạn",x+w/2+3,b-24,w/2-3,19,left>0?jade:dim);
 }
 static void generalQuote(SmartDesk d,PactMayaData.Envelope q){
  int x=d.x+9,y=d.y+28,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,27,soft);d.line(PactMayaData.legacyText(q.title()),x+6,y+1,w-12);
  frame(d,x,y+34,w,25,ink);d.label(q.wallet(),x+6,y+42,w-12,jade);
  d.label("Chỉ gửi giao dịch sau xác nhận.",x+4,y+65,w-8,white);
  quoteFooter(d,q.confirm(),q.cancel(),"Xác nhận",q.cancelLabel(),remaining(d),x,b,w);
 }
 static boolean quote(SmartDesk d,List<SmartDesk.Row> rows){
  String page=String.valueOf(SmartDesk.awaiting);
  if(!page.matches("vb[bds][0-9_]+"))return false;
  var env=PactMayaData.envelope(rows.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList());
  if(env==null)return false;
  var q=PactMayaData.quote(rows.stream().filter(r->r.id().isEmpty()).map(SmartDesk.Row::label).toList());
  if(q==null)return false;
  int x=d.x+9,y=d.y+28,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,25,soft);d.label(q.item(),x+6,y+7,w-12,gold);
  String[] lines={(q.buy()?"Mua ":"Bán ")+q.lots()+" lô • "+q.quantity()+" món",
   (q.buy()?"Tổng phải trả: ":"Tổng nhận: ")+q.total()+" xu","Ví hiện tại: "+q.balance()+" xu",
   q.after().signum()<0?"Không đủ xu cho giao dịch":"Số dư dự kiến: "+q.after()+" xu"};
  int step=d.h<180?10:13;
  for(int i=0;i<lines.length;i++)d.label(lines[i],x+4,y+30+step*i,w-8,i==1?gold:i==3?jade:white);
  quoteFooter(d,env.confirm(),env.cancel(),q.buy()?"Xác nhận mua":"Xác nhận bán","Hủy",remaining(d),x,b,w);
  return true;
 }
 static boolean floor(SmartDesk d,List<SmartDesk.Row> rows){
  if(rows.isEmpty()||rows.size()>10||rows.get(0).id().length()>0||
     !PactMayaData.clean(rows.get(0).label()).startsWith("Tầng kế tiếp"))return false;
  var info=rows.stream().filter(r->r.id().isEmpty()).toList();
  var links=rows.stream().filter(r->!r.id().isEmpty()).toList();
  if(info.size()>5||links.size()!=3)return false;
  int w=d.w-18,x=d.x+9,y=d.y+39,b=d.y+d.h,step=Math.min(26,(b-y-53)/Math.max(1,info.size()));
  if(step<14)return false;
  d.label("XEM TRƯỚC  •  KHÔNG VÀO TRẬN",x+4,y-14,w-8,jade);
  for(int i=0;i<info.size();i++){
   frame(d,x,y+i*step,w,step-2,i==0?soft:ink);
   d.label(PactMayaData.clean(info.get(i).label()),x+6,y+i*step+(step-9)/2,w-12,i==0?gold:white);
  }
  int c=w/3;
  for(int i=0;i<3;i++){var link=links.get(i);button(d,link.id(),link.label(),x+i*c,b-44,c-3,17,white);}
  button(d,"!home","‹ Bảng chính",x,b-22,94,17,dim);
  return true;
 }
 static boolean teamHelp(SmartDesk d){
  var f=HudLink.current;
  if(f==null||f.phase()!=0||f.floor().isBlank()||f.group().rows().size()<2)return false;
  var team=f.group().rows();
  int ready=(int)team.stream().filter(Squad.Row::ready).count();
  String waiting=team.stream().filter(r->!r.ready()).map(Squad.Row::name).findFirst().orElse("");
  help(d,"SẴN SÀNG "+ready+"/"+team.size(),waiting.isEmpty()?"Cả đội đã sẵn sàng • chờ vào đợt":"Đang chờ "+waiting+(team.size()-ready>1?" và đồng đội":""));
  return true;
 }
 static void journalFill(GuiGraphics g,int x,int y,int r,int b,int color){
  final int c=switch(color){case -4353444,-11972234->line;case -8365712->gold;case -13089687->soft;default->color;};
  g.m_280509_(x,y,r,b,c);
 }
 static void journalGradient(GuiGraphics g,int x,int y,int r,int b,int a,int z){
  if(a==-97508545&&z==-49736661){g.m_280509_(x,y,r,b,ink);return;}
  if(z==-15656910){g.m_280509_(x,y,r,b,a==-11646866?hoverFill:soft);return;}
  g.m_280024_(x,y,r,b,a,z);
 }
 static void center(GuiGraphics g,Font font,String msg,int x,int y,int color){g.m_280056_(font,msg,x-font.m_92895_(msg)/2,y,color,true);}
 static void journalText(GuiGraphics g,Font font,String msg,int x,int y,int color,JournalScreen screen){
  if(screen.page!=2){center(g,font,msg,x,y,color);return;}
  var f=HudLink.current==null?screen.state:HudLink.current;
  if(f==null){center(g,font,msg,x,y,color);return;}
  var rows=f.group().rows();
  if(msg.startsWith("Đang tập hợp")){
   center(g,font,"Đã vào phòng "+rows.size()+"/"+f.group().target()+" người",x,y,jade);return;
  }
  if(msg.startsWith("Cả đội cùng bấm")){
   center(g,font,"Chọn cùng cỡ đội để tìm nhau",x,y,jade);return;
  }
  if(!msg.startsWith("Chờ 120 giây")||rows.isEmpty()||rows.size()>5){center(g,font,msg,x,y,color);return;}
  int ready=(int)rows.stream().filter(Squad.Row::ready).count();
  center(g,font,"Sẵn sàng "+ready+"/"+rows.size()+" • "+(ready==rows.size()?"Chờ đủ điều kiện":"Từng người bấm Sẵn sàng"),x,y-10,jade);
  for(int i=0;i<rows.size();i++){
   var row=rows.get(i);
   String name=row.name();while(font.m_92895_(name)>31&&name.length()>1)name=name.substring(0,name.length()-1);
   center(g,font,(row.ready()?"✓ ":"… ")+name,x-100+50*i,y+1,row.ready()?jade:gold);
  }
 }
}

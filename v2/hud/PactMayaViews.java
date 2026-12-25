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
  if(d.kind==2&&d.w>=210&&d.h>=158){
   String page=SmartDesk.awaiting;
   var rows=List.copyOf(SmartDesk.reply);
   if(("vbboxes".equals(page)&&crate(d,rows))||quote(d,rows)||("scmap".equals(page)&&floor(d,rows)))return;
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
   d.label(row.name(),x+19,top+(step-8)/2,w-64,rate>0?white:dim);
   d.label(rate+"%",x+w-36,top+(step-8)/2,33,rate>0?jade:dim);
  }
  int bw=(w-10)/3;
  String count=PactLegacyCrates.count(options.get("vbopen"+selected).label());
  button(d,"!home","‹ Về bảng",x,b-23,bw,18,dim);
  button(d,"vbbag","Kho quà",x+bw+5,b-23,bw,18,gold);
  button(d,count.isEmpty()||"0".equals(count)?"":"vbopen"+selected,count.isEmpty()?"Chờ dữ liệu":"0".equals(count)?"Hết rương":"Mở "+boxes[selected]+" • "+count,x+2*(bw+5),b-23,bw,18,jade);
  return true;
 }
 static boolean quote(SmartDesk d,List<SmartDesk.Row> rows){
  if(!String.valueOf(SmartDesk.awaiting).matches("vb[bds][0-9_]+"))return false;
  var commands=rows.stream().filter(r->!r.id().isEmpty()).toList();
  var confirm=commands.stream().filter(r->r.id().matches("vbok[0-9a-f]{32}")).findFirst().orElse(null);
  if(confirm==null||commands.size()!=2)return false;
  var cancel=commands.stream().filter(r->r!=confirm).findFirst().orElseThrow();
  var q=PactMayaData.quote(rows.stream().filter(r->r.id().isEmpty()).map(SmartDesk.Row::label).toList());
  if(q==null)return false;
  int x=d.x+9,y=d.y+28,w=d.w-18,b=d.y+d.h;
  frame(d,x,y,w,25,soft);d.label(q.item(),x+6,y+7,w-12,gold);
  String[] lines={(q.buy()?"Mua ":"Bán ")+q.lots()+" lô • "+q.quantity()+" món",
   (q.buy()?"Tổng phải trả: ":"Tổng nhận: ")+q.total()+" xu","Ví hiện tại: "+q.balance()+" xu",
   q.after().signum()<0?"Không đủ xu cho giao dịch":"Số dư dự kiến: "+q.after()+" xu"};
  for(int i=0;i<lines.length;i++)d.label(lines[i],x+4,y+34+13*i,w-8,i==1?gold:i==3?jade:white);
  d.label("Giữ giá trong 30 giây • Chỉ giao dịch khi xác nhận",x+4,b-38,w-8,dim);
  button(d,cancel.id(),"Hủy",x,b-24,w/2-3,19,dim);
  button(d,confirm.id(),q.buy()?"Xác nhận mua":"Xác nhận bán",x+w/2+3,b-24,w/2-3,19,jade);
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

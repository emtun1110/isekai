package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class PactAppraisalScreen extends Screen {
 record Row(int slot,int qty,String label,int price,String detail,int rank,boolean gear,String reason){boolean sale(){return reason.equals("-")&&price>0;}}
 record Hit(int x,int y,int w,int h,Runnable action){}
 final Screen previous;
 final Map<Integer,Integer> selection=new LinkedHashMap<>();
 final List<Hit> hits=new ArrayList<>();
 List<Row> rows=List.of();
 int page,pages,token,coins,resource,warning,filter;
 String resourceKey="-";
 static final String[] FILTERS={"Tất cả","Trang bị","Vật liệu","B1–4","B5–6","B7+","Bảo vệ"};
 String message="Đang lấy thông tin…",gems="";
 long awaiting;
 PactAppraisalScreen(Screen parent){super(Component.m_237113_("Thu mua & Giám định"));previous=parent;}
 static void open(Screen parent){
  var s=new PactAppraisalScreen(parent);
  Minecraft.m_91087_().m_91152_(s);s.send("appraisal");
 }
 static void receive(String payload){
  if(!(Minecraft.m_91087_().f_91080_ instanceof PactAppraisalScreen s))return;
  try{s.load(payload);}catch(RuntimeException ignored){}
 }
 void load(String payload){
  String[] lines=payload.split("\n",-1),hdr=lines[1].split("\t");
  message=lines[0];awaiting=0;
  token=Integer.parseInt(hdr[0]);coins=Integer.parseInt(hdr[1]);resource=Integer.parseInt(hdr[2]);warning=Integer.parseInt(hdr[3]);resourceKey=hdr[4];
  var list=new ArrayList<Row>();var jewel=new ArrayList<String>();var quoted=new LinkedHashMap<Integer,Integer>();
  for(int i=2;i<lines.length;i++){
   String[] f=lines[i].split("\t");
   if(f[0].equals("g"))jewel.add(f[1]);
   else if(f[0].equals("q"))quoted.put(Integer.parseInt(f[1]),Integer.parseInt(f[2]));
   else list.add(new Row(Integer.parseInt(f[0]),Integer.parseInt(f[1]),f[2],Integer.parseInt(f[3]),f[4],Integer.parseInt(f[5]),f[6].equals("1"),f[7]));
  }
  rows=List.copyOf(list);if(token>0){selection.clear();selection.putAll(quoted);}gems=jewel.isEmpty()?"":("Hoàn ngọc: "+String.join(", ",jewel));
  if(token==0&&message.startsWith("Đã bán"))selection.clear();
  selection.keySet().removeIf(k->rows.stream().noneMatch(r->r.slot==k&&r.sale()));
  for(var r:rows)if(selection.containsKey(r.slot)&&selection.get(r.slot)>r.qty)selection.put(r.slot,r.qty);
 }
 void send(String cmd){
  if(Minecraft.m_91087_().m_91403_()==null){message="Chưa kết nối máy chủ.";return;}
  if(awaiting>System.nanoTime())return;
  awaiting=System.nanoTime()+5_000_000_000L;
  Minecraft.m_91087_().m_91403_().m_246623_("khue "+cmd);
 }
 void change(Row r,int delta){
  if(awaiting>System.nanoTime())return;
  if(!r.sale()){message=r.reason;return;}
  int q=Math.max(0,Math.min(r.qty,selection.getOrDefault(r.slot,0)+delta));
  if(q==0)selection.remove(r.slot);else if(selection.size()<12||selection.containsKey(r.slot))selection.put(r.slot,q);
  else{message="Tối đa 12 ô trong một lượt.";return;}
  token=0;
 }
 List<Row> visible(){return rows.stream().filter(r->switch(filter){case 1->r.gear;case 2->!r.gear;case 3->r.rank>=1&&r.rank<=4;case 4->r.rank>=5&&r.rank<=6;case 5->r.rank>=7;case 6->!r.sale();default->true;}).toList();}
 void chooseCommon(){if(awaiting>System.nanoTime())return;selection.clear();for(var r:visible())if(r.sale()&&r.rank<5&&!r.gear&&selection.size()<12)selection.put(r.slot,r.qty);token=0;message="Đã chọn vật liệu thường; xem lại trước khi bán.";}
 void quote(){
  if(selection.isEmpty()){message="Chọn ít nhất một món.";return;}
  var q=new StringJoiner(" ","appraisal quote ","");selection.forEach((s,n)->q.add(s+":"+n));send(q.toString());
 }
 void button(PactOverlay p,String t,int x,int y,int w,Runnable action){
  p.rect(x,y,w,16,0xff354264);p.label(t,x+3,y+4,w-6,0xffffddb0);
  hits.add(new Hit(x,y,w,16,action));
 }
 public void m_7379_(){Minecraft.m_91087_().m_91152_(previous);}
 public boolean m_7043_(){return false;}
 public void m_88315_(GuiGraphics g,int mx,int my,float d){
  var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);
  int sw=g.m_280182_(),sh=g.m_280206_(),w=Math.min(500,sw-8),h=Math.min(350,sh-8),x=(sw-w)/2,y=(sh-h)/2;
  hits.clear();p.rect(0,0,sw,sh,0xaa08091c);p.rect(x,y,w,h,0xff1c2039);
  p.label("Thu mua & Giám định",x+8,y+8,w-52,0xffffd38f);
  button(p,"←",x+w-30,y+4,24,this::m_7379_);
  button(p,"Lọc: "+FILTERS[filter],x+8,y+23,Math.min(110,w/2-9),()->{filter=(filter+1)%FILTERS.length;page=0;});
  button(p,"Chọn vật liệu thường",x+w/2,y+23,w/2-8,this::chooseCommon);
  var visible=visible();int cap=Math.max(1,(h-135)/18);pages=Math.max(1,(visible.size()+cap-1)/cap);page=Math.min(page,pages-1);
  String detail="";
  for(int i=0;i<cap&&page*cap+i<visible.size();i++){
   Row r=visible.get(page*cap+i);int row=y+44+i*18,n=selection.getOrDefault(r.slot,0);
   if(mx>=x+7&&mx<x+w-7&&my>=row&&my<row+16)detail=r.detail+(r.sale()?"":" • "+r.reason);
   p.label("#"+(r.slot+1)+" "+(r.rank>0?"B"+r.rank+" ":"")+r.label+" ×"+r.qty+" • "+r.price+" xu",x+8,row+4,w-110,r.sale()?0xfff4f1ea:0xff96a0ae);
   if(!r.sale()){p.label("Bảo vệ",x+w-96,row+4,94,0xffc1b3aa);continue;}
   button(p,"−",x+w-98,row,16,()->change(r,-1));
   p.label(""+n,x+w-77,row+4,18,0xffbfffee);
   button(p,"+",x+w-59,row,16,()->change(r,1));
   button(p,"Hết",x+w-39,row,32,()->change(r,n==r.qty?-r.qty:r.qty));
  }
  int bottom=y+h-82;
  button(p,"‹",x+7,bottom,20,()->page=Math.max(0,page-1));
  p.label((page+1)+"/"+pages,x+33,bottom+4,40,0xffe0e7ff);
  button(p,"›",x+77,bottom,20,()->page=Math.min(pages-1,page+1));
  button(p,"Báo giá ("+selection.size()+")",x+w-100,bottom,93,this::quote);
  p.label(awaiting>System.nanoTime()?"Đang xử lý…":message,x+8,bottom+19,w-16,0xffcbd7ee);
  if(token==0&&!detail.isEmpty())p.label(detail,x+8,bottom+35,w-16,0xffa4f3db);
  if(token>0){
   p.label("Tổng "+coins+" xu"+(gems.isEmpty()?"":" • "+gems),x+8,bottom+32,w-16,0xffa4f3db);
   String confirm=warning==2?"Xác nhận B7+":"Nhận xu";
   button(p,confirm,x+7,bottom+49,Math.min(112,w/2-9),()->send("appraisal accept "+token+" 0"));
   String resourceName=resourceKey.endsWith("amethyst_shard")?"Thạch anh tím":resourceKey.endsWith("iron_ingot")?"Sắt":"Than";
   if(resource>0)button(p,resourceName+" ×"+resource+" + "+(coins-20*resource)+" xu",x+w/2,bottom+49,w/2-7,()->send("appraisal accept "+token+" 1"));
  }
 }
 public boolean m_6375_(double x,double y,int b){
  if(b==0)for(var a:hits)if(x>=a.x&&y>=a.y&&x<a.x+a.w&&y<a.y+a.h){a.action.run();return true;}
  return false;
 }
}

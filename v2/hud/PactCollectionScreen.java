package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Responsive read-only personal collection; stale page responses never replace another category. */
final class PactCollectionScreen extends Screen {
 static final String[] CATEGORY={"Quái","Boss","Ngoại trang","Nghề","Chiến tích","Địa điểm"};
 static final String[] FILTER={"Tất cả","Đã ghi","Chưa ghi"};
 final Screen parent;int cat,filter,page,scroll,waiting;static int serial;long last,deadline;
 boolean dirty=true;PactCollectionPage.Page data;String status="Đang lấy bộ sưu tập…";
 record Hit(int x,int y,int w,int h,int op){boolean has(double a,double b){return a>=x&&b>=y&&a<x+w&&b<y+h;}}
 final List<Hit> hits=new ArrayList<>();
 PactCollectionScreen(Screen previous){super(Component.m_237113_("Bộ sưu tập"));parent=previous;}
 static void open(Screen parent){Minecraft.m_91087_().m_91152_(new PactCollectionScreen(parent));}
 @Override protected void m_7856_(){if(data==null){dirty=true;request();}}
 @Override public boolean m_7043_(){return false;}
 @Override public void m_7379_(){Minecraft.m_91087_().m_91152_(parent);}
 void request(){
  long now=System.nanoTime();if(!dirty||now-last<250_000_000L)return;
  var link=Minecraft.m_91087_().m_91403_();if(link==null){status="Chưa kết nối máy chủ";dirty=false;return;}
  waiting=serial=serial==Integer.MAX_VALUE?1:serial+1;last=now;deadline=now+8_000_000_000L;dirty=false;status="Đang tải…";
  link.m_246623_("khue collection51 "+waiting+" "+cat+" "+filter+" "+page);
 }
 void choose(int c,int f,int p){
  cat=c;filter=f;page=Math.max(0,p);data=null;waiting=0;scroll=0;dirty=true;status="Đang tải…";request();
 }
 static void receive(String raw){
  var value=PactCollectionPage.decode(raw);
  if(value==null||!(Minecraft.m_91087_().f_91080_ instanceof PactCollectionScreen s)||s.waiting!=value.serial()||s.cat!=value.category()||s.filter!=value.filter())return;
  s.waiting=0;s.data=value;s.page=value.page();s.scroll=0;s.status=value.count()+" mục • Chỉ dữ liệu máy chủ";
 }
 @Override public void m_86600_(){
  if(waiting!=0&&System.nanoTime()>deadline){waiting=0;status="Chưa có phản hồi • bấm Làm mới";}
  if(dirty)request();
 }
 int w(){return MenuFrame.bounds(f_96543_,f_96544_).w();}
 int h(){return MenuFrame.bounds(f_96543_,f_96544_).h();}
 int x(){return (f_96543_-w())/2;}int y(){return (f_96544_-h())/2;}
 int visible(){return Math.max(1,(h()-105)/23);}
 @Override public boolean m_6050_(double a,double b,double d){
  if(data!=null&&d!=0)scroll=Math.max(0,Math.min(Math.max(0,data.rows().size()-visible()),scroll+(d>0?-1:1)));return true;
 }
 void button(PactOverlay p,int a,int b,int w,int h,String text,int op,boolean chosen,int mx,int my){
  if(w<1||h<1)return;var hit=new Hit(a,b,w,h,op);boolean hover=hit.has(mx,my);
  p.rect(a,b,w,h,chosen?0xffd0af75:hover?0xff7b9daf:0xff3a5166);
  p.rect(a+1,b+1,w-2,h-2,chosen?0xff2a4552:0xff172a3d);
  p.label(text,a+4,b+Math.max(2,(h-8)/2),w-8,chosen?0xffffd296:0xffdbe9f3);
  hits.add(hit);
 }
 @Override public void m_88315_(GuiGraphics g,int mx,int my,float dt){
  var p=new PactOverlay(g,f_96547_);int x=x(),y=y(),w=w(),h=h();
  hits.clear();p.rect(0,0,f_96543_,f_96544_,0x98070c18);PactAtlas.frame(p,x,y,w,h,PactAtlas.ink);
  p.label("BỘ SƯU TẬP • CÁ NHÂN",x+8,y+7,w-16,0xffffd387);
  int cell=(w-12)/3;
  for(int i=0;i<6;i++)button(p,x+6+i%3*cell,y+20+i/3*16,cell-2,14,CATEGORY[i],i,i==cat,mx,my);
  for(int i=0;i<3;i++)button(p,x+6+i*cell,y+53,cell-2,14,FILTER[i],10+i,i==filter,mx,my);
  p.label(status,x+8,y+71,w-16,0xff91c4e7);
  int top=y+83,bottom=y+h-24;
  if(data!=null){
   int max=Math.max(0,data.rows().size()-visible());scroll=Math.min(scroll,max);
   for(int i=0;i<visible()&&i+scroll<data.rows().size();i++){
    int row=top+i*23;if(row+21>bottom)break;
    var e=data.rows().get(i+scroll);int color=e.status()==2?0xff83e2ad:e.status()==1?0xff8ed4f3:0xffa3a6ad;
    p.rect(x+7,row,w-14,21,0xff1a293d);p.rect(x+7,row,2,21,color);
    p.label((e.status()==2?"✓ ":e.status()==1?"◉ ":"○ ")+e.title(),x+12,row+2,w-24,color);
    p.label(e.detail(),x+12,row+12,w-24,0xffd6dfeb);
   }
   if(data.rows().isEmpty())p.label("Không có mục khớp bộ lọc.",x+10,top,w-20,0xffa3a6ad);
  }
  int f=y+h-21,w4=(w-12)/4;
  button(p,x+6,f,w4-2,16,"‹ Về N",20,false,mx,my);
  button(p,x+6+w4,f,w4-2,16,"‹ "+(page+1),21,false,mx,my);
  button(p,x+6+2*w4,f,w4-2,16,data==null?"›":data.pages()+" ›",22,false,mx,my);
  button(p,x+6+3*w4,f,w4-2,16,"Làm mới",23,false,mx,my);
 }
 @Override public boolean m_6375_(double mx,double my,int button){
  if(button!=0)return false;
  for(var hit:hits)if(hit.has(mx,my)){
   int op=hit.op();if(op<6)choose(op,filter,0);
   else if(op>=10&&op<=12)choose(cat,op-10,0);
   else if(op==20)m_7379_();
   else if(op==21&&page>0)choose(cat,filter,page-1);
   else if(op==22&&data!=null&&page+1<data.pages())choose(cat,filter,page+1);
   else if(op==23)choose(cat,filter,page);return true;
  }return false;
 }
}

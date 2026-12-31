package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
/** Server supplies all labels and accepts only one click for each version of the page. */
final class PactHarborScreen extends Screen {
 static final int ink=0xff15162e,gold=0xffffd38f,jade=0xff83e2cc,pale=0xffffeef0;
 static final int[][] MAP={{0,0},{2,0},{1,0},{2,1},{0,1},{0,2},{2,2},{1,1}};
 record Hit(int x,int y,int w,int h,int slot){}
 final List<Hit> hits=new ArrayList<>();
 String[] data;
 int id,tab,page,pages;
 long waiting,received;
 PactHarborScreen(){super(Component.m_237113_("Mây Đào bốn mùa"));}
 public boolean m_7043_(){return false;}
 static void receive(String packet){
  var mc=Minecraft.m_91087_();
  int sep=packet.indexOf(':');
  if(sep<1)return;
  int previous=Integer.parseInt(packet.substring(0,sep));
  if(previous!=0&&(!(mc.f_91080_ instanceof PactHarborScreen current)||current.id!=previous||current.waiting==0))return;
  packet=packet.substring(sep+1);
  var ui=mc.f_91080_ instanceof PactHarborScreen existing?existing:new PactHarborScreen();
  ui.load(packet);
  if(mc.f_91080_!=ui)mc.m_91152_(ui);
 }
 void load(String packet){
  hits.clear();received=System.nanoTime();data=packet.split("\n",-1);id=Integer.parseInt(data[0]);
  int n=Integer.parseInt(data[1]);if(tab!=n)page=0;tab=n;waiting=0;
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  paint(new PactOverlay(g,Minecraft.m_91087_().f_91062_),mx,my);
 }
 void paint(PactOverlay p,int mx,int my){
  hits.clear();int sw=p.g.m_280182_(),sh=p.g.m_280206_();
  int w=Math.min(512,sw-8),h=Math.min(332,sh-8),x=(sw-w)/2,y=(sh-h)/2;
  p.rect(0,0,sw,sh,0x99091221);p.rect(x,y,w,h,0xffb39374);p.rect(x+1,y+1,w-2,h-2,ink);
  p.label(tab<9||tab>20?"MÂY ĐÀO":new String[]{"BẾP","LÒ RÈN","LÀNG","LINH THÚ","NHẬT KÝ","TÁI CHẾ","XÁC NHẬN","TINH VÂN","VIỆC CHUNG","QUYỀN KHÁCH","TRƯNG BÀY","BIẾN THỂ"}[tab-9],x+8,y+8,65,gold);p.label(data[2],x+77,y+8,w-101,jade);
  p.label("×",x+w-16,y+8,12,pale);hits.add(new Hit(x+w-21,y,21,21,99));
  int tw=(w-10)/3;
  for(int i=0;i<9;i++){
   int a=x+5+i%3*tw,t=y+23+15*(i/3);
   p.rect(a,t,tw-2,14,tab==i?0xff365b5c:0xff292b4b);
   p.label(PactHarbor.TABS[i],a+4,t+3,tw-9,tab==i?jade:pale);
   hits.add(new Hit(a,t,tw-2,14,-1-i));
  }
  boolean map=tab==0&&w>=300&&h>=194;
  int cols=map?3:w>=312?2:1,rows=map?3:Math.max(1,(h-98)/30),cap=cols*rows;
  pages=Math.max(1,(data.length-4+cap-1)/cap);page=Math.min(page,pages-1);
  int cw=(w-10)/cols,ch=(h-96)/rows;
  if(map){
   p.rect(x+w/2,y+72,1,ch*3-4,0xff7186a2);p.rect(x+9,y+72+ch+ch/2,w-18,1,0xff7186a2);
  }
  for(int j=0;j<cap&&page*cap+j<data.length-4;j++){
   int i=page*cap+j,a=x+5+(map?MAP[i][0]:j%cols)*cw,t=y+71+(map?MAP[i][1]:j/cols)*ch;
   boolean focus=mx>=a&&mx<a+cw-3&&my>=t&&my<t+ch-3;
   p.rect(a,t,cw-3,ch-3,focus?0xff415275:0xff232843);
   p.rect(a,t,2,ch-3,focus?gold:map?jade:0xffb18399);
   String[] pair=data[i+4].split("\t",2);
   p.label(pair[0],a+6,t+3,cw-12,focus?gold:pale);
   if(pair.length==2&&pair[1].startsWith("@hook")){
    int seconds=Integer.parseInt(pair[1].substring(5))-(int)((System.nanoTime()-received)/1000000000L);
    pair[1]=seconds>0?"Chờ "+seconds+" giây":seconds>=-3?"KÉO NGAY":"Trượt • bấm lại";
   }
   if(pair.length==2)p.label(pair[1],a+6,t+15,cw-12,jade);
   hits.add(new Hit(a,t,cw-3,ch-3,i));
  }
  int t=y+h-18;
  if(waiting!=0&&System.nanoTime()>waiting){waiting=0;data[3]="Mở lại bảng để kết nối";}
  p.label(waiting==0?data[3]:"Đang xử lý…",x+7,t,w-82,gold);
  if(pages>1){
   p.label("‹   "+(page+1)+"/"+pages+"   ›",x+w-66,t,62,pale);
   hits.add(new Hit(x+w-72,t-4,34,18,97));hits.add(new Hit(x+w-38,t-4,34,18,98));
  }
 }
 public boolean m_6375_(double x,double y,int button){
  if(button!=0)return false;
  for(var a:hits)if(x>=a.x&&x<a.x+a.w&&y>=a.y&&y<a.y+a.h){
   if(a.slot==99)Minecraft.m_91087_().m_91152_(null);
   else if(a.slot==97){page=Math.max(0,page-1);hits.clear();}
   else if(a.slot==98){page=Math.min(pages-1,page+1);hits.clear();}
   else if(waiting==0){waiting=System.nanoTime()+5000000000L;PactWire.channel.sendToServer(new PactWire.Harbor(id,a.slot));}
   return true;
  }
  return false;
 }
}

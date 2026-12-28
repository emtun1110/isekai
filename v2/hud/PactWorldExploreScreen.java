package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Responsive native Atlas sub-screen. No world changes or purchase buttons. */
final class PactWorldExploreScreen extends Screen{
 static final String ENTRY="@worldExplore0334";
 final Screen parent;static int serial;int waiting,scroll,maxScroll;long deadline,last;
 String detail="Đang tải dữ liệu…";
 PactWorldExploreScreen(Screen parent){super(Component.m_237113_("Khám Phá"));this.parent=parent;}
 static void open(Screen parent){Minecraft.m_91087_().m_91152_(new PactWorldExploreScreen(parent));}
 int w(){return Math.min(490,Math.max(156,f_96543_-16));}
 int h(){return Math.min(310,Math.max(110,f_96544_-16));}
 int x(){return (f_96543_-w())/2;}int y(){return (f_96544_-h())/2;}
 @Override protected void m_7856_(){if(waiting==0)request();}
 int buttonW(){return (w()-30)/2;}
 int buttonY(){return y()+h()-27;}
 boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&my>=y&&mx<x+w&&my<y+h;}
 @Override public boolean m_6375_(double mx,double my,int button){
  if(button==0&&inside(mx,my,x()+10,buttonY(),buttonW(),20)){m_7379_();return true;}
  if(button==0&&inside(mx,my,x()+20+buttonW(),buttonY(),buttonW(),20)){request();return true;}
  return super.m_6375_(mx,my,button);
 }

 void request(){
  long now=System.nanoTime();if(waiting!=0||now-last<1_100_000_000L)return;
  if(PactWorldExploreNet.channel==null||Minecraft.m_91087_().m_91403_()==null){detail="Chưa kết nối máy chủ.";return;}
  waiting=serial=serial==Integer.MAX_VALUE?1:serial+1;deadline=now+7_000_000_000L;last=now;PactWorldExploreNet.request(waiting);
 }
 static void receive(PactWorldExploreNet.State s){
  if(Minecraft.m_91087_().f_91080_ instanceof PactWorldExploreScreen p&&p.waiting==s.serial()){p.waiting=0;p.detail=s.text();}
 }
 @Override public void m_86600_(){
  long now=System.nanoTime();if(waiting!=0&&now>deadline){waiting=0;detail="Chưa nhận phản hồi. Bấm Làm mới.";}
  if(waiting==0&&now-last>8_000_000_000L)request();
 }
 @Override public void m_7379_(){Minecraft.m_91087_().m_91152_(parent);}
 @Override public boolean m_7043_(){return false;}
 @Override public boolean m_6050_(double a,double b,double d){scroll=Math.max(0,Math.min(maxScroll,scroll+(d>0?-3:3)));return true;}
 static void card(PactOverlay p,int x,int y,int w,int h,int color){
  p.rect(x,y,w,h,0xff34485c);p.rect(x+1,y+1,w-2,h-2,0xff17283a);p.rect(x+1,y+1,2,h-2,color);
 }
 void button(PactOverlay p,int x,int y,int w,String title,int mx,int my){
  boolean over=inside(mx,my,x,y,w,20);p.rect(x,y,w,20,over?0xffebca8b:0xff58748b);p.rect(x+1,y+1,w-2,18,over?0xff294659:0xff152b3c);
  p.label(title,x+7,y+6,w-14,over?0xffffe5b5:0xffdeecf8);
 }
 @Override public void m_88315_(GuiGraphics g,int mx,int my,float dt){
  var p=new PactOverlay(g,f_96547_);int x=x(),y=y(),w=w(),h=h();
  p.rect(0,0,f_96543_,f_96544_,0xb0000000);p.rect(x,y,w,h,0xffb99561);p.rect(x+1,y+1,w-2,h-2,0xff101c2c);
  p.rect(x+3,y+3,w-6,31,0xff132b3b);p.rect(x+3,y+34,w-6,1,0xff6d9aaa);
  p.rect(x+10,y+11,7,1,0xfff3d29b);p.rect(x+13,y+8,1,7,0xfff3d29b);
  p.label("KHÁM PHÁ",x+23,y+8,w-45,0xffffd387);
  p.label("Thế Giới Dị Giới Sống · Phiêu lưu tự do",x+10,y+21,w-20,0xff9eb9d6);
  if(w>=310)p.label(waiting!=0?"ĐANG TẢI":"TỰ LÀM MỚI",x+w-93,y+8,83,0xff89dcb9);
  int top=y+40,bottom=y+h-34,visible=Math.max(1,(bottom-top)/15);
  var lines=new ArrayList<String>();
  for(String raw:detail.split("\n"))lines.addAll(PactTowerMenu.wrap(raw,w-30,f_96547_::m_92895_));
  maxScroll=Math.max(0,lines.size()-visible);scroll=Math.min(scroll,maxScroll);
  p.rect(x+7,top-3,w-14,Math.max(1,bottom-top+5),0xff0c1521);
  for(int i=0;i<visible&&i+scroll<lines.size();i++){
   String line=lines.get(i+scroll);int row=top+i*15;
   boolean title=line.startsWith("THẾ GIỚI")||line.startsWith("NHIỆM VỤ")||line.startsWith("LỊCH");
   if(title){card(p,x+9,row,w-18,14,0xffe6bd72);p.label(line,x+16,row+3,w-32,0xffebcb85);continue;}
   var progress=java.util.regex.Pattern.compile("^(.*) • ([0-9]+)/([0-9]+)(.*)$").matcher(line);
   if(w>=330&&progress.matches()&&!line.contains("Tinh anh")){
    int count=Integer.parseInt(progress.group(2)),goal=Math.max(1,Integer.parseInt(progress.group(3)));
    int barW=92,barX=x+w-155;card(p,x+9,row,w-18,14,0xff78c9b8);
    p.label(progress.group(1),x+16,row+3,barX-x-23,0xffe1e8f2);
    p.rect(barX,row+4,barW,6,0xff243d51);p.rect(barX,row+4,Math.min(barW,barW*count/goal),6,0xff6bd0b4);
    p.label(count+"/"+goal+(progress.group(4).isBlank()?"":" ✓"),barX+barW+5,row+3,44,0xffd6eedf);
   }else{
    if((i+scroll)%2==0)p.rect(x+9,row,w-18,14,0xff142435);
    p.label(line,x+15,row+3,w-28,0xffd7e5f2);
   }
  }
  if(maxScroll>0)p.label("Cuộn "+(scroll+1)+"/"+(maxScroll+1),x+w-89,y+21,80,0xffaac6dc);
  button(p,x+10,buttonY(),buttonW(),"‹ Quay lại",mx,my);
  button(p,x+20+buttonW(),buttonY(),buttonW(),"Làm mới",mx,my);
  super.m_88315_(g,mx,my,dt);
 }
}

package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
/** Local preview of the very same bounded geometry used in gameplay. */
final class CelestialFxScreen extends Screen {
 static final int BG=0xff091326,CARD=0xff132740,EDGE=0xff345477,GOLD=0xffe7c58a,ICE=0xff7ddde9,WHITE=0xffe9f3fc,MUTED=0xff90a6c1;
 static final String[] PRESETS={"Đẹp","Cân bằng","Nhẹ","Tắt"};
 static final String[] LAYERS={"Chiêu G / kết giới","Vệt chém / phép","Đuôi mũi tên","Hào quang cầm tay","Lấp lánh đồ rơi","Âm thanh trang bị"};
 static final String[] VIEWS={"Kiếm khí","Tinh tiễn","Pháp trận","Kết giới","Hào quang","Đồ rơi"};
 record Hit(int x,int y,int w,int h,Runnable fn){}
 final List<Hit> buttons=new ArrayList<>();int view=0,grade=12;String notice="Xem trước trực tiếp • Chỉ ảnh hưởng máy bạn";
 CelestialFxScreen(){super(Component.m_237113_("Celestial Forge · Hiệu ứng"));}
 public boolean m_7043_(){return false;}
 public void m_7379_(){Minecraft.m_91087_().m_91152_(null);}
 void set(CelestialFxPreferences.Value v){notice=CelestialFxSettings.write(v)?"Đã lưu thiết lập trên client.":"Không lưu được, giữ thiết lập trước.";}
 void button(PactOverlay p,int x,int y,int w,int h,String label,boolean active,int mx,int my,Runnable fn){
  boolean over=mx>=x&&mx<x+w&&my>=y&&my<y+h;p.rect(x,y,w,h,active?0xff244e62:over?0xff203c58:0xff172b46);
  p.rect(x,y,w,1,active?GOLD:EDGE);p.label(label,x+5,y+Math.max(2,(h-9)/2),w-10,active?0xffffdf9d:WHITE);buttons.add(new Hit(x,y,w,h,fn));
 }
 static void line(PactOverlay p,int x,int y,int X,int Y,int color){int dx=Math.abs(X-x),dy=-Math.abs(Y-y),sx=x<X?1:-1,sy=y<Y?1:-1,er=dx+dy;for(int k=0;k<900;k++){p.rect(x,y,1,1,color);if(x==X&&y==Y)break;int d=er*2;if(d>=dy){er+=dy;x+=sx;}if(d<=dx){er+=dx;y+=sy;}}}
 List<PactGearFxPlan.Point> points(double time){
  var setting=CelestialFxSettings.get();return switch(view){
   case 0->setting.enabled(CelestialFxPreferences.Layer.IMPACT)?PactGearFxPlan.ordinary(1,grade,0,false):List.of();
   case 1->setting.enabled(CelestialFxPreferences.Layer.TRAIL)?PactGearFxPlan.trail(7,grade,.8,.10,.12):List.of();
   case 2->setting.enabled(CelestialFxPreferences.Layer.CAST)?PactGearFxPlan.frame(new PactGearFxPlan.Cast(8,grade,false,0,0,0,0,0,0,0)):List.of();
   case 3->setting.enabled(CelestialFxPreferences.Layer.CAST)?PactGearFxPlan.frame(new PactGearFxPlan.Cast(PactGearFxPlan.GUARD,0,"minecraft:overworld",12,grade,false,0,0,0,0,0,0,0)):List.of();
   case 4->{var list=new ArrayList<PactGearFxPlan.Point>();if(setting.enabled(CelestialFxPreferences.Layer.HALO))for(int i=0;i<16;i++){var v=PactGearCatalog.signaturePoint(1,grade,i,16,time);list.add(new PactGearFxPlan.Point(v.x(),v.y()+1.1,v.z(),v.color(),.45f));}yield List.copyOf(list);}
   default->setting.enabled(CelestialFxPreferences.Layer.DROP)?PactGearFxPlan.drop(1,grade,setting.density(0),time):List.of();
  };
 }
 void preview(PactOverlay p,int x,int y,int w,int h){
  if(w<16||h<16)return;p.rect(x,y,w,h,0xff0c1b30);
  int cx=x+w/2,cy=y+h/2;for(int i=-3;i<=3;i++){int step=Math.max(10,w/9);int gx=cx+i*step;if(gx>=x&&gx<x+w)p.rect(gx,y,1,h,0xff162e45);}for(int i=0;i<h;i+=18)p.rect(x,y+i,w,1,0xff162e45);
  double t=(System.nanoTime()%12_000_000_000L)/1_000_000_000.0;var points=points(t);int mode=PactGearClient.density();int count=Math.min(points.size(),PactGearFxPlan.allowance(grade,mode));
  if(count==0){p.label("Lớp đang tắt",x+6,cy-5,w-12,MUTED);return;}
  double radius=Math.max(.8,points.stream().mapToDouble(q->Math.max(Math.abs(q.x()),Math.max(Math.abs(q.y()-1),Math.abs(q.z())))).max().orElse(1));double scale=Math.min(w*.39,h*.37)/radius;
  double angle=view==0||view==1?t*.35:0;double sin=Math.sin(angle),cos=Math.cos(angle);
  for(int i=0;i<count;i++){
   var q=points.get(PactGearFxPlan.densityIndex(i,count,points.size()));double a=q.x()*cos-q.z()*sin,b=q.x()*sin+q.z()*cos;
   int px=cx+(int)((a+b*.25)*scale),py=cy-(int)((q.y()-1+b*.20)*scale);int r=Math.max(1,Math.min(4,(int)(q.size()*4)));if(px-r<x||px+r>=x+w||py-r<y||py+r>=y+h)continue;
   int color=0xff000000|q.color();p.rect(px-r*2,py,4*r+1,1,(color&0xffffff)|0x70000000);p.rect(px,py-r*2,1,4*r+1,(color&0xffffff)|0x70000000);p.rect(px-r,py-r,2*r+1,2*r+1,color);p.rect(px,py,1,1,0xfff7ffff);
  }
  p.label(count+" điểm • giới hạn "+PactGearFxPlan.budget(mode)+" / tick",x+5,y+h-11,w-10,MUTED);
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  buttons.clear();var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);int W=g.m_280182_(),H=g.m_280206_();p.rect(0,0,W,H,0xe9091326);
  int w=Math.min(630,Math.max(160,W-20)),h=Math.min(330,Math.max(150,H-14)),x=(W-w)/2,y=(H-h)/2;
  p.rect(x,y,w,h,BG);p.rect(x,y,w,2,GOLD);p.label("✦ CELESTIAL FORGE / HIỆU ỨNG",x+10,y+9,w-20,GOLD);p.label("Alt+V • Tùy chỉnh cục bộ, không đổi chỉ số",x+10,y+24,w-20,MUTED);
  int left=x+10,top=y+40,inner=w-20,col=Math.max(1,(inner-9)/4);var v=CelestialFxSettings.get();
  for(int i=0;i<4;i++){int n=i;button(p,left+i*(col+3),top,col,19,PRESETS[i],v.mode()==i,mx,my,()->set(CelestialFxSettings.get().preset(n)));}
  boolean wide=inner>=360;int panelW=wide?Math.min(215,inner*42/100):inner,btnH=wide?20:15;int controlY=top+25;
  for(int i=0;i<6;i++){var layer=CelestialFxPreferences.Layer.values()[i];int c=wide?0:i%2,r=wide?i:i/2,cw=wide?panelW:(panelW-4)/2;button(p,left+c*(cw+4),controlY+r*(btnH+3),cw,btnH,(v.enabled(layer)?"✓ ":"× ")+LAYERS[i],v.enabled(layer),mx,my,()->set(CelestialFxSettings.get().toggle(layer)));}
  int px=wide?left+panelW+8:left,py=wide?controlY:controlY+3*(btnH+3)+2,pw=wide?inner-panelW-8:inner;
  int th=18;int avail=y+h-29-py; if(avail>=40){
   button(p,px,py,Math.max(34,(pw-4)/2),th,"‹ "+VIEWS[view]+" ›",true,mx,my,()->view=(view+1)%VIEWS.length);
   button(p,px+(pw-4)/2+4,py,Math.max(34,(pw-4)/2),th,"Bậc "+CelestialForge.TIERS.get(grade-1),true,mx,my,()->grade=grade==12?1:grade+1);
   preview(p,px,py+th+4,pw,avail-th-4);
  }
  p.label(notice,left,y+h-16,Math.max(50,inner-62),ICE);button(p,x+w-65,y+h-22,55,16,"Đóng",false,mx,my,this::m_7379_);
 }
 public boolean m_6375_(double x,double y,int b){if(b==0)for(var hit:buttons)if(x>=hit.x&&x<hit.x+hit.w&&y>=hit.y&&y<hit.y+hit.h){hit.fn.run();return true;}return false;}
}

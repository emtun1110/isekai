package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
/** Actual cosmetic mesh and particles projected into a local interactive studio.
 * No outgoing gameplay packet or additional world particles. */
final class CelestialFxScreen extends Screen {
 static final int BG=0xff080f20,CARD=0xff111e35,EDGE=0xff35516c,GOLD=0xffedcd8b,ICE=0xff8de1ef,WHITE=0xffe9f3fc,MUTED=0xffa4b3c9;
 static final String[] PRESETS={"Đẹp","Cân bằng","Nhẹ","Tắt"},MOTION={"Tĩnh","Mượt","Điện ảnh"};
 static final String[] LAYERS={"Chiêu G / kết giới","Vệt chém / phép","Đuôi mũi tên","Hào quang cầm tay","Lấp lánh đồ rơi","Âm thanh trang bị"};
 static final String[] VIEWS={"Kiếm khí","Tinh tiễn","Pháp trận","Kết giới","Hào quang","Đồ rơi"};
 static final String[] DESC={"Lưỡi sáng mở dần theo nhát chém","Vệt tinh tiễn thuôn theo vận tốc","Vòng ấn và đường phù văn sáng dần","Vòm phòng thủ phản hồi theo đòn","Hạt sáng liên tục tuần hoàn","Ánh hiếm xoay quanh vật phẩm"};
 static final CelestialFxPreferences.Layer[] VIEW_LAYERS={CelestialFxPreferences.Layer.IMPACT,CelestialFxPreferences.Layer.TRAIL,CelestialFxPreferences.Layer.CAST,CelestialFxPreferences.Layer.CAST,CelestialFxPreferences.Layer.HALO,CelestialFxPreferences.Layer.DROP};
 record Hit(int x,int y,int w,int h,Runnable fn){}
 final List<Hit> buttons=new ArrayList<>();int view=0,grade=12;String notice="Xem trước trực tiếp • Chỉ ảnh hưởng máy bạn";
 long started=System.nanoTime();double pausedAt;boolean paused=false;
 CelestialFxScreen(){super(Component.m_237113_("Celestial Forge · Xưởng hiệu ứng"));}
 public boolean m_7043_(){return false;}
 public void m_7379_(){Minecraft.m_91087_().m_91152_(null);}
 double time(){return paused?pausedAt:(System.nanoTime()-started)/1e9;}
 void replay(){started=System.nanoTime();pausedAt=0;paused=false;}
 void pause(){if(paused){started=System.nanoTime()-(long)(pausedAt*1e9);paused=false;}else{pausedAt=time();paused=true;}}
 void set(CelestialFxPreferences.Value v){notice=CelestialFxSettings.write(v)?"Đã lưu cấu hình trên client.":"Không lưu được, giữ thiết lập trước.";}
 void button(PactOverlay p,int x,int y,int w,int h,String label,boolean active,int mx,int my,Runnable fn){
  if(w<8||h<8)return;
  boolean over=mx>=x&&mx<x+w&&my>=y&&my<y+h;
  p.rect(x,y,w,h,active?0xff233f52:over?0xff243750:0xff152338);
  p.rect(x,y,w,1,active?GOLD:EDGE);if(active)p.rect(x,y,2,h,GOLD);
  p.label(label,x+5,y+Math.max(2,(h-9)/2),w-9,active?0xffffe4af:WHITE);buttons.add(new Hit(x,y,w,h,fn));
 }
 static int rgba(int rgb,double a){return ((int)(255*CelestialFxMotion.clamp(a))<<24)|(rgb&0xffffff);}
 static double sx(double x,double z,int view){return view==0?z*.94+x*.32:view==1?x:z*.96+x*.25;}
 static double sy(double x,double y,double z,int view){return y-1+(view==0?x*.15:view==1?0:x*.10);}
 List<PactGearFxPlan.Point> points(double t,int mode){
  var setting=CelestialFxSettings.get();if(!setting.enabled(VIEW_LAYERS[view]))return List.of();
  return switch(view){
   case 0->PactGearFxPlan.frame(new PactGearFxPlan.Cast(PactGearFxPlan.NORMAL_SWING,0,"minecraft:overworld",1,grade,false,0,0,0,0,0,0,0));
   case 1->PactGearFxPlan.trail(7,grade,1.9,.12,0);
   case 2->PactGearFxPlan.frame(new PactGearFxPlan.Cast(8,grade,false,0,0,0,0,0,0,0));
   case 3->PactGearFxPlan.frame(new PactGearFxPlan.Cast(PactGearFxPlan.GUARD,0,"minecraft:overworld",12,grade,false,0,0,0,0,0,0,0));
   case 4->{var list=new ArrayList<PactGearFxPlan.Point>();int n=PactGearFxPlan.heldPoints(grade,mode,false,true);for(int i=0;i<n;i++){var v=PactGearCatalog.signaturePoint(1,grade,i,n,t*2.3);list.add(new PactGearFxPlan.Point(v.x(),v.y()+1.1,v.z(),v.color(),.45f));}yield List.copyOf(list);}
   default->PactGearFxPlan.drop(1,grade,mode,t*3.0);
  };
 }
 List<PactGearFxPlan.Quad> mesh(int mode,int motion,double t){
  if(!CelestialFxSettings.get().enabled(VIEW_LAYERS[view]))return List.of();
  if(view==1)return PactCinematicGearFx.arrow(7,grade,1.9,.12,0,mode);
  var scene=switch(view){
   case 0->PactCinematicGearFx.scene(new PactGearFxPlan.Cast(PactGearFxPlan.NORMAL_SWING,0,"minecraft:overworld",1,grade,false,0,0,0,0,0,0,0),mode,motion);
   case 2->PactCinematicGearFx.scene(new PactGearFxPlan.Cast(8,grade,false,0,0,0,0,0,0,0),mode,motion);
   case 3->PactCinematicGearFx.scene(new PactGearFxPlan.Cast(PactGearFxPlan.GUARD,0,"minecraft:overworld",12,grade,false,0,0,0,0,0,0,0),mode,motion);
   default->null;
  };
  return scene==null?List.of():PactCinematicGearFx.frame(scene,CelestialFxMotion.cycle(t*20,24),mode,200);
 }
 static void v(VertexConsumer sink,Matrix4f mat,double x,double y,int color,double a){sink.m_252986_(mat,(float)x,(float)y,0).m_6122_(color>>16&255,color>>8&255,color&255,(int)(255*CelestialFxMotion.clamp(a))).m_5752_();}
 void vertex(VertexConsumer sink,Matrix4f mat,PactGearFxPlan.Vertex q,double cx,double cy,double scale){v(sink,mat,cx+sx(q.x(),q.z(),view)*scale,cy-sy(q.x(),q.y(),q.z(),view)*scale,q.color(),Math.min(1,q.alpha()*1.25));}
 void drawQuad(VertexConsumer sink,Matrix4f mat,PactGearFxPlan.Quad q,double cx,double cy,double scale){
  var a=q.a();var b=q.b();var c=q.c();var d=q.d();
  double[] xs={sx(a.x(),a.z(),view),sx(b.x(),b.z(),view),sx(c.x(),c.z(),view),sx(d.x(),d.z(),view)};
  double[] ys={-sy(a.x(),a.y(),a.z(),view),-sy(b.x(),b.y(),b.z(),view),-sy(c.x(),c.y(),c.z(),view),-sy(d.x(),d.y(),d.z(),view)};
  double area=0;for(int i=0;i<4;i++){int n=(i+1)%4;area+=xs[i]*ys[n]-xs[n]*ys[i];}
  // GUI quads are front-facing in one winding; world mesh may face away
  // from the studio camera. Reverse the projected winding, not the geometry.
  vertex(sink,mat,a,cx,cy,scale);vertex(sink,mat,area>0?d:b,cx,cy,scale);vertex(sink,mat,c,cx,cy,scale);vertex(sink,mat,area>0?b:d,cx,cy,scale);
 }
 static double travelOffset(double t,int w,double scale){return (CelestialFxMotion.cycle(t,1.35)/1.35-.25)*w*.48/Math.max(.01,scale);}
 static PactGearFxPlan.Vertex previewArrowVertex(PactGearFxPlan.Vertex v,double offset){return new PactGearFxPlan.Vertex(v.x()+offset,v.y()+1,v.z(),v.color(),v.alpha());}
 static PactGearFxPlan.Quad previewArrow(PactGearFxPlan.Quad q,double offset){return new PactGearFxPlan.Quad(previewArrowVertex(q.a(),offset),previewArrowVertex(q.b(),offset),previewArrowVertex(q.c(),offset),previewArrowVertex(q.d(),offset));}
 static void box(VertexConsumer sink,Matrix4f mat,double x,double y,double w,double h,int c,double a){
  v(sink,mat,x,y+h,c,a);v(sink,mat,x+w,y+h,c,a);v(sink,mat,x+w,y,c,a);v(sink,mat,x,y,c,a);
 }
 static void diamond(VertexConsumer sink,Matrix4f mat,double x,double y,double r,int color,double opacity){
  v(sink,mat,x,y+r,color,opacity*.2);v(sink,mat,x+r,y,color,opacity*.2);v(sink,mat,x,y-r,color,opacity*.2);v(sink,mat,x-r,y,color,opacity*.2);
  double a=r*.39;v(sink,mat,x,y+a,color,opacity);v(sink,mat,x+a,y,0xffffff,opacity);v(sink,mat,x,y-a,color,opacity);v(sink,mat,x-a,y,0xffffff,opacity);
 }
 void preview(PactOverlay p,int x,int y,int w,int h){
  if(w<40||h<40)return;
  var g=p.g;g.m_280024_(x,y,x+w,y+h,0xff0e2037,0xff080f20);
  p.rect(x,y,w,1,EDGE);p.rect(x,y+h-1,w,1,EDGE);p.rect(x,y,1,h,EDGE);p.rect(x+w-1,y,1,h,EDGE);
  int cx=x+w/2,cy=y+h/2+3;
  // Sparse technical backdrop, subtle stage and four corner ticks.
  for(int i=1;i<8;i++)p.rect(x+i*w/8,y+17,1,Math.max(1,h-34),0x262b5672);
  for(int i=1;i<5;i++)p.rect(x+2,y+i*h/5,w-4,1,0x26385b75);
  p.rect(cx-12,cy+Math.min(25,h/5),24,1,0x6659819a);
  for(int xx:new int[]{x+1,x+w-11})for(int yy:new int[]{y+1,y+h-2})p.rect(xx,yy,10,1,GOLD);
  var settings=CelestialFxSettings.get();int mode=PactGearClient.density(),motion=CelestialFxMotion.effective(settings.motion(),mode);
  double t=time(),phase=CelestialFxMotion.cycle(t*20,24);
  boolean continuous=view>=4||view==1;boolean enabled=settings.enabled(VIEW_LAYERS[view]);var pts=points(t,mode);var mesh=mesh(mode,motion,t);
  int count=Math.min(pts.size(),PactGearFxPlan.allowance(grade,mode));
  double scale=view==0?Math.min(w*.39,h*.46)/1.55:view==2?Math.min(w*.36,h*.36)/2.65:view==3?Math.min(w*.35,h*.35)/.73:Math.min(w*.40,h*.36)/(view==1?1.20:.64);
  if(enabled&&(count>0||!mesh.isEmpty())){
   g.m_280588_(x+2,y+28,x+w-2,y+h-15);
   try{
    var type=RenderType.m_285907_();var sink=g.m_280091_().m_6299_(type);var mat=g.m_280168_().m_85850_().m_252922_();
    // Uses the identical phased mesh as world rendering, not another designer's approximation.
    for(var q:mesh)drawQuad(sink,mat,view==1?previewArrow(q,travelOffset(t,w,scale)):q,cx,cy,scale);
    double sweep=continuous?1:Math.max(.15,1-CelestialFxMotion.smooth((phase-8)/15.0));
    double travel=view==1?(CelestialFxMotion.cycle(t,1.35)/1.35-.25)*w*.48:0;
    for(int i=0;i<count;i++){
     var q=pts.get(PactGearFxPlan.densityIndex(i,count,pts.size()));
     double progress=continuous?1:CelestialFxMotion.progress(phase+.3,motion);
     if(!continuous&&motion>0&&i/(double)Math.max(1,count)>progress+.10)continue;
     double px=cx+sx(q.x(),q.z(),view)*scale+travel,py=cy-sy(q.x(),q.y()+(view==1?1:view==5?.70:0),q.z(),view)*scale;
     double shimmer=motion==0?1:.73+.27*Math.sin(t*8+i*.75),r=Math.max(1.5,Math.min(6,q.size()*7))*shimmer;
     diamond(sink,mat,px,py,r,q.color(),sweep*(.72+.28*shimmer));
     if(motion==2&&i%3==0){box(sink,mat,px-r*1.5,py-.45,r*3,.9,q.color(),sweep*.35);box(sink,mat,px-.45,py-r*1.5,.9,r*3,q.color(),sweep*.29);}
    }
    g.m_280091_().m_109912_(type);
   }finally{g.m_280618_();}
  }else p.label(enabled?"Bậc này chưa có hiệu ứng":"Lớp hiệu ứng đang tắt",x+8,cy-6,w-16,MUTED);
  p.label("✦ "+VIEWS[view]+" · "+CelestialForge.TIERS.get(grade-1),x+6,y+5,w-12,GOLD);
  p.label(DESC[view],x+6,y+16,w-12,MUTED);
  int progress=(int)(Math.max(0,w-10)*(continuous?CelestialFxMotion.cycle(t,1.35)/1.35:phase/24));
  p.rect(x+5,y+h-4,w-10,2,0xff2c4158);p.rect(x+5,y+h-4,progress,2,ICE);
  p.label("Mesh "+mesh.size()+" • "+count+" hạt • "+PactGearFxPlan.budget(mode)+"/tick",x+6,y+h-15,w-12,MUTED);
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  buttons.clear();var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);int W=g.m_280182_(),H=g.m_280206_();
  p.rect(0,0,W,H,0xe6081020);
  int w=Math.min(710,Math.max(160,W-16)),h=Math.min(380,Math.max(150,H-12)),x=(W-w)/2,y=(H-h)/2,inner=w-20;
  p.rect(x,y,w,h,BG);p.rect(x,y,w,2,GOLD);p.rect(x,y+2,w,1,0xff626341);
  p.label("✦ CELESTIAL FORGE  /  XƯỞNG HIỆU ỨNG",x+10,y+9,w-20,GOLD);
  p.label("Alt+V  •  Chuyển động điện ảnh · Không đổi chỉ số",x+10,y+24,w-20,MUTED);
  int left=x+10,top=y+40,col=(inner-9)/4;var v=CelestialFxSettings.get();
  for(int i=0;i<4;i++){int n=i;button(p,left+i*(col+3),top,col,22,PRESETS[i],v.mode()==i,mx,my,()->set(CelestialFxSettings.get().preset(n)));}
  boolean wide=inner>=370;int panelW=wide?Math.min(205,inner*35/100):inner,btnH=wide?20:14;int controlY=top+27;
  if(wide)p.label("LỚP HIỆU ỨNG",left,controlY+2,panelW,GOLD);
  int layerY=controlY+(wide?15:0);
  for(int i=0;i<6;i++){var layer=CelestialFxPreferences.Layer.values()[i];int c=wide?0:i%2,r=wide?i:i/2,cw=wide?panelW:(panelW-4)/2;button(p,left+c*(cw+4),layerY+r*(btnH+3),cw,btnH,(v.enabled(layer)?"✓ ":"× ")+LAYERS[i],v.enabled(layer),mx,my,()->set(CelestialFxSettings.get().toggle(layer)));}
  int my0=layerY+(wide?6:3)*(btnH+3)+4;
  if(wide)p.label("CHUYỂN ĐỘNG",left,my0,panelW,GOLD);
  int motionY=my0+(wide?14:0),mw=(panelW-6)/3;
  if(motionY+20<y+h-23)for(int i=0;i<3;i++){int n=i;button(p,left+i*(mw+3),motionY,mw,19,MOTION[i],v.motion()==i,mx,my,()->set(CelestialFxSettings.get().withMotion(n)));}
  if(wide&&motionY+34<y+h-23){int active=CelestialFxMotion.effective(v.motion(),PactGearClient.density());p.label("Hiệu lực: "+MOTION[active],left,motionY+25,panelW,ICE);if(motionY+47<y+h-23&&active<v.motion())p.label("Giới hạn theo hạt/FPS Minecraft",left,motionY+38,panelW,MUTED);}
  int px=wide?left+panelW+8:left,py=wide?controlY:motionY+24,pw=wide?inner-panelW-8:inner;
  int tw=(pw-6)/3,tabH=18;
  if(y+h-25-py>=86){
   for(int i=0;i<6;i++){int n=i;button(p,px+(i%3)*(tw+3),py+(i/3)*(tabH+3),tw,tabH,VIEWS[i],view==i,mx,my,()->{view=n;replay();});}
   int controls=py+2*(tabH+3)+3;
   button(p,px,controls,27,19,"−",false,mx,my,()->{grade=grade==1?12:grade-1;replay();});
   int gradeW=Math.max(36,(pw-130)/2);
   button(p,px+30,controls,gradeW,19,"Bậc "+CelestialForge.TIERS.get(grade-1),true,mx,my,()->{grade=grade==12?1:grade+1;replay();});
   button(p,px+33+gradeW,controls,27,19,"+",false,mx,my,()->{grade=grade==12?1:grade+1;replay();});
   int end=px+63+gradeW,bw=(px+pw-end-3)/2;
   button(p,end,controls,bw,19,paused?"Tiếp":"Dừng",false,mx,my,this::pause);
   button(p,end+bw+3,controls,bw,19,"Phát lại",false,mx,my,this::replay);
   // Correct grade controls share playback row, not the tab row.
   preview(p,px,controls+23,pw,y+h-33-(controls+23));
  }
  p.label(notice,left,y+h-17,Math.max(50,inner-62),ICE);
  button(p,x+w-65,y+h-22,55,16,"Đóng",false,mx,my,this::m_7379_);
 }
 public boolean m_6375_(double x,double y,int b){if(b==0)for(var hit:buttons)if(x>=hit.x&&x<hit.x+hit.w&&y>=hit.y&&y<hit.y+hit.h){hit.fn.run();return true;}return false;}
}

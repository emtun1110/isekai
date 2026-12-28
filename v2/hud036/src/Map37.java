package vn.isekai;
import static vn.isekai.Royal.*;
import xaero.common.HudMod;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.element.render.*;
import xaero.hud.minimap.waypoint.render.*;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
class Map37 extends MinimapElementRenderer<Waypoint,WaypointMapRenderContext>{
 static Waypoint pulse=new Waypoint(0,0,0,"P","P",0),point,origin=new Waypoint(0,0,0,"","",0);
 static Object registered;
 static Nav36 aim;
 static double ox,oz;
 static void sync(){
 var p=mc().f_91074_;
 if(p==null||mc().f_91073_==null||!on()){point=null;return;}
 var map=HudMod.INSTANCE.getMinimap();if(map==null)return;
 var handler=map.getOverMapRendererHandler();if(handler==null)return;
 if(handler!=registered){handler.add(new Map37());registered=handler;}
 aim=val("jour.map",1)==0||val("off1",0)!=0?null:Nav36.target();if(aim==null||aim.d==Double.MAX_VALUE){point=null;return;}
 if(point==null)point=new Waypoint(0,0,0,"!","!",0);
 }
 static class Read extends WaypointMapRenderReader{
 public double getCoordinateScale(Waypoint w,WaypointMapRenderContext c,MinimapElementRenderInfo r){return r.backgroundCoordinateScale;}
 public boolean isHidden(Waypoint w,WaypointMapRenderContext c){return false;}
 public double getRenderX(Waypoint w,WaypointMapRenderContext c,float t){return w==origin?ox:w==pulse?Ping39.ping.x()+.5:aim.x;}
 public double getRenderZ(Waypoint w,WaypointMapRenderContext c,float t){return w==origin?oz:w==pulse?Ping39.ping.z()+.5:aim.z;}
 public double getRenderY(Waypoint w,WaypointMapRenderContext c,float t){return 0;}
 }
 static class Supply extends MinimapElementRenderProvider<Waypoint,WaypointMapRenderContext>{
 int i;
 public void begin(MinimapElementRenderLocation l,WaypointMapRenderContext c){i=0;}
 public boolean hasNext(MinimapElementRenderLocation l,WaypointMapRenderContext c){return i<1+(point!=null?1:0)+(Ping39.live()?1:0);}
 public Waypoint getNext(MinimapElementRenderLocation l,WaypointMapRenderContext c){return i++==0?origin:i==2&&point!=null?point:pulse;}
 public void end(MinimapElementRenderLocation l,WaypointMapRenderContext c){}
 }
 Map37(){super(new Read(),new Supply(),new WaypointMapRenderContext());}
 public int getOrder(){return 990;}
 public boolean shouldRender(MinimapElementRenderLocation l){return (point!=null||Ping39.live())&&l==MinimapElementRenderLocation.OVER_MINIMAP;}
 public void preRender(MinimapElementRenderInfo r,BufferSource b,MultiTextureRenderTypeRendererProvider m){ox=r.renderPos.f_82479_;oz=r.renderPos.f_82481_;}
 public void postRender(MinimapElementRenderInfo r,BufferSource b,MultiTextureRenderTypeRendererProvider m){}
 float cx,cy;
 static final int dark=0xff10172c,gold=0xffffb42d,light=0xfffff5ad;
 static void line(GuiGraphics g,int y,int w,int color){g.m_280509_(-w,y,w+1,y+1,color);}
 public boolean renderElement(Waypoint w,boolean hi,boolean edge,double depth,float scale,double px,double py,MinimapElementRenderInfo r,GuiGraphics g,BufferSource b){
 var pose=g.m_280168_();var m=pose.m_85850_().m_252922_();
 if(w==origin){cx=m.m30();cy=m.m31();return false;}
 double dx=m.m30()-cx,dy=m.m31()-cy;
 pose.m_85836_();
 try{
 pose.m_85837_(0,0,depth);
 float s=Math.max(1f,scale);pose.m_85841_(s,s,1);
 int kind=w==pulse?Signal40.type(Ping39.ping.name()):0;
 int gold=w==pulse?Signal40.colors[kind]:Map37.gold,light=w==pulse?0xfff0faff:Map37.light;
 if(w==pulse){
 double unit=Math.max(.001,Math.hypot(m.m00(),m.m01()));
 badge(g,kind,gold,dx/unit,dy/unit,edge);
 }else if(edge){
 pose.m_252781_(new org.joml.Quaternionf().rotateZ((float)(Math.atan2(dy,dx)+Math.PI/2)));
 pose.m_85837_(0,9,0);
 for(int y=-8;y<=5;y++)line(g,y,Math.min(8,(y+9)*2/3),dark);
 for(int y=-6;y<=4;y++)line(g,y,(y+6)*2/3,light);
 for(int y=-4;y<=4;y++)line(g,y,(y+4)*2/3,gold);
 for(int y=1;y<=5;y++)line(g,y,y-1,dark);
 }else{
 for(int y=-8;y<=8;y++)line(g,y,Math.min(7,10-Math.abs(y)),dark);
 for(int y=-7;y<=7;y++)line(g,y,Math.min(6,9-Math.abs(y)),light);
 for(int y=-6;y<=6;y++)line(g,y,Math.min(5,8-Math.abs(y)),gold);
 g.m_280509_(-1,-5,2,1,dark);g.m_280509_(-1,2,2,4,dark);
 }
 }finally{pose.m_85849_();}return true;}
 static void badge(GuiGraphics g,int kind,int color,double dx,double dy,boolean edge){
 var p=g.m_280168_();
 double dist=Math.hypot(dx,dy),angle=Math.atan2(dy,dx),ux=Math.cos(angle),uy=Math.sin(angle);
 double remain=Math.max(0,Math.min(1,(Ping39.end-System.nanoTime())/(double)PactPing.LIFE));
 double phase=((1-remain)*(kind==1?10:7))%1;
 if(edge){
  p.m_85836_();
  p.m_252781_(new org.joml.Quaternionf().rotateZ((float)(angle+Math.PI/2)));
  for(int y=0;y<=9;y++)line(g,3+y,y,dark);
  for(int y=0;y<=6;y++)line(g,5+y,y,color);
  for(int y=0;y<=2;y++)line(g,6+y,y,0xffffffff);
  p.m_85849_();
  p.m_85837_(-ux*21,-uy*21,0);
 }else if(dist<12){
  if(dist<.01){ux=0;uy=-1;}
  p.m_85837_((12-dist)*ux,(12-dist)*uy,0);
 }
 float size=edge?.65f:(float)Math.max(.52,Math.min(.78,(dist-4)/18));
 p.m_85841_(size,size,1);
 int rgb=color&0xffffff;
 for(int y=-19;y<=19;y++){
  int old=0,start=-19;
  for(int x=-19;x<=20;x++){
   double r=Math.sqrt(x*x+y*y);
   int c=0;
   if(r<=12.5)c=0xff081429;
   else if(r<15)c=rgb|((int)((15-r)*38)<<24);
   if(r>12.5&&Math.abs(r-13-phase*5)<.62)c=rgb|((int)(172*(1-phase))<<24);
   if(r>=9.5&&r<11.55){
    double a=Math.atan2(x,-y)/(Math.PI*2);
    if(a<0)a++;
    c=a<remain?color:0xff3c5069;
   }
   if(c!=old){if(old!=0)g.m_280509_(start,y,x,y+1,old);old=c;start=x;}
  }
 }
 switch(kind){
 case 1 -> {
  for(int i=0;i<12;i++)line(g,i-7,(int)(i*.58),color);
  g.m_280509_(-1,-3,2,1,dark);g.m_280509_(-1,2,2,4,dark);
 }
 case 2 -> {
  g.m_280509_(-4,-6,-2,7,light);g.m_280509_(-6,5,0,7,light);
  for(int i=0;i<8;i++){int y=i<4?-6:-5;g.m_280509_(i-2,y,i-1,y+6,color);}
 }
 case 3 -> {
  g.m_280509_(-6,-2,7,3,color);g.m_280509_(-2,-6,3,7,color);
  g.m_280509_(-4,-1,5,2,light);g.m_280509_(-1,-4,2,5,light);
 }
 case 4 -> {
  for(int i=-6;i<=6;i++){
   int h=(Math.abs(i)+1)/2;
   g.m_280509_(i,-6+h,i+1,-2+h,color);
   if(i!=0)g.m_280509_(i,h,i+1,7-h,i<0?0xffffecab:0xffefa339);
  }
 }
 default -> {line(g,0,4,color);g.m_280509_(0,-4,1,5,color);}
 }
 }
}

package vn.isekai;

/** Graph geometry and accessible node states, used independently of Minecraft rendering. */
final class PactTreeMap {
 enum Style { ROOT, START, PASSIVE, FORK, KEYSTONE, MASTERY }
 enum Status { ROOT, LOCKED, NEEDS_POINTS, READY, LEARNED, COMPLETE }
 enum Branch {
  ATTACK("Công","⚔",0xffffad83), GUARD("Thủ","◆",0xff83e2b2),
  TECH("Kỹ thuật","ϟ",0xffa9b8ff), SUPPORT("Hỗ trợ","✚",0xffefbcfc);
  final String label,symbol;final int color;
  Branch(String label,String symbol,int color){this.label=label;this.symbol=symbol;this.color=color;}
 }
 static Branch branch(int id){
  if(id<=0||id>=PactTreeBalance.COUNT)throw new IllegalArgumentException("Branch node required");
  return Branch.values()[PactTreeBalance.branch(id)];
 }
 static boolean visible(int id,int focus,boolean readyOnly,boolean ready){
  return id==0||((focus<0||PactTreeBalance.branch(id)==focus)&&(!readyOnly||ready));
 }
 static Style style(int id){
  if(id==0)return Style.ROOT;
  var n=PactTreeBalance.node(id);
  if(n.mastery())return Style.MASTERY;
  if(PactTreeBalance.prerequisites(id).length>=2)return Style.FORK;
  if(n.parent()==0)return Style.START;
  if(n.cost()>=5)return Style.KEYSTONE;
  int children=0;
  for(int i=id+1;i<PactTreeBalance.COUNT;i++)if(PactTreeBalance.node(i).parent()==id)children++;
  return children>=2?Style.FORK:Style.PASSIVE;
 }
 static Status state(PactTreeBalance.State save,int id){
  if(id==0)return Status.ROOT;
  var n=PactTreeBalance.node(id);int rank=save.rank(id);
  if(rank>=(n.mastery()?PactTreeBalance.MASTERY_RANKS:1))return Status.COMPLETE;
  if(save.missing(id).length>0)return Status.LOCKED;
  if(save.can(id))return Status.READY;
  return rank>0?Status.LEARNED:Status.NEEDS_POINTS;
 }
 record Point(double x,double y){
  double distance(Point p){return Math.hypot(x-p.x,y-p.y);}
 }
 private static double clamp(double x,double lo,double hi){return Math.max(lo,Math.min(hi,x));}
 static final class View {
  private final double x,y,w,h;
  private double fit;
  private int focus=-2;
  private double scale,dx,dy;
  View(double x,double y,double w,double h){
   this.x=x;this.y=y;this.w=Math.max(1,w);this.h=Math.max(1,h);
   int rx=0,ry=0;
   for(int i=0;i<PactTreeBalance.COUNT;i++){
    var n=PactTreeBalance.node(i);
    rx=Math.max(rx,Math.abs(n.x()));ry=Math.max(ry,Math.abs(n.y()));
   }
   fit=Math.min(this.w/(2.0*rx+140),this.h/(2.0*ry+140));reset();
  }
  double scale(){return scale;}
  double fit(){return fit;}
  // Default (-2) retains historical all-node geometry for other callers. The player screen
  // uses the clean four-way overview (-1) or the selected branch's parallel routes (0..3).
  void focus(int branch){
   if(branch<-1||branch>3)throw new IllegalArgumentException("branch focus");
   focus=branch;
   fit=branch<0?Math.min(w/560,h/340):Math.min(w/1470,h/860);
   reset();
  }
  boolean overview(){return focus==-1;}
  int branch(){return focus;}
  static boolean overviewNode(int id){return id==0||id==1||id==9||id==17||id==25;}
  static Point branchPoint(int id,int branch){
   if(id==0)return new Point(-635,0);
   int route=PactTreeBalance.route(id);
   if(route<0){
    int i=(id-1)%8;
    int[] xx={-545,-455,-365,-275,-455,-365,-185,-95};
    int[] yy={0,0,0,0,-75,75,0,0};
    return new Point(xx[i],yy[i]-315);
   }
   if(route==7)return new Point(645,0);
   int depth=id<201?(id-33)%6:6+(id-201)%7;
   return new Point(-510+depth*84,(route-3)*73.0+65);
  }
  void reset(){
   scale=fit;dx=focus==-2?-12*scale:0;dy=focus==-2?-9.5*scale:0;
  }
  boolean inside(double u,double v){return u>=x&&u<x+w&&v>=y&&v<y+h;}
  Point screen(double u,double v){return new Point(x+w/2+dx+u*scale,y+h/2+dy+v*scale);}
  Point position(int id){
   if(focus==-1&&overviewNode(id)){
    if(id==0)return screen(0,0);
    int b=PactTreeBalance.branch(id);
    return screen(b<2?-155:155,(b==0||b==2)?-77:77);
   }
   if(focus>=0&&(id==0||PactTreeBalance.branch(id)==focus)){
    var p=branchPoint(id,focus);return screen(p.x,p.y);
   }
   var n=PactTreeBalance.node(id);return screen(n.x(),n.y());
  }
  void pan(double px,double py){
   if(!Double.isFinite(px)||!Double.isFinite(py))return;
   dx=clamp(dx+px,-2000*scale,2000*scale);dy=clamp(dy+py,-2000*scale,2000*scale);
  }
  void zoomAt(double u,double v,double amount){
   if(!inside(u,v)||!Double.isFinite(amount)||amount<=0)return;
   var origin=screen(0,0);double next=clamp(scale*amount,fit*.78,fit*4.2), mult=next/scale;
   dx=u-x-w/2+(origin.x-u)*mult;dy=v-y-h/2+(origin.y-v)*mult;scale=next;
   pan(0,0);
  }
  int hit(double u,double v){return hit(u,v,id->true);}
  int hit(double u,double v,java.util.function.IntPredicate displayed){
   if(!inside(u,v))return -1;
   int best=-1;double distance=Double.POSITIVE_INFINITY;
   for(int i=0;i<PactTreeBalance.COUNT;i++){
    if(!displayed.test(i)||focus==-1&&!overviewNode(i)||focus>=0&&i>0&&PactTreeBalance.branch(i)!=focus)continue;
    var at=position(i);
    if(!inside(at.x,at.y))continue;
    double d=Math.hypot(u-at.x,v-at.y);
    double radius=focus==-2?clamp((i==0?23:style(i)==Style.KEYSTONE?19:15)*scale,7,30):focus==-1?18:clamp((i==0?36:25)*scale,5,12);
    if(d<=radius&&d<distance){best=i;distance=d;}
   }
   return best;
  }
 }
}

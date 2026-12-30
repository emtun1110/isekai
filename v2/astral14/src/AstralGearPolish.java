package vn.isekai;
import java.util.*;
/** Client-only visual accents, with no new cast, hit, flight or sound event. */
final class AstralGearPolish {
 static double clamp(double x,double low,double high){return Math.max(low,Math.min(high,x));}
 static double taper(double x){return Math.max(.03,Math.pow(Math.sin(Math.PI*clamp(x,0,1)),1.32));}
 static PactGearFxPlan.Vertex vertex(double x,double y,double z,int color,double a){return new PactGearFxPlan.Vertex(x,y,z,color,(float)clamp(a,0,1));}
 static PactGearFxPlan.Vertex mid(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,int color){return vertex((a.x()+b.x())*.5,(a.y()+b.y())*.5,(a.z()+b.z())*.5,color,Math.max(a.alpha(),b.alpha())*.85);}
 static PactGearFxPlan.Quad quad(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,PactGearFxPlan.Vertex c,PactGearFxPlan.Vertex d){return new PactGearFxPlan.Quad(a,b,c,d);}
 static PactCinematicGearFx.Scene scene(PactGearFxPlan.Cast c,int mode,int motion){
  var base=PactCinematicGearFx.scene(c,mode,motion);if(c==null||!c.valid()||base.parts().isEmpty())return base;
  // Primary mesh remains, new leading ribbon only for melee cast/swing/guard; no impact cue at source.
  if(mode>=2||motion==0||c.kind()==3||c.kind()==4||base.lifetime()<=2)return base;
  int g=c.grade(),f=c.family();double strength=.34+.035*g;boolean ult=c.kind()==0;
  int pieces=mode==0?(ult?14:10):6;
  double r=(ult?1.33: .82)+g*.045, span=1.7, lift=.35,thickness=.09+g*.006;
  int form=0;switch(PactGearFxPlan.motif(f)){
   case HEAVY -> {r*=1.18;span=1.57;lift=.14;thickness*=1.45;form=1;}
   case THRUST -> {r*=1.4;span=.45;lift=.14;form=2;}
   case SCYTHE -> {r*=1.12;span=2.55;lift=.48;form=3;}
   case GUARD -> {r*=.78;span=2.6;lift=.72;form=4;}
   case SEAL -> {r*=.78;span=2.3;lift=.46;form=5;}
   case BOW -> {return base;}
   default -> {span=1.92;lift=.42;}
  }
  int color=PactGearFxPlan.accent(f,g),core=PactGearFxPlan.mix(color,0xffffff,2,5);
  ArrayList<PactGearFxPlan.Quad> qs=new ArrayList<>(pieces);PactGearFxPlan.Vertex oldA=null,oldB=null;
  for(int i=0;i<=pieces;i++){
   double u=i/(double)pieces,w=thickness*taper(u),theta=c.yaw()+(u-.5)*span,rad=r*(.72+.28*Math.sin(Math.PI*u));
   double x,y,z;
   if(form==2){x=rad*(.36+.64*u)*Math.cos(c.yaw());z=rad*(.36+.64*u)*Math.sin(c.yaw());y=.98+lift*Math.sin(Math.PI*u);}
   else if(form==4){x=.62*Math.cos(c.yaw())+rad*Math.cos(c.yaw()+Math.PI/2)*Math.cos(u*Math.PI);z=.62*Math.sin(c.yaw())+rad*Math.sin(c.yaw()+Math.PI/2)*Math.cos(u*Math.PI);y=.67+lift*Math.sin(u*Math.PI);}
   else if(form==5){x=rad*Math.cos(theta);z=rad*Math.sin(theta);y=.22+lift*Math.sin(u*Math.PI);}
   else{x=rad*Math.cos(theta);z=rad*Math.sin(theta);y=.76+lift*(u-.5)+.18*Math.sin(u*Math.PI);}
   var a=vertex(x+Math.cos(theta)*w,y+w*.55,z+Math.sin(theta)*w,core,strength*taper(u));var b=vertex(x-Math.cos(theta)*w,y-w*.55,z-Math.sin(theta)*w,color,strength*.26*taper(u));
   if(i>0){var m0=mid(oldA,oldB,core);var m1=mid(a,b,core);qs.add(quad(oldA,a,m1,m0));qs.add(quad(m0,m1,b,oldB));}oldA=a;oldB=b;
  }
  double life=base.lifetime();var part=new PactCinematicGearFx.Part(List.copyOf(qs),0,Math.min(life-1,ult?3.4:2.2),Math.min(life,ult?6.8:4.6),.62);
  return add(base,part);
 }
 record VisiblePart(PactCinematicGearFx.Part part,double tail,double head,double fade,int segments){}
 static double ease(double t){t=clamp(t,0,1);return t*t*(3-2*t);}
 static PactGearFxPlan.Vertex fade(PactGearFxPlan.Vertex v,double f){if(f>=.999999)return v;return new PactGearFxPlan.Vertex(v.x(),v.y(),v.z(),v.color(),(float)clamp(v.alpha()*f,0,1));}
 static PactGearFxPlan.Vertex edge(PactCinematicGearFx.Part p,double index,int lane,boolean end,boolean right){
  int n=p.quads().size()/2;int k=(int)Math.floor(index);if(end&&index==Math.rint(index)&&index>0)k--;k=(int)clamp(k,0,n-1);double f=clamp(index-k,0,1);var q=p.quads().get(k*2+lane);
  var a=right?q.d():q.a();var b=right?q.c():q.b();if(f<=1e-9)return a;if(f>=1-1e-9)return b;return CelestialFxMotion.lerp(a,b,f);
 }
 /** Budget reduction merges adjacent stroke segments instead of dropping arbitrary quads. */
 static List<PactGearFxPlan.Quad> meshFrame(PactCinematicGearFx.Scene scene,double age,int mode,int budget){
  if(scene==null||!Double.isFinite(age)||age<0||age>=scene.lifetime()||mode>=2||budget<=0)return List.of();
  if(budget==1)return PactCinematicGearFx.frame(scene,age,mode,budget);
  if(mode==0){int full=0;for(var p:scene.parts())full+=p.quads().size();if(full<=budget)return PactCinematicGearFx.frame(scene,age,mode,budget);}
  ArrayList<VisiblePart> visible=new ArrayList<>();int total=0;
  for(var p:scene.parts()){
    int n=p.quads().size()/2;double local=age-p.start();if(n==0||local<0||age>=p.end())continue;
    double growth=scene.motion()==0?1:ease((local+.22)/p.grow());double tail=scene.motion()==0?0:Math.max(0,growth-p.trail());
    double fade=1-ease((age-Math.max(p.start()+p.grow(),p.end()*.4))/Math.max(.3,p.end()-Math.max(p.start()+p.grow(),p.end()*.4)));
    double a=tail*n,b=growth*n;int segments=(int)Math.ceil(b)-(int)Math.floor(a);if(segments<=0||fade<=0)continue;
    visible.add(new VisiblePart(p,a,b,fade,segments));total+=segments;
  }
  if(total==0)return List.of();int cap=Math.min(budget/2,mode==1?Math.max(1,(total+1)/2):total);
  if(cap<=0)return List.of();ArrayList<PactGearFxPlan.Quad> result=new ArrayList<>(cap*2);int left=cap,remaining=total;
  for(int i=0;i<visible.size()&&left>0;i++){
   var v=visible.get(i);int slots=visible.size()-i;int reserve=Math.min(left-1,slots-1);
   int take=Math.min(v.segments(),Math.max(1,Math.min(left-reserve,(int)Math.round(left*v.segments()/(double)remaining))));
   PactGearFxPlan.Vertex[] lastL=new PactGearFxPlan.Vertex[2],lastR=new PactGearFxPlan.Vertex[2];
   for(int j=0;j<take;j++){
    // At full detail original boundaries stay on the original vertices; lower detail uses continuous endpoints.
    double a=j==0?v.tail():v.tail()+(v.head()-v.tail())*j/take,b=j+1==take?v.head():v.tail()+(v.head()-v.tail())*(j+1)/take;
    if(take==v.segments()){a=j==0?v.tail():Math.floor(v.tail())+j;b=j+1==take?v.head():Math.floor(v.tail())+j+1;}
    for(int lane=0;lane<2;lane++){
     var p=v.part();var al=j==0?fade(edge(p,a,lane,false,false),v.fade()):lastL[lane];var ar=j==0?fade(edge(p,a,lane,false,true),v.fade()):lastR[lane];var bl=fade(edge(p,b,lane,true,false),v.fade());var br=fade(edge(p,b,lane,true,true),v.fade());result.add(quad(al,bl,br,ar));lastL[lane]=bl;lastR[lane]=br;
    }
   }left-=take;remaining-=v.segments();
  }return result;
 }
 static PactCinematicGearFx.Scene staffScene(PactGearFxPlan.Cast cast,int mode,int motion){
  var base=PactStaffFx.scene(cast,mode,motion);if(cast==null||base.parts().isEmpty()||mode>=2||motion==0)return base;
  var profile=PactStaffSpell.profile(cast.family());if(profile==null)return base;
  boolean ult=cast.kind()==0; double cx=ult?cast.dx():.35*Math.cos(cast.yaw()),cy=ult?cast.dy()+.22:1.18,cz=ult?cast.dz():.35*Math.sin(cast.yaw());
  int f=cast.family(),g=cast.grade(),n=mode==0?10:6;double radius=ult?1.15+.025*g:.30+.014*g;
  var quads=new ArrayList<PactGearFxPlan.Quad>(n);PactGearFxPlan.Vertex oldA=null,oldB=null;
  for(int i=0;i<=n;i++){
    double u=i/(double)n,a=2*Math.PI*u+cast.yaw(),r=radius,h=.2;
    switch(f){
      case 8 -> {r*=.68+.32*Math.abs(Math.cos(a*3));h=.08+.65*Math.abs(Math.cos(a*3));}
      case 9 -> {r*=.55+.45*u;h=.62*(1-u);a*=1.25;}
      case 19 -> {r*=.74+.26*Math.cos(a*4);h=.20+.16*Math.sin(a*2);}
      case 40 -> {r*=.68+.32*Math.sin(Math.PI*u);h=.14+.79*Math.sin(Math.PI*u);}
      case 41 -> {r*=i%2==0?1:.78;h=i%2==0?.34:.10;}
      default -> {return base;}
    }
    if(!ult)h*=.35;double x=cx+r*Math.cos(a),z=cz+r*Math.sin(a),y=cy+h,w=(ult?.065:.035)*(.3+.7*taper(u));
    var a1=vertex(x+w*Math.cos(a),y+w*.22,z+w*Math.sin(a),profile.core(),.56*taper(u));var b=vertex(x-w*Math.cos(a),y-w*.22,z-w*Math.sin(a),profile.color(),.17*taper(u));
    if(i>0){var m0=mid(oldA,oldB,profile.core());var m1=mid(a1,b,profile.core());quads.add(quad(oldA,a1,m1,m0));quads.add(quad(m0,m1,b,oldB));}oldA=a1;oldB=b;
  }
  double start=ult?1.0:0, end=Math.min(base.lifetime(),ult?10:4.7);if(end<=start+1)return base;
  return add(base,new PactCinematicGearFx.Part(List.copyOf(quads),start,2.4,end,.68));
 }
 static PactCinematicGearFx.Scene impact(int family,int grade,double yaw,boolean magic,int motion){
  var base=PactCinematicGearFx.impact(family,grade,yaw,magic,motion);if(base.parts().isEmpty()||motion==0)return base;
  // This is called exclusively from the original verified-impact visual event.
  int rays=grade>=9?6:grade>=5?4:3;double r=.23+grade*.021;int tint=PactGearFxPlan.accent(family,grade),light=PactGearFxPlan.mix(tint,0xffffff,3,5);var quads=new ArrayList<PactGearFxPlan.Quad>(rays);
  for(int i=0;i<rays;i++){
   double a=yaw+i*Math.PI*2/rays,xx=Math.cos(a),zz=Math.sin(a),w=.055+grade*.003;
   var start=vertex(xx*.04,1.05,zz*.04,light,.82);var b=vertex(xx*r-zz*w,1.05+r*.37,zz*r+xx*w,tint,.43);var c=vertex(xx*r*1.25,1.05+r*.57,zz*r*1.25,tint,.06);var d=vertex(xx*r+zz*w,1.05+r*.37,zz*r-xx*w,tint,.43);var mid=vertex(xx*r*.55,1.05+r*.21,zz*r*.55,light,.68);quads.add(quad(start,b,c,mid));quads.add(quad(start,mid,c,d));
  }
  return add(base,new PactCinematicGearFx.Part(List.copyOf(quads),0,1.5,Math.min(4.0,base.lifetime()),.75));
 }
 private static PactCinematicGearFx.Scene add(PactCinematicGearFx.Scene base,PactCinematicGearFx.Part extra){
  // Hard bounded extra work; original frame() samples a global quad budget.
  if(base.parts().size()>=19||extra.quads().isEmpty())return base;
  var all=new ArrayList<PactCinematicGearFx.Part>(base.parts().size()+1);all.addAll(base.parts());all.add(extra);return new PactCinematicGearFx.Scene(List.copyOf(all),base.lifetime(),base.motion());
 }
 static List<PactGearFxPlan.Point> frame(PactGearFxPlan.Cast c){
  if(c==null)return List.of();var p=PactGearFxPlan.frame(c);if(!c.valid())return p;return polish(p,c.family(),c.grade(),c.kind()==3||c.kind()==4?1:0);
 }
 static List<PactGearFxPlan.Point> hitSparks(int family,int grade,double yaw){return polish(PactGearFxPlan.hitSparks(family,grade,yaw),family,grade,2);}
 static List<PactGearFxPlan.Point> flightHead(PactGearFxPlan.Cast c,double age,int mode){
  if(c==null||!c.valid())return List.of();var p=PactGearFxPlan.flightHead(c,age,mode);return polish(p,c.family(),c.grade(),1);
 }
 static List<PactGearFxPlan.Point> trail(int family,int grade,double x,double y,double z){return polish(PactGearFxPlan.trail(family,grade,x,y,z),family,grade,1);}
 static List<PactGearFxPlan.Point> polish(List<PactGearFxPlan.Point> base,int fam,int grade,int kind){
  if(base.isEmpty()||grade<1||grade>12||!PactGearCatalog.valid(fam,grade))return base;
  var out=new ArrayList<PactGearFxPlan.Point>(base.size());int accent=PactGearFxPlan.accent(fam,grade);
  for(int i=0;i<base.size();i++){
   var q=base.get(i);double u=i/(double)Math.max(1,base.size()-1);
   if(i==0&&kind==1){out.add(q);continue;} // actual projectile head remains exact.
   float size=(float)clamp(q.size()*(kind==1?(1-.28*u):(.78+.22*taper(u)+.017*grade)),.08,2.0);
   int col=PactGearFxPlan.mix(q.color(),accent,kind==2?1:2,5);
   // Do not modify positions of any launch, hit or trail points; no additional particles.
   out.add(new PactGearFxPlan.Point(q.x(),q.y(),q.z(),col,size));
  }return List.copyOf(out);
 }
}

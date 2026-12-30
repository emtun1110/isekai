package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.V;
import vn.isekai.PactCareerMeshPlan.Vertex;
import vn.isekai.PactCareerMeshPlan.Quad;
/** Client render-only prototype of the three approved shapes. No events, hitboxes or game state. */
final class HeroConcept {
 static final V O=new V(0,0,0),UP=new V(0,1,0);
 static final double PI=Math.PI;
 static double clamp(double x,double lo,double hi){return Math.max(lo,Math.min(hi,x));}
 static double ease(double x){x=clamp(x,0,1);return x*x*(3-2*x);}
 static V xyz(double x,double y,double z){return new V(x,y,z);}
 static V cross(V a,V b){return xyz(a.y()*b.z()-a.z()*b.y(),a.z()*b.x()-a.x()*b.z(),a.x()*b.y()-a.y()*b.x());}
 static V norm(V v,V fallback){double n=v.norm();return n<1e-7||!Double.isFinite(n)?fallback:v.mul(1/n);}
 static V point(V c,V a,double x,V b,double y,V d,double z){return xyz(c.x()+a.x()*x+b.x()*y+d.x()*z,c.y()+a.y()*x+b.y()*y+d.y()*z,c.z()+a.z()*x+b.z()*y+d.z()*z);}
 static V local(V c,V f,V s,double forward,double up,double side){return point(c,f,forward,UP,up,s,side);}
 static Vertex v(V p,int rgb,double a){return new Vertex(p,rgb,(float)clamp(a,0,1));}
 static void quad(List<Quad> q,V a,V b,V c,V d,int ca,int cb,int cc,int cd,double aa,double ab,double ac,double ad){
  q.add(new Quad(v(a,ca,aa),v(b,cb,ab),v(c,cc,ac),v(d,cd,ad)));
 }
 static void face(List<Quad> q,V a,V b,V c,V d,int ca,int cb,double alpha){quad(q,a,b,c,d,ca,ca,cb,cb,alpha,alpha,alpha,alpha);}
 static void tri(List<Quad> q,V a,V b,V c,int color,double alpha){face(q,a,b,c,c,color,color,alpha);}
 static boolean selected(int k,int s){return s==4&&(k==2||k==9||k==10);}
 static boolean valid(V v){return v!=null&&v.valid()&&v.x()*v.x()+v.y()*v.y()+v.z()*v.z()<=32.01*32.01;}
 static int mix(int a,int b,double p){
  int r=(int)(((a>>16)&255)*(1-p)+((b>>16)&255)*p);
  int g=(int)(((a>>8)&255)*(1-p)+((b>>8)&255)*p);
  int z=(int)((a&255)*(1-p)+(b&255)*p);return r<<16|g<<8|z;
 }
 static List<Quad> rewrite(List<Quad> old,int k,int slot,double age,int duration,double dx,double dz,double range,List<V> targets,int mode,int motion,boolean cast,boolean impact,V view){
  if(!selected(k,slot))return ArtDirector.apply(old,k,slot,age,duration,dx,dz,range,targets,mode,motion,cast,impact,view);
  if(mode>=2||mode<0||!cast&&!impact||duration<1||duration>80||age<0||age>=duration||
     !Double.isFinite(age+dx+dz+range)||targets==null||targets.size()>6)return old;
  for(int i=0;i<targets.size();i++)if(!valid(targets.get(i)))return old;
  if(old.isEmpty()&&(!(old instanceof SigilFx.Batch b)||b.decals.isEmpty()))return old;
  if(view!=null&&!view.valid())return old;
  double lod=Flow49.distance(view,targets,impact);
  if(lod>Flow49.limit())return old;
  double t=age/duration;
  if(t<=.045||t>=.985)return List.of();
  boolean hit=impact&&!targets.isEmpty()&&t>=.49;
  if(!cast&&!hit)return old;
  boolean low=mode>0||FrameBudget.quality>0||lod>Flow49.limit()-5;
  int quality=low?1:0;
  V f=norm(xyz(dx,0,dz),xyz(1,0,0)),s=xyz(-f.z(),0,f.x());
  V target=targets.isEmpty()?f.mul(clamp(range,1,4)):targets.get(0);
  // Positions come only from existing packet scene. No attack target acquisition.
  double distance=clamp(target.x()*f.x()+target.z()*f.z(),.75,clamp(range,.75,5));
  double growth=ease((t-.055)/.23),end=1-ease((t-.70)/.285);
  double alpha=clamp(growth*end*(mode==1?.83:1)*(.76+.24*Flow49.visibility(lod)),0,1);
  if(alpha<.035)return List.of();
  SigilFx.Batch out=new SigilFx.Batch();
  if(k==2){
   if(cast){double drive=ease((t-.16)/.45),front=distance*(.13+.87*drive);
    V c=local(O,f,s,front,.04+target.y()*drive+.18*sin(PI*drive),-.22*sin(PI*drive));
    moon(out,c,f,view,t,motion,growth,alpha*Flow49.closeFade(view,c),quality);}
   if(hit&&!cast)impacts(out,targets,t,0xb1faff,alpha,quality,cast?1:5);
  }else if(k==9){
   if(cast){double flight=ease((t-.13)/.55),front=distance*(.10+.90*flight);
    V c=local(O,f,s,front,1.48+.52*sin(flight*PI)+target.y()*flight+.10*sin(PI*4*t),0);
    phoenix(out,c,f,s,view,t,motion,growth,alpha*Flow49.closeFade(view,c),quality,targets.size()>1);}
   if(hit&&!cast)impacts(out,targets,t,0xffbf57,alpha,quality,cast?1:5);
  }else{
   if(hit){frost(out,targets,t,alpha,quality);}
   else if(cast){ // short cast buildup near caster; never draw a false confirmed target
    double a=ease((t-.05)/.22)*(1-ease((t-.30)/.18));
    if(a>.025){for(int j=0;j<(low?3:5);j++){double theta=j*2*PI/(low?3:5)+.35;V base=xyz(.58*cos(theta),.03,.58*sin(theta));
     crystal(out,base,.065+.035*growth,.20+.28*growth,theta,.12,alpha*a,low?3:4,0.0);}}
   }
  }
  // Whole shape uses an explicit segment count at each detail level, no missing alternating faces.
  int cap=low?32:(k==9&&targets.size()<=1?68:64);
  if(out.size()+out.decals.size()>cap)return old; // defensive fallback; crowd cases enforce cap below
  return out;
 }
 static double cos(double a){return Math.cos(a);} static double sin(double a){return Math.sin(a);}
 static V arcPoint(V c,V right,V normal,double theta,double radial,double wiggle){
  return c.add(right.mul((1.48*cos(theta)-.49+radial*cos(theta))))
   .add(UP.mul(1.33+1.06*sin(theta)+radial*sin(theta))).add(normal.mul(wiggle));
 }
 static void moon(List<Quad> q,V c,V forward,V camera,double t,int motion,double growth,double alpha,int quality){
  // Continuous blade basis. Preserve the forward component across both poles.
  V side=xyz(-forward.z(),0,forward.x());
  double yaw=.12;
  if(camera!=null){
   double x=camera.x()-c.x(),z=camera.z()-c.z();
   double along=x*forward.x()+z*forward.z(),lateral=x*side.x()+z*side.z();
   yaw+=(.91*along*along-1.16*along*lateral)/(.64+x*x+z*z);
  }
  V right=forward.mul(cos(yaw)).add(side.mul(sin(yaw)));
  V normal=xyz(-right.z(),0,right.x());
  double anim=motion==0?0:motion==1?.55:1;
  double drive=ease((t-.16)/.45), sweep=ease((t-.075)/.43), release=ease((t-.57)/.39);
  double angle=-.11+anim*(-.72+.99*sweep+.38*release);
  double extent=.32+.68*growth,whip=anim*sin(PI*drive);
  int n=quality==0?21:11;
  V[][] pts=new V[n+1][3];double[] a=new double[n+1];
  for(int i=0;i<=n;i++){
   double u=i/(double)n,tip=sin(PI*u),lag=(1-u)*(1-u);
   double theta=(-1.53+PI*1.08*u)*extent+angle-.42*whip*lag;
   double w=(.34+.16*whip)*Math.pow(Math.max(0,tip),.8)*(.72+.48*u)*(1-.82*release)+.003;
   double bodyScale=(.62+.38*growth)*(1-.21*release*lag);
   V center=arcPoint(c,right,normal,theta,0,.09*cos(PI*u)+anim*.23*sin(PI*(u*1.3-2.3*t))*tip);
   center=c.add(center.sub(c).mul(bodyScale)).sub(forward.mul(.49*whip*lag));
   V rad=right.mul(cos(theta)).add(UP.mul(sin(theta))).mul(bodyScale);
   pts[i][0]=center.add(rad.mul(w*.42));
   pts[i][1]=center.add(rad.mul(w*.25)).add(normal.mul(.045*tip));
   pts[i][2]=center.sub(rad.mul(w*.64));
   a[i]=alpha*clamp(tip*4,.025,1)*ease((t-.055-.09*lag)/.11)*(1-ease((t-.66-.14*u)/.19));
  }
  for(int i=1;i<=n;i++){
   V[] p=pts[i-1],r=pts[i];double aa=a[i-1],bb=a[i];
   quad(q,p[0],r[0],r[1],p[1],0xd6fdff,0xd6fdff,0x71e7f9,0x71e7f9,aa,bb,bb*.98,aa*.98);
   quad(q,p[1],r[1],r[2],p[2],0x2dbccc,0x2dbccc,0x12627d,0x12627d,aa*.96,bb*.96,bb*.29,aa*.29);
  }
  // Reconstruct a flowing wake at earlier flight times. No retained per-player state.
  for(int lane=0;lane<(quality==0?2:1);lane++){
   int id=lane==0?n*7/10:n*3/10, steps=quality==0?7:4;
   V root=pts[id][2],last=null,edge=null;double prev=0;
   double force=anim*(.16+.84*sin(PI*drive))+.12;
   for(int j=0;j<=steps;j++){
    double u=j/(double)steps, trail=force*u*(lane==0?1.9:1.25);
    V p=root.sub(forward.mul(trail)).add(UP.mul((lane==0?1:-1)*u*(.22+.18*sin(PI*(u-3*t)))))
     .add(normal.mul(u*.38*sin(PI*(u-2*t+lane))));
    V e=p.add(UP.mul((lane==0?1:-1)*(.08+.08*force)*(1-u))).add(normal.mul(.06*(1-u)));
    double light=a[id]*(1-u)*(1-u)*.69;
    if(j>0)quad(q,last,p,e,edge,0x98fbff,0x60f4ff,0x1299d2,0x238fc0,prev,light,light*.08,prev*.08);
    last=p;edge=e;prev=light;
   }
  }
 }
 // Continuous swept primaries. Every strip samples the same moving shoulder.
 static void wing(List<Quad> q,V c,V f,V span,V up,double size,double phase,double anim,
                  double fold,double alpha,int sign,int lane,int count){
  V prevA=null,prevB=null;
  double last=0;
  int hot=0,cool=0;
  double wave=anim*sin(phase-.2), open=1-.25*fold;
  for(int j=0;j<=count;j++){
   double u=j/(double)count;
   double v=u*(1-.205*lane),p=phase-.14-1.64*v-.20*lane;
   double w=anim*sin(p),drag=anim*cos(p);
   double r=(2.38*v-.29*v*v)*open*(1-.13*w*w);
   double bow=sin(PI*u);
   double x=.32+.23*v-2.32*v*v-.44*fold*v+.30*wave*bow
            -.29*lane-.47*lane*u+.16*drag*v;
   double y=.065+.48*bow*(1-.28*lane)+v*(1.13*w-.28*v-.14*lane)-.14*lane*u;
   double transverse=sign*(r+.07);
   // Axial twist takes longer to reach the tips. Trailing edge lags on reversals.
   double width=(.44+.48*bow)*(1-u*u)*(.99-.205*lane);
   double sweep=.16+.47*u;
   V a=point(c,f,size*x,span,size*transverse,up,size*y);
   V b=point(a,f,-size*width,span,-sign*size*width*sweep,up,-size*width*(.25+.22*drag));
   double opacity=alpha*(.96-.12*lane)*(1-.67*u*u*u);
   int edge=mix(lane==0?0xfff4c5:0xffbf62,0xff7520,u*u*u);
   int under=mix(lane==0?0xff9c35:0xf86b17,0xd62413,u);
   if(j>0)quad(q,prevA,a,b,prevB,hot,edge,under,cool,last,opacity,opacity*.66,last*.66);
   prevA=a;prevB=b;last=opacity;hot=edge;cool=under;
  }
 }
 // Smooth travelling wave, phase delay increases with distance from the rump.
 static void tail(List<Quad> q,V root,V f,V span,V up,double size,double phase,double anim,
                  double alpha,int lane,int n){
  V lastA=null,lastB=null;
  double last=0;int lastColor=0;
  double h=lane==0?1:-1;
  for(int i=0;i<=n;i++){
   double r=i/(double)n,u=r+.22*r*(1-r),lag=phase-.63-(5.25-.30*lane)*u-.69*lane;
   double ripple=anim*sin(lag),turn=anim*cos(lag);
   double y=(-.22+.24*h)*sin(PI*u)+u*(.39*h+.59*ripple);
   double z=u*(.52*h+.27*turn)+.19*h*sin(PI*u);
   double x=-u*(3.34-.51*lane+.12*anim*cos(phase-.54));
   V mid=point(root,f,size*x,up,size*y,span,size*z);
   double width=size*(.148+.065*sin(PI*u))*(1-u*u)*(.99-.17*lane);
   double twist=.35+.31*turn+.12*h;
   V cross=up.mul(width*cos(twist)).add(span.mul(width*sin(twist)));
   V a=mid.add(cross),b=mid.sub(cross);
   int col=mix(0xffe891,0xf14b10,u*u);
   double light=alpha*(1-.84*u*u);
   if(i>0)quad(q,lastA,a,b,lastB,lastColor,col,0xe9410e,0xf55c12,last,light,light*.64,last*.64);
   lastA=a;lastB=b;last=light;lastColor=col;
  }
 }
 // Chest, throat and skull share their ring vertices. Keep the beak and crown separate in silhouette.
 private static final int[] BACK={0xfa6120,0xffae32,0xffe9a4,0xffae32};
 private static final int[] FACE={0xffb943,0xf56a18,0xffdf78,0xf56a18};
 static void join(List<Quad> q,V[] x,V[] y,int[] a,int[] b,double alpha){
  for(int i=0;i<x.length;i++){
   int j=(i+1)%x.length;
   quad(q,x[i],y[i],y[j],x[j],a[i],b[i],b[j],a[j],alpha,alpha,alpha,alpha);
  }
 }
 static V[] ring(V c,V span,V up,double radius,double height,boolean lite){
  if(lite)return new V[]{c.add(up.mul(height)),point(c,span,radius,up,-height*.65,O,0),point(c,span,-radius,up,-height*.65,O,0)};
  return new V[]{c.add(up.mul(height)),c.add(span.mul(radius)),c.sub(up.mul(height*.9)),c.sub(span.mul(radius))};
 }
 private static final int[] SUN_BACK={0xffe3a0,0xffbc57,0xf68b30,0xffc05b,0xf68b30,0xffbc57};
 private static final int[] SUN_NECK={0xffefb3,0xffae32,0xf56a18,0xffd17a,0xf56a18,0xffae32};
 private static final int[] SUN_BEAK={0xffdc77,0xff9d35,0xdc4a0c,0xffb94d,0xdc4a0c,0xff9d35};
 static V[] roundRing(V center,V span,V up,double width,double height){
  V[] r=new V[6];
  for(int i=0;i<6;i++){double a=2*PI*i/6;double y=cos(a);
   r[i]=point(center,span,width*sin(a),up,height*y*(y<0?1.10:0.92),O,0);}
  return r;
 }
 // In local space a cool wake follows the moving feather. No per-tick particle pools or entity scans.
 static void trail(List<Quad> q,V f,V span,V up,V view,double phase,double size,double t,double alpha,
                   int id,int sign,int motion){
  var batch=(SigilFx.Batch)q;
  Quad last=q.get(q.size()-1),before=q.get(q.size()-2);
  V tip=last.c().p(), root=before.d().p();
  boolean tail=id>=6;
  V origin=tip.lerp(root,tail?.62:.72);
  V along=norm(tip.sub(root),f.mul(-1));
  double anim=motion==0?0:motion==1?.45:1;
  double recoil=anim*cos(phase-(tail?4.8:1.65));
  V axis=norm(point(along.mul(.68),f,-.73,up,-.47*recoil,span,.12*sign),along);
  double stretch=(tail?3.08:2.48)*size*(.81+.19*anim+.09*sin(phase+id));
  V ray=view==null?span:view.sub(origin);

  // A nearly axial view should not reduce the plume to an edge-on strip.
  double len=ray.norm();
  if(len>.001){
   double dot=(axis.x()*ray.x()+axis.y()*ray.y()+axis.z()*ray.z())/len;
   if(Math.abs(dot)>.83)axis=norm(axis.sub(ray.mul((Math.abs(dot)-.83)*4.9*dot/len)).add(up.mul(.30*sign*(Math.abs(dot)-.83)/.17)),axis);
  }
  V width=norm(cross(axis,ray),up);
  V delta=width.mul(size*(tail?.73:.79));
  V start=origin.sub(axis.mul(stretch*.25)),end=start.add(axis.mul(stretch));
  int frame=motion==0?17+id:Math.min(63,(int)(t*(motion==1?30:52))+((id*7)%12));
  float opacity=(float)clamp(alpha*(tail?.98:.89),0,1);
  if(opacity>.018)batch.decals.add(new SigilFx.Tile(103+frame,start.add(delta),end.add(delta),end.sub(delta),start.sub(delta),0xffffff,opacity));
 }
 static void phoenix(List<Quad> q,V c,V f,V s,V view,double t,int motion,double growth,double alpha,int quality,boolean crowd){
  double anim=motion==0?0:motion==1?.5:1;
  double phase=PI*(3.38*t-.32+.17*ease((t-.16)/.45));
  double fold=anim*(1-ease((t-.07)/.27)+.72*ease((t-.61)/.34));
  double size=(.64+.4*growth)*(1-.23*ease((t-.68)/.30));
  double bank=.59+.21*anim*sin(phase-.87);
  V span=UP.mul(sin(bank)).sub(s.mul(cos(bank)));
  V up=s.mul(sin(bank)).add(UP.mul(cos(bank)));
  double pitch=anim*(.16*cos(PI*ease((t-.16)/.54))+.062*sin(phase-.52));
  boolean lite=quality!=0;
  V aft=local(c,f,s,-.57*size,(-.03-.48*pitch)*size,0);
  V breast=local(c,f,s,.29*size,(.045+.36*pitch)*size,0);
  V neck=local(c,f,s,.61*size,(.19+.74*pitch)*size,0);
  V head=local(c,f,s,.94*size,(.385+pitch)*size,0);
  V beak=local(c,f,s,1.23*size,(.275+1.12*pitch)*size,0);
  V[] chest,throat,skull;
  if(!lite&&!crowd){
   chest=roundRing(breast,span,up,.36*size,.375*size);
   throat=roundRing(neck,span,up,.157*size,.184*size);
   skull=roundRing(head,span,up,.19*size,.193*size);
   V[] rear={aft,aft,aft,aft,aft,aft};
   V[] nose={beak,beak,beak,beak,beak,beak};
   join(q,rear,chest,SUN_NECK,SUN_BACK,alpha);
   join(q,chest,throat,SUN_BACK,SUN_NECK,alpha);
   join(q,throat,skull,SUN_NECK,SUN_BACK,alpha);
   join(q,skull,nose,SUN_BACK,SUN_BEAK,alpha);
  }else{
  chest=ring(breast,span,up,.32*size,.365*size,lite);
  throat=ring(neck,span,up,.146*size,.175*size,lite);
  skull=ring(head,span,up,.175*size,.191*size,lite);
  V[] rear=lite?new V[]{aft,aft,aft}:new V[]{aft,aft,aft,aft};
  V[] nose=lite?new V[]{beak,beak,beak}:new V[]{beak,beak,beak,beak};
  if(!lite){
   V[] rump=ring(c.sub(f.mul(.21*size)),span,up,.234*size,.245*size,false);
   join(q,rear,rump,FACE,BACK,alpha);rear=rump;
  }
  join(q,rear,chest,BACK,BACK,alpha);
  join(q,chest,throat,BACK,FACE,alpha);
  join(q,throat,skull,FACE,BACK,alpha);
  join(q,skull,nose,BACK,FACE,alpha);
  }
  if(!lite){
   V plume=point(head,f,-.56*size,up,(.37+.09*anim*sin(phase-.57))*size,span,.05*size);
   quad(q,skull[0],plume,plume,neck.add(up.mul(.17*size)),0xffeda5,0xff7319,0xff7319,0xffb33e,alpha,alpha*.15,alpha*.15,alpha);
  }
  if(!lite&&!crowd)for(int side=1;side>=-1;side-=2){
   V eye=point(head,span,.177*side*size,up,.046*size,f,.015*size);
   V corner=point(eye,f,-.078*size,up,.046*size,span,-.026*side*size);
   V tip=point(eye,f,.067*size,up,-.01*size,span,-.018*side*size);
   quad(q,corner,eye.add(up.mul(.024*size)),tip,eye.sub(up.mul(.028*size)),0x8e2714,0x651609,0xffcd4e,0x4e130b,alpha,alpha,alpha,alpha);
  }
  for(int sign=1;sign>=-1;sign-=2){
   int first=sign>0?0:3;
   wing(q,c,f,span,up,size,phase,anim,fold,alpha,sign,0,lite?3:5);
   trail(q,f,span,up,view,phase,size,t,alpha,first,sign,motion);
   if(!lite){
    wing(q,c,f,span,up,size,phase,anim,fold,alpha,sign,1,3);
    trail(q,f,span,up,view,phase,size,t,alpha,first+1,sign,motion);
    wing(q,c,f,span,up,size,phase,anim,fold,alpha,sign,2,crowd?2:3);
    trail(q,f,span,up,view,phase,size,t,alpha,first+2,sign,motion);
   }
  }
  tail(q,aft,f,span,up,size,phase,anim,alpha,0,lite||crowd?4:5);
  trail(q,f,span,up,view,phase,size,t,alpha,6,1,motion);
  if(!lite){
   tail(q,aft,f,span,up,size,phase,anim,alpha,1,crowd?4:5);
   trail(q,f,span,up,view,phase,size,t,alpha,7,-1,motion);
  }
 }
 static void crystal(List<Quad> q,V base,double radius,double height,double angle,double tilt,double alpha,int sides,double burst){
  if(height<=.005||alpha<=.01)return;
  V[] a=new V[sides],b=new V[sides];
  V offset=xyz(cos(angle)*tilt*height,0,sin(angle)*tilt*height);
  V tip=base.add(offset).add(UP.mul(height));
  for(int i=0;i<sides;i++){double theta=angle+i*2*PI/sides;
   V rad=xyz(cos(theta)*radius,0,sin(theta)*radius);
   a[i]=base.add(rad.mul(.60)).add(UP.mul(.018));
   b[i]=base.add(rad).add(offset.mul(.68)).add(UP.mul(height*.69));
  }
  int[] colors={0x73c9ee,0xbeeefb,0x206d9e,0x459cc8,0x9addf6,0x387dab};
  for(int i=0;i<sides;i++){int j=(i+1)%sides;int col=colors[i%colors.length];
   face(q,a[i],a[j],b[j],b[i],mix(col,0x1a5276,.25),col,alpha*.91);
   tri(q,b[i],b[j],tip,mix(col,0xe4faff,.30),alpha*.98);
  }
 }
 static void frost(List<Quad> q,List<V> targets,double t,double alpha,int quality){
  double p=ease((t-.49)/.15),shatter=ease((t-.75)/.23);
  if(p<.02)return;
  V target=targets.get(0);
  int n=quality==0?(targets.size()>3?5:6):(targets.size()>5?2:targets.size()>3?3:4),sides=quality==0?4:3;
  for(int i=0;i<n;i++){
   double u=i/(double)n,a=.15+u*2*PI+.12*sin(3.7*i);double r=.55+.32*(i%3)/2.0;
   double onset=.49+.016*i;
   double rise=clamp((t-onset)/.145,0,1);
   double delay=1-Math.pow(1-rise,3);
   double split=ease((t-.695-.012*i)/.205);
   double height=(1.02+1.32*(i%3)/2.0+.14*cos(2.2*i))*delay*(1-.84*split);
   V base=target.add(xyz(cos(a)*r*(1+.12*split),0,sin(a)*r*(1+.12*split)));
   // Spike remains attached at its base until shattering; never replaces target location.
   crystal(q,base,(.17+.09*(i%3)/2.0)*(.45+.55*delay),height,a,.12+.32*(1-(i%3)/2.0),alpha*(1-.86*split),sides,split);
  }
  if(t<=.715&&((quality==0&&targets.size()<=2)||(quality==1&&targets.size()==1))){
   int seg=quality==0?8:4;double r=1.04*p;
   for(int j=0;j<seg;j++){double a=.2+2*PI*j/seg,b=.2+2*PI*(j+1)/seg;
    V a0=target.add(xyz((r-.025)*cos(a),.025,(r-.025)*sin(a))),a1=target.add(xyz((r+.025)*cos(a),.025,(r+.025)*sin(a)));
    V b0=target.add(xyz((r-.025)*cos(b),.025,(r-.025)*sin(b))),b1=target.add(xyz((r+.025)*cos(b),.025,(r+.025)*sin(b)));
    face(q,a0,b0,b1,a1,0xa9f2ff,0x5dc5e9,alpha*.74*(1-ease((t-.65)/.065)));
   }
  }
  // Individual splinters leave the crowns on short ballistic arcs after a confirmed hit.
  if(quality==0&&targets.size()<=2&&t>.715){
   for(int i=0;i<(targets.size()==1?6:4);i++){
    double a=.15+i*PI/3+.12*sin(3.7*i),age=clamp((t-.715-.01*i)/.21,0,1);
    double r=.65+.33*(i%3)/2.0+age*(.62+.19*(i%2));
    double y=.70+.51*(i%3)+age*(1.37-2.22*age);
    V shard=target.add(xyz(cos(a)*r,y,sin(a)*r));
    V d=xyz(.28*cos(a)*age,.23*(1-age),.28*sin(a)*age);
    V w=xyz(-.073*sin(a),.04*age,.073*cos(a));
    double bright=alpha*ease(age*6)*(1-age*age);
    tri(q,shard.sub(w),shard.add(w),shard.add(d),0xe4fcff,bright);
    tri(q,shard.sub(w),shard.add(w),shard.sub(d.mul(.73)),0x509fd8,bright*.88);
   }
  }
  // Secondary packet targets retain a small, separate ice shape rather than misplaced full clusters.
  for(int i=1;i<targets.size();i++){V base=targets.get(i);double lift=ease((t-.49-i*.009)/.15);if(lift<.02)continue;if(quality==0&&targets.size()<=3)crystal(q,base,.13,.75*lift,.8*i,.12,alpha*.82,3,0);else{V tip=base.add(UP.mul(.75*lift));V a=base.add(xyz(.12,.02,.09)),b=base.add(xyz(-.12,.02,.09)),c=base.add(xyz(0,.02,-.10));tri(q,a,b,tip,0x73c9ee,alpha*.85);tri(q,b,c,tip,0xbeeefb,alpha*.85);tri(q,c,a,tip,0x459cc8,alpha*.85);}}
 }
 static void impacts(List<Quad> q,List<V> targets,double t,int rgb,double alpha,int quality,int detail){
  double age=ease((t-.49)/.13)*(1-ease((t-.67)/.25));if(age<.025)return;
  if(quality==1)detail=1;
  for(V p:targets)for(int j=0;j<detail;j++){
   double a=2*PI*j/detail+.75;
   V b=p.add(xyz(.14*cos(a),.75,.14*sin(a))),e=p.add(xyz((.34+.35*age)*cos(a),.88+.46*age,(.34+.35*age)*sin(a)));
   V width=xyz(-.041*sin(a),.035,.041*cos(a)).mul(age);
   quad(q,b.sub(width),b.add(width),e,e,rgb,0xffffff,rgb,rgb,alpha*age*.68,alpha*age*.87,0,0);
  }
 }
 private HeroConcept(){}
}

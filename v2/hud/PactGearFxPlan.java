package vn.isekai;
import java.util.*;
/** Shared cosmetic geometry. All points are relative to cast origin; no target or damage authority. */
final class PactGearFxPlan{
 enum Motif{BLADE,HEAVY,THRUST,SCYTHE,BOW,SEAL,GUARD}
 record Point(double x,double y,double z,int color,float size){}
 record Sound(String id,float volume,float pitch){}
 static final int G=0,GUARD=1,NORMAL_SWING=2,NORMAL_LAUNCH=3,STAFF_SECONDARY=4;
 static boolean normalLaunch(int f){return PactGearCatalog.hasNormalLaunch(f);}
 static boolean normalMelee(int f){return PactGearCatalog.weapon(f)&&!normalLaunch(f)&&!PactGearVisualProfile.bow(f);}
 private static final java.util.regex.Pattern DIMENSION=java.util.regex.Pattern.compile("[a-z0-9_.-]+:[a-z0-9_/.-]+");
 static boolean dimension(String value){return value!=null&&value.length()<=128&&DIMENSION.matcher(value).matches();}
 record Cast(int kind,int actor,String dimension,int family,int grade,boolean charged,double x,double y,double z,double yaw,double dx,double dy,double dz){
  // Pure fixtures from the original geometry API retain a valid default world/actor.
  Cast(int family,int grade,boolean charged,double x,double y,double z,double yaw,double dx,double dy,double dz){this(G,0,"minecraft:overworld",family,grade,charged,x,y,z,yaw,dx,dy,dz);}
  boolean valid(){
   if(actor<0||!PactGearFxPlan.dimension(dimension)||!finite(x,y,z,yaw,dx,dy,dz)||Math.abs(x)>30_000_000||Math.abs(z)>30_000_000||Math.abs(y)>4096||Math.abs(yaw)>Math.PI+1e-6)return false;
   if(kind==GUARD)return family==12&&grade>=5&&grade<=12&&!charged&&dx==0&&dy==0&&dz==0;
   if(kind==NORMAL_SWING)return normalMelee(family)&&PactGearCatalog.valid(family,grade)&&!charged&&dx==0&&dy==0&&dz==0;
   if(kind==NORMAL_LAUNCH)return normalLaunch(family)&&PactGearCatalog.valid(family,grade)&&!charged&&Math.sqrt(dx*dx+dy*dy+dz*dz)<=PactGearCatalog.normalRange(family,grade)+3;
   if(kind==STAFF_SECONDARY)return PactStaffSpell.available(family,grade)&&!charged&&Math.sqrt(dx*dx+dy*dy+dz*dz)<=PactGearCatalog.normalRange(family,grade)+3;
   return kind==G&&PactGearCatalog.hasG(family,grade)&&Math.sqrt(dx*dx+dy*dy+dz*dz)<=PactGearCatalog.range(family,grade)+5&&(!charged||family==7||family==26);
  }
 } static List<Point> frame(Cast cast){
  if(!cast.valid())return List.of();
  if(cast.kind==GUARD)return guardPoints(cast);
  if(cast.kind==NORMAL_SWING)return sample(normalSwingSketch(cast.family,cast.grade,cast.yaw),cast.family,cast.grade,28);
  if(cast.kind==NORMAL_LAUNCH)return sample(normalLaunchSketch(cast),cast.family,cast.grade,32);
  if(cast.kind==STAFF_SECONDARY)return PactStaffFx.points(cast);
  var out=new ArrayList<>(cast(cast.family,cast.grade,cast.yaw,cast.dx,cast.dy,cast.dz));
  if(cast.charged){
   int n=cast.grade>=9?12:8;
   for(int i=0;i<n;i++){double t=i/(n-1.),a=i*2.39996323,r=cast.family==7?1.2*Math.sqrt(t):.35+t*1.1;
    out.add(new Point(cast.dx+r*Math.cos(a),cast.dy+(cast.family==7?2.6-2.2*t:.3+1.3*t),cast.dz+r*Math.sin(a),i%3==0?core(cast.family,cast.grade):accent(cast.family,cast.grade),.62f));}
  }
  return List.copyOf(out);
 }
 static Motif motif(int family){
  if(PactGearVisualProfile.bow(family))return Motif.BOW;
  if(PactGearVisualProfile.staff(family))return Motif.SEAL;
  return switch(family){case 4,11,26,28->Motif.HEAVY;case 5,29,33->Motif.THRUST;case 6,34->Motif.SCYTHE;case 12,13,14,15,16,43,44,45,46->Motif.GUARD;default->Motif.BLADE;};
 }
 static int allowance(int grade,int mode){
  int n=grade>=9?40:grade>=5?32:18;
  return mode<=0?n:mode==1?Math.max(12,n/2):Math.max(8,n/4);
 }
 static int heldPoints(int grade,int mode,boolean shield,boolean awakened){
  if(grade<5||grade>12)return 0;
  if(shield||mode>=2)return 1;
  int n=(grade>=9?3:2)+(awakened?1:0);return mode==1?Math.max(1,n/2):Math.min(4,n);
 }
 static int fairQuota(int available,int frames,int allowance){return available<=0||frames<=0||allowance<=0?0:Math.min(allowance,1+(available-1)/frames);}
 static float audioGain(int voices,boolean own){return own||voices<=1?1f:Math.max(.46f,1f/(float)Math.sqrt(voices));}
 static int budget(int mode){return mode<=0?112:mode==1?56:24;}
 static int densityIndex(int j,int count,int size){return count<=1?0:(int)Math.round(j*(size-1.)/(count-1));}
 static int accent(int family,int grade){return PactGearCatalog.signatureColor(family,grade);}
 static int core(int family,int grade){int c=accent(family,grade);return mix(c,0xfcffff,grade>=9?4:3,5);}
 static int mix(int a,int b,int w,int den){return (((a>>16&255)*(den-w)+(b>>16&255)*w)/den<<16)|(((a>>8&255)*(den-w)+(b>>8&255)*w)/den<<8)|((a&255)*(den-w)+(b&255)*w)/den;}
 static float thickness(int grade,double t){return (float)((grade>=9?.72:grade>=5?.55:.42)*(.35+.65*Math.sin(Math.PI*t)));}
 static List<Point> trail(int f,int g,double vx,double vy,double vz){
  if(PactGearVisualProfile.arrow(f,g)==null||!finite(vx,vy,vz))return List.of();
  double speed=Math.sqrt(vx*vx+vy*vy+vz*vz);if(speed<.17)return List.of();
  int n=g>=9?7:5;double len=Math.min(1.85,speed*.8);var out=new ArrayList<Point>(n);
  for(int i=0;i<n;i++){
   double t=i/(n-1.),d=t*len;float size=(float)((g>=9?.64:.49)*(.40+.6*(1-t)));
   out.add(new Point(-vx/speed*d,-vy/speed*d,-vz/speed*d,i==0||i==1?core(f,g):g>=9&&i==n-1?0xffdea2:accent(f,g),size));
  }
  return List.copyOf(out);
 }
 // Compact rarity sparkle around the actual item entity. No column, cycling
 // rainbow, large radius, or persistent renderer state; mode sets exact count.
 static List<Point> drop(int family,int grade,int mode,double phase){
  if(grade<5||grade>12||!finite(phase))return List.of();int n=mode<=0?6:mode==1?3:1;var out=new ArrayList<Point>();
  for(int i=0;i<n;i++){
   double a=phase+2*Math.PI*i/n,t=.5+.5*Math.sin(a*1.7+grade*.23),r=.18+.13*t;
   out.add(new Point(r*Math.cos(a),.10+.48*t,r*Math.sin(a),rareColor(family,grade,i),grade>=9?.56f:.44f));
  }
  return List.copyOf(out);
 }
 // One short near-character reward cue; the existing chat/bar notification is
 // independent and remains authoritative. No large scattered rainbow burst.
 static List<Point> reveal(int grade){
  if(grade<5||grade>12)return List.of();int n=grade>=10?12:grade>=8?10:8;var out=new ArrayList<Point>();
  for(int i=0;i<n;i++){double t=i/(n-1.),a=i*2.39996323,r=.38+.38*Math.sin(Math.PI*t);
   out.add(new Point(r*Math.cos(a),.30+.95*t,r*Math.sin(a),rareColor(0,grade,i),grade>=10?.78f:.6f));}
  return List.copyOf(out);
 }
 private static int rareColor(int family,int grade,int index){
  int rarity=PactGearCatalog.palette(grade).glow();int familyColor=family>=1&&family<=PactGearCatalog.FAMILIES?accent(family,grade):rarity;
  if(grade==12)familyColor=mix(familyColor,0xaeeeff,2,5);
  return switch(Math.floorMod(index,3)){case 0->0xffe2a2;case 1->mix(familyColor,0xf6ffff,3,5);default->mix(familyColor,rarity,1,3);};
 }
 static boolean finite(double... values){for(double v:values)if(!Double.isFinite(v))return false;return true;}
 static List<Point> ordinary(int f,int g,double yaw,boolean magic){
  if(!PactGearCatalog.weapon(f)||g<5||g>12||!finite(yaw))return List.of();
  if(magic||motif(f)==Motif.SEAL)return seal(f,g,0,0,0,yaw,false);
  return sweep(f,g,yaw,false);
 }
 static List<Point> hitSparks(int f,int g,double yaw){
  if(!PactGearCatalog.weapon(f)||!PactGearCatalog.valid(f,g)||!finite(yaw))return List.of();
  int n=g>=9?8:g>=5?6:4;var out=new ArrayList<Point>(n+1);
  out.add(new Point(0,1.05,0,0xffe7a2,.30f));
  for(int i=0;i<n;i++){double a=yaw+i*2.3999632297,r=.13+.24*(i+1)/(double)n;
   out.add(new Point(Math.cos(a)*r,1.05+.35*Math.sin(a*1.7),Math.sin(a)*r,i%3==0?0xffdda0:core(f,g),.24f));}
  return List.copyOf(out);
 }
 static List<Point> sweep(int f,int g,double yaw,boolean major){
  var m=motif(f);int n=g>=9?18:g>=5?14:10;
  double r=(major?2.0:1.2)+(g-1)*.075,ang=m==Motif.HEAVY?2.35:m==Motif.SCYTHE?2.7:m==Motif.THRUST?.72:1.95;
  double lift=m==Motif.THRUST?.36:major?1.05:.70;var out=new ArrayList<Point>();
  for(int i=0;i<n;i++){
   double t=i/(n-1.),a=yaw+(t-.5)*ang,curve=Math.sin(Math.PI*t),rad=r*(.84+.16*curve),y=1.28+lift*(t-.5)+.18*curve;
   float s=thickness(g,t);
   out.add(new Point(rad*Math.cos(a),y,rad*Math.sin(a),core(f,g),s));
   // Inner translucent-looking taper: tips coincide, centre has the widest span.
   if(g>=5&&i%2==0){double inner=rad-.21*curve;out.add(new Point(inner*Math.cos(a),y-.20*curve,inner*Math.sin(a),accent(f,g),s*.78f));}
  }
  return List.copyOf(out);
 }
 static List<Point> seal(int f,int g,double x,double y,double z,double yaw,boolean major){
  int n=g>=9?20:16;double r=major?1.28:.76;var out=new ArrayList<Point>();
  // Vertical forward-facing magic circle, a narrow line plus sparse cardinal runes.
  for(int i=0;i<n;i++){
   double a=2*Math.PI*i/n,side=r*Math.cos(a),up=r*Math.sin(a);
   out.add(new Point(x-Math.sin(yaw)*side,y+1.1+up,z+Math.cos(yaw)*side,i%4==0?core(f,g):accent(f,g),i%4==0?.62f:.38f));
   if(i%(n/4)==0){double side2=side*.74,up2=up*.74;out.add(new Point(x-Math.sin(yaw)*side2,y+1.1+up2,z+Math.cos(yaw)*side2,core(f,g),.36f));}
  }
  out.add(new Point(x,y+1.1,z,core(f,g),.66f));return List.copyOf(out);
 }
 static List<Point> beam(int f,int g,double dx,double dy,double dz){
  int n=g>=9?26:20;var out=new ArrayList<Point>();double length=Math.sqrt(dx*dx+dy*dy+dz*dz);if(length<1e-5)return List.of(new Point(0,1.1,0,core(f,g),.5f));
  for(int i=0;i<n;i++){
   double t=i/(n-1.);float size=(float)((g>=9?.64:.5)*(.4+.6*Math.sin(Math.PI*t*.8)));
   out.add(new Point(dx*t,1.1+dy*t,dz*t,i%4==0||i==n-1?core(f,g):accent(f,g),size));
  }
  return List.copyOf(out);
 }
 // Sketch paths are shared by particles AND ribbons. Curves describe visual identity,
 // never target selection, projectile collision or any gameplay authority.
 private record V(double x,double y,double z){
  V add(V p){return new V(x+p.x,y+p.y,z+p.z);}
  V mul(double n){return new V(x*n,y*n,z*n);}
  V sub(V p){return add(p.mul(-1));}
  V cross(V p){return new V(y*p.z-z*p.y,z*p.x-x*p.z,x*p.y-y*p.x);}
  double len(){return Math.sqrt(x*x+y*y+z*z);}
  V unit(){double n=len();return n>1e-8?mul(1/n):new V(0,1,0);}
 }
 private record Stroke(List<V> path,double width,boolean closed,boolean accent){}
 private static final V UP=new V(0,1,0);
 private static V forward(double yaw){return new V(Math.cos(yaw),0,Math.sin(yaw));}
 private static V side(double yaw){return new V(-Math.sin(yaw),0,Math.cos(yaw));}
 private static Stroke curve(int n,double width,boolean closed,boolean accent,java.util.function.DoubleFunction<V> shape){
  var path=new ArrayList<V>(n+1);for(int i=0;i<=n;i++)path.add(shape.apply(i/(double)n));
  return new Stroke(List.copyOf(path),width,closed,accent);
 }
 private static V lerp(V a,V b,double t){return a.mul(1-t).add(b.mul(t));}
 private static V at(Stroke s,double t){
  double v=Math.max(0,Math.min(1,t))*(s.path.size()-1);int i=Math.min(s.path.size()-2,(int)v);return lerp(s.path.get(i),s.path.get(i+1),v-i);
 }
 private static int portions(int k,int total,int size){return total/size+(k<total%size?1:0);}
 private static List<Point> sample(List<Stroke> paths,int f,int g,int limit){
  if(paths.isEmpty())return List.of();var out=new ArrayList<Point>();
  for(int k=0;k<paths.size();k++){var s=paths.get(k);int n=Math.max(2,portions(k,limit,paths.size()));
   for(int i=0;i<n;i++){double t=i/(double)(n-1);V v=at(s,t);float size=(float)Math.min(.74,Math.max(.18,thickness(g,t)*(s.accent?.74:1)));
    out.add(new Point(v.x,v.y,v.z,s.accent?accent(f,g):i%4==2?accent(f,g):core(f,g),size));}
  }
  return List.copyOf(out);
 }
 private static List<Quad> mesh(List<Stroke> paths,int f,int g,int mode,int limit){
  if(paths.isEmpty()||mode>=2)return List.of();var out=new ArrayList<Quad>();
  for(int k=0;k<paths.size();k++){var s=paths.get(k);int n=Math.max(2,portions(k,mode==0?limit:limit/2,paths.size()));
   Vertex oldOuter=null,oldInner=null;V priorNormal=null;
   for(int i=0;i<=n;i++){double t=i/(double)n;V p=at(s,t),tan=at(s,Math.min(1,t+.025)).sub(at(s,Math.max(0,t-.025))).unit();
    // Consistent strip orientation; vertical/near-degenerate tangent has a safe fallback.
    V normal=tan.cross(UP);if(normal.len()<.22)normal=tan.cross(new V(1,0,0));
    if(normal.len()<.05)normal=tan.cross(new V(0,0,1));normal=normal.unit().add(UP.mul(.37)).unit();
    if(priorNormal!=null&&normal.x*priorNormal.x+normal.y*priorNormal.y+normal.z*priorNormal.z<0)normal=normal.mul(-1);priorNormal=normal;
    double envelope=s.closed?.80:Math.max(.12,Math.sin(Math.PI*t)),w=s.width*(.76+.025*g)*envelope;
    V a=p.add(normal.mul(w*.38)),b=p.sub(normal.mul(w*.62));
    float alpha=(float)((s.accent?.68:.94)*envelope),tail=(float)(alpha*.28);
    var outer=new Vertex(a.x,a.y,a.z,s.accent?accent(f,g):core(f,g),alpha);
    var inner=new Vertex(b.x,b.y,b.z,accent(f,g),tail);
    if(i>0)out.add(new Quad(oldOuter,outer,inner,oldInner));oldOuter=outer;oldInner=inner;
   }
  }
  return List.copyOf(out);
 }
 /** Horizontal/diagonal scything stroke, with independently chosen rise and rhythm. */
 private static Stroke arc(V anchor,double yaw,double radius,double span,double rise,double wave,double lift,double width,boolean accent){
  return curve(32,width,false,accent,t->{double a=yaw+(t-.5)*span,r=radius*(.84+.16*Math.sin(Math.PI*t)+wave*Math.sin(2*Math.PI*t));
   return anchor.add(new V(r*Math.cos(a),lift+rise*(t-.5)+.16*Math.sin(Math.PI*t),r*Math.sin(a)));});
 }
 private static Stroke thrust(V anchor,double yaw,double range,double width,boolean accent,double sideOffset){
  return curve(20,width,false,accent,t->anchor.add(forward(yaw).mul(.55+t*range)).add(side(yaw).mul(sideOffset*Math.sin(Math.PI*t))).add(UP.mul(1.12+.15*Math.sin(Math.PI*t))));
 }
 private static List<Stroke> arcs(int f,int g,double yaw,V at,double scale){
  double r=(2.0+(g-1)*.075)*scale,w=(g>=9?.38:.28)*scale;var out=new ArrayList<Stroke>();
  // Actual topology and motion differ by armament. No two classic G melee
  // families reduce to identical crescent geometry with a color swap.
  switch(f){
   case 1->{out.add(arc(at,yaw,r,2.0,1.08,.0,1.16,w,false));out.add(arc(at,yaw+.18,r*.75,1.30,.64,.0,.83,w*.45,true));}
   case 2->{out.add(arc(at,yaw,r*.72,1.35,.20,.0,1.28,w,false));out.add(arc(at,yaw+.46,r*.57,1.10,-.55,.03,1.43,w*.47,true));}
   case 3->{out.add(thrust(at,yaw,r*1.35,w*.54,false,0));out.add(thrust(at,yaw+.12,r*.78,w*.36,true,.24));}
   case 4,11->{out.add(arc(at,yaw,r,2.58,-.95,.10,1.13,w*1.18,false));out.add(arc(at,yaw,r*.86,2.92,.02,.0,.34,w*.59,true));}
   case 5->{out.add(thrust(at,yaw,r*1.28,w*.64,false,.06));out.add(thrust(at,yaw-.17,r*.80,w*.40,true,.25));}
   case 6->{out.add(arc(at,yaw,r,2.95,.88,.14,1.08,w,false));out.add(arc(at,yaw+.35,r*.82,2.15,-.76,-.08,1.36,w*.53,true));}
   case 10->{out.add(arc(at,yaw,r*.86,1.75,.73,.01,1.24,w,false));}
   case 26->{out.add(arc(at,yaw,r*1.08,2.35,1.64,.10,1.28,w*1.19,false));out.add(arc(at,yaw+.27,r*.76,1.82,1.23,-.07,.80,w*.67,true));}
   case 27->{out.add(arc(at,yaw,r*.90,1.96,1.30,.19,1.18,w,false));out.add(arc(at,yaw-.24,r*.63,1.31,.76,.09,1.53,w*.48,true));}
   case 28->{out.add(arc(at,yaw,r*1.12,2.68,-1.34,.03,1.26,w*1.28,false));out.add(arc(at,yaw,r*.96,2.78,-.20,.06,.26,w*.64,true));}
   case 29->{out.add(thrust(at,yaw,r*1.4,w*.77,false,0));out.add(arc(at.add(forward(yaw).mul(r*.63)),yaw,r*.52,1.82,.94,.06,1.24,w*.64,true));}
   case 30->{out.add(arc(at,yaw,r*1.02,2.28,1.47,.05,1.26,w,false));out.add(arc(at,yaw-.25,r*.76,1.92,-.62,.17,1.06,w*.50,true));}
   case 31->{out.add(arc(at,yaw-.56,r*.81,1.70,1.10,.05,1.10,w*.78,false));out.add(arc(at,yaw+.56,r*.81,1.70,-1.10,-.05,1.10,w*.78,true));}
   case 32->{out.add(arc(at,yaw-.30,r*.76,1.74,.76,.08,1.18,w*.76,false));out.add(arc(at,yaw+.30,r*.76,1.74,-.76,-.08,1.18,w*.76,true));}
   case 33->{out.add(thrust(at,yaw-.26,r*1.16,w*.56,false,.22));out.add(thrust(at,yaw+.26,r*1.08,w*.46,true,-.22));}
   case 38->{out.add(arc(at,yaw,r,3.22,.28,.0,1.25,w,false));out.add(arc(at,yaw,r*.72,2.50,-.20,.0,1.65,w*.46,true));}
   case 39->{out.add(arc(at,yaw-.40,r*.95,1.82,.7,.10,1.17,w,false));out.add(arc(at,yaw+.34,r*.66,1.95,-1.03,.07,1.22,w*.52,true));}
   default->{out.add(arc(at,yaw,r,1.95,.92,.0,1.24,w,false));out.add(arc(at,yaw+.15,r*.74,1.42,.63,.04,1.1,w*.44,true));}
  }
  return List.copyOf(out);
 }
 private static double beamWave(int f,double t){
  return switch(f){
   case 3->.09*Math.sin(t*Math.PI*3);case 39->.19*Math.sin(t*Math.PI*5);case 5->.20*Math.sin(t*Math.PI*4);case 29->.27*Math.sin(t*Math.PI*2);
   case 7->0;case 42->.24*Math.sin(t*Math.PI);case 18->.08*Math.sin(t*Math.PI*2);
   case 35->.16*Math.sin(t*Math.PI*6);case 36,41->.30*Math.sin(t*Math.PI*7);
   case 37->.24*Math.sin(t*Math.PI*3);case 34->.16*Math.sin(t*Math.PI*2);
   case 40->.32*Math.sin(t*Math.PI*3);case 8->.17*Math.sin(t*Math.PI*4);case 9->.19*Math.sin(t*Math.PI*2);case 19->.23*Math.sin(t*Math.PI*5);default->.10*Math.sin(t*Math.PI*2);
  }*Math.sin(Math.PI*t);
 }
 private static List<Stroke> beamSketch(int f,int g,double yaw,V start,V end,boolean major){
  V v=end.sub(start);double n=v.len();if(n<1e-7)return List.of(curve(8,.05,false,false,t->start.add(side(yaw).mul(.1*t))));
  double w=(major?.09:.06)*(g>=9?1.16:1),strength=major?1:.65;
  var out=new ArrayList<Stroke>();
  // The centerline terminates at the authoritative endpoint. Side patterns
  // narrow to that same endpoint, do not imply another projectile or target.
  if(f==42)out.add(curve(24,w*.55,false,true,t->lerp(start,end,t).add(side(yaw).mul(-.25*Math.sin(Math.PI*t))).add(UP.mul(.1*Math.sin(Math.PI*t)))));
  if(f==3||f==18||f==39||f==5||f==29||f==35||f==36||f==37||f==40||f==41||f==42||normalLaunch(f)){
   out.add(curve(32,w*.68,false,true,t->lerp(start,end,t).add(side(yaw).mul(beamWave(f,t)*strength)).add(UP.mul(Math.sin(Math.PI*t)*(f==40?.33:.10)*strength))));
  }
  out.add(curve(32,w,false,false,t->lerp(start,end,t)));
  return List.copyOf(out);
 }
 private static Stroke sigil(V c,double yaw,double radius,boolean horizontal,double width,int type,boolean accent){
  return curve(40,width,true,accent,t->{double a=2*Math.PI*t,r=radius;
   // angular corners/petals give the shape rather than a generic circle.
   r*=switch(type){case 0->1;case 1->.77+.23*Math.cos(a*6);case 2->.81+.19*Math.cos(a*5);case 3->.76+.24*Math.cos(a*3);case 4->.71+.29*Math.cos(a*4);case 5->.80+.20*Math.cos(a*8);case 6->.84+.16*Math.cos(a*7);default->.88+.12*Math.cos(a*5+.8);};
   return c.add(horizontal?forward(yaw).mul(r*Math.sin(a)).add(side(yaw).mul(r*Math.cos(a))):side(yaw).mul(r*Math.cos(a)).add(UP.mul(r*Math.sin(a))));});
 }
 private static Stroke emblem(V c,double yaw,double radius,boolean horizontal,double width,int vertices,int jump,boolean accent){
  return curve(vertices*2,width,true,accent,t->{double k=t*vertices,k0=Math.floor(k),u=k-k0,a=2*Math.PI*jump*k0/vertices,b=2*Math.PI*jump*(k0+1)/vertices;
   var va=new V(radius*Math.cos(a),radius*Math.sin(a),0);var vb=new V(radius*Math.cos(b),radius*Math.sin(b),0);var v=lerp(va,vb,u);
   return c.add(side(yaw).mul(v.x)).add((horizontal?forward(yaw):UP).mul(v.y));});
 }
 private static List<Stroke> sealSketch(int f,int g,double yaw,V anchor,double r){
  double w=.12*(g>=9?1.15:1);var out=new ArrayList<Stroke>();
  switch(f){
   case 4,11,28->{out.add(sigil(anchor,yaw,r,true,w,4,false));out.add(emblem(anchor,yaw,r*.78,true,w*.7,4,1,true));}
   case 8,35->{out.add(sigil(anchor,yaw,r,false,w,1,false));out.add(emblem(anchor,yaw,r*.83,false,w*.65,6,2,true));}
   case 9->{out.add(sigil(anchor,yaw,r,false,w,3,false));out.add(sigil(anchor,yaw,r*.56,false,w*.55,2,true));}
   case 19->{out.add(sigil(anchor,yaw,r,false,w,2,false));out.add(emblem(anchor,yaw,r*.82,false,w*.65,5,2,true));}
   case 33->{out.add(emblem(anchor,yaw,r,false,w,4,1,false));out.add(emblem(anchor,yaw+.785,r*.77,false,w*.63,4,1,true));}
   case 34->{out.add(sigil(anchor,yaw,r,true,w,0,false));out.add(emblem(anchor,yaw,r*.81,true,w*.64,8,3,true));}
   case 36,41->{out.add(sigil(anchor,yaw,r,false,w,5,false));out.add(emblem(anchor,yaw,r*.78,false,w*.75,4,1,true));}
   case 37->{out.add(sigil(anchor,yaw,r,false,w,6,false));out.add(emblem(anchor,yaw,r*.69,false,w*.64,7,3,true));}
   case 40->{out.add(sigil(anchor,yaw,r,false,w,7,false));out.add(emblem(anchor,yaw,r*.85,false,w*.7,3,1,true));out.add(sigil(anchor.add(UP.mul(.45)),yaw,r*.54,false,w*.5,3,true));}
   case 42->{out.add(emblem(anchor,yaw,r,false,w,4,1,false));out.add(emblem(anchor,yaw,r*.68,false,w*.65,4,1,true));}
   default->{out.add(sigil(anchor,yaw,r,false,w,0,false));out.add(emblem(anchor,yaw,r*.76,false,w*.63,5,2,true));}
  }
  return List.copyOf(out);
 }
 private static List<Stroke> normalSwingSketch(int f,int g,double yaw){return arcs(f,g,yaw,new V(0,0,0),.58);}
 private static List<Stroke> normalLaunchSketch(Cast c){
  V end=new V(c.dx,c.dy,c.dz),start=new V(0,1.24,0);var out=new ArrayList<>(beamSketch(c.family,c.grade,c.yaw,start,end,false));
  // Small orb/disc at the real end of the spell. No distant secondary target.
  double r=.28+c.grade*.013;out.add(sigil(end,c.yaw,r,c.family==34,.07,c.family==34?0:c.family==8?1:c.family==40?3:2,true));
  return List.copyOf(out);
 }
 /** Client-only travel time/head for an ordinary launched cue. The server ray
  * has already resolved its endpoint, so this animation cannot deal or delay damage. */
 static int flightTicks(Cast c){
  if(c==null||c.kind!=NORMAL_LAUNCH||!c.valid())return 0;
  return Math.max(3,Math.min(6,(int)Math.ceil(Math.sqrt(c.dx*c.dx+(c.dy-1.24)*(c.dy-1.24)+c.dz*c.dz)/3)));
 }
 static List<Point> flightHead(Cast c,double age,int density){
  int life=flightTicks(c);if(life==0||!Double.isFinite(age)||age<0||age>life)return List.of();
  double t=age/life;V start=new V(0,1.24,0),end=new V(c.dx,c.dy,c.dz),head=lerp(start,end,t),axis=end.sub(start).unit();
  V across=side(c.yaw),up=axis.cross(across).unit();double r=.13+.014*c.grade;
  var out=new ArrayList<Point>();
  out.add(new Point(head.x,head.y,head.z,core(c.family,c.grade),c.grade>=9?.70f:.48f));
  int ring=density<=0?6:density==1?4:2;
  for(int i=0;i<ring;i++){double a=2*Math.PI*i/ring+(c.family==34?age*.8:age*.25),radius=r;
   if(c.family==8)radius*=i%2==0?1.35:.78; // icy faceted shard
   else if(c.family==40)radius*=1+.25*Math.sin(a*2+age); // curling fire orb
   else if(c.family==41)radius*=i%2==0?1.30:.65; // storm sparks
   V v=head.add(across.mul(radius*Math.cos(a))).add(up.mul(radius*Math.sin(a)));
   out.add(new Point(v.x,v.y,v.z,i%2==0?core(c.family,c.grade):accent(c.family,c.grade),c.family==34?.38f:.34f));}
  if(t>0){
   double d=Math.min(.45,end.sub(start).len()*t);V tail=head.sub(axis.mul(d));
   out.add(new Point(tail.x,tail.y,tail.z,accent(c.family,c.grade),.29f));
  }
  return List.copyOf(out);
 }
 private static List<Stroke> gSketch(int f,int g,double yaw,double dx,double dy,double dz){
  var active=PactGearCatalog.active(f,g);if(active==null)return List.of();
  V origin=new V(0,0,0),start=new V(0,1.1,0),end=new V(dx,dy+1.1,dz);
  double radius=1.16+.018*g;
  return switch(active.shape()){
   case ARC->arcs(f,g,yaw,origin,1);
   case FOCUS,LINE->{
    if(f==10||f==28||f==30)yield arcs(f,g,yaw,new V(dx,dy,dz),.55);
    var lines=new ArrayList<>(beamSketch(f,g,yaw,start,end,true));
    if(f==19)lines.add(emblem(new V(dx,dy+.12,dz),yaw,1.2,true,.095,5,2,true));
    if(f==37)lines.add(emblem(end,yaw,.52,false,.06,7,3,true));
    yield List.copyOf(lines);
   }
   case RING->{
    // Real self-centered field: no false target-facing seal. Snow, frost lock
    // and generic ritual have separate horizontal sigil geometry.
    V c=f==8?new V(dx,dy+.22,dz):UP.mul(.22);var out=new ArrayList<Stroke>();
    double r=f==8?PactStaffSpell.ultimate(f).radius():Math.min(3.0,PactGearCatalog.range(f,g)*.43);
    if(f==31){out.add(arc(c,yaw,r,3.2,.64,.05,.75,.15,false));out.add(arc(c,yaw+Math.PI,r*.84,3.2,-.64,-.05,.75,.10,true));}
    else if(f==4){out.add(sigil(c,yaw,r,true,.19,4,false));out.add(emblem(c.add(UP.mul(.12)),yaw,r*.65,true,.08,6,1,true));}
    else{out.add(sigil(c,yaw,r,true,.12,f==8?1:f==33?4:2,false));out.add(emblem(c.add(UP.mul(.12)),yaw,r*.72,true,.08,f==8?6:f==33?4:5,f==8||f==19?2:1,true));}
    yield List.copyOf(out);
   }
   case BURST->{var out=new ArrayList<>(beamSketch(f,g,yaw,start,end,true));out.addAll(sealSketch(f,g,yaw,end,radius*PactGearCatalog.castCluster(f)/3.0));yield List.copyOf(out);}
   default->List.of();
  };
 }
 static List<Point> cast(int f,int g,double yaw,double dx,double dy,double dz){
  var active=PactGearCatalog.active(f,g);if(active==null||!finite(yaw,dx,dy,dz)||Math.sqrt(dx*dx+dy*dy+dz*dz)>PactGearCatalog.range(f,g)+5)return List.of();
  if(active.shape()==PactGearCatalog.Shape.FOCUS&&PactGearCatalog.hits(f,g)>1&&f!=30)return lockedCuts(f,g,yaw,dx,dy,dz);
  return sample(gSketch(f,g,yaw,dx,dy,dz),f,g,48);
 }
 // Actual multi-hit melee FOCUS is not a projectile. Center each short cut
 // on the server-selected target; the dual blades cross two smaller crescents.
 private static List<Point> lockedCuts(int f,int g,double yaw,double dx,double dy,double dz){
  double aim=Math.hypot(dx,dz)>.05?Math.atan2(dz,dx):yaw;boolean dual=f==32;int cuts=dual?2:1;var out=new ArrayList<Point>();
  for(int k=0;k<cuts;k++){var points=sweep(f,g,aim+(dual?(k==0?-.52:.52):0),true);int count=dual?Math.min(18,points.size()):points.size();
   for(int i=0;i<count;i++){var p=points.get(densityIndex(i,count,points.size()));double h=k==1?2.56-p.y:p.y;
    out.add(new Point(dx+p.x*.58,dy+.12+h*.75,dz+p.z*.58,p.color,k==1?p.size*.82f:p.size));}
  }
  return List.copyOf(out);
 }
 // A short separate accent for a real ordinary impact or passive proc.
 // The actual projectile trail and compact attack scene are not repeated.
 static List<Point> trace(int f,int g,boolean proc,double phase){
  if(!PactGearCatalog.valid(f,g)||g<5||g>12||!finite(phase))return List.of();
  int n=(proc?5:3)+(g>=9?1:0)+(proc&&g==12?1:0);var points=new ArrayList<Point>(n);
  double radius=proc?.56:.30;
  for(int i=0;i<n;i++){
   double t=i/(double)Math.max(1,n-1),a=phase+i*2.399963229728653,r=radius*(.65+.35*Math.sin(Math.PI*t));
   int c=i==0?core(f,g):proc&&i%3==0?0xffdf9a:accent(f,g);
   points.add(new Point(r*Math.cos(a),.62+.45*t,r*Math.sin(a),c,proc?.52f:.36f));
  }
  return List.copyOf(points);
 }
 static final List<String> SOUND_IDS=List.of("gear_crossbow","gear_bow","gear_flame","gear_storm","gear_arcane","gear_frost","gear_heavy","gear_thrust","gear_blade","gear_guard","gear_scythe","gear_dual");
 static Sound sound(int f,int g,boolean active){
  String id;float pitch;switch(motif(f)){
   case BOW->{id=f==42?"gear_crossbow":"gear_bow";pitch=f==36?1.28f:f==37?.78f:1.12f;}
   case SEAL->{id=f==40?"gear_flame":f==41?"gear_storm":f==9?"gear_arcane":"gear_frost";pitch=1.12f;}
   case HEAVY->{id="gear_heavy";pitch=f==26?.76f:1.0f;}
   case THRUST->{id=f==33?"gear_dual":"gear_thrust";pitch=1.15f;}
   case SCYTHE->{id="gear_scythe";pitch=.94f;}
   case GUARD->{id="gear_guard";pitch=1;}
   default->{id=f==31||f==32?"gear_dual":"gear_blade";pitch=1.05f;}
  }
  if(active&&PactGearCatalog.hasG(f,g)){
   // Only existing registered game audio. Motif, pitch and intensity
   // are independent for the skill itself, not just its rarity palette.
   switch(f){
    case 1->{id="gear_blade";pitch=1.23f;}
    case 2->{id="gear_dual";pitch=.94f;}
    case 5->{id="gear_thrust";pitch=1.34f;}
    case 7->{id="gear_bow";pitch=1.17f;}
    case 8->{id="gear_frost";pitch=.76f;}
    case 9->{id="gear_arcane";pitch=.69f;}
    case 19->{id="gear_arcane";pitch=1.16f;}
    case 26->{id="gear_heavy";pitch=.64f;}
    case 29->{id="gear_thrust";pitch=.91f;}
    case 32->{id="gear_dual";pitch=1.42f;}
    case 33->{id="gear_frost";pitch=1.24f;}
    case 34->{id="gear_scythe";pitch=1.16f;}
    case 36->{id="gear_storm";pitch=1.35f;}
    case 38->{id="gear_blade";pitch=.76f;}
    case 40->{id="gear_flame";pitch=.88f;}
    case 41->{id="gear_storm";pitch=.87f;}
    case 42->{id="gear_crossbow";pitch=.83f;}
   }
  }
  return new Sound(id,f==12?.30f:active?.52f:.23f,Math.max(.6f,Math.min(1.5f,pitch+(f%4-1)*.045f+(g-5)*.012f)));
 }
 record Vertex(double x,double y,double z,int color,float alpha){}
 record Quad(Vertex a,Vertex b,Vertex c,Vertex d){}
 static List<Quad> ribbon(Cast c,int mode){
  if(!c.valid()||mode>=2)return List.of();if(c.kind==GUARD)return guardRibbon(c,mode);
  if(c.kind==NORMAL_SWING)return mesh(normalSwingSketch(c.family,c.grade,c.yaw),c.family,c.grade,mode,16);
  if(c.kind==NORMAL_LAUNCH)return mesh(normalLaunchSketch(c),c.family,c.grade,mode,20);
  var a=PactGearCatalog.active(c.family,c.grade);
  if(a.shape()==PactGearCatalog.Shape.FOCUS&&PactGearCatalog.hits(c.family,c.grade)>1&&c.family!=30)return lockedRibbon(c,mode);
  return mesh(gSketch(c.family,c.grade,c.yaw,c.dx,c.dy,c.dz),c.family,c.grade,mode,32);
 }
 private static Point guardPoint(Cast c,double t,double radius){double a=(t-.5)*Math.PI*.94,side=Math.sin(a)*radius,up=Math.cos(a)*radius*.72;
  double forward=.92+.16*Math.cos(a);return new Point(Math.cos(c.yaw)*forward-Math.sin(c.yaw)*side,.75+up,Math.sin(c.yaw)*forward+Math.cos(c.yaw)*side,core(12,c.grade),.43f);}
 private static List<Point> guardPoints(Cast c){var out=new ArrayList<Point>();int n=c.grade>=9?12:8;for(int i=0;i<n;i++)out.add(guardPoint(c,i/(n-1.),.73));return List.copyOf(out);}
 private static List<Quad> guardRibbon(Cast c,int mode){int n=mode==0?12:6;var out=new ArrayList<Quad>();
  for(int i=0;i<n;i++){double t=i/(double)n,u=(i+1)/(double)n;Point a=guardPoint(c,t,.73),b=guardPoint(c,u,.73),d=guardPoint(c,t,.63),e=guardPoint(c,u,.63);
   out.add(new Quad(new Vertex(a.x,a.y,a.z,a.color,.68f),new Vertex(b.x,b.y,b.z,b.color,.68f),new Vertex(e.x,e.y,e.z,accent(12,c.grade),.20f),new Vertex(d.x,d.y,d.z,accent(12,c.grade),.20f)));}
  return List.copyOf(out);
 }
 /** A normal magic impact is a smaller actual hit-centred seal, not an
  * invented G cast. Remains cosmetic and within the original 0.76 radius. */
 static List<Quad> ordinaryRibbon(int f,int g,double yaw,boolean magic,int mode){
  if(!magic&&motif(f)!=Motif.SEAL)return sweepRibbon(f,g,yaw,false,mode);
  if(mode>=2||g<5||g>12||!PactGearCatalog.weapon(f)||!finite(yaw))return List.of();
  int n=mode==0?16:8;double r=.76;int core=core(f,g),edge=accent(f,g);
  var out=new ArrayList<Quad>();
  for(int i=0;i<n;i++){
   double a=2*Math.PI*i/n,b=2*Math.PI*(i+1)/n;
   out.add(new Quad(circle(0,1.1,0,yaw,r,a,core,.80f),circle(0,1.1,0,yaw,r,b,core,.80f),circle(0,1.1,0,yaw,r-.065,b,edge,.48f),circle(0,1.1,0,yaw,r-.065,a,edge,.48f)));
  }
  for(int i=0;i<4;i++){
   double a=i*Math.PI*.5,b=a+Math.PI*.5;
   out.add(new Quad(circle(0,1.1,0,yaw,.52,a,core,.76f),circle(0,1.1,0,yaw,.52,b,core,.76f),circle(0,1.1,0,yaw,.48,b,edge,.30f),circle(0,1.1,0,yaw,.48,a,edge,.30f)));
  }
  return List.copyOf(out);
 }
 static List<Quad> sweepRibbon(int family,int grade,double yaw,boolean major,int mode){
  if(mode>=2||grade<5||grade>12||!PactGearCatalog.weapon(family)||!finite(yaw))return List.of();
  return sweepRibbonSegments(family,grade,yaw,major,mode==0?24:12);
 }
 private static List<Quad> lockedRibbon(Cast c,int mode){
  boolean dual=c.family==32;int cuts=dual?2:1,segments=(mode==0?24:12)/cuts;double aim=Math.hypot(c.dx,c.dz)>.05?Math.atan2(c.dz,c.dx):c.yaw;var out=new ArrayList<Quad>();
  for(int k=0;k<cuts;k++){boolean reverse=k==1;for(var q:sweepRibbonSegments(c.family,c.grade,aim+(dual?(reverse?.52:-.52):0),true,segments))
   out.add(new Quad(lockedVertex(c,q.a,reverse),lockedVertex(c,q.b,reverse),lockedVertex(c,q.c,reverse),lockedVertex(c,q.d,reverse)));}
  return List.copyOf(out);
 }
 private static Vertex lockedVertex(Cast c,Vertex v,boolean reverse){double h=reverse?2.56-v.y:v.y;return new Vertex(c.dx+v.x*.58,c.dy+.12+h*.75,c.dz+v.z*.58,v.color,v.alpha*(reverse?.80f:1));}
 private static List<Quad> sweepRibbonSegments(int family,int grade,double yaw,boolean major,int n){
  Motif m=motif(family);int core=core(family,grade),edge=accent(family,grade);var out=new ArrayList<Quad>();
  double span=m==Motif.HEAVY?2.35:m==Motif.SCYTHE?2.7:m==Motif.THRUST?.72:1.95,r=(major?2.0:1.2)+(grade-1)*.075;
  Vertex priorOuter=null,priorInner=null;
  for(int i=0;i<=n;i++){double t=i/(double)n,angle=yaw+(t-.5)*span,curve=Math.sin(Math.PI*t),rad=r*(.84+.16*curve),y=1.28+(m==Motif.THRUST?.36:major?1.05:.70)*(t-.5)+.18*curve;
   double width=(grade>=9?.42:.28)*curve*(major?1:.75);
   var outer=new Vertex(rad*Math.cos(angle),y,rad*Math.sin(angle),grade>=9&&i%4==0?mix(core,0xffdc92,1,3):core,(float)(.90*curve));
   var inner=new Vertex((rad-.55*width)*Math.cos(angle),y-.95*width,(rad-.55*width)*Math.sin(angle),edge,(float)(.25*curve));
   if(i>0)out.add(new Quad(priorOuter,outer,inner,priorInner));priorOuter=outer;priorInner=inner;
  }
  return List.copyOf(out);
 }
 private static Vertex circle(double x,double y,double z,double yaw,double r,double a,int color,float alpha){double side=r*Math.cos(a);return new Vertex(x-Math.sin(yaw)*side,y+r*Math.sin(a),z+Math.cos(yaw)*side,color,alpha);}
 private PactGearFxPlan(){}
}

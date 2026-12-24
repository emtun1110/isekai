package vn.isekai;
import java.util.*;
/** Shared cosmetic geometry. All points are relative to cast origin; no target or damage authority. */
final class PactGearFxPlan{
 enum Motif{BLADE,HEAVY,THRUST,SCYTHE,BOW,SEAL,GUARD}
 record Point(double x,double y,double z,int color,float size){}
 record Sound(String id,float volume,float pitch){}
 static final int G=0,GUARD=1;
 private static final java.util.regex.Pattern DIMENSION=java.util.regex.Pattern.compile("[a-z0-9_.-]+:[a-z0-9_/.-]+");
 static boolean dimension(String value){return value!=null&&value.length()<=128&&DIMENSION.matcher(value).matches();}
 record Cast(int kind,int actor,String dimension,int family,int grade,boolean charged,double x,double y,double z,double yaw,double dx,double dy,double dz){
  // Pure fixtures from the original geometry API retain a valid default world/actor.
  Cast(int family,int grade,boolean charged,double x,double y,double z,double yaw,double dx,double dy,double dz){this(G,0,"minecraft:overworld",family,grade,charged,x,y,z,yaw,dx,dy,dz);}
  boolean valid(){
   if(actor<0||!PactGearFxPlan.dimension(dimension)||!finite(x,y,z,yaw,dx,dy,dz)||Math.abs(x)>30_000_000||Math.abs(z)>30_000_000||Math.abs(y)>4096||Math.abs(yaw)>Math.PI+1e-6)return false;
   if(kind==GUARD)return family==12&&grade>=5&&grade<=12&&!charged&&dx==0&&dy==0&&dz==0;
   return kind==G&&PactGearCatalog.hasG(family,grade)&&Math.sqrt(dx*dx+dy*dy+dz*dz)<=PactGearCatalog.range(family,grade)+5&&(!charged||family==7||family==26);
  }
 } static List<Point> frame(Cast cast){
  if(!cast.valid())return List.of();
  if(cast.kind==GUARD)return guardPoints(cast);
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
 static List<Point> cast(int f,int g,double yaw,double dx,double dy,double dz){
  var active=PactGearCatalog.active(f,g);if(active==null||!finite(yaw,dx,dy,dz)||Math.sqrt(dx*dx+dy*dy+dz*dz)>PactGearCatalog.range(f,g)+5)return List.of();
  return switch(active.shape()){
   case ARC->sweep(f,g,yaw,true);
   case FOCUS->PactGearCatalog.hits(f,g)>1?lockedCuts(f,g,yaw,dx,dy,dz):beam(f,g,dx,dy,dz);
   case LINE->beam(f,g,dx,dy,dz);
   case RING->seal(f,g,Math.cos(yaw)*1.35,0,Math.sin(yaw)*1.35,yaw,true);
   case BURST->{var out=new ArrayList<>(beam(f,g,dx,dy-1.1,dz));out.addAll(seal(f,g,dx,dy-1.1,dz,yaw,true));yield List.copyOf(out);}
   default->List.of();
  };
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
  return new Sound(id,f==12?.30f:active?.52f:.23f,Math.max(.6f,Math.min(1.5f,pitch+(f%4-1)*.045f+(g-5)*.012f)));
 }
 record Vertex(double x,double y,double z,int color,float alpha){}
 record Quad(Vertex a,Vertex b,Vertex c,Vertex d){}
 static List<Quad> ribbon(Cast c,int mode){
  if(!c.valid()||mode>=2)return List.of();if(c.kind==GUARD)return guardRibbon(c,mode);var a=PactGearCatalog.active(c.family,c.grade);var out=new ArrayList<Quad>();
  int n=mode==0?24:12;int core=core(c.family,c.grade),edge=accent(c.family,c.grade);
  if(a.shape()==PactGearCatalog.Shape.FOCUS&&PactGearCatalog.hits(c.family,c.grade)>1)return lockedRibbon(c,mode);
  if(a.shape()==PactGearCatalog.Shape.ARC){
   out.addAll(sweepRibbon(c.family,c.grade,c.yaw,true,mode));
  }else if(a.shape()==PactGearCatalog.Shape.LINE||a.shape()==PactGearCatalog.Shape.FOCUS||a.shape()==PactGearCatalog.Shape.BURST){
   double dy=c.dy-(a.shape()==PactGearCatalog.Shape.BURST?1.1:0),length=Math.sqrt(c.dx*c.dx+dy*dy+c.dz*c.dz);
   if(length>.7){double start=Math.min(.6/length,.85);double width=c.grade>=9?.045:.032;double sideX=-Math.sin(c.yaw)*width,sideZ=Math.cos(c.yaw)*width;
    // A pair of crossed narrow strips means the beam remains visible from any view.
    for(int j=0;j<2;j++){
     double ox=j==0?sideX:0,oy=j==0?0:width,oz=j==0?sideZ:0;
     out.add(new Quad(new Vertex(c.dx*start-ox,1.1+dy*start-oy,c.dz*start-oz,edge,.56f),new Vertex(c.dx-ox,1.1+dy-oy,c.dz-oz,core,.95f),new Vertex(c.dx+ox,1.1+dy+oy,c.dz+oz,core,.95f),new Vertex(c.dx*start+ox,1.1+dy*start+oy,c.dz*start+oz,edge,.56f)));
    }
   }
  }
  if(a.shape()==PactGearCatalog.Shape.RING||a.shape()==PactGearCatalog.Shape.BURST){
   double cx=a.shape()==PactGearCatalog.Shape.BURST?c.dx:Math.cos(c.yaw)*1.35,cy=a.shape()==PactGearCatalog.Shape.BURST?c.dy:1.1,cz=a.shape()==PactGearCatalog.Shape.BURST?c.dz:Math.sin(c.yaw)*1.35;
   double rad=1.28,width=c.grade>=9?.082:.06;for(int i=0;i<n;i++){
    double t=2*Math.PI*i/n,u=2*Math.PI*(i+1)/n;
    out.add(new Quad(circle(cx,cy,cz,c.yaw,rad,t,core,.82f),circle(cx,cy,cz,c.yaw,rad,u,core,.82f),circle(cx,cy,cz,c.yaw,rad-width,u,edge,.56f),circle(cx,cy,cz,c.yaw,rad-width,t,edge,.56f)));
   }
   for(int i=0;i<8;i++){
    double t=Math.PI*i/4,u=t+Math.PI/4,r1=rad*(i%2==0?.64:.21),r2=rad*(i%2==0?.21:.64);
    out.add(new Quad(circle(cx,cy,cz,c.yaw,r1,t,core,.87f),circle(cx,cy,cz,c.yaw,r2,u,core,.87f),circle(cx,cy,cz,c.yaw,r2-.065,u,edge,.47f),circle(cx,cy,cz,c.yaw,r1-.065,t,edge,.47f)));
   }
  }
  return List.copyOf(out);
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

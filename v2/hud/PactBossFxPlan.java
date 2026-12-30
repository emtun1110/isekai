package vn.isekai;
import java.util.*;

/** Pure, deterministic boss scenes; same area predicates on server and client. */
final class PactBossFxPlan {
 static final int DANGER=0xff3654, SAFE=0x51f6ba;
 record Scene(int boss,int floor,int phase,int turn,int type,int move,int stage,int roomX,int lo,int hi,double ax,double az,double bx,double bz,int span,int color,boolean lite){}
 record Point(double x,double y,double z,int color,boolean danger){}
 static String encode(Scene s){
  return s.boss+"|"+s.floor+"|"+s.phase+"|"+s.turn+"|"+s.type+"|"+s.move+"|"+s.stage+"|"+s.roomX+"|"+s.lo+"|"+s.hi+"|"+s.ax+"|"+s.az+"|"+s.bx+"|"+s.bz+"|"+s.span+"|"+s.color+"|"+(s.lite?1:0);
 }
 static Scene decode(String raw){
  if(raw==null||raw.length()>240)return null;
  try{
   var a=raw.split("\\|",-1);if(a.length!=17)return null;
   int boss=Integer.parseInt(a[0]),floor=Integer.parseInt(a[1]),phase=Integer.parseInt(a[2]),turn=Integer.parseInt(a[3]),type=Integer.parseInt(a[4]),move=Integer.parseInt(a[5]),stage=Integer.parseInt(a[6]),room=Integer.parseInt(a[7]),lo=Integer.parseInt(a[8]),hi=Integer.parseInt(a[9]),span=Integer.parseInt(a[14]),color=Integer.parseInt(a[15]),lite=Integer.parseInt(a[16]);
   double ax=Double.parseDouble(a[10]),az=Double.parseDouble(a[11]),bx=Double.parseDouble(a[12]),bz=Double.parseDouble(a[13]);
   if(boss<0||floor<5||phase<1||phase>1000||turn<0||type<0||type>3||move<0||move>=(type==0?10:type==3?12:14)||stage<0||stage>6||Math.abs((long)room)>30000000||lo< -52||hi>52||lo>0||hi<0||hi-lo<10||span<1||span>120||color<0||color>0xffffff||lite<0||lite>1)return null;
   for(double n:new double[]{ax,az,bx,bz})if(!Double.isFinite(n)||Math.abs(n)>80)return null;
   return new Scene(boss,floor,phase,turn,type,move,stage,room,lo,hi,ax,az,bx,bz,span,color,lite==1);
  }catch(NumberFormatException e){return null;}
 }
 static boolean titanUnsafe(int move,double x,double z,double distance){
  double r=x*x+z*z;
  return switch(move){case 0->r<25;case 1->r>36;case 2->Math.abs(x)<2||Math.abs(z)<2;case 3->x>=0;case 4->x<=0;case 5->distance<36;case 6->z>=0;case 7->z<=0;case 8->Math.abs(Math.abs(x)-Math.abs(z))<2;default->r<9||r>64;};
 }
 static boolean ritualSafe(int mode,double x,double z){
  double d=x*x+z*z;
  return switch(mode){case 0->d<=36;case 1->d>=49;case 2->Math.abs(x)<=4;case 3->Math.abs(z)<=4;case 4->d>=16&&d<=81;case 5->Math.abs(Math.abs(x)-Math.abs(z))<=2;case 6->Math.abs(x)>=4;case 7->Math.abs(z)>=4;case 8->Math.pow(Math.abs(x)-6,2)+z*z<=12;case 9->x>=2&&z<=-2||x<=-2&&z>=2;case 10->Math.abs(Math.abs(z)-5)<=2;case 11->Math.abs(Math.abs(x)-Math.abs(z))>=3;case 12->Math.abs(x)>=4&&Math.abs(z)>=4;case 13->d>=36&&d<=81&&Math.abs(x)>1&&Math.abs(z)>1;default->Math.abs(z)<=4;};
 }
 static boolean mythSafe(int move,double x,double z,double ax,double az){
  double d=x*x+z*z;
  return switch(move){case 0->d>25;case 1->d<=25;case 2->Math.abs(x)>2&&Math.abs(z)>2;case 3->Math.hypot(x-ax,z-az)>3.5;case 4->Math.hypot(x-5,z)>4&&Math.hypot(x+5,z)>4;case 5->x>=2;case 6->Math.abs(Math.abs(x)-5)>1.5;case 7->d<16||d>49;case 8->Math.abs(Math.abs(x)-Math.abs(z))>2;case 9->Math.abs(z)<=3;case 10->z<=-2;default->Math.hypot(Math.abs(x)-5,Math.abs(z)-5)>3;};
 }
 private static final TowerProfiles.Profile[] PROFILES=Arrays.stream(TowerProfiles.Move.values()).map(m->new TowerProfiles.Profile("",m,TowerProfiles.Hit.STRIKE,0)).toArray(TowerProfiles.Profile[]::new);
 static boolean danger(Scene s,double x,double z){
  double dx=x-s.ax,dz=z-s.az;
  return switch(s.type){case 0->titanUnsafe(s.move,x,z,dx*dx+dz*dz);case 1->!ritualSafe(s.move,x,z);case 3->!mythSafe(s.move,x,z,s.ax,s.az);default->TowerProfiles.danger(PROFILES[s.move],x,z,s.ax,s.az,s.turn,s.phase);};
 }
 static boolean inside(Scene s,double x,double z){return x>=s.lo-.5&&x<=s.hi+.5&&z>=s.lo-.5&&z<=s.hi+.5;}
 static boolean warningStage(Scene s){return s.stage<=1;}
 // Non-colour cue: dangerous boundary points have a raised alternating
 // ridge, safe points remain flat. Same exact X/Z predicate and budget.
 static double warningLift(double x,double z,boolean danger){
  if(!danger)return 0;
  int stripe=Math.floorMod((int)Math.round(x)+(int)Math.round(z),2);
  return stripe==0?.34:.10;
 }
 static float warningSize(boolean danger){return danger?1.45f:1.05f;}

 private static Point marker(Scene s,double x,double z,double y){
  boolean bad=danger(s,x,z);
  return new Point(x,y,z,bad?DANGER:SAFE,bad);
 }
 /** Local boundary and underfoot indicators. Classify each individual marker, never interpolate colors. */
 static List<Point> warning(Scene s,double px,double pz){
  return new WarningGrid(s).at(px,pz);
 }
 // A single immutable telegraph owns this cache. Only the integer edge grid
 // survives movement within a cell. Relative marks always follow the player.
 static final class WarningGrid {
  final Scene s;
  final ArrayList<Point> edges=new ArrayList<>();
  int cx=Integer.MIN_VALUE,cz;
  double lastX=Double.NaN,lastZ;
  List<Point> last;
  WarningGrid(Scene s){this.s=s;}
  List<Point> at(double px,double pz){
  if(!warningStage(s)||!inside(s,px,pz))return List.of();
  if(lastX==px&&lastZ==pz)return last;
  int ix=(int)Math.round(px),iz=(int)Math.round(pz);
  if(ix!=cx||iz!=cz){
   edges.clear();cx=ix;cz=iz;
  for(int x=Math.max(s.lo,ix-12);x<=Math.min(s.hi,ix+12);x++)for(int z=Math.max(s.lo,iz-12);z<=Math.min(s.hi,iz+12);z++){
   boolean bad=danger(s,x,z);
   if(danger(s,x-.62,z)!=bad||danger(s,x+.62,z)!=bad||danger(s,x,z-.62)!=bad||danger(s,x,z+.62)!=bad)
    edges.add(new Point(x,.10,z,bad?DANGER:SAFE,bad));
  }
  }
  // Preserve stable scan order for equidistant markers.
  var near=new ArrayList<>(edges);
  near.sort(Comparator.comparingDouble(p->Math.hypot(p.x-px,p.z-pz)));
  var points=new ArrayList<Point>(32);
  // Four small local marks stay useful when a large safe/danger region contains no edge.
  for(int i=0;i<8;i++){
   double a=i*Math.PI/4,x=px+1.45*Math.cos(a),z=pz+1.45*Math.sin(a);
   if(inside(s,x,z))points.add(marker(s,x,z,.12));
  }
  for(int i=0;i<near.size()&&points.size()<32;i++)points.add(near.get(i));
  lastX=px;lastZ=pz;return last=List.copyOf(points);
  }
 }
 private static int mixColor(int c,int d){return (((c>>16&255)+(d>>16&255))/2<<16)|(((c>>8&255)+(d>>8&255))/2<<8)|((c&255)+(d&255))/2;}
 private static void put(List<Point> out,Scene s,double x,double y,double z,int c){
  if(out.size()<44&&inside(s,x,z))out.add(new Point(x,y,z,c,false));
 }
 /** Layers: rotating glyph/charging ribbons, distinct slash profiles, impact fragments, special phase seal. */
 static List<Point> frame(Scene s,int age){
  if(age<0||age>=s.span||s.stage==6||age%2!=0)return List.of();
  double t=(double)age/s.span,pi=Math.PI;
  int motif=s.type*14+s.move,chapter=Math.min(4,Math.max(0,(s.floor-1)/500)),lobes=3+motif%8;
  int accent=mixColor(s.color,0xffffff),primary=s.color;
  boolean closing=s.stage==2,special=s.stage>=3;
  double base=(closing?.9+t*3.2:special?1.5+t*2.3:1.4+.55*Math.sin(t*pi)),theta=motif*.273+s.phase*.19+t*(1+motif%4);
  double cx=s.bx,cz=s.bz;
  var out=new ArrayList<Point>(44);
  int n=s.lite?12:24;
  for(int i=0;i<n;i++){
   double a=2*pi*i/n+theta,u=i/(double)Math.max(1,n-1),r=base*(1+.20*Math.cos(lobes*a));
   double x,z,y;
   switch(motif%10){
    case 0 -> {x=r*Math.cos(a);z=r*Math.sin(a);y=.25+.58*Math.abs(Math.sin(2*a));}
    case 1 -> {r*=.25+.75*u;x=r*Math.cos(2*a);z=r*Math.sin(2*a);y=.2+1.9*u;}
    case 2 -> {double q=(i%6)/5d*base,dir=(i/6)*pi/2+theta;x=q*Math.cos(dir);z=q*Math.sin(dir);y=.2+.8*(i%6)/5;}
    case 3 -> {x=(u-.5)*base*2;z=Math.sin(u*2*pi+theta)*base*.45;y=.35+1.5*(1-u)*(closing?.35:1);}
    case 4 -> {x=Math.cos(a)*base;z=(i%2==0?1:-1)*base*.55;y=.3+.9*Math.sin(pi*u);}
    case 5 -> {r*=.55+.45*Math.sin(pi*u);x=r*Math.cos(a*2);z=r*Math.sin(a*2);y=.2+1.2*Math.cos(pi*u/2);}
    case 6 -> {x=(u-.5)*base*2;z=(i%3-1)*base*.55;y=.3+.6*Math.abs(Math.sin(a*3));}
    case 7 -> {x=r*Math.cos(a);z=r*Math.sin(a);y=.3+(i%4)*.35;}
    case 8 -> {double d=(u-.5)*base*2;x=d;z=d*(i%2==0?1:-1);y=.25+.7*Math.abs(Math.sin(a*4));}
    default -> {r*=i%2==0?1:.55;x=r*Math.cos(a);z=r*Math.sin(a);y=.3+.55*Math.cos(a)*Math.cos(a);}
   }
   // Profile-specific twist changes geometry in addition to palette.
   double spin=theta*.19+(motif/10)*.21,scale=1+.035*motif;
   double xx=(x*Math.cos(spin)-z*Math.sin(spin))*scale,zz=(x*Math.sin(spin)+z*Math.cos(spin))*scale;
   if(special)y=.35+(s.stage==3?1.8:1.1)*u+Math.abs(Math.sin(a*lobes))*.3;
   else if(closing)y=.12+Math.max(0,(1-t))*(.35+.9*Math.abs(Math.sin(a*lobes)));
   put(out,s,cx+xx,y,cz+zz,i%3==0?accent:primary);
  }
  if(!s.lite){
   int extras=closing||special?16:12;
   for(int i=0;i<extras;i++){
    double a=2*pi*i/extras-theta,r=(closing?1.5+t*3:special?2.4:base*.58)*(1+.08*chapter);
    double y=closing?.22+.6*(1-t)*Math.abs(Math.sin(a*lobes)):(special?.45+1.7*Math.abs(Math.sin(a*lobes)):1.0+.6*Math.sin(a*lobes));
    put(out,s,cx+r*Math.cos(a),y,cz+r*Math.sin(a),i%2==0?primary:accent);
   }
   if(s.floor%500==0&&s.floor<=2500)for(int i=0;i<4;i++){
    double a=i*pi/2+theta,r=base*(.9+.15*chapter);
    put(out,s,cx+r*Math.cos(a),1.2+chapter*.12,cz+r*Math.sin(a),accent);
   }
  }
  return out;
 }
 private PactBossFxPlan(){}
}

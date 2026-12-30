package vn.isekai;

import java.util.*;
import java.util.function.DoubleFunction;

/**
 * Render-only staged world meshes for combat; data originates in the existing
 * authoritative cosmetic cues. A scene owns a few strips, never entities or
 * target selection. Width/opacity taper rather than fill the view with dust.
 */
final class PactCinematicGearFx {
 private record V(double x,double y,double z) {
  V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
  V sub(V v){return new V(x-v.x,y-v.y,z-v.z);}
  V mul(double n){return new V(x*n,y*n,z*n);}
  V cross(V v){return new V(y*v.z-z*v.y,z*v.x-x*v.z,x*v.y-y*v.x);}
  double dot(V v){return x*v.x+y*v.y+z*v.z;}
  double len(){return Math.sqrt(dot(this));}
  V unit(){double l=len();return l<1e-7?UP:mul(1/l);}
 }
 private static final V UP=new V(0,1,0);
 private static final int WHITE=0xf9ffff,GOLD=0xffd992;
 private static V fwd(double yaw){return new V(Math.cos(yaw),0,Math.sin(yaw));}
 private static V side(double yaw){return new V(-Math.sin(yaw),0,Math.cos(yaw));}
 private static V lerp(V a,V b,double t){return a.mul(1-t).add(b.mul(t));}
 private static double clamp(double n){return Math.max(0,Math.min(1,n));}
 private static double smooth(double n){n=clamp(n);return n*n*(3-2*n);}
 private static int mix(int a,int b,int w,int d){return PactGearFxPlan.mix(a,b,w,d);}
 // Ordered segments have two translucent flanks around a luminous central
 // edge. Parts retain separate timing; rings and layers animate independently.
 record Part(List<PactGearFxPlan.Quad> quads,double start,double grow,double end,double trail) {}
 record Scene(List<Part> parts,int lifetime,int motion) {}
 private static Scene blank(){return new Scene(List.of(),0,0);}
 private static int color(int f,int g){
  int h=switch(f){case 1->0x52baff;case 2->0xf253e7;case 9->0xff234c;case 32->0xff675b;case 36,41->0x667aff;case 38->0xff9c4f;case 42->0xa96dff;default->PactGearFxPlan.accent(f,g);};
  return mix(h,PactGearFxPlan.accent(f,g),1,6);
 }
 private static PactGearFxPlan.Vertex vertex(V v,int color,double a){return new PactGearFxPlan.Vertex(v.x,v.y,v.z,color,(float)clamp(a));}
 private static PactGearFxPlan.Quad quad(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,PactGearFxPlan.Vertex c,PactGearFxPlan.Vertex d){return new PactGearFxPlan.Quad(a,b,c,d);}
 private static Part stroke(int n,double width,int rgb,int light,double opacity,double start,double grow,double end,double trail,boolean closed,boolean flat,DoubleFunction<V> curve){
  n=Math.max(2,Math.min(28,n));
  var out=new ArrayList<PactGearFxPlan.Quad>(n*2);
  PactGearFxPlan.Vertex pl=null,pc=null,pr=null;V lastNormal=null;
  for(int i=0;i<=n;i++){
   double t=i/(double)n;V p=curve.apply(t),tan=curve.apply(Math.min(1,t+.0125)).sub(curve.apply(Math.max(0,t-.0125))).unit();
   V normal=tan.cross(UP);
   if(normal.len()<.10)normal=tan.cross(new V(1,0,0));
   if(normal.len()<.05)normal=tan.cross(new V(0,0,1));
   // A ribbon must have a readable vertical silhouette, not only a near-horizontal
   // plane which disappears behind the caster. Ground seals stay horizontal.
   V vertical=UP.sub(tan.mul(UP.dot(tan)));
   normal=flat?normal.unit():normal.unit().mul(.42).add(vertical.mul(.91)).unit();
   if(lastNormal!=null&&normal.dot(lastNormal)<0)normal=normal.mul(-1);lastNormal=normal;
   double taper=closed?1:Math.max(.025,Math.pow(Math.sin(Math.PI*t),.72));
   // The glow feather is transparent on either edge; the central contained
   // core stays bright even over daylight. Tip width naturally shrinks.
   double w=width*taper,alpha=opacity*(closed?1:Math.sqrt(taper));
   var l=vertex(p.add(normal.mul(w*.42)),rgb,alpha*.24);
   var c=vertex(p,light,alpha);
   var r=vertex(p.sub(normal.mul(w*.72)),rgb,alpha*.32);
   if(i>0){out.add(quad(pl,l,c,pc));out.add(quad(pc,c,r,pr));}
   pl=l;pc=c;pr=r;
  }
  return new Part(List.copyOf(out),start,grow,end,trail);
 }
 private static Part arc(int n,V center,double yaw,double radius,double range,double tilt,double width,int rgb,int light,double alpha,double start,double grow,double end,double trail){
  return stroke(n,width,rgb,light,alpha,start,grow,end,trail,false,false,t->{double a=yaw+(t-.5)*range,r=radius*(.83+.17*Math.sin(Math.PI*t));return center.add(new V(Math.cos(a)*r,tilt*(t-.5)+.19*Math.sin(Math.PI*t),Math.sin(a)*r));});
 }
 private static Part ring(int n,V center,double yaw,double radius,int corners,double phase,boolean flat,double width,int color,int light,double alpha,double start,double grow,double end){
  return stroke(n,width,color,light,alpha,start,grow,end,1,true,flat,t->{double a=t*2*Math.PI+phase,rad=radius*(corners<=0?1:.83+.17*Math.cos(corners*a));return center.add(side(yaw).mul(rad*Math.cos(a))).add((flat?fwd(yaw):UP).mul(rad*Math.sin(a)));});
 }
 private static Part polygon(V center,double yaw,double r,int n,int jump,double phase,boolean flat,double width,int color,int light,double alpha,double start,double grow,double end){
  return stroke(Math.min(28,n*2),width,color,light,alpha,start,grow,end,1,true,flat,t->{double k=n*t,k0=Math.floor(k),u=k-k0,a=phase+2*Math.PI*k0*jump/n,b=phase+2*Math.PI*(k0+1)*jump/n;
   double x=r*(Math.cos(a)*(1-u)+Math.cos(b)*u),y=r*(Math.sin(a)*(1-u)+Math.sin(b)*u);
   return center.add(side(yaw).mul(x)).add((flat?fwd(yaw):UP).mul(y));});
 }
 private static Part line(int n,V a,V b,double yaw,double sway,double twist,double width,int color,int light,double alpha,double start,double grow,double end,double trail){
  return stroke(n,width,color,light,alpha,start,grow,end,trail,false,false,t->{double wave=Math.sin(Math.PI*t);return lerp(a,b,t).add(side(yaw).mul(sway*wave*Math.sin(twist*t))).add(UP.mul(sway*.52*wave*Math.cos(twist*t)));});
 }
 private static double jag(double t,int salt){
  double k=t*9,lo=Math.floor(k),u=k-lo;double a=Math.sin((lo+salt)*12.9898)*43758.5453,b=Math.sin((lo+1+salt)*12.9898)*43758.5453;
  return ((a-Math.floor(a))*(1-u)+(b-Math.floor(b))*u-.5)*2*Math.sin(Math.PI*t);
 }
 private static Part bolt(V a,V b,double yaw,double amp,int salt,double width,int color,int light,double start,double grow,double end){
  return stroke(18,width,color,light,.84,start,grow,end,.9,false,false,t->lerp(a,b,t).add(side(yaw).mul(amp*jag(t,salt))).add(UP.mul(amp*.48*jag(t,salt+19))));
 }
 private static void spark(List<Part> p,V c,double yaw,int n,double r,int rgb,int light,double start,double end){
  // Small directional star spokes. The exact point is an already-valid hit,
  // or the endpoint of a cast's energy; never a guessed target.
  for(int i=0;i<n;i++){
   double a=i*2*Math.PI/n,dx=Math.cos(a),dy=Math.sin(a);
   V tip=c.add(side(yaw).mul(r*dx)).add(UP.mul(r*dy)).add(fwd(yaw).mul((i%2==0?.08:-.08)*r));
   p.add(line(4,c,tip,yaw,0,0,.08,rgb,light,.84,start,.9,end,.62));
  }
 }
 private static Part crescent(V center,double yaw,double sideSign,double r,double w,int rgb,int light,double alpha,double start,double grow,double end,double trail){
  // Crescent's wings are sculpted across the caster's forward lane and lift
  // into a tilted nearly vertical surface. The silhouette reads from behind or side.
  return stroke(24,w,rgb,light,alpha,start,grow,end,trail,false,false,t->{
   double a=(t-.5)*2.64;
   return center.add(side(yaw).mul(sideSign*r*(.16+Math.cos(a)))).add(UP.mul(r*.72*Math.sin(a))).add(fwd(yaw).mul(.52*r*Math.sin(a)));
  });
 }
 private static Part crystal(V base,double yaw,double h,double radius,int rgb,int light,double start,double end){
  // A narrow triangular faceted prism rendered as paired transparent color
  // quads, exactly the same bounded strip protocol as other parts.
  List<PactGearFxPlan.Quad> q=new ArrayList<>();V tip=base.add(UP.mul(h)).add(side(yaw).mul(radius*.30));
  for(int face=0;face<4;face++){
   double a=face*Math.PI/2,b=a+Math.PI/2;
   V aa=base.add(new V(Math.cos(a)*radius,0,Math.sin(a)*radius));
   V bb=base.add(new V(Math.cos(b)*radius,0,Math.sin(b)*radius));
   V ma=lerp(aa,tip,.34),mb=lerp(bb,tip,.34);
   q.add(quad(vertex(aa,rgb,.48),vertex(ma,rgb,.88),vertex(mb,light,.87),vertex(bb,light,.50)));
   q.add(quad(vertex(ma,rgb,.88),vertex(tip,light,.93),vertex(tip,light,.93),vertex(mb,light,.87)));
  }
  return new Part(List.copyOf(q),start,2.7,end,1);
 }
 private static Part drain(V a,V b,double yaw,double sw,double lift,double turns,double width,int rgb,int light,double start,double grow,double end){
  return stroke(24,width,rgb,light,.98,start,grow,end,.88,false,false,t->{
   double env=Math.sin(Math.PI*t),ang=t*Math.PI*turns;
   return lerp(a,b,t).add(side(yaw).mul(sw*env*Math.cos(ang))).add(UP.mul(lift*env*Math.sin(ang)));
  });
 }
 // High-impact art direction: a quick narrow ignition, sculpted main shape,
 // and an independently timed wake. Everything is a render-only part, so no
 // camera shake, fake targets, new damage or extra network packets.
 private static Part helix(V a,V b,double yaw,double radius,double turns,double phase,double width,int rgb,int light,double start,double grow,double end){
  V axis=b.sub(a).unit(),u=axis.cross(UP);if(u.len()<.1)u=axis.cross(side(yaw));u=u.unit();V v=axis.cross(u).unit();
  final V ru=u,rv=v;
  return stroke(24,width,rgb,light,.92,start,grow,end,.84,false,false,t->{
   double theta=phase+t*Math.PI*2*turns,env=Math.sin(Math.PI*t);
   return lerp(a,b,t).add(ru.mul(Math.cos(theta)*radius*env)).add(rv.mul(Math.sin(theta)*radius*env));
  });
 }
 private static Part wing(V center,double yaw,double sign,double height,double width,int rgb,int light,double start,double grow,double end){
  return stroke(20,width,rgb,light,.96,start,grow,end,.86,false,false,t->{
   double x=sign*height*(.14+.92*Math.sin(Math.PI*t*.85)),y=height*(.12+1.2*t-.35*t*t);
   return center.add(side(yaw).mul(x)).add(UP.mul(y)).add(fwd(yaw).mul(-.5*height*Math.sin(Math.PI*t)));
  });
 }
 private static void sealMarks(List<Part> p,V floor,double yaw,double radius,int count,int rgb,int light,double start,double end){
  for(int i=0;i<count;i++){
   double a=yaw+i*Math.PI*2/count;
   V point=floor.add(fwd(a).mul(radius));
   V inner=floor.add(fwd(a).mul(radius*.82));
   p.add(line(4,inner,point,a,0,0,.065,rgb,light,.9,start+i*.10,1.55,end,.9));
   p.add(polygon(point,a,.14,4,1,0,true,.045,rgb,light,.80,start+.4+i*.10,1.8,end));
  }
 }
 private static void signature(List<Part> p,PactGearFxPlan.Cast c,V source,V end,double yaw,double aim,double w,double r,int rgb,int light,int duration){
  int f=c.family(),g=c.grade();boolean high=g>=9;
  V floor=UP.mul(.18),targetFloor=new V(c.dx(),c.dy()+.18,c.dz());
  switch(f){
   case 1->{ // Solar blade: brilliant crest and a heavier secondary aftercut.
    p.add(arc(24,source.add(UP.mul(.12)),yaw-.10,r*1.07,2.12,1.50,w*.42,0xffa84c,WHITE,.91,.30,2.0,duration,.87));
    p.add(arc(16,source.add(UP.mul(-.58)),yaw,r*.86,2.30,.28,w*.72,0xff794a,0xffe9a3,.73,2.1,3.2,duration,.84));
   }
   case 2->{ // Moon chain: intersecting violet arcs leave silver blades in their wake.
    V c0=source.add(fwd(aim).mul(1.52)).add(UP.mul(.28));
    p.add(arc(18,c0,aim+.85,1.02,1.9,-1.14,w*.43,0x7253ed,0xf5d8ff,.88,3.2,2,duration,.72));
    p.add(arc(18,c0,aim-.76,.97,1.7,1.16,w*.35,0xb149e8,WHITE,.89,4.1,2,duration,.65));
   }
   case 5->{ // Ocean lance: blue twin spirals, not just a white line.
    p.add(helix(source,end,aim,.43+g*.025,1.6,0,w*.32,0x25c4e8,0xd5ffff,.4,3.1,duration));
    p.add(helix(source,end,aim,.43+g*.025,1.6,Math.PI,w*.20,0x378bee,WHITE,1.0,3.3,duration));
   }
   case 7->{ // A comet launch gate and tapered gold flares around the lane.
    V gate=lerp(source,end,.22);
    p.add(ring(22,gate,aim,.49+g*.016,4,.3,false,.14,0xffa43f,WHITE,.88,0,2.0,duration));
    p.add(helix(source,end,aim,.21+g*.015,2.2,Math.PI,.095,0xffc45c,0xffffdb,.9,3.5,duration));
   }
   case 8->{ // Ice cathedral: crystalline spires rise over the frost sigil.
    double rr=Math.min(3.0,PactGearCatalog.range(f,g)*.43);
    sealMarks(p,floor,aim,rr*.98,high?6:4,0x6ce7ff,WHITE,2.5,duration);
    p.add(polygon(floor.add(UP.mul(.1)),yaw,rr*.57,6,1,Math.PI/6,true,.053,0x1db9f7,WHITE,.88,1.4,2.7,duration));
   }
   case 9->{ // Blood moon: pulsating gate around the caster and flowing crimson return.
    V altar=source.add(UP.mul(.84)).add(fwd(aim).mul(.30));
    p.add(polygon(altar,aim,.83,6,1,.52,false,.07,0xff697c,0xffe1a5,.86,2.1,2.6,duration));
    p.add(drain(end.add(UP.mul(.82)),source.add(UP.mul(.93)),aim,-.54,.7,2.8,w*.24,0xb60e44,0xffb3a3,1.9,4.3,duration));
   }
   case 19->{ // Astral seal: orbiting star glyphs and rising curved aurora.
    double rr=Math.min(3.0,PactGearCatalog.range(f,g)*.43);
    sealMarks(p,floor,aim,rr*.90,5,0xc56aff,0xffe0ff,1.7,duration);
    p.add(helix(floor,source.add(UP.mul(1.2)),yaw,.91,1.1,.7,w*.34,0x9772e5,WHITE,0,3.4,duration));
   }
   case 26->{ /* Existing Long Hỏa motion retained as already liked by players. */ }
   case 29->{ // Dragon line: double-coiled turquoise and gold.
    p.add(helix(source,end,aim,.35+g*.025,2,0,w*.26,0x39cabd,WHITE,.5,3.0,duration));
    p.add(helix(source,end,aim,.35+g*.025,2,Math.PI,w*.18,0xffc268,0xffffdb,1.0,3.2,duration));
   }
   case 32->{ // Crimson twin cuts: one sharp crossing echo, no invented extra hit.
    p.add(arc(18,end.add(UP.mul(.08)),aim+Math.PI/2,1.08,1.56,.9,w*.36,0xff5374,WHITE,.89,2.6,2.1,duration,.65));
   }
   case 33->{ // Ice lock: four low crystalline anchors frame the square.
    double rr=Math.min(2.6,PactGearCatalog.range(f,g)*.42);
    for(int i=0;i<4;i++){double a=yaw+Math.PI*(.25+i*.5);V anchor=floor.add(fwd(a).mul(rr*.82));
     p.add(crystal(anchor,a,.50+g*.047,.14+g*.008,0x39b3db,0xe5ffff,1.3+i*.15,duration));}
   }
   case 34->{ // Chakram: a double orbital gyroscope at its actual endpoint.
    p.add(ring(20,end,aim,.81+g*.016,4,Math.PI/4,false,.10,0x45cfe7,WHITE,.89,1.7,2.6,duration));
    p.add(helix(source,end,aim,.55,1.3,.4,.105,0x86cafa,GOLD,.3,3.6,duration));
   }
   case 36->{ // Lightning arrow: forked long flash and thunder gate.
    V gate=lerp(source,end,.30);
    p.add(polygon(gate,aim,.64,6,1,0,false,.10,0x675aff,WHITE,.83,.35,2.7,duration));
    p.add(bolt(source,end,aim,.38,31,.15,0xa496ff,WHITE,.75,2.8,duration));
   }
   case 38->{ // Eclipse: a black-purple edge crowned in a warm solar wake.
    p.add(arc(24,source.add(UP.mul(.06)),yaw,r*1.11,2.85,.78,w*.58,0x6739bc,0xffdc97,.92,.4,2.6,duration,.88));
    p.add(arc(18,source.add(UP.mul(-.34)),yaw,r*.94,2.69,-.35,w*.29,0xf9a04c,WHITE,.80,1.7,3.7,duration,.73));
   }
   case 40->{ // Phoenix: paired rising wings, a warm ember corona at the cast end.
    V rise=targetFloor.add(UP.mul(.16));
    for(double sign:new double[]{-1,1})p.add(wing(rise,aim,sign,.86+g*.055,.22+g*.010,0xff542e,0xffdf82,2.1,3.4,duration));
    p.add(ring(18,rise.add(UP.mul(.06)),aim,.92,3,.7,true,.13,0xff943b,WHITE,.87,2.9,3,duration));
   }
   case 41->{ // Storm priest: interlaced violet-blue lightning and a grounded star.
    V a=source.add(UP.mul(.25)),b=end.add(UP.mul(.30));
    p.add(helix(a,b,aim,.46+g*.017,2.5,Math.PI,.13,0x6e50ee,0xd3deff,.55,3,duration));
    p.add(polygon(targetFloor,aim,.80,5,2,.35,true,.085,0x8775ff,WHITE,.81,2.5,2.5,duration));
   }
   case 42->{ // Dark star: very focused lance with split shadow flanks.
    p.add(helix(source,end,aim,.30,1.2,.4,.10,0x8054d9,0xe9cafc,.4,2.8,duration));
    p.add(polygon(end,aim,.71,4,1,0,false,.09,0x7653de,0xf0d2ff,.89,2.0,2.4,duration));
   }
  }
 }
 private static Scene normal(PactGearFxPlan.Cast c,int motion){
  int f=c.family(),g=c.grade(),rgb=color(f,g),light=mix(rgb,WHITE,4,5);
  var p=new ArrayList<Part>();V center=UP.mul(1.07);double yaw=c.yaw();
  var m=PactGearFxPlan.motif(f);
  double r=1.27+g*.044,w=.20+g*.009;
  int duration=motion==2?9:7;
  if(c.kind()==PactGearFxPlan.NORMAL_LAUNCH){
   V start=UP.mul(1.24),end=new V(c.dx(),c.dy(),c.dz());
   double grow=Math.min(4,Math.max(1.5,start.sub(end).len()/3));
   if(f==41)p.add(bolt(start,end,yaw,.22,2,.11,rgb,WHITE,0,grow,duration));
   else if(f==34)p.add(line(20,start,end,yaw,.20,Math.PI,.15,rgb,light,.84,0,grow,duration,.48));
   else p.add(line(20,start,end,yaw,.10,Math.PI*3,.13,rgb,light,.9,0,grow,duration,.40));
   p.add(ring(12,end,yaw,.25+g*.017,f==8?6:0,0,false,.065,rgb,light,.62,grow*.65,1.6,duration));
   return new Scene(List.copyOf(p),duration,motion);
  }
  if(m==PactGearFxPlan.Motif.THRUST){
   V a=fwd(yaw).mul(.5).add(center),b=fwd(yaw).mul(1.8+g*.07).add(center).add(UP.mul(.12));
   p.add(line(16,a,b,yaw,0,0,w*.70,rgb,light,.91,0,2.1,duration,.56));
   if(g>=9)p.add(line(14,a.add(side(yaw).mul(.08)),b,yaw,.11,Math.PI,w*.35,GOLD,WHITE,.62,.55,2,duration,.42));
  }else{
   double span=m==PactGearFxPlan.Motif.HEAVY?2.32:m==PactGearFxPlan.Motif.SCYTHE?2.58:1.83;
   double tilt=m==PactGearFxPlan.Motif.HEAVY?-1.12:m==PactGearFxPlan.Motif.SCYTHE?.94:.88;
   p.add(arc(22,center,yaw,r,span,tilt,w,rgb,light,.96,0,2.7,duration,.69));
   if(f==31||f==32||f==33)p.add(arc(17,center.add(UP.mul(.15)),yaw+.24,r*.78,span*.78,-tilt,w*.63,rgb,light,.80,.35,2.1,duration,.66));
   if(g>=5)p.add(arc(18,center.add(UP.mul(-.07)),yaw+.11,r*.86,span*.92,tilt,w*.25,rgb,mix(rgb,GOLD,1,2),.64,.3,2.6,duration,.67));
   if(g>=9)p.add(arc(14,center.add(UP.mul(.12)),yaw-.10,r*1.025,span*.88,tilt,w*.12,GOLD,WHITE,.73,.7,2.6,duration,.5));
  }
  // Short ordinary follow-throughs are related to, but intentionally smaller
  // than, the family's G spell. Dragon Greatsword's existing motion is retained.
  if(f!=26)switch(m){
   case THRUST->{
    V a=sourceForNormal(yaw,.36),b=sourceForNormal(yaw,1.82+g*.055).add(UP.mul(.12));
    p.add(helix(a,b,yaw,.11+g*.004,1.1,.3,.064,rgb,light,.25,1.9,duration));
   }
   case HEAVY->p.add(arc(16,center.add(UP.mul(-.54)),yaw,r*.99,2.12,-.28,w*.38,rgb,GOLD,.78,.75,2.1,duration,.68));
   case SCYTHE->p.add(arc(16,center.add(UP.mul(.16)),yaw-.17,r*1.03,2.15,.76,w*.31,rgb,WHITE,.74,.55,2.4,duration,.65));
   case BLADE->{
    double turn=f==2||f==31?-1:1;
    p.add(arc(16,center.add(UP.mul(.13*turn)),yaw-.13,r*1.02,1.59,.68*turn,w*.28,rgb,WHITE,.74,.35,2.1,duration,.69));
    if(f==38)p.add(arc(14,center.add(UP.mul(-.1)),yaw+.08,r*.88,1.67,-.5,w*.33,0x9c5ee6,GOLD,.68,1.2,2.1,duration,.6));
   }
   default->{}
  }
  return new Scene(List.copyOf(p),duration,motion);
 }
 private static V sourceForNormal(double yaw,double depth){return UP.mul(1.07).add(fwd(yaw).mul(depth));}
 static Scene scene(PactGearFxPlan.Cast c,int density,int motion){
  if(c==null||!c.valid()||density>=2)return blank();
  motion=Math.max(0,Math.min(2,motion));
  if(c.kind()==PactGearFxPlan.NORMAL_SWING||c.kind()==PactGearFxPlan.NORMAL_LAUNCH)return normal(c,motion);
  int f=c.family(),g=c.grade(),rgb=color(f,g),light=mix(rgb,WHITE,4,5);
  double yaw=c.yaw();V source=UP.mul(1.10),end=new V(c.dx(),c.dy()+1.10,c.dz());
  if(c.kind()==PactGearFxPlan.GUARD){
   // Shield face stays in front of defender; no giant opaque shield billboard.
   V c0=source.add(fwd(yaw).mul(.85));var parts=new ArrayList<Part>();
   parts.add(ring(18,c0,yaw,.71,0,0,false,.15,rgb,light,.77,0,2,9));
   parts.add(polygon(c0,yaw,.54,4,1,Math.PI/4,false,.06,rgb,WHITE,.69,1,2,9));
   return new Scene(List.copyOf(parts),9,motion);
  }
  int duration=motion==2?20:motion==1?16:12;boolean high=g>=9;double w=.29+g*.020,r=1.95+g*.075;
  var p=new ArrayList<Part>();double aim=Math.hypot(c.dx(),c.dz())>.05?Math.atan2(c.dz(),c.dx()):yaw;
  switch(f){
   case 1->{ // sweeping solar cut, electric-blue edge and golden glancing wake
    p.add(arc(26,source,yaw,r,2.20,1.3,w,rgb,light,1,0,3.2,duration,.80));
    p.add(arc(22,source.add(UP.mul(-.08)),yaw+.12,r*.85,1.85,.88,w*.44,GOLD,WHITE,.81,1.0,3.1,duration,.75));
   }
   case 2->{ // A staggered chain of blade-shaped violet crescents, visible on both sides.
    V toward=end.sub(source);double reach=Math.min(3.4,Math.max(1.8,Math.hypot(c.dx(),c.dz())));
    V lane=fwd(aim).mul(reach);int n=high?3:2;
    for(int i=0;i<n;i++){
     double progress=.32+i*.28,sign=(i%2==0?1:-1),rr=1.10+g*.052+i*.08;
     V center=source.add(lane.mul(progress)).add(side(aim).mul(sign*(.60+i*.18))).add(UP.mul(.34+i*.1));
     double start=i*2.1;
     p.add(crescent(center,aim,sign,rr,w*(i==1?1.10:1.42),rgb,0xe4a5ff,0.99,start,3.1,duration,.93));
     p.add(crescent(center.add(fwd(aim).mul(-.14)),aim,sign,rr*.84,w*.30,0x9443e7,WHITE,.84,start+.7,3.2,duration,.88));
    }
    if(toward.len()>1.3)spark(p,end,aim,4,.60,rgb,WHITE,4.2,duration);
   }
   case 3->{ // Bright armor-piercing narrow double thrust.
    p.add(line(24,source,end,aim,0,0,w*.33,0x9cfbff,WHITE,.99,0,2.2,duration,.75));
    p.add(polygon(end,aim,.44,3,1,0,false,.09,rgb,WHITE,.86,2,2.2,duration));
   }
   case 4->{ // Meteor hammer shockwave: staggered rings and stone spikes.
    V floor=UP.mul(.13);p.add(ring(28,floor,yaw,2.85,0,0,true,w*.44,0xffad61,WHITE,.92,0,4,duration));
    p.add(polygon(floor.add(UP.mul(.12)),yaw,1.9,6,1,.4,true,.13,rgb,WHITE,.87,1,3,duration));
    for(int i=0;i<5;i++){double a=yaw+i*2*Math.PI/5;p.add(crystal(floor.add(fwd(a).mul(2)),a,.65,.24,rgb,0xffd79d,1.5+i*.16,duration));}
   }
   case 6->{ // Scythe crescent with an inward soul ribbon.
    p.add(arc(26,source,yaw,r*1.14,3.0,.7,w*.85,0xc267ff,WHITE,.96,0,3.2,duration,.8));
    p.add(drain(end,source,aim,.7,.8,1.1,w*.33,0x7d37a8,0xeec7ff,1.4,4,duration));
   }
   case 10->{ // Minimal and swift precise blade slash.
    p.add(line(17,source,end,yaw,0,0,.075,0xf3f6ff,WHITE,.95,0,2,duration,.65));
    p.add(arc(16,end,aim,.60,.94,1.25,w*.35,rgb,WHITE,.88,1.1,2.1,duration,.8));
   }
   case 11->{ // Heavy cleaver with a broad downward edge.
    p.add(arc(24,source.add(UP.mul(.5)),yaw,r*.88,1.18,-2.0,w*1.25,0xffbb72,WHITE,.98,0,3.5,duration,.92));
    p.add(ring(20,new V(c.dx(),c.dy()+.12,c.dz()),aim,.88,4,.2,true,.13,rgb,WHITE,.84,2.2,3,duration));
   }
   case 18->{ // Two parallel arrow streaks converge on the target.
    for(double sideSign:new double[]{-1,1})p.add(line(22,source.add(side(aim).mul(sideSign*.20)),end,aim,.04,0,.075,rgb,WHITE,.95,sideSign>0?.4:0,2.5,duration,.65));
   }
   case 27->{ // Lateral wind blades, three offset wakes.
    for(int i=0;i<3;i++)p.add(arc(18,source.add(UP.mul(.21*i)),yaw+(i-1)*.27,r*(.8+i*.10),2.30,.34,w*.36,0xb0eee9,WHITE,.86,i*.6,2.4,duration,.76));
   }
   case 28->{ // Single massive axe strike, crack at the target.
    p.add(arc(20,end.add(UP.mul(.55)),aim,1.40,1.4,-2.4,w*1.35,0xcf9864,WHITE,.99,0,3.8,duration,.82));
    p.add(polygon(new V(c.dx(),c.dy()+.16,c.dz()),aim,1.1,4,1,.65,true,.16,0xf0bc8c,WHITE,.88,2,3.0,duration));
   }
   case 30->{ // Lotus petals and sequential inward petal slash.
    for(int i=0;i<3;i++)p.add(crescent(end,aim+i*2*Math.PI/3,1,.8+i*.08,w*.65,0xff83bd,WHITE,.95,i*1.1,2.8,duration,.86));
    p.add(polygon(new V(c.dx(),c.dy()+.14,c.dz()),aim,1.0,5,2,0,true,.09,rgb,WHITE,.8,1,3,duration));
   }
   case 31->{ // Twin lunar rings in opposite rotation.
    p.add(ring(27,UP.mul(.75),yaw,r*.86,0,0,true,w*.53,0xa99dff,WHITE,.92,0,3,duration));
    p.add(arc(26,source,yaw+Math.PI,r*.75,3.1,-.8,w*.37,0xf1c9ff,WHITE,.88,.6,2.7,duration,.8));
   }
   case 35->{ // Frost arrow plus distinct six-point ice shard at impact.
    p.add(line(25,source,end,aim,0,0,.085,0x75e6ff,WHITE,1,0,3,duration,.65));
    p.add(polygon(end,aim,.71,6,2,.2,false,.10,0x55baff,WHITE,.92,1.7,3,duration));
    p.add(crystal(end.add(UP.mul(-.75)),aim,.80,.21,rgb,WHITE,2.2,duration));
   }
   case 37->{ // Shadow arrow taper and a serrated dark eye.
    p.add(line(25,source,end,aim,.085,Math.PI,.115,0x554178,0xe3b8ff,.98,0,2.8,duration,.62));
    p.add(polygon(end,aim,.62,7,3,.15,false,.13,rgb,WHITE,.86,2.1,2.1,duration));
   }
   case 39->{ // Galactic sword: short piercing stellar trail and two spark nodes.
    p.add(helix(source,end,aim,.25,1.3,0,.12,rgb,WHITE,0,2.8,duration));
    p.add(line(22,source,end,aim,0,0,.095,0x879cff,WHITE,.96,0,2.4,duration,.68));
    p.add(polygon(end,aim,.55,5,2,0,false,.07,0xaef3ff,WHITE,.90,2,2.2,duration));
   }
   case 5->{ // sharp tapered lance, authoritative endpoint
    p.add(line(24,source,end,yaw,0,0,w*.54,rgb,WHITE,1,0,3,duration,.70));
    p.add(line(18,source,end,yaw,.18,Math.PI,w*.31,GOLD,light,.76,.8,3.3,duration,.6));
    p.add(polygon(end,yaw,.37,4,1,0,false,.08,rgb,WHITE,.74,3,2.2,duration));
   }
   case 7->{
    p.add(line(26,source,end,yaw,0,0,.105+g*.004,rgb,WHITE,1,0,3.3,duration,.57));
    p.add(ring(18,end,yaw,.48+g*.025,0,0,false,.07,rgb,light,.83,2.2,2.2,duration));
    p.add(polygon(end,yaw,.33,4,1,0,false,.065,GOLD,WHITE,.72,3.1,2,duration));
    if(c.charged())for(int i=0;i<3;i++){double a=i*2*Math.PI/3;V e=end.add(new V(.43*Math.cos(a),0,.43*Math.sin(a)));p.add(line(14,e.add(UP.mul(2.1)),e,yaw,0,0,.075,rgb,WHITE,.75,3.5+i*.7,3,duration,.5));}
   }
   case 8->{ // Layered icy sigil, six faceted spires and radial frost emblems.
    V floor=new V(c.dx(),c.dy()+.19,c.dz());double radius=PactStaffSpell.ultimate(f).radius();
    p.add(ring(28,floor,yaw,radius,0,0,true,.23,0x3c8fff,0xa4edff,.96,0,3.8,duration));
    p.add(ring(24,floor.add(UP.mul(.045)),yaw,radius*.82,0,.2,true,.11,0x87e8ff,WHITE,.94,.7,3.5,duration));
    p.add(polygon(floor.add(UP.mul(.085)),yaw,radius*.74,6,2,0,true,.13,rgb,0xc6f9ff,.93,.5,3.8,duration));
    p.add(polygon(floor.add(UP.mul(.09)),yaw,radius*.42,6,1,.52,true,.095,0x69cbfa,WHITE,.94,1.2,3.2,duration));
    int n=high?6:4;for(int i=0;i<n;i++){double a=i*2*Math.PI/n;V c0=floor.add(new V(Math.cos(a)*radius*.81,0,Math.sin(a)*radius*.81));
     double h=.82+g*.081+(i%2==0?.22:0),base=.22+g*.016;
     p.add(crystal(c0,a,h,base,0x2c8eec,0xb7f5ff,1.3+i*.14,duration));
     p.add(crystal(c0.add(side(a).mul(base*.75)),a+.65,h*.55,base*.57,rgb,WHITE,2.0+i*.13,duration));
     V glyph=floor.add(new V(Math.cos(a)*radius*.60,.03,Math.sin(a)*radius*.60));
     p.add(polygon(glyph,yaw+a,.25,4,1,.785,true,.065,0x84ddff,WHITE,.92,2.3,2.2,duration));
    }
   }
   case 9->{ // Two full flowing blood ribbons travel from the authoritative target to the caster.
    V a=end.add(UP.mul(.45)),b=source.add(UP.mul(.42));double width=w*1.17;
    p.add(drain(a,b,aim,.86,1.4,1.0,width,0xe51448,0xff8795,0,5,duration));
    p.add(drain(a,b,aim,-.72,1.1,1.7,width*.73,0xff3a65,0xffd1cf,.7,5.2,duration));
    if(high)p.add(drain(a,b,aim,.45,-.5,2.1,width*.38,0xff9b8f,WHITE,1.2,5.4,duration));
    V moon=source.add(UP.mul(1.07)).add(fwd(aim).mul(.32));
    p.add(ring(24,moon,aim,.91,0,0,false,.16,0xff526b,0xffad89,.91,.5,4.4,duration));
    p.add(ring(20,moon,aim,1.08,0,.2,false,.085,0xe44865,0xffdd9d,.86,1.4,3.5,duration));
    V ownFloor=UP.mul(.17);
    p.add(ring(24,ownFloor,aim,1.34,0,0,true,.145,0xf64a63,0xffc88a,.95,1.0,4.0,duration));
    p.add(polygon(ownFloor.add(UP.mul(.05)),aim,1.06,6,2,.5,true,.095,0xe74b66,0xffd7a8,.89,1.9,3.5,duration));
    p.add(crescent(moon,aim,1,.69,.34,0xfa4663,0xffd2a5,1,1.2,3,duration,.90));
    V floor=new V(c.dx(),c.dy()+.18,c.dz());
    p.add(ring(24,floor,aim,.95,0,0,true,.18,0xce1845,0xffa0a1,.90,1.2,3.7,duration));
    p.add(polygon(floor.add(UP.mul(.04)),aim,.65,6,2,.4,true,.095,0xd91541,0xff9f9f,.86,1.9,3.0,duration));
   }
   case 19->{V floor=new V(c.dx(),c.dy()+.12,c.dz());double radius=PactStaffSpell.ultimate(f).radius();
    p.add(ring(28,floor,yaw,radius,5,.3,true,.12,rgb,WHITE,.8,0,4,duration));
    p.add(polygon(floor.add(UP.mul(.03)),yaw,radius*.77,5,2,.3,true,.075,GOLD,light,.84,.7,4.4,duration));
    p.add(ring(22,floor.add(UP.mul(.51)),yaw,radius*.48,0,.4,true,.10,rgb,light,.61,2,4,duration));
   }
   case 26->{p.add(arc(26,source,yaw,r*1.09,2.5,-1.62,w*1.18,rgb,light,.94,0,3.3,duration,.80));
    p.add(arc(22,source.add(UP.mul(-.63)),yaw-.15,r*.89,2.18,-.45,w*.45,GOLD,WHITE,.86,1.0,3.8,duration,.72));
    if(c.charged())p.add(ring(23,new V(c.dx(),c.dy()+.18,c.dz()),yaw,1.0,5,0,true,.15,rgb,GOLD,.86,2.5,3.5,duration));
   }
   case 29->{p.add(line(26,source,end,yaw,.10,Math.PI*2,w*.67,rgb,light,1,0,3.4,duration,.82));
    p.add(line(22,source,end,yaw,-.27,Math.PI*4,w*.26,rgb,GOLD,.79,.65,3.4,duration,.70));
    p.add(ring(16,lerp(source,end,.8),yaw,.55,0,.5,false,.095,GOLD,WHITE,.72,2.7,2.5,duration));}
   case 32->{duration=Math.min(duration,12);p.add(arc(22,end,aim-.47,.98,2.18,1.28,w*.80,rgb,WHITE,.95,0,2.7,duration,.76));
    p.add(arc(22,end.add(UP.mul(.08)),aim+.55,.91,2.05,-1.14,w*.73,0xffaa82,WHITE,.95,.6,2.7,duration,.71));
    if(high)p.add(arc(16,end,aim+.72,.72,1.7,-.8,w*.26,rgb,light,.58,2.7,3,duration,.63));}
   case 33->{V floor=UP.mul(.14);double radius=Math.min(2.6,PactGearCatalog.range(f,g)*.42);
    p.add(polygon(floor,yaw,radius,4,1,Math.PI/4,true,.12,rgb,WHITE,.92,0,3.2,duration));
    p.add(polygon(floor.add(UP.mul(.035)),yaw,radius*.74,4,1,0,true,.08,GOLD,light,.85,.6,3.5,duration));
    p.add(arc(18,source,yaw+.45,radius*.88,2.2,-.8,.24,rgb,light,.82,1.1,3,duration,.7));}
   case 34->{ // spinning chakram lane and an orbit at the selected endpoint
    p.add(line(26,source,end,yaw,.45,Math.PI*1.5,.16,rgb,WHITE,.92,0,4,duration,.53));
    p.add(ring(26,end,yaw,.66,0,0,true,.17,rgb,light,.95,2,4,duration));
    p.add(polygon(end.add(UP.mul(.05)),yaw,.57,8,3,.3,true,.07,GOLD,WHITE,.79,3,4,duration));}
   case 36->{p.add(line(26,source,end,yaw,0,0,.11,rgb,WHITE,1,0,2.8,duration,.64));
    p.add(bolt(source,end,yaw,.29,5,.11,rgb,WHITE,.1,3,duration));
    V branch=lerp(source,end,.63);
    p.add(bolt(branch,end,yaw,.52,17,.075,rgb,light,1.5,2.2,duration));
    p.add(ring(23,end,yaw,.58,6,0,false,.09,rgb,WHITE,.74,2.7,2.9,duration));}
   case 38->{p.add(arc(26,source,yaw,r*1.04,2.95,.72,w*1.04,rgb,GOLD,.96,0,3.6,duration,.78));
    p.add(arc(22,source.add(UP.mul(.20)),yaw-.08,r*.82,2.54,-.72,w*.43,0x9851dc,WHITE,.80,1.0,3.1,duration,.72));
    p.add(arc(18,source.add(UP.mul(.45)),yaw+.2,r*.61,1.98,.37,w*.20,GOLD,WHITE,.64,2.1,2.8,duration,.71));}
   case 40->{p.add(line(26,source,end,yaw,.25,Math.PI*3,.23,rgb,GOLD,.91,0,3.1,duration,.59));
    V floor=new V(c.dx(),c.dy()+.16,c.dz());p.add(ring(24,floor,yaw,PactStaffSpell.ultimate(f).radius(),8,.2,true,.14,rgb,WHITE,.82,2.4,3.5,duration));
    int n=high?4:3;for(int i=0;i<n;i++){double a=i*2*Math.PI/n;V base=floor.add(new V(.51*Math.cos(a),0,.51*Math.sin(a)));p.add(line(16,base,base.add(UP.mul(1.7+g*.045)),yaw+a,.25,Math.PI*3,.15,rgb,GOLD,.78,3+i*.35,3.5,duration,.69));}}
   case 41->{ // branching lightning lane, visually flanks the actual strike without inventing hits
    V a=source.add(UP.mul(.38)),b=end.add(UP.mul(.48));
    p.add(line(26,a,b,aim,0,0,w*.46,0xfac15f,0xfff3c1,.99,0,2.8,duration,.90));
    p.add(bolt(a,b,aim,.68,3,.25,0x565bff,WHITE,.15,3,duration));
    p.add(bolt(a,b,aim,.60,21,.20,0x927aff,0xd4e0ff,.65,3.3,duration));
    for(int i=0;i<(high?4:2);i++){
     double t=.25+i*.17,sign=i%2==0?1:-1;
     V root=lerp(a,b,t),tips=root.add(side(aim).mul(sign*(.73+g*.065))).add(fwd(aim).mul(.47+i*.12)).add(UP.mul(i%2==0?.46:-.31));
     p.add(bolt(root,tips,aim+sign*.54,.34,12+i*7,.16,0x6f7cff,0xd6eaff,1.0+i*.35,2.8,duration));
    }
    p.add(ring(22,b,aim,.56,0,.3,false,.12,0x667dff,WHITE,.88,2.5,3.4,duration));
   }
   case 42->{p.add(line(28,source,end,yaw,0,0,.085+g*.004,rgb,WHITE,1,0,2.4,duration,.70));
    p.add(polygon(end,yaw,.54,4,1,0,false,.11,rgb,WHITE,.92,1.8,2.6,duration));
    p.add(polygon(end,yaw,.38,4,1,.785,false,.065,GOLD,WHITE,.71,2.6,2.3,duration));}
   default->{return blank();}
  }
  signature(p,c,source,end,yaw,aim,w,r,rgb,light,duration);
  // Upper grades receive understated engraved accents, independently timed.
  // These are at the source or along the cast silhouette, no fake extra targets.
  if(high&&f!=2&&f!=32){
   if(PactGearCatalog.active(f,g).shape()==PactGearCatalog.Shape.ARC)
    p.add(arc(18,source.add(UP.mul(.16)),yaw-.15,r*.98,1.77,.80,.065,GOLD,WHITE,.73,2,3.3,duration,.63));
   else if(PactGearCatalog.active(f,g).shape()==PactGearCatalog.Shape.RING)
    p.add(ring(26,UP.mul(.22),yaw,Math.min(3.0,PactGearCatalog.range(f,g)*.43)*.91,0,.5,true,.055,GOLD,WHITE,.66,1.9,4.5,duration));
   else p.add(line(18,source,end,yaw,.085,Math.PI*2,.058,GOLD,WHITE,.69,1.9,3.8,duration,.54));
  }
  return new Scene(List.copyOf(p),duration,motion);
 }
 /** Only real, server-confirmed ordinary hits request this localized burst. */
 static Scene impact(int f,int g,double yaw,boolean magic,int motion){
  if(!PactGearCatalog.weapon(f)||!PactGearCatalog.valid(f,g)||!Double.isFinite(yaw))return blank();
  int rgb=color(f,g),end=motion==2?8:6;var p=new ArrayList<Part>();
  V c=UP.mul(1.05);spark(p,c,yaw,g>=9?6:g>=5?5:3,.29+g*.029,rgb,GOLD,0,end);
  if(magic||g>=9)p.add(ring(14,c,yaw,.33+g*.014,magic?6:0,0,false,.07,rgb,WHITE,.69,1.0,2.0,end));
  return new Scene(List.copyOf(p),end,motion);
 }
 private static PactGearFxPlan.Vertex tint(PactGearFxPlan.Vertex v,double a){
  return new PactGearFxPlan.Vertex(v.x(),v.y(),v.z(),v.color(),(float)clamp(v.alpha()*a));
 }
 private static PactGearFxPlan.Quad tint(PactGearFxPlan.Quad q,double a){return quad(tint(q.a(),a),tint(q.b(),a),tint(q.c(),a),tint(q.d(),a));}
 private record Active(Part part,int from,int to,double head,double tail,double fade){}
 /** Frames are exact time-sliced portions of prebuilt native meshes. Each
  * concurrent scene can be decimated across active geometry independently. */
 static List<PactGearFxPlan.Quad> frame(Scene s,double age,int density,int cap){
  if(s==null||!Double.isFinite(age)||age<0||age>=s.lifetime||density>=2||cap<=0)return List.of();
  var active=new ArrayList<Active>();int total=0;
  for(var p:s.parts){
   double t=age-p.start;if(t<0||age>=p.end)continue;
   double head=s.motion==0?1:smooth((t+.22)/p.grow);
   double tail=s.motion==0?0:Math.max(0,head-p.trail);
   double fade=1-smooth((age-Math.max(p.start+p.grow,p.end*.40))/Math.max(.3,p.end-Math.max(p.start+p.grow,p.end*.40)));
   int n=p.quads.size()/2,from=(int)Math.floor(tail*n),to=Math.min(n,(int)Math.ceil(head*n));
   if(to<=from||fade<=0)continue;
   active.add(new Active(p,from,to,head*n,tail*n,fade));total+=(to-from)*2;
  }
  if(total==0)return List.of();
  int allowed=Math.min(cap,density==1?Math.max(2,(total+1)/2):total);
  var out=new ArrayList<PactGearFxPlan.Quad>(allowed);
  // Preserve continuous strip edges whenever there is capacity; when overloaded,
  // decimate even across all layers instead of starving the last actor/part.
  int cursor=0,next=0;for(var a:active){
   for(int i=a.from;i<a.to;i++)for(int flank=0;flank<2;flank++){
    if(out.size()>=allowed)return List.copyOf(out);
    if(cursor++!=next)continue;
    next=(int)((long)(out.size()+1)*total/allowed);
    var q=a.part.quads.get(i*2+flank);
    double lo=clamp(a.tail-i),hi=clamp(a.head-i);
    if(hi<=lo)continue;
    // Clip the leading/lagging segment without displacing any endpoint.
    var x=CelestialFxMotion.lerp(q.a(),q.b(),lo);var y=CelestialFxMotion.lerp(q.a(),q.b(),hi);
    var z=CelestialFxMotion.lerp(q.d(),q.c(),hi);var w=CelestialFxMotion.lerp(q.d(),q.c(),lo);
    out.add(tint(quad(x,y,z,w),a.fade));
   }
  }
  return List.copyOf(out);
 }
 /** Thin cross-oriented taper behind an actual tracked projectile. */
 static List<PactGearFxPlan.Quad> arrow(int f,int g,double vx,double vy,double vz,int density){
  if(density>=2||PactGearVisualProfile.arrow(f,g)==null||!PactGearFxPlan.finite(vx,vy,vz))return List.of();
  V v=new V(vx,vy,vz);double speed=v.len();if(speed<.17)return List.of();
  V axis=v.unit(),across=axis.cross(UP);if(across.len()<.1)across=axis.cross(new V(1,0,0));across=across.unit();V up=axis.cross(across).unit();
  double len=Math.min(3.6,speed*1.15),width=g>=9?.115:.071;int n=density==0?6:4,rgb=color(f,g);
  var p=new ArrayList<PactGearFxPlan.Quad>(n*2);
  for(V normal:List.of(across,up))for(int i=0;i<n;i++){
   double a=i/(double)n,b=(i+1)/(double)n,wa=width*(1-a),wb=width*(1-b);
   V ca=axis.mul(-len*a),cb=axis.mul(-len*b);
   p.add(quad(vertex(ca.add(normal.mul(wa)),rgb,.96*(1-a)),vertex(cb.add(normal.mul(wb)),rgb,.96*(1-b)),vertex(cb.sub(normal.mul(wb)),WHITE,.90*(1-b)),vertex(ca.sub(normal.mul(wa)),WHITE,.90*(1-a))));
  }
  return List.copyOf(p);
 }
 private PactCinematicGearFx(){}
}

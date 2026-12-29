package vn.isekai;

import java.util.*;
import static vn.isekai.PactCareerCatalog.Target.*;
import static vn.isekai.PactShadowFxPlan.*;

/**
 * Continuous translucent combat geometry (cosmetic only). Coordinates are relative
 * to the validated cast origin. A quad is a narrow ribbon / faceted crystal, not
 * a full opaque screen overlay. Distance, age, density and face count are bounded.
 */
final class PactCareerMeshPlan {
 static final int MAX_FACES=144, FRAME_FACES=384;
 static final double TAU=Math.PI*2;
 record V(double x,double y,double z){
  V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
  V mul(double k){return new V(x*k,y*k,z*k);}
  V sub(V v){return add(v.mul(-1));}
  V lerp(V v,double k){return add(v.sub(this).mul(k));}
  double norm(){return Math.sqrt(x*x+y*y+z*z);}
  boolean valid(){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
 }
 record Vertex(V p,int color,float alpha){}
 record Quad(Vertex a,Vertex b,Vertex c,Vertex d){}
 private static V v(double x,double y,double z){return new V(x,y,z);}
 private static final V ORIGIN=v(0,0,0);
 private static double clamp(double x,double a,double b){return Math.max(a,Math.min(b,x));}
 private static double smooth(double t){t=clamp(t,0,1);return t*t*(3-2*t);}
 private static int mix(int a,int b,double k){
  k=clamp(k,0,1);
  return ((int)Math.round((a>>16&255)*(1-k)+(b>>16&255)*k)<<16)|((int)Math.round((a>>8&255)*(1-k)+(b>>8&255)*k)<<8)|(int)Math.round((a&255)*(1-k)+(b&255)*k);
 }
 private static V polar(V c,double r,double a,double h){return c.add(v(r*Math.cos(a),h,r*Math.sin(a)));}
 private static V flat(V c,double f,double side,double h,double yaw){return c.add(v(Math.cos(yaw)*f-Math.sin(yaw)*side,h,Math.sin(yaw)*f+Math.cos(yaw)*side));}
 // Network gates already enforce Euclidean distance; keep real heights
 // instead of the old particle clamp that displaced a cliff-top hit.
 private static V boundedTarget(V p,double radius){
  double n=p.norm();return n>radius?p.mul(radius/n):p;
 }
 private static int segments(int density,int n){return density==0?n:Math.max(4,n*2/3);}
 private static class Painter {
  final List<Quad> q=new ArrayList<>(MAX_FACES); final int density,primary,accent; final double opacity; int cap=MAX_FACES;
  Painter(int density,int p,int a,double alpha){this.density=density;primary=p;accent=a;opacity=alpha;}
  Vertex vertex(V p,int color,double alpha){
   return new Vertex(p,color,(float)clamp(alpha*opacity,0,1));
  }
  void add(V a,V b,V c,V d,int fill,int edge,double center,double rim){
   if(q.size()>=cap||!a.valid()||!b.valid()||!c.valid()||!d.valid())return;
   q.add(new Quad(vertex(a,edge,rim),vertex(b,fill,center),vertex(c,fill,center),vertex(d,edge,rim)));
  }
  // Two layers plus thin pale center, all with translucent tapered edges.
  void strip(V a,V b,V offsetA,V offsetB,double intensity,int color,boolean hot){
   if(q.size()>=cap)return;
   if(a.sub(b).norm()<.001)return;
   add(a.add(offsetA),a,b,b.add(offsetB),color,color,intensity,0);
   add(a.sub(offsetA),a,b,b.sub(offsetB),color,color,intensity,0);
   if(hot&&density==0)add(a.add(offsetA.mul(.18)),a.sub(offsetA.mul(.18)),b.sub(offsetB.mul(.18)),b.add(offsetB.mul(.18)),mix(accent,0xffffff,.55),accent,intensity*.94,intensity*.65);
  }
  void ring(V center,double radius,double width,double angle,double sweep,int n,int corners,double phase,double strength,int color){
   if(q.size()>=cap)return;
   n=segments(density,n);
   // Adjacent segments share immutable endpoints. Keep the original vertex order.
   V prev=null,outer=null,inner=null;
   int tint=mix(color,accent,.28);
   for(int i=0;i<=n&&q.size()<cap;i++){
    double a=angle+sweep*(i/(double)n);
    double r=radius*(1-(corners>0?.075*(1+Math.cos(corners*a+phase)):0));
    double x=Math.cos(a),z=Math.sin(a),lo=Math.max(.02,r-width);
    V mid=center.add(v(r*x,0,r*z)),edge=center.add(v((r+width)*x,0,(r+width)*z)),base=center.add(v(lo*x,0,lo*z));
    if(i>0){
     add(outer,prev,mid,edge,color,color,strength,0);
     add(inner,prev,mid,base,tint,color,strength*.84,0);
    }
    prev=mid;outer=edge;inner=base;
   }
  }
  void rune(V center,double radius,int lobes,int twist,double age,double strength,int slot){
   if(q.size()>=cap)return;
   // Ring rim, counter-rotating inner polygon and discrete diamond/sigil marks.
   int n=segments(density,20);
   double rot=age*twist*.035+slot*.12;
   ring(center,radius,.035+radius*.018,rot,TAU,n,lobes,0,strength,primary);
   ring(center.add(v(0,.018,0)),radius*.74,.022+radius*.012,-rot,TAU,Math.max(8,lobes*2),0,0,strength*.76,accent);
   int count=density==0?Math.min(8,lobes):Math.min(6,lobes);
   for(int i=0;i<count;i++){
    if(q.size()>=cap)break;
    double a=rot+TAU*i/count;
    V tip=polar(center,radius*1.11,a,.026),in=polar(center,radius*.86,a,.026),
      left=polar(center,radius*.97,a-.08,.026),right=polar(center,radius*.97,a+.08,.026);
    add(in,left,tip,right,accent,primary,strength*.8,strength*.18);
   }
  }
  void slash(V center,double yaw,double r,double sweep,double tilt,double h,double t,double strength,int direction){
   if(q.size()>=cap)return;
   // Flowing crescent: tapered tip, curved center line and asymmetric blade depth.
   int n=segments(density,14);
   double start=yaw-sweep*.5+direction*(t-.35)*.35, shown=clamp(.28+t*1.25,.28,1);
   for(int i=0;i<n;i++){
    if(q.size()>=cap)break;
    double a=(double)i/n*shown,b=(i+1.)/n*shown;
    double theta=start+direction*sweep*a,th2=start+direction*sweep*b;
    double wa=.018+r*.12*Math.pow(Math.sin(Math.PI*a),1.3),wb=.018+r*.12*Math.pow(Math.sin(Math.PI*b),1.3);
    V p=polar(center,r,theta,h+tilt*Math.sin(Math.PI*(a-.5))),q=polar(center,r,th2,h+tilt*Math.sin(Math.PI*(b-.5)));
    strip(p,q,v(Math.cos(theta)*wa,wa*.38,Math.sin(theta)*wa),v(Math.cos(th2)*wb,wb*.38,Math.sin(th2)*wb),strength,primary,false);
   }
  }
  void beam(V start,V end,double t,double width,double curl,int turns,double strength,boolean reverse){
   if(q.size()>=cap)return;
   // True directed/target cue; directional bands never enlarge the damage ray.
   V delta=end.sub(start);double len=delta.norm();if(len<.05)return;
   double yaw=Math.atan2(delta.z,delta.x);
   V side=v(-Math.sin(yaw),0,Math.cos(yaw));
   int n=segments(density,13);
   double head=clamp(.18+t*1.35,.18,1),lo=Math.max(0,head-.52);
   for(int i=0;i<n;i++){
    if(q.size()>=cap)break;
    double u=lo+(head-lo)*i/n,w=lo+(head-lo)*(i+1)/n;
    double a=reverse?1-u:u,b=reverse?1-w:w;
    double lobe=Math.sin(Math.PI*a),lobe2=Math.sin(Math.PI*b);
    double ca=Math.sin(a*turns*TAU-t*4)*curl*lobe,cb=Math.sin(b*turns*TAU-t*4)*curl*lobe2;
    V p=start.lerp(end,a).add(side.mul(ca)).add(v(0,curl*.54*lobe*Math.cos(a*turns*TAU+t*4),0)),
      q=start.lerp(end,b).add(side.mul(cb)).add(v(0,curl*.54*lobe2*Math.cos(b*turns*TAU+t*4),0));
    double wa=width*(.2+.8*Math.sin(Math.PI*i/n)),wb=width*(.2+.8*Math.sin(Math.PI*(i+1)/n));
    strip(p,q,side.mul(wa),side.mul(wb),strength,primary,true);
    // One intersecting ribbon means the trace remains visible at a side angle.
    if(density==0&&i%2==0)strip(p,q,v(0,wa*.7,0),v(0,wb*.7,0),strength*.74,accent,false);
   }
  }
  void crystal(V position,double yaw,double height,double radius,double strength,int color){
   if(q.size()>=cap)return;
   // Three narrow translucent faces with hard facets, bright tip and fading foot.
   V top=position.add(v(.15*height*Math.cos(yaw),height,.15*height*Math.sin(yaw))), bottom=position;
   int sides=3;
   V[] middle=new V[sides];for(int i=0;i<sides;i++)middle[i]=polar(position,radius,yaw+i*TAU/sides,height*.34);
   for(int i=0;i<sides;i++){
    if(q.size()>=cap)break;
    V a=middle[i],b=middle[(i+1)%sides];
    add(bottom,a,top,b,mix(color,accent,i*.22),accent,strength*.86,strength*.14);
   }
  }
  void spark(V c,double yaw,double t,double radius,double strength){
   if(q.size()>=cap)return;
   int n=density==0?6:4;
   for(int i=0;i<n;i++){
    if(q.size()>=cap)break;
    double a=yaw+TAU*i/n, lift=.22+.27*(i%3);
    V start=polar(c,Math.max(.02,t*.19),a,lift*(1-t));
    V end=polar(c,radius*(.22+.78*t),a,lift+.08*t);
    V normal=v(-Math.sin(a)*.026,.024,Math.cos(a)*.026);
    strip(start,end,normal,normal.mul(.12),strength,accent,false);
   }
  }
  void uprights(V c,double radius,int count,double height,double spin,double strength,int slot){
   if(q.size()>=cap)return;
   count=density==0?count:Math.max(3,count/2);
   for(int j=0;j<count;j++){
    if(q.size()>=cap)break;
    double a=spin+TAU*j/count;
    V from=polar(c,radius,a,.10),end=polar(c,radius*(.72+.13*Math.cos(j)),a+.18,height*(.75+.25*Math.sin(j*1.7+spin)));
    crystal(from,a+slot*.27,end.y-from.y,.085+height*.045,strength,primary);
   }
  }
  void helix(V c,double radius,double h,double t,double twist,int n,int loops,double strength,boolean falling){
   if(q.size()>=cap)return;
   n=segments(density,n);for(int j=0;j<n;j++){
    if(q.size()>=cap)break;
    double a=j/(double)n,b=(j+1.)/n,y=falling?1-a:a,y2=falling?1-b:b;
    double ph=a*TAU*loops+twist+t*TAU,ph2=b*TAU*loops+twist+t*TAU;
    V p=polar(c,radius*(.44+.56*Math.sin(Math.PI*a)),ph,.05+h*y),q=polar(c,radius*(.44+.56*Math.sin(Math.PI*b)),ph2,.05+h*y2);
    strip(p,q,v(Math.cos(ph)*.05,.09,Math.sin(ph)*.05),v(Math.cos(ph2)*.05,.09,Math.sin(ph2)*.05),strength,primary,false);
   }
  }
 }
 /** A static server position may depict a genuine hit; a free miss has no target spark. */
 static List<Quad> frame(int kit,int slot,double age,int span,double dx,double dz,double range,List<V> target,int density,int motion,boolean cast,boolean impact){
  if(kit<0||kit>=32||kit==26||slot<0||slot>4||span<1||span>80||!Double.isFinite(age+dx+dz+range)||age<0||age>=span||density>=2||(!cast&&!impact)||target==null||target.size()>6)return List.of();
  var shape=PactCareerCatalog.target(kit,slot);var skill=PactCareerFxPlan.skill(kit,slot);var style=PactCareerFxPlan.style(kit);
  if(target.isEmpty()&&PactCareerCatalog.requiresTarget(kit,slot))return List.of();
  for(var hit:target)if(hit==null||!hit.valid()||hit.norm()>32.01)return List.of();
  var tars=target; // Validated within the same radius above.
  double yaw=Math.atan2(dz,dx),reach=clamp(range,1.25,32),phase=age/span;
  // Reduced movement still displays the geometry with slow transitions; full motion
  // uses a clear wind-up curve, strike and disappearing afterglow.
  double time=motion<=0?age*.22:motion==1?age*.62:age;
  double progress=motion<=0?.5+.5*phase:phase;
  double enter=.48+.52*smooth(age/2.3), fade=1-smooth((phase-.72)/.28);
  double power=slot==4?1:.86, radius=clamp(reach*.31,1.10,slot==4?3.65:2.50)*(.88+slot*.045);
  var p=new Painter(density,style.primary(),style.accent(),enter*fade*power*(density==1?.72:1));
  boolean aimed=shape==DIRECT||shape==CLUSTER||shape==CHAIN;
  V first=tars.isEmpty()?flat(ORIGIN,reach,0,0,yaw):tars.get(0);
  if(!tars.isEmpty()&&aimed&&Math.hypot(first.x,first.z)>.05)yaw=Math.atan2(first.z,first.x);
  V center=shape==CLUSTER||shape==DIRECT||shape==CHAIN?first:ORIGIN;
  // Aim/path cues only, never a hit marker on a free cast that missed.
  if(impact&&!tars.isEmpty())p.cap=MAX_FACES-Math.min(density==0?3:2,tars.size())*(shape==AID?16:density==0?12:8);
  if(cast){
   double rot=time*.065*style.twist(), bloom=.58+.42*smooth(phase/.25);
   // Signature is specific to the kit AND slot rather than an interchangeable ring.
   int lobes=style.lobes(),twist=style.twist();
   double runeR=(.52+slot*.09+lobes*.029)*bloom;
   // Small early caster seal never covers the screen; the main strike geometry is distinct.
   if(phase<.49)p.ring(v(0,.035,0),runeR,.028,rot,TAU,10,Math.min(9,lobes),slot*.37,.66*(1-smooth(phase/.60)),style.accent());
   V from=v(0,.98,0),end=first.add(v(0,.82,0));double strike=.50+.5*smooth(phase/.29);
   double r=radius*(.63+.37*smooth(phase/.40)),h=1.02+slot*.055;
   switch(skill.effect()){
    case HIT,PIERCE,HUNT -> p.beam(from,end,progress,.045+slot*.018,skill.effect()==PactJobSkills.Effect.HUNT?.19:.055,1+slot%2,.92,false);
    case DRAIN -> {
     p.beam(from,end,progress,.07+slot*.01,.3+slot*.026,2,.87,true);
     p.helix(ORIGIN,.66,1.80,progress,rot,10,2,.57,false);
    }
    case MARK -> {
     if(!tars.isEmpty())p.rune(center.add(v(0,.03,0)),.73*bloom,lobes,twist,time,.70,slot);
     p.beam(from,end,progress,.06,.12,1,.65,false);
    }
    case SWEEP,AMBUSH,EXECUTE -> {
     V c=skill.effect()==PactJobSkills.Effect.EXECUTE&&!tars.isEmpty()?first:ORIGIN;
     p.slash(c,yaw,r*(skill.effect()==PactJobSkills.Effect.AMBUSH?.82:1.14),skill.effect()==PactJobSkills.Effect.EXECUTE?Math.PI*1.6:2.65,.36+slot*.08,h,progress,.90,1);
     if(slot>=2||skill.effect()==PactJobSkills.Effect.AMBUSH)p.slash(c,yaw+.45,r*.78,2.1,-.29,h+.19,progress,.62,-1);
    }
    case DASH -> {
     // Existing skill does not carry measured post-dash coordinates. Short local
     // silhouette only; never predict the remote destination or draw through walls.
     p.beam(from,flat(ORIGIN,Math.min(2.2,reach),0,.58,yaw),progress,.095,.17,1,.86,false);
     p.slash(ORIGIN,yaw,1.16,2.35,.42,.54,progress,.73,1);
    }
    case FROST,SHATTER,ROOT -> {
     V c=shape==CONE?flat(ORIGIN,Math.min(2.7,reach*.31),0,.04,yaw):center.add(v(0,.045,0));
     p.rune(c,r,lobes,twist,time,.91,slot);
     double iceH=skill.effect()==PactJobSkills.Effect.ROOT?.65:skill.effect()==PactJobSkills.Effect.SHATTER?1.18:1.65;
     p.uprights(c,r*(.70+.20*progress),Math.min(9,lobes+2),iceH*strike,rot,.72,slot);
    }
    case WARD,RESOLVE,TAUNT -> {
     p.rune(ORIGIN.add(v(0,.04,0)),r*.78,lobes,twist,time,.85,slot);
     int n=segments(density,12);double elevation=skill.effect()==PactJobSkills.Effect.RESOLVE?1.45:1.1;
     for(int i=0;i<n;i++){
      double a=i*TAU/n+rot,b=(i+1)*TAU/n+rot;
      V a0=polar(ORIGIN,r*.76,a,.28),b0=polar(ORIGIN,r*.76,b,.28),a1=polar(ORIGIN,r*.64,a,elevation),b1=polar(ORIGIN,r*.64,b,elevation);
      p.add(a0,a1,b1,b0,style.accent(),style.primary(),.21,.03);
     }
     p.ring(v(0,elevation,0),r*.64,.036,rot,TAU,14,lobes,0,.62,style.accent());
    }
    case HEAL,CLEANSE,HASTE,INSPIRE -> {
     V c=shape==AID&&!tars.isEmpty()?first:ORIGIN;
     p.rune(c.add(v(0,.04,0)),r*.69,lobes,twist,time,.85,slot);
     boolean down=skill.effect()==PactJobSkills.Effect.CLEANSE;
     p.helix(c,r*.45,1.76,progress,rot,12,skill.effect()==PactJobSkills.Effect.INSPIRE?2:1,.66,down);
     if(skill.effect()==PactJobSkills.Effect.HASTE)p.slash(c,yaw+Math.PI,r*.57,1.6,-.21,.77,progress,.72,-1);
    }
    case BURN,DETONATE,ELEMENT,SACRIFICE -> {
     V c=center.add(v(0,.05,0));p.rune(c,r*.91,lobes,twist,time,.76,slot);
     p.helix(c,r*.75,(slot==4?2.6:1.72)*strike,progress,rot,14,skill.effect()==PactJobSkills.Effect.DETONATE?1:2,.82,false);
     p.uprights(c,r*.73,Math.min(7,lobes+1),skill.effect()==PactJobSkills.Effect.SACRIFICE?.88:1.30*strike,rot,.65,slot);
    }
    case VENOM,CORRODE,WEAKEN -> {
     V c=center.add(v(0,.03,0));p.rune(c,r*.85,lobes,twist,time,.70,slot);
     p.helix(c,r*.63,skill.effect()==PactJobSkills.Effect.WEAKEN?1.75:1.15,progress,rot,13,2,.71,skill.effect()!=PactJobSkills.Effect.VENOM);
     if(skill.effect()==PactJobSkills.Effect.CORRODE)p.uprights(c,r*.65,Math.min(6,lobes),.6,rot,.65,slot);
    }
    case PULL,PUSH -> {
     V c=center.add(v(0,.05,0));boolean pull=skill.effect()==PactJobSkills.Effect.PULL;
     p.ring(c,r*(pull?1-.57*progress:.35+.65*progress),.09,rot,TAU,20,0,0,.87,style.accent());
     p.helix(c,r*.58,1.40,progress,rot,13,2,.75,pull);
    }
    case PET -> {
     p.rune(ORIGIN.add(v(0,.05,0)),r*.72,lobes,twist,time,.81,slot);
     p.uprights(ORIGIN,r*.55,Math.min(7,lobes+2),1.35,rot,.80,slot);
     p.helix(ORIGIN,r*.38,1.90,progress,rot,12,1,.63,false);
    }
    case VEIL,FOCUS -> {
     p.ring(v(0,.06,0),r*.64*(skill.effect()==PactJobSkills.Effect.VEIL?1-.46*progress:.8+.18*progress),.045,rot,TAU,18,lobes,slot*.3,.76,style.primary());
     p.helix(ORIGIN,r*.49,1.85,progress,rot,14,2,.74,skill.effect()==PactJobSkills.Effect.VEIL);
    }
   }
   // Extra motif-specific silhouette makes careers with the same Effect read
   // differently even without color. Keep small near the point of effect.
   if(phase>.12&&p.q.size()<MAX_FACES-12){
    V c=center.add(v(0,.06,0));double strength=.43*(.5+.5*smooth(phase/.4));
    switch(style.motif()){
     case EDGE,CROSS -> p.slash(c,yaw+rot,r*.63,1.6,.42,.75,progress,strength,twist<0?-1:1);
     case ORBIT,HALO,WAVE -> p.ring(c.add(v(0,.35,0)),r*.69,.035,rot,TAU,9,lobes,0,strength,style.accent());
     case SPIRAL,VORTEX -> p.helix(c,r*.37,1.36,progress,rot,9,2,strength,twist<0);
     case RUNE,BLOOM -> p.ring(c,r*.82,.037,rot,TAU,9,lobes,slot*.29,strength,style.accent());
     case RAIN,FRACTURE,PILLAR -> p.uprights(c,r*.68,Math.min(5,lobes),.7+bloom*.37,rot,strength,slot);
    }
   }
  }
  p.cap=MAX_FACES;
  if(impact&&!tars.isEmpty()){
   // Use actual selected server targets; do not infer a hit from a free aim.
   boolean aid=shape==AID;
   int max=density==0?Math.min(3,tars.size()):Math.min(2,tars.size());
   for(int i=0;i<max&&p.q.size()<MAX_FACES-5;i++){
    V q=tars.get(i).add(v(0,aid?.08:.87,0));
    if(aid)p.ring(q,.37+.46*phase,.035,yaw,TAU,8,0,0,.68,style.accent());
    else p.spark(q,yaw+i*.3,Math.min(1,phase*2.1),.55+slot*.12,.86*(1-.65*phase));
   }
  }
  return List.copyOf(p.q);
 }
 /** Shadow packets carry existing exact fixed origin, offsets, visibility and
  * stop semantics. These motifs never add a marker at a predicted location. */
 static List<Quad> shadow(int kind,double age,int duration,double dx,double dz,double tx,double ty,double tz,int variant,int density,int motion,boolean cast,boolean impact){
  if(kind<0||kind>8||duration<1||duration>300||age<0||age>=duration||!Double.isFinite(age+dx+dz+tx+ty+tz)||density>=2||variant<0||variant>9||(!cast&&!impact))return List.of();
  double yaw=Math.atan2(dz,dx),t=age/duration,spin=age*(motion<=0?.024:motion==1?.05:.085),fade=kind==MARK||kind==CHARGE||kind==DASH?.9:1-smooth((t-.65)/.35);
  var p=new Painter(density,0x734bdf,0xe7dcff,fade*(density==1?.73:1));
  V at=boundedTarget(v(tx,ty,tz),17);
  if(cast)switch(kind){
   case VANISH,REVEAL -> {double r=kind==VANISH?1.08*(1-t)+.18:.22+t*1.4;p.rune(v(0,.04,0),r,5,-2,age,.82,variant%5);p.helix(ORIGIN,r*.58,1.75, t,spin,12,2,.81,kind==VANISH);}
   case STAB -> {p.beam(v(0,.82,0),at.add(v(0,.82,0)),t,.12,.08,1,.94,false);p.slash(at,yaw,1.02,2.62,.45,.78,t,.82,1);}
   case DASH -> {double norm=Math.hypot(tx,tz),traveled=Math.min(3,norm);if(norm>.01)yaw=Math.atan2(tz,tx);p.beam(flat(ORIGIN,-traveled,0,.38,yaw),v(0,.68,0),.72,.17,.12,1,.79,false);p.slash(ORIGIN,yaw,1.04,1.55,.32,.55,t,.57,-1);}
   case IMPACT -> {}
   case MARK -> {p.rune(v(0,.06,0),.73,5,1,age*.72,.57,variant%5);p.ring(v(0,1.65,0),.32,.025,spin,TAU,8,4,0,.56,0xe7dcff);}
   case BLINK -> {p.beam(v(0,.42,0),at.add(v(0,.46,0)),t,.085,.32,1,.84,false);p.ring(at.add(v(0,.06,0)),.31+.60*t,.045,spin,TAU,10,5,0,.83,0xe7dcff);}
   case COMBO -> {p.slash(ORIGIN,yaw+variant*1.04,1.18+.53*t,2.76,variant%2==0?.66:-.42,.77,t,.92,variant%2==0?1:-1);p.slash(ORIGIN,yaw+variant*1.04+.28,.94,1.8,-.31,.94,t,.57,-1);}
   case CHARGE -> {p.rune(v(0,.04,0),1.0+Math.min(1,age/60d)*1.45,6,2,age,.65,variant%5);p.ring(v(0,.06,0),7,.045,yaw-Math.acos(.64),2*Math.acos(.64),14,0,0,.46,0xe7dcff);p.helix(ORIGIN,.82,1.93,t,spin,10,2,.58,false);}
  }
  if(impact){
   if(kind==IMPACT){p.rune(at.add(v(0,.04,0)),.35+1.51*t,4,2,age,.84,variant%5);p.uprights(at,.40+1.0*t,6,1.24*(1-t)+.12,spin,.76,variant);}
   if(kind==STAB||kind==IMPACT||kind==COMBO)p.spark(kind==COMBO?v(0,.85,0):at.add(v(0,.84,0)),yaw,t,.70,.85);
  }
  return List.copyOf(p.q);
 }
 private PactCareerMeshPlan(){}
}

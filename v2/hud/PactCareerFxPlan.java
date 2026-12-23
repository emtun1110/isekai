package vn.isekai;

import java.util.*;
import static vn.isekai.PactCareerCatalog.Target.*;

/** Deterministic local geometry. No server entities, particles, or combat side effects. */
final class PactCareerFxPlan {
 enum Motif { EDGE, ORBIT, SPIRAL, RUNE, WAVE, RAIN, CROSS, FRACTURE, HALO, PILLAR, BLOOM, VORTEX }
 record Style(Motif motif,int lobes,int twist,int primary,int accent){}
 record Point(double x,double y,double z,boolean accent,float size){}
 enum Stage { SEAL, STRIKE, IMPACT, AFTERGLOW }
 private static Style s(Motif m,int l,int t,int p,int a){return new Style(m,l,t,p,a);}
 private static final Style[] STYLE={
  s(Motif.EDGE,3,1,0xc5ccd5,0xf5dd9d),s(Motif.ORBIT,4,2,0x8b74eb,0x9cf4ee),s(Motif.SPIRAL,3,-2,0x3c264d,0xc18af7),
  s(Motif.RAIN,4,1,0x6bab58,0xf2e3a3),s(Motif.HALO,5,1,0x81d9a4,0xeaf7d0),s(Motif.RUNE,5,2,0x3abfa8,0xc9f3ff),
  s(Motif.EDGE,5,2,0xa4b6c6,0xffedb0),s(Motif.VORTEX,4,-2,0xad263c,0xf17139),s(Motif.HALO,6,2,0x9e8554,0xf8d878),
  s(Motif.PILLAR,4,3,0xe84920,0xffd35c),s(Motif.FRACTURE,6,-1,0x54bfe2,0xe6faff),s(Motif.RUNE,4,-3,0x8150d8,0x85dfed),
  s(Motif.SPIRAL,5,-3,0x20182c,0xa78ae8),s(Motif.BLOOM,5,-2,0x57913d,0xc1ec65),s(Motif.CROSS,2,3,0xc44761,0xe4c9d9),
  s(Motif.EDGE,2,4,0x2a7b83,0xdeffc7),s(Motif.RUNE,7,1,0x587e37,0xf3bf6b),s(Motif.RAIN,6,-2,0x642d99,0xf2ad56),
  s(Motif.HALO,8,1,0xfbe3a1,0xffffff),s(Motif.WAVE,6,3,0xc352d8,0x7ff0ff),s(Motif.RUNE,8,2,0x378eb6,0xf1e8a5),
  s(Motif.VORTEX,5,-3,0x2b5360,0xb8e4bc),s(Motif.PILLAR,5,-2,0x971f37,0xeead66),s(Motif.BLOOM,7,3,0x57c6a4,0xe3b9ff),
  s(Motif.EDGE,7,3,0xc3ccd9,0xd9fdff),s(Motif.ORBIT,6,4,0x52bded,0xfaffd1),null,
  s(Motif.RAIN,8,2,0x5ab4ae,0xf1edef),s(Motif.SPIRAL,7,2,0x49bfb7,0xbbb0f4),s(Motif.BLOOM,8,-1,0xe8c65b,0xfff8d5),
  s(Motif.HALO,9,3,0xf6c254,0xf3f6ff),s(Motif.FRACTURE,7,-3,0x511b69,0xf06390)
 };
 private PactCareerFxPlan(){}
 static Style style(int kit){if(kit<0||kit>=STYLE.length||STYLE[kit]==null)throw new IllegalArgumentException("FX kit");return STYLE[kit];}
 /** Resolve the real kit and effect, rather than inventing a second combat catalog. */
 static PactJobSkills.Skill skill(int kit,int slot){
  var k=kit<6?PactJobSkills.kit(kit+1,-1):kit<24?PactJobSkills.kit((kit-6)/3+1,kit-6):PactJobSkills.journey(kit-23);
  return k.skills().get(slot);
 }
 static int span(int slot,int combatSpan){return Math.min(80,slot==4?Math.max(28,combatSpan+12):20);}
 static Stage stage(int age,int span){
  if(age<Math.max(2,span*.18))return Stage.SEAL;
  if(age<span*.55)return Stage.STRIKE;
  if(age<span*.80)return Stage.IMPACT;
  return Stage.AFTERGLOW;
 }
 // Ultimate pulses are keyed to actual registered burst ticks. The extra 12 ticks
 // are cosmetic settling only; no delayed damage or other combat calls are made here.
 static double burstPulse(int kit,int slot,int age,int duration){
  if(slot!=4||duration!=span(slot,PactCareerBurstPlan.forKit(kit).duration()))return 0;
  if(!skill(kit,slot).effect().needsMob()&&skill(kit,slot).targets()==0)return 0;
  double peak=0;for(var h:PactCareerBurstPlan.forKit(kit).hits()){
   int d=age-h.tick();
   if(d>=0&&d<=8)peak=Math.max(peak,(1-d/9.)*(.55+h.percent()/100.));
  }
  return peak;
 }
 private record Offset(double f,double s,double y){}
 private static Offset o(double f,double s,double y){return new Offset(f,s,y);}
 private static double clamp(double x,double low,double high){return Math.max(low,Math.min(high,x));}
 /** Effect-specific silhouette expressed in forward/side/up coordinates.
  * Directional effects use paths or blades, personal and aid effects use sigils,
  * and control/elemental effects use geometry showing pull, lift or collapse.
  */
 private static Offset action(PactJobSkills.Effect e,int i,int n,double u,double a,double t,double rad,double reach,double rise,int slot){
  double wave=Math.sin(a*3+t*6),sin=Math.sin(a),cos=Math.cos(a),f=cos*rad,s=sin*rad;
  return switch(e){
   case HIT -> o(reach*u*.92,Math.sin(Math.PI*u)*rad*.24,.85+.48*Math.sin(Math.PI*u));
   case SWEEP -> {double th=(u-.5)*2.75+t*.5;yield o(Math.cos(th)*rad*1.32,Math.sin(th)*rad*1.32,.70+.76*Math.sin(Math.PI*u));}
   case PIERCE -> o(reach*u,-Math.sin(Math.PI*u)*rad*.13*Math.signum(i%2-.5),.86+.15*Math.sin(a*2));
   case BURN -> o(f*(.58+u*.42),s*(.58+u*.42),.22+2.7*u+.24*wave);
   case DETONATE -> {double r=rad*(.28+.72*t)*(.65+.35*(i%3));yield o(cos*r,sin*r,.26+.7*Math.sin(Math.PI*t)+.2*(i%3));}
   case FROST -> {double r=rad*(.62+.38*Math.abs(Math.sin(3*a)));yield o(cos*r,sin*r,.15+1.9*(i%4)/3.);}
   case SHATTER -> {double r=rad*(.3+.72*t);yield o(cos*r+Math.copySign(.23,cos),sin*r,.34+2.1*(i%3)/2.*(1-t*.6));}
   case VENOM -> o(f*(1+.16*wave),s*(1+.16*wave),.20+1.32*(.5+.5*Math.sin(a*2+t*4)));
   case CORRODE -> o(f*(.9+.16*Math.signum(wave)),s*(.9+.16*Math.signum(wave)),.12+(i%4)*.19);
   case VEIL -> o(f*(1-t),s*(1-t),.22+1.4*(1-u)*(.6+.4*t));
   case AMBUSH -> {double x=(u-.5)*rad*2.15;yield o(x,x*Math.copySign(.78,i%2-.5),1.08+.6*Math.sin(Math.PI*u));}
   case DASH -> o(reach*u,Math.copySign(rad*(.13+.2*Math.sin(Math.PI*u)),i%2-.5),.50+.58*Math.sin(Math.PI*u));
   case WARD -> {double lat=(i%3+1)*Math.PI/7;yield o(cos*rad*Math.sin(lat),sin*rad*Math.sin(lat),.20+Math.cos(lat)*rad*.78);}
   case TAUNT -> {double th=(u-.5)*2.1;yield o(rad*Math.cos(th),rad*Math.sin(th),.30+1.5*(i%3)/2.);}
   case HEAL -> {double r=rad*(.22+.68*(.5+.5*Math.sin(a*5)));yield o(cos*r,sin*r,.35+1.40*u+rise*.25);}
   case CLEANSE -> {double r=rad*(1-.58*t);yield o(cos*r,sin*r,1.8*(1-u)+.16);}
   case HASTE -> {double k=2*u-1;yield o(-rad*Math.abs(k),Math.copySign(rad*(.28+.65*Math.abs(k)),k),.5+1.05*Math.abs(k));}
   case INSPIRE -> {double r=rad*(.50+.5*(i%3)/2.);yield o(cos*r,sin*r,.42+.48*Math.sin(a*2+t*4));}
   case PULL -> o(f*(1-.62*t),s*(1-.62*t),.30+1.3*t+.24*wave);
   case PUSH -> o(f*(.32+.68*t),s*(.32+.68*t),.30+.35*Math.sin(Math.PI*t));
   case WEAKEN -> o(f*.75,s*.75,.25+1.85*(1-u)*(1-.45*t));
   case EXECUTE -> {double k=(u-.5)*2;yield o(k*rad*.95,Math.signum(k)*rad*.42,.30+Math.sqrt(Math.max(0,1-k*k))*2.2);}
   case DRAIN -> {double k=1-u;yield o(reach*k,Math.sin(a*2+t*6)*rad*.25,.60+Math.sin(Math.PI*k)*1.10);}
   case RESOLVE -> {double k=.55+.41*(i%4==0?1:0);yield o(cos*rad*k,sin*rad*k,.12+.28*(i%5));}
   case MARK -> {double k=(i%6)/5.;double r=rad*(.42+.3*k);double an=(i/6)*Math.PI/2;yield o(Math.cos(an)*r,Math.sin(an)*r,.34+(i%3)*.35);}
   case HUNT -> {double k=clamp(u*(.72+.28*t),0,1);yield o(reach*k,Math.sin(a*2)*rad*.18*(1-k),1.0+.9*(1-k));}
   case ROOT -> {double k=.42+.36*(i%3)/2.;yield o(cos*rad*k,sin*rad*k,.08+1.35*Math.pow(i%4/3.,1.7));}
   case FOCUS -> {double th=a*.5;yield o(rad*Math.cos(th),.25*rad*Math.sin(th),.55+1.20*Math.abs(Math.sin(th)));}
   case PET -> {double r=rad*(.55+.35*Math.cos(a*4));yield o(cos*r,sin*r,.16+1.75*Math.sin(Math.PI*u));}
   case ELEMENT -> {double th=a+t*3+(i%3)*Math.PI*2/3;double r=rad*(.22+.78*u);yield o(Math.cos(th)*r,Math.sin(th)*r,.16+u*2.1);}
   case SACRIFICE -> {double r=rad*(.25+.75*u);yield o(cos*r,sin*r,.16+2.1*Math.sin(Math.PI*u)*(1-.4*t));}
  };
 }
 private static void add(List<Point> pts,Style style,double dx,double dz,double cx,double cy,double cz,Offset raw,double angle,double t,int i,int slot,Stage stage,double pulse,boolean accent){
  double f=raw.f,s=raw.s,y=raw.y;
  double w=Math.sin(angle*style.lobes+t*style.twist*4);
  f+=.10*w*Math.cos(angle);s+=.10*w*Math.sin(angle);
  // A career's geometric theme is superimposed on its real skill's silhouette.
  switch(style.motif){
   case EDGE -> y+=.17*w;
   case ORBIT -> {f+=.24*Math.cos(angle*2);s+=.24*Math.sin(angle*2);y+=.10*w;}
   case SPIRAL -> {f+=.18*Math.cos(angle*3+t*5);s+=.18*Math.sin(angle*3+t*5);y+=.32*t;}
   case RUNE -> {f+=.17*Math.signum(w)*Math.cos(angle);s+=.17*Math.signum(w)*Math.sin(angle);}
   case WAVE -> y+=.32*Math.sin(2*angle+t*5);
   case RAIN -> y+=.8*(1-t)*(i%3)/2.;
   case CROSS -> {f+=.23*Math.signum(w);s-=.23*Math.signum(w);}
   case FRACTURE -> {f+=.13*Math.signum(w);s-=.13*Math.signum(w);y+=.1*(i%3);}
   case HALO -> y+=.24+.12*Math.cos(angle)+.09*w;
   case PILLAR -> y+=.48*Math.abs(w);
   case BLOOM -> {f+=.22*w*Math.cos(angle);s+=.22*w*Math.sin(angle);}
   case VORTEX -> {f+=.26*Math.cos(angle+t);s+=.26*Math.sin(angle+t);y+=.2*t;}
  }
  float factor=stage==Stage.AFTERGLOW?.75f:stage==Stage.SEAL?.85f:1.08f;
  float size=(float)clamp((accent?.86:1.04)*factor+(slot==4?.24:0)+pulse*.23,.40,1.7);
  pts.add(new Point(cx+dx*f-dz*s,clamp(cy+y,-5.5,9),cz+dz*f+dx*s,accent,size));
 }
 static List<Point> frame(int kit,int slot,int age,int duration,double dx,double dz,double tx,double ty,double tz,double range){
  return frame(kit,slot,age,duration,dx,dz,tx,ty,tz,range,true);
 }
 static List<Point> frame(int kit,int slot,int age,int duration,double dx,double dz,double tx,double ty,double tz,double range,boolean actualTarget){
  if(slot<0||slot>=5||age<0||duration<1||age>=duration||age%2!=0)return List.of();
  var style=style(kit);var target=PactCareerCatalog.target(kit,slot);var effect=skill(kit,slot).effect();
  if(!Double.isFinite(dx)||!Double.isFinite(dz)||!Double.isFinite(tx)||!Double.isFinite(ty)||!Double.isFinite(tz)||!Double.isFinite(range))return List.of();
  double len=Math.hypot(dx,dz);if(len<.01){dx=1;dz=0;}else{dx/=len;dz/=len;}
  // A missed free cast keeps its own motif and aims at the look direction;
  // this point is cosmetic, not a target or a new damage recipient.
  if(!actualTarget&&(target==DIRECT||target==CLUSTER||target==CHAIN)){
   double aim=clamp(range,1.5,23);tx=dx*aim;tz=dz*aim;ty=0;
  }
  double norm=Math.hypot(tx,tz);if(norm>23){tx*=23/norm;tz*=23/norm;}ty=clamp(ty,-5,5);
  double dist=Math.hypot(tx,tz);
  if((target==DIRECT||target==CHAIN||target==CLUSTER)&&dist>.1){dx=tx/dist;dz=tz/dist;}
  final double t=age/(double)duration;
  Stage stage=stage(age,duration);
  double reach=clamp(range,1.5,23),travel=target==DIRECT&&dist>.1?dist:reach;
  double pulse=burstPulse(kit,slot,age,duration);
  double rad=Math.min(slot==4?4.5:2.65,reach*.47)*(.82+slot*.045)+pulse*.24;
  boolean directional=switch(effect){case HIT,PIERCE,DASH,HUNT,DRAIN->true;default->false;};
  double cx=(target==CLUSTER||target==CHAIN||target==DIRECT&&!directional)?tx:0;
  double cz=(target==CLUSTER||target==CHAIN||target==DIRECT&&!directional)?tz:0;
  double cy=(target==CLUSTER||target==CHAIN||target==DIRECT&&!directional)?ty*.70:0;
  // Directed trails begin at caster; impact scenes gather around the real target.
  if(directional){cx=cz=cy=0;}
  var pts=new ArrayList<Point>(36);
  if(stage==Stage.SEAL){
   // A quick opening seal uses each skill's own number of corners and expansion.
   // It is an opening cue, not a second hit or delayed attack.
   for(int i=0;i<16;i++){
    double a=2*Math.PI*i/16+style.twist*.15+t*2,corner=.76+.24*Math.cos(a*(slot+3));
    double r=rad*(.44+.48*t)*corner;double y=.18+(i%4==0?.22:0);
    add(pts,style,dx,dz,0,0,0,o(Math.cos(a)*r,Math.sin(a)*r,y),a,t,i,slot,stage,pulse,i%2==0);
   }
   // Immediate cast silhouette remains visible from frame zero (hit already occurred).
   for(int i=0;i<12;i++){
    double u=i/11.,a=i*Math.PI/6+t*style.twist;
    var q=action(effect,i,12,u,a,t,rad*.80,travel,ty,slot);
    add(pts,style,dx,dz,cx,cy,cz,q,a,t,i,slot,stage,pulse,i%3==0);
   }
  }else if(stage==Stage.STRIKE||stage==Stage.IMPACT){
   int n=slot==4?26:24;
   for(int i=0;i<n;i++){
    double u=i/(double)(n-1),a=i*2*Math.PI/n+t*style.twist*.65+slot*.19;
    double r=rad*(stage==Stage.IMPACT?.92+.20*t:.72+.28*t);
    var q=action(effect,i,n,u,a,t,r,travel,ty,slot);
    // Preserve local height on true directed travel to elevated targets.
    if(directional&&dist>.1)q=o(q.f,q.s,q.y+ty*clamp(q.f/Math.max(.1,travel),0,1)*.80);
    add(pts,style,dx,dz,cx,cy,cz,q,a,t,i,slot,stage,pulse,i%3==0);
   }
   if(slot==4||stage==Stage.IMPACT){
    double burstX=target==DIRECT||target==CHAIN||target==CLUSTER?tx:0,
           burstZ=target==DIRECT||target==CHAIN||target==CLUSTER?tz:0,
           burstY=target==DIRECT||target==CHAIN||target==CLUSTER?ty*.7:0;
    int count=slot==4?10:8;
    for(int i=0;i<count;i++){
     double a=i*2*Math.PI/count-t*style.twist, r=rad*(.45+.5*t+pulse*.17);
     // Alternating corners make the finisher read as a coherent sigil instead of random sparks.
     add(pts,style,dx,dz,burstX,burstY,burstZ,o(Math.cos(a)*r,Math.sin(a)*r,.16+Math.abs(Math.sin(a*(slot+3)))*.67),a,t,i,slot,stage,pulse,true);
    }
   }
  }else{
   for(int i=0;i<(slot==4?18:12);i++){
    double a=i*2*Math.PI/(slot==4?18:12)+style.twist*.45+t*2;
    double r=rad*(1+.12*t)*(.82+.18*Math.cos(a*(slot+3)));
    double x=directional&&dist>.1?tx:cx, z=directional&&dist>.1?tz:cz,y=directional&&dist>.1?ty*.7:cy;
    add(pts,style,dx,dz,x,y,z,o(Math.cos(a)*r,Math.sin(a)*r,.13+.52*(1-t)*(i%3)),a,t,i,slot,stage,pulse,i%2==0);
   }
  }
  return pts;
 }
}

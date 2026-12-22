package vn.isekai;

import java.util.*;
import static vn.isekai.PactCareerCatalog.Target.*;

/** Deterministic local geometry. No server entities, particles, or combat side effects. */
final class PactCareerFxPlan {
 enum Motif { EDGE, ORBIT, SPIRAL, RUNE, WAVE, RAIN, CROSS, FRACTURE, HALO, PILLAR, BLOOM, VORTEX }
 record Style(Motif motif,int lobes,int twist,int primary,int accent){}
 record Point(double x,double y,double z,boolean accent){}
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
 static List<Point> frame(int kit,int slot,int age,int duration,double dx,double dz,double tx,double ty,double tz,double range){
  if(slot<0||slot>=5||age<0||duration<1||age>duration||age%2!=0)return List.of();
  var style=style(kit);var target=PactCareerCatalog.target(kit,slot);
  double len=Math.hypot(dx,dz);if(len<.01){dx=1;dz=0;}else{dx/=len;dz/=len;}
  double norm=Math.hypot(tx,tz);if(norm>23){tx*=23/norm;tz*=23/norm;}ty=Math.max(-5,Math.min(5,ty));
  if(target==DIRECT&&norm>.1){dx=tx/Math.hypot(tx,tz);dz=tz/Math.hypot(tx,tz);}
  final double phase=(double)age/duration;
  double reach=Math.min(23,Math.max(1.5,range)),radius=Math.min(slot==4?5.2:3.2,reach*.55);
  double centerX=(target==CLUSTER||target==CHAIN||target==DIRECT)?tx:0;
  double centerZ=(target==CLUSTER||target==CHAIN||target==DIRECT)?tz:0;
  double centerY=(target==CLUSTER||target==CHAIN||target==DIRECT)?ty*.7:0;
  var pts=new ArrayList<Point>(36);
  for(int i=0;i<20;i++){
   double a=2*Math.PI*i/20+phase*style.twist*.7;
   double u=i/19.,wave=Math.sin(a*style.lobes+phase*style.twist*2);
   double x,z,y,rad=radius*(.65+.35*phase);
   switch(target){
    case DIRECT,LINE -> {double q=Math.min(1,u+.16*phase);double distance=target==DIRECT?Math.min(23,Math.max(1,norm)):reach;
      x=dx*distance*q-dz*.35*wave;z=dz*distance*q+dx*.35*wave;y=.75+Math.sin(a)*.25;}
    case CONE -> {double fan=(u-.5)*1.9+Math.atan2(dz,dx);x=Math.cos(fan)*rad*(1.25+.5*phase);z=Math.sin(fan)*rad*(1.25+.5*phase);y=.5+.35*wave;}
    case RING,CLUSTER,CHAIN -> {x=centerX+Math.cos(a)*rad;z=centerZ+Math.sin(a)*rad;y=centerY+.3+.35*wave;}
    default -> {x=Math.cos(a)*rad;z=Math.sin(a)*rad;y=.18+1.4*Math.max(0,Math.sin(Math.PI*u));}
   }
   // Motif shapes alter geometry as well as color, allowing distinct readable silhouettes.
   switch(style.motif){
    case EDGE -> y+=.45*Math.sin(Math.PI*u)*Math.signum(wave);
    case ORBIT -> {x+=.38*Math.cos(a*2);z+=.38*Math.sin(a*2);y+=.35*wave;}
    case SPIRAL -> {x+=.35*Math.cos(a*3+phase*6);z+=.35*Math.sin(a*3+phase*6);y+=u*1.15;}
    case RUNE -> {double k=.22*Math.signum(wave);x+=Math.cos(a)*k;z+=Math.sin(a)*k;}
    case WAVE -> y+=.6*Math.sin(2*a+phase*8);
    case RAIN -> y+=1.7*(1-phase)*(1-u);
    case CROSS -> {x+=dx*.45*Math.signum(wave);z+=dz*.45*Math.signum(wave);y+=.6*Math.abs(wave);}
    case FRACTURE -> {x+=.2*Math.signum(wave);z-=.2*Math.signum(wave);y+=.15+i%3*.22;}
    case HALO -> y+=.8+.35*Math.cos(a);
    case PILLAR -> y+=2.5*Math.sin(Math.PI*u)*(1-phase*.5);
    case BLOOM -> {x+=Math.cos(a)*.5*wave;z+=Math.sin(a)*.5*wave;y+=.45*Math.abs(wave);}
    case VORTEX -> {x+=Math.cos(a+phase)*.55;z+=Math.sin(a+phase)*.55;y+=.9*u;}
   }
   pts.add(new Point(x,y,z,i%3==0));
  }
  if(slot==4)for(int j=0;j<12;j++){
   double a=j*Math.PI/6+phase*style.twist;
   double r=radius*(.4+.6*phase);
   pts.add(new Point(centerX+Math.cos(a)*r,centerY+.18+Math.abs(Math.sin(a*style.lobes))*phase,centerZ+Math.sin(a)*r,true));
  }
  return pts;
 }
}

package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.V;
import vn.isekai.PactCareerMeshPlan.Quad;
import vn.isekai.PactCareerMeshPlan.Vertex;
import static vn.isekai.HeroConcept.*;
/** Sculpted, shader-free skill accents. Renderer only: never queries world state or creates a target. */
final class ArtDirector {
 enum Shape { CUT, LANCE, GUARD, WAVE, SPIRAL, CRYSTAL, COVER, BLOOM, TETHER, FLOCK, FALL, PULSE, GATE, FRACTURE, ORBIT, MIST, BEAST, SOUND }
 record Design(Shape shape,double width,double tall,double skew,int lobes){}
 static Design d(Shape s,double w,double h,double lean,int n){return new Design(s,w,h,lean,n);}
 // Authored silhouette/material/motion intent per signature, not random choice or hue substitution.
 static Design design(String kind){return switch(kind){
 case "cut"->d(Shape.CUT,1.38,.92,.14,1);
 case "dagger"->d(Shape.CUT,.64,.80,-.62,1);
 case "axe"->d(Shape.CUT,1.14,1.30,.76,2);
 case "moon"->d(Shape.CUT,1.68,1.16,-.24,1);
 case "fan"->d(Shape.CUT,1.52,.72,.28,3);
 case "cross"->d(Shape.CUT,1.20,.88,.88,2);
 case "split"->d(Shape.FRACTURE,1.46,.85,-.51,2);
 case "blades"->d(Shape.CUT,1.72,1.16,.55,3);
 case "swords"->d(Shape.FALL,1.55,1.76,.22,3);
 case "arrow"->d(Shape.LANCE,.23,.72,.08,1);
 case "spear"->d(Shape.LANCE,.43,1.18,-.18,1);
 case "ray"->d(Shape.LANCE,.58,.95,.06,2);
 case "dash"->d(Shape.LANCE,.83,.40,-.92,2);
 case "track"->d(Shape.LANCE,.37,.48,.30,3);
 case "guard"->d(Shape.GUARD,.91,1.31,.14,1);
 case "shield"->d(Shape.GUARD,1.06,1.53,-.20,2);
 case "wall"->d(Shape.GUARD,1.48,1.43,.12,3);
 case "fortress"->d(Shape.COVER,1.48,1.77,.08,4);
 case "dome"->d(Shape.COVER,1.50,1.58,.22,3);
 case "wave"->d(Shape.WAVE,1.68,.64,.20,2);
 case "gust"->d(Shape.WAVE,1.50,.44,-.62,3);
 case "tide"->d(Shape.WAVE,1.84,.91,.62,3);
 case "roar"->d(Shape.WAVE,1.39,.96,-.26,2);
 case "spiral"->d(Shape.SPIRAL,1.04,1.46,.20,2);
 case "twist"->d(Shape.SPIRAL,.93,1.31,-.56,3);
 case "well"->d(Shape.SPIRAL,1.27,.82,.71,2);
 case "storm"->d(Shape.SPIRAL,1.57,1.66,-.82,3);
 case "frost"->d(Shape.CRYSTAL,.65,.83,.18,3);
 case "prism"->d(Shape.CRYSTAL,.92,1.46,-.22,3);
 case "snow"->d(Shape.FALL,1.32,1.57,.53,4);
 case "bone"->d(Shape.CRYSTAL,.89,1.31,.73,3);
 case "veil"->d(Shape.MIST,1.07,1.39,-.36,3);
 case "fog"->d(Shape.MIST,1.60,.57,.19,3);
 case "cloak"->d(Shape.MIST,1.12,1.76,.31,2);
 case "rot"->d(Shape.MIST,1.41,.82,-.72,4);
 case "ember"->d(Shape.BLOOM,.75,.89,.51,3);
 case "burst"->d(Shape.FRACTURE,1.20,1.09,.29,4);
 case "flare"->d(Shape.BLOOM,1.04,1.43,-.32,4);
 case "sacrifice"->d(Shape.BLOOM,1.24,1.10,.83,3);
 case "lotus"->d(Shape.BLOOM,1.48,1.25,-.07,5);
 case "wash"->d(Shape.BLOOM,1.15,.82,.18,4);
 case "fountain"->d(Shape.BLOOM,1.01,1.64,.42,5);
 case "blessing"->d(Shape.BLOOM,.95,1.30,-.38,3);
 case "bind"->d(Shape.TETHER,.76,1.07,.12,3);
 case "siphon"->d(Shape.TETHER,.49,1.15,-.75,2);
 case "pact"->d(Shape.TETHER,1.03,1.40,.65,3);
 case "venom"->d(Shape.TETHER,.61,.68,-.44,3);
 case "flock"->d(Shape.FLOCK,1.34,1.12,.30,4);
 case "feather"->d(Shape.FLOCK,1.05,1.43,-.22,3);
 case "wing"->d(Shape.FLOCK,1.79,1.40,.61,4);
 case "soul"->d(Shape.FLOCK,.88,1.30,-.69,3);
 case "souls"->d(Shape.FLOCK,1.53,1.53,.72,5);
 case "rain"->d(Shape.FALL,1.71,1.96,-.36,5);
 case "stars"->d(Shape.FALL,1.18,2.04,.78,4);
 case "shock"->d(Shape.FRACTURE,1.50,.42,-.67,4);
 case "melt"->d(Shape.PULSE,1.36,.16,.20,3);
 case "mark"->d(Shape.PULSE,.63,.46,.34,2);
 case "trap"->d(Shape.FRACTURE,.86,.37,.14,4);
 case "seal"->d(Shape.GATE,.93,.86,-.15,3);
 case "hex"->d(Shape.GATE,.92,1.15,.62,3);
 case "rift"->d(Shape.GATE,1.10,1.79,-.42,4);
 case "eclipse"->d(Shape.GATE,1.48,1.49,.35,3);
 case "halo"->d(Shape.ORBIT,1.14,1.32,.05,2);
 case "orbit"->d(Shape.ORBIT,1.40,1.12,.62,3);
 case "focus"->d(Shape.ORBIT,.83,1.01,-.52,2);
 case "crown"->d(Shape.ORBIT,1.22,1.64,.24,4);
 case "step"->d(Shape.PULSE,.88,.24,-.58,2);
 case "beast"->d(Shape.BEAST,1.19,.93,.32,3);
 case "hunt"->d(Shape.BEAST,1.39,1.03,-.52,4);
 case "chord"->d(Shape.SOUND,1.29,1.09,.43,3);
 case "echo"->d(Shape.SOUND,1.09,.68,-.42,2);
 case "song"->d(Shape.SOUND,1.48,1.35,.19,4);
 default->null;};}
 static final Design[] DESIGNS=new Design[160];
 static {for(int i=0;i<DESIGNS.length;i++){Score q=Score.all[i];if(q!=null)DESIGNS[i]=design(q.kind());}}
 // Width envelopes are invariant across casts. Share immutable edge vertices.
 static final double[][] TAPER=new double[14][];
 static {
  for(int n=1;n<TAPER.length;n++){
   double[] a=TAPER[n]=new double[n+1];
   for(int i=0;i<=n;i++)a[i]=.016+.984*Math.pow(Math.max(0,sin(PI*(i/(double)n))),.71);
  }
 }
 interface Curve { V at(double u); }
 // Soft-edged beveled silks: shared endpoints across segments, no disconnected quads, fading edges.
 static void silk(List<Quad> aList,Curve c,V bias,double width,int n,int dark,int light,double opacity){
  width*=2.05;
  V[] pts=new V[n+1];for(int j=0;j<=n;j++)pts[j]=c.at(j/(double)n);
  Vertex prev=null,pr=null,pl=null;double sx=0,sy=0,sz=0;
  for(int i=0;i<=n;i++){
   double u=i/(double)n;V center=pts[i],a=pts[Math.max(0,i-1)],b=pts[Math.min(n,i+1)];
   double tx=b.x()-a.x(),ty=b.y()-a.y(),tz=b.z()-a.z(),norm=Math.sqrt(tx*tx+ty*ty+tz*tz);
   if(norm>1e-8){tx/=norm;ty/=norm;tz/=norm;}else{tx=0;ty=1;tz=0;}
   double x=ty*bias.z()-tz*bias.y(),y=tz*bias.x()-tx*bias.z(),z=tx*bias.y()-ty*bias.x();
   if(i>0){
    double dot=sx*tx+sy*ty+sz*tz,px=sx-dot*tx,py=sy-dot*ty,pz=sz-dot*tz;
    if(px*px+py*py+pz*pz>.0025){x=px;y=py;z=pz;}
   }
   double len=Math.sqrt(x*x+y*y+z*z);
   if(len<.001){if(Math.abs(ty)<.85){x=-tz;y=0;z=tx;}else{x=0;y=tz;z=-ty;}len=Math.sqrt(x*x+y*y+z*z);}
   if(len<1e-8){x=0;y=0;z=1;len=1;}
   if(i>0&&x*sx+y*sy+z*sz<0)len=-len;
   sx=x/len;sy=y/len;sz=z/len;
   double taper=TAPER[n][i],fade=opacity*(.20+.80*ease(taper)),r=width*taper;
   V left=xyz(center.x()+sx*r,center.y()+sy*r,center.z()+sz*r),right=xyz(center.x()-sx*r,center.y()-sy*r,center.z()-sz*r);
   Vertex vl=v(left,dark,fade*.2),vr=v(right,dark,fade*.2),vc=v(center,light,fade);
   if(i>0){
    aList.add(new Quad(pl,vl,vc,prev));
    aList.add(new Quad(prev,vc,vr,pr));
   }
   prev=vc;pl=vl;pr=vr;
  }
 }
 static List<Quad> apply(List<Quad> old,int k,int slot,double age,int duration,double dx,double dz,double range,List<V> targets,int mode,int motion,boolean cast,boolean impact,V view){
  if(k<0||k>=32||k==26||slot<0||slot>4||mode!=0||FrameBudget.quality!=0||
   !cast&&!impact||duration<1||duration>80||age<=0||age>=duration||
   !Double.isFinite(age+dx+dz+range)||targets==null||targets.size()>6||view!=null&&!view.valid())return old;
  for(V v:targets)if(!valid(v))return old;
  if(old.isEmpty()&&(!(old instanceof SigilFx.Batch b)||b.decals.isEmpty()))return old;
  Score score=Score.all[k*5+slot];if(score==null)return old;Design p=DESIGNS[k*5+slot];if(p==null)return old;
  double t=age/duration;
  boolean directed=impact&&!targets.isEmpty();
  if(!cast)return old;
  double lod=Flow49.distance(view,targets,directed),fade=Flow49.visibility(lod);
  if(fade<.01)return old;
  double growth=ease((t-Math.max(.025,score.start()*.56))/.24),decay=1-ease((t-.68)/.30);
  double opacity=growth*decay*fade;if(opacity<.018)return old;
  double motionScale=motion==0?0:motion==1?.55:1;
  double drift=motionScale*ease((t-.13)/.55);
  V forward=norm(xyz(dx,0,dz),xyz(1,0,0)),side=xyz(-forward.z(),0,forward.x());
  var kind=PactCareerCatalog.target(k,slot);
  boolean personal=kind==PactCareerCatalog.Target.SELF||kind==PactCareerCatalog.Target.AID;
  boolean travel=p.shape==Shape.CUT||p.shape==Shape.LANCE||p.shape==Shape.WAVE||p.shape==Shape.BEAST;
  // A stationary seal is born at its destination. Projectiles follow a continuous eased arc.
  V anchor=O;
  if(!personal&&directed){
    V dest=targets.get(0);
    if(travel&&motion!=0){
      double u=ease((t-.09)/.52),lift=sin(PI*u)*motionScale;
      anchor=point(O,dest,u,UP,lift*(p.shape==Shape.BEAST?.86:.28),side,lift*(score.beat()<0?-.16:.16));
    }else anchor=dest;
  }else if(travel&&!personal)anchor=forward.mul(clamp(range,1,4)*(.09+.37*drift));
  final V c=anchor;
  opacity*=Flow49.closeFade(view,c);
  double beat=Math.abs(score.beat()),sign=score.beat()<0?-1:1;
  double overall=(1.03+.16*slot)*(.62+.38*growth);
  double radius=p.width*overall,height=p.tall*overall;
  // Explicit Score timing and rhythm plus 31 profession-specific proportions preserve identity.
  final double angle=p.skew+sign*(.16+.085*beat)*drift+(k%5-2)*.055;
  final double roll=motionScale*(.12+.028*beat)*sin(t*PI*2+p.skew);
  int tint=score.color(),bright=mix(tint,0xfff9ed,.75),dark=mix(tint,0x0a1026,.20);

  int lobes=Math.min(3,p.lobes);
  int ribbons=switch(p.shape){
   case CUT,LANCE->Math.min(2,lobes);
   case MIST->3;
   case BLOOM,FALL,FRACTURE->Math.min(4,p.lobes);
   case FLOCK,BEAST->Math.min(3,lobes)*2;
   case CRYSTAL->1;
   default->2;
  };
  int fixed=p.shape==Shape.GUARD?4:p.shape==Shape.BEAST?6:0;
  int segments=Math.min(!impact?7:targets.size()>1?7:13,(64-old.size()-fixed)/Math.max(2,ribbons*2));
  if(segments<2)return old;
  double detail=fade*(1-.60*ease((lod-10)/12));
  segments=Math.min(segments,Math.max(4,(int)Math.round(13*detail)));
  var art=new ArrayList<Quad>(Math.min(64,2*ribbons*segments+fixed));
  switch(p.shape){
   case CUT -> {
    for(int j=0;j<Math.min(2,lobes);j++){final int f=j;silk(art,u->{double z=(-1.30+2.67*u)+angle+(f==1?PI*.53:0);
     return local(c,forward,side,.36+radius*.65*cos(z),.94+height*sin(z)*(.85+.15*growth),radius*.55*sin(z+roll));},side,.19*overall,segments,dark,bright,opacity*.94);}
   }
   case LANCE -> {
    for(int j=0;j<Math.min(2,lobes);j++){final int f=j;silk(art,u->local(c,forward,side,(u-.17)*height*2.8,.71+height*.20*sin(PI*u),radius*(f==0?1:-1)*sin(PI*u+angle)*(.7+.3*drift)),UP,.085*overall,segments,dark,bright,opacity*.9);}
   }
   case GUARD -> {
    V top=local(c,forward,side,.54,.87+height*.63,0);
    V bottom=local(c,forward,side,.52,.10,0);
    V center=local(c,forward,side,.68,.78,0);
    for(int lr=-1;lr<=1;lr+=2){
      V shoulder=local(c,forward,side,.52,.83+height*.34,lr*radius*.63);
      V outer=local(c,forward,side,.49,.55,lr*radius*.57);
      quad(art,top,shoulder,outer,center,bright,tint,dark,tint,opacity*.78,opacity*.50,opacity*.22,opacity*.50);
      quad(art,center,outer,bottom,bottom,tint,dark,bright,bright,opacity*.50,opacity*.25,opacity*.75,opacity*.75);
    }
    for(int j=0;j<2;j++){final int f=j;silk(art,u->{double z=-1.46+2.92*u;return local(c,forward,side,.49+radius*.18*cos(z),.78+height*(.15+.67*sin(z)),(f==0?1:-1)*radius*.53*cos(z));},forward,.14*overall,segments,dark,bright,opacity*.87);}
   }
   case COVER -> {
    for(int j=0;j<2;j++){final double yaw=angle+j*PI/2;silk(art,u->{double z=PI*u;return xyz(c.x()+radius*cos(z)*cos(yaw),c.y()+.10+height*sin(z),c.z()+radius*cos(z)*sin(yaw));},UP,.105*overall,segments,dark,bright,opacity*.72);}
   }
   case WAVE -> {
    for(int j=0;j<2;j++){final int f=j;silk(art,u->local(c,forward,side,.55+radius*.84*drift+.35*f+height*.18*sin(PI*u),.30+height*(.35+.42*sin(PI*u+angle))+.13*f,radius*(2*u-1)),UP,.17*overall,segments,dark,bright,opacity*(.93-.22*j));}
   }
   case SPIRAL,ORBIT -> {
    for(int j=0;j<2;j++){final int f=j;silk(art,u->{double z=angle+sign*(u*2*PI+f*PI);double r=radius*(p.shape==Shape.SPIRAL?.40+.58*u:1);
     return xyz(c.x()+r*cos(z),c.y()+.28+height*(p.shape==Shape.SPIRAL?u:.50+.24*sin(z+roll)),c.z()+r*sin(z));},UP,.11*overall,segments,dark,bright,opacity*.82);}
   }
   case CRYSTAL -> {
    for(int j=0;j<3;j++){double z=angle+j*2*PI/3;V base=local(c,forward,side,.16+radius*.57*cos(z),.06,radius*.57*sin(z));crystal(art,base,.055+.036*overall,height*(.57+.31*sin(z+1.4)*sin(z+1.4)),z,.12,opacity*.85,3,.0);}
   }
   case MIST -> {
    for(int j=0;j<3;j++){final int f=j;silk(art,u->{double z=angle+f*2*PI/3+u*PI*1.25;return xyz(c.x()+radius*cos(z)*(.54+.44*u),c.y()+.13+height*(.20+.64*u)+.1*sin(4*PI*u+roll),c.z()+radius*sin(z)*(.54+.44*u));},UP,.15*overall,segments,dark,bright,opacity*.56);}
   }
   case BLOOM -> {
    for(int j=0;j<Math.min(4,p.lobes);j++){final double z=angle+j*2*PI/Math.min(4,p.lobes);silk(art,u->{double r=radius*sin(PI*u*.75);return xyz(c.x()+cos(z)*r,c.y()+.10+height*(.18+.82*u)*sin(PI*u*.8),c.z()+sin(z)*r);},UP,.13*overall,segments,dark,bright,opacity*.86);}
   }
   case TETHER -> {
    for(int j=0;j<2;j++){final int f=j;silk(art,u->{double z=angle+u*PI*2+f*PI;double r=radius*(.44+.56*sin(PI*u));return local(c,forward,side,.17+u*height*.85,.34+height*u+.13*sin(z+roll),r*sin(z));},UP,.10*overall,segments,dark,bright,opacity*.86);}
   }
   case FLOCK,BEAST -> {
    if(p.shape==Shape.BEAST){
     V nose=local(c,forward,side,height*.88,.73,0),brow=local(c,forward,side,height*.38,.99+height*.25,0),chin=local(c,forward,side,height*.20,.54,0),back=local(c,forward,side,-.40,.93,0);
     for(int lr=-1;lr<=1;lr+=2){
      V cheek=local(c,forward,side,height*.25,.80,lr*radius*.38);
      V ear=local(c,forward,side,-.22,1.10+height*.34,lr*radius*.33);
      quad(art,nose,brow,ear,cheek,bright,tint,bright,dark,opacity*.90,opacity*.84,opacity*.8,opacity*.75);
      quad(art,nose,cheek,back,chin,bright,tint,dark,tint,opacity*.90,opacity*.75,opacity*.40,opacity*.62);
      tri(art,brow,ear,back,tint,opacity*.66);
     }
    }
    for(int j=0;j<Math.min(3,lobes);j++){double a=angle+j*2*PI/lobes;for(int lr=-1;lr<=1;lr+=2){final int wing=lr;
     silk(art,u->local(c,forward,side,.42+height*.65*u+.35*cos(a),.73+height*.24*sin(PI*u)+.10*cos(a+roll+PI*u),wing*radius*(.12+.53*u)+.21*sin(a)),UP,.08*overall,segments,dark,bright,opacity*.87);}}
   }
   case FALL -> {
    for(int j=0;j<Math.min(4,p.lobes);j++){final double a=angle+j*PI*.59;double drop=ease((t-.12-.045*j)/.54);
     silk(art,u->local(c,forward,side,radius*.70*cos(a)+u*.30, .23+height*(1.17-drop+.63*(1-u)),radius*.71*sin(a)+.13*sin(PI*u+roll)),side,.06*overall,segments,dark,bright,opacity*.9);}
   }
   case PULSE,SOUND -> {
    for(int j=0;j<2;j++){final int f=j;silk(art,u->{double z=angle+u*PI*1.76;double r=radius*(.43+.45*drift+.26*f);return xyz(c.x()+cos(z)*r,c.y()+.08+height*(p.shape==Shape.SOUND?.50+.29*sin(z*2+roll):.08+.20*sin(PI*u)),c.z()+sin(z)*r);},UP,.115*overall,segments,dark,bright,opacity*(.88-.18*j));}
   }
   case GATE -> {
    for(int j=0;j<2;j++){final int f=j;silk(art,u->{double z=angle+u*2*PI;double r=radius*(.60+.24*f)+.09*cos(z*p.lobes);return local(c,forward,side,.32+.14*sin(z+roll),.83+height*.55*sin(z)*(.84+.16*f),r*cos(z));},forward,.10*overall,segments,dark,bright,opacity*.84);}
   }
   case FRACTURE -> {
    for(int j=0;j<Math.min(4,p.lobes);j++){final double a=angle+j*2*PI/Math.min(4,p.lobes);silk(art,u->{double r=radius*(.12+u*.9);double zig=.11*sin(4*PI*u+angle);return xyz(c.x()+r*cos(a)+zig*sin(a),c.y()+.10+height*(.12+.43*sin(PI*u)),c.z()+r*sin(a)-zig*cos(a));},UP,.08*overall,segments,dark,bright,opacity*.95);}
   }
  }
  if(art.isEmpty()||old.size()+art.size()>64)return old;
  SigilFx.Batch out=new SigilFx.Batch();
  int oldDecals=old instanceof SigilFx.Batch b?b.decals.size():0;
  // Never drop essential original cues/geometry. Only emit new complete ribbons when they fit.
  int core=0;
  if(old instanceof SigilFx.Batch b)for(var tile:b.decals)if(tile.id()<16)core++;
  if(old.size()+core+art.size()>144)return old;
  out.ensureCapacity(old.size()+art.size());
  for(int i=0;i<old.size();i++)out.add(old.get(i));
  for(int i=0;i<art.size();i++)out.add(art.get(i));
  if(old instanceof SigilFx.Batch b){
   int remain=144-out.size()-core, optional=oldDecals-core,seen=0,chosen=0;
   int keep=Math.min(remain,(int)Math.ceil(optional*(.40+.60*detail)));
   for(var tile:b.decals){
    if(tile.id()<16){out.decals.add(tile);continue;}
    boolean take=keep>0&&seen++==chosen*optional/keep&&chosen<keep;
    if(take){chosen++; // leave impact/telegraph glyphs <=15 intact; soften decorative atlas silhouettes.
     float alpha=tile.opacity()*(float)(.55+.45*fade)*(FrameBudget.priority(tile.id())==0?.69f:.48f);
     if(alpha>.005f)out.decals.add(new SigilFx.Tile(tile.id(),tile.a(),tile.b(),tile.c(),tile.d(),tile.rgb(),alpha));
    }
   }
  }
  return out;
 }
}

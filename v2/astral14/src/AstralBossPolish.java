package vn.isekai;
import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
/** Decorative boss particles only; never changes warning positions or damage predicates. */
final class AstralBossPolish {
 enum Form{CROWN,SPIRAL,FORK,WAVE,ARCH,PETAL,GRID,HALO,CROSS,COMET,STAIRS,SHELL}
 record Theme(Form form,int arms,double width,double height,double turn){}
 static Theme t(Form f,int a,double w,double h,double r){return new Theme(f,a,w,h,r);}
 // Explicit profile for each family/move index accepted by the existing decoder.
 static final Theme[][] THEMES={
  {t(Form.CROWN,5,1.0,1.2,.2),t(Form.SHELL,3,1.25,.50,-.3),t(Form.CROSS,4,1.30,.45,.1),t(Form.WAVE,3,1.15,.75,.55),t(Form.WAVE,4,1.10,.82,-.55),t(Form.SPIRAL,2,.85,1.8,.65),t(Form.FORK,3,1.1,1.1,-.45),t(Form.ARCH,5,1.2,1.45,.4),t(Form.GRID,3,1.05,.60,-.2),t(Form.COMET,6,1.35,1.1,.8)},
  {t(Form.HALO,4,.92,.55,.12),t(Form.PETAL,5,1.02,.78,-.35),t(Form.CROSS,4,1.13,.88,.62),t(Form.CROWN,6,1.02,1.36,-.52),t(Form.ARCH,3,.98,1.20,.64),t(Form.GRID,4,1.27,.58,-.18),t(Form.SPIRAL,3,.97,1.54,.74),t(Form.SHELL,4,1.12,.78,.45),t(Form.FORK,5,1.15,.91,-.6),t(Form.STAIRS,4,1.1,1.35,.2),t(Form.PETAL,7,1.17,1.1,-.72),t(Form.HALO,6,1.25,.91,.60),t(Form.WAVE,5,1.24,.69,-.25),t(Form.CROWN,8,1.26,1.52,.83)},
  {t(Form.COMET,3,1.06,.81,.17),t(Form.ARCH,4,1.08,1.45,-.19),t(Form.FORK,6,.98,.9,.34),t(Form.WAVE,6,1.20,.78,-.42),t(Form.CROSS,5,1.10,.65,.52),t(Form.SPIRAL,4,.93,1.58,-.63),t(Form.PETAL,6,1.05,1.15,.23),t(Form.SHELL,5,1.21,1.12,-.37),t(Form.HALO,5,.95,.84,.69),t(Form.STAIRS,3,1.03,1.41,-.5),t(Form.GRID,5,1.32,.62,.38),t(Form.COMET,7,1.17,1.26,-.74),t(Form.CROWN,7,1.23,1.44,.76),t(Form.ARCH,6,1.27,1.65,-.85)},
  {t(Form.PETAL,8,1.18,1.32,.42),t(Form.SHELL,6,1.29,1.01,-.5),t(Form.CROWN,9,1.22,1.64,.53),t(Form.SPIRAL,5,1.10,1.91,-.64),t(Form.WAVE,7,1.32,.92,.36),t(Form.CROSS,6,1.31,.76,-.47),t(Form.HALO,8,1.35,.95,.73),t(Form.COMET,8,1.28,1.55,-.78),t(Form.STAIRS,6,1.24,1.86,.85),t(Form.FORK,7,1.30,1.17,-.82),t(Form.GRID,6,1.38,1.0,.91),t(Form.CROWN,10,1.42,1.8,-.95)}
 };
 static Theme theme(int type,int move){return type>=0&&type<THEMES.length&&move>=0&&move<THEMES[type].length?THEMES[type][move]:null;}
 static double clamp(double x,double low,double high){return Math.max(low,Math.min(high,x));}
 static double smooth(double x){x=clamp(x,0,1);return x*x*(3-2*x);}
 static int mix(int a,int b,double f){f=clamp(f,0,1);int r=(int)Math.round((a>>16&255)*(1-f)+(b>>16&255)*f);int g=(int)Math.round((a>>8&255)*(1-f)+(b>>8&255)*f);int v=(int)Math.round((a&255)*(1-f)+(b&255)*f);return r<<16|g<<8|v;}
 static List<PactBossFxPlan.Point> frame(PactBossFxPlan.Scene s,int age){
  if(s==null||age<0||age>=s.span()||s.stage()==6||(age&1)!=0)return List.of();
  Theme h=theme(s.type(),s.move());if(h==null||!PactBossFxPlan.inside(s,s.bx(),s.bz()))return PactBossFxPlan.frame(s,age);
  // Exact legacy point count without materializing the entire old frame in a well-inside room.
  // A conservative 17-block margin exceeds the largest old decoration radius.
  double margin=Math.min(Math.min(s.bx()-s.lo(),s.hi()-s.bx()),Math.min(s.bz()-s.lo(),s.hi()-s.bz()));
  List<PactBossFxPlan.Point> base=margin<17?PactBossFxPlan.frame(s,age):null;
  int expected=s.lite()?12:24+(s.stage()>=2?16:12)+(s.floor()%500==0&&s.floor()<=2500?4:0);
  int quality=FrameBudget.quality;int count=base==null?expected:base.size(); if(!s.lite()&&quality>=1)count=Math.min(count,quality>=2?16:26);if(count<=0)return List.of();
  double u=age/(double)s.span(),rise=smooth(u),decay=1-smooth((u-.70)/.30),angle=h.turn*(s.phase()*.21+u*2.7)+s.move()*.14;
  // Warnings retain their authoritative grid. Here only the secondary visuals are drawn.
  boolean wind=s.stage()<=1;boolean burst=s.stage()==2;
  double radius=h.width*(wind? .66+.72*rise:burst? .85+2.25*rise:1.15+1.15*Math.sin(Math.PI*u*.75));
  double high=h.height*(wind?.41+.34*rise:burst?.78*decay:.68+.31*rise);
  int light=mix(s.color(),0xffffff,wind?.22:.35),deep=mix(s.color(),0x24182e,.15);
  double cr=Math.cos(angle*.5),sr=Math.sin(angle*.5);ArrayList<PactBossFxPlan.Point> result=new ArrayList<>(count);
  for(int i=0;i<count;i++){
   double q=i/(double)Math.max(1,count-1),a=angle+2*Math.PI*i/count,n=2*q-1,rr=radius,x,z,y;
   switch(h.form){
    case CROWN -> {rr*=.82+.18*Math.cos(h.arms*a);x=rr*Math.cos(a);z=rr*Math.sin(a);y=.24+high*(.55+.45*Math.pow(Math.max(0,Math.cos(h.arms*a)),2));}
    case SPIRAL -> {rr*=.23+.77*q;x=rr*Math.cos(h.arms*.55*a);z=rr*Math.sin(h.arms*.55*a);y=.17+high*q;}
    case FORK -> {double a2=angle+Math.PI*2*(i%h.arms)/h.arms;rr*=.25+.75*q;x=rr*Math.cos(a2);z=rr*Math.sin(a2);y=.16+high*Math.sin(Math.PI*q);}
    case WAVE -> {x=n*radius;z=Math.sin(q*Math.PI*h.arms+angle)*radius*.39;y=.22+high*(.35+.65*Math.sin(Math.PI*q));}
    case ARCH -> {x=radius*Math.cos(a);z=radius*.70*Math.sin(a);y=.17+high*(.22+.78*Math.abs(Math.sin(h.arms*a*.5)));}
    case PETAL -> {rr*=.48+.52*Math.abs(Math.cos(h.arms*.5*a));x=rr*Math.cos(a);z=rr*Math.sin(a);y=.17+high*(1-rr/radius*.66);}
    case GRID -> {x=n*radius;z=((i%h.arms)/(double)Math.max(1,h.arms-1)*2-1)*radius*.72;y=.19+high*.25*Math.abs(Math.sin(a*h.arms));}
    case HALO -> {rr*=i%2==0?.83:1;x=rr*Math.cos(a);z=rr*Math.sin(a);y=.20+high*(i%2==0?.31:.81);}
    case CROSS -> {double a2=angle+Math.PI*2*(i%h.arms)/h.arms;x=n*radius*Math.cos(a2);z=n*radius*Math.sin(a2);y=.16+high*(1-Math.abs(n))*.68;}
    case COMET -> {rr*=.30+.70*q;x=rr*Math.cos(a*.55);z=rr*Math.sin(a*.55);y=.18+high*(1-q*q);}
    case STAIRS -> {rr*=.38+.62*q;x=rr*Math.cos(a);z=rr*Math.sin(a);y=.18+high*((int)(q*h.arms)/(double)h.arms);}
    case SHELL -> {double lat=q*Math.PI;rr*=Math.sin(lat);x=rr*Math.cos(a*h.arms*.5);z=rr*Math.sin(a*h.arms*.5);y=.14+high*(.25+.75*Math.sin(lat));}
    default -> throw new AssertionError(h.form);
   }
   // Rotate local planar geometry, use original point when near a room boundary.
   double rx=s.bx()+x*cr-z*sr,rz=s.bz()+x*sr+z*cr;
   if(!PactBossFxPlan.inside(s,rx,rz)){if(base==null)base=PactBossFxPlan.frame(s,age);if(!base.isEmpty())result.add(base.get(i*base.size()/count));continue;}
   result.add(new PactBossFxPlan.Point(rx,clamp(y,.12,2.85),rz,i%3==0?light:i%3==1?s.color():deep,false));
  }
  return result;
 }
 record WarningStyle(int rgb,float scale){}
 static WarningStyle warningStyle(int color,float original,PactBossFxPlan.Scene scene,boolean warning,boolean danger,long tick){
  if(!warning)return new WarningStyle(color,original);
  // Distinct silhouettes through size as well as hue. Red-orange = danger; cyan-green = safe.
  double pulse=.5+.5*Math.cos((tick%20L)*Math.PI/10.0);
  int rgb=danger?mix(0xff3d48,0xffb35f,pulse*.36):mix(0x28debb,0x79f5d7,pulse*.45);
  float scale=(float)(danger?1.22+.18*pulse:.86+.08*pulse);
  return new WarningStyle(rgb,scale);
 }
 static DustParticleOptions warningDust(int color,float original,PactBossFxPlan.Scene scene,boolean warning,boolean danger,long tick){
  var w=warningStyle(color,original,scene,warning,danger,tick);int n=w.rgb;
  return new DustParticleOptions(new Vector3f((n>>16&255)/255f,(n>>8&255)/255f,(n&255)/255f),w.scale);
 }
}

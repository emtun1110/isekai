package vn.isekai;
import vn.isekai.PactCareerMeshPlan.V;
/** Individual non-ultimate focal motifs. Keeps original signature for ultimates and shadow. */
final class SignaturePolish {
 enum Form { ARC, LINE, RISE, WALL, ORBIT, BLOOM, DOWN, WAVE, VEIL, TETHER, BURST, SPIRAL, STEP, HEX, RIPPLE, FLARE, SNOW }
 record Theme(Form form,int sprite,int count,double radius,double height,double angle){}
 static Theme p(Form f,int t,int n,double r,double h,double a){return new Theme(f,t,n,r,h,a);}
 static Theme theme(String k){return switch(k){
  case "arrow" -> p(Form.LINE,69,2,1.68,.22,.08);
  case "axe" -> p(Form.ARC,62,3,1.34,.98,-.67);
  case "beast" -> p(Form.ARC,31,3,1.35,.97,.83);
  case "bind" -> p(Form.TETHER,18,4,1.05,1.42,.45);
  case "blessing" -> p(Form.RISE,50,4,.85,1.66,.22);
  case "bone" -> p(Form.DOWN,18,3,.75,1.48,-.38);
  case "burst" -> p(Form.BURST,17,4,1.45,.83,.20);
  case "chord" -> p(Form.WAVE,65,4,1.36,1.10,.42);
  case "cloak" -> p(Form.VEIL,56,2,1.03,1.59,-.25);
  case "cross" -> p(Form.ARC,62,2,1.42,.90,1.14);
  case "cut" -> p(Form.ARC,62,2,1.06,.64,.12);
  case "dagger" -> p(Form.LINE,61,2,.91,.45,-.54);
  case "dash" -> p(Form.STEP,43,3,1.64,.33,.12);
  case "dome" -> p(Form.WALL,56,4,1.28,1.22,.59);
  case "echo" -> p(Form.RIPPLE,46,3,.98,.31,.76);
  case "eclipse" -> p(Form.VEIL,68,3,1.35,1.46,1.18);
  case "ember" -> p(Form.RISE,17,3,.67,1.08,-.37);
  case "fan" -> p(Form.ARC,62,4,1.51,.81,.37);
  case "feather" -> p(Form.RISE,65,3,.96,1.73,-.73);
  case "flare" -> p(Form.FLARE,17,4,1.35,1.60,.59);
  case "focus" -> p(Form.ORBIT,53,3,.62,1.14,-.21);
  case "fog" -> p(Form.VEIL,11,4,1.31,.60,.54);
  case "fountain" -> p(Form.BLOOM,50,4,1.11,1.42,.19);
  case "frost" -> p(Form.DOWN,63,4,.90,1.27,.18);
  case "guard" -> p(Form.WALL,56,3,.91,.99,.0);
  case "gust" -> p(Form.WAVE,43,4,1.58,.55,-.53);
  case "halo" -> p(Form.ORBIT,17,4,1.01,1.29,.29);
  case "hex" -> p(Form.HEX,24,3,1.00,.40,-.7);
  case "mark" -> p(Form.HEX,53,2,.83,.66,.26);
  case "melt" -> p(Form.RIPPLE,12,3,1.15,.24,.60);
  case "moon" -> p(Form.ARC,62,2,1.45,.97,-.83);
  case "orbit" -> p(Form.ORBIT,43,4,1.20,1.03,.81);
  case "pact" -> p(Form.TETHER,31,3,1.03,1.22,-.52);
  case "prism" -> p(Form.DOWN,18,4,1.04,1.55,.63);
  case "ray" -> p(Form.LINE,47,2,1.38,1.18,.44);
  case "roar" -> p(Form.WAVE,46,3,1.53,.81,.05);
  case "rot" -> p(Form.DOWN,12,4,1.21,.70,-.44);
  case "sacrifice" -> p(Form.BLOOM,17,3,1.17,1.47,-.42);
  case "seal" -> p(Form.HEX,53,4,.96,.82,.43);
  case "shield" -> p(Form.WALL,56,2,1.12,1.35,.25);
  case "shock" -> p(Form.RIPPLE,35,4,1.42,.29,-.1);
  case "siphon" -> p(Form.TETHER,43,3,1.39,.94,-.82);
  case "snow" -> p(Form.SNOW,63,5,1.30,1.65,.25);
  case "song" -> p(Form.WAVE,65,5,1.17,1.51,-.3);
  case "soul" -> p(Form.RISE,31,2,.72,1.26,.76);
  case "spear" -> p(Form.LINE,61,3,1.80,.42,.02);
  case "spiral" -> p(Form.SPIRAL,43,4,.91,1.33,.45);
  case "split" -> p(Form.ARC,62,4,1.22,1.01,-1.08);
  case "step" -> p(Form.STEP,43,2,1.19,.20,-.37);
  case "tide" -> p(Form.WAVE,43,5,1.50,.66,.72);
  case "track" -> p(Form.LINE,69,3,1.57,.62,.71);
  case "trap" -> p(Form.HEX,24,4,1.26,.21,-.24);
  case "twist" -> p(Form.SPIRAL,43,3,1.02,1.64,-.53);
  case "veil" -> p(Form.VEIL,11,3,.91,1.64,.36);
  case "venom" -> p(Form.TETHER,12,3,1.09,.60,.57);
  case "wall" -> p(Form.WALL,56,4,1.42,1.09,-.55);
  case "wash" -> p(Form.BLOOM,50,4,1.31,.86,.7);
  case "wave" -> p(Form.WAVE,43,3,1.60,.67,.16);
  case "well" -> p(Form.SPIRAL,11,4,1.19,.48,-.71);
  default -> null;
 };}
 static boolean render(SigilFx f,V v,double direction,int motion,int slot,int career,String effect,boolean impact){
  // Return false to run original effect for ultimates, shadow, or unknown profile.
  if(career<0||career>=32||career==26||slot<0||slot>=4) return false;
  Score score=Score.all[career*5+slot];if(score==null)return false;
  Theme h=theme(score.kind());if(h==null)return false;
  if(f.t<=.045||f.t>=.995||!v.valid()||v.norm()>32||f.gain<=0)return true;
  double t=f.t, p=SigilFx.smooth((t-.06)/.36),tail=1-SigilFx.smooth((t-.64)/.34);
  double alpha=(.42+.58*p)*tail;if(alpha<.025)return true;
  double amp=f.scale*(.74+slot*.065),r=h.radius*amp*(.45+.55*p),height=h.height*amp;
  double spin=motion==0?0:Math.signum(score.beat())*p*(.4+Math.abs(score.beat())*.18);
  double a=direction+h.angle+spin,step=2*Math.PI/h.count;
  int density=FrameBudget.quality>=2?Math.min(2,h.count):FrameBudget.quality==1?Math.min(3,h.count):h.count;
  int tint=score.color(),light=RibbonPolish.highlight(tint);
  for(int i=0;i<density;i++){
    double u=(i+.5)/density,theta=a+i*step, side=(2*u-1)*r, delay=SigilFx.smooth((t-.08-.025*i)/.40);
    V point;double width=.55*amp,heightSprite=.60*amp,roll=h.angle;
    switch(h.form){
     case ARC -> {point=f.local(v,direction,.30+1.06*delay,side*.68,.63+height*.40*Math.sin(Math.PI*u));width=r*(.74+.3*u);heightSprite=height*.62;roll=(2*u-1)*1.0+h.angle+spin;}
     case LINE -> {point=f.local(v,direction,r*(delay*.92+u*.32),side*.24,.72+height*u);width=.27*amp;heightSprite=1.12*amp;roll=-Math.PI/2+h.angle*.24;}
     case RISE -> {point=SigilFx.at(v,theta,r*(1-.4*delay),.20+height*delay*(.5+.5*u));width=.47*amp;heightSprite=.85*amp;roll=theta*.21;}
     case WALL -> {point=f.local(v,direction,.65*amp,side,.47+height*.45*u);width=.76*amp;heightSprite=height*(.58+.35*p);roll=h.angle*.12;}
     case ORBIT -> {point=SigilFx.at(v,theta+spin,r,.55+height*.29*Math.sin(theta+spin)+height*.31);width=.42*amp;heightSprite=.64*amp;roll=theta;}
     case BLOOM -> {point=SigilFx.at(v,theta,r*delay,.23+height*Math.sin(delay*Math.PI)*(.55+.25*u));width=.62*amp;heightSprite=.75*amp;roll=theta-0.7;}
     case DOWN -> {point=SigilFx.at(v,theta,r*(.52+.48*u),.21+height*(1-delay)*(.55+.4*u));width=.50*amp;heightSprite=.94*amp;roll=theta*.23;}
     case WAVE -> {point=f.local(v,direction,r*delay*(.65+.35*u),side*.52,.20+height*(.64+.36*Math.sin(theta)));width=.78*amp;heightSprite=.44*amp;roll=Math.sin(theta)*.42;}
     case VEIL -> {point=SigilFx.at(v,theta,r*(.66+.21*Math.cos(theta)),.48+height*.48*u);width=.83*amp;heightSprite=.92*amp;roll=theta*.12;}
     case TETHER -> {point=f.local(v,direction,r*(1-delay)*(.6+.4*u),side*.32,.37+height*.48*Math.sin(Math.PI*delay));width=.36*amp;heightSprite=.64*amp;roll=theta*.46;}
     case BURST -> {point=SigilFx.at(v,theta,r*delay,.28+height*delay*(.5+.5*u));width=.52*amp;heightSprite=.78*amp;roll=theta;}
     case SPIRAL -> {point=SigilFx.at(v,theta+2*spin,r*(.55+.45*u),.24+height*u*delay);width=.40*amp;heightSprite=.62*amp;roll=theta+spin;}
     case STEP -> {point=f.local(v,direction,-r*u*delay,side*.28,.12+height*.25*u);width=.37*amp;heightSprite=.45*amp;roll=h.angle;}
     case HEX -> {point=SigilFx.at(v,theta,r,.14+height*.42*u);width=.42*amp;heightSprite=.58*amp;roll=theta;}
     case RIPPLE -> {point=SigilFx.at(v,theta,r*delay,.13+height*.3*u);width=.57*amp;heightSprite=.42*amp;roll=theta;}
     case FLARE -> {point=SigilFx.at(v,theta,r*.64,.12+height*delay*(.6+.4*u));width=.62*amp;heightSprite=1.16*amp;roll=theta*.32;}
     case SNOW -> {point=SigilFx.at(v,theta+spin,r*(.5+.5*u),.24+height*(1-delay));width=.34*amp;heightSprite=.52*amp;roll=theta;}
     default -> throw new AssertionError(h.form);
    }
    f.sprite(h.sprite,point,f.look(point,direction),roll,width,heightSprite,i==0?light:tint,alpha*(.49+.21*u));
   }
   // Only confirmed impact (the existing frame path supplies this flag) receives a small impact spark.
   if(impact&&t>.49&&t<.82&&FrameBudget.quality<2){f.spark(SigilFx.at(v,0,0,.65),.12*amp,.46*tail);}
   return true;
 }
}

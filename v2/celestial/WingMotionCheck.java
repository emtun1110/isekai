package vn.isekai;
/** Pure motion regression; compile against CelestialPlumes, without launching a world. */
public final class WingMotionCheck {
 static void require(boolean cond,String what){if(!cond)throw new AssertionError(what);}
 static void near(float a,float b){require(Math.abs(a-b)<.0001f,"frame-rate invariance "+a+" / "+b);}
 public static void main(String[] args)throws Exception{
  var m=new CelestialPlumes.Motion();m.update(0,0,false,false,0,0,false);
  require(m.fold==0&&m.glide==0&&m.gait==0&&m.bank==0,"idle");
  m.update(1,0,true,false,.5f,.15f,false);require(m.fold>0&&m.fold<1,"smooth crouch");
  float before=m.fold;m.update(1,20,true,false,1,.4f,true);near(m.fold,before);
  for(int t=2;t<=20;t++)m.update(t,0,true,false,0,0,false);
  require(m.fold>.99f,"settled crouch");
  m.update(21,0,false,true,.2f,.8f,false);require(m.glide>0&&m.glide<1&&m.fold<1,"smooth glide");
  for(int t=22;t<=40;t++)m.update(t,0,false,true,0,1.25f,false);
  require(m.glide>.99f&&m.airspeed>.96f&&m.fold<.01f,"settled glide");
  m.update(41,90,false,true,0,1,false);require(m.bank>0&&m.bank<1,"turn bank");
  for(int t=42;t<=65;t++)m.update(t,90,false,true,0,1,false);
  require(Math.abs(m.bank)<.01f,"bank decay");
  m.update(100,179,false,true,0,1,false);require(m.bank==0,"reset after gap");
  m.update(101,-179,false,true,0,1,false);require(m.bank>0&&m.bank<.08f,"yaw wrap");
  m.update(102,Float.NaN,false,false,Float.NaN,Float.NaN,false);require(Float.isFinite(m.bank)&&Float.isFinite(m.gait),"invalid input");
  var a=new CelestialPlumes.Motion();var b=new CelestialPlumes.Motion();
  a.update(0,0,false,false,0,0,false);b.update(0,0,false,false,0,0,false);
  for(int t=1;t<=12;t++)a.update(t,0,false,true,.4f,.7f,false);
  for(int t=1;t<=48;t++)b.update(t*.25f,0,false,true,.4f,.7f,false);
  near(a.glide,b.glide);near(a.gait,b.gait);near(a.airspeed,b.airspeed);near(a.fold,b.fold);
  m.update(10,0,false,false,0,0,false);require(m.fold==0&&m.glide==0&&m.bank==0,"world age reset");
  verifyMeshes();
  System.out.println("WING MOTION PASS: transition, turn, speed, reset, repeated-frame and timestep invariance");
 }
 static double[] rotated(double x,double y,double z,double rx,double ry,double rz){
  double a=x*Math.cos(rz)-y*Math.sin(rz),b=x*Math.sin(rz)+y*Math.cos(rz);
  double c=a*Math.cos(ry)+z*Math.sin(ry),d=-a*Math.sin(ry)+z*Math.cos(ry);
  return new double[]{c,b*Math.cos(rx)-d*Math.sin(rx),b*Math.sin(rx)+d*Math.cos(rx)};
 }
 static double field(Object o,String name)throws Exception{
  var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return ((Number)f.get(o)).doubleValue();
 }
 static void verifyMeshes()throws Exception{
  var field=CelestialPlumes.class.getDeclaredField("fans");field.setAccessible(true);
  var fans=(java.util.List<?>)field.get(null);require(fans.size()==13,"12 grade fans");
  int faces=0;
  for(int g=1;g<=12;g++){
   var verts=(java.util.List<?>)fans.get(g);require(!verts.isEmpty()&&verts.size()%4==0,"quad mesh "+g);
   faces+=verts.size()/4;double[] widths=new double[3];
   for(var vertex:verts){
    double x=field(vertex,"x"),y=field(vertex,"y"),z=field(vertex,"z");
    double nx=field(vertex,"nx"),ny=field(vertex,"ny"),nz=field(vertex,"nz");
    double u=field(vertex,"u"),v=field(vertex,"v");
    require(Double.isFinite(x+y+z+nx+ny+nz+u+v)&&u>=0&&u<=1&&v>=0&&v<=1&&
       Math.abs(Math.sqrt(nx*nx+ny*ny+nz*nz)-1)<.001,"finite mesh normal/UV "+g);
    // Actual renderer's three settled states. Long crest and gleaming
    // primary feathers remain fully deployed in glide; the grounded
    // poses fit progressively closer to the upper back.
    for(int pose=0;pose<3;pose++)for(int sign:new int[]{-1,1}){
     float f=pose==1?1:0,glide=pose==2?1:0;
     var fit=CelestialWingFit.resolve(f,glide);
     var p=rotated(sign*x*fit.sx(),y*fit.sy(),z*fit.sz(),pose==1?.52:pose==2?.045:.08,
          -sign*(pose==1?.98:pose==2?.05:.63),sign*(pose==2?-.22:.17));
     double X=p[0]+sign*fit.x(),Y=p[1]+fit.y(),Z=p[2]+fit.z();
     require(Double.isFinite(X+Y+Z)&&Math.abs(X)<2.2&&Math.abs(Y)<2.2&&Math.abs(Z)<2.5,"bounded wearable frame "+g);
     widths[pose]=Math.max(widths[pose],Math.abs(X));
    }
   }
   require(widths[1]<widths[0]*.9&&widths[0]<widths[2]*.92,"compact fold and idle with deployed glide "+g+"/"+java.util.Arrays.toString(widths));
  }
  System.out.println("WING GEOMETRY PASS 12 grades / "+faces+" quad panels / left+right idle, crouch and glide");
 }
}

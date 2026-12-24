package vn.isekai;
public final class CelestialWingFitCheck {
 static void ck(boolean yes,String where){if(!yes)throw new AssertionError(where);}
 public static void main(String[] args){
  var idle=CelestialWingFit.resolve(0,0);var fold=CelestialWingFit.resolve(1,0);var glide=CelestialWingFit.resolve(0,1);
  ck(idle.sx()<.9f&&fold.sx()<idle.sx()&&fold.sy()<idle.sy(),"compact idle/fold");
  ck(glide.sx()==1&&glide.sy()==1&&glide.sz()==1&&glide.x()==.058f&&glide.y()==.165f&&glide.z()==.215f,"approved glide envelope");
  ck(fold.z()>idle.z()&&idle.z()>glide.z(),"root behind-body clearance");
  for(int i=0;i<=100;i++)for(int j=0;j<=100;j++){
   float f=i/100f,g=j/100f;
   var a=CelestialWingFit.resolve(f,g);
   ck(a.x()>=.058f-.0001f&&a.x()<=.066f+.0001f&&a.y()>=.155f-.0001f&&a.y()<=.33f+.0001f&&a.z()>=.215f-.0001f&&a.z()<=.29f+.0001f,"root");
   ck(a.sx()>=.68f&&a.sx()<=1&&a.sy()>=.74f&&a.sy()<=1&&a.sz()>=.94f&&a.sz()<=1,"scale");
   if(i<100){var b=CelestialWingFit.resolve((i+1)/100f,g);ck(Math.abs(a.sx()-b.sx())<.003f&&Math.abs(a.sy()-b.sy())<.003f,"no fold pop");}
   if(j<100){var b=CelestialWingFit.resolve(f,(j+1)/100f);ck(Math.abs(a.sx()-b.sx())<.004f&&Math.abs(a.sy()-b.sy())<.004f,"no glide pop");}
  }
  ck(CelestialWingFit.resolve(Float.NaN,Float.POSITIVE_INFINITY).equals(idle),"finite fallback");
  System.out.println("WING WEARABLE FIT PASS 10,201 blended poses / compact idle and fold / exact glide");
 }
}

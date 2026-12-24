package vn.isekai;
public final class GearDropVisualCheck{
 public static void main(String[] args){
  int n=0;
  for(int g=5;g<=12;g++)for(int property=0;property<=4;property++){
   double last=Double.POSITIVE_INFINITY;
   for(int m=0;m<=2;m++){
    double v=PactGearDropVisualProfile.clamp(property,5,g,m);
    if(v<=0||v>last||PactGearDropVisualProfile.clamp(property,0,g,m)!=0||PactGearDropVisualProfile.clamp(property,.001,g,m)>.001)throw new AssertionError(property+"/"+g+"/"+m);
    if(PactGearDropVisualProfile.clamp(property,5,4,m)!=5)throw new AssertionError("ordinary gear");
    last=v;n++;
   }
  }
  if(n!=120)throw new AssertionError(n);
  System.out.println("GEAR RARE DROP VISUAL PLAN PASS "+n+" QUALITY AND USER CONFIG CASES");
 }
}

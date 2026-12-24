package vn.isekai;
public class GearNormalAimCheck{
 static void ck(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  ck(PactNormalAim.hit(0,1,0,0,0,1,-.4,0,5,.4,2,6,12)==5);
  ck(Double.isInfinite(PactNormalAim.hit(0,1,0,0,0,1,-.4,0,5,.4,2,6,4)));
  ck(Double.isInfinite(PactNormalAim.hit(0,1,0,0,0,1,1,0,5,2,2,6,12)));
  ck(PactNormalAim.hit(0,1,0,0,1,0,-.4,5,-.4,.4,6,.4,12)==4);
  ck(Double.isInfinite(PactNormalAim.hit(0,1,0,0,Double.NaN,1,-.4,0,5,.4,2,6,12)));
  System.out.println("GEAR NORMAL AIM PASS 5 RAY CASES");
 }
}

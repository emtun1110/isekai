package vn.isekai;
public final class GearGuiLodCheck{
 static int[] quad(double w,double h){int[] a=new int[32];double[][] p={{0,0,0},{w/16,0,0},{w/16,h/16,0},{0,h/16,0}};for(int i=0;i<4;i++)for(int j=0;j<3;j++)a[i*8+j]=Float.floatToRawIntBits((float)p[i][j]);return a;}
 public static void main(String[] args){
  if(!PactGearGuiLodProfile.omit(quad(.20,.20))||PactGearGuiLodProfile.omit(quad(.4,.4))||PactGearGuiLodProfile.omit(quad(1,1)))throw new AssertionError("subpixel only");
  if(!PactGearGuiLodProfile.smallIcon(16,2)||PactGearGuiLodProfile.smallIcon(16,3)||PactGearGuiLodProfile.smallIcon(40,2)||PactGearGuiLodProfile.smallIcon(Double.NaN,2))throw new AssertionError("small UI only");
  int[] bad=quad(.1,.1);bad[0]=Float.floatToRawIntBits(Float.NaN);if(PactGearGuiLodProfile.omit(bad)||PactGearGuiLodProfile.omit(new int[5]))throw new AssertionError("unknown retain");
  System.out.println("GEAR GUI SUBPIXEL LOD PASS FULL HELD GROUND LARGE PREVIEW PRESERVED");
 }
}

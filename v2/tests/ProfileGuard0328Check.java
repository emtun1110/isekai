package vn.isekai;
import java.util.Arrays;
public class ProfileGuard0328Check {
 static void require(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] args){
  require(PactAtlas.profileActor(null)==0,"null array");
  require(PactAtlas.profileActor(new String[0])==0,"missing field");
  String[] a=new String[25];Arrays.fill(a,"");
  for(String bad:new String[]{null,""," ","not-an-entity","2147483648","-100","0"}){
   a[13]=bad;require(PactAtlas.profileActor(a)==0,"bad portrait "+bad);
  }
  a[13]="123456";require(PactAtlas.profileActor(a)==123456,"valid portrait");
  a[7]=null;require(PactAtlas.profileField(a,7).isEmpty(),"null row");
  for(int t=-5;t<15;t++)require(PactAtlas.orbitType(t)==(t==0||t==1||t>=4&&t<=9),"valid type "+t);
  System.out.println("PROFILE GUARD PASS 30 cases");
 }
}

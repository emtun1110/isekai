package vn.isekai;
import java.util.*;
import static vn.isekai.PactCareerCatalog.Target.*;
final class CareerAimCheck {
 static void ok(boolean x,String why){if(!x)throw new AssertionError(why);}
 public static void main(String[] args){
  var c=List.of(new PactCareerAim.Point(1,5,0,.1),new PactCareerAim.Point(2,8,0,.2),new PactCareerAim.Point(3,-6,0,0),
   new PactCareerAim.Point(4,3,0,3),new PactCareerAim.Point(5,7,0,2),new PactCareerAim.Point(6,12,0,9));
  ok(PactCareerAim.select(DIRECT,c,1,0,1,3).equals(List.of(1)),"direct foremost aimed target");
  ok(PactCareerAim.select(LINE,c,1,0,3,3).equals(List.of(1,2)),"line rejects rear and sidesteps");
  ok(PactCareerAim.select(CONE,c,1,0,3,3).contains(4),"cone includes flanks");
  ok(PactCareerAim.select(RING,c,1,0,6,3).contains(3),"ring includes behind");
  ok(PactCareerAim.select(CLUSTER,c,1,0,5,4).contains(5)&&!PactCareerAim.select(CLUSTER,c,1,0,5,4).contains(6),"cluster local radius");
  ok(PactCareerAim.select(CHAIN,c,1,0,3,4).size()==3,"chain cap");
  ok(PactCareerAim.select(SELF,c,1,0,5,3).isEmpty()&&PactCareerAim.select(AID,c,1,0,5,3).isEmpty(),"no hostile selection for support");
  for(int count=1;count<=6;count++){
   float sum=0,previous=Float.MAX_VALUE;
   for(int i=0;i<count;i++){float v=PactCareerCatalog.share(500,count,i);ok(v<=previous,"decreasing shares");previous=v;sum+=v;}
   ok(Math.abs(sum-500)<.001,"total damage budget conserved");
  }
  System.out.println("CAREER AIM SHAPES AND TOTAL DAMAGE BUDGET PASS");
 }
}

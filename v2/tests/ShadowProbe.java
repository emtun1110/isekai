package vn.isekai;
import net.minecraft.world.phys.*;
final class ShadowProbe {
 static void require(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] a){
  var origin=new Vec3(0,0,0);var forward=new Vec3(1,0,0);
  require(PactShadowMark.aim(origin,forward,new AABB(9,-1,-1,10,1,1))==9);
  require(Double.isInfinite(PactShadowMark.aim(origin,forward,new AABB(10.01,-1,-1,11,1,1))));
  require(Double.isInfinite(PactShadowMark.aim(origin,forward,new AABB(2,-1,1,3,1,2))));
  require(Double.isInfinite(PactShadowMark.aim(origin,forward,new AABB(-5,-1,-1,-4,1,1))));
  require(PactShadowDash.intersects(new AABB(0,0,0,1,1,1),new AABB(.9,.9,.9,2,2,2)));
  require(!PactShadowDash.intersects(new AABB(0,0,0,1,1,1),new AABB(1.1,0,0,2,2,2)));
  require(PactShadowMark.cooldownPercent(true,0,false)==50&&PactShadowMark.cooldownPercent(false,2,true)==20&&PactShadowMark.cooldownPercent(false,3,true)==30&&PactShadowMark.cooldownPercent(false,2,false)==0);
  System.out.println("SHADOW DASH SWEEP AND MARK POLICY PASS");
 }
}

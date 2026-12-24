package vn.isekai;
import java.util.*;
final class GearVfxPlanCheck {
 static void require(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 public static void main(String[] x){
  int casts=0,trails=0,sounds=0;var distinct=new HashSet<String>();
  for(int g=1;g<=12;g++){
   int full=PactGearFxPlan.allowance(g,0),reduced=PactGearFxPlan.allowance(g,1),minimal=PactGearFxPlan.allowance(g,2);
   require(full>=reduced&&reduced>=minimal&&minimal>0&&full<=48,"bounded per-scene reduced/full density "+g);
   require(PactGearFxPlan.budget(0)==112&&PactGearFxPlan.budget(1)==56&&PactGearFxPlan.budget(2)==24,"global per-client density budget");
  }
  for(int f=1;f<=46;f++)for(int g=1;g<=12;g++){
   var sound=PactGearFxPlan.sound(f,g,true);distinct.add(sound.id());sounds++;
   require(sound.volume()>0&&sound.volume()<=.6&&sound.pitch()>=.6&&sound.pitch()<=1.5,"bounded audio");
   if(PactGearCatalog.hasG(f,g)){
    var cast=new PactGearFxPlan.Cast(f,g,false,17,80,30,.7,1,-.2,3);
    require(cast.valid(),"valid real G packet");var pts=PactGearFxPlan.frame(cast);
    require(!pts.isEmpty()&&pts.size()<=64,"bounded cast samples "+f+"/"+g);
    for(var p:pts)require(Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z())&&p.size()>0&&p.size()<=.8,"finite thin cast sample");
    var quads=PactGearFxPlan.ribbon(cast,0);require(!quads.isEmpty()&&quads.size()<=34,"bounded continuous ribbons");
    require(PactGearFxPlan.ribbon(cast,1).size()<=quads.size()&&PactGearFxPlan.ribbon(cast,2).isEmpty(),"lowered mesh density or disabled");
    for(var q:quads)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))require(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z())&&v.alpha()>=0&&v.alpha()<=1,"finite transparent mesh");
    require(!new PactGearFxPlan.Cast(f,g,false,Double.NaN,0,0,.7,1,0,3).valid(),"nonfinite payload rejected");
    require(!new PactGearFxPlan.Cast(f,g,false,0,0,0,.7,1000,0,3).valid(),"unbounded payload rejected");
    require(PactGearFxPlan.densityIndex(0,7,pts.size())==0&&PactGearFxPlan.densityIndex(6,7,pts.size())==pts.size()-1,"decimation retains endpoints");casts++;
   }
   if(PactGearVisualProfile.arrow(f,g)!=null){
    var pts=PactGearFxPlan.trail(f,g,3,1,0);require(pts.size()>=5&&pts.size()<=7,"thin arrow samples");
    var first=pts.get(0);require(first.x()==0&&first.y()==0&&first.z()==0,"core exactly arrow position");
    double old=0;for(var p:pts){double d=Math.sqrt(p.x()*p.x()+p.y()*p.y()+p.z()*p.z());require(Math.abs(p.x()-3*p.y())<1e-9&&p.z()==0&&d>=old&&d<=1.851,"short collinear trail behind real projectile");old=d;}
    require(pts.get(0).size()>pts.get(pts.size()-1).size(),"tapered arrow tail");trails++;
   }
  }
  require(distinct.equals(new HashSet<>(PactGearFxPlan.SOUND_IDS)),"actual distinct family sound events");
  var crescent=PactGearFxPlan.sweepRibbon(1,12,0,true,0);double minY=Double.MAX_VALUE,maxY=Double.MIN_VALUE;
  for(var q:crescent)for(var v:List.of(q.a(),q.b(),q.c(),q.d())){minY=Math.min(minY,v.y());maxY=Math.max(maxY,v.y());}
  require(maxY-minY>=.92,"body-height diagonal crescent readable from front");
  require(PactGearFxPlan.heldPoints(12,0,false,true)<=4&&PactGearFxPlan.heldPoints(12,0,true,true)==1&&PactGearFxPlan.heldPoints(12,2,false,true)==1,"restrained weapon/shield sparkle");
  require(PactGearFxPlan.motif(5)!=PactGearFxPlan.motif(1)&&PactGearFxPlan.motif(8)!=PactGearFxPlan.motif(1),"spear and seal distinct");
  require(!new PactGearFxPlan.Cast(12,12,false,0,0,0,0,0,0,0).valid(),"passive shield never G");
  require(!new PactGearFxPlan.Cast(1,12,true,0,0,0,0,0,0,0).valid(),"unsupported charged visual reject");
  for(int i=0;i<50;i++)PactGearArrowState.cast(new PactGearFxPlan.Cast(7,5,false,i,80,0,0,0,0,5));
  require(PactGearArrowState.casts.size()==24&&PactGearArrowState.nextCast().x()==26,"bounded newest compact cast queue");
  PactGearArrowState.cast(new PactGearFxPlan.Cast(12,12,false,0,80,0,0,0,0,5));require(PactGearArrowState.casts.size()==23,"invalid packet never queued");
  PactGearArrowState.clear();require(PactGearArrowState.casts.isEmpty(),"dimension/disconnect state clears");
  System.out.println("GEAR VFX PLAN PASS "+casts+" G "+trails+" ARROW "+sounds+" AUDIO "+distinct.size()+" DISTINCT ORIGINAL SOUNDS");
 }
}

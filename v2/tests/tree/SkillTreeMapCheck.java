package vn.isekai;
final class SkillTreeMapCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[]args){
  var map=new PactTreeMap.View(52,110,820,540);
  var p=map.screen(165,132);map.zoomAt(p.x(),p.y(),1.3);
  check(map.screen(165,132).distance(p)<1.0e-7,"zoom fixed at pointer");
  map.pan(74,-24);p=map.position(28);
  check(map.hit(p.x(),p.y())==28,"hover and click use the drawn positions");
  check(map.hit(10,100)==-1,"off-map clicks never select hidden nodes");
  check(map.hit(p.x(),p.y(),id->false)==-1,"hidden nodes cannot be clicked");
  check(PactTreeMap.visible(9,1,false,false)&&!PactTreeMap.visible(9,0,false,true),"branch filter");
  check(PactTreeMap.visible(0,1,true,false),"root stays visible");
  check(!PactTreeMap.visible(9,-1,true,false)&&PactTreeMap.visible(9,-1,true,true),"ready filter");
  map.reset();var s=new PactTreeBalance.State(8,new int[PactTreeBalance.COUNT],0).buy(1,0);
  check(PactTreeMap.state(s,2)==PactTreeMap.Status.READY&&PactTreeMap.state(s,3)==PactTreeMap.Status.LOCKED,"distinguish ready and locked");
  s=s.buy(2,1);check(PactTreeMap.state(s,2)==PactTreeMap.Status.COMPLETE&&PactTreeMap.state(s,3)==PactTreeMap.Status.NEEDS_POINTS,"distinguish learned and insufficient points");
  check(PactTreeMap.style(0)==PactTreeMap.Style.ROOT&&PactTreeMap.style(1)==PactTreeMap.Style.START
    &&PactTreeMap.style(2)==PactTreeMap.Style.FORK&&PactTreeMap.style(4)==PactTreeMap.Style.KEYSTONE
    &&PactTreeMap.style(8)==PactTreeMap.Style.MASTERY,"meaningful shapes");
  for(int w:new int[]{160,320,640,1440})for(int h:new int[]{120,280,600}){
   var v=new PactTreeMap.View(0,0,w,h);
   for(int id=0;id<PactTreeBalance.COUNT;id++){var q=v.position(id);check(v.inside(q.x(),q.y()),"reset shows all branches");}
  }
  System.out.println("SKILL TREE MAP PASS");
 }
}

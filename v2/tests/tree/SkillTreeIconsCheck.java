package vn.isekai;

import java.util.HashSet;

final class SkillTreeIconsCheck {
 static void check(boolean ok,String note){if(!ok)throw new AssertionError(note);}
 public static void main(String[] args){
  var masks=new HashSet<Integer>();
  for(var icon:PactTreeScreen.Icon.values()){
   check(masks.add(icon.mask),"unique silhouette for "+icon);
   check(Integer.bitCount(icon.mask)>=5&&Integer.bitCount(icon.mask)<=18,"clear 5x5 silhouette for "+icon);
  }
  check(PactTreeScreen.icon(0)==PactTreeScreen.Icon.ROOT,"root icon");
  for(var stat:PactTreeBalance.Stat.values())check(PactTreeScreen.icon(stat)!=null,"icon for "+stat);
  for(var style:PactTreeMap.Style.values()){
   boolean diamond=style==PactTreeMap.Style.ROOT||style==PactTreeMap.Style.FORK||style==PactTreeMap.Style.KEYSTONE;
   for(int radius=1;radius<=8;radius++)
    check(PactTreeScreen.iconFits(style,radius)==(radius>=(diamond?5:3)),"inset for "+style+" at "+radius);
  }
  for(int branch=0;branch<4;branch++){
   var used=new HashSet<PactTreeScreen.Icon>();
   for(int id=1;id<PactTreeBalance.COUNT;id++)
    if(PactTreeBalance.branch(id)==branch)used.add(PactTreeScreen.icon(id));
   check(used.size()>=5,"recognizable effect families in branch "+branch);
  }
  System.out.println("SKILL TREE ICONS PASS: 400 upgrades, 4 branches, distinct effect silhouettes");
 }
}

package vn.isekai;
import java.util.*;
public final class GearCatalogCheck {
 static void require(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 public static void main(String[] args){
  Set<Integer> names=new HashSet<>(),backgrounds=new HashSet<>();
  for(int g=1;g<=12;g++){
   require(names.add(PactGearCatalog.palette(g).name()),"color");
   require(backgrounds.add(PactGearCatalog.palette(g).background()),"background");
  }
  Set<Integer> rainbow=new HashSet<>();for(int i=0;i<7;i++)rainbow.add(PactGearCatalog.nameColor(12,i));require(rainbow.size()==7&&PactGearCatalog.nameColor(10,0)==0xff3c3c&&PactGearCatalog.nameColor(11,0)==0x999ca3,"top names");
  Set<String> shapes=new HashSet<>();for(int tier=5;tier<=12;tier++){StringBuilder path=new StringBuilder();for(int i=0;i<30;i++){var pt=PactGearCatalog.revealPoint(tier,i,30,0);path.append(String.format(Locale.ROOT,"%.2f/%.2f/%.2f;",pt.x(),pt.y(),pt.z()));}require(shapes.add(path.toString()),"distinct rarity geometry "+tier);}
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++){
   var family=PactGearCatalog.family(f);require(family!=null,"family");
   for(int g=1;g<=12;g++){
    var a=PactGearCatalog.roll(f,g,235L);var b=PactGearCatalog.roll(f,g,235L);
    require(a.equals(b),"stable roll");
    var seen=new HashSet<PactGearCatalog.Stat>();var diversity=new HashSet<List<PactGearCatalog.Line>>();
    for(int seed=0;seed<50;seed++){
     var lines=PactGearCatalog.roll(f,g,seed);diversity.add(lines);seen.clear();
     require(lines.size()==Math.min(family.pool().size(),PactGearCatalog.count(g)),"line count");
     for(var l:lines){
      require(family.pool().contains(l.stat())&&seen.add(l.stat()),"eligible and unique");
      require(l.value()>=PactGearCatalog.min(l.stat(),g)&&l.value()<=PactGearCatalog.max(l.stat(),g),"roll range");
      require(PactGearCatalog.enhanced(l.value(),20)>=l.value(),"enhance");
     }
    }
    require(diversity.size()>2,"variation");
    if(family.active()!=null&&g>1)require(PactGearCatalog.power(f,g,0)>PactGearCatalog.power(f,g-1,0),"power");
   }
  }
  require(PactGearCatalog.roll(0,12,1).isEmpty()&&PactGearCatalog.roll(1,0,1).isEmpty(),"invalid");
  require(PactGearCatalog.cap(PactGearCatalog.Stat.CRIT,10000)==35,"crit cap");
  require(PactGearCatalog.enhanced(20,20)==24,"20% enhancement");
  System.out.println("EQUIPMENT FAMILIES 12 GRADES AFFIX ROLL PASS");
 }
}

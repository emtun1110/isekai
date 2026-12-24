package vn.isekai;
import java.util.*;
public final class GearCatalogCheck {
 static void require(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 public static void main(String[] args){
  require(PactGearCatalog.FAMILIES==46,"8 new weapon + 4 armor families");
  for(int f=35;f<=42;f++){require(PactGearCatalog.weapon(f),"new weapon family "+f);require(PactGearCatalog.passives(f,12).size()>0,"distinct new passive");}
  for(int f=43;f<=46;f++){require(!PactGearCatalog.weapon(f)&&PactGearCatalog.supportSignature(f,10)!=null,"new armor passive "+f);}
  for(int g=1;g<=12;g++)require(PactGearCatalog.power(12,g,20)==0,"shield may never have G");
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++)for(int g=1;g<=4;g++)require(PactGearCatalog.power(f,g,0)==0,"low grade has no G");
  require(PactGearCatalog.power(3,12,20)==0,"single passive weapon may never cast");
  require(PactGearCatalog.power(4,12,20)==0,"dual passive weapon may never cast");
  require(PactGearCatalog.power(7,7,0)>0,"Sao Băng active at grade 7");
  Set<Integer> names=new HashSet<>(),backgrounds=new HashSet<>();
  for(int g=1;g<=12;g++){
   require(names.add(PactGearCatalog.palette(g).name()),"color");
   require(backgrounds.add(PactGearCatalog.palette(g).background()),"background");
  }
  Set<Integer> rainbow=new HashSet<>();for(int i=0;i<7;i++)rainbow.add(PactGearCatalog.nameColor(12,i));require(rainbow.size()==7&&PactGearCatalog.nameColor(10,0)==0xff3c3c&&PactGearCatalog.nameColor(11,0)==0x999ca3,"top names");
  Set<String> shapes=new HashSet<>();for(int tier=5;tier<=12;tier++){StringBuilder path=new StringBuilder();for(int i=0;i<30;i++){var pt=PactGearCatalog.revealPoint(tier,i,30,0);path.append(String.format(Locale.ROOT,"%.2f/%.2f/%.2f;",pt.x(),pt.y(),pt.z()));}require(shapes.add(path.toString()),"distinct rarity geometry "+tier);}
  int actives=0,single=0,dual=0;
  Set<String> heldSignatures=new HashSet<>();
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++){
   var family=PactGearCatalog.family(f);require(family!=null,"family");
   if(PactGearCatalog.hasG(f,12))actives++;
   else if(PactGearCatalog.passives(f,12).size()==1)single++;
   else if(PactGearCatalog.passives(f,12).size()==2)dual++;
   StringBuilder motif=new StringBuilder();
   for(int i=0;i<12;i++){var p=PactGearCatalog.signaturePoint(f,12,i,12,.5);motif.append(String.format(Locale.ROOT,"%.4f/%.4f/%.4f;",p.x(),p.y(),p.z()));}
   require(heldSignatures.add(motif.toString()),"distinct family motif "+f);
   for(int g=1;g<=12;g++){
    boolean active=PactGearCatalog.hasG(f,g);
    require((PactGearCatalog.active(f,g)!=null)==active,"active profile coherence");
    require((PactGearCatalog.power(f,g,0)>0)==active&&PactGearCatalog.mana(f,g)==0&&(PactGearCatalog.cd(f,g)>0)==active,"active values coherence");
    require(!active||PactGearCatalog.weapon(f)&&g>=5&&f!=12,"active main weapon only");
    var ps=PactGearCatalog.passives(f,g);
    require(ps.size()<=2&&(!active||ps.size()==1||PactGearCatalog.newActive(f)),"passive slots");
    if(PactGearCatalog.weapon(f)){
     require(!ps.isEmpty(),"real weapon passive");
     require(g==1||PactGearCatalog.normalBonus(f,g)>=PactGearCatalog.normalBonus(f,g-1),"nondecreasing ordinary power");
     if(g==12)require(PactGearCatalog.normalBonus(f,g)>=58,"high grade progression");
    }
    boolean any=false;
    for(int hits=1;hits<=6;hits++)for(boolean ranged:new boolean[]{false,true})for(boolean magic:new boolean[]{false,true})for(double hp:new double[]{.25,.9}){
     var pr=PactGearCatalog.evaluate(f,g,new PactGearCatalog.AttackContext(hits,100,hp,hp,ranged,magic,true));
     require(pr.bonus()>=0&&pr.bonus()<=30&&pr.pierce()<=24&&pr.slowTicks()<=60&&pr.leech()<=8,"bounded proc");
     if(!PactGearCatalog.suited(f,ranged,magic))require(!pr.triggered(),"incorrect damage source");
     any|=pr.triggered();
    }
    require(!PactGearCatalog.weapon(f)||any,"weapon has reachable passive "+f);
    for(int i=0;i<PactGearCatalog.heldPoints(g);i++){
     var pt=PactGearCatalog.signaturePoint(f,g,i,PactGearCatalog.heldPoints(g),.5);
     require(Double.isFinite(pt.x())&&Double.isFinite(pt.y())&&Double.isFinite(pt.z())&&Math.max(Math.abs(pt.x()),Math.max(Math.abs(pt.y()),Math.abs(pt.z())))<1,"held FX bound");
    }
    require(PactGearCatalog.heldPoints(g)<=8&&PactGearCatalog.impactPoints(g,true)<=17,"FX budget");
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
    if(PactGearCatalog.hasG(f,g)&&PactGearCatalog.hasG(f,g-1))require(PactGearCatalog.power(f,g,0)>PactGearCatalog.power(f,g-1,0),"power");
   }
  }
  require(!PactGearCatalog.awakened(7,8,20)&&!PactGearCatalog.awakened(7,9,9)&&PactGearCatalog.awakened(7,9,10),"awakening gate");
  require(PactGearCatalog.signaturePower(7,9,10,3)>0&&PactGearCatalog.signaturePower(7,9,10,2)==0,"marks threshold");
  require(PactGearCatalog.signaturePower(26,9,10,3)>0&&PactGearCatalog.signaturePower(26,9,10,2)==0,"heat threshold");
  require(PactGearCatalog.resonance(7,7,List.of(new PactGearCatalog.Line(PactGearCatalog.Stat.RANGED,8)))>0,"single item resonance");
  require(PactGearCatalog.resonance(7,4,List.of(new PactGearCatalog.Line(PactGearCatalog.Stat.RANGED,8)))==0,"low tier resonance off");
  require(PactGearCatalog.resonance(7,7,List.of(new PactGearCatalog.Line(PactGearCatalog.Stat.GUARD,8)))==0,"wrong resonance stat");
  require(PactGearCatalog.synergy(7,7,16,7,List.of())==3,"bow and mobile boots optional synergy");
  require(PactGearCatalog.synergy(1,7,14,7,List.of())==3,"physical and defensive armor optional synergy");
  require(PactGearCatalog.synergy(8,7,21,7,List.of())==3,"staff and mana ring optional synergy");
  require(PactGearCatalog.synergy(7,4,16,7,List.of())==0&&PactGearCatalog.synergy(7,7,16,4,List.of())==0,"low grades do not resonate");
  require(PactGearCatalog.synergy(7,7,14,7,List.of())==0&&PactGearCatalog.synergy(7,7,7,7,List.of())==0,"no unrelated weapon or armor resonance");
  require(actives==17&&single>=2&&dual>=3,"active/passive diversity");
  for(int f:new int[]{8,9,19,34,40,41})for(int g=1;g<=12;g++){
   require(PactGearCatalog.hasNormalLaunch(f)&&PactGearCatalog.normalPower(f,g,0)>0&&PactGearCatalog.normalRange(f,g)>=11,"normal ranged role");
   require(g==1||PactGearCatalog.normalPower(f,g,0)>PactGearCatalog.normalPower(f,g-1,0),"normal grade progression");
  }
  for(int f=1;f<=46;f++)if(PactGearCatalog.weapon(f))require(PactGearCatalog.weaponSignature(f,12)!=null,"derived role stat");
  var close=PactGearCatalog.evaluate(7,7,new PactGearCatalog.AttackContext(1,9,.7,1,true,false,false));
  var far=PactGearCatalog.evaluate(7,7,new PactGearCatalog.AttackContext(1,100,.7,1,true,false,false));
  require(close.bonus()==0&&far.bonus()>0,"Cung Sao Băng ranged threshold");
  require(PactGearCatalog.shieldGuard(12)>PactGearCatalog.shieldGuard(7)&&PactGearCatalog.shieldReflect(12)>0,"real shield passives");
  require(PactGearCatalog.supportSignature(14,10)!=null,"armor signature");
  require(PactGearCatalog.roll(0,12,1).isEmpty()&&PactGearCatalog.roll(1,0,1).isEmpty(),"invalid");
  require(PactGearCatalog.cap(PactGearCatalog.Stat.CRIT,10000)==35,"crit cap");
  require(PactGearCatalog.enhanced(20,20)==24,"20% enhancement");
  System.out.println("EQUIPMENT FAMILIES 12 GRADES AFFIX ROLL PASS");
  System.out.println("GEAR SIGNATURE PROFILE PASS "+actives+" ACTIVE / "+single+" SINGLE / "+dual+" DUAL • 46 FAMILIES");
 }
}

package vn.isekai;
import java.util.*;
import java.security.*;
import java.nio.*;
class ExtendedVfxTest{
 static void ok(boolean v,String desc){if(!v)throw new AssertionError(desc);}
 static void samePoint(PactGearFxPlan.Point a,PactGearFxPlan.Point b){ok(a.x()==b.x()&&a.y()==b.y()&&a.z()==b.z(),"gear position changed");ok(b.size()>=.08&&b.size()<=2&&Float.isFinite(b.size()),"gear size");}
 static void points(List<PactGearFxPlan.Point>a,List<PactGearFxPlan.Point>b){ok(a.size()==b.size(),"gear count");for(int i=0;i<a.size();i++)samePoint(a.get(i),b.get(i));}
 static void checkScene(PactCinematicGearFx.Scene a,PactCinematicGearFx.Scene b,int mode){ok(a.lifetime()==b.lifetime()&&a.motion()==b.motion(),"scene life/motion");ok(b.parts().size()>=a.parts().size()&&b.parts().size()<=a.parts().size()+1,"part count");ok(b.parts().subList(0,a.parts().size()).equals(a.parts()),"original parts mutated");for(var part:b.parts())ok(part.quads().size()%2==0,"quad pairs");for(double tick=0;tick<b.lifetime();tick+=1.3){for(int budget:new int[]{2,8,96}){var q=AstralGearPolish.meshFrame(b,tick,mode,budget);ok(q.size()<=budget,"quota");for(var x:q)for(var v:List.of(x.a(),x.b(),x.c(),x.d()))ok(Double.isFinite(v.x()+v.y()+v.z())&&Float.isFinite(v.alpha())&&v.alpha()>=0&&v.alpha()<=1,"gear vertex");}}ok(AstralGearPolish.meshFrame(b,b.lifetime(),mode,96).isEmpty(),"scene expiry");}
 static void hash(MessageDigest m,double x){m.update(ByteBuffer.allocate(8).putLong(Math.round(x*100000)).array());}
 static PactGearFxPlan.Vertex v(double x,double y){return new PactGearFxPlan.Vertex(x,y,0,0xffffff,1);}
 static void continuity(){var all=new ArrayList<PactGearFxPlan.Quad>();for(int i=0;i<32;i++){all.add(new PactGearFxPlan.Quad(v(i,1),v(i+1,1),v(i+1,0),v(i,0)));all.add(new PactGearFxPlan.Quad(v(i,0),v(i+1,0),v(i+1,-1),v(i,-1)));}var part=new PactCinematicGearFx.Part(List.copyOf(all),0,1,10,1);var scene=new PactCinematicGearFx.Scene(List.of(part),10,0);var q=AstralGearPolish.meshFrame(scene,1,0,8);ok(q.size()==8,"continuity cap");ok(q.get(0).a().x()==0&&q.get(6).b().x()==32,"continuity endpoints");for(int i=0;i<6;i+=2)ok(q.get(i).b().x()==q.get(i+2).a().x()&&q.get(i).c().x()==q.get(i+2).d().x(),"ribbon gap");System.out.println("PASS contiguous ribbon 32 segments -> 4 merged, no gap");}
 public static void main(String[] args)throws Exception{continuity();
  int boss=0,warning=0;Set<String> fingerprint=new HashSet<>();Set<AstralBossPolish.Theme> theme=new HashSet<>();
  for(int type=0;type<4;type++)for(int move=0;move<(type==0?10:type==3?12:14);move++){
    ok(theme.add(AstralBossPolish.theme(type,move)),"boss theme duplicate");MessageDigest md=MessageDigest.getInstance("SHA-256");
    for(int stage=0;stage<7;stage++)for(boolean lite:new boolean[]{false,true})for(int quality=0;quality<3;quality++){
     FrameBudget.quality=quality;var s=new PactBossFxPlan.Scene(1,500,3,1,type,move,stage,0,-24,24,0,0,0,0,40,0x765caa,lite);
     for(int age=-1;age<=40;age++){
      var a=PactBossFxPlan.frame(s,age);var b=AstralBossPolish.frame(s,age);ok(b.size()<=a.size()&&b.size()<=44,"boss point quota");if(a.isEmpty())ok(b.isEmpty(),"boss expiry/odd tick");for(var p:b){ok(Double.isFinite(p.x()+p.y()+p.z())&&PactBossFxPlan.inside(s,p.x(),p.z())&&!p.danger(),"boss point");if(stage==2&&!lite&&quality==0){hash(md,p.x());hash(md,p.y());hash(md,p.z());}}boss++;
     }
     if(stage<2){for(int i=0;i<20;i++)for(boolean danger:new boolean[]{false,true}){var style=AstralBossPolish.warningStyle(0,1,s,true,danger,i);int r=style.rgb()>>16&255,g=style.rgb()>>8&255;ok(danger?r>g&&style.scale()>=1.22f:g>r&&style.scale()<=.95f,"warning classification/size");warning++;}var grid=PactBossFxPlan.warning(s,0,0);for(var point:grid)ok(point.danger()==PactBossFxPlan.danger(s,point.x(),point.z()),"original warning classification");}
    }ok(fingerprint.add(HexFormat.of().formatHex(md.digest())),"boss geometry duplicate");
  }
  int edgeCases=0;for(int t=0;t<4;t++)for(int m=0;m<(t==0?10:t==3?12:14);m++)for(int stage=0;stage<6;stage++)for(int floor:new int[]{5,499,500,1500,2500,4000})for(int bound:new int[]{8,24,52})for(double origin:new double[]{0,bound-.15,bound+1}){
   var s=new PactBossFxPlan.Scene(1,floor,2,1,t,m,stage,0,-bound,bound,0,0,origin,origin,40,0x92aacc,false);for(int age:new int[]{0,10,24,38}){var a=PactBossFxPlan.frame(s,age);var b=AstralBossPolish.frame(s,age);ok(b.size()<=a.size(),"boss boundary count");for(var p:b)ok(PactBossFxPlan.inside(s,p.x(),p.z()),"boss boundary");edgeCases++;}}
  System.out.println("PASS boss extra boundary/floor cases="+edgeCases);
  int gear=0,staff=0,impact=0,trail=0,families=0;
  Set<String> forms=new HashSet<>();for(int f=0;f<60;f++){boolean familyHit=false;for(int grade=1;grade<=12;grade++){
   if(!PactGearCatalog.valid(f,grade))continue;
   for(int kind=0;kind<5;kind++){
    boolean stationary=kind==1||kind==2;var c=new PactGearFxPlan.Cast(kind,1,"minecraft:overworld",f,grade,false,0,80,0,.12,stationary?0:2,0,stationary?0:1);
    if(!c.valid())continue;familyHit=true;points(PactGearFxPlan.frame(c),AstralGearPolish.frame(c));
    for(int mode=0;mode<3;mode++)for(int motion=0;motion<3;motion++){
     if(PactStaffSpell.available(f,grade)&&(kind==0||kind==3||kind==4)){checkScene(PactStaffFx.scene(c,mode,motion),AstralGearPolish.staffScene(c,mode,motion),mode);staff++;}
     else{checkScene(PactCinematicGearFx.scene(c,mode,motion),AstralGearPolish.scene(c,mode,motion),mode);gear++;}
    }
    if(kind==3){for(int mode=0;mode<3;mode++)for(int age=0;age<20;age++){points(PactGearFxPlan.flightHead(c,age,mode),AstralGearPolish.flightHead(c,age,mode));trail++;}}
   }
   if(PactGearCatalog.weapon(f))for(boolean magic:new boolean[]{true,false})for(int motion=0;motion<3;motion++){checkScene(PactCinematicGearFx.impact(f,grade,.2,magic,motion),AstralGearPolish.impact(f,grade,.2,magic,motion),0);points(PactGearFxPlan.hitSparks(f,grade,.2),AstralGearPolish.hitSparks(f,grade,.2));impact++;}
   points(PactGearFxPlan.trail(f,grade,1,.2,.1),AstralGearPolish.trail(f,grade,1,.2,.1));trail++;
  }if(familyHit)families++;}
  int shadow=0,nova=0;for(int kind=0;kind<=8;kind++)for(int variant=0;variant<10;variant++)for(int age=-1;age<=40;age++){
   var a=PactShadowFxPlan.frame(kind,age,40,1,0,3,.1,2,variant);var b=AstralShadowPolish.frame(kind,age,40,1,0,3,.1,2,variant);ok(a.size()==b.size(),"shadow partition");for(int i=0;i<a.size();i++){var p=a.get(i);var q=b.get(i);ok(p.x()==q.x()&&p.y()==q.y()&&p.z()==q.z()&&p.silver()==q.silver(),"shadow point identity");}shadow++;}
  for(int kind=1;kind<=7;kind++)for(int seed=0;seed<16;seed++)for(int t=0;t<=10;t++){
   var a=new SigilFx.Batch();var b=new SigilFx.Batch();VfxNova.stamp(a,kind,2,1,3,0xaabbee,seed,t/10.,1);AstralNovaPolish.stamp(b,kind,2,1,3,0xaabbee,seed,t/10.,1);ok(a.decals.size()==b.decals.size(),"nova count");if(!a.decals.isEmpty()){var p=a.decals.get(0);var q=b.decals.get(0);ok(p.a().equals(q.a())&&p.c().equals(q.c())&&q.opacity()<=p.opacity()&&q.id()>=0&&q.id()<103,"nova geometry/alpha");if(kind==1)ok(p.equals(q),"warning sprite changed");}nova++;}
  System.out.printf("PASS boss frames=%d / %d unique profiles, warning style=%d; gear family=%d scene=%d staff=%d impact=%d flight/trail=%d; shadow=%d nova=%d%n",boss,fingerprint.size(),warning,families,gear,staff,impact,trail,shadow,nova);
 }
}

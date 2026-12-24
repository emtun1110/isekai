package vn.isekai;
import java.util.*;
/** Deterministic adversarial queue, particle/share and cosmetic guard policy tests. */
final class GearVfxRobustCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static PactGearFxPlan.Cast cast(int actor,String dim,int kind,int family,int tier,double x){return new PactGearFxPlan.Cast(kind,actor,dim,family,tier,false,x,80,0,0,kind==1?0:3,0,0);}
 public static void main(String[] args){
  for(int mode=0;mode<3;mode++){
   int left=PactGearFxPlan.budget(mode),initial=left;int min=99,max=0;
   for(int i=0;i<5;i++){int q=PactGearFxPlan.fairQuota(left,5-i,PactGearFxPlan.allowance(12,mode));check(q>0,"five-party cast never starves mode="+mode);min=Math.min(min,q);max=Math.max(max,q);left-=q;}
   check(max-min<=1&&left==0&&initial<=112,"fair whole-budget allocation");
  }
  Object world=new Object();for(int i=0;i<140;i++)check(PactClientFxBudget.claim(world,1,false),"actual shared reservation");
  check(PactClientFxBudget.availableGeneric(world,1)==4,"fair allocation sees actual shared remainder");check(PactGearFxPlan.fairQuota(4,5,40)==1,"own first receives last shared capacity");
  check(PactClientFxBudget.availableGeneric(world,2)==144,"tick resets budget");
  var g=cast(9,"minecraft:overworld",0,7,12,0);var guard=cast(9,"minecraft:overworld",1,12,12,0);
  check(g.valid()&&guard.valid(),"real G/guard distinct validated kinds");
  check(!PactGearCatalog.hasG(12,12)&&!cast(9,"minecraft:overworld",0,12,12,0).valid(),"shield remains passive-only");
  check(!cast(9,"minecraft:overworld",1,7,12,0).valid()&&!cast(9,"minecraft:overworld",1,12,4,0).valid()&&!cast(-1,"minecraft:overworld",0,7,12,0).valid(),"reject forged guard/actor");
  check(!cast(9,"INVALID dimension",0,7,12,0).valid(),"reject malformed dimension");
  var pts=PactGearFxPlan.frame(guard);var quads=PactGearFxPlan.ribbon(guard,0);
  check(pts.size()<=16&&!pts.isEmpty()&&quads.size()<=12&&!quads.isEmpty(),"restrained guard cue");
  for(var p:pts)check(p.x()>=0&&p.x()*p.x()+p.z()*p.z()<=2.25&&p.y()<=2&&p.size()<.8,"forward small actual guard geometry");
  check(PactGearFxPlan.ribbon(guard,2).isEmpty(),"minimal no guard mesh");
  PactGearArrowState.clear();long now=1_000_000_000L;
  PactGearArrowState.cast(g,"minecraft:the_nether",now);check(PactGearArrowState.nextCast(now)==null,"late other-dimension packet rejected");
  PactGearArrowState.cast(g,"minecraft:overworld",now);check(PactGearArrowState.nextCast(now+700_000_000L)==null,"stale received cue never replays");
  for(int i=0;i<28;i++)PactGearArrowState.cast(cast(9,"minecraft:overworld",0,7,12,i),"minecraft:overworld",now+i);
  check(PactGearArrowState.casts.size()==24&&PactGearArrowState.nextCast(now+29).x()==4,"bounded newest queue ordered");
  PactGearArrowState.clear();for(int i=0;i<10;i++)PactGearArrowState.cast(cast(i+20,"minecraft:overworld",0,7,12,i),"minecraft:overworld",now+i);
  PactGearArrowState.cast(g,"minecraft:overworld",now+11);var batch=PactGearArrowState.takeCasts(5,now+12,9,0,80,0);
  check(batch.size()==5&&batch.get(0).actor()==9&&PactGearArrowState.casts.size()==6,"own cue bypasses FIFO backlog, other valid cues retained");
  PactGearArrowState.clear();PactGearArrowState.cast(g,"minecraft:overworld",now);PactGearArrowState.clear();check(PactGearArrowState.nextCast(now)==null,"logout clears pending cosmetics");
  var impact=new PactGearArrowState.Impact(9,"minecraft:overworld",1,12,false,0,80,0,0);
  PactGearArrowState.impact(impact,"minecraft:the_end",now);check(PactGearArrowState.nextImpact(now)==null,"late ordinary cross-dimension rejected");
  PactGearArrowState.impact(impact,"minecraft:overworld",now);check(PactGearArrowState.nextImpact(now+700_000_000L)==null,"stale ordinary cue expires");
  check(PactGearFxPlan.audioGain(1,true)==1&&PactGearFxPlan.audioGain(6,true)==1&&PactGearFxPlan.audioGain(6,false)<1,"own audio preserved, crowd accents softened");
  check(!PactGearFxPlan.sound(6,12,true).id().equals(PactGearFxPlan.sound(1,12,true).id())&&!PactGearFxPlan.sound(32,12,true).id().equals(PactGearFxPlan.sound(1,12,true).id()),"distinct scythe and dual blade cues");
  for(int tier=5;tier<=12;tier++)for(int f=0;f<=46;f++)for(int mode=0;mode<3;mode++){
   var drop=PactGearFxPlan.drop(f,tier,mode,.37);int count=mode==0?6:mode==1?3:1;
   check(drop.size()==count,"bounded rare floor sparkle exact mode count");var palette=new HashSet<Integer>();
   for(var p:drop){check(p.x()*p.x()+p.z()*p.z()<=.13&&p.y()>=.03&&p.y()<=.65&&p.size()<=.65,"short rare item sparkle, no beam");palette.add(p.color());}
   check(palette.size()<=3,"restrained family/tier gold/cyan palette, no rainbow cycle");
  }
  for(int tier=5;tier<=12;tier++){var reveal=PactGearFxPlan.reveal(tier);check(reveal.size()>=8&&reveal.size()<=12,"bounded one-shot rarity reveal");for(var p:reveal)check(p.x()*p.x()+p.z()*p.z()<=1&&p.y()>=.2&&p.y()<=1.4&&p.size()<=.85,"short near-character rare reveal");}
  check(PactGearFxPlan.drop(1,4,0,0).isEmpty()&&PactGearFxPlan.reveal(4).isEmpty(),"I–IV no added rare effects");
  for(int f:new int[]{2,32})for(int tier=5;tier<=12;tier++){
   var c=new PactGearFxPlan.Cast(0,9,"minecraft:overworld",f,tier,false,0,80,0,0,3,0,0);
   var cuts=PactGearFxPlan.frame(c);check(!cuts.isEmpty()&&cuts.size()<=40,"bounded actual locked melee cuts");
   check(cuts.stream().allMatch(v->Math.hypot(v.x()-3,v.z())<2),"locked crescent centers on actual target instead of origin beam");
   var strip=PactGearFxPlan.ribbon(c,0);check(!strip.isEmpty()&&strip.size()<=24,"locked crescent capped mesh");
   for(var q:strip)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))check(Math.hypot(v.x()-3,v.z())<2,"actual-target ribbon not fake projectile");
   check(PactGearFxPlan.ribbon(c,1).size()<=12&&PactGearFxPlan.ribbon(c,2).isEmpty(),"locked cut honors density");
  }
  var focusedBow=PactGearFxPlan.frame(new PactGearFxPlan.Cast(0,9,"minecraft:overworld",7,12,false,0,80,0,0,3,0,0));
  check(focusedBow.get(0).x()==0&&focusedBow.get(focusedBow.size()-1).x()==3,"real bow FOCUS remains thin origin-to-target beam");
  System.out.println("GEAR VFX ROBUST PASS FIVE FAIR MODES SHARED BUDGET PASSIVE GUARD DIMENSION EXPIRY DISTINCT AUDIO DROP REVEAL LOCKED CRESCENTS");
 }
}

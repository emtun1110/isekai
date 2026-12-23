package vn.isekai;

import static vn.isekai.PactJobSkills.Effect.*;

/** Approved ten-rank progression. Endpoints are explicit for each of the 31 careers. */
final class PactCareerCatalog {
 private PactCareerCatalog(){}
 enum Target {
  SELF("Bản thân"), AID("Đồng đội trong tầm"), DIRECT("Nhắm mục tiêu"), LINE("Đường thẳng"), CONE("Nón phía trước"), RING("Vòng quanh thân"), CLUSTER("Cụm quanh mục tiêu"), CHAIN("Lan liên tiếp");
  final String label;Target(String label){this.label=label;}
 }
 enum CastKind { FREE_SELF, FREE_AID, FREE_DIRECTION, FREE_AREA, LOCK_TARGET }
 /** Classification follows the mechanic, not the horizontal aim shape alone.
  * Conditional bonus effects (HUNT, EXECUTE, DETONATE etc.) are not requirements. */
 static CastKind castKind(int kit,int slot){
  if(kit==26)return switch(slot){case 0->CastKind.FREE_SELF;case 1,3->CastKind.LOCK_TARGET;case 2->CastKind.FREE_DIRECTION;case 4->CastKind.FREE_AREA;default->throw new IllegalArgumentException("slot");};
  if((kit==5&&slot==3)||(kit==16&&slot==0)||(kit==21&&slot==0)||(kit==28&&slot==2))return CastKind.LOCK_TARGET;
  return switch(target(kit,slot)){
   case SELF->CastKind.FREE_SELF;case AID->CastKind.FREE_AID;
   case LINE,CONE,DIRECT,CHAIN->CastKind.FREE_DIRECTION;
   case RING,CLUSTER->CastKind.FREE_AREA;
  };
 }
 static boolean requiresTarget(int kit,int slot){return castKind(kit,slot)==CastKind.LOCK_TARGET;}
 enum Theme { STEEL, ARCANE, SHADOW, ARROW, LIGHT, SPIRIT, BLADE, BLOOD, GUARD, FIRE, FROST, SPACE, VEIL, VENOM, TWIN, SNIPER, HUNT, CURSE, HOLY, MUSIC, BARRIER, NECRO, PACT, ELEMENT, SWORD, PRISM, MARKSMAN, SUMMON, SAINT, PALADIN, ECLIPSE }
 record Limits(Theme theme,int[] power,int[] mana,int[] cooldown,int[] seconds,Target[] patterns){}
 private static Limits l(Theme t,int[] p,int[] m,int[] c,int[] d,Target... a){
  if(p.length!=5||m.length!=5||c.length!=5||d.length!=5||a.length!=5)throw new IllegalArgumentException("Five slots");
  return new Limits(t,p,m,c,d,a);
 }
 private static int[] a(int... n){return n;}
 static final Target S=Target.SELF,A=Target.AID,D=Target.DIRECT,L=Target.LINE,C=Target.CONE,R=Target.RING,G=Target.CLUSTER,H=Target.CHAIN;
 // Damage is the maximum total budget before armor. Healing is a separate bounded HP budget.
 // Charge/defensive effects have zero damage and a duration instead. CD is the full base cooldown.
 private static final Limits[] TABLE={
  l(Theme.STEEL,a(220,290,0,460,1250),a(35,55,45,85,145),a(8,12,15,24,118),a(0,0,6,0,0),D,C,S,C,L),
  l(Theme.ARCANE,a(210,260,320,0,1200),a(38,60,65,80,145),a(9,13,15,24,120),a(0,5,0,8,0),D,G,C,S,R),
  l(Theme.SHADOW,a(260,240,0,520,1450),a(40,48,50,85,145),a(8,12,16,24,120),a(0,0,7,0,0),D,C,S,D,D),
  l(Theme.ARROW,a(220,275,280,490,1320),a(36,52,65,85,145),a(9,13,16,24,118),a(0,5,8,0,0),D,D,D,H,G),
  l(Theme.LIGHT,a(24,0,0,38,95),a(35,52,55,80,135),a(13,18,16,25,110),a(0,7,7,0,0),A,A,A,A,A),
  l(Theme.SPIRIT,a(200,0,300,455,1200),a(38,58,60,85,145),a(9,20,16,22,120),a(0,9,3,0,0),D,S,G,D,G),
  l(Theme.BLADE,a(250,345,330,570,1600),a(38,60,70,90,150),a(8,12,14,24,120),a(0,0,0,5,0),D,C,L,C,L),
  l(Theme.BLOOD,a(260,315,0,650,1700),a(38,60,65,95,150),a(10,13,18,26,125),a(0,0,7,0,0),C,C,S,D,R),
  l(Theme.GUARD,a(170,0,0,430,0),a(35,50,70,80,145),a(12,17,22,23,115),a(4,7,9,0,15),C,S,A,C,A),
  l(Theme.FIRE,a(230,340,430,580,1800),a(42,62,75,90,155),a(10,13,17,26,128),a(5,6,0,7,0),D,R,G,G,G),
  l(Theme.FROST,a(205,250,385,500,1550),a(40,58,70,90,150),a(10,15,18,26,125),a(5,3,0,6,0),D,G,C,R,G),
  l(Theme.SPACE,a(245,260,380,510,1700),a(42,62,72,90,155),a(10,14,17,25,128),a(0,0,0,0,0),L,D,C,G,G),
  l(Theme.VEIL,a(0,370,280,530,1800),a(35,62,70,88,150),a(18,9,13,25,125),a(8,0,0,5,0),S,D,L,C,D),
  l(Theme.VENOM,a(190,285,420,530,1580),a(38,58,70,85,145),a(11,14,18,25,126),a(5,7,0,6,0),D,G,H,R,G),
  l(Theme.TWIN,a(235,320,350,680,1750),a(40,60,70,95,150),a(8,12,15,25,123),a(0,0,0,0,0),C,L,D,D,R),
  l(Theme.SNIPER,a(255,380,0,540,1750),a(40,65,60,95,155),a(9,13,20,26,128),a(0,0,7,5,0),D,L,S,D,L),
  l(Theme.HUNT,a(185,255,440,0,1450),a(36,55,72,85,145),a(9,15,17,28,118),a(8,3,0,10,0),D,G,H,S,G),
  l(Theme.CURSE,a(210,315,355,570,1650),a(40,60,72,90,150),a(10,13,17,25,123),a(5,6,0,6,7),D,L,C,H,R),
  l(Theme.HOLY,a(32,26,0,460,110),a(35,55,70,85,140),a(13,17,22,25,115),a(0,0,9,5,0),A,A,A,C,A),
  l(Theme.MUSIC,a(0,0,300,52,0),a(35,55,70,82,145),a(15,19,18,26,110),a(7,7,0,0,14),A,A,R,A,A),
  l(Theme.BARRIER,a(0,285,325,34,0),a(38,60,72,85,145),a(20,14,17,25,120),a(8,0,3,0,15),A,C,G,A,A),
  l(Theme.NECRO,a(235,0,330,510,1500),a(40,58,72,88,148),a(12,24,17,25,123),a(0,10,6,0,0),D,S,G,G,R),
  l(Theme.PACT,a(0,330,440,560,1800),a(42,62,75,95,155),a(22,13,18,25,130),a(10,5,0,0,0),S,C,D,H,G),
  l(Theme.ELEMENT,a(230,0,0,48,1570),a(39,58,75,85,150),a(10,17,26,25,125),a(5,7,10,0,7),D,A,S,A,R),
  l(Theme.SWORD,a(260,335,450,0,1720),a(40,60,75,92,150),a(8,12,17,25,122),a(0,0,0,10,0),D,C,L,S,L),
  l(Theme.PRISM,a(235,320,430,555,1800),a(42,62,75,92,155),a(10,13,17,26,128),a(5,6,0,0,7),D,G,G,C,R),
  null, // 26: unchanged Ảnh Bộ, served only by PactShadowCatalog.
  l(Theme.MARKSMAN,a(210,375,440,515,1700),a(39,62,75,92,150),a(9,12,17,26,125),a(8,0,0,3,0),D,L,H,G,G),
  l(Theme.SUMMON,a(0,280,395,520,1530),a(40,60,72,90,148),a(20,14,17,25,120),a(10,5,0,0,0),S,G,D,G,R),
  l(Theme.SAINT,a(32,24,0,0,115),a(35,55,72,85,145),a(13,17,23,24,115),a(0,0,9,10,0),A,A,A,A,A),
  l(Theme.PALADIN,a(185,0,400,0,0),a(38,55,72,90,150),a(12,19,17,26,120),a(5,8,0,11,16),C,S,C,A,A),
  l(Theme.ECLIPSE,a(220,365,380,575,1800),a(42,62,75,95,155),a(11,15,17,26,130),a(5,0,0,0,0),D,H,G,H,G)
 };
 private static final float[] GROWTH={0,.035f,.075f,.135f,.22f,.325f,.46f,.61f,.78f,1f};
 private static final int[] MANA_START={16,22,32,48,88},CD_GAP={5,7,10,15,24};
 private static Limits limits(int kit){
  if(kit<0||kit>=TABLE.length||TABLE[kit]==null)throw new IllegalArgumentException("Not a non-shadow kit: "+kit);
  return TABLE[kit];
 }
 static Theme theme(int kit){return limits(kit).theme;}
 static Target target(int kit,int slot){return limits(kit).patterns[slot];}
 static PactJobSkills.Stats opening(int kit,int slot,PactJobSkills.Effect effect,float oldPower,int oldSeconds,int oldCooldown){
  Limits l=limits(kit);int cdEnd=l.cooldown[slot],mpEnd=l.mana[slot],dEnd=l.seconds[slot];
  int mpStart=Math.min(mpEnd-1,MANA_START[slot]+(l.theme==Theme.PRISM||l.theme==Theme.FIRE||l.theme==Theme.SPACE||l.theme==Theme.ECLIPSE?4:0));
  int cdStart=Math.min(150,Math.max(oldCooldown,cdEnd+CD_GAP[slot]));
  float power=l.power[slot]==0?0:Math.max(1,Math.min(l.power[slot],Math.round(oldPower*(slot==4&&effect!=HEAL?2.5:slot>=2&&effect!=HEAL&&effect!=CLEANSE?1.35:1))));
  int seconds=Math.min(dEnd,Math.max(0,oldSeconds));
  return new PactJobSkills.Stats(mpStart,cdStart,power,seconds);
 }
 static PactJobSkills.Stats stats(int kit,int slot,int rank,PactJobSkills.Stats start){
  Limits l=limits(kit);int r=Math.max(0,Math.min(9,rank-1));float t=r/9f,g=GROWTH[r];
  return new PactJobSkills.Stats(
   Math.round(start.mana()+(l.mana[slot]-start.mana())*t),
   Math.round(start.cooldown()+(l.cooldown[slot]-start.cooldown())*t),
   Math.round((start.power()+(l.power[slot]-start.power())*g)*10f)/10f,
   Math.round(start.seconds()+(l.seconds[slot]-start.seconds())*t));
 }
 static double dashDistance(int kit,int rank){
  double max=switch(kit){case 11->7;case 6->5;case 12->5.5;case 14->4;default->4.5;};
  return Math.round((2+(max-2)*Math.min(9,Math.max(0,rank-1))/9d)*100)/100d;
 }
 /** Fixed total budget per skill; closer or directly aimed targets get the largest share. */
 static float share(float budget,int count,int index){
  if(count<1||count>6||index<0||index>=count)return 0;
  double sum=0;for(int i=0;i<count;i++)sum+=Math.pow(.78,i);
  return (float)(budget*Math.pow(.78,index)/sum);
 }
}

package vn.isekai;

import java.util.Arrays;

/** Pure point ledger and bounded effect catalogue shared by server and tree UI. */
final class PactTreeBalance {
 static final int COUNT=401, MASTERY_RANKS=5;
 static final int CAREER_RECOVERY_CAP=1500, RECOVERY_ROUTE=117;
 private static final class RecoveryMax {
  static final double BASIS=maximum();
  private static double maximum(){
   int[] ranks=new int[COUNT];
   Arrays.fill(ranks,MASTERY_RANKS);
   return new State(1,ranks,0).basis(Stat.RECOVERY,r->r==RECOVERY_ROUTE);
  }
 }
 static int careerCooldownTicks(int ticks,int basis){
  if(ticks<=0)return 0;
  int reduction=Math.max(0,Math.min(CAREER_RECOVERY_CAP,basis));
  return (int)((ticks*(10_000L-reduction)+9_999)/10_000);
 }
 enum Stat { ROOT, MAP_PRESET, DAMAGE, GUARD, RECOVERY, SUPPORT_HEAL, SUPPORT_WARD, MANA_CAP, MANA_COST, CRIT_CHANCE, CRIT_DAMAGE, ATTACK_SPEED,
  RANGED_DAMAGE, BOSS_DAMAGE, RIPOSTE_DAMAGE, PROJECTILE_GUARD, BOSS_GUARD, MAX_HEALTH, KNOCKBACK_RESIST, FALL_GUARD, HAZARD_GUARD,
  SPELL_RANGE, REGEN_MANA, EFFECT_DURATION, CAST_SPEED, AID_RANGE, WARD_DURATION, ALLY_MANA, RESCUE_SPEED, CLEANSE_COOLDOWN }
 record Node(String name,Stat stat,int parent,int cost,int effect,boolean mastery,int x,int y){}
 // effect is expressed in basis points (100 = one percentage point).
 private static final Node[] BASE={
  new Node("Khởi nguyên",Stat.ROOT,-1,0,0,false,0,0),
  n("Sức đánh",Stat.DAMAGE,0,1,40,-72,-55),n("Đòn chuẩn",Stat.DAMAGE,1,3,100,-145,-107),
  n("Thế công",Stat.DAMAGE,2,5,110,-220,-157),n("Kiếm tâm",Stat.DAMAGE,3,6,120,-296,-190),
  n("Trọng lực",Stat.DAMAGE,2,3,40,-154,-203),n("Sắc bén",Stat.DAMAGE,3,3,40,-268,-114),
  n("Luyện kích",Stat.DAMAGE,4,1,20,-356,-227),m("Tinh luyện Công",Stat.DAMAGE,7,80,-418,-249),
  n("Thể lực",Stat.GUARD,0,1,40,-68,63),n("Giáp nhẹ",Stat.GUARD,9,3,80,-146,108),
  n("Trụ vững",Stat.GUARD,10,5,100,-218,159),n("Kiên thủ",Stat.GUARD,11,6,110,-293,204),
  n("Giữ thế",Stat.GUARD,10,3,40,-143,203),n("Vững bước",Stat.GUARD,11,3,40,-268,112),
  n("Rèn giáp",Stat.GUARD,12,1,20,-363,226),m("Tinh luyện Thủ",Stat.GUARD,15,70,-426,252),
  n("Nhịp thở",Stat.RECOVERY,0,1,25,85,-6),n("Tiết chế",Stat.RECOVERY,17,3,50,161,-37),
  n("Nhịp chiêu",Stat.RECOVERY,18,5,65,243,-79),n("Tĩnh tâm",Stat.RECOVERY,19,6,75,324,-101),
  n("Tập trung",Stat.RECOVERY,18,3,25,217,42),n("Giữ nhịp",Stat.RECOVERY,19,3,25,286,-150),
  n("Rèn nhịp",Stat.RECOVERY,20,1,15,383,-125),m("Tinh luyện Kỹ thuật",Stat.RECOVERY,23,50,451,-140),
  n("Tiếp sức",Stat.SUPPORT_HEAL,0,1,40,68,73),n("Hồi phục",Stat.SUPPORT_HEAL,25,3,70,139,126),
  n("Kết giới",Stat.SUPPORT_WARD,26,5,80,212,171),n("Hộ đội",Stat.SUPPORT_WARD,27,6,100,283,225),
  n("Chăm sóc",Stat.SUPPORT_HEAL,26,3,60,140,222),n("Che chở",Stat.SUPPORT_WARD,27,3,55,292,138),
  n("Dư âm hồi phục",Stat.SUPPORT_HEAL,28,1,25,357,251),m("Tinh luyện Hỗ trợ",Stat.SUPPORT_HEAL,31,70,427,268)
 };
 private static Node n(String name,Stat s,int parent,int cost,int effect,int x,int y){return new Node(name,s,parent,cost,effect,false,x,y);}
 private static Node m(String name,Stat s,int parent,int effect,int x,int y){return new Node(name,s,parent,6,effect,true,x,y);}
 // 8 core + 7 themed paths of 13 + 1 convergence = 100 per branch. IDs <=200 remain stable.
 private static final String[][] PATHS={
  {"Cận chiến","Tầm xa","Đấu boss","Tỷ lệ chí mạng","Sát thương chí mạng","Tốc đánh","Phản kích"},
  {"Chống cận chiến","Chặn đạn","Chống boss","Thể lực","Vững chân","Tiếp đất","Chống hiểm họa"},
  {"Hồi chiêu","Tầm kỹ năng","Hồi mana","Dự trữ mana","Tiết kiệm mana","Duy trì hiệu ứng","Tốc thi triển"},
  {"Hồi máu","Kết giới đồng đội","Hỗ trợ từ xa","Duy trì khiên","Truyền mana","Cứu đồng đội","Thanh tẩy"}
 };
 private static final String[] STEPS={"Nền tảng","Thói quen","Tập trung","Chuyên sâu","Dấu ấn","Tinh thông"};
 private static final int[] PRICES={1,3,3,5,6,6};
 private static final int[] GAINS={5,6,7,8,9,10};
 private static final int[] DEEP_GAINS={4,5,5,6,6,7,9};
 private static final int[] DEEP_PRICES={1,3,3,5,3,5,6};
 private static final String[] DEEP_STEPS={"Mở lối","Chuyển thế","Giao điểm","Hợp lưu","Điều nhịp","Thuần thục","Tinh hoa"};
 private static final String[] CONVERGE={"Hội tụ Công","Hội tụ Thủ","Hội tụ Kỹ thuật","Hội tụ Hỗ trợ"};
 private static final int[] ENTRY={1,9,17,25};
 private static final int[] ANGLE={-138,138,-38,42};
 private static final Node[] N=expand();
 private static Node[] expand(){
  var all=Arrays.copyOf(BASE,COUNT);
  for(int b=0;b<4;b++)for(int lane=0;lane<7;lane++){
   int start=33+42*b+6*lane;
   double theta=Math.toRadians(ANGLE[b]+(lane-3)*8.8);
   Stat stat=switch(b){
    case 0->switch(lane){case 1->Stat.RANGED_DAMAGE;case 2->Stat.BOSS_DAMAGE;case 3->Stat.CRIT_CHANCE;
     case 4->Stat.CRIT_DAMAGE;case 5->Stat.ATTACK_SPEED;case 6->Stat.RIPOSTE_DAMAGE;default->Stat.DAMAGE;};
    case 1->switch(lane){case 1->Stat.PROJECTILE_GUARD;case 2->Stat.BOSS_GUARD;case 3->Stat.MAX_HEALTH;
     case 4->Stat.KNOCKBACK_RESIST;case 5->Stat.FALL_GUARD;case 6->Stat.HAZARD_GUARD;default->Stat.GUARD;};
    case 2->switch(lane){case 1->Stat.SPELL_RANGE;case 2->Stat.REGEN_MANA;case 3->Stat.MANA_CAP;
     case 4->Stat.MANA_COST;case 5->Stat.EFFECT_DURATION;case 6->Stat.CAST_SPEED;default->Stat.RECOVERY;};
    default->switch(lane){case 1->Stat.SUPPORT_WARD;case 2->Stat.AID_RANGE;case 3->Stat.WARD_DURATION;
     case 4->Stat.ALLY_MANA;case 5->Stat.RESCUE_SPEED;case 6->Stat.CLEANSE_COOLDOWN;default->Stat.SUPPORT_HEAL;};
   };
   for(int step=0;step<6;step++){
    int id=start+step;
    double radius=530+step*105.0+(lane%2==0?12:0);
    double a=theta+Math.toRadians((step-2.5)*(lane%2==0?1.1:-1.1));
    all[id]=n(PATHS[b][lane]+" · "+STEPS[step],stat,step==0?ENTRY[b]:id-1,
      PRICES[step],GAINS[step],(int)Math.round(radius*Math.cos(a)),(int)Math.round(radius*Math.sin(a)));
   }
  }
  for(int b=0;b<4;b++){
   for(int lane=0;lane<7;lane++){
    int first=201+50*b+7*lane,prior=33+42*b+6*lane;
    double end=Math.toRadians(ANGLE[b]+(lane-3)*8.8+(5-2.5)*(lane%2==0?1.1:-1.1));
    for(int step=0;step<7;step++){
     int id=first+step;
     double r=1160+step*70.0+(lane%2==0?12:0);
     all[id]=n(PATHS[b][lane]+" · "+DEEP_STEPS[step],all[prior].stat(),
       step==0?prior+5:id-1,DEEP_PRICES[step],DEEP_GAINS[step],(int)Math.round(r*Math.cos(end)),(int)Math.round(r*Math.sin(end)));
    }
   }
   double a=Math.toRadians(ANGLE[b]);int end=250+50*b;
   all[end]=n(CONVERGE[b],Stat.MAP_PRESET,end-1,6,0,(int)Math.round(1720*Math.cos(a)),(int)Math.round(1720*Math.sin(a)));
  }
  return all;
 }
 static int branch(int id){
  if(id<=0||id>=COUNT)throw new IllegalArgumentException("Branch node required");
  return id<=32?(id-1)/8:id<201?(id-33)/42:(id-201)/50;
 }
 static int route(int id){return id<33?-1:id<201?(id-33)%42/6:(id-201)%50/7;}
 static String routeName(int id){return id<33?"Nhánh chính":route(id)==7?"Hội tụ":PATHS[branch(id)][route(id)];}
 static int[] prerequisites(int id){
  if(id<=0||id>=COUNT)return new int[0];
  if(id<201)return new int[]{N[id].parent()};
  int b=branch(id),lane=route(id),base=33+42*b,start=201+50*b;
  if(lane==7)return new int[]{start+6,start+27,start+48};
  int step=(id-start)%7;
  int near=base+6*((lane+1)%7);
  int far=base+6*((lane+3)%7);
  return switch(step){
   case 1->new int[]{id-1,near+2};
   case 3->new int[]{id-1,near+3,far+2};
   case 5->new int[]{id-1,near+5};
   default->new int[]{N[id].parent()};
  };
 }
 static Node node(int id){return N[id];}
 static double endgame(int rank){return Math.max(0,rank)/(24.0+Math.max(0,rank));}
 // Mastery has five ranks; higher levels buy across branches, never infinite power.
 static int price(int id,int rank){return N[id].cost()+(N[id].mastery()?Math.min(18,Math.max(0,rank)/5):0);}
 static long paid(int id,int rank){
  if(!N[id].mastery())return rank>0?N[id].cost():0;
  long sum=0;int blocks=rank/5;
  for(int i=0;i<Math.min(18,blocks);i++)sum+=5L*(6+i);
  if(blocks>=18)return sum+24L*(rank-90);
  return sum+(long)(rank%5)*(6+blocks);
 }
 record State(int highest,int[] ranks,int revision){
  State{
   highest=Math.max(1,highest);revision=Math.max(0,revision);
   ranks=Arrays.copyOf(ranks,COUNT);ranks[0]=0;
   for(int i=1;i<COUNT;i++)ranks[i]=Math.max(0,Math.min(N[i].mastery()?MASTERY_RANKS:1,ranks[i]));
  }
  @Override public int[] ranks(){return ranks.clone();}
  int rank(int i){return ranks[i];}
  State observe(int current){return current>highest?new State(current,ranks,revision):this;}
  long spent(){long n=0;for(int i=1;i<COUNT;i++)n+=paid(i,ranks[i]);return n;}
  int available(){return (int)Math.max(0,highest-1L-spent());}
  boolean can(int id){return id>0&&id<COUNT&&rank(id)<(N[id].mastery()?MASTERY_RANKS:1)
   &&rank(id)<Integer.MAX_VALUE&&missing(id).length==0&&available()>=price(id,rank(id));}
  int[] missing(int id){return Arrays.stream(prerequisites(id)).filter(x->x!=0&&rank(x)==0).toArray();}

  State buy(int id,int expectedRev){
   if(expectedRev!=revision||revision==Integer.MAX_VALUE||!can(id))return this;
   int[] next=ranks();next[id]++;return new State(highest,next,revision+1);
  }
  double basis(Stat stat){return basis(stat,id->false);}
  int careerRecovery(){
   double earned=basis(Stat.RECOVERY,r->r==RECOVERY_ROUTE);
   return (int)Math.round(CAREER_RECOVERY_CAP*Math.max(0,Math.min(1,earned/RecoveryMax.BASIS)));
  }
  double damageBasis(java.util.function.IntPredicate active){
   double base=basis(Stat.DAMAGE);
   return base+Math.max(basis(Stat.DAMAGE,active)-base,
       Math.max(basis(Stat.RANGED_DAMAGE,active),Math.max(basis(Stat.BOSS_DAMAGE,active),basis(Stat.RIPOSTE_DAMAGE,active))));
  }
  double guardBasis(java.util.function.IntPredicate active){
   double base=basis(Stat.GUARD);
   return base+Math.max(basis(Stat.GUARD,active)-base,
    Math.max(Math.max(basis(Stat.PROJECTILE_GUARD,active),basis(Stat.BOSS_GUARD,active)),
             Math.max(basis(Stat.FALL_GUARD,active),basis(Stat.HAZARD_GUARD,active))));
  }
  // The caller supplies authoritative encounter conditions for route-start node IDs.
  // Simultaneously eligible routes of the same stat compete, never sum.
  double basis(Stat stat,java.util.function.IntPredicate activeRoute){
   double base=0,best=0;
   for(int i=1;i<BASE.length;i++)if(N[i].stat()==stat)
    base+=N[i].effect()*(N[i].mastery()?endgame(ranks[i]):ranks[i]);
   for(int start=33;start<201;start+=6){
    if(N[start].stat()!=stat||!activeRoute.test(start))continue;
    int subtotal=0;
    for(int i=start;i<start+6;i++)subtotal+=N[i].effect()*ranks[i];
    int ext=201+50*branch(start)+7*route(start);
    for(int i=ext;i<ext+7;i++)subtotal+=N[i].effect()*ranks[i];
    best=Math.max(best,subtotal);
   }
   return base+best;
  }
 }
}

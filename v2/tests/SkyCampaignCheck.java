package vn.isekai; class SkyCampaignCheck {public static void main(String[] args){
var codes=new java.util.HashSet<Integer>();var areas=new java.util.HashSet<String>();
for(int f=501;f<=1000;f++){
 if(f%10==1){
  var missions=java.util.EnumSet.noneOf(PactSky.Mission.class);
  for(int offset=0;offset<10;offset++)missions.add(PactSky.mission(f+offset));
  if(missions.size()!=5)throw new AssertionError("mission coverage "+f);
 }
 var s=new Stage(java.math.BigInteger.valueOf(f),false,false);
 var seen=java.util.EnumSet.noneOf(PactRegions.Kind.class);
 for(int w=1;w<=s.waves;w++){
  var k=PactRegions.round(f,w,s.waves);var q=TowerDirector.preview(s.depth,w,s.waves,s.boss,false);
  if(k!=PactRegions.kind(q.objective())||k!=PactRegions.Kind.BATTLE&&(w==1||w==s.waves))throw new AssertionError("slot "+f);
  seen.add(k);if(!q.equals(TowerDirector.preview(s.depth,w,s.waves,s.boss,false)))throw new AssertionError("determinism");
 }
 if(seen.size()<2)throw new AssertionError("missing "+f);
 if(f%10==1){int code=0;for(int j=0;j<4;j++)code=3*code+PactSky.puzzle(f,j);codes.add(code);areas.add(PactRegions.zone(f).name());}
}
if(codes.size()!=50||areas.size()!=50||PactRegions.ALL.size()!=50)throw new AssertionError("regions");
int[] ranks=new int[5];
for(int floor=505;floor<=1000;floor+=5){
 int rank=PactPantheon.rank(floor);
 if((rank==2)!=(floor%100==50))throw new AssertionError("great "+floor);
 ranks[rank]++;
}
if(!java.util.Arrays.equals(ranks,new int[]{50,40,5,4,1}))throw new AssertionError("ranks");
for(int mode=0;mode<PactPantheon.SAFE.length;mode++){
 int safe=0;for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)if(PactPantheon.safe(mode,x,z))safe++;
 if(safe==0||safe==441)throw new AssertionError("safe zone "+mode);
}
int bosses=0;var labels=new java.util.HashSet<String>();
   for(int f=1;f<=1001;f++){
    Stage s=new Stage(java.math.BigInteger.valueOf(f),false,false);
    int tier=f>1000?13:f==1000?17:f>500?8+(f-501)/100:f==500?7:f>400?6:f>300?5:f>200?4:f>100?3:f>50?2:f>25?1:0;
    if(s.waves!=new int[]{3,5,7,10,15,20,25,30,30,32,34,36,38,40,40,40,40,40}[tier])throw new AssertionError(f);
    int reward=f<=500?1:f==1000?100:f>1000?3:new int[]{3,4,5,6,8}[(f-501)/100];
    if(PactFrontier.shards(s)!=reward||PactFrontier.region(s).isEmpty())throw new AssertionError(f);
    if(f>=501&&f<=1000){
     for(int k=1;k<s.waves;k++)if(!PactCheckpoint.anchor(f,k,s.waves,s.boss))throw new AssertionError("anchor "+f);
    }
    if(!s.boss)continue;
if(f>500){bosses++;labels.add(PactSummit.title("",s));}
    for(int size=1;size<=5;size++){
    Titan.Life life=new Titan.Life(s,size);
    if(life.phases!=3+tier)throw new AssertionError(f);
    for(int phase=1;phase<=life.phases;phase++){
     if(life.phase!=phase||life.hp!=life.ceiling())throw new AssertionError(f);
     PactAscent.skill(life);
     if(life.cast<0||life.cast>9)throw new AssertionError(f);
     life.take(Integer.MAX_VALUE);
     if(phase<life.phases&&life.take(200)!=0)throw new AssertionError("lock");
     life.lock=0;
    }
    if(life.hp!=0)throw new AssertionError("last");
    }
   }
if(!PactFrontier.safe(0,6,0)||PactFrontier.safe(0,7,0)||!PactFrontier.safe(1,7,0)||PactFrontier.safe(2,5,0)||PactFrontier.safe(3,0,5))throw new AssertionError("zones");
if(bosses!=100||labels.size()!=100)throw new AssertionError("boss count");
if(PactCheckpoint.expired(100,4419)||!PactCheckpoint.expired(100,4420))throw new AssertionError("72h");
var variants=new java.util.HashSet<String>();
for(int f=15;f<=3600;f++){var st=new Stage(java.math.BigInteger.valueOf(f),false,false);
 for(int w=1;w<=st.waves;w++)variants.add(TowerDirector.preview(st.depth,w,st.waves,st.boss,false).objective().name());}
if(variants.size()<24)throw new AssertionError("objective variants "+variants.size());System.out.println("SKY 1001 PASS");}}

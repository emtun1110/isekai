package vn.isekai;
import java.util.*;
import net.minecraft.nbt.CompoundTag;

/** Inclusive walkable coordinates. Keep the original wave slots and cross paths clear. */
final class TowerLayout {
 static final int VERSION=4;
 record Piece(int x,int z,int u,int w,int height){}
 static final String[] NAMES={"Rễ rừng","Băng hành lang","Cầu cát","Bậc dung nham","Bóng tứ phương","Mây vòng","Rãnh triều","Cột chớp","Vành tinh vân","Mê lộ hỗn mang"};
 final int size,lo,hi,style,crossing;
 final boolean sky; final long seed; final int floor; final boolean boss,event;
 // The six central lanes and rotating outer gates are reserved before placing cover.
 boolean gate(int x,int z){
  int m=Math.abs(x),n=Math.abs(z),edge=hi-2;
  return (m==edge&&n>=2&&n<=5)||(n==edge&&m>=2&&m<=5)
    ||m==2&&n>=3&&n<=5;
 }
 final List<Piece> pieces=new ArrayList<>();
 TowerLayout(long seed,int floor,int party,int mobs,boolean boss,boolean event,boolean sky){
  this.sky=sky;this.seed=seed;this.floor=floor;this.boss=boss;this.event=event;
  Random rng=new Random(seed ^ floor*0xD1B54A32D192ED03L ^ VERSION);
  // Use floor capacity, never the size of the returning party.
  boolean small=floor<15&&!boss&&!sky;
  int min=Math.max(small?15:21,boss?25:15);
  if(sky)min=floor<100?33:37;
  else if(event)min=Math.max(min,21);
  if(sky&&boss)min=37;
  int cap=small?(event?21:32):sky&&floor<100?45:sky&&floor<200?65:100;
  size=floor==2500?100:floor==2&&!event&&!boss?15:floor==1&&small&&!event&&!boss?15:min+rng.nextInt(1+Math.max(0,cap-min));
  lo=-size/2;hi=lo+size-1;
  style=floor<15?rng.nextInt(6):floor<100_000_000?TowerDirector.zone(java.math.BigInteger.valueOf(floor)).style():Math.floorMod(seed,NAMES.length);
  crossing=Math.min(hi-1,4+rng.nextInt(3));
  for(int d:new int[]{-1,1})for(int e:new int[]{-1,1}){
   int x=d*(3+rng.nextInt(2)),z=e*(3+rng.nextInt(2));
   if(sky){
    // Blueprints must not overwrite objective pads or the exploration shrine.
    if(hi>=18){
     int k=15+rng.nextInt(hi-17);
     switch(style){
      case 0 -> {add(d*k,e*6,d*k,e*8,3);add(d*(k-1),e*6,d*k,e*6,2);}
      case 1 -> add(d*k,e*5,d*k,e*9,2);
      case 2 -> add(d*(k-1),e*5,d*k,e*5,1);
      case 3 -> {add(d*k,e*5,d*k,e*7,1);add(d*k,e*7,d*k,e*7,2);}
      case 4 -> add(d*k,e*6,d*k,e*6,4);
      case 5 -> add(d*(k-1),e*6,d*k,e*6,2);
      case 6 -> add(d*k,e*5,d*k,e*8,1);
      case 7 -> {add(d*k,e*4,d*k,e*4,4);add(d*k,e*8,d*k,e*8,4);}
      case 8 -> add(d*k,e*7,d*k,e*9,3);
      default -> add(d*k,e*5,d*k,e*(5+rng.nextInt(5)),2+rng.nextInt(3));
     }
    }
    else if(e>0)add(3*d,5,3*d,5,style==3?1:2);
    continue;
   }
   int before=pieces.size();
   switch(style){
    case 0 -> add(x,z,x,z,4);
    case 1 -> add(x,z,x,z-2*e,3);
    case 2 -> {
     // Keep the deck and both flanking crossings open.
     add(5*d,2*e,5*d,2*e,3);
    }
    case 3 -> {add(x-d,z-e,x,z,1);add(x,z,x,z,2);}
    case 4 -> {add(x,z,x-2*d,z,3);add(x,z,x,z-2*e,3);}
    case 5 -> add(x,z,x+Math.min(2,hi-6)*d,z,2);
    case 6 -> add(x,z,x,z+e,1);
    case 7 -> {add(x,z,x,z,4);add(x-d,z+e,x-d,z+e,2);}
    case 8 -> add(x,z,x-d,z-e,3);
    default -> add(x,z,x+2*d,z+e,2);
   }
   if(pieces.size()==before)add(d*4,e*3,d*4,e*3,2+rng.nextInt(3));
   if(hi>=12){
    int flank=Math.max(9,hi-4-rng.nextInt(3));
    add(d*flank,e*5,d*flank,e*7,3);
    if(hi>=18)add(d*5,e*flank,d*7,e*flank,2);
   }
  }
  // Alternating banks, spokes, terraces, arcades and broken rings.
  int chapter=Math.min(4,(floor-1)/500);
  for(int x=lo+3;x<=hi-5;x+=6)for(int z=lo+3;z<=hi-5;z+=6){
   int m=Math.abs(x+1),n=Math.abs(z+1);
   if(m<5||n<5||Math.max(m,n)<17||rng.nextInt(100)<47)continue;
   boolean along=switch(chapter){
    case 0 -> (x-lo)%12==3;
    case 1 -> m>n;
    case 2 -> x*z>0;
    case 3 -> (z-lo)%12==3;
    default -> m<n;
   };
   int length=1+rng.nextInt(3);
   int height=2+rng.nextInt(4);
   add(x,z,x+(along?length:0),z+(along?0:length),height);
  }
 }
 void add(int x,int z,int u,int w,int h){
  int a=Math.min(x,u),b=Math.min(z,w),c=Math.max(x,u),d=Math.max(z,w);
  if(a<lo+2||b<lo+2||c>hi-2||d>hi-2)return;
  for(int i=a;i<=c;i++)for(int j=b;j<=d;j++){
   int m=Math.abs(i),n=Math.abs(j);
   if(gate(i,j)||m<2||n<2||m>=8&&m<=14&&n>=8&&n<=14||m<=5&&j>=6||
     Math.abs(m-6)<=1&&Math.abs(j+5)<=1||Math.abs(m-8)<=1&&Math.abs(j-2)<=1)return;
  }
  pieces.add(new Piece(a,b,c,d,h));
 }
 CompoundTag snapshot(){
  var t=new CompoundTag();t.m_128405_("v",VERSION);t.m_128356_("seed",seed);
  t.m_128405_("floor",floor);t.m_128379_("boss",boss);t.m_128379_("event",event);t.m_128379_("sky",sky);
  t.m_128405_("size",size);t.m_128405_("style",style);return t;
 }
 static TowerLayout restoreSnapshot(CompoundTag t){
  if(t.m_128451_("v")!=VERSION||t.m_128451_("floor")<1)throw new IllegalArgumentException("layout schema");
  int f=t.m_128451_("floor");
  var layout=new TowerLayout(t.m_128454_("seed"),f,1,1,t.m_128471_("boss"),t.m_128471_("event"),t.m_128471_("sky"));
  if(layout.size!=t.m_128451_("size")||layout.style!=t.m_128451_("style"))throw new IllegalArgumentException("layout identity");
  return layout;
 }

}

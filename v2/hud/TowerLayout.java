package vn.isekai;
import java.util.*;

/** Inclusive walkable coordinates. Keep the original wave slots and cross paths clear. */
final class TowerLayout {
 record Piece(int x,int z,int u,int w,int height){}
 static final String[] NAMES={"Trụ sao","Song hành lang","Cầu treo","Bậc nguyệt","Sân tứ phương","Lối vòng"};
 final int size,lo,hi,style;
 final List<Piece> pieces=new ArrayList<>();
 TowerLayout(long seed,int floor,int party,int mobs,boolean boss,boolean event,boolean sky){
  Random rng=new Random(seed);
  int min=Math.max(mobs<=3?15:21,boss?25:15);
  if(event||sky)min=Math.max(min,29);
  if(sky&&boss)min=37;
  int cap=Math.min(50,14+3*mobs+2*(party-1)+Math.min(4,floor/100)+(boss?4:0));
  int rolled=min+rng.nextInt(1+Math.max(0,cap-min));
  size=sky&&rolled<37?29:rolled;
  lo=-size/2;hi=lo+size-1;
  style=rng.nextInt(NAMES.length);
  int k=sky?16:4;
  for(int d:new int[]{-1,1})for(int e:new int[]{-1,1}){
   int x=d*k,z=e*k;
   if(sky){
    // Blueprints must not overwrite objective pads or the exploration shrine.
    if(k+2<=hi)add(d*k,e*3,d*k,e*(style==1?6:3),style==3?1:3);
    else if(e>0)add(3*d,5,3*d,5,style==3?1:2);
    continue;
   }
   switch(style){
    case 0 -> add(x,z,x,z,4);
    case 1 -> add(x,z,x,z-2*e,3);
    case 2 -> {add(x,z,x,z,4);add(x,z-e,x,z-e,1);}
    case 3 -> {add(x-d,z-e,x,z,1);add(x,z,x,z,2);}
    case 4 -> {add(x,z,x-2*d,z,3);add(x,z,x,z-2*e,3);}
    default -> add(x,z,x+Math.min(2,hi-6)*d,z,2);
   }
   if(hi>=12){
    int flank=Math.max(9,hi-4);
    add(d*flank,e*5,d*flank,e*7,3);
    if(hi>=18)add(d*5,e*flank,d*7,e*flank,2);
   }
  }
 }
 void add(int x,int z,int u,int w,int h){
  int a=Math.min(x,u),b=Math.min(z,w),c=Math.max(x,u),d=Math.max(z,w);
  if(a<lo+2||b<lo+2||c>hi-2||d>hi-2)return;
  for(int i=a;i<=c;i++)for(int j=b;j<=d;j++){
   int m=Math.abs(i),n=Math.abs(j);
   if(m<2||n<2||m>=8&&m<=14&&n>=8&&n<=14||m<=5&&j>=6||
     Math.abs(m-6)<=1&&Math.abs(j+5)<=1||Math.abs(m-8)<=1&&Math.abs(j-2)<=1)return;
  }
  pieces.add(new Piece(a,b,c,d,h));
 }
}

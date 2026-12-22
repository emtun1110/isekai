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
  int cap=Math.min(50,14+3*mobs+2*(party-1)+Math.min(4,floor/100)+(boss?4:0));
  size=min+rng.nextInt(1+Math.max(0,cap-min));
  lo=-size/2;hi=lo+size-1;
  style=rng.nextInt(NAMES.length);
  int k=sky?16:size<21?4:Math.min(12,size/4);
  for(int d:new int[]{-1,1})for(int e:new int[]{-1,1}){
   int x=d*k,z=e*k;
   if(sky&&k+3>hi)continue;
   switch(style){
    case 0 -> add(x,z,x,z,4);
    case 1 -> add(x,z,x,z-2*e,3);
    case 2 -> {add(x,z,x,z,4);add(x,z-e,x,z-e,1);}
    case 3 -> {add(x,z,x+d,z+e,1);add(x+d,z+e,x+d,z+e,2);}
    case 4 -> {add(x,z,x-2*d,z,3);add(x,z,x,z-2*e,3);}
    default -> add(x,z,x+2*d,z,2);
   }
   if(!sky&&hi>=16)add(d*(hi-4),e*4,d*(hi-4),e*6,3);
  }
 }
 void add(int x,int z,int u,int w,int h){
  int a=Math.min(x,u),b=Math.min(z,w),c=Math.max(x,u),d=Math.max(z,w);
  if(a<lo+2||b<lo+2||c>hi-2||d>hi-2)return;
  for(int i=a;i<=c;i++)for(int j=b;j<=d;j++){
   int m=Math.abs(i),n=Math.abs(j);
   if(m<2||n<2||m>=9&&n>=9||m<=5&&j>=6||
     Math.abs(m-6)<=1&&Math.abs(j+5)<=1||Math.abs(m-8)<=1&&Math.abs(j-2)<=1)return;
  }
  pieces.add(new Piece(a,b,c,d,h));
 }
}

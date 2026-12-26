package vn.isekai;
import static vn.isekai.PactAppraisalMath.*;
final class DragonPriceCheck {
 public static void main(String[] args){
  int[] list={0,180,270,440,690,1150,1850,3000,4850,7700,12000};
  System.out.println("Bậc,Giá niêm yết,Trần NPC đồ mua cũ và mới,Thưởng cũ min,Thưởng cũ max,Thưởng mới min,Thưởng mới max");
  int last=0;
  for(int r=1;r<=12;r++){
   int sale=r<=10?list[r]:0, paid=rarityCap(r,sale,false), drop=rarityCap(r,sale,true);
   int old=r<6?paid:r<=10?sale*70:r==11?1200000:1900000;
   int a=Integer.MAX_VALUE,b=0,c=Integer.MAX_VALUE,d=0;
   for(int roll=0;roll<11;roll++){
    String key=Character.toString(66+roll);
    int x=unitCents(key,18,r,0,0,100,old,false)/100;
    int y=unitCents(key,earnedBase(18,r,true),r,0,0,100,drop,false)/100;
    a=Math.min(a,x);b=Math.max(b,x);c=Math.min(c,y);d=Math.max(d,y);
    if(y<x||r>=6&&y==x||earnedBase(18,r,false)!=18)throw new AssertionError(r);
    for(int n=1;n<=64;n++){
     long max=unitCents(key,300,r,180,20,100,paid,true)*(long)n;
     if(r<=10&&max>=45L*sale*n)throw new AssertionError("arbitrage "+r);
    }
   }
   if(c<=last)throw new AssertionError("order "+r);last=d;
   System.out.printf("%d,%s,%d,%d,%d,%d,%d%n",r,r<=10?Integer.toString(sale):"Chưa xác minh",paid/100,a,b,c,d);
  }
 }
}

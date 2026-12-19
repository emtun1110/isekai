package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.PactStatus.*;
import static vn.isekai.Star.say;
import java.util.*;
final class PactStore {
 record Good(String label,int price){}
 static final Good[] goods={
  new Good("Bánh mì ×8",18),new Good("Bò nướng ×8",28),new Good("Cà rốt vàng ×4",60),new Good("Táo vàng",120),
  new Good("Đuốc ×32",14),new Good("Mũi tên ×16",24),new Good("Dây dắt ×2",44),new Good("Thẻ tên",160),
  new Good("Pháo bay ×8",65),new Good("Ngọc Ender ×2",80),new Good("Ống nhòm",90),new Good("La bàn",56),
  new Good("Kính ×16",24),new Good("Đèn lồng ×4",32),new Good("Gỗ anh đào ×16",35),new Good("Gạch đá ×32",28),
  new Good("Sắt ×4",70),new Good("Thạch anh tím ×8",60),new Good("Bụi đỏ ×16",40),new Good("Ngọc lưu ly ×8",48),
  new Good("Vé thường",100),new Good("Vé cao cấp",350)};
 static int total(int id,int q){
  if(id<0||id>=goods.length||q<1||q>64)return -1;
  int discount=id>=20?0:q>=20?10:q>=5?5:0;
  return (goods[id].price*q*(100-discount)+99)/100;
 }
 static int buy(ServerPlayer p,int id,int q){
  int cost=total(id,q);
  if(cost<0)return 0;
  var b=p.m_20194_().m_129896_();
  String name=Pact.name(p);
  String[] keys=id<20?new String[]{"qshop"+id,"pending"}:new String[0];
  for(String k:keys)if(b.m_83477_("i2"+k)==null||personal(p,k)>10000-q){say(p,"Thư chưa sẵn sàng hoặc đã đầy.");return 0;}
  if(id>=20&&Realm.get(Shop14.bag(p),Luck.key[id-20])>1000000-q)return 0;
  if(!Shop14.pay(p,cost))return 0;
  if(id>=20)Shop14.add(Shop14.bag(p),Luck.key[id-20],q);
  for(String k:keys)b.m_83471_(name,b.m_83477_("i2"+k)).m_83393_(q);
  b.m_83471_("#world",b.m_83477_("i2dirty")).m_83402_(1);
  say(p,goods[id].label+" • "+q+" gói • −"+cost+" xu • "+(id<20?"Nhận qua thư":"Đã cộng vé"));
  send(p,true);return 1;
 }
 static int spin(ServerPlayer p,int mode,int q){
  if(mode<0||mode>3||q!=1&&q!=5&&q!=10)return 0;
  var bag=Shop14.bag(p);int t=mode%2;
  String key=Luck.key[t];
  if(mode>=2){
   if(Realm.get(bag,key)>1000000-q||!Shop14.pay(p,total(20+t,q)))return 0;
   Shop14.add(bag,key,q);
  }
  if(Realm.get(bag,key)<q){say(p,"Cần đủ "+q+" vé trước khi quay.");return 0;}
  int[] results=new int[8];
  for(int i=0;i<q;i++){
   int hit=Luck.spin(bag,t,Luck.rng.nextInt(100));
   if(hit<0)break;
   results[hit]++;
   if(hit==0)Realm.credit(p,40);
   if(hit==1)Dawn.give(p,6);
   int n=Realm.get(bag,"total");
   Luck.log(p,"#"+n+(t==0?" thường • ":" cao • ")+Luck.wheel[hit]+Luck.bonus(n),hit>=5);
  }
  var summary=new StringJoiner(" • ");
  for(int i=0;i<8;i++)if(results[i]>0)summary.add(Luck.wheel[i]+" ×"+results[i]);
  say(p,"Quay ×"+q+" • "+summary);send(p,true);return 1;
 }
}

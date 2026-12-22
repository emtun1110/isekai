package vn.isekai;

import java.util.Objects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import static vn.isekai.Pact.*;

final class PactNebula {
 static final String SHARDS="shards010",STAMP="nebula020";
 static final String[] FOOD={"Bánh mây","Trà long nhãn","Mứt hải đường","Bánh sao","Tiệc Khởi Nguyên"};
 static final String[] QUEST={"Vượt gió","Vảy rồng","Qua gương","Đón sét","Giữ bình minh"};
 static final int[] COST={12,30,80},GATE={500,700,1000},BONUS={0,2,5,9};
 static final String[] STEP={"Thức tỉnh","Tiến hóa","Chế Thần Khí"};
 static int tier(ItemStack x){
  return x.m_41783_()==null?0:Math.max(0,Math.min(3,x.m_41783_().m_128451_(STAMP)));
 }
 static int armor(ServerPlayer p){
  int pieces=0;
  for(var x:p.m_6168_())if(x.m_41720_() instanceof ArmorItem&&tier(x)>0)pieces++;
  return Math.min(4,pieces);
 }
 static boolean eligible(ItemStack x){
  return PactAwake.gear(x)&&(x.m_41720_() instanceof ArmorItem||PactSaga.style(x.m_41720_())!=4);
 }
 static boolean allowed(ServerPlayer p,int gate,int price){
  return PactAwake.floor(p)>=gate&&n(p,SHARDS)>=price&&!Star.deals.containsKey(Star.id(p));
 }
 static void forge(PactHarbor h){
  var p=h.p;var x=p.m_21205_();
  h.info("Tinh Vân • "+n(p,SHARDS)+" mảnh","Giữ phép, độ bền, tên và khảm");
  if(!eligible(x)){h.info("Cầm giáp hoặc vũ khí","Kiếm, rìu, cung hoặc nỏ");return;}
  int t=tier(x);boolean armor=x.m_41720_() instanceof ArmorItem;
  if(t==3||armor&&t>0){h.info(armor?"Giáp thức tỉnh":"Thần Khí","Đã tối đa");return;}
  var copy=x.m_41777_();
  h.row(STEP[t]+" • T"+GATE[t]+" • "+COST[t]+" mảnh",
   armor?"Giảm 1% sát thương quái":"Lực PvE +"+BONUS[t]+"% → +"+BONUS[t+1]+"%",()->{
    if(p.m_21205_()!=x||!eligible(x)||locked(x)||tier(x)!=t||!Objects.equals(copy.m_41783_(),x.m_41783_()))
     return "Món đã đổi hoặc bị khóa";
    if(!allowed(p,GATE[t],COST[t]))return "Kiểm tra tầng, mảnh và giao dịch";
    // All validation precedes the in-place upgrade. Preserve the complete original stack.
    x.m_41784_().m_128405_(STAMP,t+1);
    inc(p,SHARDS,-COST[t]);
    return STEP[t]+" thành công • còn "+n(p,SHARDS)+" mảnh";
   });
 }
 static int gate(int chapter){return 501+chapter*100;}
 static String cook(PactBloom b,int floor,int c,int before){
  int need=2+c;
  String food="meal020."+c;
  if(floor<gate(c)||b.g(food)!=before||before!=0||b.g("quest020."+c)!=0||b.g("batch")<need||b.g("m0")<1)
   return "Kiểm tra tầng, nguyên liệu và kho";
  b.add("batch",-need);b.add("m0",-1);b.add(food,1);
  return "Đã làm "+FOOD[c];
 }
 static String quest(PactBloom b,int floor,int pet,int c){
  String food="meal020."+c,done="quest020."+c;
  if(floor<gate(c)||b.g("pickPet")%14!=pet||PactHarbor.away(b,pet)||b.g(done)!=0||
     b.g(food)<1||b.g("pet"+pet)<c+1)return "Cần đúng thú rảnh, đủ tim và món ăn";
  b.add(food,-1);b.put(done,1);b.add("pet"+pet,1);b.add("rare",1);b.xp(15);
  return "Đã hoàn thành • +1 tim, +1 hạt quý";
 }
 static void estate(PactHarbor h){
  var p=h.p;var b=h.b;int pet=b.g("pickPet")%14;
  int f=PactAwake.floor(p),rank=b.g("star020."+pet);
  h.info(Menagerie.PET[pet]+" • ♥"+b.g("pet"+pet)+" • Bậc "+rank+"/5",n(p,SHARDS)+" mảnh • T"+f);
  h.info("Kho • "+b.g("batch")+" nông sản",b.g("m0")+" đào mật • "+b.g("rare")+" hạt quý");
  for(int i=0;i<5;i++){
   int c=i,g=gate(i),stock=b.g("meal020."+i);
   boolean done=b.g("quest020."+i)>0;
   if(f<g){h.info("Khóa • T"+g,QUEST[i]+" • "+FOOD[i]);continue;}
   if(!done&&stock==0)h.row(FOOD[i]+" ×"+stock,"Nấu • "+(2+i)+" nông sản + 1 đào",()->cook(b,PactAwake.floor(p),c,stock));
   if(done)h.info(QUEST[i],"Đã xong • +1 tim, +1 hạt");
   else h.row(QUEST[i]+" • T"+g,"Cần ♥"+(i+1)+" • Giao 1 "+FOOD[i],()->quest(b,PactAwake.floor(p),pet,c));
  }
  if(rank<5){
   int cost=5*(rank+1);
   h.row("Nâng thú • "+cost+" mảnh","Cần xong "+QUEST[rank],()->{
    if(!ready(h,pet)||b.g("star020."+pet)!=rank||b.g("quest020."+rank)==0||
       !allowed(p,gate(rank),cost))return "Kiểm tra thú, nhiệm vụ và mảnh";
    b.put("star020."+pet,rank+1);inc(p,SHARDS,-cost);return "Linh thú bậc "+(rank+1);
   });
  }
  if(b.g("ward020."+pet)==0)h.row("Hộ chủ • T601 • 15 mảnh","Bậc 2 • giảm 1% mỗi bậc",()->{
   if(!ready(h,pet)||b.g("star020."+pet)<2||b.g("ward020."+pet)!=0||!allowed(p,601,15))return "Cần thú rảnh bậc 2 và 15 mảnh";
   b.put("ward020."+pet,1);inc(p,SHARDS,-15);return "Đã mở Hộ chủ";
  });
  else h.info("Hộ chủ • "+rank+"%","Thú đang theo, không đi xa");
  int price=b.g("coat020."+pet)>0?0:10;
  if(b.g("color"+pet)!=4)h.row("Áo Tinh Vân • T701",price==0?"Mặc lại miễn phí":"Đổi màu thú • 10 mảnh",()->{
   if(!ready(h,pet)||b.g("color"+pet)==4||price!=(b.g("coat020."+pet)>0?0:10)||!allowed(p,701,price))return "Kiểm tra thú, tầng và mảnh";
   b.put("color"+pet,4);if(price>0)inc(p,SHARDS,-price);return "Đã mặc áo Tinh Vân";
  });
  var kit=PactJobCombat.kit(p);
  if(kit==null)return;
  String key="variant020."+kit.id();
  if(n(p,key)>0)h.info("Dư âm • "+kit.name(),"Dấu chiêu 1 kéo dài 8 giây");
  else h.row("Dư âm • T801 • 25 mảnh",kit.name()+" • dấu +2 giây",()->{
   if(PactJobCombat.kit(p)!=kit||PactEvolution.floor(p)<801||n(p,key)!=0||!allowed(p,801,25))return "Cần đúng nghề đạt T801 và 25 mảnh";
   set(p,key,1);inc(p,SHARDS,-25);return "Đã học Dư âm";
  });
 }
 static boolean ready(PactHarbor h,int pet){return h.g("pickPet")%14==pet&&!PactHarbor.away(h.b,pet);}
 static int guard(PactBloom b,int pet){
  return b.g("ward020."+pet)==1&&!PactHarbor.away(b,pet)?Math.min(5,b.g("star020."+pet)):0;
 }
 static int guard(ServerPlayer p){
  var garden=Pact.db(p).root.m_128469_("garden003");
  if(!garden.m_128441_(p.m_20148_().toString()))return 0;
  return guard(new PactBloom(Pact.db(p).root,p.m_20148_().toString()),Eternal.pet(p));
 }
}

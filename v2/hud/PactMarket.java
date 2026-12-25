package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.PactStatus.*;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;
import java.util.*;

final class PactMarket {
 static final Deque<String> log=new ArrayDeque<>();
 static int lastLot=-1;
 static boolean valid(int lot,int price,int current,int bid,int seconds){
  return seconds>0&&lot==current&&bid>=0&&bid<Integer.MAX_VALUE-5&&price==bid+5;
 }
 static int bid(ServerPlayer p,int lot,int price){
  if(!valid(lot,price,score(p,"#world","lot"),score(p,"#world","bid"),score(p,"#world","auction"))){
   say(p,"Giá hoặc phiên đã đổi. Mở lại Đấu giá để xác nhận.");send(p,true);return 0;
  }
  if(personal(p,"coin")<price-personal(p,"held")){say(p,"Thiếu Tinh sa.");return 0;}
  var server=p.m_20194_();
  server.m_129892_().m_230957_(server.m_129893_().m_81329_(p).m_81324_(),"function i2:quoted_bid");
  if(personal(p,"held")!=price)return 0;
  if(lastLot!=lot){log.clear();lastLot=lot;}
  log.addFirst(name(p)+" • "+price+" Tinh sa");if(log.size()>8)log.removeLast();
  send(p,true);return 1;
 }
 static String history(ServerPlayer p){
  int lot=score(p,"#world","lot");
  String top="Chưa có giá";
  int price=score(p,"#world","bid");
  if(price>0){
   top="Đã kết thúc";
   if(score(p,"#world","auction")>0){
    top="Đang cập nhật";
    for(String holder:p.m_20194_().m_129896_().m_83482_())
     if(!holder.startsWith("#")&&score(p,holder,"held")==price){top=holder;break;}
   }
  }
  return "Dẫn đầu • "+top+"|Đang giữ • "+personal(p,"held")+" Tinh sa"+(lot==lastLot?"|"+String.join("|",log):"");
 }
 static void row(StringJoiner rows,ServerPlayer p,String key,String label){
  int count=personal(p,key);if(count>0)rows.add(label+" × "+count);
 }
 static String mailbox(ServerPlayer p){
  StringJoiner rows=new StringJoiner("|");
  row(rows,p,"mail","Khối ngọc lục bảo");
  if(personal(p,"pending")>0){
   for(int i=0;i<PactStore.goods.length;i++)if(!PactStore.goods[i].ticket())row(rows,p,"qshop"+i,PactStore.goods[i].label());
   // Read-only legacy mail labels mirror the immutable arsenal.py queue order.
   // Do not revive removed recipes or allow new legacy forge purchases.
   String[] forgeKinds={"Kiếm","Rìu","Cung","Nỏ","Đinh ba","Khiên","Mũ","Giáp","Quần","Ủng","Cuốc","Cần câu"};
   String[] forgeTiers={"Ban Mai","Lam Triều","Nhật Thực","Thiên Đỉnh"};
   for(int forge=0;forge<48;forge++)
    row(rows,p,"qforge"+forge,forgeKinds[forge%12]+" "+forgeTiers[forge/12]+" • Bậc "+PactGearDetail.roman(forge/12+1));
   String[] labels={"Thạch anh tím (4)","Kim cương","Gạch (32)","Gạch đá (32)","Đèn lồng","Táo vàng (3)","Ngọc Ender (8)","Kim cương đổi điểm"};
   int i=0;
   for(String k:new String[]{"crystal","gem","brick","stone","light","apple","pearl","trade"})row(rows,p,"q"+k,labels[i++]);
   for(i=0;i<8;i++){
    for(int j=0;j<4;j++)row(rows,p,"qblade"+i+"_"+j,"Vân Kiếm bậc "+PactGearDetail.roman(i+1)+" • "+new String[]{"Bền","Lửa","Nhặt","Quét"}[j]);
    row(rows,p,"qarmor"+(i/4)+(i%4),(i<4?"Hỏa Vũ":"Sương Lam")+" • phần "+(i%4+1));
   }
  }
  return rows.length()==0?"Thư trống":rows.toString();
 }
}

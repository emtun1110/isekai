package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.*;
import vn.isekai.Isekai.Room;
import static vn.isekai.Pact.*;

/** Campaign data is separate from the original 50 sky puzzle definitions. */
final class PactChapters {
 static final String[] CH={"Hành Trình Thức Tỉnh","Kỷ Nguyên Sáng Thế","Vực Thẳm Vĩnh Hằng","Chiến Tranh Thần Giới","Tận Cùng Đa Vũ Trụ"};
 static final String[] LORDS={"Varkas • Ma Vương","Nyxara • Nữ Hoàng Bóng Tối","Malgor • Kẻ Nuốt Linh Hồn","Xalther • Long Đế Vực Sâu","Abyssion • Chúa Tể Vực Thẳm","Aureon • Thần Ánh Sáng","Vaelora • Nữ Thần Chiến Tranh","Astrion • Thần Không Gian","Zephiron • Thiên Đế","Chronos • Thần Thời Gian","Tinh Đế • Chân Thể","Origin • Sáng Thế Hoàn Mỹ","Abyssion • Vực Sâu Vô Hạn","Chronos • Thời Gian Tuyệt Đối","Eternity • Đấng Vĩnh Hằng"};
 static final String[] AREAS={"Hang tinh thạch","Hẻm xích cổ","Hồ linh hồn","Ổ hắc long","Đáy vực","Thành trời","Đấu trường thiên giới","Vành không gian","Điện thiên phạt","Tháp đồng hồ","Quỹ đạo trăng","Tinh vân","Vực vô hạn","Trục thời gian","Đài vĩnh hằng"};
 static final String[][] FORMS={
  {"Nguyệt","Nhật"},{"Khởi nguyên","Thức tỉnh","Diệt thế","Phán quyết"},
  {"Bóng tối thức giấc","Vạn hồn","Ma long","Địa ngục","Vực thẳm vĩnh hằng"},
  {"Đồng hồ cổ đại","Dòng thời gian","Không gian vỡ","Nghịch đảo","Thời gian đóng băng","Vĩnh cửu"},
  {"Khởi nguyên","Tinh Đế","Sáng thế","Vực thẳm","Thần giới","Thời không","Diệt vũ trụ","Vĩnh hằng tuyệt đối"}};
 static String area(int f){return AREAS[(f-1001)/100]+" • "+(1+(f-1)%100/10);}
 static String name(int f){
  if(f%100==0)return LORDS[f/100-11];
  return (f%50==0?"Bá chủ ":f%10==0?"Vương vệ ":"Kẻ săn ")+area(f);
 }
 static int phases(int f){
  if(f>2500)return 40+Math.min(8,(f-2500)/5000);
  if(f%500==0)return f==2500?40:f/100+10;
  if(f>=2495)return 35;
  if(f>=2490)return 34;
  if(f>=2400)return 30+(f-2400)/25;
  return 16+(f-1000)/100;
 }
 static String label(int f,int phase){
  if(f==1000)return PactPantheon.ORIGIN[phase-1];
  if(f>=500&&f<=2500&&f%500==0)return FORMS[f/500-1][(phase-1)/5]+" • "+PactAscent.PHASE[1+(phase-1)%20];
  return PactAscent.PHASE[1+(phase-1)%20];
 }
 static final int[] COIN={100000,250000,500000,1000000,5000000}, GOLD={10,20,35,50,100};
 static final String[] GIFT={"Kẻ Chinh Phục Tinh Đế","Hào quang Sáng Thế","Chiến hồn Abyssion","Cánh Thời Không","Cánh Đa Vũ Trụ"};
 static final String[] ESSENCE={"Nguyệt quang","Ngọc nguyên tố","Chiến hồn • Tinh thạch","Thần lực","Hợp nhất thần khí"};
 static void socket(ServerPlayer p,net.minecraft.world.item.ItemStack item,int f){
  int chapter=(f-1)/500;
  if(chapter==0)return;
  int bits=1<<chapter;
  if(chapter==4)for(int c=1;c<=3;c++)
   if(n(p,"blade020_"+((c+1)*500))==1)bits|=1<<c;
  item.m_41784_().m_128405_("chapterSocket",bits);
  Isekai.say(p,"§b"+ESSENCE[chapter]+" • "+new String[]{"","Né đúng hồi 1 tim","Giảm 1 giây nguyền rủa","Tăng tốc khi né đúng","Kết hợp hiệu ứng kiếm cuối chương đã nhận"}[chapter]);
 }
 static boolean equipped(ServerPlayer p,int chapter){
  var tag=p.m_21205_().m_41783_();
  if(tag==null)return false;
  int f=tag.m_128451_("skyBlade020");
  return f>500&&f<=2500&&f%100==0&&n(p,"blade020_"+f)==1
    &&(tag.m_128451_("chapterSocket")&(1<<chapter))!=0;
 }
 static String workshop(ServerPlayer p,int op){
  if(op==48){
   var lines=new StringJoiner("\n");
   lines.add("Xưởng thần khí • Cầm kiếm boss T600 trở lên, chọn Rèn kiếm.");
   for(int c=1;c<=4;c++)lines.add(ESSENCE[c]+" • "+n(p,"chapterEssence"+c)+" / 5");
   lines.add("Mỗi kiếm rèn một lần. Né đúng hồi thêm 1 tim, hồi chiêu 15 giây.");
   lines.add("Kiếm chương V hợp nhất ngọc, chiến hồn và thần lực từ kiếm T1000, T1500, T2000 đã nhận.");
   lines.add("Đang đeo • "+switch(n(p,"chapterWear")){case 1000->GIFT[1];case 2000->GIFT[3];case 2500->GIFT[4];default->"Không";});
   return lines.toString();
  }
  if(op==49){
   var stack=p.m_21205_();
   var tag=stack.m_41783_();
   int f=tag==null?0:tag.m_128451_("skyBlade020");
   if(f<600||f>2500||f%100!=0||n(p,"blade020_"+f)!=1||stack.m_41619_())return "Cầm kiếm boss đã nhận từ T600.";
   if(tag.m_128451_("chapterForge")!=0)return "Kiếm đã rèn.";
   int c=(f-1)/500;
   if(c==4)for(int k=1000;k<=2000;k+=500)if(n(p,"blade020_"+k)!=1)return "Cần nhận kiếm T"+k+" trước khi hợp nhất.";
   String key="chapterEssence"+c;
   if(n(p,key)<5)return "Cần 5 "+ESSENCE[c];
   socket(p,stack,f);
   tag.m_128405_("chapterForge",1);
   set(p,key,n(p,key)-5);
   return "Đã rèn kiếm T"+f+" • "+ESSENCE[c];
  }
  int floor=switch(op){case 50->1000;case 51->2000;case 52->2500;default->0;};
  if(floor!=0&&n(p,"chapterPaid"+floor)!=1)return "Chưa mở • Hạ boss T"+floor+" và nhận thưởng.";
  set(p,"chapterWear",floor);
  return floor==0?"Đã ẩn trang sức":"Đã đeo • "+GIFT[floor/500-1];
 }
 static final Map<ServerPlayer,Long> healed=new WeakHashMap<>();
 static int curse(ServerPlayer p){return equipped(p,2)?2:3;}
 static void counter(ServerPlayer p){
  long now=p.m_20194_().m_129921_();
  var tag=p.m_21205_().m_41783_();
  if(tag!=null&&tag.m_128451_("chapterForge")==1&&healed.getOrDefault(p,0L)<=now){
   int f=tag.m_128451_("skyBlade020");
   if(f>=600&&f<=2500&&equipped(p,(f-1)/500)){p.m_5634_(2f);healed.put(p,now+300);}
  }
  if(equipped(p,1))p.m_5634_(2f);
  if(equipped(p,3))Isekai.fx(p,"speed",3,0);
 }
 static void reward(ServerPlayer p,int floor){
  if(floor<500||floor>2500||floor%500!=0)return;
  int c=floor/500-1;
  if(n(p,"chapterPaid"+floor)!=0||n(p,"hunt020_"+floor)!=1)return;
  var bag=Shop14.bag(p);
  int current=bag.m_128451_("gold");
  if(current<0||current>1000000-GOLD[c]){Isekai.say(p,"§eVí vé đầy • Nhận lại trong mục kiếm.");return;}
  var wallet=Isekai.book(p);
  wallet.save("coin",wallet.coin().add(BigInteger.valueOf(COIN[c])));
  bag.m_128405_("gold",current+GOLD[c]);
  set(p,"chapterPaid"+floor,1);
  Isekai.say(p,"§6"+CH[c]+" • "+GIFT[c]+" • +"+COIN[c]+" xu • +"+GOLD[c]+" vé cao cấp");
  if(c==4)PactFrontier.record(Realm.child(world(p),"eternityHall"),new PactFrontier.Score(uuid(p),Pact.name(p),BigInteger.valueOf(floor)));
 }
}

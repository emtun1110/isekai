package vn.isekai;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

final class PactGuide {
 static final String[] icons=list("iron_sword|iron_axe|shield|fire_charge|packed_ice|ender_pearl|phantom_membrane|spider_eye|shears|bow|bone|spectral_arrow|glowstone_dust|note_block|prismarine_shard|skeleton_skull|blaze_powder|heart_of_the_sea");
 static final String[] effects=list("Kiếm khí • phá giáp ở hàng 4|Mạnh lên khi mất máu|Bảo vệ đội, khiêu khích từ hàng 3|Thiêu đốt nhiều mục tiêu|Làm chậm diện rộng|Dịch chuyển, hút hoặc sét|Ẩn thân và đột kích|Gây độc diện rộng|Kết liễu dưới 35% máu|Tầm xa 22 ô|Gọi sói, làm chậm bằng bẫy|Tên nguyên tố|Hồi phục đồng đội|Cường hóa đồng đội|Giảm sát thương cho đội|Gọi hồn và hút máu|Đổi máu lấy sức mạnh|Nước, sét, gió, lửa");
 static void tip(ItemStack x,String text){
  var info=x.m_41698_("display");var lore=info.m_128437_("Lore",8);
  lore.add(StringTag.m_129297_(Component.Serializer.m_130703_(Component.m_237113_("§7"+text))));
  info.m_128365_("Lore",lore);
 }
 static void explain(ServerPlayer p,ItemStack x,String action){
  var parts=action.split(" ");
  if(parts.length==3&&parts[0].equals("raid")){
   int type=num(parts[1])-1;
   if(type>=0&&type<11&&type!=8){
    tip(x,PactBattle.moves[type]);
    tip(x,"Tránh lửa sau 3s • dưới 35% HP đánh dồn");
   }
  }
  if(action.equals("goi"))tip(x,"Cần tinh linh ở gần • hồi 35 đến 27 giây");
  if(action.equals("tudong"))tip(x,"Kiểm tra mỗi 5 giây • tắt mặc định");
  if(action.equals("menu 10"))tip(x,"Đổi việc 00:00 VN • thưởng tự động");
  if(action.equals("menu 12"))tip(x,"Vào lại nhà hội để dựng các trạm đã mở");
  if(parts.length!=2)return;
  if(parts[0].equals("linh")){
   int mode=num(parts[1]);
   if(mode>=0&&mode<4)tip(x,list("Dừng kỹ năng • giữ tiến hóa|Hồi 3–7 HP • tự động dưới 60%|Hồi 10–26 MP • tự động dưới 45 MP|Đánh dấu 2–6 quái gần, tăng tốc")[mode]);
  }
  if(parts[0].equals("xin"))tip(x,"Nhấn để xin vào • đợi đội trưởng mời");
  if(parts[0].equals("duyet"))tip(x,"Nhấn để gửi lời mời • người xin cần đồng ý");
  if(parts[0].equals("hieu"))tip(x,"Mở khóa nhận 2 Sao • nhấn để đeo danh hiệu");
  int i=num(parts[1])-1;
  if(action.equals("menu 1")){
   tip(x,"Dùng 3 ô Z X C V khác nhau • mỗi bước ≤4s");
   tip(x,"Ô trùng bắt đầu lại • chiêu cuối chuỗi chọn hiệu ứng");
   tip(x,"R • Lv100 • 45 MP • tụ 1s • /khue ngat");
  }
  if(parts[0].equals("hoc")&&i>=0&&i<15&&n(p,"base")>0){
   int b=sid(p,i)/5,k=i%5;
   tip(x,jobs[b]+" → "+asc[b]);tip(x,effects[b]);
   if(k==4)tip(x,list("Sát thương +2.5% mỗi bậc|Sát thương +1% mỗi bậc|Giảm sát thương quái 3% mỗi bậc")[i/5]);
   else {
    tip(x,"MP "+(8+k*3)+" • Hồi "+(3+k*3)+"s • "+(k==0?"Khởi đầu":"Cần "+skills[sid(p,i-1)]));
    tip(x,"✦ Kết chuỗi • "+PactFlow.bonus[b]);
    String el=b==17?list("nước|sét|gió|lửa")[k]:b==11?list("cung|lửa|nước|sét")[k]:b==5&&k==3?"sét":elements[b];
    tip(x,"Tầm "+(b>=9&&b<=11?22:b<3||b>=6&&b<=8?5:11)+" ô • "+el);
    for(int a=0;a<pairs.length;a++){
     var pair=pairs[a].split(" ");
     if(pair[0].equals(el)||pair[1].equals(el))tip(x,"+ "+(pair[0].equals(el)?pair[1]:pair[0])+" → "+mix[a]);
    }
    if(k==3)tip(x,"Chuyên môn "+jobs[b]);
   }
   tip(x,rank(p,i)==3?"Đã tối đa":ready(p,i)?"Nhấn để nâng • 1 điểm":"Chưa đạt điều kiện");
  }
  if(parts[0].equals("nv")&&i>=0&&i<30){
   int k=i%10;tip(x,PactField.desc(i));
   tip(x,k==3?"B • 2–4 người • 15 phút":k==1?"A • 3–5 người • 20 phút":k==0?"S • 4–6 người • 30 phút":"2–6 người • 30 phút");
   tip(x,((k==3?350:600)*(1+i/10))+" xu + "+(5+i/10)+" ★"+(k==0?" + rương huyền thoại":k==1?" + rương hiếm":""));
   tip(x,"Đội trưởng nhấn để nhận");
  }
 }
 static void offer(ServerPlayer p){
  if(!idle(p)||deals.containsKey(id(p))||locked(p.m_21205_())||p.m_21205_().m_41619_())return;
  var a=mates(p).stream().filter(q->close(p,q)&&idle(q)&&!deals.containsKey(id(q))&&q.m_21205_().m_41619_()).toList();
  if(a.isEmpty()){say(p,"Đồng đội cần để trống tay chính.");return;}
  var winner=a.get(rand(a.size()));
  var item=p.m_21205_();String label=item.m_41786_().getString();
  p.m_21008_(InteractionHand.MAIN_HAND,ItemStack.f_41583_);winner.m_21008_(InteractionHand.MAIN_HAND,item);
  tell(p,"🎲 "+name(winner)+" nhận "+label+" từ "+name(p));
 }
}

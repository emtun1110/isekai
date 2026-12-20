package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.PactStatus.*;
import static vn.isekai.Star.say;
import java.util.*;
final class PactStore {
 // Preserve catalog IDs: commands and undelivered orders are stored by ID.
 record Good(String key,int qty,int tab,int price,String name,String use,int cap){
  boolean ticket(){return key.isEmpty();}
  String label(){return name+(qty>1?" ×"+qty:"");}
 }
 static final Good[] goods={
  new Good("bread",8,31,18,"Bánh mì","Hồi đói",0),
  new Good("cooked_beef",8,31,28,"Bò nướng","Hồi đói",0),
  new Good("golden_carrot",4,31,60,"Cà rốt vàng","No lâu",0),
  new Good("golden_apple",1,31,120,"Táo vàng","Hồi phục khi giao tranh",2),
  new Good("torch",32,32,14,"Đuốc","Thắp sáng",0),
  new Good("arrow",16,32,24,"Mũi tên","Đạn cho cung",0),
  new Good("lead",2,32,44,"Dây dắt","Dắt thú",0),
  new Good("name_tag",1,32,160,"Thẻ tên","Đặt tên sinh vật",1),
  new Good("firework_rocket",8,32,65,"Pháo bay","Bay với cánh cứng",0),
  new Good("ender_pearl",2,32,80,"Ngọc Ender","Dịch chuyển",4),
  new Good("spyglass",1,32,90,"Ống nhòm","Quan sát xa",0),
  new Good("compass",1,32,56,"La bàn","Xác định hướng",0),
  new Good("glass",16,33,24,"Kính","Xây dựng",0),
  new Good("lantern",4,33,32,"Đèn lồng","Thắp sáng và trang trí",0),
  new Good("cherry_log",16,33,35,"Gỗ anh đào","Vật liệu xây dựng",0),
  new Good("stone_bricks",32,33,28,"Gạch đá","Vật liệu xây dựng",0),
  new Good("iron_ingot",4,34,70,"Sắt","Chế tạo trang bị",0),
  new Good("amethyst_shard",8,34,60,"Thạch anh tím","Nguyên liệu chế tạo",0),
  new Good("redstone",16,34,40,"Bụi đỏ","Mạch đá đỏ",0),
  new Good("lapis_lazuli",8,34,48,"Ngọc lưu ly","Phù phép",0),
  new Good("",1,35,300,"Vé thường","Quay vòng thường",0),
  new Good("",1,35,500,"Vé cao cấp","Quay vòng cao",0),
  new Good("cooked_chicken",8,31,22,"Gà nướng","Lương thực mang đi xa",0),
  new Good("baked_potato",8,31,18,"Khoai nướng","Đồ ăn phổ thông",0),
  new Good("cooked_salmon",8,31,32,"Cá hồi nướng","Hồi đói và no lâu",0),
  new Good("pumpkin_pie",4,31,22,"Bánh bí ngô","Hồi nhiều điểm đói",0),
  new Good("mushroom_stew",1,31,16,"Súp nấm","Hồi đói, trả lại bát",0),
  new Good("rabbit_stew",1,31,28,"Thỏ hầm","Hồi nhiều điểm đói, trả lại bát",0),
  new Good("shield",1,32,30,"Khiên","Đỡ đòn khi thám hiểm",0),
  new Good("water_bucket",1,32,38,"Xô nước","Dập lửa và xử lý độ cao",0),
  new Good("oak_boat",1,32,16,"Thuyền gỗ sồi","Đi qua sông hồ",0),
  new Good("spruce_log",16,33,38,"Gỗ vân sam","Dựng nhà tông tối",0),
  new Good("cyan_stained_glass",16,33,36,"Kính xanh lơ","Cửa sổ và trang trí",0),
  new Good("deepslate_bricks",32,33,37,"Gạch đá sâu","Tường, trụ và đường đi",0),
  new Good("stone_brick_stairs",16,33,22,"Bậc gạch đá","Cầu thang và mái",0),
  new Good("soul_lantern",4,33,36,"Đèn lồng linh hồn","Ánh sáng xanh trang trí",0),
  new Good("copper_ingot",8,34,36,"Thỏi đồng","Chế tạo và trang trí",0),
  new Good("quartz",8,34,46,"Thạch anh Nether","Linh kiện và khối trang trí",0),
  new Good("leather",8,34,45,"Da thuộc","Chế sách, túi và trang bị",0),
  new Good("wheat_seeds",8,39,14,"Hạt lúa mì","Gieo ruộng lúa mì",0),
  new Good("pumpkin_seeds",8,39,20,"Hạt bí ngô","Gieo ruộng bí",0),
  new Good("bone_meal",16,39,28,"Bột xương","Tăng tốc cây trồng",0),
  new Good("piston",2,40,68,"Pít-tông","Đẩy khối bằng redstone",0),
  new Good("hopper",2,40,142,"Phễu","Chuyển đồ tự động",0),
  new Good("repeater",2,40,42,"Bộ lặp redstone","Kéo dài và làm trễ tín hiệu",0)
 };
 static int remaining(Good g,int day,int stored,int used){
  if(g.cap()==0)return -1;
  return stored==day?Math.max(0,g.cap()-Math.max(0,Math.min(g.cap(),used))):g.cap();
 }
 static int remaining(net.minecraft.nbt.CompoundTag bag,int id,int day){
  return remaining(goods[id],day,Realm.get(bag,"atlasDay"+id),Realm.get(bag,"atlasUsed"+id));
 }
 static String limitWire(ServerPlayer p){
  var bag=Shop14.bag(p);int day=Cycle.day();var out=new StringJoiner(",","shopq:","");
  for(int id=0;id<goods.length;id++)if(goods[id].cap()>0)out.add(id+"="+remaining(bag,id,day));
  return out.toString();
 }
 static String quotaText(String[] info,int id){
  int cap=goods[id].cap();if(cap==0)return "";
  for(String line:info)if(line.startsWith("shopq:")){
   for(String part:line.substring(6).split(","))if(part.startsWith(id+"=")){
    String n=part.substring(part.indexOf('=')+1);
    if(n.matches("[0-9]{1,2}")&&Integer.parseInt(n)<=cap)return "Còn "+n+"/"+cap+" gói hôm nay • đặt lại 0h VN";
   }
  }
  return "Tối đa "+cap+" gói/ngày • đặt lại 0h VN";
 }
 static int total(int id,int q){
  if(id<0||id>=goods.length||q<1||q>64)return -1;
  int discount=goods[id].ticket()||goods[id].cap()>0?0:q>=20?10:q>=5?5:0;
  return (goods[id].price()*q*(100-discount)+99)/100;
 }
 static int buy(ServerPlayer p,int id,int q){
  int cost=total(id,q);
  if(cost<0)return 0;
  var g=goods[id];boolean ticket=g.ticket();
  var bag=Shop14.bag(p);int day=Cycle.day(),left=remaining(bag,id,day);
  if(left>=0&&q>left){
   say(p,"Chỉ còn "+left+"/"+g.cap()+" gói hôm nay. Đặt lại lúc 0h Việt Nam.");
   send(p,true);return 0;
  }
  var b=p.m_20194_().m_129896_();
  String name=Pact.name(p);
  String[] keys=!ticket?new String[]{"qshop"+id,"pending"}:new String[0];
  for(String k:keys)if(b.m_83477_("i2"+k)==null||personal(p,k)>10000-q){say(p,"Thư chưa sẵn sàng hoặc đã đầy.");return 0;}
  if(ticket&&Realm.get(bag,Luck.key[id-20])>1000000-q)return 0;
  if(!Shop14.pay(p,cost))return 0;
  if(ticket)Shop14.add(bag,Luck.key[id-20],q);
  for(String k:keys)b.m_83471_(name,b.m_83477_("i2"+k)).m_83393_(q);
  b.m_83471_("#world",b.m_83477_("i2dirty")).m_83402_(1);
  if(left>=0){Realm.put(bag,"atlasDay"+id,day);Realm.put(bag,"atlasUsed"+id,g.cap()-left+q);}
  say(p,g.label()+" • "+q+" gói • −"+cost+" xu • "+(!ticket?"Nhận qua thư":"Đã cộng vé"));
  send(p,true);return 1;
 }
 static int spin(ServerPlayer p,int mode,int q){return PactOrbit.start(p,mode,q,-1,Star.now());}
}

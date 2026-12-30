package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.PactStatus.*;
import static vn.isekai.Pact.menuSay;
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
  new Good("repeater",2,40,42,"Bộ lặp redstone","Kéo dài và làm trễ tín hiệu",0),
  // Append only: older scoreboards, mail and saved menu entries store these catalog indices.
  new Good("cooked_porkchop",8,31,28,"Heo nướng","Lương thực no lâu cho chuyến đi dài",0),
  new Good("cooked_mutton",8,31,24,"Cừu nướng","Lương thực gọn cho thám hiểm",0),
  new Good("cooked_cod",8,31,22,"Cá tuyết nướng","Bữa nhẹ sau khi đi biển",0),
  new Good("cooked_rabbit",8,31,28,"Thỏ nướng","Ăn ngay hoặc nấu súp thỏ",0),
  new Good("cookie",16,31,20,"Bánh quy","Đồ ăn nhẹ, dễ mang theo",0),
  new Good("honey_bottle",4,31,44,"Chai mật ong","Hồi đói và giải hiệu ứng Độc",0),
  new Good("map",1,32,30,"Bản đồ trống","Mở để vẽ bản đồ khu vực",0),
  new Good("scaffolding",16,32,32,"Giàn giáo","Leo cao, tháo dỡ nhanh",0),
  new Good("clock",1,32,86,"Đồng hồ","Xem giờ ngày đêm ở Thế giới thường",0),
  new Good("ender_chest",1,32,255,"Rương Ender","Dùng chung kho cá nhân giữa các rương Ender",1),
  new Good("saddle",1,32,85,"Yên cưỡi","Cưỡi ngựa và một số thú khác",1),
  new Good("oak_log",16,33,38,"Gỗ sồi","Gỗ sáng để dựng nhà và chế tạo",0),
  new Good("dark_oak_log",16,33,46,"Gỗ sồi sẫm","Gỗ tông trầm cho mái và cột",0),
  new Good("bricks",16,33,52,"Khối gạch nung","Trang trí tường, bếp và ống khói",0),
  new Good("mud_bricks",16,33,46,"Gạch bùn","Xây tường và đường đi màu đất",0),
  new Good("smooth_sandstone",16,33,34,"Cát kết mịn","Đá sáng cho đền và sân",0),
  new Good("terracotta",16,33,38,"Đất nung","Khối trang trí có thể nhuộm màu",0),
  new Good("prismarine",16,33,76,"Lăng trụ biển","Trang trí công trình dưới nước",0),
  new Good("sea_lantern",8,33,48,"Đèn biển","Khối phát sáng cho nền và tường",0),
  new Good("coal",16,34,40,"Than đá","Nhiên liệu hoặc chế đuốc",0),
  new Good("gold_ingot",4,34,99,"Thỏi vàng","Chế vật phẩm vàng và đường ray tăng tốc",0),
  new Good("string",16,34,34,"Sợi chỉ","Chế cung, cần câu và móc dây",0),
  new Good("feather",16,34,30,"Lông vũ","Chế mũi tên và sách viết",0),
  new Good("slime_ball",8,34,90,"Bóng nhầy","Chế pít-tông dính và khối slime",0),
  new Good("glowstone_dust",12,34,47,"Bụi đá phát sáng","Chế đá phát sáng hoặc pha chế thuốc",0),
  new Good("paper",16,34,37,"Giấy","Chế sách, bản đồ và pháo hoa",0),
  new Good("melon_seeds",8,39,22,"Hạt dưa hấu","Gieo để trồng dưa hấu",0),
  new Good("beetroot_seeds",8,39,19,"Hạt củ dền","Gieo để trồng củ dền",0),
  new Good("sugar_cane",8,39,30,"Mía","Trồng sát nước để lấy giấy và đường",0),
  new Good("cocoa_beans",8,39,25,"Hạt ca cao","Trồng trên thân gỗ rừng để làm bánh",0),
  new Good("cherry_sapling",4,39,24,"Cây non anh đào","Gieo để lấy gỗ và làm vườn",0),
  new Good("nether_wart",8,39,64,"Bướu Nether","Trồng trên cát linh hồn, dùng để pha thuốc",2),
  new Good("observer",2,40,74,"Khối quan sát","Phát tín hiệu khi khối trước mặt thay đổi",0),
  new Good("comparator",2,40,70,"Bộ so sánh","Đọc mức chứa hoặc so sánh tín hiệu",0),
  new Good("sticky_piston",2,40,94,"Pít-tông dính","Đẩy và kéo khối về",0),
  new Good("dispenser",2,40,68,"Máy phân phát","Phóng hoặc dùng vật phẩm bằng tín hiệu",0),
  new Good("dropper",2,40,51,"Máy thả đồ","Thả vật phẩm hoặc chuyển sang ô chứa",0),
  new Good("redstone_lamp",2,40,85,"Đèn đá đỏ","Bật tắt ánh sáng bằng tín hiệu",0),
  new Good("iron_sword",1,42,36,"Kiếm sắt","Vũ khí cận chiến cơ bản, không phù phép",0),
  new Good("bow",1,42,31,"Cung","Bắn mũi tên từ xa",0),
  new Good("crossbow",1,42,61,"Nỏ","Nạp trước để bắn khi cần",0),
  new Good("iron_pickaxe",1,42,42,"Cuốc chim sắt","Đào khoáng sản cấp sắt",0),
  new Good("iron_axe",1,42,42,"Rìu sắt","Chặt gỗ và bóc vỏ thân cây",0),
  new Good("iron_shovel",1,42,23,"Xẻng sắt","Đào đất, cát và sỏi",0),
  new Good("fishing_rod",1,42,28,"Cần câu","Câu cá và tìm đồ dưới nước",0)
 };
 static int remaining(Good g,int day,int stored,int used){
  if(g.cap()==0)return -1;
  return stored==day?Math.max(0,g.cap()-Math.max(0,Math.min(g.cap(),used))):g.cap();
 }
 static int remaining(net.minecraft.nbt.CompoundTag bag,int id,int day){
  return remaining(goods[id],day,Realm.get(bag,"atlasDay"+id),Realm.get(bag,"atlasUsed"+id));
 }
 // Stable for a single current connection and unchanged wallet/day. This
 // prevents an old confirmation from purchasing again after reconnect.
 record Offer(String token,long expiry,int day,String balance,int ordinary,int premium){}
 private static final Map<ServerPlayer,Offer> offers=new WeakHashMap<>();
 static Offer offer(ServerPlayer p){
  long now=System.nanoTime();int day=Cycle.day();String balance=Isekai.book(p).coin().toString();
  var bag=Shop14.bag(p);int ordinary=Realm.get(bag,Luck.key[0]),premium=Realm.get(bag,Luck.key[1]);
  var old=offers.get(p);
  if(old!=null&&old.expiry>now&&old.day==day&&old.balance.equals(balance)&&old.ordinary==ordinary&&old.premium==premium)return old;
  var fresh=new Offer(PactStoreReceipt.token(),now+45_000_000_000L,day,balance,ordinary,premium);
  offers.put(p,fresh);return fresh;
 }
 static String quoteToken(String[] data){
  for(String row:data)if(row.startsWith("shopq:"))for(String part:row.substring(6).split(","))
   if(part.matches("token=[0-9a-f]{32}"))return part.substring(6);
  return "";
 }
 static int quoted(ServerPlayer p,int id,int q,String token,int cost){
  if(total(id,q)!=cost||cost<=0||!token.matches("[0-9a-f]{32}"))return 0;
  PactStoreReceipt.Order last;
  try{last=PactStoreReceipt.get(p);}catch(RuntimeException e){menuSay(p,PactStoreReceipt.WAIT);return 0;}
  if(last!=null&&last.token().equals(token))return buy(p,id,q,token);
  if(!consumeOffer(p,token)){menuSay(p,"Báo giá đã đổi. Chưa trừ xu; mở lại cửa hàng.");send(p,true);return 0;}
  return buy(p,id,q,token);
 }
 static boolean consumeOffer(ServerPlayer p,String token){
  var v=offers.get(p);var bag=Shop14.bag(p);
  if(v==null||!v.token.equals(token)||v.expiry<=System.nanoTime()||v.day!=Cycle.day()||
      !v.balance.equals(Isekai.book(p).coin().toString())||v.ordinary!=Realm.get(bag,Luck.key[0])||v.premium!=Realm.get(bag,Luck.key[1]))return false;
  offers.remove(p);return true;
 }
 static int checkReceipt(ServerPlayer p){
  boolean ok=true,any=false;
  try{
   var last=PactStoreReceipt.get(p);
   if(last!=null){any=true;boolean done=PactStoreReceipt.settle(p,last);menuSay(p,done?last.result():PactStoreReceipt.WAIT);ok&=done;}
  }catch(RuntimeException e){menuSay(p,PactStoreReceipt.WAIT);ok=false;any=true;}
  for(String type:List.of(PactActionReceipt.APPRAISAL,PactActionReceipt.ORBIT,PactActionReceipt.SKILL))try{
   var last=PactActionReceipt.get(p,type);if(last==null)continue;any=true;
   if(last.stage()==PactActionReceipt.Stage.COMMITTED)PactActionReceipt.settle(p,type,last);
   last=PactActionReceipt.get(p,type);menuSay(p,PactActionReceipt.label(last));ok&=last.stage()==PactActionReceipt.Stage.DONE;
  }catch(RuntimeException e){menuSay(p,PactActionReceipt.WAIT);ok=false;any=true;}
  if(!any)menuSay(p,"Chưa có giao dịch mới.");
  send(p,true);return ok?1:0;
 }
 static String limitWire(ServerPlayer p){
  var bag=Shop14.bag(p);int day=Cycle.day();var out=new StringJoiner(",","shopq:","");
  for(int id=0;id<goods.length;id++)if(goods[id].cap()>0)out.add(id+"="+remaining(bag,id,day));
  out.add("token="+offer(p).token);return out.toString();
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
  int cost=(goods[id].price()*q*(100-discount)+99)/100;
  // Keep the 20-pack discount and prevent paying more for 19.
  return q==19&&discount==5?Math.min(cost,goods[id].price()*18):cost;
 }
 static int pickupSlots(int id,int q){
  if(total(id,q)<0)return -1;var g=goods[id];if(g.ticket())return 0;
  var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft",g.key()));
  if(item==null)return -1;
  int max=new net.minecraft.world.item.ItemStack(item).m_41741_();
  return max<1?-1:(q*g.qty()+max-1)/max;
 }
 static int buy(ServerPlayer p,int id,int q){return buy(p,id,q,PactStoreReceipt.token());}
 static int buy(ServerPlayer p,int id,int q,String token){
  int cost=total(id,q);
  if(cost<0||token==null||!token.matches("[0-9a-f]{32}"))return 0;
  PactStoreReceipt.Order previous;
  try{previous=PactStoreReceipt.get(p);}catch(RuntimeException e){menuSay(p,PactStoreReceipt.WAIT);return 0;}
  if(previous!=null){
   if(previous.token().equals(token)){
    if(previous.id()!=id||previous.qty()!=q){menuSay(p,"Mã đơn không khớp.");return 0;}
    boolean settled=PactStoreReceipt.settle(p,previous);
    menuSay(p,settled?previous.result():PactStoreReceipt.WAIT);send(p,true);return settled?1:0;
   }
   if(!previous.done()){
    boolean settled=PactStoreReceipt.settle(p,previous);
    menuSay(p,settled?"Đơn trước: "+previous.result()+" • Mở lại cửa hàng trước khi mua tiếp.":PactStoreReceipt.WAIT);
    send(p,true);return 0;
   }
  }
  var g=goods[id];boolean ticket=g.ticket();
  var bag=Shop14.bag(p);int day=Cycle.day(),left=remaining(bag,id,day);
  if(left>=0&&q>left){menuSay(p,"Chỉ còn "+left+"/"+g.cap()+" gói hôm nay. Đặt lại lúc 0h Việt Nam.");send(p,true);return 0;}
  var b=p.m_20194_().m_129896_();
  String name=Pact.name(p);
  String[] keys=!ticket?new String[]{"qshop"+id,"pending"}:new String[0];
  for(String k:keys)if(b.m_83477_("i2"+k)==null||personal(p,k)>10000-q||personal(p,k)<0){menuSay(p,"Thư chưa sẵn sàng hoặc đã đầy.");return 0;}
  if(!ticket&&b.m_83477_("i2dirty")==null){menuSay(p,"Thư chưa sẵn sàng.");return 0;}
  if(ticket&&Realm.get(bag,Luck.key[id-20])>1000000-q){menuSay(p,"Kho vé đã đầy.");return 0;}
  PactStoreReceipt.Order order;
  try{order=new PactStoreReceipt.Order(token,PactStoreReceipt.nextMarker(p),id,q,cost,ticket?0:personal(p,"qshop"+id),ticket?0:personal(p,"pending"),name,System.currentTimeMillis(),false);}
  catch(RuntimeException invalid){menuSay(p,"Chưa thể tạo biên nhận. Chưa trừ xu.");return 0;}
  if(!Shop14.pay(p,cost)){Pact.menuCapture(p,"Chưa trừ xu. Kiểm tra số dư ví.");return 0;}
  if(ticket)Shop14.add(bag,Luck.key[id-20],q);
  if(left>=0){Realm.put(bag,"atlasDay"+id,day);Realm.put(bag,"atlasUsed"+id,g.cap()-left+q);}
  PactStoreReceipt.put(p,order);
  boolean done=PactStoreReceipt.settle(p,order);
  menuSay(p,done?order.result():PactStoreReceipt.WAIT);
  send(p,true);return done?1:0;
 }
 static int spin(ServerPlayer p,int mode,int q){return PactOrbit.start(p,mode,q,-1,Star.now());}
}

package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class Star {
 static final String[] events={"Huyết Nguyệt","Mưa thiên thạch","Long Vương thức tỉnh","Thương nhân bí ẩn","Vết nứt không gian","Mưa hoa đào","Hải tặc xâm lược","Đêm bách quỷ"};
 static final String[] notes={"Hạ quái nhận thêm Sao. Sát thương từ quái tăng 15% khi tham gia.","Đào quặng để tìm mảnh thiên thạch.","Mở Săn trùm để gọi Ignaros miễn phí hồi chiêu chung.","Mua một món được chọn với 5 Sao.","Thắng Raid nhận gấp đôi Sao.","Thu hoạch hoặc câu cá để nhận Sao.","Gọi Đô đốc tại Săn trùm. Thưởng thêm 6 Sao.","Săn xác sống. Mỗi lần hạ được 2 Sao."};
 static final String[] bosses={"Ignaros • Hỏa Long","Morgana • Huyết Hậu","Boreas • Băng Vương","Rook • Đô đốc","Umbra • Vua Bóng"};
 static final String[] species={"blaze","wither_skeleton","stray","vindicator","spider"};
 static final String[] raids={"Phế tích Lôi Thần","Lâu đài Huyết Nguyệt","Hang Hỏa Long"};
 static final String[] pets={"Trứng sao","Ấu linh","Linh thú","Hộ thần","Thiên linh"};
 static final String[] gear={"Kiếm Huyết Nguyệt","Rìu Phá Thành","Thương Băng Giá","Đoản Đao Độc","Kiếm Lửa","Chùy Sấm","Cung Thiên Tinh","Dao Hồi Mệnh","Rìu Khai Chiến","Kiếm Kết Liễu","Khiên Thời Gian","Mắt Đêm","Ngọc Đại Dương","Bùa Dung Nham","Lông Vũ","La Bàn Gió","Ấn Thợ Mỏ","Hạt Phượng Hoàng","Đá Hộ Mệnh","Tim Rừng"};
 static final String[] bases={"diamond_sword","diamond_axe","trident","iron_sword","golden_sword","iron_axe","bow","stone_sword","netherite_axe","netherite_sword","shield","ender_eye","heart_of_the_sea","magma_cream","feather","compass","amethyst_shard","blaze_powder","prismarine_crystals","glow_berries"};
 static final String[] powers={"Hút 2 máu mỗi 4 giây","Tăng 18% sát thương","Làm chậm 3 giây","Gây độc 3 giây","Thiêu đốt 4 giây","Gây suy yếu 4 giây","Đạn bắn tăng 25% lực","Hồi 4 máu khi hạ quái","Tăng 35% khi địch đầy máu","Tăng 40% khi địch dưới 25% máu","Giảm 12% sát thương","Nhìn trong tối","Thở dưới nước","Kháng lửa","Rơi chậm","Tăng tốc","Đào nhanh","Thoát chết trước quái mỗi 15 phút","Giảm 20% sát thương khi dưới nửa máu","Hồi phục khi yếu máu"};
 static final String[] buffs={"","night_vision","water_breathing","fire_resistance","slow_falling","speed","haste","","","regeneration"};
 static final String[] keys={"mob","boss","raid","save","trade","step","chest","fest","own","secret"};
 static final String[] labels={"Hạ quái","Trùm","Raid","Cứu bạn","Trao đổi","Tiến hóa","Kho báu","Mốc sự kiện","Sưu tầm","Bí mật"};
 static final int[][] goal={{10,100,500},{1,5,20},{1,5,15},{1,3,10},{1,5,20},{1,2,4},{1,5,20},{1,10,50},{1,10,20},{1,2,3}};
 static final String[] names={"Tân Binh","Thợ Săn","Đồ Ma","Kẻ Thách Thức","Diệt Vương","Thần Chiến","Mở Lối","Tiên Phong","Chinh Phạt","Cứu Tinh","Y Sĩ","Thiên Sứ","Bạn Hàng","Lái Buôn","Đại Thương Gia","Linh Hữu","Thuần Thú","Tinh Chủ","Tầm Bảo","Truy Dấu","Vua Kho Báu","Khách Hội","Sứ Giả","Trụ Cột","Sưu Tầm","Giám Định","Bảo Chủ","Tò Mò","Giải Mã","Thông Thái"};
 static int sec,tick,kind=-1,left,next=180,huntCd,selection,serial=rand(500000000);
 static final Map<UUID,Deal> deals=new HashMap<>();
 static final Map<UUID,Integer> down=new HashMap<>();
 static final Map<UUID,Mob> enemies=new HashMap<>();
 
 static final Set<UUID> joined=new HashSet<>();
 static final Set<UUID> hitters=new HashSet<>();
 static final boolean[] built=new boolean[3];
 static Mob wild;
 static int wildType,wildUntil;
 static Raid raid;
 static MinecraftServer srv;
 static int rand(int n){return ThreadLocalRandom.current().nextInt(n);}
 static UUID id(Entity e){return e.m_20148_();}
 static CompoundTag data(ServerPlayer p){return Realm.child(Isekai.data(p),"awake5");}
 static int get(ServerPlayer p,String k){return data(p).m_128451_(k);}
 static void put(ServerPlayer p,String k,int n){data(p).m_128405_(k,n);}
 static int add(ServerPlayer p,String k,int n){int v=(int)Math.min(Integer.MAX_VALUE,(long)get(p,k)+n);put(p,k,v);return v;}
 static void say(ServerPlayer p,String s){p.m_213846_(Component.m_237113_("§b✦ §r"+s));}
 static List<ServerPlayer> all(){return srv.m_6846_().m_11314_();}
 static ServerPlayer find(UUID u){return srv.m_6846_().m_11259_(u);}
 static void announce(String s){for(var p:all())say(p,s);}
 static boolean free(ServerPlayer p){return p!=null&&p.m_6084_()&&Retreat.player(p)&&!down.containsKey(id(p));}
 static boolean open(ServerPlayer p){return free(p)&&p.m_284548_()==p.m_20194_().m_129783_()&&Isekai.val(p,"inside")==0&&get(p,"return")==0;}
 static boolean near(ServerPlayer p,Entity q,int r){return p!=null&&p.m_284548_()==q.m_9236_()&&p.m_20280_(q)<=r*r;}
 static void fx(ServerPlayer p,String k,int t){Isekai.fx(p,k,t,0);}
 static void prize(ServerPlayer p,int n,String why){int v=add(p,"star",n);say(p,"§6"+why+"  +"+n+" ★  §7Ví "+v);}
 static boolean spend(ServerPlayer p,int n){if(get(p,"star")<n){say(p,"Cần "+n+" ★. Hạ quái ở thế giới chính hoặc tìm kho báu.");return false;}add(p,"star",-n);return true;}
 static boolean event(ServerPlayer p,int k){return kind==k&&joined.contains(id(p));}
 static void row(ServerPlayer p,String... pairs){
  StringJoiner j=new StringJoiner(",","tellraw @s [\"\"","]");
  for(int i=0;i<pairs.length;i+=2)j.add("{\"text\":\"  ❯ "+pairs[i]+"  \",\"color\":\"aqua\",\"clickEvent\":{\"action\":\"run_command\",\"value\":\"/sao "+pairs[i+1]+"\"}}");
  Isekai.cmd(p,j.toString());
 }
 static void menu(ServerPlayer p){
  int a=get(p,"title");
  say(p,"§3━━ §fTHẾ GIỚI THỨC TỈNH §3━━ §6"+get(p,"star")+" ★"+(a>0&&a<=30?" §d"+names[a-1]:""));
  say(p,kind<0?"§7Hội mới trong "+next+" giây":"§e"+events[kind]+" · "+left+" giây");
  row(p,"Lễ hội","hoi","Săn trùm","boss","Raid","raid");
  row(p,"Di vật","do 1","Kho báu","kho","Bí mật","an");
  row(p,"Linh thú","pet","Danh hiệu","ten 1","Giao dịch","doi");
  row(p,"Cứu gần nhất","cuu","Cứu hộ "+(get(p,"rescue")==1?"BẬT":"TẮT"),"bat","Rời Raid","roi");
  say(p,"§7/hoi · Menu cũ   /vi · Ví cũ   /sao · Mở lại");
 }
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.m_82127_("sao").executes(c->act(c.getSource().m_81375_(),"menu")).then(Commands.m_82129_("lua",StringArgumentType.greedyString()).executes(c->act(c.getSource().m_81375_(),StringArgumentType.getString(c,"lua")))));
 }
 static int act(ServerPlayer p,String raw){
  srv=p.m_20194_();
  if(raw.length()>64||!p.m_6084_())return 0;
  String[] a=raw.trim().split(" +");int n=a.length>1&&a[1].matches("[0-9]{1,9}")?Integer.parseInt(a[1]):-1;
  if(down.containsKey(id(p))){say(p,"Đang chờ cứu, bạn ở gần dùng /sao cuu.");return 0;}
  if(!Retreat.player(p)){say(p,"Hãy dùng chế độ sinh tồn.");return 0;}
  switch(a[0]){
   case "tat" -> {joined.remove(id(p));say(p,"Đã rời sự kiện.");}
   case "hoi" -> {if(kind<0)say(p,"Hội mới sau "+next+" giây.");else{
     joined.add(id(p));say(p,"§e"+events[kind]+" §f"+notes[kind]+" Còn "+left+" giây.");
     row(p,"Rời sự kiện","tat");
     if(kind==3)row(p,"Mua "+gear[selection]+" · 5 ★","mua "+(selection+1));
     if(kind==2||kind==6)row(p,"Gọi trùm","goi "+(kind==2?1:4));
   }}
   case "boss" -> {if(wild!=null)say(p,"§c"+bosses[wildType]+" tại "+wild.m_146903_()+" "+wild.m_146904_()+" "+wild.m_146907_());else{
     say(p,"Đứng nơi trống, cách nhà. Hồi chung "+huntCd+"s. Đánh trúng và ở gần để nhận thưởng.");
     for(int i=0;i<5;i++)row(p,bosses[i],"goi "+(i+1));}}
   case "goi" -> {if(n>0&&n<=5)hunt(p,n-1);}
   case "raid" -> {if(raid==null){say(p,"§e1–5 người · 30s tập hợp · 10 phút · Thưởng riêng");for(int i=0;i<3;i++)row(p,raids[i],"mo "+(i+1));}
    else{say(p,raids[raid.type]+" · "+raid.team.size()+"/5 · "+Math.max(0,raid.start-sec)+"s chờ");row(p,"Gia nhập","vao","Rút lui","roi");}}
   case "mo" -> {if(n>=1&&n<=3&&raid==null)enter(p,n-1);}
   case "vao" -> {if(raid!=null)enter(p,raid.type);}
   case "roi" -> {if(get(p,"return")==1){leave(p);home(p);}}
   case "do" -> {int start=n==2?10:0;say(p,start==0?"§6Vũ khí · Cầm tay chính khi đánh":"§6Bùa · Cầm tay phụ");
    for(int i=start;i<start+10;i++)row(p,gear[i]+" · "+powers[i]+" · "+price(p,i)+"★","mua "+(i+1));
    row(p,"Vũ khí","do 1","Bùa","do 2");}
   case "mua" -> {if(n>=1&&n<=20)buy(p,n-1);}
   case "pet" -> pet(p,n==1);
   case "kho" -> treasure(p);
   case "an" -> secrets(p);
   case "ten" -> {int page=Math.max(1,Math.min(3,n));for(int i=(page-1)*10;i<page*10;i++){
    int v=get(p,keys[i/3]),g=goal[i/3][i%3];row(p,(v>=g?"✦ ":"")+names[i]+" · "+labels[i/3]+" "+v+"/"+g,"chon "+(i+1));}
    row(p,"I","ten 1","II","ten 2","III","ten 3","Tháo","chon 0");}
   case "chon" -> {if(n==0||n>=1&&n<=30&&get(p,keys[(n-1)/3])>=goal[(n-1)/3][(n-1)%3]){
     put(p,"title",n);say(p,n==0?"Đã tháo danh hiệu.":"§d"+names[n-1]+" · Tab cập nhật khi vào lại");}else say(p,"Chưa đủ thành tích.");}
   case "bat" -> {put(p,"rescue",1-get(p,"rescue"));say(p,"Cứu hộ "+(get(p,"rescue")==1?"bật":"tắt")+" · Khi bị quái hạ gần bạn, có 15 giây để được cứu. Hồi 5 phút.");}
   case "cuu" -> rescue(p);
   case "doi" -> trade(p,a.length==2?a[1]:"");
   case "ok" -> confirm(p,n);
   case "huy" -> cancel(id(p));
   default -> menu(p);
  }return 1;
 }
 static int price(ServerPlayer p,int i){return event(p,3)&&selection==i?5:12+i%5*2;}
 static void buy(ServerPlayer p,int i){
  if(!open(p)||Isekai.freeSlots(p)==0){say(p,"Mua ở thế giới chính, cần một ô trống.");return;}
  int cost=price(p,i);
  if(!spend(p,cost))return;
  ItemStack item=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",bases[i])));
  item.m_41784_().m_128405_("awakeGear",i+1);
  item.m_41698_("display").m_128359_("Name","{\"text\":\"✦ "+gear[i]+"\",\"color\":\"gold\",\"italic\":false}");
  if(!p.m_150109_().m_36054_(item)){add(p,"star",cost);return;}
  put(p,"mask",get(p,"mask")|(1<<i));put(p,"own",Integer.bitCount(get(p,"mask")));
  if(cost==5)add(p,"fest",1);say(p,gear[i]+" · "+powers[i]);
 }
 static int relic(ItemStack s){var t=s.m_41783_();return t==null?0:t.m_128451_("awakeGear");}
 static void pet(ServerPlayer p,boolean upgrade){
  int stage=get(p,"step"),xp=get(p,"bond"),need=10*(stage+1);
  if(upgrade&&stage<4&&xp>=need&&spend(p,stage+2)){add(p,"bond",-need);stage=add(p,"step",1);xp-=need;need=10*(stage+1);}
  say(p,"§d"+pets[stage]+" · "+(stage==4?"Tối đa":xp+"/"+need+" gắn bó · "+(stage+2)+" ★"));
  say(p,"Chọn nghề, bật tinh linh và săn quái. Mỗi bậc thêm 2% sát thương lên quái. Bậc 3 hồi máu, bậc 4 thêm Sao.");
  if(stage<4)row(p,"Tiến hóa","pet 1");
 }
 static void treasure(ServerPlayer p){
  if(!open(p))return;
  if(waiting(p,"hunt"))return;
  if(get(p,"map")==0){
   put(p,"tx",p.m_146903_()+rand(101)-50);put(p,"tz",p.m_146907_()+(rand(2)==0?1:-1)*(32+rand(49)));put(p,"map",1);
  }
  int x=get(p,"tx"),z=get(p,"tz");
  if(Math.abs(x-p.m_146903_())<=5&&Math.abs(z-p.m_146907_())<=5){
   put(p,"map",0);add(p,"chest",1);prize(p,4+rand(5),"Kho báu");delay(p,"hunt",180);
   Isekai.cmd(p,"give @s minecraft:"+(rand(5)==0?"diamond":"emerald")+" 1");
  }else say(p,"§6Rương vô hình · X "+x+" Z "+z+" · Đến gần trong 5 ô rồi chọn Kho báu lần nữa.");
 }
 static void secrets(ServerPlayer p){
  if(!open(p))return;
  long t=p.m_284548_().m_46468_()%24000;
  boolean[] ok={p.m_146904_()>=140&&t<3000,p.m_146904_()<-25&&p.m_6144_(),p.m_20069_()&&t>=13000&&t<23000};
  String[] clue={"Đón bình minh trên đỉnh cao Y ≥ 140","Cúi mình dưới đáy sâu Y < −25","Chạm nước khi trời đêm"};
  for(int i=0;i<3;i++){
   if(ok[i]&&get(p,"m"+i)==0){put(p,"m"+i,1);add(p,"secret",1);prize(p,10,"Mật thư "+(i+1));}
   say(p,(get(p,"m"+i)==1?"§a✓ ":"§7? ")+clue[i]);
  }
 }
 static int now(){return (int)(System.currentTimeMillis()/1000L);}
 static void delay(ServerPlayer p,String k,int s){put(p,"cd"+k,now()+s);}
 static boolean cool(ServerPlayer p,String k){return get(p,"cd"+k)>now();}
 static boolean waiting(ServerPlayer p,String k){if(!cool(p,k))return false;say(p,"Chờ "+(get(p,"cd"+k)-now())+" giây.");return true;}
 static class Deal{
  UUID a,b;int nonce=++serial,until=sec+45; ItemStack x,y;int yes;
  Deal(ServerPlayer p,ServerPlayer q){a=id(p);b=id(q);x=p.m_21205_().m_41777_();y=q.m_21205_().m_41777_();}
 }
 static void cancel(UUID u){
  Deal d=deals.remove(u);if(d==null)return;
  deals.remove(d.a);deals.remove(d.b);
 }
 static void trade(ServerPlayer p,String name){
  if(!open(p))return;
  if(name.isEmpty()){
   say(p,"Hai người cầm món muốn đổi, đứng cách ≤ 5 ô. Chọn người rồi cả hai xác nhận trong 45s.");
   for(var q:all())if(p!=q&&near(p,q,5)&&open(q)&&q.m_36316_().getName().matches("[a-zA-Z0-9_]{1,16}"))row(p,q.m_36316_().getName(),"doi "+q.m_36316_().getName());
   row(p,"Hủy giao dịch","huy");return;
  }
  for(var q:all())if(q!=p&&open(q)&&near(p,q,5)&&name.equals(q.m_36316_().getName())){
   if(deals.containsKey(id(p))||deals.containsKey(id(q))||p.m_21205_().m_41619_()||q.m_21205_().m_41619_()){say(p,"Đang bận hoặc một tay trống.");return;}
   Deal d=new Deal(p,q);deals.put(d.a,d);deals.put(d.b,d);
   for(var r:List.of(p,q)){
    say(r,p.m_36316_().getName()+" đưa "+d.x.m_41613_()+" × "+d.x.m_41786_().getString()+" ⇄ "+name+" đưa "+d.y.m_41613_()+" × "+d.y.m_41786_().getString());
    r.m_213846_(d.x.m_41611_().m_6881_().m_130946_(" ⇄ ").m_7220_(d.y.m_41611_()));
    row(r,"Đổi cả hai chồng","ok "+d.nonce,"Hủy","huy");
   }return;
  }
 }
 static void confirm(ServerPlayer p,int n){
  Deal d=deals.get(id(p));if(d==null||d.nonce!=n)return;
  var a=find(d.a);var b=find(d.b);
  if(sec>=d.until||!open(a)||!open(b)||!near(a,b,5)||!ItemStack.m_41728_(a.m_21205_(),d.x)||!ItemStack.m_41728_(b.m_21205_(),d.y)){
   cancel(id(p));say(p,"Giao dịch đã thay đổi hoặc hết hạn.");return;}
  d.yes|=id(p).equals(d.a)?1:2;if(d.yes!=3){say(p,"Đã xác nhận, chờ đối phương.");return;}
  cancel(d.a);
  var one=a.m_21205_();var two=b.m_21205_();
  a.m_150109_().f_35974_.set(a.m_150109_().f_35977_,two);
  b.m_150109_().f_35974_.set(b.m_150109_().f_35977_,one);
  for(var r:List.of(a,b)){r.m_150109_().m_6596_();add(r,"trade",1);say(r,"§aĐã đổi thành công.");}
 }
 static Mob spawn(ServerLevel l,int x,int y,int z,String type,String name,int hp,ServerPlayer p){
  var et=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type));
  if(et==null||!(et.m_20615_(l) instanceof Mob m))return null;
  m.m_6034_(x+.5,y,z+.5);
  if(!l.m_45786_(m))return null;
  m.m_19880_().add("awake5");m.m_6593_(Component.m_237113_("§6"+name));m.m_20340_(true);
  m.m_21051_(Attributes.f_22276_).m_22100_(hp);m.m_21153_(hp);m.m_6710_(p);
  if(!l.m_7967_(m))return null;
  enemies.put(id(m),m);return m;
 }
 static void hunt(ServerPlayer p,int n){
  if(waiting(p,"boss"))return;
  if(!open(p)||wild!=null){say(p,"Cần đứng ở thế giới chính và chưa có trùm.");return;}
  boolean bonus=(n==0&&event(p,2)||n==3&&event(p,6))&&get(p,"call")!=serialEvent;
  if(huntCd>0&&!bonus){say(p,"Trùm đang hồi "+huntCd+"s.");return;}
  var l=p.m_284548_();int count=0;for(var q:all())if(near(q,p,24))count++;
  for(int[] a:new int[][]{{7,0},{-7,0},{0,7},{0,-7}}){
   int x=p.m_146903_()+a[0],z=p.m_146907_()+a[1];
   for(int h:new int[]{0,1,-1,2,-2}){
    int y=p.m_146904_()+h;
    if(!l.m_46749_(new BlockPos(x,y,z))||!Retreat.safe(l,x,y,z))continue;
    wild=spawn(l,x,y,z,species[n],bosses[n],160+Math.min(6,count)*55,p);
    if(wild==null)continue;
    wildType=n;wildUntil=sec+300;hitters.clear();delay(p,"boss",120);if(bonus)put(p,"call",serialEvent);
    announce("§c"+bosses[n]+" xuất hiện tại "+x+" "+y+" "+z+" · 5 phút");return;
   }
  }say(p,"Không tìm được chỗ trống an toàn. Hãy ra đồng.");
 }
 static void skill(Mob m,int index){
  if(!m.m_6084_())return;
  boolean rage=m.m_21223_()<m.m_21233_()/2;
  if(sec%(rage?6:9)!=0)return;
  for(var p:all())if(near(p,m,12)&&free(p)){
   switch(index){
    case 0 -> {if(near(p,m,5))p.m_20254_(3);else fx(p,"glowing",4);}
    case 1 -> {if(near(p,m,6)){m.m_5634_(3);fx(p,"weakness",3);}}
    case 2 -> fx(p,"slowness",3);
    case 3 -> {if(near(p,m,6))p.m_147240_(.7,m.m_20185_()-p.m_20185_(),m.m_20189_()-p.m_20189_());}
    case 4 -> fx(p,"darkness",3);
   }
   Isekai.bar(p,"§c"+bosses[index]+" · "+(int)m.m_21223_()+" ♥"+(rage?" · Cuồng nộ":""));
  }
 }
 static void remove(Mob m){if(m!=null){enemies.remove(id(m));m.m_146870_();}}
 static class Raid{
  int type,x,start,wave,deadline,nextWave;
  Set<UUID> team=new LinkedHashSet<>();
  List<Mob> foes=new ArrayList<>();
  Raid(int t){type=t;x=1544+t*32;start=sec+30;deadline=start+600;nextWave=start;}
 }
 static void fill(ServerPlayer p,int x,int y,int z,int a,int b,int c,String material){
  srv.m_129892_().m_230957_(srv.m_129893_().m_81327_(Isekai.tower(srv)).m_81324_(),"fill "+x+" "+y+" "+z+" "+a+" "+b+" "+c+" minecraft:"+material+" keep");
 }
 static boolean room(ServerPlayer p,Raid r,ServerLevel l){
  int x=r.x;
  l.m_6325_(x>>4,0);
  if(!built[r.type]){
   String wall=new String[]{"chiseled_stone_bricks","polished_blackstone_bricks","red_nether_bricks"}[r.type];
   String floor=new String[]{"mossy_stone_bricks","deepslate_tiles","basalt"}[r.type];
   fill(p,x-7,149,1,x+7,149,15,floor);
   for(int k:new int[]{-7,7}){
    fill(p,x+k,150,1,x+k,155,15,wall);
    fill(p,x-7,150,8+k,x+7,155,8+k,wall);
   }
   fill(p,x-7,156,1,x+7,156,15,"tinted_glass");
   for(int k:new int[]{-4,4})for(int j:new int[]{4,12}){
    fill(p,x+k,150,j,x+k,r.type==1?154:151,j,wall);
    fill(p,x+k,155,j,x+k,155,j,r.type==2?"shroomlight":"sea_lantern");
   }
   built[r.type]=true;
  }
  return Retreat.safe(l,x,150,12);
 }
 static void enter(ServerPlayer p,int n){
  if(!open(p)||p.m_20160_()||p.m_20159_()||!p.m_20096_()||cool(p,"raid")){say(p,"Đứng trên đất ở thế giới chính, rời phương tiện và đợi hết hồi Raid.");return;}
  if(raid!=null&&(raid.team.size()>=5||sec>=raid.start)){say(p,"Raid đầy hoặc đang đánh.");return;}
  ServerLevel l=Isekai.tower(srv);if(l==null)return;
  var r=raid==null?new Raid(n):raid;
  if(!room(p,r,l)){say(p,"Không tìm được lối vào an toàn.");return;}
  cancel(id(p));put(p,"rx",p.m_146903_());put(p,"ry",p.m_146904_());put(p,"rz",p.m_146907_());put(p,"return",1);
  p.m_8999_(l,r.x+.5,150,12.5,180,0);
  if(p.m_284548_()!=l){put(p,"return",0);return;}
  r.team.add(id(p));if(raid==null){raid=r;announce("§6"+raids[n]+" mở 30s · /sao vao");}
  say(p,"§b"+raids[n]+" · 3 đợt · /sao roi để rời. "+new String[]{"Tránh tâm sét.","Đứng xa trùm hút máu.","Rời rìa lửa."}[n]);
 }
 static void home(ServerPlayer p){
  if(get(p,"return")==0||!p.m_6084_())return;
  if(p.m_284548_()==Isekai.tower(srv)){
   var l=srv.m_129783_();var b=Retreat.returnPoint(l,get(p,"rx"),get(p,"ry"),get(p,"rz"));
   if(b==null){say(p,"Không tìm được nơi đáp. Hãy thử lại /sao roi.");return;}
   p.m_8999_(l,b.m_123341_()+.5,b.m_123342_(),b.m_123343_()+.5,0,0);
   if(p.m_284548_()!=l){say(p,"Dùng /sao roi để thử lại.");return;}
   p.f_19789_=0;
  }put(p,"return",0);
 }
 static void leave(ServerPlayer p){if(raid!=null)raid.team.remove(id(p));}
 static void finish(boolean win){
  Raid r=raid;raid=null;
  for(var m:r.foes)remove(m);
  for(UUID u:r.team){
   var p=find(u);if(p==null)continue;
   if(win&&free(p)){if(event(p,4))add(p,"fest",1);add(p,"raid",1);prize(p,event(p,4)?24:12,raids[r.type]);delay(p,"raid",120);}
   else say(p,"Raid kết thúc.");
   down.remove(u);put(p,"fallen",0);home(p);
  }
 }
 static void runRaid(){
  var r=raid;var l=Isekai.tower(srv);ServerPlayer target=null;
  for(UUID u:new ArrayList<>(r.team)){
   var p=find(u);if(p==null||!p.m_6084_()||p.m_284548_()!=l||p.m_20275_(r.x,150,8)>225){
    r.team.remove(u);if(p!=null)home(p);continue;
   }
   if(free(p))target=p;
   if(sec<r.start&&sec%5==0)Isekai.bar(p,"§eCòn "+(r.start-sec)+"s · "+r.team.size()+"/5");
   if(sec>=r.start&&sec%8==0){
    double dist=p.m_20275_(r.x+.5,150,8.5);
    if(r.type==0&&dist<12)fx(p,"slowness",4);
    if(r.type==1&&r.wave>0)fx(p,"darkness",2);
    if(r.type==2&&dist>25)p.m_20254_(2);
   }
  }
  if(r.team.isEmpty()||sec>=r.deadline){finish(false);return;}
  if(target==null||sec<r.nextWave)return;
  if(!r.foes.isEmpty()){
   if(r.wave==3)skill(r.foes.get(0),new int[]{2,1,0}[r.type]);
   if(r.foes.stream().anyMatch(m->!m.m_6084_()))finish(false);
   return;
  }
  if(r.wave==3){finish(true);return;}
  r.wave++;
  int count=r.wave==3?1:Math.min(6,r.team.size()+r.wave+1);
  int index=new int[]{2,1,0}[r.type];
  for(int i=0;i<count;i++){
   boolean last=r.wave==3;
   String type=last?species[index]:new String[][]{{"husk","skeleton"},{"spider","wither_skeleton"},{"wither_skeleton","husk"}}[r.type][r.wave-1];
   var m=spawn(l,r.x-5+i*2,150,5,type,last?bosses[index]:"Vệ binh "+r.wave,last?150+60*r.team.size():25+5*r.wave,target);
   if(m==null) for(int j=0;j<6&&m==null;j++)
    m=spawn(l,r.x-5+j*2,150,9,type,last?bosses[index]:"Vệ binh "+r.wave,last?150+60*r.team.size():25+5*r.wave,target);
   if(m==null){finish(false);return;}r.foes.add(m);
  }
  for(UUID u:r.team)say(find(u),"§6Đợt "+r.wave+"/3 · "+count+" đối thủ");
 }
 static int serialEvent;
 static boolean zone(ServerPlayer p){return p.m_284548_()==p.m_20194_().m_129783_()||raid!=null&&raid.team.contains(id(p));}
 static void rescue(ServerPlayer p){
  ServerPlayer best=null;
  for(UUID u:down.keySet()){
   var q=find(u);
   if(q!=null&&near(p,q,4)&&(best==null||p.m_20280_(q)<p.m_20280_(best)))best=q;
  }
  if(best==null){say(p,"Đến cách đồng đội bị hạ tối đa 4 ô.");return;}
  down.remove(id(best));put(best,"fallen",0);
  best.m_21153_(best.m_21233_()*.4f);fx(best,"resistance",6);
  add(p,"save",1);say(p,"Đã cứu đồng đội.");say(best,"§aBạn được cứu!");
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void damage(LivingDamageEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&e.getSource().m_7639_() instanceof Mob&&zone(p)&&Retreat.player(p)){
   if(down.containsKey(id(p))){e.setCanceled(true);return;}
   if(e.getAmount()<p.m_21223_())return;
   if(relic(p.m_21206_())==18&&!cool(p,"phoenix")){
    delay(p,"phoenix",900);e.setCanceled(true);p.m_21153_(5);fx(p,"resistance",5);say(p,"§6Phượng Hoàng hồi sinh!");return;}
   if(get(p,"rescue")!=1||cool(p,"rescue")||p.m_21205_().m_41720_()==ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:totem_of_undying"))||p.m_21206_().m_41720_()==ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:totem_of_undying")))return;
   for(var q:p.m_20194_().m_6846_().m_11314_())if(q!=p&&near(q,p,20)&&free(q)){
     e.setCanceled(true);p.m_21153_(1);cancel(id(p));delay(p,"rescue",300);down.put(id(p),sec+15);put(p,"fallen",1);
     for(var mate:p.m_20194_().m_6846_().m_11314_())if(near(mate,p,20)){
      say(mate,"§c"+p.m_36316_().getName()+" gục! Đến trong 4 ô, còn 15s.");row(mate,"Cứu ngay","cuu");}
     return;
   }
  }
 }
 @SubscribeEvent public static void hurt(LivingHurtEvent e){
  var victim=e.getEntity();var src=e.getSource().m_7639_();
  if(src instanceof ServerPlayer p&&down.containsKey(id(p))){e.setCanceled(true);return;}
  if(src instanceof ServerPlayer p&&victim instanceof Monster&&zone(p)){
   if(victim==wild)hitters.add(id(p));
   float d=e.getAmount();
   if(Menagerie.followers.containsKey(id(p)))d*=1+.02f*get(p,"step");
   switch(relic(p.m_21205_())){
    case 1 -> {if(!cool(p,"leech")){p.m_5634_(2);delay(p,"leech",4);}}
    case 2 -> d*=1.18f;
    case 3 -> victim.m_7292_(new MobEffectInstance(MobEffects.f_19597_,60));
    case 4 -> victim.m_7292_(new MobEffectInstance(MobEffects.f_19614_,60));
    case 5 -> victim.m_20254_(4);
    case 6 -> victim.m_7292_(new MobEffectInstance(MobEffects.f_19613_,80));
    case 7 -> {if(e.getSource().m_7640_()!=p)d*=1.25f;}
    case 9 -> {if(victim.m_21223_()>=victim.m_21233_())d*=1.35f;}
    case 10 -> {if(victim.m_21223_()<victim.m_21233_()*.25)d*=1.4f;}
   }
   e.setAmount(d);
  }
  if(victim instanceof ServerPlayer p&&src instanceof Mob&&zone(p)){
   int r=relic(p.m_21206_());
   if(r==11)e.setAmount(e.getAmount()*.88f);
   if(r==19&&p.m_21223_()<p.m_21233_()/2)e.setAmount(e.getAmount()*.8f);
   if(event(p,0)&&open(p))e.setAmount(e.getAmount()*1.15f);
  }
 }
 static void mark(ServerPlayer p,int n){add(p,"fest",1);prize(p,n,events[kind]);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
  var who=e.getEntity();var by=e.getSource().m_7639_();
  if(who instanceof ServerPlayer p){leave(p);cancel(id(p));down.remove(id(p));put(p,"fallen",0);return;}
  if(!(who instanceof Monster))return;
  if(by instanceof ServerPlayer p&&free(p)&&zone(p)){
   int kills=add(p,"mob",1);
   if(kills%5==0)prize(p,1,"Săn quái");
   if(relic(p.m_21205_())==8)p.m_5634_(4);
   if(Menagerie.followers.containsKey(id(p))){
    add(p,"bond",1);
    if(get(p,"step")>=3)p.m_5634_(1);
    if(get(p,"step")==4&&kills%5==0)prize(p,1,"Thiên linh");
   }
   if(event(p,0)&&open(p))mark(p,1);
   if(event(p,7)&&who.m_6336_()==MobType.f_21641_&&open(p))mark(p,2);
  }
  if(raid!=null&&raid.foes.remove(who)&&raid.foes.isEmpty())raid.nextWave=sec+4;
  enemies.remove(id(who));
  if(who==wild){
   if(by instanceof ServerPlayer p)hitters.add(id(p));
   for(UUID u:hitters){var q=find(u);if(q!=null&&near(q,wild,40)&&free(q)){
    prize(q,8,bosses[wildType]);add(q,"boss",1);
    if(event(q,6)&&wildType==3)mark(q,6);if(event(q,2)&&wildType==0)mark(q,4);
   }}
   wild=null;huntCd=180;hitters.clear();
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void mine(BlockEvent.BreakEvent e){
  if((kind!=1&&kind!=5)||!(e.getPlayer() instanceof ServerPlayer p)||!joined.contains(id(p))||!open(p))return;
  if(kind==1&&e.getState().m_204336_(net.minecraftforge.common.Tags.Blocks.ORES)&&!cool(p,"ore")){
    delay(p,"ore",20);mark(p,2);
  }
  if(kind==5&&e.getState().m_60734_() instanceof net.minecraft.world.level.block.CropBlock c&&c.m_52307_(e.getState())&&!cool(p,"farm")){
   delay(p,"farm",15);mark(p,1);
  }
 }
 @SubscribeEvent public static void fish(ItemFishedEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&open(p)&&event(p,5))mark(p,2);
 }
 @SubscribeEvent public static void title(PlayerEvent.TabListNameFormat e){
  if(e.getEntity() instanceof ServerPlayer p){
   int a=get(p,"title");
   if(a>0&&a<=30)e.setDisplayName(Component.m_237113_("§6["+names[a-1]+"] §r").m_7220_(e.getDisplayName()==null?p.m_7755_():e.getDisplayName()));
  }
 }
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   srv=p.m_20194_();home(p);
   if(get(p,"fallen")==1){down.put(id(p),sec+15);p.m_21153_(1);}
   say(p,"§6THẾ GIỚI THỨC TỈNH  §7· /sao");row(p,"Mở sổ phiêu lưu","menu");
  }
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p){cancel(id(p));leave(p);down.remove(id(p));joined.remove(id(p));}
 }
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){
  if(e.getEntity() instanceof ServerPlayer p){put(p,"return",0);put(p,"fallen",0);}
 }
 @SubscribeEvent public static void loaded(EntityJoinLevelEvent e){
  if(e.loadedFromDisk()&&e.getEntity() instanceof Mob m&&m.m_19880_().contains("awake5")&&!enemies.containsKey(id(m)))e.setCanceled(true);
 }
 static void festival(){
  if(kind>=0){
   if(--left<=0){announce("Hội "+events[kind]+" đã khép lại.");joined.clear();kind=-1;next=1800+rand(1801);}
  }else if(--next<=0){
   kind=rand(8);left=900;serialEvent=now();selection=rand(20);
   for(var p:all()){say(p,"§6"+events[kind]+" · 15 phút · "+notes[kind]);row(p,"Tham gia","hoi");}
  }
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||++tick%20!=0)return;
  srv=e.getServer();sec++;
  if(huntCd>0)huntCd--;
  for(Deal d:new HashSet<>(deals.values()))if(sec>=d.until)cancel(d.a);
  if(wild!=null){
   if(!wild.m_6084_()||sec>=wildUntil||all().isEmpty()){remove(wild);wild=null;huntCd=60;}
   else skill(wild,wildType);
  }
  if(raid!=null)runRaid();
  if(all().isEmpty())return;
  festival();
  for(var p:all()){
   if(down.containsKey(id(p))){
    int t=down.get(id(p))-sec;
    if(t<=0){down.remove(id(p));put(p,"fallen",0);p.m_6074_();}
    else {Isekai.bar(p,"§cChờ cứu "+t+"s");Isekai.cmd(p,"effect give @s slowness 2 8 true");}
    continue;
   }
   if(!zone(p)||!free(p))continue;
   int r=relic(p.m_21206_());
   if(sec%3==0&&r>=12&&r<=20&&!buffs[r-11].isEmpty()&&(r!=20||p.m_21223_()<p.m_21233_()/2))fx(p,buffs[r-11],r==12?16:4);
   if(sec%5==0&&get(p,"step")>0){
    var w=Menagerie.followers.get(id(p));if(w!=null){
     var title=Component.m_237113_("§d"+pets[get(p,"step")]+" · "+Menagerie.PET[Eternal.pet(p)]);
     if(!title.equals(w.m_7770_()))w.m_6593_(title);
    }
   }
  }
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){
  raid=null;wild=null;enemies.clear();down.clear();joined.clear();hitters.clear();deals.clear();srv=null;Arrays.fill(built,false);
  next=180;kind=-1;tick=sec=huntCd=0;
 }
}

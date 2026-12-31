package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import static vn.isekai.Pact.list;

final class PactHarbor {
 static final String[] TABS=list("Hải đồ|Nông trại|Câu cá|Linh thú|Nhà vườn|Cư dân|Giao thương|Lịch mùa|Bộ sưu tập");
 static final String[] SEASONS=list("Xuân|Hạ|Thu|Đông");
 static final String[] FEST=list("Hội hoa đào|Pháo hoa bên hồ|Hội mùa vàng|Đèn tuyết");
 static final String[] CROPS=list("Cải xuân|Dâu tây|Trà non|Củ cải|Đậu Hà Lan|Bạc hà|Cúc trắng|Đào phai|Dưa hấu|Cà chua|Bắp ngọt|Ớt chuông|Đậu bắp|Dưa leo|Sen hồng|Xoài cát|Bí đỏ|Khoai lang|Lúa nếp|Cà tím|Gừng|Cải tím|Cúc vàng|Hồng giòn|Cải thảo|Su hào|Tỏi|Hành tây|Cà rốt|Rau bina|Lan tuyết|Mận trắng");
 static final String[] GRADE=list("Thường|Tốt|Hiếm|Sử thi|Huyền thoại|Thần thoại");
 static final String[] FISH=list("Koi đàn|Koi gấm|Koi ngọc|Cá trắm|Cá diếc|Cá lóc|Cá bống|Cá trê|Chép hồng|Chép bạc|Cá cờ|Cá vàng|Cá vược|Lươn xuân|Cá ngừ|Cá hề|Cá đuối|Cá mú|Cá kiếm|Cá thu|Cá cơm|Cá nóc|Cá trích|Cá nục|Cá ngựa|Cá mao tiên|Cá thiên thần|Cá buồm|Cá hồi|Cá chình|Cá tầm|Cá rô|Cá heo sông|Cá đĩa|Cá chốt|Cá bảy màu|Cá thác lác|Cá mè|Cá rồng|Cá hổ|Cá lăng|Cá tai tượng|Cá tuyết|Cá bơn|Cá băng|Cá mập trắng|Cá nhám|Cá hồi đỏ|Cá hồi vân|Cá hồ sao|Cá tuyết đen|Cá voi lam|Cá mặt trăng|Ngân long|Koi băng|Long ngư");
 static final String[] BONUS=list("Linh thảo|Tinh thạch|Hạt thú|Cá quý|Hạt giống|Bí vật|Tinh hoa");
 static final String[] COATS=list("Đào|Biển|Hổ phách|Tuyết|Tinh vân");

 static final Map<UUID,PactHarbor> open=new HashMap<>();
 static int sequence;
 static int season(int day){return Math.floorMod(Math.floorDiv(day,7),4);}
 static int now(){return (int)(System.currentTimeMillis()/1000);}
 static int elapsed(int t,int prior){return prior<=0?0:(int)Math.min(28800L,Math.max(0L,(long)t-prior));}
 static int grade(int roll){return roll<1?5:roll<12?4:roll<60?3:roll<200?2:roll<500?1:0;}
 static int catchId(int s,int period,boolean rain,int luck,int roll){
  return 14*s+Math.min(13,roll%7+period+(rain?2:0)+luck);
 }
 static int count(PactBloom b,String k,int n){int v=0;for(int i=0;i<n;i++)if(b.g(k+i)>0)v++;return v;}
 static final String LOW="Không đủ nguyên liệu hoặc Đào Ngọc";
 final PactBloom b;
 final ServerPlayer p;
 final List<String> lines=new ArrayList<>();
 final List<java.util.function.Supplier<String>> actions=new ArrayList<>();
 int previous,tab,page,serial,selected=-1,day,s,clock,expires;
 UUID workOwner;
 String note="";
 PactHarbor(ServerPlayer p,PactBloom b){this.p=p;this.b=b;}
 static void start(ServerPlayer p,PactBloom b){start(p,b,0);}
 static void start(ServerPlayer p,PactBloom b,int initialTab){
  var h=new PactHarbor(p,b);h.tab=initialTab;open.put(p.m_20148_(),h);h.draw();
 }
 static void handle(ServerPlayer p,int key,int i){
  if(p==null)return;
  var h=open.get(p.m_20148_());
  if(h==null||h.p!=p||key!=h.serial||!Star.free(p)||!PactEstate.active(p)||p.f_36096_!=p.f_36095_)return;
  h.previous=key;
  if(h.expires<=now()){h.note="Đã làm mới • bấm lại";h.draw();return;}
  h.serial=0;Pact.world(p);h.note="";
  if(i>=0&&i<h.actions.size()){
   if(h.day!=Cycle.day())h.note="Ngày mới • xem lại giá";
   else {
    int jade=h.g("jade"),batch=h.g("batch"),rock=h.g("m3");
    String title=h.lines.get(i).split("\t")[0];
    h.note=h.actions.get(i).get();
    int a=h.g("jade")-jade,b=h.g("batch")-batch,c=h.g("m3")-rock;
    if(a!=0||b!=0||c!=0){
     int k=h.g("log11");
     Realm.put(h.b.u,"audit11"+k,title+" • "+a+" ngọc / "+b+" quả / "+c+" đá");
     h.put("log11",(k+1)%10);
    }
   }
  }else if(i<0&&i>=-TABS.length){h.tab=-1-i;h.page=0;h.selected=-1;}
  h.draw();
 }
 void row(String title,String detail,java.util.function.Supplier<String> f){
  lines.add(title+"\t"+detail);actions.add(f);
 }
 void info(String a,String d){row(a,d,()->"");}
 int g(String k){return b.g(k);}
 void put(String k,int v){b.put(k,v);}
 void add(String k,int v){b.add(k,v);}
 int w(String k){return b.shared(k);}
 void set(String k,int v){Realm.put(b.w,k,v);}
 boolean spend(int n){if(n<0||g("jade")<n)return false;add("jade",-n);return true;}
 void draw(){
  lines.clear();actions.clear();day=Cycle.day();s=season(day);clock=now();
  passive(b,clock);
  switch(tab){
   case 0->map();case 1->farm();case 2->fish();case 3->pets();case 4->house();case 5->people();case 6->trade();case 7->festival();case 8->album();case 9->kitchen();case 10->forge();case 11->town();case 12->spirit();case 13->history();case 14->recycle();case 15->confirmRecycle();case 16->PactNebula.estate(this);case 17->PactMayaWork.render(this);case 18->PactMayaAccess.render(this);case 19->PactCollectionTrophy.render(this);case 20->PactMayaStyle.render(this);
  }
  serial=sequence=sequence==Integer.MAX_VALUE?1:sequence+1;expires=clock+180;
  String head=SEASONS[s]+" "+(1+Math.floorMod(day,7))+"/7 • Đảo "+b.level()+" • "+g("jade")+" ngọc";
  String data="~8"+previous+":"+serial+"\n"+tab+"\n"+head+"\n"+(note.isEmpty()?"Chọn thẻ để thao tác":note)+"\n"+String.join("\n",lines);
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book(data));
 }
 static void passive(PactBloom b,int time){
  int prior=b.g("work8");
  for(int i=0;i<4;i++){
   if(b.g(i==3?"mill8":"staff"+i)==0)continue;
   String key="clock11"+i;
   int last=b.g(key)>0?b.g(key):prior;
   int span=elapsed(time,last),hours=span/3600;
   b.put(key,time-span%3600);
   if(hours>0){
    b.add("jade",hours*(i==2?4:i==3?3:1));
    if(i<2)b.add(i==0?"m0":"m3",hours);
   }
  }
  b.put("work8",time);
  if(b.g("bank")>0&&b.g("interest")>0&&time>=b.g("interest")){
   b.add("jade",Math.min(25,b.g("bank")/50));b.put("interest",time+86400);
  }
 }
 void map(){
  int here=PactIsles.current(p);
  for(int i=0;i<7;i++){
   int id=i,k=PactIsles.state(b,i);
   row(PactIsles.N[i],here==i?"Khám phá • "+BONUS[i]:k==0?"Mở bến":k==9?"Đi thuyền":k==10?"Thử kiểm tra lại":"Đang xây "+(k-1)+"/8",()->{
    if(PactIsles.current(p)!=id)return PactIsles.trip(p,b,id);
    if(g("explore"+id)>now())return "Quay lại sau "+(g("explore"+id)-now())+" giây";
    if(!PactBloom.near(p,PactIsles.x(id),PactIsles.Z))return "Đến tâm đảo X "+PactIsles.x(id)+" • Z "+PactIsles.Z;
    put("explore"+id,now()+600);put("visit"+id,1);b.xp(12);
    int reward=id==5?PactBloom.rng.nextInt(5):id;
    if(reward==0)add("m1",4);if(reward==1)add("m3",4);
    if(reward==2){add("rare",1);put("fox8",1);}
    if(reward==3)add("bait",3);if(reward==4)add("hybrid",2);
    if(reward==6){add("jade",20);add("star8",1);}
    return "Đã thu • "+BONUS[reward];
   });
  }
  row("Làng Mây Đào","Về bến chính",()->PactIsles.home(p,b));
 }
 static boolean grow(PactBloom b,int f,int plant,int time,boolean rain){
  if(plant<0||plant>=32||f<0||f>=3||b.g("seed"+f)!=0)return false;
  b.put("seed"+f,plant+1);b.put("water"+f,rain||b.g("sprinkler")>0?1:0);
  b.put("due8"+f,time+(plant%8==7?480:120+plant%8*20));return true;
 }
 static int harvest(PactBloom b,int f,int t,int roll){
  if(f<0||f>2||b.g("seed"+f)==0||b.g("due8"+f)>t||b.g("water"+f)==0)return -1;
  int plant=b.g("seed"+f)-1,grade=grade(roll);
  if(b.g("fert"+f)>0)grade=Math.min(5,grade+1);
  if(b.g("cross"+f)>0){grade=Math.min(5,grade+1);b.put("cross"+f,0);}
  int n=(2+grade)*(1+b.g("fert"+f));
  b.add("yield"+plant,n);b.add("batch",n);b.put("crop8"+plant,Math.max(grade+1,b.g("crop8"+plant)));
  b.put("fert"+f,0);b.xp(5);
  if(plant%8==7){b.put("due8"+f,t+480);b.put("water"+f,b.g("sprinkler"));}
  else b.put("seed"+f,0);
  if(grade>=4)b.add("hybrid",1);
  return grade;
 }
 void machine(String key,String name,int cost){
  row(name,g(key)>0?"Đã mở":cost+" ngọc",()->{
   if(g(key)>0)return "Đã sở hữu";if(!spend(cost))return LOW;put(key,1);if(key.startsWith("staff")||key.equals("mill8"))put("clock11"+(key.equals("mill8")?3:key.substring(5)),now());return "Đã mở "+name;
  });
 }
 void farm(){
  row("Bếp Tinh Vân","5 món theo chương",()->{tab=16;return "Nấu món cho linh thú";});
  row("Bếp Mây Đào","Chế biến • bí quyết",()->{tab=9;return "Bếp Mây Đào";});
  int crop=g("choice8")%32;
  row(CROPS[crop],"Đổi giống • "+SEASONS[crop/8],()->{put("choice8",(crop+1)%32);return "Đã chọn giống";});
  row("Vụ "+SEASONS[s],"Đổi về đúng mùa",()->{put("choice8",s*8);return "";});
  for(int i=0;i<3;i++){
   int j=i,seed=g("seed"+j),due=g("due8"+j),left=due-clock,water=g("water"+j);
   row((j+1)+" • "+(seed==0?"Gieo":CROPS[seed-1]),seed==0?CROPS[crop]:g("water"+j)==0?"Tưới nước":left>0?left+"s • Bón 2 ngọc":"Thu hoạch",()->{
    if(g("seed"+j)!=seed||g("due8"+j)!=due||g("water"+j)!=water)return "Luống đã thay đổi";
    if(seed==0){
     if(crop/8!=s&&g("glass")==0)return "Trái mùa • cần nhà kính";
     grow(b,j,crop,now(),p.m_284548_().m_46471_());
     put("cross"+j,g("mixed8")==crop+1?1:0);if(g("mixed8")==crop+1)put("mixed8",0);
     return "Đã gieo • "+CROPS[crop];
    }
    if(g("water"+j)==0){put("water"+j,1);return "Đã tưới";}
    if(left<=0&&due>now())return "Kiểm tra lại thời gian thu hoạch";
    if(due>now()){
     if(g("fert"+j)>0)return "Đã bón phân";
     if(!spend(2))return LOW;put("fert"+j,1);return "Tăng phẩm chất và năng suất";
    }
    int q=harvest(b,j,now(),PactBloom.rng.nextInt(1000));
    return q<0?"Đã thu":GRADE[q]+" • "+CROPS[seed-1];
   });
  }
  row("Lai giống","2 sản vật + 1 hạt lai",()->{
   if(g("batch")<2||g("hybrid")==0)return LOW;
   add("batch",-2);add("hybrid",-1);int c=s*8+PactBloom.rng.nextInt(8);put("choice8",c);put("mixed8",c+1);add("rare",1);
   return "Lai được "+CROPS[c]+" • +1 hạt quý";
  });
  for(int i=0;i<3;i++)if(g("seed"+i)>0&&g("seed"+i)%8==0){
   int j=i;
   row("Nhổ cây "+(i+1),"Bỏ cây lâu năm",()->{put("seed"+j,0);put("fert"+j,0);return "Đã dọn luống";});
  }
  machine("glass","Nhà kính",60);machine("sprinkler","Máy tưới",80);machine("auto8","Máy thu",120);
 }
 static boolean reel(int diff){return diff>=0&&diff<=3;}
 void fish(){
  int hook=g("hook"),place=PactIsles.current(p);
  row("Hồ Koi • Long Cung",hook<=0?"Thả câu":"@hook"+(hook-clock),()->{
   if(PactIsles.current(p)!=3||!PactBloom.near(p,PactIsles.x(3)+6,PactIsles.Z+5))return "Đến hồ Long Cung • X 214 Z −299";
   if(hook==0){int sec=3+PactBloom.rng.nextInt(4);put("hook",now()+sec);return "Sau "+sec+" giây bấm Kéo • có 3 giây";}
   put("hook",0);if(!reel(now()-hook))return "Cá đã thoát • thả lại";
   int luck=g("simpleRod")==1?0:g("rod")+(g("bait")>0?2:0);
   if(g("simpleRod")==0&&g("bait")>0)add("bait",-1);
   int id=catchId(s,VillageHours.period(p),p.m_284548_().m_46471_(),luck,PactBloom.rng.nextInt(7));
   add("fish8"+id,1);add("catch8",1);add("jade",3+id%14);b.xp(6);
   return FISH[id]+" • +"+(3+id%14)+" ngọc";
  });
  row("Cần cấp "+(1+g("rod")),g("rod")>=3?"Tối đa":"Nâng • 40 ngọc",()->{if(g("rod")>=3||!spend(40))return "Tối đa hoặc thiếu ngọc";add("rod",1);return "Đã nâng cần";});
  row("Mồi thơm ×"+g("bait"),"Mua 5 • 9 ngọc",()->{if(!spend(9))return LOW;add("bait",5);return "Đã mua mồi";});
  row("Dụng cụ",g("simpleRod")==1?"Cần mộc • không mồi":"Cần nâng cấp • dùng mồi",()->{put("simpleRod",1-g("simpleRod"));return "Đã đổi dụng cụ";});
  row("Thủy cung","Trưng bày cá đã bắt",()->{tab=8;page=4;return "Chọn cá để trưng bày";});
  for(int i=0;i<3;i++)info("Bể "+(i+1),g("tank"+i)>0?FISH[g("tank"+i)-1]:"Trống");
  if(place!=3)row("Tới Long Cung","Hồ phía đông nam",()->PactIsles.trip(p,b,3));
 }
 static boolean away(PactBloom b,int pet){
  if(b.g("trip")>0&&b.g("who")==pet)return true;
  for(int i=0;i<3;i++)if(b.g("runPet"+i)==pet+1)return true;
  return false;
 }
 static int hunger(PactBloom b,int pet,int t){
  if(b.g("fed8"+pet)==0)return 0;
  return Math.max(0,100-Math.max(0,t-b.g("fed8"+pet))/180);
 }
 void pets(){
  row("Trang viên Tinh Vân","Nhiệm vụ • món ăn • Hộ chủ",()->{tab=16;return "Chọn thú ở mục Linh thú";});
  int pet=g("pickPet")%14,t=clock;
  row("Linh thú 2.0","Tiến hóa • phả hệ",()->{tab=12;return "Thú đã chọn";});
  int mood=Math.min(100,hunger(b,pet,t)/2+g("pet"+pet)*4);
  row(Menagerie.PET[pet],"Đổi thú • "+COATS[g("color"+pet)],()->{put("pickPet",(pet+1)%14);return "";});
  row("No "+hunger(b,pet,t)+" • Vui "+mood,"Ăn 1 đào mật",()->{
   if(g("m0")==0||g("fed8"+pet)+60>now())return "Cần 1 đào • cách 60 giây";
   add("m0",-1);put("fed8"+pet,now());add("pet"+pet,1);return "Thân thiết +1";
  });
  row("Huấn luyện • ♥"+g("pet"+pet),"1 tinh thạch",()->{
   if(hunger(b,pet,now())<40||g("m3")==0)return "Cần đủ no và 1 tinh thạch";
   add("m3",-1);add("pet"+pet,1);if(g("pet"+pet)>=5&&g("gene"+pet)==0)put("gene"+pet,1+PactBloom.rng.nextInt(2));return "Đã luyện tập";
  });
  row("Sân chơi","Đổi màu • 1 hạt quý",()->{
   if(g("rare")==0)return LOW;add("rare",-1);put("color"+pet,g("color"+pet)==4?0:(g("color"+pet)+1)%4);return "Đã đổi màu thú";
  });
  for(int i=0;i<3;i++){
   int j=i,v=g("runPet"+i),left=g("runDue"+i)-clock;
   row("Đội "+(j+1)+(v==0?"":" • "+Menagerie.PET[v-1]),v==0?"Cử đi • cần 3 tim":left<=0?"Nhận quà":left+" giây",()->{
    if(v!=g("runPet"+j))return "Đội đã đổi";
    if(v>0){
     if(now()<g("runDue"+j))return "Chưa về";
     int n=reward(j);return "+"+n+" tinh thạch";
    }
    if(g("pet"+pet)<3||hunger(b,pet,now())<30)return "Cần 3 tim và độ no 30";
    for(int k=0;k<3;k++)if(g("runPet"+k)==pet+1)return "Thú đang đi";
    if(g("trip")>0&&g("who")==pet)return "Thú đang đi";
    put("runPet"+j,pet+1);put("runDue"+j,now()+(g("gene"+pet)==1?240:360));return "Đã khởi hành";
   });
  }
  info("Lai và ấp","Ở bảng Vườn • từ cấp 30");
  if(g("fox8")==1)info("Hồ ly đã gặp","Giống hiếm • xem ở đảo Hồ Ly");
 }
 static int assign(PactBloom b){
  if(b.g("plot8")>0)return b.g("plot8");
  int k=b.shared("plots8");if(k>=5)return 0;
  Realm.put(b.w,"plots8",k+1);b.put("plot8",k+1);return k+1;
 }
 void house(){
  row("Bảng việc Tân làng","Chơi đơn hoặc cùng bạn • trang trí",()->{tab=17;workOwner=p.m_20148_();return "";});
  row("Quyền khách","Riêng biệt thăm, xây, kho",()->{tab=18;return "";});
  row("Bộ sưu tập tại nhà","Chiến tích, bản đồ và ngoại trang",()->{tab=19;return "";});
  row("Biến thể nhà","Mặt tiền, mái, sân • xem trước",()->{tab=20;return "";});
  for(int plot=7;plot<12;plot++)if(plot!=6+g("plot8")&&PactMayaAccess.visit(p,plot)){
   int target=plot;row("Thăm nhà "+(plot-6),"Chỉ quyền đã được cấp",()->PactIsles.trip(p,b,target));
  }
  row("Công trình chung","Góp đá nâng cấp",()->{tab=11;return "Khu công cộng";});
  int id=6+g("plot8"),tier=g("house8");
  row(id==6?"Nhận đất":"Nhà số "+(id-6),id==6?"5 khu • 1 người/khu":"Đi về nhà",()->{
   if(id==6)return assign(b)>0?"Đã nhận đất • chọn lại để xây":"Đã đủ 5 chủ nhà";
   return PactIsles.trip(p,b,id);
  });
  row(list("Nhà gỗ|Nhà vườn|Biệt phủ")[tier],tier==2?"Tối đa":(tier+1)*60+" ngọc + 4 đá",()->{
   if(tier>=2||tier!=g("house8")||id!=6+g("plot8")||!PactMayaStyle.owner(p,id))return "Hãy đứng tại nhà của bạn";
   if(g("m3")<4||g("jade")<(tier+1)*60)return LOW;
   if(!PactIsles.improve(p.m_284548_(),id,tier))return "Vị trí nâng cấp bị chắn";
   add("m3",-4);spend((tier+1)*60);add("house8",1);b.xp(50);return "Đã nâng nhà";
  });
  for(int i=0;i<7;i++){
   int j=i;String key="decor53_"+id+"_"+j;boolean placed=g(key)==1;
   row(list("Đèn sân|Bàn làm việc|Vườn hoa|Ghế gỗ|Kệ sách|Bàn trà|Đèn ngủ")[i],placed?"Cất trang trí":"Đặt vào vị trí trống",()->{
    if(id!=6+g("plot8")||!PactMayaStyle.owner(p,id))return "Cần ở nhà riêng";
    if((g(key)==1)!=placed)return "Đã thay đổi • chọn lại";
    if(!PactIsles.decorate(p.m_284548_(),id,j,placed))return "Giữ nguyên • kiểm tra vị trí";
    put(key,placed?0:1);return placed?"Đã cất trang trí":"Đã đặt trang trí";
   });
  }
  row("Kho chung • "+w("vault8"),"Gửi 1 tinh thạch",()->stock(1));
  row("Túi • "+g("m3"),"Rút 1 tinh thạch",()->stock(-1));
  for(int i=0;i<5;i++){String l=Realm.str(b.w,"log8"+i);if(!l.isEmpty())info("Nhật ký "+(i+1),l);}
 }
 String stock(int n){
  if(n==1&&g("m3")<1||n==-1&&w("vault8")<1)return "Không đủ tinh thạch";
  add("m3",-n);set("vault8",w("vault8")+n);
  for(int i=4;i>0;i--)Realm.put(b.w,"log8"+i,Realm.str(b.w,"log8"+(i-1)));
  Realm.put(b.w,"log80",Pact.name(p)+(n>0?" gửi 1":" rút 1"));return "Kho đã cập nhật";
 }
 void people(){
  row("Bảng việc cùng cư dân","Nhận và chia việc",()->{tab=17;workOwner=p.m_20148_();return "";});
  for(int i=0;i<10;i++){
   int j=i,need=(i+day)%4;boolean birthday=Math.floorMod(day,28)==i*2;
   row(CloudCast.NAME[i]+" ♥"+g("bond"+i)+" • "+TRAIT[i],(birthday?"Sinh nhật • tặng "+PactBloom.GOODS[need]:"Giao 1 "+PactBloom.GOODS[need])+" • "+PactNpcActors.board(p,i),()->{
    if(!PactEstate.here(p)||!PactEstate.actors.containsKey("n"+j)||p.m_20280_(PactEstate.actors.get("n"+j))>49)return "Đến quầy "+CloudCast.NAME[j]+" trong Tân làng";
    if(g("quest8"+j)==day)return g("bond"+j)>=5?"Bí mật • ghé hang Nguyệt Quang":"Hôm nay đã giao";
    if(g("m"+need)<1)return LOW;
    add("m"+need,-1);put("quest8"+j,day);add("bond"+j,birthday?4:1);if(g("bond"+j)%3==0)add("bond"+(j^1),1);add("jade",12+need*4);
    if(birthday||g("bond"+j)%5==0)add("rare",1);
    return g("bond"+j)>=5?"Bạn thân • hẹn ở hội mùa":"Cảm ơn • hẹn bạn ngày mai";
   });
  }
  errands();
  for(int i=0;i<3;i++)machine("staff"+i,"Thuê "+list("người làm vườn|thợ mỏ|người bán hàng")[i],80);
 }
 static int rate(PactBloom b,int day){
  return Math.max(2,8+Math.floorMod(day,4)-Math.min(6,b.shared("supply8")/10));
 }
 static boolean buy(PactBloom customer,int owner,int price){
  if(owner<1||owner>5||owner==customer.g("plot8")||price<1||customer.shared("price8"+owner)!=price||customer.shared("lot8"+owner)<1||customer.g("jade")<price)return false;
  customer.add("jade",-price);customer.add("batch",5);
  Realm.put(customer.w,"lot8"+owner,customer.shared("lot8"+owner)-1);
  Realm.put(customer.w,"sale8"+owner,customer.shared("sale8"+owner)+price);return true;
 }
 void trade(){
  row("Lò rèn","Cường hóa • khảm • bộ",()->{tab=10;return "Cầm trang bị trên tay";});
  night();
  if(w("day8")!=day){set("day8",day);set("supply8",0);}
  int price=rate(b,day),owner=g("plot8");
  row("Nhật ký","10 hoạt động gần nhất",()->{tab=13;return "Nhật ký Mây Đào";});
  row("Nông sản ×"+g("batch"),"Bán 5 lấy "+price*5+" ngọc",()->{
   if(g("batch")<5||price!=rate(b,day))return "Thiếu 5 sản vật hoặc giá đổi";
   add("batch",-5);add("jade",price*5);set("supply8",w("supply8")+5);return "Đã bán";
  });
  row("Tiết kiệm "+g("bank"),"Gửi 50 • 2% mỗi ngày",()->{
   if(g("bank")>=1250||!spend(50))return "Thiếu 50 hoặc đã đủ 1.250";
   add("bank",50);put("interest",now()+86400);return "Kỳ hạn mới • 24 giờ";
  });
  row("Rút tiết kiệm","Rút 50 ngọc",()->{if(g("bank")<50)return "Chưa đủ 50";add("bank",-50);add("jade",50);return "Đã rút";});
  machine("mill8","Đầu tư xưởng",100);
  int target=Math.floorMod(day,7);
  row("Đơn "+PactIsles.N[target],"Giao 4 nông sản lấy 55",()->{
   if(g("order8")==day||g("batch")<4||PactIsles.current(p)!=target)return "Mỗi ngày 1 đơn • đến đúng đảo";
   put("order8",day);add("batch",-4);add("jade",55);return "Đã giao hàng";
  });
  if(owner>0){
   row("Gian "+owner+" • "+w("lot8"+owner)+" lô","Đăng 5 sản vật",()->{
    if(g("batch")<5||w("lot8"+owner)>=10)return "Thiếu hàng hoặc đầy 10 lô";
    add("batch",-5);set("lot8"+owner,w("lot8"+owner)+1);if(w("price8"+owner)==0)set("price8"+owner,30);return "Đã đăng";
   });
   row("Giá "+w("price8"+owner),"Đổi giá 15–60",()->{set("price8"+owner,15+(w("price8"+owner)-10+50)%50);return "Đã đổi giá";});
   row("Doanh thu "+w("sale8"+owner),"Thu tiền và rút hàng",()->{
    add("jade",w("sale8"+owner));set("sale8"+owner,0);add("batch",w("lot8"+owner)*5);set("lot8"+owner,0);return "Đã tất toán";
   });
  }
  for(int i=1;i<=5;i++)if(i!=owner&&w("lot8"+i)>0){
   int j=i,q=w("price8"+i);row("Quầy "+i+" • "+w("lot8"+i)+" lô","5 sản vật • "+q+" ngọc",()->buy(b,j,q)?"Đã mua":"Quầy đổi giá, hết hàng hoặc thiếu ngọc");
  }
 }
 void festival(){
  int d=Math.floorMod(day,7);
  info(FEST[s],"Còn "+(7-d)+" ngày • giờ Việt Nam");
  int target=new int[]{4,3,5,6}[s];
  row("Hội "+SEASONS[s],PactIsles.N[target]+" • nhận quà",()->{
   if(PactIsles.current(p)!=target||g("fest8")==day)return "Đến đúng đảo • 1 lần mỗi ngày";
   if(s==0&&g("hybrid")<1||s==1&&g("catch8")<1||s==2&&g("batch")<3||s==3&&g("star8")<1)return "Chưa đủ vật phẩm hội mùa";
   add(list("hybrid|catch8|batch|star8")[s],s==2?-3:-1);put("fest8",day);add("jade",60);add("rare",1);b.xp(40);
   Isekai.cmd(p,"particle minecraft:firework ~ ~3 ~ 1 1 1 0.15 50 normal @s");return "+60 ngọc • +1 hạt quý";
  });
  info("Điều kiện",list("1 hạt lai|1 lượt bắt cá|3 sản vật|1 tinh hoa")[s]);
  for(int i=0;i<7;i++)info("Ngày "+(i+1)+(i==d?" • Nay":""),i%2==0?"Đoàn "+SEASONS[s]:"Chợ địa phương");
  if(d%2==0){
   String goods=list("pink_petals|prismarine_crystals|honeycomb|blue_ice")[s];
   row("Thương đoàn "+SEASONS[s],list("Cánh đào|Pha lê|Sáp ong|Băng xanh")[s]+" • 15 ngọc",()->give(goods,15));
   int dye=new int[]{16689590,3187176,15435844,14741246}[s];
   row("Áo hội "+SEASONS[s],"90 ngọc",()->give("leather_chestplate{display:{color:"+dye+"}}",90));
  }
  row("Nhạc đảo",g("sound8")==0?"Tắt nhạc":"Bật nhạc",()->{
   put("sound8",1-g("sound8"));put("tune8",0);
   for(String name:PactIsles.MUSIC)Isekai.cmd(p,"stopsound @s music minecraft:"+name);
   return "Đã đổi nhạc";
  });
 }
 String give(String item,int price){
  if(g("jade")<price||Isekai.cmd(p,"give @s minecraft:"+item)<=0)return LOW;
  spend(price);return "Đã mua";
 }
 void album(){
  claim();
  row("Cây "+count(b,"crop8",32)+"/32","Sổ cây trồng",()->{page=0;return "";});
  row("Cá "+count(b,"fish8",56)+"/56","Sổ thủy cung",()->{page=4;return "";});
  row("Bộ "+(page+1)+"/11","Bộ tiếp",()->{page=(page+1)%11;return "";});
  boolean plants=page<4;
  int base=(plants?page:page-4)*8,found=0;
  for(int i=0;i<8;i++){
   int id=base+i,v=g((plants?"crop8":"fish8")+id);if(v>0)found++;
   row(plants?CROPS[id]:FISH[id],v==0?"Chưa có":plants?GRADE[v-1]:"×"+v+" • Trưng bày",()->{
    if(plants||v==0)return "Sưu tầm đủ bộ để nhận thưởng";
    for(int k=0;k<3;k++)if(g("tank"+k)==id+1)return "Đang trưng bày";
    put("tank"+(g("nextTank")%3),id+1);add("nextTank",1);return "Đã đặt cá vào bể";
   });
  }
  int n=found,index=page;
  row("Thưởng "+n+"/8",g("album8"+page)>0?"Đã nhận":"100 ngọc + 1 hạt quý",()->{
   if(n!=8||g("album8"+index)>0)return "Chưa đủ bộ hoặc đã nhận";
   put("album8"+index,1);add("jade",100);add("rare",1);return "Đã nhận thưởng";
  });
 }
 static final String[] TRAIT=list("Điềm đạm|Tò mò|Hào sảng|Kỹ tính|Mơ mộng|Bộc trực|Hóm hỉnh|Trầm tư|Gan dạ|Ân cần");
 void recycle(){
  int limit=g("limit11")%6;
  row("Lọc • rèn mọi hệ ≤ "+limit,"0–5 • V+ / ngọc được bảo vệ",()->{put("limit11",(limit+1)%6);return "";});
  var x=p.m_21205_();
  row(stat(x,"scrap")==1?"Bỏ đánh dấu":"Đánh dấu tay chính","Chỉ vũ khí đã chọn",()->{
   if(x!=p.m_21205_()||x.m_41619_()||Pact.locked(x)||PactSaga.style(x.m_41720_())==4||Star.deals.containsKey(Star.id(p)))return "Cầm vũ khí chưa khóa";
   x.m_41784_().m_128405_("forge11scrap",1-stat(x,"scrap"));return "Đã đổi dấu";
  });
  var inv=p.m_150109_();
  var marked=new LinkedHashMap<Integer,net.minecraft.world.item.ItemStack>();
  for(int i=0;i<36;i++){
   var item=inv.m_8020_(i);
   if(eligible(item,limit))marked.put(i,item);
  }
  row("Phân rã "+marked.size()+" món","Mỗi món → 1 đá • xác nhận",()->{
   if(marked.isEmpty()||Star.deals.containsKey(Star.id(p)))return "Chưa chọn đồ hoặc đang giao dịch";
   confirm=new LinkedHashMap<>(marked);
   frozen.clear();
   confirm.forEach((slot,item)->frozen.put(slot,item.m_41777_()));
   tab=15;return "Kiểm tra kỹ • không hoàn tác";
  });
  for(var e:marked.entrySet())info("Ô "+(e.getKey()+1),e.getValue().m_41786_().getString());
 }
 Map<Integer,net.minecraft.world.item.ItemStack> confirm=Map.of();
 static boolean eligible(net.minecraft.world.item.ItemStack x,int limit){
  if(x.m_41619_()||x.m_41613_()!=1||Pact.locked(x)||stat(x,"scrap")!=1||PactSaga.style(x.m_41720_())==4||PactGearIdentity.harborProtected(x,limit))return false;
  for(int k=1;k<=3;k++)if(x.m_41783_().m_128441_("hands34_"+k))return false;
  return true;
 }
 final Map<Integer,net.minecraft.world.item.ItemStack> frozen=new HashMap<>();
 void confirmRecycle(){
  row("Hủy","Giữ nguyên đồ",()->{tab=14;confirm=Map.of();return "Đã hủy";});
  row("Xóa "+confirm.size()+" vũ khí","Không hoàn tác",()->{
   tab=14;
   var inv=p.m_150109_();
   if(confirm.isEmpty()||Star.deals.containsKey(Star.id(p)))return "Không thể phân rã";
   for(var e:confirm.entrySet())if(e.getValue()!=inv.m_8020_(e.getKey())||!net.minecraft.world.item.ItemStack.m_41728_(e.getValue(),frozen.get(e.getKey()))||!eligible(e.getValue(),g("limit11")%6))return "Đồ đã thay đổi";
   for(int i:confirm.keySet())inv.m_6836_(i,net.minecraft.world.item.ItemStack.f_41583_);
   add("m3",confirm.size());confirm=Map.of();return "Đã phân rã";
  });
  for(var e:confirm.entrySet())info("Ô "+(e.getKey()+1),e.getValue().m_41786_().getString());
 }
 void claim(){
  row("Nhận tất cả","Bộ sưu tập và đội về",()->{
   int total=0;
   for(int k=0;k<11;k++){
    if(g("album8"+k)!=0)continue;
    boolean full=true;
    for(int i=0;i<8;i++)if(g((k<4?"crop8":"fish8")+((k<4?k:k-4)*8+i))==0)full=false;
    if(full){put("album8"+k,1);add("jade",100);add("rare",1);total++;}
   }
   for(int i=0;i<3;i++)if(g("runPet"+i)>0&&g("runDue"+i)<=now()){reward(i);total++;}
   return "Đã nhận "+total+" phần thưởng";
  });
 }
 int reward(int j){
  int pet=g("runPet"+j)-1;if(pet<0||g("runDue"+j)>now())return 0;
  int n=2+(g("gene"+pet)==2?2:0)+g("collar"+pet)+(g("path11"+pet)==2?2:0)+w("hall1");
  add("m3",n);put("runPet"+j,0);return n;
 }
 void history(){
  info("Tiến trình • 15 phút",PactSafe.status);
  for(int i=1;i<=10;i++){
   String r=Realm.str(b.u,"audit11"+Math.floorMod(g("log11")-i,10));
   if(!r.isEmpty()){String[] a=r.split(" • ",2);info(a[0],a.length>1?a[1]:"");}
  }
  row("Giao thương","Quay lại",()->{tab=6;return "";});
 }
 static final String[] REQUEST=list("m2|hybrid|m1|m3|m0|batch|rare|m2|m3|batch");
 static final int[] AMOUNT={2,2,3,4,3,6,2,4,5,8};
 static final String[] GIFT=list("trà|hạt lai|linh thảo|đá|đào|nông sản|hạt quý|trà|đá|nông sản");
 String errand(int j,boolean meal){
  if(g("task11"+j)>0)return "Đã xong • bạn của "+CloudCast.NAME[j^1];
  String key=meal?"meal":REQUEST[j];
  int cost=meal?2+j%4:AMOUNT[j];
  if(g("bond"+j)<3||g(key)<cost)return "Cần 3 tim và "+cost+" "+(meal?"phần ăn":GIFT[j]);
  var actor=PactEstate.actors.get("n"+j);
  if(actor==null||!actor.m_6084_()||!PactEstate.here(p)||p.m_20280_(actor)>49)return "Đến gần "+CloudCast.NAME[j];
  return deliver(j,key,cost);
 }
 String deliver(int j,String key,int cost){
  if(g("task11"+j)>0||g("bond"+j)<3||g(key)<cost)return LOW;
  add(key,-cost);put("task11"+j,1);add("bond"+(j^1),2);add("rare",2);add("tasks11",1);
  return "Bạn thân +2 tim • 2 hạt quý";
 }
 void errands(){
  for(int i=0;i<10;i++){
   int j=i;
   String name=list("Tiệc trà|Tìm giống|Cứu trợ|Sửa nhà|Bánh hoa|Cơm thợ|Quà vui|Thư nhà|Tiếp tế|Cháo ấm")[i];
   row(name+" • "+CloudCast.NAME[i],g("task11"+i)>0?"Bạn thân "+CloudCast.NAME[i^1]:(2+i%4)+" phần ăn • cần 3 tim",()->errand(j,true));
   if(g("task11"+i)==0)row("Hoặc • "+CloudCast.NAME[i],AMOUNT[i]+" "+GIFT[i]+" • cần 3 tim",()->errand(j,false));
  }
 }
 void town(){
  for(int i=0;i<3;i++){
   int j=i,t=w("hall"+i),cost=(t+1)*6,paid=w("fund"+i);
   row(list("Bếp làng|Trạm thú|Xưởng rèn")[i]+" • "+t+"/3",t==3?"Hoàn tất":paid+"/"+cost+" đá • góp 1",()->{
    if(t>=3||t!=w("hall"+j))return "Đã nâng cấp";
    if(g("m3")==0)return LOW;
    add("m3",-1);int n=w("fund"+j)+1;
    if(n>=cost){set("hall"+j,t+1);set("fund"+j,0);return "Cả làng được nâng cấp";}
    set("fund"+j,n);return "Đã góp 1 đá";
   });
   info(list("Thêm phần ăn|Thêm đá thám hiểm|Giảm giá rèn")[i],"+1 mỗi cấp cho cả nhóm");
  }
 }
 void kitchen(){
  info("Kho bếp • "+g("meal")+" phần",g("batch")+" nông sản • "+g("m0")+" đào");
  for(int i=0;i<4;i++){
   int j=i,cost=i+2;
   if(i==3&&g("tasks11")<3){info("Công thức ẩn","Làm 3 việc riêng cho dân");continue;}
   row(list("Canh rau|Mứt đào|Trà hoa|Yến tiệc")[i],cost+" quả + "+j+" đào → "+(1+2*j+w("hall0"))+" phần",()->{
    if(g("batch")<cost||g("m0")<j)return LOW;
    add("batch",-cost);add("m0",-j);add("meal",1+2*j+w("hall0"));return "Đã nấu xong";
   });
  }
  row("Dùng bữa","1 phần • no và hồi sức",()->{
   if(g("meal")==0)return LOW;add("meal",-1);Isekai.fx(p,"saturation",1,0);Isekai.fx(p,"regeneration",6,0);return "Đã dùng bữa";
  });
 }
 void night(){
  int offer=Math.floorMod(day,3);
  row("Chợ đêm • Khách áo đen",VillageHours.period(p)==3?"35 ngọc • "+list("3 hạt quý|5 đá|4 hạt lai")[offer]:"Mở vào ban đêm",()->{
   if(VillageHours.period(p)!=3)return "Hẹn bạn sau khi trời tối";
   if(g("night11")==day)return "Mai quay lại nhé";
   if(!spend(35))return LOW;
   put("night11",day);add(list("rare|m3|hybrid")[offer],new int[]{3,5,4}[offer]);return "Đã mua hàng đêm";
  });
 }
 void spirit(){
  int t=g("pickPet")%14,path=g("path11"+t),bond=g("pet"+t);
  info(Menagerie.PET[t]+" • ♥"+bond,list("Chưa tiến hóa|Mộc linh|Thạch linh")[path]+" • "+TRAIT[t%10]);
  int a=g("pa11"+t),c=g("ma11"+t);
  info("Dòng giống • "+g("gen11"+t),a*c==0?"Chưa ghi nhận":Menagerie.PET[a-1]+" × "+Menagerie.PET[c-1]);
  for(int i=1;i<=2;i++){
   int j=i;
   row(i==1?"Mộc • tự tưới":"Thạch • +2 đá","♥8 + 3 hạt • chọn lại được",()->{
    if(g("pickPet")%14!=t||g("path11"+t)!=path||away(b,t)||g("pet"+t)<8||path==j||g("rare")<3)return "Cần thú rảnh, 8 tim và 3 hạt";
    add("rare",-3);put("path11"+t,j);return "Đã tiến hóa";
   });
  }
  row("Vòng cổ "+g("collar"+t)+"/3","4 đá • +1 đá mỗi chuyến",()->{
   if(path==0||away(b,t)||g("collar"+t)>=3||g("m3")<4)return "Cần tiến hóa, thú rảnh và 4 đá";
   add("m3",-4);add("collar"+t,1);return "Đã nâng vòng";
  });
  row("Gọi trợ thủ",path==1?"Thu hoạch cây chín":"Đào 2 đá • nhánh Thạch",()->{
   if(path==0||away(b,t)||hunger(b,t,now())<30||now()<g("aid11"))return "Cần thú rảnh, no 30 và hồi 5 phút";
   if(path==1){
    int n=0;for(int i=0;i<3;i++)if(harvest(b,i,now(),PactBloom.rng.nextInt(1000))>=0)n++;
    if(n==0)return "Chưa có cây chín";
   }else add("m3",2);
   put("aid11",now()+300);return "Trợ thủ hoàn tất";
  });
 }
 static int stat(net.minecraft.world.item.ItemStack x,String k){
  return x.m_41783_()==null?0:Math.max(0,Math.min(5,x.m_41783_().m_128451_("forge11"+k)));
 }
 static int power(net.minecraft.world.item.ItemStack x){
  return stat(x,"rank")+stat(x,"roll")+stat(x,"gem")+PactNebula.BONUS[PactNebula.tier(x)];
 }
 void forge(){
  PactNebula.forge(this);
  row("Phân rã","Chọn món trước khi xóa",()->{tab=14;return "Vũ khí đã khóa được bỏ qua";});
  var x=p.m_21205_();
  if(x.m_41619_()||PactSaga.style(x.m_41720_())==4){info("Kiếm, rìu hoặc cung","Cầm vũ khí rồi mở lại");return;}
  int rank=stat(x,"rank"),fee=10+rank*5-w("hall2");
  info(x.m_41786_().getString(),"+"+power(x)+"% • tay phụ +"+power(p.m_21206_())+"%");
  row(Pact.locked(x)?"Mở khóa":"Khóa trang bị","Ngăn sửa tại lò",()->{
   if(x!=p.m_21205_()||Star.deals.containsKey(Star.id(p)))return "Đang giao dịch hoặc đã đổi đồ";
   Dawn.put(x,"Lock",Pact.locked(x)?0:1);return "Đã đổi khóa";
  });
  for(int i=0;i<3;i++){
   int j=i,price=i==0?fee:i==1?15:25;
   String k=list("rank|roll|gem")[i];int v=stat(x,k);
   row(list("Rèn|Tẩy sát thương|Khảm")[i]+" +"+v,price+" ngọc + "+(i+1)+" đá",()->{
    if(x!=p.m_21205_()||Pact.locked(x)||Star.deals.containsKey(Star.id(p))||stat(x,k)!=v)return "Kiểm tra khóa và món đang cầm";
    if(j!=1&&v>=5)return "Đã tối đa";
    if(g("m3")<j+1||!spend(price))return LOW;
    add("m3",-j-1);int n=j==1?1+PactBloom.rng.nextInt(5):v+1;
    x.m_41784_().m_128405_("forge11"+k,n);return "Chỉ số mới +"+n+"%";
   });
  }
  info("Tẩy có thể giảm chỉ số","Rèn +15% • Thần Khí +9%");
 }
}

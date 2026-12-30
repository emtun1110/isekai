package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import static vn.isekai.Pact.*;

final class PactBloom {
 static final String[] EVENTS=list("Hoa Đào Nở Rộ|Mưa Sao Băng|Hồ Ly Xuất Hiện|Lễ Hội Hoa Đào|Sương Mù Huyền Bí|Thương Hội Viễn Dương");
 static final String[] FX=list("cherry_leaves|end_rod|flame|firework|cloud|happy_villager");
 static final int[] SITE={5,9,1,4,3,6};
 static final String[] GOODS=list("Đào mật|Linh thảo|Hồng trà|Tinh thạch");
 static final String[] ICON=list("apple|fern|honey_bottle|amethyst_shard");
 static final int[] BASE={5,7,21,15};
 static final int[] LEVEL={1,5,10,15,20,30,40,50,75,100};
 static final String[] PERK=list("Vườn nhà|Luống thứ hai|Chợ sỉ|Xưởng trà|Giao cá|Trang viên|Cầu phúc|Viễn chinh|Lai giống|Thiên cung");
 static final Random rng=new Random();
 final CompoundTag w,u;
 PactBloom(CompoundTag root,String id){w=Realm.child(root,"garden003");u=Realm.child(w,id);}
 int g(String k){return Realm.get(u,k);}
 int shared(String k){return Realm.get(w,k);}
 void put(String k,int v){
  if(k.startsWith("color")&&(v==4||g(k)==4))Realm.put(u,"coat020."+k.substring(5),1);
  Realm.put(u,k,v);
 }
 void add(String k,int v){put(k,Math.max(0,Math.min(100000000,g(k)+v)));}
 int time(){return shared("clock");}
 int level(){return 1+Math.min(99,shared("xp")/100);}
 void xp(int n){Realm.put(w,"xp",Math.min(9900,shared("xp")+n));}
 int event(){return shared("end")>time()?shared("event"):-1;}
 void advance(){
  Realm.put(w,"clock",time()+1);
  if(time()>=shared("next")){
   int a=(shared("event")+1+rng.nextInt(5))%6;
   if(time()==1)a=rng.nextInt(6);
   Realm.put(w,"event",a);Realm.put(w,"end",time()+360);
   Realm.put(w,"next",time()+600+rng.nextInt(481));
   for(int i=0;i<4;i++)Realm.put(w,"s"+i,shared("s"+i)/2);
  }
 }
 static int[] spot(ServerPlayer p,int i){
  var d=PactEstate.DEST[i];return PactEstate.here(p)?new int[]{d[0],d[1]+PactVale.Z}:CloudMap.XZ[i];
 }
 static int[] resident(ServerPlayer p,int i){
  var d=PactEstate.NPC[i];return PactEstate.here(p)?new int[]{d[0],d[1]+PactVale.Z}:CloudCast.POS[i];
 }
 static boolean near(ServerPlayer p,int x,int z){
  return Math.abs(p.m_20186_()-286)<6&&Math.hypot(p.m_20185_()-x-.5,p.m_20189_()-z-.5)<7;
 }
 static void tick(List<ServerPlayer> players){
  boolean first=true;
  for(var p:players)if(PactEstate.active(p)&&Star.free(p)){
   var b=new PactBloom(world(p),p.m_20148_().toString());
   if(first){b.advance();first=false;}
   int e=b.event();
   PactIsles.ambient(p,b);
   if(PactEstate.here(p))PactEstate.weather(p,b);
   if(b.g("seen")==0||b.time()-b.g("seen")>60)Isekai.say(p,"§dVườn Mây Đào §f• Sổ dị giới → Mây Đào để trồng cây, giao hàng và xem sự kiện");
   b.put("seen",b.time());
   if(e>=0&&b.g("news")!=b.shared("end")){
    b.put("news",b.shared("end"));Isekai.say(p,"§6"+EVENTS[e]+" • "+(PactEstate.here(p)?"Tân làng":CloudMap.N[b.site(e)])+" • /vuondao");
   }
   if(e>=0&&b.time()%5==0){
    int[] pos=spot(p,b.site(e));
    Isekai.cmd(p,"particle minecraft:"+FX[e]+" "+pos[0]+" 288 "+pos[1]+" 2 1 2 0.02 16 normal @s");
   }
   if(!PactEstate.here(p)&&b.time()%20==1)build(p,b);
  }
 }
 // Floating gardens above the village. Never load chunks or clear a block.
 static void build(ServerPlayer p,PactBloom b){
  var l=p.m_284548_();
  for(int i=0;i<3;i++){
   if(b.level()<LEVEL[i*3]||b.shared("built"+i)!=0)continue;
   int x=(i-1)*21,z=32;
   if(!near(p,x,z))continue;
   var map=new LinkedHashMap<BlockPos,String>();
   BlockPos c=new BlockPos(x,305,z);
   for(int a=-5;a<=5;a++)for(int d=-5;d<=5;d++){
    int r=a*a+d*d;
    if(r<=25)map.put(c.m_7918_(a,0,d),r>=20?"moss_block":"grass_block");
    if(r<=14)map.put(c.m_7918_(a,-1,d),"calcite");
    if(r<=5)map.put(c.m_7918_(a,-2,d),"amethyst_block");
    if(r<=13)map.put(c.m_7918_(a,5,d),"cherry_leaves");
    if(r<=6)map.put(c.m_7918_(a,6,d),"cherry_leaves");
   }
   // Each canopy is close to a live log. Lantern gates face the village.
   for(int a=-3;a<=3;a++){
    map.put(c.m_7918_(a,4,-3),"stripped_mangrove_log");
    map.put(c.m_7918_(a,5,-3),"dark_prismarine_slab");
   }
   for(int a:new int[]{-2,2}){
    for(int y=1;y<=3;y++)map.put(c.m_7918_(a,y,-3),"mangrove_log");
    map.put(c.m_7918_(a,3,-2),"shroomlight");
    map.put(c.m_7918_(a,4,0),"cherry_log");
   }
   for(int y=1;y<=5;y++)map.put(c.m_7918_(0,y,0),"cherry_log");
   for(int a:new int[]{-1,1})for(int d:new int[]{-1,1}){
    map.put(c.m_7918_(2*a,4,2*d),"pearlescent_froglight");
    map.put(c.m_7918_(3*a,1,3*d),"flowering_azalea");
   }
   for(int a=-6;a<=6;a++)for(int d=-6;d<=6;d++)for(int y=-3;y<=7;y++){
    var q=c.m_7918_(a,y,d);
    if(!l.m_46805_(q)||!l.m_6857_().m_61937_(q))return;
    if(!l.m_8055_(q).m_60795_()){Realm.put(b.w,"built"+i,2);return;}
   }
   Realm.put(b.w,"built"+i,1);
   map.forEach((q,s)->l.m_7731_(q,Island.block(s),2));
   return;
  }
 }
 int price(int i){return BASE[i]+(event()==5?3:0)-shared("s"+i)/4;}
 boolean trade(int i,int count,int quote){
  if(i<0||i>=4||count!=1&&count!=5||count==5&&level()<10||quote!=price(i)||g("m"+i)<count)return false;
  add("m"+i,-count);add("jade",count*quote);
  Realm.put(w,"s"+i,Math.min(12,shared("s"+i)+count));return true;
 }
 boolean harvest(int i){
  if(i<0||i>1||i==1&&level()<5||g("due"+i)==0||time()<g("due"+i))return false;
  int type=g("crop"+i);
  put("due"+i,0);add("skill",1);
  int yield=2+Math.min(3,g("skill")/25)+(event()==0?2:0)+(level()==100?2:0);
  if(rng.nextInt(100)<(level()>=40?25:10)){yield+=2;add("rare",1);}
  add("m"+type,yield);xp(10);return true;
 }
 int site(int e){
  if(e==2)return new int[]{1,8,5}[shared("end")%3];
  if(e==4&&g("trail")!=shared("end"))return 7;
  return SITE[e];
 }
 boolean claim(int e,int end){
  if(e<0||e!=event()||end!=shared("end")||g("claim")==end)return false;
  if(e==3&&g("m0")<1||e==4&&g("trail")!=end)return false;
  put("claim",end);
  switch(e){
   case 0->add("m0",5);
   case 1->add("m3",4);
   case 2->add("rare",2);
   case 3->{add("m0",-1);add("jade",50);}
   case 4->add("m1",7);
   case 5->add("m2",2);
  }
  xp(25);return true;
 }
 static int open(ServerPlayer p,int slot,int quote){
  if(!PactEstate.active(p)){Isekai.say(p,"Hãy đến làng Mây Đào rồi mở bảng Vườn.");return 0;}
  var b=new PactBloom(world(p),p.m_20148_().toString());
  if(slot==3){PactHarbor.start(p,b);return 1;}
  if(slot==1){PactHarbor.start(p,b,17);return 1;}
  if(slot>=0&&!b.use(p,slot,quote))Isekai.say(p,"§eChưa đủ điều kiện hoặc giá đã đổi. Xem lại bảng.");
  b.show(p);return 1;
 }
 boolean use(ServerPlayer p,int s,int q){
  if(s==43)return PactEstate.shop(p,this,q%3,q/3);
  if(s==44)return true;
  if(s==49)return PactEstate.travel(p,this);
  if(s>=50&&s<=53)return PactEstate.estate(this,s,Eternal.pet(p),q);
  if(s>=9&&s<=12){
   int i=(s-9)/2,t=(s-9)%2;
   if(i==1&&level()<5||g("due"+i)>0)return false;
   put("due"+i,time()+90+t*30);put("crop"+i,t);return true;
  }
  if(s==14||s==15)return harvest(s-14);
  if(s==16&&level()>=15&&g("m0")>0&&g("m1")>0){
   add("m0",-1);add("m1",-1);add("m2",1);xp(3);return true;
  }
  if(s==17&&level()>=75&&g("rare")>0){
   add("rare",-1);add("m0",4);add("m1",4);return true;
  }
  if(s>=18&&s<=25)return trade((s-18)%4,s<22?1:5,q);
  if(s==26&&g("jade")>=60){add("jade",-60);xp(50);return true;}
  if(s>=27&&s<37){
   int i=s-27,t=(i+Cycle.day())%2;
   var pos=resident(p,i);
   if(!near(p,pos[0],pos[1])||g("gift"+i)==Cycle.day()+1||g("m"+t)<2||q!=t)return false;
   put("gift"+i,Cycle.day()+1);add("m"+t,-2);add("bond"+i,1);
   add("jade",20+Math.min(20,g("bond"+i)));xp(20);
   Isekai.say(p,CloudCast.NAME[i]+" • "+(g("bond"+i)%5==0?"Quà thân thiết của mình đây! +1 hạt quý":"Cảm ơn bạn đã ghé thăm!"));
   if(g("bond"+i)%5==0)add("rare",1);
   return true;
  }
  int pet=Eternal.pet(p);
  if(s==37&&level()>=30&&g("m0")>0&&g("trip")==0&&g("feed")<=time()){
   add("m0",-1);add("pet"+pet,1);put("feed",time()+60);xp(5);return true;
  }
  if(s==38&&level()>=30&&q==g("trip")){
   if(g("trip")==0&&!PactHarbor.away(this,pet)&&g("pet"+pet)>0){
    put("who",pet);put("trip",time()+(level()>=50?180:300)-(g("gene"+pet)==1?60:0));return true;
   }
   if(g("trip")>0&&g("trip")<=time()){
    add("m3",2+(g("gene"+g("who"))==2?3:0)+Math.min(5,g("pet"+g("who"))/5));put("trip",0);xp(18);return true;
   }
  }
  if(s==41&&level()>=40&&g("bless")!=Cycle.day()+1&&near(p,0,PactEstate.here(p)?PactVale.Z-27:-29)){
   put("bless",Cycle.day()+1);add("rare",2);xp(20);return true;
  }
  if(s==42&&level()>=30&&g("pet"+pet)>=5&&g("rare")>=2&&g("gene"+pet)==0){
   add("rare",-2);put("gene"+pet,1+rng.nextInt(2));return true;
  }
  if(s==39&&event()>=0){
   var a=spot(p,site(event()));
   if(event()==4&&g("trail")!=q&&q==shared("end")&&near(p,a[0],a[1])){
    put("trail",q);Isekai.say(p,"Đã thắp đèn xuyên sương. Đến Điện Nguyệt!");return true;
   }
   return near(p,a[0],a[1])&&claim(event(),q);
  }
  if(s==40&&level()>=20&&g("fish")<=time()&&near(p,PactEstate.here(p)?-26:38,PactEstate.here(p)?PactVale.Z:7)&&Isekai.cmd(p,"clear @s minecraft:cod 1")>0){
   put("fish",time()+60);add("jade",18);xp(10);return true;
  }
  if(s>=45&&s<=48){
   int i=s-45,cost=cost(i);
   if(q!=cost||g("jade")<cost)return false;
   if(Isekai.cmd(p,"give @s minecraft:"+REWARDS[i])<=0)return false;
   add("jade",-cost);return true;
  }
  return s==4;
 }
 static final String[] REWARDS=list("cherry_sapling|lantern|glow_berries|amethyst_cluster");
 int cost(int i){return (i+1)*(event()==5?8:12);}
 final Map<Integer,Link> links=new HashMap<>();
 void button(int k,String icon,String label,int value){links.put(k,new Link(label,"vuondao "+(k==0||k==8?4:k)+" "+value,icon));}
 String waitFor(int t){return t<=time()?"Sẵn sàng":(t-time())+" giây";}
 void show(ServerPlayer p){
  int next=0;while(next<LEVEL.length&&level()>=LEVEL[next])next++;
  button(3,"compass","Mây Đào bốn mùa • Hải đồ và quản lý",0);
  button(1,"paper","Bảng việc Tân làng • cùng bạn hoặc chơi đơn",0);
  button(0,"cherry_sign","Đảo "+level()+" • "+shared("xp")+" XP • "+(next==LEVEL.length?"Tối đa":"Cấp "+LEVEL[next]+" mở "+PERK[next]),0);
  button(4,"clock","Làm mới • Nghề vườn "+g("skill")+" • Hạt quý "+g("rare"),0);
  button(8,"emerald",g("jade")+" Đào Ngọc • Kho riêng",0);
  for(int i=0;i<2;i++){
   for(int t=0;t<2;t++)button(9+2*i+t,t==0?"cherry_sapling":"wheat_seeds","Luống "+(i+1)+" • "+(i==1&&level()<5?"Cấp 5":"Trồng "+GOODS[t]+" • "+(90+30*t)+"s"),0);
   button(14+i,i==0?"wooden_hoe":"iron_hoe","Thu luống "+(i+1)+" • "+(g("due"+i)==0?"Trống":GOODS[g("crop"+i)]+" • "+waitFor(g("due"+i))),0);
  }
  button(16,"brewing_stand","Cấp 15 • 1 đào + 1 thảo → Hồng trà",0);
  button(17,"torchflower_seeds","Cấp 75 • Lai 1 hạt quý → 4 đào + 4 thảo",0);
  for(int i=0;i<4;i++){
   button(18+i,ICON[i],GOODS[i]+" ×"+g("m"+i)+" • Bán 1 lấy "+price(i)+" ngọc",price(i));
   button(22+i,ICON[i],"Cấp 10 • Bán 5 "+GOODS[i]+" lấy "+price(i)*5+" ngọc",price(i));
   button(45+i,REWARDS[i],"Mua "+list("Chồi đào|Đèn lồng|Quả phát sáng|Cụm thạch anh tím")[i]+" • "+cost(i)+" ngọc",cost(i));
  }
  button(26,"beacon","Góp 60 ngọc → 50 XP đảo",0);
  for(int i=0;i<10;i++){
   int t=(i+Cycle.day())%2;var a=resident(p,i);
   button(27+i,list("bread|fishing_rod|poppy|paper|bell|cod|spyglass|bowl|wheat|oak_boat")[i],
    CloudCast.NAME[i]+" ♥"+g("bond"+i)+" • "+VillageHours.DAY[i][VillageHours.period(p)]+" • "+a[0]+","+a[1]+" • "+(g("gift"+i)==Cycle.day()+1?"Đã tặng":"Tặng 2 "+GOODS[t]),t);
  }
  button(37,"bone","Cấp 30 • Cho "+Menagerie.PET[Eternal.pet(p)]+" ăn 1 đào • ♥"+g("pet"+Eternal.pet(p))+" • "+waitFor(g("feed")),0);
  button(38,"lead","Cấp 30 • "+(g("trip")==0?"Cho ăn rồi cử đi tìm đá":"Nhận đá • "+waitFor(g("trip"))),g("trip"));
  int e=event();
  if(e>=0){
   int i=site(e);var a=spot(p,i);
   button(39,"firework_rocket",EVENTS[e]+" • "+(PactEstate.here(p)?list("Cổng|Cầu đền|Thác|Đền|Chợ|Vườn|Bến|Cầu|Nhà Tây|Nhà Đông")[i]:CloudMap.N[i])+" "+a[0]+","+a[1]+" • "+(g("claim")==shared("end")?"Đã nhận":(e==3?"Đổi 1 đào • ":e==4&&i==7?"Thắp đèn • ":"Nhận • ")+waitFor(shared("end"))),shared("end"));
  }else button(39,"compass","Sự kiện sau • "+waitFor(shared("next")),0);
  button(40,"salmon","Cấp 20 • "+(PactEstate.here(p)?"Thác phía tây":"Hồ Lưu Ly")+" • Giao 1 cá tuyết sống lấy 18 ngọc • "+waitFor(g("fish")),0);
  button(41,"end_crystal","Cấp 40 • Cầu phúc tại Điện Nguyệt mỗi ngày",0);
  button(42,"glow_ink_sac",list("Thức tỉnh • 5 tim + 2 hạt quý|Nhanh nhẹn • Đi nhanh hơn 60s|Thợ mỏ • +3 đá mỗi chuyến")[g("gene"+Eternal.pet(p))],0);
  PactEstate.buttons(this,p);
  p.m_5893_(new SimpleMenuProvider((i,inv,user)->new Panel(i,inv,links),Component.m_237113_("Mây Đào "+level()+" • "+g("jade")+" ngọc")));
 }
}

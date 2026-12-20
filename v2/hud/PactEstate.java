package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactVale.*;

final class PactEstate {
 static final String TAG="isekai_vale004";
 static final String[] TYPES=Pact.list("rabbit|sheep|cat|fox|rabbit|bee|wolf|cat|fox|wolf|sheep|cat|wolf|fox");
 static final String[] STAGES=Pact.list("air|grass|fern|poppy|dandelion|azure_bluet|oxeye_daisy");
 static final int[][] DEST={{0,10},{0,17},{-26,0},{0,-27},{-5,0},{-7,3},{26,0},{0,21},{-8,-5},{8,-5}};
 static final int[][] NPC={{-5,-2},{5,-2},{26,2},{-8,-6},{8,-6},{-5,4},{5,4},{0,-24},{-25,0},{0,27}};
 static final String[] JOB=Pact.list("Bán trà|Bán hoa|Thu mua|Dệt lụa|Chế tác|Ươm giống|Chăm thú|Giữ đền|Đón khách|Dẫn đường");
 static final Map<String,Mob> actors=new HashMap<>();
 static final Map<UUID,Integer> plots=new HashMap<>();
 static PactVale plan;
 static int status(PactBloom b){return b.shared("vale");}
 static boolean here(ServerPlayer p){return Retreat.here(p)&&zone(p.m_20183_());}
 static boolean active(ServerPlayer p){return MoonFair.live(p)||(here(p)||PactIsles.here(p))&&Retreat.player(p)&&p.m_6084_()&&!p.m_20159_();}
 static boolean protectedAt(ServerLevel l,BlockPos pos){
  int isle=PactIsles.location(pos);if(isle<0&&!zone(pos)||!Isekai.dim(l).equals("isekai:maydao"))return false;
  var data=l.m_7654_().m_129783_().m_8895_().m_164861_(t->new Pact(t.m_128469_("pact")),()->new Pact(new net.minecraft.nbt.CompoundTag()),"isekai_pact6");
  if(isle>=0){int progress=Realm.get(data.root.m_128469_("garden003"),"port"+isle);return progress>=5&&progress<=9;}
  int n=Realm.get(data.root.m_128469_("garden003"),"vale");
  return n>=17&&n<=33;
 }
 static void step(ServerLevel l,PactBloom b){
  int k=status(b);if(k<1||k>32)return;
  if(plan==null)plan=new PactVale();
  boolean ok=k<=16?vacant(l,k-1):plan.install(l,k-17);
  Realm.put(b.w,"vale",ok?k+1:34);
  if(!ok||k==32)plan=null;
 }
 static String travelLabel(PactBloom b,boolean inside){
  int k=status(b);
  return inside?"Về làng cũ":k==0?"Khởi tạo Tân làng":k==33?"Đến Tân làng":k==34?"Đã dừng • Khu vực có vật cản":"Đang chuẩn bị "+(k-1)+"/32";
 }
 static boolean travel(ServerPlayer p,PactBloom b){
  if(!p.m_20096_()||p.m_20160_()||Isekai.val(p,"battle")>0||Isekai.val(p,"inside")!=0||Isekai.val(p,"transit")>0)return false;
  if(PactIsles.here(p)){Isekai.say(p,PactIsles.home(p,b));return true;}
  boolean back=here(p);
  if(status(b)==0&&!back){
   Realm.put(b.w,"vale",1);
   Isekai.say(p,"§dĐang kiểm tra đất trống. Ở lại làng rồi mở /vuondao sau vài giây.");return true;
  }
  if(!back&&status(b)!=33)return false;
  if(!back){
   b.put("fromX",p.m_146903_()+64);b.put("fromY",p.m_146904_());b.put("fromZ",p.m_146907_()+64);
  }
  var l=p.m_284548_();
  if(back&&b.g("fromY")>0&&Retreat.safe(l,b.g("fromX")-64,b.g("fromY"),b.g("fromZ")-64)){
   p.m_8999_(l,b.g("fromX")-63.5,b.g("fromY"),b.g("fromZ")-63.5,0,0);
   return true;
  }
  int z=back?32:Z+10;
  if(!Retreat.safe(l,0,286,z)){
   if(!back||!Retreat.safe(l,0,286,8))return false;
   z=8;
  }
  p.m_8999_(l,.5,286,z+.5,180,0);
  Isekai.say(p,back?"Đã trở về Mây Đào.":"§dTân làng • Phía bắc là đền. Tây nam trồng cây, đông nam nuôi thú. Bấm phải cư dân để giao dịch.");
  return true;
 }
 static boolean estate(PactBloom b,int slot,int pet,int quote){
  if(b.level()<30||pet<0||pet>=14)return false;
  if(slot==50){b.put("free",1-b.g("free"));return true;}
  if(slot==51&&b.g("pet"+pet)>=3&&b.g("trip")==0){b.put("parent",pet+1);return true;}
  if(slot==52){
   int first=b.g("parent")-1;
   if(first<0||first>=14||first==pet||b.g("pet"+pet)<3||b.g("pet"+first)<3||b.g("rare")<1||b.g("trip")>0||
      b.g("egg")!=0||b.g("baby")!=0||quote!=first+1)return false;
   b.add("rare",-1);b.put("egg",b.time()+180);
   b.put("sire11",first+1);b.put("dam11",pet+1);b.put("breed",1+(PactBloom.rng.nextBoolean()?first:pet));
   b.put("babyColor",PactBloom.rng.nextInt(1000)==0?4:b.g("color"+(PactBloom.rng.nextBoolean()?first:pet)));
   int a=b.g("gene"+first),c=b.g("gene"+pet);
   b.put("trait",a*c>0?(PactBloom.rng.nextBoolean()?a:c):Math.max(a,c));b.put("parent",0);return true;
  }
  if(slot==53&&b.g("egg")>0&&quote==b.g("egg")&&b.time()>=quote){
   b.put("baby",b.g("breed"));b.put("egg",0);b.put("free",1);b.xp(40);return true;
  }
  if(slot==53&&quote==0&&b.g("baby")>0&&b.g("care")<=b.time()&&b.g("m0")>0){
   b.add("m0",-1);b.add("growth",1);b.put("care",b.time()+60);
   if(b.g("growth")>=5){
    int t=b.g("baby")-1;b.put("pa11"+t,b.g("sire11"));b.put("ma11"+t,b.g("dam11"));b.add("gen11"+t,1);b.add("pet"+t,5);b.put("color"+t,b.g("babyColor"));
    if(b.g("gene"+t)==0)b.put("gene"+t,b.g("trait"));
    b.put("baby",0);b.put("growth",0);b.add("rare",2);b.xp(50);
   }
   return true;
  }
  return false;
 }
 static int booth(ServerPlayer p){
  if(here(p))for(int i=0;i<3;i++)if(Math.hypot(p.m_20185_()-NPC[i][0]-.5,p.m_20189_()-Z-NPC[i][1]-.5)<5)return i;
  return -1;
 }
 static boolean shop(ServerPlayer p,PactBloom b,int i,int quote){
  if(i<0||i>2||booth(p)!=i||b.g("stamp"+i)==Cycle.day()+1||quote!=Cycle.day())return false;
  if(i==0){
   if(b.g("m2")<1)return false;
   b.add("m2",-1);b.add("jade",42);
  }else if(i==1){
   if(b.g("jade")<32)return false;
   b.add("jade",-32);b.add("rare",1);
  }else{
   if(b.g("m3")<3)return false;
   b.add("m3",-3);b.add("jade",80);
  }
  b.put("stamp"+i,Cycle.day()+1);b.xp(8);return true;
 }
 static void weather(ServerPlayer p,PactBloom b){
  if(b.time()%3!=0)return;
  int e=b.event();
  String fx=switch(e){
   case 0->"cherry_leaves ~ ~5 ~ 5 2 5 0.03 32";
   case 1->"end_rod ~ ~9 ~ 6 1 6 0.16 28";
   case 2->"soul_fire_flame ~ ~0.3 ~ 3 0.2 3 0.01 10";
   case 3->"firework ~ ~7 ~ 3 2 3 0.25 30";
   case 4->"cloud ~ ~0.45 ~ 6 0.3 6 0.01 40";
   case 5->"wax_on ~ ~2 ~ 3 1 3 0.01 14";
   default->VillageHours.period(p)==3?"glow ~ ~1 ~ 5 1 5 0.01 9":"cherry_leaves ~ ~4 ~ 4 1 4 0.01 8";
  };
  Isekai.cmd(p,"particle minecraft:"+fx+" normal @s");
  if(e==1||e==3){
   int dx=b.time()%12-6;
   for(int i=0;i<5;i++)Isekai.cmd(p,"particle minecraft:"+(e==1?"electric_spark":"firework")+" ~"+(dx+i)+" ~"+(e==1?11-i:6+i)+" ~-5 0.1 0.1 0.1 0.01 4 normal @s");
  }
 }
 static void buttons(PactBloom b,ServerPlayer p){
  int kiosk=booth(p);
  if(kiosk>=0)b.button(43,"gold_ingot",b.g("stamp"+kiosk)==Cycle.day()+1?"Hôm nay đã đổi":Pact.list("1 trà lấy 42 ngọc|32 ngọc lấy 1 hạt quý|3 tinh thạch lấy 80 ngọc")[kiosk],Cycle.day()*3+kiosk);
  Integer plot=plots.get(p.m_20148_());
  if(plot!=null)b.button(44,"map","Luống nhà • X −10 đến −4 • Z "+(Z+4+2*plot),0);
  b.button(49,"end_portal_frame",travelLabel(b,here(p)),0);
  b.button(50,"oak_fence","Cấp 30 • "+(b.g("free")==1?"Gọi thú về":"Thả thú vào trang viên"),0);
  b.button(51,"name_tag","Chọn thú bố mẹ • 3 tim • "+(b.g("parent")==0?"Chưa chọn":Menagerie.PET[b.g("parent")-1]),0);
  b.button(52,"turtle_egg","Lai với thú khác 3 tim • 1 hạt quý",b.g("parent"));
  String text=b.g("baby")>0?Menagerie.PET[b.g("baby")-1]+" con • Cho 1 đào "+b.g("growth")+"/5 • "+b.waitFor(b.g("care")):b.g("egg")>0?"Ấp • "+b.waitFor(b.g("egg")):"Chưa có trứng";
  b.button(53,"feather",text,b.g("egg"));
 }
 static Mob create(ServerLevel l,String type,String label,double x,double z){
  var t=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type));
  if(t==null||!(t.m_20615_(l) instanceof Mob m))return null;
  m.m_19880_().add(TAG);m.m_21557_(true);m.m_20331_(true);m.m_20242_(true);m.m_21530_();
  m.m_6593_(Component.m_237113_(label));m.m_20340_(true);
  m.m_7678_(x,286,z+Z,0,0);
  return l.m_7967_(m)?m:null;
 }
 static Mob actor(Set<String> keep,ServerLevel l,String key,String type,String label,double x,double z){
  keep.add(key);Mob m=actors.get(key);
  if(m==null||!m.m_6084_()||m.m_9236_()!=l){
   m=create(l,type,label,x,z);if(m==null)return null;actors.put(key,m);
  }
  double dx=x-m.m_20185_(),dz=z+Z-m.m_20189_();
  double d=Math.hypot(dx,dz);
  if(d>.03){
   double speed=Math.min(1,.34/d);
   float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
   m.m_146922_(yaw);m.m_5616_(yaw);m.m_6034_(m.m_20185_()+dx*speed,286,m.m_20189_()+dz*speed);
  }
  return m;
 }
 static void animate(ServerLevel l,Set<String> keep,int ticks){
  int phase=VillageHours.phase(l.m_46468_());
  for(int i=0;i<NPC.length;i++){
   int x=NPC[i][0],z=NPC[i][1];
   double offset=phase==3?0:Math.sin(ticks*.04+i)*(i<3?1:i==8?.45:1.25);
   // Central workers return to the houses and stop at the tea lane at dusk.
   boolean commute=i<2||i==5||i==6;
   if(commute&&phase==3){x=(i==0||i==5?-8:8);z=i<2?-8:-6;offset=0;}
   if(commute&&phase==2){x=i==0||i==5?-4:4;z=i<2?-2:0;offset=0;}
   String desc=commute&&phase==2?"Dùng trà":phase==3?"Nghỉ đêm":phase==0?"Dạo sáng":JOB[i];
   var m=actor(keep,l,"n"+i,i==2?"wandering_trader":"villager",CloudCast.NAME[i],x+.5+offset,z+.5);
   if(m==null)continue;
   if(m instanceof net.minecraft.world.entity.npc.Villager v){
    var job=ForgeRegistries.VILLAGER_PROFESSIONS.getValue(new ResourceLocation("minecraft",Pact.list("butcher|farmer|cleric|shepherd|toolsmith|farmer|leatherworker|cleric|fisherman|cartographer")[i]));
    if(job!=null&&v.m_7141_().m_35571_()!=job)v.m_34375_(v.m_7141_().m_35565_(job));
   }
   m.m_6593_(Component.m_237113_("§e"+CloudCast.NAME[i]+" §f• "+desc));
   m.m_146926_(phase==3?42:phase==0?0:15);
   if(phase==3)m.m_21008_(InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.f_41583_);
   if(phase!=3&&(ticks/5+i)%(5+i)==0){
    m.m_21008_(InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",Pact.list("bowl|poppy|emerald|string|iron_axe|wheat_seeds|apple|book|lantern|compass")[i]))));
    m.m_6674_(InteractionHand.MAIN_HAND);
   }
  }
 }
 static void crops(ServerLevel l,PactBloom b,int row){
  for(int f=0;f<2;f++){
   int remain=b.g("due"+f)-b.time(),type=b.g("crop"+f);
   int stage=b.g("due"+f)==0?0:remain<=0?3:remain>(90+30*type)/2?1:2;
   var state=Island.block(STAGES[stage==0?0:stage+3*type]);
   for(int x=f==0?-10:-6;x<=(f==0?-8:-4);x++){
    var q=at(x,1,4+2*row);var old=l.m_8055_(q);
    if(old!=state&&(old.m_60795_()||Arrays.stream(STAGES).anyMatch(s->old==Island.block(s))))l.m_7731_(q,state,2);
   }
  }
 }
 static void pulse(List<ServerPlayer> online,int ticks){
  PactHarbor.open.values().removeIf(h->!online.contains(h.p));
  var keep=new HashSet<String>();boolean once=false,building=false;
  var visitors=online.stream().filter(p->active(p)&&Star.free(p)).toList();
  for(var p:visitors){
   var b=new PactBloom(Pact.world(p),p.m_20148_().toString());var l=p.m_284548_();
   if(!building){
    int prev=status(b);PactIsles.step(l,b);if(here(p)||MoonFair.live(p))step(l,b);building=true;
    if(prev!=status(b)&&status(b)>=33)Isekai.say(p,"§d"+travelLabel(b,false)+" • M → Mây Đào");
   }
   if(PactIsles.here(p)){PactIsles.exhibit(p,b,keep,ticks);continue;}
   if(!here(p)||status(b)!=33)continue;
   if(!once){
    animate(l,keep,ticks);once=true;
    if(b.event()==2)actor(keep,l,"fox","fox","§dHồ Ly",DEST[b.site(2)][0]+.5+Math.sin(ticks*.05),DEST[b.site(2)][1]+.5);
   }
   UUID id=p.m_20148_();
   if(!plots.containsKey(id))for(int i=0;i<5;i++)if(!plots.containsValue(i)){plots.put(id,i);break;}
   int r=plots.getOrDefault(id,-1);if(r<0)continue;
   if(ticks%20==0){
    crops(l,b,r);
    if(PactBloom.near(p,-7,Z+4+2*r))Isekai.bar(p,"Vườn "+Pact.name(p)+" • Z "+(Z+4+2*r)+" • M → Mây Đào");
   }
   if(b.g("free")==1){
    for(int j=0;j<2;j++){
     int t=j==0?Eternal.pet(p):b.g("baby")-1;
     if(t<0||j==0&&PactHarbor.away(b,t))continue;
     double angle=ticks*.027+r*2+j*3;
     int coat=j==1?b.g("babyColor"):b.g("color"+t);
     var m=actor(keep,l,id+":"+j+":"+t+":"+coat,TYPES[t],"§"+"db6f5".charAt(coat)+Menagerie.PET[t]+(j==1?" con":"")+" • "+Pact.name(p),7.2+1.6*Math.sin(angle),7.2+1.7*Math.cos(angle));
     if(m instanceof AgeableMob a&&j==1)a.m_6863_(true);
    }
   }
  }
  actors.entrySet().removeIf(e->{if(keep.contains(e.getKey()))return false;e.getValue().m_146870_();return true;});
  for(var id:new HashSet<>(plots.keySet()))if(visitors.stream().noneMatch(p->here(p)&&p.m_20148_().equals(id))){
   int row=plots.remove(id);
   for(var l:Star.srv.m_129785_())if(Isekai.dim(l).equals("isekai:maydao")&&l.m_46805_(at(-7,1,4+2*row)))
    crops(l,new PactBloom(new net.minecraft.nbt.CompoundTag(),"empty"),row);
  }
 }
}

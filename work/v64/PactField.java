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
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;
import net.minecraft.world.phys.Vec3;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactField {
 static final String[] names6=list("Giải cứu làng cổ|Tiêu diệt Hỏa Long|Cặp đôi Lôi Huyết|Hộ tống thương nhân|Mạch đồng|Dấu chân phía đông|Thành lũy|Khai phá rừng thiêng|Ba ấn ký|Bất tử"+
 "|Di tản trước bình minh|Ổ rồng hung dữ|Thợ săn đại dương|Đường tơ phương nam|Thép dựng thành|Bản đồ phương nam|Tường thành thép|Hành lang thời gian|Chòm sao ngược|Sống sót trong lửa"+
 "|Phá ngục Ma tướng|Rồng ác mộng|Kẻ săn thần|Chuyến xe hoàng gia|Kho vàng|La bàn thất lạc|Pháo đài bất diệt|Hành trình Ma Vương|Di sản vương triều|Huyền thoại bất bại");
 static final String[] hints=list("Đánh thắng thủ thành và cứu dân bằng /khue cuu ở cổng Z13|Hạ Hỏa Long|Hạ trùm Raid|Dẫn thương nhân tới mốc|Đào quặng|Điều tra theo hướng|Bảo vệ cổng|Hoàn thành Raid|Chạm bia cổ tại sân 9|Hoàn tất Raid không ai chết");
 static String title(int m){return m>=0&&m<30?names6[m]:"";}
 static int mission(ServerPlayer p){return n(p,"due")>now()?n(p,"mission")-1:-1;}
 static String desc(int m){
  int k=m%10,t=m/10;
  return hints[k]+switch(k){
   case 0->" • "+(t+1)+" lần";
   case 1,9->" • độ khó ≥ "+(t+1);
   case 2->" • "+list("1 và 2|4 và 5|7 và 8")[t];
   case 3,5->" • "+list("Đông|Nam|Tây")[t];
   case 4->" "+list("đồng|sắt|vàng")[t];
   case 6->" ≥ "+(25+t*25)+"%";
   case 7->" "+(4+2*t);
   default->"";
  };
 }
 static void begin(ServerPlayer p,int m){
  set(p,"rescue61",0);set(p,"pair61",0);set(p,"path61",0);set(p,"active61",1);
  say(p,"§6"+title(m)+" • "+desc(m));
 }
 static void raid(Run r,List<ServerPlayer> ps){
  Set<Integer> seen=new HashSet<>();
  for(var p:ps)if(r.active.contains(id(p)))set(p,"raidPart",1);else set(p,"raidPart",0);
  for(var p:ps){
   int m=mission(p);if(m<0||!r.active.contains(id(p))||!seen.add(n(p,"ticket")))continue;
   int t=m/10,k=m%10;
   boolean ok=n(p,"active61")==0?(r.type==8?k==0||k==6:r.type<8&&(k==1&&r.type==2||k==2||k==7||k==8||k==9)):switch(k){
    case 0->r.type==8&&(n(p,"active61")==0||r.rescued);
    case 1->r.type==2&&r.diff>=t;
    case 2->r.type==new int[]{0,3,6}[t]||r.type==new int[]{1,4,7}[t];
    case 6->r.type==8&&r.gate>=25+t*25;
    case 7->r.type==3+t*2;
    case 8->r.type<8&&n(p,"active61")==0;
    case 9->r.type<8&&r.diff>=t;
    default->false;};
   if(!ok)continue;
   for(var q:ps)if(n(q,"ticket")==n(p,"ticket")&&r.active.contains(id(q))){
    set(q,"mine",1);if(k==0)set(q,"rescue61",0);
   }
   if(k==2&&n(p,"active61")==1){
    int bit=1<<r.type;if((n(p,"pair61")&bit)!=0)continue;
    for(var q:ps)if(n(q,"ticket")==n(p,"ticket"))set(q,"pair61",n(q,"pair61")|bit);
    if(Integer.bitCount(n(p,"pair61"))==2)for(var q:ps)if(n(q,"ticket")==n(p,"ticket"))set(q,"pair61",0);
   }
   quest(p,k,1);
  }
 }
 static void ore(ServerPlayer p,String block){
  int m=mission(p);
  if(m>=0&&m%10==4&&(n(p,"active61")==0||block.contains(list("copper|iron|gold")[m/10])))quest(p,4,1);
 }
 static void path(ServerPlayer p,int k){
  int m=mission(p);if(m<0)return;
  int t=m/10,a=n(p,"path61"),radius=k==5?48:32;
  int dx=n(p,"ix")+new int[]{radius,0,-radius,0}[(a+t)%4],dz=n(p,"iz")+new int[]{0,radius,0,-radius}[(a+t)%4];
  if(k==8){
   if(!PactMatch.onCourt(p,8)){if(sec%10==0)say(p,"Đến Mây Đào • /khue san 9");return;}
   int[] b=PactPark.route[Math.floorMod(7*a+5*t+n(p,"ticket"),24)];
   dx=PactPark.cx(8)+b[0];dz=16+b[1];
  }
  int dist=Math.abs(dx-p.m_146903_())+Math.abs(dz-p.m_146907_());
  Isekai.bar(p,"✦ "+title(m)+" • X "+dx+" Z "+dz+" • "+dist+" ô");
  if(dist<16&&!busy)PactArt.dot(p,"end_rod",new Vec3(dx+.5,p.m_20186_()+1,dz+.5));
  if(dist<3){
   inc(p,"path61",1);if(k!=8){set(p,"ix",dx);set(p,"iz",dz);}
   quest(p,k,1);say(p,"§aĐã tới mốc "+(a+1));
  }
 }
 static void rescue(ServerPlayer p){
  var r=runs.get(id(p));int m=mission(p);
  if(m<0||m%10!=0||r==null||r.type!=8||r.phase<2||r.rescued||villagers.get(r)==null||!villagers.get(r).m_6084_()||!near(p,villagers.get(r),3)){say(p,"Đến cổng Z13 sau đợt 1 để cứu dân.");return;}
  r.rescued=true;remove(villagers.remove(r));set(p,"rescue61",1);r.hit(p,10);r.msg(name(p)+" đã giải cứu dân làng");fx(p,"resistance",8);
 }
 static final Map<Run,List<Mob>> guards=new HashMap<>();
 static boolean purchase(ServerPlayer p,Run r,int i){
  int side=p.m_20185_()>r.x?1:-1;
  if(i==5)return spend(p,1);
  var list=guards.computeIfAbsent(r,q->new ArrayList<>());
  if(!PactRules.canBuy(i,r.turret,r.guard,list.size())){
   say(p,"Đã đạt giới hạn • Tháp "+r.turret+"/4 • Lính "+r.guard+"/4 • Tổng "+list.size()+"/12");return false;
  }
  if(get(p,"star")<1){say(p,"Cần 1 Sao.");return false;}
  int dx=switch(i){case 1->5;case 2->2;case 3->4;default->1;};
  var m=spawn(p.m_284548_(),r.x+dx*side,150,i==4?9:11,i==1?"snow_golem":i==3?"iron_golem":i==2?"turtle":"silverfish",new String[]{"","Tháp","Rào","Lính","Bẫy"}[i],50,p);
  if(m==null||!m.m_6084_()||!m.isAddedToWorld()){remove(m);say(p,"Không thể triển khai.");return false;}
  if(!spend(p,1)){remove(m);return false;}
  m.m_6710_(null);m.m_21557_(true);m.m_20331_(true);m.m_19880_().add("ally6");list.add(m);
  say(p,"Phòng thủ "+list.size()+"/12");return true;
 }
 static final Map<Run,Mob> villagers=new HashMap<>();
 static void prisoner(Run r,ServerPlayer p){
  Mob m=spawn(p.m_284548_(),r.x,150,13,"villager","Dân làng • Nhấn chuột phải",40,p);
  if(m!=null){m.m_6710_(null);m.m_21557_(true);m.m_20331_(true);m.m_19880_().add("ally6");villagers.put(r,m);}
 }
 static final Map<ServerLevel,Mob> clerk=new HashMap<>();
 static void welcome(ServerPlayer p){
  var l=p.m_284548_();var old=clerk.get(l);if(old!=null&&old.m_6084_())return;
  Mob m=spawn(l,PactPark.cx(10),PactPark.Y+1,11,"villager","Thư ký Hội Mạo Hiểm",40,p);
  if(m!=null){m.m_6710_(null);m.m_21557_(true);m.m_20331_(true);m.m_19880_().add("ally6");clerk.put(l,m);}
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void talk(PlayerInteractEvent.EntityInteract e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  if(e.getTarget()==clerk.get(p.m_284548_())){e.setCanceled(true);say(p,clues[rand(7)]);panel(p,3);return;}
  var r=runs.get(id(p));
  if(r!=null&&villagers.get(r)==e.getTarget()){e.setCanceled(true);rescue(p);}
  if(e.getTarget().m_19880_().contains("ally6"))e.setCanceled(true);
 }
 static void clear(Run r){remove(villagers.remove(r));var a=guards.remove(r);if(a!=null)for(var m:a)remove(m);}
 static final String[] clues=list("Ba lần chinh phục Hỏa Long|Hai mươi lần dùng kiếm và một lần gọi bóng tối|Giúp hội hoàn tất năm hợp đồng|Vượt Ma Vương Thành|Tìm ba mảnh thời gian tại Đền|Trở lại Huyết Nguyệt ba lần|Giữ Mây Đào ba lần");
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void board(PlayerInteractEvent.RightClickBlock e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!Retreat.here(p)||!PactPark.protectedAt(p.m_284548_(),e.getPos()))return;
  int slot=PactPark.index(e.getPos().m_123341_());
  if(slot==10){
   e.setCanceled(true);
   if(p.m_284548_().m_8055_(e.getPos()).m_60713_(Island.block("chiseled_bookshelf").m_60734_()))say(p,"Sách cổ • "+clues[rand(7)]);
   else panel(p,3);
  }else if(slot>=16){
   e.setCanceled(true);
   if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
   var pos=e.getPos();
   int i=PactHall.station(slot,pos.m_123341_(),pos.m_123342_(),pos.m_123343_());
   if(i>=0&&!p.m_284548_().m_8055_(pos).m_60713_(Island.block(PactHall.block[i]).m_60734_()))i=-1;
   PactHall.use(p,slot,i);
  }
 }
}

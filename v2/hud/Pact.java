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
import static vn.isekai.Star.*;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.saveddata.SavedData;
import com.rpgleveling.player.PlayerLevelProvider;

@Mod.EventBusSubscriber(modid="isekai")
public class Pact extends SavedData {
 final CompoundTag root;
 Pact(CompoundTag t){root=t;}
 public CompoundTag m_7176_(CompoundTag t){t.m_128365_("pact",root);return t;}
 static Pact db(ServerPlayer p){return p.m_20194_().m_129783_().m_8895_().m_164861_(t->new Pact(t.m_128469_("pact")),()->new Pact(new CompoundTag()),"isekai_pact6");}
 static CompoundTag world(ServerPlayer p){var w=db(p);w.m_77762_();return w.root;}
 static CompoundTag d(ServerPlayer p){return Realm.child(Isekai.data(p),"pact6");}
 static int n(ServerPlayer p,String k){return d(p).m_128451_(k);}
 static void set(ServerPlayer p,String k,int v){d(p).m_128405_(k,v);}
 static int inc(ServerPlayer p,String k,int a){int v=n(p,k)+a;set(p,k,v);return v;}
 static String name(ServerPlayer p){return p.m_36316_().getName();}
 static int lv(ServerPlayer p){return Math.max(1,((net.minecraftforge.common.capabilities.ICapabilityProvider)(Object)p).getCapability(PlayerLevelProvider.PLAYER_LEVEL).map(l->l.getLevel()).orElse(1));}
 static String[] list(String s){return s.split("[|]");}
 static final String[] base=list("Chiến binh|Pháp sư|Sát thủ|Cung thủ|Hỗ trợ|Triệu hồi sư"),
 jobs=list("Kiếm sĩ|Cuồng chiến|Kỵ sĩ|Hỏa pháp sư|Băng pháp sư|Không gian sư|Ảnh vệ|Độc sư|Song đao|Xạ thủ|Thợ săn|Ma cung|Mục sư|Nhạc sĩ|Kết giới sư|Tử linh sư|Khế ước sư|Tinh linh sư"),
 asc=list("Kiếm Thánh|Chiến Thần|Thánh Kỵ Sĩ|Viêm Đế|Băng Hoàng|Đại Hiền Giả|Ảnh Vương|Tai Ương|Tử Thần|Thần Tiễn|Thú Vương|Tinh Linh Xạ Thủ|Đại Thánh Sứ|Thiên Âm|Hộ Thần|Bất Tử Vương|Ma Thần|Tinh Linh Vương"),
 ult=list("Vạn Kiếm Quy|Huyết Nộ|Thánh Vực|Thiên Hỏa|Kỷ Băng Hà|Đảo Không|Vô Ảnh|Ôn Dịch|Tử Vũ|Xuyên Nhật|Bầy Đàn|Mưa Sao|Phúc Âm|Đại Hòa Tấu|Thành Đồng|Âm Binh|Hiến Tế|Bão Tố"),
 skills=list("Trọng Kích|Chém Xoáy|Kiếm Khí|Phá Giáp|Kiếm thuật|Lướt Gió|Phản Công|Liên Kích|Ảnh Trảm|Bất Khuất|Da Thép|Khiên Chắn|Khiêu Khích|Hộ Vệ|Kiên Định"+
 "|Hỏa Cầu|Lốc Lửa|Dung Nham|Tro Tàn|Nhiệt|Băng Tiễn|Sóng Lạnh|Sương Giá|Băng Giáp|Hàn Khí|Gió|Dịch Chuyển|Hố Đen|Lôi Đình|Không Linh"+
 "|Bóng Tối|Ẩn Thân|Ám Kích|Dạ Hành|Ảnh Bộ|Độc Châm|Khói Độc|Ăn Mòn|Độc Vũ|Độc Tâm|Song Kích|Lướt Dao|Cắt Gân|Đoạt Mệnh|Sát Ý"+
 "|Xuyên Giáp|Liên Xạ|Ưng Nhãn|Tất Sát|Tập Trung|Gọi Sói|Bẫy|Dấu Săn|Truy Kích|Hoang Dã|Ma Tiễn|Hỏa Tiễn|Thủy Tiễn|Lôi Tiễn|Ma Nhãn"+
 "|Ánh Sáng|Trị Thương|Thanh Tẩy|Thánh Quang|Từ Bi|Nhạc Khúc|Hành Khúc|Ru Ngủ|Chiến Ca|Nhịp Tim|Khiên|Bức Tường|Bảo Hộ|Phản Chấn|Bền Bỉ"+
 "|Gọi Hồn|Lời Nguyền|Bóng Ma|Hút Hồn|Âm Khí|Khế Ước|Hắc Hỏa|Đánh Đổi|Quỷ Trảo|Ma Tâm|Nước|Sét|Gió Lốc|Tinh Hỏa|Cộng Sinh"),
 secret=list("Long Kỵ Sĩ|Ma Kiếm Sĩ|Anh Hùng|Ma Vương|Thời Không Sư|Huyết Tộc|Thần Hộ Mệnh");
 static int job(ServerPlayer p){return n(p,"job")-1;}
 static String role(ServerPlayer p){return job(p)>=0?(n(p,"awake")>0?asc:jobs)[job(p)]:n(p,"base")>0?base[n(p,"base")-1]:"Tự do";}
 // The public profile follows the active Journey job. Pact's separate skill-tree
 // data is a read-only fallback, not migrated or overwritten.
 static String profileRole(ServerPlayer p){
  int journey=Isekai.val(p,"job");
  return journey>0&&journey<Rules.JOB.length?Rules.JOB[journey][Rules.tier(Isekai.val(p,"floor"))]:role(p);
 }
 static String profileRank(ServerPlayer p){return Rules.RANK[Rules.rank(Isekai.val(p,"floor"))];}

 static String preset(ServerPlayer p){return "s"+n(p,"page")+".";}
 static int rank(ServerPlayer p,int i){return n(p,preset(p)+i);}
 static int spare(ServerPlayer p){int a=Math.min(30,lv(p)/5+1);for(int i=0;i<15;i++)a-=rank(p,i);return a;}
 static int req(int i){return new int[]{10,25,50,75,10}[i%5];}
 static boolean ready(ServerPlayer p,int i){return n(p,"base")>0&&lv(p)>=req(i)&&(i%5==0||i%5==4||rank(p,i-1)>0)&&(i%5!=3||job(p)%3==i/5);}
 static int sid(ServerPlayer p,int i){return (n(p,"base")-1)*15+i;}
 static boolean idle(ServerPlayer p){return n(p,"fight")<=now()&&!runs.containsKey(id(p))&&!games.containsKey(id(p))&&Isekai.val(p,"inside")==0&&get(p,"return")==0&&p.f_20916_==0;}
 static final Map<UUID,Run> runs=new HashMap<>();
 static String team(ServerPlayer p,boolean guild){return db(p).root.m_128461_((guild?"g":"t")+id(p));}
 static String key(ServerPlayer p){var s=team(p,false);return s.isEmpty()?id(p).toString():s;}
 static CompoundTag group(ServerPlayer p,boolean guild){return Realm.child(db(p).root,"#"+team(p,guild));}
 static Map<String,List<ServerPlayer>> partyIndex;
 static List<ServerPlayer> mates(ServerPlayer p){var t=key(p);
  if(partyIndex!=null)return partyIndex.getOrDefault(t,List.of(p));
  return all().stream().filter(q->key(q).equals(t)).toList();}
 static void tell(ServerPlayer p,String s){for(var q:mates(p))say(q,s);}
 static int perk(ServerPlayer p,int i){return team(p,true).isEmpty()?0:group(p,true).m_128451_("b"+i);}
 static void xp6(ServerPlayer p,int amount,int size){Isekai.xp(p,amount*(100+5*Math.min(4,size-1)+3*perk(p,2))/100);}
 static boolean close(ServerPlayer p,ServerPlayer q){return near(p,q,32)&&free(q)&&runs.get(id(p))==runs.get(id(q));}
 static void credit(ServerPlayer p){set(p,"help",now()+8);}
 static void combat(ServerPlayer p){set(p,"fight",now()+10);}
 static final String[] elements=list("đòn|gió|khiên|lửa|băng|gió|tối|độc|dao|cung|cung|cung|sáng|nhạc|khiên|tối|lửa|nước");
 static final String[] pairs=list("lửa gió|nước sét|băng đòn|độc lửa|sáng khiên|tối dao|nhạc đòn|cung lửa|nước sáng|gió cung|khiên đòn|độc tối|sáng tối|băng lửa|gió dao|nhạc cung");
 static final String[] mix=list("Lốc lửa|Điện lan|Phá băng|Nổ độc|Thánh vực|Ám sát|Chiến ca|Mưa tên|Suối nguồn|Phong tiễn|Chấn động|Hắc độc|Nhật thực|Sốc nhiệt|Phong nhận|Dây ngân");
 record Hit(UUID u,String el,int time){}
 static final Map<UUID,Hit> last=new HashMap<>();
 static int combo(ServerPlayer p,LivingEntity target,String el){
  Hit a=last.put(id(target),new Hit(id(p),el,sec));
  if(a==null||a.time+3<sec||a.u.equals(id(p)))return -1;
  var q=find(a.u);if(q==null||!key(q).equals(key(p))||!close(p,q))return -1;
  for(int i=0;i<pairs.length;i++)if((pairs[i].equals(el+" "+a.el)||pairs[i].equals(a.el+" "+el))&&n(p,"mix"+i)<=now()&&n(q,"mix"+i)<=now()){
   set(p,"mix"+i,now()+12);set(q,"mix"+i,now()+12);tell(p,"§6✧ "+mix[i]);last.remove(id(target));return i;}
  return -1;
 }
 static List<Mob> targets(ServerPlayer p,int range){
  return p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),m->m instanceof Monster&&!m.m_19880_().contains("ally6")&&m.m_6084_()&&p.m_142582_(m)).stream().sorted(Comparator.comparingDouble(m->p.m_20280_(m))).limit(8).toList();
 }
 static void strike(ServerPlayer p,Mob m,float dmg){PactTreeEffects.hitWithSkill(()->m.m_6469_(p.m_269291_().m_269075_(p),dmg));}
 static void debuff(Mob m,String k,int t,int power){m.m_7292_(new MobEffectInstance(ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft",k)),t*20,power));}
 static void cast(ServerPlayer p,int i){cast(p,i,false);}
 static void cast(ServerPlayer p,int i,boolean release){cast(p,i,release,0);}
 static void cast(ServerPlayer p,int i,boolean release,int key){
  if(!free(p)||PactFlow.charging.containsKey(id(p)))return;
  boolean fin=i==15;int j=job(p);
  if(games.containsKey(id(p))||Isekai.val(p,"inside")!=0||i<0||n(p,"base")==0||i>15||(fin?(j<0||lv(p)<100):(i%5==4||rank(p,i)==0||!ready(p,i)))){PactWire.skillFailure(p,key,"Chưa học kỹ năng.");return;}
  int b=fin?j:sid(p,i)/5,k=fin?3:i%5,t=fin?8:PactSkillInfo.seconds(k),r=fin?4:rank(p,i),cost=fin?45:PactSkillInfo.mana(k);
  int normal=n(p,"cd"+i),cd=normal-now();
  if(cd>0&&b==12&&k==2&&PactTreeRemaining.earlyAllyCleanse(p,i,cost)){Isekai.bar(p,"✧ Đã thanh tẩy độc cho đồng đội");return;}
  if(cd>0&&!PactTreeCooldown.candidate(p,i,normal)){PactWire.skillFailure(p,key,"Hồi chiêu còn "+cd+" giây");return;}
  int range=PactSkillInfo.range(b);
  var mobs=PactTreeRange.targets(p,range,b,fin);var friends=mates(p).stream().filter(q->close(p,q)).toList();
  boolean recoveryEligible=PactTreeCooldown.exactTargets(p,i,b,fin,mobs);
  if(cd>0&&!recoveryEligible){PactWire.skillFailure(p,key,"Hồi chiêu còn "+cd+" giây");return;}
  var technique=recoveryEligible?PactTreeTechnique.prepare(p,b,fin,mobs):null;
  var payment=technique==null?null:technique.plan(cost);
  int manaDue=payment==null?cost:payment.paid();
  if(n(p,"mana")<manaDue){PactWire.skillFailure(p,key,"Thiếu mana");return;}
  boolean support=b==2||b>=12&&b<=14, dash=b==5&&k==1||b==1&&k==0||b==8&&k==1;
  if(mobs.isEmpty()&&!support&&!dash&&b!=6&&b!=10&&b!=15&&b!=16){PactWire.skillFailure(p,key,"Không có quái trong tầm.");return;}
  if(fin&&!release){PactFlow.charge(p);PactTreeCharge.begin(p,b,mobs);return;}
  boolean matchedCharge=fin&&PactTreeCharge.matchingRelease(p,b,mobs);
  boolean linked=!fin&&PactFlow.link(p,k);
  int next=now()+(fin?45:PactSkillInfo.cooldown(k))-(n(p,"hidden")==5?1:0);
  set(p,"cd"+i,next);if(b==6||b==15||b==16)set(p,"shade",1);inc(p,"mana",-manaDue);if(technique!=null)technique.pay(payment);combat(p);
  float power=PactSkillInfo.power(k,r)*(fin?2.5f:1)*(n(p,"awake")>0?1.2f:1)*(lv(p)>=300?1.25f:1);
  if(b==1)power*=2-p.m_21223_()/p.m_21233_();
  if(b==16&&k>=2&&p.m_21223_()>5){p.m_21153_(p.m_21223_()-4);power*=1.6f;}
  if(dash){var v=p.m_20154_();p.m_5997_(v.f_82479_*1.3,.32,v.f_82481_*1.3);p.f_19864_=true;}
  if(b==5&&k==1&&open(p)){
   var dir=p.m_20154_();
   int bx=p.m_146903_(),bz=p.m_146907_();
   for(int step=1;step<=5;step++){
    int x=(int)Math.floor(p.m_20185_()+dir.f_82479_*step),z=(int)Math.floor(p.m_20189_()+dir.f_82481_*step);
    if(!Retreat.safe(p.m_284548_(),x,p.m_146904_(),z))break;
    bx=x;bz=z;
   }
   if(bx!=p.m_146903_()||bz!=p.m_146907_())p.m_8999_(p.m_284548_(),bx+.5,p.m_146904_(),bz+.5,p.m_146908_(),0);
  }
  if(b==6)fx(p,"invisibility",t);
  if(b==1&&k==1)fx(p,"resistance",t);
  if(b==9&&k==2)fx(p,"night_vision",16);
  if(b==0&&k==2)power*=1.25f;
  if(b==8&&k==2)for(var m:mobs)debuff(m,"slowness",3,1);
  if(fin&&lv(p)>=300){fx(p,"regeneration",5);fx(p,"speed",8);say(p,"✦ Huyền thoại • "+ult[j]);}
  if(fin&&b==1)fx(p,"strength",8);
  if(fin&&b==2)for(var q:friends)PactFlow.heal(p,q,PactTreeEffects.allyHeal(p,q,6));
  if(fin&&b==6)fx(p,"speed",8);
  if(fin&&b==9)power*=1.5f;
  if(fin&&b==17)for(var m:mobs)debuff(m,"slowness",6,3);
  if(b==10||b==15||b==16){set(p,"pet",now()+t+6);set(p,"petType",b);}
  if(support)for(var q:friends){
   if(b==12){PactFlow.heal(p,q,PactTreeEffects.allyHeal(p,q,power*.6f));if(k==2)PactTreeRemaining.recordAllyCleanse(p,q,i,3+3*k-(n(p,"hidden")==5?1:0));}
   else {Isekai.fx(q,b==13?(k==1?"speed":"strength"):"resistance",t,fin?1:0);if(q!=p){set(q,"ward",now()+t);d(q).m_128359_("by",uuid(p));}}
  }
  if(b==12)for(var q:PactTreeRemaining.extendedHeal(p,friends,mates(p)))PactFlow.heal(p,q,power*.6f);
  String el=b==17?list("nước|sét|gió|lửa")[k]:b==11?list("cung|lửa|nước|sét")[k]:b==5&&k==3?"sét":elements[b];
  int c=combo(p,mobs.isEmpty()?p:mobs.get(0),el);
  if(linked){
   PactJourney.record(p,5);PactTreeAid.support(p,friends,b);
   say(p,"§e✦ "+PactFlow.bonus[b]);
  }
  if(c>=0||linked){
   var raid=runs.get(id(p));if(raid!=null)raid.battle.stats(p).combos++;
  }
  if(c==12)for(var ally:friends)PactFlow.heal(p,ally,PactTreeEffects.allyHeal(p,ally,4));
  if(c==13)power*=1.45f;
  if(c==14)for(var foe:mobs)debuff(foe,"weakness",4,1);
  if(c==15)for(var ally:friends)PactTreeAid.restore(p,ally,6);
  if(c==2)power*=1.5f;
  if(c==1)for(var m:mobs)debuff(m,"slowness",2,4);
  if(c==3)power*=1.35f;
  if(c==7)for(var m:mobs)m.m_20254_(3);
  if(c==9)for(var q:friends)fx(q,"speed",7);
  PactArt.play(p,b,k,fin,linked||c>=0,support?p.m_20182_():mobs.isEmpty()?null:mobs.get(0).m_20182_());
  if(c==4||c==8)for(var q:friends)PactFlow.heal(p,q,PactTreeEffects.allyHeal(p,q,8));
  if(c==5||c==6)for(var q:friends)fx(q,"strength",7);
  boolean siphoned=false,techniqueLanded=false;
  int cap=fin||c>=0?8:linked&&b==0?5:PactSkillInfo.targets(b,k);
  for(var m:mobs){
   if(cap--<=0)break;
   if(b==3||c==0||el.equals("lửa"))m.m_20254_(t);
   if(b==4||b==10&&k==1||c==10)PactTreeTechnique.debuff(technique,p,m,"slowness",t,b==4?5:2);
   if(b==7||c==11)PactTreeTechnique.debuff(technique,p,m,"poison",t,r-1);
   if(b==0&&k==3||b==15||b==13&&k==2)debuff(m,"weakness",t,1);
   if(b==2&&k>=2)m.m_6710_(p);
   if(b==5&&k==2)m.m_5997_((p.m_20185_()-m.m_20185_())*.15,.15,(p.m_20189_()-m.m_20189_())*.15);
   float mult=linked?PactFlow.impact(p,m,b):1;
   float before=m.m_21223_();
   strike(p,m,power*mult*(b==8&&m.m_21223_()<m.m_21233_()*.35?2:1)+(c>=0&&c!=2?6:0));
   if(m.m_21223_()<before){
    techniqueLanded=true;
    if(b==15&&k==3)PactAscent.siphon(p,2);
    if(linked&&!siphoned&&(b==1||b==16)){PactAscent.siphon(p,b==1?4:5);siphoned=true;}
   }
  }
  if(techniqueLanded&&technique!=null)technique.landed(cost);
  PactTreeCooldown.castDone(p,i,next,recoveryEligible&&techniqueLanded);
  if(fin)PactTreeCharge.landed(p,matchedCharge,techniqueLanded);
  Isekai.bar(p,fin?ult[j]:linked?"✦ "+PactFlow.bonus[b]:skills[sid(p,i)]+" • "+PactFlow.status(p));
 }
 static final String[] raidNames=list("Phế tích Lôi Thần|Lâu đài Huyết Nguyệt|Hang Hỏa Long|Rừng Linh Hồn|Thành phố dưới biển|Đền Thời Gian|Thiên Giới Sụp Đổ|Ma Vương Thành|Thủ Mây Đào|Phân thân|Thủ lĩnh bang");
 static final int[] levels={20,40,60,80,100,120,150,200,1,150,20};
 static final String[] types=list("vindicator|wither_skeleton|blaze|husk|drowned|stray|evoker|wither_skeleton|vindicator|husk|piglin_brute");
 static final String[] pillars=list("Trụ lôi|Quan tài|Trứng rồng|Ảo ảnh|Van khí|Đồng hồ|Cổng trời|Kết giới");
 static final boolean[] built6=new boolean[4];
 static final Run[] rooms=new Run[4];
 static class Run {
  final PactBattle battle=new PactBattle();
  boolean rescued;
  int slot,x,type,diff,end,start,phase,mark,until,gate=100,shield,trap,turret,guard,cycle,breath=24;
  UUID victim;
  final Set<UUID> team=new LinkedHashSet<>(),active=new HashSet<>(),dark=new HashSet<>();
  final List<Mob> foes=new ArrayList<>(),nodes=new ArrayList<>();
  Mob boss;
  Run(int i,int a,int b){slot=i;x=1736+32*i;type=a;diff=b;start=sec+(a==8?45:15);end=start+600;}
  List<ServerPlayer> players(){return team.stream().map(Star::find).filter(Objects::nonNull).toList();}
  void msg(String s){for(var p:players())say(p,s);}
  boolean build(ServerPlayer p,ServerLevel l){
   l.m_6325_(x>>4,0);
   if(!built6[slot]){
    for(int i=-7;i<=7;i++)for(int k=1;k<=15;k++)if(!l.m_46859_(new BlockPos(x+i,149,k))&&!l.m_8055_(new BlockPos(x+i,149,k)).m_60713_(Island.block("stone_bricks").m_60734_()))return false;
    fill(p,x-7,149,1,x+7,149,15,"stone_bricks");
    for(int i:new int[]{-7,7}){
     fill(p,x+i,150,1,x+i,155,15,"deepslate_tiles");
     fill(p,x-7,150,8+i,x+7,155,8+i,"deepslate_tiles");}
    fill(p,x-7,156,1,x+7,156,15,"tinted_glass");
    for(int i:new int[]{-4,4})for(int k:new int[]{4,12})fill(p,x+i,155,k,x+i,155,k,"sea_lantern");
    built6[slot]=true;
   }
   return Retreat.safe(l,x,150,12);
  }
  void enter(ServerPlayer p){
   cancel(id(p));put(p,"rx",p.m_146903_());put(p,"ry",p.m_146904_());put(p,"rz",p.m_146907_());put(p,"return",1);
   p.m_8999_(Isekai.tower(srv),x+.5,150,12.5,180,0);
   if(p.m_284548_()!=Isekai.tower(srv)){put(p,"return",0);return;}
   PactFlow.reset(id(p));set(p,"rescue61",0);set(p,"score",0);runs.put(id(p),this);team.add(id(p));msg(raidNames[type]+" • "+(start-sec)+"s • /khue roi");
  }
  Mob enemy(String species,String title,int hp,int dx,int z){
   var p=players().get(0);Mob m=spawn(p.m_284548_(),x+dx,150,z,species,title,Math.min(1000,hp),p);
   if(m!=null){foes.add(m);m.m_19880_().add("pact6");var a=m.m_21051_(Attributes.f_22281_);if(a!=null)a.m_22100_((3+type/2+diff*2)*(1+.1*team.size()));}
   return m;
  }
  void node(int i){
   Mob m=enemy("silverfish",pillars[type],8+diff*4,i%2==0?-4:4,i<2?4:12);
   if(m!=null){m.m_21557_(true);m.m_20340_(true);nodes.add(m);}
  }
  void summon(){
   boss=enemy(types[type],raidNames[type],(65+type*18)*(diff+1)*(2+team.size())/3,0,4);
   if(boss==null){finish(false);return;}
   if(type==9){var p=players().get(0);boss.m_6593_(Component.m_237113_("Ảnh • "+name(p)));debuff(boss,job(p)<3?"strength":"speed",120,1);}
   phase=2;msg("Đánh bại "+raidNames[type]+"!");
   if(type==3)for(int i:new int[]{-4,4})enemy("husk",raidNames[type],22,i,5);
  }
  void finish(boolean win){
   if(rooms[slot]!=this)return;
   rooms[slot]=null;PactField.clear(this);
   for(var m:foes)remove(m);
   var roster=players();boolean tank=false,heal=false,dps=false;
   for(var q:roster)if(active.contains(id(q))){if(job(q)==2||job(q)==14)tank=true;else if(job(q)==12||job(q)==13)heal=true;else dps=true;}
   battle.report(this,roster,win);
   if(win)PactField.raid(this,roster);
   for(var q:roster){
    PactFlow.reset(id(q));runs.remove(id(q));
    if(win&&active.contains(id(q))){
     int reward=(100+type*25)*(diff+1)*(tank&&heal&&dps?105:100)/100;
     Realm.credit(q,reward);xp6(q,reward,active.size());prize(q,3+diff,raidNames[type]+" +"+reward+" xu");
     if(type<8){add(q,"raid",1);inc(q,"r"+type,1);}
     PactJourney.record(q,3);
     if(type==9)set(q,"mirror",1);
     if(type==8){inc(q,"def",1);PactJourney.badge(q,11);prize(q,Math.min(8,n(q,"score")/40),"Đóng góp");}
     if(type==10&&!team(q,true).isEmpty())fund(q,20);
     delay(q,"six",90);
    }else say(q,win?"Chưa đủ đóng góp":"Thử thách kết thúc.");
    home(q);
   }
   team.forEach(runs::remove);
  }
  void hit(ServerPlayer p,int points){if(!free(p))return;active.add(id(p));inc(p,"score",points);}
  void tick(){
   for(var u:new ArrayList<>(team)){
    var p=find(u);
    if(p==null||!p.m_6084_()||p.m_284548_()!=Isekai.tower(srv)||Math.abs(p.m_20185_()-x)>9||Math.abs(p.m_20189_()-8)>9){team.remove(u);runs.remove(u);if(p!=null)home(p);}
   }
   if(team.isEmpty()||sec>end){finish(false);return;}
   if(sec<start)return;
   int t=sec-start;
   var ps=players();
   foes.removeIf(m->!m.m_6084_());nodes.removeIf(m->!m.m_6084_());
   if(type==8){
    if(foes.isEmpty()){
     if(phase==5){finish(true);return;}
     phase++;if(phase==2&&ps.stream().anyMatch(q->PactField.mission(q)>=0&&PactField.mission(q)%10==0))PactField.prisoner(this,ps.get(0));msg("Đợt "+phase+"/5 • Bảo vệ cổng Z13");
     int count=phase==5?1:phase==4?2:3+team.size()/2;
     for(int i=0;i<count;i++)enemy(list("husk|skeleton|ravager|vindicator|wither_skeleton")[phase-1],"Đợt "+phase,(phase==5?180:12*phase)+team.size()*4,i*2-5,4);
     if(phase==2)enemy("witch","Pháp sư",24,1,6);
     if(foes.isEmpty()){finish(false);return;}
    }
    for(var m:foes){
     if(m.m_20189_()>11){if(trap>0){trap--;m.m_21153_(Math.max(1,m.m_21223_()-15));m.m_6034_(x,150,4);}
      else if(shield>0)shield--;else gate-=phase;}
    }
    if(gate<=0){finish(false);return;}
    if(t%2==0&&(turret+guard)>0)strike(ps.get(0),foes.get(0),turret*2+guard);
    for(var p:ps)Isekai.bar(p,"Cổng "+gate+"% • Đợt "+phase+"/5 • "+foes.size()+" địch");return;
   }
   if(phase==0){
    phase=1;
    if(type==7){for(int i=0;i<4;i++)node(i);enemy("husk","Vệ binh",35,0,4);msg("Phá bốn trụ kết giới!");return;}
    if(type==0||type==1||type==2||type==4){node(0);node(1);msg("Phá "+pillars[type]);}
    summon();return;
   }
   if(phase==1){if(nodes.isEmpty())summon();else if(t%12==0&&foes.size()<7)enemy("husk","Vệ binh",28,0,6);return;}
   if(boss.m_21223_()<=0){finish(true);return;}
   if(!boss.m_6084_()){finish(false);return;}
   float hp=boss.m_21223_()/boss.m_21233_();
   if(type==7&&hp<.6&&phase==2){
    phase=3;until=sec+12;msg("Bóng tối! Giữ cổng X+"+ (x+3)+" trong 3 giây");
    for(int i=1;i<ps.size();i+=2){var q=ps.get(i);dark.add(id(q));fx(q,"blindness",12);q.m_8999_(q.m_284548_(),x-5,150,8,0,0);}
   }
   if(type==7&&phase==3){
    if(ps.stream().anyMatch(q->!dark.contains(id(q))&&q.m_20185_()>x+3))cycle++;else cycle=0;
    if(cycle>=3){dark.clear();phase=4;for(var q:ps)Isekai.cmd(q,"effect clear @s blindness");}
    else if(sec>=until){finish(false);return;}
   }
   if(type==7&&phase==4&&hp<=.15){phase=5;end=Math.min(end,sec+60);msg("Cuồng nộ • 60 giây!");fxBoss();}
   battle.step(this,ps,hp);
   if(type==0&&nodes.isEmpty())boss.m_7292_(new MobEffectInstance(ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft:weakness")),40,1));
   if(type==1&&!nodes.isEmpty())boss.m_5634_(4);
   if(type==2&&!nodes.isEmpty()&&t%8==0&&foes.size()<7)enemy("magma_cube","Rồng non",12,2,6);
   if(type==4&&--breath<=0){finish(false);return;}
   if(type==4&&nodes.isEmpty()){breath=24;node(rand(4));}
   if(type==6&&t%10==0){
    boolean ok=ps.stream().anyMatch(q->q.m_20185_()<x-2)&&ps.stream().anyMatch(q->q.m_20185_()>x+2);
    if(ps.size()==1)ok=Math.abs(ps.get(0).m_20185_()-x)>2;
    if(!ok)boss.m_5634_(20);msg("Giữ hai cánh X±3, solo giữ một cánh!");
   }
   if(t%8==1){
    var q=ps.get(rand(ps.size()));victim=id(q);mark=rand(2);
    if(type==5)msg("Ghi nhớ "+(mark==0?"trái":"phải")+" rồi chạy sang cánh đối diện theo X!");
    if(type==0||type==2||type==7)msg("Tản ra khỏi "+name(q)+" trong 3s!");
   }
   for(var p:ps){
    if(t%8==4){
     if(type==5&&(mark==0?p.m_20185_()<x:p.m_20185_()>x))hurt(p,6);
     if((type==7||type==2||type==0&&!nodes.isEmpty())&&victim!=null&&find(victim)!=null&&near(p,find(victim),3)){
      if(type==2)p.m_20254_(3);hurt(p,4+diff*2);}
    }
    if(battle.zone==null&&!PactFlow.charging.containsKey(id(p)))Isekai.bar(p,"◆ "+phase+" • "+raidNames[type]+" "+(int)(100*hp)+"% • "+(end-sec)+"s"+(type==4?" O₂ "+breath:""));
   }
  }
  void hurt(ServerPlayer p,int a){p.m_6469_(p.m_269291_().m_269425_(),a);}
  void fxBoss(){debuff(boss,"strength",60,1);}
 }
 static void enter6(ServerPlayer p,int a,int b){
  if(a<0||a>10||b<0||b>3||!open(p)||!idle(p)||!p.m_20096_()||p.m_20160_()||p.m_20159_()||cool(p,"six")||lv(p)<levels[a]||get(p,"return")!=0){say(p,"Kiểm tra cấp, hồi Raid 90s và đứng trên mặt đất thế giới chính.");return;}
  if(a==9&&!trial(p)||a==10&&team(p,true).isEmpty()){say(p,"Kiểm tra điều kiện thức tỉnh hoặc bang hội.");return;}
  int empty=-1;
  for(int i=0;i<4;i++){
   Run r=rooms[i];if(r==null){if(empty<0)empty=i;continue;}
   if(r.type==a&&r.diff==b&&a!=9&&sec<r.start&&r.team.size()<(a==8?10:6)&&!r.players().isEmpty()){
    var q=r.players().get(0);
    if(a==8||(a==10?team(q,true).equals(team(p,true)):key(q).equals(key(p)))){r.enter(p);return;}
   }
  }
  if(empty<0){say(p,"Hết phòng");return;}if(a==8)for(var current:rooms)if(current!=null&&current.type==8){say(p,"Mây Đào đang giao chiến.");return;}
  var r=new Run(empty,a,b);var l=Isekai.tower(srv);
  if(l!=null&&r.build(p,l)){rooms[empty]=r;r.enter(p);if(a==8)announce("Thủ Mây Đào • /khue raid 9 "+(b+1)+" • 45s • mua /khue thuong 1–5");}else say(p,"Phòng chưa sẵn sàng");
 }
 static String uuid(ServerPlayer p){return id(p).toString();}
 static boolean leader(ServerPlayer p,boolean g){return uuid(p).equals(group(p,g).m_128461_("lead"));}
 static String[] members(CompoundTag a){String s=a.m_128461_("members");return s.isEmpty()?new String[0]:s.split(",");}
 static void social(ServerPlayer p,String op,ServerPlayer q,boolean g,String label){
  if(!idle(p)||games.containsKey(id(p)))return;
  String prefix=g?"g":"t",k=prefix+uuid(p),s=team(p,g);
  var w=world(p);var a=group(p,g);
  if(op.equals("tao")&&s.isEmpty()){
   if(g&&!label.matches("[a-zA-Z0-9_]{2,16}")){say(p,"/khue bang tao TenBang");return;}
   w.m_128359_(k,UUID.randomUUID().toString());a=group(p,g);
   a.m_128359_("name",g?label:name(p));a.m_128359_("lead",uuid(p));a.m_128359_("members",uuid(p));say(p,"Đã lập "+label);return;
  }
  if(op.equals("nhan")&&s.isEmpty()&&n(p,prefix+"until")>now()){
   String invite=d(p).m_128461_(prefix+"invite");a=Realm.child(w,"#"+invite);
   if(members(a).length>=(g?32:6)||members(a).length==0||!a.m_128461_("lead").equals(d(p).m_128461_(prefix+"from")))return;
   w.m_128359_(k,invite);a.m_128359_("members",a.m_128461_("members")+","+uuid(p));set(p,prefix+"until",0);say(p,"Đã gia nhập "+a.m_128461_("name"));return;
  }
  if(op.equals("huy"))set(p,prefix+"until",0);
  if(s.isEmpty())return;
  if(op.equals("roi")){
   var ids=new ArrayList<>(Arrays.asList(members(a)));ids.remove(uuid(p));
   if(leader(p,g)&&!ids.isEmpty())a.m_128359_("lead",ids.get(0));
   if(ids.isEmpty()&&g&&stored(a)>0){say(p,"Rút hết đồ trước.");return;}
   a.m_128359_("members",String.join(",",ids));w.m_128473_(k);if(ids.isEmpty())w.m_128473_("#"+s);say(p,"Đã rời.");return;
  }
  if(!leader(p,g)||q==null||q==p)return;
  if(op.equals("moi")&&team(q,g).isEmpty()){
   d(q).m_128359_(prefix+"invite",s);d(q).m_128359_(prefix+"from",uuid(p));set(q,prefix+"until",now()+60);
   say(q,name(p)+" mời bạn • /khue "+(g?"bang":"doi")+" nhan hoặc huy");say(p,"Đã mời "+name(q));}
  if(op.equals("quyen")&&g&&team(q,true).equals(s)){a.m_128379_("access"+uuid(q),!a.m_128471_("access"+uuid(q)));say(p,"Quyền rút "+name(q)+" "+a.m_128471_("access"+uuid(q)));}
  if(op.equals("trao")&&team(q,g).equals(s))a.m_128359_("lead",uuid(q));
 }
 static final String[] buildings=list("Đại sảnh|Lò rèn|Thư viện|Bếp|Vườn thuốc|Chuồng thú|Kho bạc|Cổng");
 static void fund(ServerPlayer p,int v){
  var a=group(p,true);world(p);String k="plus"+uuid(p);
  for(String key:new String[]{"fund",k,"total"})a.m_128405_(key,a.m_128451_(key)+v);
 }
 static void guild(ServerPlayer p,String op,int i){
  if(team(p,true).isEmpty())return;
  var a=group(p,true);world(p);int money=a.m_128451_("fund");
  if(op.equals("gop")&&i>0&&i<=500&&spend(p,i))fund(p,i);
  if(op.equals("bieu"))a.m_128359_("icon",leader(p,true)?list("✦|☀|❄|♜")[Math.floorMod(i,4)]:a.m_128461_("icon"));
  if(op.equals("xay")&&leader(p,true)&&i>=0&&i<8){
   int l=perk(p,i),price=10*(l+1);
   if(l>=3||money<price||i>0&&l>=perk(p,0)){say(p,"Cần "+price+" ★ và Đại sảnh cao hơn.");return;}
   a.m_128405_("fund",money-price);a.m_128405_("b"+i,l+1);say(p,buildings[i]+" +1");
  }
  if(op.equals("tuan")){
   int w=now()/604800;
   if(a.m_128451_("week")!=w){a.m_128405_("week",w);a.m_128405_("kills",0);}
   if(a.m_128451_("kills")>=100&&n(p,"weekly")!=w&&a.m_128451_("w"+uuid(p))==w){prize(p,10,"Tuần");set(p,"weekly",w);}
   say(p,"Tuần • "+a.m_128451_("kills")+"/100");
  }
  if(op.equals("nha")&&leader(p,true)&&Retreat.here(p)){a.m_128405_("homeX",p.m_146903_());a.m_128405_("homeY",p.m_146904_());a.m_128405_("homeZ",p.m_146907_());say(p,"Đã đặt nhà hội.");}
  if(op.equals("ve")&&Retreat.here(p)&&idle(p)&&perk(p,7)>0&&a.m_128441_("homeY")){
   int x=a.m_128451_("homeX"),y=a.m_128451_("homeY"),z=a.m_128451_("homeZ");
   if(Retreat.safe(p.m_284548_(),x,y,z))p.m_8999_(p.m_284548_(),x+.5,y,z+.5,0,0);}
  if(op.equals("su")&&i>=0&&i<8&&perk(p,i)>0&&idle(p)&&n(p,"use"+i)<now()){
   if(i==3){fx(p,"saturation",5);fx(p,"strength",60);}
   if(i==4)Isekai.cmd(p,"give @s minecraft:nether_wart "+perk(p,i));
   if(i==5)add(p,"bond",perk(p,i));
   if(i==7&&open(p))Island.travel(p);
   set(p,"use"+i,now()+300);
  }
  if(op.equals("bangdiem"))Arrays.stream(members(a)).sorted(Comparator.comparingInt((String u)->-a.m_128451_("plus"+u))).forEach(u->say(p,db(p).root.m_128461_("user"+u)+" "+a.m_128451_("plus"+u)));
 }
 static final String[] quests=list("Giải cứu làng cổ|Tiêu diệt Hỏa Long|Săn boss|Hộ tống thương nhân|Thu thập quặng|Điều tra dấu tích|Sống sót thủ thành|Khám phá dungeon|Tìm cổ vật|Raid bất tử");
 static final int[] goals={1,1,2,1,18,3,1,1,3,1};
 static int missionReward(int i){return (i%10==3?350:600)*(1+i/10);}
 static void accept(ServerPlayer p,int i){
  if(i<0||i>=30)return;
  var party=mates(p);int k=i%10,min=k==0?4:k==1?3:2,max=k==3?4:k==1?5:6;
  if(party.size()<min||party.size()>max||!leader(p,false)){say(p,"Đội trưởng • cần "+min+"–"+max+" người");return;}
  for(var q:party)if(n(q,"due")>now()||!close(p,q)){say(p,"Tập hợp đội, hoàn thành hoặc hủy nhiệm vụ cũ.");return;}
  int code=rand(100000000)+1;
  for(var q:party){set(q,"ix",q.m_146903_());set(q,"iz",q.m_146907_());set(q,"mission",i+1);set(q,"ticket",code);set(q,"progress",0);set(q,"mine",0);set(q,"due",now()+60*(k==3?15:k==1?20:30));PactField.begin(q,i);}
 }
 static void quest(ServerPlayer p,int k,int v){
  int i=n(p,"mission")-1;if(i<0||n(p,"due")<=now()||i%10!=k)return;
  int need=goals[k]*(1+i/10);set(p,"mine",1);
  for(var q:mates(p))if(n(q,"ticket")==n(p,"ticket")&&n(q,"due")>now()&&close(p,q)&&(runs.get(id(p))==null||n(q,"raidPart")==1)){
   int count=inc(q,"progress",v);
   if(count>=need&&n(q,"mine")>0){
    set(q,"due",0);inc(q,"done",1);PactJourney.record(q,4);Realm.credit(q,missionReward(i));prize(q,5+i/10,PactField.title(i));
    if(k==0||k==1)Isekai.cmd(q,"give @s minecraft:chest{BlockEntityTag:{LootTable:\"minecraft:chests/"+(k==0?"end_city_treasure":"simple_dungeon")+"\"}}");
   }
  }
 }
 static boolean trial(ServerPlayer p){return job(p)>=0&&lv(p)>=150&&n(p,"hunt")>=100&&n(p,"duel")>0&&n(p,"soul")>=3;}
 static boolean hidden(ServerPlayer p,int i){return switch(i){
 case 1->n(p,"r2")>=3;case 2->n(p,"blade")>=20&&n(p,"shade")>0;case 3->n(p,"done")>=5;
 case 4->n(p,"r7")>0;case 5->n(p,"r5")>=3;case 6->n(p,"r1")>=3;case 7->n(p,"def")>=3;default->false;};}
 static int stored(CompoundTag a){int c=0;for(int i=1;i<=54;i++)if(a.m_128441_("slot"+i))c++;return c;}
 static boolean locked(ItemStack x){return Dawn.read(x,"Lock")!=0;}
 static boolean store(CompoundTag a,ItemStack x,int cap){
  if(x.m_41619_()||locked(x)||x.m_41720_() instanceof BlockItem bi&&bi.m_40614_() instanceof net.minecraft.world.level.block.ShulkerBoxBlock)return false;
  var t=x.m_41739_(new CompoundTag());if(t.toString().length()>24000)return false;
  for(int i=1;i<=cap;i++)if(!a.m_128441_("slot"+i)){a.m_128365_("slot"+i,t);x.m_41764_(0);return true;}return false;
 }
 static void bag(ServerPlayer p,String op,int i,String arg){
  boolean guild=op.equals("kho");if(guild&&team(p,true).isEmpty()||!idle(p)||deals.containsKey(id(p)))return;
  var w=world(p);var a=guild?group(p,true):Realm.child(w,op+uuid(p));var x=p.m_21205_();
  int cap=guild?9+15*perk(p,6):op.equals("thu")?9:27;
  if(op.equals("gui")){
   String u=w.m_128461_("id"+arg.toLowerCase(Locale.ROOT));if(!u.isEmpty()&&store(Realm.child(w,"thu"+u),x,9))say(p,"Đã gửi thư.");return;}
  String log="";
  if(guild&&i>0&&!leader(p,true)&&!a.m_128471_("access"+uuid(p))){say(p,"Cần quyền rút kho.");return;}
  if(i==0&&!x.m_41619_()){log="+ "+x.m_41786_().getString();if(!store(a,x,cap))return;}
  else if(i>0&&i<=cap&&a.m_128441_("slot"+i)&&x.m_41619_()){
   var y=ItemStack.m_41712_(a.m_128469_("slot"+i));if(y.m_41619_())return;
   a.m_128473_("slot"+i);p.m_21008_(InteractionHand.MAIN_HAND,y);log="- "+y.m_41786_().getString();}
  else{
   for(int j=1;j<=cap;j++)if(a.m_128441_("slot"+j))say(p,j+" "+ItemStack.m_41712_(a.m_128469_("slot"+j)).m_41786_().getString());
   say(p,stored(a)+"/"+cap+" • "+a.m_128461_("log"));return;}
  if(guild){String s=name(p)+" "+log+" • "+a.m_128461_("log");a.m_128359_("log",s.substring(0,Math.min(400,s.length())));}
  say(p,log);
 }
 static void gear6(ServerPlayer p,int i,boolean save){
  if(!idle(p)||i<1||i>3||deals.containsKey(id(p)))return;
  if(save){PactKit.save(p,i);say(p,"Đã lưu bộ "+i);return;}
  var inv=p.m_150109_();
  for(int k=36;k<40;k++){
   int j=PactKit.locate(p,i,k);
   if(j<0||j==k)continue;
   var x=inv.m_8020_(k);
   if(x.m_41783_()!=null&&x.m_41783_().toString().contains("binding_curse"))continue;
   inv.m_6836_(k,inv.m_8020_(j));inv.m_6836_(j,x);
  }
 }
 static final String[] minis=list("Đua thú|Trốn tìm|Câu cá|Parkour|Đấu tay đôi|Bắn cung|Sàn biến mất|Ma sói|Kho báu|Đầu bếp");
 static final Map<UUID,Game> games=new HashMap<>();
 static class Game {
  PactMatch match;
  ServerLevel arena;int k,start,x,y,z,limit,turn;UUID wolf;Set<UUID> ids=new LinkedHashSet<>();
  Map<UUID,Integer> points=new HashMap<>();Map<UUID,UUID> votes=new HashMap<>();Set<Long> gone=new HashSet<>();
  Game(ServerPlayer p,int i){arena=p.m_284548_();k=i;start=sec+15;x=p.m_146903_();z=p.m_146907_();y=p.m_146904_();limit=start+120;}
  void msg(String s){for(var u:ids)if(find(u)!=null)say(find(u),s);}
  int score(ServerPlayer p){return points.getOrDefault(id(p),0);}
  void add(ServerPlayer p,int a){if(sec>=start&&ids.contains(id(p))){points.merge(id(p),a,Integer::sum);Isekai.bar(p,minis[k]+" • "+score(p));}}
  void drop(UUID u){
   ids.remove(u);games.remove(u,this);votes.remove(u);votes.values().removeIf(u::equals);
   if(match!=null&&u.equals(match.hunt))match.hunt=null;
  }
  boolean settled(){
   if(ids.isEmpty()){end(null);return true;}
   if(PactRules.lostRole(k,wolf,ids)){msg(k==1?"Người tìm đã rời trận.":"Sói đã rời trận.");end(null);return true;}
   if(k==6&&wolf!=null&&ids.size()==1){end(ids.iterator().next());return true;}
   return false;
  }
  void leave(UUID u){drop(u);settled();}
  void end(UUID u){
   if(match!=null)match.close();
   if(u!=null&&find(u)!=null){msg("Thắng • "+name(find(u)));if(k==4)set(find(u),"duel",1);}
   for(var a:ids)games.remove(a);ids.clear();
  }
  void tick(){
   for(var u:new ArrayList<>(ids)){var p=find(u);if(p==null||!p.m_6084_()||p.m_284548_()!=arena||Math.abs(p.m_20185_()-x)>96||Math.abs(p.m_20189_()-z)>96){drop(u);}}
   if(settled()||sec<start)return;
   if(sec==start){
    if(ids.size()<(k==7?3:k==8?4:2)){msg("Thiếu người");end(null);return;}
    wolf=new ArrayList<>(ids).get(rand(ids.size()));
    msg(minis[k]+" • "+list("Cưỡi thú qua 4 mốc cách tâm 15 ô|Người tìm chạm bạn bằng đòn tay|Câu cá trong 120s|Leo cao 10 ô qua 4 mốc|Chạm đối phương 10 lần|Bắn quái đang di chuyển|Đổi ô sau mỗi giây|/khue vote Tên • 30s mỗi vòng|Hai đội đua tìm mốc|Chế tạo bánh mì, bánh ngọt, bánh quy")[k]);
    if(k==1)msg("Người tìm "+name(find(wolf)));
    if(k==7)for(var a:ids)say(find(a),a.equals(wolf)?"Bạn là sói":"Bạn là dân làng");
    if(k==4)limit=start+60;if(match!=null)match.setup();
   }
   if(match!=null)match.step();
   if(ids.size()==1){end(k==6?ids.iterator().next():null);return;}

   if(k==7&&sec>start&&(sec-start)%30==0){
    if(match!=null&&match.hunt!=null&&ids.contains(match.hunt)){
     msg("Sói cắn "+name(find(match.hunt)));drop(match.hunt);
    }
    var out=PactRules.winner(ids,votes);
    if(out==null&&!votes.isEmpty())msg("Hòa phiếu • không loại ai");
    votes.clear();
    if(out!=null){msg("Loại "+name(find(out)));if(out.equals(wolf)){msg("Dân làng thắng");end(null);return;}drop(out);}
    if(ids.size()<=2||sec>=limit){end(wolf);return;}
   }
   int j=0;int[] teams={0,0};
   for(var u:new ArrayList<>(ids)){
    var p=find(u);int i=score(p);teams[j%2]+=i;
    if(match!=null){match.player(p);if(match.closed)return;}
    if(k==0||match==null&&(k==3||k==8)){
     int radius=match==null?15:12;int dx=x+new int[]{radius,0,-radius,0}[i%4],dz=z+new int[]{0,radius,0,-radius}[i%4],dy=y+(k==3?(i+1)*2:0);
     Isekai.bar(p,(k==8?"Đội "+(j%2+1)+" • ":"")+"Mốc "+dx+" "+dy+" "+dz);
     if(Math.abs(p.m_20185_()-dx)<3&&Math.abs(p.m_20189_()-dz)<3&&(k!=0||p.m_20159_())&&(k!=3||p.m_146904_()>=dy)){
      add(p,1);if(i>=3&&k!=8){end(u);return;}}
    }
    if(k==6&&match==null&&!gone.add(p.m_20183_().m_121878_())){msg(name(p)+" bị loại");drop(u);}
    j++;
   }
   if(settled())return;
   if(sec>=limit){
    if(k==8){if(match!=null)teams=match.score;msg("Điểm hai đội "+teams[0]+" / "+teams[1]);end(null);return;}
    if(k==1){msg("Người trốn thắng");end(null);return;}
    int best=ids.stream().mapToInt(a->points.getOrDefault(a,0)).max().orElse(0);
    var top=ids.stream().filter(a->points.getOrDefault(a,0)==best).toList();
    if(top.size()!=1)msg("Hòa");end(top.size()==1?top.get(0):null);
   }
  }
 }
 static void joinGame(ServerPlayer p,int k){
  if(k<0||k>=10||games.containsKey(id(p))||!idle(p)||!(open(p)||Retreat.here(p)))return;
  Game g=null;for(var q:mates(p))if(games.containsKey(id(q))&&near(p,q,12)){g=games.get(id(q));break;}
  if(g==null){
   g=new Game(p,k);
   if(PactMatch.onCourt(p,k)){
    if(PactPark.play.putIfAbsent(k,g)!=null){say(p,"Sân đang bận.");return;}
    g.x=PactPark.cx(k);g.z=16;g.y=PactPark.Y+1;g.match=new PactMatch(g);
   }
  }
  if(g.k!=k||sec>=g.start||k==4&&g.ids.size()>=2)return;
  games.put(id(p),g);g.ids.add(id(p));tell(p,name(p)+" tham gia "+minis[k]+" • /khue choi "+(k+1)+" • "+(g.start-sec)+"s");
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void fish6(ItemFishedEvent e){if(e.getEntity() instanceof ServerPlayer p){
  if(open(p)&&!e.getDrops().isEmpty())PactJourney.record(p,1);
  var g=games.get(id(p));if(g!=null&&g.k==2)for(var x:e.getDrops())g.add(p,x.m_41720_() instanceof EnchantedBookItem?5:x.m_41720_() instanceof FishingRodItem?3:1);}}
 @SubscribeEvent public static void cook(PlayerEvent.ItemCraftedEvent e){if(e.getEntity() instanceof ServerPlayer p){
  var g=games.get(id(p));if(g!=null&&g.k==9){String s=ForgeRegistries.ITEMS.getKey(e.getCrafting().m_41720_()).m_135815_();if(g.match!=null){
   if(s.equals(list("bread|cookie|cake")[g.score(p)%3])){g.add(p,1);if(g.score(p)==3)g.end(id(p));}
   return;
  }g.add(p,s.equals("cake")?10:s.equals("bread")||s.equals("cookie")?1:0);}}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void spar(AttackEntityEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof ServerPlayer q))return;
  var g=games.get(id(p));if(g==null||g.k!=4&&g.k!=1)return;
  e.setCanceled(true);
  if(games.get(id(q))!=g||sec<g.start||!near(p,q,3)||!p.m_142582_(q)||n(p,"touch")>=now()||p==q)return;
  set(p,"touch",now());
  if(g.k==4){g.add(p,1);if(g.score(p)>=10)g.end(id(p));}
  else if(id(p).equals(g.wolf)&&(g.match==null||sec-g.start>=10)){
   g.ids.remove(id(q));games.remove(id(q));if(g.ids.size()==1)g.end(g.wolf);
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void duel(LivingAttackEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  Game match=games.get(id(p));
  if(match!=null&&match.k==4&&e.getSource().m_7639_() instanceof ServerPlayer){e.setCanceled(true);return;}
  if(!(e.getSource().m_7639_() instanceof ServerPlayer q)||p==q)return;
  var g=games.get(id(p));if(g==null||games.get(id(q))!=g||g.k!=1)return;
  e.setCanceled(true);
  if(sec<g.start||!near(p,q,4)||n(q,"touch")>=now())return;
  set(q,"touch",now());
  if(g.k==1&&g.match!=null&&sec<g.start+10)return;

  if(g.k==1&&id(q).equals(g.wolf)&&e.getSource().m_7640_()==q){g.ids.remove(id(p));games.remove(id(p));if(g.ids.size()==1)g.end(g.wolf);}
 }
 @SubscribeEvent public static void pickup(EntityItemPickupEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&n(p,"auto")==1&&idle(p)){
   var x=e.getItem().m_32055_();
   if(!x.m_41619_()&&ForgeRegistries.ITEMS.getKey(x.m_41720_()).toString().equals(d(p).m_128461_("filter"))&&store(Realm.child(world(p),"tui"+uuid(p)),x,27)){e.getItem().m_146870_();e.setCanceled(true);}
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void ore(BlockEvent.BreakEvent e){
  if(e.getPlayer() instanceof ServerPlayer p&&e.getState().m_204336_(net.minecraftforge.common.Tags.Blocks.ORES)&&open(p)){
   PactField.ore(p,ForgeRegistries.BLOCKS.getKey(e.getState().m_60734_()).toString());
   PactJourney.record(p,2);
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGH) public static void hit(LivingHurtEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   var r=runs.get(id(p));
   if(e.getSource().m_7639_() instanceof Mob m){
    if(n(p,"base")>0){combat(p);e.setAmount(e.getAmount()*(1-.03f*rank(p,14)-(n(p,"hidden")==7?.1f:0)));}
    if(r!=null&&r.foes.contains(m))r.hit(p,1);if(n(p,"ward")>=now())for(var q:mates(p))if(uuid(q).equals(d(p).m_128461_("by")))assist(q,p);}
  }
  if(!(e.getSource().m_7639_() instanceof ServerPlayer p)||!(e.getEntity() instanceof Mob m))return;
  var r=runs.get(id(p));
  if(r!=null&&r.foes.contains(m)){
   if(r.type==0&&m==r.boss&&!r.nodes.isEmpty()){e.setCanceled(true);return;}
   if(r.type==3&&m!=r.boss){r.boss.m_5634_(2);say(p,"Ảo ảnh!");}
   if(r.type==4&&r.nodes.contains(m))r.breath=24;
   if(r.dark.contains(id(p))||m==r.boss&&r.type==7&&r.phase==3){e.setCanceled(true);return;}
   if(r.type==7&&m==r.boss&&r.phase<5)e.setAmount(Math.min(e.getAmount(),Math.max(0,m.m_21223_()-m.m_21233_()*(r.phase==2?.59f:.14f))));
   r.hit(p,(int)e.getAmount());}
  if(!(m instanceof Monster))return;
  var g=games.get(id(p));if(g!=null&&g.k==5&&g.match==null&&e.getSource().m_7640_()!=p&&m.m_20184_().m_82556_()>.005)g.add(p,1);
  if(n(p,"base")==0)return;
  combat(p);credit(p);int h=n(p,"hidden");
  float b=.025f*rank(p,4)+.01f*rank(p,9);
  if(h==1&&r!=null||h==2&&p.m_21205_().m_41720_() instanceof SwordItem||h==3&&mates(p).size()>1||h==4&&p.m_21223_()<10)b+=.1f;
  if(h==6&&rand(5)==0)p.m_5634_(1);
  int count=0;for(var x:p.m_6168_())if(x.m_41783_()!=null&&x.m_41783_().m_128451_("set6")==job(p)+1&&job(p)>=0)count++;
  e.setAmount(e.getAmount()*(1+b+.03f*count));
  if(n(p,"numbers")==1&&!busy&&n(p,"pop")<now()){
   set(p,"pop",now());Isekai.bar(p,"§c↑ "+Math.round(e.getAmount())+" ♥");
   var tag=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:text_display")).m_20615_(p.m_284548_());
   if(tag!=null&&popups.size()<16){
    var t=new CompoundTag();t.m_128359_("text","{\"text\":\""+Math.round(e.getAmount())+" ♥\",\"color\":\"red\"}");t.m_128359_("billboard","center");tag.m_20258_(t);tag.m_6034_(m.m_20185_(),m.m_20186_()+2,m.m_20189_());tag.m_19880_().add("pact6pop");
    if(p.m_284548_().m_7967_(tag))popups.add(tag);
   }
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void died(LivingDeathEvent e){
  if(e.getEntity() instanceof ServerPlayer q){
   PactFlow.reset(id(q));
   if(PactField.mission(q)>=0&&n(q,"mission")%10==0){
    int ticket=n(q,"ticket");
    for(var a:mates(q))if(ticket>0&&n(a,"ticket")==ticket&&PactField.mission(a)>=0)clearQuest(a);
   }
   return;}
  if(e.getEntity().m_19880_().contains("ally6")||!(e.getEntity() instanceof Monster)||!(e.getSource().m_7639_() instanceof ServerPlayer p)||!free(p))return;
  if(open(p))PactJourney.record(p,0);
  if(!team(p,true).isEmpty()){var a=group(p,true);world(p);int w=now()/604800;if(a.m_128451_("week")!=w){a.m_128405_("week",w);a.m_128405_("kills",0);}
   a.m_128405_("kills",a.m_128451_("kills")+1);a.m_128405_("w"+uuid(p),w);}
  if(n(p,"base")==0)return;
  boolean sword=p.m_21205_().m_41720_() instanceof SwordItem;
  if(sword)inc(p,"blade",1);
  if(job(p)>=0&&lv(p)>=150&&(job(p)!=0||sword)&&inc(p,"hunt",1)%30==0){inc(p,"soul",1);say(p,"+1 mảnh hồn");}
  var group=mates(p).stream().filter(a->close(p,a)&&(a==p||n(a,"help")>=now())).toList();
  if(group.size()>1)for(var a:group)xp6(a,20,group.size());
 }
 static final String[] pages=list("Cây kỹ năng|Tổ đội|Hội Mạo Hiểm|Bang hội|Raid|Minigame|Kho cá nhân|Hồ sơ");
 record Link(String text,String action,String icon){}
 static class Panel extends ChestMenu{
  final Map<Integer,Link> links;
  Panel(int i,Inventory inv,Map<Integer,Link> links){
   super(MenuType.f_39962_,i,inv,new SimpleContainer(54),6);
   this.links=links;
   links.forEach((k,v)->{
    ItemStack x=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",v.icon)));
    x.m_41714_(Component.m_237113_(v.text));if(inv.f_35978_ instanceof ServerPlayer owner)PactGuide.explain(owner,x,v.action);m_38853_(k).m_5852_(x);});
  }
  public ItemStack m_7648_(Player p,int i){return ItemStack.f_41583_;}
  public void m_150399_(int i,int button,ClickType t,Player a){
   if(t==ClickType.PICKUP&&a instanceof ServerPlayer p&&links.containsKey(i)&&p.f_36096_==this){
    String s=links.get(i).action;p.m_6915_();action(p,s);}
  }
 }
 static String pos(ServerPlayer p){return p.m_146903_()+" "+p.m_146904_()+" "+p.m_146907_();}
 static void panel(ServerPlayer p,int page){
  if(page>=1&&page<=12&&p.f_8906_!=null&&PactWire.channel!=null){
   PactWire.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),new PactWire.Book("@atlas"+page));
   return;
  }
  panel(p,page,false);
 }
 static void panel(ServerPlayer p,int page,boolean atlas){panel(p,page,atlas,0);}
 static void panel(ServerPlayer p,int page,boolean atlas,int request){
  if(Star.srv==null)Star.srv=p.m_20194_();
  Map<Integer,Link> l=new HashMap<>();int j=0;
  for(String s:pages)l.put(j,new Link(s,"menu "+(++j),list("book|player_head|map|bell|diamond_sword|bow|chest|name_tag")[j-1]));
  String title="Khế Ước • "+role(p);
  switch(page){
  case 1:
   title="Cấp "+lv(p)+" • "+spare(p)+" điểm • Bộ "+(1+n(p,"page"));
   if(n(p,"base")==0){for(int i=0;i<6;i++)l.put(10+i,new Link(base[i],"nghe "+(i+1),"book"));break;}
   l.put(8,new Link("✦ Liên chiêu • "+PactFlow.status(p),"menu 1","blaze_powder"));
   for(int i=0;i<15;i++){
    int b=i/5,k=i%5,s=sid(p,i);
    l.put(9+k*9+b*3,new Link((i+1)+" "+skills[s]+" "+rank(p,i)+"/3 • Lv"+req(i)+(k==4?" nội tại":" ↓ "+(6+rank(p,i)*2+k*2)+" lực"),"hoc "+(i+1),ready(p,i)?PactGuide.icons[s/5]:"book"));
    if(k>0&&k<4)l.put(11+k*9+b*3,new Link("↓ "+skills[s-1]+" → "+skills[s],"menu 1",rank(p,i-1)>0?"lime_stained_glass_pane":"gray_stained_glass_pane"));
    if(k<4)l.put(10+k*9+b*3,new Link("Gắn vào "+ "ZXCV".charAt(k),"gan "+(i+1),"arrow"));}
   for(int i=0;i<3;i++){int a=(n(p,"base")-1)*3+i;
    l.put(11+i*3,new Link(jobs[a]+" → "+asc[a]+" • "+ult[a],"chuyen "+(i+1),"nether_star"));
    l.put(47+i*3,new Link("Bộ "+(i+1),"bo "+(i+1),"paper"));}
   break;
  case 2:
   l.put(9,new Link("Tìm đội • đăng tuyển hoặc xin vào","menu 9","compass"));
   l.put(13,new Link("Đồng ý dịch chuyển","dongy","ender_pearl"));l.put(14,new Link("Đánh dấu","ping","compass"));
   l.put(15,new Link("Tung xúc xắc","roll","quartz"));l.put(16,new Link("Cứu đồng đội","cuuban","golden_apple"));
   if(leader(p,false)){int slot=45;for(var mate:mates(p))if(mate!=p)l.put(slot++,new Link("Trao quyền "+name(mate),"doi trao "+name(mate),"golden_helmet"));}
   j=0;for(var q:mates(p))l.put(18+j++%9,new Link((leader(q,false)?"★ ":"")+name(q)+" "+role(q)+" "+pos(q),"tp "+name(q),"player_head"));
   l.put(10,new Link("Lập đội","doi tao","emerald"));l.put(11,new Link("Nhận lời","doi nhan","lime_dye"));l.put(12,new Link("Từ chối","doi huy","red_dye"));
   j=27;for(var q:all())if(j<45&&q!=p&&team(q,false).isEmpty()&&name(q).matches("[a-zA-Z0-9_]{1,16}"))l.put(j++,new Link("Mời "+name(q),"doi moi "+name(q),"paper"));break;
  case 3:
   title=n(p,"due")>now()?"Tiến độ "+n(p,"progress")+" • "+(n(p,"due")-now())+"s":"Hội Mạo Hiểm";
   for(int i=0;i<30;i++){int a=(i+n(p,"shuffle"))%30;l.put(i+9,new Link(PactField.title(a)+" ×"+(goals[a%10]*(a/10+1)),"nv "+(a+1),"map"));}
   l.put(46,new Link("Việc ngày • sự kiện • thành tựu","menu 10","sunflower"));
   l.put(48,new Link("Tới hội quán","hoiquan","bell"));l.put(49,new Link("Làm mới","moi","clock"));break;
  case 4:
   l.put(34,new Link("Danh vọng đảo và trạm","menu 12","amethyst_shard"));
   l.put(35,new Link("Đến nhà hội","nhahoi","oak_door"));
   if(!team(p,true).isEmpty()){
    var a=group(p,true);title=a.m_128461_("icon")+a.m_128461_("name")+" Lv"+(1+a.m_128451_("total")/30)+" • "+a.m_128451_("fund")+"★";
    for(int i=0;i<8;i++){l.put(9+i,new Link("Xây "+buildings[i]+" "+perk(p,i)+"/3","bang xay "+(i+1),"bricks"));l.put(18+i,new Link("Dùng "+buildings[i],"bang su "+(i+1),"emerald"));}
    l.put(31,new Link("Đóng góp","bang bangdiem","paper"));l.put(32,new Link("Kho bang","kho","chest"));l.put(33,new Link("Điểm hẹn","bang ve","compass"));
    l.put(28,new Link("Nhiệm vụ tuần","bang tuan","clock"));l.put(29,new Link("Đóng 5 sao","bang gop 5","gold_ingot"));l.put(30,new Link("Thủ lĩnh","raid 11 1","skeleton_skull"));}
   else say(p,"/khue bang tao TenBang • /khue bang nhan");break;
  case 5:
   for(int i=0;i<8;i++)for(int a=0;a<4;a++)l.put(9+i+9*a,new Link(raidNames[i]+" Lv"+levels[i]+" • "+list("Thường|Khó|Ác mộng|Thần thoại")[a],"raid "+(i+1)+" "+(a+1),"diamond_sword"));
   l.put(45,new Link("Thủ Mây Đào","raid 9 1","shield"));l.put(46,new Link("Phân thân","raid 10 1","armor_stand"));l.put(47,new Link("Thủ lĩnh bang","raid 11 1","golden_axe"));break;
  case 6:for(int i=0;i<10;i++)l.put(27+i,new Link("Sân • "+minis[i],"san "+(i+1),"ender_pearl"));for(int i=0;i<10;i++)l.put(9+i,new Link(minis[i],"choi "+(i+1),"firework_rocket"));break;
  case 7:
   for(int i=0;i<3;i++){String a=list("ruong|tui|thu")[i];l.put(10+i,new Link("Xem "+a,a,"chest"));l.put(19+i,new Link("Gửi "+a,a+" 0","hopper"));}break;
  case 9,13,14,15,16,17:title="Tìm đội • tin và đơn";PactSearch.menu(p,l,page-13);break;
  case 10:title="Nhật ký • "+PactJourney.title(p);PactJourney.menu(p,l);break;
  case 11:title="Linh thú đồng hành";PactHall.petMenu(p,l);break;
  case 12:title="Đảo bang hội";PactHall.menu(p,l);break;
  default:
   l.put(19,new Link("Tìm đội","menu 9","compass"));
   l.put(21,new Link("Nhật ký • việc ngày","menu 10","book"));
   l.put(23,new Link("Linh thú","menu 11","bone"));
   l.put(25,new Link("Đảo bang","menu 12","amethyst_shard"));
   l.put(13,new Link("Hồ sơ • "+role(p),"hoso","experience_bottle"));l.put(15,new Link("HUD bật/tắt","hud","clock"));
  }
  if(atlas){
   var out=new StringBuilder().append(request).append(":").append(page).append("\n").append(role(p)).append("  Lv").append(lv(p)).append("   ★ ").append(get(p,"star")).append("   SP ").append(spare(p));
   for(var entry:new TreeMap<>(l).entrySet()){
    if(entry.getKey()<8)continue;
    var v=entry.getValue();
    out.append("\n").append(v.action).append("\t").append(v.text.replace('\n',' ').replace('\t',' '));
    if(v.action.startsWith("hoc ")){
     int skill=num(v.action.substring(4))-1,k=skill%5;
     out.append(" • ").append(PactGuide.effects[sid(p,skill)/5]);
     if(k<4)out.append(" • "+(8+k*3)+" MP • "+(3+k*3)+"s");
     out.append(rank(p,skill)==3?" • Tối đa":ready(p,skill)?" • 1 SP":" • Khóa");
    }
    if(v.action.startsWith("nv "))out.append(" • ").append(PactField.desc(num(v.action.substring(3))-1));
   }
   if(page==1){
    if(n(p,"base")>0)for(int i=0;i<15;i++)
     out.append("\nskillinfo ").append(i+1).append("\t").append(skillInfo(p,i));
    for(int i=0;i<5;i++){
     int id=i==4?16:PactSkillSlots.effective(i,n(p,preset(p)+"key"+i));
     boolean available=i==4?job(p)>=0&&lv(p)>=100:n(p,"base")>0&&rank(p,id-1)>0&&ready(p,id-1);
     out.append("\nbindslot ").append(i+1).append("\t").append(available?(i==4?ult[job(p)]:skills[sid(p,id-1)]):"Chưa gán");
    }
    for(int id=1;id<=15;id++)if(PactSkillSlots.active(id)&&rank(p,id-1)>0&&ready(p,id-1))
     out.append("\nbindskill ").append(id).append("\t").append(skills[sid(p,id-1)]).append(" • ").append(rank(p,id-1)).append("/3");
   }
   if(p.f_8906_!=null&&out.length()<16384)PactWire.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),new PactWire.Book(out.toString()));
   return;
  }
  if(p.f_36096_==p.f_36095_)p.m_5893_(new SimpleMenuProvider((i,inv,u)->new Panel(i,inv,l),Component.m_237113_(title)));
 }
 static String skillInfo(ServerPlayer p,int i){
  int skill=sid(p,i),branch=skill/5,step=i%5,rank=rank(p,i);
  var lines=new ArrayList<String>();
  lines.add("Bậc "+rank+"/3 • "+(step==4?"Nội tại":"Chủ động"));
  lines.add(PactSkillInfo.effect(branch,step,rank,PactGuide.effects[branch]));
  if(step<4){
   lines.add("Mana gốc: "+PactSkillInfo.mana(step));
   lines.add("Hồi chiêu gốc: "+PactSkillInfo.cooldown(step)+" giây");
   lines.add("Tầm cơ bản: "+PactSkillInfo.range(branch)+" ô • Tối đa "+PactSkillInfo.targets(branch,step)+" mục tiêu không liên chiêu");
   if(rank>0)lines.add("Lực gốc: "+PactSkillInfo.power(step,rank)+(rank<3?" → "+PactSkillInfo.power(step,rank+1)+" ở bậc sau":""));
   var slots=new ArrayList<String>();
   for(int k=0;k<PactSkillSlots.COUNT;k++)if(rank>0&&PactSkillSlots.effective(k,n(p,preset(p)+"key"+k))==i+1)slots.add(Integer.toString(k+1));
   lines.add(slots.isEmpty()?"Chưa gán phím":"Ô đang gán: "+String.join(", ",slots));
  }else lines.add("Không tốn mana, không có phím sử dụng.");
  if(rank>=3)lines.add("Đã đạt bậc tối đa.");
  else{
   lines.add("Mở từ cấp "+req(i)+" • Cần 1 SP (còn "+spare(p)+" SP).");
   if(step>0&&step<4&&rank(p,i-1)==0)lines.add("Cần học "+skills[skill-1]+".");
   if(step==3&&job(p)%3!=i/5)lines.add("Cần đúng chuyên môn của nhánh.");
  }
  return PactSkillInfo.encode(skills[skill],lines);
 }
 static int num(String s){try{return Integer.parseInt(s);}catch(Exception e){return -1;}}
 static ServerPlayer who(String s){return all().stream().filter(q->name(q).equalsIgnoreCase(s)).findFirst().orElse(null);}
 static boolean towerAction(ServerPlayer p,String raw){
  if(!p.m_6084_()||PactRescue.fallen(p)||Isekai.val(p,"inside")!=1||PactEncounter.room(p)==null)return false;
  if(p.f_8941_.m_9290_()!=net.minecraft.world.level.GameType.ADVENTURE||!"isekai:tower".equals(Isekai.dim(p.m_284548_())))return false;
  return raw.matches("tinh33 (10|17|19|20|22)|hud");
 }
 static int action(ServerPlayer p,String raw){
  if(p!=null&&Star.srv==null)Star.srv=p.m_20194_();
  if(p==null||raw.length()>160||p.m_5803_()||p.f_36096_!=p.f_36095_)return 0;
  if(!free(p)&&!towerAction(p,raw))return 0;
  String[] a=(raw.trim()+" - - -").split(" +");String op=a[0];int i=num(a[1]),j=num(a[2]);var q=who(a[1]);var x=p.m_21205_();
  if(op.equals("vuondao"))return PactBloom.open(p,i,j);
  if(op.equals("mua"))return PactStore.buy(p,i,j);
  if(op.equals("quay"))return PactOrbit.start(p,i,j,num(a[3]),Star.now());
  if(op.equals("nhando36"))return PactOrbit.collect(p);
  if(op.equals("album372")){PactAlbum.menu(p,i==1?"zalbumadd":"zalbum");return 1;}
  if(op.equals("tinh33"))return PactAwake.act(p,i,j);
  if(op.equals("anthu")){Saga.route(p,"tenfollow");return 1;}
  if(op.equals("diemdanh")&&raw.trim().matches("diemdanh [0-9]{1,8}"))return PactAttendance.claimToday(p,i);
  if(op.equals("ruongngay"))return PactAttendance.open(p,i,j);
  if(op.equals("gia"))return PactMarket.bid(p,i,j);
  if(op.equals("nova"))return PactNova.act(p,i);
  if(op.equals("rut")){
   if(!PactIndex.valid("rut "+a[1],j)||!x.m_41619_()){say(p,"Để trống tay và chọn đúng số ô.");return 0;}
   int cap=a[1].equals("kho")?9+15*perk(p,6):PactIndex.limit("rut "+a[1]);
   if(j>cap){say(p,"Ô chưa mở.");return 0;}
   bag(p,a[1],j,a[2]);return 1;
  }
  String check=op.equals("bang")?"bang "+a[1]:op;
  if(op.equals("raid")&&!PactIndex.raid(i,a[2].equals("-")?1:j)||
     PactIndex.limit(check)>0&&!PactIndex.valid(check,op.equals("bang")?j:i)&&
     !(a[1].equals("-")&&java.util.Set.of("menu","linh","tuyen","hieu").contains(op))){
   say(p,"Thông số ngoài phạm vi.");return 0;
  }
  if(op.equals("atlas")){PactStatus.watch(p,num(a[3]));PactStatus.send(p,true);if(i==0)return 1;}
  if(op.equals("atlas")&&i>=1&&i<=17){panel(p,i,true,j);return 1;}
  if(op.equals("menu")){panel(p,i);return 1;}
  switch(op){
  case "timdoi":panel(p,9);break;
  case "tuyen":PactSearch.post(p,i);break;
  case "xin":PactSearch.apply(p,q);break;
  case "duyet":PactSearch.approve(p,q);break;
  case "ngay":case "thanhtuu":panel(p,10);break;
  case "sukien":say(p,PactJourney.status(db(p).root));break;
  case "hieu":PactJourney.select(p,i);break;
  case "dao":panel(p,12);break;
  case "linh":if(i>=0&&i<=3){set(p,"mode64",i);say(p,"Chế độ linh thú "+i);}break;
  case "goi":PactHall.trigger(p,true);break;
  case "tudong":set(p,"auto64",1-n(p,"auto64"));say(p,"Tự động "+(n(p,"auto64")==1?"bật":"tắt"));break;
  case "tinhlinh":Saga.route(p,"tenpet");break;
  case "tienhoa":pet(p,false);break;
  case "nghe":if(i>=1&&i<=6&&n(p,"base")==0){set(p,"base",i);set(p,"mana",100);set(p,"hud",1);}panel(p,1);break;
  case "chuyen":if(lv(p)>=50&&n(p,"base")>0&&job(p)<0&&i>=1&&i<=3)set(p,"job",(n(p,"base")-1)*3+i);say(p,role(p));break;
  case "hoc":if(i>=1&&i<=15&&ready(p,i-1)&&spare(p)>0&&rank(p,i-1)<3)inc(p,preset(p)+(i-1),1);panel(p,1);break;
  case "ganphim":
   if(!raw.trim().matches("ganphim (?:[1-9]|1[0-5]) [1-4]")||!PactSkillSlots.active(i)||!ready(p,i-1)||rank(p,i-1)==0||!idle(p)){
    Isekai.bar(p,"Chỉ gán chiêu đã học khi không giao tranh.");return 0;
   }
   int[] slots=new int[PactSkillSlots.COUNT];
   for(int k=0;k<slots.length;k++)slots[k]=n(p,preset(p)+"key"+k);
   int[] next=PactSkillSlots.rebind(slots,j-1,i);
   if(next==null)return 0;
   for(int k=0;k<next.length;k++)set(p,preset(p)+"key"+k,next[k]);
   Isekai.bar(p,"Đã gán "+skills[sid(p,i-1)]);PactWire.send(p);return 1;
  case "gan":if(i>0&&i<=15&&rank(p,i-1)>0&&i%5!=0&&idle(p))set(p,preset(p)+"key"+((i-1)%5),i);panel(p,1);break;
  case "bo":if(i>=1&&i<=3&&idle(p))set(p,"page",i-1);panel(p,1);break;
  case "tay":if(idle(p)&&x.m_41720_()==ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:amethyst_shard"))){x.m_41774_(1);for(int k=0;k<15;k++)set(p,preset(p)+k,0);for(int k=0;k<4;k++)d(p).m_128473_(preset(p)+"key"+k);}break;
  case "ngat":if(PactFlow.charging.remove(id(p))!=null)say(p,"Đã ngắt tụ lực.");break;
  case "dung":if(i>0&&i<=16)cast(p,i-1);break;
  case "phim":if(i>0&&i<=5){int h=n(p,preset(p)+"key"+(i-1));cast(p,i==5?15:h==0?i-1:h-1,false,i);}break;
  case "hoso":say(p,PactJourney.title(p)+" "+role(p)+" Lv"+lv(p)+" • Săn "+n(p,"hunt")+"/100 • Hồn "+n(p,"soul")+"/3 • Đấu "+n(p,"duel")+" • Gương "+n(p,"mirror")+" • Ẩn "+(n(p,"hidden")==0?"?":secret[n(p,"hidden")-1]));break;
  case "thuc":if(lv(p)>=200&&trial(p)&&n(p,"mirror")==1)set(p,"awake",1);say(p,role(p));break;
  case "an":if(i>=1&&i<=7&&hidden(p,i)&&idle(p)){set(p,"hidden",i);say(p,secret[i-1]);}else say(p,"Tìm dấu vết rồng, vực tối, đồng hồ và Huyết Nguyệt.");break;
  case "doi":case "bang":boolean g=op.equals("bang");social(p,a[1],who(a[2]),g,a[2]);if(g)guild(p,a[1],a[1].equals("gop")?j:j-1);break;
  case "chat":if(raw.length()>5)tell(p,name(p)+" › "+raw.substring(5));break;
  case "ping":tell(p,"⚠ "+name(p)+" • "+pos(p));break;
  case "tp":if(q!=null&&q!=p&&key(q).equals(key(p))){d(q).m_128359_("tp",uuid(p));set(q,"tptime",now()+30);say(q,name(p)+" muốn tới • /khue dongy");}break;
  case "dongy":for(var b:mates(p))if(uuid(b).equals(d(p).m_128461_("tp"))&&open(b)&&open(p)&&idle(b)&&idle(p)&&n(p,"tptime")>now()&&p.m_20096_()&&Retreat.safe(p.m_284548_(),p.m_146903_(),p.m_146904_(),p.m_146907_())){set(p,"tptime",0);b.m_8999_(p.m_284548_(),p.m_20185_(),p.m_20186_(),p.m_20189_(),0,0);}break;
  case "nv":accept(p,i-1);break;
  case "huy":clearQuest(p);break;
  case "moi":set(p,"shuffle",rand(30));panel(p,3);break;
  case "raid":if(i>=1&&i<=11&&!games.containsKey(id(p)))enter6(p,i-1,j<1?0:j-1);break;
  case "cuu":PactField.rescue(p);break;
  case "thuong":var r=runs.get(id(p));if(r!=null&&r.type==8&&sec<r.start&&i>=1&&i<=5&&n(p,"buy")<now()&&PactField.purchase(p,r,i)){set(p,"buy",now()+4);r.hit(p,1);switch(i){case 1->r.turret=Math.min(4,r.turret+1);case 2->r.shield+=6;case 3->r.guard=Math.min(4,r.guard+1);case 4->r.trap+=3;case 5->fx(p,"regeneration",60);}}break;
  case "roi":var z=runs.remove(id(p));if(z!=null){z.team.remove(id(p));home(p);}var game=games.get(id(p));if(game!=null)game.leave(id(p));break;
  case "choi":joinGame(p,i-1);break;
  case "san":if(i>0&&i<=10)PactPark.visit(p,i-1);break;
  case "hoiquan":PactPark.visit(p,10);break;
  case "nhahoi":PactPark.visit(p,11);break;
  case "vesanh":PactPark.back(p);break;
  case "can":var w=games.get(id(p));if(w!=null&&w.match!=null&&w.k==7&&id(p).equals(w.wolf)&&q!=null&&q!=p&&w.ids.contains(id(q))&&(sec-w.start)%30>=15)w.match.hunt=id(q);break;
  case "vote":var v=games.get(id(p));if(v!=null&&v.k==7&&v.wolf!=null&&sec>=v.start&&sec<v.limit&&q!=null&&v.ids.contains(id(q)))v.votes.put(id(p),id(q));break;
  case "ruong":case "tui":case "kho":case "thu":case "gui":bag(p,op,i,a[1]);break;
  case "loc":set(p,"auto",x.m_41619_()?0:1);d(p).m_128359_("filter",ForgeRegistries.ITEMS.getKey(x.m_41720_()).toString());break;
  case "khoa":if(!x.m_41619_()&&!deals.containsKey(id(p)))Dawn.put(x,"Lock",locked(x)?0:1);say(p,"Khóa "+locked(x));break;
  case "luu":case "mac":gear6(p,i,op.equals("luu"));break;
  case "ren":if(job(p)>=0&&idle(p)&&x.m_41720_() instanceof ArmorItem&&!locked(x)&&spend(p,5-perk(p,1))){x.m_41784_().m_128405_("set6",job(p)+1);say(p,"Ấn "+jobs[job(p)]+" • +3%");}break;
  case "xem":if(q!=null&&n(q,"public")==1)for(var item:q.m_6168_())p.m_213846_(item.m_41611_());break;
  case "so":if(x.m_41720_() instanceof ArmorItem ar){var y=p.m_6844_(ar.m_40402_());say(p,"Giáp "+ar.m_40404_()+" / đang mặc "+(y.m_41720_() instanceof ArmorItem old?old.m_40404_():0));}break;
  case "cuuban":Star.rescue(p);break;
  case "chia":if(a[1].equals("xacnhan"))PactGuide.offer(p);else say(p,"Cầm đồ và nhập /khue chia xacnhan để tặng ngẫu nhiên cho một đồng đội tay trống.");break;
  case "roll":tell(p,name(p)+" 🎲 "+(1+rand(100)));break;
  case "hud":case "public":case "numbers":case "fps":set(p,op,1-n(p,op));say(p,op+" "+n(p,op));break;
  case "ngu":set(p,"sleep",now()+30);break;
  default:say(p,"/khue menu");
  }
  return 1;
 }
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.m_82127_("vuondao").executes(c->action(c.getSource().m_81375_(),"vuondao")));
  e.getDispatcher().register(Commands.m_82127_("khue").executes(c->action(c.getSource().m_81375_(),"menu")).then(Commands.m_82129_("lua",StringArgumentType.greedyString()).executes(c->action(c.getSource().m_81375_(),StringArgumentType.getString(c,"lua")))));
 }
 static void assist(ServerPlayer p,ServerPlayer q){
  if(q==p||!close(p,q))return;credit(p);var r=runs.get(id(p));if(r!=null)r.hit(p,1);
 }
 static final List<Entity> popups=new ArrayList<>();
 @SubscribeEvent public static void clean(EntityJoinLevelEvent e){if(e.loadedFromDisk()&&(e.getEntity().m_19880_().contains("pact6pop")||e.getEntity().m_19880_().contains(PactEstate.TAG)))e.setCanceled(true);}
 @SubscribeEvent public static void valeBreak(BlockEvent.BreakEvent e){
  if(e.getLevel() instanceof ServerLevel l&&PactEstate.protectedAt(l,e.getPos()))e.setCanceled(true);
 }
 @SubscribeEvent public static void valePlace(BlockEvent.EntityPlaceEvent e){
  if(e.getLevel() instanceof ServerLevel l&&PactEstate.protectedAt(l,e.getPos()))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void valeTalk(PlayerInteractEvent.EntityInteract e){
  var target=e.getTarget();
  if(!target.m_19880_().contains(PactEstate.TAG)){
   if(e.getHand()==InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p&&MoonFair.live(p)&&!Eternal.held(p)){
    int id=CloudCast.index(target.m_19880_());
    if(id>=0&&CloudCast.near(p,id)&&p.m_20280_(target)<36){
     PactNpcActors.greet(target,p);
     if(!CloudDay.games.containsKey(p)&&!CloudDay.lights.containsKey(p))VillageHours.ambient(p,id,MoonFair.time(p));
    }
   }
   return;
  }
  e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
  if(e.getHand()==InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p&&p.m_20280_(target)<36
     &&PactEstate.actors.get("caravan")==target&&PactIsles.current(p)==5){
   PactNpcActors.greet(target,p);
   Isekai.bar(p,"Thương đoàn • M → Mây Đào để xem hàng");
   return;
  }
  if(e.getHand()==InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p&&PactEstate.here(p)&&p.m_20280_(e.getTarget())<36){
   int i=0;for(;i<10;i++)if(PactEstate.actors.get("n"+i)==e.getTarget())break;
   if(i<10){
    PactNpcActors.greet(target,p);
    Isekai.say(p,PactNpcActors.name(i,true)+" • "+VillageHours.DAY[i][VillageHours.period(p)]);
   }
   action(p,"vuondao");
  }
 }
 static long frame;static boolean busy;
 static final Map<UUID,Mob> pets6=new HashMap<>(),escort=new HashMap<>();
 static void companion(ServerPlayer p,boolean merchant){
  var map=merchant?escort:pets6;
  var u=id(p);Mob m=map.get(u);
  if(m==null||!m.m_6084_()||!near(p,m,18)){
   if(m!=null){remove(m);map.remove(u);if(merchant){set(p,"due",0);say(p,"Hộ tống thất bại");return;}}
   m=spawn(p.m_284548_(),p.m_146903_()+1,p.m_146904_(),p.m_146907_(),merchant?"wandering_trader":n(p,"petType")==10?"wolf":n(p,"petType")==15?"wither_skeleton":"vex",merchant?"Thương nhân":"Hộ vệ "+name(p),30,p);
   if(m==null)return;
   m.m_6710_(null);m.m_21557_(true);m.m_19880_().add("ally6");map.put(u,m);
   if(merchant){set(p,"ox",p.m_146903_());set(p,"oz",p.m_146907_());}
  }
  if(p.m_20280_(m)>9)m.m_6034_(p.m_20185_(),p.m_20186_(),p.m_20189_());
  if(merchant){
   if(n(p,"active61")==1)PactField.path(p,3);else if(Math.abs(p.m_146903_()-n(p,"ox"))+Math.abs(p.m_146907_()-n(p,"oz"))>=48){quest(p,3,1);remove(map.remove(u));}
  }else if(sec%2==0)for(var foe:targets(p,8)){strike(p,foe,5);break;}
 }
 static void clearQuest(ServerPlayer p){
  var data=d(p);
  for(String k:questFields)data.m_128473_(k);
  remove(escort.remove(id(p)));
 }
 static final String[] questFields=list("mission|ticket|due|mine|progress|active61|path61|pair61|rescue61|raidPart|ix|iz|ox|oz");
 static void cleanup(ServerPlayer p){
  var data=d(p);int time=now();
  if(n(p,"due")<=time&&(data.m_128441_("mission")||data.m_128441_("ticket")))clearQuest(p);
  for(String prefix:List.of("g","t"))if(n(p,prefix+"until")<=time&&data.m_128441_(prefix+"invite")){
   data.m_128473_(prefix+"until");data.m_128473_(prefix+"invite");data.m_128473_(prefix+"from");
  }
  if(n(p,"tptime")<=time&&data.m_128441_("tp")){data.m_128473_("tptime");data.m_128473_("tp");}
 }
 static void pulse(ServerPlayer p){
  if(p.m_6084_())PactOrbit.tick(p,Star.now());
  cleanup(p);
  var u=id(p);
  if(!free(p))return;
  if(sec%5==0){
   if(n(p,"auto64")==1&&n(p,"mode64")>0&&n(p,"petReady64")<=now())PactHall.trigger(p,false);
   if(get(p,"step")>=3)PactJourney.badge(p,9);
  }
  if(n(p,"base")>0){
   int oldMana=n(p,"mana");
   if(oldMana<100)set(p,"mana",Math.min(100,oldMana+5));
   PactTreeTechnique.pulse(p,n(p,"mana")-oldMana,n(p,"mana")==100);
   if(n(p,"pet")>now()&&(open(p)||runs.containsKey(u)))companion(p,false);else remove(pets6.remove(u));
  }
  if(n(p,"due")>now()&&(open(p)||Retreat.here(p))){
   int k=(n(p,"mission")-1)%10;
   if(k==3)companion(p,true);else remove(escort.remove(u));
   if((k==5||k==8)&&n(p,"active61")==1)PactField.path(p,k);else if(k==5&&Math.abs(n(p,"ix")-p.m_146903_())+Math.abs(n(p,"iz")-p.m_146907_())>=64){
    set(p,"ix",p.m_146903_());set(p,"iz",p.m_146907_());quest(p,5,1);}
  }else remove(escort.remove(u));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick6(TickEvent.ServerTickEvent e){
  if(e.phase==TickEvent.Phase.START){frame=System.nanoTime();return;}if(srv==null)return;if(tick%5==0)PactEstate.pulse(all(),tick);PactNpcActors.tickVale();PactTreeCharge.pulse();PactFlow.update();PactTreeCooldown.pulse();PactPark.buildTick();if(tick%2==0)PactArt.animate();if(tick%20!=0)return;busy=System.nanoTime()-frame>38000000L;
  PactBloom.tick(all());
  for(var tag:popups)tag.m_146870_();popups.clear();
  last.values().removeIf(h->h.time+3<sec);
  for(var r:rooms)if(r!=null)r.tick();
  for(var g:new HashSet<>(games.values()))g.tick();
  PactJourney.tickWorld();if(sec%10==0)PactSearch.prune();
  int votes=0;boolean bed=false;
  for(var p:all()){
   pulse(p);if(p.m_284548_()==srv.m_129783_()){boolean asleep=p.m_5803_();if(asleep)bed=true;if(asleep||n(p,"sleep")>=now())votes++;}
  }
  // Snapshot membership only for this synchronous HUD broadcast.
  partyIndex=new HashMap<>();
  try{
   for(var p:all()){var team=team(p,false);if(!team.isEmpty())partyIndex.computeIfAbsent(team,a->new ArrayList<>()).add(p);}
   for(var p:all()){PactNova.regen(p);PactWire.send(p);}
  }finally{partyIndex=null;}
  var l=srv.m_129783_();if(bed&&votes*2>all().size()&&l.m_46468_()%24000>12500&&l.m_46468_()%24000<23500){
   l.m_8615_((l.m_46468_()/24000+1)*24000);for(var p:all())set(p,"sleep",0);}
 }
 @SubscribeEvent public static void login6(PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   var w=world(p);w.m_128359_("user"+uuid(p),name(p));w.m_128359_("id"+name(p).toLowerCase(Locale.ROOT),uuid(p));
   PactJourney.collect(p);
   for(int i:new int[]{3,4,9,11})PactJourney.badge(p,i);
   say(p,"§bJ • Nhật ký ngày   P • Tìm đội   /khue linh • Linh thú");
   if(PactJourney.active(w,now()))say(p,PactJourney.status(w));
   say(p,"§6Hội Mạo Hiểm • /khue • K mở cây kỹ năng");}
 }
 @SubscribeEvent public static void exit6(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p){var u=id(p);PactSearch.clear(u);PactFlow.reset(u);PactWire.cache.remove(u);PactStatus.last.remove(u);PactStatus.views.remove(u);PactNova.states.remove(u);PactArt.active.remove(u);remove(pets6.remove(u));remove(escort.remove(u));var r=runs.remove(u);if(r!=null)r.team.remove(u);var g=games.get(u);if(g!=null)g.leave(u);}
 }
 @SubscribeEvent public static void stop6(ServerStoppedEvent e){
  PactNpcActors.clear();PactEstate.actors.clear();PactEstate.plots.clear();PactEstate.plan=null;
  PactSearch.ads.clear();PactSearch.requests.clear();
  PactFlow.charging.clear();PactFlow.chains.clear();
  PactField.villagers.clear();PactField.clerk.clear();PactField.guards.clear();PactWire.cache.clear();PactStatus.last.clear();PactStatus.views.clear();PactStatus.scans.clear();PactNova.states.clear();PactMarket.log.clear();PactMarket.lastLot=-1;PactArt.active.clear();PactPark.occupied.clear();PactPark.pending.clear();PactPark.play.clear();popups.clear();runs.clear();games.clear();last.clear();pets6.clear();escort.clear();Arrays.fill(rooms,null);Arrays.fill(built6,false);
 }
}

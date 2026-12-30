package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactJobSkills.Effect.*;
import static vn.isekai.Star.*;

/** Server-owned profession spellbook. Legacy progression tags are never written here. */
final class PactJobCombat {
 static void wildHeal(ServerPlayer p,ServerPlayer q,float amount){
  float hp=q.m_21223_();
  PactFlow.heal(p,q,amount);
  PactWild.support(p,q,q.m_21223_()-hp);
 }
 static PactJobSkills.Kit kit(ServerPlayer p){
  var actual=PactJobSkills.journey(Isekai.val(p,"job"));
  return actual!=null?actual:PactJobSkills.kit(Pact.n(p,"base"),Pact.job(p));
 }
 static boolean shadow(ServerPlayer p){var k=kit(p);return k!=null&&k.id()==PactShadowCatalog.KIT;}
 static int shadowLevel(ServerPlayer p){
  var progress=Isekai.book(p);
  int level=PactTreeTxn.level(Pact.lv(p),progress.read("asc").signum()>0,progress.read("ascN"));
  int highest=Math.max(level,Pact.n(p,"career1.shadow.high"));
  if(highest!=Pact.n(p,"career1.shadow.high"))Pact.set(p,"career1.shadow.high",highest);
  return highest;
 }
 static int manaCap(ServerPlayer p){return (kit(p)==null?100:PactShadowCatalog.maxMana(skillLevel(p)))+PactGearAffixes.total(p,PactGearCatalog.Stat.MANA);}
 static int careerLevel(ServerPlayer p){
  var progress=Isekai.book(p);
  int level=PactTreeTxn.level(Pact.lv(p),progress.read("asc").signum()>0,progress.read("ascN"));
  int highest=Math.max(Math.max(level,Pact.n(p,"career1.shadow.high")),Pact.n(p,"career1.career.high"));
  if(highest!=Pact.n(p,"career1.career.high"))Pact.set(p,"career1.career.high",highest);
  return highest;
 }
 static int skillLevel(ServerPlayer p){return shadow(p)?shadowLevel(p):careerLevel(p);}
 static boolean shadowWeapon(ServerPlayer p){
  var held=p.m_21205_();
  if(held.m_41619_())return false;
  var item=held.m_41720_();
  if(item instanceof net.minecraft.world.item.SwordItem||item instanceof net.minecraft.world.item.AxeItem||
      item instanceof net.minecraft.world.item.TridentItem)return true;
  var key=ForgeRegistries.ITEMS.getKey(item);
  if(key==null||!key.m_135815_().matches(".*(?:hammer|halberd|mace|spear|glaive|scythe|dagger|katana|rapier|greatsword|battleaxe|waraxe|longsword).*"))return false;
  return !held.m_41638_(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
   .get(net.minecraft.world.entity.ai.attributes.Attributes.f_22281_).isEmpty();
 }
 private static long shadowClock(ServerPlayer p){return p.m_20194_().m_129783_().m_46467_();}
 static int shadowCooldownTicks(ServerPlayer p,int slot){
  try{return (int)Math.max(0,Math.min(3000,Long.parseLong(Pact.d(p).m_128461_("career1.shadow.cd"+slot))-shadowClock(p)));}
  catch(NumberFormatException ignored){return 0;}
 }
 static int shadowRecovery(ServerPlayer p){
  var allocation=PactTreeServer.allocation(p);
  return allocation==null?0:allocation.careerRecovery();
 }
 static void shadowCooldownStart(ServerPlayer p,int slot,int ticks){
  shadowCooldownRaw(p,slot,PactTreeBalance.careerCooldownTicks(ticks,shadowRecovery(p)));
 }
 static void shadowCooldownRaw(ServerPlayer p,int slot,int ticks){
  if(slot>=0&&slot<5&&ticks>0)Pact.d(p).m_128359_("career1.shadow.cd"+slot,Long.toString(shadowClock(p)+Math.min(3000,ticks)));
 }
 static void shadowCooldownStartAtLeast(ServerPlayer p,int slot,int ticks){
  int actual=PactTreeBalance.careerCooldownTicks(ticks,shadowRecovery(p));
  if(actual>shadowCooldownTicks(p,slot))shadowCooldownRaw(p,slot,actual);
 }
 static void tickShadow(ServerPlayer p){
  boolean holding=PactShadowUltimate.holding(p);
  if(!shadow(p)||!canCast(p)){
   PactShadowVeil.cancel(p);PactShadowMark.cancel(p);PactShadowUltimate.abort(p);PactShadowDash.cancel(p);
  }else{
   if(PactShadowMark.pending(p)&&(!shadowWeapon(p)||PactShadowVeil.active(p)))PactShadowMark.cancel(p);
   PactShadowDash.tick(p);
   PactShadowMark.tick(p);
   PactShadowUltimate.tick(p);
  }
  if(holding&&!PactShadowUltimate.holding(p))PactWire.shadowHold(p,false);
 }
 static int branch(ServerPlayer p){
  var kit=kit(p);
  if(kit==null)return -1;
  return kit.id()>=24?new int[]{0,3,6,9,15,12,2,16}[kit.id()-24]:Math.max(0,kit.id()<6?kit.id()*3:kit.id()-6);
 }
 private static String role(ServerPlayer p){return Pact.profileRole(p);}
 static String skillRole(ServerPlayer p){return role(p);}
 record Charge(int kit,int tick,net.minecraft.server.level.ServerLevel level,net.minecraft.world.phys.Vec3 origin){}
 private static final Map<ServerPlayer,Charge> charging=new WeakHashMap<>();
 static boolean cancelCharge(ServerPlayer p){boolean holding=PactShadowUltimate.cancel(p);
  if(holding)PactWire.shadowHold(p,false);
  return holding|cancelCareerCharge(p);}
 static boolean cancelCareerCharge(ServerPlayer p){return charging.remove(p)!=null|PactCareerRuntime.cancelCharge(p);}
 static boolean busyForWeapon(ServerPlayer p){return charging.containsKey(p)||PactFlow.charging.containsKey(id(p))||PactShadowUltimate.holding(p);}
 static boolean canCast(ServerPlayer p){
  return p.m_6084_()&&!p.m_5803_()&&!PactRescue.fallen(p)&&!Pact.games.containsKey(id(p))&&
   (Isekai.val(p,"inside")==0?free(p):Pact.inSkillTower(p));
 }
 static void pulse(){
  for(var p:new ArrayList<>(charging.keySet())){
   var c=charging.get(p);if(c==null)continue;
   var k=kit(p);
   if(!canCast(p)||k==null||k.id()!=c.kit||!active(p,4)||p.m_284548_()!=c.level||p.m_20182_().m_82554_(c.origin)>4){
    charging.remove(p);Isekai.bar(p,"Đã ngắt tụ lực.");continue;
   }
   if(Star.tick-c.tick>=20){charging.remove(p);cast(p,15,true,5);}
  }
 }
 static void oldShortcut(ServerPlayer p){
  if(active(p,bound(p,0)-1)){Pact.cast(p,bound(p,0)-1,false,1);return;}
  if(p.f_8906_!=null&&PactWire.channel!=null)
   PactWire.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),new PactWire.Book("@atlas1"));
 }

 static String prefix(ServerPlayer p,PactJobSkills.Kit k){return "career1."+k.id()+"."+Pact.n(p,"page")+".";}
 static int rank(ServerPlayer p,int i){
  var k=kit(p);return k==null||i<0||i>4?0:Math.max(0,Math.min(k.skills().get(i).maxRank(),Pact.n(p,prefix(p,k)+"r"+i)));
 }
 static int spare(ServerPlayer p){
  var k=kit(p);if(k==null)return 0;
  int points=PactShadowCatalog.points(skillLevel(p));
  for(int i=0;i<5;i++)points-=paid(p,k,i);
  return Math.max(0,points);
 }
 private static int paid(ServerPlayer p,PactJobSkills.Kit k,int slot){
  int r=rank(p,slot);
  if(k.id()==26)return PactShadowCatalog.spent(r);
  String key=prefix(p,k)+"paid"+slot;
  return PactCareerLedger.paid(slot,r,Pact.d(p).m_128441_(key)?Pact.n(p,key):null);
 }
 static void rememberPayment(ServerPlayer p,PactJobSkills.Kit k,int slot,int r){
  if(k.id()!=26)Pact.set(p,prefix(p,k)+"paid"+slot,PactCareerLedger.advance(slot,r,paid(p,k,slot)));
 }
 static int bound(ServerPlayer p,int physical){
  var k=kit(p);if(k==null||physical<0||physical>4)return 0;
  return physical==4?5:PactSkillSlots.effective(physical,Pact.n(p,prefix(p,k)+"key"+physical));
 }
 static boolean active(ServerPlayer p,int i){
  var k=kit(p);int r=rank(p,i);
  return k!=null&&r>0; // Purchased before an increased level gate remains usable.
 }
 static long careerDeadline(ServerPlayer p,int i){
  if(i<0||i>=5)return 0;
  return PactCareerCooldown.resolve(Pact.d(p).m_128454_("career1.cdms"+i),Pact.n(p,"career1.cd"+i));
 }
 static int careerCooldownStart(ServerPlayer p,int i,int ticks){
  if(i<0||i>=5||ticks<=0)return 0;
  long deadline=PactCareerCooldown.deadline(System.currentTimeMillis(),ticks,shadowRecovery(p));
  int wall=PactCareerCooldown.legacyCeil(deadline);
  Pact.d(p).m_128356_("career1.cdms"+i,deadline);Pact.set(p,"career1.cd"+i,wall);
  return PactCareerCooldown.secondsLeft(deadline,System.currentTimeMillis());
 }
 static int expiry(ServerPlayer p,int i){return now()+cooldown(p,i);}
 static int cooldown(ServerPlayer p,int i){return shadow(p)?(shadowCooldownTicks(p,i)+19)/20:PactCareerCooldown.secondsLeft(careerDeadline(p,i),System.currentTimeMillis());}
 static List<Mob> targets(ServerPlayer p,PactJobSkills.Skill skill){
  int r=skill.range(), b=branch(p);
  if(skill.targets()==0)return List.of();
  var room=Pact.inSkillTower(p)?PactEncounter.room(p):null;
  if(skill.shadowSlot()>=0)return PactTreeRange.targets(p,r,b,skill.ultimate(),true).stream()
   .filter(m->room==null||m.m_19880_().contains("ik_room_"+room.id)).limit(skill.targets()).toList();
  var pool=new LinkedHashSet<>(PactTreeRange.targets(p,r,b,skill.ultimate(),true));
  // The old list is retained for its tree range fringe; include modded Enemy implementations too.
  p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(r),m->PactShadowDash.eligible(p,m)
    &&p.m_142582_(m)&&p.m_20280_(m)<=r*r).stream().sorted(Comparator.comparingDouble(p::m_20280_)).limit(12).forEach(pool::add);
  var candidates=pool.stream().filter(m->PactShadowDash.eligible(p,m)&&p.m_142582_(m)
    &&(room==null||m.m_19880_().contains("ik_room_"+room.id))).limit(16).toList();
  var points=new ArrayList<PactCareerAim.Point>();
  for(int i=0;i<candidates.size();i++){
   var m=candidates.get(i);points.add(new PactCareerAim.Point(i,m.m_20185_()-p.m_20185_(),m.m_20186_()-p.m_20186_(),m.m_20189_()-p.m_20189_()));
  }
  var dir=p.m_20154_();var shape=PactCareerCatalog.target(skill.owner(),skill.slot());
  var selected=PactCareerAim.select(shape,points,dir.f_82479_,dir.f_82481_,skill.targets(),skill.ultimate()?5:3.5);
  var result=new ArrayList<Mob>();
  for(int i:selected){
   var m=candidates.get(i);
   if(shape==PactCareerCatalog.Target.CHAIN&&!result.isEmpty()&&!result.get(result.size()-1).m_142582_(m))break;
   result.add(m);
  }
  return List.copyOf(result);
 }
 // Server-issued previews are tied to the connection, actual profession,
 // loadout page, skill rank, current level and exact available SP.
 static final Map<Object,PactSkillQuote.Ledger> skillQuotes=new WeakHashMap<>();
 static PactSkillQuote.Snapshot skillSnapshot(ServerPlayer p,int slot){
  var k=kit(p);if(k==null||slot<1||slot>5)return null;
  var s=k.skills().get(slot-1);int r=rank(p,slot-1),page=Pact.n(p,"page");
  if(page<0||page>2)return null;
  return new PactSkillQuote.Snapshot(k.id(),page,slot,r,s.maxRank(),skillLevel(p),r==s.maxRank()?0:s.level(r),
   r==s.maxRank()?0:s.cost(r),spare(p));
 }
 static void addSkillQuote(ServerPlayer p,int slot,List<String> rows){
  var snapshot=skillSnapshot(p,slot);
  if(snapshot!=null&&p.f_8906_!=null)rows.add(skillQuotes.computeIfAbsent(p.f_8906_,c->new PactSkillQuote.Ledger()).issue(snapshot).wire());
 }
 static String purchaseQuote(ServerPlayer p,int kit,int slot,int token){
  var book=p.f_8906_==null?null:skillQuotes.get(p.f_8906_);
  if(book==null)return PactSkillQuote.STALE;
  var current=skillSnapshot(p,slot);
  return book.purchase(token,kit,slot,current,()->{
   if(!free(p)||p.m_5803_()||p.f_36096_!=p.f_36095_)return "Hiện chưa thể học chiêu.";
   if(!PactActionReceipt.available(p,PactActionReceipt.SKILL))return PactActionReceipt.WAIT;
   String result=buy(p,kit,slot,current.rank());
   if(!result.startsWith("Đã "))return result;
   var receipt=new PactActionReceipt.Entry(PactStoreReceipt.token(),kit,current.rank()+1,current.cost(),System.currentTimeMillis(),
    PactActionReceipt.Stage.COMMITTED,PactGearDetail.clean(result+" • −"+current.cost()+" SP • còn "+spare(p),1800));
   PactActionReceipt.put(p,PactActionReceipt.SKILL,receipt);
   return PactActionReceipt.settle(p,PactActionReceipt.SKILL,receipt)?result:PactActionReceipt.WAIT;
  });
 }
 static String skillReceipt(ServerPlayer p,int token){
  var book=p.f_8906_==null?null:skillQuotes.get(p.f_8906_);
  return book==null?null:book.lookup(token);
 }
 static String buy(ServerPlayer p,int quoteKit,int id,int expected){
  var k=kit(p);
  if(k==null||k.id()!=quoteKit||id<1||id>5)return "Nghề hoặc chiêu đã đổi. Mở lại bảng.";
  int slot=id-1,r=rank(p,slot);var s=k.skills().get(slot);
  return switch(PactJobSkills.check(s,r,expected,skillLevel(p),spare(p))){
   case MAX -> "Chiêu đã đạt bậc tối đa.";
   case LEVEL -> "Chưa đủ cấp "+s.level(r)+".";
   case SP -> "Cần "+s.cost(r)+" SP để nâng.";
   case STALE -> "Bậc chiêu đã đổi. Xem lại trước khi nâng.";
   case OK -> {rememberPayment(p,k,slot,r);Pact.set(p,prefix(p,k)+"r"+slot,r+1);try{PactCollection.skill(p,k.id(),slot,r+1);}catch(RuntimeException ex){com.mojang.logging.LogUtils.getLogger().warn("Unable to record optional skill achievement",ex);}yield (r==0?"Đã học ":"Đã nâng ")+s.name()+" • Bậc "+(r+1);}
  };
 }
 static boolean bind(ServerPlayer p,int quoteKit,int id,int slot){
  var k=kit(p);
  if(k==null||k.id()!=quoteKit||id<1||id>4||slot<1||slot>4||!Pact.idle(p)||!active(p,id-1))return false;
  int[] current=new int[4];
  for(int i=0;i<4;i++)current[i]=bound(p,i);
  int[] next=PactSkillSlots.rebind(current,slot-1,id);
  for(int i=0;i<4;i++)Pact.set(p,prefix(p,k)+"key"+i,next[i]);
  return true;
 }
 static String resetShadow(ServerPlayer p,int quoteKit){
  if(quoteKit!=PactShadowCatalog.KIT||!shadow(p)||!Pact.idle(p)||PactRescue.fallen(p)||
     !free(p)||PactEncounter.room(p)!=null||PactShadowVeil.active(p)||
     PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactShadowDash.pending(p))return "Hiện không thể đặt lại SP của Ảnh Bộ.";
  int refund=0;
  for(int i=0;i<5;i++)refund+=PactShadowCatalog.spent(rank(p,i));
  if(refund==0)return "Chưa có SP nào để đặt lại.";
  if(!Isekai.book(p).spend(PactShadowCatalog.RESET_COINS))return "Không đủ 5.000 xu hoặc ví đang khóa.";
  reset(p);
  return "Đã hoàn "+refund+" SP • Đã trừ 5.000 xu";
 }
 static String resetCareer(ServerPlayer p,int quoteKit){
  if(shadow(p))return resetShadow(p,quoteKit);
  var k=kit(p);
  if(k==null||k.id()!=quoteKit||!Pact.idle(p)||PactRescue.fallen(p)||!free(p)||PactEncounter.room(p)!=null||charging.containsKey(p)||PactFlow.charging.containsKey(id(p))||PactCareerRuntime.bursting(p))
   return "Hiện không thể đặt lại SP của nghề này.";
  int refund=0;
  for(int i=0;i<5;i++)refund+=paid(p,k,i);
  if(refund==0)return "Chưa có SP nào để đặt lại.";
  if(!Isekai.book(p).spend(PactShadowCatalog.RESET_COINS))return "Không đủ 5.000 xu hoặc ví đang khóa.";
  reset(p);
  return "Đã hoàn "+refund+" SP • Đã trừ 5.000 xu";
 }
 static void reset(ServerPlayer p){
  var k=kit(p);if(k==null)return;
  String prefix=prefix(p,k);
  for(int i=0;i<5;i++){Pact.set(p,prefix+"r"+i,0);if(k.id()!=26)Pact.d(p).m_128473_(prefix+"paid"+i);}
  for(int i=0;i<4;i++)Pact.d(p).m_128473_(prefix+"key"+i);
 }
 static String detail(ServerPlayer p,int i){
  var k=kit(p);if(k==null||i<0||i>4)return "";
  var s=k.skills().get(i);int r=rank(p,i);var rows=new ArrayList<String>();
  if(s.shadowSlot()>=0)return shadowDetail(p,s,r);
  rows.add(role(p)+" • "+(s.ultimate()?"Chiêu cuối":"Chủ động")+" • Bậc "+r+"/"+s.maxRank());
  rows.add(s.effect().label+".");
  var signature=PactCareerSignature.design(k.id());
  rows.add(signature.name()+" • "+signature.condition());
  rows.add("Kiểu đánh: "+PactCareerCatalog.target(k.id(),i).label+" • "+(PactCareerCatalog.requiresTarget(k.id(),i)?"Cần mục tiêu":"Có thể tung khi không có quái"));
  if(s.ultimate()&&s.base()>0&&s.targets()>0)rows.add("Liên kích "+PactCareerBurstPlan.forKit(k.id()).hits().size()+" nhịp • Tổng sát thương gốc không đổi.");
  if(s.effect()==WARD&&branch(p)==14)rows.add("Nghề Kết giới còn tạo lớp hấp thụ sát thương.");
  if(s.base()>0)rows.add((s.effect()==HEAL||s.effect()==CLEANSE?"Hồi máu gốc: ":"Tổng lực gốc: ")+preview(r,j->s.stats(j).power()));
  if(s.duration()>0)rows.add("Thời gian: "+preview(r,j->s.stats(j).seconds()+(s.effect()==PET?6:0))+" giây");
  if(s.effect()==DASH)rows.add("Quãng lướt: "+compare(r,s.maxRank(),q->PactCareerCatalog.dashDistance(k.id(),q))+" ô • Có vật cản thì dừng.");
  if(s.effect()==SACRIFICE)rows.add("Chỉ thi triển khi còn trên 2 máu.");
  if(s.effect()==DETONATE||s.effect()==SHATTER||s.effect()==CORRODE||s.effect()==HUNT||s.effect()==AMBUSH||s.effect()==EXECUTE)
   rows.add("Đủ điều kiện: +25% lực; không tự cộng dồn.");
  if(s.effect()==VENOM)rows.add("Cấp Độc: "+preview(r,j->1+Math.min(2,(j-1)/4)));
  rows.add("MP: "+preview(r,j->s.stats(j).mana()));
  rows.add("Hồi chiêu gốc: "+preview(r,j->s.stats(j).cooldown())+" giây");
  int recovery=shadowRecovery(p);
  if(recovery>0)rows.add(String.format(Locale.ROOT,"Cây kỹ năng: −%.2f%% hồi chiêu",recovery/100.0));
  rows.add(s.range()==0?"Tác dụng lên bản thân":"Tầm "+s.range()+" ô"+(s.targets()>0?" • Tối đa "+s.targets()+" quái":" • Đồng đội trong tầm"));
  if(s.ultimate())rows.add("Tụ lực khoảng 1 giây • Phím chiêu cuối");
  else if(r>0){for(int j=0;j<4;j++)if(bound(p,j)==i+1)rows.add("Ô đang gán: "+(j+1));}
  rows.add(r==s.maxRank()?"Đã đạt bậc tối đa.":"Bậc "+(r+1)+": Cấp "+s.level(r)+" • "+s.cost(r)+" SP (còn "+spare(p)+")");
  PactEvolution.detail(p,i,rows);
  addSkillQuote(p,i+1,rows);
  return PactSkillInfo.encode(s.name(),rows);
 }
 private static String shadowDetail(ServerPlayer p,PactJobSkills.Skill s,int rank){
  int i=s.shadowSlot(), cap=s.maxRank();
  var rows=new ArrayList<String>();
  rows.add(rank==cap?"Ảnh Bộ • MAX":"Ảnh Bộ • Bậc "+rank+"/"+cap);
  switch(i){
   case 0 -> {rows.add("Ẩn hoàn toàn • bất tử • +15% tốc chạy. Không tấn công khi ẩn.");rows.add("Tự hết hoặc bấm lại để hiện; sau khi hiện mới hồi chiêu.");}
   case 1 -> {rows.add("Đâm 1 quái trong 5 ô. Xuyên giáp cho riêng đòn này.");rows.add("Xuyên giáp: "+compare(rank,cap,q->PactShadowCatalog.penetration(q))+" %");}
   case 2 -> {rows.add("Lướt 1,5 giây, dừng khi trúng; lan 2 ô, tối đa 4 quái.");rows.add("Quãng lướt: "+compare(rank,cap,q->Math.min(10,PactShadowCatalog.dash(q)+(PactEvolution.floor(p)>=500?1:0)))+" ô • Hụt giảm 30% hồi");}
   case 3 -> {rows.add("Dấu 15 giây • Tầm 10 ô • Sau 1 giây tốc biến tối đa 15 ô.");rows.add("Sau 0,5 giây liên trảm 5 nhát; ≥3 nhát: +25% tổng lực, −30% hồi.");}
   case 4 -> {rows.add("Giữ 1–3 giây, thả mới chém. Nón 7 ô, tối đa 4 quái.");rows.add("Vẽ sao 2 giây, chém 5 nhát 75% lực, kết ấn 25%.");rows.add("Không có quái lúc thả: giảm nửa hồi. Chuột phải hủy khi tụ.");}
  }
  if(i>=1)rows.add("Cần cầm vũ khí hợp lệ.");
  if(i==0)rows.add("Thời gian ẩn: "+compare(rank,cap,q->s.stats(q).seconds())+" giây");
  else rows.add((i>=3?"Tổng lực: ":"Lực gốc: ")+compare(rank,cap,q->s.stats(q).power()));
  rows.add("MP: "+compare(rank,cap,q->s.stats(q).mana()));
  rows.add("Hồi chiêu gốc: "+compare(rank,cap,q->s.stats(q).cooldown())+" giây");
  int recovery=shadowRecovery(p);
  if(recovery>0)rows.add(String.format(Locale.ROOT,"Cây kỹ năng: −%.2f%% hồi chiêu",recovery/100.0));
  rows.add(rank==cap?"MAX": "Bậc tiếp: Lv "+s.level(rank)+" • "+s.cost(rank)+" SP • Còn "+spare(p)+" SP");
  PactEvolution.detail(p,i,rows);
  addSkillQuote(p,i+1,rows);
  return PactSkillInfo.encode(s.name(),rows);
 }
 private static String compare(int rank,int cap,java.util.function.IntFunction<Number> f){
  Number a=f.apply(Math.max(1,rank));
  if(rank<=0||rank>=cap)return a.toString();
  Number b=f.apply(rank+1);
  return a.equals(b)?a.toString():a+" → "+b;
 }
 private static String preview(int rank,java.util.function.IntFunction<Number> value){
  Number current=value.apply(Math.max(1,rank));
  if(rank<=0||rank>=PactShadowCatalog.MAX)return current.toString();
  Number next=value.apply(rank+1);
  return current+(current.equals(next)?"":" → "+next);
 }
 static String label(ServerPlayer p,int i){
  var s=kit(p).skills().get(i);int r=rank(p,i);
  return s.name()+" • "+(r==s.maxRank()?"MAX":skillLevel(p)<s.level(r)?"Khóa Lv"+s.level(r):r==0?"Học · "+s.cost(r)+" SP":"Bậc "+r+"/"+s.maxRank());
 }
 static String lock(ServerPlayer p,int i){
  var s=kit(p).skills().get(i);int r=rank(p,i);
  return r==s.maxRank()?"MAX":skillLevel(p)<s.level(r)?"Cần Lv"+s.level(r):spare(p)<s.cost(r)?"Thiếu SP":(r==0?"Học":"Nâng")+" · "+s.cost(r)+" SP";
 }
 static boolean has(Mob m,String name){var fx=ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft",name));return fx!=null&&m.m_21124_(fx)!=null;}
 private static void castShadow(ServerPlayer p,int i,boolean release,int key){
  if(i==0&&PactShadowVeil.cancel(p))return;
  if(PactShadowDash.pending(p))return;
  if(!active(p,i)){PactWire.skillFailure(p,key,"Chưa học chiêu này hoặc chưa đủ cấp.");return;}
  boolean veil=PactShadowVeil.active(p);
  if(veil&&i!=2){PactWire.skillFailure(p,key,"Hãy hiện hình trước khi dùng chiêu.");return;}
  if(i>0&&!shadowWeapon(p)){PactWire.skillFailure(p,key,"Cần cầm vũ khí để dùng chiêu.");return;}
  if(PactShadowUltimate.active(p)){
   if(i==4&&release){PactShadowUltimate.release(p);PactWire.shadowHold(p,false);}
   return;
  }
  int tier=rank(p,i);var stats=PactShadowCatalog.stats(i,tier);
  if(i==3&&PactShadowMark.pending(p)){PactShadowMark.press(p,tier,veil);return;}
  int cd=shadowCooldownTicks(p,i);
  // A key edge inside the 5-tick guard must not trigger the client's 3s rejection lock.
  if(i==2&&cd>0&&PactEvolution.warming(p))return;
  boolean second=i==2&&cd>0&&PactEvolution.repeat(p);
  if(cd>0&&!second){PactWire.skillFailure(p,key,"Hồi chiêu còn "+((cd+19)/20)+" giây");return;}
  if(Pact.n(p,"mana")<stats.mana()){PactWire.skillFailure(p,key,"Thiếu MP nghề");return;}
  switch(i){
   case 0 -> {
    Pact.inc(p,"mana",-stats.mana());Pact.set(p,"shade",1);
    Isekai.cmd(p,"playsound minecraft:entity.evoker.prepare_summon master @s ~ ~ ~ 0.55 0.75");
    PactShadowVeil.start(p,stats.seconds(),()->shadowCooldownStart(p,0,stats.cooldown()*20));
    PactEvolution.paid(p,0);
    Isekai.bar(p,"Ẩn Thân • "+stats.seconds()+" giây");
   }
   case 1 -> {
    var target=PactShadowMark.target(p,5);
    if(target==null){PactWire.skillFailure(p,key,"Ngắm quái trong 5 ô.");return;}
    Pact.inc(p,"mana",-stats.mana());shadowCooldownStart(p,1,stats.cooldown()*20);Pact.combat(p);
    Pact.strike(p,target,piercing(stats.power(),target.m_21230_(),
      (float)target.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),PactShadowCatalog.penetration(tier)));
    PactShadowFxServer.play(p,PactShadowFxPlan.STAB,p.m_20182_(),target.m_20182_(),target.m_19879_(),12,0);
    PactEvolution.paid(p,1);
    Isekai.bar(p,"Ảnh sát đâm lén");
   }
   case 2 -> {
    if(!PactShadowDash.start(p,tier,veil,second)){PactWire.skillFailure(p,key,"Không có đường lướt an toàn.");return;}
    Pact.inc(p,"mana",-stats.mana());
   }
   case 3 -> {if(!PactShadowMark.pending(p)&&PactShadowMark.target(p,10)==null){PactWire.skillFailure(p,key,"Cần ngắm quái hợp lệ trong 10 ô để đánh dấu.");return;}if(PactShadowMark.press(p,tier,veil))PactEvolution.paid(p,3);}
   case 4 -> {if(!release&&PactShadowUltimate.press(p,tier))PactWire.shadowHold(p,true);}
   default -> {}
  }
 }
 // Invert the normal armor curve for this one attack. Status effects and other mitigation still apply.
 private static float afterArmor(float hit,float armor,float toughness){
  float effective=Math.max(armor*.2f,Math.min(20f,armor-hit/(2f+toughness/4f)));
  return hit*(1f-Math.min(20f,effective)/25f);
 }
 static float piercing(float hit,float armor,float toughness,int percent){
  if(armor<=0||percent<=0)return hit;
  float goal=afterArmor(hit,armor*(100-percent)/100f,toughness),lo=hit,hi=hit*5f;
  for(int i=0;i<18;i++){float mid=(lo+hi)*.5f;if(afterArmor(mid,armor,toughness)<goal)lo=mid;else hi=mid;}
  return (lo+hi)*.5f;
 }
 static void cast(ServerPlayer p,int slot,boolean release,int key){
  if(!canCast(p)||PactFlow.charging.containsKey(id(p))||charging.containsKey(p))return;
  if(Star.srv==null)Star.srv=p.m_20194_();
  var k=kit(p);
  int i=slot==15?4:slot;
  if(k!=null&&k.id()==PactShadowCatalog.KIT){if(i>=0&&i<=4)castShadow(p,i,release,key);return;}
  if(k==null||!active(p,i)){PactWire.skillFailure(p,key,"Chưa học kỹ năng hoặc chưa thể thi triển ở đây.");return;}
  var s=k.skills().get(i);var e=s.effect();int r=rank(p,i),branch=branch(p);var stats=s.stats(r);int duration=stats.seconds();
  if(s.ultimate()&&release&&!PactCareerRuntime.acceptRelease(p))return;
  var mobs=targets(p,s);
  int expiry=expiry(p,i);
  boolean treeTarget=branch>=0&&PactTreeCooldown.exactTargets(p,slot,branch,s.ultimate(),mobs);
  if(expiry>now()&&e==CLEANSE&&PactTreeRemaining.earlyAllyCleanse(p,slot,stats.mana())){Isekai.bar(p,"Đã thanh tẩy độc cho đồng đội");return;}
  if(expiry>now()){PactWire.skillFailure(p,key,"Hồi chiêu còn "+(expiry-now())+" giây");return;}
  if(PactCareerCatalog.requiresTarget(k.id(),i)&&mobs.isEmpty()){PactWire.skillFailure(p,key,"Cần mục tiêu hợp lệ trong tầm để dùng "+s.name()+".");return;}
  if(e==SACRIFICE&&p.m_21223_()<=2){PactWire.skillFailure(p,key,"Cần trên 2 máu để dùng chiêu.");return;}
  var technique=treeTarget?PactTreeTechnique.prepare(p,branch,s.ultimate(),mobs):null;
  var payment=technique==null?null:technique.plan(stats.mana());
  int mana=payment==null?stats.mana():payment.paid();
  if(Pact.n(p,"mana")<mana){PactWire.skillFailure(p,key,"Thiếu MP nghề");return;}
  if(s.ultimate()&&!release){
   PactCareerRuntime.armCharge(p);
   if(k.id()>=6&&k.id()<24){PactFlow.charge(p);PactTreeCharge.begin(p,branch,mobs);}
   else{charging.put(p,new Charge(k.id(),Star.tick,p.m_284548_(),p.m_20182_()));Isekai.bar(p,"Đang tụ lực • "+s.name());}
   return;
  }
  boolean accelerated=s.ultimate()&&PactTreeCharge.matchingRelease(p,branch,mobs);
  if(s.ultimate()&&PactCareerRuntime.bursting(p))return;
  int first=mobs.isEmpty()?-1:mobs.get(0).m_19879_();
  var design=PactCareerSignature.design(k.id());
  var reward=design.reward();boolean armed=(!design.sameTarget()||first>=0)&&PactCareerRuntime.ready(p,i,first);
  int actualCooldown=careerCooldownStart(p,i,stats.cooldown()*20);
  Pact.inc(p,"mana",-mana);if(technique!=null)technique.pay(payment);
  Pact.combat(p);
  boolean success=false,landed=false;
  int flags=Pact.n(p,"pet")>now()?PactCareerSignature.PET:0,landedCount=0;
  if(p.m_21223_()<=p.m_21233_()*.60f)flags|=PactCareerSignature.LOW;
  boolean hidden=p.m_21124_(MobEffects.f_19609_)!=null;
  if(hidden)flags|=PactCareerSignature.HIDDEN;
  if(e==SACRIFICE){p.m_21153_(p.m_21223_()-2);flags|=PactCareerSignature.LOW;}
  if(armed&&reward==PactCareerSignature.Reward.GUARD&&(e==WARD||e==RESOLVE||e==TAUNT)){
   int safeLimit=s.ultimate()?20:Math.max(duration,(int)(stats.cooldown()*.85/2)-1);
   duration=Math.min(safeLimit,duration+design.amount());
  }
  if(armed&&reward==PactCareerSignature.Reward.CONTROL&&(e==ROOT||e==FROST))duration=e==ROOT?Math.min(3,duration+design.amount()):Math.min(9,duration+design.amount());
  if(e==VEIL){fx(p,"invisibility",duration);Pact.set(p,"shade",1);flags|=PactCareerSignature.HIDDEN;success=true;}
  if(e==DASH){boolean moved=PactCareerRuntime.dash(p,k.id(),r);if(moved)flags|=PactCareerSignature.MOVE;success|=moved;}
  if(e==FOCUS){Isekai.fx(p,"strength",duration,r>=8?1:0);flags|=PactCareerSignature.GUARD;success=true;}
  if(e==TAUNT||e==RESOLVE){Isekai.fx(p,"resistance",duration,r>=7?1:0);flags|=PactCareerSignature.GUARD;success=true;}
  int art=branch;
  if(e==PET){
   Pact.set(p,"pet",now()+duration+6);Pact.set(p,"petType",art==10?10:art==15?15:16);
   flags|=PactCareerSignature.PET;success=true;
  }
  float power=stats.power();
  if(armed&&reward==PactCareerSignature.Reward.DAMAGE)power*=1+design.amount()/100f;
  if(armed&&reward==PactCareerSignature.Reward.HEAL&&(e==HEAL||e==CLEANSE))power*=1+design.amount()/100f;
  var room=Pact.inSkillTower(p)?PactEncounter.room(p):null;
  boolean teamEffect=e==HEAL||e==CLEANSE||e==WARD||e==HASTE||e==INSPIRE;
  boolean extraAid=armed&&(reward==PactCareerSignature.Reward.HEAL||reward==PactCareerSignature.Reward.HASTE);
  var party=!(teamEffect||extraAid)?List.<ServerPlayer>of():room==null?Pact.team(p,false).isEmpty()?List.of(p):Pact.mates(p):
   room.party.stream().map(id->p.m_20194_().m_6846_().m_11259_(id)).filter(Objects::nonNull).toList();
  int aidRange=teamEffect?s.range():Math.max(8,Math.min(13,s.range()));
  var friends=party.stream().filter(q->p.m_20280_(q)<=aidRange*aidRange&&(p==q||p.m_142582_(q))&&
   (room==null?Pact.close(p,q)&&PactEncounter.room(q)==null:q.m_6084_()&&!PactRescue.fallen(q)
     &&q.m_284548_()==p.m_284548_()&&PactEncounter.room(q)==room)).limit(5).toList();
  for(var q:friends){
   if(e==HEAL||e==CLEANSE){
    boolean poison=q.m_21124_(MobEffects.f_19614_)!=null;float before=q.m_21223_();
    if(e==CLEANSE)PactTreeRemaining.careerCleanse(p,q,slot,actualCooldown);
    wildHeal(p,q,Math.min(PactTreeEffects.allyHeal(p,q,power),q.m_21233_()*(s.ultimate()?.45f:.30f)));
    if(q.m_21223_()>before||poison&&q.m_21124_(MobEffects.f_19614_)==null){success=true;flags|=PactCareerSignature.AID;}
   }else if(e==WARD||e==HASTE||e==INSPIRE){
    Isekai.fx(q,e==WARD?"resistance":e==HASTE?"speed":"strength",duration,r>=7?1:0);
    success=true;flags|=PactCareerSignature.AID;
    if(e==WARD){flags|=PactCareerSignature.GUARD;if(q!=p){Pact.set(q,"ward",now()+duration);Pact.d(q).m_128359_("by",Pact.uuid(p));}}
   }
  }
  if(e==WARD&&art==14)PactTreeAid.support(p,friends,14);
  if(e==HEAL)for(var q:PactTreeRemaining.extendedHeal(p,friends,party)){
   float before=q.m_21223_();wildHeal(p,q,Math.min(power,q.m_21233_()*(s.ultimate()?.45f:.30f)));
   if(q.m_21223_()>before){success=true;flags|=PactCareerSignature.AID;}
  }
  int cycle=Math.floorMod(Pact.n(p,"career1.element"),3);
  if(e==ELEMENT)Pact.set(p,"career1.element",(cycle+1)%3);
  boolean multiBurst=s.ultimate()&&s.targets()>0&&power>0;
  var delayed=new ArrayList<PactCareerRuntime.Damage>();
  var visualTargets=new ArrayList<Mob>();
  float firstSlice=multiBurst?PactCareerRuntime.firstFraction(k.id()):1f;
  int impactIndex=0;
  for(var m:mobs){
   if(!PactShadowDash.eligible(p,m)||!p.m_142582_(m))continue;
   float hitPower=PactCareerCatalog.share(power,mobs.size(),impactIndex++);
   boolean bonus=switch(e){
    case DETONATE -> m.m_6060_();
    case SHATTER -> has(m,"slowness");
    case CORRODE -> has(m,"poison");
    case HUNT -> has(m,"glowing");
    case AMBUSH -> hidden;
    case EXECUTE -> m.m_21223_()<m.m_21233_()*.35f;
    default -> false;
   };
   if(e==BURN||e==ELEMENT&&cycle==0)m.m_20254_(duration);
   if(e==FROST||e==ROOT||e==ELEMENT&&cycle==1)PactTreeTechnique.debuff(technique,p,m,"slowness",duration,e==ROOT?Math.min(5,2+r/3):r>=8?2:1);
   if(e==VENOM)PactTreeTechnique.debuff(technique,p,m,"poison",duration,Math.min(2,(r-1)/4));
   if(e==MARK)Pact.debuff(m,"glowing",duration,0);
   if(e==WEAKEN||e==ELEMENT&&cycle==2)Pact.debuff(m,"weakness",duration,0);
   if(e==TAUNT){m.m_6710_(p);flags|=PactCareerSignature.GUARD;}
   if(e==PUSH||e==PULL){
    double dx=m.m_20185_()-p.m_20185_(),dz=m.m_20189_()-p.m_20189_(),len=Math.max(1,Math.hypot(dx,dz)),force=(e==PUSH?.60:-.48)/len;
    // Do not displace scripted tower bosses or mobs across their room boundary.
    if(!m.m_19880_().contains("ik_chief")&&!m.m_19880_().contains("ik_boss")){
     m.m_5997_(dx*force,.13,dz*force);m.f_19864_=true;
    }
   }
   if(armed&&reward==PactCareerSignature.Reward.CONTROL&&e!=ROOT&&e!=FROST)Pact.debuff(m,"slowness",Math.min(2,design.amount()),1);
   if(m.m_6060_())flags|=PactCareerSignature.STATUS|PactCareerSignature.BURN;
   if(has(m,"slowness"))flags|=PactCareerSignature.STATUS|PactCareerSignature.CHILL;
   if(has(m,"poison"))flags|=PactCareerSignature.STATUS|PactCareerSignature.POISON;
   if(has(m,"glowing"))flags|=PactCareerSignature.STATUS|PactCareerSignature.MARK;
   if(has(m,"weakness"))flags|=PactCareerSignature.STATUS;
   float before=m.m_21223_();
   var bossLife=Titan.alive.get(m);long bossBefore=bossLife==null?0:bossLife.hp;
   float total=hitPower*(bonus?1.25f:1);
   int pierce=(e==PIERCE?10+(r-1)*35/9:0)+(armed&&reward==PactCareerSignature.Reward.PIERCE?design.amount():0);
   if(pierce>0)total=piercing(total,m.m_21230_(),(float)m.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),Math.min(60,pierce));
   Pact.strike(p,m,total*firstSlice);
   if(multiBurst&&m.m_6084_())delayed.add(new PactCareerRuntime.Damage(m,total));
   if(m.m_21223_()<before){landed=true;landedCount++;flags|=PactCareerSignature.HIT;}
   // Visual contact is based on the real result, not the candidate aim list.
   // Keep combat bookkeeping/formula unchanged, including virtual boss HP.
   boolean control=power<=0&&switch(e){
    case TAUNT->m.m_5448_()==p;
    case FROST,ROOT->has(m,"slowness");case VENOM->has(m,"poison");
    case MARK->has(m,"glowing");case WEAKEN->has(m,"weakness");
    case PUSH,PULL->!m.m_19880_().contains("ik_chief")&&!m.m_19880_().contains("ik_boss");
    default->false;};
   if(m.m_21223_()<before||bossLife!=null&&bossLife.hp<bossBefore||control)visualTargets.add(m);
  }
  if(landedCount>=2)flags|=PactCareerSignature.MULTI;
  success|=landed||multiBurst&&!delayed.isEmpty();
  if(multiBurst)PactCareerRuntime.burst(p,s.range(),delayed);
  if(e==AMBUSH&&hidden)p.m_21195_(MobEffects.f_19609_);
  if(e==DRAIN&&landed||armed&&reward==PactCareerSignature.Reward.DRAIN&&landed){
   float fraction=armed&&reward==PactCareerSignature.Reward.DRAIN?.24f:.17f;
   PactFlow.heal(p,p,Math.min(p.m_21233_()*fraction,Math.max(2,power*.18f)));
  }
  if(armed&&success){
   if(reward==PactCareerSignature.Reward.MANA)Pact.set(p,"mana",Math.min(manaCap(p),Pact.n(p,"mana")+Math.min(mana-1,mana*design.amount()/100)));
   if(reward==PactCareerSignature.Reward.RECOVERY){actualCooldown=careerCooldownStart(p,i,stats.cooldown()*20*(100-design.amount())/100);}
   if(reward==PactCareerSignature.Reward.GUARD&&e!=WARD&&e!=RESOLVE&&e!=TAUNT)Isekai.fx(p,"resistance",design.amount(),0);
   if(reward==PactCareerSignature.Reward.HASTE)for(var q:friends)Isekai.fx(q,"speed",design.amount(),0);
   if(reward==PactCareerSignature.Reward.HEAL&&e!=HEAL&&e!=CLEANSE)for(var q:friends)
    wildHeal(p,q,Math.min(q.m_21233_()*.18f,Math.max(4,power*.08f)));
  }
  if(success&&duration>0)PactCareerRuntime.effect(p,i,duration+(e==PET?6:0));
  if(landed&&technique!=null)technique.landed(stats.mana());
  PactEvolution.paid(p,i);
  if(s.ultimate())PactTreeCharge.landed(p,accelerated,landed);
  String combo=PactCareerRuntime.complete(p,i,success,flags,first,armed);
  if(Boolean.getBoolean("isekai.career0329.server"))System.out.println("CAREER0329 FX DISPATCH kit="+k.id()+" slot="+i+" contacts="+visualTargets.size()+" range="+s.range());
  PactCareerVisualServer.play(p,k.id(),i,p.m_20154_(),s.range(),visualTargets,multiBurst?PactCareerBurstPlan.forKit(k.id()).duration():14,friends);
  if(p.f_8906_!=null){Guild.hit(p,24);if(Pact.inSkillTower(p))Guild.hit(p,67);}
  Isekai.bar(p,s.name()+" • "+combo);
 }
}

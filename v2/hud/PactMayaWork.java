package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Co-op board in the existing Harbor server-authoritative UI. No economy changes. */
final class PactMayaWork {
 static final String KEY="mayaWorkV1";
 static final String[] DECOR={"Biển gỗ đào","Giàn hoa","Đèn lồng"};
 static final String[] BLOCKS={"cherry_planks","flowering_azalea","lantern"};
 static CompoundTag compound(CompoundTag t,String k){
  if(t.m_128441_(k)&&!t.m_128425_(k,10))throw new IllegalArgumentException("work compound");
  return t.m_128469_(k);
 }
 static CompoundTag all(ServerPlayer p){return compound(Pact.db(p).root,KEY);}
 static CompoundTag owner(ServerPlayer p,UUID id){return compound(all(p),id.toString());}
 static PactMayaWorkPlan read(CompoundTag row,String key,UUID id){
  if(!row.m_128441_(key))return null;
  if(!row.m_128425_(key,8))throw new IllegalArgumentException("work record type");
  var plan=PactMayaWorkPlan.decode(row.m_128461_(key));
  if(!ownerId(plan,id))throw new IllegalArgumentException("work owner");
  return plan;
 }
 static boolean ownerId(PactMayaWorkPlan plan,UUID id){return plan.owner().equals(id);}
 static PactMayaWorkPlan get(ServerPlayer p,UUID id){return read(owner(p,id),"current",id);}
 static String safeName(String raw){return raw!=null&&raw.matches("[A-Za-z0-9_]{1,16}")?raw:"Bạn đồng hành";}
 static String name(ServerPlayer p,UUID id){
  var online=p.m_20194_().m_6846_().m_11259_(id);
  if(online!=null)return safeName(online.m_36316_().getName());
  String stored=owner(p,id).m_128461_("name");
  return stored.matches("[A-Za-z0-9_]{1,16}")?stored:"Bạn đã rời máy chủ";
 }
 static String contributor(ServerPlayer p,CompoundTag row,UUID id){
  var online=p.m_20194_().m_6846_().m_11259_(id);
  if(online!=null)return safeName(online.m_36316_().getName());
  String saved=compound(row,"names").m_128461_(id.toString());
  return saved.matches("[A-Za-z0-9_]{1,16}")?saved:"Bạn đã rời máy chủ";
 }
 static void rememberName(CompoundTag row,ServerPlayer p){
  var names=compound(row,"names");
  String n=p.m_36316_().getName();if(n.matches("[A-Za-z0-9_]{1,16}"))names.m_128359_(p.m_20148_().toString(),n);
  row.m_128365_("names",names);
 }
 static void save(ServerPlayer actor,PactMayaWorkPlan plan,ServerPlayer guest){
  var root=all(actor);var row=compound(root,plan.owner().toString()).m_6426_();
  row.m_128359_("current",plan.encode());if(plan.complete())row.m_128359_("last"+plan.task(),plan.encode());
  if(plan.owner().equals(actor.m_20148_()))row.m_128359_("name",safeName(actor.m_36316_().getName()));
  rememberName(row,actor);if(guest!=null)rememberName(row,guest);
  // Bound name history to the latest result of each task and current plan.
  var keep=new HashSet<UUID>();keep.add(plan.owner());
  keep.addAll(plan.helpers());keep.addAll(plan.contributors());
  for(int i=0;i<PactMayaWorkPlan.NAMES.length;i++){var old=read(row,"last"+i,plan.owner());if(old!=null){keep.addAll(old.helpers());keep.addAll(old.contributors());}}
  var names=compound(row,"names");for(String key:new ArrayList<>(names.m_128431_()))try{if(!keep.contains(UUID.fromString(key)))names.m_128473_(key);}catch(IllegalArgumentException invalid){names.m_128473_(key);}
  root.m_128365_(plan.owner().toString(),row);Pact.world(actor).m_128365_(KEY,root);
 }
 static boolean safe(ServerPlayer p){return Star.free(p)&&PactEstate.active(p)&&PactWire.uiCurrent(p,p.f_8906_);}
 static boolean village(ServerPlayer p){
  return safe(p)&&PactEstate.here(p)&&PactEstate.status(new PactBloom(Pact.db(p).root,p.m_20148_().toString()))==33;
 }
 static boolean at(ServerPlayer p,int site){
  if(!village(p)||site<0||site>=PactEstate.DEST.length)return false;
  int[] pos=PactEstate.DEST[site];
  return Math.abs(p.m_20186_()-286)<=3&&Math.hypot(p.m_20185_()-pos[0]-.5,p.m_20189_()-PactVale.Z-pos[1]-.5)<=2;
 }
 static String requiredTool(PactMayaWorkPlan plan){
  if(plan.progress()==1)switch(plan.task()){
   case 3:return "wheat";case 4:return "wheat_seeds";case 5:return "pumpkin_seeds";
   case 6:return "fishing_rod";case 7:return "lantern";
  }
  if(plan.progress()==2)switch(plan.task()){
   case 3:return "water_bucket";case 4:return "carrot";case 6:return "cod";
  }
  if(plan.task()==0&&plan.progress()==1)return "water_bucket";
  if(plan.task()==1&&plan.progress()==1)return "oak_planks";
  if(plan.task()==2&&plan.progress()==2)return "lantern";
  return "";
 }
 static String toolLabel(String tool){return switch(tool){case "wheat"->"lúa mì";case "wheat_seeds"->"hạt lúa mì";case "pumpkin_seeds"->"hạt bí";case "carrot"->"cà rốt";case "cod"->"cá tuyết sống";case "fishing_rod"->"cần câu";case "water_bucket"->"xô nước";case "oak_planks"->"ván sồi";case "lantern"->"đèn lồng";default->"";};}
 static boolean hasTool(ServerPlayer p,String tool){
  var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft",tool));
  var held=p.m_21205_();return item!=null&&!held.m_41619_()&&held.m_41720_()==item;
 }
 static String coordinates(int site){int[] q=PactEstate.DEST[site];return "X "+q[0]+" • Z "+(PactVale.Z+q[1]);}
 static String start(ServerPlayer p,int task,PactMayaWorkPlan expected){
  if(!at(p,4))return "Đến chợ Tân làng • "+coordinates(4);
  var old=get(p,p.m_20148_());
  if(!Objects.equals(old,expected)||old!=null&&!old.complete())return "Bảng đã đổi hoặc còn việc đang làm";
  if(task<0||task>=PactMayaWorkPlan.NAMES.length)return "Việc không hợp lệ";
  save(p,PactMayaWorkPlan.begin(p.m_20148_(),task),null);return "Đã nhận việc • đi bộ theo chỉ dẫn";
 }
 static final String[] WINDS={"Bắc (−Z)","Đông (+X)","Nam (+Z)","Tây (−X)"};
 static final String[] CLUES={"Ngược hướng tăng Z","Phía mặt trời mọc","Cùng hướng tăng Z","Phía mặt trời lặn"};
 static final int[][] WIND_VECTOR={{0,-1},{1,0},{0,1},{-1,0}};
 static String signalWind(ServerPlayer p,UUID id,PactMayaWorkPlan expected){
  var current=get(p,id);
  if(current==null||!current.equals(expected)||!current.needsWind()||!current.mayHelp(p.m_20148_())||!at(p,6))return "Đến đúng bến và mở lại bảng việc";
  int[] pos=PactEstate.DEST[6],dir=WIND_VECTOR[current.wind()];
  double x=pos[0]+.5,z=PactVale.Z+pos[1]+.5;
  PactSignals.particle(p,PactSignals.BLUE,x,286.55,z,3);
  for(int n=1;n<=3;n++)PactSignals.particle(p,PactSignals.GOLD,x+dir[0]*n*.5,286.55,z+dir[1]*n*.5,2);
  return "Dải phao: từ đốm gốc đến ba đốm hướng gió • "+CLUES[current.wind()];
 }
 static String step(ServerPlayer p,UUID id,PactMayaWorkPlan expected){return step(p,id,expected,-1);}
 static String step(ServerPlayer p,UUID id,PactMayaWorkPlan expected,int answer){
  var current=get(p,id);
  if(current==null||!current.equals(expected)||current.complete())return "Bảng đã đổi • xem lại";
  if(!current.mayHelp(p.m_20148_()))return "Chủ việc chưa cấp quyền giúp";
  if(!at(p,current.site()))return "Đến đúng nơi • "+coordinates(current.site());
  if(current.needsWind()&&!current.correctWind(answer))return answer<0?"Đọc dải phao và chọn hướng gió":"Chưa đúng hướng • xem lại dải phao, không mất gì";
  if(!current.needsWind()&&answer!=-1)return "Bảng việc đã đổi";
  String tool=requiredTool(current);
  if(!tool.isEmpty()&&!hasTool(p,tool))return "Cầm "+toolLabel(tool)+" trong tay chính";
  var next=current.step(p.m_20148_(),current.site());if(next==current)return "Không thể thực hiện";
  save(p,next,null);
  if(next.task()==7&&next.progress()==3)try{
   int[] dock=PactEstate.DEST[6];
   for(var watcher:p.m_20194_().m_6846_().m_11314_()){
    if(watcher.m_284548_()!=p.m_284548_()||watcher.m_20275_(dock[0],286,PactVale.Z+dock[1])>256)continue;
    for(int i=-4;i<=4;i++)PactSignals.particle(watcher,PactSignals.GOLD,dock[0]+.5+i,289-.06*i*i,PactVale.Z+dock[1]+.5,3);
   }
  }catch(RuntimeException disconnected){/* Progress is already committed. */}
  // Visible short effect for nearby participants only; never modify crops,
  // inventory, strength, economy or a player's blocks on a work step.
  int[] pos=PactEstate.DEST[current.site()];
  for(var other:p.m_20194_().m_6846_().m_11314_())
   if(other.m_284548_()==p.m_284548_()&&other.m_20280_((net.minecraft.world.entity.Entity)p)<256)try{
    PactSignals.particle(other,current.site()==5?PactSignals.BLUE:PactSignals.GOLD,pos[0]+.5,286.6,PactVale.Z+pos[1]+.5,10);
   }catch(RuntimeException disconnected){/* committed work is not undone for a visual packet */}
  return next.complete()?"Hoàn thành • mở lựa chọn trang trí":"Đã góp việc • "+next.action();
 }
 static String permission(ServerPlayer p,UUID guest,boolean allow,PactMayaWorkPlan expected){
  if(!village(p))return "Đến Tân làng";
  var old=get(p,p.m_20148_());if(old==null||!old.equals(expected)||old.complete())return "Bảng đã đổi";
  var target=p.m_20194_().m_6846_().m_11259_(guest);
  if(allow&&(target==null||!village(target)))return "Bạn cần cùng ở Tân làng";
  var next=old.permission(p.m_20148_(),guest,allow);
  if(next==old)return "Không đổi quyền";
  save(p,next,allow?target:null);return allow?"Đã cấp quyền giúp việc • không gồm xây/kho":"Đã thu quyền giúp việc";
 }
 static boolean finished(ServerPlayer p,UUID id){
  var row=owner(p,id);for(int i=0;i<PactMayaWorkPlan.NAMES.length;i++){var r=read(row,"last"+i,id);if(r!=null&&r.complete())return true;}return false;
 }
 static int decor(ServerPlayer p,UUID id){
  var row=owner(p,id);if(!row.m_128441_("decor"))return -1;
  if(!row.m_128425_("decor",3))throw new IllegalArgumentException("decor type");
  int v=row.m_128451_("decor");if(v<-1||v>=BLOCKS.length)throw new IllegalArgumentException("decor");
  return v;
 }
 static BlockState block(int choice){return Island.block(choice<0?"air":BLOCKS[choice]);}
 static String decorate(ServerPlayer p,int expected,int choice){
  if(choice<-1||choice>=BLOCKS.length||!safe(p)||!finished(p,p.m_20148_()))return "Cần hoàn thành một việc";
  // Re-read the authenticated owner's plot, not a client-supplied plot.
  var b=new PactBloom(Pact.db(p).root,p.m_20148_().toString());int plot=b.g("plot8"),id=plot+6;
  if(plot<1||plot>5||PactIsles.current(p)!=id||PactIsles.state(b,id)!=9)return "Đứng tại nhà riêng đã xây";
  var l=p.m_284548_();var pos=PactIsles.pos(id,4,1,9);
  if(!l.m_46749_(pos)||!l.m_46749_(pos.m_7495_())||!l.m_6857_().m_61937_(pos)||l.m_7702_(pos)!=null||l.m_8055_(pos.m_7495_()).m_60795_())return "Vị trí không an toàn";
  int prior=decor(p,p.m_20148_());if(prior!=expected)return "Trang trí đã đổi • xem lại";
  var previous=owner(p,p.m_20148_());
  if(prior>=0&&(!previous.m_128425_("decorPlot",3)||previous.m_128451_("decorPlot")!=plot))return "Không khớp nhà đã ghi • giữ nguyên";
  BlockState before=l.m_8055_(pos),after=block(choice);
  // Only an empty location or the exact block recorded as our own previous
  // decoration is eligible. Existing user builds and block entities are untouched.
  if(!before.m_60795_()&&(prior<0||!before.equals(block(prior))))return "Vị trí có công trình khác • giữ nguyên";
  if(before.equals(after)&&prior==choice)return "Đã có lựa chọn này";
  if(!before.equals(after)&&!l.m_7731_(pos,after,2))return "Không thể đặt trang trí";
  try{
   var root=all(p);var row=compound(root,p.m_20148_().toString()).m_6426_();
   row.m_128405_("decor",choice);row.m_128405_("decorPlot",plot);
   var plan=read(row,"current",p.m_20148_());
   if(plan!=null&&plan.complete()){var styled=plan.decorate(p.m_20148_(),choice);row.m_128359_("current",styled.encode());row.m_128359_("last"+styled.task(),styled.encode());}
   root.m_128365_(p.m_20148_().toString(),row);Pact.world(p).m_128365_(KEY,root);
  }catch(RuntimeException e){if(l.m_8055_(pos).equals(after))l.m_7731_(pos,before,2);return "Không lưu được • giữ nguyên";}
  return choice<0?"Đã cất đúng trang trí":"Đã đổi diện mạo nhà riêng";
 }
 static void action(PactHarbor h,String name,String detail,java.util.function.Supplier<String> run){
  h.row(name,detail,()->{try{return run.get();}catch(RuntimeException malformed){return "Không xác minh được bảng • xem lại";}});
 }
 static void render(PactHarbor h){
  var p=h.p;UUID me=p.m_20148_();
  if(h.workOwner==null)h.workOwner=me;
  action(h,"Việc của tôi","Bảng công việc • chơi đơn hoặc cùng bạn",()->{h.workOwner=me;return "";});
  try{
   UUID id=h.workOwner;var plan=get(p,id);
   if(!id.equals(me)&&(plan==null||!plan.mayHelp(me))){h.workOwner=me;h.info("Quyền đã đổi","Mở lại việc của bạn");return;}
   if(id.equals(me)){
    for(String key:all(p).m_128431_()){
     UUID other;try{other=UUID.fromString(key);}catch(IllegalArgumentException invalid){continue;}
     if(other.equals(me))continue;
     var invited=get(p,other);
     if(invited!=null&&!invited.complete()&&invited.helpers().contains(me))
      action(h,"Giúp "+name(p,other),PactMayaWorkPlan.NAMES[invited.task()],()->{h.workOwner=other;return "";});
    }
    if(plan==null||plan.complete()){
     int period=VillageHours.phase(p.m_284548_().m_46468_()),suggest=PactMayaWorkPlan.suggested(p.m_284548_().m_46471_(),period);
     int day=(int)Math.floorMod(p.m_284548_().m_46468_()/24000L,4L);
     int seasonal=p.m_284548_().m_46471_()?new int[]{6,5,4,6}[day]:new int[]{3,4,5,7}[day];
     h.info("Việc trong ngày",PactMayaWorkPlan.NAMES[seasonal]+" • tự chọn, không mất tiến độ");
     h.info("Gợi ý theo buổi và thời tiết",VillageHours.PERIOD[period]+" • "+PactMayaWorkPlan.NAMES[suggest]+" • mọi việc đều còn mở");
    }
    if(plan==null||plan.complete())for(int i=0;i<PactMayaWorkPlan.NAMES.length;i++){
     int task=i;action(h,PactMayaWorkPlan.NAMES[i],"Nhận tại chợ • "+coordinates(4),()->start(p,task,plan));
    }
   }
   if(plan!=null){
    h.info("Việc của "+name(p,id),PactMayaWorkPlan.NAMES[plan.task()]+" • "+plan.progress()+"/4");
    if(!plan.complete()){
     String tool=requiredTool(plan);
     if(plan.needsWind()){
      action(h,"Xem dải phao tại bến",coordinates(6)+" • ánh đèn + gợi ý chữ",()->signalWind(p,id,plan));
      for(int i=0;i<4;i++){int direction=i;action(h,"Chọn "+WINDS[i],"Hướng từ đốm gốc đến 3 đốm",()->step(p,id,plan,direction));}
     }else action(h,plan.action(),coordinates(plan.site())+(tool.isEmpty()?"":" • cầm "+toolLabel(tool)+" (không mất)"),()->step(p,id,plan));
    }
    var row=owner(p,id);
    for(int i=0;i<plan.contributors().size();i++)h.info("Bước "+(i+1)+" • đã góp",contributor(p,row,plan.contributors().get(i)));
    if(id.equals(me)&&!plan.complete()){
     for(UUID guest:plan.helpers())action(h,"Thu quyền "+contributor(p,row,guest),"Chỉ quyền giúp việc",()->permission(p,guest,false,plan));
     for(var guest:p.m_20194_().m_6846_().m_11314_())if(guest!=p&&village(guest)&&!plan.helpers().contains(guest.m_20148_()))
      action(h,"Mời "+safeName(guest.m_36316_().getName()),"Cấp quyền giúp việc • không xây/kho",()->permission(p,guest.m_20148_(),true,plan));
    }
   }
   if(id.equals(me)){
    for(int i=0;i<PactMayaWorkPlan.NAMES.length;i++){var last=read(owner(p,me),"last"+i,me);if(last!=null)h.info("Chiến tích "+PactMayaWorkPlan.NAMES[i],"Hoàn thành "+last.contributors().size()+"/4 bước");}
    if(finished(p,me)){
     int prior=decor(p,me);
     h.info("Trang trí nhà riêng",prior<0?"Chưa đặt":DECOR[prior]);
     h.info("Xem trước","Một điểm ở sân • chỉ đặt nếu trống hoặc đúng trang trí cũ");
     for(int i=0;i<3;i++){int choice=i;action(h,DECOR[choice],"Áp dụng tại nhà riêng",()->decorate(p,prior,choice));}
     if(prior>=0)action(h,"Cất trang trí","Khôi phục đúng điểm đã đổi",()->decorate(p,prior,-1));
    }
   }
  }catch(RuntimeException malformed){h.info("Bảng không đọc được","Giữ nguyên dữ liệu • báo quản trị");}
  action(h,"Nhà vườn","Quay về",()->{h.tab=4;return "";});
 }
}

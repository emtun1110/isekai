package vn.isekai;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Per-player server-side appraisal sessions. Client selections are never sale authority. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactAppraisalShop {
 static final int SLOTS=41, MAX_SLOTS=105, SESSION_TTL=2400, QUOTE_TTL=400, PACKET_LIMIT=512*1024;
 record View(int slot,ItemStack item,int price,int rank,String reason,String detail){boolean sale(){return slot<36&&!item.m_41619_()&&reason.isEmpty()&&price>0;}}
 record Frame(int client,int session,int revision,int quote,boolean confirm,int coins,String message,List<Integer> selected,List<View> views,int offset,int total){
  Frame(int client,int session,int revision,int quote,boolean confirm,int coins,String message,List<Integer> selected,List<View> views){this(client,session,revision,quote,confirm,coins,message,selected,views,0,views.size());}
 }
 private record Capture(List<View> views,List<ItemStack> refs){}
 static final class Session {
  final int client,id;final net.minecraft.server.level.ServerLevel level;int revision=1;long expiry;String message="Chọn món để định giá tự động.";Capture inventory;
  final LinkedHashSet<Integer> selected=new LinkedHashSet<>();PactAppraisal.Quote quote;
  Session(int client,int id,long expiry,Capture inventory,net.minecraft.server.level.ServerLevel level){this.client=client;this.id=id;this.expiry=expiry;this.inventory=inventory;this.level=level;}
 }
 private static final Map<ServerPlayer,Session> sessions=new WeakHashMap<>();
 static boolean modern(String s){return Set.of("open","pick","sell","confirm","cancel","close","abandon","refresh","lock").contains(s);}
 static boolean modernCommand(String raw){
  var f=raw.trim().split(" +");return f.length>1&&f[0].equals("appraisal")&&modern(f[1]);
 }
 static boolean safe(ServerPlayer p){return p!=null&&Star.free(p)&&!p.m_5803_()&&p.f_36096_==p.f_36095_&&!Star.deals.containsKey(Star.id(p));}
 static String deniedReason(ServerPlayer p){
  if(Star.deals.containsKey(Star.id(p)))return "Hãy kết thúc giao dịch đang mở trước, rồi thử lại.";
  if(p.f_36096_!=p.f_36095_)return "Đóng kho hoặc giao diện chứa đồ đang mở, rồi thử lại.";
  if(p.m_5803_())return "Hãy thức dậy rồi thử lại.";
  return "Hiện không thể mở thu mua trong trạng thái hoặc khu vực này. Trở về sinh tồn rồi thử lại.";
 }
 static long now(ServerPlayer p){return PactAppraisal.now(p);}
 static void close(ServerPlayer p){sessions.remove(p);}
 static int positive(String s){try{return s.matches("[0-9]{1,10}")?Integer.parseInt(s):-1;}catch(NumberFormatException e){return -1;}}
 static String bounded(String s,int n){return PactGearDetail.clean(s,n);}
 static Capture capture(ServerPlayer p){
  var refs=new ArrayList<ItemStack>();var views=new ArrayList<View>();var inv=p.m_150109_();
  for(int i=0;i<SLOTS;i++)refs.add(inv.m_8020_(i));
  for(var item:PactGearAffixes.curios(p)){if(refs.size()>=MAX_SLOTS)break;refs.add(item);}
  for(int slot=0;slot<refs.size();slot++){
   var item=refs.get(slot);int price=0,rank=0;String reason="",detail="";
   if(item.m_41619_())reason="Ô trống";
   else{
    price=PactAppraisal.price(item,item.m_41613_());rank=PactAppraisal.rank(item);detail=bounded(PactAppraisal.details(item),240);
    reason=PactAppraisal.reason(p,slot,item);if(reason.isEmpty()&&price<=0)reason="Chưa đủ giá trị 1 xu";
   }
   views.add(new View(slot,item.m_41777_(),price,rank,reason,detail));
  }
  return new Capture(List.copyOf(views),List.copyOf(refs));
 }
 static boolean same(Capture a,Capture b,int i){
  if(i>=a.views.size()||i>=b.views.size())return false;
  var x=a.views.get(i);var y=b.views.get(i);
  return (x.item.m_41619_()&&y.item.m_41619_()||a.refs.get(i)==b.refs.get(i))&&ItemStack.m_41728_(x.item,y.item)&&x.price==y.price&&x.rank==y.rank&&x.reason.equals(y.reason)&&x.detail.equals(y.detail);
 }
 static boolean refresh(ServerPlayer p,Session s){
  var next=capture(p);boolean changed=s.inventory.views.size()!=next.views.size();
  for(int i=0;i<Math.min(next.views.size(),s.inventory.views.size());i++)if(!same(s.inventory,next,i)){changed=true;break;}
  if(!changed&&!(s.quote!=null&&now(p)>=s.quote.expiry()))return false;
  boolean stale=s.selected.stream().anyMatch(i->!same(s.inventory,next,i));
  s.inventory=next;s.revision++;
  if(stale){s.selected.clear();s.quote=null;s.message="Đồ đã đổi hoặc di chuyển. Chọn lại món để tránh bán nhầm.";}
  else {s.message=changed?"Túi đồ đã cập nhật. Kiểm tra lại trước khi bán.":"Báo giá đã làm mới.";quote(p,s);}
  return true;
 }
 static boolean quote(ServerPlayer p,Session s){
  s.quote=null;if(s.selected.isEmpty())return true;
  var rows=new ArrayList<PactAppraisal.Row>();int coins=0;boolean rare=false;
  for(int slot:s.selected){
   if(slot<0||slot>=36)return false;var v=s.inventory.views.get(slot);var ref=s.inventory.refs.get(slot);
   if(!v.sale()||ref!=p.m_150109_().m_8020_(slot)||!ItemStack.m_41728_(ref,v.item)||!PactAppraisal.eligible(p,slot,ref))return false;
   int qty=ref.m_41613_(),price=PactAppraisal.price(ref,qty),gem=PactAwake.value(ref,"G"),grade=PactAwake.value(ref,"Q");
   if(price!=v.price||price<=0||gem!=0&&(gem>3||grade<1||grade>3||qty!=1))return false;
   boolean high=PactAppraisal.requiresSpecialConfirmation(ref);rare|=high;coins=Math.addExact(coins,price);rows.add(new PactAppraisal.Row(slot,qty,ref,ref.m_41777_(),price,gem,grade,high));
  }
  s.quote=new PactAppraisal.Quote(PactAppraisal.nextToken(),now(p)+QUOTE_TTL,List.copyOf(rows),coins,0,-1,"-",rare,false);return true;
 }
 static Frame frame(ServerPlayer p){var s=sessions.get(p);return s==null?null:frame(s);}
 static Frame frame(Session s){var q=s.quote;return new Frame(s.client,s.id,s.revision,q==null?0:q.token(),q!=null&&q.warned(),q==null?0:q.coins(),s.message,List.copyOf(s.selected),s.inventory.views);}
 static void send(ServerPlayer p,Session s){
  if(p.f_8906_==null||PactWire.channel==null)return;
  List<Frame> packets;
  try{packets=packets(frame(s));}catch(RuntimeException ex){packets=List.of();}
  if(packets.isEmpty()){
   end(p,s,"Dữ liệu vật phẩm quá lớn. Không bán món nào; hãy mở lại sau khi cất vật phẩm chứa dữ liệu lớn.");return;
  }
  for(var packet:packets)PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),packet);
 }
 static Frame part(Frame f,int offset,int end){return new Frame(f.client,f.session,f.revision,f.quote,f.confirm,f.coins,f.message,f.selected,List.copyOf(f.views.subList(offset,end)),offset,f.views.size());}
 // Bound every actual serialized packet. No truncation of normal stack NBT.
 static List<Frame> packets(Frame f){
  var chunks=new ArrayList<Frame>();int start=0,bytes=1024;
  for(int i=0;i<f.views.size();i++){
   var scratch=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());int size;
   try{writeView(f.views.get(i),scratch);size=scratch.readableBytes();}finally{scratch.release();}
   if(size+1024>PACKET_LIMIT)return List.of();
   if(bytes+size>PACKET_LIMIT){chunks.add(part(f,start,i));start=i;bytes=1024;}
   bytes+=size;
  }
  if(start<f.views.size())chunks.add(part(f,start,f.views.size()));return List.copyOf(chunks);
 }
 static void writeView(View v,FriendlyByteBuf b){b.m_130130_(v.slot);b.m_130079_(v.item.m_41739_(new CompoundTag()));b.m_130130_(v.price);b.m_130130_(v.rank);b.m_130072_(v.reason,96);b.m_130072_(v.detail,256);}
 // Empty terminal frames are safe even for stale unknown session IDs. Client=0
 // means only the matching existing session may accept this no-data response.
 static void terminal(ServerPlayer p,int client,int id,int rev,String why){
  if(p.f_8906_!=null&&PactWire.channel!=null)PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new Frame(client,id,rev,0,false,0,bounded(why,256),List.of(),List.of()));
 }
 static int end(ServerPlayer p,Session s,String why){
  if(sessions.get(p)==s)close(p);
  terminal(p,s.client,s.id,s.revision,why);return 0;
 }
 static int reject(ServerPlayer p,Session s,String why){if(s!=null){s.message=why;send(p,s);}return 0;}
 static int action(ServerPlayer p,String[] f){
  if(p==null||f.length<2)return 0;
  if(f[1].equals("open")){
   if(f.length!=3||positive(f[2])<=0)return 0;
   int client=positive(f[2]);
   if(!safe(p)){close(p);terminal(p,client,0,0,deniedReason(p));return 0;}
   var s=new Session(client,PactAppraisal.nextToken(),now(p)+SESSION_TTL,capture(p),p.m_284548_());
   try{
    var last=PactActionReceipt.get(p,PactActionReceipt.APPRAISAL);
    if(last!=null){if(last.stage()==PactActionReceipt.Stage.COMMITTED)PactActionReceipt.settle(p,PactActionReceipt.APPRAISAL,last);
     last=PactActionReceipt.get(p,PactActionReceipt.APPRAISAL);s.message=bounded(PactActionReceipt.label(last),256);}
   }catch(RuntimeException bad){s.message=PactActionReceipt.WAIT;}
   sessions.put(p,s);send(p,s);return 1;
  }
  // An open can be abandoned before the client learns the server session ID.
  // Ordered commands on this authenticated player connection correlate using
  // the exact open nonce; an old or another player's nonce cannot close a new session.
  if(f[1].equals("abandon")){
   if(f.length!=3||positive(f[2])<=0)return 0;
   var s=sessions.get(p);if(s!=null&&s.client==positive(f[2])){close(p);return 1;}return 0;
  }
  if(f.length<4||positive(f[2])<=0||positive(f[3])<=0)return 0;
  int requested=positive(f[2]),revision=positive(f[3]);var s=sessions.get(p);
  if(f[1].equals("close")&&f.length==4){if(s!=null&&requested==s.id){close(p);return 1;}return 0;}
  if(s==null||requested!=s.id){terminal(p,0,requested,revision,"Phiên thu mua đã đóng hoặc hết hạn. Mở lại để kiểm tra túi đồ.");return 0;}
  if(!safe(p))return end(p,s,deniedReason(p));
  if(p.m_284548_()!=s.level)return end(p,s,"Bạn đã chuyển khu vực. Mở lại thu mua để kiểm tra túi đồ.");
  if(now(p)>=s.expiry)return end(p,s,"Phiên thu mua đã hết hạn. Mở lại để kiểm tra túi đồ.");
  s.expiry=now(p)+SESSION_TTL;
  refresh(p,s);
  if(positive(f[3])!=s.revision)return reject(p,s,"Túi đồ hoặc báo giá đã thay đổi. Xem lại.");
  String op=f[1];
  if(op.equals("refresh")&&f.length==4){send(p,s);return 1;}
  if(op.equals("cancel")&&f.length==4){s.revision++;s.message="Đã hủy xác nhận; chưa bán món nào.";quote(p,s);send(p,s);return 1;}
  if(op.equals("pick")&&f.length==6){
   int slot=positive(f[4]),ctrl=positive(f[5]);if(slot<0||slot>=36||ctrl>1||ctrl<0||!s.inventory.views.get(slot).sale())return reject(p,s,"Món này được bảo vệ hoặc không giao dịch được.");
   if(ctrl==0){s.selected.clear();s.selected.add(slot);}else if(!s.selected.remove(slot))s.selected.add(slot);
   s.revision++;s.message="Giá đã tính tự động.";if(!quote(p,s)){s.selected.clear();s.quote=null;return reject(p,s,"Đồ đã thay đổi. Chọn lại.");}send(p,s);return 1;
  }
  if(op.equals("lock")&&(f.length==5||f.length==6)){
   int slot=positive(f[4]);if(slot<0||slot>=36)return reject(p,s,"Không thể khóa ô này.");
   var v=s.inventory.views.get(slot);var item=p.m_150109_().m_8020_(slot);
   // Zero resale is display-only; it must not prevent protecting a safe
   // ordinary item. Keep server-side held/equipped/quest/invalid-data checks.
   String why=PactAppraisal.reason(p,slot,item);
   if(item.m_41619_()||item!=s.inventory.refs.get(slot)||!ItemStack.m_41728_(item,v.item)||!why.isEmpty()&&!why.equals("Món đã khóa"))return reject(p,s,"Không thể khóa ô này.");
   int desired=f.length==6?positive(f[5]):Pact.locked(item)?0:1;
   if(desired<0||desired>1)return reject(p,s,"Trạng thái khóa không hợp lệ.");
   if(Pact.locked(item)!=(desired==1)){Dawn.put(item,"Lock",desired);p.m_150109_().m_6596_();refresh(p,s);}
   s.message=Pact.locked(item)?"Đã khóa món.":"Đã mở khóa món.";send(p,s);return 1;
  }
  if((op.equals("sell")||op.equals("confirm"))&&f.length==5){
   var q=s.quote;if(q==null||q.token()!=positive(f[4])||now(p)>=q.expiry())return reject(p,s,"Báo giá không còn hợp lệ.");
   if(op.equals("confirm")&&(!q.divine()||!q.warned())||op.equals("sell")&&q.warned())return reject(p,s,"Cần đúng bước xác nhận.");
   if(!validate(p,q)){s.selected.clear();s.quote=null;s.revision++;s.inventory=capture(p);return reject(p,s,"Đồ đã đổi; chưa bán món nào.");}
   if(q.divine()&&!q.warned()){
    s.quote=new PactAppraisal.Quote(PactAppraisal.nextToken(),q.expiry(),q.rows(),q.coins(),0,-1,"-",true,true);s.revision++;s.message="Xem toàn bộ món V+ và trang bị Mua Sao đặc biệt trước khi xác nhận.";send(p,s);return 1;
   }
   if(!PactActionReceipt.available(p,PactActionReceipt.APPRAISAL))return reject(p,s,PactActionReceipt.WAIT);
   var receipt=new PactActionReceipt.Entry(PactStoreReceipt.token(),0,q.rows().stream().mapToInt(PactAppraisal.Row::qty).sum(),q.coins(),
    System.currentTimeMillis(),PactActionReceipt.Stage.COMMITTED,PactActionReceipt.appraisalSummary(q));
   // Consume the quote before any inventory/currency mutation, on the server thread.
   s.quote=null;s.selected.clear();s.revision++;
   var gems=new HashMap<String,Integer>();for(var r:q.rows())if(r.gem()>0)gems.merge(PactAwake.key(r.gem(),r.grade()),1,Integer::sum);
   for(var r:q.rows())r.ref().m_41774_(r.qty());for(var g:gems.entrySet())Pact.inc(p,g.getKey(),g.getValue());
   Realm.credit(p,q.coins());p.m_150109_().m_6596_();
   PactActionReceipt.put(p,PactActionReceipt.APPRAISAL,receipt);s.inventory=capture(p);
   boolean saved=PactActionReceipt.settle(p,PactActionReceipt.APPRAISAL,receipt);
   s.message=saved?"Đã bán • +"+q.coins()+" xu"+(gems.isEmpty()?"":" • Đã hoàn ngọc."):PactActionReceipt.WAIT;
   send(p,s);return saved?1:0;
  }
  return reject(p,s,"Yêu cầu không hợp lệ.");
 }
 static boolean validate(ServerPlayer p,PactAppraisal.Quote q){
  if(!safe(p)||q.rows().isEmpty())return false;var seen=new HashSet<Integer>();var gems=new HashMap<String,Integer>();int total=0;
  for(var r:q.rows()){
   if(r.slot()<0||r.slot()>=36||!seen.add(r.slot()))return false;var item=p.m_150109_().m_8020_(r.slot());
   if(item!=r.ref()||!ItemStack.m_41728_(item,r.saved())||!PactAppraisal.eligible(p,r.slot(),item)||r.qty()!=item.m_41613_()||r.coins()!=PactAppraisal.price(item,r.qty()))return false;
   total=Math.addExact(total,r.coins());if(r.gem()>0)gems.merge(PactAwake.key(r.gem(),r.grade()),1,Integer::sum);
  }
  for(var g:gems.entrySet())if(Pact.n(p,g.getKey())>Integer.MAX_VALUE-g.getValue())return false;
  return total==q.coins();
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.f_19797_%5!=0)return;var s=sessions.get(p);if(s==null)return;if(!safe(p)){end(p,s,deniedReason(p));return;}if(p.m_284548_()!=s.level){end(p,s,"Bạn đã chuyển khu vực. Mở lại thu mua.");return;}if(now(p)>=s.expiry){end(p,s,"Phiên thu mua đã hết hạn. Mở lại để kiểm tra túi đồ.");return;}if(refresh(p,s))send(p,s);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){var s=sessions.get(p);if(s!=null)end(p,s,"Bạn đã chuyển khu vực. Mở lại thu mua.");}}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)close(p);}
 static void encode(Frame f,FriendlyByteBuf b){
  b.m_130130_(f.client);b.m_130130_(f.session);b.m_130130_(f.revision);b.m_130130_(f.quote);b.writeBoolean(f.confirm);b.m_130130_(f.coins);b.m_130072_(bounded(f.message,256),256);
  b.m_130130_(f.selected.size());for(int i:f.selected)b.m_130130_(i);
  b.m_130130_(f.offset);b.m_130130_(f.total);b.m_130130_(f.views.size());for(var v:f.views)writeView(v,b);
 }
 static Frame decode(FriendlyByteBuf b){
  int client=b.m_130242_(),id=b.m_130242_(),rev=b.m_130242_(),q=b.m_130242_();boolean confirm=b.readBoolean();int coins=b.m_130242_();String msg=b.m_130136_(256);
  int n=b.m_130242_();if(n<0||n>36)throw new IllegalArgumentException("appraisal selection");var selected=new ArrayList<Integer>();for(int i=0;i<n;i++)selected.add(b.m_130242_());
  int offset=b.m_130242_(),total=b.m_130242_(),count=b.m_130242_();
  if(total!=0&&(total<SLOTS||total>MAX_SLOTS)||offset<0||count<0||offset>total||count>total-offset||total>0&&count==0)throw new IllegalArgumentException("appraisal inventory");var views=new ArrayList<View>();
  for(int i=0;i<count;i++){int slot=b.m_130242_();if(slot!=offset+i)throw new IllegalArgumentException("appraisal slot");views.add(new View(slot,ItemStack.m_41712_(Objects.requireNonNull(b.m_130260_())),b.m_130242_(),b.m_130242_(),b.m_130136_(96),b.m_130136_(256)));}
  return new Frame(client,id,rev,q,confirm,coins,msg,List.copyOf(selected),List.copyOf(views),offset,total);
 }
}

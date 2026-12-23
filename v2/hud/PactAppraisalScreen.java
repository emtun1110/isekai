package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only inventory mirror. All selection, quote and transaction state is returned by the server. */
final class PactAppraisalScreen extends Screen {
 record Hit(PactAppraisalLayout.Box box,Runnable action){}
 final Screen previous;int client;static int sequence;
 final List<Hit> hits=new ArrayList<>();final Map<Integer,PactAppraisalLayout.Box> slotHits=new HashMap<>();
 PactAppraisalShop.Frame frame,partial;final List<PactAppraisalShop.View> assembling=new ArrayList<>();int page,equipPage,confirmPage,confirmToken;final BitSet reviewed=new BitSet();
 String local="Đang lấy túi đồ…";long awaiting,nextRefresh,partialDeadline,partialLimit;
 static final long RESPONSE_TIMEOUT=8_000_000_000L,CHUNK_LIMIT=20_000_000_000L;
 boolean retryable;Object connection;int abandonedClient;
 static final int INK=0xff1a2035,ITEM=0xff27354a,GOLD=0xffffd387,ICE=0xff79e2da,PAPER=0xfff1f4fa,RED=0xffff655e;
 PactAppraisalScreen(Screen parent){super(Component.m_237113_("Thu mua & Giám định"));previous=parent;client=nextClient();}
 static int nextClient(){return sequence=sequence==Integer.MAX_VALUE?1:sequence+1;}
 static void open(Screen parent){var s=new PactAppraisalScreen(parent);Minecraft.m_91087_().m_91152_(s);s.send("appraisal open "+s.client);}
 static void receive(PactAppraisalShop.Frame f){if(Minecraft.m_91087_().f_91080_ instanceof PactAppraisalScreen s)s.load(f);}
 // Legacy Book responses are retained for old command flows; never fabricate item icons from names.
 static void receive(String ignored){}
 PactAppraisalShop.Frame known(){return partial!=null?partial:frame;}
 void clearView(){
  frame=null;partial=null;assembling.clear();partialDeadline=partialLimit=0;reviewed.clear();confirmToken=confirmPage=page=equipPage=0;hits.clear();slotHits.clear();
 }
 void recover(String why){abandon();clearView();awaiting=0;nextRefresh=Long.MAX_VALUE;retryable=true;local=why;}
 String resetForRetry(){
  clearView();client=nextClient();retryable=false;awaiting=0;nextRefresh=Long.MAX_VALUE;local="Đang lấy túi đồ…";return "appraisal open "+client;
 }
 void retry(){if(retryable)send(resetForRetry());}
 void advance(long now){
  if(retryable)return;
  if(partial!=null&&partialDeadline!=0&&now>=partialDeadline){recover("Đồng bộ túi đồ bị gián đoạn. Thử lại để lấy túi đồ mới.");return;}
  if(partial==null&&awaiting!=0&&now>=awaiting)recover("Máy chủ chưa phản hồi. Thử lại để kiểm tra túi đồ; không tự gửi lại lệnh bán.");
 }
 void connectionChanged(Object current){
  if(current==null||connection!=null&&current!=connection){if(!retryable)recover("Kết nối đã thay đổi. Kết nối lại rồi thử lại để kiểm tra túi đồ.");}
  connection=current;
 }
 void load(PactAppraisalShop.Frame f){
  if(retryable)return;var known=known();
  // Terminal frames contain no item or quote. Unknown-session replies use
  // client=0 and can close only the exact currently known session/revision.
  if(f.total()==0){
   if(!f.views().isEmpty()||!f.selected().isEmpty()||f.quote()!=0||f.confirm()||f.coins()!=0)return;
   if(known==null){if(f.client()!=client)return;}
   else if(f.client()!=client&&f.client()!=0||f.session()!=known.session()||f.revision()<known.revision())return;
   recover(f.message().isBlank()?"Phiên thu mua đã đóng. Thử lại.":f.message());return;
  }
  if(f.client()!=client||known!=null&&(f.session()!=known.session()||f.revision()<known.revision()))return;
  if(f.total()>f.views().size()){
   long now=System.nanoTime();
   if(f.offset()==0){
    if(partial==null||partial.revision()!=f.revision()||partial.session()!=f.session()||partial.quote()!=f.quote()){
     partialLimit=now+CHUNK_LIMIT;partialDeadline=now+RESPONSE_TIMEOUT;
    }
    partial=f;assembling.clear();awaiting=0;hits.clear();slotHits.clear();
   }
   if(partial==null||partial.session()!=f.session()||partial.revision()!=f.revision()||partial.quote()!=f.quote()||partial.total()!=f.total()||f.offset()!=assembling.size()||partial.coins()!=f.coins()||partial.confirm()!=f.confirm()||!partial.selected().equals(f.selected()))return;
   assembling.addAll(f.views());partialDeadline=Math.min(partialLimit,now+RESPONSE_TIMEOUT);
   if(assembling.size()<f.total())return;
   f=new PactAppraisalShop.Frame(f.client(),f.session(),f.revision(),f.quote(),f.confirm(),f.coins(),f.message(),f.selected(),List.copyOf(assembling));
  }
  partial=null;assembling.clear();partialDeadline=partialLimit=0;frame=f;awaiting=0;hits.clear();slotHits.clear();nextRefresh=System.nanoTime()+10_000_000_000L;local=f.message();
  if(!f.confirm()||confirmToken!=f.quote()){confirmToken=f.quote();confirmPage=0;reviewed.clear();}page=Math.min(page,Math.max(0,f.selected().size()-1));
 }
 void send(String cmd){
  var con=Minecraft.m_91087_().m_91403_();if(con==null){recover("Chưa kết nối máy chủ. Kết nối lại rồi thử lại.");return;}
  if(awaiting!=0)return;connection=con;awaiting=System.nanoTime()+RESPONSE_TIMEOUT;con.m_246623_("khue "+cmd);
 }
 void action(String cmd,String tail){if(!retryable&&frame!=null&&partial==null&&awaiting==0)send("appraisal "+cmd+" "+frame.session()+" "+frame.revision()+tail);}
 void select(int slot,boolean ctrl){action("pick"," "+slot+" "+(ctrl?1:0));}
 void sell(){if(frame!=null&&frame.quote()>0&&!frame.selected().isEmpty())action("sell"," "+frame.quote());}
 void button(PactOverlay p,String text,PactAppraisalLayout.Box b,boolean enabled,Runnable action){p.rect(b.x(),b.y(),b.w(),b.h(),enabled?0xff354e60:0xff293347);p.label(text,b.x()+3,b.y()+4,b.w()-6,enabled?GOLD:0xff8792a1);if(enabled)hits.add(new Hit(b,action));}
 // Client nonce is known before the open ACK; only the same connection can
 // abandon the matching session. No response is expected and no sale is sent.
 void abandon(){
  var con=Minecraft.m_91087_().m_91403_();
  if(client==abandonedClient)return;
  abandonedClient=client;
  if(con!=null&&con==connection)con.m_246623_("khue appraisal abandon "+client);
 }
 public void m_7379_(){
  abandon();clearView();Minecraft.m_91087_().m_91152_(previous);
 }
 public boolean m_7043_(){return false;}
 PactAppraisalShop.View view(int slot){return frame!=null&&slot>=0&&slot<frame.views().size()?frame.views().get(slot):null;}
 void icon(PactOverlay p,PactAppraisalShop.View v,PactAppraisalLayout.Box b,boolean selected){
  p.rect(b.x(),b.y(),b.w(),b.h(),selected?0xff486d72:ITEM);
  if(selected)p.rect(b.x(),b.y(),b.w(),1,ICE);
  if(v==null||v.item().m_41619_())return;
  int ix=b.x()+(b.w()-16)/2,iy=b.y()+(b.h()-16)/2;
  p.g.m_280480_(v.item(),ix,iy); // Native Minecraft item model, real full stack/NBT.
  p.g.m_280302_(p.font,v.item(),ix,iy,null); // Native stack count and durability bar.
  if(!v.sale()){
   p.rect(b.x()+1,b.y()+3,7,5,0xffb4824e);p.rect(b.x()+2,b.y()+1,1,3,GOLD);p.rect(b.x()+6,b.y()+1,1,3,GOLD);p.rect(b.x()+3,b.y(),3,1,GOLD);p.rect(b.x()+4,b.y()+4,1,2,INK);
  }
 }
 void render(PactOverlay p,int mx,int my){
  advance(System.nanoTime());int sw=p.g.m_280182_(),sh=p.g.m_280206_();hits.clear();slotHits.clear();p.rect(0,0,sw,sh,0xbb08091b);
  if(sw<200||sh<170){p.label("Tăng kích thước giao diện để xem túi đồ.",4,4,sw-8,GOLD);return;}
  var l=new PactAppraisalLayout(sw,sh);
  // Native icons/text have their own z-depth. Rendering the base inventory
  // then drawing an opaque rectangle does not reliably cover them.
  if(!retryable&&partial==null&&frame!=null&&frame.confirm()){confirmation(p,l,mx,my);return;}
  p.rect(l.x,l.y,l.w,l.h,INK);p.rect(l.x,l.y,l.w,1,GOLD);
  button(p,"‹",l.back,true,this::m_7379_);p.label("THU MUA • GIÁM ĐỊNH",l.x+34,l.y+8,l.w-113,GOLD);
  button(p,"Bán",l.sell,!retryable&&frame!=null&&partial==null&&frame.quote()>0&&!frame.confirm()&&awaiting==0,this::sell);
  if(retryable){
   var lines=PactGearDetail.wrap(local,l.w-16,p.font::m_92895_);int yy=l.topY;
   for(String line:lines){if(yy+11>l.y+l.h-35)break;p.label(line,l.x+8,yy,l.w-16,PAPER);yy+=11;}
   button(p,"Thử lại",new PactAppraisalLayout.Box(l.x+(l.w-90)/2,l.y+l.h-28,90,18),true,this::retry);return;
  }
  if(partial!=null){p.label("Đang đồng bộ túi đồ…",l.x+8,l.topY,l.w-16,PAPER);return;}
  if(frame==null||frame.views().isEmpty()){p.label(local,l.x+8,l.topY,l.w-16,PAPER);return;}
  p.label("Tổng: "+frame.coins()+" xu • "+frame.selected().size()+" ô",l.x+8,l.topY,l.w-16,ICE);
  int rows=Math.max(1,(l.equipY-l.topY-22)/20),visible=frame.selected().size();page=Math.max(0,Math.min(page,Math.max(0,visible-rows)));
  int yy=l.topY+11;
  for(int i=0;i<rows&&i+page<visible;i++){
   var v=view(frame.selected().get(i+page));if(v==null)continue;
   icon(p,v,new PactAppraisalLayout.Box(l.x+8,yy,17,17),true);p.label((v.rank()>0?"B"+v.rank()+" ":"")+v.item().m_41786_().getString(),l.x+29,yy+2,l.w-115,v.rank()>=5?GOLD:PAPER);
   p.label(v.price()+" xu",l.x+l.w-78,yy+2,70,ICE);yy+=20;
  }
  if(visible>rows){button(p,"↑",new PactAppraisalLayout.Box(l.x+l.w-24,l.topY,18,13),true,()->page=Math.max(0,page-rows));button(p,"↓",new PactAppraisalLayout.Box(l.x+l.w-24,l.topY+13,18,13),true,()->page=Math.min(Math.max(0,visible-rows),page+rows));}
  int equipCount=Math.max(0,frame.views().size()-36),equipPages=Math.max(1,(equipCount+8)/9);equipPage=Math.min(equipPage,equipPages-1);
  for(int i=0;i<9&&36+equipPage*9+i<frame.views().size();i++){int slot=36+equipPage*9+i;var b=l.equipment(i);icon(p,view(slot),b,false);slotHits.put(slot,b);}
  if(equipPages>1){var b=new PactAppraisalLayout.Box(l.x+2,l.equipY,12,l.cell-1);button(p,"›",b,true,()->equipPage=(equipPage+1)%equipPages);}
  for(int slot=0;slot<36;slot++){var b=l.slot(slot);icon(p,view(slot),b,frame.selected().contains(slot));slotHits.put(slot,b);}
  // Hover status is shown above the equipment row; do not obscure any native item cell.
  PactAppraisalShop.View hovered=null;for(var e:slotHits.entrySet())if(e.getValue().has(mx,my)){hovered=view(e.getKey());break;}
  int statusY=l.equipY-12;String text=awaiting>System.nanoTime()?"Đang xử lý…":frame.selected().isEmpty()&&local.startsWith("Chọn")?"Ctrl chọn nhiều • Chuột phải khóa/mở":local;
  if(hovered!=null&&!hovered.item().m_41619_())text=hovered.item().m_41786_().getString()+" • "+(hovered.sale()?hovered.price()+" xu":hovered.reason())+" • "+hovered.detail();
  p.label(text,l.x+8,statusY,l.w-16,hovered!=null&&!hovered.sale()?RED:PAPER);
 }
 void confirmation(PactOverlay p,PactAppraisalLayout l,int mx,int my){
  hits.clear();slotHits.clear();p.rect(l.x,l.y,l.w,l.h,0xff282439);p.rect(l.x,l.y,l.w,2,RED);
  p.label("XÁC NHẬN BÁN TRANG BỊ QUÝ B5+",l.x+8,l.y+8,l.w-16,GOLD);
  var valuable=frame.selected().stream().map(this::view).filter(v->v!=null&&v.rank()>=5).toList();
  int rows=Math.max(1,(l.h-55)/21),pages=Math.max(1,(valuable.size()+rows-1)/rows);confirmPage=Math.min(confirmPage,pages-1);
  for(int i=0;i<rows&&confirmPage*rows+i<valuable.size();i++){
   var v=valuable.get(confirmPage*rows+i);reviewed.set(v.slot());int y=l.y+23+i*21;icon(p,v,new PactAppraisalLayout.Box(l.x+8,y,18,18),true);
   p.label("B"+v.rank()+" • "+v.item().m_41786_().getString(),l.x+31,y+2,l.w-114,GOLD);p.label(v.price()+" xu",l.x+l.w-76,y+2,68,ICE);
  }
  int y=l.y+l.h-31;p.label("Tổng "+frame.coins()+" xu • "+(confirmPage+1)+"/"+pages,l.x+8,y,l.w-16,ICE);
  int row=l.y+l.h-17;button(p,"Hủy",new PactAppraisalLayout.Box(l.x+6,row,44,15),true,()->action("cancel",""));
  if(pages>1){button(p,"‹",new PactAppraisalLayout.Box(l.x+52,row,15,15),confirmPage>0,()->confirmPage--);button(p,"›",new PactAppraisalLayout.Box(l.x+69,row,15,15),confirmPage+1<pages,()->confirmPage++);}
  // Track actual rendered slots, not page numbers: changing GUI scale can
  // repartition pages, and must not mark an unseen rare item as reviewed.
  boolean allReviewed=valuable.stream().allMatch(v->reviewed.get(v.slot()));
  button(p,allReviewed?"Xác nhận bán":"Xem mọi trang",new PactAppraisalLayout.Box(l.x+l.w-103,row,97,15),allReviewed&&awaiting==0,()->action("confirm"," "+frame.quote()));
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float d){
  connectionChanged(Minecraft.m_91087_().m_91403_());advance(System.nanoTime());
  if(!retryable&&frame!=null&&partial==null&&System.nanoTime()>=nextRefresh&&awaiting==0){nextRefresh=System.nanoTime()+10_000_000_000L;action("refresh","");}
  var font=Minecraft.m_91087_().f_91062_;render(new PactOverlay(g,font),mx,my);
  // Standard Minecraft hover tooltip uses the same actual item as the native icon.
  if(!retryable&&frame!=null&&partial==null&&awaiting==0&&!frame.confirm())for(var e:slotHits.entrySet())if(e.getValue().has(mx,my)){
   var v=view(e.getKey());if(v!=null&&!v.item().m_41619_())g.m_280153_(font,v.item(),mx,my);break;
  }
 }
 public boolean m_6375_(double x,double y,int b){
  advance(System.nanoTime());if(b==0)for(var h:hits)if(h.box.has(x,y)){h.action.run();return true;}
  if(!retryable&&frame!=null&&partial==null&&awaiting==0&&!frame.confirm())for(var e:slotHits.entrySet())if(e.getValue().has(x,y)){
   if(e.getKey()>=36)return true;var v=view(e.getKey());if(v==null||v.item().m_41619_())return true;
   if(b==1){action("lock"," "+e.getKey());return true;}
   if(b==0){if(v.sale())select(e.getKey(),Screen.m_96637_());else local=v.reason();return true;}
  }
  return false;
 }
 public boolean m_6050_(double x,double y,double d){if(frame!=null&&frame.confirm())confirmPage=Math.max(0,confirmPage+(d<0?1:-1));else page=Math.max(0,page+(d<0?1:-1));return true;}
}

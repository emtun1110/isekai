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
 final List<Hit> hits=new ArrayList<>();final Map<Integer,PactAppraisalLayout.Box> slotHits=new HashMap<>(),reviewHits=new HashMap<>();
 PactAppraisalShop.Frame frame,partial;final List<PactAppraisalShop.View> assembling=new ArrayList<>();int page,equipPage,confirmPage,confirmToken,focusSlot=-1,detailScroll,detailMax;boolean detailOpen,detailFromConfirm;final BitSet reviewed=new BitSet();
 String local="Đang lấy túi đồ…";long awaiting,nextRefresh,partialDeadline,partialLimit;
 static final long RESPONSE_TIMEOUT=8_000_000_000L,CHUNK_LIMIT=20_000_000_000L;
 boolean retryable;Object connection;int abandonedClient;
 static final int INK=0xff0b192e,ITEM=0xff1b2c46,PANEL=0xff15243e,CARD=0xff182d49,EDGE=0xff364b64,GOLD=0xffeac889,GOLD_EDGE=0xffb18b4a,ICE=0xff8ae8d9,PAPER=0xfff0f4fb,MUTED=0xffacbed1,RED=0xffff9d96,RED_BG=0xff43252c;
 record DetailCache(PactAppraisalShop.Frame frame,int slot,int width,net.minecraft.client.gui.Font font,List<String> lines){}
 DetailCache detailCache;
 PactAppraisalScreen(Screen parent){super(Component.m_237113_("Thu mua & Giám định"));previous=parent;client=nextClient();}
 static int nextClient(){return sequence=sequence==Integer.MAX_VALUE?1:sequence+1;}
 static void open(Screen parent){var s=new PactAppraisalScreen(parent);Minecraft.m_91087_().m_91152_(s);s.send("appraisal open "+s.client);}
 static void receive(PactAppraisalShop.Frame f){if(Minecraft.m_91087_().f_91080_ instanceof PactAppraisalScreen s)s.load(f);}
 // Legacy Book responses are retained for old command flows; never fabricate item icons from names.
 static void receive(String ignored){}
 PactAppraisalShop.Frame known(){return partial!=null?partial:frame;}
 void clearView(){
  frame=null;partial=null;assembling.clear();partialDeadline=partialLimit=0;reviewed.clear();confirmToken=confirmPage=page=equipPage=detailScroll=detailMax=0;focusSlot=-1;detailOpen=detailFromConfirm=false;detailCache=null;hits.clear();slotHits.clear();reviewHits.clear();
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
    partial=f;assembling.clear();awaiting=0;hits.clear();slotHits.clear();reviewHits.clear();
   }
   if(partial==null||partial.session()!=f.session()||partial.revision()!=f.revision()||partial.quote()!=f.quote()||partial.total()!=f.total()||f.offset()!=assembling.size()||partial.coins()!=f.coins()||partial.confirm()!=f.confirm()||!partial.selected().equals(f.selected()))return;
   assembling.addAll(f.views());partialDeadline=Math.min(partialLimit,now+RESPONSE_TIMEOUT);
   if(assembling.size()<f.total())return;
   f=new PactAppraisalShop.Frame(f.client(),f.session(),f.revision(),f.quote(),f.confirm(),f.coins(),f.message(),f.selected(),List.copyOf(assembling));
  }
  boolean compareChanged=detailOpen&&frame!=null&&focusSlot>=0&&
   !PactGearCompare.sameSnapshot(frame.views(),f.views(),focusSlot);
  partial=null;assembling.clear();partialDeadline=partialLimit=0;frame=f;awaiting=0;hits.clear();slotHits.clear();reviewHits.clear();nextRefresh=System.nanoTime()+10_000_000_000L;local=f.message();
  boolean quoteChanged=confirmToken!=f.quote();
  if(!f.confirm()||quoteChanged){confirmToken=f.quote();confirmPage=0;reviewed.clear();}
  if(f.confirm()&&(!detailFromConfirm||quoteChanged)||!f.confirm()&&detailFromConfirm){detailOpen=detailFromConfirm=false;}
  if(view(focusSlot)==null||view(focusSlot).item().m_41619_()){focusSlot=f.selected().isEmpty()?-1:f.selected().get(0);detailScroll=0;}
  if(compareChanged){
   detailOpen=detailFromConfirm=false;focusSlot=-1;detailScroll=0;
   local="Trang bị hoặc món đã chọn đổi; mở chi tiết lại để so sánh.";
  }
  if(focusSlot<0)detailOpen=false;
  detailCache=null;page=Math.min(page,Math.max(0,f.selected().size()-1));
 }
 void send(String cmd){
  var con=Minecraft.m_91087_().m_91403_();if(con==null){recover("Chưa kết nối máy chủ. Kết nối lại rồi thử lại.");return;}
  if(awaiting!=0)return;connection=con;
  int desired=0;
  if(cmd.startsWith("appraisal lock ")){var fields=cmd.split(" ");try{var v=view(Integer.parseInt(fields[4]));if(v==null)return;desired=v.reason().equals("Món đã khóa")?0:1;}catch(RuntimeException bad){return;}}
  var request=PactUiInput.parseAppraisal(cmd,desired);if(!PactWire.requestUi(request)){recover("Chưa có kết nối thu mua. Thử lại.");return;}
  awaiting=System.nanoTime()+RESPONSE_TIMEOUT;
 }
 void action(String cmd,String tail){if(!retryable&&frame!=null&&partial==null&&awaiting==0)send("appraisal "+cmd+" "+frame.session()+" "+frame.revision()+tail);}
 void select(int slot,boolean ctrl){action("pick"," "+slot+" "+(ctrl?1:0));}
 void sell(){if(frame!=null&&frame.quote()>0&&!frame.selected().isEmpty())action("sell"," "+frame.quote());}
 boolean ready(){return !retryable&&frame!=null&&partial==null&&awaiting==0;}
 static String money(int amount){return String.format(Locale.ROOT,"%,d",amount).replace(',','.')+" xu";}
 static String rarity(PactAppraisalShop.View v){return paid(v)?"Mua Sao đặc biệt":v.rank()>0&&v.rank()<PactGearCatalog.RARITY.length?PactGearCatalog.RARITY[v.rank()]+" "+PactGearDetail.roman(v.rank()):"Thường";}
 static boolean special(PactAppraisalShop.View v){return v!=null&&(v.rank()>=5||PactGearIdentity.paidArtifact(v.item()));}
 static boolean paid(PactAppraisalShop.View v){return v!=null&&PactGearIdentity.paidArtifact(v.item());}
 static int rankColor(PactAppraisalShop.View v){return v!=null&&v.rank()>0&&v.rank()<PactGearCatalog.COLORS.length?PactGearCatalog.COLORS[v.rank()].border():MUTED;}
 static boolean protectedItem(PactAppraisalShop.View v){return v!=null&&!v.sale()&&!v.item().m_41619_()&&!v.reason().equals("Chưa đủ giá trị 1 xu");}
 static void box(PactOverlay p,PactAppraisalLayout.Box b,int fill,int edge){
  if(b.w()<2||b.h()<2)return;p.rect(b.x(),b.y(),b.w(),b.h(),fill);
  p.rect(b.x(),b.y(),b.w(),1,edge);p.rect(b.x(),b.bottom()-1,b.w(),1,edge);p.rect(b.x(),b.y(),1,b.h(),edge);p.rect(b.right()-1,b.y(),1,b.h(),edge);
 }
 static void text(PactOverlay p,String s,int x,int y,int w,int color){
  if(w>0&&(p.font.m_92895_(s)<=w||p.font.m_92895_("…")<=w)&&y>=0&&y+9<=p.g.m_280206_())p.label(s,x,y,w,color);
 }
 static void rightText(PactOverlay p,String s,int x,int y,int w,int color){int width=Math.min(w,p.font.m_92895_(s));text(p,s,x+w-width,y,width,color);}
 void button(PactOverlay p,String label,PactAppraisalLayout.Box b,boolean enabled,Runnable action){button(p,label,b,enabled,false,action);}
 void button(PactOverlay p,String label,PactAppraisalLayout.Box b,boolean enabled,boolean primary,Runnable action){
  box(p,b,enabled?(primary?GOLD_EDGE:0xff20354d):0xff27354a,enabled?(primary?GOLD:EDGE):EDGE);
  int available=b.w()-4;String visible=label;
  if(p.font.m_92895_(visible)>available){
   if(p.font.m_92895_("…")<=available){int n=visible.length();while(n>0&&p.font.m_92895_(visible.substring(0,n)+"…")>available)n=visible.offsetByCodePoints(n,-1);visible=visible.substring(0,n)+"…";}
   else visible="";
  }
  // Do not paint a black text-shadow over the dark ink on the gold CTA.
  if(!visible.isEmpty()){int tw=p.font.m_92895_(visible);p.g.m_280056_(p.font,visible,b.x()+Math.max(2,(b.w()-tw)/2),b.y()+Math.max(1,(b.h()-9)/2),enabled?(primary?INK:ICE):MUTED,false);}
  if(enabled)hits.add(new Hit(b,action));
 }
 // Local client nonce is known before the open ACK; only the same connection
 // can abandon the matching session. No response or auto-sale is expected.
 void abandon(){
  var con=Minecraft.m_91087_().m_91403_();
  if(client==abandonedClient)return;abandonedClient=client;
  if(con!=null&&con==connection)PactWire.requestUi(new PactUiInput.Request(PactUiInput.ABANDON,client,0,0,0));
 }
 public void m_7379_(){
  if(detailOpen){detailOpen=detailFromConfirm=false;detailScroll=0;hits.clear();reviewHits.clear();return;}
  if(ready()&&frame.confirm()){action("cancel","");hits.clear();return;}
  abandon();clearView();Minecraft.m_91087_().m_91152_(previous);
 }
 public void m_7861_(){abandon();clearView();}
 public boolean m_7043_(){return false;}
 PactAppraisalShop.View view(int slot){return frame!=null&&slot>=0&&slot<frame.views().size()?frame.views().get(slot):null;}
 void openDetail(){detailOpen=true;detailFromConfirm=frame!=null&&frame.confirm();detailScroll=0;hits.clear();slotHits.clear();reviewHits.clear();}
 void focus(int slot){var v=view(slot);if(v!=null&&!v.item().m_41619_()){focusSlot=slot;detailScroll=0;detailCache=null;}}
 static String name(PactAppraisalShop.View v){return v.item().m_41786_().getString();}
 static String slotName(int slot){return slot<9?"Hotbar · ô "+(slot+1):slot<36?"Túi chính · ô "+(slot-8):"Trang bị · ô "+(slot-35);}
 void icon(PactOverlay p,PactAppraisalShop.View v,PactAppraisalLayout.Box b,boolean selected){
  int rim=selected?ICE:v!=null&&v.rank()>0?rankColor(v):EDGE;
  box(p,b,selected?0xff17433e:ITEM,rim);
  if(v==null||v.item().m_41619_())return;
  int ix=b.x()+(b.w()-16)/2,iy=b.y()+(b.h()-16)/2;
  p.g.m_280480_(v.item(),ix,iy);p.g.m_280302_(p.font,v.item(),ix,iy,null);
  if(selected){p.rect(b.x()+1,b.y()+1,6,6,ICE);p.rect(b.x()+2,b.y()+3,1,2,INK);p.rect(b.x()+3,b.y()+4,1,1,INK);p.rect(b.x()+4,b.y()+3,1,1,INK);p.rect(b.x()+5,b.y()+2,1,1,INK);}
  if(protectedItem(v)){
   // Separate padlock from zero-value marker: never claim a 0-price item is locked.
   p.rect(b.x()+1,b.y()+3,7,5,0xffb4824e);p.rect(b.x()+2,b.y()+1,1,3,GOLD);p.rect(b.x()+6,b.y()+1,1,3,GOLD);p.rect(b.x()+3,b.y(),3,1,GOLD);p.rect(b.x()+4,b.y()+4,1,2,INK);
  }else if(!v.sale())p.rect(b.x()+1,b.y()+1,4,1,MUTED);
 }
 void preview(PactOverlay p,PactAppraisalShop.View v,PactAppraisalLayout.Box b){
  box(p,b,INK,rankColor(v));if(v==null||v.item().m_41619_())return;
  int size=Math.max(16,Math.min(b.w(),b.h())-6);float scale=size/16f;
  var pose=p.g.m_280168_();pose.m_85836_();
  try{pose.m_85837_(b.x()+(b.w()-size)/2,b.y()+(b.h()-size)/2,0);pose.m_85841_(scale,scale,1);p.g.m_280480_(v.item(),0,0);}finally{pose.m_85849_();}
 }
 void shell(PactOverlay p,PactAppraisalLayout l){
  box(p,new PactAppraisalLayout.Box(l.x,l.y,l.w,l.h),INK,GOLD_EDGE);
  for(int dx:new int[]{0,l.w-1})for(int dy:new int[]{0,l.h-1}){
   p.rect(l.x+(dx==0?1:dx-7),l.y+dy,7,1,GOLD);p.rect(l.x+dx,l.y+(dy==0?1:dy-7),1,7,GOLD);
  }
 }
 void header(PactOverlay p,PactAppraisalLayout l){
  button(p,l.wide?"‹ Quay lại":"‹",l.back,true,this::m_7379_);
  int tx=l.back.right()+6,statusW=l.wide?82:0;
  text(p,"THU MUA & GIÁM ĐỊNH",tx,l.y+7,l.x+l.w-tx-9-statusW,GOLD);
  if(l.wide){text(p,"Thương hội Tinh Vân",tx,l.y+20,l.w-80,MUTED);rightText(p,ready()?"ĐÃ ĐỒNG BỘ":"ĐANG XỬ LÝ",l.x+l.w-88,l.y+7,80,ready()?ICE:MUTED);p.rect(l.x+7,l.y+31,l.w-14,1,GOLD_EDGE);}
  else p.rect(l.x+5,l.y+19,l.w-10,1,GOLD_EDGE);
 }
 void render(PactOverlay p,int mx,int my){
  advance(System.nanoTime());int sw=p.g.m_280182_(),sh=p.g.m_280206_();hits.clear();slotHits.clear();reviewHits.clear();p.rect(0,0,sw,sh,0x95050b14);
  if(sw<200||sh<170){text(p,"Giảm GUI Scale để xem túi đồ.",4,4,sw-8,GOLD);return;}
  var l=new PactAppraisalLayout(sw,sh);
  if(!retryable&&partial==null&&frame!=null&&detailOpen&&view(focusSlot)!=null){shell(p,l);details(p,l);return;}
  if(!retryable&&partial==null&&frame!=null&&frame.confirm()){confirmation(p,l);return;}
  shell(p,l);
  header(p,l);
  if(retryable){
   var lines=PactGearDetail.wrap(local,l.w-16,p.font::m_92895_);int yy=l.y+(l.wide?43:28);
   for(String line:lines){if(yy+11>l.footerY-6)break;text(p,line,l.x+8,yy,l.w-16,PAPER);yy+=11;}
   button(p,"Thử lại",new PactAppraisalLayout.Box(l.x+(l.w-90)/2,l.footerY,90,16),true,true,this::retry);return;
  }
  if(partial!=null||frame==null||frame.views().isEmpty()){text(p,partial!=null?"Đang đồng bộ túi đồ…":local,l.x+8,l.y+(l.wide?43:28),l.w-16,PAPER);return;}
  if(l.wide)wide(p,l);else compact(p,l);
  drawInventory(p,l,mx,my);
  String message=awaiting!=0?"Đang cập nhật…":local;
  boolean rare=frame.selected().stream().map(this::view).anyMatch(PactAppraisalScreen::special),paid=frame.selected().stream().map(this::view).anyMatch(PactAppraisalScreen::paid);
  if(l.wide){
   text(p,"Ctrl chọn nhiều • Chuột phải khóa/mở",l.inventory.x()+6,l.inventory.bottom()-11,l.inventory.w()-12,MUTED);
   text(p,message,l.x+9,l.footerY+4,l.sell.x()-l.x-17,awaiting!=0?MUTED:ICE);
   // Show authoritative feedback separately, rather than hiding current quote.
   int msgY=l.inspection.bottom()-13;
   if(rare)text(p,paid?"! Mua Sao đặc biệt cần xác nhận":"! V+ cần xác nhận",l.inspection.x()+7,msgY,l.inspection.w()-14,RED);
   else text(p,ready()?"Đã đồng bộ":"Đang cập nhật…",l.inspection.x()+7,msgY,l.inspection.w()-14,awaiting!=0?MUTED:ICE);
  }else{
   int available=l.sell.x()-l.x-12;
   text(p,message,l.x+7,l.footerY+4,available,awaiting!=0?MUTED:ICE);
  }
  // No second appraisal action; one explicit sell button, server quote exact.
  boolean enabled=ready()&&frame.quote()>0&&!frame.selected().isEmpty();
  button(p,(paid?"BÁN ! • ":rare?"BÁN V+ • ":"BÁN • ")+money(frame.coins()),l.sell,enabled,true,this::sell);
 }
 void drawInventory(PactOverlay p,PactAppraisalLayout l,int mx,int my){
  int equipCount=Math.max(0,frame.views().size()-36),equipPages=Math.max(1,(equipCount+8)/9);equipPage=Math.max(0,Math.min(equipPage,equipPages-1));
  if(l.wide){
   text(p,"TRANG BỊ • chỉ xem",l.inventory.x()+6,l.equipY-12,l.inventory.w()-63,MUTED);
   if(equipPages>1){int x=l.inventory.right()-55,y=l.equipY-14;button(p,"‹",new PactAppraisalLayout.Box(x,y,12,12),equipPage>0,()->equipPage--);text(p,(equipPage+1)+"/"+equipPages,x+14,y+2,24,ICE);button(p,"›",new PactAppraisalLayout.Box(x+37,y,12,12),equipPage+1<equipPages,()->equipPage++);}
   text(p,"TÚI CHÍNH • 27 ô",l.inventory.x()+6,l.gridY-11,l.inventory.w()-12,MUTED);
   text(p,"HOTBAR • 9 ô",l.inventory.x()+6,l.hotY-11,l.inventory.w()-12,MUTED);
  }else{
   int lx=l.x+7,lw=l.gridX-lx-3;
   text(p,lw>=44?"TRANG BỊ":"Đồ",lx,l.equipY,lw,MUTED);
   if(equipPages>1){int y=l.equipY+11;button(p,"‹",new PactAppraisalLayout.Box(lx,y,11,11),equipPage>0,()->equipPage--);button(p,"›",new PactAppraisalLayout.Box(lx+12,y,11,11),equipPage+1<equipPages,()->equipPage++);if(lw>=49)text(p,(equipPage+1)+"/"+equipPages,lx+26,y+1,lw-26,ICE);}
   text(p,lw>=44?"TÚI CHÍNH":"Túi",lx,l.gridY,lw,MUTED);text(p,"27 ô",lx,l.gridY+12,lw,MUTED);
   text(p,lw>=44?"HOTBAR":"9 ô",lx,l.hotY,lw,MUTED);
  }
  for(int i=0;i<9&&36+equipPage*9+i<frame.views().size();i++){
   int slot=36+equipPage*9+i;var b=l.equipment(i);icon(p,view(slot),b,false);slotHits.put(slot,b);
  }
  for(int slot=0;slot<36;slot++){
   var b=l.slot(slot);icon(p,view(slot),b,frame.selected().contains(slot));slotHits.put(slot,b);
  }
 }
 void wide(PactOverlay p,PactAppraisalLayout l){
  box(p,l.inventory,PANEL,EDGE);box(p,l.inspection,PANEL,EDGE);
  text(p,"TÚI ĐỒ CỦA BẠN",l.inventory.x()+7,l.inventory.y()+5,l.inventory.w()-45,PAPER);rightText(p,"36 ô",l.inventory.right()-42,l.inventory.y()+5,35,MUTED);
  text(p,"GIÁM ĐỊNH",l.inspection.x()+7,l.inspection.y()+7,l.inspection.w()-90,PAPER);
  rightText(p,frame.selected().size()+" ô đã chọn",l.inspection.right()-81,l.inspection.y()+7,74,ICE);
  box(p,l.focus,CARD,EDGE);var v=view(focusSlot);
  if(v!=null&&!v.item().m_41619_()){
   int previewSize=Math.min(50,l.focus.h()-14);var art=new PactAppraisalLayout.Box(l.focus.x()+5,l.focus.y()+5,previewSize,previewSize);
   preview(p,v,art);int tx=art.right()+6,w=l.focus.right()-tx-5;
   text(p,name(v),tx,l.focus.y()+5,w,PAPER);
   text(p,rarity(v)+" • ×"+v.item().m_41613_(),tx,l.focus.y()+17,w,rankColor(v));
   String durability=PactGearDurability.line(v.item());int durabilityColor=PactGearDetail.durabilityColor(durability);
   text(p,durability,tx,l.focus.y()+29,w,durabilityColor==0?MUTED:durabilityColor);
   if(l.focus.h()>=69){
    String[] parts=v.detail().split(" • ");String extra=Arrays.stream(parts).filter(q->q.startsWith("nâng")||q.startsWith("phù phép")).reduce((a,b)->a+" • "+b).orElse("");
    text(p,extra,tx,l.focus.y()+40,w,MUTED);
   }
   String price=v.sale()?money(v.price()):v.reason();text(p,price,tx,l.focus.bottom()-14,l.detailButton.x()-tx-3,v.sale()?GOLD:RED);
   button(p,"Chi tiết",l.detailButton,true,this::openDetail);
  }else{
   text(p,"Chọn món để giám định tự động",l.focus.x()+6,l.focus.y()+9,l.focus.w()-12,ICE);
   text(p,"Món khóa/cầm/trang bị không bán được.",l.focus.x()+6,l.focus.y()+25,l.focus.w()-12,MUTED);
   text(p,"Xem thông tin ngay, không cần bấm giám định.",l.focus.x()+6,l.focus.y()+40,l.focus.w()-12,MUTED);
  }
  text(p,"MÓN ĐÃ CHỌN",l.list.x(),l.list.y()-11,l.list.w()-54,MUTED);
  int total=frame.selected().size();page=Math.max(0,Math.min(page,Math.max(0,total-l.listRows)));
  if(total>l.listRows){int x=l.list.right()-29,y=l.list.y()-13;button(p,"↑",new PactAppraisalLayout.Box(x,y,13,12),page>0,()->page=Math.max(0,page-l.listRows));button(p,"↓",new PactAppraisalLayout.Box(x+15,y,13,12),page+l.listRows<total,()->page=Math.min(Math.max(0,total-l.listRows),page+l.listRows));}
  for(int i=0;i<l.listRows&&i+page<total;i++)selectedRow(p,view(frame.selected().get(i+page)),new PactAppraisalLayout.Box(l.list.x(),l.list.y()+i*19,l.list.w(),18));
  if(total==0)text(p,"Chưa chọn món nào.",l.list.x()+2,l.list.y()+4,l.list.w()-4,MUTED);
  int yy=l.inspection.bottom()-26;
  text(p,"TỔNG NHẬN",l.inspection.x()+7,yy,l.inspection.w()/2,MUTED);rightText(p,money(frame.coins()),l.inspection.x()+80,yy,l.inspection.w()-87,GOLD);
 }
 void selectedRow(PactOverlay p,PactAppraisalShop.View v,PactAppraisalLayout.Box b){
  if(v==null)return;box(p,b,0xff20354d,EDGE);icon(p,v,new PactAppraisalLayout.Box(b.x()+2,b.y()+1,16,16),true);
  int priceW=Math.max(42,p.font.m_92895_(money(v.price()))+4);
  text(p,(paid(v)?"Mua Sao • ":v.rank()>0?PactGearDetail.roman(v.rank())+" ":"")+name(v)+" ×"+v.item().m_41613_(),b.x()+22,b.y()+4,b.w()-26-priceW,rankColor(v));
  rightText(p,money(v.price()),b.right()-priceW-3,b.y()+4,priceW,GOLD);
 }
 void compact(PactOverlay p,PactAppraisalLayout l){
  box(p,l.inspection,CARD,EDGE);var v=view(focusSlot);int textX=l.inspection.x()+5;
  if(v!=null&&!v.item().m_41619_()){
   icon(p,v,new PactAppraisalLayout.Box(l.inspection.x()+2,l.inspection.y(),16,16),false);textX+=16;
   String state=v.sale()?name(v)+(v.rank()>0?" • "+PactGearDetail.roman(v.rank()):""):v.reason();
   text(p,state,textX,l.inspection.y()+1,l.detailButton.x()-textX-3,v.sale()?PAPER:RED);
   text(p,frame.selected().size()+" ô • "+(v.sale()?money(v.price()):"Chỉ xem"),textX,l.inspection.y()+10,l.detailButton.x()-textX-3,ICE);
   button(p,"Chi tiết",l.detailButton,true,this::openDetail);
  }else text(p,frame.selected().size()+" ô • "+money(frame.coins())+" • Ctrl chọn nhiều",textX,l.inspection.y()+4,l.inspection.w()-10,ICE);
  int below=l.hotY+l.cell+6;
  int rows=Math.max(0,(l.footerY-below-12)/19);
  if(rows>0){
   text(p,frame.selected().size()+" ô đã chọn • Ctrl chọn nhiều",l.x+7,below,l.w-14,MUTED);
   int offset=Math.min(page,Math.max(0,frame.selected().size()-rows));
   for(int i=0;i<rows&&i+offset<frame.selected().size();i++)selectedRow(p,view(frame.selected().get(i+offset)),new PactAppraisalLayout.Box(l.x+7,below+12+i*19,l.w-14,18));
  }
 }
 List<String> detailLines(PactOverlay p,PactAppraisalShop.View v,int width){
  if(detailCache!=null&&detailCache.frame()==frame&&detailCache.slot()==focusSlot&&detailCache.width()==width&&detailCache.font()==p.font)return detailCache.lines();
  var raw=new ArrayList<String>();raw.add("Đã chọn "+frame.selected().size()+" ô • Tổng "+money(frame.coins()));
  raw.add("Thông tin món đang xem");raw.add(name(v));raw.add(rarity(v)+" • ×"+v.item().m_41613_()+" • "+slotName(v.slot()));raw.add(PactGearDurability.line(v.item()));raw.add(v.sale()?"Giá món: "+money(v.price()):"Không bán: "+v.reason());
  if(!v.detail().isBlank())raw.add(v.detail());
  raw.addAll(PactGearCompare.compare(frame.views(),v));
  // Use Minecraft's real tooltip path, including Forge ItemTooltipEvent/affixes.
  for(var line:Screen.m_280152_(Minecraft.m_91087_(),v.item()))raw.add(line.getString());
  if(!frame.selected().isEmpty()){raw.add("Danh sách món đã chọn");for(int slot:frame.selected()){var row=view(slot);if(row!=null)raw.add((paid(row)?"Mua Sao • ":row.rank()>0?PactGearDetail.roman(row.rank())+" • ":"")+name(row)+" ×"+row.item().m_41613_()+" • "+money(row.price()));}}
  var out=new ArrayList<String>();for(String line:raw)out.addAll(PactGearDetail.wrap(line,width,p.font::m_92895_));
  var result=List.copyOf(out);detailCache=new DetailCache(frame,focusSlot,width,p.font,result);return result;
 }
 void details(PactOverlay p,PactAppraisalLayout l){
  var v=view(focusSlot);if(v==null)return;
  text(p,"CHI TIẾT VẬT PHẨM",l.x+8,l.y+7,l.w-16,GOLD);
  button(p,detailFromConfirm?"‹ Xác nhận":"‹ Quay lại",new PactAppraisalLayout.Box(l.x+7,l.footerY,68,16),true,this::m_7379_);
  var art=new PactAppraisalLayout.Box(l.x+9,l.y+27,46,46);preview(p,v,art);
  int tx=art.right()+7,tw=l.x+l.w-tx-9;
  text(p,name(v),tx,l.y+27,tw,PAPER);text(p,rarity(v),tx,l.y+40,tw,rankColor(v));text(p,v.sale()?money(v.price()):v.reason(),tx,l.y+53,tw,v.sale()?GOLD:RED);
  int top=l.y+79,rows=Math.max(1,(l.footerY-top-5)/12);var lines=detailLines(p,v,l.w-24);
  detailMax=Math.max(0,lines.size()-rows);detailScroll=Math.max(0,Math.min(detailMax,detailScroll));
  for(int i=0;i<rows&&i+detailScroll<lines.size();i++)text(p,lines.get(i+detailScroll),l.x+9,top+i*12,l.w-18,PAPER);
  if(detailMax>0){int x=l.x+l.w-38;button(p,"↑",new PactAppraisalLayout.Box(x,l.footerY,14,16),detailScroll>0,()->detailScroll=Math.max(0,detailScroll-rows));button(p,"↓",new PactAppraisalLayout.Box(x+16,l.footerY,14,16),detailScroll<detailMax,()->detailScroll=Math.min(detailMax,detailScroll+rows));}
  rightText(p,"Cuộn • "+(detailScroll+1)+"/"+Math.max(1,lines.size()),l.x+80,l.footerY+4,Math.max(0,l.w-126),MUTED);
 }
 void confirmation(PactOverlay p,PactAppraisalLayout l){
  var valuable=frame.selected().stream().map(this::view).filter(PactAppraisalScreen::special).toList();
  boolean includesPaid=valuable.stream().anyMatch(PactAppraisalScreen::paid);
  // Standalone centered modal, not a layer over a rendered bag. Short quotes
  // use a shorter window; many rares use paged rows instead of hidden overflow.
  int w=Math.min(l.w,500),h=Math.min(l.h,Math.max(136,86+valuable.size()*25));
  int x=l.x+(l.w-w)/2,y=l.y+(l.h-h)/2,footer=y+h-21;
  box(p,new PactAppraisalLayout.Box(x,y,w,h),INK,GOLD_EDGE);
  box(p,new PactAppraisalLayout.Box(x+6,y+6,w-12,26),RED_BG,0xff995057);
  text(p,includesPaid?"! XÁC NHẬN BÁN ĐẶC BIỆT":"! XÁC NHẬN BÁN V+",x+12,y+10,w-24,GOLD);
  text(p,includesPaid?"V+ / Mua Sao đặc biệt • xem chi tiết":"Bấm món quý để xem đủ chi tiết.",x+12,y+22,w-24,PAPER);
  int rowH=25,start=y+37,rowBottom=footer-26;
  int rows=Math.max(1,(rowBottom-start)/rowH),pages=Math.max(1,(valuable.size()+rows-1)/rows);confirmPage=Math.max(0,Math.min(confirmPage,pages-1));
  for(int i=0;i<rows&&confirmPage*rows+i<valuable.size();i++){
   var v=valuable.get(confirmPage*rows+i);reviewed.set(v.slot());int yy=start+i*rowH;
   var b=new PactAppraisalLayout.Box(x+8,yy,w-16,rowH-2);box(p,b,CARD,EDGE);
   icon(p,v,new PactAppraisalLayout.Box(b.x()+2,yy+3,18,18),false);reviewHits.put(v.slot(),b);
   int priceW=Math.max(42,p.font.m_92895_(money(v.price()))+4);
   text(p,(paid(v)?"Mua Sao":PactGearDetail.roman(v.rank()))+" • "+name(v),b.x()+26,yy+3,b.w()-30-priceW,rankColor(v));
   text(p,slotName(v.slot())+" ×"+v.item().m_41613_(),b.x()+26,yy+14,b.w()-30-priceW,MUTED);
   rightText(p,money(v.price()),b.right()-priceW-4,yy+7,priceW,GOLD);
  }
  int reviewedCount=(int)valuable.stream().filter(v->reviewed.get(v.slot())).count();
  text(p,"Đã xem "+reviewedCount+"/"+valuable.size()+" quý • "+(confirmPage+1)+"/"+pages,x+8,footer-23,w-16,ICE);
  text(p,"Tổng "+frame.selected().size()+" ô: "+money(frame.coins()),x+8,footer-12,w-16,GOLD);
  button(p,"Hủy",new PactAppraisalLayout.Box(x+6,footer,43,16),ready(),()->action("cancel",""));
  if(pages>1){button(p,"‹",new PactAppraisalLayout.Box(x+51,footer,14,16),confirmPage>0,()->confirmPage--);button(p,"›",new PactAppraisalLayout.Box(x+67,footer,14,16),confirmPage+1<pages,()->confirmPage++);}
  boolean allReviewed=!valuable.isEmpty()&&reviewedCount==valuable.size();
  button(p,allReviewed?"Xác nhận bán":"Xem mọi trang",new PactAppraisalLayout.Box(x+w-103,footer,97,16),allReviewed&&ready(),true,()->action("confirm"," "+frame.quote()));
 }
 // Small non-interactive summary never covers the sales footer. Complete
 // native lore is unchanged in the dedicated scrollable focus detail.
 void hoverSummary(PactOverlay p,PactAppraisalShop.View v,int mx,int my){
  int sw=p.g.m_280182_(),sh=p.g.m_280206_();var layout=new PactAppraisalLayout(sw,sh);
  String durability=PactGearDurability.line(v.item());
  List<String> lines=List.of(name(v),paid(v)?"Trang bị Mua Sao đặc biệt":rarity(v)+" • ×"+v.item().m_41613_(),durability,v.sale()?money(v.price()):v.reason(),"Bấm món → Chi tiết");
  int width=Math.min(180,Math.max(112,lines.stream().mapToInt(p.font::m_92895_).max().orElse(100)+12));
  var b=PactTooltipBounds.summary(sw,sh,layout.footerY,mx,my,width,lines.size());
  // Minecraft item/model icons render at higher z than ordinary GUI text.
  // Use the native tooltip layer so real 3D icons cannot bleed through it.
  var pose=p.g.m_280168_();pose.m_85836_();
  try{pose.m_85837_(0,0,400);
   box(p,new PactAppraisalLayout.Box(b.x(),b.y(),b.w(),b.h()),INK,rankColor(v));
   for(int i=0;i<lines.size();i++){int y=b.y()+4+i*11;if(y+9>b.y()+b.h()-2)break;text(p,lines.get(i),b.x()+6,y,b.w()-12,i==0?PAPER:i==1?rankColor(v):i==3?v.sale()?GOLD:RED:MUTED);}
  }finally{pose.m_85849_();}
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float d){
  connectionChanged(Minecraft.m_91087_().m_91403_());advance(System.nanoTime());
  if(ready()&&System.nanoTime()>=nextRefresh){nextRefresh=System.nanoTime()+10_000_000_000L;action("refresh","");}
  var font=Minecraft.m_91087_().f_91062_;render(new PactOverlay(g,font),mx,my);
  if(ready()&&!frame.confirm()&&!detailOpen)for(var e:slotHits.entrySet())if(e.getValue().has(mx,my)){
   var v=view(e.getKey());if(v!=null&&!v.item().m_41619_())hoverSummary(new PactOverlay(g,font),v,mx,my);break;
  }
 }
 public boolean m_6375_(double x,double y,int b){
  advance(System.nanoTime());if(b==0)for(var h:hits)if(h.box.has(x,y)){h.action.run();return true;}
  // Long native tooltip overlays can cover the prices and irreversible
  // confirm button. A rare row instead opens a scrollable exact stack view.
  if(ready()&&frame.confirm()&&!detailOpen&&b==0)for(var e:reviewHits.entrySet())if(e.getValue().has(x,y)){focus(e.getKey());openDetail();return true;}
  if(ready()&&!frame.confirm()&&!detailOpen)for(var e:slotHits.entrySet())if(e.getValue().has(x,y)){
   var v=view(e.getKey());if(v==null||v.item().m_41619_())return true;focus(e.getKey());
   if(e.getKey()>=36)return true;
   if(b==1){action("lock"," "+e.getKey());return true;}
   if(b==0){if(v.sale())select(e.getKey(),Screen.m_96637_());return true;}
  }
  return false;
 }
 public boolean m_6050_(double x,double y,double d){
  int delta=d<0?1:-1;
  if(detailOpen)detailScroll=Math.max(0,Math.min(detailMax,detailScroll+delta));
  else if(frame!=null&&frame.confirm())confirmPage=Math.max(0,confirmPage+delta);
  else page=Math.max(0,Math.min(frame==null?0:frame.selected().size(),page+delta));return true;
 }
}

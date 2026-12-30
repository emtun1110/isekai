package vn.isekai;

import java.util.List;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Private in-game catalog preview, never sends a purchase or equip request. */
final class PactCosmeticScreen extends Screen {
 static final int W=620,H=355,GOLD=0xffedca8a,PAPER=0xffe8edf4,MUTED=0xffa4b1c5,INK=0xff0b1422,CARD=0xff152237,EDGE=0xff40536b;
 static final int[] TIER_ACCENTS={0xff8296a7,0xffb0becb,0xff81d1a6,0xff78bdf4,0xffc39aef,0xffedbd72,0xffff987e,0xffd4a2ff,0xffffdd88};
 static int accent(int tier){return TIER_ACCENTS[Math.max(0,Math.min(8,tier))];}
 static void panel(PactOverlay p,int x,int y,int w,int h,int edge){
  frame(p,x,y,w,h,0xff0e1929,0xff34445c);p.rect(x+1,y+1,w-2,1,edge);
  p.rect(x+2,y+2,13,1,edge);p.rect(x+2,y+2,1,8,edge);
  p.rect(x+w-15,y+2,13,1,edge);p.rect(x+w-3,y+2,1,8,edge);
 }
 static void glint(PactOverlay p,int x,int y,int c){p.rect(x-2,y,5,1,c);p.rect(x,y-2,1,5,c);}
 static void gradient(PactOverlay p,int x,int y,int w,int h,int top,int bottom){
  for(int i=0;i<h;i+=3){float t=i/(float)Math.max(1,h-1);int r=(int)(((top>>16)&255)*(1-t)+((bottom>>16)&255)*t),g=(int)(((top>>8)&255)*(1-t)+((bottom>>8)&255)*t),b=(int)((top&255)*(1-t)+(bottom&255)*t);p.rect(x,y+i,w,Math.min(3,h-i),0xff000000|r<<16|g<<8|b);}
 }
 static void stage(PactOverlay p,int x,int y,int w,int h,int color){
  frame(p,x,y,w,h,0xff0c1626,color);gradient(p,x+2,y+2,w-4,h-4,0xff1a2b41,0xff101827);
  for(int i=0;i<9;i++){int xx=x+12+(i*43)%(w-24),yy=y+12+(i*31)%(h-24);glint(p,xx,yy,0xff435571);}
  p.rect(x+10,y+h-12,w-20,1,color);p.rect(x+35,y+h-9,w-70,1,0xff63708a);
  glint(p,x+10,y+10,color);glint(p,x+w-11,y+10,color);
 }
 final Screen previous;
 int tier=7,page=0;
 String query="";
 boolean typing,sortName,allTiers,zoom;
 long revealStart=-1;
 static int serial;
 long available,owned,deadline,quoteNonce;
 int waiting,waitingIndex=-1;
 boolean confirmPurchase,revealActual;
 String notice="";
 int index(){return PactCosmeticCatalog.models().indexOf(selected);}
 boolean canBuy(){int i=index();return i>=0&&(available&(1L<<i))!=0;}
 boolean hasOwned(){int i=index();return i>=0&&(owned&(1L<<i))!=0;}
 void request(int op,int i){
  if(waiting!=0||Minecraft.m_91087_().m_91403_()==null||PactCosmeticNet.channel==null)return;
  serial=serial==Integer.MAX_VALUE?1:serial+1;waiting=serial;waitingIndex=i;deadline=System.nanoTime()+10_000_000_000L;notice="Đang xử lý…";
  PactCosmeticNet.request(op,i,serial,op==2?quoteNonce:0);if(op==2)quoteNonce=0;
 }
 static void receive(PactCosmeticNet.State state){
  if(!(Minecraft.m_91087_().f_91080_ instanceof PactCosmeticScreen s)||state.serial()!=s.waiting||state.index()!=s.waitingIndex)return;
  s.available=state.available();s.owned=state.owned();
  if("PENDING".equals(state.result())){
   s.deadline=System.nanoTime()+50_000_000_000L;
   s.notice="Đang xếp lượt mua • chờ kết quả";return;
  }
  s.waiting=0;
  if(state.result().matches("WAIT:[0-9]{1,2}")){
   int at=Integer.parseInt(state.result().substring(5));
   if(at<PactCosmeticCatalog.models().size()){s.notice="Đang xử lý: "+PactCosmeticCatalog.models().get(at).name()+" • mở lại để kiểm tra";return;}
  }
  if(state.result().startsWith("LAST:")){
   String[] fields=state.result().split(":",3);
   if(fields.length==3&&fields[2].matches("[0-9]{1,2}")){
    int at=Integer.parseInt(fields[2]);
    if(at<PactCosmeticCatalog.models().size()){
     String label=PactCosmeticCatalog.models().get(at).name();
     s.notice="Giao dịch gần nhất: "+label+" • "+switch(fields[1]){
      case "PURCHASED","OWNED"->"Đã sở hữu";
      case "INSUFFICIENT"->"Không đủ xu";
      case "CANCELLED","EXPIRED"->"Chưa mua";
      case "GRANT_WAIT"->"Đang đối chiếu quyền";case "SAVE_WAIT"->"Chưa xác minh lưu";case "REFUNDED"->"Đã hoàn xu";
      default->"Kiểm tra lại";
     };
     return;
    }
   }
  }
  s.notice=switch(state.result()){
   case "STATUS"->"";case "PURCHASED"->"Đã mở khóa ngoại trang";case "OWNED"->"Bạn đã sở hữu";
   case "INSUFFICIENT"->"Không đủ xu";case "EQUIPPED"->"Đã mặc ngoại trang";case "RESET"->"Đã về skin Minecraft";
   case "GRANT_WAIT"->"Đang đối chiếu quyền YSM • mở lại để xem";case "SAVE_WAIT"->"Chưa xác minh lưu • không mua lại";case "REFUNDED"->"Đã hoàn lại xu";
   case "BUSY"->"Đang có lượt mua • thử lại sau";case "CANCELLED"->"Lượt mua đã hủy • chưa trừ xu";case "QUOTE"->"Xác nhận giá";case "EXPIRED"->"Báo giá hết hạn · chọn lại";default->"Chưa thể giao dịch";
  };
  if("QUOTE".equals(state.result())&&state.nonce()>0&&state.index()==s.index()&&s.canBuy()&&!s.hasOwned()){s.quoteNonce=state.nonce();s.confirmPurchase=true;}
  if("PURCHASED".equals(state.result())&&state.index()>=0&&state.index()<PactCosmeticCatalog.models().size()&&(s.owned&(1L<<state.index()))!=0){
   s.selected=PactCosmeticCatalog.models().get(state.index());s.revealActual=true;s.revealStart=System.nanoTime();
  }
 }
 @Override public void m_86600_(){if(waiting!=0&&System.nanoTime()>deadline){waiting=0;notice="Chưa có phản hồi · mở lại để kiểm tra";available=0;}}

 long revealElapsed(){return revealStart<0?0:Math.max(0,(System.nanoTime()-revealStart)/1_000_000L);}
 boolean revealing(){return revealStart>=0;}
 void startReveal(){if(!revealing()&&!rows().isEmpty()){typing=false;revealActual=false;revealStart=System.nanoTime();}}
 PactCosmeticCatalog.Model selected=PactCosmeticCatalog.models().stream().filter(r->r.image()==58).findFirst().orElseThrow();
 double scale=1,ox,oy;
 PactCosmeticScreen(Screen previous){super(Component.m_237113_("Ngoại Trang"));this.previous=previous;}
 static void open(Screen previous){var s=new PactCosmeticScreen(previous);Minecraft.m_91087_().m_91152_(s);s.request(0,-1);}
 public boolean m_7043_(){return false;}
 public void m_7379_(){Minecraft.m_91087_().m_91152_(previous);}
 List<PactCosmeticCatalog.Model> rows(){return PactCosmeticGallery.filter(tier,allTiers,sortName,query);}
 int last(){return PactCosmeticGallery.last(rows().size());}
 void refilter(){page=0;var r=rows();if(!r.isEmpty()&&!r.contains(selected))selected=r.get(0);}
 static void frame(PactOverlay p,int x,int y,int w,int h,int fill,int border){
  p.rect(x,y,w,h,border);p.rect(x+1,y+1,w-2,h-2,fill);
 }
 static void image(GuiGraphics g,PactCosmeticCatalog.Model r,int x,int y,int w,int h){
  // Private screenshot, intentionally not a live YSM renderer or third-party model.
  if(w<1||h<1)return;
  var art=PactCosmeticGallery.art(r.image(),w,h);
  var synced=GalleryClient.find(r.image());
  if(synced!=null){int side=Math.min(w,h);var stack=g.m_280168_();stack.m_85836_();try{stack.m_85837_(x+(w-side)/2,y+(h-side)/2,0);stack.m_85841_(side/256f,side/256f,1f);g.m_280218_(synced,0,0,0,0,256,256);}finally{stack.m_85849_();}return;}
  var tex=new ResourceLocation("isekai","textures/gui/cosmetics/"+r.image()+".png");
  if(Minecraft.m_91087_().m_91098_().m_213713_(tex).isEmpty()){
   var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);int ac=accent(r.tier());
   centered(p,"✦",x,y+h/3,w,ac);centered(p,GalleryClient.loading(r.image())?"Đang tải…":"Chưa có ảnh",x,y+h/2,w,MUTED);return;
  }
  var pose=g.m_280168_();pose.m_85836_();try{pose.m_85837_(x+art.x(),y+art.y(),0);pose.m_85841_((float)art.scale(),(float)art.scale(),1f);g.m_280218_(tex,0,0,0,0,256,256);}finally{pose.m_85849_();}
 }
 static void motionImage(GuiGraphics g,PactCosmeticCatalog.Model r,int x,int y,int w,int h){
  var tex=GalleryMotionClient.find(r.image());
  if(tex==null){image(g,r,x,y,w,h);return;}
  int side=Math.min(w,h);if(side<1)return;
  var pose=g.m_280168_();pose.m_85836_();
  try{pose.m_85837_(x+(w-side)/2,y+(h-side)/2,0);pose.m_85841_(side/256f,side/256f,1f);g.m_280218_(tex,0,0,0,0,256,256);}
  finally{pose.m_85849_();}
 }
 static void galleryStage(GuiGraphics g,int t,int x,int y,int w,int h){
  if(w<1||h<1)return;var pose=g.m_280168_();pose.m_85836_();try{
   pose.m_85837_(x,y,0);pose.m_85841_(w/256f,h/256f,1f);
   g.m_280218_(new ResourceLocation("isekai","textures/gui/gallery-stage/"+t+".png"),0,0,0,0,256,256);
  }finally{pose.m_85849_();}
 }
 static void ornament(PactOverlay p,int x,int y,int w,int h,int c){
  p.rect(x,y,w,1,c);p.rect(x,y+h-1,w,1,c);p.rect(x,y,1,h,c);p.rect(x+w-1,y,1,h,c);
  glint(p,x+4,y+4,c);glint(p,x+w-5,y+4,c);glint(p,x+4,y+h-5,c);glint(p,x+w-5,y+h-5,c);
 }
 static void centered(PactOverlay p,String s,int x,int y,int width,int color){
  int w=Math.min(width,p.font.m_92895_(s));p.label(s,x+(width-w)/2,y,width,color);
 }
 static int translucent(int color,int alpha){return (Math.max(0,Math.min(255,alpha))<<24)|(color&0xffffff);}
 static void revealArt(GuiGraphics g,int tier,int x,int y,int size){
  if(size<=0)return;var pose=g.m_280168_();pose.m_85836_();try{
   pose.m_85837_(x,y,0);pose.m_85841_(size/256f,size/256f,1f);
   RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
   g.m_280218_(new ResourceLocation("isekai","textures/gui/cosmetic-reveal/"+tier+".png"),0,0,0,0,256,256);
  }finally{RenderSystem.disableBlend();pose.m_85849_();}
 }
 void renderReveal(GuiGraphics g,PactOverlay p){
  int t=selected.tier(),ac=accent(t);var style=PactCosmeticReveal.profile(t);
  long elapsed=revealElapsed();double q=PactCosmeticReveal.progress(t,elapsed);
  double seconds=Math.min(elapsed/1000d,10000d);
  boolean ready=PactCosmeticReveal.ready(t,elapsed);
  panel(p,71,7,478,341,ac);frame(p,78,13,464,28,0xff101a2b,ac);
  centered(p,"✦  "+style.title()+"  ✦",84,18,452,ac);
  centered(p,revealActual?"ĐÃ MỞ KHÓA NGOẠI TRANG":"MÔ PHỎNG NHẬN NGOẠI TRANG · KHÔNG TRỪ XU",84,30,452,MUTED);
  galleryStage(g,t,80,45,460,245);
  double bloom=Math.min(1,q*2.8),ease=1-Math.pow(1-bloom,3);
  int size=(int)(126+122*ease);
  revealArt(g,t,310-size/2,162-size/2,size);
  // Rising dust and orbiting sparks, independent of screen or frame rate.
  for(int i=0;i<style.particles();i++){
   double a=i*2.399963229728653+seconds*(0.26+0.018*t);
   double radius=(32+(i*41)%100)*(0.42+0.58*ease);
   int x=(int)(310+Math.cos(a)*radius*1.52),y=(int)(162+Math.sin(a)*radius*0.80);
   int alpha=(int)(30+120*(0.5+0.5*Math.sin(i*.9+seconds*2.1))*ease);
   if(x<91||x>529||y<51||y>283)continue;
   int c=translucent(i%5==0?0xfffff2cf:ac,alpha);
   if(i%5==0&&t>=4)glint(p,x,y,c);else p.rect(x,y,i%7==0?2:1,i%7==0?2:1,c);
  }
  // A low-opacity single bloom, never repeated white flashes.
  if(q>0.26&&q<0.42){int a=(int)(34*Math.sin((q-0.26)/0.16*Math.PI));p.rect(82,47,456,241,translucent(ac,a));}
  double appear=Math.max(0,Math.min(1,(q-.18)/.28));
  if(appear>0){int h=(int)(90+133*(1-Math.pow(1-appear,3)));motionImage(g,selected,151,50+(223-h)/2,318,h);}
  ornament(p,80,45,460,245,translucent(ac,180));
  frame(p,80,291,460,26,0xff101a2b,ac);
  centered(p,ready?selected.name()+" · "+PactCosmeticCatalog.ROMAN[t]+" · "+PactCosmeticCatalog.money(selected.price()):style.subtitle(),86,297,448,ready?PAPER:ac);
  p.rect(86,310,448,2,0xff334459);p.rect(86,310,(int)(448*q),2,ac);
  frame(p,204,321,212,20,ready?0xff25344a:CARD,ready?ac:EDGE);
  centered(p,ready?(revealActual?"✦ Hoàn tất":"✦ Hoàn tất xem thử"):"Đang mở phong ấn…",204,327,212,ready?ac:MUTED);
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  int sw=g.m_280182_(),sh=g.m_280206_();scale=Math.min(1.0,Math.min((sw-8.0)/W,(sh-8.0)/H));if(scale<=0)return;
  ox=(sw-W*scale)/2;oy=(sh-H*scale)/2;double mouseX=(mx-ox)/scale,mouseY=(my-oy)/scale;
  var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);p.rect(0,0,sw,sh,0x95050b14);
  var pose=g.m_280168_();pose.m_85836_();try{
   pose.m_85837_(ox,oy,0);pose.m_85841_((float)scale,(float)scale,1f);
   gradient(p,0,0,W,H,0xff132840,0xff0b192e);ornament(p,0,0,W,H,GOLD);
   if(revealing()){renderReveal(g,p);return;}
   if(confirmPurchase){
    int ac=accent(selected.tier());panel(p,135,86,350,180,ac);
    centered(p,"XÁC NHẬN MỞ KHÓA",145,98,330,ac);
    image(g,selected,148,111,105,95);p.label(selected.name(),260,125,215,PAPER);
    p.label("Trừ "+PactCosmeticCatalog.money(selected.price()),260,143,215,ac);
    p.label("Chỉ thanh toán một lần.",260,160,215,MUTED);
    frame(p,147,232,157,22,CARD,EDGE);centered(p,"Hủy",147,240,157,PAPER);
    frame(p,316,232,157,22,CARD,ac);centered(p,"Xác nhận mua",316,240,157,ac);
    return;
   }
   // Render zoom exclusively so queued text from the underlying menu cannot overdraw it.
   if(zoom&&!rows().isEmpty()){
    int ac=accent(selected.tier());panel(p,111,8,398,339,ac);
    centered(p,selected.name()+" · "+PactCosmeticCatalog.ROMAN[selected.tier()],118,17,384,ac);
    galleryStage(g,selected.tier(),119,32,382,274);motionImage(g,selected,141,39,338,260);
    frame(p,119,310,382,28,CARD,ac);centered(p,"‹ Đóng xem trước",119,320,382,ac);
    return;
   }

   frame(p,5,5,W-10,31,0xff111d31,0xff69563b);
   p.rect(9,9,26,23,0xff303349);ornament(p,9,9,26,23,GOLD);centered(p,"✦",9,15,26,GOLD);
   p.label("ISEKAI",43,11,72,GOLD);p.label("NGOẠI TRANG",43,23,300,PAPER);
   if(Minecraft.m_91087_().m_91403_()!=null){frame(p,369,9,116,23,CARD,EDGE);centered(p,"Skin mặc định",369,16,116,MUTED);}
   frame(p,490,9,118,23,CARD,0xff897048);centered(p,"‹ Quay lại",490,16,118,GOLD);
   panel(p,9,41,112,300,GOLD);p.label("PHẨM CHẤT",15,47,100,GOLD);
   for(int t=8;t>=1;t--){
    int y=59+(8-t)*30;int c=accent(t);boolean active=!allTiers&&t==tier;
    frame(p,14,y,102,27,active?0xff33334a:0xff121f31,active?c:EDGE);
    p.rect(15,y+1,2,25,c);p.label(PactCosmeticCatalog.ROMAN[t]+" · "+PactCosmeticCatalog.TIERS[t],19,y+3,94,c);
    var list=PactCosmeticCatalog.tier(t);p.label(PactCosmeticCatalog.money(list.get(0).price()),19,y+15,79,PAPER);
    p.label(Integer.toString(list.size()),102,y+15,12,c);
   }
   frame(p,14,304,102,26,allTiers?0xff33334a:CARD,allTiers?GOLD:EDGE);centered(p,"✦ Tất cả",14,313,102,GOLD);
   int selectedAccent=allTiers?GOLD:accent(tier);panel(p,125,41,308,300,selectedAccent);
   frame(p,130,46,190,24,CARD,typing?GOLD:EDGE);p.label(query.isEmpty()?"Tìm ngoại trang…":query+(typing?"|":""),135,54,178,query.isEmpty()?MUTED:PAPER);
   frame(p,324,46,46,24,CARD,sortName?GOLD:EDGE);centered(p,sortName?"A–Z":"Bậc",324,54,46,sortName?GOLD:MUTED);
   var list=rows();page=Math.min(page,last());int visible=Math.min(6,Math.max(0,list.size()-page*6));
   centered(p,list.size()+" mẫu",373,54,55,MUTED);
   for(int i=0;i<visible;i++){
    var r=list.get(page*6+i);var b=PactCosmeticGallery.card(list.size(),page,i);int x=b.x(),y=b.y(),w=b.w(),h=b.h(),c=accent(r.tier());
    boolean hover=b.contains(mouseX,mouseY);frame(p,x,y,w,h,0xff111b2b,r==selected?c:hover?0xff91a9c1:EDGE);
    galleryStage(g,r.tier(),x+2,y+2,w-4,h-28);
    image(g,r,x+4,y+9,w-8,h-42);
    frame(p,x+4,y+4,26,13,0xff101b29,c);centered(p,PactCosmeticCatalog.ROMAN[r.tier()],x+4,y+7,26,c);
    if(r==selected){ornament(p,x,y,w,h,c);glint(p,x+w-7,y+8,c);}
    p.rect(x+2,y+h-25,w-4,23,0xff101a2b);p.rect(x+4,y+h-25,w-8,1,c);
    centered(p,r.name(),x+3,y+h-21,w-6,PAPER);centered(p,PactCosmeticCatalog.money(r.price()),x+3,y+h-10,w-6,c);
   }
   if(list.isEmpty())centered(p,"Không tìm thấy mẫu phù hợp",128,160,300,MUTED);
   frame(p,130,320,80,15,CARD,EDGE);centered(p,"‹ Trước",130,324,80,page>0?PAPER:MUTED);
   frame(p,344,320,84,15,CARD,EDGE);centered(p,"Sau ›",344,324,84,page<last()?PAPER:MUTED);
   centered(p,(page+1)+"/"+(last()+1),258,324,50,PAPER);
   int ac=accent(selected.tier());panel(p,438,41,174,300,ac);
   p.label("✦  XEM TRƯỚC",445,48,162,ac);
   if(list.isEmpty()){p.label("Không có mẫu phù hợp",446,67,160,MUTED);}
   else {
    p.label(selected.name(),446,63,160,PAPER);
    p.label(PactCosmeticCatalog.ROMAN[selected.tier()]+" · "+PactCosmeticCatalog.TIERS[selected.tier()],446,75,160,ac);
    frame(p,444,88,162,167,CARD,ac);galleryStage(g,selected.tier(),446,90,158,163);
    motionImage(g,selected,448,91,154,156);
    // A few moving glints give the stage subtle life without affecting gameplay.
    double tt=System.nanoTime()/1_000_000_000d;for(int j=0;j<5;j++){int yy=98+(int)((tt*8+j*29)%138);int xx=451+(j*47)%148;int alpha=55+(int)(65*(1+Math.sin(tt*2+j))/2);glint(p,xx,yy,(alpha<<24)|(ac&0xffffff));}
    frame(p,552,237,49,13,0xff152338,ac);centered(p,"Phóng to",552,240,49,ac);
    p.label(notice.isBlank()?"Ảnh xem trước":notice,446,259,160,MUTED);
    frame(p,444,271,162,32,0xff132134,EDGE);p.label(hasOwned()?"ĐÃ SỞ HỮU":canBuy()?"GIÁ MỞ KHÓA":"GIÁ · Chưa mở bán",450,276,150,MUTED);p.label(PactCosmeticCatalog.money(selected.price()),450,290,150,ac);
    if(canBuy()){
     frame(p,444,309,78,25,CARD,ac);centered(p,hasOwned()?"Mặc":"Mở khóa",444,317,78,ac);
     frame(p,526,309,80,25,CARD,EDGE);centered(p,"Hiệu ứng",526,317,80,ac);
    }else{frame(p,444,309,162,25,CARD,0xff63778f);centered(p,"✦ Xem hiệu ứng nhận",444,317,162,ac);}
   }

  }finally{pose.m_85849_();}
 }
 public boolean m_6375_(double x,double y,int button){
  if(button!=0||scale<=0)return false;double a=(x-ox)/scale,b=(y-oy)/scale;
  if(revealing()){if(PactCosmeticReveal.ready(selected.tier(),revealElapsed())&&a>=204&&a<416&&b>=321&&b<341)revealStart=-1;return true;}
  if(confirmPurchase){
   if(b>=232&&b<254&&a>=147&&a<304){confirmPurchase=false;return true;}
   if(b>=232&&b<254&&a>=316&&a<473){confirmPurchase=false;if(canBuy()&&!hasOwned())request(2,index());return true;}
   return true;
  }
  if(waiting!=0)return true;
  if(zoom){zoom=false;return true;}
  if(a>=369&&a<485&&b>=9&&b<32&&Minecraft.m_91087_().m_91403_()!=null){request(4,-1);return true;}
  if(a>=490&&a<608&&b>=7&&b<35){m_7379_();return true;}
  if(a>=14&&a<116&&b>=59&&b<299){tier=8-(int)((b-59)/30);allTiers=false;query="";typing=false;refilter();return true;}
  if(a>=14&&a<116&&b>=304&&b<330){allTiers=true;query="";typing=false;refilter();return true;}
  if(a>=130&&a<320&&b>=46&&b<70){typing=true;return true;}
  if(a>=324&&a<370&&b>=46&&b<70){sortName=!sortName;refilter();return true;}
  typing=false;var r=rows();int hit=PactCosmeticGallery.hit(r.size(),page,a,b);
  if(hit>=0){selected=r.get(page*6+hit);return true;}
  if(b>=320&&b<335&&a>=130&&a<210){page=Math.max(0,page-1);return true;}
  if(b>=320&&b<335&&a>=344&&a<428){page=Math.min(last(),page+1);return true;}
  if(a>=444&&a<606&&b>=309&&b<334&&!r.isEmpty()){
   if(canBuy()&&a<522){if(hasOwned())request(3,index());else request(1,index());}
   else startReveal();
   return true;
  }
  if(a>=444&&a<606&&b>=88&&b<255&&!r.isEmpty()){zoom=true;return true;}
  return true;
 }
 public boolean m_6050_(double x,double y,double d){if(!revealing()&&!zoom&&!confirmPurchase&&waiting==0&&d!=0)page=Math.max(0,Math.min(last(),page+(d>0?-1:1)));return true;}
 public boolean m_7933_(int key,int scan,int mods){
  if(revealing())return true;
  if(waiting!=0){if(key==256)m_7379_();return true;}
  if(confirmPurchase){if(key==256)confirmPurchase=false;return true;}
  if(key==256){if(zoom){zoom=false;return true;}m_7379_();return true;}
  if(typing&&key==259&&!query.isEmpty()){query=query.substring(0,query.length()-1);refilter();return true;}
  if(typing&&key==257){typing=false;return true;}
  return false;
 }
 public boolean m_5534_(char c,int mods){if(!revealing()&&!confirmPurchase&&waiting==0&&typing&&!Character.isISOControl(c)&&query.length()<48){query+=c;refilter();return true;}return false;}
}


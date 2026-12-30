package vn.isekai;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client-only map; points, effects and reset quotes remain authoritative on the server. */
final class PactTreeScreen extends Screen {
 static final String ENTRY="@skilltree";
 static final int PRICE=10_000,INK=0xff0b192e,MAP=0xff101e31,PANEL=0xff213e5b,
  EDGE=0xffcba772,GOLD=0xffffd387,WHITE=0xfff1f4fa,MUTED=0xffa5b3ce,
  BLUE=0xff83c6f4,GREEN=0xff83e2b2,RED=0xffffa087;
 static final int[] BRANCH_NODES={1,9,17,25};
 static final int COUNT=PactTreeBalance.COUNT;
 static final PactTreeMap.Style[] STYLES=new PactTreeMap.Style[COUNT];
 static final int[][] REQS=new int[COUNT][];
 static {
  for(int i=0;i<COUNT;i++){STYLES[i]=PactTreeMap.style(i);REQS[i]=PactTreeBalance.prerequisites(i);}
 }
 // Use pixel masks instead of font symbols, whose availability varies by resource pack.
 enum Icon {
  ROOT(0b00100,0b01110,0b11011,0b01110,0b00100),
  SWORD(0b00011,0b00110,0b01100,0b11000,0b10100),
  TARGET(0b01110,0b10001,0b10101,0b10001,0b01110),
  BURST(0b10101,0b01010,0b11111,0b01010,0b10101),
  SPEED(0b00100,0b01110,0b00100,0b01110,0b00100),
  ARROW(0b00111,0b00011,0b00101,0b01000,0b10000),
  CROWN(0b10101,0b10101,0b11111,0b01110,0b01110),
  RIPOSTE(0b00100,0b01100,0b11111,0b01001,0b00011),
  SHIELD(0b11111,0b10001,0b10001,0b01010,0b00100),
  HEART(0b01010,0b11111,0b11111,0b01110,0b00100),
  ANCHOR(0b00100,0b01110,0b00100,0b10101,0b01110),
  FALL(0b00100,0b00100,0b10101,0b01110,0b00100),
  HAZARD(0b00100,0b01010,0b01110,0b10001,0b11111),
  CLOCK(0b01110,0b10101,0b10111,0b10001,0b01110),
  DROP(0b00100,0b00100,0b01010,0b10001,0b01110),
  BOLT(0b00110,0b01100,0b11111,0b00110,0b01100),
  HOURGLASS(0b11111,0b01010,0b00100,0b01010,0b11111),
  CROSS(0b00100,0b00100,0b11111,0b00100,0b00100),
  WARD(0b00100,0b01110,0b10101,0b01010,0b00100),
  LINK(0b00110,0b01001,0b10101,0b10010,0b01100),
  RESCUE(0b01110,0b11011,0b10001,0b11011,0b01110),
  SPARK(0b00100,0b01110,0b11011,0b00100,0b10001),
  MAP_PIN(0b01110,0b10101,0b10001,0b01010,0b00100),
  RANGE(0b10001,0b01010,0b11111,0b01010,0b10001),
  BOSS_SHIELD(0b10101,0b11111,0b10101,0b01110,0b00100),
  PROJECTILE_SHIELD(0b11111,0b10101,0b10111,0b01010,0b00100),
  REGEN(0b00100,0b01110,0b01010,0b11111,0b00100),
  CAPACITY(0b11111,0b10001,0b10101,0b10101,0b11111),
  DISCOUNT(0b00100,0b01010,0b01110,0b11111,0b01110),
  WARDTIME(0b01110,0b10101,0b11111,0b01010,0b00100),
  TRANSFER(0b10001,0b01110,0b00100,0b01110,0b10001);
  final int mask;
  Icon(int a,int b,int c,int d,int e){mask=a<<20|b<<15|c<<10|d<<5|e;}
 }
 static Icon icon(int id){return icon(PactTreeBalance.node(id).stat());}
 static Icon icon(PactTreeBalance.Stat stat){return switch(stat){
  case ROOT -> Icon.ROOT;
  case MAP_PRESET -> Icon.MAP_PIN;
  case DAMAGE -> Icon.SWORD;
  case CRIT_CHANCE -> Icon.TARGET;
  case CRIT_DAMAGE -> Icon.BURST;
  case ATTACK_SPEED -> Icon.SPEED;
  case RANGED_DAMAGE -> Icon.ARROW;
  case SPELL_RANGE -> Icon.RANGE;
  case BOSS_DAMAGE -> Icon.CROWN;
  case BOSS_GUARD -> Icon.BOSS_SHIELD;
  case RIPOSTE_DAMAGE -> Icon.RIPOSTE;
  case GUARD -> Icon.SHIELD;
  case PROJECTILE_GUARD -> Icon.PROJECTILE_SHIELD;
  case MAX_HEALTH -> Icon.HEART;
  case KNOCKBACK_RESIST -> Icon.ANCHOR;
  case FALL_GUARD -> Icon.FALL;
  case HAZARD_GUARD -> Icon.HAZARD;
  case RECOVERY -> Icon.CLOCK;
  case REGEN_MANA -> Icon.REGEN;
  case MANA_CAP -> Icon.CAPACITY;
  case MANA_COST -> Icon.DISCOUNT;
  case EFFECT_DURATION -> Icon.HOURGLASS;
  case WARD_DURATION -> Icon.WARDTIME;
  case CAST_SPEED -> Icon.BOLT;
  case SUPPORT_HEAL -> Icon.CROSS;
  case SUPPORT_WARD -> Icon.WARD;
  case AID_RANGE -> Icon.LINK;
  case ALLY_MANA -> Icon.TRANSFER;
  case RESCUE_SPEED -> Icon.RESCUE;
  case CLEANSE_COOLDOWN -> Icon.SPARK;
 };}
 static boolean iconFits(PactTreeMap.Style style,int radius){
  return radius>=((style==PactTreeMap.Style.ROOT||style==PactTreeMap.Style.FORK||style==PactTreeMap.Style.KEYSTONE)?5:3);
 }
 static void paintIcon(PactOverlay p,Box clipBox,Icon icon,int x,int y,int color){
  for(int pixels=icon.mask;pixels!=0;pixels&=pixels-1){
   int i=24-Integer.numberOfTrailingZeros(pixels);
   clip(p,clipBox,x+i%5-2,y+i/5-2,1,1,color);
  }
 }
 enum Modal { NONE, BUY, QUOTE, RESET }
 record Box(int x,int y,int w,int h) {
  int right(){return x+w;}
  int bottom(){return y+h;}
  boolean hit(double u,double v){return u>=x&&v>=y&&u<right()&&v<bottom();}
 }
 record Layout(Box frame,Box back,Box refresh,Box view,Box detail,Box reset,Box center,
               Box confirm,Box cancel,Box dialog,Box modalText,boolean wide) {
  static Layout of(int w,int h){
   int gap=w>=320?6:3, fw=Math.min(760,Math.max(1,w-2*gap)),fh=Math.min(490,Math.max(1,h-2*gap));
   int x=(w-fw)/2,y=(h-fh)/2;Box frame=new Box(x,y,fw,fh);
   boolean wide=fw>=390;
   int top=y+41,bot=frame.bottom()-25,body=Math.max(1,bot-top),baseW=Math.max(1,fw-12);
   int dw=wide?Math.min(230,Math.max(144,fw/3)):baseW;
   int vw=wide?baseW-dw-5:baseW;
   int vh=wide?body:Math.max(1,(body-4)*48/100);
   Box view=new Box(x+6,top,vw,vh);
   Box detail=wide?new Box(view.right()+5,top,dw,body):new Box(x+6,view.bottom()+4,dw,Math.max(1,bot-view.bottom()-4));
   int dw2=Math.min(288,fw-14),dh=Math.min(166,fh-12);
   Box dialog=new Box(x+(fw-dw2)/2,y+(fh-dh)/2,dw2,dh);
   int bw=Math.max(1,(dw2-20)/2);
   Box cancel=new Box(dialog.x+7,dialog.bottom()-24,bw,17),confirm=new Box(dialog.right()-7-bw,cancel.y,bw,17);
   return new Layout(frame,new Box(x+6,y+6,Math.min(57,fw/3),16),new Box(frame.right()-70,y+6,64,16),
     view,detail,new Box(frame.right()-6-Math.min(120,(fw-17)/2),frame.bottom()-21,Math.min(120,(fw-17)/2),16),
     new Box(x+6,frame.bottom()-21,Math.min(86,(fw-17)/2),16),
     confirm,cancel,dialog,new Box(dialog.x+9,dialog.y+25,dw2-18,Math.max(0,dh-53)),wide);
  }
 }
 final Screen parent;
 Layout layout;PactTreeMap.View view;
 int screenW,screenH,selected=0,offset,modalOffset,waiting,pendingOp=-1,unit;
 int confirmId,confirmRevision,confirmToken,returnPoints;long deadline;
 int focusBranch=-1;boolean readyOnly;
 String notice="";
 PactTreeReply reply;
 Modal modal=Modal.NONE;
 boolean initialized,needsRefresh,dragging,dragMoved;
 double dragx,dragy,dx,dy;
 PactTreeScreen(Screen parent){super(Component.m_237113_("Cây kỹ năng"));this.parent=parent;}
 public boolean m_7043_(){return false;}
 void geometry(int w,int h){
  if(layout!=null&&screenW==w&&screenH==h)return;
  double zoom=1,ux=0,uy=0;
  if(view!=null){
   var origin=view.screen(0,0);
   zoom=view.scale()/view.fit();
   ux=(origin.x()-centerX())/view.scale();uy=(origin.y()-centerY())/view.scale();
  }
  screenW=w;screenH=h;layout=Layout.of(w,h);
  Box a=layout.view();view=new PactTreeMap.View(a.x,a.y,a.w,a.h);view.focus(focusBranch);
  view.zoomAt(centerX(),centerY(),zoom);
  view.pan(ux*view.scale(),uy*view.scale());
  dragging=dragMoved=false;
 }
 void request(int op,int node,int revision,int quote){
  if(waiting!=0)return;
  var mc=Minecraft.m_91087_();
  if(PactWire.channel==null||mc.m_91403_()==null){
   notice="Chưa kết nối máy chủ";needsRefresh=true;modal=Modal.NONE;return;
  }
  pendingOp=op;
  waiting=PactWire.nextTree();
  deadline=System.nanoTime()+7_000_000_000L;
  notice="Đang chờ máy chủ…";
  PactWire.channel.sendToServer(new PactWire.TreeRequest(op,node,revision,quote,waiting));
 }
 void poll(){
  if(waiting==0)return;
  var next=PactTreeReply.parse(PactWire.treeReply,waiting);
  if(next!=null){
   int op=pendingOp;waiting=0;pendingOp=-1;reply=next;needsRefresh=false;
   notice=next.status();
   if(op==2&&modal==Modal.QUOTE){
    if(next.quote()>0){
     modal=Modal.RESET;confirmRevision=next.state().revision();confirmToken=next.quote();returnPoints=next.refund();modalOffset=0;
    }else modal=Modal.NONE;
   }
  }else if(System.nanoTime()>deadline){
   waiting=0;pendingOp=-1;
   if(modal==Modal.QUOTE)modal=Modal.NONE;
   needsRefresh=true;notice="Chưa nhận kết quả • bấm Làm mới để kiểm tra";
  }
 }
 boolean canBuy(int id){
  return reply!=null&&waiting==0&&!needsRefresh&&id>0&&reply.canUse(id)&&reply.state().can(id);
 }
 boolean canReset(){
  return reply!=null&&waiting==0&&!needsRefresh&&reply.state().spent()>0&&reply.xu().compareTo(BigInteger.valueOf(PRICE))>=0;
 }
 boolean canConfirm(){
  return switch(modal){
   case BUY -> canBuy(confirmId)&&reply.state().revision()==confirmRevision;
   case RESET -> canReset()&&confirmToken>0&&reply.state().revision()==confirmRevision;
   default -> false;
  };
 }
 void openBuy(){
  if(!canBuy(selected))return;
  confirmId=selected;confirmRevision=reply.state().revision();modal=Modal.BUY;modalOffset=0;
 }
 void openReset(){
  if(!canReset())return;
  modal=Modal.QUOTE;modalOffset=0;request(2,0,reply.state().revision(),0);
 }
 void cancel(){
  if(modal==Modal.QUOTE&&pendingOp==2){
   // A quote never spends currency. Do not open its modal if it arrives after dismissal.
   waiting=0;pendingOp=-1;notice="Đã hủy xem phí đặt lại";
  }
  modal=Modal.NONE;confirmToken=0;modalOffset=0;
 }
 void confirm(){
  if(!canConfirm())return;
  if(modal==Modal.BUY){modal=Modal.NONE;request(1,confirmId,confirmRevision,0);}
  else if(modal==Modal.RESET){
   int token=confirmToken;cancel();request(3,0,confirmRevision,token);
  }
 }
 void back(){
  if(modal!=Modal.NONE){cancel();return;}
  Minecraft.m_91087_().m_91152_(parent);
 }
 void select(int id){if(id>=0&&id<COUNT){selected=id;offset=0;}}
 boolean displayed(int id){
  return focusBranch<0?PactTreeMap.View.overviewNode(id):PactTreeMap.visible(id,focusBranch,readyOnly,id>0&&readyOnly&&reply!=null&&reply.canUse(id)&&reply.state().can(id));
 }
 void overview(){focusBranch=-1;readyOnly=false;view.focus(-1);select(0);}
 void toggleReady(){if(focusBranch<0)return;readyOnly=!readyOnly;if(!displayed(selected))select(0);}
 void focus(int branch){
  focusBranch=branch;
  select(displayed(BRANCH_NODES[branch])?BRANCH_NODES[branch]:0);
  view.focus(branch);
  restoreFocus(branch);
 }

 int convergence(int branch){return 250+50*branch;}
 boolean ownsFocus(int branch){
  int node=convergence(branch);
  return reply!=null&&!needsRefresh&&reply.canUse(node)&&reply.state().rank(node)>0;
 }
 String focusKey(int branch){return "tree.focus.v2."+branch;}
 double centerX(){Box a=layout.view();return a.x+a.w/2.0;}
 double centerY(){Box a=layout.view();return a.y+a.h/2.0;}
 double fit(){
  return view.fit();
 }
 void saveFocus(int branch){
  if(!ownsFocus(branch))return;
  var origin=view.screen(0,0);double scale=view.scale();
  PactLayout.prefs.setProperty(focusKey(branch),((origin.x()-centerX())/scale)+","+((origin.y()-centerY())/scale)+","+(scale/fit()));
  PactLayout.save();notice="Đã ghim góc nhìn · bấm tên nhánh để mở lại";
 }
 boolean restoreFocus(int branch){
  if(!ownsFocus(branch))return false;
  var token=PactLayout.prefs.getProperty(focusKey(branch),"").split(",");
  if(token.length!=3)return false;
  try{
   double x=Double.parseDouble(token[0]),y=Double.parseDouble(token[1]),zoom=Double.parseDouble(token[2]);
   if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(zoom)||
      Math.abs(x)>2000||Math.abs(y)>2000||zoom<.779||zoom>4.201)return false;
   double cx=centerX(),cy=centerY();
   view.zoomAt(cx,cy,zoom);var origin=view.screen(0,0);
   view.pan(cx+x*view.scale()-origin.x(),cy+y*view.scale()-origin.y());
   return true;
  }catch(NumberFormatException ex){return false;}
 }
 boolean isFocusNode(){
  return selected>0&&PactTreeBalance.node(selected).stat()==PactTreeBalance.Stat.MAP_PRESET&&
    ownsFocus(PactTreeBalance.branch(selected));
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float delta){
  geometry(g.m_280182_(),g.m_280206_());
  if(!initialized){initialized=true;request(0,0,0,0);}
  poll();
  paint(new PactOverlay(g,Minecraft.m_91087_().f_91062_),mx,my);
 }
 void paint(PactOverlay p,int mx,int my){
  p.rect(0,0,screenW,screenH,0x95050b14);
  Box frame=layout.frame();
  box(p,frame,INK,EDGE);for(int xx:new int[]{frame.x,frame.right()-4})for(int yy:new int[]{frame.y,frame.bottom()-2})p.rect(xx,yy,4,2,GOLD);
  button(p,layout.back(),"‹ Quay lại",true,mx,my);
  if(frame.w<140||frame.h<104)return;
  button(p,layout.refresh(),"Làm mới",waiting==0,mx,my);
  int lx=layout.back().right()+5;
  p.label("SỔ DỊ GIỚI / KỸ NĂNG",lx,frame.y+10,layout.refresh().x-lx-5,BLUE);
  p.label("CÂY KỸ NĂNG",frame.x+8,frame.y+27,frame.w-16,GOLD);
  String summary=reply==null?"Đang tải điểm":reply.state().available()+" điểm chưa dùng";
  int sw=p.font.m_92895_(summary);
  if(frame.w>=205)p.label(summary,frame.right()-sw-8,frame.y+27,sw,WHITE);
  if(frame.w>=425)p.label("400 ô • +1 điểm mỗi cấp mới",frame.x+104,frame.y+27,frame.w-sw-116,MUTED);
  paintGraph(p,mx,my);
  paintDetails(p,mx,my);
  if(compactBuy())button(p,layout.center(),isFocusNode()?"Ghim":"Nâng cấp",isFocusNode()||canBuy(selected),mx,my);
  else button(p,layout.center(),"Về tâm cây",true,mx,my);
  button(p,layout.reset(),frame.w<205?"Reset cây":"Đặt lại Điểm Cây",canReset(),mx,my);
  int statusX=layout.center().right()+4,statusW=layout.reset().x-statusX-4;
  String footer=notice;
  if(layout.reset().hit(mx,my))footer=canReset()?"Đặt lại • 10.000 xu":reply!=null&&reply.state().spent()==0?"Chưa dùng Điểm Cây":reply!=null&&reply.xu().compareTo(BigInteger.valueOf(PRICE))<0?"Cần đủ 10.000 xu":notice;
  if(statusW>=54&&!footer.isBlank())p.label(footer,statusX,frame.bottom()-17,statusW,needsRefresh?RED:BLUE);
  if(modal!=Modal.NONE)paintModal(p,mx,my);
 }
 void paintGraph(PactOverlay p,int mx,int my){
  Box a=layout.view();
  box(p,a,MAP,EDGE);
  int hovered=modal!=Modal.NONE||branchAt(mx,my)>=0||zoomAt(mx,my)!=0||readyBox()!=null&&readyBox().hit(mx,my)?-1:view.hit(mx,my,this::displayed);
  if(a.w>2&&a.h>2){
   p.g.m_280588_(a.x+1,a.y+1,a.right()-1,a.bottom()-1);
   try{
    // All edges are batched in a single draw. One thin straight line per prerequisite.
    p.g.m_286007_(() -> {
     if(focusBranch>=0){
      for(int route=0;route<7;route++){
       var q=view.position(33+focusBranch*42+route*6);
       var r=view.position(201+focusBranch*50+route*7+6);
       int left=(int)Math.round(q.x()-20*view.scale()),right=(int)Math.round(r.x()+25*view.scale());
       int top=(int)Math.round(q.y()-29*view.scale()),height=Math.max(1,(int)Math.round(58*view.scale()));
       clip(p,a,left,top,right-left,height,route%2==0?0xff19233a:0xff1b2740);
      }
     }
     for(int i=1;i<COUNT;i++){
      if(!displayed(i))continue;
      var q=view.position(i);int color=blend(PactTreeMap.branch(i).color,31);
      for(int parent:REQS[i]){
       if(!displayed(parent))continue;
       boolean lit=i==selected||parent==selected&&parent>0;
       // Cross-route prerequisite lines are drawn only for the selected node/its dependents.
       // All exact prerequisites stay visible in the detail panel.
       boolean bridge=REQS[i].length>1&&parent!=REQS[i][0];
       if(!lit&&focusBranch>=0&&(bridge||parent==BRANCH_NODES[focusBranch]&&PactTreeBalance.route(i)>=0))continue;
       boolean learned=reply!=null&&reply.state().rank(i)>0&&(parent==0||reply.state().rank(parent)>0);
       edge(p,a,view.position(parent),q,lit||learned?PactTreeMap.branch(i).color:color);
      }
     }
     for(int i=0;i<COUNT;i++){
      if(!displayed(i))continue;
      var q=view.position(i);
      if(view.inside(q.x(),q.y()))node(p,a,i,q,i==selected||i==hovered);
     }
    });
   }finally{p.g.m_280618_();}
  }
  if(focusBranch<0){
   for(int b=0;b<4;b++){
    int id=BRANCH_NODES[b];var at=view.position(id);
    int n=0;if(reply!=null)for(int j=1;j<COUNT;j++)if(PactTreeBalance.branch(j)==b&&reply.state().rank(j)>0)n++;
    int tx=(int)Math.round(at.x())-35,ty=(int)Math.round(at.y())+13;
    if(a.hit(tx,ty)&&tx+70<a.right()&&ty+22<a.bottom()){
     p.label(PactTreeMap.Branch.values()[b].label,tx,ty,70,PactTreeMap.Branch.values()[b].color);
     p.label(n+"/100 ô",tx,ty+10,70,MUTED);
    }
   }
   var c=view.position(0);int tx=(int)c.x()-37,ty=(int)c.y()+22;
   if(a.hit(tx,ty)&&tx+74<a.right())p.label("KHỞI NGUYÊN",tx,ty,74,GOLD);
  }else if(a.w>=240&&a.h>=90){
   p.label(PactTreeMap.Branch.values()[focusBranch].label+" • 7 lộ tuyến",a.x+64,a.y+7,a.w-128,GOLD);
   if(view.scale()>=.32)for(int route=0;route<7;route++){
    int id=33+focusBranch*42+route*6;var q=view.position(id);
    int xx=(int)Math.round(q.x()+8),yy=(int)Math.round(q.y()-19*view.scale())-9;
    if(a.hit(xx,yy)&&xx+100<a.right()&&yy>a.y+20)p.label(PactTreeBalance.routeName(id),xx,yy,100,PactTreeMap.branch(id).color);
   }
  }
  // Buttons switch between focused branches.
  for(int i=0;i<4;i++){
   var b=branchBox(i);if(b==null)continue;
   var branch=PactTreeMap.Branch.values()[i];
   box(p,b,b.hit(mx,my)||focusBranch==i?0xff363e61:0xf4212843,focusBranch==i?GOLD:blend(branch.color,74));
   p.label(branch.label,b.x+3,b.y+3,b.w-6,branch.color);
  }
  Box minus=zoomBox(-1),plus=zoomBox(1);
  if(minus!=null){button(p,minus,"−",true,mx,my);button(p,plus,"+",true,mx,my);}
  Box ready=readyBox();
  if(ready!=null&&focusBranch>=0)button(p,ready,readyOnly?"✓ Nâng được":"Nâng được",true,mx,my);
  if(a.h>=68&&a.w>=244)p.label("Kéo · Ctrl + cuộn",a.x+42,a.bottom()-12,a.w-118,MUTED);
 }
 Box readyBox(){
  if(focusBranch<0)return null;
  var a=layout.view();
  return a.w<140||a.h<55?null:new Box(a.right()-71,a.bottom()-16,66,13);
 }
 Box zoomBox(int direction){
  var a=layout.view();
  return a.w<80||a.h<55?null:new Box(a.x+(direction<0?5:22),a.bottom()-16,16,13);
 }
 int zoomAt(double x,double y){
  for(int direction:new int[]{-1,1}){var q=zoomBox(direction);if(q!=null&&q.hit(x,y))return direction;}return 0;
 }
 Box branchBox(int i){
  var a=layout.view();if(a.w<120||a.h<57)return null;
  int w=Math.min(53,(a.w-14)/2),x=i<2?a.x+5:a.right()-5-w;
  return new Box(x,(i==0||i==2)?a.y+5:a.bottom()-30,w,14);
 }
 int branchAt(double x,double y){
  for(int i=0;i<4;i++){var b=branchBox(i);if(b!=null&&b.hit(x,y))return i;}return -1;
 }
 void node(PactOverlay p,Box a,int id,PactTreeMap.Point point,boolean focus){
  int x=(int)Math.round(point.x()),y=(int)Math.round(point.y());
  int color=id==0?GOLD:PactTreeMap.branch(id).color;
  boolean known=reply!=null,owned=known&&id>0&&reply.state().rank(id)>0;
  boolean supported=known&&id>0&&reply.canUse(id);
  // Paint uses the same geometry as hit(); visual emphasis doesn't widen the hit target.
  int r=focusBranch<0?(id==0?14:10):Math.max(id==0?6:3,Math.min(10,(int)Math.round(view.scale()*(id==0?29:20))));
  if(focusBranch>=0&&view.scale()>=.28&&STYLES[id]!=PactTreeMap.Style.PASSIVE)r=Math.max(r,5);
  if(focus)r=Math.max(r+1,3);
  boolean ready=supported&&reply.state().can(id);
  int frame=id==0?GOLD:focus?WHITE:ready?0xfff9d990:owned?color:blend(color,supported?47:28);
  if(owned||ready||focus||id==0)clip(p,a,x-r-2,y-r-2,2*r+5,2*r+5,blend(color,20));
  PactTreeMap.Style style=STYLES[id];
  int inset=r>2?1:0,fill=owned||id==0?blend(color,75):MAP;
  if(style==PactTreeMap.Style.ROOT||style==PactTreeMap.Style.KEYSTONE||style==PactTreeMap.Style.FORK){
   for(int row=-r;row<=r;row++){
    int rx=r-Math.abs(row),inner=Math.max(0,rx-inset);
    clip(p,a,x-rx,y+row,rx*2+1,1,frame);
    if(r>2&&inner>0)clip(p,a,x-inner,y+row,inner*2+1,1,fill);
   }
  }else{
   clip(p,a,x-r,y-r,2*r+1,2*r+1,frame);
   if(r>1)clip(p,a,x-r+1,y-r+1,2*r-1,2*r-1,fill);
  }
  if(owned&&r>=4)clip(p,a,x+r-2,y+r-1,3,2,GREEN);
  if(ready&&r>=4&&!owned)clip(p,a,x-r,y-r,2,2,GOLD);
  if(iconFits(style,r)){
   // Keep unlock state in the border. Locked nodes use a quieter, but visible, icon.
   paintIcon(p,a,icon(id),x,y,id==0||owned||focus||ready?WHITE:blend(color,58));
  }
 }
 boolean allMet(int id){for(int r:REQS[id])if(r>0&&reply.state().rank(r)==0)return false;return true;}
 static void edge(PactOverlay p,Box a,PactTreeMap.Point q,PactTreeMap.Point r,int color){
  if(Math.max(q.x(),r.x())<a.x||Math.min(q.x(),r.x())>=a.right()||
     Math.max(q.y(),r.y())<a.y||Math.min(q.y(),r.y())>=a.bottom())return;
  double dx=r.x()-q.x(),dy=r.y()-q.y();int length=(int)Math.round(Math.hypot(dx,dy));
  if(length<=0)return;
  var pose=p.g.m_280168_();
  pose.m_85836_();
  try{
   pose.m_85837_(q.x(),q.y(),0);
   pose.m_252781_(new org.joml.Quaternionf().rotationZ((float)Math.atan2(dy,dx)));
   p.rect(0,0,length,1,color);
  }finally{pose.m_85849_();}
 }
 static void clip(PactOverlay p,Box a,int x,int y,int w,int h,int c){
  int xx=Math.max(x,a.x+1),yy=Math.max(y,a.y+1),rr=Math.min(x+w,a.right()-1),bb=Math.min(y+h,a.bottom()-1);
  if(rr>xx&&bb>yy)p.rect(xx,yy,rr-xx,bb-yy,c);
 }
 static int blend(int c,int n){
  int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
  return 0xff000000|((r*n+18*(100-n))/100)<<16|((g*n+24*(100-n))/100)<<8|(b*n+45*(100-n))/100;
 }
 boolean compactBuy(){return selected>0&&layout.detail().h<48;}
 Box buyBox(){
  var a=layout.detail();return new Box(a.x+6,a.bottom()-21,a.w-12,16);
 }
 void paintDetails(PactOverlay p,int mx,int my){
  Box a=layout.detail();box(p,a,PANEL,EDGE);
  if(a.h<21)return;
  String title=selected==0?"KHỞI NGUYÊN":PactTreeMap.branch(selected).label.toUpperCase(Locale.ROOT)+" / "+PactTreeBalance.routeName(selected);
  paintIcon(p,a,icon(selected),a.x+8,a.y+8,selected==0?GOLD:PactTreeMap.branch(selected).color);
  p.label(title,a.x+15,a.y+5,a.w-21,GOLD);
  int reserve=selected>0&&a.h>=48?24:3;
  var body=new Box(a.x+6,a.y+17,a.w-12,Math.max(0,a.h-17-reserve));
  offset=lines(p,body,details(),offset);
  if(selected>0&&a.h>=48)button(p,buyBox(),isFocusNode()?"Ghim góc nhìn":canBuy(selected)?"Nâng cấp":"Nâng cấp · chưa thể",isFocusNode()||canBuy(selected),mx,my);
 }
 List<String> details(){
  var d=new ArrayList<String>();
  if(selected==0){
   d.add("CHỈ SỐ CÂY ĐÃ HỌC");
   if(reply==null){d.add("Đang chờ số liệu máy chủ…");return d;}
   d.add("Đã dùng "+reply.state().spent()+" điểm • còn "+reply.state().available());
   d.add("Các mức thực tính từ cây đã nâng. Hiệu lực theo điều kiện PvE bên dưới, không phải tổng chỉ số trang bị.");
   if(needsRefresh)d.add("Dữ liệu cũ • bấm Làm mới.");
   int j=0;
   for(var row:PactTreeSummary.rows(reply)){
    if(j%7==0)d.add("— "+PactTreeMap.Branch.values()[j/7].label.toUpperCase(Locale.ROOT)+" —");
    d.add(statName(row.stat())+"  "+PactTreeSummary.percent(row.percent()));
    if(row.stat()==PactTreeBalance.Stat.MAX_HEALTH||row.stat()==PactTreeBalance.Stat.DAMAGE){
     String context=estimate(row);if(context!=null)d.add(context);
    }
    if(row.percent()!=0)d.add(row.qualification());
    j++;
   }
   d.add("Hội tụ/Ghim góc nhìn: không cấp chỉ số.");
   d.add("Chọn nhánh để xem 100 ô. Viền vàng: nâng được • dấu xanh: đã học • viền mờ: chưa mở.");
   if(!notice.isBlank())d.add(notice);
   return d;
  }
  var n=PactTreeBalance.node(selected);int rank=reply==null?0:reply.state().rank(selected),limit=n.mastery()?PactTreeBalance.MASTERY_RANKS:1;
  d.add(n.name());
  if(!notice.isBlank()&&(needsRefresh||waiting!=0||layout.detail().h<115))d.add(notice);
  if(reply!=null){
   d.add("Hạng "+rank+" / "+limit+(rank>=limit?" · hoàn tất":""));
   if(!reply.canUse(selected))d.add("Hiệu ứng chưa hỗ trợ · chỉ xem");
  }else d.add("Chưa có dữ liệu từ máy chủ.");
  if(n.stat()==PactTreeBalance.Stat.MANA_CAP||n.stat()==PactTreeBalance.Stat.MANA_COST||n.stat()==PactTreeBalance.Stat.REGEN_MANA)
   d.add("Chỉ dùng cho chiêu Pact phù hợp khi đánh quái thường một mình; không đổi mana chung hoặc phép sách.");
  if(n.stat()==PactTreeBalance.Stat.EFFECT_DURATION)d.add("Chỉ kéo dài Chậm hoặc Độc vốn có trên quái thường.");
  if(n.stat()==PactTreeBalance.Stat.ATTACK_SPEED)d.add("Kiếm/rìu đánh quái thường, đứng mặt đất: tích từ đòn trúng gần đầy lực, dùng để bù lực cho đòn gần sẵn sàng. Không đổi tốc đánh PvP.");
  if(n.stat()==PactTreeBalance.Stat.MAP_PRESET)d.add(isFocusNode()?"Bấm Ghim để lưu vị trí và độ phóng; bấm tên nhánh để mở lại.":"Mở góc nhìn riêng cho nhánh; không cộng chỉ số.");
  else {
   d.add(statName(n.stat())+" • PvE");
   String current=effect(selected,rank),next=effect(selected,Math.min(limit,rank+1));
   d.add("Ô này: "+current+(rank<limit?" → "+next:""));
   switch(n.stat()){
    case MAX_HEALTH -> d.add("Chỉ khi giao chiến với quái thường; không tự hồi máu.");
    case KNOCKBACK_RESIST -> d.add("Chỉ cú đánh cận chiến của quái thường.");
    case AID_RANGE -> d.add("Chỉ chiêu hồi máu hệ Sáng cho đồng đội trong tầm nhìn.");
    case CLEANSE_COOLDOWN -> d.add("Thanh tẩy độc sớm cho đồng đội, tốn mana và không hồi máu.");
    case RECOVERY -> {
     d.add("Mọi chiêu nghề: giảm hồi tối đa 15%; áp dụng một lần.");
     if(reply!=null)d.add(String.format(Locale.ROOT,"Tổng giảm hồi chiêu: %.2f%%",reply.state().careerRecovery()/100.0));
    }
    case CAST_SPEED -> d.add("Chiêu cuối Hỏa, Băng và Độc có thể thi triển sớm 1 tick khi đã tích đủ nhịp trong PvE đơn.");
    default -> {}
   }
  }
  if(rank<limit)d.add("Giá nâng: "+PactTreeBalance.price(selected,rank)+" điểm.");
  if(REQS[selected].length>0&&REQS[selected][0]>0){
   d.add("Cần đủ "+REQS[selected].length+" ô:");
   for(int i:REQS[selected])d.add((reply!=null&&reply.state().rank(i)>0?"✓ ":"○ ")+PactTreeBalance.node(i).name());
  }
  if(!notice.isBlank()&&!needsRefresh&&waiting==0&&layout.detail().h>=115)d.add(notice);
  return d;
 }
 void paintModal(PactOverlay p,int mx,int my){
  p.rect(0,0,screenW,screenH,0xbb080b16);
  Box q=layout.dialog();box(p,q,PANEL,GOLD);
  String title=modal==Modal.BUY?"Xác nhận nâng cấp":modal==Modal.QUOTE?"Đang lấy phí đặt lại…":"Đặt lại Điểm Cây?";
  p.label(title,q.x+9,q.y+8,q.w-18,GOLD);
  var text=new ArrayList<String>();
  if(modal==Modal.BUY){
   int r=reply.state().rank(confirmId);
   text.add(PactTreeBalance.node(confirmId).name()+" · phí "+PactTreeBalance.price(confirmId,r)+" điểm");
   if(PactTreeBalance.node(confirmId).stat()!=PactTreeBalance.Stat.MAP_PRESET)
    text.add("Hiệu ứng ô: "+effect(confirmId,r)+" → "+effect(confirmId,r+1));
   text.add("Điểm còn: "+(reply.state().available()-PactTreeBalance.price(confirmId,r)));
  }else if(modal==Modal.RESET){
   text.add("Xóa nâng cấp ở cả 4 nhánh.");
   text.add("Phí: 10.000 xu • hoàn "+returnPoints+" điểm");
   text.add("Điểm còn: "+reply.state().available()+" → "+((long)reply.state().available()+returnPoints));
   text.add("Cấp, XP, SP và Tinh Tú giữ nguyên.");
  }else text.add("Chỉ kiểm phí, chưa trừ xu.");
  text.add("Hủy không mất gì.");
  modalOffset=lines(p,layout.modalText(),text,modalOffset);
  button(p,layout.cancel(),"Hủy",true,mx,my);
  button(p,layout.confirm(),modal==Modal.RESET?(layout.confirm().w<104?"10.000 xu":"Xác nhận · 10.000 xu"):"Xác nhận",canConfirm(),mx,my);
 }
 static int lines(PactOverlay p,Box b,List<String> raw,int offset){
  if(b.w<4||b.h<9)return 0;
  var folded=new ArrayList<String>();
  for(String s:raw){
   while(!s.isEmpty()){
    int n=s.length();while(n>1&&p.font.m_92895_(s.substring(0,n))>b.w)n--;
    if(n<s.length()){int at=s.lastIndexOf(' ',n);if(at>0)n=at;}
    folded.add(s.substring(0,n));s=s.substring(n).stripLeading();
   }
  }
  int size=Math.max(1,b.h/11);
  int from=Math.max(0,Math.min(offset,Math.max(0,folded.size()-size)));
  for(int i=0;i<size&&i+from<folded.size();i++)p.label(folded.get(i+from),b.x,b.y+i*11,b.w,WHITE);
  if(folded.size()>size&&b.h>=20)p.rect(b.right()-1,b.y+(b.h-5)*from/Math.max(1,folded.size()-size),1,5,BLUE);
  return from;
 }
 static String estimate(PactTreeSummary.Row row){
  var player=Minecraft.m_91087_().f_91074_;
  if(player==null||row.percent()<=0)return null;
  if(row.stat()==PactTreeBalance.Stat.MAX_HEALTH){
   var hp=player.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_);
   if(hp==null)return null;
   var modifier=hp.m_22111_(java.util.UUID.fromString("c3d5d976-ea3e-4d13-863a-34d7b174361a"));
   double current=player.m_21233_(),base=current;
   if(modifier!=null&&modifier.m_22218_()>0)base/=1+modifier.m_22218_();
   if(!Double.isFinite(base)||base<=0)return null;
   return String.format(Locale.ROOT,"≈ +%.2f HP khi hợp lệ%s",base*row.percent()/100,modifier!=null?" · đang có hiệu ứng":"").replace('.',',');
  }
  double damage=player.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22281_);
  return damage>0&&Double.isFinite(damage)?String.format(Locale.ROOT,"≈ +%.2f sát thương theo thuộc tính cầm tay",damage*row.percent()/100).replace('.',','):null;
 }
 static String effect(int id,int rank){
  var n=PactTreeBalance.node(id);
  double amount=n.effect()*(n.mastery()?PactTreeBalance.endgame(rank):rank)/100.0;
  boolean down=switch(n.stat()){case GUARD,PROJECTILE_GUARD,BOSS_GUARD,FALL_GUARD,HAZARD_GUARD,
    MANA_COST,RECOVERY,CLEANSE_COOLDOWN->true;default->false;};
  return (amount==0?"":down?"−":"+")+String.format(Locale.ROOT,"%.2f",amount).replace('.',',')+"%";
 }
 static String statName(PactTreeBalance.Stat s){return switch(s){
  case DAMAGE -> "Sát thương cận chiến";case GUARD -> "Sát thương nhận";
  case RANGED_DAMAGE -> "Sát thương tầm xa";case BOSS_DAMAGE -> "Sát thương lên boss";
  case CRIT_CHANCE -> "Tỷ lệ chí mạng";case CRIT_DAMAGE -> "Sát thương chí mạng";
  case ATTACK_SPEED -> "Tích nhịp đánh PvE";case RIPOSTE_DAMAGE -> "Sát thương phản kích";
  case PROJECTILE_GUARD -> "Sát thương đạn nhận";case BOSS_GUARD -> "Sát thương boss nhận";
  case MAX_HEALTH -> "Máu tối đa";case KNOCKBACK_RESIST -> "Kháng đẩy lùi";
  case FALL_GUARD -> "Sát thương rơi";case HAZARD_GUARD -> "Sát thương hiểm họa";
  case RECOVERY -> "Thời gian hồi chiêu";case SPELL_RANGE -> "Tầm kỹ năng";
  case REGEN_MANA -> "Hồi mana PvE";case MANA_CAP -> "Mana dự trữ PvE";
  case MANA_COST -> "Mana tiêu hao";case EFFECT_DURATION -> "Thời lượng hiệu ứng";
  case CAST_SPEED -> "Tốc thi triển";case SUPPORT_HEAL -> "Hồi máu đồng đội";
  case SUPPORT_WARD -> "Lá chắn đồng đội";case AID_RANGE -> "Tầm hỗ trợ";
  case WARD_DURATION -> "Thời lượng lá chắn";case ALLY_MANA -> "Mana truyền đồng đội";
  case RESCUE_SPEED -> "Tốc cứu đồng đội";case CLEANSE_COOLDOWN -> "Hồi thanh tẩy";
  default -> "Bản đồ";
 };}
 static void box(PactOverlay p,Box q,int fill,int stroke){
  p.rect(q.x,q.y,q.w,q.h,stroke);p.rect(q.x+1,q.y+1,q.w-2,q.h-2,fill);
 }
 static void button(PactOverlay p,Box q,String label,boolean enabled,int mx,int my){
  box(p,q,enabled?(q.hit(mx,my)?0xff40476c:0xff303858):0xff24283d,enabled?GOLD:EDGE);
  p.label(label,q.x+4,q.y+4,q.w-8,enabled?GOLD:MUTED);
 }
 public boolean m_6375_(double x,double y,int mouse){
  if(layout==null)return false;
  if(mouse==1){back();return true;}
  if(mouse!=0&&mouse!=2)return false;
  if(modal!=Modal.NONE){
   if(mouse==0&&(layout.cancel().hit(x,y)||(layout.frame().w<140||layout.frame().h<104)&&layout.back().hit(x,y)))cancel();
   else if(mouse==0&&layout.confirm().hit(x,y))confirm();
   return true;
  }
  if(mouse==0&&layout.back().hit(x,y)){back();return true;}
  if(layout.frame().w<140||layout.frame().h<104)return false;
  if(mouse==0&&layout.refresh().hit(x,y)){request(0,0,0,0);return true;}
  if(mouse==0&&layout.center().hit(x,y)){
   if(compactBuy()){if(isFocusNode())saveFocus(PactTreeBalance.branch(selected));else openBuy();}
   else overview();
   return true;
  }
  if(mouse==0&&layout.reset().hit(x,y)){openReset();return true;}
  if(mouse==0&&selected>0&&layout.detail().h>=48&&buyBox().hit(x,y)){if(isFocusNode())saveFocus(PactTreeBalance.branch(selected));else openBuy();return true;}
  if(view.inside(x,y)){
   if(mouse==0&&readyBox()!=null&&readyBox().hit(x,y)){toggleReady();return true;}
   int b=branchAt(x,y);if(mouse==0&&b>=0){focus(b);return true;}
   int zoom=zoomAt(x,y);if(mouse==0&&zoom!=0){view.zoomAt(centerX(),centerY(),zoom>0?1.20:1/1.20);return true;}
   dragging=true;dragMoved=mouse==2;dragx=x;dragy=y;dx=dy=0;unit=mouse;
   return true;
  }
  return layout.detail().hit(x,y);
 }
 public boolean m_7979_(double x,double y,int mouse,double sx,double sy){
  if(!dragging||unit!=mouse||modal!=Modal.NONE)return false;
  dx+=sx;dy+=sy;
  if(!dragMoved&&Math.hypot(x-dragx,y-dragy)<3)return true;
  view.pan(dx,dy);dx=dy=0;dragMoved=true;return true;
 }
 public boolean m_6348_(double x,double y,int mouse){
  if(!dragging||unit!=mouse)return false;
  dragging=false;
  if(mouse==0&&!dragMoved&&branchAt(x,y)<0&&zoomAt(x,y)==0){
   int hit=view.hit(x,y,this::displayed);
   if(focusBranch<0&&hit>0)focus(PactTreeBalance.branch(hit));
   else select(hit);
  }
  return true;
 }
 public boolean m_6050_(double x,double y,double amount){
  if(layout==null||!Double.isFinite(amount)||amount==0)return false;
  if(modal!=Modal.NONE){modalOffset=Math.max(0,modalOffset+(amount>0?-2:2));return true;}
  if(layout.detail().hit(x,y)){offset=Math.max(0,offset+(amount>0?-2:2));return true;}
  if(view.inside(x,y)){if(Screen.m_96637_())view.zoomAt(x,y,Math.pow(1.12,Math.max(-1,Math.min(1,amount))));return true;}
  return false;
 }
 public boolean m_7933_(int key,int scan,int mods){
  if(key==256){back();return true;}
  if(modal!=Modal.NONE){
   // Enter does not accept a paid action accidentally; explicit button only.
   if(key==264||key==265)modalOffset=Math.max(0,modalOffset+(key==264?1:-1));
   return true;
  }
  if(layout==null||layout.frame().w<140||layout.frame().h<104)return false;
  if(key>=49&&key<=52){focus(key-49);return true;}
  if(key==268){overview();return true;}
  if(key==70){toggleReady();return true;}
  if(key==264||key==265){offset=Math.max(0,offset+(key==264?1:-1));return true;}
  if(key==262||key==263){
   for(int next=1;next<COUNT;next++){int id=Math.floorMod(selected+(key==262?next:-next),COUNT);if(displayed(id)){select(id);break;}}
   return true;
  }
  if(key==257||key==335){if(isFocusNode())saveFocus(PactTreeBalance.branch(selected));else openBuy();return true;}
  return false;
 }
}

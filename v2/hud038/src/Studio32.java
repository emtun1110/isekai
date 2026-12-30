package vn.isekai;
import java.util.*;
import java.nio.file.*;
import static vn.isekai.Royal.*;
class Studio32 extends net.minecraft.client.gui.screens.Screen{
 Detail35 detail; PactAtlas parent;Properties original=copy();Deque<Properties> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
 Properties clipboard;boolean help;String note="";long until;
 int sel,dx,dy;boolean drag,top,error,preview,expanded;
 static final String[] compactLabels={"−","+","Khóa","Lùi","Xem","Thêm","Hủy","Lưu"};
 Studio32(PactAtlas a){super(net.minecraft.network.chat.Component.m_237113_("HUD"));parent=a;}
 static Properties copy(){return (Properties)cfg.clone();}
 void mark(){undo.push(copy());if(undo.size()>60)undo.removeLast();redo.clear();}
 void history(Deque<Properties> from,Deque<Properties> to){if(!from.isEmpty()){to.push(copy());cfg=from.pop();}}
 public boolean m_7043_(){return false;}
 public void m_7379_(){cfg=original;mc().m_91152_(parent);}
 void preset(boolean write){
 String prefix=get("slot",0)+".";
 Path file=path.resolveSibling("isekai-layout.properties");
 try{
 if(write){
 Properties layout=new Properties();layout.setProperty("format","ISEKAI-1");
 for(String key:cfg.stringPropertyNames())if(key.startsWith(prefix)&&!key.endsWith("jour.pin"))
 layout.setProperty(key.substring(prefix.length()),cfg.getProperty(key));
 Files.createDirectories(file.getParent());Path temp=Files.createTempFile(file.getParent(),"layout",".tmp");
 try(var out=Files.newOutputStream(temp)){layout.store(out,"ISEKAI");}
 Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);
 note="Đã xuất isekai-layout.properties";
 }else{
 if(Files.size(file)>65536)throw new IllegalArgumentException();
 var in=new Properties();try(var r=Files.newInputStream(file)){in.load(r);}
 if(!"ISEKAI-1".equals(in.remove("format")))throw new IllegalArgumentException();
 for(String key:in.stringPropertyNames()){
 if(!key.matches("[a-zA-Z0-9.]{1,48}")||key.equals("jour.pin")||Math.abs((long)Integer.parseInt(in.getProperty(key)))>10000)throw new IllegalArgumentException();}
 mark();cfg.keySet().removeIf(o->o.toString().startsWith(prefix)&&!o.toString().endsWith("jour.pin"));
 in.forEach((key,v)->cfg.put(prefix+key,v));note="Đã nhập • Ctrl+Z hoàn tác";
 }
 }catch(Exception e){note=write?"Không xuất được bố cục":"Tệp bố cục thiếu hoặc không hợp lệ";}
 until=System.nanoTime()+2400000000L;
 }
 void save(){
 try{Files.createDirectories(path.getParent());Path temp=Files.createTempFile(path.getParent(),"hud32",".tmp");try(var stream=Files.newOutputStream(temp)){cfg.store(stream,"ISEKAI HUD");}
 if(Files.isRegularFile(path))Files.copy(path,path.resolveSibling("isekai-hud32.properties.bak"),StandardCopyOption.REPLACE_EXISTING);
 try{Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException ex){Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}mc().m_91152_(parent);}catch(Exception ex){error=true;}}
 int panel(Royal u,int x,int y){
  var bar=MenuFrame.toolbar(f_96543_,f_96544_,top);
  if(preview){
   int l=5,t=top?5:f_96544_-23;
   if(u.g!=null){u.box(l,t,98,18,0xf20e2939);u.t("‹ Chỉnh HUD · Esc",l+5,t+5,M,89);}
   return x>=l&&x<l+98&&y>=t&&y<t+18?11:-2;
  }
  boolean compact=MenuFrame.compact(f_96543_,f_96544_);
  if(compact&&!expanded){
   int result=-1;
   boolean locked=val("lock"+sel,0)>0;
   int row=top?2:f_96544_-24;
   if(y>=row&&y<row+22)result=-2;
   if(u.g!=null){
    u.box(0,row,f_96543_,22,0xff091a2c);
    int room=MenuFrame.quickCell(f_96543_,f_96544_,top,0).x()-10;
    if(room>0)u.t((room>90?parts[sel]+" ":"")+val("s"+sel,sel==2?90:100)+"%",6,row+7,u.A,room);
   }
   for(int j=0;j<MenuFrame.quick.length;j++){
    var b=MenuFrame.quickCell(f_96543_,f_96544_,top,j);
    int key=MenuFrame.quick[j];boolean over=b.contains(x,y);
    if(over)result=key;
    if(u.g!=null){
     String label=j==2&&locked?"Mở":compactLabels[j];
     int tint=over?u.A:j<2&&locked?D:j==6?R:j==7||j==5?M:W;
     u.box(b.x(),b.y(),b.w(),b.h(),over?0xff36546f:j==7?0xff164744:0xff1c344e);
     u.t(label,b.x()+Math.max(1,(b.w()-u.font.m_92895_(label))/2),b.y()+5,tint,b.w()-1);
    }
   }
   return result;
  }
  int hover=bar.hit(x,y);
  if(compact&&expanded&&(hover==-1||y>=bar.y()&&y<bar.y()+18&&bar.narrow()))hover=20;
  if(u.g==null)return hover;
  boolean locked=val("lock"+sel,0)>0;
  String[] labels={"Bộ "+(get("slot",0)+1),themes[val("theme",0)],"Nền "+val("alpha",88)+"%","Lưới "+yn("grid",1),"Né tâm "+yn("avoid",1),"Tự ẩn "+yn("auto",1),"Màu "+yn("cb",0),"Đổi cạnh","Hoàn tác","Làm lại","Đặt lại",preview?"Chỉnh":"Xem thử","Hủy","Lưu","Độ bền ›","Hành trình ›","−","+",
    locked?"Mở khóa":"Khóa", "F4  ?"};
  u.box(bar.x()+2,bar.y()+2,bar.w(),bar.h(),0x68000712);
  u.box(bar.x(),bar.y(),bar.w(),bar.h(),0xfc0b182b);
  u.box(bar.x(),bar.y(),bar.w(),1,0xff548784);
  int pct=val("s"+sel,sel==2?90:100);
  String caption=compact?"‹ Thu gọn  ·  "+parts[sel]:error?"Không lưu được cấu hình":(preview?"Xem thử":parts[sel])+"  ·  "+pct+"%"+(locked?"  ·  Khóa":"");
  u.t(caption,bar.x()+8,bar.y()+7,error?R:u.A,bar.titleWidth()-6);
  for(int k=0;k<labels.length;k++){
   var b=bar.cell(k);
   boolean disabled=k==8&&undo.isEmpty()||k==9&&redo.isEmpty()||(k==16||k==17)&&(locked||preview);
   boolean active=k==13||k==11&&preview||k==18&&locked||k==14&&sel==8||k==15&&sel==1;
   boolean over=k==hover&&!disabled;
   int c=disabled?0xff889db1:k==12?R:over?u.A:active||k>=14?M:W;
   u.box(b.x(),b.y(),b.w(),b.h(),disabled?0xff122134:over?0xff304f6b:active?0xff164744:0xff1b324c);
   if(active||over)u.box(b.x(),b.y()+b.h()-1,b.w(),1,c);
   int start=Math.max(2,(b.w()-u.font.m_92895_(labels[k]))/2);
   u.t(labels[k],b.x()+start,b.y()+(b.h()-8)/2,c,b.w()-start-2);
  }
  String hint=val("theme",0)==5?"Classic · Chỉnh bằng trình gốc sau khi lưu":
   hover>=0?switch(hover){
    case 16,17->"Đổi cỡ ô đã chọn  ·  Ctrl + lăn chuột";
    case 10->"Đặt lại bố cục hiện tại  ·  Ctrl + Z để hoàn tác";
    case 7->"Chuyển thanh công cụ lên trên hoặc xuống dưới";
    case 20->"Thu gọn · Esc";case 19->"Mở hướng dẫn phím tắt";
    default->labels[hover];
   }:"";
  if(!hint.isEmpty()&&!drag){
   int len=Math.min(f_96543_-8,u.font.m_92895_(hint)+14),a=(f_96543_-len)/2,b=top?bar.y()+bar.h()+3:bar.y()-18;
   u.box(a,b,len,15,0xfb0b192e);u.t(hint,a+7,b+3,M,len-12);
  }
  return hover;
 }
 void resizeSelected(int delta){
  if(preview||drag||delta==0||val("lock"+sel,0)>0)return;
  int old=val("s"+sel,sel==2?90:100),next=Math.max(45,Math.min(170,old+delta));
  if(old!=next){mark();put("s"+sel,next);}
 }
 String yn(String k,int d){return val(k,d)>0?"+":"-";}
 void action(int k){drag=false;if(k==20){expanded=!expanded;return;}
 if(k==11||k==14||k==15)expanded=false;if(k==16||k==17){resizeSelected(k==16?-5:5);return;}if(k==18){mark();put("lock"+sel,1-val("lock"+sel,0));return;}if(k==19){help=true;return;}if(k==14||k==15){sel=k==14?8:1;detail=new Detail35(this,sel);return;}
 if(k==13){save();return;}if(k==12){m_7379_();return;}if(k==11){preview=!preview;return;}if(k==7){top=!top;return;}if(k==8){history(undo,redo);return;}if(k==9){history(redo,undo);return;}
 mark();switch(k){
 case 0->cfg.setProperty("slot",""+((get("slot",0)+1)%3));
 case 1->put("theme",(val("theme",0)+1)%6);
 case 2->put("alpha",switch(val("alpha",88)){case 88->100;case 100->40;case 40->60;default->88;});
 case 3,4,5,6->{String key=new String[]{"grid","avoid","auto","cb"}[k-3];put(key,1-val(key,k==6?0:1));}
 case 10->cfg.keySet().removeIf(o->o.toString().startsWith(get("slot",0)+"."));}}
 public void m_88315_(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
 Royal u=new Royal(g);if(detail!=null){detail.layout(u,mx,my);return;}if(!preview){u.box(0,0,u.w,u.h,0xbc081423);
 if(val("grid",1)>0){for(int x=0;x<u.w;x+=16)u.box(x,0,1,u.h,0x10a0cce5);for(int y=0;y<u.h;y+=16)u.box(0,y,u.w,1,0x10a0cce5);}
 u.box(u.w/2,0,1,u.h,0x3875dfd3);u.box(0,u.h/2,u.w,1,0x3875dfd3);}
 u.hud(!preview);if(!preview){int[] b=u.bounds(sel);Trim33.rim(g,b[0],b[1],b[2],b[3],M);
 if(!drag&&System.nanoTime()<until){int tw=Math.min(200,u.w-6);var bar=MenuFrame.toolbar(u.w,u.h,top);int ty=top?bar.y()+bar.h()+3:bar.y()-18;
 Trim33.glass(u,(u.w-tw)/2,ty,tw,14,0xfc0b192e);u.t(note,(u.w-tw)/2+5,ty+3,M,tw-10);}}
 g.m_280168_().m_85836_();try{g.m_280168_().m_85837_(0,0,260);if(expanded&&MenuFrame.compact(u.w,u.h))u.box(0,0,u.w,u.h,0x9c040c15);panel(u,mx,my);}finally{g.m_280168_().m_85849_();}
 if(help){g.m_280168_().m_85836_();try{g.m_280168_().m_85837_(0,0,390);int x=(u.w-242)/2,y=(u.h-100)/2;
 u.box(0,0,u.w,u.h,0x99051320);Trim33.glass(u,x,y,242,100,0xff0b192e);
 String[] lines={"CHỈNH HUD   •   F4 / Esc để đóng","Tab chọn ô   •   L khóa   •   P ẩn/hiện","Kéo để di chuyển   •   Ctrl + lăn đổi cỡ","M giảm hiệu ứng   •   A đổi nền","Ctrl+C/V sao chép và dán bố cục","Ctrl+E/I xuất và nhập bố cục","Ctrl+R đặt lại ô   •   Ctrl+Z/Y hoàn tác"};
 for(int j=0;j<lines.length;j++)u.t(lines[j],x+8,y+7+j*13,j==0?u.A:j%2==0?M:W,226); }finally{g.m_280168_().m_85849_();}}}
 
 Royal ui(){Royal u=new Royal(null);u.w=f_96543_;u.h=f_96544_;u.sizeRows();return u;}
 int find(Royal u,double x,double y){for(int i=parts.length-1;i>=0;i--){int[] b=u.bounds(i);if(x>=b[0]&&y>=b[1]&&x<b[0]+b[2]&&y<b[1]+b[3])return i;}return -1;}
 public boolean m_6375_(double x,double y,int button){if(help){help=false;return true;}drag=false;var u=ui();if(detail!=null){detail.action(detail.layout(u,(int)x,(int)y),button);return true;}int key=panel(u,(int)x,(int)y);if(key>=0){if(button==0)action(key);return true;}if(preview||key==-2)return true;int i=find(u,x,y);if(i<0)return true;sel=i;if(val("lock"+sel,0)>0)return true;if(button==2&&(i==1||i==8)){action(i==8?14:15);return true;}mark();if(button==1)put("off"+i,1-val("off"+i,0));else{drag=true;int[] b=u.bounds(i);dx=(int)x-b[0];dy=(int)y-b[1];}return true;}
 public boolean m_7979_(double x,double y,int button,double rx,double ry){if(detail==null&&drag&&val("lock"+sel,0)==0&&button==0){var u=ui();int[] b=u.bounds(sel);int step=val("grid",1)>0?8:1;put("x"+sel,snap(x-dx,step,u.w-b[2]));put("y"+sel,snap(y-dy,step,u.h-b[3]));}return true;}
 int snap(double v,int step,int max){
 if(step>1){if(Math.abs(v-max/2.0)<4)return 500;if(Math.abs(v-max)<4)return 1000;if(Math.abs(v)<4)return 0;}
 return pos(v,step,max);}
 int pos(double v,int s,int max){return (int)Math.min(1000,Math.max(0,Math.round(v/s)*s*1000/Math.max(max,1)));}
 private final Set<Integer> heldKeys=new HashSet<>();
 @Override public boolean m_7920_(int k,int scan,int mods){
  heldKeys.remove(k);return super.m_7920_(k,scan,mods);
 }
 public boolean m_7933_(int k,int scan,int mods){
 if((k<262||k>265)&&!heldKeys.add(k))return true;
 if(help){if(k==293||k==256)help=false;return true;}if(k==293&&detail==null&&!preview){help=true;drag=false;return true;}if(detail!=null){if(k==256||k==257)detail=null;return true;}
 if(expanded&&k==256){expanded=false;return true;}
 if(preview){if(k==256)preview=false;return true;}
 if((mods&2)!=0&&(k==69||k==73)){preset(k==69);return true;}

 if(k==76){mark();put("lock"+sel,1-val("lock"+sel,0));return true;}
 if(k==82&&(mods&2)!=0){mark();for(var name:new String[]{"x","y","s","off","own","lock"})cfg.remove(get("slot",0)+"."+name+sel);return true;}
 if((mods&2)!=0&&(k==67||k==86)){
 String prefix=get("slot",0)+".";
 if(k==67){clipboard=new Properties();for(String key:cfg.stringPropertyNames())if(key.startsWith(prefix))clipboard.put(key.substring(prefix.length()),cfg.getProperty(key));note="Đã sao chép bố cục";}
 else if(clipboard!=null){mark();cfg.keySet().removeIf(o->o.toString().startsWith(prefix));clipboard.forEach((a,b)->cfg.put(prefix+a,b));note="Đã dán bố cục";}
 else note="Chưa sao chép bố cục";
 until=System.nanoTime()+1600000000L;return true;}
 if(val("lock"+sel,0)>0&&k>=262&&k<=265)return true;
 if(k==68||k==74){action(k==68?14:15);return true;}
 if(k==258){drag=false;sel=Math.floorMod(sel+((mods&1)>0?-1:1),parts.length);return true;}
 if(k==90&&(mods&2)!=0){action(8);return true;}if(k==89&&(mods&2)!=0){action(9);return true;}
 if(k==72){mark();put("rim",1-val("rim",1));return true;}if(k==77){mark();put("still",1-val("still",0));return true;}
 if(k==80){mark();put("off"+sel,1-val("off"+sel,0));return true;}
 if(k==65){mark();String key=get("slot",0)+".own"+sel;int opacity=val("own"+sel,0);if(opacity>=100)cfg.remove(key);else put("own"+sel,opacity==0?40:opacity+20);return true;}
 if(k>=262&&k<=265){mark();var u=ui();var b=u.bounds(sel);int step=(mods&1)>0?8:1;
 put("x"+sel,pos(b[0]+(k==262?step:k==263?-step:0),1,u.w-b[2]));
 put("y"+sel,pos(b[1]+(k==264?step:k==265?-step:0),1,u.h-b[3]));return true;}
 return super.m_7933_(k,scan,mods);}
 @Override public boolean m_6348_(double x,double y,int button){
  if(button==0)drag=false;
  return super.m_6348_(x,y,button);
 }
 public boolean m_6050_(double x,double y,double d){
  if(help||detail!=null||preview||expanded||drag||d==0||!net.minecraft.client.gui.screens.Screen.m_96637_())return true;
  var u=ui();
  if(panel(u,(int)x,(int)y)==-1&&find(u,x,y)==sel)resizeSelected(d>0?5:-5);
  return true;
 }
}

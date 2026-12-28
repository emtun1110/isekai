package vn.isekai;
import java.util.*;
import java.nio.file.*;
import static vn.isekai.Royal.*;
class Studio32 extends net.minecraft.client.gui.screens.Screen{
 Detail35 detail; PactAtlas parent;Properties original=copy();Deque<Properties> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
 Properties clipboard;boolean help;String note="";long until;
 int sel,dx,dy;boolean drag,top,error,preview;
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
 float z=Math.min(1f,(f_96543_-6)/500f);float l=(f_96543_-500*z)/2,r=top?2:f_96544_-62*z;
 String[] labels={"Bộ "+(get("slot",0)+1),themes[val("theme",0)],"Nền "+val("alpha",88)+"%","Lưới "+yn("grid",1),"Né tâm "+yn("avoid",1),"Tự ẩn "+yn("auto",1),"Màu "+yn("cb",0),"Đổi cạnh","Hoàn tác","Làm lại","Đặt lại",preview?"Chỉnh":"Xem thử","Hủy","Lưu"};
 int i=(int)((x-l)/z),j=(int)((y-r)/z);
 int hover=i>=5&&i<495&&j>=18&&j<58?(j-18)/20*7+(i-5)/70:-1;
 if(i>=324&&i<495&&j>=1&&j<17)hover=i<406?14:15;
 if(u.g!=null){
 u.push(l,r,z);u.card(0,0,500,60,0xfc0b182b);Trim33.rim(u.g,0,0,500,60,Trim33.edge);u.t(error?"Không lưu được cấu hình":val("theme",0)==5?"Classic • Dùng trình chỉnh gốc sau khi lưu":parts[sel]+"  •  "+(val("lock"+sel,0)>0?"Đã khóa":"Kéo / cuộn")+"  •  L khóa  •  F4 trợ giúp",7,6,u.A,310);
 for(int n=0;n<2;n++){int a=324+n*83;u.box(a,2,81,14,hover==14+n?0xff395677:0xff213e5b);u.t(n==0?"Độ bền ›":"Hành trình ›",a+6,5,M,75);}
 for(int k=0;k<labels.length;k++){int a=5+(k%7)*70,b=18+k/7*20;u.box(a,b,68,18,k==hover?0xff395677:0xff1a304b);u.box(a,b,1,18,k==13?M:k==12?R:k==hover?u.A:Trim33.edge);u.t(labels[k],a+5,b+5,k==13?M:k==12?R:k==hover?u.A:W,62);}u.pop();}
 return hover>=0?hover:i>=0&&i<500&&j>=0&&j<60?-2:-1;}
 String yn(String k,int d){return val(k,d)>0?"+":"-";}
 void action(int k){if(k==14||k==15){sel=k==14?8:1;detail=new Detail35(this,sel);return;}
 if(k==13){save();return;}if(k==12){m_7379_();return;}if(k==11){preview=!preview;return;}if(k==7){top=!top;return;}if(k==8){history(undo,redo);return;}if(k==9){history(redo,undo);return;}
 mark();switch(k){
 case 0->cfg.setProperty("slot",""+((get("slot",0)+1)%3));
 case 1->put("theme",(val("theme",0)+1)%6);
 case 2->put("alpha",switch(val("alpha",88)){case 88->100;case 100->40;case 40->60;default->88;});
 case 3,4,5,6->{String key=new String[]{"grid","avoid","auto","cb"}[k-3];put(key,1-val(key,k==6?0:1));}
 case 10->cfg.keySet().removeIf(o->o.toString().startsWith(get("slot",0)+"."));}}
 public void m_88315_(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
 Royal u=new Royal(g);if(detail!=null){detail.layout(u,mx,my);return;}if(!preview){u.box(0,0,u.w,u.h,0x94051526);
 if(val("grid",1)>0){for(int x=0;x<u.w;x+=16)u.box(x,0,1,u.h,0x19ffffff);for(int y=0;y<u.h;y+=16)u.box(0,y,u.w,1,0x19ffffff);}
 u.box(u.w/2,0,1,u.h,0x42ffffff);u.box(0,u.h/2,u.w,1,0x42ffffff);}
 u.hud(!preview);if(!preview){int[] b=u.bounds(sel);Trim33.rim(g,b[0],b[1],b[2],b[3],M);
 if(!drag&&System.nanoTime()<until){int tw=Math.min(200,u.w-6);int ty=top?65:u.h-80;
 Trim33.glass(u,(u.w-tw)/2,ty,tw,14,0xfc0b192e);u.t(note,(u.w-tw)/2+5,ty+3,M,tw-10);}}
 panel(u,mx,my);
 if(help){g.m_280168_().m_85836_();try{g.m_280168_().m_85837_(0,0,390);int x=(u.w-242)/2,y=(u.h-100)/2;
 u.box(0,0,u.w,u.h,0x99051320);Trim33.glass(u,x,y,242,100,0xff0b192e);
 String[] lines={"CHỈNH HUD   •   F4 / Esc để đóng","Tab chọn ô   •   L khóa   •   P ẩn/hiện","Kéo để di chuyển   •   Lăn để đổi cỡ","M giảm hiệu ứng   •   A đổi nền","Ctrl+C/V sao chép và dán bố cục","Ctrl+E/I xuất và nhập bố cục","Ctrl+R đặt lại ô   •   Ctrl+Z/Y hoàn tác"};
 for(int j=0;j<lines.length;j++)u.t(lines[j],x+8,y+7+j*13,j==0?u.A:j%2==0?M:W,226); }finally{g.m_280168_().m_85849_();}}}
 
 Royal ui(){Royal u=new Royal(null);u.w=f_96543_;u.h=f_96544_;return u;}
 int find(Royal u,double x,double y){for(int i=parts.length-1;i>=0;i--){int[] b=u.bounds(i);if(x>=b[0]&&y>=b[1]&&x<b[0]+b[2]&&y<b[1]+b[3])return i;}return -1;}
 public boolean m_6375_(double x,double y,int button){if(help){help=false;return true;}drag=false;var u=ui();if(detail!=null){detail.action(detail.layout(u,(int)x,(int)y),button);return true;}int key=panel(u,(int)x,(int)y);if(key>=0){action(key);return true;}if(preview||key==-2)return true;int i=find(u,x,y);if(i<0)return true;sel=i;if(val("lock"+sel,0)>0)return true;if(button==2&&(i==1||i==8)){action(i==8?14:15);return true;}mark();if(button==1)put("off"+i,1-val("off"+i,0));else{drag=true;int[] b=u.bounds(i);dx=(int)x-b[0];dy=(int)y-b[1];}return true;}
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
 if(help){if(k==293||k==256)help=false;return true;}if(k==293&&detail==null){help=true;drag=false;return true;}if(detail!=null){if(k==256||k==257)detail=null;return true;}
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
 if(k==258){sel=Math.floorMod(sel+((mods&1)>0?-1:1),parts.length);return true;}
 if(k==90&&(mods&2)!=0){action(8);return true;}if(k==89&&(mods&2)!=0){action(9);return true;}
 if(k==72){mark();put("rim",1-val("rim",1));return true;}if(k==77){mark();put("still",1-val("still",0));return true;}
 if(k==80){mark();put("off"+sel,1-val("off"+sel,0));return true;}
 if(k==65){mark();String key=get("slot",0)+".own"+sel;int opacity=val("own"+sel,0);if(opacity>=100)cfg.remove(key);else put("own"+sel,opacity==0?40:opacity+20);return true;}
 if(k>=262&&k<=265){mark();var u=ui();var b=u.bounds(sel);int step=(mods&1)>0?8:1;
 put("x"+sel,pos(b[0]+(k==262?step:k==263?-step:0),1,u.w-b[2]));
 put("y"+sel,pos(b[1]+(k==264?step:k==265?-step:0),1,u.h-b[3]));return true;}
 return super.m_7933_(k,scan,mods);}
 public boolean m_6050_(double x,double y,double d){if(help||detail!=null)return true;int i=find(ui(),x,y);if(i>=0&&val("lock"+i,0)==0&&!preview&&panel(ui(),(int)x,(int)y)==-1){mark();sel=i;put("s"+i,Math.max(45,Math.min(170,val("s"+i,i==2?90:100)+(d>0?5:-5))));}return true;}
}

package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static vn.isekai.PactIndex.*;
import static vn.isekai.PactLayout.*;
import static vn.isekai.PactOverlay.*;

final class PactAtlas extends Screen {
 static final int ink=0xff0d1828,edge=0xff816742,glow=0xff214951;
 static final String[] widths={"230","290","350"};
 final List<Entry> live=new ArrayList<>(),shownRows=new ArrayList<>();
 int tab,page,cols,capacity,left,top,width,height,cw,drag=-1,ox,oy;
 String query="",status="",value="",pending="",error="";
 Entry choice;
 boolean moving;
 PactAtlas(Component title){super(title);}
 static void open(Minecraft mc,int tab){
  PactAtlas a=new PactAtlas(Component.m_237113_("Tinh bàn Khế Ước"));mc.m_91152_(a);a.select(tab);
 }
 public boolean m_7043_(){return false;}
 void select(int n){
  tab=n;page=0;query="";live.clear();choice=null;pending="";value="";error="";
  PactWire.book=null;filter();
  if(n>=1&&n<=12){
   var c=Minecraft.m_91087_().m_91403_();
   if(c!=null)c.m_246623_("khue atlas "+n);
  }
 }
 void update(){
  String book=PactWire.book;
  if(book==null)return;
  PactWire.book=null;
  if(!book.startsWith(tab+"\n"))return;
  String[] lines=book.split("\n");
  if(lines.length<2)return;
  status=lines[1];live.clear();
  for(int i=2;i<lines.length;i++){
   String[] a=lines[i].split("\t",2);
   if(a.length==2&&a[0].matches("[a-z]+(?: [a-zA-Z0-9_]+){0,2}"))live.add(entry(tab,"khue "+a[0],a[1]));
  }
  if(tab==1)live.sort(Comparator.comparingInt(e->e.cmd().startsWith("khue hoc ")?0:1));
  filter();
 }
 void filter(){
  shownRows.clear();
  String k=fold(query.trim());
  for(Entry e:live)if(e.key().contains(k))shownRows.add(e);
  for(Entry e:all)if(k.isEmpty()?e.tab()==tab:e.key().contains(k))shownRows.add(e);
 }
 void geometry(int w,int h){
  width=Math.min(w-12,526);height=Math.min(h-10,340);left=(w-width)/2;top=(h-height)/2;
  cols=width>=350?3:2;cw=(width-12)/cols;capacity=cols*Math.max(1,(height-84)/24);
  page=Math.min(page,last());
 }
 int last(){return Math.max(0,(shownRows.size()-1)/capacity);}
 int hit(int x,int y){
  int a=x-left-6,b=y-top-41;
  if(a<0||a>=cols*cw||b<0||b>=capacity/cols*24)return -1;
  int id=page*capacity+b/24*cols+a/cw;
  return id<shownRows.size()?id:-1;
 }
 static void frame(PactOverlay p,int x,int y,int w,int h,int color){
  p.rect(x,y,w,h,edge);p.rect(x+1,y+1,w-2,h-2,color);
  for(int a:new int[]{x,x+w-4})for(int b:new int[]{y,y+h-2})p.rect(a,b,4,2,gold);
 }
 String label(Entry e){
  return e.label()+switch(e.cmd()){
   case "@mode"->" • "+modes[mode];case "@size"->" • "+widths[size];case "@alpha"->" • "+(alpha+1)+"/4";default->"";
  };
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  paint(new PactOverlay(g,Minecraft.m_91087_().f_91062_),mx,my);
 }
 void paint(PactOverlay p,int mx,int my){
  int w=p.g.m_280182_(),h=p.g.m_280206_();
  geometry(w,h);update();
  if(moving){
   arrange(w,h,5);
   for(int i=0;i<4;i++){
    int[] b=bounds[i];frame(p,b[0],b[1],b[2],b[3],glow);p.label(names[i],b[0]+4,b[1]+2,b[2]-6,gold);
   }
   p.label("Kéo để di chuyển • Esc lưu",8,h-14,w-16,paper);return;
  }
  p.rect(0,0,w,h,0x95050b14);
  int x=left,y=top,r=x+width,b=y+height;
  frame(p,x,y,width,height,ink);
  p.label(tab==0?"✦ TINH BÀN":tabs[tab],x+8,y+7,98,gold);
  p.label(status.isEmpty()?"KHẾ ƯỚC   •   6.5":status,x+108,y+7,width-138,ice);
  p.label("×",r-16,y+7,12,paper);
  if(choice!=null){
   p.label(choice.label(),x+12,y+32,width-24,gold);
   p.label("/"+(pending.isEmpty()?choice.cmd():pending),x+12,y+48,width-24,ice);
   p.rect(x+9,y+65,width-18,18,glow);
   String hint=choice.cmd().endsWith("?")?"Nhập tên":choice.cmd().endsWith("# #")?"Hai số cách nhau bằng dấu cách":choice.cmd().endsWith("#")?"Nhập số":"Nhập nội dung";
   String input=value;
   while(input.length()>1&&p.font.m_92895_(input+"_")>width-28)input=input.substring(1);
   p.label(!pending.isEmpty()?"Kiểm tra trước khi thực hiện":value.isEmpty()?hint:input+"_",x+14,y+70,width-28,paper);
   p.label(error,x+12,y+88,width-24,0xffff8981);
   frame(p,x+8,b-32,width/2-12,24,glow);frame(p,x+width/2+4,b-32,width/2-12,24,0xff482934);
   p.label("‹ Quay lại",x+16,b-24,width/2-24,paper);
   p.label(pending.isEmpty()?"Tiếp tục ›":"Xác nhận",x+width/2+12,b-24,width/2-24,gold);return;
  }
  p.rect(x+6,y+21,width-12,16,0xff172d40);
  p.label(query.isEmpty()?"⌕  Gõ để tìm • tên hoặc lệnh":query+"_",x+11,y+25,width-24,ice);
  int hover=hit(mx,my);
  if(tab==0&&query.isEmpty()&&cols==3&&capacity>=21){
   int mid=x+width/2,cy=y+41+6*24+10;
   p.rect(mid-66,cy,56,1,edge);p.rect(mid+10,cy,56,1,edge);
   PactSigil.draw(p,0,mid-3,cy-3,gold);
  }
  for(int k=0;k<capacity;k++){
   int id=page*capacity+k;if(id>=shownRows.size())break;
   Entry e=shownRows.get(id);
   int a=x+6+k%cols*cw,t=y+41+k/cols*24;
   boolean focus=id==hover;
   boolean node=tab==1&&cols==3&&query.isEmpty()&&e.cmd().startsWith("khue hoc ");
   if(node&&k>=3)p.rect(a+cw/2,t-4,1,5,gold);
   p.rect(a,t,cw-3,21,focus?glow:node?0xff273347:0xff192b40);
   p.rect(a,t,2,21,focus?ice:edge);
   p.rect(a+6,t+6,10,10,focus?edge:ink);
   int symbol=e.tab()==0?Integer.parseInt(e.cmd().substring(1)):e.tab();
   PactSigil.draw(p,node?14:symbol,a+8,t+7,focus?ice:gold);
   p.label(label(e),a+20,t+6,cw-26,focus?gold:paper);
  }
  if(shownRows.isEmpty())p.label("Không tìm thấy • Esc xóa",x+10,y+45,width-20,gold);
  if(hover>=0){
   Entry e=shownRows.get(hover);
   if(p.font.m_92895_(e.label())>width-16){
    int t=b-42;
    String rest=e.label();
    var lines=new ArrayList<String>();
    while(!rest.isEmpty()&&lines.size()<4){
     int n=rest.length();
     while(n>1&&p.font.m_92895_(rest.substring(0,n))>width-16)n--;
     lines.add(rest.substring(0,n));rest=rest.substring(n);
    }
    t-=(lines.size()-1)*11;
    p.rect(x+3,t-2,width-6,b-30-t,ink);
    for(String line:lines){p.label(line,x+8,t,width-16,gold);t+=11;}
   }else p.label(e.label(),x+8,b-42,width-16,gold);
   p.label(e.cmd().startsWith("@")?"✦ Khế Ước":"/"+e.cmd(),x+8,b-31,width-16,ice);
  }
  p.rect(x+6,b-19,width-12,15,glow);
  p.label("‹ Trang chính",x+10,b-16,width/2-14,paper);
  p.label("<",r-95,b-16,14,gold);p.label((page+1)+" / "+(last()+1),r-77,b-16,50,paper);p.label(">",r-21,b-16,14,gold);
 }
 void pick(Entry e){
  String cmd=e.cmd();
  if(cmd.startsWith("@")){
   switch(cmd){
    case "@mode"->mode=(mode+1)%3;
    case "@alpha"->alpha=(alpha+1)%4;
    case "@size"->size=(size+1)%3;
    case "@move"->{moving=true;return;}
    case "@reset"->{prefs.clear();size=mode=1;alpha=2;hidden=0;}
    default->{if(cmd.startsWith("@hide"))hidden^=1<<(cmd.charAt(5)-48);else{select(Integer.parseInt(cmd.substring(1)));return;}}
   }
   PactOverlay.lastW=0;save();return;
  }
  if(cmd.matches("khue menu ([1-9]|1[012])")){select(Integer.parseInt(cmd.substring(10)));return;}
  choice=e;value="";error="";pending=Objects.toString(resolve(cmd,""),"");
 }
 void submit(){
  if(pending.isEmpty()){
   String cmd=resolve(choice.cmd(),value);
   if(cmd==null||cmd.length()>(cmd.startsWith("sao ")?68:150)){error="Kiểm tra tên, số hoặc nội dung";return;}
   pending=cmd;error="";return;
  }
  var mc=Minecraft.m_91087_();String cmd=pending;pending="";choice=null;
  mc.m_91152_(null);
  if(mc.m_91403_()!=null)mc.m_91403_().m_246623_(cmd);
 }
 void back(){
  if(moving){moving=false;lastW=0;save();}
  else if(choice!=null){choice=null;pending="";}
  else if(!query.isEmpty()){query="";page=0;filter();}
  else if(tab!=0)select(0);
  else Minecraft.m_91087_().m_91152_(null);
 }
 public boolean m_6375_(double ax,double ay,int button){
  int x=(int)ax,y=(int)ay;
  if(button==1){back();return true;}
  if(button!=0)return false;
  if(moving){
   drag=-1;
   for(int i=0;i<4;i++){
    int[] b=bounds[i];
    if(x>=b[0]&&x<b[0]+b[2]&&y>=b[1]&&y<b[1]+b[3]){drag=i;ox=x-b[0];oy=y-b[1];break;}
   }
   return true;
  }
  if(x<left||x>=left+width||y<top||y>=top+height)return true;
  if(y<top+20&&x>=left+width-24){Minecraft.m_91087_().m_91152_(null);return true;}
  if(choice!=null){
   if(y>=top+height-32&&y<top+height-8){if(x<left+width/2)back();else submit();}
  }else if(y>=top+height-20){
   if(x<left+width-103)select(0);
   else if(x<left+width-55)page=Math.max(0,page-1);else page=Math.min(last(),page+1);
  }else{
   int id=hit(x,y);if(id>=0)pick(shownRows.get(id));
  }
  return true;
 }
 public boolean m_7979_(double x,double y,int btn,double dx,double dy){
  if(moving&&drag>=0&&btn==0){
   prefs.setProperty("x"+drag,""+Math.max(0,(int)x-ox));prefs.setProperty("y"+drag,""+Math.max(0,(int)y-oy));
  }
  return true;
 }
 public boolean m_6050_(double x,double y,double d){
  if(!moving&&choice==null)page=clamp(page+(d>0?-1:1),last());
  return true;
 }
 public boolean m_7933_(int key,int scan,int mods){
  if(key==256){back();return true;}
  if(moving)return true;
  if(key==259){
   if(choice==null){if(!query.isEmpty())query=query.substring(0,query.length()-1);page=0;filter();}
   else if(pending.isEmpty()&&!value.isEmpty())value=value.substring(0,value.length()-1);
  }
  if(key==257||key==335){
   if(choice==null&&!shownRows.isEmpty())pick(shownRows.get(page*capacity));
   else if(choice!=null&&pending.isEmpty())submit();
  }
  return true;
 }
 public boolean m_5534_(char c,int mods){
  if(!moving&&c>=32&&c!=127&&c!='§'&&!Character.isSurrogate(c)){
   if(choice==null&&query.length()<40){query+=c;page=0;filter();}
   else if(choice!=null&&pending.isEmpty()&&value.length()<140)value+=c;
  }
  return true;
 }
}

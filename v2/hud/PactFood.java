package vn.isekai;
import java.nio.file.*;
import java.util.*;

final class PactFood {
 static final Path path=Path.of("config","isekai-food.properties");
 record Settings(int x,int y,int size,boolean enabled){
  int width(){return Math.round(124*size/100f);}
  int height(){return Math.round(20*size/100f);}
  int left(int width,boolean right){return 7+Math.round((width-width()-14)*(x<0?(right?1:0):x/1000f));}
  int top(int min,int max){return min+Math.round(Math.max(0,max-min-height())*y/1000f);}
 }
 static final Settings defaults=new Settings(-1,1000,100,true);
 static boolean avoid=true,unified=true;
 static Plan.Rect[] solve(Plan plan,int w,int h,boolean right,boolean joined){
  if(!joined)return plan.solve(w,h,right);
  int old=Plan.H[0];boolean[] saved=new boolean[4];
  for(int i=1;i<=3;i++){saved[i]=plan.parts[i].enabled;plan.parts[i].enabled=false;}
  Plan.H[0]=54;
  try{return plan.solve(w,h,right);}
  finally{Plan.H[0]=old;for(int i=1;i<=3;i++)plan.parts[i].enabled=saved[i];}
 }
 static int reserve(int height,float scale,Settings value,boolean enabled){
  if(!enabled||!value.enabled())return 0;
  int lane=(int)Math.ceil((value.height()+6)/scale);
  return height-lane-(int)Math.ceil(49/scale)-11>=115?lane:0;
 }
 static void start(int w,int h,float scale,boolean right){
  if(unified&&Plan.current()){
   var plan=Plan.live.active();int old=Plan.H[0];boolean[] saved=new boolean[4];
   for(int i=1;i<=3;i++){saved[i]=plan.parts[i].enabled;plan.parts[i].enabled=false;}
   Plan.H[0]=54;
   try{Painter.start(w,h,scale,right);}
   finally{Plan.H[0]=old;for(int i=1;i<=3;i++)plan.parts[i].enabled=saved[i];}
   return;
  }
  boolean active=!unified&&avoid&&PactBattleHud.foodFits(Math.round(w*scale),Math.round(h*scale));
  Painter.start(w,h-reserve(h,scale,live,active),scale,right);
 }
 static boolean overlaps(int x,int y,Settings v,Plan.Rect[] boxes,float scale){
  if(boxes!=null)for(var box:boxes)if(box!=null){
   int l=Math.round((8+box.x())*scale),t=Math.round((7+box.y())*scale);
   if(x<l+Math.ceil(box.w()*scale)+2&&x+v.width()+2>l&&y<t+Math.ceil(box.h()*scale)+2&&y+v.height()+2>t)return true;
  }
  return false;
 }
 // Use the same virtual screen and margins in the editor and during play.
 static long position(Settings v,int width,int height,boolean right,Plan.Rect[] boxes,float scale,boolean safe){
  int x=v.left(width,right),y=v.top(6,height-49);
  if(safe&&overlaps(x,y,v,boxes,scale)){
   int best=Integer.MAX_VALUE,bx=x,by=height-49-v.height();
   for(int i=-2;i<boxes.length;i++){
    if(i>=0&&boxes[i]==null)continue;
    int top=i<0?(i==-2?6:height-49-v.height()):Math.round((7+boxes[i].y()+boxes[i].h())*scale)+4;
    if(top<6||top+v.height()>height-49)continue;
    for(int j=-3;j<boxes.length;j++){
     if(j>=0&&boxes[j]==null)continue;
     int left=j<0?(j==-3?x:j==-2?7:width-7-v.width()):Math.round((8+boxes[j].x()+boxes[j].w())*scale)+4;
     int dist=Math.abs(x-left)+Math.abs(y-top);
     if(left>=7&&left+v.width()<=width-7&&dist<best&&!overlaps(left,top,v,boxes,scale)){
      best=dist;bx=left;by=top;
     }
    }
   }
   x=bx;y=by;
  }
  return ((long)x<<32)|(y&0xffffffffL);
 }
 static Plan.Rect[] previous;
 static Settings last;
 static int lastW,lastH;
 static boolean lastRight,lastAvoid;
 static long cached;
 static long screen(int w,int h){
  var boxes=Plan.current()?Painter.slots:null;
  if(previous!=boxes||last!=live||lastW!=w||lastH!=h||lastRight!=ClientHud.right||lastAvoid!=avoid){
   previous=boxes;last=live;lastW=w;lastH=h;lastRight=ClientHud.right;lastAvoid=avoid;
   cached=position(live,w,h,lastRight,boxes,SmartPanel.scale(w,h),avoid);
  }
  return cached;
 }
 static Settings live=load();
 static Settings load(){
  var props=new Properties();
  if(Files.exists(path))try(var in=Files.newInputStream(path)){
   props.load(in);unified=!"false".equals(props.getProperty("aurora"));avoid=!"false".equals(props.getProperty("avoid"));
   return new Settings(Plan.clamp(Integer.parseInt(props.getProperty("x")),-1,1000),
    Plan.clamp(Integer.parseInt(props.getProperty("y")),0,1000),
    Plan.clamp(Integer.parseInt(props.getProperty("size")),70,150),!"false".equals(props.getProperty("enabled")));
  }catch(Exception ignored){}
  return defaults;
 }
 static boolean save(Settings v){
  try{
   Files.createDirectories(path.getParent());
   Path tmp=path.resolveSibling("isekai-food.properties.tmp");
   Files.writeString(tmp,"x="+v.x+"\ny="+v.y+"\nsize="+v.size+"\nenabled="+v.enabled+"\n");
   Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);
   live=v;return true;
  }catch(java.io.IOException e){return false;}
 }
 static final class Draft {
  Settings value=live;
  final ArrayDeque<Settings> history=new ArrayDeque<>();
  boolean selected,dragging,moved;
  int dx,dy;
  void remember(){if(history.size()>=32)history.removeFirst();history.add(value);}
  void drag(int w,int h,int x,int y){
   if(!dragging)return;
   int rx=Math.max(1,w-value.width()-14),ry=Math.max(1,h-49-6-value.height());
   int px=Plan.clamp(x-dx-7,0,rx),py=Plan.clamp(y-dy-6,0,ry);
   px=px<=4?0:px>=rx-4?rx:Math.round(px/4f)*4;
   py=py<=4?0:py>=ry-4?ry:Math.round(py/4f)*4;
   var next=new Settings(Math.round(px*1000f/rx),Math.round(py*1000f/ry),value.size,value.enabled);
   if(!moved){remember();moved=true;}
   value=next;
  }
 }
 static void draw(net.minecraft.client.gui.GuiGraphics g,net.minecraft.client.gui.Font font,Settings v,int x,int y,int food,int armor){
  var pose=g.m_280168_();pose.m_85836_();
  try{
   pose.m_85837_(x,y,0);pose.m_85841_(v.size/100f,v.size/100f,1);
   PactBattleHud.plate(g,font,0,0,food,armor);
  }finally{pose.m_85849_();}
 }
}

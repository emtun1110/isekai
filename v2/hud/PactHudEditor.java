package vn.isekai;

import java.util.*;
import java.nio.file.*;
import java.util.WeakHashMap;

/** Preview-only controls for the original HUD draft. Nothing applies without Save. */
final class PactHudEditor {
 static final int GOLD=0xffffd998, INK=0xff15162e, ICE=0xff9ae9ed, MUTE=0xff34324f;
 private static final Map<Studio,Boolean> advanced=new WeakHashMap<>();
 private static final Map<Studio,General> preferences=new WeakHashMap<>();
 private static final class General {
  int size=HudPrefs.size,mode=ClientHud.mode;
  boolean right=ClientHud.right,open,dirty;
  final ArrayDeque<Properties> past=new ArrayDeque<>(),future=new ArrayDeque<>();
  boolean safe=PactFood.avoid,joined=PactFood.unified;
  int fx,fy;
  final PactFood.Draft food=new PactFood.Draft();
 }
 private static General general(Studio s){return preferences.computeIfAbsent(s,k->new General());}
 static int percent(int i){return 70+10*Math.max(0,Math.min(8,i));}
 static int sliderStep(int width){return Math.max(5,Math.min(Math.min(170,width/2+22)-8,width-152)/9);}
 static String partName(int i){return i==7?"Thanh máu boss":i==14?"Máu quái đang ngắm":Plan.NAME[i];}
 static boolean isAdvanced(Studio s){return Boolean.TRUE.equals(advanced.get(s));}
 static final Path share=Path.of("config","isekai-hud-export.properties");
 static Properties snapshot(Studio s,General g){
  Properties p=s.edit.encode();
  var v=g.food.value;
  p.setProperty("aurora",""+g.joined);
  p.setProperty("hud382",v.x()+","+v.y()+","+v.size()+","+v.enabled()+","+g.mode+","+g.size+","+g.right+","+g.safe);
  return p;
 }
 static void restore(Studio s,General g,Properties p){
  String[] a=p.getProperty("hud382","").split(",");
  if(a.length!=8||!p.containsKey("slot"))throw new IllegalArgumentException();
  var book=Plan.Book.decode(p);
  var value=new PactFood.Settings(Plan.clamp(Integer.parseInt(a[0]),-1,1000),Plan.clamp(Integer.parseInt(a[1]),0,1000),
    Plan.clamp(Integer.parseInt(a[2]),70,150),Boolean.parseBoolean(a[3]));
  int mode=Plan.clamp(Integer.parseInt(a[4]),0,2),size=Plan.clamp(Integer.parseInt(a[5]),0,2);
  g.joined=Boolean.parseBoolean(p.getProperty("aurora","false"));s.edit=book;g.food.value=value;g.mode=mode;g.size=size;g.right=Boolean.parseBoolean(a[6]);g.safe=Boolean.parseBoolean(a[7]);
  g.dirty=true;s.changed=true;s.drag=-1;
 }
 static void remember(Studio s,General g){
  var p=snapshot(s,g);
  if(!p.equals(g.past.peekLast())){
   if(g.past.size()>=32)g.past.removeFirst();
   g.past.addLast(p);
  }
  g.future.clear();
 }
 static void write(Path path,Properties data)throws Exception{
  try(var out=Files.newOutputStream(path)){data.store(out,"ISEKAI HUD");}
 }
 static void saveAll(Studio s,General g){
  Path[] paths={Plan.FILE,HudPrefs.file(),PactFood.path};
  Path[] next=new Path[3],old=new Path[3];
  int count=0;
  try{
   Files.createDirectories(Plan.FILE.getParent());
   for(int i=0;i<3;i++){
    Path p=paths[i];
    if(Files.exists(p,LinkOption.NOFOLLOW_LINKS)){
     if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||!Files.isWritable(p))throw new java.io.IOException();
     old[i]=Files.createTempFile(p.getParent(),"hud-original-",".bak");
     Files.copy(p,old[i],StandardCopyOption.REPLACE_EXISTING);
    }
    next[i]=Files.createTempFile(p.getParent(),"hud-next-",".tmp");
   }
   var book=Plan.Book.decode(s.edit.encode());book.custom=true;
   book.save(next[0]);
   var p=new Properties();
   p.setProperty("mode",""+g.mode);p.setProperty("side",g.right?"right":"left");
   p.setProperty("size",""+g.size);p.setProperty("story",""+ClientHud.story);write(next[1],p);
   var v=g.food.value;
   Files.writeString(next[2],"x="+v.x()+"\ny="+v.y()+"\nsize="+v.size()+"\nenabled="+v.enabled()+"\navoid="+g.safe+"\naurora="+g.joined+"\n");
   for(;count<3;count++)Files.move(next[count],paths[count],StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   Plan.live=book;Lantern.classic=false;Style.profile=book.active().profile;Style.map=book.active().parts[11].enabled;
   HudPrefs.size=g.size;ClientHud.mode=g.mode;ClientHud.right=g.right;PactFood.live=v;PactFood.avoid=g.safe;PactFood.unified=g.joined;
   Painter.invalidate();s.history.clear();g.food.history.clear();g.past.clear();g.future.clear();g.dirty=false;s.changed=false;
   s.say("Đã lưu HUD");
  }catch(Exception error){
   boolean failed=false;
   while(count>0){
    int i=--count;
    try{
     if(old[i]==null)Files.deleteIfExists(paths[i]);
     else Files.move(old[i],paths[i],StandardCopyOption.REPLACE_EXISTING);
    }catch(Exception ex){failed=true;old[i]=null;}
   }
   s.say(failed?"Kiểm tra bản sao HUD":"Lỗi lưu • Chưa áp dụng");
  }finally{
   for(Path[] files:new Path[][]{next,old})for(Path file:files)if(file!=null)try{Files.deleteIfExists(file);}catch(Exception ignored){}
  }
 }
 static float zoom(int h){return (h-92f)/(h-55f);}
 static void dragFood(Studio s,SmartDesk d,int x,int y){
  var f=general(s).food;
  if(f.selected&&f.dragging&&!isAdvanced(s)){
   int w=d.gui.m_280182_(),h=d.gui.m_280206_();
   float z=zoom(h);
   f.drag(w,h,Math.round((x-(w-w*z)/2)/z),Math.round((y-27)/z)+6);
  }
 }
 static void stopFood(Studio s){general(s).food.dragging=false;}
 static void action(Studio s,SmartDesk d,String cmd){
  var draft=general(s);var f=draft.food;var v=f.value;
  f.dragging=false;
  if(cmd.equals("save")){saveAll(s,draft);return;}
  if(cmd.equals("undo")||cmd.equals("redo")){
   var from=cmd.equals("undo")?draft.past:draft.future;
   var to=cmd.equals("undo")?draft.future:draft.past;
   if(!from.isEmpty()){to.addLast(snapshot(s,draft));restore(s,draft,from.removeLast());}
   return;
  }
  if(cmd.equals("export")){
   try{Files.createDirectories(share.getParent());write(share,snapshot(s,draft));s.say("Đã xuất HUD");}
   catch(Exception e){s.say("Lỗi xuất HUD");}return;
  }
  if(cmd.startsWith("move")||cmd.startsWith("slot")||cmd.startsWith("tone")||cmd.matches("reset|grid|mode|larger|smaller|dim|lit|origin")||cmd.equals("foodMove")||cmd.startsWith("simpleSize")||cmd.equals("show")||
     cmd.equals("foodReset")||cmd.matches("simpleGeneral(Mode|Size|Side)")||cmd.matches("import|defaults|auto|safe"))remember(s,draft);
  if(cmd.equals("import")){
   try(var in=Files.newInputStream(share)){var p=new Properties();p.load(in);restore(s,draft,p);s.say("Đã nhập • Nhấn Lưu");}
   catch(Exception e){s.say("Lỗi nhập HUD");}return;
  }
  if(cmd.equals("aurora")){
   remember(s,draft);draft.joined=!draft.joined;f.selected=false;s.selected=0;s.drag=-1;
   if(draft.joined)s.edit.active().parts[0].enabled=true;
   s.changed=true;return;
  }
  if(cmd.equals("foodPick")&&draft.joined){draft.open=false;f.selected=false;s.selected=0;s.drag=-1;return;}
  if(cmd.equals("safe")){draft.safe=!draft.safe;return;}
  if(cmd.equals("defaults")||cmd.equals("auto")){
   if(cmd.equals("defaults")){s.edit=new Plan.Book();draft.size=1;draft.mode=0;draft.right=false;}
   else{s.edit.plans[s.edit.slot]=new Plan(s.edit.slot);}
   draft.safe=true;draft.food.value=PactFood.defaults;draft.open=false;draft.food.selected=false;s.changed=true;return;
  }
  if(cmd.equals("foodPick")||cmd.equals("foodMove")){
   draft.open=false;f.selected=true;s.drag=-1;s.message="";
   if(cmd.equals("foodMove")){
    f.dragging=true;f.moved=false;
    float z=zoom(d.gui.m_280206_());
    f.dx=Math.round((d.mouseX-draft.fx)/z);
    f.dy=Math.round((d.mouseY-draft.fy)/z);
   }
   return;
  }
  if(f.selected){
   if(cmd.equals("show")){f.remember();f.value=new PactFood.Settings(v.x(),v.y(),v.size(),!v.enabled());return;}
   if(cmd.matches("simpleSize[0-8]")){
    f.remember();f.value=new PactFood.Settings(v.x(),v.y(),percent(cmd.charAt(cmd.length()-1)-48),v.enabled());return;
   }
   if(cmd.equals("foodReset")){f.remember();f.value=PactFood.defaults;return;}
   if(cmd.startsWith("move")||cmd.startsWith("pick")||cmd.equals("simpleAdvanced")||cmd.equals("simpleGeneralPane"))f.selected=false;
  }
  if(cmd.startsWith("simpleGeneral")){
   var g=general(s);
   switch(cmd){
    case "simpleGeneralPane"->g.open=!g.open;
    case "simpleGeneralMode"->{g.mode=(g.mode+1)%3;g.dirty=true;}
    case "simpleGeneralSize"->{g.size=(g.size+1)%3;g.dirty=true;}
    case "simpleGeneralSide"->{g.right=!g.right;g.dirty=true;}
    default->{}
   }
   return;
  }
  switch(cmd){
   case "simpleAdvanced"->{advanced.put(s,!isAdvanced(s));s.list=false;s.full=false;s.drag=-1;return;}
   case "full"->{if(isAdvanced(s)){advanced.remove(s);s.list=false;s.full=false;return;}}
   case "simpleExplore"->{s.scene=1;return;}
   case "simpleBoss"->{s.scene=2;return;}
  }
  if(cmd.matches("simpleSize[0-8]")){
   int value=percent(cmd.charAt(cmd.length()-1)-'0');
   var part=s.edit.active().parts[s.selected];
   if(part.size!=value){s.remember();part.size=value;}
   return;
  }
  s.click(d,cmd);
 }
 static void button(Studio s,SmartDesk d,String cmd,String text,int x,int y,int w,boolean active){
  s.btn(d,cmd,text,x-d.x,y-d.y,w,17,active?GOLD:ICE,active,"");
 }
 static boolean allowed(Studio s,int i){
  if(i==13)return false;
  if(i==s.selected)return true;
  if(i==14)return s.scene!=2;
  return s.shown(i);
 }
 static void draw(Studio s,SmartDesk d){
  if(d.gui==null||d.gui.m_280182_()<250||d.gui.m_280206_()<155||isAdvanced(s)){s.draw(d);return;}
  int width=d.gui.m_280182_(),height=d.gui.m_280206_();
  var general=general(s);
  var food=general.food;var v=food.value;
  boolean fits=!general.joined&&PactBattleHud.foodFits(width,height);
  boolean chosen=food.selected&&!general.open;
  float natural=Math.min(1f,Math.min(width/610f,height/340f));
  float f=Math.min(natural*(general.size==0?.83f:general.size==2?1.19f:1f),Math.min(width/496f,height/289f));
  int bottom=height-61;
  float real=f,z=zoom(height);
  int left=Math.round((width-width*z)/2+8*real*z),top=27+Math.round((7*real-6)*z);
  int rawH=(int)(height/real);
  f=real*z;
  s.worldW=(int)(width/real)-16;
  s.worldH=rawH-(int)Math.ceil(49/real)-11-PactFood.reserve(rawH,real,v,fits&&general.safe);
  s.x=left;s.y=top;
  s.w=Math.round(s.worldW*f);s.h=Math.round(s.worldH*f);
  s.mirror=general.right;
  var plan=s.edit.active();
  s.placed=PactFood.solve(plan,s.worldW,s.worldH,s.mirror,general.joined);
  d.zones.clear();
  d.box(0,0,width,height,0xff111725);
  d.box(0,0,width,24,INK);
  d.label(width<300?"HUD":"BỐ CỤC HUD",7,8,Math.max(11,width-241),GOLD);
  button(s,d,"simpleExplore","Khám phá",width-230,3,66,s.scene==1);
  button(s,d,"simpleBoss","Đánh boss",width-160,3,63,s.scene==2);
  button(s,d,"simpleAdvanced","Nâng cao",width-93,3,86,false);
  var transform=d.gui.m_280168_();
  transform.m_85836_();
  try{
   transform.m_85837_(left,top,0f);
   transform.m_85841_(f,f,1f);
   Painter.trial=plan;Painter.running=true;Painter.slots=s.placed;
   var panel=new SmartPanel(d.surface,d.surface.font(),0,0);
   for(int i=0;i<Plan.N;i++){
    var q=s.placed[i];if(q==null||!allowed(s,i))continue;
    int x=left+Math.round(q.x()*f),y=top+Math.round(q.y()*f);
    int w=Math.round((q.x()+q.w())*f)-Math.round(q.x()*f),h=Math.round((q.y()+q.h())*f)-Math.round(q.y()*f);
    if(w<1||h<1)continue;
    d.zones.add(new SmartDesk.Hot(x,y,w,h,"~hudmove"+i));
    Painter.group(panel,i,0,0);
    if(i==0&&general.joined)PactAurora.card(panel,0,"9","E",36,16,20,4,72,100,14,12,false,true);
    else Demo.sample(panel,i,Plan.COLORS[Plan.BASE[i]]);
    if(!chosen&&i==s.selected){
     int cardW=Plan.width(i),cardH=i==0&&general.joined?54:Plan.H[i];
     panel.box(0,0,cardW,1,GOLD);panel.box(0,cardH-1,cardW,1,GOLD);
    }
   }
  }finally{Painter.end();Painter.trial=null;Painter.invalidate();transform.m_85849_();}
  if(!general.open&&fits&&v.enabled()&&general.mode!=2){
   long pos=PactFood.position(v,width,height,general.right,s.placed,real,general.safe&&!food.dragging);
   int px=(int)(pos>>32),py=(int)pos;
   int x=general.fx=Math.round((width-width*z)/2+px*z),y=general.fy=27+Math.round((py-6)*z);
   int fw=Math.round(v.width()*z),fh=Math.round(v.height()*z);
   boolean conflict=PactFood.overlaps(px,py,v,s.placed,real);
   if(chosen||conflict)d.box(x-2,y-2,fw+4,fh+4,conflict?0xffff4444:ICE);
   var player=net.minecraft.client.Minecraft.m_91087_().f_91074_;
   transform.m_85836_();
   try{
    transform.m_85837_(x,y,0);transform.m_85841_(z,z,1);
    PactFood.draw(d.gui,d.surface.font(),v,0,0,player==null?14:player.m_36324_().m_38702_(),player==null?12:player.m_21230_());
   }finally{transform.m_85849_();}
   d.zones.add(0,new SmartDesk.Hot(x,y,fw,fh,"~hudfoodMove"));
  }
  if(general.open){
   d.box(0,25,width,bottom-25,INK);d.zones.removeIf(h->h.cmd().startsWith("~hudmove"));
   int step=(width-16)/3;
   String[] names={general.safe?"Né: bật":"Né: tắt","Tự xếp","Mặc định","Xuất","Nhập","Làm lại"};
   String[] cmds={"safe","auto","defaults","export","import","redo"};
   for(int i=0;i<6;i++)button(s,d,cmds[i],names[i],6+i%3*step,29+i/3*20,step-3,false);
   d.label(s.message,7,71,width-12,ICE);
  }
  d.box(0,bottom,width,61,INK);
  d.box(0,bottom,width,1,0xffbb905b);
  int column=Math.min(170,width/2+22);
  if(general.open){
   d.label("HUD CHUNG",7,bottom+6,width-134,GOLD);
   button(s,d,"aurora",general.joined?"Kiểu: Aurora":"Kiểu: Tách",width-121,bottom+2,114,general.joined);
   int bw=(width-20)/3;
   button(s,d,"simpleGeneralMode",new String[]{"Đầy đủ","Gọn","Ẩn"}[general.mode],6,bottom+22,bw,false);
   button(s,d,"simpleGeneralSize",new String[]{"Cỡ nhỏ","Cỡ vừa","Cỡ lớn"}[general.size],10+bw,bottom+22,bw,false);
   button(s,d,"simpleGeneralSide",general.right?"Bên phải":"Bên trái",14+bw*2,bottom+22,bw,false);
   button(s,d,"simpleGeneralPane","‹ Từng bảng",7,bottom+42,83,false);
   button(s,d,"save","Lưu",width-63,bottom+42,56,true);
   button(s,d,"foodPick",general.joined?"Nhân vật":"Đói/Giáp",94,bottom+42,78,false);
   if(width>=335&&!s.message.isEmpty())d.label(s.message,176,bottom+46,width-241,ICE);
   return;
  }
  var part=plan.parts[s.selected];
  int pct=chosen?v.size():part.size;
  boolean on=chosen?v.enabled():part.enabled;
  d.label((chosen?"Đói/Giáp":general.joined&&s.selected==0?"Aurora":partName(s.selected))+" "+pct+"%",7,bottom+5,chosen?width-149:column-10,GOLD);
  if(chosen)button(s,d,"foodReset","Đặt lại",width-139,bottom+3,59,false);
  button(s,d,"show",on?"Đang bật":"Đang ẩn",width-75,bottom+3,68,on);
  int step=sliderStep(width);
  for(int i=0;i<9;i++){
   int x=8+i*step,y=bottom+23;
   d.zones.add(new SmartDesk.Hot(x,y-3,step,14,"~hudsimpleSize"+i));
   d.box(x,y+2,step-1,3,percent(i)<=pct?GOLD:MUTE);
   if(Math.abs(percent(i)-pct)<5)d.box(x+step/2,y-2,3,11,ICE);
  }
  button(s,d,"pick14","Máu quái",width-144,bottom+23,62,!chosen&&s.selected==14);
  button(s,d,"pick7","Máu boss",width-76,bottom+23,69,!chosen&&s.selected==7);
  button(s,d,"back","Thoát",7,bottom+42,44,false);
  button(s,d,"undo","Hoàn tác",55,bottom+42,63,false);
  button(s,d,"save","Lưu",width-63,bottom+42,56,true);
  button(s,d,"simpleGeneralPane","HUD chung",123,bottom+42,61,false);
  if(width>=310)button(s,d,"redo","Làm lại",187,bottom+42,53,false);
  if(width>=420)d.label(chosen&&!fits?"Cửa sổ nhỏ • dùng thanh gốc":s.message.isEmpty()?"Kéo bảng để di chuyển":s.message,244,bottom+46,width-311,ICE);
 }
}

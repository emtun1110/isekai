package vn.isekai;

import java.util.Map;
import java.util.WeakHashMap;

/** Preview-only controls for the original HUD draft. Nothing applies without Save. */
final class PactHudEditor {
 static final int GOLD=0xffffd998, INK=0xff15162e, ICE=0xff9ae9ed, MUTE=0xff34324f;
 private static final Map<Studio,Boolean> advanced=new WeakHashMap<>();
 private static final Map<Studio,General> preferences=new WeakHashMap<>();
 private static final class General {
  int size=HudPrefs.size,mode=ClientHud.mode;
  boolean right=ClientHud.right,open,dirty;
 }
 private static General general(Studio s){return preferences.computeIfAbsent(s,k->new General());}
 static int percent(int i){return 70+10*Math.max(0,Math.min(8,i));}
 static int sliderStep(int width){return Math.max(5,Math.min(Math.min(170,width/2+22)-8,width-152)/9);}
 static String partName(int i){return i==7?"Thanh máu boss":i==14?"Máu quái đang ngắm":Plan.NAME[i];}
 static boolean isAdvanced(Studio s){return Boolean.TRUE.equals(advanced.get(s));}
 static void action(Studio s,SmartDesk d,String cmd){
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
  if(cmd.equals("save")){
   s.click(d,cmd);
   var g=general(s);
   if(g.dirty&&s.message.startsWith("Đã lưu")){
    int oldSize=HudPrefs.size,oldMode=ClientHud.mode;boolean oldRight=ClientHud.right;
    HudPrefs.size=g.size;ClientHud.mode=g.mode;ClientHud.right=g.right;
    String saved=HudPrefs.save("Đã lưu");
    if(!saved.equals("Đã lưu")){
     HudPrefs.size=oldSize;ClientHud.mode=oldMode;ClientHud.right=oldRight;
     s.say("Đã lưu từng bảng • Chưa lưu HUD chung");
    }else{g.dirty=false;Painter.invalidate();}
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
  float natural=Math.min(1f,Math.min(width/610f,height/340f));
  float f=Math.min(natural*(general.size==0?.83f:general.size==2?1.19f:1f),Math.min(width/496f,height/289f));
  int bottom=height-61;
  int left=8,top=27;
  s.worldW=(int)((width-16)/f);
  s.worldH=(int)((bottom-top-(PactBattleHud.foodFits(width,height)?24:5))/f);
  s.x=left;s.y=top;
  s.w=Math.round(s.worldW*f);s.h=Math.round(s.worldH*f);
  s.mirror=general.right;
  var plan=s.edit.active();
  s.placed=plan.solve(s.worldW,s.worldH,s.mirror);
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
    Demo.sample(panel,i,Plan.COLORS[Plan.BASE[i]]);
    if(i==s.selected){
     int cardW=Plan.width(i),cardH=Plan.H[i];
     panel.box(0,0,cardW,1,GOLD);panel.box(0,cardH-1,cardW,1,GOLD);
    }
   }
  }finally{Painter.end();Painter.trial=null;Painter.invalidate();transform.m_85849_();}
  if(!general.open&&PactBattleHud.foodFits(width,height))
   PactBattleHud.plate(d.gui,d.surface.font(),PactBattleHud.foodX(width,general.right),Math.min(PactBattleHud.foodY(height),bottom-22),14,12);
  d.box(0,bottom,width,61,INK);
  d.box(0,bottom,width,1,0xffbb905b);
  int column=Math.min(170,width/2+22);
  if(general.open){
   d.label("HUD CHUNG • Chỉ áp dụng khi Lưu",7,bottom+6,width-10,GOLD);
   int bw=(width-20)/3;
   button(s,d,"simpleGeneralMode",new String[]{"Đầy đủ","Gọn","Ẩn"}[general.mode],6,bottom+22,bw,false);
   button(s,d,"simpleGeneralSize",new String[]{"Cỡ nhỏ","Cỡ vừa","Cỡ lớn"}[general.size],10+bw,bottom+22,bw,false);
   button(s,d,"simpleGeneralSide",general.right?"Bên phải":"Bên trái",14+bw*2,bottom+22,bw,false);
   button(s,d,"simpleGeneralPane","‹ Từng bảng",7,bottom+42,83,false);
   button(s,d,"save","Lưu",width-63,bottom+42,56,true);
   if(width>=325&&!s.message.isEmpty())d.label(s.message,98,bottom+46,width-170,ICE);
   return;
  }
  var part=plan.parts[s.selected];
  d.label(partName(s.selected)+" "+part.size+"%",7,bottom+5,column-10,GOLD);
  button(s,d,"show",part.enabled?"Đang bật":"Đang ẩn",width-75,bottom+3,68,part.enabled);
  int step=sliderStep(width);
  for(int i=0;i<9;i++){
   int x=8+i*step,y=bottom+23;
   d.zones.add(new SmartDesk.Hot(x,y-3,step,14,"~hudsimpleSize"+i));
   d.box(x,y+2,step-1,3,percent(i)<=part.size?GOLD:MUTE);
   if(Math.abs(percent(i)-part.size)<5)d.box(x+step/2,y-2,3,11,ICE);
  }
  button(s,d,"pick14","Máu quái",width-144,bottom+23,62,s.selected==14);
  button(s,d,"pick7","Máu boss",width-76,bottom+23,69,s.selected==7);
  button(s,d,"back","Thoát",7,bottom+42,44,false);
  button(s,d,"undo","Hoàn tác",55,bottom+42,63,false);
  button(s,d,"save","Lưu",width-63,bottom+42,56,true);
  button(s,d,"simpleGeneralPane","HUD chung",123,bottom+42,61,false);
  if(width>=350)d.label(s.message.isEmpty()?"Dữ liệu mẫu • Kéo để di chuyển":s.message,190,bottom+46,width-257,ICE);
 }
}

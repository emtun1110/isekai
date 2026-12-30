package vn.isekai;
import net.minecraft.client.Minecraft;
final class PactAurora {
 static final int MINT=0xff6bead0,GOLD=0xffffd68b,WHITE=0xffeaf5ff,RED=0xffff7897,BLUE=0xff68caff,PURPLE=0xffbd9bff;
 static long last;
 static double hpBar,manaBar,mpBar;
 static Object player;
 static double fraction(int n,int max){return max<=0?0:Math.min(1,Math.max(0,n/(double)max));}
 static double smooth(double a,double b,double dt){return dt<0||dt>.5?b:a+(b-a)*(1-Math.exp(-13*dt));}
 static void frame(SmartPanel p,int y,int h,int accent){
  p.box(0,y,182,h,0xe7446075);
  p.box(1,y+1,180,h-2,0xea0e1d30);
  p.box(2,y+2,178,Math.min(14,h-4),0xe4254056);
  p.box(4,y,38,1,accent);p.box(43,y,4,1,accent);
  p.box(1,y+2,2,Math.min(9,h-3),accent);
 }
 static final int[][] icons={
  {0,54,127,127,62,28,8},{8,8,28,62,62,62,28},
  {8,28,54,99,54,28,8},{73,107,127,62,62,0,62}};
 static void glyph(SmartPanel p,int id,int x,int y,int c){
  for(int r=0;r<7;r++)for(int j=0;j<7;j++)if((icons[id][r]&(64>>j))!=0)
   p.box(x+j,y+r,1,1,r<=2&&j==2?WHITE:c);
 }
 static final int ENERGY_CELL=42,ENERGY_BAR_Y=37;
 static void energyCell(SmartPanel p,int x,int y,String name,int val,int max,double ratio,int color){
  p.txt(name,x,y+20,ENERGY_CELL,color);
  p.txt(max>0?Aurora.num(Math.max(0,val))+"/"+Aurora.num(max):val>=0?Aurora.num(val):"—",x,y+29,ENERGY_CELL,WHITE);
  p.bar(x,y+ENERGY_BAR_Y,ENERGY_CELL,2,ratio,1,color);
 }
 // Preserve original call sites from the legacy Overlay and HUD editor. Old
 // arguments here are already Iron character Mana, never profession MP.
 static void card(SmartPanel p,int y,String level,String rank,int xp,int hp,int max,int shield,int mana,int manaCap,int food,int armor,boolean compact,boolean sample){
  var profession=sample?new PactEnergyWire.Pair(56,100):Royal.mpEnergy();
  card(p,y,level,rank,xp,hp,max,shield,mana,manaCap,profession.current(),profession.cap(),food,armor,compact,sample);
 }
 static void card(SmartPanel p,int y,String level,String rank,int xp,int hp,int max,int shield,int mana,int manaCap,int mp,int mpCap,int food,int armor,boolean compact,boolean sample){
  long now=System.nanoTime();double dt=(now-last)/1e9;
  double a=fraction(hp,max),b=fraction(mana,manaCap),c=fraction(mp,mpCap);
  if(!sample){
   var me=Minecraft.m_91087_().f_91074_;
   if(player!=me){player=me;dt=1;}
   last=now;hpBar=smooth(hpBar,a,dt);manaBar=smooth(manaBar,b,dt);mpBar=smooth(mpBar,c,dt);a=hpBar;b=manaBar;c=mpBar;
  }
  boolean blink=(now/350000000L%2)==0;
  int red=hp<=max*.3&&blink?0xffff463c:RED;
  int hunger=food<=6&&blink?0xffff6349:0xffffbd61;
  frame(p,y,compact?40:54,hp<=max*.3?red:food<=6?hunger:MINT);
  glyph(p,3,7,y+5,GOLD);p.txt("Cấp "+level,20,y+5,52,WHITE);
  glyph(p,2,76,y+5,GOLD);p.txt("Hạng "+rank,87,y+5,47,GOLD);
  p.end("XP "+xp+"%",177,y+5,42,MINT);
  p.bar(2,y+17,178,2,xp,100,MINT);
  energyCell(p,6,y,"HP",hp,max,a,red);
  energyCell(p,49,y,"Mana",mana,manaCap,b,BLUE);
  energyCell(p,92,y,"MP nghề",mp,mpCap,c,PURPLE);
  energyCell(p,135,y,"Đói",food,20,fraction(food,20),hunger);
  if(!compact){
   p.txt("Giáp "+armor,7,y+42,79,0xffb9d9fa);
   p.txt("Khiên "+shield,95,y+42,81,GOLD);
   p.bar(6,y+51,82,2,armor,20,BLUE);p.bar(94,y+51,82,2,shield,Math.max(1,max),GOLD);
  }
 }
 static final int TOWER_ROW=14;
 static int reserveHeight(int height,int y,int bottom,boolean tower){
  return tower&&bottom-y-height>=TOWER_ROW?height+TOWER_ROW:height;
 }
 // Called before the existing Overlay.paint join, which advances by the
 // returned height. Keep the old split/Painter layout unchanged.
 static int reserve(int height,int y,int bottom,HudLink.Frame f){
  return reserveHeight(height,y,bottom,PactFood.unified&&!Painter.running&&f!=null&&!f.floor().isBlank()&&Minecraft.m_91087_().f_91074_!=null);
 }
 static String towerFallback="";
 static long fallbackAt;
 static String fallback(){return System.nanoTime()-fallbackAt<500000000L?towerFallback:"";}
 static boolean render(SmartPanel p,int id,int x,int y,HudLink.Frame f,int level,double xp,double need,int hp,int max,int shield,int mp,int cap,int height){
  return render(p,id,x,y,f,level,xp,need,hp,max,shield,mp,cap,height,height);
 }
 static boolean render(SmartPanel p,int id,int x,int y,HudLink.Frame f,int level,double xp,double need,int hp,int max,int shield,int mp,int cap,int height,int reserved){
  towerFallback="";fallbackAt=System.nanoTime();
  if(!PactFood.unified)return false;
  var me=Minecraft.m_91087_().f_91074_;
  if(me==null)return false;
  Painter.group(p,0,0,y);
  boolean voyage=!f.voyage().level().isBlank();
  int pct=Plan.clamp((int)(voyage?f.voyage().percent():need>0?xp*100/need:0),0,100);
  card(p,y,voyage?f.voyage().level():""+level,Rules.RANK[SmartPanel.bound(f.rank(),Rules.RANK.length)],pct,
    hp,max,shield,mp,cap,me.m_36324_().m_38702_(),me.m_21230_(),!Painter.running&&height<=40,false);
  if(!f.floor().isBlank()){
   if(Painter.running){
    Painter.group(p,4,0,0);frame(p,0,17,GOLD);
    p.txt("T"+f.floor()+" • "+SmartPanel.time(f.time()),6,4,86,WHITE);
    p.end("Alt+B • Phúc",177,4,84,GOLD);
   }else if(reserved>=height+TOWER_ROW){
    // The row is AFTER, never on top of Cấp/Hạng/XP, HP/Mana or armour.
    int row=y+height+1;
    frame(p,row,TOWER_ROW-1,GOLD);
    p.txt("T"+f.floor()+" • "+SmartPanel.time(f.time()),6,row+3,86,WHITE);
    p.end("Alt+B • Phúc",177,row+3,84,GOLD);
   }else{
    // Compact windows may have no spare legacy panel height. Reuse modern
    // Tower/boss status when present, otherwise the reserved center slot.
    towerFallback="T"+f.floor()+" • "+SmartPanel.time(f.time())+" • Alt+B";
   }
  }
  return true;
 }
}

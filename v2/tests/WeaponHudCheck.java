package vn.isekai;

import java.util.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Regression for the actual combat renderer: isolated weapon, notice and safe bounds. */
final class WeaponHudCheck extends GuiGraphics {
 record Box(int x,int y,int width,int height) {
  boolean wraps(int lx,int ly,int lw){return lx>=x&&lx+lw<=x+width&&ly>=y&&ly+9<=y+height;}
 }
 record Line(String text,int x,int y,int width){}
 final int w,h;
 final List<Box> boxes=new ArrayList<>();
 final List<Line> lines=new ArrayList<>();
 WeaponHudCheck(int width,int height){w=width;h=height;}
 public int m_280182_(){return w;}
 public int m_280206_(){return h;}
 public void m_280509_(int x,int y,int r,int b,int c){
  if(x<0||y<0||r>w||b>h)throw new AssertionError("Rectangle out of bounds");
  if(b-y>=11)boxes.add(new Box(x,y,r-x,b-y));
 }
 public int m_280056_(Font f,String s,int x,int y,int color,boolean shadow){
  int width=f.m_92895_(s);
  if(x<0||y<0||x+width>w||y+9>h)throw new AssertionError("Text out of bounds: "+s);
  lines.add(new Line(s,x,y,width));return 0;
 }
 static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
 void draw(String notice){
  boxes.clear();lines.clear();
  String[] f="27/29|102/102|Sát thủ|Bóng Tối|0|—|-1|Chiêu|12|—|-1|—|-1||Boss mẫu|45".split("[|]",-1);
  f[13]=notice;
  var font=new Font(){public int m_92895_(String s){return s.length()*6;}};
  new PactOverlay(this,font).draw(f);
 }
 void drawFull(String mana){
  boxes.clear();lines.clear();
  String[] f=("27/29|"+mana+"|Sát thủ|Chiêu 1|16|Chiêu 2|20|Chiêu 3|24|Chiêu 4|28|Tuyệt kỹ|45|G 12s||0").split("[|]",-1);
  var font=new Font(){public int m_92895_(String s){return s.length()*6;}};
  new PactOverlay(this,font).draw(f);
 }
 Line line(String text){return lines.stream().filter(l->l.text.equals(text)).findFirst().orElseThrow(()->new AssertionError("Missing "+text+": "+lines));}
 Box box(Line line){return boxes.stream().filter(b->b.wraps(line.x,line.y,line.width)).findFirst().orElseThrow(()->new AssertionError("No box for "+line));}
 void expectWeapon(String status){
  Box mana=box(line("✦ 102/102")),g=box(line(status));
  check(g.y>=mana.y+mana.height,"G must sit below upper skill strip: "+g+" / "+mana);
  check(g.y+g.height<=h-40,"G must stay above XP/hotbar: "+g);
  check(g.width<mana.width,"G must be smaller than upper skill strip");
  check(Math.abs((g.x*2+g.width)-(mana.x*2+mana.width))<=2,"G must follow skill strip center");
  check(g.width<=line(status).width+12,"G should be text-sized");
 }
 static void run(){
  var old=(Properties)PactLayout.prefs.clone();
  int oldSize=PactLayout.size,oldHidden=PactLayout.hidden;
  String[] oldProfile=PactWire.profile;
  String oldReward=PactWire.reward;
  long oldRewardUntil=PactWire.rewardUntil,oldReveal=PactWire.reveal;
  try{
   var sample=new WeaponHudCheck(480,240);
   var fixedFont=new Font(){public int m_92895_(String s){return s.length()*6;}};
   var renderer=new PactOverlay(sample,fixedFont);
   check(renderer.weaponLabel("G 29s","U").equals("U 29s"),"Custom weapon key replaces protocol G");
   check(renderer.weaponLabel("G ✓","Mouse Button 5").equals("Mous… ✓"),"Long key is compact, cooldown retained");
   PactLayout.prefs.clear();
   PactLayout.hidden=0;PactWire.profile=new String[0];PactWire.rewardUntil=0;PactWire.reveal=0;
   for(int size=0;size<=2;size++){
    PactLayout.size=size;PactOverlay.lastW=0;
    for(int w:new int[]{240,320,480,854})for(int h:new int[]{170,220,410}){
     var view=new WeaponHudCheck(w,h);
     view.drawFull("192/200");view.line("✦ 192/200");
     for(String skill:new String[]{"Z 16s","X 20s","C 24s","V 28s","I 45s"})view.line(skill);
     Box fullMana=view.box(view.line("✦ 192/200")),fullWeapon=view.box(view.line("G 12s"));
     check(fullWeapon.y>=fullMana.y+fullMana.height&&fullWeapon.y+fullWeapon.height<=h-40,"full Mana/skills and compact G separated");
     view.drawFull("19200/20000");view.line("✦ 19200/20000");
     view.draw("G ✓");view.expectWeapon("G ✓");view.line("Boss mẫu");
     view.draw("G 29s • Nhiệm vụ 2/3");
     view.expectWeapon("G 29s");
     view.line("Nhiệm vụ 2/3");
     check(view.lines.stream().noneMatch(l->l.text.startsWith("G 29s •")),"Mission and G must not share wide notice");
     view.draw("Nhiệm vụ 2/3");view.line("Nhiệm vụ 2/3");
     check(view.lines.stream().noneMatch(l->l.text.startsWith("G ")),"No weapon, no G");
     PactWire.reward="Thưởng";PactWire.rewardUntil=System.nanoTime()+1000000000L;
     view.draw("G ✓ • Nhiệm vụ 2/3");view.expectWeapon("G ✓");view.line("Thưởng");
     PactWire.rewardUntil=0;
    }
   }
   PactLayout.hidden=1;PactOverlay.lastW=0;
   var view=new WeaponHudCheck(480,240);view.draw("G ✓ • Nhiệm vụ 2/3");
   view.line("Nhiệm vụ 2/3");
   check(view.lines.stream().noneMatch(l->l.text.equals("G ✓")),"Skill strip hidden");
   PactLayout.hidden=2;view.draw("G ✓ • Nhiệm vụ 2/3");
   view.expectWeapon("G ✓");
   check(view.lines.stream().noneMatch(l->l.text.equals("Nhiệm vụ 2/3")),"Mission hidden independently");
   PactLayout.hidden=0;
   PactLayout.prefs.setProperty("rx0","10000");PactLayout.prefs.setProperty("ry0","10000");
   PactOverlay.lastW=0;view.draw("G 29s");view.expectWeapon("G 29s");
   check(view.box(view.line("G 29s")).x>240,"Dragged right remains right-aligned");
   check(PactLayout.prefs.getProperty("ry0").equals("10000"),"No rewriting saved drag position");
  }finally{
   PactLayout.prefs.clear();PactLayout.prefs.putAll(old);
   PactLayout.size=oldSize;PactLayout.hidden=oldHidden;PactWire.profile=oldProfile;PactWire.reward=oldReward;
   PactWire.rewardUntil=oldRewardUntil;PactWire.reveal=oldReveal;PactOverlay.lastW=0;
  }
  System.out.println("COMPACT WEAPON G HUD PASS");
 }
 public static void main(String[] args){run();}
}

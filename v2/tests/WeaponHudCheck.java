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
  Box mana=box(line("MP 102/102")),g=box(line(status));
  check(g.y>=mana.y+mana.height,"G must sit below upper skill strip: "+g+" / "+mana);
  check(g.y+g.height<=h-72,"G must stay above XP/hotbar: "+g);
  check(g.width<mana.width,"G must be smaller than upper skill strip");
  check(Math.abs((g.x*2+g.width)-(mana.x*2+mana.width))<=2,"G must follow skill strip center");
  check(g.width<=line(status).width+12,"G should be text-sized");
 }
 static void safeProjection(){
  check(PactAurora.reserveHeight(54,10,100,true)==68,"Tower row reserves distinct 14px after the complete stats card");
  check(PactAurora.reserveHeight(40,60,110,true)==40,"Do not force Tower row when compact panel has no room");
  check(PactAurora.reserveHeight(54,10,100,false)==54,"Overworld card height unchanged");
  PactLayout.prefs.clear();
  for(int[] wh:new int[][]{{480,270},{320,240},{240,170}}){
   int w=wh[0],h=wh[1];PactLayout.arrange(w,h,0);
   int[] boss=PactLayout.safeBounds[2];
   int side=(int)Math.ceil(190*Math.min(1f,Math.min(w/610f,h/340f)))+4;
   check(boss[0]>=Math.max(70,side)&&boss[0]+boss[2]<=w-Math.max(70,side),"boss must not overlap either legacy sidebar");
   check(boss[1]>=38,"default boss avoids native target tooltip at top center");
  }
  String raw="⚠ P10/10 • 2s Thiên thạch • 999/99999";
  String[] rows=PactOverlay.bossLines(raw,80,53,s->s.length()*6);
  check((rows[0]+" "+rows[1]).strip().equals(raw),"narrow boss row retains all actual status content");
  var random=new Random(320);
  for(int w:new int[]{240,320,480,854})for(int h:new int[]{170,180,220,270,410})for(int members=0;members<=5;members++){
   for(int pass=0;pass<24;pass++){
    PactLayout.prefs.clear();
    if(pass>0)for(int i=0;i<4;i++){
     PactLayout.prefs.setProperty("rx"+i,""+random.nextInt(10001));
     PactLayout.prefs.setProperty("ry"+i,""+random.nextInt(10001));
    }
    Properties original=(Properties)PactLayout.prefs.clone();
    PactLayout.arrange(w,h,members);
    var boxes=PactLayout.safeBounds;
    for(int i=0;i<boxes.length;i++){
     int[] a=boxes[i];
     check(a[0]>=0&&a[0]+a[2]<=w&&a[1]>=0&&a[1]+a[3]<=h-72,"projected safe native band "+w+"x"+h+" party="+members+" panel="+i+" "+Arrays.toString(a));
     for(int j=0;j<i;j++)check(!PactLayout.overlap(i,a,j,boxes[j]),"projected panels overlap "+i+"/"+j);
    }
    check(boxes[0][3]==26,"stable Mana plus G footprint");
    check(boxes[1][2]==PactLayout.bounds[1][2],"boss lane narrowing does not shrink mission/notice");
    check(boxes[2][0]>=PactLayout.bossGuard&&boxes[2][0]+boxes[2][2]<=w-PactLayout.bossGuard,"boss central lane survives custom drag");
    check(original.equals(PactLayout.prefs),"safe projection never rewrites preferences");
   }
  }
  PactLayout.prefs.clear();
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
   PactLayout.prefs.clear();safeProjection();
   PactLayout.hidden=0;PactWire.profile=new String[0];PactWire.rewardUntil=0;PactWire.reveal=0;
   for(int size=0;size<=2;size++){
    PactLayout.size=size;PactOverlay.lastW=0;
    for(int w:new int[]{240,320,480,854})for(int h:new int[]{170,220,410}){
     var view=new WeaponHudCheck(w,h);
     view.drawFull("192/200");view.line("MP 192/200");
     for(String skill:new String[]{"Z 16s","X 20s","C 24s","V 28s","I 45s"})view.line(skill);
     Box fullMana=view.box(view.line("MP 192/200")),fullWeapon=view.box(view.line("G 12s"));
     check(fullWeapon.y>=fullMana.y+fullMana.height&&fullWeapon.y+fullWeapon.height<=h-72,"full Mana/skills and compact G separated");
     view.drawFull("19200/20000");view.line("MP 19200/20000");
     view.draw("G ✓");view.expectWeapon("G ✓");view.line("Boss mẫu");
     view.draw("G 29s • Nhiệm vụ 2/3");
     view.expectWeapon("G 29s");
     view.line("Nhiệm vụ 2/3");
     check(view.lines.stream().noneMatch(l->l.text.startsWith("G 29s •")),"Mission and G must not share wide notice");
     view.draw("Nhiệm vụ 2/3");view.line("Nhiệm vụ 2/3");
     Box withoutG=view.box(view.line("MP 102/102"));
     check(withoutG.y+withoutG.height<=h-72,"Mana must reserve native item/actionbar even without G");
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
   int liveY=view.box(view.line("G 29s")).y;
   var oldLines=PactWire.lines;
   try{
    PactWire.lines="27/29|102/102|Sát thủ|Bóng Tối|0|—|-1|Chiêu|12|—|-1|—|-1|G 29s|Boss mẫu|45".split("[|]",-1);
    PactLayout.arrange(480,240,1);view.boxes.clear();view.lines.clear();
    new PactOverlay(view,fixedFont).previewCompact(480);
    check(view.box(view.line("G 29s")).y==liveY,"preview and live G safety clamp must match");
   }finally{PactWire.lines=oldLines;}
  }finally{
   PactLayout.prefs.clear();PactLayout.prefs.putAll(old);
   PactLayout.size=oldSize;PactLayout.hidden=oldHidden;PactWire.profile=oldProfile;PactWire.reward=oldReward;
   PactWire.rewardUntil=oldRewardUntil;PactWire.reveal=oldReveal;PactOverlay.lastW=0;
  }
  System.out.println("COMPACT WEAPON G HUD PASS");
 }
 public static void main(String[] args){run();}
}

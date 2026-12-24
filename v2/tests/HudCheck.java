package vn.isekai;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Color;
import java.io.File;
import javax.imageio.ImageIO;
public class HudCheck extends GuiGraphics {
 final BufferedImage image;
 final Graphics2D ctx;
 int count,profilePanel,detailPanel,claimToday,claimedToday;
 final java.util.ArrayList<String> text=new java.util.ArrayList<>();
 HudCheck(int w,int h){
  image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
  ctx=image.createGraphics();ctx.setFont(new java.awt.Font("SansSerif",0,9));
  ctx.setColor(new Color(68,86,101));ctx.fillRect(0,0,w,h);
 }
 public int m_280182_(){return image.getWidth();}
 public int m_280206_(){return image.getHeight();}
 public void m_280509_(int x,int y,int r,int b,int c){
  if(c==PactOverlay.bg&&b-y<=16&&y>4&&y!=image.getHeight()-102&&(y<20||b>image.getHeight()-102))throw new AssertionError("overlap");
  if(x<0||y<0||r>image.getWidth()||b>image.getHeight())throw new AssertionError("bounds");
  ctx.setColor(new Color(c,true));ctx.fillRect(x,y,r-x,b-y);
 }
 public int m_280056_(Font f,String s,int x,int y,int c,boolean shadow){
  if(x<0||y<0||x+f.m_92895_(s)>image.getWidth()||y+10>image.getHeight())throw new AssertionError(s);
  text.add(s);
  if(s.startsWith("HỒ SƠ"))profilePanel++;
  if(s.equals("CHI TIẾT"))detailPanel++;
  if(s.equals("Điểm danh hôm nay"))claimToday++;
  if(s.equals("Đã điểm danh hôm nay"))claimedToday++;
  ctx.setColor(new Color(c,true));ctx.drawString(s,x,y+8);count++;return 0;
 }
 static void rightPanel(HudCheck g,PactAtlas a,PactOverlay p,int x,int y,boolean profile,boolean detail){
  g.profilePanel=0;g.detailPanel=0;
  a.paint(p,x,y);
  if(g.profilePanel!=(profile?1:0)||g.detailPanel!=(detail?1:0))
   throw new AssertionError("Sổ Dị Giới: Hồ sơ="+g.profilePanel+", Chi tiết="+g.detailPanel+", expected="+profile+"/"+detail);
 }
 static void checkCompactCombatHud(){
  String[] f="27/29|100|Sát thủ|Bóng Tối|0|—|-1|Một tên chiêu quá dài|12|—|-1|—|-1||Boss mẫu|45".split("[|]",-1);
  PactWire.profile=new String[0];
  for(int w:new int[]{240,320,480,854})for(int h:new int[]{170,220,410}){
   var g=new HudCheck(w,h);
   Font fnt=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var view=new PactOverlay(g,fnt);
   view.draw(f);
   for(String line:new String[]{"✦ 100","Z ✓","C 12s","Boss mẫu"})
    if(!g.text.contains(line))throw new AssertionError("Missing HUD line "+line+": "+g.text);
   for(String line:new String[]{"♥ 27/29","27/29","Bóng Tối","Một tên chiêu quá dài","Sát thủ","—","X ·","V ·","R ·"})
    if(g.text.contains(line))throw new AssertionError("Unnecessary HUD line "+line+": "+g.text);
   int[] b=PactLayout.bounds[0];
   if(b[3]!=13||b[1]+b[3]>h-52)throw new AssertionError("HUD blocks vanilla hotbar");
   int[] combat=b.clone();f[14]="";g.text.clear();view.draw(f);f[14]="Boss mẫu";
   if(!java.util.Arrays.equals(combat,b))throw new AssertionError("HUD must not expand in combat");
   g.ctx.dispose();
  }
  System.out.println("ALWAYS COMPACT HUD PASS");
 }
 static void checkRightPanel(){
  for(int width:new int[]{599,600,640,854}){
   var g=new HudCheck(width,340);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var p=new PactOverlay(g,f);var a=new PactAtlas(null);a.select(0);
   boolean wide=width>=600;
   rightPanel(g,a,p,1,1,wide,false);
   int tested=0;
   for(int n=0;n<Math.min(a.capacity,a.shownRows.size());n++){
    var e=a.shownRows.get(n);
    if(!e.label().contains("Nhiệm vụ")&&!e.label().contains("Tùy chỉnh"))continue;
    rightPanel(g,a,p,a.left+10+(n%a.cols)*a.cw,a.top+45+(n/a.cols)*PactAtlas.ROW_STEP,false,wide);
    tested++;
   }
   if(tested!=2)throw new AssertionError("Missing Nhiệm vụ/Tùy chỉnh fixtures: "+tested);
   rightPanel(g,a,p,1,1,wide,false);
   a.cursor=0;
   rightPanel(g,a,p,1,1,false,wide);
  }
  System.out.println("ATLAS RIGHT PANEL PASS");
 }
 static void checkCharacterSummary(){
  for(int width:new int[]{599,600,854}){
   var g=new HudCheck(width,340);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   var e=PactIndex.entry(8,"khue an #","Nghề ẩn");
   a.select(e.tab());a.pick(e);
   PactWire.profile=new String[]{"Hạng D • Tự do Lv23","107 Tinh sa • 1 ★ • 161 xu • Thư 0","","","","","",""};
   PactWire.updated=System.nanoTime();
   a.paint(p,1,1);
   if(g.text.contains("Nhập số")||g.text.stream().anyMatch(s->s.startsWith("/khue"))||!g.text.contains("Long Kỵ Sĩ"))
    throw new AssertionError("Expected visual profession list, not command input: "+g.text);
   if(width>=600){
    if(g.profilePanel!=1||!g.text.contains("Hạng D")||!g.text.contains("Tự do Lv23")||!g.text.contains("107 Tinh sa")||!g.text.contains("161 xu")
      ||g.text.contains(PactWire.profile[0])||g.text.contains(PactWire.profile[1]))
       throw new AssertionError("Character stats must only appear in sidebar: "+g.text);
   }else if(!g.text.contains(PactWire.profile[0]))
    throw new AssertionError("Compact window has no sidebar; keep accessible summary");
   PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,26);
   java.util.Arrays.fill(PactWire.profile,8,26,"");
   PactWire.profile[25]="nghean:1:0:1";
   a.m_6375_(a.left+15,a.top+PactSecretCatalog.START+1,0);
   g.text.clear();a.paint(p,1,1);
   if(!g.text.contains("Chọn nghề")||!g.text.contains(PactSecretCatalog.perks[0])||g.text.stream().anyMatch(t->t.startsWith("/khue")))throw new AssertionError("Unlocked visual detail");
   a.back();
   if(a.secretSelected!=-1||!a.secrets())throw new AssertionError("Back returns to list");
   a.m_6375_(a.left+15,a.top+PactSecretCatalog.START+PactSecretCatalog.ROW+1,0);
   g.text.clear();a.paint(p,1,1);
   if(!g.text.contains("Chưa thể chọn")||a.secretSelected!=1)throw new AssertionError("Locked selection");
   a.back();
   if(width>=600){
    a.back();g.profilePanel=0;g.detailPanel=0;g.text.clear();a.paint(p,a.left+9,a.top+45);
    if(g.profilePanel!=0||g.detailPanel!=1||g.text.contains(PactWire.profile[0]))throw new AssertionError("Hover swaps Profile for Details");
   }
  }
  PactWire.profile=new String[0];
  System.out.println("ATLAS CHARACTER SUMMARY PASS");
 }
 static void checkAtlasFriendlyCopy(){
  var g=new HudCheck(854,340);
  var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
  var p=new PactOverlay(g,f);var a=new PactAtlas(null);
  for(int tab:new int[]{0,2,3,8,16,18,29}){
   a.select(tab);a.paint(p,-1,-1);
   for(int i=0;i<Math.min(a.capacity,a.shownRows.size());i++){
    var e=a.shownRows.get(i);
    if(PactInspect.hint(e).startsWith("/"))throw new AssertionError("Raw command help: "+e.cmd());
    g.text.clear();a.paint(p,a.left+8+i%a.cols*a.cw,a.top+45+i/a.cols*PactAtlas.ROW_STEP);
    if(g.text.stream().anyMatch(s->s.startsWith("/")))throw new AssertionError("Raw command hover: "+e.cmd());
   }
  }
  PactWire.profile=new String[]{"Hạng D • Pháp sư Lv23","107 Tinh sa • 161 xu","","","","","",""};
  PactWire.updated=System.nanoTime();
  a.select(0);g.text.clear();a.paint(p,-1,-1);
  if(g.text.contains(PactWire.profile[0])||g.text.contains(PactWire.profile[1])||!g.text.contains("Pháp sư Lv23"))
    throw new AssertionError("Profile should not be duplicated on the homepage");
  var entry=PactIndex.entry(2,"khue doi moi ?","Mời đồng đội");
  a.select(2);a.pick(entry);g.text.clear();a.paint(p,-1,-1);
  if(g.text.stream().anyMatch(s->s.startsWith("/"))||!g.text.contains("Nhập tên"))throw new AssertionError("Input copy");
  if(a.choice==null||!a.choice.cmd().equals(entry.cmd()))throw new AssertionError("Changed actual action");
  PactWire.profile=new String[0];
  System.out.println("ATLAS FRIENDLY COPY PASS");
 }
 static void checkAtlasNavigation(){
  var a=new PactAtlas(null);
  a.select(8);a.geometry(854,340);a.pick(PactIndex.entry(8,"khue an #","Nghề ẩn"));
  a.secretSelected=2;
  int railX=a.left-a.rail+8,railY=a.top+24+2*((a.height-28)/PactAtlas.shortcuts.length)+1;
  a.m_6375_(railX,railY,0);
  if(a.tab!=3||a.choice!=null||!a.trail.isEmpty())throw new AssertionError("Rail should switch directly from an open function");
  a.navigate(1);a.navigate(8);a.pick(PactIndex.entry(8,"khue an #","Nghề ẩn"));
  a.secretSelected=3;
  a.m_7933_(256,0,0);
  if(a.tab!=8||a.choice!=null||a.secretSelected!=-1||!a.trail.isEmpty())
   throw new AssertionError("First Esc returns directly to current tab");
  a.m_7933_(256,0,0);
  if(a.tab!=8||!a.trail.isEmpty())throw new AssertionError("Second Esc must not reopen history");
  a.select(8);a.geometry(320,240);a.pick(PactIndex.entry(8,"khue an #","Nghề ẩn"));
  a.m_6375_(a.left+a.width-31,a.top+8,0);
  if(a.tab!=0||a.choice!=null)throw new AssertionError("Home must be available even on narrow screens");
  System.out.println("ATLAS NAVIGATION PASS");
 }
 static void checkAtlasHover(){
  for(int width:new int[]{320,854}){
   var g=new HudCheck(width,340);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   var mission=PactIndex.entry(3,"khue nv 5","Mạch đồng ×18");
   for(var e:new PactIndex.Entry[]{mission,PactIndex.entry(31,"khue mua 0 #","Bánh mì ×8 • 18 xu")}){
    a.select(e.tab());a.shownRows.clear();a.shownRows.add(e);PactWire.profile=new String[0];
    g.text.clear();a.paint(p,-1,-1);
    if(g.text.stream().anyMatch(v->v.contains("Đào quặng")||v.contains("Nhận qua thư")))throw new AssertionError("Details drawn before hovering");
    g.text.clear();g.profilePanel=g.detailPanel=0;
    a.paint(p,a.left+9,a.top+45);
    if(a.choice!=null||!a.pending.isEmpty()||g.profilePanel!=0||g.detailPanel!=(width>=600?1:0))
     throw new AssertionError("Hover must preview without selecting");
    String captions=String.join(" ",g.text);
    if(!(e.tab()==3?captions.contains("Đào quặng")&&captions.contains("600 xu"):captions.contains("18 xu")&&captions.contains("Nhận qua thư")))
     throw new AssertionError("Missing real quest/shop model: "+captions);
    g.text.clear();g.profilePanel=g.detailPanel=0;a.paint(p,-1,-1);
    if(g.detailPanel!=0||g.profilePanel!=(width>=600?1:0))throw new AssertionError("Profile returns after hover");
   }
  }
  System.out.println("ATLAS HOVER DETAILS PASS");
 }
 static void checkAtlasSpacing(){
  for(int width:new int[]{240,320,600,854}){
   var g=new HudCheck(width,340);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   a.select(0);a.paint(p,-1,-1);
   if(a.shownRows.size()!=11||g.text.contains("Theo dõi tiến độ nhiệm vụ"))throw new AssertionError("Cluttered home");
   if(!a.shownRows.stream().anyMatch(row->row.cmd().equals(PactMenuHub.ENTRY))||PactHudKeys.legacyKey(86)!=-1||PactHudKeys.legacyKey(71)!=71)throw new AssertionError("M-only Mây Đào entry");
   if(a.hit(a.left+10,a.top+46)!=0||a.hit(a.left+10,a.top+68)!=-1)
    throw new AssertionError("Card gaps must not accept a click");
   a.pick(a.shownRows.stream().filter(e->e.label().equals("Tất cả")).findFirst().orElseThrow());
   var expected=PactIndex.all.stream().filter(e->e.tab()==0).map(PactIndex.Entry::cmd).collect(java.util.stream.Collectors.toSet());
   var directory=a.shownRows.stream().map(PactIndex.Entry::cmd).collect(java.util.stream.Collectors.toSet());
   expected.add("@feature0");expected.add("khue vuondao 3");
   if(!directory.equals(expected))throw new AssertionError("Missing entries in directory");
   a.pick(a.shownRows.get(0));
   if(a.featureGroup!=0||a.shownRows.size()!=12)throw new AssertionError("feature catalog");
   for(int i=1;i<=12;i++){
    a.group(i);a.paint(p,-1,-1);
    if(a.shownRows.isEmpty()||a.shownRows.stream().anyMatch(v->PactFeature.id(v.cmd())==15))throw new AssertionError("group "+i);
   }
   a.awaiting=17;a.deadline=Long.MAX_VALUE;PactWire.receive("&16|old");a.acceptFeature();
   if(a.awaiting!=17)throw new AssertionError("stale result");
   PactWire.receive("&17|Chưa đủ điều kiện");a.paint(p,-1,-1);
   if(a.awaiting!=0||!g.text.contains("Chưa đủ điều kiện")||g.text.stream().anyMatch(t->t.contains("trigger i2")||t.contains("Chuyển sinh")))throw new AssertionError("inline feedback "+a.result);
   a.escape();a.escape();
   a.m_7933_(256,0,0);if(a.shownRows.size()!=11||a.tab!=0)throw new AssertionError("Esc from Tất cả must go home");
  }
  System.out.println("ATLAS SPACING PASS");
 }
 static void checkShopMenu(){
  for(int width:new int[]{240,480,854}){
   var g=new HudCheck(width,290);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   a.select(0);
   for(String action:new String[]{"@directory","@30","@42","khue mua 89 #"}){
    a.paint(p,-1,-1);
    a.pick(a.shownRows.stream().filter(e->e.cmd().equals(action)).findFirst().orElseThrow());
   }
   a.value="20";a.submit();a.paint(p,-1,-1);
   if(a.tab!=42||!a.pending.equals("khue mua 89 20")||PactStore.total(89,20)!=504||
     g.text.stream().noneMatch(t->t.contains("504 xu")))throw new AssertionError("New item cart "+width);
  }
  System.out.println("ATLAS SHOP 90 MENU PASS");
 }
 static void checkAttendanceButton(){
  for(int width:new int[]{240,320,640,854})for(int height:new int[]{170,240,340}){
   var g=new HudCheck(width,height);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   PactWire.profile=new String[24];java.util.Arrays.fill(PactWire.profile,"");
   a.select(38);
   PactWire.profile[23]="1,1,1,1,0,0,0,0,0,1,20810,2,1,1,0";
   PactWire.updated=System.nanoTime();a.paint(p,1,1);
   int x=a.left+8,col=(a.width-16)/6,y=a.top+41,b=a.top+a.height;
   if(!a.calendarAction(x+col+5,y,a.days()).equals("khue diemdanh 20810")||
      !a.calendarAction(x+5,y,a.days()).isEmpty()||
      !a.calendarAction(x+2*col-1,y,a.days()).isEmpty()||
      !a.calendarAction(x+5,b-66,a.days()).isEmpty())throw new AssertionError("Only today's visible cell must claim");
   for(int goal:new int[]{3,7,15})
    if(!g.text.contains("Mốc "+goal+" ngày")&&!g.text.contains(goal+" ngày"))
     throw new AssertionError("Milestone "+goal+" not visible at "+width+"×"+height+" "+g.text);
   PactWire.profile[23]="2,2,2,1,0,0,0,0,0,2,20810,2,0,3,0";
   a.paint(p,1,1);
   if(!a.calendarAction(x+col+5,y,a.days()).isEmpty()||g.image.getRGB(x+2*col-5,a.top+37)!=PactOverlay.ice)
    throw new AssertionError("Confirmed cell needs a visible check and no repeat action");
  }
  if(PactAttendance.bonus(3)!=300||PactAttendance.bonus(7)!=700||PactAttendance.bonus(15)!=1500)
   throw new AssertionError("Do not change milestone rewards");
  var bridge=PactAttendance.advanceMarks(1,1,0,false,true);
  if(bridge[0]!=5||bridge[1]!=2)throw new AssertionError("A pass is not a recorded click");
  var reset=PactAttendance.advanceMarks(29,3,4,false,true);
  if(reset[0]!=1||reset[1]!=0)throw new AssertionError("Cycle rollover across a pass");
  PactWire.profile=new String[0];
  System.out.println("ATTENDANCE GRID PASS");
 }
 static void checkOrbitSkip(){
  for(int width:new int[]{240,320,640}){
   var g=new HudCheck(width,240);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);var p=new PactOverlay(g,f);
   PactWire.profile=new String[25];java.util.Arrays.fill(PactWire.profile,"");
   PactWire.profile[24]="1700000000,1700000005,1,9,0,0,0,";
   PactWire.updated=System.nanoTime();a.select(29);a.paint(p,1,1);
   if(!g.text.contains("Bỏ qua [Space]"))throw new AssertionError("missing skip button");
   a.m_6375_(a.left+a.width-31,a.top+a.height-13,0);
   if(a.skippedEnd!=1700000005)throw new AssertionError("click failed to skip");
   g.text.clear();a.paint(p,1,1);
   if(!g.text.contains("Đã bỏ hoạt ảnh • Đang chờ kết quả"))throw new AssertionError("skip must wait for server result");
   PactWire.profile[24]="1700000005,1700000005,0,9,1700000009,5,1,Kiếm mẫu";
   PactWire.updated=System.nanoTime();g.text.clear();a.paint(p,1,1);
   if(!g.text.contains("Kiếm mẫu")||g.text.contains("Bỏ qua [Space]"))throw new AssertionError("no static reveal after skip");
   PactWire.profile[24]="1700000010,1700000015,5,9,0,0,0,";
   PactWire.updated=System.nanoTime();g.text.clear();a.paint(p,1,1);
   if(!g.text.contains("Bỏ qua [Space]"))throw new AssertionError("next spin began already skipped");
   a.m_7933_(32,0,0);
   if(a.skippedEnd!=1700000015)throw new AssertionError("Space failed to skip");
  }
  PactWire.profile=new String[0];
  System.out.println("ORBIT SKIP PASS");
 }
 static void checkAllWheelOdds(){
  var g=new HudCheck(420,300);
  // Explicitly emulate a wide font; rare rates may not fit in 27 pixels.
  var f=new Font(){public int m_92895_(String s){
   return s.matches("[0-9]+([.][0-9]+)?%")?s.length()*9:g.ctx.getFontMetrics().stringWidth(s);
  }};
  var a=new PactAtlas(null);var p=new PactOverlay(g,f);
  PactWire.profile=new String[25];java.util.Arrays.fill(PactWire.profile,"");
  for(int t:new int[]{0,1,4,5,6,7,8,9}){
   int now=1700000000;
   for(int i=0;t>=6&&t<=8&&PactOrbit.event(now)!=t&&i<500;i++)now+=900;
   PactWire.profile[24]=now+",0,0,"+t+",0,0,0,";
   PactWire.updated=System.nanoTime();
   a.select(29);
   String id="@wheel"+t;
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals(id)).findFirst().orElseThrow());
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals("@odds36")).findFirst().orElseThrow());
   g.text.clear();a.paint(p,0,0);
   int lines=(int)g.text.stream().filter(l->l.matches("[0-9]+([.][0-9]+)?%")).count();
   if(lines!=PactOrbit.odds(t).length||
      g.text.stream().anyMatch(l->l.matches("B[0-9]+ .*")))throw new AssertionError("odds rows "+t+" count="+lines);
  }
  PactWire.profile=new String[0];
  System.out.println("ALL WHEEL ODDS PASS");
 }
 static void checkSkillBindingPage(){
  var a=new PactAtlas(null);a.select(1);a.geometry(854,340);
  a.live.add(PactIndex.entry(1,"khue bindslot 1","Bóng Tối"));
  a.live.add(PactIndex.entry(1,"khue bindslot 5","Tuyệt chiêu"));
  a.live.add(PactIndex.entry(1,"khue bindskill 1","Bóng Tối • 3/3"));
  a.live.add(PactIndex.entry(1,"khue hoc 5","Ảnh Bộ nội tại"));
  a.filter();
  if(!a.shownRows.get(0).cmd().equals("@bindOpen")||!a.shownRows.get(1).cmd().equals(PactTreeScreen.ENTRY))throw new AssertionError("binding and passive tree are separate");
  a.pick(a.shownRows.get(0));
  if(a.shownRows.stream().noneMatch(x->x.cmd().equals("@infoBind0")&&x.label().contains("Bóng Tối")))throw new AssertionError("server slot assignment visible");
  if(a.shownRows.stream().anyMatch(x->x.cmd().startsWith("khue hoc")))throw new AssertionError("learning rows excluded from binding");
  a.pick(a.shownRows.stream().filter(x->x.cmd().equals("@bindSkill1")).findFirst().orElseThrow());
  if(a.shownRows.stream().filter(x->x.cmd().startsWith("@bindTo")).count()!=4)throw new AssertionError("only four assignable slots");
  a.back();
  if(a.bindingChoice!=0||!a.bindingSkills)throw new AssertionError("back to learned skills");
  a.escape();
  if(a.bindingSkills||a.tab!=1)throw new AssertionError("Esc returns to skill home");
  System.out.println("SKILL BINDING SCREEN PASS");
 }
 static void checkSkillDetails(){
  var a=new PactAtlas(null);a.select(1);
  long now=System.nanoTime();a.refreshAt=now+5_000_000_000L;
  PactWire.book="1\nSát thủ  Lv26   SP 1\njobskill 2\tÁm kích • Khóa Lv58\njobmeta 2\t12|0|Cần Lv58\nskillinfo 2\tÁm kích\tẢnh vệ • Bậc 0/3\tTăng sát thương khi ẩn thân\tMana: 12\tHồi chiêu: 7 giây";
  a.update();
  for(int w:new int[]{320,854}){
   var g=new HudCheck(w,300);
   var f=new Font(){public int m_92895_(String x){return g.ctx.getFontMetrics().stringWidth(x);}};
   var p=new PactOverlay(g,f);a.geometry(w,300);
   var e=a.shownRows.stream().filter(x->x.cmd().equals("khue jobskill 2")).findFirst().orElseThrow();
   if(w<600)a.pick(e);
   if(w>=600)a.rightSidebar(p,0,0,e);else a.paint(p,0,0);
   if(g.text.stream().noneMatch(x->x.equals("Ám kích"))||
      g.text.stream().noneMatch(x->x.contains("Mana: 12"))||
      g.text.stream().anyMatch(x->x.contains("Học rồi gán")))
    throw new AssertionError("meaningful skill info on width "+w+": "+g.text);
   if(w<600)a.back();g.ctx.dispose();
  }
  var narrow=new HudCheck(320,240);
  var font=new Font(){public int m_92895_(String x){return narrow.ctx.getFontMetrics().stringWidth(x);}};
  a.select(3);a.geometry(320,240);a.pick(PactIndex.entry(3,"@infoSaga1","Mục tiêu • 12/20 • Thưởng 420 xu"));
  a.paint(new PactOverlay(narrow,font),0,0);
  if(!narrow.text.contains("12/20")||!narrow.text.contains("Thưởng 420 xu"))throw new AssertionError("Read-only detail opens without backend action");
  a.escape();if(a.readingDetail!=null||a.tab!=3)throw new AssertionError("Read-only detail returns to the same tab");
  narrow.ctx.dispose();
  System.out.println("SKILL DETAILS WIDE/NARROW PASS");
 }
 public static void main(String[] args)throws Exception{
  for(int sw:new int[]{240,320,480,640})for(int tab=0;tab<=16;tab++){
   var h=new PactHarborScreen();var g=new HudCheck(sw,sw==240?160:240);
   var font=new Font(){public int m_92895_(String t){return g.ctx.getFontMetrics().stringWidth(t);}};
   StringBuilder packet=new StringBuilder("17\n"+tab+"\nXuân • 35 ngọc\nKhông đủ nguyên liệu");
   for(int i=0;i<(tab==0?8:14);i++)packet.append("\nĐảo thiên không\tĐến quầy "+i);
   h.load(packet.toString());var seen=new java.util.HashSet<Integer>();
   do{
    h.paint(new PactOverlay(g,font),0,0);
    for(var hit:h.hits)if(hit.slot()>=0&&hit.slot()<97&&!seen.add(hit.slot()))throw new AssertionError("duplicate card");
   }while(++h.page<h.pages);
   if(seen.size()!=(tab==0?8:14))throw new AssertionError("lost card");
  }
  System.out.println("HARBOR UI PASS");
  checkCompactCombatHud();WeaponHudCheck.run();
  checkRightPanel();
  checkSkillBindingPage();
  checkSkillDetails();
  checkCharacterSummary();
  checkAtlasFriendlyCopy();
  checkAtlasNavigation();
  checkAtlasHover();
  checkAtlasSpacing();
  AtlasShopCheck.run();
  checkShopMenu();
  checkAttendanceButton();
  checkOrbitSkip();
  checkAllWheelOdds();
  if(PactIndex.recipes.size()!=48)throw new AssertionError("recipes");
  for(int i=0;i<5;i++){
   PactWire.receive("%"+i+"1Thưởng");
   if(PactWire.palette!=i||!PactWire.rare||!PactWire.prize.equals("Thưởng"))throw new AssertionError("palette");
  }
  PactWire.reveal=0;
  PactWire.receive("@atlas11");if(PactWire.openTab!=11)throw new AssertionError("pet tab");
  if(new java.util.HashSet<>(java.util.List.of(PactGlyph.glyphs)).size()!=PactGlyph.glyphs.length)throw new AssertionError("glyphs");
  for(int w:new int[]{240,320,480,640})for(int h:new int[]{170,180,200,210,240,290}){
   var g=new HudCheck(w,h);
   Font font=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   String[] f="850/1000|88|Thánh Kỵ Sĩ|Trọng Kích|0|Lướt Gió|3|Kiếm Khí|8|Hộ Vệ|12|Vạn Kiếm Quy|45|Hộ tống thương nhân 1/3 · 420s|Ma Vương Thành ◆3 52s|45|↑★Minh · Thánh Kỵ Sĩ|100|↗Nam · Viêm Đế|68|←Linh · Đại Thánh Sứ|82|↓Huy · Ảnh Vương|-12|→Sương · Thần Tiễn|95".split("[|]");
   PactWire.profile=new String[0];new PactOverlay(g,font).draw(f);
   int[] boss=PactLayout.safeBounds[2];int expected=19;
   if(boss[3]>16){String[] lines=PactOverlay.bossLines(f[14],boss[2]-8,boss[2]-35,font::m_92895_);if(!lines[1].isEmpty())expected++;}
   if(g.count!=expected)throw new AssertionError("HUD lines "+g.count+" expected "+expected);
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
   ImageIO.write(g.image,"png",new File(args[0]+w+"-"+h+".png"));System.out.println("HUD "+w+" OK");
   PactWire.receive("!Hạng E • Kiếm sĩ Lv4\n337 Tinh sa • 50 xu\nGiá 10\nTốc độ\n\n-1\n\nThể lực\n\n\n\n337\n1\n10\n\nE\n5\n12");
   new PactOverlay(g,font).draw(f);
   var a=new PactAtlas(null);
   var pen=new PactOverlay(g,font);
   for(int i=0;i<PactIndex.tabs.length;i++){a.select(i);a.paint(pen,14,52);if(i!=23&&i!=24&&i!=PactMenuHub.TAB&&a.shownRows.isEmpty())throw new AssertionError(i);}
   a.select(38);PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,24);PactWire.profile[23]="15,30,60,2,1,1,0,1,0";a.paint(pen,72,82);
   if(w==480&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"-calendar.png"));
   PactWire.receive("!Kiếm sĩ Lv4 • HP 20/20 • MP 82\n337 Tinh sa • 85 ★ • 50 xu • Thư 2\nGiá 15 • 20s • Mảnh 3 • Tầng 7\nTốc độ II\n35s • Hầm 2/5 • 4 quái\n77\n42 20\nThể lực 100 • Nộ 20\nThư trống\nDẫn đầu • Nam\nKiếm\n337\n1");
   a.select(0);a.paint(pen,14,52);
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
   ImageIO.write(g.image,"png",new File(args[0]+"menu"+w+"-"+h+".png"));
   var tested=new java.util.HashSet<String>();
   for(var e:PactIndex.all)if(PactIndex.recipes.containsKey(e.cmd())||PactInspect.prizeType(e.cmd())>=0){
    a.select(e.tab());a.pick(e);
    if(!e.cmd().equals(a.pending))throw new AssertionError("confirmation "+e.cmd());
    a.paint(pen,5,5);tested.add(e.cmd());
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
    if(e.cmd().equals("hoi vbopen2")&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"odds"+w+".png"));
    a.back();
   }
   int at=1700000000;at-=(at+25200)%21600;at+=7200;
   PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,25);
   PactWire.profile[14]="Vé thường 2|Vé cao 6";
   PactWire.profile[24]=at+",0,0,0,0,0,0,";
   a.select(29);a.paint(pen,5,5);
   if(w==480&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"-orbit.png"));
   for(var group:new java.util.ArrayList<>(a.shownRows))if(group.cmd().startsWith("@wheel")){
    a.pick(group);
    var odds=a.shownRows.stream().filter(e->e.cmd().equals("@odds36")).findFirst()
      .orElseThrow(()->new AssertionError("no separate odds entry "+group.cmd()));
    var oldPage=a.page;
    a.pick(odds);
    g.text.clear();a.paint(pen,5,5);
    if(!g.text.contains("Tỷ lệ mỗi lượt • độc lập")||a.choice!=null||!a.pending.isEmpty()||
       g.text.stream().anyMatch(s->s.matches("B[0-9]+ .*")))throw new AssertionError("odds page "+group.cmd());
    a.back();
    if(a.page!=oldPage||a.shownRows.stream().noneMatch(e->e.cmd().equals("@odds36")))throw new AssertionError("back from odds");
    for(var e:new java.util.ArrayList<>(a.shownRows))if(e.cmd().startsWith("khue quay ")){
     a.pick(e);
     if(!e.cmd().equals(a.pending))throw new AssertionError("orbit confirmation");
     g.text.clear();a.paint(pen,5,5);
     if(g.text.stream().anyMatch(s->s.startsWith("Tỷ lệ mỗi lượt")))throw new AssertionError("odds shown when confirming a spin");
     tested.add(e.cmd());a.back();
    }
    a.back();
   }
   if(tested.size()!=87)throw new AssertionError(tested);
   for(int j=-1;j<6;j++){
    PactWire.profile[24]=at+","+(at+3)+","+(j<0?5:0)+",4,"+(at+3)+","+Math.max(0,j)+",0,Kiếm B12";
    a.paint(pen,5,5);
    if(w==480&&h==290&&j==5)ImageIO.write(g.image,"png",new File(args[0]+"-reveal.png"));
   }
   a.select(31);
   a.pick(a.shownRows.get(0));a.value="20";a.submit();
   if(!a.pending.equals("khue mua 0 20")||PactStore.total(0,20)!=324)throw new AssertionError("cart");
   a.paint(pen,2,2);a.back();
   a.select(22);
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals("trigger i2 set 51")).findFirst().orElseThrow());
   if(!a.quote.equals("42 20"))throw new AssertionError("quote");
   PactWire.profile[6]="42 25";a.submit();if(a.error.isEmpty())throw new AssertionError("price changed");
   PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,23);PactWire.profile[18]="";PactWire.profile[22]="334";a.select(36);
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals("khue tinh33 3")).findFirst().orElseThrow());
   PactWire.profile[22]="335";a.submit();if(a.error.isEmpty())throw new AssertionError("item changed");
   a.select(7);int seq=PactWire.request;
   PactWire.receive(seq+":7\nKho\nruong\tXem rương");
   PactWire.receive((seq-1)+":7\nCũ\nkho\tKho");a.update();
   if(a.live.size()!=1||!a.status.equals("Kho")||a.shownRows.stream().filter(e->e.cmd().equals("khue ruong")).count()!=1)throw new AssertionError("response");
   a.select(0);a.query="vi";a.filter();
   if(a.shownRows.stream().map(PactIndex.Entry::cmd).distinct().count()!=a.shownRows.size())throw new AssertionError("duplicate");
   a.query="trao bang";a.filter();if(a.shownRows.isEmpty())throw new AssertionError("search");
   a.pick(a.shownRows.get(0));a.value="Minh";a.submit();if(!a.pending.equals("khue bang trao Minh"))throw new AssertionError(a.pending);a.paint(pen,14,52);
   a.back();a.select(1);PactWire.book="1\nKiếm • 20 SP\nhoc 1\tKiếm khí\nhoc 6\tBăng\nhoc 11\tLửa";a.paint(pen,14,52);if(a.live.size()!=3)throw new AssertionError("book");
   a.select(17);if(!a.status.isEmpty())throw new AssertionError("stale");
   for(var e:PactIndex.all)if(e.cmd().endsWith(" #")&&!e.cmd().endsWith("# #")){
    if(PactIndex.resolve(e.cmd(),"1")==null||PactIndex.resolve(e.cmd(),"9999999999")!=null)throw new AssertionError(e.cmd());
   }
   for(var cmd:new String[]{"khue rut kho #","khue rut tui #","khue rut ruong #","khue rut thu #","khue bang gop #","khue menu #"})
    if(PactIndex.resolve(cmd,"0")!=null)throw new AssertionError(cmd);
   if(PactIndex.resolve("khue raid # #","99 9")!=null||PactIndex.resolve("khue bang gop #","501")!=null)throw new AssertionError("invalid");
   if(PactIndex.resolve("khue raid # #","1 4")==null||PactIndex.resolve("khue gui ?","/stop")!=null)throw new AssertionError("args");
  }
  PactLayout.arrange(640,340,4);PactLayout.move(0,350,327,640,340);PactLayout.arrange(480,240,4);
  if(PactLayout.bounds[0][0]!=220||PactLayout.bounds[0][1]!=227)throw new AssertionError("resize");
  System.out.println("HUD300 PASS");
 }
}

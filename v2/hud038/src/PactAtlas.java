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
 static String versionTitle(){
  return "ISEKAI "+net.minecraftforge.fml.ModList.get().getModContainerById("isekai").map(c->c.getModInfo().getVersion().toString()).orElse("0.3.29");
 }
 static final int ink=0xff0a182a,edge=0xff45627a,glow=0xff203b54;
 static final String[] widths={"230","290","350"};
 final List<Entry> live=new ArrayList<>(),shownRows=new ArrayList<>();
 final Map<Integer,PactSkillInfo.Detail> skillInfo=new HashMap<>();
 static final String RESET_JOB="@resetJob26";
 record JobMeta(int kit,int rank,String action){
  int max(){return maxJobRank(kit);}
  String badge(){return rank>=max()?"MAX":action.startsWith("Cần Lv")?action.substring(4):rank>0?rank+"/"+max():"Chưa học";}
  boolean canUpgrade(){return rank<max()&&(action.startsWith("Học")||action.startsWith("Nâng"));}
 }
 static int maxJobRank(int kit){return PactShadowCatalog.MAX;}
 int resetKit(){return jobMeta.values().stream().mapToInt(JobMeta::kit).findFirst().orElse(-1);}
 boolean canResetJob(){return resetKit()>=0&&resetKit()<32;}
 boolean resetJobChoice(){return choice!=null&&RESET_JOB.equals(choice.cmd());}
 final Map<Integer,JobMeta> jobMeta=new HashMap<>();
 boolean jobChoice(){return choice!=null&&choice.cmd().startsWith("khue jobskill ");}
 PactSkillQuote.Offer selectedSkillQuote;
 PactSkillQuote.Offer liveSkillQuote(int id){
  var detail=skillInfo.get(id);var meta=jobMeta.get(id);
  var quote=detail==null?null:PactSkillQuote.find(detail.lines());
  return quote==null||meta==null||quote.data().slot()!=id||quote.data().kit()!=meta.kit()||quote.data().rank()!=meta.rank()?null:quote;
 }
 boolean skillReady(int id){return PactWire.skillPurchase.canSubmit(selectedSkillQuote,liveSkillQuote(id));}


 int skillScroll,skillScrollMax;
 Entry readingDetail;
 int screenW,screenH,rail,detail,cursor=-1;
 static final int ROW_STEP=32, CARD_HEIGHT=24, GRID_TOP=45, COLUMN_GAP=7;
 private static final String DIRECTORY="@directory";
 private static final int[] HOME={38,3,8,1,16,18,20};
 int carry=-1,downX,downY;float spin;boolean directory;
 int featureGroup=-1,awaiting,travelSerial;
 long travelUntil;
 long deadline;
 String result="";
 String towerTitle="",towerResult="";
 final PactMenuFlow menuFlow=new PactMenuFlow();
 boolean showingResult(){return !towerTitle.isEmpty()||!menuFlow.title().isEmpty();}
 int towerWaiting,towerOffset,towerLineCount,towerGroup;
 boolean towerPreview;
 boolean towerLanding(){return tab==20&&featureGroup<0;}
 boolean towerGroups(){return towerLanding()&&width>=188&&height>=156;}
 int gearGroup;
 boolean gearGroups(){return tab==16&&query.isBlank()&&height>=160&&width>=180;}
 static int gearSection(Entry e){return equipmentSlot(e)>=0?0:e.cmd().startsWith("@info")?2:1;}
 void paintGearGroups(PactOverlay p,int x,int y,int w){
  String[] labels={"Đang trang bị","Quản lý đồ","Thông tin"};
  for(int i=0;i<3;i++){
   var cell=MenuFrame.group(x,y,w,3,i);int a=cell.x(),b=a+cell.w()+2;
   frame(p,a,cell.y(),cell.w(),cell.h(),gearGroup==i?glow:0xff1b273e);
   fitted(p,labels[i],a+5,y+47,b-a-12,gearGroup==i?gold:paper);
  }
 }
 int gridTop(){return gearGroups()?65:Strip33.active(this)?77:PactTowerMenu.gridTop(towerGroups());}
 void groupTower(int index){
  if(index<0||index>=PactTowerMenu.GROUPS.length)return;
  towerGroup=index;page=0;cursor=-1;filter();
 }
 void paintTowerGroups(PactOverlay p,int x,int y,int w){
  var info=PactWire.profile;
  String room=PactTowerView.summary(PactTowerView.profile(info));
  frame(p,x+6,y+40,w-12,14,0xff172d40);
  p.label(room,x+11,y+43,w-22,ice);
  for(int i=0;i<4;i++){
   var cell=MenuFrame.group(x,y,w,4,i);int a=cell.x(),b=a+cell.w()+2;
   frame(p,a,cell.y(),cell.w(),cell.h(),i==towerGroup?glow:0xff1b273e);
   p.label(PactTowerMenu.GROUPS[i],a+5,y+61,b-a-10,i==towerGroup?gold:paper);
  }
 }
 void closeTowerResult(){towerTitle="";towerResult="";towerOffset=0;towerPreview=false;menuFlow.clear();}
 void openTowerResult(String label,int id){
  if(awaiting!=0){
   error=result="Đang xử lý thao tác trước • thử lại sau";noticeUntil=System.nanoTime()+4000000000L;return;
  }
  towerTitle=label;towerResult="Đang lấy phản hồi…";towerOffset=0;
  choice=null;pending="";value="";error="";
  sendFeature(id);towerWaiting=awaiting;
  if(awaiting==0)towerResult=result;
 }
 int towerVisible(){return Math.max(1,(height-77)/17);}
 void scrollTower(int direction){
  towerOffset=PactTowerMenu.offset(towerLineCount,towerVisible(),towerOffset+direction);
 }
 void paintTower(PactOverlay p,int x,int y,int w,int b){
  frame(p,x+8,y+24,w-16,20,glow);
  p.label(towerTitle.isEmpty()?menuFlow.title():towerTitle,x+14,y+30,w-28,gold);
  String feedback=towerPreview?PactTowerView.detail(PactTowerView.profile(PactWire.profile)):towerTitle.isEmpty()?String.join("\n",menuFlow.lines(System.nanoTime())):towerResult;
  var lines=PactTowerMenu.wrap(feedback,w-28,p.font::m_92895_);
  towerLineCount=lines.size();
  int visible=towerVisible();
  towerOffset=PactTowerMenu.offset(lines.size(),visible,towerOffset);
  for(int i=towerOffset;i<Math.min(lines.size(),towerOffset+visible);i++){
   int yy=y+49+(i-towerOffset)*17;
   if((i&1)==0)p.rect(x+8,yy-2,w-16,15,glow);
   p.label(lines.get(i),x+14,yy,w-28,paper);
  }
  frame(p,x+8,b-24,w-16,17,glow);
  p.label("‹ Quay lại",x+14,b-20,80,gold);
  if(lines.size()>visible)p.label((towerOffset+1)+"–"+Math.min(lines.size(),towerOffset+visible)+"/"+lines.size()+"  •  Cuộn",x+w-105,b-20,92,ice);
 }
 void group(int n){
  if(featureGroup<0)navigate(17);
  featureGroup=n;choice=null;pending="";page=0;cursor=-1;query="";filter();
 }
 void acceptFeature(){
  if(awaiting==0)return;
  String reply=PactWire.featureReply;
  if(reply!=null&&reply.startsWith(awaiting+"|")){
   result=reply.substring(reply.indexOf('|')+1);PactWire.featureReply=null;
  }else if(System.nanoTime()>deadline)result="Chưa nhận phản hồi • kiểm tra lại";
  else return;
  if(towerWaiting==awaiting){
   if(!towerTitle.isEmpty())towerResult=result;
   towerWaiting=0;result="";
  }
  awaiting=0;noticeUntil=System.nanoTime()+5000000000L;refreshAt=0;
 }
 void sendFeature(int id){
  if(awaiting!=0)return;
  if(PactWire.channel==null||Minecraft.m_91087_().m_91403_()==null){
   result="Chưa kết nối máy chủ";noticeUntil=System.nanoTime()+4000000000L;return;
  }
  PactWire.featureReply=null;
  awaiting=PactWire.featureSerial=PactWire.featureSerial==Integer.MAX_VALUE?1:PactWire.featureSerial+1;
  result="Đang xử lý…";deadline=noticeUntil=System.nanoTime()+7000000000L;
  PactWire.channel.sendToServer(new PactWire.Feature(id,awaiting));
 }
 long refreshAt;
 String[] profileSeen;
 String quote="",selectedShopToken="";
 record Location(int tab,int page,String query,boolean directory,int featureGroup,int gearGroup,int towerGroup,int sort,boolean reverse,int railOffset,Entry focus,boolean invalid){}
 record SavedView(Location location,List<Location> trail){}
 static final AtlasSessionMemory<SavedView> sessionView=new AtlasSessionMemory<>();
 final Deque<Location> trail=new ArrayDeque<>();
 Location pendingRestore;
 boolean restoreBookReady;
 Location location(){
  if(pendingRestore!=null)return pendingRestore;
  int selected=cursor>=0?cursor:tab!=0&&capacity>0&&firstCount>0?startIndex():-1;
  Entry focus=selected>=0&&selected<shownRows.size()?shownRows.get(selected):null;
  return new Location(tab,page,query,directory,featureGroup,gearGroup,towerGroup,sort32,reverse32,railOffset,focus,selectionInvalidated);
 }
 static void forgetView(){sessionView.clear();}
 void restoreLocation(Location loc){
  select(loc.tab());query=loc.query();directory=loc.directory();featureGroup=loc.featureGroup();
  gearGroup=loc.gearGroup();towerGroup=loc.towerGroup();sort32=loc.sort();reverse32=loc.reverse();railOffset=loc.railOffset();
  filter();pendingRestore=loc;restoreBookReady=false;selectionInvalidated=true;
  restoreViewRows();
 }
 void restoreViewRows(){
  var loc=pendingRestore;
  if(loc==null||capacity<=0||firstCount<=0)return;
  page=clamp(loc.page(),last());
  cursor=uniqueEntry(shownRows,loc.focus());
  if(cursor>=0)page=pageFor(cursor,firstCount,capacity);
  selectionInvalidated=loc.invalid()||!restoreBookReady||(loc.focus()!=null&&cursor<0)||page!=loc.page()&&cursor<0;
  if(restoreBookReady)pendingRestore=null;
 }
 static int lastTab,lastPage;final int[] bookmarks33=new int[45];
 static final int[] shortcuts={0,8,1,16,3,2,4,19,20,5,30,22,44,11,18};
 void switchTab(int dest){trail.clear();select(dest);}
 void navigate(int dest){
  if(trail.size()>=24)trail.removeLast();
  trail.push(location());select(dest);
 }
 void refresh(){
  int seq=PactWire.next();
  var c=Minecraft.m_91087_().m_91403_();
  if(c!=null)PactWire.requestAtlas(tab,seq);
  refreshAt=System.nanoTime()+5000000000L;
 }
 static String price(){
  var s=PactWire.profile;
  return s.length>6?s[6]:"";
 }
 static boolean pinnable(Entry e){
  return all.contains(e)||e.cmd().matches("khue (hoc|gan|bo|raid|choi|san|hieu|linh) [0-9]+( [0-9]+)?");
 }
 static String stored(Entry e){return all.contains(e)?e.cmd():e.cmd()+"~"+e.tab()+"~"+e.label().replace(";","").replace("~","");}
 static String keyOf(String row){return row.startsWith("khue ")&&row.matches("khue [a-z]+ [0-9 ]+~.*")?row.split("~",2)[0]:row;}
 static Set<String> pins(){var ids=new HashSet<String>();for(var row:saved("favorites"))ids.add(keyOf(row));return ids;}
 void rememberPage(){
  lastTab=tab;lastPage=page;
  sessionView.put(Minecraft.m_91087_().m_91403_(),new SavedView(location(),List.copyOf(trail)));
 }

 int tab,page,cols,capacity,left,top,width,height,cw,drag=-1,ox,oy;
 final Set<String> pinned=pins();
 String query="",status="",value="",pending="",error="";
 Entry choice;
 int gearSlot=-1,gearScroll,gearMaxScroll;
 record GearLayout(String[] source,int pixelWidth,int slot,net.minecraft.client.gui.Font font,String localKey,List<String> rows,List<Integer> rowColors,int titleRows){}
 GearLayout gearLayout;
 long noticeUntil;
 int lastMouseX=Integer.MIN_VALUE,lastMouseY=Integer.MIN_VALUE;
 boolean moving;
 int previewSkillX,previewSkillW;
 boolean bindingSkills;int bindingChoice;
 PactAtlas(Component title){super(title);}
 int openingKey=-1;
 static void openFromKey(Minecraft mc,int tab,net.minecraft.client.KeyMapping key){
  // Screen installation releases vanilla key mappings. Sample first.
  int code=key.m_90857_()?key.getKey().m_84873_():-1;
  var prior=tab==0&&mc.f_91080_==null?sessionView.get(mc.m_91403_()):null;
  if(prior!=null){
   PactAtlas a=new PactAtlas(Component.m_237113_("Tinh bàn Khế Ước"));mc.m_91152_(a);
   a.restoreLocation(prior.location());a.trail.addAll(prior.trail());
  }else open(mc,tab);
  if(mc.f_91080_ instanceof PactAtlas a&&code>=32&&code<=348)a.openingKey=code;
 }
 static void open(Minecraft mc,int tab){
  if(mc.f_91080_ instanceof PactAtlas current){
   if(current.tab==tab||current.awaiting!=0||current.choice!=null||current.readingDetail!=null||current.gearSlot>=0||current.showingResult())return;
   current.navigate(tab);return;
  }
  PactAtlas a=new PactAtlas(Component.m_237113_("Tinh bàn Khế Ước"));mc.m_91152_(a);a.select(tab);
 }
 public boolean m_7043_(){return false;}
 void select(int n){
  if(tab>=0&&tab<45&&query.isBlank()&&!directory&&featureGroup<0&&!bindingSkills&&sort32==0)bookmarks33[tab]=page;
  pendingRestore=null;restoreBookReady=false;sort32=0;reverse32=false;
  carry=-1;bindingSkills=false;bindingChoice=0;skillInfo.clear();jobMeta.clear();skillScroll=skillScrollMax=0;readingDetail=null;
  closeGear();closeTowerResult();gearGroup=0;towerGroup=0;featureGroup=-1;if(awaiting==0)result="";
  directory=false;wheel=-1;oddsView=-1;secretSelected=-1;secretOffset=0;cursor=-1;quote="";status="";tab=n;page=0;query="";live.clear();choice=null;pending="";value="";error="";
  filter();if(n>0&&n<45&&n!=16&&capacity>0)page=Math.min(last(),bookmarks33[n]);refresh();
 }
 void update(){
  String learned=PactWire.skillPurchase.takeResult();
  if(!learned.isEmpty()){
   if(jobChoice()&&selectedSkillQuote!=null&&selectedSkillQuote.token()==PactWire.skillPurchase.completedToken()){choice=null;pending="";selectedSkillQuote=null;}
   result=learned;noticeUntil=System.nanoTime()+8_000_000_000L;refreshAt=0;
  }
  acceptFeature();
  if(towerLanding()&&HudLink.current!=null){
   var f=HudLink.current;int marker=Objects.hash(f.floor(),f.phase(),f.job(),f.group().waiting()>0,f.group().target(),f.group().replay(),f.group().rows());
   if(marker!=towerState){towerState=marker;refreshRows();}
  }
  if(PactWire.menuReply!=null){
   String receipt=PactWire.menuReply;PactWire.menuReply=null;
   if(travelSerial!=0&&travelSerial==PactWire.menuSerial){
    travelSerial=0;
    result=receipt.replaceAll("§[0-9A-FK-ORa-fk-or]","");noticeUntil=System.nanoTime()+8_000_000_000L;refreshAt=0;
   }else if(menuFlow.receipt(PactWire.menuSerial,receipt,System.nanoTime()))refreshAt=0;
  }
  if(travelSerial!=0&&System.nanoTime()>=travelUntil){
   travelSerial=0;result="Chưa xác nhận. Kiểm tra vị trí trước khi thử lại.";noticeUntil=System.nanoTime()+8_000_000_000L;
  }
  if(PactWire.reply!=null){
   if(!menuFlow.reply(PactWire.reply,System.nanoTime())){result=PactWire.reply;noticeUntil=System.nanoTime()+4000000000L;}
   PactWire.reply=null;refreshAt=0;
  }
  if(System.nanoTime()>refreshAt)refresh();

  if(profileSeen!=PactWire.profile){
   boolean had=profileSeen!=null&&profileSeen.length>27;
   profileSeen=PactWire.profile;
   if(((had||profileSeen.length>27)&&(tab==20||tab==3||tab==13||tab==11))||tab==21||tab==22||tab==16||tab==8||tab==29||tab==36||tab==37)refreshRows();
  }
  String book=PactWire.book;
  if(book==null)return;
  PactWire.book=null;
  if(!book.startsWith(tab+"\n"))return;
  String[] lines=book.split("\n");
  if(lines.length<2)return;
  status=lines[1];live.clear();skillInfo.clear();jobMeta.clear();
  for(int i=2;i<lines.length;i++){
   String[] a=lines[i].split("\t",2);
   if(tab==1&&a.length==2&&a[0].startsWith("jobmeta ")){
    int id=Pact.num(a[0].substring(8));var fields=a[1].split("[|]",3);
    if(id>=1&&id<=5&&fields.length==3){
     int kit=Pact.num(fields[0]),rank=Pact.num(fields[1]);
     if(kit>=0&&kit<32&&rank>=0&&rank<=maxJobRank(kit))jobMeta.put(id,new JobMeta(kit,rank,fields[2]));
    }
    continue;
   }
   if(tab==1&&a.length==2&&a[0].startsWith("skillinfo ")){
    int id=Pact.num(a[0].substring(10));
    var info=PactSkillInfo.decode(a[1]);
    if(id>=1&&id<=15&&info!=null)skillInfo.put(id,info);
    continue;
   }
   if(tab==2&&a.length==2&&a[0].matches("partyinfo [0-6]")){
    live.add(Math.min(Pact.num(a[0].substring(10)),live.size()),entry(tab,"@infoParty"+a[0].substring(10),a[1]));continue;
   }
   if(tab==4&&a.length==2&&a[0].equals("guildinfo")){live.add(0,entry(tab,"@infoGuild",a[1]));continue;}
   if(tab==11&&a[0].equals("menu 11")&&a.length==2){live.add(entry(tab,"@infopet",a[1]));continue;}
   if(tab==11&&a[0].equals("tinhlinh"))continue;
   if(a.length==2&&a[0].matches("[a-z]+(?: [a-zA-Z0-9_]+){0,2}"))live.add(entry(tab,"khue "+a[0],a[1]));
  }
  if(tab==1)live.sort(Comparator.comparingInt(e->e.cmd().startsWith("khue jobskill ")?0:1));
  refreshRows();if(pendingRestore!=null){restoreBookReady=true;restoreViewRows();}
 }
 static boolean quick(String cmd){
  return switch(cmd){
   case "vi","khue hoso","khue sukien","khue ruong","khue tui","khue thu","khue kho","khue bang bangdiem","sao boss","sao raid","sao do 1","sao do 2","sao pet","sao","trigger i2 set 1","trigger i2 set 44","trigger i2 set 54","trigger i2 set 60","trigger i2 set 70","trigger i2 set 80","trigger i2 set 90" -> true;
   default -> false;
  };
 }
 static List<String> saved(String key){
  var result=new ArrayList<>(Arrays.asList(prefs.getProperty(key,"").split(";")));
  result.removeIf(String::isEmpty);return result;
 }
 static void remember(String key,String cmd,boolean toggle){
  var ids=saved(key);
  if(!ids.removeIf(id->keyOf(id).equals(keyOf(cmd)))||!toggle)ids.add(0,cmd);
  prefs.setProperty(key,String.join(";",ids.subList(0,Math.min(ids.size(),24))));save();
 }
 static int section(Entry e){
  if(!e.cmd().startsWith("trigger i2 set "))return -1;
  int id=Integer.parseInt(e.cmd().substring(15));
  if(id>=201)return -1;
  if((id>=60&&id<=64)||id>=95)return 19;
  if(id>=20&&id<=23)return 20;
  if(id==1)return 21;
  return id==50||id==51?22:-1;
 }
 int wheel=-1,oddsView=-1,orbitGradePage=0,orbitPrizePage=0;
 String orbitData="";
 String[] orbitFields={};
 static String profileField(String[] profile,int index){
  return profile!=null&&index>=0&&index<profile.length&&profile[index]!=null?profile[index]:"";
 }
 static int profileActor(String[] profile){return Math.max(0,Pact.num(profileField(profile,13)));}
 static boolean orbitType(int t){return t>=0&&t<PactOrbit.names.length&&!PactOrbit.names[t].isEmpty();}
 String[] orbit(){
  var profile=PactWire.profile;
  String data=profileField(profile,24);
  if(!data.equals(orbitData)){orbitData=data;orbitFields=data.split(",",8);}
  return orbitFields;
 }
 int clock36(){var a=orbit();return a.length>=8?Math.max(0,Pact.num(a[0])):0;}
 void wheels(){
  int now=clock36(),event=now==0?0:PactOrbit.event(now);
  if(!orbitType(wheel)){wheel=-1;oddsView=-1;}
  var a=orbit();
  if(wheel>=6&&wheel<=8&&event!=wheel){wheel=-1;oddsView=-1;}
  if(wheel<0){
   for(int t:new int[]{event==0?-1:event,0,1,4,5,9}){
    if(t>=0)shownRows.add(entry(29,"@wheel"+t,(t>=6&&t<=8?"★ ":"")+PactOrbit.names[t]+" • "+PactOrbit.price(t,1)+" xu"));
   }
   shownRows.add(entry(29,PactLegacyCrates.ENTRY,PactLegacyCrates.TITLE));
   shownRows.add(entry(29,"khue nhando36","Nhận đồ • "+(a.length>=8?a[6]:"…")));
  }else{
   int t=wheel;
   shownRows.add(entry(29,"@wheel-1","‹ Đổi vòng"));
   shownRows.add(entry(29,"@odds36","Tất cả quà & tỷ lệ"));
   for(int n:new int[]{1,5,10})for(int pay=0;pay<2;pay++){
    int m=t+pay*(t<2?2:10);
    String cost=pay==1?PactOrbit.price(t,n)+" xu":n*PactOrbit.tickets(t)+(t==0?" vé thường":" vé cao");
    shownRows.add(entry(29,"khue quay "+m+" "+n+(t>=6&&t<=8?" "+PactOrbit.slot(now):""),"×"+n+" • "+cost));
   }
  }
 }
 static final int[] lights={0xffd0dde9,0xff76f6ab,0xff6fcfff,0xffcd86ff,0xffffbd52,0xffff6b92};
 boolean orbitActive(){
  var a=orbit();
  if(tab!=29||a.length<8||clock36()==0||!orbitType(Pact.num(a[3])))return false;
  int q=Pact.num(a[2]),g=Pact.num(a[5]);
  return (q==1||q==5||q==10)&&Pact.num(a[1])>0||q==0&&g>=0&&g<lights.length&&Pact.num(a[4])>clock36();
 }
 void oddsPanel(PactOverlay p){
  int t=oddsView<2?oddsView:oddsView-1;
  int x=left,y=top,b=y+height,w=width;
  int cc=PactOrbitVisual.theme(t).primary();
  var rows=PactOrbitCatalog.rows(t,orbitGradePage);
  int per=PactOrbitCatalog.pageSize(height);
  orbitPrizePage=clamp(orbitPrizePage,PactOrbitCatalog.maxPage(t,height));
  p.label(PactOrbit.names[t]+" • TẤT CẢ QUÀ ("+rows.size()+")",x+10,y+25,w-20,cc);
  String prefix=t<2?"Tỷ lệ gốc • Bảo đảm "+Luck.guarantee[t]+" lượt":
     "Bậc "+PactGearDetail.roman(PactOrbit.floor(t)+orbitGradePage)+" • "+PactOrbit.percent(PactOrbit.odds(t)[orbitGradePage])+" tổng";
  p.label(prefix,x+10,y+40,w-55,paper);
  frame(p,x+w-43,y+36,16,15,glow);frame(p,x+w-24,y+36,16,15,glow);
  p.label("‹",x+w-38,y+39,12,cc);p.label("›",x+w-19,y+39,12,cc);
  int from=orbitPrizePage*per;
  for(int k=from;k<Math.min(from+per,rows.size());k++){
   var item=rows.get(k);int yy=y+56+(k-from)*37;
   frame(p,x+8,yy,w-16,35,0xff263049);
   var icon=PactOrbitCatalog.icon(item);
   if(!icon.m_41619_())p.g.m_280480_(icon,x+12,yy+9);
   String odds=PactOrbitCatalog.chance(item)+(item.pity()>=0?" | "+item.pity()+"%":"");
   var nameLines=PactGearDetail.wrap(item.name(),w-47,p.font::m_92895_);
   for(int line=0;line<Math.min(2,nameLines.size());line++)p.label(nameLines.get(line),x+34,yy+3+line*10,w-47,paper);
   p.label(odds+(item.pity()>=0?" • "+PactOrbit.grade[item.grade()]:" • mỗi món"),x+34,yy+24,w-47,cc);
  }
  p.label(PactOrbitCatalog.disclaimer(t),x+10,b-53,w-20,ice);
  p.label(PactOrbitCatalog.BONUS,x+10,b-41,w-20,gold);
  frame(p,x+8,b-26,w/3-10,19,glow);frame(p,x+w/3,b-26,w/3,19,glow);frame(p,x+2*w/3,b-26,w/3-8,19,glow);
  p.label("‹ Trước",x+13,b-21,w/3-18,ice);
  p.label((orbitPrizePage+1)+"/"+(PactOrbitCatalog.maxPage(t,height)+1)+" • Về",x+w/3+5,b-21,w/3-10,paper);
  p.label("Sau ›",x+2*w/3+5,b-21,w/3-17,ice);
 }
 void orbitBrowse(int step){
  int t=oddsView<2?oddsView:oddsView-1;
  orbitPrizePage=clamp(orbitPrizePage+step,PactOrbitCatalog.maxPage(t,height));
 }
 void orbitGrade(int step){
  int t=oddsView<2?oddsView:oddsView-1;
  orbitGradePage=clamp(orbitGradePage+step,PactOrbitCatalog.grades(t)-1);orbitPrizePage=0;
 }
 boolean orbitPaint(PactOverlay p){
  var a=orbit();if(!orbitActive())return false;
  int now=clock36(),q=Pact.num(a[2]),t=Pact.num(a[3]),g=Pact.num(a[5]);
  boolean spin=q>0;
  if(!spin&&Pact.num(a[4])<=now)return false;
  int cx=left+width/2,cy=top+height/2,r=Math.max(14,Math.min(64,(height-106)/2));
  if(!orbitType(t)||(!spin&&(g<0||g>=lights.length)))return false;
  int c=spin?PactOrbitVisual.theme(t).primary():lights[g];
  double seconds=Math.max(0,(System.nanoTime()-PactWire.updated)/1e9);
  double u=spin?Math.min(1,Math.max(0,1-(Pact.num(a[1])-now-seconds)/5)):Math.min(1,Math.max(0,(now+4-Pact.num(a[4])+seconds)/4));
  int x=left+9,y=top+23,w=width-18,b=top+height;
  frame(p,x,y,w,16,spin?0xff20344b:0xff282e4c);
  p.rect(x,y,2,16,c);
  p.label(PactOrbit.names[t]+(spin?" ×"+q:" • "+PactOrbit.grade[g]),x+7,y+4,w-14,c);
  r=Math.min(r,Math.max(10,(width-42)/2));
  PactOrbitVisual.draw(p,t,spin,Math.max(0,Math.min(lights.length-1,g)),u,cx,cy,r,c);
  p.rect(x,b-39,w,13,spin?0xff202c44:0xff34324f);
  p.label(spin?"Đang quay…":a[7],x+6,b-37,w-12,c);
  p.label(spin?"Chờ kết quả máy chủ":"Đã nhận • Xem chat để biết đủ quà",x+6,b-20,w-12,paper);
  p.rect(left+8,top+height-5,(int)((width-16)*(spin?u:1-u)),2,c);
  return true;
 }
 int sort32;boolean reverse32;
 void towerActions(){
  var f=HudLink.current;
  if(f==null){shownRows.add(entry(20,"@infoTowerLoading","Đang chờ dữ liệu máy chủ"));return;}
  if(!f.floor().isBlank()){
   if(f.phase()==0)shownRows.add(entry(20,"@tower: san","Sẵn sàng vào đợt"));
   shownRows.add(entry(20,"@tower: phuc","Chọn chúc phúc"));
   shownRows.add(entry(20,"@tower: ve","Rút lui khỏi tháp"));
  }else if(f.job()<=0)shownRows.add(entry(20,"@1","Chọn nghề trước khi vào"));
  else if(f.group().replay()){
   shownRows.add(entry(20,"@tower: tiep","Đi tiếp cùng tổ đội"));
   shownRows.add(entry(20,"@tower: huy","Giải tán lượt chờ"));
  }else if(f.group().waiting()>0){
   shownRows.add(entry(20,"@infoTowerWait","Đang ghép đội • "+f.group().waiting()+"s • "+f.group().target()+" người"));
   for(var member:f.group().rows())shownRows.add(entry(20,"@infoTowerMember"+member.name(),member.name()+" • "+(member.ready()?"Sẵn sàng":"Đang chờ")));
   shownRows.add(entry(20,"@tower: huy","Hủy ghép đội"));
  }else{
   shownRows.add(entry(20,"@tower: nhanh","Vào Tháp • Solo"));
   shownRows.add(entry(20,"@tower: hai","Ghép đội • 2 người"));
   shownRows.add(entry(20,"@tower: ba","Ghép đội • 3 người"));
   shownRows.add(entry(20,"@tower: bon","Ghép đội • 4 người"));
   shownRows.add(entry(20,"@tower: nam","Ghép đội • 5 người"));
   shownRows.add(entry(20,"@tower: vao","Mở phòng • 1–5 người"));
   shownRows.add(entry(20,"@2","Tổ đội • Lập đội / Mời bạn"));
  }
 }
 int towerState=-1;
 boolean selectionInvalidated;
 static int uniqueEntry(List<Entry> rows,Entry entry){
  if(entry==null)return -1;
  int index=rows.indexOf(entry);
  return index>=0&&index==rows.lastIndexOf(entry)?index:-1;
 }
 // A server refresh may insert, reorder or change the label/price of a row.
 // Never reuse an old numeric index or pending confirmation for another row.
 void refreshRows(){
  boolean validLayout=capacity>0&&firstCount>0;
  int start=validLayout?startIndex():-1;
  Entry anchor=start>=0&&start<shownRows.size()?shownRows.get(start):null;
  Entry focus=cursor>=0&&cursor<shownRows.size()?shownRows.get(cursor):null;
  boolean wasInvalid=selectionInvalidated;
  boolean confirmVisible=choice!=null&&shownRows.contains(choice);
  var restoring=pendingRestore;boolean bookReady=restoreBookReady;
  filter();pendingRestore=restoring;restoreBookReady=bookReady;
  selectionInvalidated=wasInvalid;
  if(focus!=null){
   cursor=uniqueEntry(shownRows,focus);
   if(cursor<0)selectionInvalidated=true;
   else if(validLayout)page=pageFor(cursor,firstCount,capacity);
  }else if(anchor!=null&&validLayout){
   int index=uniqueEntry(shownRows,anchor);
   if(index>=0)page=pageFor(index,firstCount,capacity);
   if(index<0||index!=startIndex())selectionInvalidated=true;
  }
  if(confirmVisible&&uniqueEntry(shownRows,choice)<0){
   choice=null;pending="";quote="";value="";error="";
   result="Thông tin đã đổi • chọn lại để xác nhận";noticeUntil=System.nanoTime()+5000000000L;
   selectionInvalidated=true;
  }
 }
 void filter(){
  pendingRestore=null;restoreBookReady=false;selectionInvalidated=false;
  shownRows.clear();
  String k=fold(query.trim());
  if(tab==PactMenuHub.TAB){
   var f=HudLink.current;
   for(Entry e:List.of(entry(41,"@infoMaya","Mây Đào • "+(f==null?"Đang đồng bộ":f.island()?"Đang trên đảo":"Ngoài đảo")),
    entry(41,"@maya: dao",f!=null&&f.island()?"Lên đảo":"Đến Mây Đào"),
    entry(41,"@maya: rung","Xuống rừng"),
    entry(41,"@maya: trove","Về thế giới chính"),
    entry(41,"khue vuondao 3","Mây Đào bốn mùa"),entry(41,"khue vuondao 1","Bảng việc chung Tân làng"),entry(41,"@12","Đảo bang • Vườn Mây Đào"),
    entry(41,"@44","Nhà của tôi"),entry(41,"@17","Khám phá thế giới"),entry(41,"@3","Nhiệm vụ"),
    entry(41,"@30","Cửa hàng"),entry(41,"@11","Linh thú"),entry(41,"@20","Tháp Vọng Tinh"),
    entry(41,"@mayaDetails","Hành trình • Giao dịch chi tiết"))){
    if(k.isEmpty()||e.key().contains(k))shownRows.add(e);
   }return;
  }
  if(tab==18&&k.isEmpty())shownRows.add(entry(18,"@studio32","Chỉnh HUD • Bố cục và màu"));
  if(featureGroup>=0){
   // The archived trigger-based feature catalogue is intentionally retired.
   // Link to the live screens; their own filtering and server checks remain intact.
   if(featureGroup==0){
    for(int i=1;i<PactFeature.GROUPS.length;i++){
     Entry row=entry(17,"@feature"+i,PactFeature.GROUPS[i]);
     if(row.key().contains(k))shownRows.add(row);
    }
   }else for(int dest:PactFeature.tabs(featureGroup)){
    Entry row=entry(17,"@"+dest,tabs[dest]);
    if(row.key().contains(k))shownRows.add(row);
   }
   return;
  }
  if(tab==0||tab==10||tab==20){
   var collection=entry(tab,PactCollectionPage.ENTRY,"Bộ sưu tập • Sổ chiến tích");
   if(k.isEmpty()||collection.key().contains(k))shownRows.add(collection);
  }
  if(tab==0&&directory&&k.isEmpty()){
   shownRows.add(entry(17,"@feature0",PactFeature.GROUPS[0]));
   shownRows.add(entry(12,"khue vuondao 3","Mây Đào bốn mùa"));
  }
  if(tab==0&&k.isEmpty()&&!directory){
   for(Entry e:all)if(e.tab()==0&&(e.cmd().equals("@43")||e.cmd().equals("@44")))shownRows.add(e);
   shownRows.add(entry(0,PactLegacyCrates.ENTRY,PactLegacyCrates.TITLE));
   for(int dest:HOME)for(Entry e:all)if(e.tab()==0&&e.cmd().equals("@"+dest)){shownRows.add(e);break;}
   shownRows.add(entry(0,PactGiftScreen.ENTRY,"Giftcode • Quà tặng"));
   shownRows.add(entry(0,PactWorldExploreScreen.ENTRY,"Khám Phá"));
   shownRows.add(entry(17,DIRECTORY,"Tất cả"));
   for(Entry e:all)if(e.cmd().equals(PactMenuHub.ENTRY)){shownRows.add(e);break;}
   return;
  }
  if(k.isEmpty()&&(tab==23||tab==24)){
   for(String cmd:saved(tab==23?"favorites":"recent")){
    if(cmd.startsWith("trigger ")&&PactFeature.id(cmd)==15)continue;
    if(!keyOf(cmd).equals(cmd)){
     String[] fields=cmd.split("~",3);
     if(fields.length==3&&fields[1].matches("[1-9]|1[012]")){
      Entry e=entry(Integer.parseInt(fields[1]),fields[0],fields[2]);
      if(pinnable(e))shownRows.add(e);
     }
    }else for(Entry e:all)if(e.cmd().equals(cmd)){shownRows.add(e);break;}
   }
   return;
  }
  if(towerLanding()){
   for(Entry e:List.of(entry(20,PactTowerView.PREVIEW,"Dự báo tầng • Mục tiêu & thưởng"),
                        entry(20,PactTowerView.RISK,"Liều lĩnh • Tùy chọn")))if(k.isEmpty()||e.key().contains(k))shownRows.add(e);
   towerActions();if(!k.isEmpty())shownRows.removeIf(e->!e.key().contains(k));
  }
  if(tab==1&&bindingSkills){
   shownRows.add(entry(1,"@bindBack",bindingChoice==0?"‹ Kỹ năng":"‹ Đổi chiêu"));
   if(bindingChoice==0)for(Entry e:live){
    if(e.cmd().startsWith("khue bindslot ")){
     int slot=Pact.num(e.cmd().substring(14))-1;
     if(slot>=0&&slot<5)shownRows.add(entry(1,"@infoBind"+slot,PactKeys.binding(slot)+" · "+e.label()+(slot==4?" (Tuyệt kỹ)":"")));
    }
   }
   if(bindingChoice>0){
    for(Entry e:live)if(e.cmd().equals("khue bindskill "+bindingChoice))
     shownRows.add(entry(1,"@infoBoundSkill","Gán: "+e.label()));
    for(int slot=0;slot<PactSkillSlots.COUNT;slot++){
     String old="Chưa gán";
     for(Entry e:live)if(e.cmd().equals("khue bindslot "+(slot+1)))old=e.label();
     shownRows.add(entry(1,"@bindTo"+(slot+1),PactKeys.binding(slot)+" · "+old));
    }
   }else{
    boolean any=false;
    for(Entry e:live)if(e.cmd().startsWith("khue bindskill ")&&e.key().contains(k)){
     any=true;shownRows.add(entry(1,"@bindSkill"+e.cmd().substring(15),e.label()));
    }
    if(!any)shownRows.add(entry(1,"@infoBindHelp",live.isEmpty()?"Đang tải kỹ năng…":k.isEmpty()?"Học chiêu chủ động để gán":"Không có chiêu khớp"));
   }
   return;
  }
  if(tab==1){
   Entry bind=entry(1,"@bindOpen","Gán chiêu • Xem phím");
   if(bind.key().contains(k))shownRows.add(bind);
   Entry tree=entry(1,PactTreeScreen.ENTRY,"Cây kỹ năng");
   if(tree.key().contains(k))shownRows.add(tree);
   for(Entry e:live)if(e.cmd().matches("khue (?:(?:jobskill|nghe|chuyen|bo) [0-9]+|evo [0-9]+ [012])")&&e.key().contains(k))shownRows.add(e);
   if(canResetJob()){
    Entry reset=entry(1,RESET_JOB,resetKit()==26?"Đặt lại SP Ảnh Bộ":"Đặt lại SP nghề hiện tại");
    if(reset.key().contains(k))shownRows.add(reset);
   }
   return;

  }
  if(tab==30||tab==21||tab==29){
   var order=entry(tab,"khue donhang","Biên nhận đơn hàng • kiểm tra hoặc đối soát");
   if(k.isEmpty()||order.key().contains(k))shownRows.add(order);
  }
  var seen=new HashSet<String>();
  var info=PactWire.profile;
  if(tab==29&&k.isEmpty()){wheels();if(shownRows.stream().anyMatch(e->e.cmd().equals(PactLegacyCrates.ENTRY)))seen.add(PactLegacyCrates.ENTRY);}
  if(k.isEmpty()&&(!towerLanding()||towerGroup==0||towerGroup==2)&&info.length>27&&!info[27].isBlank()&&(tab==20||tab==16||tab==3||tab==11||tab==13)){
   int lineId=0;
   for(String line:info[27].split("[|]"))if(!line.isBlank())shownRows.add(entry(tab,"@infoSaga"+lineId++,line));
  }
  int slot=tab==36?18:tab==37?19:tab==29?14:tab==21?8:tab==22?9:tab==16||tab==8?10:-1;
  if(slot>=0&&info.length>slot&&!profileField(info,slot).isBlank()){
   int i=0;
   for(String line:profileField(info,slot).split("[|]")){
    Entry row=entry(tab,"@info"+i++,line);
    if(row.key().contains(k))shownRows.add(row);
   }
  }
  for(Entry e:live)if(!e.cmd().startsWith("khue bind")&&!e.cmd().startsWith("khue gan ")&&!e.cmd().startsWith("khue menu ")&&!e.cmd().equals("khue hud")&&e.key().contains(k)&&seen.add(e.cmd()))shownRows.add(e);
  for(Entry e:all){
   if(tab==1&&e.cmd().equals("khue gan #")||towerLanding()&&e.cmd().equals(PactMenuHub.ENTRY))continue;
   int section=section(e);
   if((k.isEmpty()||towerLanding())&&(section>=0?section:e.tab())!=tab||!k.isEmpty()&&!e.key().contains(k))continue;
   if(!live.isEmpty()&&e.cmd().endsWith(" #")&&live.stream().anyMatch(v->v.cmd().startsWith(e.cmd().substring(0,e.cmd().length()-1))))continue;
   if(seen.add(e.cmd()))shownRows.add(e);
  }
  TradePanel32.fill(this,k);
  if(tab==16&&k.isEmpty()){
   // Keep every real equipment position accessible before the server profile arrives.
   // The renderer reads the client equipment itself; detailed affixes remain server-authoritative.
   for(int i=0;i<PactGearDetail.SLOTS.length;i++){
    final int slotId=i;
    if(shownRows.stream().noneMatch(e->equipmentSlot(e)==slotId))
     shownRows.add(entry(16,"@info"+(1000+i),PactGearDetail.SLOTS[i]+" • "+"Đang trang bị"));
   }
   shownRows.sort(java.util.Comparator.comparingInt(PactAtlas::gearSection).thenComparingInt(e->gearSection(e)==0?equipmentSlot(e):0));
   if(gearGroups())shownRows.removeIf(e->gearSection(e)!=gearGroup);
  }
  if(towerLanding()){
   shownRows.removeIf(e->e.cmd().startsWith("@tower: ")||e.cmd().startsWith("@infoTower")||e.cmd().equals("@1")||e.cmd().equals("@2")?towerGroup!=0&&towerGroup!=1:!PactTowerMenu.inGroup(e.cmd(),towerGroup));
   shownRows.sort(java.util.Comparator.comparingInt(e->e.cmd().startsWith("@tower: ")||e.cmd().startsWith("@infoTower")?-3:PactTowerMenu.priority(e.cmd())));
  }
 }
 void geometry(int w,int h){
  boolean oldGearGroups=gearGroups();
  screenW=w;screenH=h;
  var bounds=MenuFrame.bounds(w,h);rail=bounds.rail();detail=0;
  width=bounds.content();height=bounds.h();left=bounds.x()+rail;top=bounds.y();
  railOffset=Math.min(railOffset,shortcuts.length-railCount(height));
  int oldCapacity=capacity,oldFirst=firstCount;
  cols=tab==1&&width>=420?3:2;cw=(width-12)/cols;capacity=cols*Math.max(1,(height-(gridTop()+48))/ROW_STEP);
  firstCount=deckContext()?(height>=294?16:10):capacity;
  if(oldCapacity>0&&(oldCapacity!=capacity||oldFirst!=firstCount)&&cursor>=0&&cursor<shownRows.size()&&page==pageFor(cursor,oldFirst,oldCapacity))page=pageFor(cursor,firstCount,capacity);
  if(tab==16&&oldGearGroups!=gearGroups())refreshRows();
  if(towerLanding()&&!towerGroups()&&towerGroup!=0){groupTower(0);selectionInvalidated=true;}
  restoreViewRows();page=clamp(page,last());if(cursor>=shownRows.size())cursor=-1;
 }
 int firstCount;
 static int pageFor(int index,int first,int rest){return index<first?0:1+(index-first)/rest;}
 int startIndex(){return page==0?0:firstCount+(page-1)*capacity;}
 int last(){return pageFor(shownRows.size()-1,firstCount,capacity);}
 // Use the standard Entry objects and actions; only change the card layout.
 boolean deck(){return choice==null&&page==0&&deckContext();}
 boolean deckContext(){
  if(tab!=1||!query.isEmpty()||bindingSkills||width<350||height<242||shownRows.size()<10||Royal.free())return false;
  if(!shownRows.get(0).cmd().equals("@bindOpen")||!shownRows.get(1).cmd().equals(PactTreeScreen.ENTRY))return false;
  for(int i=0;i<5;i++)if(!shownRows.get(i+2).cmd().equals("khue jobskill "+(i+1)))return false;
  for(int i=7;i<10;i++)if(!shownRows.get(i).cmd().startsWith("khue bo "))return false;
  return true;
 }
 int[] deckBox(int i){
  int available=width-12,n=i<2?2:i<7?5:i<10?3:3;
  int j=i<2?i:i<7?i-2:i<10?i-7:(i-10)%3;
  int x=left+6+available*j/n,ww=available*(j+1)/n-available*j/n-3;
  int yy=i<2?134:i<7?58:i<10?159:198+(i-10)/3*24;
  return new int[]{x,top+yy,ww,i>=2&&i<=6?71:21};
 }
 void deckDraw(PactOverlay p,int hover){
  var u=new Royal(p.g);int x=left+6,y=top;
  u.box(x,y+41,width-15,15,0xff132b44);
  u.t("KỸ NĂNG  •  "+Royal.job()+"  ·  Chi tiết ›",x+5,y+45,gold,width-173);
  u.t("MP "+Royal.mp()+"   •   SP "+Royal.num(Royal.field(5)),left+width-135,y+45,ice,122);
  if(firstCount>10)u.t("TIẾN HÓA VÀ MỐC NGHỀ",x+1,y+185,gold,width-20);
  String[] f=Royal.wire();
  for(int i=0;i<Math.min(firstCount,shownRows.size());i++){
   var e=shownRows.get(i);int[] r=deckBox(i);int a=r[0],t=r[1],w=r[2],h=r[3];boolean hot=i==hover;
   boolean main=i>=2&&i<7;
   int k=i-2,c=main?Badge.colors[k]:ice;
   u.box(a,t,w,h,hot?0xff23455d:0xff142a43);u.box(a,t,w,1,hot?gold:0xff31506b);
   if(hot)Trim33.rim(p.g,a,t,w,h,gold);
   if(main){
    var data=skillInfo.get(k+1);var meta=jobMeta.get(k+1);
    String name=data==null?e.label().split(" • ",2)[0]:data.name();
    String tag=meta==null?"Đang tải":SkillUpgradeView.action(meta.rank(),meta.max(),meta.action());
    int mid=a+w/2;
    u.box(a+1,t+1,w-2,2,c);u.box(mid-11,t+6,22,21,0xff08192e);
    u.push(mid-8,t+8,1.35f);if(meta!=null)SkillGlyph.draw(u,meta.kit(),k,0,0,c);else SkillGlyph.draw(u,name,k,0,0,c);u.pop();
    int slot=-1;
    if(f.length>=16)for(int j=0;j<5;j++)if(name.equals(f[3+2*j])&&Pact.num(f[4+2*j])>=0){slot=j;break;}
    if(slot>=0)u.t(PactKeys.binding(slot),a+5,t+8,c,w/2-17);
    String[] inf=slot>=0?Badge.detail(slot,name):Badge.empty;
    String stats=inf.length==5?inf[2]+" MP · "+inf[3]+"s":meta==null?"Chi tiết":SkillUpgradeView.summary(meta.kit(),k,meta.rank());
    centerDeck(p,name,mid,t+26,w-6,paper);
    centerDeck(p,stats,mid,t+35,w-5,c);
    centerDeck(p,meta==null?"—":"Bậc "+meta.rank()+"/"+meta.max(),mid,t+44,w-5,paper);
    boolean ready=meta!=null&&meta.canUpgrade();
    u.box(a+3,t+52,w-6,10,ready?0xff154c3b:0xff091d34);
    centerDeck(p,tag,mid,t+52,w-8,ready?0xff83efaa:gold);
    // The whole card opens its details; it must never purchase directly.
    centerDeck(p,"Chi tiết ›",mid,t+62,w-8,hot?ice:0xff9db4ca);
   }else{
    u.box(a,t+1,2,h-2,hot?gold:i<10?ice:0xff65859c);
    if(i<10){Trim33.icon(u,i==0?18:i==1?1:8,a+6,t+6,hot?gold:ice);
     fitted(p,e.label(),a+19,t+6,w-22,hot?gold:paper);}
    else{
     String title=label(e);int sep=title.indexOf(" • ");
     if(sep<0)sep=title.indexOf(" · ");
     if(sep>0){fitted(p,title.substring(0,sep),a+6,t+2,w-10,hot?gold:paper);
      fitted(p,title.substring(sep+3),a+6,t+11,w-10,ice);}
     else fitted(p,title,a+6,t+6,w-10,paper);
    }
   }
  }
 }
 static void centerDeck(PactOverlay p,String s,int mid,int y,int w,int color){
  int span=Math.min(w,p.font.m_92895_(s));
  fitted(p,s,mid-span/2,y,span,color);
 }
 int hit(int x,int y){
  if(deck()){for(int i=0;i<Math.min(firstCount,shownRows.size());i++){int[] q=deckBox(i);
   if(x>=q[0]&&x<q[0]+q[2]&&y>=q[1]&&y<q[1]+q[3])return i;}return -1;}
  int a=x-left-6,b=y-top-gridTop();
  if(a<0||a>=cols*cw||b<0||b>=capacity/cols*ROW_STEP||
     a%cw>=cw-COLUMN_GAP||b%ROW_STEP>=CARD_HEIGHT)return -1;
  int id=startIndex()+b/ROW_STEP*cols+a/cw;
  return id<shownRows.size()?id:-1;
 }
 static void frame(PactOverlay p,int x,int y,int w,int h,int color){
  p.rect(x,y,w,h,edge);p.rect(x+1,y+1,w-2,h-2,color);
  if(w>60&&h>=40){p.rect(x,y,16,1,gold);p.rect(x+w-16,y+h-1,16,1,gold);}
 }
 String label(Entry e){
  if(e.cmd().startsWith("@info"))return e.label();
  return e.label()+switch(e.cmd()){
   case "@mode"->" • "+modes[mode];case "@size"->" • "+widths[size];case "@alpha"->" • "+(alpha+1)+"/4";default->"";
  };
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  if(Desk.home(this)){update();geometry(f_96543_,f_96544_);if(Desk.home(this)){new Desk(this,g,mx,my).layout();return;}}
  PactOverlay ui=new PactOverlay(g,Minecraft.m_91087_().f_91062_);ui.mouseX=mx;ui.mouseY=my;paint(ui,mx,my);ui.tooltip();
 }
 int[] days(){
  int[] a=new int[15];
  var info=PactWire.profile;
  if(info.length>23){
   String[] parts=info[23].split(",");
   if(parts.length==9||parts.length==13||parts.length==a.length)for(int i=0;i<parts.length;i++)a[i]=Math.max(0,Pact.num(parts[i]));
  }
  return a;
 }
 int calendarSlot(int x,int y){
  int col=(width-16)/6,row=(height-110)/5;
  int u=x-left-8,v=y-top-35;
  if(col<3||row<9||u<0||v<0||u>=6*col||v>=5*row||u%col>=col-2||v%row>=row-1)return 0;
  return 1+u/col+6*(v/row);
 }
 String calendarAction(int x,int y,int[] a){
  int offset=x-left-8,b=top+height,w=width-16;
  if(offset<0||offset>=w)return "";
  int slot=calendarSlot(x,y);
  if(slot!=0&&slot==a[11]&&a[9]==1&&a[10]>0)return "khue diemdanh "+a[10];
  if(y>=b-30&&y<b-17){
   int i=1+offset/(w/3);
   if(i<=3&&a[i+3]>0)return "khue ruongngay "+i+" "+a[8];
  }
  return "";
 }
 static final int[] streakMilestones={3,7,15};
 static void checkMark(PactOverlay p,int x,int y,int color){
  p.rect(x,y+2,2,2,color);p.rect(x+2,y+4,2,2,color);
  p.rect(x+3,y+3,2,2,color);p.rect(x+5,y+1,2,2,color);p.rect(x+7,y,1,2,color);
 }
 void calendar(PactOverlay p,int mx,int my){
  int[] a=days();
  int x=left+8,w=width-16,y=top+22,b=top+height;
  int day=PactAttendance.slot(a[0]),col=w/6,row=(height-110)/5;
  boolean canClaim=a[9]==1&&a[10]>0;
  p.label("Chuỗi "+a[0]+" • Kỷ lục "+a[1]+" • Vé bù "+a[3],x,y,w,ice);
  int show=calendarSlot(mx,my);
  int mask=a[13],excused=a[14];
  // Pre-upgrade servers do not expose exact history. Only the last confirmed slot is known.
  if(mask==0&&excused==0)mask=PactAttendance.bit(day);
  for(int i=1;row>=9&&i<=30;i++){
   int u=x+(i-1)%6*col,v=y+13+(i-1)/6*row;
   int bit=PactAttendance.bit(i);
   boolean next=canClaim&&a[11]==i,done=!next&&(mask&bit)!=0,pass=!next&&(excused&bit)!=0;
   boolean bonus=PactAttendance.bonus(i)>0,hot=i==show;
   int fill=next?(hot?0xff336762:0xff224954):done?0xff18504f:pass?0xff365473:hot?glow:bonus?0xff32354a:0xff152943;
   p.rect(u,v,col-2,row-1,fill);
   if((hot||next)&&row>=14)Trim33.rim(p.g,u,v,col-2,row-1,next?ice:edge);
   if(row>=31&&col>=54&&!done&&!pass&&bonus)PactGlyph.drawThin(p,38,u+col-17,v+6,gold);
   if(next)p.rect(u,v,col-2,1,ice);
   else if(bonus)p.rect(u,v,col-2,1,edge);
   String title=(bonus&&col>=33?"★ ":"")+i;
   p.label(title,u+4,v+(next&&row>=24?4:(row-9)/2),col-7-(done||pass?9:0),bonus?gold:next||done?ice:paper);
   if(done)checkMark(p,u+col-12,v+2,ice);
   else if(pass){p.rect(u+col-11,v+4,6,1,gold);p.rect(u+col-9,v+2,1,5,gold);}
   else if(next&&row>=24&&col>=48)p.label("Bấm nhận",u+4,v+row-11,col-8,ice);
  }
  for(int i=0;i<streakMilestones.length;i++){
   int goal=streakMilestones[i],cw=w/3,u=x+i*cw;
   boolean hit=mx>=u&&mx<u+cw-3&&my>=b-73&&my<b-56;
   if(hit)show=goal;
   boolean reached=day>=goal&&a[0]>0;
   frame(p,u,b-73,cw-3,16,hit?0xff3b4156:reached?0xff205347:glow);
   int labelWidth=cw-10-(reached?11:0);
   String milestone="Mốc "+goal+" ngày";
   if(p.font.m_92895_(milestone)>labelWidth)milestone=goal+" ngày";
   p.label(milestone,u+4,b-69,labelWidth,reached?ice:gold);
   if(reached)checkMark(p,u+cw-15,b-68,ice);
  }
  if(show==0)show=a[11]>0?a[11]:Math.max(1,day);
  boolean showingToday=canClaim&&a[11]==show;
  int flag=PactAttendance.bit(show);
  String when=showingToday?"Bấm ô "+show+" để nhận":(mask&flag)!=0?"Ngày "+show+" đã nhận":(excused&flag)!=0?"Ngày "+show+" dùng vé bù":"Ngày "+show;
  p.label(when+" • 50 xu + 5 Tinh sa"+(a[11]!=show||a[12]>0?" + vé thường":""),x,b-53,w,showingToday?ice:paper);
  int tier=PactAttendance.tier(show);
  String extra=PactAttendance.bonus(show)==0?"Quà chuỗi: mốc 3, 7, 15 ngày":
   "Mốc +"+PactAttendance.bonus(show)+" xu • "+(show==1?"2 vé thường":PactAttendance.gold(show)+" vé cao")+
   (tier>0?" • Rương "+PactAttendance.boxes[tier]:"");
  p.label(extra,x,b-42,w,gold);
  for(int i=1;i<=3;i++){
   int u=x+(i-1)*(w/3),n=a[3+i];
   frame(p,u,b-30,w/3-4,13,n>0?0xff26556a:glow);
   p.label(PactAttendance.boxes[i]+" ×"+n,u+4,b-27,w/3-8,n>0?gold:paper);
  }
  p.label("‹ Sổ",x,b-16,32,ice);
  p.label("Thư",x+38,b-16,29,ice);
  int rank=PactAttendance.rank(a[2],a[7]>0);
  p.label(rank>0?PactAttendance.titles[rank]:"Mốc danh hiệu • 30 ngày",x+70,b-16,w-70,gold);
 }
 int secretOffset,secretSelected=-1;
 boolean secrets(){return choice!=null&&choice.cmd().equals(PactSecretCatalog.COMMAND);}
 int secretPageSize(){return Math.max(1,(height-PactSecretCatalog.START-28)/PactSecretCatalog.ROW);}
 void scrollSecret(int delta){secretOffset=Math.max(0,Math.min(PactSecretCatalog.criteria.length-secretPageSize(),secretOffset+delta));}
 void paintSecrets(PactOverlay p,int mx,int my){
  int x=left,y=top,w=width,b=y+height;
  int[] availability=PactSecretCatalog.availability();
  rightSidebar(p,mx,my,null);
  p.label("NGHỀ ẨN",x+12,y+25,w-24,gold);
  if(secretSelected>=0){
   int i=secretSelected;
   frame(p,x+10,y+43,w-20,57,glow);
   PactGlyph.draw(p,PactSecretCatalog.icons[i],x+17,y+51,gold);
   p.label(Pact.secret[i],x+32,y+51,w-42,gold);
   p.label(PactSecretCatalog.criteria[i],x+17,y+69,w-35,paper);
   p.label(PactSecretCatalog.perks[i],x+17,y+84,w-35,ice);
   String state=PactSecretCatalog.availabilityLabel(availability,i);
   String note=availability[1]==i+1?"Đang dùng":error.isEmpty()?state+" • Đổi nghề ngoài giao tranh":error;
   p.label(note,x+12,y+108,w-24,paper);
   frame(p,x+9,b-26,w/2-13,18,glow);
   p.label("‹ Danh sách",x+15,b-21,w/2-20,paper);
   boolean ready=PactSecretCatalog.canChoose(availability,i);
   frame(p,x+w/2+4,b-26,w/2-13,18,ready?0xff294b45:0xff222738);
   p.label(ready?"Chọn nghề":"Chưa thể chọn",x+w/2+10,b-21,w/2-20,ready?gold:paper);
   return;
  }
  p.label("Chọn thẻ để xem điều kiện",x+12,y+35,w-24,ice);
  scrollSecret(0);
  for(int slot=0;slot<secretPageSize()&&secretOffset+slot<Pact.secret.length;slot++){
   int i=secretOffset+slot,t=y+PactSecretCatalog.START+slot*PactSecretCatalog.ROW;
   boolean hover=mx>=x+9&&mx<x+w-9&&my>=t&&my<t+30;
   frame(p,x+9,t,w-18,30,hover?glow:0xff1b273e);
   PactGlyph.draw(p,PactSecretCatalog.icons[i],x+15,t+9,gold);
   p.label(Pact.secret[i],x+28,t+3,w-111,gold);
   p.label(PactSecretCatalog.availabilityLabel(availability,i),x+w-79,t+3,69,ice);
   p.label(PactSecretCatalog.criteria[i],x+28,t+16,w-39,paper);
  }
  frame(p,x+9,b-23,w-18,15,glow);
  p.label("‹ Nhân vật",x+15,b-20,w-104,paper);
  int count=PactSecretCatalog.criteria.length, shown=Math.min(count,secretOffset+secretPageSize());
  p.label(shown==count&&secretOffset==0?count+" nghề":
   (secretOffset>0?"‹  ":"   ")+(secretOffset+1)+"–"+shown+" / "+count+(shown<count?"  ›":""),x+w-80,b-20,70,gold);
 }
 void confirmSecret(){
  int i=secretSelected;
  if(i<0||!PactSecretCatalog.canChoose(PactSecretCatalog.availability(),i))return;
  var c=Minecraft.m_91087_().m_91403_();
  if(c!=null){c.m_246623_("khue an "+(i+1));error="Đang cập nhật lựa chọn…";refresh();}
 }
 void paintChrome(PactOverlay p){
  int x=left,y=top,r=x+width;
  boolean fixed=Trim33.keep(this);
  p.rect(x-rail+2,y+3,width+rail,height,0x58020710);
  p.rect(x-rail,y,width+rail,height,ink);
  if(rail>0)shortcutRail(p);
  
  frame(p,x,y,width,height,ink);
  if(!fixed){
   p.rect(x+1,y+1,width-2,18,0xff152c45);p.rect(x+1,y+19,width-2,1,0xff355574);
   p.rect(x+1,y+1,2,18,gold);
   boolean over=p.mouseY>=y&&p.mouseY<y+20&&p.mouseX<r;
   p.rect(r-46,y+2,21,16,over&&p.mouseX>=r-46&&p.mouseX<r-24?0xff285777:0xff203b54);
   p.rect(r-23,y+2,21,16,over&&p.mouseX>=r-24?0xff85384a:0xff263850);
  }
  boolean feedback=!result.isEmpty()&&System.nanoTime()<noticeUntil;
  if(feedback)p.label(result,x+8,y+7,width-58,result.startsWith("Đã")?ice:gold);
  else p.label(featureGroup>=0?PactFeature.GROUPS[featureGroup]:tab==0?(directory?"TẤT CẢ":"SỔ DỊ GIỚI"):tab==1&&bindingSkills?(bindingChoice==0?"Gán chiêu":"Chọn phím"):tabs[tab],x+8,y+7,98,gold);
  var info=PactWire.profile;
  String headline=System.nanoTime()<noticeUntil?status:info.length<4?(status.isEmpty()?versionTitle():status):switch(tab){
   case 25,26,27,28,21,29,30,31,32,33,34,35,36,37,39,40,42->profileField(info,1);case 22,20->info[2];case 19->profileField(info,4).isEmpty()?info[2]:info[4];default->info[0];};
  if(tab==29&&clock36()>0){
   int time=clock36(),left36=PactOrbit.left(time);
   headline=(PactOrbit.event(time)>0?"Còn ":"Mở sau ")+left36/3600+"h "+left36/60%60+"m "+left36%60+"s";
  }
  // Avoid showing old HP/MP from the profile next to the faster HUD snapshot.
  if(info.length>=4&&headline.equals(info[0])){
   int stats=headline.indexOf(" • HP ");
   if(stats>=0)headline=headline.substring(0,stats);
  }
  if(tab==38)headline="Tổng "+days()[2]+" ngày";
  if(tab==PactTravel.CLOUD_TAB)headline=travelInCloud()?"Bạn đang ở Vân Mây":"Cổng đến Vân Mây";
  boolean profileOwnsSummary=detail>0&&info.length>=8;
  boolean contextualHeadline=tab==PactTravel.CLOUD_TAB||tab==38||(tab==29&&clock36()>0)||(tab==19&&info.length>=8&&!info[4].isEmpty());
  if(!feedback&&Royal.profileStale())p.label("Dữ liệu cũ • Đang đồng bộ",x+108,y+7,width-159,gold);
  else if(!feedback&&(!profileOwnsSummary||contextualHeadline))p.label(headline,x+108,y+7,width-159,ice);
  p.label("⌂",r-39,y+7,13,gold);
  p.label("×",r-16,y+7,12,paper);
 }
 void paint(PactOverlay p,int mx,int my){
  int w=p.g.m_280182_(),h=p.g.m_280206_();
  update();geometry(w,h);
  if(moving){
   if(w<240||h<170){p.label("Mở rộng cửa sổ • Esc lưu",8,h-14,w-16,paper);return;}
   arrange(w,h,Math.max(1,(PactWire.lines.length-16)/2),HudPrefs.size);
   p.previewCompact(w);previewSkillX=p.compactX;previewSkillW=p.compactW;
   for(int i=1;i<4;i++){
    int[] b=safeBounds[i];frame(p,b[0],b[1],b[2],b[3],glow);p.label(names[i],b[0]+4,b[1]+2,b[2]-6,gold);
   }
   p.label("Kéo để di chuyển • Esc lưu",safeBounds[4][0]+4,safeBounds[4][1]+3,safeBounds[4][2]-8,paper);return;
  }
  p.rect(0,0,w,h,0x95050b14);
  int x=left,y=top,r=x+width,b=y+height;
  paintChrome(p);
  var info=PactWire.profile;
  boolean profileOwnsSummary=detail>0&&info.length>=8;
  if(readingDetail!=null){paintReadDetails(p,x,y,b);return;}
  if(gearSlot>=0){paintGear(p,left+7,top+23,width-14,height-29,true,gearSlot);return;}
  if(showingResult()){paintTower(p,x,y,width,b);rightSidebar(p,mx,my,null);return;}
  if(tab==29&&orbitPaint(p)){rightSidebar(p,mx,my,null);return;}
  if(tab==29&&oddsView>=0){oddsPanel(p);rightSidebar(p,mx,my,null);return;}
  if(tab==38){calendar(p,mx,my);rightSidebar(p,mx,my,null);return;}
  if(secrets()){paintSecrets(p,mx,my);return;}
  if(resetJobChoice()){
   int yy=y+30;
   for(String line:List.of(resetKit()==26?"Đặt lại kỹ năng Ảnh Bộ":"Đặt lại kỹ năng nghề hiện tại","Phí: 5.000 xu","Hoàn đúng SP đã dùng của bộ này.","Gỡ bậc đã học và phím gán; không đổi nghề khác.")){
    for(String row:PactGearDetail.wrap(line,width-24,p.font::m_92895_)){
     if(yy+10<b-35)p.label(row,x+12,yy,width-24,gold);
     yy+=13;
    }
   }
   for(int i=0;i<2;i++){var rect=footer(2,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==0?glow:0xff482934);}
   p.label("‹ Hủy",x+16,b-24,width/2-24,paper);
   p.label("Xác nhận · 5.000 xu",x+width/2+12,b-24,width/2-24,gold);
   return;
  }
  if(jobChoice()){
   paintSkillInfo(p,x+8,y+22,width-16,height-53,choice,true);
   int cell=(width-16)/3,id=skillId(choice);var meta=jobMeta.get(id);
   boolean waiting=PactWire.skillPurchase.waiting();
   boolean ready=skillReady(id);
   for(int i=0;i<3;i++){var rect=footer(3,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==1?(ready?0xff154c3b:0xff17283d):glow);}
   p.label("‹ Quay lại",x+13,b-24,cell-10,paper);
   p.label(waiting?"Đang chờ":meta==null?"Đang tải":meta.rank>=meta.max()?"MAX":!Objects.equals(selectedSkillQuote,liveSkillQuote(id))?"Chọn lại":meta.action,x+13+cell,b-24,cell-10,ready?0xff83efaa:gold);
   p.label(id<5&&meta!=null&&meta.rank>0?"Gán phím":"—",x+13+cell*2,b-24,cell-10,ice);
   return;
  }
  if(choice!=null&&skillId(choice)>0){
   paintSkillInfo(p,x+8,y+22,width-16,height-53,choice,true);
   for(int i=0;i<2;i++){var rect=footer(2,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==0?glow:0xff482934);}
   p.label("‹ Quay lại",x+16,b-24,width/2-24,paper);
   p.label(pending.isEmpty()?"Tiếp tục ›":"Xác nhận học",x+width/2+12,b-24,width/2-24,gold);
   return;
  }
  if(choice!=null){
   rightSidebar(p,mx,my,null);
   if(choice.cmd().startsWith("@tower: ")||choice.cmd().startsWith("@maya: ")){
    var f=HudLink.current;frame(p,x+8,y+24,width-16,38,glow);
    p.label(choice.label(),x+14,y+32,width-28,gold);
    p.label(f==null?"Chưa nhận hồ sơ":choice.cmd().startsWith("@maya: ")?(f.island()?"Đang trên đảo":"Thế giới chính"):PactTowerView.summary(PactTowerView.profile(info)),x+14,y+48,width-28,ice);
    p.label(!error.isBlank()?error:"Máy chủ kiểm tra điều kiện trước khi thực hiện.",x+12,y+76,width-24,paper);
    for(int i=0;i<2;i++){var rect=footer(2,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==0?glow:0xff482934);}
    p.label("‹ Quay lại",x+16,b-24,width/2-24,paper);p.label("Xác nhận",x+width/2+12,b-24,width/2-24,gold);return;
   }
   if(choice.cmd().equals(PactTowerView.RISK)){
    var v=PactTowerView.profile(info);
    frame(p,x+8,y+24,width-16,25,glow);
    p.label("LIỀU LĨNH • TỰ CHỌN",x+14,y+32,width-28,gold);
    p.label(v==null?"Đang chờ dữ liệu máy chủ":"Tầng "+v.floor()+" • khó hơn",x+13,y+54,width-26,ice);
    p.label("Không thu phí vào • không bắt buộc",x+13,y+68,width-26,paper);
    if(v!=null){
     var riskLines=PactTowerMenu.wrap(v.riskAvailable()?v.riskReward():PactTowerView.riskLabel(v.risk()),width-26,p.font::m_92895_);
     int limit=Math.min(error.isEmpty()?3:1,Math.max(1,(height-116)/12));
     for(int i=0;i<Math.min(limit,riskLines.size());i++)p.label(riskLines.get(i),x+13,y+82+12*i,width-26,gold);
    }
    if(!error.isEmpty())p.label(error,x+13,y+96,width-26,0xffff8981);
    for(int i=0;i<2;i++){var rect=footer(2,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==0?glow:0xff482934);}
    p.label("‹ Quay lại",x+16,b-24,width/2-24,paper);p.label("Xác nhận vào",x+width/2+12,b-24,width/2-24,gold);return;
   }
   frame(p,x+8,y+24,width-16,38,glow);
   p.label(choice.label(),x+15,y+31,width-30,gold);
   int prize=PactInspect.prizeType(choice.cmd());
   if(PactInspect.spinType(prize)){
    p.label("Kiểm tra số lượt và chi phí trước khi xác nhận.",x+12,y+52,width-24,ice);
   }else if(prize>=0)PactInspect.odds(p,prize,x,y,width,height);
   else{
   boolean bid=choice.cmd().equals("trigger i2 set 51");
   var item=recipes.get(choice.cmd());
   boolean buy=choice.cmd().startsWith("khue mua ");
   boolean spin=choice.cmd().startsWith("khue quay ");
   if(buy){
    int id=Integer.parseInt(choice.cmd().split(" ")[2]);
    int q=value.matches("[0-9]{1,2}")?Integer.parseInt(value):0;
    int cost=PactStore.total(id,q);
    var good=PactStore.goods[id];
    p.label(cost<0?"Nhập số gói từ 1 đến 64":q+" gói × "+good.price()+" xu • Tổng "+cost+" xu",x+12,y+46,width-24,ice);
    if(cost>=0){int slots=PactStore.pickupSlots(id,q);p.label(q*good.qty()+" đơn vị • "+(slots==0?"Cộng vé":slots<0?"Nhận thư: kiểm tra túi":"Nhận thư, tối đa "+slots+" ô nếu không gộp"),x+12,y+56,width-24,paper);}
   }else if(spin)p.label("Mỗi lượt quay độc lập",x+12,y+48,width-24,ice);
   else p.label(item!=null?item.stats():bid?(quote.isEmpty()?"Chưa có giá • mở lại khi có phiên":"Phiên "+quote.replace(" "," • Giá ")+" Tinh sa"):PactInspect.hint(choice),x+15,y+48,width-30,ice);
   p.rect(x+9,y+65,width-18,18,glow);
   String hint=choice.cmd().endsWith("?")?"Nhập tên":choice.cmd().endsWith("# #")?"Hai số cách nhau bằng dấu cách":choice.cmd().endsWith("#")?"Nhập số":"Nhập nội dung";
   String input=value;
   while(input.length()>1&&p.font.m_92895_(input+"_")>width-28)input=input.substring(1);
   int tower=PactTowerMenu.request(choice.cmd());
   String warn=PactTowerMenu.confirm(tower)?PactTowerMenu.warning(tower):item!=null?item.price():choice.cmd().startsWith("khue rut ")?"Rút đồ • để trống tay chính":choice.cmd().equals("trigger i2 set 63")?"Mất thưởng phòng hiện tại":choice.cmd().equals("trigger i2 set 51")?"Giữ số tiền bằng giá hiện tại + 5":"Kiểm tra trước khi thực hiện";
   if(info.length>21&&choice.cmd().matches("khue tinh33 [238]")){
    String[] offer=info[21].split("[|]");
    if(offer.length==2)warn=offer[choice.cmd().endsWith("8")?1:0];
   }
   if(choice.cmd().matches("khue tinh33 3[45]"))warn=choice.label();
   if(pending.startsWith("khue tinh33 42 ")&&info.length>27)
    for(String row:info[27].split("[|]"))if(row.startsWith(pending.substring(15)+" • "))warn=row;
   if(buy){
    int buyId=PactAtlasIcons.shopId(choice);
    var good=PactStore.goods[buyId];
    hint="Số gói 1–"+(good.cap()>0?good.cap():64);
    warn=good.ticket()?"Cộng vé vào ví":"Nhận qua thư • chừa ô trống";
    String quota=good.cap()>0?PactStore.quotaText(info,buyId):good.ticket()?"Vé giữ nguyên đơn giá":"5+ giảm 5% • 20+ giảm 10%";
    TradePanel32.buttons(this,p,mx,my);
    if(error.isEmpty()&&height>=145)p.label(quota,x+12,y+88,width-24,gold);
   }
   p.label(!pending.isEmpty()?warn:value.isEmpty()?hint:input+"_",x+14,y+70,width-28,paper);
   p.label(bid&&!quote.equals(price())?"Giá đã đổi • chọn lại":error,x+12,y+88,width-24,0xffff8981);
   if(!profileOwnsSummary&&info.length>=4&&height>=158)p.label(profileField(info,1),x+12,y+104,width-24,ice);
   if(item!=null&&height>=183){
    p.label("Phôi • "+item.base().replace('_',' '),x+12,y+120,width-24,gold);
    p.label("Nhận qua thư • chừa 1 ô trống",x+12,y+134,width-24,paper);
   }
   }
   for(int i=0;i<2;i++){var rect=footer(2,i);frame(p,rect.x,rect.y,rect.w,rect.h,i==0?glow:0xff482934);}
   p.label("‹ Quay lại",x+16,b-24,width/2-24,paper);
   p.label(pending.isEmpty()?"Tiếp tục ›":"Xác nhận",x+width/2+12,b-24,width/2-24,gold);return;
  }
  p.rect(x+6,y+22,width-12,16,0xff1b314c);
  p.rect(x+6,y+22,2,16,ice);PactGlyph.drawThin(p,9,x+10,y+25,ice);
  p.label(query.isEmpty()?"Gõ tên để tìm":query+"_",x+25,y+26,width-38,paper);
  if(gearGroups())paintGearGroups(p,x,y,width);
  else if(!deck())Strip33.draw(this,p,x+6,y+42,width-12);
  if(towerGroups())paintTowerGroups(p,x,y,width);
  if(mx!=lastMouseX||my!=lastMouseY){if(lastMouseX!=Integer.MIN_VALUE)cursor=-1;lastMouseX=mx;lastMouseY=my;}
  int hover=cursor>=0?cursor:hit(mx,my);
  rightSidebar(p,mx,my,hover>=0&&hover<shownRows.size()?shownRows.get(hover):null);
  if(deck())deckDraw(p,hover);else for(int k=0;k<capacity;k++){
   int id=startIndex()+k;if(id>=shownRows.size())break;
   Entry e=shownRows.get(id);
   int a=x+6+k%cols*cw,t=y+gridTop()+k/cols*ROW_STEP,cardW=cw-COLUMN_GAP;
   boolean blocked=travelDisabled(e.cmd());
   boolean focus=id==hover&&!blocked;
   boolean node=tab==1&&e.cmd().startsWith("khue jobskill ");

   boolean read=e.cmd().startsWith("@info");
   Trim33.tile(p,a,t,cardW,CARD_HEIGHT,focus,read,blocked,pinned.contains(e.cmd()));
   int tier=e.tab()==0?homeTab(e):e.cmd().startsWith("@wheel")?switch(Pact.num(e.cmd().substring(6))){case 0->29;case 1->14;case 4->1;case 5->34;case 9->28;default->36;}:e.tab();
   int accent=tier>=25&&tier<=28?PactInspect.colors[tier-25]:edge;
   if(focus)p.rect(a,t+3,2,16,ice);
   int labelInset=24;
   if(!PactAtlasIcons.draw(p,e,a+4,t+3,focus?gold:ice)){
    int sid=skillId(e);
    if(node&&sid>=1&&sid<=5){var meta=jobMeta.get(sid);if(meta!=null)SkillGlyph.draw(new Royal(p.g),meta.kit(),sid-1,a+5,t+5,Badge.colors[sid-1]);else SkillGlyph.draw(new Royal(p.g),e.label(),sid-1,a+5,t+5,Badge.colors[sid-1]);}
    else if(equipmentSlot(e)>=0){
     var slot=net.minecraft.world.entity.EquipmentSlot.values()[equipmentSlot(e)];
     var gear=Minecraft.m_91087_().f_91074_.m_6844_(slot);
     if(!gear.m_41619_())p.g.m_280480_(gear,a+4,t+3);else PactGlyph.drawThin(p,16,a+6,t+6,ice);
    }else PactGlyph.drawThin(p,Trim33.glyph(e,read),a+6,t+6,focus?gold:ice);
   }
   if(pinned.contains(e.cmd()))p.rect(a+4,t+18,5,1,gold);
   var recipe=recipes.get(e.cmd());
   var skill=skillInfo.get(skillId(e));
   var peek=PactAtlasPeek.detail(e,info);
   String title=towerLanding()&&e.cmd().equals(PactMenuHub.ENTRY)?"Solo • Ghép đội • Xem tầng":skill!=null?skill.name():peek!=null?peek.title():recipe!=null?recipe.name():label(e);
   String badge=skill!=null&&skill.lines().get(0).startsWith("Bậc ")?skill.lines().get(0).split(" ")[1]:peek!=null?peek.count():recipe!=null?recipe.price():"";
   if(node){
    var meta=jobMeta.get(skillId(e));
    if(meta!=null){
     if(cardW>=108){
      int end=a+cardW-4,begin=a+labelInset,avail=end-begin;
      String rank="Bậc "+meta.rank()+"/"+meta.max(),action=SkillUpgradeView.action(meta.rank(),meta.max(),meta.action());
      int rankWidth=Math.min(avail/2,Math.max(26,p.font.m_92895_(rank)+3));
      fitted(p,title,begin,t+3,avail-rankWidth-3,focus?gold:paper);
      fitted(p,rank,end-rankWidth,t+3,rankWidth,paper);
      String summary=SkillUpgradeView.summary(meta.kit(),skillId(e)-1,meta.rank());
      if(avail>=126)summary+=" · Chi tiết";
      int actionWidth=Math.min(avail/2,Math.max(35,p.font.m_92895_(action+" ›")+4));
      fitted(p,summary,begin,t+12,avail-actionWidth-3,ice);
      fitted(p,action+" ›",end-actionWidth,t+12,actionWidth,meta.canUpgrade()?0xff83efaa:gold);
      if(focus)p.hint="Bấm • Xem chi tiết "+title;
      continue;
     }
     badge=SkillUpgradeView.action(meta.rank(),meta.max(),meta.action());
    }
   }
   int badgeWidth=badge.isEmpty()?0:p.font.m_92895_(badge)+10;
   // On narrow windows the complete price remains in the preview.
   if(badgeWidth>cardW-58){title=label(e);badgeWidth=0;}
   int tw=cardW-labelInset-6-badgeWidth;
   int ink=blocked?0xffa2a0ab:focus?gold:read?ice:paper;
   boolean split=false;
   int slot=tab==16?equipmentSlot(e):-1;
   var player=Minecraft.m_91087_().f_91074_;
   if(slot>=0&&slot<net.minecraft.world.entity.EquipmentSlot.values().length&&player!=null){
    var stack=player.m_6844_(net.minecraft.world.entity.EquipmentSlot.values()[slot]);
    title=PactGearDetail.SLOTS[slot]+" • "+(stack.m_41619_()?"Trống":stack.m_41786_().getString());
    if(tw>=94&&stack.m_41763_()&&stack.m_41776_()>0){
     split=true;int max=stack.m_41776_(),cur=Math.max(0,max-stack.m_41773_()),pct=(int)(100L*cur/max);
     int tint=pct<=Royal.val("wear.red",10)?0xffff737d:pct<=Royal.val("wear.yellow",20)?gold:ice;
     String item=title,stat=cur+"/"+max+"  "+pct+"%";
     int space=Math.min(tw-21,p.font.m_92895_(stat)+3);
     fitted(p,item,a+labelInset,t+3,tw,focus?gold:paper);
     fitted(p,stat,a+labelInset,t+12,space,tint);
     int length=tw-space-3,start=a+labelInset+space+3;
     p.rect(start,t+14,length,3,0xff3c4e64);p.rect(start,t+14,Math.max(cur>0?1:0,(int)(length*(double)cur/max)),3,tint);
     if(focus)p.hint=title;
    }
   }
   if(!split&&node&&skillId(e)>=1&&skillId(e)<=5&&tw>54){
    int indexSkill=skillId(e)-1;var f=Royal.wire();
    if(f.length>=16&&title.equals(f[3+indexSkill*2])){
     var inf=Badge.detail(indexSkill,title);
     if(inf.length==5){
      fitted(p,title,a+labelInset,t+3,tw,ink);
      fitted(p,inf[2]+" MP  ·  "+inf[3]+"s",a+labelInset,t+12,tw,Badge.colors[indexSkill]);split=true;
     }
    }
   }
   if(!split&&p.font.m_92895_(title)*.85>tw&&tw>=52){
    int pivot=-1,score=Integer.MAX_VALUE;
    for(int i=1;i<title.length()-1;i++)if(title.charAt(i)==' '){
     int span=Math.max(p.font.m_92895_(title.substring(0,i)),p.font.m_92895_(title.substring(i+1)));
     if(span<score){score=span;pivot=i;}}
    if(pivot>0){fitted(p,title.substring(0,pivot),a+labelInset,t+3,tw,ink);
     fitted(p,title.substring(pivot+1),a+labelInset,t+12,tw,focus?gold:ice);split=true;}
    if(focus&&score*.74>tw)p.hint=title;
   }
   if(!split)fitted(p,title,a+labelInset,t+7,tw,ink);
   if(tab==30&&badgeWidth==0&&tw>95)fitted(p,"›",a+cardW-10,t+7,8,focus?gold:ice);
   if(badgeWidth>0)p.label(badge,a+cardW-badgeWidth-3,t+7,badgeWidth-4,focus?ice:gold);
  }
  if(!deck()&&!bindingSkills&&query.isBlank()&&page==0&&last()==0&&width>=326&&
     (tab==1&&shownRows.size()<=2||gearGroups()&&gearGroup==0&&shownRows.size()==6)){
   int rowEnd=y+gridTop()+((shownRows.size()+cols-1)/cols)*ROW_STEP;
   if(b-54-rowEnd>=62)summaryStrip(p,x+6,rowEnd+3,width-12,tab==1);
  }
  if(shownRows.isEmpty())p.label(tab==23?"Bấm giữa trên một mục để ghim":tab==24?"Chưa dùng thao tác nào":gearGroups()&&gearGroup==0?"Chưa có trang bị • Đợi đồng bộ hoặc mặc đồ":"Không tìm thấy • Esc xóa",x+10,y+gridTop(),width-20,gold);
  if(detail==0&&height>215&&b-47>=y+gridTop()+Math.min(capacity/cols,(Math.max(0,shownRows.size()-startIndex())+cols-1)/cols)*ROW_STEP-5){
   p.rect(x+6,b-47,width-12,25,0xff132a42);p.rect(x+6,b-47,1,25,ice);
  }
  if(hover<0&&!profileOwnsSummary){
   p.label(info.length>=4?profileField(info,1):versionTitle()+" • Bấm giữa để ghim",x+8,b-42,width-16,gold);
   p.label(info.length>=4?(tab==8&&!profileField(info,3).isEmpty()?profileField(info,3):profileField(info,2)):PactKeys.menuBinding()+" • Tinh bàn Khế Ước",x+8,b-31,width-16,ice);
  }
  if(detail==0&&hover>=0&&hover<shownRows.size()){
   Entry e=shownRows.get(hover);
   if(equipmentSlot(e)>=0){
    int slot=equipmentSlot(e);
    var player=Minecraft.m_91087_().f_91074_;
    var stack=player==null?null:player.m_6844_(net.minecraft.world.entity.EquipmentSlot.values()[slot]);
    var summary=equipmentText(slot,stack,PactGearDetail.detail(info,slot));
    p.label(summary.title(),x+8,b-42,width-16,gold);
    p.label(summary.hint(),x+8,b-31,width-16,ice);
   }else if(skillId(e)>0&&skillInfo.get(skillId(e))!=null){
    var d=skillInfo.get(skillId(e));
    p.label(d.lines().size()>1?d.lines().get(1):d.name(),x+8,b-42,width-16,gold);
    var meta=jobMeta.get(skillId(e));
    p.label((meta==null?"":meta.action+" • ")+"Bấm để xem đủ chỉ số",x+8,b-31,width-16,ice);
   }else{
   var peek=PactAtlasPeek.detail(e,info);
   if(peek!=null){
    p.label(peek.lines().get(0),x+8,b-42,width-16,gold);
    String bottom=e.tab()==3?peek.lines().get(1)+" • "+peek.lines().get(3):peek.lines().get(1);
    p.label(bottom,x+8,b-31,width-16,ice);
   }else{
   p.label(e.label(),x+8,b-42,width-16,gold);
   var item=recipes.get(e.cmd());
   String hint=item!=null?item.stats():switch(e.cmd()){
    case "trigger i2 set 100","trigger i2 set 101","trigger i2 set 102","trigger i2 set 106","trigger i2 set 107"->"Chỉ chọn một lần trong 18s nghỉ";
    case "trigger i2 set 103","trigger i2 set 104","trigger i2 set 105"->"Đọc câu đố trong chat • đúng ấn +2 Tinh sa";
    case "trigger i2 set 95","trigger i2 set 96","trigger i2 set 97","trigger i2 set 98","trigger i2 set 99"->"Chọn ở Overworld trước khi mở hầm";
    case "trigger i2 set 62"->"Sẵn sàng • Overworld • trong 8 ô";
    case "trigger i2 set 63"->"Rời hầm sẽ mất thưởng phòng hiện tại";
    case "trigger i2 set 51"->"Giá dẫn đầu + 5 Tinh sa • giữ tiền tới khi kết thúc";
    case "trigger i2 set 23"->"Vân Mây • trong 40 ô • đánh trúng thủ vệ";
    case "trigger i2 set 1"->"Trống ô túi chính để tự nhận thư";
    default->PactInspect.hint(e);
   };
   if(info.length>20&&e.cmd().matches("khue mac [123]")){
    var sets=info[20].split("[|]");int index=e.cmd().charAt(9)-49;
    if(index<sets.length)hint=sets[index];
   }
   p.label(hint,x+8,b-31,width-16,ice);
   }
   }
  }
  p.rect(x+6,b-19,width-12,15,0xff162e47);
  p.rect(x+6,b-19,2,15,ice);
  int pagerHover=MenuFrame.pageAt(x,b,width,mx,my);
  if(pagerHover==0||pagerHover==1&&page>0||pagerHover==2&&page<last()){
   var button=MenuFrame.pager(x,b,width,pagerHover);p.rect(button.x(),button.y(),button.w(),button.h(),glow);
  }
  p.rect(r-103,b-19,1,15,edge);
  p.label("‹ Trang chính",x+10,b-16,width/2-14,paper);
  p.label("‹",r-95,b-16,14,page>0?gold:Royal.D);p.label((page+1)+" / "+(last()+1),r-77,b-16,50,paper);p.label("›",r-21,b-16,14,page<last()?gold:Royal.D);
 }
 // Read-only summary uses free space only; never covers a grid entry or the footer.
 void summaryStrip(PactOverlay p,int x,int y,int w,boolean skills){
  var player=Minecraft.m_91087_().f_91074_;if(player==null)return;
  var u=new Royal(p.g);
  int count=skills?5:6,used=0;
  String[] data=Royal.wire();
  p.rect(x,y,w,57,0xff0e2137);
  p.rect(x,y,w,1,0xff335068);
  p.label(skills?"PHÍM KỸ NĂNG":"ĐỘ BỀN TRANG BỊ",x+7,y+5,w-114,gold);
  for(int i=0;i<count;i++){
   int left=x+5+(w-10)*i/count,right=x+5+(w-10)*(i+1)/count,cell=right-left-3;
   p.rect(left,y+18,cell,34,0xff172f48);
   if(skills){
    String key=PactKeys.binding(i),name=Royal.at(data,3+i*2);
    boolean assigned=data.length>=16&&Pact.num(data[4+i*2])>=0&&!name.isBlank()&&!name.equals("—");
    p.label(key,left+5,y+23,cell-10,ice);
    p.label(assigned?name:data.length<16?"Đồng bộ…":"Chưa gán",left+5,y+37,cell-10,assigned?paper:Royal.D);
    if(assigned)used++;
   }else{
    var item=player.m_6844_(Profile34.slots[i]);
    p.label(Rows35.names[i],left+4,y+22,cell-7,Royal.D);
    if(item.m_41619_()){p.label("—",left+5,y+36,cell-9,0xff869bb2);continue;}
    used++;
    p.g.m_280480_(item,left+2,y+32);
    if(item.m_41763_()&&item.m_41776_()>0){
     int max=item.m_41776_(),v=(int)(100L*(max-item.m_41773_())/max);
     int color=v<=Royal.val("wear.red",10)?Royal.R:v<=Royal.val("wear.yellow",20)?gold:ice;
     p.label(v+"%",left+20,y+35,cell-21,color);
     u.bar(left+3,y+48,cell-6,2,v,100,color);
    }
   }
  }
  String total=skills&&data.length<16?"Đang đồng bộ":used+" / "+count;
  p.label(total,x+w-7-p.font.m_92895_(total),y+5,99,ice);
 }
 void pick(Entry e){
  if(tab==PactMenuHub.TAB&&e.cmd().startsWith("@maya: ")){
   String op=e.cmd().substring(7);
   if(Set.of("dao","rung","trove").contains(op)){choice=e;pending="hoi "+op;value="";error="";}return;
  }
  if(e.cmd().equals("hoi scmap")){
   navigate(20);pick(entry(20,PactTowerView.PREVIEW,"Dự báo tầng"));return;
  }
  if(towerLanding()&&e.cmd().startsWith("@tower: ")){
   String a=e.cmd().substring(8);
   if(MenuFrame.towerAction(a)){choice=e;pending="hoi "+a;value="";error="";}return;
  }
  if(PactWorldExploreScreen.ENTRY.equals(e.cmd())){PactWorldExploreScreen.open(this);return;}
  if(PactCollectionPage.ENTRY.equals(e.cmd())){PactCollectionScreen.open(this);return;}
  if(TradePanel32.action(this,e.cmd()))return;
  if(e.cmd().equals("@studio32")){Minecraft.m_91087_().m_91152_(new Studio32(this));return;}
  if(e.cmd().equals(PactTowerView.PREVIEW)){
   choice=null;pending="";towerTitle="DỰ BÁO THÁP 3.0";towerResult="";towerOffset=0;towerPreview=true;refresh();return;
  }
  if(e.cmd().equals(PactTowerView.RISK)){
   var v=PactTowerView.profile(PactWire.profile);
   if(v==null||!v.riskAvailable()||System.nanoTime()-PactWire.updated>9000000000L){
    choice=null;pending="";towerTitle="LIỀU LĨNH • ĐIỀU KIỆN";towerResult="";towerOffset=0;towerPreview=true;refresh();return;
   }
   choice=e;pending="hoi thu";value="";error="";return;
  }
  if(e.cmd().equals(PactGiftScreen.ENTRY)){PactGiftScreen.open(this);return;}
  if(e.cmd().equals("@appraisal")){PactAppraisalScreen.open(this);return;}
  if(e.cmd().equals(PactCosmeticCatalog.ENTRY)){PactCosmeticScreen.open(this);return;}
  String cmd=e.cmd();
  if(cmd.startsWith("khue travel ")&&PactTravel.command(cmd.substring(5))){
   if(travelDisabled(cmd))return;
   if(cmd.equals("khue travel set")){choice=e;pending=cmd;error="Xác nhận đặt nhà tại chỗ đang đứng. Vị trí cũ sẽ bị thay.";return;}
   submitTravel(cmd);return;
  }
  if(cmd.equals("khue ping")){
   if(Minecraft.m_91087_().m_91403_()!=null)PactWire.requestMapPing();
   else{result="Chưa kết nối máy chủ";noticeUntil=System.nanoTime()+4000000000L;}
   return;
  }
  if(tab==1&&cmd.startsWith("khue evo ")){
   if(cmd.endsWith(" 0")){result=e.label();noticeUntil=System.nanoTime()+4000000000L;return;}
   var link=Minecraft.m_91087_().m_91403_();
   if(link!=null){link.m_246623_(cmd);refresh();}
   return;
  }
  if(tab==1&&cmd.equals(RESET_JOB)){
   if(canResetJob()){choice=e;pending="";error="";}
   return;
  }
  if(tab==1&&cmd.startsWith("khue jobskill ")){
   choice=e;selectedSkillQuote=liveSkillQuote(skillId(e));pending="";skillScroll=skillScrollMax=0;return;
  }
  if(tab==1&&cmd.equals("@bindOpen")){bindingSkills=true;bindingChoice=0;query="";page=0;cursor=-1;filter();return;}
  if(tab==1&&bindingSkills&&cmd.equals("@bindBack")){back();return;}
  if(tab==1&&bindingSkills&&cmd.startsWith("@bindSkill")){
   bindingChoice=Pact.num(cmd.substring(10));query="";page=0;cursor=-1;filter();return;
  }
  if(tab==1&&bindingSkills&&cmd.startsWith("@bindTo")){
   int slot=Pact.num(cmd.substring(7));
   if(!PactSkillSlots.active(bindingChoice)||slot<1||slot>PactSkillSlots.COUNT)return;
   var link=Minecraft.m_91087_().m_91403_();
   if(link==null){result="Chưa kết nối máy chủ";noticeUntil=System.nanoTime()+4000000000L;return;}
   var meta=jobMeta.get(bindingChoice);
   if(meta==null)return;
   PactWire.jobRequest(1,meta.kit,bindingChoice,slot);
   bindingChoice=0;page=0;cursor=-1;filter();refresh();
   return;
  }
  if(cmd.equals(PactTreeScreen.ENTRY)){Minecraft.m_91087_().m_91152_(new PactTreeScreen(this));return;}
  if(cmd.startsWith("@feature")){group(Integer.parseInt(cmd.substring(8)));return;}
  int target=PactFeature.menu(PactFeature.id(cmd));
  if(target>=0){group(target);return;}
  if(cmd.equals("khue vuondao 3")||cmd.equals("khue vuondao 1")){
   var c=Minecraft.m_91087_().m_91403_();
   if(c!=null)c.m_246623_(cmd);
   result=cmd.endsWith("1")?"Đến Mây Đào để mở bảng việc":"Đến làng Mây Đào để mở hải đồ";noticeUntil=System.nanoTime()+4000000000L;return;
  }
  if(cmd.equals(PactLegacyCrates.ENTRY)){
   result="";
   if(!PactMenuHub.journal(this,"vbboxes")){status="Đang chờ dữ liệu rương Vạn Bảo • bấm lại sau";noticeUntil=System.nanoTime()+4000000000L;}
   return;
  }
  if(cmd.equals(PactMenuHub.ENTRY)){navigate(PactMenuHub.TAB);return;}
  if(cmd.equals("@mayaDetails")&&tab==PactMenuHub.TAB){
   result="";if(!PactMenuHub.open(this)){status="Đang chờ dữ liệu Mây Đào • bấm lại sau";noticeUntil=System.nanoTime()+4000000000L;}
   return;
  }
  if(cmd.equals(DIRECTORY)){directory=true;page=0;cursor=-1;filter();return;}
  if(cmd.startsWith("@wheel")){int next=Pact.num(cmd.substring(6));wheel=orbitType(next)?next:-1;cursor=-1;page=0;filter();return;}
  if(cmd.equals("@odds36")){if(orbitType(wheel)){oddsView=wheel<2?wheel:wheel+1;orbitGradePage=orbitPrizePage=0;}return;}
  int equip=equipmentSlot(e);if(equip>=0){gearSlot=equip;gearScroll=0;gearMaxScroll=0;return;}
  if(cmd.startsWith("@info")){if(!cmd.startsWith("@infoBind")){readingDetail=e;skillScroll=skillScrollMax=0;}return;}
  if(cmd.startsWith("@")){
   switch(cmd){
    case "@mode"->mode=(mode+1)%3;
    case "@alpha"->alpha=(alpha+1)%4;
    case "@size"->size=(size+1)%3;
    case "@move"->{moving=true;return;}
    case "@reset"->{prefs.keySet().removeIf(k->k.toString().matches("r?[xy][0-3]"));size=mode=1;alpha=2;hidden=0;}
    default->{if(cmd.startsWith("@hide"))hidden^=1<<(cmd.charAt(5)-48);else{navigate(Integer.parseInt(cmd.substring(1)));return;}}
   }
   PactOverlay.lastW=0;save();return;
  }
  if(cmd.matches("khue menu ([1-9]|1[012])")){navigate(Integer.parseInt(cmd.substring(10)));return;}
  int tower=PactTowerMenu.request(cmd);
  if(tower!=0&&!PactTowerMenu.confirm(tower)){openTowerResult(e.label(),tower);return;}
  choice=e;skillScroll=skillScrollMax=0;
  selectedShopToken=(cmd.startsWith("khue mua ")||cmd.startsWith("khue quay "))?PactStore.quoteToken(PactWire.profile):"";
  if(secrets()){secretOffset=0;secretSelected=-1;value="";pending="";error="";return;}
  if(cmd.startsWith("khue quay "))choice=entry(29,cmd,PactOrbit.names[PactOrbit.type(Pact.num(cmd.split(" ")[2]))]+" "+e.label());
  value="";error="";pending=Objects.toString(resolve(cmd,""),"");
  if(cmd.equals("trigger i2 set 51"))quote=price();
  if(cmd.matches("khue tinh33 (?:[238]|3[45])"))quote=PactWire.profile.length>22?PactWire.profile[22]:"";
  if(cmd.equals("khue anthu")||quick(cmd)||PactMenuFlow.readOnly(cmd)||cmd.startsWith("khue nova "))submit();
 }
 boolean travelInCloud(){
  var level=(net.minecraft.world.level.Level)(Object)Minecraft.m_91087_().f_91073_;
  return level!=null&&PactTravel.CLOUD.equals(level.m_46472_().m_135782_().toString());
 }
 boolean travelDisabled(String cmd){
  return cmd.equals("khue travel enter")&&travelInCloud()||
         cmd.equals("khue travel exit")&&!travelInCloud();
 }
 void submitTravel(String cmd){
  if(travelSerial!=0)return;
  var link=Minecraft.m_91087_().m_91403_();
  if(link==null){result="Chưa kết nối máy chủ.";noticeUntil=System.nanoTime()+8_000_000_000L;return;}
  travelSerial=PactWire.nextMenu();long now=System.nanoTime();
  result="Đang chờ xác nhận…";travelUntil=noticeUntil=now+8_000_000_000L;
  link.m_246623_("khue menuresult "+travelSerial+" "+cmd.substring(5));
 }
 long lastSubmit;
 void submit(){
  long pressedAt=System.nanoTime();
  if(lastSubmit!=0&&pressedAt-lastSubmit<350000000L)return;
  if(Minecraft.m_91087_().m_91403_()==null){error="Chưa kết nối máy chủ";return;}
  if(Royal.profileStale()){
   result="Đang đồng bộ • vui lòng thử lại";noticeUntil=pressedAt+2000000000L;
   if(refreshAt-pressedAt<4000000000L)refresh();
   return;
  }
  lastSubmit=pressedAt;
  if(resetJobChoice()){
   if(!canResetJob()||PactWire.skillPurchase.waiting())return;
   if(Minecraft.m_91087_().m_91403_()==null){result="Chưa kết nối máy chủ";noticeUntil=System.nanoTime()+4000000000L;return;}
   choice=null;pending="";
   PactWire.jobRequest(2,resetKit(),0,0);
   return;
  }
  if(jobChoice()){
   int id=skillId(choice);var live=liveSkillQuote(id);
   if(!PactWire.skillPurchase.start(selectedSkillQuote,live,pressedAt)){
    result=PactWire.skillPurchase.waiting()?"Đang chờ biên nhận • không bấm nâng lại":PactSkillQuote.STALE;
    noticeUntil=pressedAt+4_000_000_000L;return;
   }
   PactWire.jobRequest(5,live.data().kit(),id,live.token());
   return;
  }
  if(choice==null)return;
  if(tab==PactMenuHub.TAB&&choice.cmd().startsWith("@maya: ")){
   var mc=Minecraft.m_91087_();String op=choice.cmd().substring(7);
   if(!Set.of("dao","rung","trove").contains(op)||HudLink.current==null||!pending.equals("hoi "+op)){error="Trạng thái chưa đồng bộ";return;}
   choice=null;pending="";rememberPage();mc.m_91152_(null);mc.m_91403_().m_246623_("hoi "+op);return;
  }
  if(towerLanding()&&choice.cmd().startsWith("@tower: ")){
   String op=choice.cmd().substring(8);var f=HudLink.current;
   if(!MenuFrame.towerAction(op)||f==null||!pending.equals("hoi "+op)){error="Trạng thái máy chủ chưa sẵn sàng";return;}
   if(op.equals("nhanh")){
    String blocked=PactTowerMenu.soloBlock(f.floor(),f.job(),f.group().waiting(),f.group().replay());
    if(!blocked.isBlank()){error=blocked;return;}
   }
   // Revalidate the available action from the current authoritative snapshot before sending.
   filter();if(shownRows.stream().noneMatch(e->e.cmd().equals(choice.cmd()))){error="Trạng thái đã đổi • hãy quay lại";return;}
   var mc=Minecraft.m_91087_();choice=null;pending="";rememberPage();
   if(Set.of("nhanh","vao","tiep","san","ve","phuc").contains(op))mc.m_91152_(null);
   mc.m_91403_().m_246623_("hoi "+op);refreshAt=0;return;
  }
  if(choice.cmd().equals(PactTowerView.RISK)){
   var v=PactTowerView.profile(PactWire.profile);var mc=Minecraft.m_91087_();
   if(!pending.equals("hoi thu")||v==null||!v.riskAvailable()||System.nanoTime()-PactWire.updated>9000000000L||mc.m_91403_()==null){
    error="Điều kiện đã đổi • mở lại dự báo";refresh();return;
   }
   choice=null;pending="";rememberPage();mc.m_91152_(null);mc.m_91403_().m_246623_("hoi thu");return;
  }
  if(choice.cmd().equals("khue travel set")){choice=null;pending="";error="";submitTravel("khue travel set");return;}
  int tower=PactTowerMenu.request(pending);
  if(tower!=0){openTowerResult(choice.label(),tower);return;}
  if(pending.isEmpty()){
   String cmd=resolve(choice.cmd(),value);
   if(cmd==null||cmd.length()>(cmd.startsWith("sao ")?68:150)){error="Kiểm tra tên, số hoặc nội dung";
    if(choice.cmd().endsWith(" #")&&!choice.cmd().endsWith("# #")){
     String op=choice.cmd().replaceFirst("^khue ","").replace(" #","");
     error="Nhập số từ "+(valid(op,0)?0:1)+" đến "+limit(op);
    }return;}
   pending=cmd;error="";return;
  }
  if(pending.matches("khue mua [0-9]{1,3} [0-9]{1,2}")){
   var parts=pending.split(" ");int item=Pact.num(parts[2]),qty=Pact.num(parts[3]),cost=PactStore.total(item,qty);
   String live=PactStore.quoteToken(PactWire.profile);
   if(cost<=0||selectedShopToken.isEmpty()||!selectedShopToken.equals(live)){
    error="Báo giá đã đổi • chọn lại món";refresh();return;
   }
   pending+=" "+selectedShopToken+" "+cost;
  }
  if(pending.matches("khue quay [0-9]{1,2} [0-9]{1,2}(?: [0-9]{1,10})?")){
   var parts=pending.split(" ");int mode=Pact.num(parts[2]),count=Pact.num(parts[3]),cost=PactOrbit.payment(mode,count);
   if(cost<=0||selectedShopToken.isEmpty()||!selectedShopToken.equals(PactStore.quoteToken(PactWire.profile))){
    error="Báo giá vòng quay đã đổi • chọn lại";refresh();return;
   }
   if(parts.length==4)pending+=" -1";
   pending+=" "+selectedShopToken+" "+cost;
  }
  if(pending.matches("khue tinh33 (?:[238]|3[45])")){
   var profile=PactWire.profile;
   if(profile.length<=22||quote.isEmpty()||!quote.equals(profile[22])){error="Mở lại Thức tỉnh và chọn lại món";return;}
   pending+=" "+quote;
  }
  if(pending.equals("trigger i2 set 51")){
   if(quote.isEmpty()||!quote.equals(price())){error="Phiên hoặc giá đã đổi • chọn lại";return;}
   pending="khue gia "+quote;
  }
  rememberPage();
  var mc=Minecraft.m_91087_();String cmd=pending,label=choice.label();
  if(pinnable(choice)&&!saved("recent").stream().findFirst().orElse("").equals(choice.cmd()))remember("recent",stored(choice),false);
  pending="";choice=null;
  if(cmd.startsWith("trigger ")){
   int id=PactFeature.id(cmd);
   if(PactFeature.group(id)<0){result="Tính năng đã ngừng";noticeUntil=System.nanoTime()+4000000000L;}
   else sendFeature(id);
   return;
  }
  if(PactMenuFlow.desk(cmd)&&PactMenuHub.journal(this,cmd.substring(4)))return;
  // The wheel has its own animation and receipt; do not cover it with generic feedback.
  if(cmd.startsWith("khue quay ")){
   if(mc.m_91403_()!=null)mc.m_91403_().m_246623_(cmd);
   else{result="Chưa kết nối máy chủ";noticeUntil=System.nanoTime()+4000000000L;}
   refreshAt=System.nanoTime()+5000000000L;return;
  }
  long now=System.nanoTime();
  boolean tracked=PactMenuFlow.tracked(cmd)&&mc.m_91403_()!=null;
  if(menuFlow.waiting(now))return;
  int serial=tracked?PactWire.nextMenu():0;
  if(!(tracked?menuFlow.beginTracked(label,serial,now):menuFlow.begin(label,now)))return;
  towerOffset=0;towerLineCount=0;
  if(mc.m_91403_()==null){menuFlow.reply("Chưa kết nối máy chủ.",now);return;}
  PactWire.reply=null;
  mc.m_91403_().m_246623_(tracked?"khue menuresult "+serial+" "+cmd.substring(5):cmd);
  refreshAt=now+5000000000L;
 }
 void back(){
  if(readingDetail!=null){readingDetail=null;return;}
  if(gearSlot>=0){closeGear();return;}
  if(showingResult()){closeTowerResult();return;}
  if(moving){moving=false;lastW=0;save();}
  else if(oddsView>=0){oddsView=-1;}
  else if(secrets()&&secretSelected>=0){secretSelected=-1;error="";}
  else if(choice!=null){choice=null;pending="";}
  else if(tab==1&&bindingSkills){if(bindingChoice>0)bindingChoice=0;else bindingSkills=false;query="";page=0;cursor=-1;filter();}
  else if(!query.isEmpty()){query="";page=0;filter();}
  else if(towerLanding()&&towerGroup!=0){groupTower(0);}
  else if(featureGroup>0){group(0);}
  else if(directory){directory=false;page=0;filter();}
  else if(tab==29&&wheel>=0){wheel=-1;page=0;filter();}
  else if(!trail.isEmpty()){
   restoreLocation(trail.pop());
  }else if(tab!=0){rememberPage();select(0);}
  else {rememberPage();Minecraft.m_91087_().m_91152_(null);}
 }
 boolean leaveCurrentFeature(){
  if(readingDetail!=null){readingDetail=null;return true;}
  if(gearSlot>=0){closeGear();return true;}
  trail.clear();
  if(showingResult()){closeTowerResult();return true;}
  if(moving){moving=false;drag=-1;lastW=0;save();return true;}
  if(featureGroup>=0&&choice==null){if(featureGroup>0)group(0);else{select(0);directory=true;filter();}return true;}
  if(directory&&choice==null){directory=false;page=0;filter();return true;}
  if(choice!=null||oddsView>=0||wheel>=0){
   boolean resetWheel=tab==29&&(oddsView>=0||wheel>=0);
   choice=null;pending="";value="";quote="";error="";secretSelected=-1;secretOffset=0;cursor=-1;
   oddsView=-1;wheel=-1;
   if(resetWheel){page=0;filter();}
   return true;
  }
  return false;
 }
 void escape(){
  if(towerLanding()&&towerGroup==0&&trail.isEmpty()&&query.isEmpty()&&choice==null&&!showingResult()){rememberPage();Minecraft.m_91087_().m_91152_(null);return;}
  if(tab!=0||directory||!query.isEmpty()||featureGroup>=0||choice!=null){back();return;}
  if(tab==1&&bindingSkills){back();return;}
  if(!leaveCurrentFeature()){rememberPage();Minecraft.m_91087_().m_91152_(null);}
 }
 record Footer(int x,int y,int w,int h){
  boolean contains(int px,int py){return px>=x&&px<x+w&&py>=y&&py<y+h;}
 }
 Footer footer(int n,int i){
  int cell=(width-16)/3;
  int x=n==2?(i==0?8:width/2+4):8+cell*i;
  return new Footer(left+x,top+height-32,n==2?width/2-12:cell-3,24);
 }
 int hitFooter(int x,int y,int n){
  for(int i=0;i<n;i++)if(footer(n,i).contains(x,y))return i;
  return -1;
 }
 public boolean m_6375_(double ax,double ay,int button){
  if(screenW!=f_96543_||screenH!=f_96544_)geometry(f_96543_,f_96544_);
  if(button==0&&TradePanel32.buttons(this,null,(int)ax,(int)ay))return true;
  int x=(int)ax,y=(int)ay;
  if(button==0&&choice==null&&!moving&&!showingResult()&&gearSlot<0&&readingDetail==null&&!Desk.home(this)&&tab!=38&&oddsView<0){
   if(gearGroups()&&y>=top+42&&y<top+59&&x>=left&&MenuFrame.groupAt(left,top,width,3,x,y)<0)return true;
   if(towerGroups()&&y>=top+57&&y<top+73&&x>=left&&MenuFrame.groupAt(left,top,width,4,x,y)<0)return true;
   if(y>=top+height-20&&y<top+height&&x>=left&&MenuFrame.pageAt(left,top+height,width,x,y)<0)return true;
  }
  pendingRestore=null;cursor=-1;selectionInvalidated=false;
  if(button==0&&rail>0&&!moving&&x>=left-rail&&x<left&&y>=top&&y<top+height){
   int row=railRowAt(height,y-top);
   if(row>=0&&x>=left-rail+4&&x<left-7)switchTab(shortcuts[railOffset+row]);
   else if(x>=left-rail+4&&x<left-7&&railCount(height)<shortcuts.length&&y>=top+height-21&&y<top+height-3)scrollRail(x<left-rail/2?-1:1);
   return true;
  }
  if(Desk.home(this)){
   if(button==0&&x>=left&&x<left+width&&y>=top&&y<top+20&&x>=left+width-46){
    if(x>=left+width-24)escape();else switchTab(0);return true;
   }
   return new Desk(this,null,x,y).click(button);
  }
  if(button==1){back();return true;}
  if(readingDetail!=null){
   if(button==0&&x>=left&&x<left+width&&
      (y>=top+height-26&&y<top+height||y>=top&&y<top+20&&x>=left+width-24))back();
   return true;
  }
  if(gearSlot>=0){
   if(button==0&&x>=left&&x<left+width&&
     (y>=top+height-26&&y<top+height||y>=top&&y<top+20&&x>=left+width-24))closeGear();
   return true;
  }
  if(showingResult()){
   if(button==0&&x>=left&&x<left+width){
    if(y>=top&&y<top+20&&x>=left+width-24){rememberPage();Minecraft.m_91087_().m_91152_(null);}
    else if(y>=top&&y<top+20&&x>=left+width-46)switchTab(0);
    else if(y>=top+height-24&&y<top+height)back();
   }
   return true;
  }
  if(orbitActive()&&y>=top+20)return true;
  if(tab==29&&oddsView>=0){
   if(button==0&&x>=left&&x<left+width){
    if(y>=top+height-26&&y<top+height){if(x<left+width/3)orbitBrowse(-1);else if(x>=left+2*width/3)orbitBrowse(1);else back();}
    else if(y>=top+36&&y<top+51&&x>=left+width-43)orbitGrade(x>=left+width-24?1:-1);
    else if(y>=top&&y<top+20&&x>=left+width-24)back();
   }
   return true;
  }
  if(tab==38&&button==2)return true;
  if(button==2&&!moving&&choice==null){
   int index=hit(x,y);
   if(index>=0){
    Entry e=shownRows.get(index);
    if(pinnable(e)){
     remember("favorites",stored(e),true);
     pinned.clear();pinned.addAll(pins());
     status=pinned.contains(e.cmd())?"Đã ghim":"Đã bỏ ghim";
     filter();page=0;
    }
   }
   return true;
  }
  if(button!=0)return false;
  if(moving){
   drag=-1;
   if(screenW<240||screenH<170)return true;
   for(int i=0;i<4;i++){
    int[] b=safeBounds[i];
    int bx=i==0?previewSkillX:b[0],bw=i==0?previewSkillW:b[2];
    if(x>=bx&&x<bx+bw&&y>=b[1]&&y<b[1]+b[3]){drag=i;ox=x-bounds[i][0];oy=y-b[1];break;}
   }
   return true;
  }
  if(x<left||x>=left+width||y<top||y>=top+height)return true;
  if(y<top+20&&x>=left+width-24){rememberPage();Minecraft.m_91087_().m_91152_(null);return true;}
  if(y<top+20&&x>=left+width-46){switchTab(0);return true;}
  if(tab==38){
   int offset=x-left-8,b=top+height;
   if(y>=b-17&&offset>=0){if(offset<35)back();else if(offset<70)navigate(21);return true;}
   String command=calendarAction(x,y,days());
   var c=Minecraft.m_91087_().m_91403_();
   if(c!=null&&!command.isEmpty())c.m_246623_(command);
   return true;
  }
  if(secrets()){
   int bottom=top+height;
   if(secretSelected>=0){
    if(y>=bottom-26&&y<bottom-8){if(x<left+width/2)back();else confirmSecret();}
   }else if(y>=bottom-23&&y<bottom-8){
    if(x<left+width-90)back();else scrollSecret(x<left+width-42?-1:1);
   }else if(y>=top+PactSecretCatalog.START&&x>=left+9&&x<left+width-9){
    int offset=y-top-PactSecretCatalog.START,slot=offset/PactSecretCatalog.ROW;
    if(slot<secretPageSize()&&offset%PactSecretCatalog.ROW<30&&secretOffset+slot<Pact.secret.length)secretSelected=secretOffset+slot;
   }
  }else if(jobChoice()){
   if(y>=top+height-32&&y<top+height-8){
    int action=hitFooter(x,y,3);
    if(action==0)back();
    else if(action==1)submit();
    else if(action==2){
     int id=skillId(choice);var meta=jobMeta.get(id);
     if(id<5&&meta!=null&&meta.rank>0){choice=null;bindingSkills=true;bindingChoice=id;query="";page=0;cursor=-1;filter();}
    }
   }
  }else if(choice!=null){
   int action=hitFooter(x,y,2);
   if(action==0)back();else if(action==1)submit();
  }else if(gearGroups()&&y>=top+42&&y<top+59&&x>=left+6&&x<left+width-6){
   int group=MenuFrame.groupAt(left,top,width,3,x,y);
   if(group>=0&&group!=gearGroup){gearGroup=group;page=0;cursor=-1;filter();}
  }else if(towerGroups()&&y>=top+57&&y<top+73){
   int group=MenuFrame.groupAt(left,top,width,4,x,y);
   if(group>=0&&group!=towerGroup)groupTower(group);
  }else if(y>=top+height-20){
   int nav=MenuFrame.pageAt(left,top+height,width,x,y);
   if(nav==0)switchTab(0);
   else if(nav==1&&page>0){page--;cursor=-1;}
   else if(nav==2&&page<last()){page++;cursor=-1;}
  }else{
   int id=hit(x,y);if(id>=0){Entry item=shownRows.get(id);pick(item);
   if(button==0&&tab==1&&bindingSkills&&item.cmd().startsWith("@bindSkill")){carry=bindingChoice;downX=x;downY=y;}
   }
  }
  return true;
 }
 public boolean m_6348_(double x,double y,int button){
  int old=carry;carry=-1;
  if(button==0&&old>0&&bindingSkills&&bindingChoice==old&&tab==1&&choice==null&&Math.hypot(x-downX,y-downY)>8){
   int id=hit((int)x,(int)y);if(id>=0&&shownRows.get(id).cmd().startsWith("@bindTo"))pick(shownRows.get(id));return true;
  }
  return super.m_6348_(x,y,button);
 }
 public boolean m_7979_(double x,double y,int btn,double dx,double dy){
  if(Desk.home(this)){var d=new Desk(this,null,(int)x,(int)y);if(d.x>120&&d.x<300)aSpin(dx);return true;}
  if(moving&&drag>=0&&btn==0){
   move(drag,(int)x-ox,(int)y-oy,screenW,screenH);
  }
  return true;
 }
 void aSpin(double dx){spin=(float)Math.max(-4,Math.min(4,spin-dx/80));}
 public boolean m_6050_(double x,double y,double d){
  if(d==0)return true;
  if(!moving&&rail>0&&x>=left-rail&&x<left&&y>=top&&y<top+height){scrollRail(d>0?-1:1);return true;}
  if(Desk.home(this))return true;
  if(oddsView>=0){if(d!=0)orbitBrowse(d>0?-1:1);return true;}
  if(readingDetail!=null){if(d!=0)skillScroll=clamp(skillScroll+(d>0?-2:2),skillScrollMax);return true;}
  if(choice!=null&&skillId(choice)>0){if(d!=0)skillScroll=clamp(skillScroll+(d>0?-2:2),skillScrollMax);return true;}
  if(gearSlot>=0){if(d!=0)scrollGear(d>0?-2:2);return true;}
  if(showingResult()){if(d!=0)scrollTower(d>0?-1:1);return true;}
  if(secrets()){if(secretSelected<0)scrollSecret(d>0?-1:1);return true;}
  pendingRestore=null;cursor=-1;selectionInvalidated=false;if(!moving&&choice==null)page=clamp(page+(d>0?-1:1),last());
  return true;
 }
 private final java.util.Set<Integer> heldActions=new java.util.HashSet<>();
 @Override public boolean m_7920_(int key,int scan,int mods){
  if(key==openingKey)openingKey=-1;
  if(key==256){if(heldActions.remove(key))escape();return true;}
  heldActions.remove(key);return super.m_7920_(key,scan,mods);
 }
 public boolean m_7933_(int key,int scan,int mods){
  if(key==openingKey&&key>=32)return true;
  openingKey=-1;
  if((key==256||key==257||key==335)&&!heldActions.add(key))return true;
  // Stay installed for GLFW repeats. Closing on press would send the next repeat to PauseScreen.
  if(key==256)return true;
  if(resetJobChoice())return true; // Enter held on the previous page cannot spend coins.
  if(jobChoice()&&(key==264||key==265)){skillScroll=clamp(skillScroll+(key==264?1:-1),skillScrollMax);return true;}
  if(readingDetail!=null){if(key==264||key==265)skillScroll=clamp(skillScroll+(key==264?1:-1),skillScrollMax);return true;}
  if(gearSlot>=0){if(key==264||key==265)scrollGear(key==264?1:-1);return true;}
  if(showingResult()){if(key==264||key==265)scrollTower(key==264?1:-1);return true;}
  if(orbitActive())return true;
  if(oddsView>=0){if(key==264||key==265)orbitBrowse(key==264?1:-1);if(key==262||key==263)orbitGrade(key==262?1:-1);return true;}
  if(secrets()){if(secretSelected<0&&(key==264||key==265))scrollSecret(key==264?1:-1);return true;}
  if(moving||tab==38||oddsView>=0||orbitActive())return true;
  if(choice==null&&towerGroups()&&(mods&2)!=0&&key>=49&&key<=52){groupTower(key-49);return true;}
  if(choice==null&&key>=262&&key<=265&&!shownRows.isEmpty()&&capacity>0){
   int delta=key==262?1:key==263?-1:key==264?cols:-cols;
   pendingRestore=null;selectionInvalidated=false;cursor=clamp(cursor<0?startIndex():cursor+delta,shownRows.size()-1);
   page=pageFor(cursor,firstCount,capacity);return true;
  }
  if(key==259){cursor=-1;
   if(choice==null){if(!query.isEmpty())query=query.substring(0,query.length()-1);page=0;filter();}
   else if(pending.isEmpty()&&!value.isEmpty())value=value.substring(0,value.length()-1);
  }
  if((key==257||key==335)&&capacity>0){
   if(choice==null&&selectionInvalidated){
    result="Danh sách đã đổi • dùng phím mũi tên hoặc chuột để chọn lại";
    noticeUntil=System.nanoTime()+5000000000L;return true;
   }
   if(choice==null&&!shownRows.isEmpty())pick(shownRows.get(clamp(cursor>=0?cursor:startIndex(),shownRows.size()-1)));
   else if(choice!=null&&(pending.isEmpty()||(mods&2)!=0))submit();
  }
  return true;
 }
 public boolean m_5534_(char c,int mods){
  if(openingKey>=32)return true;
  if(gearSlot>=0||resetJobChoice())return true;
  if(showingResult())return true;
  if(secrets())return true;
  if(tab==38||oddsView>=0||orbitActive())return true;
  if(!moving&&c>=32&&c!=127&&c!='§'&&!Character.isSurrogate(c)){
   if(choice==null&&query.length()<40){cursor=-1;query+=c;page=0;filter();}
   else if(choice!=null&&pending.isEmpty()&&value.length()<140)value+=c;
  }
  return true;
 }
 // Fifteen bands share the available height, including the two-pixel visual gap.
 // Clicks use the entire band so spacing never removes a route or shrinks its target.
 int railOffset,railTab=-1,railHeight;
 static int railCount(int h){return h>=343?shortcuts.length:Math.max(1,Math.min(shortcuts.length,(h-48)/21));}
 static int railRowStart(int h,int row){
  int n=railCount(h);
  return 25+(h-(n==shortcuts.length?30:47))*row/n;
 }
 static int railRowHeight(int h,int row){return railRowStart(h,row+1)-railRowStart(h,row)-(h>=400?6:4);}
 static int railRowAt(int h,int y){
  for(int i=0;i<railCount(h);i++){
   int start=railRowStart(h,i);
   if(y>=start&&y<start+railRowHeight(h,i))return i;
  }
  return -1;
 }
 void scrollRail(int amount){railOffset=Math.max(0,Math.min(shortcuts.length-railCount(height),railOffset+amount));}
 private static final float[] RAIL_FIT={1f,.90f,.85f,.80f};
 record RailLabel(String text,float scale){}
 static RailLabel railLabel(net.minecraft.client.gui.Font font,String title,int available){
  float size=available>=120?1.16f:available>=75?1f:.90f;
  String shown=title;
  int fullWidth=font.m_92895_(title);
  if(fullWidth*size>available+.001f){
   // Use the largest readable fixed step that fits before shortening a long name.
   for(float fit:RAIL_FIT)if(fit<=size&&fullWidth*fit<=available+.001f){size=fit;break;}
  }
  if(fullWidth*size>available+.001f){
   int end=title.length();
   while(end>0&&font.m_92895_(title.substring(0,end).stripTrailing()+"…")*size>available)end=title.offsetByCodePoints(end,-1);
   shown=title.substring(0,end).stripTrailing()+"…";
  }
  return new RailLabel(shown,size);
 }
 // Session-local layout cache. Resize, label changes, font replacement or language switch invalidate metrics.
 private final RailLabel[] measured=new RailLabel[shortcuts.length];
 private final String[] namesMeasured=new String[shortcuts.length];
 private int measureWidth=-1;
 private net.minecraft.client.gui.Font measureFont;
 private Object measureLanguage;
 private String versionCaption;
 void shortcutRail(PactOverlay p){
  if(versionCaption==null)versionCaption=versionTitle();
  Object language=net.minecraft.locale.Language.m_128107_();
  if(measureFont!=p.font||measureWidth!=rail||measureLanguage!=language){
   Arrays.fill(measured,null);measureFont=p.font;measureWidth=rail;measureLanguage=language;
  }
  int x=left-rail,t=top;
  frame(p,x,t,rail-3,height,ink);
  p.rect(x+1,t+1,rail-5,18,0xff172f47);p.label(versionCaption,x+7,t+6,rail-12,gold);
  int count=railCount(height);
  if(railTab!=tab||railHeight!=height){
   railTab=tab;railHeight=height;
   for(int k=0;k<shortcuts.length;k++)if(shortcuts[k]==tab){
    if(k<railOffset)railOffset=k;
    if(k>=railOffset+count)railOffset=k-count+1;
   }
  }
  if(count<shortcuts.length){
   int mid=x+rail/2;
   p.rect(x+4,t+height-21,rail-11,18,0xff142d43);
   p.label("▲",x+8,t+height-16,12,railOffset==0?Royal.D:ice);
   p.label("▼",left-20,t+height-16,12,railOffset+count==shortcuts.length?Royal.D:ice);
   String range=(railOffset+1)+"–"+(railOffset+count);
   p.label(range,mid-p.font.m_92895_(range)/2-2,t+height-16,rail-39,paper);
  }
  int hovered=p.mouseX>=x+4&&p.mouseX<left-7?railRowAt(height,p.mouseY-t):-1;
  for(int i=0;i<count;i++){
   int a=shortcuts[railOffset+i],y=t+railRowStart(height,i),rowH=railRowHeight(height,i);
   boolean active=a==tab,hot=hovered==i;
   p.rect(x+4,y,rail-11,rowH,active?0xff1c464c:hot?0xff28455f:(i%2==0?0xff12273d:0xff102238));
   p.rect(x+4,y,2,rowH,active?ice:hot?gold:0xff233950);
   PactGlyph.drawThin(p,a,x+10,y+(rowH-9)/2,active?gold:ice);
   String full=tabs[a];
   int key=railOffset+i;
   var label=measured[key];
   if(label==null||!full.equals(namesMeasured[key])){
    measured[key]=label=railLabel(p.font,full,rail-28);namesMeasured[key]=full;
   }
   var pose=p.g.m_280168_();pose.m_85836_();
   try{
    pose.m_85837_(x+20,y+Math.max(0,(rowH-9*label.scale())/2),0);
    pose.m_85841_(label.scale(),label.scale(),1);
    p.g.m_280056_(p.font,label.text(),0,0,active?0xffbcfff0:hot?gold:0xffd6e5f3,true);
   }finally{pose.m_85849_();}
   if(hot&&(!label.text().equals(full)||label.scale()<.90f))p.hint=full;
  }
 }
 void rightSidebar(PactOverlay p,int mx,int my,Entry selected){
  if(detail==0)return;
  if(selected!=null){
   int equip=equipmentSlot(selected);
   if(equip>=0){paintGear(p,left+width+3,top,detail-3,height,false,equip);return;}
   if(skillId(selected)>0){paintSkillInfo(p,left+width+3,top,detail-3,height,selected,false);return;}
   selectedDetails(p,selected);return;
  }
  int x=left+width+3,t=top,mid=x+68;
  frame(p,x,t,detail-3,height,ink);
  p.label("HỒ SƠ  •  HUD 5.0",x+9,t+9,120,gold);
  p.rect(x+6,t+23,detail-15,74,0xff183244);
  p.rect(x+23,t+91,90,1,edge);
  var info=PactWire.profile;
  var level=(net.minecraft.world.level.Level)(Object)Minecraft.m_91087_().f_91073_;
  int actorId=profileActor(info);
  if(level!=null&&actorId>0&&level.m_6815_(actorId) instanceof net.minecraft.world.entity.LivingEntity actor)
   net.minecraft.client.gui.screens.inventory.InventoryScreen.m_274545_(p.g,mid,t+90,29,mid-mx,t+52-my,actor);
  else PactSigil.draw(p,14,mid-3,t+55,gold);
  if(info.length<8)return;
  int y=t+103;
  for(int j:profileRows){
   for(String part:profileField(info,j).split(" • ")){
    if(y>=t+height-13)return;
    if(!part.isBlank()){p.label(part,x+10,y,detail-22,j==0?paper:j==1?gold:ice);y+=12;}
   }
  }
 }
 static int skillId(Entry e){
  if(e.tab()!=1)return -1;
  String cmd=e.cmd();String prefix=cmd.startsWith("khue jobskill ")?"khue jobskill ":cmd.startsWith("khue hoc ")?"khue hoc ":cmd.startsWith("@bindSkill")?"@bindSkill":"";
  if(prefix.isEmpty())return -1;
  int id=Pact.num(cmd.substring(prefix.length()));return id>=1&&id<=15?id:-1;
 }
 void paintSkillInfo(PactOverlay p,int x,int y,int w,int h,Entry entry,boolean expanded){
  frame(p,x,y,w,h,ink);
  p.label("CHI TIẾT KỸ NĂNG",x+9,y+8,w-18,gold);
  var data=skillInfo.get(skillId(entry));
  var rows=new ArrayList<String>();
  String name=data==null?entry.label().split(" • ",2)[0]:data.name();
  if(expanded&&w>=252)fitted(p,name,x+125,y+8,w-135,ice);
  else rows.addAll(PactGearDetail.wrap(name,w-20,p.font::m_92895_));
  int titleRows=rows.size();
  var preview=liveSkillQuote(skillId(entry));
  if(expanded&&entry.cmd().startsWith("khue jobskill ")){
   if(jobChoice()&&!Objects.equals(selectedSkillQuote,preview))rows.add("Bản xem trước đã đổi • chọn lại chiêu.");
   else if(preview!=null)rows.addAll(PactGearDetail.wrap(preview.preview()+" • Điểm Cây không đổi.",w-20,p.font::m_92895_));
   else rows.add("Chờ bản xem trước từ máy chủ.");
  }
  var meta=entry.cmd().startsWith("khue jobskill ")?jobMeta.get(skillId(entry)):null;
  var compare=expanded&&meta!=null&&w>=200?SkillUpgradeView.rows(meta.kit(),skillId(entry)-1,meta.rank()):List.<SkillUpgradeView.Row>of();
  boolean table=!compare.isEmpty()&&h>=23+15*(compare.size()+1)+5+24+13;
  String requirement="";
  if(table&&data!=null){
   for(String line:data.lines())if(line.startsWith("Bậc "+(meta.rank()+1)+":")||line.startsWith("Bậc tiếp:")||line.equals("Đã đạt bậc tối đa.")||line.equals("MAX")){requirement=line;break;}
   if(!requirement.isEmpty())rows.addAll(PactGearDetail.wrap(requirement,w-20,p.font::m_92895_));
  }
  if(meta!=null&&meta.kit==26){
   String rank=meta.rank>=meta.max()?"Bậc "+meta.max()+"/"+meta.max()+" · MAX":"Bậc "+meta.rank+"/"+meta.max()+" → "+(meta.rank+1)+"/"+meta.max();
   rows.addAll(PactGearDetail.wrap(rank,w-20,p.font::m_92895_));
   if(meta.rank<meta.max()&&!meta.canUpgrade())rows.addAll(PactGearDetail.wrap("Đang khóa: "+meta.action,w-20,p.font::m_92895_));
  }
  if(data!=null)for(String line:data.lines()){
   if(line.startsWith(PactSkillQuote.PREFIX))continue;
   if(table){
    if(!requirement.isEmpty()&&line.equals(requirement))continue;
    if(line.startsWith("Mana: ")||line.startsWith("Hồi chiêu gốc: "))continue;
    if(compare.stream().anyMatch(q->q.label().equals("Sức mạnh gốc")||q.label().equals("Hồi máu gốc"))
        &&(line.startsWith("Tổng lực gốc: ")||line.startsWith("Hồi máu gốc: ")||line.startsWith("Tổng lực: ")||line.startsWith("Lực gốc: ")))continue;
   }
   if(meta!=null&&meta.kit==26&&line.startsWith("Bậc "))continue;
   if(line.startsWith("Ô đang gán: ")){
    var keys=new java.util.StringJoiner(", ");
    for(String value:line.substring("Ô đang gán: ".length()).split(", ")){
     int slot=Pact.num(value);if(slot>=1&&slot<=PactSkillSlots.COUNT)keys.add(PactKeys.binding(slot-1));
    }
    if(keys.length()>0)line="Phím đang gán: "+keys;
   }
   rows.addAll(PactGearDetail.wrap(line,w-20,p.font::m_92895_));
  }else for(String line:entry.label().split(" • "))if(!line.equals(name))
   rows.addAll(PactGearDetail.wrap(line,w-20,p.font::m_92895_));
  if(rows.size()==titleRows)rows.add("Chưa nhận đủ chỉ số.");
  int contentTop=23;
  if(table){
    int tx=x+7,ty=y+23,tw=w-14;
    int[] border={0,tw*34/100,tw*56/100,tw*78/100,tw};
    String[] head={"CHỈ SỐ GỐC",meta.rank()==0?"Chưa học":"Bậc "+meta.rank()+"/"+meta.max(),meta.rank()>=meta.max()?"MAX":"Bậc "+(meta.rank()+1)+"/"+meta.max(),"Thay đổi"};
    for(int j=0;j<4;j++){
     p.rect(tx+border[j],ty,border[j+1]-border[j]-1,14,0xff213d57);
     fitted(p,head[j],tx+border[j]+4,ty+3,border[j+1]-border[j]-7,gold);
    }
    for(int i=0;i<compare.size();i++){
     var q=compare.get(i);String[] fields={q.label(),q.before(),q.after(),q.delta()};
     for(int j=0;j<4;j++){
      int yy=ty+15*(i+1);
      p.rect(tx+border[j],yy,border[j+1]-border[j]-1,14,0xff14273d);
      fitted(p,fields[j],tx+border[j]+4,yy+3,border[j+1]-border[j]-7,j==3?(q.tone()>0?0xff83efaa:q.tone()<0?0xffffb071:paper):j==2?ice:paper);
     }
    }
    contentTop+=15*(compare.size()+1)+5;
    // Keep original situational/evolution rows; only exact duplicated base values were omitted.
  }
  int visible=Math.max(0,(h-contentTop-13)/12),offset=0;
  if(expanded){
   skillScrollMax=Math.max(0,rows.size()-visible);skillScroll=clamp(skillScroll,skillScrollMax);offset=skillScroll;
  }
  for(int i=0;i<visible&&i+offset<rows.size();i++)
   p.label(rows.get(i+offset),x+9,y+contentTop+i*12,w-18,(i+offset<titleRows||table&&i+offset==titleRows&&!requirement.isEmpty())?ice:paper);
  if(expanded&&skillScrollMax>0)p.label("Cuộn để xem tiếp",x+9,y+h-12,w-18,ice);
  if(!expanded)p.label(entry.cmd().startsWith("@bindSkill")?"Kéo hoặc bấm chọn phím":"Bấm để xem chi tiết",x+9,y+h-12,w-18,ice);
 }
 void paintReadDetails(PactOverlay p,int x,int y,int b){
  frame(p,x+7,y+23,width-14,height-29,ink);
  p.label("CHI TIẾT • "+tabs[readingDetail.tab()],x+13,y+31,width-26,gold);
  var rows=new ArrayList<String>();
  for(String part:readingDetail.label().split(" • "))rows.addAll(PactGearDetail.wrap(part,width-32,p.font::m_92895_));
  int visible=Math.max(0,(height-67)/12);
  skillScrollMax=Math.max(0,rows.size()-visible);skillScroll=clamp(skillScroll,skillScrollMax);
  for(int i=0;i<visible&&i+skillScroll<rows.size();i++)
   p.label(rows.get(i+skillScroll),x+13,y+48+12*i,width-26,paper);
  p.label("‹ Quay lại",x+13,b-15,78,ice);
  if(skillScrollMax>0)p.label("Cuộn để xem tiếp",x+width-121,b-15,112,ice);
 }
 static int equipmentSlot(Entry e){
  return (e.tab()==8||e.tab()==16)&&e.cmd().matches("@info[0-9]+")?PactGearDetail.slot(e.label()):-1;
 }
 record EquipmentText(String title,String state,String hint){}
 static EquipmentText equipmentText(int slot,net.minecraft.world.item.ItemStack stack,PactGearDetail.Detail gear){
  String prefix=PactGearDetail.SLOTS[slot]+" • ";
  if(stack!=null&&stack.m_41619_())return new EquipmentText(prefix+"Trống",prefix+"Chưa trang bị","Ô chưa trang bị");
  if(stack==null&&gear==null)return new EquipmentText(prefix+"Chưa đồng bộ",prefix+"Chưa đồng bộ","Đang đồng bộ dữ liệu trang bị");
  return new EquipmentText(prefix+(stack==null?gear.name():stack.m_41786_().getString()),prefix+"Đang trang bị","Bấm để xem độ bền, chỉ số và hiệu ứng");
 }
 void closeGear(){gearSlot=-1;gearScroll=0;gearMaxScroll=0;}
 void scrollGear(int delta){gearScroll=Math.max(0,Math.min(gearMaxScroll,gearScroll+delta));}
 void paintGear(PactOverlay p,int x,int y,int w,int h,boolean expanded,int slot){
  var source=PactWire.profile;
  var player=Minecraft.m_91087_().f_91074_;
  var stack=player==null?null:player.m_6844_(net.minecraft.world.entity.EquipmentSlot.values()[slot]);
  var gear=stack!=null&&stack.m_41619_()?null:PactGearDetail.detail(source,slot);
  String localName=stack==null?"Đang đồng bộ dữ liệu":stack.m_41619_()?"Ô trống":stack.m_41786_().getString();
  String localWear=stack!=null&&!stack.m_41619_()?PactGearDetail.durability(stack.m_41776_(),stack.m_41773_(),false):"";
  String localKey=gear==null?localName+"\t"+localWear:"";
  int rarity=PactGearDetail.rarity(gear);
  var style=PactGearCatalog.palette(rarity);
  frame(p,x,y,w,h,style==null?ink:style.background());
  if(style!=null)p.rect(x+1,y+1,w-2,2,style.border());
  p.label("CHI TIẾT TRANG BỊ",x+9,y+8,w-18,gold);
  p.label(equipmentText(slot,stack,gear).state(),x+9,y+23,w-18,ice);
  if(gearLayout==null||gearLayout.source()!=source||gearLayout.pixelWidth()!=w||gearLayout.slot()!=slot||gearLayout.font()!=p.font||!gearLayout.localKey().equals(localKey)){
   var lines=new ArrayList<String>();var colors=new ArrayList<Integer>();int titleRows=0;
   if(gear==null){
    lines.addAll(PactGearDetail.wrap(localName,w-20,p.font::m_92895_));
    titleRows=lines.size();for(int i=0;i<titleRows;i++)colors.add(0);
    if(!localWear.isBlank()){
     var wear=PactGearDetail.DURABILITY_PREFIX+localWear;
     for(String line:PactGearDetail.wrap(wear,w-20,p.font::m_92895_)){lines.add(line);colors.add(PactGearDetail.durabilityColor(wear));}
     lines.add("Đang đồng bộ chỉ số từ máy chủ…");colors.add(0);
    }
   }
   else{
    lines.addAll(PactGearDetail.wrap(gear.name(),w-20,p.font::m_92895_));
    titleRows=lines.size();for(int i=0;i<titleRows;i++)colors.add(0);
    for(String line:gear.lines()){
     var wrapped=PactGearDetail.wrap(PactGearDetail.legacyLore(line,PactKeys.menuBinding()),w-20,p.font::m_92895_);int color=PactGearDetail.durabilityColor(line);
     lines.addAll(wrapped);for(int i=0;i<wrapped.size();i++)colors.add(color);
    }
    if(gear.lines().isEmpty()){lines.add("Chưa có chỉ số chi tiết.");colors.add(0);}
   }
   gearLayout=new GearLayout(source,w,slot,p.font,localKey,List.copyOf(lines),List.copyOf(colors),titleRows);
  }
  var rows=gearLayout.rows();int titleRows=gearLayout.titleRows();
  int visible=Math.max(0,(h-59)/12),offset=0;
  if(expanded){
   gearMaxScroll=Math.max(0,rows.size()-visible);
   gearScroll=Math.max(0,Math.min(gearMaxScroll,gearScroll));offset=gearScroll;
  }
  for(int i=0;i<visible&&i+offset<rows.size();i++){
   String row=rows.get(i+offset);int yy=y+37+12*i;
   if(i+offset<titleRows&&rarity==12){
    int xx=x+9,index=0;for(int pos=0;pos<row.length();){int cp=row.codePointAt(pos);pos+=Character.charCount(cp);String letter=new String(Character.toChars(cp));int width=p.font.m_92895_(letter);
     if(xx+width>x+w-9)break;p.label(letter,xx,yy,width+1,0xff000000|PactGearCatalog.nameColor(12,index++));xx+=width;
    }
   }else {int color=gearLayout.rowColors().get(i+offset);p.label(row,x+9,yy,w-18,i+offset<titleRows?(style==null?gold:0xff000000|style.name()):color==0?paper:color);}
  }
  if(expanded){
   p.label("‹ Quay lại",x+9,y+h-15,80,ice);
   if(gearMaxScroll>0)p.label("Cuộn để xem tiếp",x+w-110,y+h-15,102,ice);
  }else p.label("Bấm món để mở chi tiết",x+9,y+h-15,w-18,ice);
 }
 static void fitted(PactOverlay p,String s,int x,int y,int w,int color){
 if(w<5)return;
 p.label(s,x,y,w,color);
 }
 static void smallLabel(PactOverlay p,String text,int x,int y,int width,int color){
  final float scale=1f;
  String normalized=java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFC);
  String visible=normalized;
  int available=(int)(width/scale);
  if(p.font.m_92895_(visible)>available){
   int stop=visible.length();
   while(stop>0&&p.font.m_92895_(normalized.substring(0,stop)+"…")>available){
    stop=normalized.offsetByCodePoints(stop,-1);
    while(stop>0&&Character.getType(normalized.codePointAt(stop))==Character.NON_SPACING_MARK)stop=normalized.offsetByCodePoints(stop,-1);
   }
   visible=normalized.substring(0,stop).stripTrailing()+"…";
  }
  var pose=p.g.m_280168_();
  pose.m_85836_();
  try{
   pose.m_85837_(x,y,0);
   pose.m_85841_(scale,scale,1);
   p.g.m_280056_(p.font,visible,0,0,color,false);
  }finally{pose.m_85849_();}
 }
 private static int homeTab(Entry e){
  String cmd=e.cmd();
  if(!cmd.startsWith("@")||cmd.length()<2||cmd.length()>3)return 0;
  int id=0;
  for(int i=1;i<cmd.length();i++){
   char ch=cmd.charAt(i);
   if(ch<'0'||ch>'9')return 0;
   id=id*10+ch-'0';
  }
  return id<tabs.length?id:0;
 }
 void selectedDetails(PactOverlay p,Entry e){
  int x=left+width+3,y=top,ww=detail-3;
  int dest=e.tab()==0?homeTab(e):e.tab();
  frame(p,x,y,ww,height,ink);
  frame(p,x+7,y+23,ww-14,36,0xff242743);
  p.label("CHI TIẾT",x+9,y+9,ww-18,gold);
  int nameInset=PactAtlasIcons.draw(p,e,x+10,y+26,gold)?30:13;
  p.label(e.cmd().equals(DIRECTORY)?"Danh mục":e.cmd().equals(PactGiftScreen.ENTRY)?"Giftcode":tabs[dest],x+nameInset,y+30,ww-nameInset-9,ice);
  var peek=PactAtlasPeek.detail(e,PactWire.profile);
  p.label(peek==null?(e.label().equals(tabs[dest])?"Mở nhóm":e.label()):peek.title(),x+13,y+44,ww-24,paper);
  p.label("THÔNG TIN",x+10,y+70,ww-20,gold);
  var recipe=recipes.get(e.cmd());
  var infoLines=new ArrayList<String>();
  if(peek!=null)infoLines.addAll(peek.lines());
  else if(e.cmd().startsWith("@info")){
   for(String field:e.label().split(" • "))if(!field.isBlank())infoLines.add(field);
  }else if(recipe!=null){infoLines.add(recipe.stats());infoLines.add(recipe.price());}
  else{
   String caption=e.tab()==0&&dest==3?"Nhận nhiệm vụ và theo dõi tiến độ tại hội quán.":PactInspect.hint(e);
   if(caption.startsWith("/"))caption="Chọn mục để xem cách thao tác.";
   infoLines.add(caption);
  }
  int row=0,limit=Math.max(0,(height-104)/12);
  for(String line:infoLines)for(String wrapped:PactGearDetail.wrap(line,ww-20,p.font::m_92895_)){
   if(row>=limit)break;
   p.label(wrapped,x+10,y+85+12*row++,ww-20,paper);
  }
  p.rect(x+8,y+height-35,ww-16,1,glow);
  p.label(pinnable(e)?(pinned.contains(e.cmd())?"Bấm giữa để bỏ ghim":"Bấm giữa để ghim"):"Mục chỉ xem",x+10,y+height-23,ww-20,ice);
 }
 static final int[] profileRows={0,1,7,3,2};
}

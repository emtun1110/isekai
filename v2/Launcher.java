import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.swing.*;
public class Launcher extends JPanel {
 private static final long serialVersionUID=1L;
 static final String DISPLAY_VERSION="1.0.2";
 final boolean preview="1".equals(System.getenv("ISEKAI_PREVIEW"));
 static final int W=1120,H=714,BG=0x0b1023,P=0x181d35,B=0x4b466b,T=0xf6f2ff,M=0xb8b4d1,A=0x67d9ff,G=0xfad69d;
 JFrame win;Graphics2D g;BufferedImage sky=landscape();
 int page=0,mode=0,mx=-1,my=-1,frame=0,focus=-1;
 boolean done=false,fail=false;
 volatile boolean[] opts={false,false,false,true,false,true,false};
 String[] modes={"Client","Server","Cả hai"},nav={"Tổng quan","Cập nhật","Kiểm tra & sửa lỗi","Nhật ký","Cài đặt","So sánh phiên bản","Sao lưu & phục hồi","Kho tải thông minh"};
 ArrayList<String> logs=new ArrayList<>();
 record Hit(Rectangle rect,Runnable action){}
 ArrayList<Hit> hits=new ArrayList<>();
 double scale=1;int ox,oy;
 Color col(int n){return new Color(n);}
 void rect(int x,int y,int w,int h,int r,int n){g.setColor(col(n));g.fillRoundRect(x,y,w,h,r,r);}
 void line(int x,int y,int u,int v,int n){g.setColor(col(n));g.drawLine(x,y,u,v);}
 void text(String s,int x,int y,int sz,int n,boolean bold){
 g.setFont(new Font("Dialog",bold?1:0,scale<.86&&sz<13?13:sz));g.setColor(col(n));g.drawString(s,x,y);}
 void label(String s,int x,int y){text(s,x,y,13,M,false);}
 void title(String s,int x,int y){text(s,x,y,18,T,true);}
 void center(String s,int x,int y,int sz,int c){
 g.setFont(new Font("Dialog",1,sz));text(s,x-g.getFontMetrics().stringWidth(s)/2,y,sz,c,true);}
 void panel(int x,int y,int w,int h){
  rect(x,y,w,h,14,B);
  g.setPaint(new GradientPaint(x,y,col(0x20233d),x+w,y+h,col(0x11172b)));
  g.fillRoundRect(x+1,y+1,w-2,h-2,13,13);
  line(x+12,y+1,x+40,y+1,0xb49c79);line(x+1,y+12,x+1,y+26,0xb49c79);
 }
 static BufferedImage landscape(){try(var in=Launcher.class.getResourceAsStream("/hub7-banner.jpg")){if(in!=null){var img=javax.imageio.ImageIO.read(in);if(img!=null)return img;}}catch(IOException ignored){}return new Sky().render();}
 void serif(String s,int x,int y,int n,int c){g.setFont(new Font("Serif",Font.BOLD,n));g.setColor(col(c));g.drawString(s,x,y);}
 void outline(String s,int x,int y,int w,int h,boolean enabled,Runnable r){
 boolean hot=enabled&&hit(x,y,w,h,r);rect(x,y,w,h,10,enabled?G:B);rect(x+1,y+1,w-2,h-2,9,hot?0x273e4b:0x18242e);center(s,x+w/2,y+h/2+5,14,enabled?T:M);}
 void crest7(int x,int y){g.setColor(col(G));g.setStroke(new BasicStroke(1.1f));g.drawOval(x-25,y-25,50,50);
  g.fillPolygon(new int[]{x,x+6,x+32,x+6,x,x-6,x-32,x-6},new int[]{y-34,y-6,y,y+6,y+34,y+6,y,y-6},8);g.setColor(col(T));g.drawLine(x,y-30,x,y+29);g.drawLine(x-29,y,x+29,y);}
 
 boolean hit(int x,int y,int w,int h,Runnable r){
 Rectangle b=new Rectangle(x,y,w,h);hits.add(new Hit(b,r));return b.contains(mx,my)||focus==hits.size()-1;}
 void btn(String s,int x,int y,int w,int h,int n,Runnable r){
 boolean hot=hit(x,y,w,h,r);rect(x,y,w,h,12,hot?col(n).brighter().getRGB():n);
 center(s,x+w/2,y+h/2+5,14,n==A||n==G?BG:T);}
 void icon(int type,int x,int y,int color){
 Graphics2D k=(Graphics2D)g.create();k.translate(x,y);k.setStroke(new BasicStroke(1.8f,1,1));k.setColor(col(color));
 switch(type){
 case 0:for(int i=0;i<4;i++)k.drawRoundRect(i%2*12-10,i/2*12-10,8,8,3,3);break;
 case 1:k.drawArc(-10,-10,20,20,45,260);k.drawPolyline(new int[]{0,8,8},new int[]{-6,-6,-13},3);break;
 case 2:k.drawPolygon(new int[]{0,9,8,5,0,-5,-8,-9},new int[]{-11,-7,3,8,11,8,3,-7},8);k.drawPolyline(new int[]{-4,-1,5},new int[]{0,3,-3},3);break;
 case 3:k.drawOval(-10,-10,20,20);k.drawLine(0,-6,0,0);k.drawLine(0,0,5,3);break;
 case 4:for(int i=-1;i<=1;i++){int a=i==0?4:-4;k.drawLine(-10,i*7,10,i*7);k.fillOval(a-3,i*7-3,6,6);}break;
 case 7:k.drawRoundRect(-10,-8,20,16,3,3);k.drawLine(-7,-2,7,-2);k.drawLine(-7,3,3,3);break;
 case 5:k.drawPolygon(new int[]{-10,-4,0,10,10,-10},new int[]{-8,-8,-5,-5,8,8},6);k.drawLine(-10,-2,10,-2);break;
 default:k.drawPolyline(new int[]{-6,-2,7},new int[]{0,5,-5},3);}
 k.dispose();}
 void side(){
  g.setPaint(new GradientPaint(0,0,col(0x17152e),226,H,col(0x0b1023)));g.fillRect(0,0,226,H);
  Shape old=g.getClip();g.clipRect(0,440,225,H-440);g.drawImage(sky,-320,430,640,284,null);
  g.setPaint(new GradientPaint(0,440,col(0x0b1023),0,H,new Color(11,16,35,160)));g.fillRect(0,440,225,H-440);g.setClip(old);
  line(225,0,225,H,B);crest7(113,51);
  center("I S E K A I",113,98,25,G);center("LAUNCHER "+DISPLAY_VERSION,113,123,13,T);
  line(22,147,204,147,B);
  int[] order={0,1,2,7,6,3,4,5};
  for(int k=0;k<order.length;k++){
   int i=order[k],j=i,y=154+k*44;boolean hot=hit(11,y,202,43,()->go(j));
   if(page==i||hot){
    rect(11,y,202,43,10,page==i?G:B);
    g.setPaint(new GradientPaint(12,y,col(page==i?0x4a3882:0x252b49),211,y,col(page==i?0x32265a:0x18223b)));
    g.fillRoundRect(12,y+1,200,41,9,9);
    if(page==i)rect(12,y+8,3,27,3,G);
   }
   int color=page==i?G:hot?T:M;icon(i==6?5:i==7?7:i==5?4:i,34,y+22,color);
   text(nav[i],53,y+27,i==2||i==5||i==6||i==7?13:15,page==i?T:color,true);
  }
  panel(15,512,196,78);icon(mode==1?2:0,39,535,A);
  text(modeName(),60,539,14,T,true);label("Java "+Runtime.version().feature()+"  /  SHA-256",28,566);
  line(22,611,204,611,B);label("F5   Kiểm tra phiên bản",24,637);label("Esc   Về tổng quan",24,660);
  text("Chỉ cập nhật khi bạn chọn",24,687,11,G,false);
 }
 volatile java.util.List<java.util.List<String>> verifiedMods=java.util.List.of();
 static java.util.List<String> modState(Path root,boolean server)throws IOException{
  var dir=Care.game(root,server).resolve("mods");
  if(Files.notExists(dir,LinkOption.NOFOLLOW_LINKS))return java.util.List.of();
  Care.plain(dir);var names=new ArrayList<String>();
  try(var ls=Files.list(dir)){for(Path f:ls.toList()){
   if(!f.toString().toLowerCase(Locale.ROOT).endsWith(".jar"))continue;
   Care.file(f);names.add(f.getFileName()+" | "+Files.size(f)+" | "+Files.getLastModifiedTime(f));
  }}
  Collections.sort(names);return java.util.List.copyOf(names);
 }
 void guard(Path[] selected,String tag)throws Exception{
  if(!usePlan){Update.require(preview||restartPath!=null||System.getenv("ISEKAI_RESTART")!=null,"Vui lòng kiểm tra lại thư mục");return;}
  Update.require(sameRoots()&&Arrays.equals(planRoots,selected)&&plans.size()==selected.length,"Thư mục đã đổi, kiểm tra lại.");
  for(int i=0;i<selected.length;i++){
   Care.plain(selected[i]);boolean server=mode==1||mode==2&&i==1;
   if(!verifiedMods.isEmpty())Update.require(verifiedMods.size()==selected.length&&verifiedMods.get(i).equals(modState(selected[i],server)),"Mod đã đổi sau khi quét. Hãy kiểm tra lại.");
   var p=plans.get(i);
   Update.require(p.side().equals(server?"Server":"Client")&&tag.equals("v"+p.target())&&p.local().equals(Update.version(selected[i],server)),"Phiên bản đã đổi, hãy quét lại.");
  }
 }
 boolean checked(){return sameRoots()&&!planBusy&&plans.size()==(mode==2?2:1)&&planRoots.length==plans.size()&&plans.stream().noneMatch(p->p.status().equals("Không hạ phiên bản"));}
 void manualUpdate(){if(busy){go(1);return;}if(checked())start(true,false,true);else {go(5);if(!planBusy)compare(false);}}
 void hero(){
  Shape clip=g.getClip();rect(252,87,840,120,14,G);g.clip(new RoundRectangle2D.Double(253,88,838,118,13,13));
  g.drawImage(sky,253,29,838,279,null);
  g.setPaint(new GradientPaint(253,87,new Color(11,12,30,214),955,87,new Color(9,12,25,10)));g.fillRect(253,87,838,120);
  if(opts[3]&&!opts[6])for(int i=0;i<12;i++){int xx=650+(i*67+frame/12)%430,yy=92+(i*31)%103;int opacity=25+(int)(25*(1+Math.sin(frame*.025+i)));g.setColor(new Color(255,222,155,opacity));g.fillOval(xx,yy,2,2);}
  g.setClip(clip);
  text("✦   ISEKAI ULTIMATE V3",275,113,11,G,true);
  serif("SẴN SÀNG PHIÊU LƯU",274,151,30,T);
  text("Cổng phiêu lưu của bạn • Forge 1.20.1",276,180,13,M,false);
 }
 static volatile Launcher live;
 final String side;
 volatile boolean busy,paused,cancel,resetPath,success,force,closeAfterCancel;
 volatile Path[] roots={};
 String stage="Sẵn sàng",detail="Chỉ cập nhật khi bạn yêu cầu.",version="—",count="—",metric="",last="",why="";
 int step=-1,pc=-1;
 String restartPath=System.getenv("ISEKAI_RESTART");
 String restart(){String r=restartPath;restartPath=null;return r;}
 String modeName(){return mode==2?"Client + Server":modes[mode];}
 String modeSide(){return new String[]{"client","server","both"}[mode];}
 void previewCards(){
  cards=mode==2?java.util.List.of(new LocalCard("Client",Path.of("D:/ISEKAI/Client"),"0.3.50",64),new LocalCard("Server",Path.of("D:/ISEKAI/Server"),"0.3.50",46)):java.util.List.of(new LocalCard(modeName(),Path.of("D:/ISEKAI/"+modeName()),"0.3.50",mode==1?46:64));
 }
 void switchMode(int next){
  if(busy||planBusy||next<0||next>2||next==mode)return;
  version=count="—";healthNote="Hãy quét lại thư mục.";remoteBat="—";why="";mode=next;roots=new Path[0];planRoots=new Path[0];plans=java.util.List.of();healthRows=java.util.List.of();checkedAt="";last="";pc=step=-1;metric="";done=fail=false;
  detail="Chỉ cập nhật khi bạn yêu cầu.";stage="Sẵn sàng";planNote="Chọn thư mục để đối chiếu với MODS.txt chính thức.";
  if(preview){samplePlan();previewCards();}else refreshLocal();
  repaint();
 }
 String shorten(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
 void go(int p){page=p;focus=-1;if(p==7&&!downloadBusy)refreshDownloads();repaint();}
 void phase(int i,String h,String msg){
 if(i==5)success=true;
 SwingUtilities.invokeLater(()->{if(i==2)rates.clear();step=i;pc=i==5?100:-1;stage=h;detail=msg;metric="";paused=false;
 if(i==2)go(1);repaint();});
 }
 void rate(int n,String s){SwingUtilities.invokeLater(()->{pc=n;metric=s;repaint();});}
 void gate()throws Exception{while(paused&&!cancel)Thread.sleep(90);if(cancel)throw new IOException("Đã hủy tải xuống");}
 <V> V ask(Callable<V> action)throws Exception{FutureTask<V> t=new FutureTask<>(action);SwingUtilities.invokeAndWait(t);return t.get();}
 Path pick(LinkedHashMap<Path,String> found,boolean server)throws IOException{
 try{return ask(()->{
 String title=server?"Chọn Server • thư mục chứa CHAY-SERVER.bat":"Chọn Client • thư mục chứa mods";
 if(!found.isEmpty()){
 ArrayList<Path> a=new ArrayList<>(found.keySet());
 JComboBox<String> list=new JComboBox<>();
 for(Path p:a)list.addItem(found.get(p)+"   |   "+p);
 list.setPreferredSize(new Dimension(560,34));
 int i=JOptionPane.showOptionDialog(win,list,title,0,3,null,new String[]{"Chọn","Duyệt thư mục","Hủy"},"Chọn");
 if(i==0)return a.get(list.getSelectedIndex());if(i!=1)return null;}
 JFileChooser picker=new JFileChooser();picker.setDialogTitle(title);picker.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
 if(picker.showOpenDialog(win)!=JFileChooser.APPROVE_OPTION)return null;
 return Update.manual(server,new BufferedReader(new StringReader(picker.getSelectedFile().getAbsolutePath())));
 });}catch(Exception e){throw new IOException("Không nhận diện được thư mục game",e);}
 }
 boolean confirm(String path)throws Exception{return ask(()->JOptionPane.showConfirmDialog(win,path+"\nGhi nhớ và tự cập nhật thư mục này?\nMod riêng có thể được chuyển vào bản sao lưu.","Xác nhận cài đặt",0,3)==0);}
 boolean allow(String from,String to)throws Exception{
 StringBuilder paths=new StringBuilder();
 for(Path r:roots)paths.append(r).append("\n");
 boolean extras=plans.stream().anyMatch(p->p.extra()>0);
 if(opts[1]&&usePlan&&sameRoots()&&!extras)return true;
 if(extras){
  paths.append("\nMod ngoài danh sách có thể được chuyển sang bản sao lưu.\n");
  for(var plan:plans)for(String line:plan.details())if(line.startsWith("NGOÀI"))paths.append(plan.side()).append("   ").append(line).append("\n");
 }
 return ask(()->{
  JTextArea lines=new JTextArea(paths.toString(),extras?9:3,48);lines.setEditable(false);
  lines.setLineWrap(true);lines.setCaretPosition(0);
  Object[] msg={new JScrollPane(lines),from+"   →   "+to,"Tải và đồng bộ mod ngay?"};
  return JOptionPane.showConfirmDialog(win,msg,"Cập nhật hoặc sửa chữa",0,3)==0;
 });
 }
 void restarting(){SwingUtilities.invokeLater(()->win.setVisible(false));}
 void open(Path p){if(preview)return;try{if(!Files.exists(p))throw new IOException("Chưa có nhật ký lỗi.");Desktop.getDesktop().open(p.toFile());}catch(Exception e){JOptionPane.showMessageDialog(win,e.getMessage());}}
 void folder(){Path[] a=roots;if(a.length==0){compare(true);return;}for(Path p:a)open(p);}
 void log(String s){logs.add(0,java.time.LocalTime.now().withNano(0)+"   •   "+s);if(logs.size()>6)logs.remove(6);}
 void start(boolean reset,boolean repair){start(reset,repair,false);}
 void start(boolean reset,boolean repair,boolean selectedPlan){
 if(busy||planBusy)return;rates.clear();usePlan=selectedPlan;busy=true;resetPath=reset||opts[2]||selectedPlan;force=false;success=cancel=paused=fail=done=false;metric=why="";stage="Đang kết nối";detail="GitHub   /   Kiểm tra bản phát hành";step=0;pc=-1;
 log(reset?"Chọn lại thư mục":repair?"Kiểm tra và sửa chữa":"Kiểm tra cập nhật");go(0);
 new Thread(()->{
 String error=null,v="—",num="—";Update.uiTag="--";
 try{
 if(mode==2)Pair.main(new String[0]);else Update.main(new String[]{modeSide()});
 }catch(Exception e){error=e.toString();e.printStackTrace();}
 try{
 int total=0;ArrayList<String> vs=new ArrayList<>();
 for(Path p:roots){boolean server=mode==1||mode==2&&vs.size()==1;
 vs.add(String.valueOf(Update.version(p,server)));
 try(var f=Files.list(p.resolve(server?"Server/mods":"mods"))){total+=f.filter(a->a.toString().endsWith(".jar")).count();}}
 if(!vs.isEmpty()){v=String.join(" / ",new LinkedHashSet<>(vs));num=total+" JAR";}
 }catch(Exception ignored){}
 if(!preview)remember(modeName()+"  "+Update.uiTag+"  "+(error!=null?"Lỗi":success&&!cancel?"Đạt":"Dừng"));
 String err=error,ver=v,n=num;
 SwingUtilities.invokeLater(()->{
 if(preview){stage="Xem trước 1.0.2";detail="Ngoại tuyến • Không thay đổi game";}if(!win.isVisible())win.setVisible(true);
 busy=paused=false;usePlan=false;if(!preview){healthRows=java.util.List.of();refreshLocal();planRoots=new Path[0];plans=java.util.List.of();planNote="Quét lại để xem trạng thái mới nhất.";}version=ver;count=n;last=Update.uiTag;done=success&&!cancel&&err==null;fail=err!=null&&!cancel;
 if(!done){stage=fail?"Không thể hoàn tất":"Đã dừng";why=fail?err:"Đã hủy thao tác";
 detail=fail?"Xem chi tiết trong mục Lịch sử":"Có thể kiểm tra lại khi sẵn sàng";}
 else if(mode==2)stage="Đã đồng bộ";
 log(stage+"   /   "+modeName());win.setTitle("ISEKAI Launcher 1.0.2 056 | "+modeName()+" | "+(done?"OK":fail?"ERROR":"STOP"));go(0);
 if(closeAfterCancel){closeAfterCancel=false;close();return;}
 if(done&&opts[4]){int id=++serial;javax.swing.Timer t=new javax.swing.Timer(5000,e->{if(id==serial&&!busy&&page==0)close();});t.setRepeats(false);t.start();}
 });
 },"ISEKAI-Update").start();
 }
 int serial=0;
 void close(){
  if(busy&&step==2){
   if(JOptionPane.showConfirmDialog(win,"Dừng tải và đóng launcher? Dữ liệu đã tải được giữ cho lần tiếp theo.","Tạm dừng tải & thoát",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){closeAfterCancel=true;cancel=true;paused=false;}
   return;
  }
  if(busy||planBusy){JOptionPane.showMessageDialog(win,"Hãy chờ thao tác xác minh hoặc cài đặt kết thúc.");return;}
  win.dispose();System.exit(0);
 }
 record LocalCard(String name,Path root,String version,int mods){}
 volatile java.util.List<LocalCard> cards=java.util.List.of();
 void refreshLocal(){
  ArrayList<LocalCard> list=new ArrayList<>();ArrayList<Path> all=new ArrayList<>();
  for(boolean server:mode==2?new boolean[]{false,true}:new boolean[]{mode==1}){
   Path p=savedRoot(server);String v="—";int n=0;
   try{if(p!=null){v=Update.version(p,server);if(v==null)p=null;else try(var f=Files.list(p.resolve(server?"Server/mods":"mods"))){n=(int)f.filter(x->Files.isRegularFile(x)&&x.toString().toLowerCase(Locale.ROOT).endsWith(".jar")).count();}}}catch(Exception ignored){}
   if(p!=null)all.add(p);list.add(new LocalCard(server?"Server":"Client",p,v==null?"—":v,n));
  }
  cards=java.util.List.copyOf(list);
  roots=all.size()==list.size()?all.toArray(Path[]::new):new Path[0];
 }
 int matched(){return plans.stream().mapToInt(Plan::ok).sum();}
 int changes(){return (int)plans.stream().filter(p->!p.status().equals("Đã mới nhất")).count();}
 String totalSize(){
  if(!checked()||plans.stream().anyMatch(p->p.bytes()<0))return "—";
  return size(plans.stream().mapToLong(Plan::bytes).sum());
 }
 void card(LocalCard c,int x,int w){
  int y=221;panel(x,y,w,117);
  Plan p=checked()?plans.stream().filter(a->a.side().equalsIgnoreCase(c.name())).findFirst().orElse(null):null;
  boolean broken=c.version().equals("can sua");int accent=broken?G:c.root()==null?M:0x73e3a3;
  rect(x+12,y+12,40,40,10,0x393156);icon(c.name().equals("Server")?2:0,x+32,y+32,G);
  text(c.name().toUpperCase(Locale.ROOT),x+61,y+28,16,T,true);
  text(c.root()==null?"Chưa chọn thư mục":broken?"Cần sửa":p==null?"Đã nhận diện":fitted(p.status(),w-74,12),x+61,y+46,11,accent,false);
  text("Phiên bản  "+(broken?"Cần sửa":c.version()),x+14,y+75,14,T,true);
  label(c.root()==null?"Chọn trong mục kiểm tra":!opts[5]?"Đã ẩn đường dẫn":fitted(c.root().toString(),w-28,12),x+14,y+98);
 }
 void protectCard(){
  int x=824,y=221,w=268;panel(x,y,w,117);icon(2,x+17,y+17,G);text("BẢO VỆ DỮ LIỆU",x+35,y+23,14,G,true);
  String[] names={"World / saves","Setting","Model hiện có"};
  String[] values={"Sao lưu riêng","Giữ tệp đã có","Giữ tệp đã có"};
  for(int i=0;i<3;i++){int yy=y+50+i*24;text(names[i],x+12,yy,12,T,false);text(values[i],x+128,yy,11,i==0?G:M,false);}
 }
 void actionTile(int x,String title,String subtitle,int type,Runnable r){
  boolean hot=hit(x,571,270,78,r);panel(x,571,270,78);if(hot)rect(x+1,572,268,76,13,0x302b4c);
  icon(type,x+27,599,A);text(title,x+50,604,15,T,true);text(subtitle,x+16,630,11,M,false);text("›",x+242,609,20,G,true);
 }
 void home(){
  hero();int n=cards.size();int w=n==1?558:272;
  if(n==0)card(new LocalCard(mode==1?"Server":"Client",null,"—",0),252,558);
  else for(int i=0;i<n;i++)card(cards.get(i),252+i*288,w);
  protectCard();
  panel(252,353,840,202);icon(1,273,378,G);text("CẬP NHẬT AN TOÀN",294,384,19,G,true);
  String[] targets={"Client","Server","Cả hai"};
  for(int i=0;i<3;i++){int target=i,xx=800+i*90;boolean hot=!busy&&!planBusy&&hit(xx,363,84,29,()->switchMode(target));
   rect(xx,363,84,29,14,mode==i?0x50417e:hot?0x303b54:0x161a2f);
   center(targets[i],xx+42,383,12,mode==i?G:M);
  }
  String status=paused?"Đang tạm dừng":busy?stage:done?"Hoàn tất":fail?"Cần kiểm tra":checked()?changes()==0?"Đã mới nhất":"Sẵn sàng cập nhật":"Chờ kiểm tra phiên bản";
  text(fitted(status,470,16),273,415,16,T,true);
  text(pc>=0?pc+"%":busy?"…":"—",739,415,20,A,true);
  rect(273,428,510,13,12,0x343650);
  if(pc>=0)rect(273,428,510*Math.max(0,Math.min(100,pc))/100,13,12,A);else if(busy)rect(273+(frame*7)%390,428,120,13,12,A);
  String[] steps={"Kiểm tra","Tải xuống","Xác minh","Cài đặt"};
  int pstep=step<0?-1:step<2?0:step==2?1:step==3?2:3;
  for(int i=0;i<4;i++){int xx=282+i*162;int color=i<=pstep?A:B;line(xx,464,xx+(i==3?0:162),464,color);rect(xx-5,459,10,10,10,color);text(steps[i],Math.min(xx-7,744),487,12,i<=pstep?A:M,false);}
  text(fitted(metric.isEmpty()?detail:metric,511,12),274,523,12,M,false);
  if(busy&&step==2&&!preview){
   btn(paused?"Tiếp tục":"Tạm dừng",805,402,267,45,0x5e479f,()->{if(busy&&step==2)paused=!paused;});
   outline("Dừng tải (giữ phần đã tải)",805,459,267,43,true,()->{if(busy&&step==2){cancel=true;paused=false;}});
  }else if(busy){text("Đang xử lý an toàn",823,427,15,G,true);label("Không đóng trong lúc cài.",823,453);}
  else{
   btn("Cập nhật",805,402,267,45,G,()->manualUpdate());
   outline("Kiểm tra phiên bản",805,459,267,43,!planBusy,()->compare(false));
  }
  label("Thao tác thủ công • Smart / Full • SHA-256",805,530);
  actionTile(252,"Kiểm tra tệp","Đối chiếu mod / SHA-256",2,()->go(2));
  actionTile(537,"Sao lưu & phục hồi","Xem bản sao theo từng lượt",5,()->go(6));
  actionTile(822,"Nhật ký chi tiết","Theo dõi lịch sử và lỗi",3,()->go(3));
 }
 final ArrayDeque<Double> rates=new ArrayDeque<>();
 void sample(double speed){
  if(rates.size()>=80)rates.removeFirst();
  rates.addLast(Math.max(0,speed)/1048576.);
 }
 void chart(){
  int x=285,y=419;
  if(rates.isEmpty()){label(busy?"Đang chờ dữ liệu tốc độ…":"Chưa có dữ liệu tải trong phiên.",x,y+33);return;}
  double max=Math.max(.01,Collections.max(rates));
  label("Tốc độ tải",x,y+21);
  text(String.format(Locale.ROOT,"Đỉnh %.1f MiB/s",max),x,y+45,13,A,true);
  int i=80-rates.size();
  for(double d:rates){int h=Math.max(2,(int)(52*d/max));rect(x+190+i++*7,y+55-h,5,h,4,paused?G:A);}
 }
 void progress(){
 if(page==1){home();return;}
 panel(252,87,840,548);
 if(!busy&&page==2){healthPage();return;}
 text(paused?"Đang tạm dừng":shorten(stage,34),284,150,25,T,true);
 text(pc>=0?pc+"%":"…",941,150,31,A,true);
 label(shorten(detail,88),285,187);rect(284,214,776,13,13,B);
 if(pc>=0)rect(284,214,776*pc/100,13,13,A);else if(busy)rect(284+(frame*7)%650,214,125,13,13,A);
 String[] steps={"Kết nối","Chọn bản","Tải gói","Xác minh","Đồng bộ","Hoàn tất"};
 for(int i=0;i<6;i++){
  int x=284+i*131;int tint=i<step?A:i==step?G:M;
  rect(x,250,121,4,4,i<=step?tint:B);
  text("0"+(i+1)+"  "+steps[i],x,279,13,tint,true);
 }
 chart();
 String[] vals=metric.split("   •   ");
 for(int i=0;i<3;i++){int x=284+262*i;rect(x,305,250,99,16,BG);label((vals.length==3?new String[]{"Đã tải","Tốc độ","Thời gian"}:new String[]{"Chế độ","Java","Cập nhật"})[i],x+20,337);String val=vals.length==3?vals[i]:new String[]{modeName(),""+Runtime.version().feature(),"Smart / Full"}[i];text(fitted(val,205,17),x+20,378,16,T,true);}
 if(!preview&&busy&&step==2){
 btn(paused?"Tiếp tục":"Tạm dừng",284,496,179,51,A,()->{if(busy&&step==2)paused=!paused;});
 btn("Hủy tải",482,496,164,51,B,()->{if(!preview&&busy&&step==2){cancel=true;paused=false;}});
 label("Chỉ tạm dừng hoặc hủy trong lúc tải gói game.",285,587);
 }else if(!busy)btn("Kiểm tra bản mới",284,496,210,51,A,()->compare(false));
 else label("Không đóng ứng dụng trong khi xác minh hoặc cài đặt.",284,510);
 }
 Path prefs(){return Update.state.resolve("desktop6-"+side+".properties");}
 void save(){if(preview)return;
 try{Files.createDirectories(Update.state);Properties p=new Properties();for(int i=0;i<opts.length;i++)p.setProperty("option"+i,""+opts[i]);try(var o=Files.newOutputStream(prefs())){p.store(o,null);}}
 catch(Exception e){JOptionPane.showMessageDialog(win,e.getMessage());}
 }
 volatile java.util.List<LauncherHealth.Report> healthRows=java.util.List.of();
 volatile java.util.List<LauncherHealth.Download> downloadRows=java.util.List.of();
 volatile boolean downloadBusy;
 String healthNote="Quét cục bộ: không tải, không ghi dữ liệu game.";
 String downloadNote="Chỉ dùng lại gói đúng phiên bản, loại tệp và SHA-256.";
 String num(long n){return n<0?"Cần kiểm tra":Long.toString(n);}
 String disk(long n){return n<0?"—":String.format(Locale.ROOT,"%.1f GiB",n/1073741824.);}
 LauncherHealth.Report health(String side){return healthRows.stream().filter(r->r.side().equalsIgnoreCase(side)).findFirst().orElse(null);}
 void runHealth(){
  if(busy||planBusy)return;
  if(preview){healthRows=cards.stream().map(c->new LauncherHealth.Report(c.name(),"0.3.50",30L*1073741824,1,80,55,116,2,"MẪU",true,"Dữ liệu mô phỏng","Bản xem trước","58/58","Dữ liệu mẫu",1610612736L)).toList();healthNote="Dữ liệu minh họa, không phải máy thật.";repaint();return;}
  planBusy=true;healthNote="Đang quét dung lượng, dữ liệu và tiến trình cục bộ…";
  final int scope=mode;
  new Thread(()->{
   ArrayList<LauncherHealth.Report> result=new ArrayList<>();ArrayList<LocalCard> local=new ArrayList<>();ArrayList<Path> paths=new ArrayList<>();String error=null;
   try{
    for(boolean server:scope==2?new boolean[]{false,true}:new boolean[]{scope==1}){
     Path root=roots.length==(scope==2?2:1)?roots[server&&scope==2?1:0]:savedRoot(server);if(root==null){LocalCard card=cards.stream().filter(c->c.name().equals(server?"Server":"Client")).findFirst().orElse(null);root=card==null?null:card.root();}
     if(root==null)root=Update.choose(server,new BufferedReader(new StringReader("")));
     if(root==null)throw new IOException("Đã hủy chọn thư mục.");
     LauncherHealth.Report r=LauncherHealth.scan(root,server);result.add(r);paths.add(root);
     int mods=0;try(var ls=Files.list(root.resolve(server?"Server/mods":"mods"))){mods=(int)ls.filter(f->f.toString().endsWith(".jar")).count();}catch(IOException ignored){}
     local.add(new LocalCard(r.side(),root,r.version(),mods));
    }
   }catch(Exception ex){error=reason(ex);}
   String err=error;SwingUtilities.invokeLater(()->{planBusy=false;healthRows=java.util.List.copyOf(result);if(err!=null||!Arrays.equals(planRoots,paths.toArray(Path[]::new)))clearPlan();if(err!=null)healthRows=java.util.List.of();if(err==null){cards=java.util.List.copyOf(local);roots=paths.toArray(Path[]::new);healthNote="Đã quét cục bộ; số lượng tệp không phải xác nhận 58 model mặc được.";}else healthNote="Chưa hoàn tất: "+err;log("Chẩn đoán: "+(err==null?"xong":err));repaint();});
  },"ISEKAI-Health").start();
 }
 void healthPage(){
  text("TRUNG TÂM CHẨN ĐOÁN",278,129,21,G,true);
  label(fitted(healthNote,765,13),280,155);
  int y=176;
  for(LocalCard c:cards){
   LauncherHealth.Report r=health(c.name());panel(273,y,797,156);
   text(c.name()+" • "+(r==null?c.version():r.version()),290,y+24,17,T,true);
   text(r==null?"Chưa quét":fitted(r.warning(),370,12),650,y+24,12,r==null?M:r.warning().startsWith("Chưa")?A:G,true);
   String[] titles={"Ổ đĩa trống","World có sẵn","Tệp setting","Model / ID","Tệp xem trước"};
   String[] values=r==null?new String[]{"—","—","—","—","—"}:new String[]{disk(r.free()),num(r.worlds()),num(r.configFiles()),r.models(),num(r.previewFiles())};
   for(int i=0;i<5;i++){int xx=290+i*153;rect(xx,y+39,144,60,10,BG);text(titles[i],xx+9,y+58,11,M,false);text(fitted(values[i],128,15),xx+9,y+83,16,i==0?A:T,true);}
   label(r==null?"Kiểm tra tiến trình và quyền ghi sau khi quét.":fitted(r.idle()+"   •   "+(r.writable()?"Có quyền ghi":"Thiếu quyền ghi")+"   •   "+r.snapshots()+" bản hợp lệ",750,13),290,y+128);
   y+=165;
  }
  if(cards.isEmpty())label("Chọn bản cài để kiểm tra.",281,211);
  label("Ước tính dự phòng gồm gói tải, cấu hình và world của host.",280,520);
  outline("Chi tiết",903,493,165,38,!healthRows.isEmpty(),()->{
   StringBuilder list=new StringBuilder();for(var v:healthRows)list.append(v.side()+" • "+v.models()+" • "+v.ysmFiles()+" tệp YSM • cần khoảng "+disk(v.needed())+"\n"+v.detail()+"\n");
   showText("Kiểm tra dữ liệu",list.toString());
  });
  outline("Quét sức khỏe",273,544,245,48,!planBusy&&!busy,this::runHealth);
  outline("Đối chiếu SHA-256",529,544,245,48,!planBusy&&!busy,()->compare(false));
  if(!planBusy&&!busy)btn("Sửa / cập nhật",785,544,285,48,G,this::manualUpdate);else outline("Đang xử lý…",785,544,285,48,false,()->{});
 }
 void refreshDownloads(){
  if(downloadBusy)return;
  if(preview){downloadRows=java.util.List.of(new LauncherHealth.Download("v0.3.50","Client","Smart-Client.zip",18700000,System.currentTimeMillis()));downloadNote="Dữ liệu minh họa • Kho thật chỉ lưu gói tải dở.";return;}
  downloadBusy=true;new Thread(()->{
   java.util.List<LauncherHealth.Download> r;String error=null;
   try{r=LauncherHealth.downloads();}catch(Exception ex){r=java.util.List.of();error=reason(ex);}
   var rows=r;String err=error;SwingUtilities.invokeLater(()->{downloadBusy=false;downloadRows=rows;downloadNote=err==null?"Chỉ dùng lại gói đúng phiên bản, loại tệp và SHA-256.":"Không đọc được kho tải: "+err;repaint();});
  },"ISEKAI-Downloads").start();
 }
 void clearDownloads(){
  if(preview||busy||planBusy||downloadBusy||downloadRows.isEmpty())return;
  if(JOptionPane.showConfirmDialog(win,"Xóa các gói tải tạm? Không xóa mod, world, setting hay model. Lần cập nhật sau sẽ tải lại.","Dọn kho tải",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  planBusy=true;new Thread(()->{
   long n=0;String error=null;try{n=LauncherHealth.clearDownloads();}catch(Exception e){error=e.getMessage();}
   long count=n;String err=error;SwingUtilities.invokeLater(()->{planBusy=false;log(err==null?"Đã dọn "+count+" gói tải tạm":"Dọn kho lỗi: "+err);if(err!=null)JOptionPane.showMessageDialog(win,err);refreshDownloads();repaint();});
  },"ISEKAI-CacheClean").start();
 }
 void downloadsPage(){
  panel(252,87,840,562);text("KHO TẢI THÔNG MINH",277,131,23,G,true);
  label(fitted(downloadNote,750,13),277,160);
  panel(273,181,797,71);text("Đã lưu "+downloadRows.size()+" gói",293,210,18,T,true);text(size(downloadRows.stream().mapToLong(LauncherHealth.Download::bytes).sum()),294,233,13,A,true);
  btn(downloadBusy?"Đang đọc…":"Làm mới",850,195,194,42,0x544083,this::refreshDownloads);
  outline("Dọn kho tải",665,195,174,42,!busy&&!planBusy&&!downloadBusy&&!downloadRows.isEmpty(),this::clearDownloads);
  int y=268;
  for(var d:downloadRows.stream().limit(5).toList()){
   panel(273,y,797,55);text(d.side()+"  •  "+d.tag(),290,y+20,12,G,true);text(fitted(d.name(),450,13),290,y+42,13,T,false);
   text(size(d.bytes()),820,y+21,14,A,true);label(LauncherHealth.time(d.updated()),820,y+43);y+=62;
  }
  if(downloadRows.isEmpty())label("Chưa có gói tải dở hoặc gói cần dùng lại.",293,306);
  label("Mở lại launcher rồi chọn Cập nhật: gói khớp sẽ tự nối tải.",279,609);
  outline("Về cập nhật",878,593,188,38,true,()->go(1));
 }
 void makeSnapshot(LocalCard card){
  if(busy||planBusy||preview||card.root()==null)return;
  if(JOptionPane.showConfirmDialog(win,"Sao lưu cấu hình và tài nguyên hiện có của "+card.name()+"?\nKhông bao gồm bản sao toàn bộ world.","Tạo bản sao",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  planBusy=true;new Thread(()->{
   String error=null;try{LauncherHealth.snapshot(card.root(),card.name().equals("Server"),card.version());}catch(Exception ex){error=reason(ex);}
   String err=error;SwingUtilities.invokeLater(()->{planBusy=false;log(err==null?"Đã tạo bản sao "+card.name():"Sao lưu lỗi: "+err);JOptionPane.showMessageDialog(win,err==null?"Đã tạo bản sao cấu hình có SHA-256.":"Không thể sao lưu: "+err);repaint();});
  },"ISEKAI-Backup").start();
 }
 void backupPage(){
  panel(252,87,840,562);text("SAO LƯU & PHỤC HỒI",278,133,23,G,true);
  label("Tạo bản sao lưu cấu hình và model. Chọn Phục hồi để kiểm tra hoặc sao lưu world.",279,161);
  int y=184;
  for(LocalCard c:cards){
   panel(273,y,797,110);text(c.name(),293,y+29,17,T,true);
   label(c.root()==null?"Chưa nhận diện bản cài":fitted(c.root().resolve("ISEKAI-backups").toString(),385,12),293,y+59);
   outline("Tạo bản sao",704,y+15,158,36,c.root()!=null&&!busy&&!planBusy&&!preview,()->makeSnapshot(c));
   outline("Phục hồi / World",704,y+59,340,36,c.root()!=null&&!busy&&!planBusy&&!preview,()->manage(c));
   outline("Mở bản sao",875,y+15,169,36,c.root()!=null,()->open(c.root().resolve("ISEKAI-backups")));
   LauncherHealth.Report r=health(c.name());label(r==null?"Manifest SHA-256 theo từng lượt cập nhật":r.snapshots()+" bản hợp lệ • gần nhất "+r.lastSnapshot(),293,y+86);y+=119;
  }
  panel(273,y,797,105);text("Khôi phục giao dịch",293,y+30,17,T,true);
  label("Updater tự phục hồi giao dịch gián đoạn trước khi cài lần sau.",293,y+54);
  label("World đã chơi sau khi cập nhật cần bản sao world riêng.",293,y+79);
  outline("Nhật ký phục hồi",847,y+27,196,42,true,()->open(Update.state.resolve("updater.log")));
  text("BAT / Launcher: bản sao trước khi tự cập nhật",278,622,13,M,false);
  btn("Mở thư mục",885,596,183,40,0x544083,()->open(Update.state.resolve("backups").resolve(side)));
 }
 volatile String history="";
 boolean sameRoots(){
  if(planRoots.length!=cards.size()||!Arrays.equals(roots,planRoots))return false;
  for(int i=0;i<cards.size();i++)if(!Objects.equals(cards.get(i).root(),planRoots[i]))return false;
  return true;
 }
 void clearPlan(){
  plans=java.util.List.of();planRoots=new Path[0];checkedAt="";usePlan=false;verifiedMods=java.util.List.of();
  planNote="Chọn thư mục và kiểm tra phiên bản trước khi cập nhật.";
 }
 void remember(String event){
  if(preview)return;
  try{
   Update.configDirectory(Update.state);
   Path f=Update.state.resolve("launcher-history.txt");
   if(Files.exists(f,LinkOption.NOFOLLOW_LINKS)){Care.file(f);if(Files.size(f)>262144)Files.move(f,f.resolveSibling("launcher-previous.txt"),StandardCopyOption.REPLACE_EXISTING);}
   Files.writeString(f,java.time.LocalDateTime.now().withNano(0)+"  "+event+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
  }catch(Exception ignored){}
 }
 void showNotes(){
  String info="ISEKAI 0.3.56  ·  Launcher "+Care.BUILD+"\n\n"+
   "• Đồng nhất thư mục kiểm tra và cài đặt. Nút sửa tôn trọng tùy chọn xác nhận.\n"+
   "• Kiểm tra ID và SHA-256 của 58 model, kiểm tra bản sao và dung lượng.\n"+
   "• Khôi phục thử, phục hồi riêng setting, model và world.\n"+
   "• Giữ nguyên nội dung game 0.3.54.\n\nLỊCH SỬ CẬP NHẬT\n";
  try{var f=Update.state.resolve("launcher-history.txt");if(!preview&&Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&Files.size(f)<300000)info+=Files.readString(f);}catch(IOException ignored){}
  showText("Lịch sử và thay đổi",info);
 }
 void showText(String title,String content){
  JTextArea view=new JTextArea(content,18,55);view.setEditable(false);view.setLineWrap(true);view.setWrapStyleWord(true);view.setCaretPosition(0);
  JOptionPane.showMessageDialog(win,new JScrollPane(view),title,JOptionPane.INFORMATION_MESSAGE);
 }
 void exportReport(){
  if(preview||busy||planBusy)return;
  JFileChooser fc=new JFileChooser();fc.setSelectedFile(new File("ISEKAI-QA-"+System.currentTimeMillis()+".zip"));
  if(fc.showSaveDialog(win)!=JFileChooser.APPROVE_OPTION)return;
  Path f=fc.getSelectedFile().toPath();
  try(var z=new java.util.zip.ZipOutputStream(Files.newOutputStream(f,StandardOpenOption.CREATE_NEW))){
   StringBuilder report=new StringBuilder("Launcher "+Care.BUILD+" / Java "+Runtime.version().feature()+" / "+modeName()+"\n");
   for(var card:cards)report.append(card.name()+" "+card.version()+"  JAR "+card.mods()+"\n");
   for(var h:healthRows)report.append(h.side()+" worlds="+h.worlds()+" YSM="+h.ysmFiles()+" valid backups="+h.snapshots()+" "+h.warning()+"\n");
   for(var p:plans)report.append(p.side()+" -> "+p.target()+" "+p.status()+" missing="+p.missing()+" changed="+p.changed()+" extra="+p.extra()+"\n");
   report.append("Lỗi gần nhất: ").append(why.isEmpty()?"Không":why.split(":",2)[0].replaceAll("[^A-Za-z0-9.$]","")).append("\n");
   z.putNextEntry(new java.util.zip.ZipEntry("kiem-tra.txt"));z.write(report.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));z.closeEntry();
   Path hist=Update.state.resolve("launcher-history.txt");
   if(Files.isRegularFile(hist,LinkOption.NOFOLLOW_LINKS)&&Files.size(hist)<300000){
    z.putNextEntry(new java.util.zip.ZipEntry("lich-su.txt"));Files.copy(hist,z);z.closeEntry();
   }
   log("Đã xuất báo cáo chẩn đoán");repaint();
  }catch(IOException e){JOptionPane.showMessageDialog(win,e.getMessage());}
 }
 void manage(LocalCard c){
  if(preview||busy||planBusy||c.root()==null)return;
  boolean server=c.name().equals("Server");
  Path r=c.root();
  String[] options={"Kiểm tra bản sao","Sao lưu world","Khôi phục world ra thư mục mới","Khôi phục setting","Khôi phục model","Thử phục hồi setting riêng","Thử phục hồi model riêng"};
  var chosen=JOptionPane.showInputDialog(win,c.name()+"  •  "+r,"Sao lưu và phục hồi",JOptionPane.PLAIN_MESSAGE,null,options,options[0]);
  int action=Arrays.asList(options).indexOf(chosen);if(action<0)return;
  planBusy=true;
  new Thread(()->{
   String msg;
   try{
    Care.plain(r);Update.require(Update.version(r,server)!=null,"Thư mục đã đổi");
    Update.idle(r,server);
    try(var ch=java.nio.channels.FileChannel.open(r.resolve(".isekai-update.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);var lock=ch.tryLock()){
     Update.require(lock!=null&&Files.notExists(Update.journal(server)),"Hãy hoàn tất giao dịch cập nhật trước.");
     msg=manageLocked(r,server,action,options[action]);
    }
   }catch(Exception ex){msg="Chưa hoàn tất. "+ex.getMessage();}
   String result=msg;SwingUtilities.invokeLater(()->{planBusy=false;clearPlan();healthRows=java.util.List.of();showText("Kết quả",result);repaint();});
  },"ISEKAI-Restore").start();
 }
 Path selectBackup(java.util.List<Path> a,String title)throws Exception{
  Update.require(!a.isEmpty(),"Chưa có bản sao phù hợp.");
  String[] rows=a.stream().map(f->LauncherHealth.time(LauncherHealth.mtime(f))+"  "+f.getFileName()).toArray(String[]::new);
  Object answer=ask(()->JOptionPane.showInputDialog(win,title,"Chọn bản sao",JOptionPane.PLAIN_MESSAGE,null,rows,rows[0]));
  if(answer==null)throw new IOException("Đã hủy.");
  return a.get(Arrays.asList(rows).indexOf(answer));
 }
 String manageLocked(Path r,boolean server,int action,String title)throws Exception{
  Path g=Care.game(r,server),dir=Care.base(r).resolve("worlds");
  if(action==1){
   Path world;
   if(server)world=Care.active(r);
   else {Path d=g.resolve("saves");Care.plain(d);try(var s=Files.list(d)){world=selectBackup(s.filter(p->Files.isRegularFile(p.resolve("level.dat"),LinkOption.NOFOLLOW_LINKS)).toList(),title);}}
   Care.file(world.resolve("level.dat"));Update.requireSpace(Files.getFileStore(r).getUsableSpace(),Care.bytes(world)+67108864,r.toString());
   return "Đã sao lưu world tại "+Update.copyWorld(r,world,server);
  }
  var list=LauncherHealth.manifests(r,server);
  if(action==0){
   StringBuilder out=new StringBuilder();
   for(Path f:list)try{int n=Care.inventory(r,server,f).size();out.append(f.getFileName()+"  •  "+n+" tệp  •  "+(Care.verified(f)?"Đã xác minh":"Bản cũ, chỉ kiểm tra nội dung")+"\n");}catch(Exception ex){out.append(f.getFileName()+"  •  Lỗi "+ex.getMessage()+"\n");}
   if(Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS))try(var ls=Files.list(dir)){
    for(Path f:ls.filter(p->p.toString().endsWith(".zip")).toList())try{out.append(f.getFileName()+"  •  "+(Care.verified(f)?"Đã xác minh":"ZIP cũ chưa có hash")+"\n");}catch(Exception ex){out.append("Lỗi "+ex.getMessage()+"\n");}
   }
   return out.length()==0?"Chưa có bản sao.":out.toString();
  }
  if(action==2){
   Update.require(Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS),"Chưa có bản sao world.");Care.plain(dir);Path zip;
   try(var ls=Files.list(dir)){zip=selectBackup(ls.filter(f->f.toString().endsWith(".zip")&&Files.isRegularFile(Care.seal(f),LinkOption.NOFOLLOW_LINKS)).sorted(Comparator.comparingLong(LauncherHealth::mtime).reversed()).toList(),title);}
   return "World gốc vẫn được giữ. Đã khôi phục tại "+Care.restoreWorld(r,server,zip)+(server?"\nĐể dùng bản này, đặt level-name trong server.properties theo tên thư mục vừa tạo trước khi mở host.":"");
  }
  Path f=selectBackup(list,title);boolean trial=action>=5;
  if(!trial)Update.require(Care.verified(f),"Bản cũ thiếu mã kiểm tra. Hãy phục hồi thử vào thư mục riêng.");
  if(!trial&&!ask(()->JOptionPane.showConfirmDialog(win,title+"\n"+f+"\nĐích: "+g+"\nSao lưu trước và thay các tệp cùng tên?","Xác nhận",JOptionPane.YES_NO_OPTION)==0))return "Đã hủy.";
  return "Hoàn tất tại "+Care.restoreFiles(r,server,f,action==4||action==6?1:0,trial);
 }

 void other(){
 panel(252,87,840,585);
 if(page==4){
 title("Tùy chỉnh trình cập nhật",282,131);btn("Đặt lại",942,104,122,40,B,()->{if(busy||planBusy)return;clearPlan();opts=new boolean[]{false,false,false,true,false,true,false};save();});
 String[] settings={"Chế độ thủ công","Tự đồng bộ sau khi bấm cập nhật","Luôn chọn lại thư mục","Hiệu ứng giao diện","Đóng sau khi hoàn tất","Hiển thị đường dẫn","Máy cấu hình yếu"};
 String[] help={"Không kiểm tra hoặc tải khi mở BAT","Tắt để hỏi trước khi tải gói game hoặc sửa mod","Bỏ qua đường dẫn đã nhớ khi kiểm tra thủ công","Giảm hiệu ứng trang trí nếu muốn","Tự thoát sau 5 giây khi thành công","Tắt để ẩn đường dẫn trên trang Tổng quan","Tắt chuyển động nền để giảm tải"};
 for(int i=0;i<7;i++){int y=162+i*65,j=i;line(282,y,1060,y,B);text(settings[i],283,y+27,15,T,true);label(help[i],283,y+49);
 if(i==0){text("LUÔN BẬT",970,y+36,13,G,true);continue;}boolean hot=hit(283,y+1,780,63,()->{if(busy||planBusy)return;opts[j]=!opts[j];if(j==2)clearPlan();save();});
 rect(1005,y+18,52,28,28,opts[i]?A:hot?M:B);rect(1009+(opts[i]?24:0),y+22,20,20,20,opts[i]?BG:T);}
 label("Cài đặt được lưu riêng cho "+modeName()+".",284,649);return;}
 title("Hoạt động trong phiên",282,136);
 btn("Lịch sử và thay đổi",785,103,272,42,B,this::showNotes);
 outline("Xuất ZIP chẩn đoán",748,588,310,48,!preview&&!busy&&!planBusy,this::exportReport);
 int y=173;for(String row:logs){line(282,y,1061,y,B);icon(3,302,y+30,A);text(shorten(row,72),333,y+36,15,T,false);y+=60;}
 if(!why.isEmpty())text(shorten(why,89),282,557,14,G,false);
 btn("Mở nhật ký lỗi",282,588,190,48,A,()->open(Update.state.resolve("updater.log")));
 btn("Thư mục sao lưu BAT",495,588,235,48,B,()->open(Update.state.resolve("backups").resolve(side)));
 }
 // Read-only planner: verified official index; never performs recovery, install or self-update.
 record Plan(String side,String local,String target,String status,int ok,int changed,int missing,int extra,String asset,long bytes,String note,java.util.List<String> details) {}
 java.util.List<Plan> plans=java.util.List.of();
 volatile boolean planBusy;
 volatile Path[] planRoots={};
 volatile boolean usePlan;
 String planNote="Chọn thư mục để đối chiếu với MODS.txt chính thức.";
 String checkedAt="",remoteBat="—";
 static Plan inspectPlan(Path root,boolean server,String tag,String sums,Path index)throws Exception{
  String side=server?"Server":"Client",current=Update.version(root,server);
  Update.require(current!=null,"Không nhận diện được "+side);
  Path mods=root.resolve(server?"Server/mods":"mods");
  Map<String,String> expected=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  for(String row:Files.readAllLines(index)){
   String[] a=row.split("\\t",3);
   if(!a[0].equals(server?"SERVER":"CLIENT"))continue;
   Update.require(a.length==3&&a[1].matches("[a-fA-F0-9]{64}")&&a[2].endsWith(".jar")&&Path.of(a[2]).getNameCount()==1&&!Path.of(a[2]).isAbsolute(),"MODS.txt lỗi");
   Update.require(expected.put(a[2],a[1])==null,"Trùng tên mod");
  }
  Update.require(!expected.isEmpty(),"Thiếu danh sách mod");
  Map<String,Path> actual=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  if(Files.isDirectory(mods))try(var list=Files.list(mods)){
   for(Path f:list.toList())if(f.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))actual.put(f.getFileName().toString(),f);
  }
  int ok=0,changed=0,missing=0,extra=0;java.util.List<String> details=new ArrayList<>();
  for(var entry:expected.entrySet()){
   Path f=actual.get(entry.getKey());
   if(f==null){missing++;details.add("THIẾU  |  "+entry.getKey());}
   else if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)||!Update.hash(f).equalsIgnoreCase(entry.getValue())){changed++;details.add("KHÁC HASH  |  "+entry.getKey());}
   else {ok++;details.add("KHỚP  |  "+entry.getKey());}
  }
  for(String n:actual.keySet())if(!expected.containsKey(n)){extra++;details.add("NGOÀI DANH SÁCH  |  "+n);}
  String target=tag.substring(1),full=(server?"Isekai-":"ISEKAI-")+target+(server?"-Server.zip":"-Client.mrpack");
  boolean newer=!current.equals("can sua")&&Update.gameVersion(current).compareTo(Update.gameVersion(target))>0;
  boolean healthy=!newer&&target.equals(current)&&Update.healthy(root,server,index);
  if(newer)return new Plan(side,current,target,"Không hạ phiên bản",ok,changed,missing,extra,"Không tải",0,"Bản cài mới hơn bản công khai.",java.util.List.copyOf(details));
  if(healthy)return new Plan(side,current,target,"Đã mới nhất",ok,changed,missing,extra,"Không cần tải",0,"Đã đối chiếu mod và tệp hỗ trợ.",java.util.List.copyOf(details));
  String pkg=Update.mini(root,server,sums,index,full);
  Update.expectedBat(sums,pkg);
  return new Plan(side,current,target,target.equals(current)||current.equals("can sua")?"Cần sửa chữa":"Có bản cập nhật",ok,changed,missing,extra,pkg,-1,
   pkg.startsWith("Smart-")?"Smart: các mod nền đã khớp.":"Full: thiếu hoặc khác mod nền.",java.util.List.copyOf(details));
 }
 static long remoteSize(String tag,String asset){
  try{
   var req=java.net.http.HttpRequest.newBuilder(java.net.URI.create(Update.base+"download/"+tag+"/"+asset)).timeout(java.time.Duration.ofSeconds(8)).header("User-Agent","Isekai-Launcher/1.0.2").method("HEAD",java.net.http.HttpRequest.BodyPublishers.noBody()).build();
   var res=Update.http.send(req,java.net.http.HttpResponse.BodyHandlers.discarding());
   if(res.statusCode()==200)return res.headers().firstValueAsLong("Content-Length").orElse(-1);
  }catch(Exception ignored){}return -1;
 }
 Path savedRoot(boolean server){
  try{
   String p;
   if(mode==2&&Files.isRegularFile(Update.state.resolve("pair.properties"))){Properties props=new Properties();try(var in=Files.newInputStream(Update.state.resolve("pair.properties"))){props.load(in);}p=props.getProperty("root"+(server?1:0));}
   else {
    Path single=Update.state.resolve((server?"server":"client")+".txt");
    if(Files.isRegularFile(single))p=Files.readString(single).strip();
    else {Properties props=new Properties();try(var in=Files.newInputStream(Update.state.resolve("pair.properties"))){props.load(in);}p=props.getProperty("root"+(server?1:0));}
   }
   if(p==null||p.isBlank())return null;
   Path root=Path.of(p);if(!root.isAbsolute())return null;root=root.toRealPath();
   return Update.version(root,server)!=null?root:null;
  }catch(Exception ignored){return null;}
 }
 void samplePlan(){
  java.util.List<Plan> sample=new ArrayList<>();
  if(mode!=1)sample.add(new Plan("Client","0.3.49","0.3.50","Có bản cập nhật",63,0,1,1,"Smart-Client.zip",36L*1024*1024,"Smart: các mod nền đã khớp.",java.util.List.of("THIẾU  |  Isekai-0.3.50.jar","NGOÀI DANH SÁCH  |  Isekai-0.3.49.jar","KHỚP  |  Mod nền (minh họa)")));
  if(mode!=0)sample.add(new Plan("Server","0.3.49","0.3.50","Có bản cập nhật",51,0,1,1,"Smart-Server.zip",36L*1024*1024,"Smart: các mod nền đã khớp.",java.util.List.of("THIẾU  |  Isekai-0.3.50.jar","NGOÀI DANH SÁCH  |  Isekai-0.3.49.jar","KHỚP  |  Mod nền (minh họa)")));
  plans=java.util.List.copyOf(sample);remoteBat="1.0.2";planNote="Dữ liệu minh họa • Không phải trạng thái cài đặt thật.";checkedAt="BẢN XEM TRƯỚC";
 }
 static String reason(Exception ex){
  String reason=ex.getMessage();
  return reason==null||reason.isBlank()?"Không hoàn tất thao tác ("+ex.getClass().getSimpleName()+"). Hãy kiểm tra kết nối và thử lại.":reason;
 }
 void compare(boolean reselect){
  if(busy||planBusy)return;
  if(preview){samplePlan();go(5);return;}
  planBusy=true;healthRows=java.util.List.of();planRoots=new Path[0];planNote="Đang tải manifest và kiểm tra SHA-256. Không cài đặt.";plans=java.util.List.of();go(5);
  new Thread(()->{
   var manifestStates=new ArrayList<java.util.List<String>>();Path index=null,batFile=null;String batVersion="—";java.util.List<Plan> result=new ArrayList<>();java.util.List<Path> chosen=new ArrayList<>();String err=null;
   try{
    String tag=Update.retry(Update::latestTag);String dir=Update.base+"download/"+tag+"/",sums=Update.retry(()->Update.manifest(dir));
    index=Files.createTempFile("isekai-compare-",".txt");final Path f=index;
    Update.retry(()->{Update.fetchBat(dir+"MODS.txt",f);return true;});
    Update.require(Update.hash(index).equalsIgnoreCase(Update.expectedBat(sums,"MODS.txt")),"Sai SHA-256 MODS.txt");
    String batName="CAP-NHAT-"+side.toUpperCase(Locale.ROOT)+".bat";batFile=Files.createTempFile("isekai-compare-",".bat");final Path b=batFile;
    Update.retry(()->{Update.fetchBat(dir+batName,b);return true;});
    Update.require(Update.hash(b).equalsIgnoreCase(Update.expectedBat(sums,batName)),"Sai SHA-256 BAT");
    var published=Update.launcherVersion(b,side);Update.require(published!=null,"Sai BAT công khai");batVersion=published.equals(Update.number("9.3"))?DISPLAY_VERSION:published.equals(Update.number("9.1"))?"1.0.1":published.equals(Update.number("9.0"))?"1.0.0":"BAT "+published;
    for(boolean server:mode==2?new boolean[]{false,true}:new boolean[]{mode==1}){
     Path root=reselect||opts[2]?null:roots.length==(mode==2?2:1)?roots[server&&mode==2?1:0]:savedRoot(server);
     if(root==null&&!reselect&&!opts[2]&&roots.length==(mode==2?2:1))root=roots[server&&mode==2?1:0];
     if(root==null)root=Update.choose(server,new BufferedReader(new StringReader("")));
     if(root==null)throw new IOException("Đã hủy chọn thư mục.");
     chosen.add(root);var initial=modState(root,server);Plan p=inspectPlan(root,server,tag,sums,index);
     Update.require(initial.equals(modState(root,server)),"Mod đang thay đổi, hãy thử lại.");manifestStates.add(initial);
     long bytes=p.bytes()==0?0:remoteSize(tag,p.asset());
     result.add(new Plan(p.side(),p.local(),p.target(),p.status(),p.ok(),p.changed(),p.missing(),p.extra(),p.asset(),bytes,p.note(),p.details()));
    }
   }catch(Exception ex){err=reason(ex);}finally{if(index!=null)try{Files.deleteIfExists(index);}catch(IOException ignored){}if(batFile!=null)try{Files.deleteIfExists(batFile);}catch(IOException ignored){}}
   if(err==null&&(result.size()!=(mode==2?2:1)||result.size()!=chosen.size()))err="Chưa kiểm tra đủ thư mục.";
   if(err!=null){result.clear();chosen.clear();batVersion="—";}
   String error=err,checkedBat=batVersion;java.util.List<Plan> verified=java.util.List.copyOf(result);Path[] selected=chosen.toArray(Path[]::new);
   SwingUtilities.invokeLater(()->{planBusy=false;plans=verified;remoteBat=checkedBat;checkedAt=java.time.LocalTime.now().withNano(0).toString();
    if(error==null){verifiedMods=java.util.List.copyOf(manifestStates);roots=selected;planRoots=selected;planNote="Đã xác minh manifest. Không thay đổi game; gói được tính lại khi cài.";last="v"+verified.get(0).target();version=verified.stream().map(Plan::local).distinct().reduce((a,b)->a+" / "+b).orElse("—");count=verified.stream().mapToInt(p->p.ok()+p.changed()+p.extra()).sum()+" JAR";ArrayList<LocalCard> local=new ArrayList<>();for(int i=0;i<verified.size();i++){Plan p=verified.get(i);local.add(new LocalCard(p.side(),selected[i],p.local(),p.ok()+p.changed()+p.extra()));}cards=java.util.List.copyOf(local);}
    else {clearPlan();planNote="Chưa hoàn tất: "+error;}
    repaint();});
  },"ISEKAI-Compare").start();
 }
 String size(long n){return n<0?"Chưa có dung lượng":n==0?"0 MiB":String.format(Locale.ROOT,"%.1f MiB",n/(1024.0*1024.0));}
 String fitted(String s,int width,int font){g.setFont(new Font("Dialog",0,font));while(s.length()>1&&g.getFontMetrics().stringWidth(s)>width)s=s.substring(0,s.length()-2)+"…";return s;}
 void comparison(){
  panel(252,87,840,120);
  text("SO SÁNH THÔNG MINH",277,112,11,A,true);
  text("Game hiện tại  →  Bản mới nhất",277,147,21,T,true);
  label(fitted(planNote,555,13),277,180);
  btn(planBusy?"Đang kiểm tra…":"Quét lại",912,118,150,44,A,()->compare(false));
  int y=222;
  if(plans.isEmpty()){
   panel(252,y,840,325);text(planBusy?"Đang kiểm tra dữ liệu":"Chưa có kết quả so sánh",282,y+52,22,T,true);
   label("Kiểm tra phiên bản, tính toàn vẹn mod và gói Smart / Full.",282,y+90);
   btn("Chọn thư mục",282,y+125,220,48,B,()->compare(true));
  }
  for(Plan p:plans){
   panel(252,y,840,159);text(p.side(),274,y+29,18,T,true);
   int badge=p.status().equals("Đã mới nhất")?A:p.status().equals("Không hạ phiên bản")?G:0x9bbaff;
   text(p.status(),425,y+29,13,badge,true);
   text(p.local().equals("can sua")?"Cần sửa":p.local(),274,y+66,25,T,true);
   text("→",390,y+65,24,M,true);text(p.target(),430,y+66,25,A,true);
   text(fitted(p.asset(),270,14),707,y+30,14,T,true);
   text(size(p.bytes()),707,y+60,20,G,true);label(fitted(p.note(),330,13),707,y+84);
   btn("Chi tiết mod",531,y+43,128,37,B,()->details(p));
   int[] counts={p.ok(),p.changed(),p.missing(),p.extra()};String[] lab={"Khớp hash","Khác hash","Thiếu","Ngoài danh sách"};int[] colors={A,G,G,0x9bbaff};
   for(int i=0;i<4;i++){int x=274+i*200;rect(x,y+103,184,40,10,BG);text(""+counts[i],x+12,y+128,17,colors[i],true);label(lab[i],x+48,y+127);}
   y+=169;
  }
  if(plans.size()==1){panel(252,391,840,153);text("Lựa chọn tải thông minh",274,424,18,T,true);
 text("SMART  ·  Nhẹ hơn",274,462,16,A,true);label("Chỉ khi các mod nền đã khớp SHA-256.",274,488);
 line(665,437,665,523,B);text("FULL  ·  Đầy đủ",690,462,16,G,true);label("Dùng khi mod nền thiếu hoặc hỏng.",690,488);}
 int footer=Math.max(560,y+7);label("Đối chiếu chỉ đọc • Tệp ngoài danh sách có thể là mod riêng.",274,footer+18);
  label("Launcher 1.0.2 · 056  •  GitHub "+remoteBat+"  •  "+checkedAt,274,footer+39);
  outline("Báo cáo",679,631,119,42,!planBusy&&!plans.isEmpty(),this::report);
  btn("Chọn thư mục",252,631,195,42,B,()->compare(true));
  btn("Trang phát hành",459,631,208,42,B,()->releasePage());
  outline("Cập nhật / sửa ngay",810,631,282,42,checked(),()->manualUpdate());
 }
 Path planRoot(boolean server){Path[] p=planRoots;return usePlan&&busy&&p.length==(mode==2?2:1)?p[mode==2&&server?1:0]:null;}
 String summary(){
  StringBuilder result=new StringBuilder("ISEKAI 1.0.2  |  "+modeName()+"  |  "+checkedAt+"\n"+planNote+"\n");
  for(Plan p:plans){
   result.append("\n").append(p.side()).append("   ").append(p.local()).append(" → ").append(p.target())
    .append("   ").append(p.status()).append("\n").append(p.asset()).append("   ").append(size(p.bytes()))
    .append("\nKhớp: ").append(p.ok()).append("   Thiếu: ").append(p.missing()).append("   Khác: ")
    .append(p.changed()).append("   Ngoài: ").append(p.extra()).append("\n");
   for(String row:p.details())if(!row.startsWith("KHỚP "))result.append(row).append('\n');
  }
  return result.toString();
 }
 void report(){
  JTextArea ta=new JTextArea(summary(),16,48);ta.setEditable(false);ta.setCaretPosition(0);
  ta.setLineWrap(true);ta.setWrapStyleWord(true);
  if(JOptionPane.showOptionDialog(win,new JScrollPane(ta),"Báo cáo kiểm tra",0,1,null,new String[]{"Lưu TXT","Đóng"},"Đóng")!=0||preview)return;
  JFileChooser fc=new JFileChooser();fc.setSelectedFile(new File("ISEKAI-"+side+"-"+System.currentTimeMillis()+".txt"));
  if(fc.showSaveDialog(win)!=JFileChooser.APPROVE_OPTION)return;
  Path dest=fc.getSelectedFile().toPath();
  try{
   if(!dest.toString().toLowerCase(Locale.ROOT).endsWith(".txt"))dest=dest.resolveSibling(dest.getFileName()+".txt");
   Files.writeString(dest,ta.getText(),StandardOpenOption.CREATE_NEW);log("Đã lưu báo cáo "+modeName());
  }catch(IOException ex){JOptionPane.showMessageDialog(win,"Không thể lưu. Hãy chọn tên tệp mới.\n"+ex.getMessage());}
 }
 static String filter(Plan p,String q,int group){
  String token=q.strip().toLowerCase(Locale.ROOT);
  String[] prefix={"","","THIẾU ","KHÁC HASH ","NGOÀI DANH SÁCH ","KHỚP "};
  return p.details().stream().filter(row->row.toLowerCase(Locale.ROOT).contains(token))
    .filter(row->group==1?!row.startsWith("KHỚP "):row.startsWith(prefix[group]))
    .collect(java.util.stream.Collectors.joining("\n"));
 }
 void details(Plan p){
  JTextArea ta=new JTextArea();ta.setEditable(false);ta.setFont(new Font("Dialog",0,14));ta.setBackground(col(BG));ta.setForeground(col(T));
  JScrollPane sp=new JScrollPane(ta);sp.setPreferredSize(new Dimension(660,334));
  JTextField search=new JTextField(20);
  JComboBox<String> groups=new JComboBox<>(new String[]{"Tất cả","Cần xem","Thiếu","Khác hash","Ngoài danh sách","Khớp"});
  JLabel matches=new JLabel();
  Runnable refresh=()->{String rows=filter(p,search.getText(),groups.getSelectedIndex());ta.setText(rows.isEmpty()?"Không có kết quả":rows);ta.setCaretPosition(0);matches.setText(rows.lines().count()+" / "+p.details().size());};
  search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
   public void insertUpdate(javax.swing.event.DocumentEvent e){refresh.run();}
   public void removeUpdate(javax.swing.event.DocumentEvent e){refresh.run();}
   public void changedUpdate(javax.swing.event.DocumentEvent e){refresh.run();}
  });
  groups.addActionListener(e->refresh.run());refresh.run();
  JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT));bar.add(new JLabel("Tìm mod"));bar.add(search);bar.add(groups);bar.add(matches);
  JOptionPane.showMessageDialog(win,new Object[]{bar,sp},"Chi tiết "+p.side()+" • "+p.target(),JOptionPane.PLAIN_MESSAGE);
 }
 void releasePage(){if(preview)return;try{Desktop.getDesktop().browse(java.net.URI.create(Update.base+"latest"));}catch(Exception e){JOptionPane.showMessageDialog(win,"Không mở được trình duyệt.");}}
 protected void paintComponent(Graphics original){
 super.paintComponent(original);g=(Graphics2D)original.create();
 scale=Math.min(getWidth()/(double)W,getHeight()/(double)H);ox=(int)((getWidth()-W*scale)/2);oy=(int)((getHeight()-H*scale)/2);
 g.translate(ox,oy);g.scale(scale,scale);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 hits.clear();side();
 rect(252,22,4,39,5,G);serif(nav[page],268,52,28,T);
 rect(774,23,175,39,39,0x153b45);center(preview?"XEM TRƯỚC":planBusy?"ĐANG KIỂM TRA":busy?"ĐANG XỬ LÝ":done?"ĐÃ XÁC MINH":fail?"CẦN KIỂM TRA":"CHẾ ĐỘ THỦ CÔNG",861,47,12,A);
 btn("Đóng",965,22,127,41,B,this::close);
 if(page==0)home();else if(page<3)progress();else if(page==5)comparison();else if(page==6)backupPage();else if(page==7)downloadsPage();else other();
 label("GitHub   /   emtun1110/isekai     •     Smart Update     •     SHA-256",253,700);
 text(modeName(),937,700,13,M,false);
 if(focus>=0&&focus<hits.size()){Rectangle b=hits.get(focus).rect();g.setColor(col(G));g.setStroke(new BasicStroke(2));g.drawRoundRect(b.x-2,b.y-2,b.width+4,b.height+4,14,14);}
 g.dispose();
 }
 void mouse(MouseEvent e){mx=(int)((e.getX()-ox)/scale);my=(int)((e.getY()-oy)/scale);focus=-1;setCursor(Cursor.getPredefinedCursor(hits.stream().anyMatch(h->h.rect.contains(mx,my))?12:0));repaint();}
 int back=0;
 Launcher(String id){this(id,false);}
 Launcher(String id,boolean offscreen){side=id;String requested=System.getenv("ISEKAI_RESTART")==null?id:System.getenv("ISEKAI_LAUNCH_TARGET");if(requested==null||!java.util.Set.of("client","server","both").contains(requested))requested=id;mode=requested.equals("both")?2:requested.equals("server")?1:0;live=this;
 setBackground(col(BG));setFocusable(true);setFocusTraversalKeysEnabled(false);
 addMouseMotionListener(new MouseMotionAdapter(){public void mouseMoved(MouseEvent e){mouse(e);}});
 addMouseListener(new MouseAdapter(){public void mouseExited(MouseEvent e){mx=my=-1;repaint();} public void mousePressed(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e))return;serial++;requestFocusInWindow();mouse(e);for(Hit h:hits)if(h.rect.contains(mx,my)){h.action.run();repaint();break;}}});
 addKeyListener(new KeyAdapter(){public void keyPressed(KeyEvent e){
 serial++;if(e.getKeyCode()==KeyEvent.VK_F5&&!busy&&!planBusy)compare(false);
 if(e.getKeyCode()==27)go(0);
 if(!hits.isEmpty()&&e.getKeyCode()==9){mx=my=-1;focus=Math.floorMod(focus+(e.isShiftDown()?-1:1),hits.size());}
 if(e.getKeyCode()==10&&focus>=0&&focus<hits.size())hits.get(focus).action.run();repaint();}});
 Path previousPrefs=Files.isRegularFile(prefs())?prefs():Update.state.resolve("desktop5-"+side+".properties");
 if(!preview&&Files.isRegularFile(previousPrefs))try(var in=Files.newInputStream(previousPrefs)){Properties p=new Properties();p.load(in);for(int i=0;i<opts.length;i++)opts[i]=Boolean.parseBoolean(p.getProperty("option"+i,""+opts[i]));}catch(Exception ignored){}
 log("Mở ISEKAI Launcher 1.0.2");
 opts[0]=false; // never inherit automatic startup
 if(offscreen){setSize(W,H);samplePlan();cards=mode==2?java.util.List.of(new LocalCard("Client",Path.of("D:/ISEKAI/Client"),"0.3.50",64),new LocalCard("Server",Path.of("D:/ISEKAI/Server"),"0.3.50",46)):java.util.List.of(new LocalCard(modeName(),Path.of("D:/ISEKAI/"+modeName()),"0.3.50",mode==1?46:64));stage="Sẵn sàng cập nhật";detail="Chỉ cập nhật khi bạn yêu cầu.";version="0.3.50";count=mode==2?"110 JAR":mode==0?"64 JAR":"46 JAR";last="";return;}
 win=new JFrame("ISEKAI Launcher "+Care.BUILD+(preview?" | XEM TRƯỚC":" | Chính thức")+" | "+side);
 win.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);win.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){close();}});win.setContentPane(this);
 Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
 double q=Math.min(1,Math.min((bounds.height-52.)/H,(bounds.width-30.)/W));
 setPreferredSize(new Dimension((int)(W*q),(int)(H*q)));win.pack();win.setLocationRelativeTo(null);win.setVisible(true);
 new javax.swing.Timer(80,e->{frame++;if(busy&&(!opts[6]||frame%5==0)||page==0&&opts[3]&&!opts[6])repaint();}).start();
 boolean reset=opts[2]||"1".equals(System.getenv("PAIR_RESET"));
 if(preview){samplePlan();cards=mode==2?java.util.List.of(new LocalCard("Client",Path.of("D:/ISEKAI/Client"),"0.3.50",64),new LocalCard("Server",Path.of("D:/ISEKAI/Server"),"0.3.50",46)):java.util.List.of(new LocalCard(modeName(),Path.of("D:/ISEKAI/"+modeName()),"0.3.50",mode==1?46:64));version="0.3.50";count="—";last="";stage="Sẵn sàng cập nhật";detail="Bản mẫu • Không tải, không sửa dữ liệu";}
 else if(restartPath!=null)start(true,false); // verified continuation of an explicitly initiated transaction
 else refreshLocal();
 }
 public static void main(String[] args)throws Exception{
 String ud=System.getenv("UD");
 if(ud!=null){
 Path dir=Path.of(ud).toRealPath();
 if(dir.getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}")&&dir.equals(Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath())){
 dir.toFile().deleteOnExit();
 try(var files=Files.list(dir)){files.filter(f->f.toString().endsWith(".class")||f.getFileName().toString().equals("hub7-banner.jpg")||f.getFileName().toString().matches("isekai-(celestial-fx|hud|hud65|quick13|food|hud-studio)[.]properties")).forEach(f->f.toFile().deleteOnExit());}
 }}
 if("1".equals(System.getenv("ISEKAI_CHECK"))||("1".equals(System.getenv("ISEKAI_PREVIEW"))&&System.getenv("CI")!=null)){
 if(args[0].equals("both"))Pair.main(args);else Update.main(args);return;}
 SwingUtilities.invokeAndWait(()->new Launcher(args[0]));
 }
}

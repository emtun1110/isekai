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
 final boolean preview="1".equals(System.getenv("ISEKAI_PREVIEW"));
 static final int W=1120,H=714,BG=0x090f20,P=0x151e34,B=0x334466,T=0xf4f6ff,M=0xb2c0db,A=0x69ead3,G=0xffcf89;
 JFrame win;Graphics2D g;BufferedImage sky=landscape();
 int page=0,mode=0,mx=-1,my=-1,frame=0,focus=-1;
 boolean done=false,fail=false;
 volatile boolean[] opts={false,false,false,true,false,true,false};
 String[] modes={"Client","Server","Cả hai"},nav={"Tổng quan","Cập nhật","Sửa chữa","Lịch sử","Cài đặt","So sánh phiên bản"};
 ArrayList<String> logs=new ArrayList<>();
 record Hit(Rectangle rect,Runnable action){}
 ArrayList<Hit> hits=new ArrayList<>();
 double scale=1;int ox,oy;
 Color col(int n){return new Color(n);}
 void rect(int x,int y,int w,int h,int r,int n){g.setColor(col(n));g.fillRoundRect(x,y,w,h,r,r);}
 void line(int x,int y,int u,int v,int n){g.setColor(col(n));g.drawLine(x,y,u,v);}
 void text(String s,int x,int y,int sz,int n,boolean bold){
 g.setFont(new Font("Dialog",bold?1:0,sz));g.setColor(col(n));g.drawString(s,x,y);}
 void label(String s,int x,int y){text(s,x,y,13,M,false);}
 void title(String s,int x,int y){text(s,x,y,18,T,true);}
 void center(String s,int x,int y,int sz,int c){
 g.setFont(new Font("Dialog",1,sz));text(s,x-g.getFontMetrics().stringWidth(s)/2,y,sz,c,true);}
 void panel(int x,int y,int w,int h){rect(x,y,w,h,14,B);rect(x+1,y+1,w-2,h-2,13,P);}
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
 case 5:k.drawPolygon(new int[]{-10,-4,0,10,10,-10},new int[]{-8,-8,-5,-5,8,8},6);k.drawLine(-10,-2,10,-2);break;
 default:k.drawPolyline(new int[]{-6,-2,7},new int[]{0,5,-5},3);}
 k.dispose();}
 void side(){
 g.setPaint(new GradientPaint(0,0,col(0x0b1420),226,H,col(0x0c1b28)));g.fillRect(0,0,226,H);line(225,0,225,H,B);
 crest7(113,56);g.setFont(new Font("Serif",Font.BOLD,33));String brand="ISEKAI";serif(brand,113-g.getFontMetrics().stringWidth(brand)/2,113,33,G);
 center("C E L E S T I A L   H U B   8.0",113,136,10,G);
 Shape old=g.getClip();g.clipRect(0,150,225,52);g.drawImage(sky,-94,122,393,100,null);g.setPaint(new GradientPaint(0,150,new Color(9,18,29,24),0,202,col(0x0d1824)));g.fillRect(0,150,225,52);g.setClip(old);
 int[] order={0,5,1,2,3,4};for(int k=0;k<order.length;k++){int i=order[k],j=i,y=207+k*48;boolean hot=hit(11,y,202,43,()->go(j));
 if(page==i||hot){rect(11,y,202,43,9,page==i?A:B);rect(12,y+1,200,41,8,page==i?0x143843:0x203240);}
 int color=page==i?G:hot?T:M;icon(i==5?4:i,37,y+22,color);text(nav[i],58,y+27,i==5?13:15,page==i?T:color,true);}
 line(22,511,204,511,B);
 rect(15,529,196,82,18,0x1a2941);icon(mode==1?2:0,39,557,A);
 text(modeName(),60,562,15,T,true);label("Java "+Runtime.version().feature()+"   /   SHA-256",29,592);
 line(22,630,204,630,B);label("F5   Kiểm tra phiên bản",24,653);label("Esc   Về tổng quan",24,678); }
 boolean checked(){return !planBusy&&plans.size()==(mode==2?2:1)&&planRoots.length==plans.size()&&plans.stream().noneMatch(p->p.status().equals("Không hạ phiên bản"));}
 void manualUpdate(){if(busy){go(1);return;}if(checked())start(true,false,true);else {go(5);if(!planBusy)compare(false);}}
 void hero(){
 Shape clip=g.getClip();rect(252,87,840,197,14,B);g.clip(new RoundRectangle2D.Double(253,88,838,195,13,13));g.drawImage(sky,253,88,838,195,null);
 g.setPaint(new GradientPaint(253,88,new Color(7,13,26,180),850,88,new Color(7,13,26,0)));g.fillRect(253,88,838,195);
 if(opts[3]&&!opts[6])for(int i=0;i<9;i++){int xx=710+(i*73+frame/12)%370,yy=99+(i*41)%122;int opacity=32+(int)(30*(1+Math.sin(frame*.025+i)));g.setColor(new Color(255,222,155,opacity));g.fillOval(xx,yy,2,2);}
 g.setClip(clip);
 g.setPaint(new GradientPaint(254,90,new Color(4,12,28,129),969,90,new Color(4,12,28,0)));g.fillRoundRect(253,88,838,195,13,13);
 text("I S E K A I    /    "+modeName().toUpperCase(Locale.ROOT),279,117,12,G,true);
 String headline=busy||done||fail?stage:planBusy?"Đang đối chiếu mod":checked()?changes()==0?"Bản cài đã khớp":"Đã có kết quả kiểm tra":"Sẵn sàng kiểm tra";
 serif(shorten(headline,34),279,160,30,T);
 String sub=busy||done||fail?detail:checked()?"GitHub  "+last+"    /    "+matched()+" mod khớp SHA-256":"Kiểm tra trước, chỉ cài đặt khi bạn yêu cầu.";
 text(fitted(sub,585,15),280,190,15,0xe0e9ff,false);
 btn(busy?"Xem tiến trình":planBusy?"Đang kiểm tra…":"Kiểm tra bản mới",279,218,204,45,A,()->{if(busy)go(1);else compare(false);});
 outline("Cập nhật",496,218,151,45,checked()&&!busy,()->manualUpdate());
 }
 static volatile Launcher live;
 final String side;
 volatile boolean busy,paused,cancel,resetPath,success,force;
 volatile Path[] roots={};
 String stage="Sẵn sàng",detail="Chỉ cập nhật khi bạn yêu cầu.",version="—",count="—",metric="",last="",why="";
 int step=-1,pc=-1;
 String restartPath=System.getenv("ISEKAI_RESTART");
 String restart(){String r=restartPath;restartPath=null;return r;}
 String modeName(){return mode==2?"Client + Server":modes[mode];}
 String shorten(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
 void go(int p){page=p;focus=-1;repaint();}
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
 return opts[1]||force||ask(()->JOptionPane.showConfirmDialog(win,from+"   →   "+to+"\nTải và đồng bộ mod ngay? Mod riêng có thể được sao lưu.","Cập nhật hoặc sửa chữa",0,3)==0);
 }
 void restarting(){SwingUtilities.invokeLater(()->win.setVisible(false));}
 void open(Path p){if(preview)return;try{if(!Files.exists(p))throw new IOException("Chưa có nhật ký lỗi.");Desktop.getDesktop().open(p.toFile());}catch(Exception e){JOptionPane.showMessageDialog(win,e.getMessage());}}
 void folder(){Path[] a=roots;if(a.length==0){compare(true);return;}for(Path p:a)open(p);}
 void log(String s){logs.add(0,java.time.LocalTime.now().withNano(0)+"   •   "+s);if(logs.size()>6)logs.remove(6);}
 void start(boolean reset,boolean repair){start(reset,repair,false);}
 void start(boolean reset,boolean repair,boolean selectedPlan){
 if(busy||planBusy)return;rates.clear();usePlan=selectedPlan;busy=true;resetPath=reset;force=repair;success=cancel=paused=fail=done=false;metric=why="";stage="Đang kết nối";detail="GitHub   /   Kiểm tra bản phát hành";step=0;pc=-1;
 log(reset?"Chọn lại thư mục":repair?"Kiểm tra và sửa chữa":"Kiểm tra cập nhật");go(0);
 new Thread(()->{
 String error=null,v="—",num="—";Update.uiTag="--";
 try{
 if(mode==2)Pair.main(new String[0]);else Update.main(new String[]{side});
 }catch(Exception e){error=e.toString();e.printStackTrace();}
 try{
 int total=0;ArrayList<String> vs=new ArrayList<>();
 for(Path p:roots){boolean server=mode==1||mode==2&&vs.size()==1;
 vs.add(String.valueOf(Update.version(p,server)));
 try(var f=Files.list(p.resolve(server?"Server/mods":"mods"))){total+=f.filter(a->a.toString().endsWith(".jar")).count();}}
 if(!vs.isEmpty()){v=String.join(" / ",new LinkedHashSet<>(vs));num=total+" JAR";}
 }catch(Exception ignored){}
 String err=error,ver=v,n=num;
 SwingUtilities.invokeLater(()->{
 if(preview){stage="Xem trước 8.0";detail="Ngoại tuyến • Không thay đổi game";}if(!win.isVisible())win.setVisible(true);
 busy=paused=false;usePlan=false;if(!preview){refreshLocal();planRoots=new Path[0];plans=java.util.List.of();planNote="Quét lại để xem trạng thái mới nhất.";}version=ver;count=n;last=Update.uiTag;done=success&&!cancel&&err==null;fail=err!=null&&!cancel;
 if(!done){stage=fail?"Không thể hoàn tất":"Đã dừng";why=fail?err:"Đã hủy thao tác";
 detail=fail?"Xem chi tiết trong mục Lịch sử":"Có thể kiểm tra lại khi sẵn sàng";}
 else if(mode==2)stage="Đã đồng bộ";
 log(stage+"   /   "+modeName());win.setTitle("ISEKAI 8.0 | "+side+" | "+(done?"OK":fail?"ERROR":"STOP"));go(0);
 if(done&&opts[4]){int id=++serial;javax.swing.Timer t=new javax.swing.Timer(5000,e->{if(id==serial&&!busy&&page==0)close();});t.setRepeats(false);t.start();}
 });
 },"ISEKAI-Update").start();
 }
 int serial=0;
 void close(){if(busy||planBusy){JOptionPane.showMessageDialog(win,"Hãy chờ thao tác kết thúc. Khi đang tải gói, bạn có thể hủy trong mục Cập nhật.");return;}win.dispose();System.exit(0);}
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
  if(all.size()==list.size())roots=all.toArray(Path[]::new);
 }
 int matched(){return plans.stream().mapToInt(Plan::ok).sum();}
 int changes(){return (int)plans.stream().filter(p->!p.status().equals("Đã mới nhất")).count();}
 String totalSize(){
  if(!checked()||plans.stream().anyMatch(p->p.bytes()<0))return "—";
  return size(plans.stream().mapToLong(Plan::bytes).sum());
 }
 void card(LocalCard c,int x,int w){
  int y=302;panel(x,y,w,184);
  Plan p=checked()?plans.stream().filter(a->a.side().equalsIgnoreCase(c.name())).findFirst().orElse(null):null;
  boolean broken=c.version().equals("can sua");
  int accent=broken?G:c.root()==null?M:A;
  rect(x+18,y+16,37,37,12,0x243655);icon(c.name().equals("Server")?2:0,x+36,y+34,accent);
  title(c.name(),x+67,y+41);
  String status=p!=null?p.status():c.root()==null?"Chưa chọn":broken?"Cần sửa":"Đã nhận diện";
  rect(x+w-181,y+18,163,31,25,0x0c162b);center(status,x+w-100,y+38,12,accent);
  int col=(w-36)/3;
  String[] keys={"Đã cài","Số mod","GitHub"};
  String[] values={broken?"Cần sửa":c.version(),c.root()==null?"—":""+c.mods(),p==null?"—":p.target()};
  for(int i=0;i<3;i++){
   int left=x+21+col*i;label(keys[i],left,y+82);
   text(fitted(values[i],col-20,20),left,y+112,19,i==2?A:T,true);
  }
  line(x+20,y+133,x+w-20,y+133,B);
  label(c.root()==null?"Chưa chọn thư mục":!opts[5]?"Đã ẩn đường dẫn":fitted(c.root().toString(),w-44,13),x+19,y+164);
 }
 void home(){
 hero();int n=cards.size();
 if(n==0){card(new LocalCard(mode==1?"Server":"Client",null,"—",0),252,840);}
 else for(int i=0;i<n;i++){int w=n==1?840:410;card(cards.get(i),252+i*430,w);}
 String[] captions={"Lần quét","Khớp SHA-256","Thiếu / khác hash","Cần tải (dự kiến)"};
 String[] nums={checkedAt.isEmpty()?"Chưa quét":checkedAt,checked()?matched()+" mod":"—",
 checked()?plans.stream().mapToInt(p->p.missing()+p.changed()).sum()+" mod":"—",totalSize()};
 for(int i=0;i<4;i++){int x=252+213*i;panel(x,502,201,81);label(captions[i],x+16,529);text(nums[i],x+16,562,17,i==2?G:A,true);}
 outline("Đổi thư mục",252,603,254,49,!busy&&!planBusy,()->{go(5);compare(true);});
 outline("Kiểm tra và sửa",522,603,276,49,true,()->go(2));outline("Ngoại trang riêng",814,603,278,49,!busy&&!planBusy,()->privateAccess());
 }
 void privateAccess(){
  if(preview||busy||planBusy)return;
  int chosen=mode;
  if(mode==2){Object[] opts={"Client: nhập mã mời","Server: mã mời bạn bè"};chosen=JOptionPane.showOptionDialog(win,"Chọn phía cần thiết lập.","Ngoại trang riêng",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,opts,opts[0]);if(chosen<0)return;}
  boolean server=chosen==1;Path root=savedRoot(server);
  if(root==null){JOptionPane.showMessageDialog(win,"Chọn thư mục và cập nhật lên bản mới trước.");return;}
  busy=true;new Thread(()->{
   try{
    if(Update.gameVersion(Update.version(root,server)).compareTo(Update.gameVersion("0.3.37"))<0)throw new IOException("Cập nhật mod trước.");
    Class.forName("OfflineSetup").getMethod(server?"manageHost":"clientInvite",Path.class).invoke(null,root);
   }catch(Exception ex){try{ask(()->{JOptionPane.showMessageDialog(win,"Chưa thiết lập được. Kiểm tra thư mục, phiên bản và mã mời.");return true;});}catch(Exception ignored){}}
   finally{SwingUtilities.invokeLater(()->{busy=false;repaint();});}
  },"ISEKAI-Private-Access").start();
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
 panel(252,87,840,548);
 if(!busy&&page==2){
 text("Kiểm tra và sửa chữa",284,155,27,T,true);
 String[] msg={"Đóng Minecraft và dừng server bằng lệnh stop.","Kiểm tra phiên bản và đối chiếu mod với SHA-256.","Nếu cần, tải bản mới nhất và đồng bộ lại tệp bị thiếu hoặc hỏng.","Các mod riêng có thể được chuyển vào bản sao lưu."};
 for(int i=0;i<4;i++){icon(i==0?3:2,302,222+i*63,A);text(msg[i],335,228+i*63,16,T,false);}
 btn("Kiểm tra và sửa ngay",285,522,240,52,A,()->start(false,true));return;}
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
 void other(){
 panel(252,87,840,585);
 if(page==4){
 title("Tùy chỉnh trình cập nhật",282,131);btn("Đặt lại",942,104,122,40,B,()->{opts=new boolean[]{false,false,false,true,false,true,false};save();});
 String[] settings={"Chế độ thủ công","Tự đồng bộ sau khi bấm cập nhật","Luôn chọn lại thư mục","Hiệu ứng giao diện","Đóng sau khi hoàn tất","Hiển thị đường dẫn","Máy cấu hình yếu"};
 String[] help={"Không kiểm tra hoặc tải khi mở BAT","Tắt để hỏi trước khi tải gói game hoặc sửa mod","Bỏ qua đường dẫn đã nhớ khi kiểm tra thủ công","Giảm hiệu ứng trang trí nếu muốn","Tự thoát sau 5 giây khi thành công","Tắt để ẩn đường dẫn trên trang Tổng quan","Tắt chuyển động nền để giảm tải"};
 for(int i=0;i<7;i++){int y=162+i*65,j=i;line(282,y,1060,y,B);text(settings[i],283,y+27,15,T,true);label(help[i],283,y+49);
 if(i==0){text("LUÔN BẬT",970,y+36,13,G,true);continue;}boolean hot=hit(283,y+1,780,63,()->{opts[j]=!opts[j];save();});
 rect(1005,y+18,52,28,28,opts[i]?A:hot?M:B);rect(1009+(opts[i]?24:0),y+22,20,20,20,opts[i]?BG:T);}
 label("Cài đặt được lưu riêng cho "+modeName()+".",284,649);return;}
 title("Hoạt động trong phiên",282,136);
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
   var req=java.net.http.HttpRequest.newBuilder(java.net.URI.create(Update.base+"download/"+tag+"/"+asset)).timeout(java.time.Duration.ofSeconds(8)).header("User-Agent","Isekai-Updater/8.0").method("HEAD",java.net.http.HttpRequest.BodyPublishers.noBody()).build();
   var res=Update.http.send(req,java.net.http.HttpResponse.BodyHandlers.discarding());
   if(res.statusCode()==200)return res.headers().firstValueAsLong("Content-Length").orElse(-1);
  }catch(Exception ignored){}return -1;
 }
 Path savedRoot(boolean server){
  try{
   String p;
   if(mode==2){Properties props=new Properties();try(var in=Files.newInputStream(Update.state.resolve("pair.properties"))){props.load(in);}p=props.getProperty("root"+(server?1:0));}
   else p=Files.readString(Update.state.resolve(side+".txt")).strip();
   if(p==null||p.isBlank())return null;
   Path root=Path.of(p);if(!root.isAbsolute())return null;root=root.toRealPath();
   return Update.version(root,server)!=null?root:null;
  }catch(Exception ignored){return null;}
 }
 void samplePlan(){
  java.util.List<Plan> sample=new ArrayList<>();
  if(mode!=1)sample.add(new Plan("Client","0.3.37","0.3.38","Có bản cập nhật",63,0,1,1,"Smart-Client.zip",36L*1024*1024,"Smart: các mod nền đã khớp.",java.util.List.of("THIẾU  |  Isekai-0.3.38.jar","NGOÀI DANH SÁCH  |  Isekai-0.3.37.jar","KHỚP  |  Mod nền (minh họa)")));
  if(mode!=0)sample.add(new Plan("Server","0.3.37","0.3.38","Có bản cập nhật",51,0,1,1,"Smart-Server.zip",36L*1024*1024,"Smart: các mod nền đã khớp.",java.util.List.of("THIẾU  |  Isekai-0.3.38.jar","NGOÀI DANH SÁCH  |  Isekai-0.3.37.jar","KHỚP  |  Mod nền (minh họa)")));
  plans=java.util.List.copyOf(sample);remoteBat="8.0";planNote="Dữ liệu minh họa • Không phải trạng thái cài đặt thật.";checkedAt="BẢN XEM TRƯỚC";
 }
 void compare(boolean reselect){
  if(busy||planBusy)return;
  if(preview){samplePlan();go(5);return;}
  planBusy=true;planRoots=new Path[0];planNote="Đang tải manifest và kiểm tra SHA-256. Không cài đặt.";plans=java.util.List.of();go(5);
  new Thread(()->{
   Path index=null,batFile=null;String batVersion="—";java.util.List<Plan> result=new ArrayList<>();java.util.List<Path> chosen=new ArrayList<>();String err=null;
   try{
    String tag=Update.retry(Update::latestTag);String dir=Update.base+"download/"+tag+"/",sums=Update.retry(()->Update.manifest(dir));
    index=Files.createTempFile("isekai-compare-",".txt");final Path f=index;
    Update.retry(()->{Update.fetchBat(dir+"MODS.txt",f);return true;});
    Update.require(Update.hash(index).equalsIgnoreCase(Update.expectedBat(sums,"MODS.txt")),"Sai SHA-256 MODS.txt");
    String batName="CAP-NHAT-"+side.toUpperCase(Locale.ROOT)+".bat";batFile=Files.createTempFile("isekai-compare-",".bat");final Path b=batFile;
    Update.retry(()->{Update.fetchBat(dir+batName,b);return true;});
    Update.require(Update.hash(b).equalsIgnoreCase(Update.expectedBat(sums,batName)),"Sai SHA-256 BAT");
    var published=Update.launcherVersion(b,side);Update.require(published!=null,"Sai BAT công khai");batVersion=published.toString()+ (published.toString().contains(".")?"":".0");
    for(boolean server:mode==2?new boolean[]{false,true}:new boolean[]{mode==1}){
     Path root=reselect||opts[2]?null:savedRoot(server);
     if(root==null&&!reselect&&!opts[2]&&roots.length==(mode==2?2:1))root=roots[server&&mode==2?1:0];
     if(root==null)root=Update.choose(server,new BufferedReader(new StringReader("")));
     if(root==null)throw new IOException("Đã hủy chọn thư mục.");
     chosen.add(root);Plan p=inspectPlan(root,server,tag,sums,index);
     long bytes=p.bytes()==0?0:remoteSize(tag,p.asset());
     result.add(new Plan(p.side(),p.local(),p.target(),p.status(),p.ok(),p.changed(),p.missing(),p.extra(),p.asset(),bytes,p.note(),p.details()));
    }
   }catch(Exception ex){err=ex.getMessage();}finally{if(index!=null)try{Files.deleteIfExists(index);}catch(IOException ignored){}if(batFile!=null)try{Files.deleteIfExists(batFile);}catch(IOException ignored){}}
   String error=err,checkedBat=batVersion;java.util.List<Plan> verified=java.util.List.copyOf(result);Path[] selected=chosen.toArray(Path[]::new);
   SwingUtilities.invokeLater(()->{planBusy=false;plans=verified;remoteBat=checkedBat;checkedAt=java.time.LocalTime.now().withNano(0).toString();
    if(error==null){roots=selected;planRoots=selected;planNote="Đã xác minh manifest. Không thay đổi game; gói được tính lại khi cài.";last="v"+verified.get(0).target();version=verified.stream().map(Plan::local).distinct().reduce((a,b)->a+" / "+b).orElse("—");count=verified.stream().mapToInt(p->p.ok()+p.changed()+p.extra()).sum()+" JAR";ArrayList<LocalCard> local=new ArrayList<>();for(int i=0;i<verified.size();i++){Plan p=verified.get(i);local.add(new LocalCard(p.side(),selected[i],p.local(),p.ok()+p.changed()+p.extra()));}cards=java.util.List.copyOf(local);}
    else planNote="Chưa hoàn tất: "+error;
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
  label("BAT cài đặt 8.0  •  GitHub "+remoteBat+"  •  "+checkedAt,274,footer+39);
  outline("Báo cáo",679,631,119,42,!planBusy&&!plans.isEmpty(),this::report);
  btn("Chọn thư mục",252,631,195,42,B,()->compare(true));
  btn("Trang phát hành",459,631,208,42,B,()->releasePage());
  outline("Cập nhật / sửa ngay",810,631,282,42,checked(),()->manualUpdate());
 }
 Path planRoot(boolean server){Path[] p=planRoots;return usePlan&&busy&&p.length==(mode==2?2:1)?p[mode==2&&server?1:0]:null;}
 String summary(){
  StringBuilder result=new StringBuilder("ISEKAI 8.0  |  "+modeName()+"  |  "+checkedAt+"\n"+planNote+"\n");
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
 rect(774,23,175,39,39,0x153b45);center(preview?"XEM TRƯỚC":planBusy?"ĐANG SO SÁNH":busy?"ĐANG XỬ LÝ":done?"ĐÃ XÁC MINH":fail?"CẦN KIỂM TRA":"CHẾ ĐỘ THỦ CÔNG",861,47,12,A);
 btn("Đóng",965,22,127,41,B,this::close);
 if(page==0)home();else if(page<3)progress();else if(page==5)comparison();else other();
 label("GitHub   /   emtun1110/isekai     •     Smart Update     •     SHA-256",253,700);
 text(modeName(),937,700,13,M,false);
 if(focus>=0&&focus<hits.size()){Rectangle b=hits.get(focus).rect();g.setColor(col(G));g.setStroke(new BasicStroke(2));g.drawRoundRect(b.x-2,b.y-2,b.width+4,b.height+4,14,14);}
 g.dispose();
 }
 void mouse(MouseEvent e){mx=(int)((e.getX()-ox)/scale);my=(int)((e.getY()-oy)/scale);focus=-1;setCursor(Cursor.getPredefinedCursor(hits.stream().anyMatch(h->h.rect.contains(mx,my))?12:0));repaint();}
 int back=0;
 Launcher(String id){this(id,false);}
 Launcher(String id,boolean offscreen){side=id;mode=id.equals("both")?2:id.equals("server")?1:0;live=this;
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
 log("Mở Celestial Hub 8.0");
 opts[0]=false; // never inherit automatic startup
 if(offscreen){setSize(W,H);samplePlan();cards=mode==2?java.util.List.of(new LocalCard("Client",Path.of("D:/ISEKAI/Client"),"0.3.38",64),new LocalCard("Server",Path.of("D:/ISEKAI/Server"),"0.3.38",46)):java.util.List.of(new LocalCard(modeName(),Path.of("D:/ISEKAI/"+modeName()),"0.3.38",mode==1?46:64));stage="Sẵn sàng cập nhật";detail="Chỉ cập nhật khi bạn yêu cầu.";version="0.3.38";count=mode==2?"110 JAR":mode==0?"64 JAR":"46 JAR";last="";return;}
 win=new JFrame("ISEKAI 8.0 | "+side);
 win.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);win.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){close();}});win.setContentPane(this);
 Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
 double q=Math.min(1,Math.min((bounds.height-52.)/H,(bounds.width-30.)/W));
 setPreferredSize(new Dimension((int)(W*q),(int)(H*q)));win.pack();win.setLocationRelativeTo(null);win.setVisible(true);
 new javax.swing.Timer(80,e->{frame++;if(busy&&(!opts[6]||frame%5==0)||page==0&&opts[3]&&!opts[6])repaint();}).start();
 boolean reset=opts[2]||"1".equals(System.getenv("PAIR_RESET"));
 if(preview){samplePlan();cards=java.util.List.of();version="0.3.38";count="—";last="";stage="Sẵn sàng cập nhật";detail="Bản mẫu • Không tải, không sửa dữ liệu";}
 else if(restartPath!=null)start(reset,false); // verified continuation of an explicitly initiated transaction
 else refreshLocal();
 }
 public static void main(String[] args)throws Exception{
 String ud=System.getenv("UD");
 if(ud!=null){
 Path dir=Path.of(ud).toRealPath();
 if(dir.getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}")&&dir.equals(Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath())){
 dir.toFile().deleteOnExit();
 try(var files=Files.list(dir)){files.filter(f->f.toString().endsWith(".class")||f.getFileName().toString().equals("hub7-banner.jpg")).forEach(f->f.toFile().deleteOnExit());}
 }}
 if("plain".equalsIgnoreCase(System.getenv("ISEKAI_UI"))||"1".equals(System.getenv("ISEKAI_CHECK"))){
 if(args[0].equals("both"))Pair.main(args);else Update.main(args);return;}
 SwingUtilities.invokeAndWait(()->new Launcher(args[0]));
 }
}

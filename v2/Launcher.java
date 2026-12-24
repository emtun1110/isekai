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
 static final int W=1120,H=714,BG=0x091322,P=0x101f32,B=0x24364c,T=0xf1f5fc,M=0xa3b5ce,A=0x61e3cd,G=0xffd394;
 JFrame win;Graphics2D g;BufferedImage sky=new Sky().render();
 int page=0,mode=0,mx=-1,my=-1,frame=0,focus=-1;
 boolean done=false,fail=false;
 volatile boolean[] opts={true,true,false,true,false,true,false};
 String[] modes={"Client","Server","Cả hai"},nav={"Tổng quan","Cập nhật","Sửa chữa","Lịch sử","Cài đặt"};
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
 void panel(int x,int y,int w,int h){rect(x,y,w,h,20,B);rect(x+1,y+1,w-2,h-2,19,P);}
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
 rect(0,0,226,H,0,0x0d192a);line(225,0,225,H,B);
 g.setColor(col(G));g.drawOval(26,28,40,40);
 for(int i=0;i<4;i++){g.rotate(Math.PI/2,46,48);g.setColor(col(G));g.fillPolygon(new int[]{46,40,46},new int[]{22,48,48},3);g.setColor(col(A));g.fillPolygon(new int[]{46,52,46},new int[]{22,48,48},3);}
 g.setFont(new Font("Serif",1,26));g.setColor(col(T));g.drawString("ISEKAI",83,49);
 text("C E L E S T I A L",84,68,11,G,true);
 text("TRÌNH CẬP NHẬT",25,118,12,M,true);
 for(int i=0;i<5;i++){int j=i,y=136+i*53;boolean hot=hit(14,y,197,46,()->go(j));
 if(page==i||hot)rect(14,y,197,46,12,page==i?0x153b45:B);
 if(page==i)rect(14,y+9,3,28,4,A);
 int color=page==i?A:hot?T:M;icon(i,40,y+23,color);text(nav[i],65,y+29,15,color,true);}
 line(23,423,200,423,B);

 text("BẢN CÀI ĐẶT",25,460,12,M,true);
 text(modeName(),25,500,18,A,true);
 label("Java "+Runtime.version().feature()+"    /    SHA-256",25,532);
 btn("Mở nhật ký",22,558,180,44,B,()->open(Update.state.resolve("updater.log")));
 line(23,627,200,627,B);text("Smart Updater  5.0",25,659,15,T,true);label("Celestial Forge",25,683);
 }
 void hero(){
 Shape clip=g.getClip();g.clip(new RoundRectangle2D.Double(252,87,840,245,24,24));g.drawImage(sky,252,87,null);
 if(opts[3]&&!opts[6])for(int i=0;i<14;i++){int x=1092-(frame/3+i*97)%455,y=90+(frame/4+i*31)%230;g.setColor(new Color(255,198,219,180));g.fillOval(x,y,5,3);}
 g.setClip(clip);
 text("C E L E S T I A L    F O R G E",279,126,13,G,true);
 text(shorten(stage,23),279,178,28,T,true);
 text(shorten(detail,46),280,214,15,0xe0e9ff,false);
 btn(busy?"Xem tiến trình":fail?"Thử lại":"Kiểm tra cập nhật",279,249,192,49,A,()->{if(busy)go(1);else start(false,false);});
 }
 static volatile Launcher live;
 final String side;
 volatile boolean busy,paused,cancel,resetPath,success,force;
 volatile Path[] roots={};
 String stage="Sẵn sàng",detail="Kiểm tra bản phát hành trên GitHub",version="—",count="—",metric="",last="",why="";
 int step=-1,pc=-1;
 String restartPath=System.getenv("ISEKAI_RESTART");
 String restart(){String r=restartPath;restartPath=null;return r;}
 String modeName(){return mode==2?"Client + Server":modes[mode];}
 String shorten(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
 void go(int p){page=p;focus=-1;repaint();}
 void phase(int i,String h,String msg){
 if(i==5)success=true;
 SwingUtilities.invokeLater(()->{step=i;pc=i==5?100:-1;stage=h;detail=msg;metric="";paused=false;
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
 void folder(){Path[] a=roots;if(a.length==0){start(true,false);return;}for(Path p:a)open(p);}
 void log(String s){logs.add(0,java.time.LocalTime.now().withNano(0)+"   •   "+s);if(logs.size()>6)logs.remove(6);}
 void start(boolean reset,boolean repair){
 if(busy)return;busy=true;resetPath=reset;force=repair;success=cancel=paused=fail=done=false;metric=why="";stage="Đang kết nối";detail="GitHub   /   Kiểm tra bản phát hành";step=0;pc=-1;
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
 if(preview){stage="Xem trước 5.0";detail="Ngoại tuyến • Không thay đổi game";}if(!win.isVisible())win.setVisible(true);
 busy=paused=false;version=ver;count=n;last=Update.uiTag;done=success&&!cancel&&err==null;fail=err!=null&&!cancel;
 if(!done){stage=fail?"Không thể hoàn tất":"Đã dừng";why=fail?err:"Đã hủy thao tác";
 detail=fail?"Xem chi tiết trong mục Lịch sử":"Có thể kiểm tra lại khi sẵn sàng";}
 else if(mode==2)stage="Đã đồng bộ";
 log(stage+"   /   "+modeName());win.setTitle("ISEKAI 5.0 | "+side+" | "+(done?"OK":fail?"ERROR":"STOP"));go(0);
 if(done&&opts[4]){int id=++serial;javax.swing.Timer t=new javax.swing.Timer(5000,e->{if(id==serial&&!busy&&page==0)close();});t.setRepeats(false);t.start();}
 });
 },"ISEKAI-Update").start();
 }
 int serial=0;
 void close(){if(busy){JOptionPane.showMessageDialog(win,"Hãy chờ thao tác kết thúc. Khi đang tải gói, bạn có thể hủy trong mục Cập nhật.");return;}win.dispose();System.exit(0);}
 void home(){
 hero();
 String[] names={"Phiên bản game","Tệp mod đã cài","Bản mới nhất"};
 String[] vals={version,count,last.isEmpty()?"—":last};
 for(int i=0;i<3;i++){int x=252+i*284;panel(x,350,272,99);icon(new int[]{1,2,4}[i],x+34,399,new int[]{A,G,0xa5bfff}[i]);label(names[i],x+65,386);text(shorten(vals[i],20),x+65,422,vals[i].length()>12?16:22,T,true);}
 panel(252,467,840,127);title("Thư mục cài đặt",276,504);icon(5,288,550,G);
 Path[] a=roots;
 if(a.length==0)label("Chưa chọn thư mục",315,554);
 if(!opts[5]&&a.length>0)label("Đã ẩn đường dẫn",315,554);else for(int i=0;i<a.length;i++){String p=a[i].toString();label(p.length()>59?"…"+p.substring(p.length()-58):p,315,(a.length==1?555:540)+i*23);}
 btn(a.length==0?"Chọn thư mục":"Mở thư mục",885,520,180,45,B,()->{if(!busy)folder();});
 btn("Đổi thư mục",252,618,254,46,B,()->{if(!busy)start(true,false);});
 btn("Kiểm tra và sửa",522,618,276,46,B,()->go(2));btn("Lịch sử hoạt động",814,618,278,46,B,()->go(3));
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
 for(int i=0;i<6;i++)text("0"+(i+1)+"  "+steps[i],284+i*131,269,13,i==step?A:M,true);
 String[] vals=metric.split("   •   ");
 for(int i=0;i<3;i++){int x=284+262*i;rect(x,305,250,99,16,BG);label((vals.length==3?new String[]{"Đã tải","Tốc độ","Thời gian"}:new String[]{"Chế độ","Java","Cập nhật"})[i],x+20,337);text(vals.length==3?vals[i]:new String[]{modeName(),""+Runtime.version().feature(),"Smart / Full"}[i],x+20,378,17,T,true);}
 if(!preview&&busy&&step==2){
 btn(paused?"Tiếp tục":"Tạm dừng",284,496,179,51,A,()->{if(busy&&step==2)paused=!paused;});
 btn("Hủy tải",482,496,164,51,B,()->{if(!preview&&busy&&step==2){cancel=true;paused=false;}});
 label("Chỉ tạm dừng hoặc hủy trong lúc tải gói game.",285,587);
 }else if(!busy)btn("Kiểm tra cập nhật",284,496,210,51,A,()->start(false,false));
 else label("Không đóng ứng dụng trong khi xác minh hoặc cài đặt.",284,510);
 }
 Path prefs(){return Update.state.resolve("desktop5-"+side+".properties");}
 void save(){if(preview)return;
 try{Files.createDirectories(Update.state);Properties p=new Properties();for(int i=0;i<opts.length;i++)p.setProperty("option"+i,""+opts[i]);try(var o=Files.newOutputStream(prefs())){p.store(o,null);}}
 catch(Exception e){JOptionPane.showMessageDialog(win,e.getMessage());}
 }
 void other(){
 panel(252,87,840,585);
 if(page==4){
 title("Tùy chỉnh trình cập nhật",282,131);btn("Đặt lại",942,104,122,40,B,()->{opts=new boolean[]{true,true,false,true,false,true,false};save();});
 String[] settings={"Kiểm tra khi mở","Tự đồng bộ game","Luôn chọn lại thư mục","Hiệu ứng cánh hoa","Đóng sau khi hoàn tất","Hiển thị đường dẫn","Máy cấu hình yếu"};
 String[] help={"Kiểm tra GitHub và phiên bản game khi khởi động","Tắt để hỏi trước khi tải gói game hoặc sửa mod","Bỏ qua đường dẫn đã nhớ ở lần khởi động tiếp theo","Chuyển động nhẹ trên nền Đảo Mây Đào","Tự thoát sau 5 giây khi thành công","Tắt để ẩn đường dẫn trên trang Tổng quan","Tắt chuyển động nền để giảm tải"};
 for(int i=0;i<7;i++){int y=162+i*65,j=i;line(282,y,1060,y,B);text(settings[i],283,y+27,15,T,true);label(help[i],283,y+49);
 boolean hot=hit(283,y+1,780,63,()->{opts[j]=!opts[j];save();});
 rect(1005,y+18,52,28,28,opts[i]?A:hot?M:B);rect(1009+(opts[i]?24:0),y+22,20,20,20,opts[i]?BG:T);}
 label("Cài đặt được lưu riêng cho "+modeName()+".",284,649);return;}
 title("Hoạt động trong phiên",282,136);
 int y=173;for(String row:logs){line(282,y,1061,y,B);icon(3,302,y+30,A);text(shorten(row,72),333,y+36,15,T,false);y+=60;}
 if(!why.isEmpty())text(shorten(why,89),282,557,14,G,false);
 btn("Mở nhật ký lỗi",282,588,190,48,A,()->open(Update.state.resolve("updater.log")));
 btn("Thư mục sao lưu BAT",495,588,235,48,B,()->open(Update.state.resolve("backups").resolve(side)));
 }
 protected void paintComponent(Graphics original){
 super.paintComponent(original);g=(Graphics2D)original.create();
 scale=Math.min(getWidth()/(double)W,getHeight()/(double)H);ox=(int)((getWidth()-W*scale)/2);oy=(int)((getHeight()-H*scale)/2);
 g.translate(ox,oy);g.scale(scale,scale);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 hits.clear();side();
 text(page==5?"Thư mục mẫu":nav[page],252,52,23,T,true);
 rect(774,23,175,39,39,0x153b45);center(preview?"XEM TRƯỚC":busy?"ĐANG XỬ LÝ":done?"ĐÃ XÁC MINH":fail?"CẦN KIỂM TRA":"ISEKAI   /   5.0",861,47,12,A);
 btn("Đóng",965,22,127,41,B,this::close);
 if(page==0)home();else if(page<3)progress();else other();
 label("GitHub   /   emtun1110/isekai     •     Smart Update     •     SHA-256",253,700);
 text(modeName(),937,700,13,M,false);
 g.dispose();
 }
 void mouse(MouseEvent e){mx=(int)((e.getX()-ox)/scale);my=(int)((e.getY()-oy)/scale);focus=-1;setCursor(Cursor.getPredefinedCursor(hits.stream().anyMatch(h->h.rect.contains(mx,my))?12:0));repaint();}
 int back=0;
 Launcher(String id){side=id;mode=id.equals("both")?2:id.equals("server")?1:0;live=this;
 setBackground(col(BG));setFocusable(true);setFocusTraversalKeysEnabled(false);
 addMouseMotionListener(new MouseMotionAdapter(){public void mouseMoved(MouseEvent e){mouse(e);}});
 addMouseListener(new MouseAdapter(){public void mouseExited(MouseEvent e){mx=my=-1;repaint();} public void mousePressed(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e))return;serial++;requestFocusInWindow();mouse(e);for(Hit h:hits)if(h.rect.contains(mx,my)){h.action.run();repaint();break;}}});
 addKeyListener(new KeyAdapter(){public void keyPressed(KeyEvent e){
 if(e.getKeyCode()==27)go(0);
 if(!hits.isEmpty()&&e.getKeyCode()==9){mx=my=-1;focus=Math.floorMod(focus+(e.isShiftDown()?-1:1),hits.size());}
 if(e.getKeyCode()==10&&focus>=0&&focus<hits.size())hits.get(focus).action.run();repaint();}});
 if(!preview&&Files.isRegularFile(prefs()))try(var in=Files.newInputStream(prefs())){Properties p=new Properties();p.load(in);for(int i=0;i<opts.length;i++)opts[i]=Boolean.parseBoolean(p.getProperty("option"+i,""+opts[i]));}catch(Exception ignored){}
 log("Mở Smart Updater 5.0");
 win=new JFrame("ISEKAI 5.0 | "+side);
 win.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);win.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){close();}});win.setContentPane(this);
 Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
 double q=Math.min(1,Math.min((bounds.height-52.)/H,(bounds.width-30.)/W));
 setPreferredSize(new Dimension((int)(W*q),(int)(H*q)));win.pack();win.setLocationRelativeTo(null);win.setVisible(true);
 new javax.swing.Timer(80,e->{frame++;if(busy||page==0&&opts[3]&&!opts[6])repaint();}).start();
 boolean reset=opts[2]||"1".equals(System.getenv("PAIR_RESET"));
 if(preview||reset||opts[0]||restartPath!=null)start(reset,false);
 }
 public static void main(String[] args)throws Exception{
 String ud=System.getenv("UD");
 if(ud!=null){
 Path dir=Path.of(ud).toRealPath();
 if(dir.getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}")&&dir.equals(Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath())){
 dir.toFile().deleteOnExit();
 try(var files=Files.list(dir)){files.filter(f->f.toString().endsWith(".class")).forEach(f->f.toFile().deleteOnExit());}
 }}
 if("plain".equalsIgnoreCase(System.getenv("ISEKAI_UI"))||"1".equals(System.getenv("ISEKAI_CHECK"))){
 if(args[0].equals("both"))Pair.main(args);else Update.main(args);return;}
 SwingUtilities.invokeAndWait(()->new Launcher(args[0]));
 }
}

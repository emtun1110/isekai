import java.io.*;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.*;
import javax.swing.*;
import vn.isekai.*;

/** Explicit local opt-in. Changes only network settings and whitelist, never world identity. */
public final class OfflineSetup {
 static final String PENDING="ISEKAI-offline-setup.pending";
 static String property(String raw,String key,String value)throws IOException{
  Matcher m=Pattern.compile("(?m)^("+Pattern.quote(key)+"[ \\t]*=[ \\t]*)([^\\r\\n]*)(?=\\r?$)").matcher(raw);
  if(m.find()){int a=m.start(2),b=m.end(2);PrivateAssetSync.require(!m.find(),"Trùng thiết lập "+key);return raw.substring(0,a)+value+raw.substring(b);}
  PrivateAssetSync.require(!Pattern.compile("(?m)^\\s*"+Pattern.quote(key)+"\\s*=").matcher(raw).find(),"Thiết lập không hợp lệ "+key);
  String sep=raw.contains("\r\n")?"\r\n":"\n";return raw+(raw.isEmpty()||raw.endsWith("\n")?"":sep)+key+"="+value+sep;
 }
 static void atomic(Path dest,String content)throws IOException{
  Path temp=Files.createTempFile(dest.getParent(),".isekai-private-",".tmp");
  try{Files.writeString(temp,content,StandardCharsets.UTF_8);Files.move(temp,dest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
  finally{Files.deleteIfExists(temp);}
 }
 // The lock is shared with the vanilla dedicated server. Never change a running world.
 static final class WorldLock implements AutoCloseable{
  FileChannel channel;FileLock lock;
  WorldLock(Path server,Properties props)throws IOException{
   String world=props.getProperty("level-name","world");PrivateAssetSync.require(PrivateAssetSync.valid(world)&&!world.contains("/"),"World không hợp lệ");
   Path file=PrivateAssetSync.safe(server.resolve(world).resolve("session.lock"));
   if(Files.exists(file)){channel=FileChannel.open(file,StandardOpenOption.WRITE);try{lock=channel.tryLock();PrivateAssetSync.require(lock!=null,"Tắt server trước");}catch(Exception e){channel.close();throw e;}}
  }
  public void close()throws IOException{try{if(lock!=null)lock.close();}finally{if(channel!=null)channel.close();}}
 }
 static void keytool(Path file,String password)throws Exception{
  boolean windows=System.getProperty("os.name","").toLowerCase(Locale.ROOT).contains("win");
  Path exe=Path.of(System.getProperty("java.home"),"bin",windows?"keytool.exe":"keytool");
  PrivateAssetSync.require(Files.isRegularFile(exe),"Java thiếu keytool; chưa thay đổi server");
  var pb=new ProcessBuilder(exe.toString(),"-genkeypair","-alias","isekai","-keyalg","EC","-groupname","secp256r1","-validity","3650","-dname","CN=ISEKAI-Private","-storetype","PKCS12","-keystore",file.toString(),"-storepass:env","ISEKAI_KEYSTORE_PASSWORD","-noprompt");
  pb.environment().put("ISEKAI_KEYSTORE_PASSWORD",password);pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);pb.redirectError(ProcessBuilder.Redirect.DISCARD);
  var p=pb.start();p.getOutputStream().close();if(!p.waitFor(60,TimeUnit.SECONDS)){p.destroyForcibly();throw new IOException("Tạo chứng thư quá thời gian");}
  PrivateAssetSync.require(p.exitValue()==0&&Files.isRegularFile(file),"Không tạo được chứng thư riêng");
 }
 static String token(){return HexFormat.of().formatHex(OfflineAccess.random());}
 static int backendPort(int external){for(int p=25566;p<25600;p++){if(p==external||p==PrivateAccessConfig.LOCAL_PORT)continue;try(var s=new java.net.ServerSocket(p,1,java.net.InetAddress.getByName("127.0.0.1"))){return p;}catch(IOException ignored){}}throw new IllegalArgumentException("Không tìm được cổng nội bộ");}
 static void recover(Path root)throws Exception{
  Path pending=PrivateAssetSync.safe(root.resolve(PENDING));if(!Files.exists(pending))return;
  String[] a=Files.readString(pending).strip().split("\\t",-1);PrivateAssetSync.require(a.length==3&&a[0].matches("ISEKAI-private-access-backup-[A-Za-z0-9_-]+")&&OfflineAccess.serverId(a[1])&&Set.of("true","false").contains(a[2]),"Nhật ký không hợp lệ; giữ nguyên");
  Path server=PrivateAssetSync.safe(root.resolve("Server")),backup=PrivateAssetSync.safe(root.resolve(a[0])),dir=PrivateAssetSync.safe(server.resolve(PrivateAccessConfig.HOST.getParent()));
  PrivateAssetSync.require(Files.isRegularFile(backup.resolve("server.properties")),"Thiếu bản sao an toàn");
  try(var lock=new WorldLock(server,PrivateAssetSync.props(root))){
   if(Files.exists(dir)){var h=PrivateAccessConfig.loadHost(server);PrivateAssetSync.require(h.id().equals(a[1]),"Giữ cấu hình khác");}
   atomic(server.resolve("server.properties"),Files.readString(backup.resolve("server.properties")));
   if(Boolean.parseBoolean(a[2]))atomic(server.resolve("whitelist.json"),Files.readString(backup.resolve("whitelist.json")));else Files.deleteIfExists(server.resolve("whitelist.json"));
   if(Files.exists(dir))Update.clean(dir);Files.delete(pending);
  }
 }
 static PrivateAccessConfig.Host configure(Path root,String address,List<PrivateAssetSync.Player> players)throws Exception{
  root=PrivateAssetSync.safe(root);recover(root);
  Path server=PrivateAssetSync.safe(root.resolve("Server")),propsFile=PrivateAssetSync.safe(server.resolve("server.properties")),white=PrivateAssetSync.safe(server.resolve("whitelist.json")),dir=PrivateAssetSync.safe(server.resolve(PrivateAccessConfig.HOST.getParent()));
  var props=PrivateAssetSync.props(root);
  PrivateAssetSync.require("false".equalsIgnoreCase(props.getProperty("online-mode","true"))&&Files.notExists(dir),"Không đổi tự động cấu hình hiện có");
  PrivateAssetSync.require(props.getProperty("server-ip","").isBlank(),"Server đã gán IP riêng; cần xử lý thủ công để không mất kết nối");
  PrivateAssetSync.require(players.size()>0&&players.size()<=64,"Chọn danh sách bạn bè");
  int external=Integer.parseInt(props.getProperty("server-port","25565")),backend=backendPort(external);
  String id=UUID.randomUUID().toString(),pass=token();
  var keys=new LinkedHashMap<String,String>();StringBuilder list=new StringBuilder("[");
  for(var who:players){
   PrivateAssetSync.require(OfflineAccess.name(who.name())&&OfflineAccess.offlineUuid(who.name()).toString().equals(who.uuid())&&keys.putIfAbsent(who.name(),token())==null,"Tên hoặc UUID offline không hợp lệ");
   if(list.length()>1)list.append(',');list.append("{\"uuid\":\"").append(who.uuid()).append("\",\"name\":\"").append(who.name()).append("\"}");
  }list.append("]\n");
  // Validate all data before writing the actual certificate.
  new PrivateAccessConfig.Host(id,address,external,backend,pass,"0".repeat(64),keys);
  Files.createDirectories(dir.getParent());Path stage=Files.createTempDirectory(dir.getParent(),".isekai-private-stage-");Path pending=root.resolve(PENDING);
  boolean committed=false,started=false;PrivateAccessConfig.Host h;
  try {
   Path cert=stage.resolve("host.p12");keytool(cert,pass);
   var ks=KeyStore.getInstance("PKCS12");try(var in=Files.newInputStream(cert)){ks.load(in,pass.toCharArray());}
   h=new PrivateAccessConfig.Host(id,address,external,backend,pass,PrivateTunnel.pin(ks.getCertificate("isekai")),keys);
   Files.writeString(stage.resolve("host.tsv"),h.encode(),StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
   try(var lock=new WorldLock(server,props)){
    // Re-read before committing. An admin tool may have changed properties while generating the certificate.
    PrivateAssetSync.require(props.equals(PrivateAssetSync.props(root))&&Files.notExists(dir)&&Files.notExists(pending),"Thiết lập đã thay đổi; thử lại");
    String raw=Files.readString(propsFile);String patched=property(property(property(property(raw,"white-list","true"),"enforce-whitelist","true"),"server-ip","127.0.0.1"),"server-port",Integer.toString(backend));
    Path backup=Files.createTempDirectory(root,"ISEKAI-private-access-backup-");Files.copy(propsFile,backup.resolve("server.properties"));boolean hasWhite=Files.exists(white);if(hasWhite)Files.copy(white,backup.resolve("whitelist.json"));
    Files.writeString(pending,backup.getFileName()+"\t"+id+"\t"+hasWhite+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);started=true;
    Files.move(stage,dir,StandardCopyOption.ATOMIC_MOVE);
    atomic(white,list.toString());atomic(propsFile,patched);
    PrivateAssetSync.require(PrivateAccessConfig.ready(server,PrivateAssetSync.props(root)),"Kiểm tra cấu hình riêng thất bại");
    Files.delete(pending);committed=true;
   }
   return h;
  }catch(Exception fail){if(started&&!committed)try{recover(root);}catch(Exception rollback){fail.addSuppressed(rollback);}throw fail;}
  finally{if(Files.exists(stage))Update.clean(stage);}
 }
 static boolean ensure(Path root)throws Exception{
  recover(root);
  if(PrivateAccessConfig.ready(root.resolve("Server"),PrivateAssetSync.props(root)))return true;
  if(Launcher.live==null)return false;
  if(Files.exists(root.resolve("Server").resolve(PrivateAccessConfig.HOST)))throw new IOException("Cấu hình cổng riêng chưa phù hợp; kiểm tra lại bản sao lưu.");
  var players=PrivateAssetSync.knownPlayers(root.resolve("Server")).stream().filter(p->OfflineAccess.name(p.name())&&OfflineAccess.offlineUuid(p.name()).toString().equals(p.uuid())).toList();
  if(players.isEmpty()){Launcher.live.ask(()->{JOptionPane.showMessageDialog(Launcher.live.win,"Chưa có người chơi offline đã vào server; không tự tạo danh sách.");return true;});return false;}
  String address=Launcher.live.ask(()->JOptionPane.showInputDialog(Launcher.live.win,"Nhập IP công khai / tên miền mà bạn bè đang dùng (không ghi cổng):"));
  if(address==null||address.isBlank())return false;
  int[] selected=Launcher.live.ask(()->{
   var list=new JList<>(players.stream().map(PrivateAssetSync.Player::name).toArray(String[]::new));list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
   var panel=new JPanel(new java.awt.BorderLayout());panel.add(new JLabel("<html>Server phải tắt. Chọn đúng nhóm bạn.<br>Giữ cổng ngoài; game chuyển vào loopback, whitelist bật.<br>Mỗi người cần một mã mời riêng; kết nối cũ trực tiếp sẽ không dùng được.<br>Không thay UUID hoặc world. Bản sao cài đặt tự tạo.</html>"),java.awt.BorderLayout.NORTH);panel.add(new JScrollPane(list));
   return JOptionPane.showConfirmDialog(Launcher.live.win,panel,"Bật cổng riêng mã hóa",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION?list.getSelectedIndices():new int[0];
  });
  if(selected.length==0)return false;var chosen=new ArrayList<PrivateAssetSync.Player>();for(int i:selected)chosen.add(players.get(i));
  var h=configure(root,address.strip(),chosen);showInvites(h);return true;
 }
 static void showInvites(PrivateAccessConfig.Host h)throws Exception{
  if(Launcher.live==null)return;
  Launcher.live.ask(()->{String[] names=new TreeSet<>(h.credentials().keySet()).toArray(String[]::new);
   while(true){
    String name=(String)JOptionPane.showInputDialog(Launcher.live.win,"Chọn một người để sao chép mã mời cá nhân. Không chia sẻ công khai.\nBấm Hủy để đóng; có thể mở lại trong BAT.","Mã mời riêng",JOptionPane.PLAIN_MESSAGE,null,names,names[0]);
    if(name==null)return true;var invite=h.invite(name);
    if(JOptionPane.showConfirmDialog(Launcher.live.win,"Đây là mã riêng của "+name+". Chỉ gửi cho đúng người này. Sao chép vào clipboard?","Xác nhận",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(invite.encode()),null);
   }
  });
 }
 public static void manageHost(Path root)throws Exception{
  Path server=PrivateAssetSync.safe(root.resolve("Server"));recover(root);
  var props=PrivateAssetSync.props(root);
  if(!PrivateAccessConfig.ready(server,props)){
   Launcher.live.ask(()->{JOptionPane.showMessageDialog(Launcher.live.win,"Bấm Cập nhật server và bật chế độ model riêng trước.");return true;});return;
  }
  var h=PrivateAccessConfig.loadHost(server);
  int action=Launcher.live.ask(()->JOptionPane.showOptionDialog(Launcher.live.win,"Mã mời chỉ dành cho đúng người. Đổi mã khi bị lộ, server phải tắt trước.","Ngoại trang riêng",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,new String[]{"Sao chép mã mời","Đổi mã một người","Mã cho máy host"}, "Sao chép mã mời"));
  if(action==0)showInvites(h);
  else if(action==1){
   String[] names=new TreeSet<>(h.credentials().keySet()).toArray(String[]::new);
   String name=Launcher.live.ask(()->(String)JOptionPane.showInputDialog(Launcher.live.win,"Chọn người cần thu hồi mã cũ. Mã mới phải gửi riêng cho họ.","Đổi mã mời",JOptionPane.PLAIN_MESSAGE,null,names,names[0]));
   if(name==null)return;
   boolean confirm=Launcher.live.ask(()->JOptionPane.showConfirmDialog(Launcher.live.win,"Server phải tắt. Mã cũ của "+name+" sẽ không còn dùng được sau lần khởi động tiếp theo.","Xác nhận đổi mã",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION);
   if(!confirm)return;
   try(var lock=new WorldLock(server,props)){
    var latest=PrivateAccessConfig.loadHost(server);PrivateAssetSync.require(latest.encode().equals(h.encode()),"Cấu hình đã thay đổi");
    var keys=new HashMap<>(latest.credentials());keys.put(name,token());
    var next=new PrivateAccessConfig.Host(latest.id(),latest.address(),latest.port(),latest.backend(),latest.password(),latest.pin(),keys);
    atomic(server.resolve(PrivateAccessConfig.HOST),next.encode());h=next;
   }
   showInvites(h);
  }else if(action==2){
   var current=h;String[] names=new TreeSet<>(h.credentials().keySet()).toArray(String[]::new);
   Launcher.live.ask(()->{String name=(String)JOptionPane.showInputDialog(Launcher.live.win,"Chọn tên bạn dùng trên chính máy host.","Mã máy host",JOptionPane.PLAIN_MESSAGE,null,names,names[0]);if(name!=null){
     var i=current.invite(name);var local=new PrivateAccessConfig.Invite(i.id(),"127.0.0.1",i.port(),i.name(),i.secret(),i.pin());
     java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(local.encode()),null);
    }return true;});
  }
 }
 public static void clientInvite(Path root)throws Exception{
  if(Launcher.live==null)return;
  String code=Launcher.live.ask(()->JOptionPane.showInputDialog(Launcher.live.win,"Dán mã mời riêng do chủ server cấp. Không dán mật khẩu GitHub."));
  if(code==null||code.isBlank())return;
  var invite=PrivateAccessConfig.parseInvite(code);Path file=PrivateAssetSync.safe(root.resolve(PrivateAccessConfig.CLIENT));
  Files.createDirectories(file.getParent());
  if(Files.exists(file)&&!Files.readString(file).strip().equals(invite.encode())){
   boolean replace=Launcher.live.ask(()->JOptionPane.showConfirmDialog(Launcher.live.win,"Thay mã mời đang lưu trên máy này?","Mã mời",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION);
   if(!replace)return;
  }
  atomic(file,invite.encode()+"\n");
  Launcher.live.ask(()->{JOptionPane.showMessageDialog(Launcher.live.win,"Đã lưu mã mời. Khởi động lại Minecraft, thêm server 127.0.0.1:"+PrivateAccessConfig.LOCAL_PORT+" và dùng đúng tên "+invite.name()+".");return true;});
 }
}

package vn.isekai;
import java.math.BigInteger;
import java.util.List;
import java.util.regex.Pattern;

/** Strict adapters for messages issued by the current server; absence means use the old view. */
final class PactMayaData {
 private static final Pattern CRATE=Pattern.compile("^(.+?)\\s*•\\s*(\\d{1,3})\\s*/\\s*(\\d{1,3})\\s*/\\s*(\\d{1,3})\\s*%$");
 private static final Pattern TRADE=Pattern.compile("^(Mua|Bán) (\\d{1,2}) lô\\s*•\\s*(.+?) ×(\\d{1,5})\\s*•\\s*(\\d{1,20}) xu$");
 private static final Pattern WALLET=Pattern.compile(".*(?:Ví|Số dư) (\\d{1,100}) xu$");
 record Crate(String name,int wood,int silver,int star){int rate(int i){return i==0?wood:i==1?silver:star;}}
 record Quote(boolean buy,int lots,String item,int quantity,BigInteger total,BigInteger balance){
  BigInteger after(){return buy?balance.subtract(total):balance.add(total);}
 }
 static String clean(String s){return s.replaceAll("§.","").strip();}
 static Crate crate(String label){
  var m=CRATE.matcher(clean(label));
  if(!m.matches())return null;
  int a=Integer.parseInt(m.group(2)),b=Integer.parseInt(m.group(3)),c=Integer.parseInt(m.group(4));
  return Math.max(a,Math.max(b,c))>100?null:new Crate(m.group(1),a,b,c);
 }
 static Quote quote(List<String> rows){
  BigInteger cash=null;
  for(String row:rows){var m=WALLET.matcher(clean(row));if(m.matches()){cash=new BigInteger(m.group(1));break;}}
  if(cash==null)return null;
  for(String row:rows){
   var m=TRADE.matcher(clean(row));if(!m.matches())continue;
   int lots=Integer.parseInt(m.group(2)),qty=Integer.parseInt(m.group(4));var total=new BigInteger(m.group(5));
   if(lots<1||qty<1||total.signum()<1)return null;
   return new Quote(m.group(1).equals("Mua"),lots,m.group(3),qty,total,cash);
  }
  return null;
 }
 record Action(String label,String id){}
 static boolean token(String id){return id!=null&&id.matches("vbok[0-9a-f]{32}");}
 static int remaining(long opened,long now){
  long elapsed=now-opened;
  if(elapsed<0||elapsed>=30000)return 0;
  return (int)((30000-elapsed+999)/1000);
 }
 record Envelope(String title,String wallet,String confirm,String cancel,String cancelLabel){}
 static Envelope envelope(List<Action> rows){
  var commands=rows.stream().filter(r->!r.id().isEmpty()).toList();
  if(commands.size()!=2)return null;
  var yes=commands.stream().filter(r->token(r.id())).findFirst().orElse(null);
  var no=commands.stream().filter(r->!token(r.id())&&r.id().matches("[a-zA-Z0-9_]{1,150}")).findFirst().orElse(null);
  if(yes==null||no==null)return null;
  String title="",wallet="";
  for(var r:rows)if(r.id().isEmpty()){
   String label=clean(r.label());
   if(label.matches("Xác nhận trong 30 giây\\s*•\\s*Ví [0-9]+ xu")){if(!wallet.isEmpty())return null;wallet=label;}
   else if(!label.isBlank()&&title.isEmpty())title=label;
  }
  return title.isEmpty()||wallet.isEmpty()?null:new Envelope(title,wallet,yes.id(),no.id(),no.label());
 }
 static boolean expectedQuote(String page){
  return page!=null&&page.matches("vbopen[0-2]|vb[bs][0-9]{1,3}_(1|5|10|64)|vbdailyb[0-9]{1,3}_(1|5|10)|vbtk[01]|vbuse[0-9]+");
 }
 static boolean quoteHint(List<Action> rows){return rows.stream().anyMatch(r->r.id().startsWith("vbok")||r.id().isEmpty()&&clean(r.label()).startsWith("Xác nhận trong 30 giây"));}
 static boolean canConfirm(List<Action> rows,String action,long opened,long now){
  var env=envelope(rows);
  return env!=null&&env.confirm.equals(action)&&remaining(opened,now)>0;
 }
 record ChestQuote(int type,String title,String wallet,String confirm,String cancel){}
 static ChestQuote chestQuote(String page,List<Action> rows){
  if(page==null||!page.matches("vbopen[0-2]"))return null;
  if(envelope(rows)==null)return null;
  var commands=rows.stream().filter(r->!r.id().isEmpty()).toList();
  var yes=commands.stream().filter(r->token(r.id())).findFirst().orElse(null);
  var no=commands.stream().filter(r->r.id().equals("vbboxes")||r.id().equals("vbbag")).findFirst().orElse(null);
  if(yes==null||no==null)return null;
  String title="",wallet="";
  for(var r:rows)if(r.id().isEmpty()){
   String label=clean(r.label());
   if(label.equalsIgnoreCase("Mở 1 Rương "+new String[]{"gỗ","bạc","sao"}[page.charAt(6)-'0']))title=label;
   if(label.matches("Xác nhận trong 30 giây\\s*•\\s*Ví [0-9]+ xu"))wallet=label;
  }
  return title.isEmpty()||wallet.isEmpty()?null:new ChestQuote(page.charAt(6)-'0',title,wallet,yes.id(),no.id());
 }
 record ChestResult(int type,int loot,String name,List<Action> links){}
 static ChestResult chestResult(String page,List<Action> rows){
  if(page==null||!page.matches("vbok[0-9a-f]{32}"))return null;
  var links=rows.stream().filter(r->!r.id().isEmpty()).toList();
  if(links.size()!=3||!new java.util.HashSet<>(links.stream().map(Action::id).toList()).equals(java.util.Set.of("vbboxes","vbcards","vbbag")))return null;
  var loot=new String[]{"80 xu","12 mảnh","Vé cao cấp","Thẻ kỹ năng","Thẻ triệu hồi","Thẻ trang bị","Thẻ trang bị bậc 6","Thẻ trang bị bậc 8"};
  var boxes=new String[]{"Rương gỗ","Rương bạc","Rương sao"};
  for(var r:rows)if(r.id().isEmpty()){
   String label=clean(r.label());
   for(int i=0;i<boxes.length;i++)for(int j=0;j<loot.length;j++)
    if(label.equals(boxes[i]+" • "+loot[j]))return new ChestResult(i,j,crateLabel(loot[j]),links);
  }
  return null;
 }
 static String legacyText(String label){
  // Known generated warehouse/history lines only; no custom item names.
  if(label.matches("Thẻ bậc 6 • [0-9]+\\s+Bậc 8 • [0-9]+"))return label.replace("Thẻ bậc 6","Thẻ bậc VI").replace("Bậc 8","Bậc VIII");
  if(label.startsWith("Rương gỗ • ")||label.startsWith("Rương bạc • ")||label.startsWith("Rương sao • ")){
   for(String item:List.of("Thẻ trang bị bậc 6","Thẻ trang bị bậc 8"))if(label.endsWith(" • "+item))return label.substring(0,label.length()-item.length())+crateLabel(item);
  }
  return label;
 }
 // This is the fixed server loot-table name, never player-supplied item display names.
 static String crateLabel(String label){
  if(label.equals("Thẻ trang bị bậc 6"))return "Thẻ trang bị bậc VI";
  if(label.equals("Thẻ trang bị bậc 8"))return "Thẻ trang bị bậc VIII";
  return label;
 }
 static boolean action(String page,String cmd){return "vbboxes".equals(page)&&cmd.matches("~crate[0-2]");}
}

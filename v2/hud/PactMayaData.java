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
 static boolean action(String page,String cmd){return "vbboxes".equals(page)&&cmd.matches("~crate[0-2]");}
}

package vn.isekai;
final class PingMenuCheck {
 public static void main(String[] args){
  var a=new PactAtlas(null);
  a.select(2);
  a.pick(PactIndex.entry(2,"khue ping","Đánh dấu"));
  if(a.tab!=2||a.choice!=null||!a.result.equals("Chưa kết nối máy chủ"))
   throw new AssertionError("Ping should stay in Tổ đội and respond directly, without confirmation");
  System.out.println("PARTY MAP PING MENU PASS");
 }
}

package vn.isekai;
final class MenuFlowCheck{
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[]args){
  var f=new PactMenuFlow();
  check(PactMenuFlow.readOnly("khue tinh33 0")&&!PactMenuFlow.readOnly("khue tinh33 2"),"Lookup versus spend");
  check(PactMenuFlow.desk("hoi scmap")&&!PactMenuFlow.desk("hoi nhanh"),"Preview is not entry");
  check(f.begin("Xem nhiệm vụ",0)&&!f.begin("Nhận quà",1),"One outstanding command");
  check(!f.chat("Người chơi chào",2),"Never put player chat in result");
  check(!f.chat("✦ Not ISEKAI",3),"Only exact game prefix");
  check(f.chat("§b✦ §rCó 4 nhiệm vụ",4),"Mirror system result");
  check(f.lines(5).contains("Có 4 nhiệm vụ"),"Show system feedback inside");
  check(f.reply("Đã cập nhật kho",6)&&f.lines(7).contains("Đã cập nhật kho"),"Show server packet response");
  check(f.begin("Đổi thưởng",PactMenuFlow.WINDOW+1),"Allow next explicit request");
  check(f.lines(2*PactMenuFlow.WINDOW+2).stream().anyMatch(s->s.contains("Chưa thấy phản hồi")),"Timeout is not success");
  check(!f.chat("§b✦ §rTới quá muộn",2*PactMenuFlow.WINDOW+3),"Ignore late result");
  f.clear();
  check(f.title().isEmpty()&&!f.reply("Không còn ở trang cũ",0),"Changing page clears context");
  System.out.println("MENU STAY FLOW PASS");
 }
}

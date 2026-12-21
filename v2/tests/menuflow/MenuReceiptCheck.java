package vn.isekai;
final class MenuReceiptCheck{
 static void must(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  var f=new PactMenuFlow();
  must(f.beginTracked("Xin dịch chuyển",14,100),"start");
  must(!f.chat("§b✦ §rTin hệ thống khác",101),"unrelated chat must not become receipt");
  must(!f.reply("Kết quả cũ",102),"untyped reply must not become receipt");
  must(!f.receipt(13,"Đã gửi",103),"old ID rejected");
  must(f.receipt(14,"Đã gửi • còn 30 giây",104),"matching reply");
  must(!f.waiting(105)&&!f.receipt(14,"Trùng",106),"completion ends wait and is single-use");
  must(f.lines(106).contains("Đã gửi • còn 30 giây"),"result preserved");
  f.clear();
  must(!f.receipt(14,"Cũ",107),"closed window does not reopen");
  must(f.beginTracked("Góp sao",15,300),"new request");
  must(f.receipt(15,"Thiếu sao",300+PactMenuFlow.WINDOW+1),"matching late reply recoverable");
  String valid="menuresult 6 bang gop 5";
  var req=PactMenuFlow.request(valid);
  must(req!=null&&req.id()==6&&req.command().equals("bang gop 5"),"original payload");
  must(PactMenuFlow.request("menuresult 1 say hi")==null,"not a command runner");
  must(PactMenuFlow.request("menuresult 0 gui abc")==null,"positive ID");
  must(PactMenuFlow.request("menuresult 1 menuresult 2 tp abc")==null,"no recursion");
  must(PactMenuFlow.tracked("khue dongy")&&!PactMenuFlow.tracked("hoi vbboxes")&&!PactMenuFlow.tracked("khue ping"),"separate specialized routes");
  System.out.println("MENU RECEIPT CORRELATION PASS");
 }
}

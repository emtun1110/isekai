package vn.isekai;
import java.util.*;
public final class Menu0329Check {
 static void ok(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  int grids=0;
  for(int w:new int[]{240,320,420,480,510,600,630,664,800,960,1328})
   for(int h:new int[]{160,180,200,220,240,288,360,470,940})
    for(int kind=0;kind<4;kind++){
     var l=PactMenuShell.deskLayout(w,h,kind);
     ok(l.x()-l.rail()>=0&&l.x()+l.w()+l.context()<=w&&l.y()>=0&&l.y()+l.h()<=h,"panel outside viewport "+l);
     if(l.rail()>0)ok((l.h()-28)/PactMenuShell.NAV.length>=11,"rail hit target clipped");
     grids++;
    }
  var token="vbok"+"a".repeat(32);
  var rows=List.of(new PactMayaData.Action("§6Mở 1 Rương sao",""),new PactMayaData.Action("Xác nhận trong 30 giây • Ví 23540 xu",""),new PactMayaData.Action("Xác nhận",token),new PactMayaData.Action("Hủy","vbboxes"));
  var q=PactMayaData.chestQuote("vbopen2",rows);ok(q!=null&&q.confirm().equals(token)&&q.cancel().equals("vbboxes")&&q.type()==2,"auth quote preserves token");
  ok(PactMayaData.chestQuote("vbopen1",rows)==null,"cross chest quote");
  ok(PactMayaData.remaining(1000,1000)==30&&PactMayaData.remaining(1000,30999)==1&&PactMayaData.remaining(1000,31000)==0,"strict deadline");
  ok(PactMayaData.canConfirm(rows,token,1000,30999)&&!PactMayaData.canConfirm(rows,token,1000,31000),"expired token guard");
  ok(!PactMayaData.canConfirm(rows.subList(0,3),token,1000,1001)&&!PactMayaData.canConfirm(rows,"vbok"+"b".repeat(32),1000,1001),"incomplete/wrong token guard");
  ok(PactMayaData.envelope(List.of(new PactMayaData.Action("Mua 5 lô • Gỗ ×40 • 20 xu",""),rows.get(1),rows.get(2),new PactMayaData.Action("Hủy","vbi1")))!=null,"buy envelope");
  ok(PactMayaData.envelope(List.of(new PactMayaData.Action("Mua Gỗ ×40 • 20 xu",""),rows.get(1),rows.get(2),new PactMayaData.Action("Hủy","vbdailyi1")))!=null,"daily quote envelope");
  ok(PactMayaData.quoteHint(List.of(new PactMayaData.Action("Confirm","vbokBAD"))),"malformed nonce recognized as quote candidate");
  ok(PactMayaData.chestQuote("vbopen2",rows.subList(0,3))==null,"missing cancel");
  ok(PactMayaData.chestQuote("vbopen2",List.of(rows.get(0),rows.get(1),new PactMayaData.Action("Xác nhận","vbokBAD"),rows.get(3)))==null,"malformed token");
  for(var rank:List.of("6","8")){
   var result=PactMayaData.chestResult(token,List.of(new PactMayaData.Action("Rương sao • Thẻ trang bị bậc "+rank,""),new PactMayaData.Action("Rương","vbboxes"),new PactMayaData.Action("Dùng thẻ","vbcards"),new PactMayaData.Action("Kho","vbbag")));
   ok(result!=null&&result.name().endsWith(rank.equals("6")?"VI":"VIII"),"Roman reward and preserved links");
  }
  ok(PactMayaData.legacyText("Thẻ bậc 6 • 0    Bậc 8 • 7").equals("Thẻ bậc VI • 0    Bậc VIII • 7"),"Roman warehouse");
  ok(PactMayaData.legacyText("Tên do người chơi đặt Bậc 6").equals("Tên do người chơi đặt Bậc 6"),"custom item name untouched");
  var nav=Arrays.stream(PactMenuShell.NAV).boxed().toList();
  ok(new HashSet<>(nav).size()==nav.size()&&nav.containsAll(List.of(0,20,29,30,11)),"complete distinct navigation");
  var all=PactIndex.all.stream().filter(e->PactMenuFlow.desk(e.cmd())).toList();
  ok(!all.isEmpty(),"audit actual first-party Atlas-backed routes");
  for(var e:all)ok(SmartDesk.valid(e.cmd().substring(4))&&!SmartDesk.DIRECT.contains(e.cmd().substring(4)),"route "+e.cmd());
  // The old RETURN banner dereferenced the screen and painted a duplicate
  // title for an active reveal. Now that exact call must perform no draw.
  PactWire.reveal=System.nanoTime();PactWire.palette=4;PactWheel.banner(null);PactWire.reveal=0;
  System.out.println("MENU0329 PURE PASS "+grids+" responsive layouts; "+all.size()+" Atlas legacy routes; exact chest token/receipt and Roman generated labels");
 }
}

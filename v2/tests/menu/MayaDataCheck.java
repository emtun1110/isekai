package vn.isekai;
import java.util.*;
import java.math.BigInteger;
public final class MayaDataCheck{
 static void must(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var box=PactMayaData.crate("80 xu • 40 / 15 / 0 %");
  must(box!=null&&box.rate(0)==40&&box.rate(1)==15&&box.rate(2)==0,"exact rates");
  must(PactMayaData.crate("80 xu • 140 / 15 / 0 %")==null&&PactMayaData.crate("Kho quà")==null,"fail closed");
  var a=PactMayaData.quote(List.of("Mua 2 lô • Gỗ vân sam ×32 • 68 xu","Xác nhận trong 30 giây • Ví 361 xu"));
  must(a!=null&&a.after().equals(BigInteger.valueOf(293))&&a.quantity()==32&&a.lots()==2,"purchase preview");
  var b=PactMayaData.quote(List.of("Bán 5 lô • Bánh mì ×60 • 25 xu","Xác nhận trong 30 giây • Ví 4 xu"));
  must(b!=null&&b.after().equals(BigInteger.valueOf(29)),"sale preview");
  must(PactMayaData.quote(List.of("Hiện phí chưa rõ • Đặt ký gửi"))==null,"do not invent balance");
  must(PactMayaData.action("vbboxes","~crate1")&& !PactMayaData.action("farm","~crate1")&&
       !PactMayaData.action("vbboxes","vbopen0"),"tabs are local only");
  System.out.println("MAY DAO DATA PASS");
 }
}

package vn.isekai;
import java.util.*;
public class PactCosmeticPrivateCheck{
 static void yes(boolean v,String m){if(!v)throw new AssertionError(m);}
 public static void main(String[] a)throws Exception{
  var ids=PactCosmeticPrivateProfile.catalog();yes(ids.size()==58,"58 exact IDs");
  var rows=new ArrayList<String>();rows.add(PactCosmeticPrivateProfile.HEADER);
  ids.forEach((code,id)->rows.add(code+"\t"+id));
  var map=PactCosmeticPrivateProfile.parse(rows);yes(map.size()==58,"full private mapping");
  yes(map.get("C005").price()==50000&&map.get("C033").price()==PactCosmeticCatalog.models().stream().filter(m->m.code().equals("C033")).findFirst().orElseThrow().price(),"prices intact");
  yes(PactCosmeticPrivateProfile.enabled(true,true,true),"private only");
  yes(!PactCosmeticPrivateProfile.enabled(true,true,false)&&!PactCosmeticPrivateProfile.enabled(true,false,true)&&!PactCosmeticPrivateProfile.enabled(false,true,true),"public/offline/other denied");
  var broken=new ArrayList<>(rows);broken.set(1,"C005\twrong.ysm");boolean fail=false;try{PactCosmeticPrivateProfile.parse(broken);}catch(Exception ex){fail=true;}yes(fail,"reject wrong alias");
  fail=false;try{PactCosmeticAuthority.parse(List.of("C033\tC033_Shirou.ysm\thttps://example.com/permission"));}catch(Exception ex){fail=true;}yes(fail,"NC public sale rule remains");
  System.out.println("PRIVATE COSMETIC PROFILE PASS");
 }
}

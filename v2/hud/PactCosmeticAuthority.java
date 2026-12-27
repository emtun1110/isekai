package vn.isekai;
import java.math.BigInteger;
import java.net.URI;
import java.util.*;
/** Server-side policy. Never interprets client prices, model names or commands. */
final class PactCosmeticAuthority {
 // Explicit noncommercial notices in the selected source catalog. These are
 // never sold by this implementation, even if an allowlist line is supplied.
 private static final Set<String> NONCOMMERCIAL=Set.of("C033","F01","F06","F17","M01","M02","M07","N001","N018","N029","N032","P025","P034","P062","P138","P178");
 record Entry(String code,String modelId,int price,String permissionEvidence){}
 enum Result{PURCHASED,OWNED,INSUFFICIENT,UNAVAILABLE,ERROR}
 interface Wallet{
  BigInteger balance();boolean owned(String key);
  void setBalance(BigInteger value);void setOwned(String key,boolean owned);
 }
 static Map<String,Entry> parse(List<String> lines){
  if(lines.size()>300)throw new IllegalArgumentException("catalog too large");
  var map=new LinkedHashMap<String,Entry>();var ids=new HashSet<String>();
  for(String s:lines){
   if(s.isBlank()||s.stripLeading().startsWith("#"))continue;
   String[] p=s.split("\\t",-1);if(p.length!=3)throw new IllegalArgumentException("three fields required");
   var m=PactCosmeticCatalog.models().stream().filter(r->r.code().equals(p[0])).findFirst().orElseThrow(()->new IllegalArgumentException("unknown code"));
   if(NONCOMMERCIAL.contains(m.code()))throw new IllegalArgumentException("noncommercial model");
   if(!p[1].matches("[A-Za-z0-9_./-]{1,100}")||p[1].contains("..")||p[1].startsWith("/"))throw new IllegalArgumentException("unsafe model id");
   var uri=URI.create(p[2]);if(p[2].length()>500||!"https".equals(uri.getScheme())||uri.getHost()==null||uri.getUserInfo()!=null)throw new IllegalArgumentException("rights evidence required");
   if(!ids.add(p[1])||map.putIfAbsent(m.code(),new Entry(m.code(),p[1],m.price(),p[2]))!=null)throw new IllegalArgumentException("duplicate id");
  }
  return Map.copyOf(map);
 }
 static String ownershipKey(String code){return "cosmetic_"+code;}
 /** Called on the main server thread, same persistent Journey compound for both writes. */
 static Result purchase(Wallet w,Entry e,boolean available){
  if(e==null||!available||e.price()<=0)return Result.UNAVAILABLE;
  String key=ownershipKey(e.code());
  if(w.owned(key))return Result.OWNED;
  BigInteger old=w.balance(),cost=BigInteger.valueOf(e.price());
  if(old.compareTo(cost)<0)return Result.INSUFFICIENT;
  try{
   w.setBalance(old.subtract(cost));w.setOwned(key,true);
   return Result.PURCHASED;
  }catch(RuntimeException ex){
   w.setBalance(old);w.setOwned(key,false);return Result.ERROR;
  }
 }
}

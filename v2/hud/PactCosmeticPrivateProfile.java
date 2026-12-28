package vn.isekai;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Personal, noncommercial virtual progression only. Public sales parser unchanged. */
final class PactCosmeticPrivateProfile {
 static final String HEADER="ISEKAI-PRIVATE-PERSONAL-v1\t8412004045aa76032a9800a2cfa8df833077d4e9e95db19ea9f17fcb2232c30a";
 static boolean enabled(boolean dedicated,boolean authenticated,boolean whitelist){return dedicated&&authenticated&&whitelist;}
 static Map<String,String> catalog()throws IOException{
  try(var in=PactCosmeticPrivateProfile.class.getResourceAsStream("/META-INF/isekai-private-model-catalog.tsv")){
   if(in==null)throw new IOException("Missing private profile catalog");
   var ids=new LinkedHashMap<String,String>();
   for(String s:new String(in.readAllBytes(),StandardCharsets.UTF_8).split("\n")){
    if(s.isBlank())continue;String[] a=s.strip().split("\t",-1);
    if(a.length!=2||!a[1].matches("[A-Za-z0-9_./-]{1,100}")||a[1].contains("..")||a[1].startsWith("/")||ids.put(a[0],a[1])!=null)throw new IOException("Invalid private catalog");
   }
   if(ids.size()!=58||new HashSet<>(ids.values()).size()!=58)throw new IOException("Private catalog incomplete");
   return Collections.unmodifiableMap(ids);
  }
 }
 static Map<String,PactCosmeticAuthority.Entry> parse(List<String> lines)throws IOException{
  var ids=catalog();if(lines.size()!=59||!HEADER.equals(lines.get(0)))throw new IOException("Private profile must match the verified owner bundle");
  var out=new LinkedHashMap<String,PactCosmeticAuthority.Entry>();
  for(String line:lines.subList(1,lines.size())){
   var a=line.split("\t",-1);
   if(a.length!=2||!a[1].equals(ids.get(a[0]))||out.containsKey(a[0]))throw new IOException("Private model ID mismatch");
   var m=PactCosmeticCatalog.models().stream().filter(r->r.code().equals(a[0])).findFirst().orElseThrow(()->new IOException("Unknown private code"));
   // Owner explicitly attested private/noncommercial use and permission.
   // This is not a creator license for commercial sale, and never reaches
   // the public allowlist or a server without an authenticated whitelist.
   out.put(a[0],new PactCosmeticAuthority.Entry(a[0],a[1],m.price(),"OWNER_ATTESTATION_PRIVATE_NONCOMMERCIAL_2026-12-28"));
  }
  if(!out.keySet().equals(ids.keySet()))throw new IOException("Incomplete private profile");return Map.copyOf(out);
 }
}

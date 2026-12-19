import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import java.util.zip.*;
public class Check {
 public static void main(String[] a)throws Exception{
 aa.a();acs.a();
 var dispatcher=new dt((dt.a)Class.forName("dt$a").getEnumConstants()[0],dm.a(me.a(),cay.f)).a();
 var src=new ds(null,null,null,null,2,"check",null,null,null);
 int count=0,errors=0;
 try(var z=new ZipFile(a[0])){
 var ops=aco.a(JsonOps.INSTANCE,me.a());
 var dim=JsonParser.parseString(new String(z.getInputStream(z.getEntry("data/i2/dimension/van_may.json")).readAllBytes()));
 dfl.a.parse(ops,dim).getOrThrow(false,System.err::println);
 var adv=JsonParser.parseString(new String(z.getInputStream(z.getEntry("data/i2/advancements/slay.json")).readAllBytes())).getAsJsonObject();
 ae.a.a(adv,new be(new acq("i2:slay"),new dzn()));
 System.err.println("Dimension and advancement OK");
 for(var e:z.stream().filter(e->e.getName().startsWith("data/i2/functions/")).toList()){
 count++;
 try{dn.a(new acq("i2:test"),dispatcher,src,new String(z.getInputStream(e).readAllBytes()).lines().toList());}
 catch(Exception x){System.err.println(e.getName()+" "+x);errors++;}
 }}
 System.err.println(count+" functions, "+errors+" errors"); System.exit(count==0?1:errors);
 }}

package vn.isekai;
import java.util.*;
public final class PrivateAccessConfigCheck{
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static void rejects(Runnable x){try{x.run();throw new AssertionError("accepted invalid configuration");}catch(IllegalArgumentException correct){}}
 public static void main(String[] args)throws Exception{
  var key=OfflineAccess.random();var hex=HexFormat.of().formatHex(key);var id=UUID.randomUUID().toString();String fingerprint="a".repeat(64);
  var h=new PrivateAccessConfig.Host(id,"example.invalid",25565,25566,HexFormat.of().formatHex(OfflineAccess.random()),fingerprint,Map.of("Alice",hex));
  var restored=PrivateAccessConfig.parseHost(h.encode());
  check(restored.id().equals(id)&&restored.port()==25565&&restored.backend()==25566,"host roundtrip");
  var i=restored.invite("Alice");var parsed=PrivateAccessConfig.parseInvite(i.encode());
  check(parsed.name().equals("Alice")&&Arrays.equals(parsed.key(),key)&&parsed.pin().equals(fingerprint),"invite roundtrip");
  check(!i.toString().contains(hex)&&!h.toString().contains(hex)&&!h.toString().contains(h.password()),"redacted diagnostics");
  rejects(()->PrivateAccessConfig.parseHost(h.encode()+"Alice\t"+hex+"\n"));
  rejects(()->new PrivateAccessConfig.Host(id,"example.invalid",25565,25565,restored.password(),fingerprint,Map.of("Alice",hex)));
  rejects(()->new PrivateAccessConfig.Host(id,"example.invalid",25565,25566,restored.password(),fingerprint,Map.of("Alice",hex,"Bob",hex)));
  rejects(()->new PrivateAccessConfig.Host(id,"example.invalid",25565,25566,restored.password(),fingerprint,Map.of("Alice",hex,"alice",HexFormat.of().formatHex(OfflineAccess.random()))));
  rejects(()->new PrivateAccessConfig.Invite(id,"example.invalid/path",25565,"Alice",hex,fingerprint));
  rejects(()->PrivateAccessConfig.parseInvite("ISEKAI1.fake"));
  System.out.println("PRIVATE ACCESS CONFIG PASS");
 }
}

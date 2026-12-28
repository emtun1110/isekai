package vn.isekai;
import java.util.*;
import java.nio.charset.StandardCharsets;
public final class OfflineAccessCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  String server="b11c9495-3612-4f66-9b77-e84280d0d46b";
  byte[] a=new byte[32],b=new byte[32],nonce=new byte[32],other=new byte[32];
  Arrays.fill(a,(byte)1);Arrays.fill(b,(byte)2);Arrays.fill(nonce,(byte)3);Arrays.fill(other,(byte)4);
  String alice="Alice",bob="Bob";
  UUID au=UUID.nameUUIDFromBytes(("OfflinePlayer:"+alice).getBytes(StandardCharsets.UTF_8));
  UUID bu=UUID.nameUUIDFromBytes(("OfflinePlayer:"+bob).getBytes(StandardCharsets.UTF_8));
  var proof=OfflineAccess.proof(a,server,alice,au,nonce);
  check(OfflineAccess.verify(a,server,alice,au,nonce,proof),"valid proof");
  check(!OfflineAccess.verify(b,server,alice,au,nonce,proof),"other credential rejected");
  check(!OfflineAccess.verify(a,server,bob,bu,nonce,proof),"other player rejected");
  check(!OfflineAccess.verify(a,server,alice,au,other,proof),"old challenge replay rejected");
  check(!OfflineAccess.verify(a,server,alice.toLowerCase(Locale.ROOT),au,nonce,proof),"case spoof rejected");
  check(!OfflineAccess.verify(a,"fa892db7-7765-42ba-b0c3-b28a548de846",alice,au,nonce,proof),"wrong server rejected");
  check(!OfflineAccess.verify(a,server,alice,au,nonce,new byte[31]),"malformed proof rejected");
  check(!OfflineAccess.verify(new byte[3],server,alice,au,nonce,proof),"short key rejected");
  check(OfflineAccess.offlineUuid(alice).equals(au),"same vanilla offline identity");
  check(au.equals(OfflineAccess.negotiationUuid(alice,null)),"Forge pre-login profile has null UUID; derive expected offline identity");
  check(au.equals(OfflineAccess.negotiationUuid(alice,au)),"already resolved offline UUID");
  check(OfflineAccess.negotiationUuid(alice,bu)==null,"wrong claimed UUID rejected");
  check(OfflineAccess.negotiationUuid("Bad Name",null)==null,"invalid name rejected");
  System.out.println("OFFLINE ACCESS CRYPTO PASS");
 }
}

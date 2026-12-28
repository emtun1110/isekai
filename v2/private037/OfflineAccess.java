package vn.isekai;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Independent private-group login proof; no plaintext credentials on wire. */
public final class OfflineAccess {
 private OfflineAccess(){}
 private static final SecureRandom RNG=new SecureRandom();
 public static byte[] random(){byte[] out=new byte[32];RNG.nextBytes(out);return out;}
 public static boolean name(String name){return name!=null&&name.matches("[A-Za-z0-9_]{1,16}");}
 public static UUID offlineUuid(String name){
  if(!name(name))throw new IllegalArgumentException("Invalid player");
  return UUID.nameUUIDFromBytes(("OfflinePlayer:"+name).getBytes(StandardCharsets.UTF_8));
 }
 public static UUID negotiationUuid(String playerName,UUID claimed){
  if(!name(playerName))return null;
  UUID expected=offlineUuid(playerName);
  return claimed==null||expected.equals(claimed)?expected:null;
 }
 public static boolean serverId(String id){
  try{return id!=null&&UUID.fromString(id).toString().equals(id);}catch(IllegalArgumentException ex){return false;}
 }
 public static byte[] proof(byte[] key,String server,String name,UUID player,byte[] nonce)throws GeneralSecurityException{
  if(key==null||key.length!=32||nonce==null||nonce.length!=32||!serverId(server)||!name(name)||!offlineUuid(name).equals(player))
   throw new GeneralSecurityException("Invalid private proof input");
  Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(key,"HmacSHA256"));
  mac.update(("ISEKAI-OFFLINE-PRIVATE-PROOF-v1\0"+server+"\0"+name+"\0"+player+"\0").getBytes(StandardCharsets.UTF_8));
  return mac.doFinal(nonce);
 }
 public static boolean verify(byte[] key,String server,String name,UUID player,byte[] nonce,byte[] proof){
  if(proof==null||proof.length!=32)return false;
  try{return MessageDigest.isEqual(proof(key,server,name,player,nonce),proof);}catch(GeneralSecurityException|RuntimeException ex){return false;}
 }
}

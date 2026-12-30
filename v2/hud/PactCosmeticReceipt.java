package vn.isekai;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Durable receipt identity; bind the purchase to the exact model and catalog price. */
record PactCosmeticReceipt(long nonce,int index,int price,Stage stage,String modelHash){
 enum Stage{PENDING,GRANTED,REFUNDED}
 PactCosmeticReceipt{
  if(nonce<=0||index<0||index>=PactCosmeticCatalog.models().size()||
   price!=PactCosmeticCatalog.models().get(index).price()||stage==null||
   modelHash==null||!modelHash.matches("[0-9a-f]{64}"))throw new IllegalArgumentException("receipt");
 }
 static String digest(String model){
  try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(model.getBytes(StandardCharsets.UTF_8)));}
  catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
 static PactCosmeticReceipt pending(long nonce,int index,PactCosmeticAuthority.Entry entry){
  var r=new PactCosmeticReceipt(nonce,index,entry.price(),Stage.PENDING,digest(entry.modelId()));
  if(!r.matches(index,entry))throw new IllegalArgumentException("catalog receipt mismatch");
  return r;
 }
 boolean matches(int at,PactCosmeticAuthority.Entry entry){
  return at==index&&entry!=null&&entry.code().equals(PactCosmeticCatalog.models().get(index).code())&&entry.price()==price&&modelHash.equals(digest(entry.modelId()));
 }
 String encode(){return nonce+":"+index+":"+price+":"+stage.name()+":"+modelHash;}
 static PactCosmeticReceipt decode(String raw){
  if(raw==null||raw.length()>128)throw new IllegalArgumentException("receipt");
  String[] a=raw.split(":",-1);
  if(a.length!=5||!a[0].matches("[1-9][0-9]{0,18}")||!a[1].matches("[0-9]{1,2}")||!a[2].matches("[1-9][0-9]{0,8}"))throw new IllegalArgumentException("receipt fields");
  return new PactCosmeticReceipt(Long.parseLong(a[0]),Integer.parseInt(a[1]),Integer.parseInt(a[2]),Stage.valueOf(a[3]),a[4]);
 }
 String result(){return switch(stage){case PENDING->"GRANT_WAIT";case GRANTED->"PURCHASED";case REFUNDED->"REFUNDED";};}
 PactCosmeticReceipt granted(){
  if(stage!=Stage.PENDING)throw new IllegalStateException("not pending");
  return new PactCosmeticReceipt(nonce,index,price,Stage.GRANTED,modelHash);
 }
 PactCosmeticReceipt refund(PactCosmeticAuthority.Wallet current,PactCosmeticAuthority.Entry entry,boolean provenRevoked){
  if(stage!=Stage.PENDING||!provenRevoked||!matches(index,entry))throw new IllegalStateException("refund not proven");
  String key=PactCosmeticAuthority.ownershipKey(entry.code());
  if(!current.owned(key))throw new IllegalStateException("pending ownership missing");
  BigInteger before=current.balance();
  try{current.setBalance(before.add(BigInteger.valueOf(price)));current.setOwned(key,false);}
  catch(RuntimeException e){current.setBalance(before);current.setOwned(key,true);throw e;}
  return new PactCosmeticReceipt(nonce,index,price,Stage.REFUNDED,modelHash);
 }
}

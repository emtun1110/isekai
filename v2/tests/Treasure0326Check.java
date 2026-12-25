package vn.isekai;
import java.io.*;
import java.util.*;
public final class Treasure0326Check {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static byte[] legacy(UUID owner,TreasureConfig.Definition d,int full,boolean overflow)throws Exception{return legacy(owner,d,full,overflow,"legacy:");}
 static byte[] legacy(UUID owner,TreasureConfig.Definition d,int full,boolean overflow,String prefix)throws Exception{
  ByteArrayOutputStream b=new ByteArrayOutputStream();try(DataOutputStream o=new DataOutputStream(b)){
   o.writeInt(1);o.writeLong(owner.getMostSignificantBits());o.writeLong(owner.getLeastSignificantBits());o.writeInt(full+(overflow?1:0));
   for(int i=0;i<full+(overflow?1:0);i++){
    o.writeUTF(prefix+i);o.writeUTF(d.key());for(int w:d.weights())o.writeInt(w);
    o.writeByte(d.families().size());for(var f:d.families())o.writeByte(f.id());
    o.writeByte(1);o.writeUTF(d.group());boolean claimed=i<full;
    o.writeByte(claimed?1:0);o.writeByte(claimed?0:-1);
    if(claimed){final int j=i;var e=d.pool(d.fixed()).stream().filter(q->q.type().equals(d.pool(d.fixed()).stream().map(TreasureRules.Entry::type).distinct().toList().get(j))).findFirst().orElseThrow();
     o.writeByte(e.id());o.writeByte(d.fixed());o.writeInt(1);o.writeByte(42);}
   }
  }return b.toByteArray();
 }
 public static void main(String[] a)throws Exception{
  UUID owner=UUID.randomUUID();var c=TreasureConfig.parse(TreasureConfig.DEFAULT);var d=c.get("gift_v");var r=new Random(1);
  int types=(int)d.pool(5).stream().map(TreasureRules.Entry::type).distinct().count();var l=new TreasureLedger(owner);
  for(int i=0;i<types;i++)l.issue("code:"+i,d);
  try{l.issue("overflow",d);throw new AssertionError("accepted exhausted group before gift claim");}catch(IllegalArgumentException expected){}
  for(var v:l.visible()){
   l.reveal(owner,v.id(),r,x->new byte[]{42});l.claim(owner,v.id(),0,true);
  }
  var restored=TreasureLedger.decode(owner,l.encode());
  try{restored.issue("overflow2",d);throw new AssertionError("lost group history");}catch(IllegalArgumentException expected){}
  check(restored.claim(owner,l.issue("code:0",d),0,true).isEmpty(),"claim replay");
  var old=TreasureLedger.decode(owner,legacy(owner,d,types,true));
  var id=old.visible().get(0).id();
  check(old.reveal(owner,id,r,x->new byte[]{72}).size()==1,"already-paid legacy overflow recovered");
  check(old.claim(owner,id,0,true).isPresent(),"recover and claim once");
  var oldJournal=TreasureLedger.decode(owner,legacy(owner,d,0,true,"reserved:"));
  old.mergeIssued(oldJournal);var reserved=old.visible().get(0).id();
  check(old.reveal(owner,reserved,r,x->new byte[]{72}).size()==1&&old.claim(owner,reserved,0,true).isPresent(),"existing v1 journal reservation recovered");
  var newJournal=new TreasureLedger(owner);newJournal.issue("new:reserved:0",d);
  var previous=old.encode();try{old.mergeIssued(newJournal);throw new AssertionError("new journal must reject exhausted group");}catch(IllegalArgumentException expected){}
  check(Arrays.equals(previous,old.encode()),"failed merge atomic");
  var mixed=new TreasureLedger(owner);
  for(int i=0;i<types;i++)mixed.issue("strict:"+i,d);
  mixed.mergeIssued(TreasureLedger.decode(owner,legacy(owner,d,0,true,"mixed-old:")));
  var legacyId=mixed.visible().stream().filter(v->v.source().startsWith("mixed-old:")).findFirst().orElseThrow().id();
  mixed.reveal(owner,legacyId,r,x->new byte[]{1});mixed=TreasureLedger.decode(owner,mixed.encode());
  check(mixed.claim(owner,legacyId,0,true).isPresent(),"legacy late reservation recoverable across restart");
  var strictTypes=new HashSet<String>();
  for(var v:mixed.visible()){var option=mixed.reveal(owner,v.id(),r,x->new byte[]{1}).get(0);check(strictTypes.add(option.entry().type()),"legacy recovery cannot consume v2 reservation");mixed.claim(owner,v.id(),0,true);}
  check(strictTypes.size()==types,"all strict reserved types preserved");
  var normal=c.get("monster");var big=new TreasureLedger(owner);
  for(int i=0;i<20000;i++){
   var token=big.issue("monster:"+i,normal);big.reveal(owner,token,r,x->new byte[900]);big.claim(owner,token,0,true);
  }
  var enc=big.encode();check(enc.length<1024*1024,"20k compact completed receipts");var copy=TreasureLedger.decode(owner,enc);
  check(copy.size()==20000&&copy.visible().isEmpty()&&copy.issue("monster:9",normal).equals(big.issue("monster:9",normal)),"idempotent restart");
  var pending=copy.issue("p:1",normal);var option=copy.reveal(owner,pending,r,x->new byte[]{31,61});var last=TreasureLedger.decode(owner,copy.encode());
  check(last.reveal(owner,pending,new Random(42),x->{throw new AssertionError("reroll");}).equals(option),"exact pending payload");
  check(normal.weights().get(6)>0&&normal.weights().get(7)>0,"rare high natural chest");
  check(c.get("tower_elite").weights().get(11)>0,"rare XII from hardest tower");
  check(TreasureSourceRules.bossMilestoneKey(9995).equals("grade_vi")&&TreasureSourceRules.bossMilestoneKey(10000).equals("tower_elite"),"elite earned starting at depth 10000");
  check(normal.weights().stream().mapToLong(Integer::longValue).sum()==10000000,"natural pool exact denominator");
  check(c.get("boss").weights().stream().mapToLong(Integer::longValue).sum()==1000000,"boss pool exact denominator");
  check(c.get("tower_elite").weights().stream().mapToLong(Integer::longValue).sum()==1000000,"tower pool exact denominator");
  var cfg=java.nio.file.Files.createTempFile("treasure0326",".txt");
  try{
   var reload=new TreasureConfig.Reload();
   String original="monster=6800;2300;700;175;24;1;0;0;0;0;0;0|pool=all\nboss=V|pool=weapon\ngift_v=V|pool=all|group=custom2026";
   java.nio.file.Files.writeString(cfg,original);check(reload.reload(cfg),"old config loads");
   check(reload.current().get("monster").equals(normal),"only old default natural pool upgraded");
   check(reload.current().get("boss").fixed()==5&&reload.current().get("gift_v").group().equals("custom2026"),"custom pool and campaign group unchanged");
   check(java.nio.file.Files.readString(cfg).equals(original),"admin file never rewritten");
   check(reload.current().containsKey("tower_elite"),"old config gets new earned key");
  }finally{java.nio.file.Files.deleteIfExists(cfg);}
  System.out.println("TREASURE 0326 PASS "+enc.length+" bytes for 20000 receipts");
 }
}

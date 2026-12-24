package vn.isekai;
import java.nio.file.*;
import java.util.*;
public class Gift3JournalCheck {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  Path world=Files.createTempDirectory("gift3-journal-test");
  Path legacy=world.resolve("isekai-giftcode.log");Files.writeString(legacy,"old-history");
  Path newLog=PactGiftJournal.path(world);
  UUID a=UUID.randomUUID(),b=UUID.randomUUID();
  var x=new PactGiftJournal(newLog);
  check(x.total("NOEL")==0&&!x.claimed("NOEL",a));
  byte[] snapshot={1,2,3,4};
  x.reserve("NOEL",a,snapshot);snapshot[0]=9;check(x.total("NOEL")==1&&x.claimed("NOEL",a));
  var y=new PactGiftJournal(newLog);check(y.total("NOEL")==1&&Arrays.equals(y.pending("NOEL",a),new byte[]{1,2,3,4}));
  try{y.reserve("NOEL",a,new byte[]{9});throw new AssertionError();}catch(IllegalArgumentException expected){}
  y.seal("NOEL",a);y.reserve("NOEL",b,new byte[]{4,5});
  var z=new PactGiftJournal(newLog);check(z.total("NOEL")==2&&z.claimed("NOEL",a)&&z.pending("NOEL",a)==null&&Arrays.equals(z.pending("NOEL",b),new byte[]{4,5}));
  check(Files.readString(legacy).equals("old-history"));
  System.out.println("GIFT3 JOURNAL PASS");
 }
}

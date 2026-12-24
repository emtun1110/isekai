package vn.isekai;
import java.time.*;
import java.util.*;
public class Gift3ConfigCheck {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void bad(String s){try{PactGiftConfig.parse(s);throw new AssertionError(s);}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){
  var r=PactGiftConfig.parse("500 xu, 2 vethuong, 16 minecraft:diamond, 1 tower:1@XII/24+20#2:3, random(1 minecraft:iron_ingot;1 minecraft:gold_ingot) | luot=50 | dadung=30 | han=25/12/2026 00:00 | nguoinhan=Tester");
  check(r.coins()==500&&r.ticket()==2&&r.gold()==0&&r.limit()==50&&r.allowed("tester",UUID.randomUUID())&&!r.allowed("other",UUID.randomUUID()));
  check(r.expiry().equals(Instant.parse("2026-12-24T17:00:00Z"))&&r.items().size()==3&&r.items().get(1).get(0).grade()==12&&r.items().get(1).get(0).variant()==24&&r.items().get(1).get(0).forge()==20&&r.items().get(1).get(0).gem()==2);
  check(PactGiftConfig.parse("1 xu | tat=1").disabled());
  check(PactGiftConfig.parse("1 vecaocap").gold()==1);
  bad("1 air");bad("0 minecraft:diamond");bad("1000000 minecraft:diamond");bad("1 tower:1@XIII");bad("1 tower:1@XII/25");bad("1 tower:1@XII+21");bad("1 tower:1@XII#2:4");bad("1 tower:0@I");bad("1 xu,2 xu");bad("1 xu | han=31/02/2026 12:00");bad("1 xu | lua=1");bad("1 xu | tat=1 | tat=0");bad("random(1 minecraft:iron_ingot)");bad("999999999 vethuong");
  System.out.println("GIFT3 CONFIG PASS");
 }
}

package vn.isekai;
public class TreasureGiftCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static void rejects(Runnable r){try{r.run();throw new AssertionError("Invalid accepted");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args)throws Exception{
  var r=PactGiftConfig.parse("3000 xu, 7 vethuong, 3 vecaocap, 1 chest:gift_v, 8 minecraft:golden_apple");
  check(r.items().size()==2&&r.items().get(0).get(0).id().equals("chest:gift_v"),"valid chest gift");
  rejects(()->PactGiftConfig.parse("99 chest:gift_v"));
  rejects(()->PactGiftConfig.parse("1 chest:bad/path"));
  rejects(()->PactGiftConfig.parse("random(1 chest:gift_v;1 minecraft:iron_ingot)"));
  rejects(()->PactGiftConfig.parse("1 isekai:treasure_chest"));
  var names=new java.util.HashSet<String>();int xu=0,regular=0,premium=0,chests=0;
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("v2/treasure/giftcode-7-example.txt"))){
   if(line.isBlank()||line.startsWith("#"))continue;
   var fields=line.split("=",2);check(names.add(fields[0].strip()),"duplicate campaign code");
   var reward=PactGiftConfig.parse(fields[1]);xu+=reward.coins();regular+=reward.ticket();premium+=reward.gold();
   check(reward.limit()==0&&!reward.disabled()&&reward.expiry()==null&&reward.recipients().isEmpty(),"per-player one time, no shared cap");
   for(var group:reward.items())for(var item:group)if(item.id().startsWith("chest:")){check(item.id().equals("chest:gift_v"),"fixed V pool");chests+=item.count();}
  }
  check(names.equals(java.util.Set.of("TANTHU0323","VIPRUONG2026","ISEKAIRUONGBAU","CHANBOMOQUA","FREE0323","NOELRUONG2026","VONGTINH0323")),"seven new names");
  check(xu==10000&&regular==30&&premium==10&&chests==3,"exact agreed totals");
  System.out.println("TREASURE GIFT GRAMMAR PASS");
 }
}

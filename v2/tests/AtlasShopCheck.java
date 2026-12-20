package vn.isekai;

import java.time.Instant;

final class AtlasShopCheck {
 static void check(boolean b,String reason){if(!b)throw new AssertionError(reason);}
 static void run(){
  var goods=PactStore.goods;
  check(goods.length==45,"45 goods");
  var buy=PactIndex.all.stream().filter(e->e.cmd().startsWith("khue mua ")).toList();
  var keys=new java.util.HashSet<String>();
  for(var e:buy){var key=PactAtlasIcons.itemKey(e);if(!key.isEmpty())keys.add(key);}
  check(buy.size()==45&&keys.size()==43&&keys.contains("minecraft:cooked_salmon"),"Physical item icons");
  check(PactAtlasIcons.glyph(PactIndex.entry(3,"khue nv 5","Mục tiêu"))<0,"No repeated quest marker");
  for(int id=0;id<goods.length;id++){
   var g=goods[id];
   if(g.ticket()){check(id==20||id==21,"Stable ticket IDs");continue;}
   for(int q=1;q<=64;q++){
    int cost=PactStore.total(id,q),qty=g.qty()*q;String key="minecraft:"+g.key();
    for(var row:Catalog.ALL)if(key.equals(row.key())&&row.sell()>0)
     check((long)cost*row.count()>(long)row.sell()*qty,"Resale wins: "+key+" q="+q);
    for(var row:Economy.FARM)if(key.equals(row.key())){
     int reward=row.price()*3/2;reward+=reward*20/100;
     check((long)cost*row.qty()>(long)reward*qty,"Farm resale wins: "+key+" q="+q);
    }
   }
  }
  var mid=Instant.parse("2026-12-20T17:00:00Z");
  int before=(int)mid.minusSeconds(1).atZone(Cycle.VN).toLocalDate().toEpochDay();
  int after=(int)mid.atZone(Cycle.VN).toLocalDate().toEpochDay();
  check(after==before+1&&PactStore.remaining(goods[3],before,before,2)==0&&
   PactStore.remaining(goods[3],after,before,2)==2,"Shared Vietnam midnight allowance");
  check(PactStore.remaining(goods[0],before,before,64)==-1,"Normal item is not limited");
  check(PactStore.quotaText(new String[]{"shopq:3=1,7=0"},3).contains("1/2"),"Live remaining shown");
  check(PactIndex.all.stream().anyMatch(e->e.tab()==39)&&PactIndex.all.stream().anyMatch(e->e.tab()==40),"New categories");
  System.out.println("ATLAS SHOP PRICE AND LIMIT PASS");
 }
}

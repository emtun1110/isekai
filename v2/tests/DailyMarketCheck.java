package vn.isekai;
import java.time.*;
import java.util.*;
public final class DailyMarketCheck {
 public static void main(String[] args){
  List<PactDailyMarket.Item> items=new ArrayList<>();
  for(int i=0;i<80;i++)items.add(new PactDailyMarket.Item(i,i%8,100+i,20));
  items.add(new PactDailyMarket.Item(100,9,100,91)); // sale would permit arbitrage
  var cutoff=Instant.parse("2026-12-20T17:00:00Z");
  var before=cutoff.minusMillis(1);
  var q=PactDailyMarket.offers(items, before, 71L);
  if(PactDailyMarket.nextReset(before).compareTo(cutoff)!=0)throw new AssertionError("Midnight Vietnam");
  if(!PactDailyMarket.day(before).plusDays(1).equals(PactDailyMarket.day(cutoff)))throw new AssertionError("Correct timezone");
  int pin=q.get(4).item().id();
  if(PactDailyMarket.pinFirst(q,Set.of(pin)).get(0).item().id()!=pin)throw new AssertionError("Pinned deal order");
  Collections.reverse(items);
  if(!q.equals(PactDailyMarket.offers(items,before,71L)))throw new AssertionError("Restart changed list");
  if(q.stream().anyMatch(x->x.item().id()==100||PactDailyMarket.isCurrent(x,cutoff)))throw new AssertionError("Unsafe sale or stale quote");
  if(!PactDailyMarket.offers(items.subList(0,2),before,71L).isEmpty())throw new AssertionError("Too few eligible items");
  for(int i=0;i<365;i++){
   var offers=PactDailyMarket.offers(items,cutoff.plusSeconds(i*86400L),71L);
   if(offers.size()!=8||offers.stream().map(x->x.item().id()).distinct().count()!=8||offers.stream().map(x->x.item().group()).distinct().count()<4)throw new AssertionError("Missing variety/day "+i);
   for(var x:offers)if(x.discount()<10||x.discount()>30||x.price()<=x.item().resale()||x.price()>=x.item().price())throw new AssertionError(x);
  }
  System.out.println("DAILY MARKET PASS: 365 days, eight unique offers, four groups, midnight reset and no immediate resale profit");
 }
}

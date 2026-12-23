package vn.isekai;

import java.time.*;
import java.util.*;

/** Deterministic store rotation. Server-side purchase must still revalidate the chosen quote. */
final class PactDailyMarket {
 static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
 static final int SIZE=8,MIN_GROUPS=4,MIN_DISCOUNT=10,MAX_DISCOUNT=30;
 record Item(int id,int group,int price,int resale){
  Item {
   if(id<0||group<0||price<1||resale<0)throw new IllegalArgumentException("Catalog values");
  }
 }
 record Deal(LocalDate day,Item item,int discount,int price){}
 static LocalDate day(Instant now){return now.atZone(ZONE).toLocalDate();}
 static Instant nextReset(Instant now){return day(now).plusDays(1).atStartOfDay(ZONE).toInstant();}
 static boolean isCurrent(Deal deal,Instant now){return day(now).equals(deal.day());}
 static int discounted(int price,int percentage){return (int)((price*(100L-percentage)+99)/100);}
 static int highestSafeDiscount(Item item){
  for(int d=MAX_DISCOUNT;d>=MIN_DISCOUNT;d--){
   int price=discounted(item.price(),d);
   if(price>item.resale()&&price<item.price())return d;
  }
  return 0;
 }
 // Preserve the already chosen daily discount unless it violates the new
 // resale guard. No re-roll or price change for an otherwise safe offer.
 static Optional<Deal> guarded(Deal original,Item guarded){
  if(original==null||guarded==null||original.item().id()!=guarded.id()||
    original.item().group()!=guarded.group()||original.item().price()!=guarded.price())return Optional.empty();
  int max=highestSafeDiscount(guarded);
  if(max==0)return Optional.empty();
  int off=Math.min(original.discount(),max);
  return Optional.of(new Deal(original.day(),guarded,off,discounted(guarded.price(),off)));
 }
 static List<Deal> offers(Collection<Item> items,Instant now,long serverSelectionSeed){
  var byId=new TreeMap<Integer,Item>();
  for(Item item:items)if(byId.putIfAbsent(item.id(),item)!=null)throw new IllegalArgumentException("Duplicate catalog id "+item.id());
  var pool=new ArrayList<>(byId.values());
  pool.removeIf(item->highestSafeDiscount(item)==0);
  LocalDate date=day(now);
  var rng=new Random(serverSelectionSeed^Math.multiplyExact(date.toEpochDay(), 1_000_003L));
  Collections.shuffle(pool,rng);
  var picks=new ArrayList<Item>();
  var groups=new HashSet<Integer>();
  for(Item item:pool)if(groups.add(item.group())){
   picks.add(item);
   if(picks.size()==MIN_GROUPS)break;
  }
  if(pool.size()<SIZE||groups.size()<MIN_GROUPS)return List.of();
  for(Item item:pool){
   if(picks.size()==SIZE)break;
   if(!picks.contains(item))picks.add(item);
  }
  Collections.shuffle(picks,rng);
  return picks.stream().map(item->{
   int max=highestSafeDiscount(item);
   // Rounding up must still save at least one coin at the lowest price.
   int min=Math.max(MIN_DISCOUNT,1+99/item.price());
   int off=min+rng.nextInt(max-min+1);
   return new Deal(date,item,off,discounted(item.price(),off));
  }).toList();
 }
 static List<Deal> pinFirst(List<Deal> offers,Set<Integer> pins){
  return offers.stream().sorted(Comparator.comparing(x->!pins.contains(x.item().id()))).toList();
 }
}

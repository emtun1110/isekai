package vn.isekai;

import java.util.*;
import java.util.random.RandomGenerator;

/** Shared logical catalog for treasure pools. Native item construction/validation is
 * intentionally delegated to the authoritative Forge adapter. Armor IDs belong to
 * this catalog only; they must never be passed to legacy TowerKit as family IDs. */
final class TreasureRules {
 record Entry(int id,String type,String category) {
  Entry {
   if(id<1||id>36||type==null||type.isBlank()||category==null||category.isBlank())
    throw new IllegalArgumentException("Invalid treasure family");
  }
  boolean armor(){return id>=33;}
 }
 static final List<Entry> STANDARD=List.of(
  new Entry(1,"sword","weapon"),new Entry(2,"sword","weapon"),new Entry(3,"sword","weapon"),
  new Entry(4,"hammer","weapon"),new Entry(5,"spear","weapon"),new Entry(6,"scythe","weapon"),
  new Entry(7,"bow","weapon"),new Entry(8,"staff","weapon"),new Entry(9,"staff","weapon"),
  new Entry(10,"ring","accessory"),new Entry(11,"ring","accessory"),new Entry(12,"necklace","accessory"),
  new Entry(13,"necklace","accessory"),new Entry(14,"shield","shield"),new Entry(15,"wings","wings"),
  new Entry(16,"greatsword","weapon"),new Entry(17,"sword","weapon"),new Entry(18,"axe","weapon"),
  new Entry(19,"spear","weapon"),new Entry(20,"spear","weapon"),new Entry(21,"dual","weapon"),
  new Entry(22,"dual","weapon"),new Entry(23,"dual","weapon"),new Entry(24,"chakram","weapon"),
  new Entry(25,"bow","weapon"),new Entry(26,"bow","weapon"),new Entry(27,"bow","weapon"),
  new Entry(28,"sword","weapon"),new Entry(29,"sword","weapon"),new Entry(30,"staff","weapon"),
  new Entry(31,"staff","weapon"),new Entry(32,"crossbow","weapon"),new Entry(33,"helmet","armor"),
  new Entry(34,"chestplate","armor"),new Entry(35,"leggings","armor"),new Entry(36,"boots","armor"));
 static List<Entry> standard(){ return STANDARD; }
 /** Uniform across eligible item families, without replacement of type. Fails
  * before drawing when an exact non-overlapping reward count isn't possible. */
 static List<Entry> draw(List<Entry> pool,Set<String> excluded,int count,RandomGenerator random){
  Objects.requireNonNull(pool);Objects.requireNonNull(excluded);Objects.requireNonNull(random);
  if(pool.isEmpty()||pool.size()>STANDARD.size()||count<1||count>STANDARD.size())
   throw new IllegalArgumentException("Invalid treasure pool size");
  Set<Integer> ids=new HashSet<>();
  ArrayList<Entry> remaining=new ArrayList<>();
  for(Entry e:pool){
   if(e==null||!STANDARD.contains(e)||!ids.add(e.id()))throw new IllegalArgumentException("Invalid or repeated family");
   if(!excluded.contains(e.type()))remaining.add(e);
  }
  if(remaining.stream().map(Entry::type).distinct().count()<count)
   throw new IllegalArgumentException("Insufficient distinct eligible treasure types");
  var chosen=new ArrayList<Entry>(count);
  for(int ix=0;ix<count;ix++){
   Entry e=remaining.get(random.nextInt(remaining.size()));
   chosen.add(e);
   remaining.removeIf(other->other.type().equals(e.type()));
  }
  return List.copyOf(chosen);
 }
 static int grade(int[] weights,RandomGenerator random){
  Objects.requireNonNull(weights);Objects.requireNonNull(random);
  if(weights.length!=12)throw new IllegalArgumentException("12 grade weights required");
  long total=0;
  for(int w:weights){if(w<0)throw new IllegalArgumentException("Negative grade weight");total+=w;}
  if(total==0)throw new IllegalArgumentException("No eligible grade");
  long roll=random.nextLong(total);
  for(int ix=0;ix<weights.length;ix++){
   if(roll<weights[ix])return ix+1;
   roll-=weights[ix];
  }
  throw new AssertionError("Unreachable grade roll");
 }
}

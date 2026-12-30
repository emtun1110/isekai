package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * One server-global, seeded, append-only floor ledger.
 * Only exact checkpoints every 256 floors plus the high-water row are saved.
 * Replaying an old floor evaluates at most 255 deterministic, previously
 * committed rolls; it cannot reroll or grow storage.
 */
final class PactTowerProgressionData extends SavedData {
 static final String ID="isekai_tower_progression_051";
 static final int STRIDE=256,MAX_ADVANCE=100_000;
 private static final BigInteger STEP=BigInteger.valueOf(STRIDE),BUDGET=BigInteger.valueOf(MAX_ADVANCE);
 private final NavigableMap<BigInteger,PactTowerProgression.Stats> checkpoints=new TreeMap<>();
 private final Map<BigInteger,PactTowerProgression.Stats> cache=new LinkedHashMap<>(64,.75f,true){
  @Override protected boolean removeEldestEntry(Map.Entry<BigInteger,PactTowerProgression.Stats> row){return size()>64;}
 };
 private BigInteger through=BigInteger.ONE;
 private PactTowerProgression.Stats latest=PactTowerProgression.FIRST;
 final long seed;
 private boolean pendingPersist;
 PactTowerProgressionData(CompoundTag t){
  seed=t.m_128441_("seed")?t.m_128454_("seed"):new Random().nextLong();
  checkpoints.put(BigInteger.ONE,PactTowerProgression.FIRST);
  if(!t.m_128441_("seed"))mark();
  if(t.m_128451_("version")>=2)loadCompact(t);
  else{
   // Transitional full-row QA format: preserve its exact seed and longest
   // valid contiguous prefix, then save compactly without changing a roll.
   for(var tag:t.m_128437_("floors",10))if(tag instanceof CompoundTag n){
    var f=depth(n.m_128461_("floor"));var s=stats(n);
    if(f==null||!f.equals(through.add(BigInteger.ONE))||!consistent(latest,s,1))break;
    through=f;latest=s;if(f.mod(STEP).signum()==0)checkpoints.put(f,s);
   }
   if(through.compareTo(BigInteger.ONE)>0)mark();
  }
 }
 private void loadCompact(CompoundTag root){
  BigInteger expected=STEP;var prev=PactTowerProgression.FIRST;
  for(var tag:root.m_128437_("floors",10))if(tag instanceof CompoundTag n){
   var f=depth(n.m_128461_("floor"));var s=stats(n);
   int distance=through.equals(BigInteger.ONE)?STRIDE-1:STRIDE;
   // Reject invalid sparse rows instead of ever reconstructing huge gaps.
   if(f==null||!f.equals(expected)||!consistent(prev,s,distance))break;
   checkpoints.put(f,s);through=f;latest=prev=s;expected=f.add(STEP);
  }
  var saved=depth(root.m_128461_("through"));var s=stats(root.m_128469_("latest"));
  if(saved!=null&&saved.compareTo(through)>=0&&saved.compareTo(expected)<0
     &&consistent(latest,s,saved.subtract(through).intValueExact())){
   through=saved;latest=s;
  }else mark(); // retain validated checkpoints; deterministic seed rebuilds missing suffix.
 }
 private static BigInteger depth(String value){
  if(value.isEmpty()||value.length()>1234)return null; // same practical magnitude as durable room snapshots
  try{var n=new BigInteger(value);return n.signum()>0&&n.bitLength()<=4096?n:null;}catch(NumberFormatException e){return null;}
 }
 private static PactTowerProgression.Stats stats(CompoundTag n){
  return new PactTowerProgression.Stats(n.m_128454_("hp"),n.m_128454_("atk"),n.m_128451_("armor"),n.m_128451_("speed"),n.m_128451_("last"),n.m_128451_("streak"));
 }
 private static boolean consistent(PactTowerProgression.Stats old,PactTowerProgression.Stats next,int distance){
  if(distance==0)return old.equals(next);
  long min=PactTowerProgression.sat(old.hp(),distance),max=PactTowerProgression.sat(old.hp(),5L*distance);
  return next.hp()>=min&&next.hp()<=max&&next.attackQuarters()>=old.attackQuarters()
    &&next.attackQuarters()<=PactTowerProgression.sat(old.attackQuarters(),8L*((distance+9)/10))
    &&next.armorTenths()>=old.armorTenths()&&next.armorTenths()<=300
    &&next.speedTenths()>=old.speedTenths()&&next.speedTenths()<=500
    &&next.last()>=-1&&next.last()<=2&&next.streak()>=0&&next.streak()<=100;
 }
 private void mark(){pendingPersist=true;m_77762_();}
 static PactTowerProgressionData get(ServerLevel l){
  return l.m_7654_().m_129783_().m_8895_().m_164861_(PactTowerProgressionData::new,()->new PactTowerProgressionData(new CompoundTag()),ID);
 }
 /** Advance at most 100k exact rows per admission, never a guessed result. */
 static boolean prepare(ServerLevel l,BigInteger depth){
  var data=get(l);boolean ready=data.tryAt(depth)!=null;data.persist(l);return ready;
 }
 static PactTowerProgression.Stats floor(ServerLevel l,BigInteger depth){
  var data=get(l);
  if(!data.ready(depth))throw new IllegalStateException("Tower floor not yet prepared");
  var result=data.at(depth);data.persist(l);return result;
 }
 private void persist(ServerLevel l){
  // Commit the first reach before combat, and never save on replayed reads.
  if(pendingPersist){l.m_7654_().m_129783_().m_8895_().m_78151_();pendingPersist=false;}
 }
 boolean ready(BigInteger depth){return depth.signum()>0&&depth.compareTo(through)<=0;}
 BigInteger generatedThrough(){return through;}
 int checkpointCount(){return checkpoints.size();}
 static long mix(long value){value=(value^(value>>>30))*0xbf58476d1ce4e5b9L;value=(value^(value>>>27))*0x94d049bb133111ebL;return value^(value>>>31);}
 private PactTowerProgression.Stats roll(PactTowerProgression.Stats base,BigInteger floor){
  return PactTowerProgression.next(base,floor,new Random(mix(seed^mix(floor.longValue())^mix(floor.shiftRight(64).longValue()))));
 }
 PactTowerProgression.Stats tryAt(BigInteger requested){
  if(requested.signum()<=0||requested.bitLength()>4096)return null;
  if(ready(requested))return read(requested);
  BigInteger end=requested.min(through.add(BUDGET));
  for(var f=through.add(BigInteger.ONE);f.compareTo(end)<=0;f=f.add(BigInteger.ONE)){
   latest=roll(latest,f);
   if(f.mod(STEP).signum()==0)checkpoints.put(f,latest);
  }
  through=end;mark();
  return end.equals(requested)?latest:null;
 }
 PactTowerProgression.Stats at(BigInteger requested){
  var result=tryAt(requested);
  if(result==null)throw new IllegalStateException("Tower migration incomplete; through "+through);
  return result;
 }
 private PactTowerProgression.Stats read(BigInteger requested){
  if(requested.equals(through))return latest;
  var known=cache.get(requested);if(known!=null)return known;
  var prev=checkpoints.floorEntry(requested);var s=prev.getValue();
  // Contiguous checkpoint validation guarantees this hard upper bound.
  if(requested.subtract(prev.getKey()).compareTo(STEP)>=0)throw new IllegalStateException("Tower checkpoint gap");
  for(var f=prev.getKey().add(BigInteger.ONE);f.compareTo(requested)<=0;f=f.add(BigInteger.ONE))s=roll(s,f);
  cache.put(requested,s);return s;
 }
 private static CompoundTag saveStats(PactTowerProgression.Stats s){
  var n=new CompoundTag();n.m_128356_("hp",s.hp());n.m_128356_("atk",s.attackQuarters());
  n.m_128405_("armor",s.armorTenths());n.m_128405_("speed",s.speedTenths());n.m_128405_("last",s.last());n.m_128405_("streak",s.streak());return n;
 }
 @Override public CompoundTag m_7176_(CompoundTag root){
  root.m_128405_("version",2);root.m_128356_("seed",seed);root.m_128359_("through",through.toString());root.m_128365_("latest",saveStats(latest));var list=new ListTag();
  for(var row:checkpoints.tailMap(BigInteger.ONE,false).entrySet()){
   var n=saveStats(row.getValue());n.m_128359_("floor",row.getKey().toString());list.add(n);
  }
  root.m_128365_("floors",list);return root;
 }
}

package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** One append-only ledger for all parties, dimensions, retries and restarts. */
final class PactTowerProgressionData extends SavedData {
 static final String ID="isekai_tower_progression_051";
 final NavigableMap<BigInteger,PactTowerProgression.Stats> rows=new TreeMap<>();
 final long seed;
 private boolean pendingPersist;
 PactTowerProgressionData(CompoundTag t){
  seed=t.m_128441_("seed")?t.m_128454_("seed"):new Random().nextLong();
  rows.put(BigInteger.ONE,PactTowerProgression.FIRST);
  if(!t.m_128441_("seed")){pendingPersist=true;m_77762_();}
  for(var tag:t.m_128437_("floors",10))if(tag instanceof CompoundTag n){
   try{
    var depth=new BigInteger(n.m_128461_("floor"));
    var s=new PactTowerProgression.Stats(n.m_128454_("hp"),n.m_128454_("atk"),n.m_128451_("armor"),n.m_128451_("speed"),n.m_128451_("last"),n.m_128451_("streak"));
    if(depth.compareTo(BigInteger.ONE)>0&&s.hp()>0&&s.attackQuarters()>=4&&s.armorTenths()>=0&&s.armorTenths()<=300&&s.speedTenths()>=0&&s.speedTenths()<=500&&s.last()>=-1&&s.last()<=2&&s.streak()>=0&&s.streak()<=100)rows.putIfAbsent(depth,s);
   }catch(NumberFormatException ignored){}
  }
 }
 static PactTowerProgressionData get(ServerLevel l){
  return l.m_7654_().m_129783_().m_8895_().m_164861_(PactTowerProgressionData::new,()->new PactTowerProgressionData(new CompoundTag()),ID);
 }
 static PactTowerProgression.Stats floor(ServerLevel l,BigInteger depth){
  var data=get(l);var result=data.at(depth);
  // Commit the first roll before spawning a foe; later access never re-rolls.
  if(data.pendingPersist){l.m_7654_().m_129783_().m_8895_().m_78151_();data.pendingPersist=false;}
  return result;
 }
 static long mix(long value){value=(value^(value>>>30))*0xbf58476d1ce4e5b9L;value=(value^(value>>>27))*0x94d049bb133111ebL;return value^(value>>>31);}
 PactTowerProgression.Stats at(BigInteger depth){
  if(depth.signum()<=0)throw new IllegalArgumentException("floor "+depth);
  var existing=rows.get(depth);if(existing!=null)return existing;
  var prev=rows.floorEntry(depth);var s=prev.getValue();
  for(var f=prev.getKey().add(BigInteger.ONE);f.compareTo(depth)<=0;f=f.add(BigInteger.ONE)){
   s=PactTowerProgression.next(s,f,new Random(mix(seed^mix(f.longValue())^mix(f.shiftRight(64).longValue()))));
   rows.put(f,s);
  }
  pendingPersist=true;m_77762_();return s;
 }
 @Override public CompoundTag m_7176_(CompoundTag root){
  root.m_128356_("seed",seed);var list=new ListTag();
  for(var row:rows.tailMap(BigInteger.ONE,false).entrySet()){
   var n=new CompoundTag();var s=row.getValue();n.m_128359_("floor",row.getKey().toString());n.m_128356_("hp",s.hp());n.m_128356_("atk",s.attackQuarters());n.m_128405_("armor",s.armorTenths());n.m_128405_("speed",s.speedTenths());n.m_128405_("last",s.last());n.m_128405_("streak",s.streak());list.add(n);
  }
  root.m_128365_("floors",list);return root;
 }
}

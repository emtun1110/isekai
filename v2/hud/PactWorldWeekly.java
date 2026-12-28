package vn.isekai;

import java.time.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
/** One bounded Vietnam-calendar week; no interaction with pre-existing quest counters. */
final class PactWorldWeekly {
 static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
 final long week;final int[] goals;int fish,ore,paid;
 final Set<String> biomes=new HashSet<>(),collection=new HashSet<>();
 static long week(Instant time){return Math.floorDiv(time.atZone(ZONE).toLocalDate().toEpochDay()-4,7);}
 PactWorldWeekly(long now,CompoundTag n){
  long saved=n.m_128454_("week");week=Math.max(now,saved);goals=PactWorldRules.weekly(week);
  if(saved!=week)return;
  fish=Math.max(0,Math.min(goals[0],n.m_128451_("fish")));ore=Math.max(0,Math.min(goals[1],n.m_128451_("ore")));paid=n.m_128451_("paid")&31;
  load(biomes,n.m_128469_("biomes"),goals[2]);load(collection,n.m_128469_("collection"),goals[3]);
 }
 static boolean key(String k){return k!=null&&k.matches("[a-z0-9_.-]+:[a-z0-9_./-]{1,96}");}
 static void load(Set<String> into,CompoundTag n,int max){for(String k:n.m_128431_())if(key(k)&&into.size()<max)into.add(k);}
 static boolean add(Set<String> set,String k,int max){return key(k)&&set.size()<max&&set.add(k);}
 boolean fish(String key){if(!key(key))return false;boolean changed=fish<goals[0];if(changed)fish++;return add(collection,key,goals[3])||changed;}
 boolean ore(String key){if(!key(key))return false;boolean changed=ore<goals[1];if(changed)ore++;return add(collection,key,goals[3])||changed;}
 boolean biome(String key){return add(biomes,key,goals[2]);}
 int count(int n){return switch(n){case 0->fish;case 1->ore;case 2->biomes.size();case 3->collection.size();default->0;};}
 boolean complete(int n){return n>=0&&n<4&&count(n)>=goals[n];}
 boolean all(){for(int i=0;i<4;i++)if(!complete(i))return false;return true;}
 boolean claim(int n){if(n<0||n>4||(paid&(1<<n))!=0||!(n==4?all():complete(n)))return false;paid|=1<<n;return true;}
 CompoundTag tag(){
  var n=new CompoundTag();n.m_128356_("week",week);n.m_128405_("fish",fish);n.m_128405_("ore",ore);n.m_128405_("paid",paid);
  for(var e:List.of(Map.entry("biomes",biomes),Map.entry("collection",collection))){var b=new CompoundTag();for(String k:e.getValue())b.m_128379_(k,true);n.m_128365_(e.getKey(),b);}return n;
 }
}

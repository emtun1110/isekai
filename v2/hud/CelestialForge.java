package vn.isekai;

import java.util.*;
import net.minecraft.world.item.ItemStack;

/** Phase one: read-only catalogue. Keys are independent of display names and enum ordinals. */
public final class CelestialForge {
 public static final List<String> DESIGNS=List.of(
  "dawn","crescent","eclipse","comet","polar","nebula",
  "lotus","orchid","thorn","bamboo","willow","blossom",
  "tide","frost","ember","thunder","gale","obsidian",
  "phoenix","dragon","griffin","raven","serpent","stag");
 public static final List<String> TIERS=List.of("I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII");
 private static final Map<String,String> ITEMS=readItems();
 private static final Set<String> OTHER=Set.of("accessory","material","helmet","chest","legs",
   "boots","tool","utility","headwear","backpack","mount","wings","spellbook");
 public static final Set<String> GROUPS;
 static {
  var groups=new TreeSet<>(ITEMS.values());
  groups.removeAll(OTHER);
  GROUPS=Collections.unmodifiableSet(groups);
 }
 private static Map<String,String> readItems(){
  var result=new TreeMap<String,String>();
  try(var in=new java.io.BufferedReader(new java.io.InputStreamReader(
      Objects.requireNonNull(CelestialForge.class.getResourceAsStream("celestial.tsv")),
      java.nio.charset.StandardCharsets.UTF_8))){
   for(String line;(line=in.readLine())!=null;){
    var row=line.split("\t",-1);
    if(row.length!=3||row[1].isBlank()||result.put(row[0],row[1])!=null)
     throw new IllegalStateException(line);
   }
  }catch(java.io.IOException ex){throw new java.io.UncheckedIOException(ex);}
  return Map.copyOf(result);
 }
 public static String category(String id){return ITEMS.getOrDefault(id,"");}
 public record Key(String group,String design,int tier){
  public Key {
   if(!GROUPS.contains(group)||!DESIGNS.contains(design)||tier<1||tier>12)
    throw new IllegalArgumentException("Invalid Celestial Forge key");
  }
  public String id(){return group+"/"+design+"/"+tier;}
  public String roman(){return TIERS.get(tier-1);}
  public int stage(){return 1+(tier-1)/4;}
 }
 public static List<Key> catalog(){
  var keys=new ArrayList<Key>();
  for(var group:GROUPS)for(var design:DESIGNS)for(int g=1;g<=12;g++)
   keys.add(new Key(group,design,g));
  return List.copyOf(keys);
 }
 // Preview only. Never assign a seed to old items or change native stats and models.
 public static Optional<Key> preview(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41613_()!=1||PactGearIdentity.invalidTower(x)
     ||PactGearIdentity.specialArtifact(x))return Optional.empty();
  var id=PactGearIdentity.key(x);
  var group=category(id);
  if(!GROUPS.contains(group))return Optional.empty();
  int tier=Math.max(1,PactGearAffixes.grade(x));
  if(tier>12)return Optional.empty();
  long seed=PactGearAffixes.seed(x);
  int tower=PactGearIdentity.tower(x)>0?x.m_41783_().m_128451_("vtGear"):0;
  int index=Math.floorMod(Long.hashCode(seed)^(tower>0?tower:group.hashCode()),DESIGNS.size());
  return Optional.of(new Key(group,DESIGNS.get(index),tier));
 }
}

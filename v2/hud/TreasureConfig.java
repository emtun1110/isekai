package vn.isekai;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Bounded server-only earned chest definitions. No sell price, purchase or NBT fields. */
final class TreasureConfig {
 static final List<String> ROMAN=List.of("I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII");
 static final String DEFAULT=defaults();
 static String defaults(){
  StringBuilder s=new StringBuilder("# ISEKAI - Rương Báu Dị Giới. Chỉ thưởng, không mua bằng xu.\n");
  s.append("gift_v = V | pool=all | group=gift2026_v\n");
  for(String grade:ROMAN)s.append("grade_").append(grade.toLowerCase(Locale.ROOT)).append(" = ").append(grade).append(" | pool=all\n");
  s.append("monster = 6799890;2300000;700000;175000;24000;1000;100;10;0;0;0;0 | pool=all\nboss = 299968;320000;230000;100000;40000;9000;1000;25;5;2;0;0 | pool=all\nweekly = III | pool=all\nmonthly = IV | pool=all\nevent = III | pool=all\n");
  s.append("weapon_v = V | pool=weapon\narmor_v = V | pool=armor\naccessory_v = V | pool=accessory,shield,wings\nhelmet_v = V | pool=33\nchestplate_v = V | pool=34\nleggings_v = V | pool=35\nboots_v = V | pool=36\nshield_v = V | pool=shield\nwings_v = V | pool=wings\n");
  s.append("tower_elite = 0;0;0;0;0;0;998887;1000;100;10;2;1 | pool=all\n");
  s.append("mystery = 5000;2800;1400;580;175;40;4;1;0;0;0;0 | pool=all\n");
  return s.toString();
 }
 record Definition(String key,List<Integer> weights,List<TreasureRules.Entry> families,int options,String group) {
  Definition {
   if(!name(key)||weights.size()!=12||families.isEmpty()||options!=1||!group.isEmpty()&&!name(group))
    throw new IllegalArgumentException("Invalid chest definition");
   weights=List.copyOf(weights);families=List.copyOf(families);
   if(weights.stream().anyMatch(w->w<0)||weights.stream().noneMatch(w->w>0))throw new IllegalArgumentException("Grade weights");
   if(!group.isEmpty()&&options!=1)throw new IllegalArgumentException("Grouped chests must have one choice");
   for(int i=1;i<=12;i++)if(weights.get(i-1)>0&&valid(families,i).stream().map(TreasureRules.Entry::type).distinct().count()<options)
    throw new IllegalArgumentException("Pool exhausted at grade "+i);
  }
  int fixed(){int g=0;for(int i=0;i<12;i++)if(weights.get(i)>0){if(g!=0)return 0;g=i+1;}return g;}
  int[] array(){return weights.stream().mapToInt(Integer::intValue).toArray();}
  List<TreasureRules.Entry> pool(int grade){if(grade<1||grade>12||weights.get(grade-1)==0)throw new IllegalArgumentException("Grade outside pool");return valid(families,grade);}
 }
 // Current ISEKAI relic armor is native grade I-X only. Never label it XI/XII.
 static List<TreasureRules.Entry> valid(List<TreasureRules.Entry> source,int grade){
  return source.stream().filter(e->!e.armor()||grade<=10).toList();
 }
 static boolean name(String s){return s!=null&&s.matches("[a-z0-9_-]{1,48}");}
 static Map<String,Definition> parse(String text){
  if(text==null||text.length()>131072)throw new IllegalArgumentException("Config too large");
  Map<String,Definition> definitions=new LinkedHashMap<>();
  Map<String,Definition> groups=new HashMap<>();
  for(String raw:text.split("\\R")){
   String line=raw.strip();if(line.isEmpty()||line.startsWith("#"))continue;
   int eq=line.indexOf('=');if(eq<=0||definitions.size()>=256)throw new IllegalArgumentException("Invalid config line");
   String key=line.substring(0,eq).strip();if(!name(key)||definitions.containsKey(key))throw new IllegalArgumentException("Repeated or invalid key");
   String[] fields=line.substring(eq+1).strip().split("\\|",-1);
   String rawGrade=fields[0].strip();int grade=ROMAN.indexOf(rawGrade)+1;
   int[] w=new int[12];if(grade>0)w[grade-1]=1;
   else{
    String[] nums=rawGrade.split(";",-1);if(nums.length!=12)throw new IllegalArgumentException("12 weights required");
    for(int ix=0;ix<12;ix++){if(!nums[ix].matches("0|[1-9][0-9]{0,6}"))throw new IllegalArgumentException("Invalid weight");w[ix]=Integer.parseInt(nums[ix]);}
   }
   String pool="all",group="";int options=1;
   var fieldsSeen=new HashSet<String>();
   for(int ix=1;ix<fields.length;ix++){
    String s=fields[ix].strip();int p=s.indexOf('=');if(p<1)throw new IllegalArgumentException("Invalid field");
    String k=s.substring(0,p).strip(),v=s.substring(p+1).strip();
    if(!fieldsSeen.add(k))throw new IllegalArgumentException("Repeated field");
    switch(k){
     case "pool"->pool=v;
     case "options"->{if(!v.equals("1"))throw new IllegalArgumentException("Chỉ hỗ trợ quay ngẫu nhiên một món");options=1;}
     case "group"->{if(!name(v))throw new IllegalArgumentException("Invalid group");group=v;}
     default->throw new IllegalArgumentException("Unknown field: "+k);
    }
   }
   Set<Integer> selected=new LinkedHashSet<>();
   if(pool.equals("all"))for(var e:TreasureRules.standard())selected.add(e.id());
   else for(String spec:pool.split(",",-1)){
    spec=spec.strip();String id=spec;
    var matches=TreasureRules.standard().stream().filter(e->e.category().equals(id)||id.equals(Integer.toString(e.id()))).toList();
    if(matches.isEmpty())throw new IllegalArgumentException("Unknown family/category");
    for(var e:matches)if(!selected.add(e.id()))throw new IllegalArgumentException("Duplicate family");
   }
   var d=new Definition(key,Arrays.stream(w).boxed().toList(),TreasureRules.standard().stream().filter(e->selected.contains(e.id())).toList(),options,group);
   if(!group.isEmpty()){
    var prior=groups.putIfAbsent(group,d);
    if(prior!=null&&(!prior.weights().equals(d.weights())||!prior.families().equals(d.families())))
     throw new IllegalArgumentException("Inconsistent shared treasure group");
   }
   definitions.put(key,d);
  }
  if(definitions.isEmpty())throw new IllegalArgumentException("Empty config");
  return Collections.unmodifiableMap(definitions);
 }
 static final class Reload{
  private volatile Map<String,Definition> current=parse(DEFAULT);
  Map<String,Definition> current(){return current;}
  boolean reload(Path path)throws IOException{
   if(Files.size(path)>262144)return false;
   try{
    var parsed=new LinkedHashMap<>(parse(Files.readString(path)));var defaults=parse(DEFAULT);
    for(String key:List.of("monster","boss")){
     String old=key.equals("monster")?"monster=6800;2300;700;175;24;1;0;0;0;0;0;0|pool=all":"boss=3000;3200;2300;1000;400;90;10;0;0;0;0;0|pool=all";
     if(Objects.equals(parsed.get(key),parse(old).get(key)))parsed.put(key,defaults.get(key));
    }
    parsed.putIfAbsent("tower_elite",defaults.get("tower_elite"));
    current=Collections.unmodifiableMap(parsed);return true;
   }
   catch(IllegalArgumentException e){return false;}
  }
 }
}

package vn.isekai;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;

/** Equipment read model shared by the profile packet and its UI. No marketplace guesses. */
final class PactGearDetail {
 static final int FIELD=29, MAX_LINES=26, MAX_NAME=256, MAX_LINE=96, MAX_RECORD=1900;
 static final char RECORD='\u001e', FIELD_SEPARATOR='\t';
 static final String[] SLOTS={"Tay chính","Tay phụ","Chân","Quần","Ngực","Đầu"};
 static final Pattern COLORS=Pattern.compile("(?i)§[0-9a-fk-or]");
 static final Pattern CONTROLS=Pattern.compile("[\\p{Cntrl}§]");
 static final Pattern DURABILITY=Pattern.compile("([0-9]{1,10})/([0-9]{1,10})(?: \\([0-9]{1,3}%\\))?");
 static final String DURABILITY_PREFIX="Độ bền: ", ETERNAL="Vĩnh cửu", NO_WEAR="Không hao mòn";
 static int durabilityPercent(int remaining,int max){return max<=0?100:(int)(100L*Math.max(0,Math.min(max,remaining))/max);}
 static String durability(int max,int damage,boolean eternal){
  if(eternal)return ETERNAL;
  if(max<=0)return NO_WEAR;
  int remaining=(int)Math.max(0L,Math.min((long)max,(long)max-damage));
  return remaining+"/"+max+" ("+durabilityPercent(remaining,max)+"%)";
 }
 static int durabilityColor(String line){
  if(!line.startsWith(DURABILITY_PREFIX))return 0;
  String value=line.substring(DURABILITY_PREFIX.length());
  if(value.equals(ETERNAL)||value.equals(NO_WEAR))return 0xff79e2da;
  var match=DURABILITY.matcher(value);
  if(!match.matches())return 0;
  long rem=Long.parseLong(match.group(1)),max=Long.parseLong(match.group(2));
  if(max<=0)return 0;
  long pct=100L*Math.min(rem,max)/max;
  return pct<=20?0xffff655e:pct<=40?0xffffd387:0;
 }
 static boolean durabilityText(String text){return DURABILITY.matcher(text).matches()||text.equals(ETERNAL)||text.equals(NO_WEAR);}
 static final String DIVIDER=" • ";
 record Detail(int slot,String name,List<String> lines) {}
 static String clean(String value,int limit){
  var plain=CONTROLS.matcher(COLORS.matcher(value).replaceAll("")).replaceAll(" ").strip();
  if(plain.length()<=limit)return plain;
  int end=limit;
  if(Character.isHighSurrogate(plain.charAt(end-1)))end--;
  return plain.substring(0,end).stripTrailing()+"…";
 }
 static final String[] ROMAN={"—","I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII"};
 static String roman(int rank){return rank>=1&&rank<=12?ROMAN[rank]:rank==0?"—":Integer.toString(rank);}
 static int tier(String value){
  if(value.matches("1[0-2]|[1-9]"))return Integer.parseInt(value);
  for(int i=1;i<ROMAN.length;i++)if(ROMAN[i].equals(value))return i;
  return 0;
 }
 static String rarityText(String name,int rank,int maximum){return "Độ hiếm: "+name+" "+roman(rank)+" ("+roman(rank)+"/"+roman(maximum)+")";}
 static String legacyLore(String line,String menu){
  if(line.equals("N → Trang bị")||line.matches("(?i)(?:Alt[ ]*\\+[ ]*V|N(?:[ ]*→[ ]*Mây Đào)?)[ ]*/[ ]*Trang bị"))return menu+" → Trang bị";
  var m=Pattern.compile("^(.+?)[ ]*·[ ]*Bậc[ ]+(1[0-2]|[1-9])/(10|12)$").matcher(line);
  if(m.matches())return m.group(1).strip()+" · "+roman(tier(m.group(2)))+"/"+roman(tier(m.group(3)));
  return line;
 }
 // The historical workshop generator emits exactly 48 ik300 identities: 12 native types per tier.
 // Only an exact known material + exact generated line is normalized. Never alter stored NBT or custom text.
 static String workshopLore(String value,int id,String key){
  if(id<1||id>48||key==null)return value;
  int tier=(id-1)/12+1,kind=(id-1)%12;
  String[] types={"sword","axe","bow","crossbow","trident","shield","helmet","chestplate","leggings","boots","pickaxe","fishing_rod"};
  String material=switch(kind){case 2,3,4,5,11->types[kind];default->(tier==1?"iron":tier==4?"netherite":"diamond")+"_"+types[kind];};
  if(!key.equals("minecraft:"+material)||!value.equals("Xưởng sao • Bậc "+tier))return value;
  return "Xưởng sao • Bậc "+roman(tier);
 }
 static String legacyGearText(String value){
  // Called only at build-verified legacy gear display concatenations.
  var m=Pattern.compile("(?i)(bậc[ ]+)(1[0-2]|[1-9])(?![0-9])").matcher(value);
  if(value.startsWith("Thẻ bậc "))return m.replaceAll(v->java.util.regex.Matcher.quoteReplacement(v.group(1)+roman(tier(v.group(2)))));
  int from=-1,to=-1;String replacement="";
  while(m.find()){from=m.start(2);to=m.end(2);replacement=roman(tier(m.group(2)));}
  return from<0?value:value.substring(0,from)+replacement+value.substring(to);
 }
 static int rarity(Detail d){
  if(d==null)return 0;
  var pat=Pattern.compile("(?:B|\\()(1[0-2]|[1-9]|XII|XI|VIII|VII|VI|IV|IX|III|II|X|V|I)/(10|12|XII|X)");
  for(String line:d.lines()){var m=pat.matcher(line);if(m.find())return tier(m.group(1));}return 0;
 }

 static int slot(String row){
  for(int i=0;i<SLOTS.length;i++)if(row.startsWith(SLOTS[i]+DIVIDER))return i;
  return -1;
 }
 static String encode(int slot,String name,List<String> lines){
  if(slot<0||slot>=SLOTS.length)throw new IllegalArgumentException("Equipment slot");
  var out=new StringJoiner(String.valueOf(FIELD_SEPARATOR));
  out.add(Integer.toString(slot)).add(clean(name,MAX_NAME));
  int count=0;
  for(String text:lines){
   String line=clean(text,MAX_LINE);
   if(!line.isEmpty()){
    if(out.length()+line.length()+1>MAX_RECORD)break;
    out.add(line);if(++count==MAX_LINES)break;
   }
  }
  return out.toString();
 }
 static Detail detail(String[] profile,int selected){
  if(selected<0||selected>=SLOTS.length)return null;
  if(profile.length>FIELD&&profile[FIELD].length()<=12000){
   var packed=profile[FIELD].split(String.valueOf(RECORD),SLOTS.length+1);
   for(String row:packed){
    var fields=row.split(String.valueOf(FIELD_SEPARATOR),MAX_LINES+3);
    if(fields.length<2||fields.length>MAX_LINES+2||!fields[0].equals(Integer.toString(selected)))continue;
    var name=clean(fields[1],MAX_NAME);
    if(name.isBlank())continue;
    var lines=new ArrayList<String>();
    for(int i=2;i<fields.length;i++){String line=clean(fields[i],MAX_LINE);if(!line.isBlank())lines.add(line);}
    return new Detail(selected,name,List.copyOf(lines));
   }
  }
  if(profile.length<=10)return null;
  var rows=profile[10].split("[|]");
  for(int i=0;i<rows.length;i++){
   if(slot(rows[i])!=selected)continue;
   String name=rows[i].substring(SLOTS[selected].length()+DIVIDER.length());
   var lines=new ArrayList<String>();
   int at=name.lastIndexOf(" • Bền ");
   if(at>=0&&durabilityText(name.substring(at+" • Bền ".length()))){
    lines.add("Độ bền: "+name.substring(at+" • Bền ".length()));
    name=name.substring(0,at);
   }
   if(i+1<rows.length&&rows[i+1].startsWith("Gốc • "))lines.add("Gốc: "+rows[i+1].substring("Gốc • ".length()));
   return new Detail(selected,clean(name,MAX_NAME),List.copyOf(lines));
  }
  return null;
 }
 static List<String> wrap(String value,int pixels,ToIntFunction<String> measure){
  if(pixels<=0||value.isBlank())return List.of();
  var out=new ArrayList<String>();String tail=value.strip();
  while(!tail.isEmpty()){
   int length=tail.length();
   while(length>0&&measure.applyAsInt(tail.substring(0,length))>pixels)length=tail.offsetByCodePoints(length,-1);
   if(length==0)length=tail.offsetByCodePoints(0,1);
   else if(length<tail.length()){
    int space=tail.lastIndexOf(' ',length);
    if(space>0)length=space;
   }
   out.add(tail.substring(0,length));tail=tail.substring(length).stripLeading();
  }
  return out;
 }
}

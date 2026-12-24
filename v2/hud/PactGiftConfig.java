package vn.isekai;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.*;

/** Server-only configuration grammar; no commands or raw NBT accepted. */
final class PactGiftConfig {
 static final int MAX_ITEMS=4096,MAX_GROUPS=32;
 static final List<String> ROMAN=List.of("I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII");
 static final Pattern CURRENCY=Pattern.compile("([1-9][0-9]{0,8}) *(xu|vethuong|vecaocap)",Pattern.CASE_INSENSITIVE);
 static final Pattern ITEM=Pattern.compile("([1-9][0-9]{0,3}) +([a-z0-9_.-]+:[a-z0-9_./-]+)");
 static final Pattern TOWER=Pattern.compile("([1-9][0-9]{0,3}) +tower:([1-9][0-9]?)@([IVX]+)(?:/([1-9][0-9]?))?(?:\\+([0-9]{1,2}))?(?:#([1-3]):([1-3]))?");
 static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm",Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
 record Item(int count,String id,int family,int grade,int variant,int forge,int gem,int gemGrade){}
 record Reward(int coins,int ticket,int gold,List<List<Item>> items,int limit,Instant expiry,Set<String> recipients,boolean disabled){
  boolean allowed(String name,UUID id){return recipients.isEmpty()||recipients.contains(name.toLowerCase(Locale.ROOT))||recipients.contains(id.toString());}
 }
 static int num(String s){return s==null?0:Integer.parseInt(s);}
 static IllegalArgumentException bad(String field){return new IllegalArgumentException(field);}
 static Item item(String raw){
  String s=raw.strip();
  var t=TOWER.matcher(s);
  if(t.matches()){
   int n=num(t.group(1)),f=num(t.group(2)),g=ROMAN.indexOf(t.group(3))+1,v=num(t.group(4)),u=num(t.group(5));
   if(n>MAX_ITEMS||f>99||g==0||v>24||u>20)throw bad("trang bị");
   return new Item(n,"",f,g,v,u,num(t.group(6)),num(t.group(7)));
  }
  var m=ITEM.matcher(s);
  if(!m.matches()||m.group(2).startsWith("tower:")||num(m.group(1))>MAX_ITEMS)throw bad("ID vật phẩm");
  String id=m.group(2);int count=num(m.group(1));
  if(id.equals("isekai:treasure_chest")||id.startsWith("chest:")&&(!id.matches("chest:[a-z0-9_-]{1,48}")||count>16))throw bad("rương");
  return new Item(count,id,0,0,0,0,0,0);
 }
 static Reward parse(String raw){
  if(raw.length()>16384)throw bad("dòng quá dài");
  String[] fields=raw.split("\\|",-1);int limit=0;Instant expiry=null;Set<String> recipients=new HashSet<>(),keys=new HashSet<>();
  boolean disabled=false;
  for(int n=1;n<fields.length;n++){
   String s=fields[n].strip();int eq=s.indexOf('=');if(eq<=0)throw bad("tùy chọn");
   String key=s.substring(0,eq),val=s.substring(eq+1).strip();
   if(!keys.add(key))throw bad("trùng tùy chọn");
   switch(key){
    case "luot"->{if(!val.matches("[1-9][0-9]{0,8}"))throw bad(key);limit=num(val);}
    // Legacy used counter stays in the file for reference; this fixed v3 generation starts from zero.
    case "dadung"->{if(!val.matches("0|[1-9][0-9]{0,8}"))throw bad(key);}
    case "han"->{try{expiry=LocalDateTime.parse(val,DATE).atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();}catch(DateTimeException e){throw bad(key);}}
    case "nguoinhan"->{for(String v:val.split(";",-1)){String allow=v.strip().toLowerCase(Locale.ROOT);if(!allow.matches("[a-z0-9_]{1,16}")){try{if(!UUID.fromString(allow).toString().equals(allow))throw bad(key);}catch(IllegalArgumentException e){throw bad(key);}}if(!recipients.add(allow)||recipients.size()>100)throw bad(key);}}
    case "tat"->{if(!val.equals("0")&&!val.equals("1"))throw bad(key);disabled=val.equals("1");}
    default->throw bad("tùy chọn "+key);
   }
  }
  int[] currency=new int[3];var groups=new ArrayList<List<Item>>();int total=0;
  for(String part:fields[0].split(",",-1)){
   String s=part.strip();var c=CURRENCY.matcher(s);
   if(c.matches()){
    int i=switch(c.group(2).toLowerCase(Locale.ROOT)){case "xu"->0;case "vethuong"->1;default->2;};
    if(currency[i]!=0)throw bad("trùng tiền/vé");currency[i]=num(c.group(1));if(i!=0&&currency[i]>1000000)throw bad("vé quá lớn");continue;
   }
   List<Item> options=new ArrayList<>();
   if(s.startsWith("random(")&&s.endsWith(")")){
    String[] choices=s.substring(7,s.length()-1).split(";",-1);if(choices.length<2||choices.length>MAX_GROUPS)throw bad("random");
    for(String choice:choices)options.add(item(choice));
   }else options.add(item(s));
   if(options.size()!=1&&options.stream().anyMatch(i->i.id().startsWith("chest:")))throw bad("rương không nằm trong random");
   total+=options.stream().mapToInt(Item::count).max().orElseThrow();
   if(total>MAX_ITEMS||groups.size()>=MAX_GROUPS)throw bad("quá nhiều vật phẩm");
   groups.add(List.copyOf(options));
  }
  return new Reward(currency[0],currency[1],currency[2],List.copyOf(groups),limit,expiry,Set.copyOf(recipients),disabled);
 }
}

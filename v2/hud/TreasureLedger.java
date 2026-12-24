package vn.isekai;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.random.RandomGenerator;

/** Player-owned logical records. On the Forge adapter, mutate a detached copy of
 * the wallet and commit the ledger and mail together, never treat item NBT as authority. */
final class TreasureLedger {
 static final int MAX_ROWS=16384, MAX_ITEM=262144, MAX_BYTES=8388608;
 record Candidate(TreasureRules.Entry entry,int grade){}
 record Option(TreasureRules.Entry entry,int grade,byte[] payload) {
  Option{Objects.requireNonNull(entry);if(grade<1||grade>12||payload==null||payload.length==0||payload.length>MAX_ITEM)throw new IllegalArgumentException("Invalid reward");payload=payload.clone();}
  @Override public byte[] payload(){return payload.clone();}
  @Override public boolean equals(Object x){return x instanceof Option q&&entry.equals(q.entry)&&grade==q.grade&&Arrays.equals(payload,q.payload);}
  @Override public int hashCode(){return Objects.hash(entry,grade,Arrays.hashCode(payload));}
 }
 record View(UUID id,String source,TreasureConfig.Definition definition,List<Option> options,int claimed){}
 private static final class Row {
  final UUID id;final String source; final TreasureConfig.Definition definition;
  List<Option> options=List.of();int claimed=-1;
  Row(UUID id,String source,TreasureConfig.Definition d){this.id=id;this.source=source;definition=d;}
 }
 final UUID owner;
 private final LinkedHashMap<UUID,Row> rows=new LinkedHashMap<>();
 private final Map<String,UUID> sources=new HashMap<>();
 TreasureLedger(UUID owner){this.owner=Objects.requireNonNull(owner);}
 private static void validateSource(String source){if(source==null||!source.matches("[A-Za-z0-9_:./-]{1,240}"))throw new IllegalArgumentException("Invalid earned source");}
 int size(){return rows.size();}
 UUID issue(String source,TreasureConfig.Definition definition){
  validateSource(source);Objects.requireNonNull(definition);
  UUID prior=sources.get(source);if(prior!=null)return prior;
  if(rows.size()>=MAX_ROWS)throw new IllegalArgumentException("Treasure history limit");
  UUID id=UUID.nameUUIDFromBytes((owner+":"+source).getBytes(StandardCharsets.UTF_8));
  if(rows.containsKey(id))throw new IllegalArgumentException("Treasure identity collision");
  rows.put(id,new Row(id,source,definition));sources.put(source,id);return id;
 }
 /** Merge only new, unopened entitlement snapshots from an earned receipt. */
 void mergeIssued(TreasureLedger incoming){
  authorize(incoming.owner);
  int additions=0;
  for(Row r:incoming.rows.values()){
   if(r.claimed>=0||!r.options.isEmpty())throw new IllegalArgumentException("Not an issued snapshot");
   UUID prior=sources.get(r.source);
   if(prior==null){if(rows.containsKey(r.id))throw new IllegalArgumentException("Treasure identity collision");additions++;}
   else if(!require(prior).definition.equals(r.definition))throw new IllegalArgumentException("Conflicting receipt");
  }
  if(rows.size()+additions>MAX_ROWS)throw new IllegalArgumentException("Treasure history limit");
  for(Row r:incoming.rows.values())issue(r.source,r.definition);
 }
 private Row require(UUID id){Row r=rows.get(id);if(r==null)throw new IllegalArgumentException("Unknown chest");return r;}
 private void authorize(UUID who){if(!owner.equals(who))throw new IllegalArgumentException("Wrong owner");}
 List<Option> options(UUID id){return require(id).options;}
 View view(UUID id){Row r=require(id);return new View(r.id,r.source,r.definition,r.options,r.claimed);}
 List<View> visible(){return rows.values().stream().filter(r->r.claimed<0).map(r->view(r.id)).toList();}
 List<Option> reveal(UUID who,UUID id,RandomGenerator random,Function<Candidate,byte[]> materialize){
  authorize(who);var r=require(id);if(r.claimed>=0)throw new IllegalArgumentException("Already claimed");
  if(!r.options.isEmpty())return r.options;
  var group=r.definition.group();Set<String> excluded=new HashSet<>();
  if(!group.isEmpty())for(Row other:rows.values())if(other!=r&&group.equals(other.definition.group())&&!other.options.isEmpty())
   for(Option o:other.options)excluded.add(o.entry.type());
  int grade=TreasureRules.grade(r.definition.array(),random);
  List<TreasureRules.Entry> chosen=TreasureRules.draw(r.definition.pool(grade),excluded,r.definition.options(),random);
  var options=new ArrayList<Option>();
  for(var e:chosen)options.add(new Option(e,grade,materialize.apply(new Candidate(e,grade))));
  r.options=List.copyOf(options);return r.options;
 }
 Optional<Option> claim(UUID who,UUID id,int choice,boolean canDeliver){
  authorize(who);var r=require(id);if(r.claimed>=0)return Optional.empty();
  if(choice<0||choice>=r.options.size())throw new IllegalArgumentException("Invalid choice");
  if(!canDeliver)return Optional.empty();
  r.claimed=choice;
  // Keep the immutable selected payload for replay audit, and the type/grade
  // for group exclusions. Forge adapter may only commit with received item in mail.
  return Optional.of(r.options.get(choice));
 }
 byte[] encode()throws IOException{
  ByteArrayOutputStream raw=new ByteArrayOutputStream();
  try(var out=new DataOutputStream(raw)){
   out.writeInt(1);out.writeLong(owner.getMostSignificantBits());out.writeLong(owner.getLeastSignificantBits());out.writeInt(rows.size());
   for(Row r:rows.values()){
    out.writeUTF(r.source);var d=r.definition;
    out.writeUTF(d.key());for(int w:d.weights())out.writeInt(w);
    out.writeByte(d.families().size());for(var e:d.families())out.writeByte(e.id());
    out.writeByte(d.options());out.writeUTF(d.group());
    out.writeByte(r.options.size());out.writeByte(r.claimed);
    for(Option o:r.options){out.writeByte(o.entry.id());out.writeByte(o.grade);out.writeInt(o.payload.length);out.write(o.payload);}
    if(raw.size()>MAX_BYTES)throw new IOException("Treasure records too large");
   }
  }
  return raw.toByteArray();
 }
 static TreasureLedger decode(UUID expected,byte[] data)throws IOException {
  if(data==null||data.length==0)return new TreasureLedger(expected);
  if(data.length>MAX_BYTES)throw new IOException("Treasure records too large");
  try(var in=new DataInputStream(new ByteArrayInputStream(data))){
   if(in.readInt()!=1||!new UUID(in.readLong(),in.readLong()).equals(expected))throw new IOException("Treasure owner/schema mismatch");
   TreasureLedger l=new TreasureLedger(expected);int count=in.readInt();
   if(count<0||count>MAX_ROWS)throw new IOException("Invalid record count");
   for(int i=0;i<count;i++){
    String source=in.readUTF(),key=in.readUTF();var weights=new ArrayList<Integer>();
    for(int grade=0;grade<12;grade++)weights.add(in.readInt());
    int familyCount=in.readUnsignedByte();if(familyCount<1||familyCount>36)throw new IOException("Invalid family count");
    var families=new ArrayList<TreasureRules.Entry>();var seen=new HashSet<Integer>();
    for(int f=0;f<familyCount;f++){
     int family=in.readUnsignedByte();
     if(family<1||family>36||!seen.add(family))throw new IOException("Invalid family");
     families.add(TreasureRules.standard().get(family-1));
    }
    var def=new TreasureConfig.Definition(key,weights,families,in.readUnsignedByte(),in.readUTF());
    if(l.sources.containsKey(source))throw new IOException("Duplicate source");
    var r=l.require(l.issue(source,def));int n=in.readUnsignedByte(),claimed=in.readByte();
    if(n!=0&&n!=def.options()||claimed< -1||claimed>=n)throw new IOException("Invalid reveal state");
    var options=new ArrayList<Option>();var types=new HashSet<String>();
    for(int k=0;k<n;k++){
     int f=in.readUnsignedByte(),grade=in.readUnsignedByte(),len=in.readInt();
     if(f<1||f>36||len<1||len>MAX_ITEM||len>in.available())throw new IOException("Invalid reward");
     var e=TreasureRules.standard().get(f-1);
     if(!def.pool(grade).contains(e)||!types.add(e.type()))throw new IOException("Invalid selected family");
     options.add(new Option(e,grade,in.readNBytes(len)));
    }
    r.options=List.copyOf(options);r.claimed=claimed;
   }
   if(in.available()!=0)throw new IOException("Trailing treasure data");
   return l;
  }catch(IllegalArgumentException e){throw new IOException("Invalid treasure records",e);}
 }
}

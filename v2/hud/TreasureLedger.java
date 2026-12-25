package vn.isekai;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.random.RandomGenerator;

/** Player-owned logical records. On the Forge adapter, mutate a detached copy of
 * the wallet and commit the ledger and mail together, never treat item NBT as authority. */
final class TreasureLedger {
 static final int MAX_ROWS=16384, MAX_CLAIMED=350000, MAX_ITEM=262144, MAX_BYTES=8388608;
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
  List<Option> options=List.of();int claimed=-1;boolean legacyOverflow,recoveryGroup;
  Row(UUID id,String source,TreasureConfig.Definition d){this.id=id;this.source=source;definition=d;}
 }
 final UUID owner;
 private final LinkedHashMap<UUID,Row> rows=new LinkedHashMap<>();
 private final Map<String,UUID> sources=new HashMap<>();
 private record Receipt(String group,int family,int grade){}
 private final LinkedHashMap<UUID,Receipt> claimed=new LinkedHashMap<>();
 private final Map<String,Set<String>> claimedTypes=new HashMap<>();
 private void index(Receipt r){if(!r.group.isEmpty())claimedTypes.computeIfAbsent(r.group,k->new HashSet<>()).add(TreasureRules.standard().get(r.family-1).type());}
 TreasureLedger(UUID owner){this.owner=Objects.requireNonNull(owner);}
 private static void validateSource(String source){if(source==null||!source.matches("[A-Za-z0-9_:./-]{1,240}"))throw new IllegalArgumentException("Invalid earned source");}
 int size(){return rows.size()+claimed.size();}
 private UUID identity(String source){return UUID.nameUUIDFromBytes((owner+":"+source).getBytes(StandardCharsets.UTF_8));}
 private Set<String> used(String group){
  Set<String> used=new HashSet<>();if(group.isEmpty())return used;
  used.addAll(claimedTypes.getOrDefault(group,Set.of()));
  for(Row r:rows.values())if(!r.recoveryGroup&&group.equals(r.definition.group()))for(Option o:r.options)used.add(o.entry.type());
  return used;
 }
 private void capacity(TreasureConfig.Definition d){
  String group=d.group();if(group.isEmpty())return;
  var used=used(group);int reserved=1;
  for(Row r:rows.values())if(group.equals(r.definition.group())&&r.options.isEmpty()){
   if(!r.definition.weights().equals(d.weights())||!r.definition.families().equals(d.families()))throw new IllegalArgumentException("Use a new chest campaign group");
   reserved++;
  }
  for(int g=1;g<=12;g++)if(d.weights().get(g-1)>0&&d.pool(g).stream().filter(x->!used.contains(x.type())).map(TreasureRules.Entry::type).distinct().count()<reserved)throw new IllegalArgumentException("Nhóm rương đã hết loại trang bị; dùng nhóm chiến dịch mới");
 }
 UUID issue(String source,TreasureConfig.Definition definition){
  validateSource(source);Objects.requireNonNull(definition);
  UUID prior=sources.get(source);if(prior!=null)return prior;
  UUID id=identity(source);if(claimed.containsKey(id))return id;
  if(rows.size()>=MAX_ROWS||size()>=MAX_CLAIMED)throw new IllegalArgumentException("Treasure history limit");
  capacity(definition);
  if(rows.containsKey(id))throw new IllegalArgumentException("Treasure identity collision");
  rows.put(id,new Row(id,source,definition));sources.put(source,id);return id;
 }
 /** Merge only new, unopened entitlement snapshots from an earned receipt. */
 void mergeIssued(TreasureLedger incoming){
  authorize(incoming.owner);
  if(!incoming.claimed.isEmpty())throw new IllegalArgumentException("Not an issued snapshot");
  var added=new ArrayList<Row>();
  try{
   for(Row r:incoming.rows.values()){
    if(!r.options.isEmpty()||r.recoveryGroup)throw new IllegalArgumentException("Not an issued snapshot");
    UUID prior=sources.get(r.source);
    if(prior!=null){if(!require(prior).definition.equals(r.definition))throw new IllegalArgumentException("Conflicting receipt");continue;}
    if(claimed.containsKey(r.id))continue;
    if(r.legacyOverflow){if(rows.size()>=MAX_ROWS||size()>=MAX_CLAIMED)throw new IllegalArgumentException("Treasure history limit");var copy=new Row(r.id,r.source,r.definition);copy.legacyOverflow=true;rows.put(r.id,copy);sources.put(r.source,r.id);}else issue(r.source,r.definition);added.add(r);
   }
  }catch(IllegalArgumentException e){for(Row r:added){rows.remove(r.id);sources.remove(r.source);}throw e;}
 }
 private Row require(UUID id){Row r=rows.get(id);if(r==null)throw new IllegalArgumentException("Unknown chest");return r;}
 private void authorize(UUID who){if(!owner.equals(who))throw new IllegalArgumentException("Wrong owner");}
 List<Option> options(UUID id){return claimed.containsKey(id)?List.of():require(id).options;}
 View view(UUID id){if(claimed.containsKey(id))return new View(id,"",null,List.of(),0);Row r=require(id);return new View(r.id,r.source,r.definition,r.options,r.claimed);}
 List<View> visible(){return rows.values().stream().filter(r->r.claimed<0).map(r->view(r.id)).toList();}
 List<Option> reveal(UUID who,UUID id,RandomGenerator random,Function<Candidate,byte[]> materialize){
  authorize(who);if(claimed.containsKey(id))throw new IllegalArgumentException("Already claimed");var r=require(id);if(r.claimed>=0)throw new IllegalArgumentException("Already claimed");
  if(!r.options.isEmpty())return r.options;
  Set<String> excluded=used(r.definition.group());
  // Reserve all pending group receipts before issue. For historically over-issued
  // v1 rows only, recover an already-earned chest rather than destroy the gift.
  // Exclusions are relaxed only when no unused type exists at its rolled grade.
  int grade=TreasureRules.grade(r.definition.array(),random);
  var pool=r.definition.pool(grade);
  boolean recovered=false;
  if(r.legacyOverflow&&!r.definition.group().isEmpty()){
   // A v1 journal may contain an already-reserved gift absent when a new
   // v2 receipt was issued. Do not let legacy recovery steal reserved types.
   var strict=rows.values().stream().filter(x->!x.legacyOverflow&&x.options.isEmpty()&&r.definition.group().equals(x.definition.group())).toList();
   var used=excluded;var safe=pool.stream().filter(x->!used.contains(x.type())).filter(x->{
    for(Row pending:strict)for(int g=1;g<=12;g++)if(pending.definition.weights().get(g-1)>0&&
      pending.definition.pool(g).stream().filter(y->!used.contains(y.type())&&!y.type().equals(x.type())).map(TreasureRules.Entry::type).distinct().count()<strict.size())return false;
    return true;
   }).toList();
   if(safe.isEmpty()){recovered=true;excluded=Set.of();}
   else pool=safe;
  }
  List<TreasureRules.Entry> chosen=TreasureRules.draw(pool,excluded,r.definition.options(),random);
  var options=new ArrayList<Option>();
  for(var e:chosen)options.add(new Option(e,grade,materialize.apply(new Candidate(e,grade))));
  r.options=List.copyOf(options);r.recoveryGroup=recovered;return r.options;
 }
 Optional<Option> claim(UUID who,UUID id,int choice,boolean canDeliver){
  authorize(who);if(claimed.containsKey(id))return Optional.empty();var r=require(id);if(r.claimed>=0)return Optional.empty();
  if(choice<0||choice>=r.options.size())throw new IllegalArgumentException("Invalid choice");
  if(!canDeliver)return Optional.empty();
  Option selected=r.options.get(choice);
  var receipt=new Receipt(r.recoveryGroup?"":r.definition.group(),selected.entry.id(),selected.grade);claimed.put(id,receipt);index(receipt);
  rows.remove(id);sources.remove(r.source);
  return Optional.of(selected);
 }
 byte[] encode()throws IOException{
  ByteArrayOutputStream raw=new ByteArrayOutputStream();
  try(var out=new DataOutputStream(raw)){
   out.writeInt(2);out.writeLong(owner.getMostSignificantBits());out.writeLong(owner.getLeastSignificantBits());out.writeInt(claimed.size());
   for(var e:claimed.entrySet()){
    var id=e.getKey();var r=e.getValue();out.writeLong(id.getMostSignificantBits());out.writeLong(id.getLeastSignificantBits());out.writeUTF(r.group);out.writeByte(r.family);out.writeByte(r.grade);
    if(raw.size()>MAX_BYTES)throw new IOException("Treasure records too large");
   }
   out.writeInt(rows.size());
   for(Row r:rows.values()){
    out.writeUTF(r.source);var d=r.definition;
    out.writeUTF(d.key());for(int w:d.weights())out.writeInt(w);
    out.writeByte(d.families().size());for(var e:d.families())out.writeByte(e.id());
    out.writeByte(d.options());out.writeUTF(d.group());
    out.writeByte(r.options.size());out.writeByte(-1);out.writeBoolean(r.legacyOverflow);out.writeBoolean(r.recoveryGroup);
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
   int version=in.readInt();if((version!=1&&version!=2)||!new UUID(in.readLong(),in.readLong()).equals(expected))throw new IOException("Treasure owner/schema mismatch");
   TreasureLedger l=new TreasureLedger(expected);
   if(version==2){int receipts=in.readInt();if(receipts<0||receipts>MAX_CLAIMED)throw new IOException("Invalid receipt count");
    for(int i=0;i<receipts;i++){var id=new UUID(in.readLong(),in.readLong());String group=in.readUTF();int f=in.readUnsignedByte(),g=in.readUnsignedByte();
     if(!group.isEmpty()&&!TreasureConfig.name(group)||f<1||f>36||g<1||g>12||g>10&&f>=33)throw new IOException("Invalid receipt");
     var receipt=new Receipt(group,f,g);if(l.claimed.putIfAbsent(id,receipt)!=null)throw new IOException("Duplicate receipt");l.index(receipt);
    }
   }
   int count=in.readInt();
   if(count<0||count>MAX_ROWS||count+l.claimed.size()>MAX_CLAIMED)throw new IOException("Invalid record count");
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
    validateSource(source);UUID id=l.identity(source);
    if(l.claimed.containsKey(id)||l.rows.containsKey(id))throw new IOException("Duplicate chest identity");
    var r=new Row(id,source,def);l.rows.put(id,r);l.sources.put(source,id);
    int n=in.readUnsignedByte(),claimed=in.readByte();r.legacyOverflow=version==1||in.readBoolean();r.recoveryGroup=version==2&&in.readBoolean();
    if(r.recoveryGroup&&(!r.legacyOverflow||def.group().isEmpty()||n==0))throw new IOException("Invalid legacy recovery flag");
    if(version==2&&claimed>=0)throw new IOException("Invalid compact receipt");
    if(n!=0&&n!=def.options()||claimed< -1||claimed>=n)throw new IOException("Invalid reveal state");
    var options=new ArrayList<Option>();var types=new HashSet<String>();
    for(int k=0;k<n;k++){
     int f=in.readUnsignedByte(),grade=in.readUnsignedByte(),len=in.readInt();
     if(f<1||f>36||len<1||len>MAX_ITEM||len>in.available())throw new IOException("Invalid reward");
     var e=TreasureRules.standard().get(f-1);
     if(!def.pool(grade).contains(e)||!types.add(e.type()))throw new IOException("Invalid selected family");
     options.add(new Option(e,grade,in.readNBytes(len)));
    }
    r.options=List.copyOf(options);if(claimed>=0)l.claim(expected,id,claimed,true);
   }
   if(in.available()!=0)throw new IOException("Trailing treasure data");
   return l;
  }catch(IllegalArgumentException e){throw new IOException("Invalid treasure records",e);}
 }
}

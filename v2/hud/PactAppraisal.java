package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PacketDistributor;

final class PactAppraisal {
 private static final int LIMIT=12, TTL=400;
 private static final Map<ServerPlayer,Quote> quotes=new WeakHashMap<>();
 record Row(int slot,int qty,ItemStack ref,ItemStack saved,int coins,int gem,int grade,boolean divine){}
 record Quote(int token,long expiry,List<Row> rows,int coins,int resource,int resourceSlot,String resourceKey,boolean divine,boolean warned){}
 private static int nonce;
 static int nextToken(){return nonce=nonce==Integer.MAX_VALUE?1:nonce+1;}
 static long now(ServerPlayer p){return p.m_20194_().m_129783_().m_46467_();}
 static int rank(ItemStack s){
  var tag=s.m_41783_();if(tag==null)return 0;
  int tower=PactGearIdentity.tower(s);
  return Math.max(tower,s.m_41720_() instanceof ArmorItem?Relics.tier(s):0);
 }
 static boolean earned(ItemStack s){
  var tag=s.m_41783_();
  if(tag==null)return false;
  return PactAppraisalMath.earnedOrigin(PactGearIdentity.tower(s)>0,tag.m_128461_("vtFloor"),
    s.m_41720_() instanceof ArmorItem&&Relics.tier(s)>0,tag.m_128461_("ikOrigin"));
 }
 static boolean requiresSpecialConfirmation(ItemStack s){return rank(s)>=5||PactGearIdentity.paidArtifact(s);}
 static String id(ItemStack s){return String.valueOf(ForgeRegistries.ITEMS.getKey(s.m_41720_()));}
 static boolean eligible(ServerPlayer p,int slot,ItemStack s){return reason(p,slot,s).isEmpty();}
 static String reason(ServerPlayer p,int slot,ItemStack s){
  if(slot<0||slot>=36)return "Đang trang bị";
  if(s.m_41619_())return "Ô trống";
  if(TreasureToken.is(s))return "Rương Báu chỉ nhận thưởng • không được bán";
  if(slot==p.m_150109_().f_35977_||s==p.m_21205_()||s==p.m_21206_())return "Đang cầm trên tay";
  if(PactGearIdentity.chapterArtifact(s))return "Kiếm chương thưởng một lần • không được bán";
  if(Pact.locked(s))return "Món đã khóa";
  if(PactGearIdentity.invalidTower(s))return PactGearIdentity.oldRunic(s)?"Đồ Vọng Tinh cần khôi phục trước khi bán":"Dữ liệu Vọng Tinh không khớp; giữ lại kiểm tra";
  if(s.m_41613_()>64)return "Số lượng vượt giới hạn";
  String key=id(s).toLowerCase(Locale.ROOT);
  if(key.matches(".*(?:quest|soulbound|bound_key|portal_key|creative|debug|command_block|barrier|structure_block|knowledge_book).*"))return "Vật phẩm không giao dịch";
  if(key.matches(".*(?:backpack|shulker_box|bundle|storage_box|portable_chest).*"))return "Vật phẩm chứa đồ cần giữ lại";
  var tag=s.m_41783_();
  return tag==null||tag.m_128431_().stream().map(k->k.toLowerCase(Locale.ROOT)).noneMatch(k->k.contains("quest")||k.contains("soulbound")||k.equals("bound")||k.contains("blockentitytag")||k.equals("items")||k.contains("inventory"))?"":"Nhiệm vụ hoặc dữ liệu đặc biệt";
 }
 private static int enchant(ItemStack s){
  return EnchantmentHelper.m_44831_(s).values().stream().mapToInt(n->Math.max(0,Math.min(20,n))).sum();
 }
 static String details(ItemStack s){
  int rank=rank(s),upgrade=PactAwake.tier(s)+Economy.plus(s),max=s.m_41776_();
  String state="bền "+(max>0?Math.max(0,max-s.m_41773_())+"/"+max:"—")+" • nâng +"+upgrade+" • phù phép "+enchant(s);
  // saleValue() seeds previously unassessed gear; even a rejected quote must
  // not change a unique chapter award just to render an unavailable value.
  if(TreasureToken.is(s))return "Rương Báu • không định giá";
  if(PactGearIdentity.chapterArtifact(s))return "Thưởng chương một lần • "+state+" • không định giá";
  return (PactGearIdentity.paidArtifact(s)?"Trang bị Mua Sao đặc biệt • ":"")+(rank>0?PactGearDetail.roman(rank)+" • ":"Thường • ")+state+" • phẩm "+PactGearAffixes.saleValue(s)+(rank>=6&&rank<=10?(earned(s)?" • thưởng tháp/quà":" • giới hạn mua lại"):"")+(CelestialForge.GROUPS.contains(CelestialForge.category(id(s)))?" • ngoại hình không tính giá":"");
 }
 static int price(ItemStack s,int n){
  return n<1||n>64||PactGearIdentity.chapterArtifact(s)?0:(int)((long)unitCents(s,false)*n/100);
 }
 // Fresh shop items have no rank, enchantment, upgrade or saved affix.
 // Compute a conservative ceiling across any fresh gear affix seed without
 // calling ensure()/saleValue() or mutating inventory during daily rotation.
 static int freshUnitCeiling(String key){
  var item=new ItemStack(Economy.item(key));
  return item.m_41619_()?0:unitCents(item,true);
 }
 private static int unitCents(ItemStack s,boolean fresh){
  if(TreasureToken.is(s))return 0;
  String id=id(s);int rarity=rank(s),max=s.m_41776_();
  int material=switch(id){
   case "minecraft:diamond"->28;case "minecraft:netherite_scrap"->90;case "minecraft:netherite_ingot"->300;
   case "minecraft:emerald"->10;case "minecraft:gold_ingot"->6;case "minecraft:iron_ingot"->4;
   case "minecraft:amethyst_shard","minecraft:coal","minecraft:quartz"->2;default->0;
  };
  int cap=max>0||material>0?1000000:s.m_41720_() instanceof BlockItem?25:65;
  for(int i=0;i<PactStore.goods.length;i++){
   var g=PactStore.goods[i];if(id.equals("minecraft:"+g.key())){
    int q=g.cap()>0?1:64;cap=Math.min(cap,PactStore.total(i,q)*75/(q*g.qty()));
   }
  }
  for(var row:Catalog.ALL)if(id.equals(row.key()))cap=Math.min(cap,row.price()*(row.id()<36?60:63)/row.count());
  for(var row:Economy.STORE)if(id.equals(row.key()))cap=Math.min(cap,row.price()*60/row.qty());
  int hp=max==0||!s.m_41763_()?100:(int)Math.max(0,100L*(max-s.m_41773_())/max);
  int base=material>0?material:max>0?18:s.m_41720_() instanceof BlockItem?3:5;
  boolean gear=PactGearAffixes.family(s)>0;
  int affix=fresh?(gear?Math.min(70,PactGearCatalog.count(PactGearAffixes.grade(s))*5+30):0):PactGearAffixes.saleValue(s)+PactAwake.tier(s)*3+Economy.plus(s)*2+PactAwake.value(s,"V");
  int ench=fresh?0:enchant(s);
  // Keep market purchases and unknown legacy provenance below their lowest
  // legitimate purchase, while scarce earned high-rank loot receives a fair
  // higher value. Both old and modern appraisal paths use this calculation.
  if(rarity>0)cap=PactAppraisalMath.rarityCap(rarity,rarity<=10?Bazaar.PRICE[rarity-1]:0,earned(s));
  String seedKey=gear?id+"#"+PactGearAffixes.seed(s):id;
  int original=PactAppraisalMath.unitCents(seedKey,base,rarity,affix,ench,hp,cap,fresh&&gear);
  if(rarity>0||fresh)return original;
  // Free randomized gear affixes are part of the acquisition value, not a
  // paid upgrade. Preserve only the existing incremental appraisal premium
  // of actual forging and enchantment investments.
  int unmodifiedAffix=PactGearAffixes.saleValue(s)+PactAwake.value(s,"V");
  int unmodified=PactAppraisalMath.unitCents(seedKey,base,0,unmodifiedAffix,0,hp,cap,false);
  int premium=max>0?Math.max(0,original-unmodified):0;
  return Math.min(original,PactConversionCap.cap(id,unmodified)+premium);
 }
 private static String clean(String s){return s.replace('\n',' ').replace('\r',' ').replace('\t',' ');}
 private static void send(ServerPlayer p,String message){
  if(p.f_8906_==null||PactWire.channel==null)return;
  var b=new StringBuilder("~Q").append(clean(message));
  var q=quotes.get(p);
  b.append('\n').append(q==null?"0\t0\t0\t0\t-":q.token+"\t"+q.coins+"\t"+q.resource+"\t"+(q.divine?(q.warned?2:1):0)+"\t"+q.resourceKey);
  if(q!=null)for(var r:q.rows)b.append('\n').append("q\t").append(r.slot).append('\t').append(r.qty);
  if(q!=null)for(var r:q.rows)if(r.gem>0)b.append('\n').append("g\t").append(PactAwake.GEM[r.gem]).append(" ").append(r.grade);
  for(int i=0;i<p.m_150109_().m_6643_();i++){
   var item=p.m_150109_().m_8020_(i);if(item.m_41619_())continue;
   int value=price(item,item.m_41613_());String why=reason(p,i,item);
   if(why.isEmpty()&&value<=0)why="Chưa đủ giá trị 1 xu";
   b.append('\n').append(i).append('\t').append(item.m_41613_()).append('\t').append(clean(item.m_41786_().getString()).codePoints().limit(64).collect(StringBuilder::new,StringBuilder::appendCodePoint,StringBuilder::append)).append('\t').append(value).append('\t').append(details(item)).append('\t').append(rank(item)).append('\t').append(PactGearAffixes.family(item)>0?1:0).append('\t').append(why.isEmpty()?"-":why);
  }
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book(b.toString()));
 }
 static int action(ServerPlayer p,String raw){
  String[] f=raw.trim().split(" +");
  if(f.length>1&&PactAppraisalShop.modern(f[1])){quotes.remove(p);return PactAppraisalShop.action(p,f);}
  if(Star.deals.containsKey(Star.id(p))){PactAppraisalShop.close(p);quotes.remove(p);send(p,"Hãy kết thúc giao dịch đang mở trước.");return 0;}
  PactAppraisalShop.close(p);
  if(f.length==1){quotes.remove(p);send(p,"Chọn tối đa 12 ô; ô cầm tay, khóa và nhiệm vụ không được bán.");return 1;}
  if(f[1].equals("quote")&&f.length>=3&&f.length<=LIMIT+2){
   quotes.remove(p);var rows=new ArrayList<Row>();var seen=new HashSet<Integer>();int coins=0,place=-1;boolean divine=false;
   for(int i=2;i<f.length;i++){
    if(!f[i].matches("[0-9]{1,2}:[0-9]{1,2}"))return reject(p);
    String[] pair=f[i].split(":");int slot=Integer.parseInt(pair[0]),n=Integer.parseInt(pair[1]);
    if(slot>=36||n<1||!seen.add(slot))return reject(p);
    var s=p.m_150109_().m_8020_(slot);
    if(!eligible(p,slot,s)||n>s.m_41613_())return reject(p);
    int value=price(s,n);if(value<=0)return reject(p);
    int gem=PactAwake.value(s,"G"),grade=PactAwake.value(s,"Q");
    if(gem!=0&&(gem>3||grade<1||grade>3||s.m_41613_()!=1))return reject(p);
    boolean rare=requiresSpecialConfirmation(s);
    if(n==s.m_41613_()&&place<0)place=slot;
    coins+=value;divine|=rare;rows.add(new Row(slot,n,s,s.m_41777_(),value,gem,grade,rare));
   }
   // Optional in-kind settlement based on selected class; V+ only currency.
   boolean gear=rows.stream().allMatch(r->PactGearAffixes.family(r.saved)>0),magic=gear&&rows.stream().allMatch(r->{int family=PactGearAffixes.family(r.saved);return PactGearVisualProfile.staff(family)||family>=21&&family<=24;});
   String resourceKey=magic?"minecraft:amethyst_shard":gear?"minecraft:iron_ingot":"minecraft:coal";
   int resource=!divine&&place>=0&&coins>=20?Math.min(16,coins/20):0;
   int token=nextToken();
   quotes.put(p,new Quote(token,now(p)+TTL,List.copyOf(rows),coins,resource,place,resourceKey,divine,false));
   send(p,"Kiểm tra tổng tiền và ngọc hoàn trả. Báo giá giữ 20 giây.");return 1;
  }
  if(f.length==4&&f[1].equals("accept")&&f[2].matches("[0-9]{1,10}")&&f[3].matches("[01]")){
   var q=quotes.get(p);
   if(q==null||now(p)>=q.expiry)return reject(p);
   if(!f[2].equals(Integer.toString(q.token))){send(p,"Xác nhận cũ đã bị bỏ qua.");return 0;}
   quotes.remove(p);
   boolean exchange=f[3].equals("1");if(exchange&&q.resource==0)return reject(p);
   var inv=p.m_150109_();var gems=new HashMap<String,Integer>();
   for(var r:q.rows){
    var s=inv.m_8020_(r.slot);
    if(s!=r.ref||!ItemStack.m_41728_(s,r.saved)||!eligible(p,r.slot,s)||r.coins!=price(s,r.qty))return reject(p);
    if(r.gem>0)gems.merge(PactAwake.key(r.gem,r.grade),1,Integer::sum);
   }
   for(var g:gems.entrySet())if(Pact.n(p,g.getKey())>Integer.MAX_VALUE-g.getValue())return reject(p);
   if(q.divine&&!q.warned){
    quotes.put(p,new Quote(nextToken(),q.expiry,q.rows,q.coins,q.resource,q.resourceSlot,q.resourceKey,true,true));
    send(p,"Có Thần khí V+ hoặc trang bị Mua Sao đặc biệt. Bấm xác nhận lần nữa nếu thật sự muốn bán.");return 1;
   }
   if(!PactActionReceipt.available(p,PactActionReceipt.APPRAISAL)){send(p,PactActionReceipt.WAIT);return 0;}
   int credited=q.coins-(exchange?q.resource*20:0);
   var names=new StringJoiner(" • ","Đã bán "+q.rows.stream().mapToInt(Row::qty).sum()+" món • +"+Math.max(0,credited)+" xu • ","");
   for(var r:q.rows)names.add(PactGearDetail.clean(r.saved.m_41786_().getString(),64)+" ×"+r.qty);
   if(exchange)names.add("đổi "+q.resource+" vật liệu "+q.resourceKey);
   var receipt=new PactActionReceipt.Entry(PactStoreReceipt.token(),0,q.rows.stream().mapToInt(Row::qty).sum(),Math.max(0,credited),
    System.currentTimeMillis(),PactActionReceipt.Stage.COMMITTED,PactGearDetail.clean(names.toString(),1800));
   for(var r:q.rows)r.ref.m_41774_(r.qty);
   if(exchange)inv.m_6836_(q.resourceSlot,new ItemStack(Economy.item(q.resourceKey),q.resource));
   for(var g:gems.entrySet())Pact.inc(p,g.getKey(),g.getValue());
   if(credited>0)Realm.credit(p,credited);
   inv.m_6596_();
   PactActionReceipt.put(p,PactActionReceipt.APPRAISAL,receipt);
   boolean saved=PactActionReceipt.settle(p,PactActionReceipt.APPRAISAL,receipt);
   send(p,saved?"Đã bán. Xu và ngọc đã trả; không thể xác nhận lại.":PactActionReceipt.WAIT);return saved?1:0;
  }
  return reject(p);
 }
 private static int reject(ServerPlayer p){quotes.remove(p);send(p,"Báo giá hết hạn, đồ đã đổi hoặc số lượng không hợp lệ.");return 0;}
}

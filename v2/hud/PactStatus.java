package vn.isekai;
import java.util.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.network.PacketDistributor;
import static vn.isekai.Pact.*;

final class PactStatus {
 static final Map<UUID,String> last=new HashMap<>();
 record View(int tab,int expires){}
 static final Map<UUID,View> views=new HashMap<>();
 static void watch(ServerPlayer p,int tab){views.put(p.m_20148_(),new View(tab,Star.sec+9));}
 static boolean watching(ServerPlayer p){
  View v=views.get(p.m_20148_());return v!=null&&Star.sec<=v.expires();
 }
 static final Map<Boolean,List<Mob>> scans=new HashMap<>();
 static int scanTick=-1;
 static int score(ServerPlayer p,String who,String key){
  var board=p.m_20194_().m_129896_();
  var obj=board.m_83477_("i2"+key);
  return obj==null||!board.m_83461_(who,obj)?0:board.m_83471_(who,obj).m_83400_();
 }
 static int personal(ServerPlayer p,String key){return score(p,name(p),key);}
 static String combat(ServerPlayer p){
  boolean maze=p.m_19880_().contains("i2den");
  if(!maze&&!p.m_19880_().contains("i2party"))return "";
  int time=score(p,maze?"#den":"#world",maze?"remain":"limit");
  if(time<=0)return "";
  int room=score(p,"#den","room");
  if(scanTick!=Star.sec){scans.clear();scanTick=Star.sec;}
  if(maze&&score(p,"#den","pause")>0)return "Trại • "+score(p,"#den","pause")+"s • Chọn phúc lợi\n-1";
  if(!p.m_284548_().m_46472_().m_135782_().toString().equals(maze?"i2:maze":"i2:van_may"))return "";
  var foes=scans.computeIfAbsent(maze,k->p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(maze?50:100),
     m->m.m_6084_()&&m.m_19880_().contains(maze?"i2foe":"i2boss")));
  String title=maze?"Hầm "+room+"/5 • "+foes.size()+" quái":"Tháp • Tầng cá nhân "+personal(p,"floor");
  int pct=-1;
  if(!foes.isEmpty()){
   var boss=Collections.max(foes,Comparator.comparingDouble(Mob::m_21233_));
   pct=Math.round(100*boss.m_21223_()/Math.max(1,boss.m_21233_()));
   title+=" • "+pct+"%";
   if(boss.m_19880_().contains("stellar"))title=boss.m_7755_().getString()+" • "+title;
  }
  if(!maze){
   int stage=score(p,"#world","stage");
   if(stage>=4&&time<=65&&time>=60)title="Sắp tăng tốc • "+title;
   if(stage==5&&time<=35&&time>=30)title="Sắp hồi máu • "+title;
  }
  return (time<=15?"⚠ ":"")+time+"s • "+title+"\n"+pct;
 }
 static String mana(ServerPlayer p){
  if(PactJobCombat.shadow(p))return n(p,"mana")+"/"+PactJobCombat.manaCap(p);
  if(!net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks"))return n(p,"mana")+"";
  var data=MagicData.getPlayerMagicData(p);
  if(data==null)return "—";
  int now=(int)Math.max(0,data.getMana());
  var attr=AttributeRegistry.MAX_MANA.get();
  var capacity=p.m_21204_().m_22146_(attr);
  return capacity==null?Integer.toString(now):now+"/"+(int)capacity.m_22135_();
 }
 static final EquipmentSlot[] EQUIPPED={EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,
    EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD};
 static String attributeName(String key){
  return switch(key){
   case "attribute.name.generic.armor"->"Giáp";
   case "attribute.name.generic.armor_toughness"->"Độ cứng giáp";
   case "attribute.name.generic.attack_damage"->"Sát thương";
   case "attribute.name.generic.attack_speed"->"Tốc đánh";
   case "attribute.name.generic.knockback_resistance"->"Kháng đẩy lùi";
   case "attribute.name.generic.attack_knockback"->"Lực đẩy lùi";
   case "attribute.name.generic.max_health"->"Máu tối đa";
   case "attribute.name.generic.movement_speed"->"Tốc di chuyển";
   default->Component.m_237115_(key).getString();
  };
 }
 static String gearDetails(int slot,ItemStack item,String recipe){
  var out=new LinkedHashSet<String>();
  out.add(PactGearDurability.line(item));
  var tag=item.m_41783_();
  int tier=Relics.tier(item), tower=PactGearIdentity.tower(item);
  if(PactGearIdentity.invalidTower(item))out.add(PactGearIdentity.recoveryNotice(item));
  else if(PactGearAffixes.family(item)>0){PactGearAffixes.ensure(item);out.addAll(PactGearAffixes.details(item));}
  else if(tier>0)out.add(PactGearDetail.rarityText(Rarity.NAME[tier-1],tier,10));
  else if(tower>=1&&tower<=10)out.add(PactGearDetail.rarityText(Rarity.NAME[tower-1],tower,10));
  else out.add("Độ hiếm Minecraft: "+switch(item.m_41791_().name()){
   case "COMMON"->"Thường";case "UNCOMMON"->"Không phổ biến";case "RARE"->"Hiếm";case "EPIC"->"Sử thi";
   default->item.m_41791_().name();
  });
  var stats=new TreeSet<String>();
  for(var entry:item.m_41638_(EQUIPPED[slot]).entries()){
   var modifier=entry.getValue();double amount=modifier.m_22218_();
   boolean percent=modifier.m_22217_()!=AttributeModifier.Operation.ADDITION;
   if(entry.getKey().m_22087_().equals("attribute.name.generic.knockback_resistance"))percent=true;
   double normalized=percent?amount*100:amount;
   if(!Double.isFinite(normalized)||normalized==0)continue;
   String number=java.math.BigDecimal.valueOf(normalized)
     .setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.',',');
   stats.add(attributeName(entry.getKey().m_22087_())+": "+(amount>0?"+":"")+number+(percent?"%":""));
  }
  if(tier>0)out.add("Khi mặc trong tháp: "+Rarity.EFFECT[tier-1]+" • "+Rarity.desc(tier));
  if(tower>=1&&tower<=12&&tag!=null&&TowerKit.valid(tag.m_128451_("vtGear"),tower)&&TowerKit.ITEMS[tag.m_128451_("vtGear")].group()>3)
   out.add("Trong tháp: "+TowerKit.stat(TowerKit.ITEMS[tag.m_128451_("vtGear")].group(),tower));
  out.addAll(stats);
  if(!recipe.isBlank())out.add("Gốc: "+recipe);
  if(PactAwake.tier(item)>0||PactAwake.value(item,"A")>0||PactAwake.value(item,"O")>0)
   out.add("Cường hóa: "+PactAwake.describe(item));
  var enchants=new TreeSet<String>();
  for(var e:EnchantmentHelper.m_44831_(item).entrySet())enchants.add("Phù phép: "+e.getKey().m_44700_(e.getValue()).getString());
  out.addAll(enchants);
  if(tag!=null){
   var lore=tag.m_128469_("display").m_128437_("Lore",8);
   for(int i=0;i<Math.min(12,lore.size());i++){
    String json=lore.m_128778_(i);
    if(json.length()>2048)continue;
    try{var line=Component.Serializer.m_130701_(json);if(line!=null){String display=PactGearDetail.workshopLore(line.getString(),tag.m_128451_("ik300"),PactGearIdentity.key(item));out.add(tier>0||tower>0||PactGearIdentity.invalidTower(item)?PactGearDetail.legacyLore(display,"N"):display);}}
    catch(com.google.gson.JsonParseException ignored){/* malformed custom lore is not a game stat */}
   }
  }
  return PactGearDetail.encode(slot,item.m_41786_().getString(),new ArrayList<>(out));
 }
 static String summary(ServerPlayer p){
  String grade=profileRank(p);
  String who="Hạng "+grade+" • "+profileRole(p)+" Lv"+lv(p)+" • HP "+Math.round(p.m_21223_())+"/"+Math.round(p.m_21233_())+
     " • MP "+mana(p)+" • XP "+p.f_36078_+" • SP "+PactJobCombat.spare(p);
  String money=personal(p,"coin")+" Tinh sa • "+Star.get(p,"star")+" ★ • "+Isekai.book(p).coin()+" xu • Thư "+(personal(p,"pending")+personal(p,"mail"));
  String market="Giá "+score(p,"#world","bid")+" • "+score(p,"#world","auction")+"s • Mảnh "+personal(p,"shard")+" • Tầng "+Journey.fmt(Isekai.book(p).depth());
  if(!PactAttendance.title(p).isEmpty())who+=" • "+PactAttendance.title(p);
  var effects=new StringJoiner(" • ");
  for(var effect:p.m_21220_())if(effects.length()<120)effects.add(effect.m_19544_().m_19482_().getString()+" "+(effect.m_19557_()+1));
  String battle=combat(p);
  int tab=watching(p)?views.get(p.m_20148_()).tab():-1;
  int bid=score(p,"#world","bid");
  String quote=score(p,"#world","auction")>0?score(p,"#world","lot")+" "+(bid+5):"";
  StringJoiner gear=new StringJoiner("|");
  var gearDetail=new StringJoiner(String.valueOf(PactGearDetail.RECORD));
  String luck="";
  if(tab==29){
   var bag=Shop14.bag(p);
   luck="Vé thường "+Realm.get(bag,"ticket")+
    "|Vé cao "+Realm.get(bag,"gold")+
    "|Gỗ "+Realm.get(bag,"wood")+" • Bạc "+Realm.get(bag,"silver")+" • Sao "+Realm.get(bag,"star")+
    "|Mốc "+Realm.get(bag,"total")%30+"/30 • 5 / 10 / 20 / 30";
  }
  if(tab==8||tab==16){
   var worn=new ArrayList<net.minecraft.world.item.ItemStack>();
   worn.add(p.m_21205_());worn.add(p.m_21206_());p.m_6168_().forEach(worn::add);
   String[] slots=PactGearDetail.SLOTS;
   for(int i=0;i<Math.min(slots.length,worn.size());i++){
   var item=worn.get(i);
   if(item.m_41619_())continue;
   String text=PactGearDetail.clean(item.m_41786_().getString(),80).replace('|',' ');
   gear.add(slots[i]+" • "+text+" • Bền "+PactGearDurability.value(item));
   String baseStats="";
   if(item.m_41783_()!=null){
    int id=item.m_41783_().m_128451_("ik300");
    var recipe=PactIndex.recipes.get("trigger i2 set "+(200+id));
    if(recipe!=null){baseStats=recipe.stats();gear.add("Gốc • "+baseStats);}
   }
   gearDetail.add(gearDetails(i,item,baseStats));
   }
  }
  return "!"+who+"\n"+money+"\n"+market+"\n"+effects+"\n"+(battle.isEmpty()?"\n-1":battle)+
    "\n"+quote+"\n"+PactNova.status(p)+"\n"+(tab==21?PactMarket.mailbox(p):"")+"\n"+
    (tab==22?PactMarket.history(p):"")+"\n"+gear+"\n"+personal(p,"coin")+"\n"+personal(p,"level")+"\n"+p.m_19879_()+"\n"+luck+"\n"+grade+"\n"+p.m_36324_().m_38702_()+"\n"+p.m_21230_()+"\n"+(tab==36||tab==37?PactAwake.pages(p):"\n")+"\n"+(tab==16?PactKit.compare(p):"")+"\n"+(tab==36||tab==16?PactAwake.offer(p)+"\n"+PactAwake.token(p):"\n")+"\n"+PactAttendance.profile(p)+"\n"+PactOrbit.profile(p)+"\n"+PactStore.limitWire(p)+"\n"+(tab==8?PactSecretCatalog.wire(p):"")+"\n"+(tab==20||tab==16||tab==3||tab==11||tab==13?PactSaga.info(p):"")+(tab==13?"|"+Pact.d(p).m_128461_("gemLast012")+"|"+PactSaga.listings(p):"")+"\n"+(tab==20?PactAwake.towerRoomSummary(p):"")+"\n"+gearDetail+(tab==20?"\n"+PactTowerView.wire(PactTowerView.server(p)):"");
 }
 static void send(ServerPlayer p,boolean force){
  if(PactWire.channel==null||p.f_8906_==null)return;
  String value=summary(p);
  if(!force&&value.equals(last.get(p.m_20148_())))return;
  last.put(p.m_20148_(),value);
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book(value));
 }
}

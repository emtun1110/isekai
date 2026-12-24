package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.registries.ForgeRegistries;
/** Validated original Tower identity, safe native material changes and explicit old-item recovery. */
public final class PactGearIdentity {
 /** Chapter swords are one-time awards; tag + commissioned native item is the identity,
  * independent of current holder or custom name. Do not grant a rarity from it. */
 public static boolean chapterArtifact(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41783_()==null)return false;
  int floor=x.m_41783_().m_128451_("skyBlade020");
  return floor>=500&&floor<=2500&&floor%100==0&&key(x).equals("minecraft:netherite_sword");
 }
 /** Paid Star.buy items can stack when their exact data matches, so do not require count=1. */
 public static boolean paidArtifact(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41783_()==null)return false;
  int id=x.m_41783_().m_128451_("awakeGear");
  if(id<1||id>Star.bases.length)return false;
  String actual=key(x),upgraded=paidNetherite(id);
  return actual.equals("minecraft:"+Star.bases[id-1])||!upgraded.isEmpty()&&actual.equals(upgraded);
 }
 // The only old native material transforms that preserve a valid paid
 // identity: diamond sword/axe -> their exact netherite counterpart.
 static String paidNetherite(int id){return switch(id){case 1->"minecraft:netherite_sword";case 2->"minecraft:netherite_axe";default->"";};}
 public static boolean smithingSpecialResult(ItemStack base,ItemStack out){
  return !specialArtifact(base)||!out.m_41619_()&&specialArtifact(out)&&Objects.equals(base.m_41783_(),out.m_41783_());
 }
 public static boolean specialArtifact(ItemStack x){return chapterArtifact(x)||paidArtifact(x)||TreasureToken.is(x);}
 static int raw(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41613_()!=1||x.m_41783_()==null)return 0;
  var t=x.m_41783_();int id=t.m_128451_("vtGear"),g=t.m_128451_("vtGrade");return TowerKit.valid(id,g)?g:0;
 }
 static String key(ItemStack x){var id=ForgeRegistries.ITEMS.getKey(x.m_41720_());return id==null?"":id.toString();}
 static String expected(ItemStack x,int g){return TowerKit.key(x.m_41783_().m_128451_("vtGear"),g).toString();}
 static String netherite(ItemStack x){
  int g=raw(x);if(g<3||x.m_41783_().m_128461_("vtFloor").isBlank())return "";String base=expected(x,g),prefix=g<=5?"simplyswords:diamond_":"simplyswords:netherite_";
  if(!base.startsWith(prefix))return "";String result="simplyswords:netherite_"+base.substring(prefix.length());
  return result.equals(expected(x,6))?result:"";
 }
 static int tower(ItemStack x){int g=raw(x);if(g==0)return 0;String actual=key(x);return actual.equals(expected(x,g))||g>=3&&g<=5&&!netherite(x).isEmpty()&&actual.equals(netherite(x))?g:0;}
 // Legacy TowerKit, Dawn, storage, album and equipment score share exactly this identity.
 static int tier(ItemStack x,int lo,int hi){int g=tower(x);if(g==0)return 0;int group=TowerKit.ITEMS[x.m_41783_().m_128451_("vtGear")].group();
  return group<lo||group>hi||group==7&&x.m_41773_()>=x.m_41776_()-1?0:g;}
 static boolean invalidTower(ItemStack x){return raw(x)>0&&tower(x)==0;}
 static boolean oldRunic(ItemStack x){String n=netherite(x);return !n.isEmpty()&&key(x).equals(n.replace("simplyswords:netherite_","simplyswords:runic_"));}
 static String recoveryNotice(ItemStack x){return oldRunic(x)?"Đồ Vọng Tinh cũ: tạm dừng dòng phụ Vọng Tinh; /khue khoiphucdo để khôi phục.":"Dữ liệu Vọng Tinh không khớp; giữ lại kiểm tra.";}
 public static boolean smithingAllowed(ItemStack base,ItemStack out){
  if(specialArtifact(base)){
   if(out.m_41619_())return false;
   String from=key(base),to=key(out);
   if(from.equals(to))return true;
   if(!paidArtifact(base))return false;
   int id=base.m_41783_().m_128451_("awakeGear");
   String upgraded=paidNetherite(id);
   return !upgraded.isEmpty()&&from.equals("minecraft:"+Star.bases[id-1])&&to.equals(upgraded);
  }
  if(raw(base)==0)return true;
  if(tower(base)==0||out.m_41619_())return false;
  String from=key(base),to=key(out),n=netherite(base);int g=tower(base);
  return from.equals(to)||g>=3&&g<=5&&!n.isEmpty()&&from.equals(expected(base,g))&&n.equals(to);
 }
 static boolean socketed(ItemStack x){return PactAwake.value(x,"G")>0||PactAwake.value(x,"O")>0||Dawn.holes(x)>0||PactHarbor.stat(x,"gem")>0;}
 static int upgrade(ItemStack x){return Math.max(PactAwake.tier(x),Math.max(Economy.plus(x),PactHarbor.stat(x,"rank")));}
 static boolean modified(ItemStack x){return upgrade(x)>0||PactAwake.value(x,"A")>0||PactAwake.value(x,"F")>0||socketed(x)||Dawn.read(x,"Awake")>0||Dawn.read(x,"Roll")>0||Dawn.read(x,"Seal")>0||PactHarbor.stat(x,"roll")>0||PactHarbor.stat(x,"gem")>0||PactNebula.tier(x)>0;}
 public static boolean protectRepair(ItemStack x){return !x.m_41619_()&&(specialArtifact(x)||raw(x)>0||x.m_41720_() instanceof ArmorItem&&Relics.tier(x)>0||Pact.locked(x)||modified(x));}
 // Preserve the old Dawn rule and explicitly protect modern upgrade/socket state as well.
 static int salvageUpgrade(ItemStack x){
  // Dawn's own socket dismantle is explicit; preserve that legacy mechanic.
  // Independent paid garden forging, socketing and awakening must nevertheless
  // be respected across workshops rather than read as an unmodified item.
  return Math.max(upgrade(x),specialArtifact(x)||PactAwake.value(x,"G")>0||PactAwake.value(x,"O")>0||PactHarbor.stat(x,"gem")>0||PactNebula.tier(x)>0?1:0);
 }
 static boolean harborProtected(ItemStack x,int limit){return specialArtifact(x)||Math.max(raw(x),Relics.tier(x))>=5||invalidTower(x)||socketed(x)||Dawn.read(x,"Awake")>0||PactNebula.tier(x)>0||upgrade(x)>limit;}
 /** Only old vanilla-compatible runic outputs can be restored; never trust a different family/suffix. */
 static ItemStack recovery(ItemStack x){
  if(!oldRunic(x))return ItemStack.f_41583_;
  var out=new ItemStack(Economy.item(netherite(x)));if(out.m_41619_())return ItemStack.f_41583_;
  out.m_41751_(x.m_41783_().m_6426_());
  // Native Immolation reads these root tags even on a regular SwordItem. Retain
  // their exact data in a non-active archive only after explicit recovery.
  var tag=out.m_41784_();var archived=new net.minecraft.nbt.CompoundTag();
  for(String k:new String[]{"runic_power","nether_power"})if(tag.m_128441_(k)){archived.m_128365_(k,tag.m_128423_(k).m_6426_());tag.m_128473_(k);}
  if(!archived.m_128431_().isEmpty()){
   String archive="ikRecoveredRunic0315";
   if(tag.m_128441_(archive))archived.m_128365_("previous",tag.m_128423_(archive).m_6426_());
   tag.m_128365_(archive,archived);
  }
  if(out.m_41763_()&&out.m_41773_()>=out.m_41776_())out.m_41721_(out.m_41776_()-1);
  return tower(out)==raw(x)?out:ItemStack.f_41583_;
 }
 record Quote(ItemStack ref,ItemStack copy,int token,long expires){}
 static final Map<ServerPlayer,Quote> recoveryQuotes=new WeakHashMap<>();
 static int action(ServerPlayer p,String raw){
  if(!Pact.idle(p)||!Star.free(p)||p.f_36096_!=p.f_36095_||Star.deals.containsKey(Star.id(p)))return fail(p,"Thoát trận/giao dịch trước khi khôi phục.");
  var x=p.m_21205_();if(Pact.locked(x))return fail(p,"Mở khóa món trước khi khôi phục.");var out=recovery(x);
  if(out.m_41619_())return fail(p,"Chỉ khôi phục vũ khí Vọng Tinh cũ đã biến thành Runic đúng họ.");
  if(raw.equals("khoiphucdo")){
   int token=ThreadLocalRandom.current().nextInt(1,Integer.MAX_VALUE);recoveryQuotes.put(p,new Quote(x,x.m_41777_(),token,System.nanoTime()+30_000_000_000L));
   Isekai.say(p,"Khôi phục "+PactGearDetail.roman(tower(out))+" về đúng vũ khí Netherite; giữ tên, dòng phụ, cấp rèn, ngọc, phù phép, dữ liệu. Hiệu ứng Runic riêng ngừng hoạt động (lưu dữ liệu); không hoàn vật liệu.");
   Isekai.say(p,"Xác nhận trong 30s: /khue khoiphucdo "+token);return 1;
  }
  if(!raw.matches("khoiphucdo [0-9]{1,10}"))return 0;
  var q=recoveryQuotes.get(p);if(q==null||System.nanoTime()>q.expires||q.ref!=x||!ItemStack.m_41728_(x,q.copy)||!raw.equals("khoiphucdo "+q.token))return fail(p,"Xác nhận hết hạn hoặc đồ đã đổi. Món chưa bị thay đổi.");
  recoveryQuotes.remove(p);p.m_8061_(EquipmentSlot.MAINHAND,out);p.m_150109_().m_6596_();Isekai.say(p,"Đã khôi phục "+PactGearDetail.roman(tower(out))+" • giữ dữ liệu trang bị.");return 1;
 }
 static int fail(ServerPlayer p,String text){Isekai.say(p,text);return 0;}
}

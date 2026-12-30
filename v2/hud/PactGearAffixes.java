package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import vn.isekai.PactGearCatalog.Stat;
@Mod.EventBusSubscriber(modid="isekai")
public final class PactGearAffixes{
 static final String SEED="ikGearSeed37",LINES="ikGearLines37";
 static int tower(ItemStack x){return PactGearIdentity.tower(x);}
 static String id(ItemStack x){var k=ForgeRegistries.ITEMS.getKey(x.m_41720_());return k==null?"":k.toString();}
 static int family(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41613_()!=1)return 0;
  if(tower(x)>0){
   int f=x.m_41783_().m_128451_("vtGear");
   if(f<=9)return f;
   if(f>=16&&f<=32)return f+10;
   return switch(f){case 10->21;case 11->22;case 12->23;case 13->24;case 14->12;case 15->25;default->0;};
  }
  // An incompatible historical Tower transform is quarantined until explicit
  // recovery. Never activate its saved high-tier rolls as an ordinary weapon
  // or auto-appraise untouched legacy metadata at the wrong tier.
  if(PactGearIdentity.invalidTower(x))return 0;
  var item=x.m_41720_();
  if(item instanceof ArmorItem a){
   int base=switch(a.m_40402_()){case HEAD->13;case CHEST->14;case LEGS->15;case FEET->16;default->0;};
   return base>0&&x.m_41783_()!=null&&x.m_41783_().m_128451_("ikGearArmor313")==base+30&&Relics.tier(x)>=5?base+30:base;
  }
  if(item instanceof ShieldItem)return 12;
  if(item instanceof BowItem||item instanceof CrossbowItem)return 18;
  String k=id(x);
  if(k.contains("simplyswords:")){
   if(k.endsWith("_longsword"))return 1;if(k.endsWith("_katana"))return 2;if(k.endsWith("_rapier"))return 3;if(k.endsWith("_greathammer"))return 4;
   if(k.endsWith("_spear"))return 5;if(k.endsWith("_scythe"))return 6;
   if(k.endsWith("_claymore"))return 26;if(k.endsWith("_cutlass"))return 27;if(k.endsWith("_greataxe"))return 28;
   if(k.endsWith("_halberd"))return 29;if(k.endsWith("_glaive"))return 30;if(k.endsWith("_warglaive"))return 31;
   if(k.endsWith("_twinblade"))return 32;if(k.endsWith("_sai"))return 33;if(k.endsWith("_chakram"))return 34;
  }
  if(k.startsWith("irons_spellbooks:")&&(k.contains("staff")||Set.of("staff","wand").contains(CelestialForge.category(k))))return 19;
  if(CelestialForge.category(k).equals("chakram")&&!PactGearIdentity.specialArtifact(x))return 34;
  if(k.startsWith("irons_spellbooks:")&&(k.contains("ring")||k.contains("amulet")||k.contains("necklace")))return 17;
  if(item instanceof SwordItem)return 10;
  if(item instanceof AxeItem||k.contains("hammer")||k.contains("greatsword"))return 11;
  if(item instanceof DiggerItem||item instanceof TridentItem)return 20;
  if(item instanceof ElytraItem)return 25;
  if(CuriosApi.getCurio(x).isPresent())return 17;
  // Other equipped mod weapons with an actual attack modifier, not arbitrary items.
  if(x.m_41776_()>0&&!x.m_41638_(EquipmentSlot.MAINHAND).get(Attributes.f_22281_).isEmpty())return 10;
  return 0;
 }
 static int grade(ItemStack x){
  if(family(x)==0)return 0;int t=tower(x);if(t>0)return t;
  if(x.m_41720_() instanceof ArmorItem){int r=Relics.tier(x);if(r>=1&&r<=10)return r;}
  return 1;
 }
 static boolean ensure(ItemStack x){
  if(family(x)==0)return false;
  var tag=x.m_41784_();
  if(tag.m_128441_(SEED)&&tag.m_128441_(LINES))return false;
  if(!tag.m_128441_(SEED)){
   tag.m_128356_(SEED,ThreadLocalRandom.current().nextLong());
   int oldFamily=family(x);
   if(tag.m_128451_("ikGearNew313")==1&&oldFamily>=13&&oldFamily<=16&&grade(x)>=5&&(tag.m_128454_(SEED)&1L)==0){
    tag.m_128405_("ikGearArmor313",oldFamily+30);
    x.m_41714_(coloredName(PactGearCatalog.family(oldFamily+30).name(),grade(x)));
   }
  }
  var rolled=PactGearCatalog.roll(family(x),grade(x),tag.m_128454_(SEED));int[] saved=new int[rolled.size()*2];
  for(int i=0;i<rolled.size();i++){saved[i*2]=rolled.get(i).stat().ordinal();saved[i*2+1]=rolled.get(i).value();}
  tag.m_128385_(LINES,saved);
  int grade=grade(x);if(grade>=5)colorName(x,grade);
  if(tower(x)>0&&TowerKit.ITEMS[tag.m_128451_("vtGear")].group()<=3){
   var display=tag.m_128469_("display");var lore=display.m_128437_("Lore",8);
   for(int i=lore.size()-1;i>=0;i--)if(lore.m_128778_(i).contains("Trong tháp"))lore.remove(i);
  }
  return true;
 }
 static net.minecraft.network.chat.Component coloredName(String name,int grade){
  var root=new com.google.gson.JsonArray();int index=0;
  for(int offset=0;offset<name.length();){
   int cp=name.codePointAt(offset);offset+=Character.charCount(cp);var part=new com.google.gson.JsonObject();
   part.addProperty("text",new String(Character.toChars(cp)));part.addProperty("color",String.format(Locale.ROOT,"#%06x",PactGearCatalog.nameColor(grade,index++)));
   part.addProperty("italic",false);root.add(part);
  }
  if(root.size()==0)return net.minecraft.network.chat.Component.m_237113_(name);
  return net.minecraft.network.chat.Component.Serializer.m_130701_(root.toString());
 }
 static void colorName(ItemStack x,int grade){x.m_41714_(coloredName(x.m_41786_().getString(),grade));}
 static long seed(ItemStack x){var t=x.m_41783_();return t==null?0:t.m_128454_(SEED);}
 static List<PactGearCatalog.Line> lines(ItemStack x){
  var tag=x.m_41783_();if(tag==null||!tag.m_128441_(SEED))return List.of();
  if(!tag.m_128441_(LINES))return PactGearCatalog.roll(family(x),grade(x),seed(x)); // prior draft compatibility
  int[] saved=tag.m_128465_(LINES);if(saved.length==0||saved.length>12||saved.length%2!=0)return List.of();
  var out=new ArrayList<PactGearCatalog.Line>();var seen=EnumSet.noneOf(Stat.class);
  for(int i=0;i<saved.length;i+=2){int key=saved[i],value=saved[i+1];
   if(key<0||key>=Stat.values().length||value<=0||value>Stat.values()[key].cap||!seen.add(Stat.values()[key]))return List.of();
   out.add(new PactGearCatalog.Line(Stat.values()[key],value));
  }
  return List.copyOf(out);
 }
 static int saleValue(ItemStack x){
  if(family(x)==0)return 0;ensure(x);
  var lines=lines(x);int quality=0,g=grade(x);
  for(var l:lines){int lo=PactGearCatalog.min(l.stat(),g),hi=PactGearCatalog.max(l.stat(),g);quality+=100*Math.max(0,l.value()-lo)/Math.max(1,hi-lo);}
  return lines.isEmpty()?0:Math.min(70,lines.size()*5+quality*30/(100*lines.size()));
 }
 static int[] contribution(ItemStack x){
  var out=new int[Stat.values().length];int f=family(x),g=grade(x);
  if(f==0||g==0||x.m_41783_()==null||!x.m_41783_().m_128441_(SEED))return out;
  var family=PactGearCatalog.family(f);int u=PactAwake.tier(x);
  out[family.base().ordinal()]+=PactGearCatalog.base(f,g,u);
  for(var l:lines(x)){Stat stat=f==34&&l.stat()==Stat.ATTACK?Stat.RANGED:l.stat();out[stat.ordinal()]+=PactGearCatalog.enhanced(l.value(),u);}
  var identity=PactGearCatalog.weaponSignature(f,g);if(identity!=null)out[identity.stat().ordinal()]+=identity.value();
  var signature=PactGearCatalog.supportSignature(f,g);
  if(signature!=null)out[signature.stat().ordinal()]+=signature.value()+(PactGearCatalog.awakened(f,g,u)?2:0);
  return out;
 }
 static Iterable<ItemStack> curios(ServerPlayer p){
  var out=new ArrayList<ItemStack>();
  var inv=CuriosApi.getCuriosInventory(p).resolve().orElse(null);
  if(inv!=null)for(var slot:inv.getCurios().values()){
   var stacks=slot.getStacks();for(int i=0;i<stacks.getSlots();i++)out.add(stacks.getStackInSlot(i));
  }
  return out;
 }
 static int[] totals(ServerPlayer p,ItemStack main){
  var sum=new int[Stat.values().length];var items=new ArrayList<ItemStack>();int mainFamily=family(main);if(mainFamily!=0&&(mainFamily<=12||mainFamily>=18&&mainFamily<=20||mainFamily>=26&&mainFamily<=42))items.add(main);
  var off=p.m_21206_();if(family(off)==12&&mainFamily!=12)items.add(off);
  for(var x:p.m_6168_())items.add(x);for(var x:curios(p))items.add(x);
  for(var x:items)if(x!=null){ensure(x);var c=contribution(x);for(int i=0;i<sum.length;i++)sum[i]+=c[i];}
  for(var s:Stat.values())sum[s.ordinal()]=PactGearCatalog.cap(s,sum[s.ordinal()]);
  return sum;
 }
 static int supportResonance(ServerPlayer p,int f,int g){
  if(!PactGearCatalog.weapon(f)||g<5)return 0;
  var items=new ArrayList<ItemStack>();
  var shield=p.m_21206_();if(family(shield)==12)items.add(shield);
  for(var x:p.m_6168_())items.add(x);
  for(var x:curios(p))items.add(x);
  for(var x:items)if(PactGearCatalog.synergy(f,g,family(x),grade(x),lines(x))>0)return 3;
  return 0;
 }
 static int total(ServerPlayer p,Stat s){return totals(p,p.m_21205_())[s.ordinal()];}
 static int val(int[] x,Stat s){return x[s.ordinal()];}
 static List<String> details(ItemStack x){
  int f=family(x),g=grade(x);String extra=extraGroup(x);
  if(f==0||g==0)return extra.isEmpty()?List.of():List.of("Celestial • "+CelestialCombatProfile.description(extra,1));
  var v=PactGearCatalog.family(f);var out=new ArrayList<String>();int u=PactAwake.tier(x);
  out.add(PactGearDetail.rarityText(PactGearCatalog.rarity(g),g,x.m_41720_() instanceof ArmorItem?10:12));
  out.add("Cơ bản: "+v.base().describe(PactGearCatalog.base(f,g,u)));
  if(x.m_41783_()==null||!x.m_41783_().m_128441_(SEED))out.add("Chỉ số: chờ giám định khi nhận");
  for(var l:lines(x))out.add((f==34&&l.stat()==Stat.ATTACK?Stat.RANGED:l.stat()).describe(PactGearCatalog.enhanced(l.value(),u))+(f==34&&l.stat()==Stat.ATTACK?" (dòng cũ quy đổi)":""));
  var identity=PactGearCatalog.weaponSignature(f,g);if(identity!=null)out.add("Bản sắc vũ khí • "+identity.stat().describe(identity.value())+" (không đổi dòng giám định).");
  var launch=PactGearCatalog.normalLaunch(f);var primary=PactStaffSpell.primary(f);if(PactStaffSpell.available(f,g))out.add("Chuột trái • "+primary.name()+" • "+primary.mana()+" Mana nhân vật • tầm "+PactGearCatalog.normalRange(f,g)+" ô • nhịp "+primary.ticks()/20f+" giây • Công phép.");
  else if(launch!=null)out.add("Chuột trái • "+launch.name()+" • tầm "+PactGearCatalog.normalRange(f,g)+" ô • nhịp "+launch.ticks()/20f+" giây • "+(launch.magic()?"Công phép":"Công tầm xa")+" (không cần G).");
  else if(PactGearVisualProfile.bow(f))out.add("Chuột phải • sử dụng cung/nỏ gốc; đạn và cơ chế nạp giữ nguyên.");
  var secondary=PactStaffSpell.profile(f);if(secondary!=null)out.add("Chuột phải • "+secondary.name()+": "+secondary.effect()+" • "+secondary.mana()+" Mana nhân vật • tụ "+PactStaffSpell.secondaryCast(f)/20f+"s • hồi "+secondary.ticks()/20f+"s.");
  int bonus=PactGearCatalog.normalBonus(f,g);
  int resonance=PactGearCatalog.resonance(f,g,lines(x));
  if(resonance>0)out.add("Cộng minh • +"+resonance+"% sát thương đòn đúng loại (riêng món này).");
  if(PactGearCatalog.weapon(f)&&g>=5)out.add("Phối hợp • +3% sát thương khi dùng đồ V+ có "+PactGearCatalog.synergyLabel(f)+" (không cộng dồn).");
  if(g>=9&&(PactAwake.gear(x)||PactGearCatalog.awakened(f,g,u))){
   if(!PactGearCatalog.awakened(f,g,u))out.add("Thức tỉnh • Rèn +10 mở "+PactGearCatalog.awakeningName(f)+".");
   else if(PactGearCatalog.weapon(f))out.add("Thức tỉnh: "+PactGearCatalog.awakeningName(f)+" • Mỗi đòn thứ 3 liên tiếp +"+PactGearCatalog.signaturePower(f,g,u,3)+"% sát thương.");
   else if(f==12)out.add("Thức tỉnh: Hộ Giới • +2% giảm đòn PvE (có trần).");
   else out.add("Thức tỉnh: "+PactGearCatalog.awakeningName(f)+" • +2 chỉ số nội tại.");
  }
  if(f==7&&g>=5)out.add("Tinh Ấn • 3 mũi tên cùng mục tiêu trong chuỗi, G đổi thành Mưa Sao Băng.");
  if(f==26&&g>=5)out.add("Nhiệt Ấn • 3 đòn cùng mục tiêu trong chuỗi, G bùng lửa.");
  if(bonus>0)out.add("Bản sắc bậc "+PactGearDetail.roman(g)+": đòn thường đúng loại +"+bonus+"% sát thương.");
  if(f==12){
   int guard=PactGearCatalog.shieldGuard(g),reflect=PactGearCatalog.shieldReflect(g);
   out.add("Nội tại: Hộ thân • Chỉ bị động khi cầm khiên"+(guard>0?"; +"+guard+"% giảm đòn PvE (có trần).":"."));
   if(reflect>0)out.add("Nội tại: Phản Chấn • +"+reflect+"% phản đòn PvE (3s, có trần).");
  }else if(!extra.isEmpty()){
   out.add("Celestial • "+CelestialCombatProfile.description(extra,g));
   out.add("Kỹ năng gốc của mod giữ nguyên; ngoại hình không tăng chỉ số.");
  }else if(PactGearCatalog.weapon(f)){
   for(var passive:PactGearCatalog.passives(f,g))out.add("Nội tại: "+PactGearCatalog.describe(passive,g));
  }else{
   var signature=PactGearCatalog.supportSignature(f,g);
   if(signature!=null)out.add("Nội tại: "+v.passive()+" • "+signature.stat().describe(signature.value())+" khi trang bị (có trần).");
   else out.add("Nội tại: "+v.passive()+" • Chỉ số nền và dòng phụ khi trang bị.");
  }
  var active=PactGearCatalog.active(f,g);
  if(active!=null&&secondary!=null){var ult=PactStaffSpell.ultimate(f);out.add("G • "+ult.name()+" • tụ "+ult.cast()/20f+"s • hồi "+ult.cooldown()+"s riêng món • không tốn Mana/MP");out.add(ult.effect()+" • bán kính "+ult.radius()+" ô • tối đa "+ult.targets()+" địch.");}
  else if(active!=null){out.add("G • "+active.name()+" • "+PactGearCatalog.cd(f,g)+" giây • hồi riêng món này, không reset khi đổi đồ, không dùng mana");
   out.add(active.desc()+" • Sát thương cơ bản: "+PactGearCatalog.power(f,g,u)+" (chỉ tay chính).");}
  return out;
 }
 static final Stat[] ATTR_STATS={Stat.HP,Stat.ARMOR,Stat.MOVE,Stat.HASTE,Stat.STABILITY};
 static final Attribute[] ATTRS={Attributes.f_22276_,Attributes.f_22284_,Attributes.f_22279_,Attributes.f_22283_,Attributes.f_22278_};
 static UUID uuid(int slot){return new UUID(0x4973656b61694765L,0x6172333700000000L+slot);}
 static void applyAttributes(ServerPlayer p){
  int[] s=totals(p,p.m_21205_());
  for(int i=0;i<ATTRS.length;i++){
   var a=p.m_21051_(ATTRS[i]);if(a==null)continue;
   var stat=ATTR_STATS[i];var operation=i<=1||i==4?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_TOTAL;
   double amount=val(s,stat)*(i<=1?1:.01);
   var old=a.m_22111_(uuid(i));if(old==null&&amount==0||old!=null&&Math.abs(old.m_22218_()-amount)<1e-6)continue;
   a.m_22120_(uuid(i));if(amount>0)a.m_22118_(new AttributeModifier(uuid(i),"ISEKAI "+stat.name(),amount,operation));
  }
  if(p.m_21223_()>p.m_21233_())p.m_21153_(p.m_21233_());
 }
 @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.m_6084_())applyAttributes(p);}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!p.m_6084_())return;
  if(p.f_19797_%20==0){
   var inv=p.m_150109_();int best=0;
   for(int i=0;i<inv.m_6643_();i++){var x=inv.m_8020_(i);if(ensure(x))best=Math.max(best,grade(x));}
   for(var x:curios(p))if(ensure(x))best=Math.max(best,grade(x));
   applyAttributes(p);
   if(best>=5&&Pact.n(p,"gearReveal37")<=Star.now()){
    Pact.set(p,"gearReveal37",Star.now()+5);PactGearCombat.reveal(p,best);
   }
  }
  PactGearCombat.tick(p);
 }
 static boolean hostile(ServerPlayer p,Mob m){return PactShadowDash.eligible(p,m)&&!m.m_19880_().contains("ik_summon")&&!m.m_19880_().contains("ik_npc")&&!m.m_19880_().contains("pet6");}
 static boolean spell(net.minecraft.world.damagesource.DamageSource src){
  var d=src.m_7640_();String msg=src.m_19385_();return msg.endsWith("_magic")||msg.equals("fire_field")||msg.equals("poison_cloud")||msg.equals("dragon_breath_pool")||d!=null&&d.getClass().getName().startsWith("io.redspace.ironsspellbooks.");
 }
 static final Map<ServerPlayer,Combo> COMBOS=new WeakHashMap<>();
 record Combo(UUID target,int family,int grade,long seed,int count,long tick){}
 static long ticks(ServerPlayer p){return p.m_9236_().m_46467_();}
 static int shieldGrade(ServerPlayer p){
  int main=family(p.m_21205_())==12?grade(p.m_21205_()):0,off=family(p.m_21206_())==12?grade(p.m_21206_()):0;
  // Match totals(): using two shields never combines their bonuses.
  return main>0?main:off;
 }
 static PactGearCatalog.AttackContext context(ServerPlayer p,Mob m,int hits,boolean ranged,boolean magic){
  return new PactGearCatalog.AttackContext(hits,p.m_20280_(m),m.m_21223_()/Math.max(1f,m.m_21233_()),p.m_21223_()/Math.max(1f,p.m_21233_()),ranged,magic,m.m_21023_(net.minecraft.world.effect.MobEffects.f_19597_));
 }
 static int combo(ServerPlayer p,Mob m,ItemStack item){
  int f=family(item),g=grade(item);long seed=seed(item);
  var old=COMBOS.get(p);long t=ticks(p);boolean same=old!=null&&old.family==f&&old.grade==g&&old.seed==seed&&old.target.equals(m.m_20148_())&&t>=old.tick&&t-old.tick<=60;
  if(same&&t-old.tick<2)return old.count;
  int n=same?old.count%60+1:1;
  COMBOS.put(p,new Combo(m.m_20148_(),f,g,seed,n,t));return n;
 }
 static int charge(ServerPlayer p,Mob target,ItemStack item){
  var c=COMBOS.get(p);long t=ticks(p);
  return c!=null&&c.family==family(item)&&c.grade==grade(item)&&c.seed==seed(item)&&c.target.equals(target.m_20148_())&&t>=c.tick&&t-c.tick<=60?c.count:0;
 }
 // Extra native profiles use the actual held stack and direct hit, never
 // a client cosmetic key or an inferred delayed spell/projectile owner.
 static String extraGroup(ItemStack item){
  if(item==null||item.m_41619_()||item.m_41613_()!=1||tower(item)>0||PactGearIdentity.invalidTower(item)||PactGearIdentity.specialArtifact(item))return "";
  String group=CelestialForge.category(id(item));return CelestialCombatProfile.eligible(group)?group:"";
 }
 record ExtraCombo(UUID target,String group,ItemStack ref,int count,long tick){}
 static final Map<ServerPlayer,ExtraCombo> EXTRA_COMBOS=new WeakHashMap<>();
 static int extraHits(ServerPlayer p,Mob mob,ItemStack item,String group,boolean advance){
  long t=ticks(p);var old=EXTRA_COMBOS.get(p);boolean same=old!=null&&old.ref==item&&old.group.equals(group)&&old.target.equals(mob.m_20148_())&&t>=old.tick&&t-old.tick<=60;
  if(!advance)return same?old.count:0;
  if(same&&t-old.tick<2)return old.count;
  int n=same?old.count%60+1:1;EXTRA_COMBOS.put(p,new ExtraCombo(mob.m_20148_(),group,item,n,t));return n;
 }
 static boolean directNative(ServerPlayer p,net.minecraft.world.damagesource.DamageSource src,ItemStack item){
  return item==p.m_21205_()&&src.m_7640_()==p&&src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268464_);
 }
 static PactGearCatalog.Proc extraProc(ServerPlayer p,Mob m,ItemStack item,String group,boolean advance){
  return CelestialCombatProfile.evaluate(group,Math.max(1,grade(item)),context(p,m,extraHits(p,m,item,group,advance),false,false));
 }
  static int awakeningGuard(ServerPlayer p){
  var main=p.m_21205_();var shield=family(main)==12?main:p.m_21206_();
  return family(shield)==12&&PactGearCatalog.awakened(12,grade(shield),PactAwake.tier(shield))?2:0;
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void preventLaunchMelee(net.minecraftforge.event.entity.player.AttackEntityEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&PactGearCatalog.hasNormalLaunch(family(p.m_21205_())))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.LOW) public static void damage(LivingHurtEvent e){
  if(PactGearCombat.ownDamage()||e.getAmount()<=0)return;var src=e.getSource();
  if(src.m_7639_() instanceof ServerPlayer p&&e.getEntity() instanceof Mob m&&hostile(p,m)&&!PactShadowVeil.active(p)){
   var item=PactSaga.weapon(p,e);boolean ranged=src.m_7640_() instanceof AbstractArrow,magic=spell(src);
   if(item==null&&(magic||PactTreeEffects.originalPactStrike()))item=p.m_21205_();
   if(item==null&&directNative(p,src,p.m_21205_())&&!extraGroup(p.m_21205_()).isEmpty())item=p.m_21205_();
   if(item==null)return;ensure(item);int f=family(item),g=grade(item);
   boolean career=PactTreeEffects.originalPactStrike();
   String extra=!career&&directNative(p,src,item)?extraGroup(item):"";
   if(f==0){
    if(!extra.isEmpty()){
     var pr=extraProc(p,m,item,extra,true);float amount=e.getAmount()*(1+pr.bonus()/100f);
     if(pr.pierce()>0)amount=PactJobCombat.piercing(amount,m.m_21230_(),(float)m.m_21133_(Attributes.f_22285_),pr.pierce());
     if(pr.slowTicks()>0&&!Titan.alive.containsKey(m))m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,pr.slowTicks(),0));
     e.setAmount(Math.min(Float.MAX_VALUE/4,amount));
    }return;
   }
   var sum=totals(p,item);
   if(PactTreeEffects.originalPactStrike()){magic=PactGearCatalog.family(f).base()==Stat.MAGIC;ranged=PactGearCatalog.family(f).base()==Stat.RANGED;}
   int attack=val(sum,magic?Stat.MAGIC:ranged?Stat.RANGED:Stat.ATTACK);
   float value=e.getAmount()*(1+attack/100f);
   if(ThreadLocalRandom.current().nextInt(100)<val(sum,Stat.CRIT))value*=1.25f+val(sum,Stat.CRIT_POWER)/100f;
   int hits=career||!PactGearCatalog.suited(f,ranged,magic)?0:combo(p,m,item);
   var proc=!extra.isEmpty()?extraProc(p,m,item,extra,true):career?new PactGearCatalog.Proc(0,0,0,0):PactGearCatalog.evaluate(f,g,context(p,m,hits,ranged,magic));
   if(!career&&PactGearCatalog.suited(f,ranged,magic)){
    value*=1+PactGearCatalog.normalBonus(f,g)/100f;
    value*=1+(proc.bonus()+PactGearCatalog.resonance(f,g,lines(item))+supportResonance(p,f,g)+PactGearCatalog.signaturePower(f,g,PactAwake.tier(item),hits))/100f;
   }else if(!extra.isEmpty())value*=1+proc.bonus()/100f;
   int penetrate=val(sum,magic?Stat.SPELL_PIERCE:Stat.PIERCE);
   // Preserve existing career interaction; new passive profile is only ordinary attacks.
   if(career&&(f==3||f==28))penetrate=Math.min(40,penetrate+2+g);
   else if(!magic&&proc.pierce()>0)penetrate=Math.min(40,penetrate+proc.pierce());
   if(!magic&&penetrate>0)value=PactJobCombat.piercing(value,m.m_21230_(),(float)m.m_21133_(Attributes.f_22285_),penetrate);
   else if(magic&&penetrate>0&&src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource sd&&sd.spell()!=null){
    // Iron's applies school resistance before LivingHurt. Recover only the
    // requested fraction of the actual reduction, not bonus damage versus unresisted targets.
    float factor=io.redspace.ironsspellbooks.damage.DamageSources.getResist(m,sd.spell().getSchoolType());
    if(factor>0&&factor<1)value*=Math.min(1.5f,(factor+(1-factor)*penetrate/100f)/factor);
   }
   if(proc.slowTicks()>0&&!Titan.alive.containsKey(m))m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,proc.slowTicks(),0));
   e.setAmount(Math.min(Float.MAX_VALUE/4,value));
  }else if(e.getEntity() instanceof ServerPlayer p&&src.m_7639_() instanceof Mob m&&hostile(p,m)){
   var s=totals(p,p.m_21205_());int reduction=val(s,Stat.GUARD)+(spell(src)?val(s,Stat.RESIST):0);
   if(p.m_21254_())reduction+=val(s,Stat.BLOCK);
   int shield=shieldGrade(p),shieldGuard=PactGearCatalog.shieldGuard(shield);
   reduction+=shieldGuard+awakeningGuard(p);
   float damage=e.getAmount();e.setAmount(damage*(100-Math.min(45,reduction))/100f);
   int reflect=PactGearCatalog.cap(Stat.REFLECT,val(s,Stat.REFLECT)+PactGearCatalog.shieldReflect(shield));
   if(shieldGuard>0)PactGearCombat.trace(p,12,shield,p.m_20182_(),true);
   if(reflect>0&&Pact.n(p,"gearReflect37")<=Star.now()){
    Pact.set(p,"gearReflect37",Star.now()+3);PactGearCombat.deal(p,m,Math.min(20,damage*reflect/100f));
   }
  }
 }
 @SubscribeEvent(priority=EventPriority.LOW) public static void landed(LivingDamageEvent e){
  if(PactGearCombat.ownDamage()||e.getAmount()<=0||!(e.getSource().m_7639_() instanceof ServerPlayer p)||!(e.getEntity() instanceof Mob m)||!hostile(p,m))return;
  var item=PactSaga.weapon(p,e.getSource());
  if(item==null&&spell(e.getSource()))item=p.m_21205_();
  if(item==null&&directNative(p,e.getSource(),p.m_21205_())&&!extraGroup(p.m_21205_()).isEmpty())item=p.m_21205_();
  if(item==null)return;
  int f=family(item),g=grade(item);
  boolean career=PactTreeEffects.originalPactStrike(),ranged=e.getSource().m_7640_() instanceof AbstractArrow,magic=spell(e.getSource());
  int hits=charge(p,m,item);
  String extra=!career&&directNative(p,e.getSource(),item)?extraGroup(item):"";
  var proc=!extra.isEmpty()?extraProc(p,m,item,extra,false):career?new PactGearCatalog.Proc(0,0,0,0):PactGearCatalog.evaluate(f,g,context(p,m,hits,ranged,magic));
  int leech=val(totals(p,item),Stat.LEECH)+(career&&(f==6||f==9)?Math.min(5,g):proc.leech());
  if(!career&&PactGearCatalog.suited(f,ranged,magic))PactGearVisualFx.ordinary(p,f,g,m.m_20182_(),magic,ranged);
  if(!career&&PactGearCatalog.suited(f,ranged,magic))PactGearCombat.trace(p,f,g,m.m_20182_(),proc.triggered()||PactGearCatalog.signaturePower(f,g,PactAwake.tier(item),hits)>0||PactGearCatalog.charged(f,g,hits));
  if(leech>0&&Pact.n(p,"gearMend37")<=Star.now()){
   Pact.set(p,"gearMend37",Star.now()+3);p.m_5634_(Math.min(p.m_21233_()*.03f,e.getAmount()*PactGearCatalog.leechPercent(leech)/100f));
  }
 }
 @SubscribeEvent public static void healing(LivingHealEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0)e.setAmount(e.getAmount()*(100+total(p,Stat.HEAL))/100f);
 }
}

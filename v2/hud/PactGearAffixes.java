package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.damagesource.DamageTypes;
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
 static int tower(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41783_()==null)return 0;var t=x.m_41783_();
  int f=t.m_128451_("vtGear"),g=t.m_128451_("vtGrade");
  return TowerKit.valid(f,g)&&id(x).equals(TowerKit.key(f,g).toString())?g:0;
 }
 static String id(ItemStack x){var k=ForgeRegistries.ITEMS.getKey(x.m_41720_());return k==null?"":k.toString();}
 static int family(ItemStack x){
  if(x==null||x.m_41619_()||x.m_41613_()!=1)return 0;
  if(tower(x)>0){
   int f=x.m_41783_().m_128451_("vtGear");
   if(f<=9)return f;
   if(f>=16&&f<=24)return f+10;
   return switch(f){case 10->21;case 11->22;case 12->23;case 13->24;case 14->12;case 15->25;default->0;};
  }
  var item=x.m_41720_();
  if(item instanceof ArmorItem a)return switch(a.m_40402_()){
   case HEAD->13;case CHEST->14;case LEGS->15;case FEET->16;default->0;};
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
  if(k.startsWith("irons_spellbooks:")&&k.contains("staff"))return 19;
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
  if(!tag.m_128441_(SEED))tag.m_128356_(SEED,ThreadLocalRandom.current().nextLong());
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
  for(var l:lines(x))out[l.stat().ordinal()]+=PactGearCatalog.enhanced(l.value(),u);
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
  var sum=new int[Stat.values().length];var items=new ArrayList<ItemStack>();int mainFamily=family(main);if(mainFamily!=0&&(mainFamily<=12||mainFamily>=18&&mainFamily<=20||mainFamily>=26))items.add(main);
  var off=p.m_21206_();if(family(off)==12&&mainFamily!=12)items.add(off);
  for(var x:p.m_6168_())items.add(x);for(var x:curios(p))items.add(x);
  for(var x:items)if(x!=null){ensure(x);var c=contribution(x);for(int i=0;i<sum.length;i++)sum[i]+=c[i];}
  for(var s:Stat.values())sum[s.ordinal()]=PactGearCatalog.cap(s,sum[s.ordinal()]);
  return sum;
 }
 static int total(ServerPlayer p,Stat s){return totals(p,p.m_21205_())[s.ordinal()];}
 static int val(int[] x,Stat s){return x[s.ordinal()];}
 static List<String> details(ItemStack x){
  int f=family(x),g=grade(x);if(f==0||g==0)return List.of();
  var v=PactGearCatalog.family(f);var out=new ArrayList<String>();int u=PactAwake.tier(x);
  out.add("Độ hiếm: "+PactGearCatalog.rarity(g)+" ("+g+"/"+(x.m_41720_() instanceof ArmorItem?10:12)+")");
  out.add("Cơ bản: "+v.base().describe(PactGearCatalog.base(f,g,u)));
  if(x.m_41783_()==null||!x.m_41783_().m_128441_(SEED))out.add("Chỉ số: chờ giám định khi nhận");
  for(var l:lines(x))out.add(l.stat().describe(PactGearCatalog.enhanced(l.value(),u)));
  out.add("Nội tại: "+v.passive()+" • "+v.detail());
  if(v.active()!=null){out.add("G • "+v.active().name()+" • "+PactGearCatalog.mana(f,g)+" MP • "+PactGearCatalog.cd(f,g)+" giây");
   out.add(v.active().shape()==PactGearCatalog.Shape.SHIELD?"Giảm đòn PvE +20% trong "+(5+g/3)+" giây (có trần).":v.active().desc()+" • "+PactGearCatalog.power(f,g,u)+" lực");}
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
 record Combo(UUID target,int family,int count,long tick){}
 static long ticks(ServerPlayer p){return p.m_9236_().m_46467_();}
 static int combo(ServerPlayer p,Mob m,int f){
  var old=COMBOS.get(p);long t=ticks(p);int n=old!=null&&old.family==f&&old.target.equals(m.m_20148_())&&t-old.tick<=60?old.count+1:1;
  COMBOS.put(p,new Combo(m.m_20148_(),f,n,t));return n;
 }
 @SubscribeEvent(priority=EventPriority.LOW) public static void damage(LivingHurtEvent e){
  if(PactGearCombat.ownDamage()||e.getAmount()<=0)return;var src=e.getSource();
  if(src.m_7639_() instanceof ServerPlayer p&&e.getEntity() instanceof Mob m&&hostile(p,m)&&!PactShadowVeil.active(p)){
   var item=PactSaga.weapon(p,e);boolean ranged=src.m_7640_() instanceof AbstractArrow,magic=spell(src);
   if(item==null&&(magic||PactTreeEffects.originalPactStrike()))item=p.m_21205_();
   if(item==null)return;ensure(item);int f=family(item),g=grade(item);var sum=totals(p,item);
   if(f==0)return;
   if(PactTreeEffects.originalPactStrike()){magic=f==8||f==9||f==19;ranged=f==7||f==18;}
   int attack=val(sum,magic?Stat.MAGIC:ranged?Stat.RANGED:Stat.ATTACK);
   float value=e.getAmount()*(1+attack/100f);
   if(ThreadLocalRandom.current().nextInt(100)<val(sum,Stat.CRIT))value*=1.25f+val(sum,Stat.CRIT_POWER)/100f;
   int penetrate=val(sum,magic?Stat.SPELL_PIERCE:Stat.PIERCE);
   // Physical armor penetration uses the same damage math as Ảnh Bộ.
   if(f==3||f==28)penetrate=Math.min(40,penetrate+2+g);
   if(!magic&&penetrate>0)value=PactJobCombat.piercing(value,m.m_21230_(),(float)m.m_21133_(Attributes.f_22285_),penetrate);
   else if(magic&&penetrate>0&&src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource sd&&sd.spell()!=null){
    // Iron's applies school resistance before LivingHurt. Recover only the
    // requested fraction of the actual reduction, not bonus damage versus unresisted targets.
    float factor=io.redspace.ironsspellbooks.damage.DamageSources.getResist(m,sd.spell().getSchoolType());
    if(factor>0&&factor<1)value*=Math.min(1.5f,(factor+(1-factor)*penetrate/100f)/factor);
   }
   if(!PactTreeEffects.originalPactStrike()){
    int hits=combo(p,m,f),bonus=Math.min(12,2+g);
    if(f==1&&hits%3==0)value*=1+bonus/100f;
    if((f==2||f==30||f==32)&&hits>=2)value*=1+Math.min(bonus,hits*2)/100f;
    if((f==5||f==7||f==18||f==29||f==34)&&p.m_20280_(m)>=(f==5?9:64))value*=1+bonus/100f;
    if(f==26&&m.m_21223_()<m.m_21233_()*.35f)value*=1+bonus/100f;
    if(f==27&&hits==1)value*=1+bonus/100f;
    if(f==31&&hits%2==0)value*=1+bonus/100f;
    if(f==8&&m.m_21023_(net.minecraft.world.effect.MobEffects.f_19597_))value*=1+bonus/100f;
    if((f==4||f==8||f==33)&&!Titan.alive.containsKey(m)&&hits%3==0)m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,30,0));
   }
   e.setAmount(Math.min(Float.MAX_VALUE/4,value));
  }else if(e.getEntity() instanceof ServerPlayer p&&src.m_7639_() instanceof Mob m&&hostile(p,m)){
   var s=totals(p,p.m_21205_());int reduction=val(s,Stat.GUARD)+(spell(src)?val(s,Stat.RESIST):0);
   if(p.m_21254_())reduction+=val(s,Stat.BLOCK);
   if(PactGearCombat.shielded(p))reduction+=20;
   float damage=e.getAmount();e.setAmount(damage*(100-Math.min(45,reduction))/100f);
   int reflect=val(s,Stat.REFLECT);
   if(reflect>0&&Pact.n(p,"gearReflect37")<=Star.now()){
    Pact.set(p,"gearReflect37",Star.now()+3);PactGearCombat.deal(p,m,Math.min(20,damage*reflect/100f));
   }
  }
 }
 @SubscribeEvent(priority=EventPriority.LOW) public static void landed(LivingDamageEvent e){
  if(PactGearCombat.ownDamage()||e.getAmount()<=0||!(e.getSource().m_7639_() instanceof ServerPlayer p)||!(e.getEntity() instanceof Mob m)||!hostile(p,m))return;
  var item=PactSaga.weapon(p,e.getSource());
  if(item==null&&spell(e.getSource()))item=p.m_21205_();
  if(item==null)return;
  int f=family(item),g=grade(item),leech=val(totals(p,item),Stat.LEECH)+(f==6||f==9?Math.min(5,g):0);
  if(leech>0&&Pact.n(p,"gearMend37")<=Star.now()){
   Pact.set(p,"gearMend37",Star.now()+3);p.m_5634_(Math.min(p.m_21233_()*.03f,e.getAmount()*Math.min(12,leech)/100f));
  }
 }
 @SubscribeEvent public static void healing(LivingHealEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0)e.setAmount(e.getAmount()*(100+total(p,Stat.HEAL))/100f);
 }
}

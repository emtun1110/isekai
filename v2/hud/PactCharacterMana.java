package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

/** Character Mana is Iron's real magic pool; never reads or spends profession MP. */
final class PactCharacterMana {
 private static final String FALLBACK="characterManaV1";
 private static final int FALLBACK_CAP=100;
 private PactCharacterMana(){}
 private static boolean nativePool(){return ModList.get().isLoaded("irons_spellbooks");}
 static int current(ServerPlayer p){
  if(p==null)return 0;
  if(nativePool())return Iron.current(p);
  var data=Pact.d(p);return data.m_128441_(FALLBACK)?Math.max(0,Math.min(FALLBACK_CAP,data.m_128451_(FALLBACK))):FALLBACK_CAP;
 }
 static int cap(ServerPlayer p){return p==null?0:nativePool()?Iron.cap(p):FALLBACK_CAP;}
 static String display(ServerPlayer p){return cap(p)>0?current(p)+"/"+cap(p):"—";}
 static boolean canSpend(ServerPlayer p,int amount){return p!=null&&amount>=0&&(amount==0||current(p)>=amount);}
 static boolean spend(ServerPlayer p,int amount){
  if(!canSpend(p,amount))return false;
  if(amount==0)return true;
  if(nativePool())return Iron.spend(p,amount);
  Pact.set(p,FALLBACK,current(p)-amount);return true;
 }
 /** Only when optional Iron is absent; no duplicate regeneration in official pack. */
 static void pulse(ServerPlayer p){
  if(p==null||nativePool()||!p.m_6084_())return;
  if(current(p)<FALLBACK_CAP)Pact.set(p,FALLBACK,Math.min(FALLBACK_CAP,current(p)+5));
 }
 private static final class Iron{
  static io.redspace.ironsspellbooks.api.magic.MagicData data(ServerPlayer p){return io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);}
  static int safe(double value){return !Double.isFinite(value)||value<=0?0:(int)Math.min(Integer.MAX_VALUE,value);}
  static int current(ServerPlayer p){var data=data(p);return data==null?0:safe(data.getMana());}
  static int cap(ServerPlayer p){
   var attr=p.m_21204_().m_22146_(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());
   return attr==null?0:safe(attr.m_22135_());
  }
  static boolean spend(ServerPlayer p,int amount){
   var data=data(p);if(data==null)return false;
   float before=data.getMana();if(!Float.isFinite(before)||before<amount)return false;
   float target=before-amount;if(target>=before)return false;
   data.setMana(target); // same change event as casting a native spell
   boolean paid=Float.isFinite(data.getMana())&&data.getMana()>=0&&data.getMana()<=target+.001f;
   // If a change event reduced/cancelled the debit, reject the cast and restore
   // any partial debit through the same native API rather than accepting free magic.
   if(!paid&&Float.compare(data.getMana(),before)!=0)data.setMana(before);
   if(p.f_8906_!=null&&Float.compare(data.getMana(),before)!=0)
    io.redspace.ironsspellbooks.setup.PacketDistributor.sendToPlayer(p,new io.redspace.ironsspellbooks.network.SyncManaPacket(data));
   return paid;
  }
 }
}

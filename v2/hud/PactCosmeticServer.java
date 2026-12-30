package vn.isekai;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartingEvent;

/** Private release candidate; server allowlist has no enabled models by default. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactCosmeticServer {
 static final Path FILE=Path.of("config","isekai-cosmetics-authorized.tsv");
 static volatile Map<String,PactCosmeticAuthority.Entry> allowed=Map.of();
 static volatile Map<String,PactCosmeticAuthority.Entry> personal=Map.of();
 static final Path PRIVATE=Path.of("config","isekai-cosmetics-private.tsv");
 static long lastSave; static boolean saved;
 @SubscribeEvent public static void start(ServerStartingEvent e){
  restoreTicks.clear();saved=false;lastSave=0;PactCosmeticNet.resetPurchases();
  allowed=Map.of();personal=Map.of();
  try{
   if(!Files.isRegularFile(FILE)){
    Files.createDirectories(FILE.getParent());
    Files.writeString(FILE,"# Default: no paid model. Administrator must verify explicit commercial/distribution permission.\n# code<TAB>exact YSM model id<TAB>HTTPS permission evidence\n",StandardOpenOption.CREATE_NEW);
   }
   if(Files.size(FILE)<=64*1024)allowed=PactCosmeticAuthority.parse(Files.readAllLines(FILE));
  }catch(Exception ex){allowed=Map.of();System.err.println("[ISEKAI cosmetics] Invalid or unavailable authorization config; sales disabled.");}
  try{
   if(Files.isRegularFile(PRIVATE,LinkOption.NOFOLLOW_LINKS)&&Files.size(PRIVATE)<=64*1024)
    personal=PactCosmeticPrivateProfile.parse(Files.readAllLines(PRIVATE));
  }catch(Exception ex){personal=Map.of();System.err.println("[ISEKAI cosmetics] Invalid private profile; private models disabled.");}
  loadHostCatalog();
 }
 static final String EQUIPPED_KEY="isekai_equipped58";
 static final Map<ServerPlayer,Integer> restoreTicks=new WeakHashMap<>();
 static void loadHostCatalog(){
  Path consent=Path.of("config","isekai58-consent.txt");
  try{
   if(!Files.isRegularFile(consent,LinkOption.NOFOLLOW_LINKS)||Files.size(consent)>512)return;
   if(!Files.readString(consent).strip().equals("I have permission to share all 58 models with all players on this server and offer them for earned in-game coins only."))return;
   var ids=PactCosmeticPrivateProfile.catalog();
   var entries=new HashMap<>(allowed);
   for(var m:PactCosmeticCatalog.models()){
    String id=Objects.requireNonNull(ids.get(m.code()));
    entries.putIfAbsent(m.code(),new PactCosmeticAuthority.Entry(m.code(),id,m.price(),"SERVER_OWNER_58"));
   }
   allowed=Map.copyOf(entries);
   System.out.println("[ISEKAI58] catalog "+allowed.size());
  }catch(Exception ex){System.err.println("[ISEKAI58] Cannot load host catalog: "+ex);}
 }
 static CompoundTag state(ServerPlayer p){
  return ((net.minecraftforge.common.extensions.IForgeEntity)p).getPersistentData();
 }
 static String remember(ServerPlayer p,String code){
  state(p).m_128359_(EQUIPPED_KEY,code);
  restoreTicks.put(p,-1);
  return code.isEmpty()?"RESET":"EQUIPPED";
 }
 @SubscribeEvent public static void restore(net.minecraftforge.event.TickEvent.PlayerTickEvent event){
  if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END||!(event.player instanceof ServerPlayer p))return;
  int t=restoreTicks.getOrDefault(p,0);
  if(t<0)return;
  t++;
  restoreTicks.put(p,t>=400?-1:t);
  if(t!=60&&t!=180&&t!=400)return;
  try{
   String id=state(p).m_128461_(EQUIPPED_KEY);
   if(id.isEmpty()){restoreTicks.put(p,-1);return;}
   var models=PactCosmeticCatalog.models();
   for(int i=0;i<models.size();i++)if(id.equals(models.get(i).code())){
    String result=equip(p,i);
    System.out.println("[ISEKAI58] restore "+id+" "+result);
    return;
   }
  }catch(RuntimeException ex){System.err.println("[ISEKAI58] Restore failed: "+ex);}
 }
 static PactCosmeticAuthority.Entry entry(ServerPlayer p,String code){
  var normal=allowed.get(code);if(normal!=null)return normal;
  if(p==null||p.m_20194_()==null)return null;var s=p.m_20194_();
  return (PactCosmeticPrivateProfile.enabled(s.m_6982_(),s.m_129797_(),s.m_6846_().m_11311_())||PactPrivateGateway.allowed(p))?personal.get(code):null;
 }
 static boolean ysm(ServerPlayer p){
  // Native YSM must be configured to prevent bypassing the ISEKAI shop.
  // No automatic modifications to an existing world/server configuration.
  if(p==null||p.m_20194_()==null||selector(p)==null||p.m_20194_().m_6846_().m_11259_(p.m_20148_())!=p)return false;
  try{
   Path cfg=p.m_20194_().m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).resolve("serverconfig/yes_steve_model-server.toml");
   if(!Files.isRegularFile(cfg)||Files.size(cfg)>128*1024||!Files.readString(cfg).matches("(?s).*?(?m:^\\s*CanSwitchModel\\s*=\\s*false\\s*(?:#.*)?$).*"))return false;
  }catch(Exception ex){return false;}

  return ModList.get().isLoaded("yes_steve_model") && p.m_20194_()!=null &&
  p.m_20194_().m_129892_().m_82094_().getRoot().getChild("ysm")!=null;
 }
 static boolean safe(ServerPlayer p){return p!=null&&p.m_6084_()&&!p.m_5833_()&&p.m_20194_()!=null;}
 static boolean command(ServerPlayer p,String action){
  if(!ysm(p))return false;
  // Player name is derived only from the authenticated sender (YSM player-only
  // argument rejects literal UUIDs). Ownership and current-player checks still use UUID. Model IDs
  // come exclusively from the validated server configuration.
  return p.m_20194_().m_129892_().m_230957_(p.m_20194_().m_129893_().m_81324_(),action)>0;
 }
 static String selector(ServerPlayer p){String name=p.m_36316_().getName();return name!=null&&name.matches("[A-Za-z0-9_]{1,16}")?name:null;}
 // YSM auth and set can return success even for an absent model. Use the native
 // completion catalog to verify the exact loaded ID without changing a player's appearance.
 static Set<String> loadedModels(ServerPlayer p){
  if(!ysm(p))return Set.of();
  try{
   var dispatcher=p.m_20194_().m_129892_().m_82094_();
   var parsed=dispatcher.parse("ysm auth "+selector(p)+" add ",p.m_20194_().m_129893_());
   var suggestions=dispatcher.getCompletionSuggestions(parsed).getNow(null);
   if(suggestions==null||suggestions.getList().size()>10000)return Set.of();
   var ids=new HashSet<String>();
   for(var item:suggestions.getList()){
    String id=item.getText();
    if(id.length()>=2&&id.charAt(0)=='"'&&id.charAt(id.length()-1)=='"')id=id.substring(1,id.length()-1);
    if(id.matches("[A-Za-z0-9_./-]{1,100}")&&!id.contains("..")&&!id.startsWith("/"))ids.add(id);
   }
   return Set.copyOf(ids);
  }catch(RuntimeException e){return Set.of();}
 }
 // The configured ID is strictly validated; quoting also supports nested YSM IDs.
 static String modelArgument(PactCosmeticAuthority.Entry e){return "\""+e.modelId()+"\"";}
 static boolean authorize(ServerPlayer p,PactCosmeticAuthority.Entry e){return command(p,"ysm auth "+selector(p)+" add "+modelArgument(e));}
 static boolean wear(ServerPlayer p,PactCosmeticAuthority.Entry e){
  // Never force ignore_auth, never grant every model.
  return command(p,"ysm model set "+selector(p)+" "+modelArgument(e)+" -")&&command(p,"ysm model disable "+selector(p)+" false");
 }
 static boolean owned(CompoundTag w,String code){return new Journey(w).read(PactCosmeticAuthority.ownershipKey(code)).signum()>0;}
 static long availableMask(ServerPlayer p){long mask=0;var loaded=loadedModels(p);var list=PactCosmeticCatalog.models();for(int i=0;i<list.size();i++){var entry=entry(p,list.get(i).code());if(entry!=null&&loaded.contains(entry.modelId()))mask|=1L<<i;}return mask;}
 static long ownedMask(ServerPlayer p){long mask=0;var list=PactCosmeticCatalog.models();var w=PactGift3.wallet(p);for(int i=0;i<list.size();i++)if(owned(w,list.get(i).code()))mask|=1L<<i;return mask;}
 static final class DetachedWallet implements PactCosmeticAuthority.Wallet{
  final Journey j;DetachedWallet(CompoundTag w){j=new Journey(w);}
  public BigInteger balance(){return j.coin();}
  public boolean owned(String key){return j.read(key).signum()>0;}
  public void setBalance(BigInteger b){j.save("coin",b);}
  public void setOwned(String key,boolean value){j.save(key,value?BigInteger.ONE:BigInteger.ZERO);}
 }
 static boolean purchaseReady(){return !saved||System.nanoTime()-lastSave>=2_000_000_000L;}
 @SubscribeEvent public static void purchaseTick(net.minecraftforge.event.TickEvent.ServerTickEvent e){
  if(e.phase==net.minecraftforge.event.TickEvent.Phase.END)PactCosmeticNet.drain(e.getServer());
 }
 @SubscribeEvent public static void purchaseLogout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)PactCosmeticNet.disconnected(p);
 }
 static String buy(ServerPlayer p,int index){
  if(!safe(p)||index<0||index>=PactCosmeticCatalog.models().size())return "UNAVAILABLE";
  var m=PactCosmeticCatalog.models().get(index);var entry=entry(p,m.code());
  if(entry==null||!loadedModels(p).contains(entry.modelId()))return "UNAVAILABLE";
  var before=PactGift3.wallet(p);if(owned(before,m.code()))return "OWNED";
  if(saved&&System.nanoTime()-lastSave<2_000_000_000L)return "BUSY"; // avoid repeated global saves
  var copy=before.m_6426_();var result=PactCosmeticAuthority.purchase(new DetachedWallet(copy),entry,true);
  if(result!=PactCosmeticAuthority.Result.PURCHASED)return result.name();
  // One root swap includes both coin and ownership. Persist before issuing
  // external entitlement; if authorization fails restore the prior root.
  try{
   PactGift3.save(p,copy);p.m_20194_().m_6846_().m_11302_();lastSave=System.nanoTime();saved=true;
   if(!authorize(p,entry)||!loadedModels(p).contains(entry.modelId())){command(p,"ysm auth "+selector(p)+" remove "+modelArgument(entry));PactGift3.save(p,before);p.m_20194_().m_6846_().m_11302_();return "UNAVAILABLE";}
   return "PURCHASED";
  }catch(RuntimeException ex){
   PactGift3.save(p,before);try{p.m_20194_().m_6846_().m_11302_();}catch(RuntimeException ignored){}
   return "ERROR";
  }
 }
 static String equip(ServerPlayer p,int index){
  if(!safe(p)||index<0||index>=PactCosmeticCatalog.models().size())return "UNAVAILABLE";
  var m=PactCosmeticCatalog.models().get(index);var entry=entry(p,m.code());
  if(entry==null||!owned(PactGift3.wallet(p),m.code())||!loadedModels(p).contains(entry.modelId()))return "UNAVAILABLE";
  // Reassert YSM access only for an owned, loaded model. Existing grants may return zero.
  authorize(p,entry);
  if(wear(p,entry)||authorize(p,entry)&&wear(p,entry))return remember(p,m.code());
  return "UNAVAILABLE";
 }
 static String reset(ServerPlayer p){return safe(p)&&command(p,"ysm model disable "+selector(p)+" true")?remember(p,""):"UNAVAILABLE";}
}

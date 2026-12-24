package vn.isekai;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.random.RandomGenerator;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** All economic mutation takes place on the authoritative server thread. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreasure {
 static final String LEDGER="ikTreasureLedger0323";
 static final Path CONFIG=Path.of("treasure.txt");
 static TreasureConfig.Reload config=new TreasureConfig.Reload();
 static boolean enabled=true;
 @SubscribeEvent public static void start(ServerStartingEvent event){
  config=new TreasureConfig.Reload();
  try{
   if(!Files.exists(CONFIG))Files.writeString(CONFIG,TreasureConfig.DEFAULT,StandardOpenOption.CREATE_NEW);
   enabled=config.reload(CONFIG);
  }catch(IOException ex){enabled=false;System.err.println("ISEKAI treasure configuration: "+ex);}
 }
 static TreasureConfig.Definition definition(String key){
  if(!enabled)throw new IllegalArgumentException("Hệ thống rương chưa sẵn sàng");
  var d=config.current().get(key);
  if(d==null)throw new IllegalArgumentException("Loại rương không tồn tại");
  return d;
 }
 static TreasureLedger book(UUID owner,CompoundTag w)throws IOException{
  if(w.m_128441_(LEDGER)&&!w.m_128425_(LEDGER,7))throw new IOException("Invalid ledger type");
  return TreasureLedger.decode(owner,w.m_128463_(LEDGER));
 }
 static TreasureLedger live(ServerPlayer p)throws IOException{return book(p.m_20148_(),PactGift3.wallet(p));}
 static void save(CompoundTag w,TreasureLedger ledger)throws IOException{w.m_128382_(LEDGER,ledger.encode());}
 static UUID issue(ServerPlayer p,String source,String key)throws IOException{return issue(p,source,key,false);}
 static UUID issue(ServerPlayer p,String source,String key,boolean drop)throws IOException{
  UUID owner=p.m_20148_();var w=PactGift3.wallet(p);var l=book(owner,w);
  int prior=l.size();
  UUID id=l.issue(source,definition(key));
  if(l.size()==prior)return id;
  var list=PactGift3.inbox(w).m_6426_();
  if(!drop&&list.size()<PactGift3.MAIL_CAP)list.add(TreasureToken.make(owner,id,l.view(id).definition()).m_41739_(new CompoundTag()));
  byte[] encoded=l.encode();
  w.m_128365_(PactGift3.INBOX,list);w.m_128382_(LEDGER,encoded);PactGift3.save(p,w);PactGift3.deliver(p);
  return id;
 }
 static List<TreasureLedger.Option> confirm(ServerPlayer p,UUID id,RandomGenerator random)throws IOException{
  var w=PactGift3.wallet(p).m_6426_();var l=book(p.m_20148_(),w);
  var options=l.reveal(p.m_20148_(),id,random,TreasureItems::materialize);
  save(w,l);PactGift3.save(p,w);return options;
 }
 static boolean claim(ServerPlayer p,UUID id,int choice)throws IOException{
  UUID owner=p.m_20148_();var w=PactGift3.wallet(p).m_6426_();var l=book(owner,w);
  var record=l.view(id);if(record.claimed()>=0)return false;
  if(choice<0||choice>=record.options().size())throw new IllegalArgumentException("Lựa chọn không hợp lệ");
  var reward=TreasureItems.decode(record.options().get(choice).payload());
  var inv=p.m_150109_();int tokenSlot=-1;
  // The token itself opens a slot for the reward, even with a full inventory.
  for(int slot=0;slot<41;slot++)if(id.equals(TreasureToken.id(inv.m_8020_(slot),owner))){tokenSlot=slot;break;}
  var list=PactGift3.inbox(w);boolean toMail=tokenSlot<0;
  if(toMail&&list.size()>=PactGift3.MAIL_CAP)return false;
  if(l.claim(owner,id,choice,true).isEmpty())return false;
  if(toMail)list.add(reward.m_41739_(new CompoundTag()));
  // Delete any duplicate matching tokens still in gift mail; they are inert after claim.
  for(int i=list.size()-1;i>=0;i--)if(id.equals(TreasureToken.id(ItemStack.m_41712_(list.m_128728_(i)),owner)))list.remove(i);
  w.m_128365_(PactGift3.INBOX,list);save(w,l);
  // Player inventory, receipt and mailbox reside in the same player.dat save.
  if(tokenSlot>=0)inv.m_6836_(tokenSlot,reward);
  for(int slot=0;slot<41;slot++)if(slot!=tokenSlot&&id.equals(TreasureToken.id(inv.m_8020_(slot),owner)))inv.m_6836_(slot,ItemStack.f_41583_);
  PactGift3.save(p,w);if(toMail)PactGift3.deliver(p);
  return true;
 }
 static void rightClick(ServerPlayer p,ItemStack token){
  UUID id=TreasureToken.id(token,p.m_20148_());
  if(id==null){PactGift3.send(p,"Rương không thuộc về bạn.");return;}
  try{
   var r=live(p).view(id);
   if(r.claimed()>=0){PactGift3.send(p,"Rương đã nhận.");return;}
   TreasureNet.preview(p,id);
  }catch(IOException|IllegalArgumentException e){PactGift3.send(p,"Rương không hợp lệ.");}
 }
 static void earned(ServerPlayer p,String source,String definition){
  try{
   int before=live(p).size();
   issue(p,source,definition);
   if(live(p).size()>before)PactGift3.send(p,"§6Bạn nhận được Rương Báu Dị Giới! Chuột phải để mở.");
  }catch(IOException|IllegalArgumentException ex){
   // Keep an earned pending record if an administrator must fix config or a full history.
   var w=PactGift3.wallet(p);var pending=PactGift.child(w,"ikTreasurePending0323");
   if(pending.m_128440_()<1024){pending.m_128359_(source,definition);w.m_128365_("ikTreasurePending0323",pending);PactGift3.save(p,w);}
   System.err.println("ISEKAI treasure issue pending "+source+": "+ex);
  }
 }
 static void earnedDrop(ServerPlayer p,net.minecraft.world.entity.LivingEntity mob,String source,String key){
  try{
   int before=live(p).size();UUID id=issue(p,source,key,true);
   if(live(p).size()==before)return;
   // Entitlement is persistent before a physical token is spawned. A token
   // destroyed or left on the ground is recoverable via /treasuremail.
   TreasurePersistence.flush(p);
   var item=TreasureToken.make(p.m_20148_(),id,live(p).view(id).definition());
   var entity=new net.minecraft.world.entity.item.ItemEntity(mob.m_9236_(),mob.m_20185_(),mob.m_20186_()+.5,mob.m_20189_(),item);
   entity.m_266426_(p.m_20148_());entity.m_32060_();
   if(!p.m_284548_().m_7967_(entity)){recoverTokens(p);PactGift3.send(p,"Rương đã được chuyển vào kho quà.");}
   else PactGift3.send(p,"§6Quái đã rơi Rương Báu Dị Giới dành riêng cho bạn!");
  }catch(IOException|IllegalArgumentException ex){
   // Preserve earned token via the existing receipt if possible; never reroll a chest.
   earned(p,source,key);
   try{recoverTokens(p);}catch(IOException|IllegalArgumentException ignored){}
  }
 }
 static void retry(ServerPlayer p){
  var w=PactGift3.wallet(p);var pending=PactGift.child(w,"ikTreasurePending0323");
  for(String source:new ArrayList<>(pending.m_128431_()))try{issue(p,source,pending.m_128461_(source));pending.m_128473_(source);}catch(IOException|IllegalArgumentException ignored){}
  w.m_128365_("ikTreasurePending0323",pending);PactGift3.save(p,w);
 }
 @SubscribeEvent public static void login(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
  if(event.getEntity() instanceof ServerPlayer p)retry(p);
 }
 static int recoverTokens(ServerPlayer p)throws IOException{
  var owner=p.m_20148_();var w=PactGift3.wallet(p);var l=book(owner,w);
  var bag=PactGift3.inbox(w).m_6426_();var found=new HashSet<UUID>();
  for(int i=0;i<41;i++){var id=TreasureToken.id(p.m_150109_().m_8020_(i),owner);if(id!=null)found.add(id);}
  for(var row:bag){var id=TreasureToken.id(ItemStack.m_41712_((CompoundTag)row),owner);if(id!=null)found.add(id);}
  int count=0;
  for(var r:l.visible())if(!found.contains(r.id())&&bag.size()<PactGift3.MAIL_CAP&&count<16){
   bag.add(TreasureToken.make(owner,r.id(),r.definition()).m_41739_(new CompoundTag()));count++;
  }
  w.m_128365_(PactGift3.INBOX,bag);PactGift3.save(p,w);PactGift3.deliver(p);return count;
 }
 @SubscribeEvent public static void commands(RegisterCommandsEvent event){
  var d=event.getDispatcher();
  d.register(Commands.m_82127_("treasuremail").executes(c->{var p=c.getSource().m_81375_();try{
    retry(p);int n=recoverTokens(p);PactGift3.send(p,"Đã khôi phục "+n+" rương chưa nhận. Rương trùng mã chỉ mở được một lần.");return 1;
   }catch(IOException|IllegalArgumentException ex){PactGift3.send(p,"Không thể khôi phục rương. Báo quản trị viên.");return 0;}}));
  d.register(Commands.m_82127_("treasurereload").requires(src->src.m_6761_(3)).executes(c->{
   try{
    boolean ok=config.reload(CONFIG);if(ok)enabled=true;
    c.getSource().m_288197_(()->Component.m_237113_(ok?"Đã tải cấu hình rương. Rương cũ không đổi.":"Cấu hình lỗi; giữ cấu hình đang dùng."),false);
    return ok?1:0;
   }catch(IOException ex){return 0;}
  }));
 }
 private PactTreasure(){}
}

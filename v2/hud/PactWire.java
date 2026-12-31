package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;

@Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
public class PactWire {
 static SimpleChannel channel;
 private static final Map<Object,PactUiInput.Rates> uiRates=Collections.synchronizedMap(new WeakHashMap<>());
 private static int skillSerial;
 static boolean requestUi(PactUiInput.Request request){if(channel==null||request==null||!request.valid())return false;channel.sendToServer(request);return true;}
 static void requestAtlas(int tab,int serial){requestUi(new PactUiInput.Request(PactUiInput.ATLAS,tab,serial,0,0));}
 static void requestSkill(int slot){skillSerial=skillSerial==Integer.MAX_VALUE?1:skillSerial+1;requestUi(new PactUiInput.Request(PactUiInput.SKILL,slot,skillSerial,0,0));}
 static boolean uiCurrent(ServerPlayer p,Object connection){
  if(p==null||connection==null||p.f_8906_!=connection)return false;
  var server=p.m_20194_();return server!=null&&server.m_6846_().m_11259_(p.m_20148_())==p;
 }
 private static boolean allowUi(Object connection,PactUiInput.Request request){
  if(connection==null||request==null||!request.valid())return false;
  PactUiInput.Rates rates; synchronized(uiRates){rates=uiRates.computeIfAbsent(connection,k->new PactUiInput.Rates());}
  return rates.allow(request,System.nanoTime());
 }

 static volatile boolean shadowHolding;
 static void shadow(ServerPlayer viewer,int entityId,UUID playerId,boolean hide){
  if(channel!=null&&viewer.f_8906_!=null)
   channel.send(PacketDistributor.PLAYER.with(()->viewer),new Book("~v"+entityId+"|"+(hide?"1":"0")+"|"+playerId));
 }
 static void shadowHold(ServerPlayer p,boolean hold){
  if(channel!=null&&p.f_8906_!=null)
   channel.send(PacketDistributor.PLAYER.with(()->p),new Book(hold?"~u1":"~u0"));
 }

 private static int nextScene;
 private static final Map<ServerPlayer,Integer> shadowSceneIds=new WeakHashMap<>();
 private static final Map<ServerPlayer,List<ServerPlayer>> shadowAudience=new WeakHashMap<>();
 static void shadowScene(ServerPlayer p,boolean on,int ticks){
  if(channel==null||p.f_8906_==null)return;
  Integer id;
  if(on){
   nextScene=nextScene==Integer.MAX_VALUE?1:nextScene+1;
   shadowSceneIds.put(p,nextScene);id=nextScene;
  }else id=shadowSceneIds.remove(p);
  if(id!=null)channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~y"+id+"|"+(on?"1|"+ticks:"0|0")));
  List<ServerPlayer> recipients;
  String avatar="~w"+p.m_19879_();
  if(on){
   var look=p.m_20154_();double angle=Math.atan2(look.f_82481_,look.f_82479_)+Math.PI;
   avatar+="|"+ticks+"|"+p.m_20185_()+"|"+p.m_20186_()+"|"+p.m_20189_()+"|"+angle;
   recipients=p.m_284548_().m_6907_().stream().filter(q->p.m_20280_(q)<=4096&&PactEncounter.room(q)==PactEncounter.room(p)&&(q==p||Pact.n(q,"fps")==0)).toList();
   shadowAudience.put(p,recipients);
  }else{
   avatar+=ticks<0?"|-1":"|0";
   recipients=shadowAudience.remove(p);
  }
  if(recipients!=null)for(var q:recipients)if(q.f_8906_!=null)
   channel.send(PacketDistributor.PLAYER.with(()->q),new Book(avatar));
 }
 record Motion(int actor,int pose){}
 static final ArrayDeque<Motion> motions=new ArrayDeque<>();
 static void move(ServerPlayer p,int pose){
  for(var q:all())if(near(p,q,24)&&(p==q||n(q,"fps")==0))channel.send(PacketDistributor.PLAYER.with(()->q),new Motion(p.m_19879_(),pose));
 }
 static volatile int[] activeSkillSeconds=new int[5];
 private static final Map<ServerPlayer,String> skillEffectSent=new WeakHashMap<>();
 static boolean hasSkillEffectFrame(ServerPlayer p){return skillEffectSent.containsKey(p);}
 static void clearSkillEffects(ServerPlayer p){
  if(skillEffectSent.remove(p)!=null&&channel!=null&&p.f_8906_!=null)
   channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~d0,0,0,0,0"));
 }
 static void syncSkillEffects(ServerPlayer p){
  if(channel==null||p.f_8906_==null)return;
  if(n(p,"hud")!=1||PactJobCombat.kit(p)==null){clearSkillEffects(p);return;}
  var frame=new StringJoiner(",");boolean any=false;
  for(int physical=0;physical<5;physical++){
   int slot=PactJobCombat.bound(p,physical)-1;
   long ticks=!PactJobCombat.shadow(p)?PactCareerRuntime.effectTicks(p,slot):switch(slot){
    case 0->PactShadowVeil.effectTicks(p);
    case 2->PactShadowDash.effectTicks(p);
    case 3->PactShadowMark.effectTicks(p);
    case 4->PactShadowUltimate.effectTicks(p);
    default->0;
   };
   int seconds=PactSkillActiveHud.seconds(ticks);any|=seconds>0;frame.add(""+seconds);
  }
  if(!any){boolean changed=hasSkillEffectFrame(p);clearSkillEffects(p);if(changed)send(p);return;}
  String value=frame.toString();
  if(value.equals(skillEffectSent.put(p,value)))return;
  channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~d"+value));
  send(p);
 }
 record Book(String data){}
 static volatile String book;
 static int request;
 static long updated;
 static int next(){book=null;return request=request==Integer.MAX_VALUE?1:request+1;}
 static volatile String[] profile={};
 static String reward="";
 static long rewardUntil;
 static String prize="";
 static long reveal;
 static int palette;
 static boolean rare;
 static void prize(ServerPlayer player,String text,boolean rare){
  if(player.f_8906_==null||channel==null)return;
  int type=text.contains(" cao • ")?1:0;
  for(int i=0;i<3;i++)if(text.startsWith(Luck.name[5+i]))type=i+2;
  if(type<2&&!text.startsWith("#"))return;
  channel.send(PacketDistributor.PLAYER.with(()->player),new Book("%"+type+(rare?"1":"0")+text));
 }
 record Feature(int id,int serial){}
 private static final Map<Object,Long> giftRequests=Collections.synchronizedMap(new WeakHashMap<>());
 private static boolean allowGift(Object connection){
  if(connection==null)return false;long now=System.nanoTime();synchronized(giftRequests){Long old=giftRequests.get(connection);if(old!=null&&now-old<250_000_000L)return false;giftRequests.put(connection,now);return true;}
 }
 static int featureSerial;
 static volatile String featureReply;
 record Harbor(int key,int slot){}
 record TreeRequest(int op,int node,int revision,int quote,int serial){}
 record JobRequest(int op,int kit,int skill,int value){}
 static final PactSkillQuote.Client skillPurchase=new PactSkillQuote.Client();
 static void skillPurchaseResult(ServerPlayer p,int token,String text){
  if(token>0&&text!=null&&!text.isBlank()&&p.f_8906_!=null&&channel!=null)
   channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~K"+token+"|"+text));
 }
 static void jobRequest(int op,int kit,int skill,int value){
  if(channel!=null)channel.sendToServer(new JobRequest(op,kit,skill,value));
 }
 static volatile String treeReply;
 private static int treeSerial;
 static int nextTree(){treeReply=null;return treeSerial=treeSerial==Integer.MAX_VALUE?1:treeSerial+1;}

 static volatile int openTab=-1;
 static volatile String reply;
 static volatile String menuReply;
 static int menuSerial;
 static int nextMenu(){menuReply=null;return menuSerial=menuSerial==Integer.MAX_VALUE?1:menuSerial+1;}
 static void menuReceipt(ServerPlayer p,int serial,String body){
  if(serial>0&&p.f_8906_!=null&&channel!=null)
   channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~a"+serial+"|"+body));
 }
 static void feedback(ServerPlayer p,String text){
  if(Pact.menuCapture(p,text))return;
  if(p.f_8906_!=null&&channel!=null)channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~s"+text));
 }
 static final PactSkillPulse skillPulse=new PactSkillPulse();
 static final Map<ServerPlayer,long[]> skillSent=new WeakHashMap<>();
 static void skillFailure(ServerPlayer p,int slot,String text){
  if(slot<0||slot>5||p.f_8906_==null||channel==null)return;
  long now=System.nanoTime();
  var until=skillSent.computeIfAbsent(p,k->{
   long[] initial=new long[6];Arrays.fill(initial,Long.MIN_VALUE);return initial;
  });
  if(now<until[slot])return;
  until[slot]=now+PactSkillPulse.WINDOW;
  channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~k"+slot+"|"+text));
 }
 record PingPress(){}
 static final Map<net.minecraft.server.MinecraftServer,PactPing.Rates> pingSent=new WeakHashMap<>();
 static void requestMapPing(){if(channel!=null)channel.sendToServer(new PingPress());}
 static final PactPing.Client mapPings=new PactPing.Client();
 static void mapPing(ServerPlayer p){
  if(channel==null||p==null||p.f_8906_==null||p.m_20194_()==null)return;
  if(PactShadowVeil.active(p))return;
  var target=new net.minecraft.core.BlockPos[1];
  int decision=pingSent.computeIfAbsent(p.m_20194_(),k->new PactPing.Rates())
      .press(id(p),System.nanoTime(),()->(target[0]=Smart42.pick(p))!=null);
  if(decision!=0){
   if(decision>0)Isekai.bar(p,"Ping hồi sau "+decision+" giây");
   return;
  }
  var level=p.m_284548_();
  var coords=target[0];
  var mark=new PactPing.Mark(level.m_46472_().m_135782_().toString(),
      coords.m_123341_(),coords.m_123342_(),coords.m_123343_(),Signal40.tag(p.m_36316_().getName()));
  var packet=new Book("~p"+Smart42.encode(mark));
  for(var q:mates(p))if(q.f_8906_!=null&&q.m_284548_()==level)
   channel.send(PacketDistributor.PLAYER.with(()->q),packet);
 }
 static void receive(String value){
  if(value.startsWith("~C")){PactCollectionScreen.receive(value.substring(2));return;}
  if(value.startsWith("~K")){
   int split=value.indexOf('|');if(split>2&&split<13)try{
    skillPurchase.receipt(Integer.parseInt(value.substring(2,split)),value.substring(split+1));
   }catch(NumberFormatException ignored){}
   return;
  }
  if(value.startsWith("~H")){PactBossHudClient.accept(value.substring(2));return;}
  if(value.startsWith("~S")){PactStaffClient.pose(value.substring(2));return;}
  if(value.startsWith("~J")){PactGiftScreen.receive(value.substring(2));return;}
  if(value.startsWith("~Q")){PactAppraisalScreen.receive(value.substring(2));return;}
  if(value.startsWith("~h")){PactShadowFxClient.accept(value.substring(2));return;}
  if(value.startsWith("~B")){PactBossFxClient.accept(value.substring(2));return;}
  if(value.startsWith("~j")){if(Boolean.getBoolean("isekai.career0329.client"))System.out.println("CAREER0329 FX RECEIVED "+value);PactCareerVisualClient.accept(value.substring(2));return;}
  if(value.startsWith("~d")){activeSkillSeconds=PactSkillActiveHud.decode(value.substring(2));return;}
  if(value.startsWith("~w")){PactShadowAvatar.accept(value.substring(2));return;}
  if(value.startsWith("~y")){PactShadowSceneClient.receive(value.substring(2));return;}
  if(value.startsWith("~v")){PactShadowVeilClient.receive(value.substring(2));return;}
  if(value.equals("~u1")||value.equals("~u0")){shadowHolding=value.equals("~u1");return;}
  if(value.startsWith("~p")){mapPings.receive(Smart42.decode(value.substring(2)),System.nanoTime());return;}
  if(value.startsWith("~t")){if(value.startsWith("~t"+treeSerial+"|"))treeReply=value.substring(2);return;}
  if(value.startsWith("~k")&&value.length()>4&&value.charAt(3)=='|'&&value.charAt(2)>='0'&&value.charAt(2)<='5'){
   skillPulse.reject(value.charAt(2)-'0',value.substring(4),System.nanoTime());return;
  }
  if(value.startsWith("~a")){String prefix="~a"+menuSerial+"|";if(menuSerial>0&&value.startsWith(prefix))menuReply=value.substring(prefix.length());return;}
  if(value.startsWith("~s")){reply=value.substring(2);return;}
  if(value.startsWith("~8")){PactHarborScreen.receive(value.substring(2));return;}
  if(value.startsWith("&")){featureReply=value.substring(1);return;}
  if(value.matches("@atlas([1-9]|1[0-2])")){openTab=Integer.parseInt(value.substring(6));return;}
  if(value.startsWith("%")&&value.length()>3&&value.charAt(1)>='0'&&value.charAt(1)<='4'){
   palette=value.charAt(1)-48;rare=value.charAt(2)=='1';prize=value.substring(3);reveal=System.nanoTime();
   return;
  }
  if(!value.startsWith("!")){
   String prefix=request+":";
   if(value.startsWith(prefix))book=value.substring(prefix.length());
   return;
  }
  var next=value.substring(1).split("\n",-1);
  if(next.length<5)return;
  int currentReward=next.length>11?Pact.num(next[11]):-1,previousReward=profile.length>11?Pact.num(profile[11]):-1;
  if(previousReward>=0&&currentReward>previousReward){
   reward=next[1];rewardUntil=System.nanoTime()+3000000000L;
  }
  profile=next;updated=System.nanoTime();
 }
 record Frame(String data){}
 static volatile String[] lines={};
 static volatile long received;
 static final Map<UUID,String> cache=new HashMap<>();
 record GearArrow(UUID arrow,int family,int grade){}
 record GearImpact(int actor,String dimension,int family,int grade,boolean magic,double x,double y,double z,double yaw){}
 record WeaponPress(){}
 record NormalPress(boolean offhand,int family,int grade){}
 record StaffPress(int family,int grade){}
 record StaffUltimate(int family,int grade,double x,double y,double z){}
 static void requestStaffUltimate(int family,int grade,net.minecraft.world.phys.Vec3 at){if(channel!=null)channel.sendToServer(new StaffUltimate(family,grade,at.f_82479_,at.f_82480_,at.f_82481_));}
 static void requestStaff(int family,int grade){if(channel!=null)channel.sendToServer(new StaffPress(family,grade));}
 static void requestNormal(boolean offhand,int family,int grade){if(channel!=null)channel.sendToServer(new NormalPress(offhand,family,grade));}
 private static final Map<Object,Long> normalRequests=Collections.synchronizedMap(new WeakHashMap<>());
 static boolean allowNormal(Object connection){if(connection==null)return false;long now=System.nanoTime();synchronized(normalRequests){Long before=normalRequests.get(connection);if(before!=null&&now-before<70_000_000L)return false;normalRequests.put(connection,now);return true;}}
 static void requestWeapon(){if(channel!=null)channel.sendToServer(new WeaponPress());}
 @SubscribeEvent public static void setup(FMLCommonSetupEvent e){
  channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("isekai:pact61"),()->"213","213"::equals,"213"::equals);
  TreasureNet.register(channel);
  channel.registerMessage(19,StaffUltimate.class,(f,b)->{b.m_130130_(f.family());b.m_130130_(f.grade());b.writeDouble(f.x());b.writeDouble(f.y());b.writeDouble(f.z());},b->new StaffUltimate(b.m_130242_(),b.m_130242_(),b.readDouble(),b.readDouble(),b.readDouble()),(f,c)->{
   var ctx=c.get();var p=ctx.getSender();Object conn=p==null?null:p.f_8906_;
   if(PactStaffSpell.available(f.family(),f.grade())&&allowNormal(conn))ctx.enqueueWork(()->{if(uiCurrent(p,conn))PactStaffMagic.ultimate(p,f.family(),f.grade(),f.x(),f.y(),f.z());});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(18,StaffPress.class,(f,b)->{b.m_130130_(f.family());b.m_130130_(f.grade());},b->new StaffPress(b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();var p=ctx.getSender();Object conn=p==null?null:p.f_8906_;
   if(PactStaffSpell.available(f.family(),f.grade())&&allowNormal(conn))ctx.enqueueWork(()->{if(uiCurrent(p,conn))PactStaffMagic.cast(p,f.family(),f.grade());});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(17,NormalPress.class,(f,b)->{b.writeBoolean(f.offhand());b.m_130130_(f.family());b.m_130130_(f.grade());},b->new NormalPress(b.readBoolean(),b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();var p=ctx.getSender();Object conn=p==null?null:p.f_8906_;
   if(PactGearCatalog.valid(f.family(),f.grade())&&allowNormal(conn))ctx.enqueueWork(()->{if(uiCurrent(p,conn))PactGearCombat.normalPress(p,f.offhand(),f.family(),f.grade());});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(14,PactGiftUi.Request.class,(r,b)->{b.m_130130_(r.op());b.m_130130_(r.serial());b.m_130072_(r.code(),48);},
   b->new PactGiftUi.Request(b.m_130242_(),b.m_130242_(),b.m_130136_(48)),(r,c)->{
    var ctx=c.get();var p=ctx.getSender();Object connection=p==null?null:p.f_8906_;
    if(r.valid()&&allowGift(connection))ctx.enqueueWork(()->{if(uiCurrent(p,connection)){
     String result;String state;
     try{
      result=switch(r.op()){case 0->"Mã nhận một lần";case 1->PactGift3.perform(p,r.code());case 2->"Đã lấy "+PactGift3.deliver(p)+" vật phẩm";default->"Thao tác không hợp lệ";};
      state=PactGift3.state(p);
     }catch(RuntimeException ex){result="Không thể mở hộp thư. Hãy báo quản trị viên.";state="";}
     channel.send(PacketDistributor.PLAYER.with(()->p),new Book("~J"+r.serial()+"|"+result+"|"+state));
    }});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(13,PactUiInput.Request.class,(f,b)->{b.m_130130_(f.kind());b.m_130130_(f.a());b.m_130130_(f.b());b.m_130130_(f.c());b.m_130130_(f.d());},
   b->new PactUiInput.Request(b.m_130242_(),b.m_130242_(),b.m_130242_(),b.m_130242_(),b.m_130242_()),(f,c)->{
    var ctx=c.get();var p=ctx.getSender();Object connection=p==null?null:p.f_8906_;
    // Bound before scheduling server work; all state/eligibility/quote and
    // actual skill checks remain the existing authoritative Pact.action path.
    if(allowUi(connection,f))ctx.enqueueWork(()->{if(uiCurrent(p,connection))Pact.action(p,f.command());});
    ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(12,PactGearFxPlan.Cast.class,(f,b)->{b.m_130130_(f.kind());b.m_130130_(f.actor());b.m_130072_(f.dimension(),128);b.m_130130_(f.family());b.m_130130_(f.grade());b.writeBoolean(f.charged());b.writeDouble(f.x());b.writeDouble(f.y());b.writeDouble(f.z());b.writeDouble(f.yaw());b.writeDouble(f.dx());b.writeDouble(f.dy());b.writeDouble(f.dz());},
   b->new PactGearFxPlan.Cast(b.m_130242_(),b.m_130242_(),b.m_130136_(128),b.m_130242_(),b.m_130242_(),b.readBoolean(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactGearClient.receiveCast(f));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(10,GearImpact.class,(f,b)->{b.m_130130_(f.actor);b.m_130072_(f.dimension,128);b.m_130130_(f.family);b.m_130130_(f.grade);b.writeBoolean(f.magic);b.writeDouble(f.x);b.writeDouble(f.y);b.writeDouble(f.z);b.writeDouble(f.yaw);},
   b->new GearImpact(b.m_130242_(),b.m_130136_(128),b.m_130242_(),b.m_130242_(),b.readBoolean(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactGearClient.receiveImpact(new PactGearArrowState.Impact(f.actor,f.dimension,f.family,f.grade,f.magic,f.x,f.y,f.z,f.yaw)));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(9,GearArrow.class,(f,b)->{b.m_130077_(f.arrow);b.m_130130_(f.family);b.m_130130_(f.grade);},b->new GearArrow(b.m_130259_(),b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactGearClient.receiveArrow(f.arrow,f.family,f.grade));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(11,PactAppraisalShop.Frame.class,PactAppraisalShop::encode,PactAppraisalShop::decode,(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactAppraisalScreen.receive(f));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(8,WeaponPress.class,(f,b)->{},b->new WeaponPress(),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->{var p=ctx.getSender();if(p!=null&&PactGearCombat.cast(p))send(p);});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(7,JobRequest.class,(f,b)->{
   b.m_130130_(f.op);b.m_130130_(f.kit);b.m_130130_(f.skill);b.m_130130_(f.value);
  },b->new JobRequest(b.m_130242_(),b.m_130242_(),b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();var p=ctx.getSender();Object careerConnection=p==null?null:p.f_8906_;
   ctx.enqueueWork(()->{
    if(!uiCurrent(p,careerConnection)||!ctx.getNetworkManager().m_129536_()||f.op<0||f.op>6)return;
    if(f.op==5){skillPurchaseResult(p,f.value,PactJobCombat.purchaseQuote(p,f.kit,f.skill,f.value));send(p);return;}
    if(f.op==6){skillPurchaseResult(p,f.value,PactJobCombat.skillReceipt(p,f.value));return;}
    if(f.op>=3){if(PactShadowUltimate.holding(p)){
     if(f.op==3)PactShadowUltimate.release(p);else PactShadowUltimate.cancel(p);
     shadowHold(p,false);
    }return;}
    if(!free(p)||p.m_5803_()||p.f_36096_!=p.f_36095_){feedback(p,"Hiện chưa thể học hoặc gán chiêu.");return;}
    String result=f.op==2?PactJobCombat.resetCareer(p,f.kit):f.op==0?PactJobCombat.buy(p,f.kit,f.skill,f.value):
        PactJobCombat.bind(p,f.kit,f.skill,f.value)?"Đã gán chiêu.":"Chỉ gán chiêu đã học khi không giao tranh.";
    feedback(p,result);send(p);
   });ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(6,PingPress.class,(f,b)->{},b->new PingPress(),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->mapPing(ctx.getSender()));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(5,TreeRequest.class,(f,b)->{
   b.m_130130_(f.op);b.m_130130_(f.node);b.m_130130_(f.revision);b.m_130130_(f.quote);b.m_130130_(f.serial);
  },b->new TreeRequest(b.m_130242_(),b.m_130242_(),b.m_130242_(),b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->{
    var sender=ctx.getSender();
    if(sender==null||sender.f_8906_==null)return;
    String response=PactTreeServer.handle(sender,f.op,f.node,f.revision,f.quote,f.serial);
    if(response!=null)channel.send(PacketDistributor.PLAYER.with(()->sender),new Book("~t"+response));
   });ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(4,Harbor.class,(f,b)->{b.m_130130_(f.key);b.m_130130_(f.slot);},b->new Harbor(b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactHarbor.handle(ctx.getSender(),f.key,f.slot));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(3,Feature.class,(f,b)->{b.m_130130_(f.id);b.m_130130_(f.serial);},b->new Feature(b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactFeature.handle(ctx.getSender(),f.id,f.serial));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(2,Book.class,(f,b)->b.m_130072_(f.data,16384),b->new Book(b.m_130136_(16384)),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->{if(ctx.getNetworkManager().m_129536_())receive(f.data);});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(1,Motion.class,(f,b)->{b.m_130130_(f.actor);b.m_130130_(f.pose);},b->new Motion(b.m_130242_(),b.m_130242_()),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->{if(ctx.getNetworkManager().m_129536_()&&motions.size()<24)motions.add(f);});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  channel.registerMessage(0,Frame.class,(f,b)->b.m_130072_(f.data,2048),b->new Frame(b.m_130136_(2048)),(f,c)->{
   var ctx=c.get();ctx.enqueueWork(()->{if(!ctx.getNetworkManager().m_129536_())return;
    var frame=f.data.split("\n",-1);
    if(!f.data.isEmpty()&&frame.length<16)return;
    lines=frame;received=System.nanoTime();});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  Signal40.register();
 }
 static String snapshot(ServerPlayer p){
  if(n(p,"hud")!=1)return "";
  var s=new StringJoiner("\n");
  s.add(Math.round(p.m_21223_())+"/"+Math.round(p.m_21233_())).add(PactStatus.mp(p)).add(PactFlow.status(p));
  var kit=PactJobCombat.kit(p);
  for(int i=0;i<5;i++){
   int slot=PactJobCombat.bound(p,i)-1;
   boolean learned=PactJobCombat.active(p,slot);
   boolean echo=learned&&PactJobCombat.shadow(p)&&slot==2&&PactEvolution.repeat(p);
   s.add(echo?"Lướt lại • "+PactShadowCatalog.stats(2,PactJobCombat.rank(p,2)).mana()+" MP":learned?kit.skills().get(slot).name():"—");
   int cd=PactJobCombat.cooldown(p,slot);
   s.add(""+(echo?0:learned?cd:-1));
  }
  var r=runs.get(id(p));int m=n(p,"mission")-1;
  String rhythm=PactSaga.rhythm(p);
  String notice=!rhythm.isEmpty()?rhythm:n(p,"pin33")>0?PactAwake.goal(p):m>=0&&n(p,"due")>now()?PactField.title(m)+" "+n(p,"progress")+"/"+(goals[m%10]*(1+m/10))+" · "+(n(p,"due")-now())+"s":"";
  long weaponCd=(PactGearCombat.ready(p)+999)/1000;
  if(weaponCd>0||PactGearAffixes.family(PactGearCombat.selected(p))>0){long cd=weaponCd;notice="G "+(cd==0?"✓":cd+"s")+(notice.isBlank()?"":" • "+notice);}
  s.add(notice);
  var tower=PactEncounter.room(p);
  if(tower!=null){
   if(tower.chief==null){
    s.add(PactTowerView.hud(tower)+(tower.phase==0?" • P"+PactEncounter.saved(p,tower):""));
    s.add(""+Math.min(100,100*tower.phase/tower.plan.waves));
   }else{
   s.add(PactEncounter.hud(tower));s.add(""+PactBossHudServer.percent(tower.chief));
   }
   for(var uid:tower.party)if(!uid.equals(id(p))){
    var peer=p.m_20194_().m_6846_().m_11259_(uid);var fallen=PactRescue.down.get(uid);
    if(peer==null){
     var seat=PactReturn.away.get(uid);
     s.add(seat==null?"Mất kết nối":"⌛ "+seat.seconds()+"s "+seat.name());s.add("0");continue;
    }
    if(fallen!=null&&fallen.left>0){
     double a=Math.atan2(fallen.z-p.m_20189_(),fallen.x-p.m_20185_())-Math.toRadians(p.m_146908_()+90);
     String arrow=""+"↑↗→↘↓↙←↖".charAt(Math.floorMod((int)Math.round(a*4/Math.PI),8));
     s.add(arrow+Math.round(Math.sqrt(p.m_20275_(fallen.x,fallen.y,fallen.z)))+"m "+name(peer));
     s.add("-"+((fallen.left+19)/20));continue;
    }
    s.add((fallen==null?"":fallen.left>0?"✚ "+((fallen.left+19)/20)+"s ":"Xem ")+name(peer));
    s.add(""+Math.round(100*peer.m_21223_()/peer.m_21233_()));
   }
   return s.toString();
  }
  s.add(r==null?"":r.battle.hud(r));
  s.add(""+(r==null?0:r.type==8?r.gate:r.boss==null?100:Math.round(100*r.boss.m_21223_()/r.boss.m_21233_())));
  for(var q:mates(p))if(q!=p){
   double angle=Math.atan2(q.m_20189_()-p.m_20189_(),q.m_20185_()-p.m_20185_())-Math.toRadians(p.m_146908_()+90);
   String arrow=q.m_284548_()!=p.m_284548_()?"◇":""+"↑↗→↘↓↙←↖".charAt(Math.floorMod((int)Math.round(angle*4/Math.PI),8));
   var badge=PactJourney.title(q);
   s.add(arrow+(leader(q,false)?"★":"")+name(q)+" · "+(badge.isEmpty()?role(q):badge));s.add(""+(down.containsKey(id(q))?-Math.max(1,down.get(id(q))-sec):Math.round(100*q.m_21223_()/q.m_21233_())));
  }
  return s.toString();
 }
 static final Map<Object,Integer> lastFrameSecond=new WeakHashMap<>();
 static void send(ServerPlayer p){
  PactBossHudServer.sync(p);
  if(n(p,"hud")==1||PactStatus.watching(p))PactStatus.send(p,false);
  if(n(p,"hud")!=1&&!cache.containsKey(id(p)))return;
  if(channel==null||p.f_8906_==null)return;
  String value=snapshot(p);
  if(value.isEmpty()&&!cache.containsKey(id(p)))return;
  if(value.equals(cache.get(id(p)))&&lastFrameSecond.containsKey(p.f_8906_)&&
     (sec%4!=0||lastFrameSecond.get(p.f_8906_)==sec))return;
  lastFrameSecond.put(p.f_8906_,sec);
  if(value.isEmpty())cache.remove(id(p));else cache.put(id(p),value);
  channel.send(PacketDistributor.PLAYER.with(()->p),new Frame(value));
 }
}

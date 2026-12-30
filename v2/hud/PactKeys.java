package vn.isekai;
import net.minecraft.client.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactKeys {
 static final String[] actions={"menu 1","menu 3","menu 2","weapon","hud","menu 7","phim 1","phim 2","phim 3","phim 4","phim 5","ping","atlas","nova 1","nova 2","nova 3","nova 4"};
 static final KeyMapping[] keys=new KeyMapping[actions.length];
 static final int TOWER_TAB=20;
 static KeyMapping towerKey;
 static String towerBinding(){return towerKey==null?"'":towerKey.m_90863_().getString();}
 static String binding(int index){
  var key=keys[6+index];
  return key==null?String.valueOf("ZXCVI".charAt(index)):key.m_90863_().getString();
 }
 static String menuBinding(){var key=keys[12];return key==null?"N":key.m_90863_().getString();}
 @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
  String[] labels={"Kỹ năng","Nhiệm vụ","Tổ đội","Kỹ năng vũ khí","Bật/tắt HUD","Kho","Chiêu 1","Chiêu 2","Chiêu 3","Chiêu 4","Tuyệt kỹ","Đánh dấu","Tinh bàn","Lướt","Đỡ","Bùng nộ","Cứu trợ"};
  for(int i=0;i<keys.length;i++)e.register(keys[i]=new KeyMapping("Khế Ước • "+labels[i],PactKeyProfile.isekaiCode(labels[i]),"Isekai 3.0"));
  e.register(towerKey=new KeyMapping("Khế Ước • Tháp Vọng Tinh",net.minecraftforge.client.settings.KeyConflictContext.IN_GAME,net.minecraftforge.client.settings.KeyModifier.NONE,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,PactKeyProfile.isekaiCode("Tháp Vọng Tinh"),"Isekai 3.0"));
 }
 // Better Combat owns its actual combat swing lifecycle; register the public
 // callback once after its client setup, not the raw mouse input event.
 @SubscribeEvent public static void setupOrdinary(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){
  if(net.minecraftforge.fml.ModList.get().isLoaded("bettercombat"))e.enqueueWork(PactBetterCombatFx::install);
 }
 @Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
 public static final class Listen {
  private static final PactPingXaero pingMap=new PactPingXaero();
  @SubscribeEvent public static void menuFeedback(net.minecraftforge.client.event.ClientChatReceivedEvent.System e){
   if(!e.isOverlay()&&Minecraft.m_91087_().f_91080_ instanceof PactAtlas menu)
    menu.menuFlow.chat(e.getMessage().getString(),System.nanoTime());
   // Leave the chat event untouched.
  }
  @SubscribeEvent public static void cancelShadow(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered e){
   if(!PactWire.shadowHolding||!e.isUseItem())return;
   e.setSwingHand(false);e.setCanceled(true);
   PactWire.shadowHolding=false;PactWire.jobRequest(4,26,0,0);
  }
  @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST) public static void staffInput(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered e){
   if(!e.isAttack()&&!e.isUseItem()||PactWire.shadowHolding&&e.isUseItem())return;
   var mc=Minecraft.m_91087_();
   if(mc.f_91074_==null||mc.f_91080_!=null||mc.f_91073_==null)return;
   var item=mc.f_91074_.m_21205_();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
   // Claim before ordinary/Better Combat handlers. No sword swing, mining
   // or native use animation. Server validates the held item and cast state.
   if(!PactStaffSpell.available(f,g))return;
   e.setSwingHand(false);e.setCanceled(true);
   if(e.isAttack())PactWire.requestNormal(false,f,g);
   else if(e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND)PactWire.requestStaff(f,g);
  }
  @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void normalAttack(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered e){
   if(!e.isAttack())return;var mc=Minecraft.m_91087_();
   if(mc.f_91074_==null||mc.f_91080_!=null||mc.f_91073_==null)return;
   var item=mc.f_91074_.m_21205_();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
   if(PactStaffSpell.available(f,g))return;
   if(!PactOrdinaryInput.actual(true,PactGearCatalog.weapon(f)&&PactGearCatalog.valid(f,g),PactGearVisualProfile.bow(f),false,PactGearCatalog.hasNormalLaunch(f)))return;
   boolean better=net.minecraftforge.fml.ModList.get().isLoaded("bettercombat")&&PactBetterCombatFx.owns(item);
   boolean block=mc.f_91077_!=null&&mc.f_91077_.m_6662_()==net.minecraft.world.phys.HitResult.Type.BLOCK;
   if(!PactOrdinaryInput.vanilla(better,block))return;
   if(PactGearCatalog.hasNormalLaunch(f)){e.setSwingHand(true);e.setCanceled(true);}
   PactWire.requestNormal(false,f,g);
  }
  @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
   if(e.phase!=TickEvent.Phase.END)return;
   var mc=Minecraft.m_91087_();
   PactWire.skillPurchase.session(mc.m_91403_());
   if(mc.f_91073_==null||mc.m_91403_()==null){if(mc.m_91403_()==null)PactAtlas.forgetView();PactStaffClient.cancel();PactWire.shadowHolding=false;PactWire.activeSkillSeconds=new int[5];PactWire.reply=null;PactWire.menuReply=null;PactWire.featureReply=null;PactWire.mapPings.clear(pingMap);PactWire.skillPulse.clear();PactWire.openTab=-1;PactWire.next();PactWire.updated=0;PactWire.received=0;PactWire.nextTree();PactWire.nextMenu();PactWire.profile=new String[0];PactWire.reveal=0;PactWire.rewardUntil=0;PactWire.lines=new String[0];PactWire.motions.clear();return;}
   CelestialFxSettings.pollDefaultChord(mc);
   if(PactWire.openTab>0){
    int dest=PactWire.openTab;PactWire.openTab=-1;
    if(mc.f_91080_==null||mc.f_91080_ instanceof PactAtlas)PactAtlas.open(mc,dest);
   }
   while(!PactWire.motions.isEmpty()){
    var m=PactWire.motions.removeFirst();
    if(net.minecraftforge.fml.ModList.get().isLoaded("bettercombat"))PactMotion.show(mc.f_91073_.m_6815_(m.actor()),m.pose());
   }
   long now=System.nanoTime();
   int pendingSkill=PactWire.skillPurchase.query(now);
   if(pendingSkill>0)PactWire.jobRequest(6,0,0,pendingSkill);
   if(PactWire.mapPings.active()){
    var level=(net.minecraft.world.level.Level)(Object)mc.f_91073_;
    PactWire.mapPings.tick(level.m_46472_().m_135782_().toString(),now,pingMap);
    pingMap.distance((net.minecraft.world.entity.Entity)(Object)mc.f_91074_);
   }
   if(PactWire.shadowHolding&&keys[10]!=null&&!keys[10].m_90857_()){
    PactWire.shadowHolding=false;PactWire.jobRequest(3,26,0,0);
   }
   if(towerKey!=null){
    boolean clicked=false;while(towerKey.m_90859_())clicked=true;
    if(clicked&&mc.f_91080_==null&&mc.f_91074_!=null)
     PactAtlas.openFromKey(mc,TOWER_TAB,towerKey);
   }
   for(int i=0;i<keys.length;i++){
    var key=keys[i];if(key==null)continue;
    // Forge already matches the selected modifier; don't suppress a deliberate Alt binding.
    // Ordinary keys are still blocked under Alt, and the FX chord opens its screen
    // above this loop (or from the raw key listener), preventing a double action.
    boolean inGame=mc.f_91080_==null&&(!net.minecraft.client.gui.screens.Screen.m_96639_()||
      key.getKeyModifier()==net.minecraftforge.client.settings.KeyModifier.ALT);
    if(i>=6&&i<=10){
     boolean clicked=false;
     while(key.m_90859_())clicked=true;
     if(PactWire.skillPulse.press(i-5,key.m_90857_(),inGame&&clicked,now))PactWire.requestSkill(i-5);
    }else if(i==3){
     boolean clicked=false;while(key.m_90859_())clicked=true;if(!PactStaffClient.input(mc,key,inGame,clicked)&&inGame&&clicked)PactWire.requestWeapon();
    }else if(i==11){
     boolean clicked=false;
     while(key.m_90859_())clicked=true;
     if(inGame&&clicked)Wheel40.press();
    }else{
     boolean pressed=false;while(key.m_90859_())pressed=true;
     if(!inGame||!pressed)continue;
     if(i==12||i<4||i==5)PactAtlas.openFromKey(mc,i==12?0:actions[i].charAt(5)-48,key);
     else mc.m_91403_().m_246623_("khue "+actions[i]);
    }
   }
  }
 }
}

package vn.isekai;
import java.util.*;
import java.util.function.Function;
import java.lang.reflect.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerTargetGuardCheck {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static Mob create(ServerLevel l,String key){return (Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",key)).m_20615_(l);}
 static PiglinBrute brute(ServerLevel l,boolean tower){
  var m=(PiglinBrute)create(l,"piglin_brute");
  check(m!=null,"piglin brute");
  m.m_7678_(134.5,80,-4.5,0,0);
  if(tower){m.m_19880_().add("ik_foe");m.m_19880_().add("ik_role_RANGED");m.m_19880_().add("ik_room_991");}
  return m;
 }
 static int observed;static LivingChangeTargetEvent last;
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
 public static void observe(LivingChangeTargetEvent e){if(e.getEntity() instanceof PiglinBrute && e.getTargetType()==LivingChangeTargetEvent.LivingTargetType.BEHAVIOR_TARGET){observed++;last=e;}}
 static boolean behavior(ServerLevel l,PiglinBrute m,LivingEntity target)throws Exception{
  Method factory=Arrays.stream(StartAttacking.class.getDeclaredMethods()).filter(x->Modifier.isStatic(x.getModifiers())&&x.getParameterCount()==1&&x.getParameterTypes()[0]==Function.class&&BehaviorControl.class.isAssignableFrom(x.getReturnType())).findFirst().orElseThrow();
  factory.setAccessible(true);
  Function<PiglinBrute,Optional<? extends LivingEntity>> find=e->Optional.of(target);
  Object task=factory.invoke(null,find);
  var method=Arrays.stream(task.getClass().getMethods()).filter(x->x.getName().equals("m_22554_")&&x.getParameterCount()==3&&x.getReturnType()==boolean.class).findFirst().orElseThrow();
  method.setAccessible(true);
  return (Boolean)method.invoke(task,l,m,l.m_46467_());
 }
 @SubscribeEvent public static void started(ServerStartedEvent e){
  try{
   var l=Isekai.tower(e.getServer());check(l!=null,"tower");
   var m=brute(l,true);var target=create(l,"zombie");
   check(target!=null,"target");
   target.m_7678_(135.5,80,-4.5,0,0);
   var denied=new LivingChangeTargetEvent(m,target,LivingChangeTargetEvent.LivingTargetType.BEHAVIOR_TARGET);
   MinecraftForge.EVENT_BUS.post(denied);
   check(denied.isCanceled(),"tower behavior must cancel");
   var ordinary=new LivingChangeTargetEvent(m,target,LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
   MinecraftForge.EVENT_BUS.post(ordinary);
   check(ordinary.getNewTarget()==null&&!ordinary.isCanceled(),"ordinary target cleared not canceled");
   var plain=brute(l,false);
   var ok=new LivingChangeTargetEvent(plain,target,LivingChangeTargetEvent.LivingTargetType.BEHAVIOR_TARGET);
   MinecraftForge.EVENT_BUS.post(ok);
   check(!ok.isCanceled()&&ok.getNewTarget()==target,"ordinary behavior remains valid");
   int before=observed;
   check(!behavior(l,m,target),"actual StartAttacking denied");
   check(observed>before&&last!=null&&last.isCanceled(),"native event observed canceled");
   before=observed;
   check(behavior(l,plain,target),"actual unrelated behavior attacks");
   check(observed>before&&last!=null&&!last.isCanceled()&&last.getNewTarget()==target,"native valid target");
   System.out.println("TOWER PIGLIN BRUTE START ATTACKING NULL TARGET PASS");
   System.out.println("TOWER PROTECTION AND NORMAL AI PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("TOWER TARGET GUARD FAIL");}
 }
}

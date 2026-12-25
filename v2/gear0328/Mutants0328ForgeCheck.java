package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.champions.common.capability.ChampionCapability;
@Mod.EventBusSubscriber(modid="isekai")
public class Mutants0328ForgeCheck {
 static void req(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var s=e.getServer();var l=s.m_129783_();
  try{
   for(String kind:PactMutants.TYPES){
    var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("mutantmonsters",kind));
    req(type!=null,"registry "+kind);
    Mob m=(Mob)type.m_20615_(l);req(m!=null,"native construct "+kind);
    m.m_7678_(1000,80,1000,0,0);
    PactWild.prepare(l,m);
    req(PactWild.managed(m),"managed mutant "+kind);
    req(top.theillusivec4.champions.common.util.ChampionHelper.isValidChampionEntity(m),"whitelisted champion "+kind);
    var d=m.getPersistentData();d.m_128405_("rpgleveling_level",100);d.m_128405_(PactWild.STAR,2);d.m_128379_(PactWild.LEVEL_FINAL,true);
    float health=m.m_21233_();double attack=m.m_21133_(Attributes.f_22281_);
    MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(m,l));
    req(m.m_21233_()>health&&m.m_21133_(Attributes.f_22281_)>attack,"actual scaling "+kind);
    req(ChampionCapability.getCapability(m).resolve().orElseThrow().getServer().getRank().map(rank->rank.getTier()==0).orElse(false),"stars/champ separation "+kind);
    var grief=new EntityMobGriefingEvent(m);MinecraftForge.EVENT_BUS.post(grief);req(grief.getResult()==Event.Result.DENY,"grief denied "+kind);
    if(kind.equals("mutant_skeleton")){
     var arrow=new fuzs.mutantmonsters.world.entity.projectile.MutantArrow(l,m);
     MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(arrow,l));
     req(arrow.getPersistentData().m_128441_(PactWildRanged.MARK),"native ranged snapshot");
     var cow=(net.minecraft.world.entity.LivingEntity)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:cow")).m_20615_(l);
     var hit=new net.minecraftforge.event.entity.living.LivingHurtEvent(cow,m.m_269291_().m_269418_(arrow,m),6f);
     PactWildRanged.hurt(hit);
     req(hit.getAmount()>6,"actual range scaling "+hit.getAmount());
     System.out.println("MUTANT FORGE RANGED arrow 6 -> "+hit.getAmount());
    }
    System.out.println("MUTANT FORGE WILD "+kind+" hp "+health+" -> "+m.m_21233_()+" dmg "+attack+" -> "+m.m_21133_(Attributes.f_22281_));
   }
   var tower=Isekai.tower(s);
   var r=new Isekai.Room(7,new Stage(BigInteger.valueOf(100),false,false),false);
   r.phase=4;
   Isekai.at(tower,r,"forceload add ~-10 ~-10 ~10 ~10");
   String command="summon minecraft:zombie ~ ~ ~ {PersistenceRequired:1b,ForgeData:{rpgleveling_no_scale:1b},Tags:[\"ik_foe\",\"ik_room_7\",\"ik_elite\"],Health:180f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:180d},{Name:\"minecraft:generic.attack_damage\",Base:40d}]}";
   req(PactMutants.summon(tower,r,command,false,true,0)>0,"tower spawn");
   var mob=tower.m_6443_(Mob.class,new AABB(r.x-15,60,-15,r.x+15,100,15),PactMutants::towerElite);
   req(mob.size()==1,"one actual elite "+mob.size());
   req(mob.get(0).m_21233_()>=180&&mob.get(0).m_21133_(Attributes.f_22281_)>=40,"tower attributes");
   req(mob.get(0).getPersistentData().m_128451_("rpgleveling_level")==100,"real tower floor");
   System.out.println("MUTANT FORGE TOWER "+PactMutants.id(mob.get(0))+" hp="+mob.get(0).m_21233_());
   Isekai.clean(tower,r);Isekai.at(tower,r,"forceload remove ~-10 ~-10 ~10 ~10");
   System.out.println("MUTANTS0328 FULL FORGE PASS");
  }catch(Throwable t){System.out.println("MUTANTS0328 FULL FORGE FAIL");t.printStackTrace();}
 }
}

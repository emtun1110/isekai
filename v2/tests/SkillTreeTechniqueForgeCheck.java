package vn.isekai;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeTechniqueForgeCheck {
 static void verify(boolean test,String msg){if(!test)throw new AssertionError(msg);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   var srv=event.getServer();var level=srv.m_129783_();
   var p=new ServerPlayer(srv,level,new GameProfile(UUID.randomUUID(),"TreeTechProbe"));
   var fallback=new ServerPlayer(srv,level,new GameProfile(UUID.randomUUID(),"TreeTechPvp"));
   var zombie=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","zombie")).m_20615_(level);
   var ordinary=List.of(zombie);
   int[] ranks=new int[PactTreeBalance.COUNT];ranks[17]=1;
   for(int k=117;k<159;k++)ranks[k]=1;
   for(int k=301;k<350;k++)ranks[k]=1;
   var ledger=new CompoundTag();ledger.m_128405_("highest",510);ledger.m_128405_("revision",1);
   ledger.m_128359_("ranks",PactTreeTxn.encode(new PactTreeBalance.State(510,ranks,1)));
   Isekai.data(p).m_128365_("skill_tree_400_v1",ledger);
   verify(PactTreeTechnique.prepare(p,2,false,ordinary)==null&&PactTreeTechnique.prepare(p,4,true,ordinary)==null,"no support/ultimate");
   zombie.m_19880_().add("tower");
   verify(PactTreeTechnique.prepare(p,4,false,ordinary)==null,"tagged encounters cannot qualify");
   zombie.m_19880_().clear();
   var t=PactTreeTechnique.prepare(p,4,false,ordinary);
   verify(t!=null&&t.plan(8).paid()==8,"purchased real effects, no unearned discounts");
   for(int i=0;i<40;i++)t.landed(8);
   verify(t.plan(8).paid()==6,"credit earned only on accepted damage reduces later cost");
   PactTreeTechnique.debuff(t,p,zombie,"slowness",6,1);
   var slow=ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft","slowness"));
   verify(zombie.m_21124_(slow)!=null&&zombie.m_21124_(slow).m_19557_()>120,"Forge received actual extended vanilla effect");
   PactTreeEffects.ignorePvp(new net.minecraftforge.event.entity.living.LivingAttackEvent(fallback,p.m_269291_().m_269075_(p),1));
   verify(PactTreeTechnique.prepare(p,4,false,ordinary)==null,"PvP negates any reserve");
   System.out.println("SKILL TREE TECHNIQUE FORGE PASS");
  }catch(Throwable e){e.printStackTrace();System.out.println("SKILL TREE TECHNIQUE FORGE FAIL");}
 }
}

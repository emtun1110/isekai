package vn.isekai;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Only injected into the disposable real client/server smoke. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactEnergyClientServerQA {
 static boolean first;
 @SubscribeEvent public static void seed(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.energy.server"))return;
  for(var p:e.getServer().m_6846_().m_11314_())if(p.f_19797_%20==0&&p.m_36316_().getName().equals("ShieldQA")){
   Isekai.set(p,"job",0);Pact.set(p,"base",0);Pact.set(p,"job",0);Pact.set(p,"hud",1);Pact.set(p,"mana",31);
   // The disposable login receives a starter sword. Clear just its hands so
   // the historical no-profession equipment MP pulse cannot perturb the fixture.
   p.m_8061_(net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.item.ItemStack.f_41583_);
   p.m_8061_(net.minecraft.world.entity.EquipmentSlot.OFFHAND,net.minecraft.world.item.ItemStack.f_41583_);
   var regen=p.m_21204_().m_22146_(AttributeRegistry.MANA_REGEN.get());if(regen!=null)regen.m_22100_(0);
   var data=MagicData.getPlayerMagicData(p);data.setMana(50);
   if(!PactCharacterMana.spend(p,13)||PactCharacterMana.current(p)!=37||Pact.n(p,"mana")!=31)
    throw new AssertionError("real client seed did not preserve two independent pools");
   PactStatus.send(p,true);PactWire.send(p);
   if(!first){first=true;System.out.println("ENERGY REAL SERVER READY Mana=37 MP=31");}
  }
 }
}

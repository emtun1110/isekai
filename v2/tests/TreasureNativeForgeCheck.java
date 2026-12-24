package vn.isekai;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraft.world.item.ItemStack;

@Mod.EventBusSubscriber(modid="isekai")
public class TreasureNativeForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   int count=0;
   for(var e:TreasureRules.standard())for(int g=1;g<=(e.armor()?10:12);g++){
    var candidate=new TreasureLedger.Candidate(e,g);
    byte[] bytes=TreasureItems.materialize(candidate);
    ItemStack x;try{x=TreasureItems.decode(bytes);}catch(Exception failure){throw new AssertionError("Decode "+e+" grade="+g+" bytes="+bytes.length,failure);}
    check(PactGearAffixes.grade(x)==g,"actual grade "+e+" "+g);
    check(x.m_41613_()==1&&!x.m_41619_(),"single native item");
    check(PactGearAffixes.family(x)>0,"actual family");
    if(e.armor()){
     var actual=PactGearIdentity.key(x);
     String suffix=new String[]{"helmet","chestplate","leggings","boots"}[e.id()-33];
     check(actual.endsWith("_"+suffix),"armor slot "+actual+" expected "+suffix);
     check(Relics.tier(x)==g,"native relic");
    }else check(x.m_41783_().m_128451_("vtGear")==e.id(),"native tower line");
    count++;
   }
   check(count==424,"coverage");
   System.out.println("TREASURE NATIVE ITEMS FORGE PASS "+count);
  }catch(Throwable err){System.out.println("TREASURE NATIVE ITEMS FORGE FAIL");err.printStackTrace();}
 }
}

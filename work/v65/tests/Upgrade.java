package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

@Mod.EventBusSubscriber(modid="isekai")
public class Upgrade {
 @SubscribeEvent public static void start(ServerStartedEvent ev){
  try{
   var s=ev.getServer();
   var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(new UUID(62,61),"UpgradeTest"));
   var w=Pact.world(p);
   if(Boolean.getBoolean("seed64")){
    Star.put(p,"star",517);
    Pact.set(p,"base",2);Pact.set(p,"job",4);Pact.set(p,"s0.0",3);
    Pact.set(p,"ticket",413);Pact.set(p,"mission",5);Pact.set(p,"due",Star.now()+86400);Pact.set(p,"progress",11);
    w.m_128359_("g"+Star.id(p),"sampleGuild");
    var guild=Pact.group(p,true);
    guild.m_128405_("site",79);
    var item=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond")),7);
    if(!Pact.store(guild,item,9))throw new AssertionError("store");
    CompoundTag saved=new CompoundTag();p.m_20240_(saved);
    w.m_128365_("fixture62",saved);
    System.out.println("UPGRADE SEEDED");
   }else{
    p.m_20258_(w.m_128469_("fixture62"));
    var guild=Pact.group(p,true);
    if(Star.get(p,"star")!=517||Pact.job(p)!=3||Pact.rank(p,0)!=3||Pact.n(p,"base")!=2||
       Pact.n(p,"progress")!=11||Pact.n(p,"ticket")!=413||PactField.mission(p)!=4||
       guild.m_128451_("site")!=79||Pact.stored(guild)!=1||
       net.minecraft.world.item.ItemStack.m_41712_(guild.m_128469_("slot1")).m_41613_()!=7)throw new AssertionError("migration");
    System.out.println("UPGRADE PASS");
    for(int i=1;i<=17;i++)Pact.panel(p,i,true);
    System.out.println("ATLAS PASS 17 pages");
    if(w.m_128441_("fixture64")){
     p.m_20258_(w.m_128469_("fixture64"));
     if(Pact.n(p,"mode64")!=2||Pact.n(p,"count64_0")!=1||Pact.n(p,"ticket")!=413||
       Pact.n(p,"progress")!=11||guild.m_128451_("renown64")!=60||
       w.m_128451_("score64")!=1||w.m_128469_("players64").m_128451_(Pact.uuid(p))!=1)
       throw new AssertionError("reload");
     System.out.println("RELOAD64 PASS");
    }else{
     Pact.set(p,"mode64",2);PactJourney.daily(p);Pact.set(p,"count64_0",1);
     guild.m_128405_("renown64",60);
     PactJourney.start(w,Star.now(),2);
     PactJourney.point(w,Pact.uuid(p),PactJourney.kind(w),Star.now());
     CompoundTag saved=new CompoundTag();p.m_20240_(saved);w.m_128365_("fixture64",saved);
     System.out.println("DATA64 SAVED");
    }
   }
  }catch(Throwable t){System.out.println("UPGRADE FAIL "+t);t.printStackTrace();}
 }
}

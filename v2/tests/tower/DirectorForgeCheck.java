package vn.isekai;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class DirectorForgeCheck {
 @SubscribeEvent public static void start(ServerStartedEvent event){
  try{
   var server=event.getServer();var tower=Isekai.tower(server);
   class Ally extends ServerPlayer{
    boolean shift;
    Ally(int i){super(server,tower,new GameProfile(UUID.randomUUID(),"Director"+i));}
    @Override public void m_213846_(Component m){}
    @Override public void m_5661_(Component m,boolean overlay){}
    @Override public boolean m_143403_(GameType value){return true;}
    @Override public void m_9213_(Entity e){}
    @Override public boolean m_6144_(){return shift;}
   }
   var p=new Ally(297);
   Upgrade222Sky.run(tower,p,new Ally(298),v->p.shift=v,Ally::new);
   var stage=new Stage(java.math.BigInteger.valueOf(2501),false,false);var r=new Isekai.Room(7,stage,false);
   var map=PactFrontier.map(r);var t=PactFrontier.snapshot(r);PactFrontier.restoreSnapshot(r,t);
   if(!PactFrontier.snapshot(r).equals(t))throw new AssertionError("frontier snapshot");
   var layout=new TowerLayout(map.seed,stage.n,1,stage.groupSize(1,1),stage.boss,map.kind!=0,true);
   var restored=TowerLayout.restoreSnapshot(layout.snapshot());
   if(!restored.pieces.equals(layout.pieces)||restored.style!=layout.style||restored.size!=layout.size)throw new AssertionError("layout snapshot");
   System.out.println("TOWER DIRECTOR NATIVE PASS");
  }catch(Throwable t){System.err.println("TOWER DIRECTOR NATIVE FAIL");t.printStackTrace();}
 }
}

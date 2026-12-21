package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class VanMayTravelForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();var overworld=server.m_129783_();
   ServerLevel cloud=null;
   for(var level:server.m_129785_())if(PactTravel.CLOUD.equals(Isekai.dim(level)))cloud=level;
   check(cloud!=null,"Vân Mây dimension is installed");
   var home=new BlockPos(132,248,144);
   overworld.m_7731_(home.m_7495_(),Island.block("stone"),3);
   check(Retreat.safe(overworld,132,248,144),"house landing is safe");
   var targets=new ArrayList<BlockPos>();var worlds=new ArrayList<ServerLevel>();
   var p=new ServerPlayer(server,cloud,new GameProfile(UUID.randomUUID(),"TestCloudHome")){
    @Override public void m_213846_(Component msg){}
    @Override public void m_5661_(Component msg,boolean overlay){}
    @Override public void m_8999_(ServerLevel level,double x,double y,double z,float yaw,float pitch){
     worlds.add(level);targets.add(BlockPos.m_274561_(x,y,z));
     // Simulate a cancelled cross-dimension teleport, without touching real players.
    }
   };
   p.m_6034_(0.5,3,0.5);p.m_6853_(true);
   var empty=Pact.menuOutcome(p,"menuresult 1 travel home");
   check(empty.code()==0&&empty.text().contains("Chưa đặt nhà")&&targets.isEmpty(),"no home must not send player to 0,0");
   Isekai.set(p,"hasHouse",1);Isekai.set(p,"hx",132);Isekai.set(p,"hy",248);Isekai.set(p,"hz",144);
   Isekai.set(p,"houseCd",7);
   check(Pact.menuOutcome(p,"menuresult 2 travel home").text().contains("7 giây")&&targets.isEmpty(),"cooldown blocks relocation");
   Isekai.set(p,"houseCd",0);
   var attempt=Pact.menuOutcome(p,"menuresult 3 travel home");
   check(attempt.code()==0&&attempt.text().contains("chưa xác nhận")&&targets.size()==1&&targets.get(0).equals(home)&&worlds.get(0)==overworld,"cloud home targets saved house but reports no success on cancel");
   check(Isekai.val(p,"houseCd")==0&&Pact.menuOutcome(p,"menuresult 3 travel home").equals(attempt)&&targets.size()==1,"no cooldown spent and same request cannot move twice");
   check(Pact.menuOutcome(p,"menuresult 4 travel set").code()==0&&Isekai.val(p,"hx")==132,"cloud cannot overwrite saved coordinates");
   var source=new BlockPos(154,248,155);
   overworld.m_7731_(source.m_7495_(),Island.block("stone"),3);
   var q=new ServerPlayer(server,overworld,new GameProfile(UUID.randomUUID(),"TestAtlasHome")){
    @Override public void m_213846_(Component msg){}
    @Override public void m_5661_(Component msg,boolean overlay){}
    @Override public void m_8999_(ServerLevel level,double x,double y,double z,float yaw,float pitch){
     check(level==overworld,"ordinary home dimension");m_6034_(x,y,z);
    }
   };
   q.m_6034_(154.5,248,155.5);q.m_6853_(true);
   Isekai.set(q,"hasHouse",1);Isekai.set(q,"hx",132);Isekai.set(q,"hy",248);Isekai.set(q,"hz",144);
   var receipt=Pact.menuOutcome(q,"menuresult 1 travel home");
   check(receipt.code()==1&&receipt.text().equals("Đã về nhà.")&&home.equals(q.m_20183_())&&Isekai.val(q,"houseCd")==120,"verified inline success and persisted cooldown");
   System.out.println("VAN MAY TRAVEL FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("VAN MAY TRAVEL FORGE FAIL");}
 }
}

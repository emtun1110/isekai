package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PingTargetForgeCheck {
 private static void check(boolean good,String label){if(!good)throw new AssertionError(label);}
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try {
   var server=event.getServer();
   var world=server.m_129783_();
   var p=new ServerPlayer(server,world,new GameProfile(UUID.randomUUID(),"TestPing")){
    // Camera/animation mods may steer a fixture with no live client. Pin its yaw for this geometry.
    @Override public float m_5675_(float partial){return 0.0f;}
   };
   p.m_7678_(200.5,306,0.125,0,0);p.m_146922_(0);p.m_146926_(0);
   int y=BlockPos.m_274561_(p.m_146892_().f_82479_,p.m_146892_().f_82480_,p.m_146892_().f_82481_).m_123342_();
   var hit100=new BlockPos(200,y,100);
   var far=new BlockPos(200,y,101);
   var wall=new BlockPos(200,y,20);
   world.m_7731_(hit100,Island.block("air"),3);
   world.m_7731_(wall,Island.block("air"),3);
   check(world.m_7731_(far,Island.block("stone"),3)||world.m_8055_(far).equals(Island.block("stone")),"put far probe block");
   check(PactPingTarget.pick(p)==null,"block beyond 100 must not be pinged");
   check(world.m_7731_(hit100,Island.block("stone"),3),"put near probe block");
   var hit=PactPingTarget.pick(p);
   var raw=p.m_19907_(100,1.0f,false);
   check(hit100.equals(hit),"target at 100 blocks: picked="+hit+" raw="+raw.m_6662_()+" "+raw.m_82450_()+" block="+world.m_8055_(hit100));
   world.m_7731_(wall,Island.block("stone"),3);
   check(wall.equals(PactPingTarget.pick(p)),"first block in sight, not the block behind it");
   p.m_146926_(-90);
   check(PactPingTarget.pick(p)==null,"sky miss has no marker or fallback player position");
   System.out.println("PARTY MAP PING TARGET FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("PARTY MAP PING TARGET FORGE FAIL");}
 }
}

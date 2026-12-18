package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
@Mod.EventBusSubscriber(modid="isekai")
public class Basic {
 @SubscribeEvent public static void start(ServerStartedEvent ev){
 try{
 var s=ev.getServer(); Star.srv=s;
 var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"TestFive")){
 public void m_5661_(Component c,boolean b){}
 public void m_213846_(Component c){}
 };
 if(s.m_129892_().m_82094_().getRoot().getChild("sao")==null)throw new AssertionError("command");
 Star.put(p,"star",1000); Star.put(p,"bond",200);
 for(int i=0;i<20;i++)Star.buy(p,i);
 if(Star.get(p,"own")!=20)throw new AssertionError("gear");
 for(int i=0;i<4;i++)Star.pet(p,true);
 if(Star.get(p,"step")!=4)throw new AssertionError("pet");
 System.out.println("BASIC gear pet OK");
 var l=Isekai.tower(s);
 for(int i=0;i<3;i++)if(!Star.room(p,new Star.Raid(i),l))throw new AssertionError("room "+i);
 System.out.println("BASIC rooms OK");
 for(int i=0;i<5;i++){
 var m=Star.spawn(l,1544,150,5,Star.species[i],Star.bosses[i],170,p);
 if(m==null)throw new AssertionError("mob "+i);
 Star.remove(m);}
 System.out.println("BASIC PASS");
 }catch(Throwable ex){System.out.println("BASIC FAIL "+ex);ex.printStackTrace();}
 }
}

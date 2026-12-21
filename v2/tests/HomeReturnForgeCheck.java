package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class HomeReturnForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void verify(ServerStartedEvent e){
  try{
   var server=e.getServer();var level=server.m_129783_();
   var pos=new BlockPos(42,246,42);var home=new BlockPos(-26,246,-57);
   level.m_7731_(pos.m_7495_(),Island.block("stone_slab"),3);
   level.m_7731_(home.m_7495_(),Island.block("stone"),3);
   var response=new java.util.ArrayList<String>();var target=new java.util.ArrayList<BlockPos>();
   var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"TestHome")){
    @Override public void m_213846_(Component msg){response.add(msg.getString());}
    @Override public void m_5661_(Component msg,boolean overlay){response.add(msg.getString());}
    @Override public void m_8999_(ServerLevel world,double x,double y,double z,float yaw,float pitch){
     check(world==level,"wrong destination dimension");target.add(BlockPos.m_274561_(x,y,z));
    }
   };
   p.m_6034_(42.5,245.5,42.5);p.m_6853_(true);
   check(!Retreat.safe(level,p.m_146903_(),p.m_146904_(),p.m_146907_()),"slab is not a valid legacy source anchor");
   check(Retreat.safe(level,-26,246,-57),"destination safe");
   Isekai.set(p,"hasHouse",1);Isekai.set(p,"hx",-26);Isekai.set(p,"hy",246);Isekai.set(p,"hz",-57);
   Isekai.set(p,"battle",8);check(Retreat.handle(p,"nha"),"home command handled");
   check(target.isEmpty(),"combat gate");
   Isekai.set(p,"battle",0);
   check(Retreat.handle(p,"nha"),"home command handled");
   check(target.size()==1&&home.equals(target.get(0)),"grounded slab should return to saved home; response="+response);
   check(Isekai.val(p,"houseCd")==120&&Isekai.val(p,"transit")==3,"legacy cooldowns");
   Isekai.set(p,"transit",0);check(Retreat.handle(p,"nha"),"home command handled");check(target.size()==1,"cooldown gate");
   Isekai.set(p,"houseCd",0);p.m_6853_(false);check(Retreat.handle(p,"nha"),"home command handled");check(target.size()==1,"grounding gate");
   p.m_6853_(true);Retreat.house(p,"datnha");check(Isekai.val(p,"hx")==-26&&target.size()==1,"anchor path unchanged");
   Isekai.set(p,"forestHouse",1);check(Retreat.handle(p,"nha"),"home command handled");check(target.size()==1,"saved world still enforced");
   Isekai.set(p,"forestHouse",0);
   level.m_7731_(pos.m_7495_(),Island.block("stone"),3);
   p.m_6034_(42.5,246,42.5);p.m_6853_(true);
   check(Retreat.handle(p,"nha")&&target.size()==2&&home.equals(target.get(1)),"ordinary full-block return remains valid");
   Isekai.set(p,"houseCd",0);Isekai.set(p,"transit",0);
   level.m_7731_(home.m_7495_(),Island.block("air"),3);
   check(Retreat.find(level,-26,246,-57,false)==null,"removed floor leaves no safe local landing");
   check(Retreat.handle(p,"nha")&&target.size()==2&&Isekai.val(p,"houseCd")==0&&Isekai.val(p,"hx")==-26,"unsafe landing is rejected without replacing home or spending cooldown");
   System.out.println("HOME RETURN FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("HOME RETURN FORGE FAIL");}
 }
}

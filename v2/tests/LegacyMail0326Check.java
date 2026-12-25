package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public class LegacyMail0326Check {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static ServerPlayer p(net.minecraft.server.MinecraftServer s,UUID id,String name){
  var p=new ServerPlayer(s,s.m_129783_(),new com.mojang.authlib.GameProfile(id,name)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
  };
  var wire=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> p){}
   @Override public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener cb){}
  };p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,wire,p);
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);return p;
 }
 static void fn(net.minecraft.server.MinecraftServer s,ServerPlayer p,String f){s.m_129892_().m_230957_(s.m_129893_().m_81329_(p).m_81324_(),"function i2:"+f);}
 static void fill(ServerPlayer p){for(int i=0;i<36;i++)p.m_150109_().m_6836_(i,new ItemStack(Economy.item("minecraft:cobblestone"),64));}
 @SubscribeEvent public static void probe(ServerStartedEvent e){
  if(!"legacy-mail0326".equals(System.getenv("ISEKAI_STAGE3")))return;
  try {
   var s=e.getServer();var p=p(s,UUID.randomUUID(),"LegacyMailProbe");
   s.m_129892_().m_230957_(s.m_129893_(),"function i2:load");
   int hidden=0,exact=0,roman=0;String[] kind={"Kiếm","Rìu","Cung","Nỏ","Đinh ba","Khiên","Mũ","Giáp","Quần","Ủng","Cuốc","Cần câu"},tier={"Ban Mai","Lam Triều","Nhật Thực","Thiên Đỉnh"};
   for(int i=0;i<48;i++){
    String key="forge"+i;fill(p);fn(s,p,"post/"+key);
    check(PactStatus.personal(p,"pending")==1&&PactStatus.personal(p,"q"+key)==1,"pending exactly one "+key);
    String view=PactMarket.mailbox(p);if(view.equals("Thư trống"))hidden++;check(view.contains(kind[i%12]+" "+tier[i/12])&&view.contains("Bậc "+PactGearDetail.roman(i/12+1)),"actual legacy name "+key);
    fn(s,p,"mailbox");
    check(PactStatus.personal(p,"pending")==1&&PactStatus.personal(p,"q"+key)==1,"full bag retains "+key);
    p.m_150109_().m_6836_(4,ItemStack.f_41583_);fn(s,p,"mailbox");
    var reward=p.m_150109_().m_8020_(4);check(!reward.m_41619_()&&reward.m_41783_().m_128451_("ik300")==i+1&&reward.m_41613_()==1,"actual delivered identity "+key);
    check(PactStatus.personal(p,"pending")==0&&PactStatus.personal(p,"q"+key)==0,"queue cleared once "+key);exact++;
    var lore=reward.m_41783_().m_128469_("display").m_128437_("Lore",8).toString();if(lore.contains("Bậc "+PactGearDetail.roman(i/12+1)))roman++;
    p.m_150109_().m_6836_(5,ItemStack.f_41583_);fn(s,p,"mailbox");check(p.m_150109_().m_8020_(5).m_41619_(),"no replay");
   }
   check(hidden==0&&exact==48&&roman==48&&PactIndex.recipes.isEmpty(),"no hidden mail, exact identity/roman, no recipes restored");
   System.out.println("AUDIT LEGACY MAIL PASS hidden="+hidden+" exact="+exact+" Roman="+roman+" recipeIndex="+PactIndex.recipes.size());
  }catch(Throwable t){t.printStackTrace();System.out.println("AUDIT LEGACY MAIL FAIL");}
 }
}

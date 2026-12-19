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
 if(s.m_129892_().m_82094_().getRoot().getChild("khue")==null)throw new AssertionError("command");
 Star.put(p,"star",1000);
 Pact.set(p,"base",1);Pact.set(p,"mana",100);
 if(Star.get(p,"star")!=1000||Pact.skills.length!=90||Pact.jobs.length!=18||Pact.ult.length!=18)throw new AssertionError();
 Pact.social(p,"tao",null,false,"party");
 if(!Pact.leader(p,false))throw new AssertionError("leader");
 var bot=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"Second")){public void m_213846_(Component c){}};
 Pact.social(p,"moi",bot,false,"");Pact.social(bot,"nhan",null,false,"");
 if(!Pact.key(p).equals(Pact.key(bot)))throw new AssertionError("join");
 Pact.social(p,"trao",bot,false,"");if(!Pact.leader(bot,false))throw new AssertionError("transfer");
 Pact.social(p,"roi",null,false,"");Pact.social(bot,"roi",null,false,"");
 if(Pact.key(p).equals(Pact.key(bot)))throw new AssertionError("leave");
 System.out.println("BASIC party OK");
 System.out.println("BASIC lv="+Pact.lv(p)+" points="+Pact.spare(p));
 var panel=new Pact.Panel(4,p.m_150109_(),java.util.Map.of(3,new Pact.Link("test","hoso","book")));
 if(panel.m_38853_(3).m_7993_().m_41619_())throw new AssertionError();System.out.println("BASIC menu OK");
 var item=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond")));
 var bag=new net.minecraft.nbt.CompoundTag();
 if(!Pact.store(bag,item,1)||!item.m_41619_()||Pact.stored(bag)!=1)throw new AssertionError("bag");
 var l=Isekai.tower(s);
 for(int i=0;i<4;i++){
 var r=new Pact.Run(i,i,0);if(!r.build(p,l))throw new AssertionError("room "+i);
 for(String type:Pact.types){var m=Star.spawn(l,r.x,150,4,type,"test",100,p);
 if(m==null)throw new AssertionError(type);Star.remove(m);}}
 System.out.println("BASIC rooms OK");
 var players=new java.util.ArrayList<ServerPlayer>();
 for(int i=0;i<10;i++){
 var a=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"Pact"+i));
 Pact.set(a,"base",i%6+1);Pact.set(a,"mana",90);players.add(a);}
 long t=System.nanoTime();for(int i=0;i<100;i++)for(var a:players){Pact.set(a,"mana",70);Pact.pulse(a);if(Pact.n(a,"mana")!=75)throw new AssertionError();}
 System.out.println("BASIC PASS 100x10 pulse ns="+(System.nanoTime()-t));
 }catch(Throwable ex){System.out.println("BASIC FAIL "+ex);ex.printStackTrace();}
 }
}

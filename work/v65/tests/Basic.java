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
 Regression.run(p,bot);
 Check63.test(p);
 Check64.test(p,bot);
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
 if(PactWire.channel==null)throw new AssertionError("HUD channel");
 Pact.set(p,"hud",1);
 if(PactWire.snapshot(p).split("\n",-1).length!=16)throw new AssertionError("HUD");
 if(PactField.names6.length!=30||new java.util.HashSet<>(java.util.Arrays.asList(PactField.names6)).size()!=30)throw new AssertionError("missions");
 for(int i=0;i<30;i++)if(PactField.desc(i).isBlank())throw new AssertionError("mission");
 for(int i=0;i<18;i++){
   Pact.set(p,"base",i/3+1);Pact.set(p,"job",i+1);Pact.set(p,"awake",1);
   if(!Pact.role(p).equals(Pact.asc[i]))throw new AssertionError("job");
   var link=new Pact.Link("skill","hoc "+(1+5*(i%3)),PactGuide.icons[i]);
   var view=new Pact.Panel(5,p.m_150109_(),java.util.Map.of(0,link));
   if(view.m_38853_(0).m_7993_().m_41619_())throw new AssertionError("icons");
 }
 System.out.println("BASIC HUD 30 quests 18 branches OK");
 for(var dim:s.m_129785_())if(Isekai.dim(dim).equals(Retreat.LAND)){
  for(int slot:new int[]{2,3,6,10,16}){
   var park=new PactPark(p,slot,dim);var data=new net.minecraft.nbt.CompoundTag();
   for(int k=0;k<8;k++)data.m_128405_("b"+k,3);
   if(slot==16)data.m_128405_("renown64",120);
   park.design(data);park.waiting=true;
   PactPark.pending.put(slot,park);Pact.busy=false;
  }
 }
 var players=new java.util.ArrayList<ServerPlayer>();
 for(int i=0;i<10;i++){
 var a=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"Pact"+i));
 Pact.set(a,"base",i%6+1);Pact.set(a,"mana",90);players.add(a);}
 long t=System.nanoTime();for(int i=0;i<100;i++)for(var a:players){Pact.set(a,"mana",70);Pact.pulse(a);if(Pact.n(a,"mana")!=75)throw new AssertionError();}
 System.out.println("BASIC 100x10 pulse ns="+(System.nanoTime()-t));
 }catch(Throwable ex){System.out.println("BASIC FAIL "+ex);ex.printStackTrace();}
 }
 static boolean done;static int previous=-1;
 @SubscribeEvent public static void loaded(net.minecraftforge.event.TickEvent.ServerTickEvent e){
  if(previous!=PactPark.pending.size()){previous=PactPark.pending.size();System.out.println("PARK pending "+previous+" sec "+Star.sec);}
  if(done||e.phase!=net.minecraftforge.event.TickEvent.Phase.END||Star.sec<2||!PactPark.pending.isEmpty())return;
  done=true;
  try{
   if(!PactPark.occupied.containsAll(java.util.List.of(2,3,6,10,16)))throw new AssertionError("parks "+PactPark.occupied);
   for(var dim:e.getServer().m_129785_())if(Isekai.dim(dim).equals(Retreat.LAND)){
    for(int slot:new int[]{2,3,6,10,16}){
     if(dim.m_7726_().m_7131_(PactPark.cx(slot)>>4,1)!=null&&!Retreat.safe(dim,PactPark.cx(slot),PactPark.Y+1,slot==6?29:slot==2?24:16))throw new AssertionError("landing "+slot);
    }
   }
   System.out.println("BASIC PASS async parks "+PactPark.occupied);
  }catch(Throwable ex){System.out.println("BASIC FAIL "+ex);ex.printStackTrace();}
 }
}

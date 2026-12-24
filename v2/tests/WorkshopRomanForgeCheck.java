package vn.isekai;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai") public final class WorkshopRomanForgeCheck {
 static void req(boolean ok,String m){if(!ok)throw new AssertionError(m);}
 static void fn(MinecraftServer s,ServerPlayer p,String key){s.m_129892_().m_230957_(s.m_129893_().m_81329_(p).m_81324_(),"function i2:"+key);}
 static void clear(ServerPlayer p){for(int j=0;j<36;j++)p.m_150109_().m_6836_(j,new ItemStack(Economy.item("minecraft:cobblestone"),64));p.m_150109_().m_6836_(0,ItemStack.f_41583_);}
 static String view(ItemStack x){PactGearAffixes.ensure(x);var before=x.m_41783_()==null?null:x.m_41783_().m_6426_();String v=PactStatus.gearDetails(0,x,"");req(java.util.Objects.equals(before,x.m_41783_()),"render only, raw NBT unchanged");return v;}
 static ItemStack receive(MinecraftServer s,ServerPlayer p,String key){clear(p);fn(s,p,"post/"+key);req(PactStatus.personal(p,"q"+key)==1&&PactStatus.personal(p,"pending")==1,"exact single original queue "+key);fn(s,p,"mailbox");req(PactStatus.personal(p,"q"+key)==0&&PactStatus.personal(p,"pending")==0,"existing delivery ledger unchanged "+key);var x=p.m_150109_().m_8020_(0);req(!x.m_41619_()&&x.m_41613_()==1,"actual native delivery "+key);return x;}
 @SubscribeEvent public static void start(ServerStartedEvent e){try{var s=e.getServer();var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"RW"+UUID.randomUUID().toString().substring(0,8))){
  @Override public void m_213846_(Component c){} @Override public void m_5661_(Component c,boolean overlay){} @Override public void m_9213_(Entity e){} };
  var wire=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){@Override public void m_129512_(net.minecraft.network.protocol.Packet<?> q){}@Override public void m_243124_(net.minecraft.network.protocol.Packet<?> q,net.minecraft.network.PacketSendListener cb){}};p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,wire,p);p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);s.m_129892_().m_230957_(s.m_129893_(),"function i2:load");
  for(int g=1;g<=8;g++)for(int v=0;v<4;v++){String key="blade"+(g-1)+"_"+v;clear(p);fn(s,p,"post/"+key);String shown=PactMarket.mailbox(p);req(shown.contains("Vân Kiếm bậc "+PactGearDetail.roman(g)+" • ")&&!shown.contains("Vân Kiếm bậc "+g+" • "),"old pending blade grade "+g+" visible Roman: "+shown);fn(s,p,"mailbox");req(PactStatus.personal(p,"q"+key)==0&&PactStatus.personal(p,"pending")==0,"old queue delivered once "+key+" pending="+PactStatus.personal(p,"pending")+" q="+PactStatus.personal(p,"q"+key));}
  int i=0;for(var r:PactIndex.recipes.values()){var x=receive(s,p,"forge"+i);int g=i/12+1;req(x.m_41783_().m_128451_("ik300")==i+1,"original exact item ID");req(x.m_41786_().getString().equals(r.name()),"original native generated name");var lore=x.m_41783_().m_128469_("display").m_128437_("Lore",8);lore.clear();lore.add(StringTag.m_129297_("{\"text\":\"Xưởng sao • Bậc "+g+"\",\"color\":\"yellow\",\"italic\":false}"));lore.add(StringTag.m_129297_("{\"text\":\"Tôi thích Bậc "+g+"\"}"));String shown=view(x);req(shown.contains("Xưởng sao • Bậc "+PactGearDetail.roman(g))&&!shown.contains("Xưởng sao • Bậc "+g),"stored legacy workshop lore render "+i+" : "+shown);req(shown.contains("Tôi thích Bậc "+g),"arbitrary custom lore untouched");i++;}
  var custom=new ItemStack(Economy.item("minecraft:bread"));custom.m_41784_().m_128405_("ik300",1);var display=new net.minecraft.nbt.CompoundTag();var lore=new ListTag();lore.add(StringTag.m_129297_("{\"text\":\"Xưởng sao • Bậc 1\"}"));display.m_128365_("Lore",lore);custom.m_41784_().m_128365_("display",display);req(view(custom).contains("Xưởng sao • Bậc 1"),"unrelated item with mismatched legacy ID preserved");
  System.out.println("LEGACY WORKSHOP ROMAN FORGE PASS 32 BLADE QUEUES 48 OLD LORE EXACT NBT CUSTOM PRESERVED");
 }catch(Throwable t){t.printStackTrace();System.out.println("LEGACY WORKSHOP ROMAN FORGE FAIL");}}
}

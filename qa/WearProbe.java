package vn.isekai;
import java.math.BigInteger;
import java.nio.file.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;

@Mod.EventBusSubscriber(modid="isekai")
public final class WearProbe {
 static Path trigger=Path.of("test-stage");
 static String prev="";
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent ev){
  if(ev.phase!=TickEvent.Phase.END||!Files.isRegularFile(trigger))return;
  try{
   var next=Files.readString(trigger).trim();
   if(next.isBlank()||prev.equals(next))return;
   var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_"); f.setAccessible(true); var list=(java.util.List<ServerPlayer>)f.get(ev.getServer().m_6846_());
   if(list.size()!=2)return;
   prev=next;
   var a=list.stream().filter(p->p.m_36316_().getName().equals("ShieldQA")).findFirst().orElseThrow();
   var b=list.stream().filter(p->p!=a).findFirst().orElseThrow();
   var models=PactCosmeticCatalog.models();
   var item=models.stream().filter(m->m.code().equals("05_magical")).findFirst().orElseThrow();
   int index=models.indexOf(item);
   long bit=1L<<index;
   for(ServerPlayer p:list){
    System.out.println("WEAR "+p.m_36316_().getName()+" active="+PactCosmeticServer.ysm(p)+" loaded="+PactCosmeticServer.loadedModels(p).size()+" entry="+(PactCosmeticServer.entry(p,item.code())!=null));
    check((PactCosmeticServer.availableMask(p)&bit)!=0,"model unavailable");
   }
   if(next.equals("before")){
    for(var p:list){
     var wallet=PactGift3.wallet(p);
     new Journey(wallet).save("coin",BigInteger.valueOf(10000000));
     PactGift3.save(p,wallet);
     check((PactCosmeticServer.ownedMask(p)&bit)==0,"already owned");
     String result=PactCosmeticServer.equip(p,index);
     System.out.println("WEAR before "+p.m_36316_().getName()+" "+result);
     check("UNAVAILABLE".equals(result),"unowned equip");
    }
   }else if(next.equals("buy")){
    String r=PactCosmeticServer.buy(a,index);
    System.out.println("WEAR purchase "+r+" balance="+Isekai.book(a).coin());
    check("PURCHASED".equals(r)&&Isekai.book(a).coin().intValueExact()==5000000,"purchase failed");
    check("OWNED".equals(PactCosmeticServer.buy(a,index))&&Isekai.book(a).coin().intValueExact()==5000000,"repeat");
    check((PactCosmeticServer.ownedMask(a)&bit)!=0,"no ownership");
   }else if(next.equals("wear")){
    String r=PactCosmeticServer.equip(a,index),other=PactCosmeticServer.equip(b,index);
    System.out.println("WEAR A="+r+" B="+other+" Bbalance="+Isekai.book(b).coin());
    check("EQUIPPED".equals(r)&&"UNAVAILABLE".equals(other)&&(PactCosmeticServer.ownedMask(b)&bit)==0&&Isekai.book(b).coin().intValueExact()==10000000,"ownership isolation");
   }else check("RESET".equals(PactCosmeticServer.reset(a)),"reset failed");
   System.out.println("WEAR PASS "+next);
  }catch(Throwable t){System.out.println("WEAR FAIL "+t);t.printStackTrace();}
 }
}

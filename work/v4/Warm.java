package vn.isekai;
import java.nio.file.*;
import java.util.*;
import java.math.BigInteger;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class Warm {
 private static final TicketType<Long> HOLD=TicketType.m_9462_("isekai_ready",Long::compare);
 private static final Map<ServerLevel,List<ChunkPos>> held=new IdentityHashMap<>();
 private static Object[] template;
 private static boolean making;
 static void seed(Object[] slots,int id){
    if(making)template=slots;
    else if(template!=null && slots[id]==null)slots[id]=template[id];
 }
 private static void hold(ServerLevel l,int x,int z){
    ChunkPos c=new ChunkPos(x,z);
    l.m_7726_().m_8387_(HOLD,c,0,0L);
    held.computeIfAbsent(l,k->new ArrayList<>()).add(c);
    l.m_6325_(x,z);
 }
 @SubscribeEvent public static void stop(ServerStoppingEvent e){
    for(var v:held.entrySet())for(var c:v.getValue())v.getKey().m_7726_().m_8438_(HOLD,c,0,0L);
    held.clear();template=null;making=false;
 }
 @SubscribeEvent public static void ready(ServerStartingEvent e){
    if(Boolean.getBoolean("isekai.noWarm"))return;
    MinecraftServer s=e.getServer();
    long begin=System.nanoTime();
    Path root=s.m_129843_(LevelResource.f_78182_).resolve("dimensions/isekai");
    for(ServerLevel l:s.m_129785_()){
      String key=Isekai.dim(l);
      if(!key.equals("isekai:tower")&&!key.equals("isekai:maydao"))continue;
      long t=System.nanoTime();
      try{
        if(key.equals("isekai:maydao")){
          boolean fresh=Files.notExists(root.resolve("maydao/data/isekai_maydao.dat"));
          for(int x=-2;x<=1;x++)for(int z=-2;z<=1;z++)hold(l,x,z);
          for(int x=-1;x<=0;x++)for(int z=2;z<=3;z++)hold(l,x,z);
          boolean built=Island.prepare(l);
          if(fresh&&built)l.m_8643_(null,true,false);
          System.out.println("WARM island ready="+built+" first="+fresh);
        }else{
          Path region=root.resolve("tower/region");
          boolean fresh=Files.notExists(region);
          if(Files.isDirectory(region))try(var ls=Files.list(region)){
            fresh=ls.findAny().isEmpty();
          }
          for(int i=1;i<=8;i++)for(int x=-1;x<=0;x++)for(int z=-1;z<=0;z++)hold(l,8*i+x,z);
          if(fresh){
            ArenaCache cache=new ArenaCache(); making=true;
            try{
              for(int i=1;i<=8;i++){
                var room=new Isekai.Room(i,new Stage(BigInteger.ONE,false,false),false);
                if(!cache.prepare(l,room))throw new IllegalStateException("tower "+i);
              }
            }finally{making=false;}
            l.m_8643_(null,true,false);
          }
          System.out.println("WARM tower first="+fresh);
        }
      } catch(Exception ex){System.err.println("WARM fallback "+key+" "+ex);ex.printStackTrace();}
      System.out.println("WARM "+key+" ms="+(System.nanoTime()-t)/1000000);
    }
    System.out.println("WARM total ms="+(System.nanoTime()-begin)/1000000);
 }
 // Opportunistically drain dirty chunks before the scheduled full save.
 static void drain(MinecraftServer s){
    int slot=Keeper.age-1785;
    if(slot<0||slot>=14||!Keeper.task.isDone()||s.m_129903_()>=35||s.m_6846_().m_11314_().isEmpty())return;
    for(ServerLevel l:s.m_129785_())if(slot--==0){
       l.m_7726_().m_8419_(false);break;
    }
 }
}

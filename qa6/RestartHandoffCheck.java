import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.*;
public final class RestartHandoffCheck {
 static void require(boolean good,String what){if(!good)throw new AssertionError(what);}
 public static void main(String[] args)throws Exception{
  Path temp=Files.createTempDirectory("bat-handoff-");
  var pool=Executors.newSingleThreadExecutor();
  try{
   for(String side:List.of("client","server","both")){
    Path ready=Files.createDirectory(temp.resolve("isekai-"+UUID.randomUUID())).resolve("started");
    Path lockPath=temp.resolve(side+".lock");
    CountDownLatch acquired=new CountDownLatch(1);
    Future<?> child;
    try(var parent=FileChannel.open(lockPath,CREATE,WRITE);var parentLock=parent.lock()){
     child=pool.submit(()->{
      try{
       Update.acknowledgeGuiRestart(ready);
       try(var ch=FileChannel.open(lockPath,CREATE,WRITE);var held=Update.acquire(ch,true)){
        require(held.isValid(),"Child must own real process lock");acquired.countDown();
       }
      }catch(Exception ex){throw new RuntimeException(ex);}
     });
     long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(15);
     while(!Files.exists(ready)){require(System.nanoTime()<until,"Child did not acknowledge");Thread.sleep(20);}
     try(var competing=FileChannel.open(lockPath,CREATE,WRITE)){
      boolean rejected=false;
      try(var unexpected=Update.acquire(competing,false)){}catch(java.io.IOException expected){rejected=true;}
      require(rejected,"Concurrent updater cannot bypass lock");
     }
     Files.delete(ready);
     require(!acquired.await(300,TimeUnit.MILLISECONDS),"Cannot install before old parent releases lock");
    }
    child.get(10,TimeUnit.SECONDS);
    require(acquired.getCount()==0,"Child never acquired lock");
    for(int i=0;i<2;i++)try(var ch=FileChannel.open(lockPath,CREATE,WRITE);var held=Update.acquire(ch,false)){
     require(held.isValid(),"Repeated same-window operation must take lock");
    }
    require(!Files.exists(ready),"Ack consumed");
    System.out.println("BAT GUI restart + two subsequent locks PASS "+side);
   }
   require(!Update.validRestartPath(Path.of("started"))&&!Update.validRestartPath(temp.resolve("started")),"Reject invalid handoff path");
  }finally{pool.shutdownNow();Update.clean(temp);}
 }
}

import java.nio.file.*;
import java.util.*;
import java.io.*;
class GuardTest{
 public static void main(String[] args)throws Exception{
  Path h=Files.createTempDirectory("QA56").toRealPath();
  System.setProperty("user.home",h.toString());
  try{
   Path a=Check101.client(h.resolve("client"),"0.3.54");
   Launcher l=new Check101.Browser();l.usePlan=true;
   l.cards=List.of(new Launcher.LocalCard("Client",a,"0.3.54",1));
   l.roots=l.planRoots=new Path[]{a};
   l.plans=List.of(new Launcher.Plan("Client","0.3.54","0.3.55","",1,0,0,0,"",0,"",List.of()));
   l.verifiedMods=List.of(Launcher.modState(a,false));
   l.guard(l.roots,"v0.3.55");
   Files.writeString(a.resolve("mods/extra.jar"),"mod");
   try{l.guard(l.roots,"v0.3.55");throw new AssertionError();}catch(IOException ok){}
   Path opt=Files.writeString(a.resolve("options.txt"),"before");
   var snap=new Update.Snapshot(a,false,"0.3.54");
   Files.delete(Care.seal(snap.index));Files.writeString(opt,"live");
   try{Care.restoreFiles(a,false,snap.index,0,false);throw new AssertionError();}catch(IOException ok){}
   Path trial=Care.restoreFiles(a,false,snap.index,0,true);
   assert Files.readString(trial.resolve("options.txt")).equals("before")&&Files.readString(opt).equals("live");
   System.out.println("PASS stale mod plan rejected and unsigned restore isolated");
  }finally{Update.clean(h);}
 }
}

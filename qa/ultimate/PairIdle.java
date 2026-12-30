import java.nio.file.*;
import java.io.IOException;

/** The process name marker is supplied only as an argument to this test JVM. */
public class PairIdle {
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("Thử BOTH ").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   Files.createDirectories(Update.state);
   Path[] roots={home.resolve("Client"),home.resolve("Host")};
   var index=new StringBuilder();
   for(int i=0;i<2;i++){
    Path root=Files.createDirectory(roots[i]);
    boolean server=i==1;
    String side=server?"SERVER":"CLIENT";
    Files.writeString(root.resolve("ISEKAI-"+side+".txt"),"marker");
    Path mod=root.resolve(server?"Server/mods":"mods").resolve("Isekai-0.3.49.jar");
    PlannerTest.jar(mod,"isekai","0.3.49");
    index.append(side+"\t"+Update.hash(mod)+"\t"+mod.getFileName()+"\n");
    if(server){
     Path bat=Files.writeString(root.resolve("CHAY-SERVER.bat"),"fixture");
     Path c=root.resolve(Update.RPG);Files.createDirectories(c.getParent());
     Files.writeString(c,"[player]\nmaxLevel = 500\n");
     index.append("LAUNCHER\t"+Update.hash(bat)+"\tCHAY-SERVER.bat\n");
    }
   }
   var cfg=Files.writeString(Files.createDirectories(roots[0].resolve("config")).resolve("isekai-hud.properties"),"custom");
   var idx=Files.writeString(home.resolve("index"),index);
   String digest=Update.hash(idx);
   Files.copy(idx,Update.state.resolve("mods-"+digest+".txt"));
   boolean busy=args.length!=0;
   if(busy){
    try{Update.idle(roots[0],args[0].equals("forgeserver"));throw new AssertionError("invalid test process");}
    catch(IOException expected){}
   }
   var before=PlannerTest.snapshot(home);
   // Controlled capacity input: same production comparison, no full disk created.
   try{Update.requireSpace(536870911L,536870912L,"fixture");throw new AssertionError("short disk accepted");}
   catch(IOException expected){if(!before.equals(PlannerTest.snapshot(home)))throw new AssertionError("disk preflight mutated files");}
   Update.requireSpace(536870912L,536870912L,"fixture");
   try{
    Pair.install(roots,"v0.3.49",digest+"  MODS.txt\n",home);
    if(busy)throw new AssertionError("BOTH accepted a running "+args[0]);
   }catch(IOException e){
    if(!busy||!e.getMessage().contains("Minecraft"))throw e;
    if(!before.equals(PlannerTest.snapshot(home)))throw new AssertionError("write before idle check");
   }
   System.out.println("BOTH pass "+(busy?args[0]:"idle"));
  }finally{Update.clean(home);}
 }
}

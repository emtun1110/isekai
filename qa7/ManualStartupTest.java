import java.nio.file.*;
public final class ManualStartupTest {
 public static void main(String[] args)throws Exception {
  Path home=Files.createTempDirectory("isekai7-start").toRealPath();
  System.setProperty("user.home",home.toString());
  try {
   Files.createDirectories(Update.state);
   for(String side:new String[]{"client","server","both"}){
    Path prefs=Update.state.resolve("desktop6-"+side+".properties");
    Files.writeString(prefs,"option0=true\noption1=true\noption2=true\n");
    var old=Files.readAllBytes(prefs);
    Launcher l=new Launcher(side,true);
    if(l.opts[0])throw new AssertionError("Legacy start option still enables automatic update: "+side);
    if(l.busy||l.planBusy)throw new AssertionError("Startup launched work");
    if(!java.util.Arrays.equals(old,Files.readAllBytes(prefs)))throw new AssertionError("Startup changed preferences");
    System.out.println("MANUAL START PASS "+side);
   }
  }finally{Update.clean(home);}
 }
}

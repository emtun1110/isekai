import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class PlannerTest {
 static void jar(Path p,String id,String ver)throws Exception{
  Files.createDirectories(p.getParent());
  try(var z=new ZipOutputStream(Files.newOutputStream(p))){
   z.putNextEntry(new ZipEntry("META-INF/mods.toml"));
   z.write(("modId=\""+id+"\"\nversion=\""+ver+"\"\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));z.closeEntry();
  }
 }
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 static Map<String,String> snapshot(Path root)throws Exception{
  Map<String,String> snap=new TreeMap<>();
  try(var w=Files.walk(root)){for(Path p:w.toList())if(Files.isRegularFile(p))snap.put(root.relativize(p).toString(),Update.hash(p)+":"+Files.getLastModifiedTime(p));}
  return snap;
 }
 public static void main(String[] args)throws Exception{
  Path tmp=Files.createTempDirectory("isekai-6-planner-").toRealPath();
  try{
   String digest="0".repeat(64);
   String sums=digest+"  Smart-Client.zip\n"+digest+"  Smart-Server.zip\n"+digest+"  ISEKAI-0.3.24-Client.mrpack\n"+digest+"  Isekai-0.3.24-Server.zip\n";
   for(boolean server:new boolean[]{false,true}){
    Path root=Files.createDirectory(tmp.resolve(server?"server":"client"));Path mods=root.resolve(server?"Server/mods":"mods");Files.createDirectories(mods);
    Files.writeString(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"),"marker");
    Path save=root.resolve(server?"Server/world/playerdata/test.dat":"saves/world/level.dat");Files.createDirectories(save.getParent());Files.writeString(save,"preserve");
    if(server){Files.writeString(root.resolve("CHAY-SERVER.bat"),"server launcher");Path c=root.resolve(Update.RPG);Files.createDirectories(c.getParent());Files.writeString(c,"[player]\nmaxLevel = 500\n");}
    Path base=mods.resolve("Base.jar"),current=mods.resolve("Isekai-0.3.24.jar");jar(base,"base","1.0.0");jar(current,"isekai","0.3.24");
    Path index=tmp.resolve(server?"server.txt":"client.txt");String prefix=server?"SERVER":"CLIENT";
    Files.writeString(index,prefix+"\t"+Update.hash(base)+"\tBase.jar\n"+prefix+"\t"+Update.hash(current)+"\tIsekai-0.3.24.jar\n"+(server?"LAUNCHER\t"+Update.hash(root.resolve("CHAY-SERVER.bat"))+"\tCHAY-SERVER.bat\n":""));
    for(int i=0;i<5;i++){
     if(i==1){Files.delete(current);current=mods.resolve("Isekai-0.3.23.jar");jar(current,"isekai","0.3.23");}
     if(i==2)Files.delete(base);
     if(i==3)jar(base,"base","9.0.0");
     if(i==4){Files.delete(current);current=mods.resolve("Isekai-0.3.25.jar");jar(current,"isekai","0.3.25");}
     var before=snapshot(root);var plan=Launcher.inspectPlan(root,server,"v0.3.24",sums,index);eq(snapshot(root),before);eq(Files.readString(save),"preserve");
     switch(i){
      case 0 -> {eq(plan.status(),"Đã mới nhất");eq(plan.ok(),2);eq(plan.bytes(),0L);}
      case 1 -> {eq(plan.asset(),server?"Smart-Server.zip":"Smart-Client.zip");eq(plan.ok(),1);eq(plan.missing(),1);eq(plan.extra(),1);}
      case 2 -> {eq(plan.asset(),server?"Isekai-0.3.24-Server.zip":"ISEKAI-0.3.24-Client.mrpack");eq(plan.missing(),2);}
      case 3 -> {eq(plan.changed(),1);eq(plan.missing(),1);}
      case 4 -> {eq(plan.status(),"Không hạ phiên bản");eq(plan.asset(),"Không tải");}
     }
     System.out.println(prefix+" case "+i+" PASS: "+plan.status()+" / "+plan.asset());
    }
   }
  }finally{Update.clean(tmp);}
 }
}

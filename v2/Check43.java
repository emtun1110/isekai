import java.nio.file.*;
class Check43 {
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("test43").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   Files.createDirectories(Update.state);
   for(String s:new String[]{"both","client","server"}){
    String name="CAP-NHAT-"+s.toUpperCase(java.util.Locale.ROOT)+".bat";
    Path root=Files.createDirectory(home.resolve(s)),self=Files.copy(Path.of("out",name),root.resolve(name)),old=Files.copy(Path.of(name),root.resolve("old"));
    String sha=Update.hash(self);
    if(Update.replaceBat(self,old,Update.hash(old),s))throw new Error();
    try{Update.replaceBat(self,old,sha,s);throw new Error();}catch(java.io.IOException ok){}
    try{Update.replaceBat(self,old,Update.hash(old),"invalid");throw new Error();}catch(java.io.IOException ok){}
    if(!s.equals("both")){
     boolean server=s.equals("server");
     Files.createDirectories(root.resolve(server?"Server/mods":"mods"));
     Path a=Path.of("current",server?"Isekai-0.3.21-Server.zip":"ISEKAI-0.3.21-Client.mrpack");
     Update.apply(root,server,a,Update.hash(a));
    }
    if(!sha.equals(Update.hash(self)))throw new Error();
    System.out.println(s+" PASS");
   }
  }finally{Update.clean(home);}
 }
}

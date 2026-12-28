import java.nio.file.*;
import java.util.zip.*;
import java.io.*;
public class DefaultYsmUpdaterCheck {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static Path zip(Path p,String contents)throws IOException{try(var z=new ZipOutputStream(Files.newOutputStream(p))){
  z.putNextEntry(new ZipEntry("EXTERNAL-MODS.tsv"));z.write(contents.getBytes(java.nio.charset.StandardCharsets.US_ASCII));z.closeEntry();}return p;}
 public static void main(String[] args)throws Exception{
  String name="ysm-2.6.5-forge+mc1.20.1-release.jar",digest="25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f";
  need(Update.externalMod(name,digest),"default pinned YSM recognized");
  need(!Update.externalMod(name,"0".repeat(64)),"reject corrupt YSM");
  Path tmp=Files.createTempDirectory("ysm-default-check");
  try {
   Path mods=Files.createDirectory(tmp.resolve("mods")),legacy=Files.createDirectory(tmp.resolve("legacy")),stage=Files.createDirectory(tmp.resolve("stage"));
   StringBuilder old=new StringBuilder(),all=new StringBuilder();
   for(var e:Update.EXTERNAL_MODS.entrySet()){
    Files.copy(Path.of(args[0],e.getKey()),mods.resolve(e.getKey()));
    String line=e.getKey()+"\t"+e.getValue()+"\n";all.append(line);if(!e.getKey().equals(name))old.append(line);
   }
   try(var z=new ZipFile(zip(tmp.resolve("legacy.zip"),old.toString()).toFile())){Update.externalMods(z,mods,legacy);}
   need(Files.list(legacy).count()==2,"old 2 dependency release remains valid");
   try(var z=new ZipFile(zip(tmp.resolve("new.zip"),all.toString()).toFile())){Update.externalMods(z,mods,stage);}
   need(Files.mismatch(mods.resolve(name),stage.resolve(name))==-1,"reuse exact YSM without network");
   String wrong=all.toString().replace(digest,"0".repeat(64));
   try(var z=new ZipFile(zip(tmp.resolve("bad.zip"),wrong).toFile())){
    try{Update.externalMods(z,mods,Files.createDirectory(tmp.resolve("bad")));throw new AssertionError("bad pin accepted");}catch(IOException expected){}
   }
   System.out.println("DEFAULT YSM UPDATER PASS");
  }finally{Update.clean(tmp);}
 }
}

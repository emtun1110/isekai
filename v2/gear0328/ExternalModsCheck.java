import java.nio.file.*;
import java.util.zip.*;
import java.io.*;
public class ExternalModsCheck {
 static void verify(boolean b,String m){if(!b)throw new AssertionError(m);}
 static Path fixture(Path tmp,String s,String n)throws Exception{Path p=tmp.resolve(n);try(var z=new ZipOutputStream(Files.newOutputStream(p))){z.putNextEntry(new ZipEntry("EXTERNAL-MODS.tsv"));z.write(s.getBytes(java.nio.charset.StandardCharsets.US_ASCII));z.closeEntry();}return p;}
 public static void main(String[] args)throws Exception{
  Path d=Files.createTempDirectory("external-check");try{
   Path mods=Files.createDirectory(d.resolve("mods")),stage=Files.createDirectory(d.resolve("stage"));
   StringBuilder manifest=new StringBuilder();
   for(var x:Update.EXTERNAL_MODS.entrySet()){
    String[] a=x.getValue().split("\\t",2);
    verify(Update.externalMod(x.getKey(),a[0])&&!Update.externalMod(x.getKey(),"0".repeat(64)),"exact pin");
    manifest.append(x.getKey()).append('\t').append(x.getValue()).append('\n');
    Files.copy(Path.of(args[0],x.getKey()),mods.resolve(x.getKey()));
   }
   for(String malicious:new String[]{"../evil.jar\t"+"0".repeat(64)+"\thttps://cdn.modrinth.com/evil","MutantMonsters-v8.0.8-1.20.1-Forge.jar\t"+"0".repeat(64)+"\thttps://example.com/evil"}){
    try(var z=new ZipFile(fixture(d,malicious,"bad-"+java.util.UUID.randomUUID()+".zip").toFile())){
      try{Update.externalMods(z,mods,stage);throw new AssertionError("invalid external manifest accepted");}catch(IOException expected){}
    }
   }
   try(var z=new ZipFile(fixture(d,manifest.toString(),"good.zip").toFile())){Update.externalMods(z,mods,stage);}
   for(String n:Update.EXTERNAL_MODS.keySet())verify(Files.mismatch(mods.resolve(n),stage.resolve(n))==-1,"exact copy");
   System.out.println("PINNED EXTERNAL MODS REUSE AND INVALID MANIFEST PASS");
  }finally{Update.clean(d);}
 }
}

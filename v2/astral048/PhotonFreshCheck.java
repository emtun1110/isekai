import java.nio.file.*;
import java.util.zip.*;
class PhotonFreshCheck{
 public static void main(String[] a)throws Exception{
  Path temp=Files.createTempDirectory("astral-photon-"),old=Files.createDirectory(temp.resolve("old")),stage=Files.createDirectory(temp.resolve("stage"));
  try{
   for(String n:Update.EXTERNAL_MODS.keySet())if(!n.equals(Update.PHOTON_MOD))Files.copy(Path.of(a[0],n),old.resolve(n));
   Path pack=Path.of(a[1]);
   try(var zip=new ZipFile(pack.toFile())){
    if(!Update.photonRequired(zip))throw new AssertionError("0.3.48 expected");
    Update.externalMods(zip,old,stage);
   }
   if(Files.mismatch(stage.resolve(Update.PHOTON_MOD),Path.of(a[0],Update.PHOTON_MOD))!=-1)throw new AssertionError("Photon bytes");
   System.out.println("PASS actual missing Photon retrieved and SHA-256 verified");
  }finally{Update.clean(temp);}
 }
}

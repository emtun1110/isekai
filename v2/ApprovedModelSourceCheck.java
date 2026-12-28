import java.nio.file.*;
import java.util.*;
public final class ApprovedModelSourceCheck {
 public static void main(String[]a)throws Exception{
  var list=ApprovedModelSync.parse(Files.readAllLines(Path.of("v2/approved-model-catalog.tsv")),PrivateAssetSync.catalog(),ApprovedModelSync.RESTRICTED);
  if(list.isEmpty())throw new AssertionError("No approved model");
  Path root=Path.of(a[0]).toAbsolutePath();Files.createDirectories(root.resolve("Server/config"));
  Files.writeString(root.resolve("Server/server.properties"),"online-mode=false\nserver-ip=\nserver-port=25565\nwhite-list=false\n");
  Update.ysmDefaults(root,true);
  if(ApprovedModelSync.sync(root)!=list.size())throw new AssertionError("first sync");
  if(ApprovedModelSync.sync(root)!=0)throw new AssertionError("repeat");
  if(!Files.readString(root.resolve("Server/config/isekai-cosmetics-authorized.tsv")).contains("C005\tC005_CatDad.ysm\t"))throw new AssertionError("authorization");
  System.out.println("APPROVED EXACT MODEL INSTALL + REPEAT PASS");
 }
}

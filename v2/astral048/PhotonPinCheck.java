import java.nio.file.*;
import java.util.*;
public final class PhotonPinCheck {
 static void require(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] a)throws Exception {
  String n="photon-forge-1.20.1-1.1.17.jar",h="3bd09a759744e9e3b3e7315eaafa9dcd27945ef13331148e8b8169950560e5fb";
  require(Update.externalMod(n,h),"Photon must be allowed by verified dependency pin");
  require(!Update.externalMod(n,"0".repeat(64)),"wrong hash must be refused");
  require(!Update.externalMod("../"+n,h),"wrong name must be refused");
  var all=new java.util.HashSet<>(Update.EXTERNAL_MODS.keySet());
  require(Update.approvedExternalSet(all,true),"complete 0.3.48");
  all.remove(n);require(!Update.approvedExternalSet(all,true),"missing Photon refused for 0.3.48");
  require(Update.approvedExternalSet(all,false),"legacy 0.3.47 accepted");
  all.remove(Update.YSM_MOD);require(Update.approvedExternalSet(all,false),"legacy pre-YSM accepted");
  all.add(n);require(!Update.approvedExternalSet(all,false),"invalid partial set refused");
  System.out.println("PASS pinned Photon and legacy/required version sets");
 }
}

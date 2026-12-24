package vn.isekai;
/** Headless UI transport seam only. Actual Forge/client tests verify real packet/channel. */
final class PactWire {
 static boolean requestUi(PactUiInput.Request req){
  var con=net.minecraft.client.Minecraft.m_91087_().m_91403_();
  if(con==null||req==null||!req.valid())return false;
  con.commands.add("khue "+req.command());return true;
 }
}

package vn.isekai;

import net.minecraft.server.level.ServerPlayer;

/** Departure checks only. The legacy handler still validates the saved landing and writes cooldowns. */
final class PactHomeReturn {
 static boolean canLeave(ServerPlayer player) {
  String reason;
  if(!Retreat.here(player)&&player.m_284548_()!=player.m_20194_().m_129783_())
   reason="Về nhà chỉ dùng được ở Thế giới chính hoặc Mây Đào.";
  else if(player.m_20159_()) reason="Hãy xuống thú cưỡi trước khi về nhà.";
  else if(player.m_20160_()) reason="Hãy đặt thứ bạn đang chở xuống trước khi về nhà.";
  else if(player.m_5803_()) reason="Hãy rời giường trước khi về nhà.";
  else if(player.m_6060_()||player.m_20077_()) reason="Hãy ra khỏi dung nham hoặc dập lửa trước khi về nhà.";
  else {
   int battle=Isekai.val(player,"battle");
   int transit=Isekai.val(player,"transit");
   if(battle>0) reason="Còn "+battle+" giây sau giao tranh mới về nhà được.";
   else if(transit>0) reason="Vừa dịch chuyển. Hãy đợi "+transit+" giây rồi về nhà.";
   else if(!player.m_20096_()||player.m_20069_())
    reason="Hãy đứng vững ngoài nước trước khi về nhà.";
   else return true;
  }
  Isekai.say(player,"§e"+reason);
  return false;
 }
}

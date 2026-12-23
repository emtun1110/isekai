package vn.isekai;
import java.util.Arrays;
/** Extend existing rewards without changing IDs 1–15, rarity probabilities or the 8-group circuit. */
final class PactGearLoot{
 static TowerKit.Piece[] append(TowerKit.Piece[] old){
  if(old.length!=16)throw new IllegalStateException("Unexpected original equipment list");
  var next=Arrays.copyOf(old,33);
  next[16]=new TowerKit.Piece(0,"Đại kiếm Long Hỏa","simplyswords:%s_claymore");
  next[17]=new TowerKit.Piece(0,"Đao Bạch Phong","simplyswords:%s_cutlass");
  next[18]=new TowerKit.Piece(1,"Đại phủ Phá Sơn","simplyswords:%s_greataxe");
  next[19]=new TowerKit.Piece(1,"Kích Vân Long","simplyswords:%s_halberd");
  next[20]=new TowerKit.Piece(1,"Đao Liên Hoa","simplyswords:%s_glaive");
  next[21]=new TowerKit.Piece(1,"Song nguyệt đao","simplyswords:%s_warglaive");
  next[22]=new TowerKit.Piece(0,"Song đao Xích Ảnh","simplyswords:%s_twinblade");
  next[23]=new TowerKit.Piece(0,"Song sai Băng Tâm","simplyswords:%s_sai");
  next[24]=new TowerKit.Piece(2,"Luân Tinh Vân","simplyswords:%s_chakram");
  next[25]=new TowerKit.Piece(2,"Cung Tuyết Linh","minecraft:bow");
  next[26]=new TowerKit.Piece(2,"Cung Lôi Vũ","minecraft:bow");
  next[27]=new TowerKit.Piece(2,"Cung U Minh","minecraft:bow");
  next[28]=new TowerKit.Piece(0,"Kiếm Nhật Thực","simplyswords:%s_longsword");
  next[29]=new TowerKit.Piece(0,"Kiếm Tinh Hà","simplyswords:%s_rapier");
  next[30]=new TowerKit.Piece(3,"Trượng Phượng Viêm","irons_spellbooks:pyrium_staff");
  next[31]=new TowerKit.Piece(3,"Trượng Lôi Vực","irons_spellbooks:graybeard_staff");
  next[32]=new TowerKit.Piece(2,"Nỏ Hắc Tinh","minecraft:crossbow");return next;
 }
 static int[][] pools(int[][] old){
  if(old.length!=8)throw new IllegalStateException("Unexpected original cycle");
  old[0]=new int[]{1,2,3,16,17,22,23,28,29};old[1]=new int[]{4,5,6,18,19,20,21};old[2]=new int[]{7,24,25,26,27,32};old[3]=new int[]{8,9,30,31};return old;
 }
 static String stat(int group,int tier){return switch(group){
  case 4->"Công +"+TowerKit.JEWEL[tier]+"%";case 5->"Thủ +"+TowerKit.JEWEL[tier]+"%";
  case 6->"Thủ +"+TowerKit.DEF[tier]+"%";case 7->"Công +"+TowerKit.JEWEL[tier]+"% • Thay áo trong bộ";
  default->"Chỉ số & nội tại riêng • G tùy món • Xem thông tin";
 };}
 // New loot only. Older unassessed relics contain no marker and must not be renamed.
 static String markRelic(String snbt,int grade){
  return grade>=5&&grade<=10?snbt.replace("{ikRelic:1,","{ikRelic:1,ikGearNew313:1,"):snbt;
 }
 static int weaponBase(net.minecraft.server.level.ServerPlayer p){
  var x=p.m_21205_();int f=PactGearAffixes.family(x),g=PactGearAffixes.grade(x);
  return PactGearCatalog.base(f,g,PactAwake.tier(x));
 }
}

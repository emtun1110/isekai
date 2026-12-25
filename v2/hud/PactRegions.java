package vn.isekai;

import java.util.List;

/** Stable zone order. A checkpoint needs only the floor and completed wave. */
final class PactRegions {
 record Zone(String name,String enemy,String story,String task,String stone,String mob){}
 static final List<Zone> ALL = """
 Bến Khinh Vân|Cướp buồm|Con tàu cuối cùng mất neo giữa trời.|Thu dây neo|white_concrete|husk
 Đồng Cối Gió|Thợ máy lưu vong|Gió ngừng thổi sau tiếng chuông lạ.|Khởi động cánh quạt|birch_planks|vindicator
 Cầu Dải Lụa|Nhện dệt mây|Tơ đen chặn đường đoàn di cư.|Gỡ nút tơ|pink_concrete|spider
 Vườn Mưa Ngược|Lính mưa|Nước hồ đang chảy lên trời.|Đảo chiều dòng chảy|prismarine|drowned
 Tổ Ưng Bạc|Xạ thủ lông bạc|Chim đưa thư bỏ lại bản đồ rách.|Ghép bản đồ|light_gray_concrete|skeleton
 Đài Sấm|Kỵ sĩ bão|Sét đánh theo nhịp một trái tim.|Nối cột thu lôi|waxed_cut_copper|wither_skeleton
 Xưởng Tàu Bay|Đội phá tàu|Thợ đóng tàu giấu lõi máy dưới sàn.|Lắp lõi máy|spruce_planks|pillager
 Hồ Trăng Nổi|Bóng trăng chìm|Mặt hồ phản chiếu một vầng trăng thứ hai.|Căn chỉnh gương|blue_ice|stray
 Hải Đăng Cực Quang|Kẻ dập đèn|Ánh đèn dẫn lối đã tắt.|Thắp đèn dẫn đường|cyan_concrete|witch
 Cổng Chân Trời|Cấm vệ tầng mây|Sau mây là dấu vuốt khổng lồ.|Mở khóa trời|smooth_quartz|piglin_brute
 Vực Trứng Đỏ|Ấu long nham|Ổ trứng đầu tiên đã nứt.|Ủ trứng lửa|red_nether_bricks|husk
 Băng Hồ|Long vệ băng|Hơi thở cổ đóng băng cả hồ.|Phá băng tổ|packed_ice|stray
 Rừng Vảy Ngọc|Long xà|Lá rừng biến thành vảy độc.|Lọc nhựa độc|moss_block|spider
 Miệng Núi Lửa|Hỏa long|Lửa phun từ vết thương của núi.|Đóng van nham|polished_blackstone|wither_skeleton
 Hang Lôi Long|Long kỵ sấm|Sấm bị giam trong đá tím.|Xả điện tích|amethyst_block|vindicator
 Biển Răng Nanh|Thủy long|Nước mặn cuốn đi răng thần.|Vớt nanh biển|dark_prismarine|drowned
 Đồi Xương|Cốt long|Bộ xương vẫn gọi đàn mỗi đêm.|An táng long cốt|bone_block|skeleton
 Thành Đồng|Long binh đồng|Thành phố tự rèn giáp cho chủ cũ.|Dập lò giáp|waxed_oxidized_copper|piglin_brute
 Suối Huyết Long|Long y|Dòng máu rồng mang lời nguyền.|Pha thuốc giải|red_terracotta|witch
 Ngai Vạn Long|Long tướng|Vua rồng canh giữ khe nứt tím.|Thu hồi long ấn|gilded_blackstone|wither_skeleton
 Phố Vắng|Bản sao lạc lối|Cả thành phố bị sao chép ngược.|Đánh dấu nhà thật|gray_concrete|husk
 Hẻm Lặp|Kẻ đi vòng|Mỗi bước chân tạo thêm một ngã rẽ.|Phá vòng lặp|purple_concrete|spider
 Ga Không Giờ|Soát vé ma|Đồng hồ sân ga chạy lùi.|Chỉnh giờ tàu|polished_andesite|stray
 Kho Ký Ức|Thủ thư mù|Tên đoàn thám hiểm biến khỏi sổ.|Chép lại tên|bookshelf|witch
 Thềm Nghịch Đảo|Lính đảo chiều|Trần nhà trở thành mặt đất.|Cân bằng hai cực|purpur_block|vindicator
 Mộ Ánh Sáng|Người nuốt sáng|Tia sáng cuối bị chôn dưới bia.|Khai quật quang thạch|black_concrete|wither_skeleton
 Sông Không Bờ|Lái đò hư ảnh|Người lái đò quên bờ bên kia.|Dựng mốc bến|blue_terracotta|drowned
 Tháp Song Sinh|Song ảnh|Hai ngọn tháp tranh một cái bóng.|Hợp nhất hai bóng|purpur_pillar|skeleton
 Mê Lộ Tím|Kẻ dệt lối|Lối ra chỉ mở khi các sợi nối liền.|Se chỉ dẫn lối|magenta_terracotta|cave_spider
 Tâm Hố Đen|Ảnh vương|Giữa bóng tối vang lên lời cầu cứu.|Bắt tín hiệu|crying_obsidian|piglin_brute
 Bậc Ngọc|Lính gác ngọc|Thần điện khóa cửa với người phàm.|Xin quyền bước vào|quartz_bricks|vindicator
 Điện Phán Xét|Chấp pháp|Cán cân nghiêng về bóng đêm.|Cân lại công lý|gold_block|skeleton
 Vườn Bất Tử|Người giữ quả|Cây thiêng không còn nở hoa.|Gieo hạt thiêng|flowering_azalea_leaves[persistent=true]|witch
 Suối Rửa Tội|Thủy sứ|Lời thề cũ làm đục nước nguồn.|Thanh tẩy suối|prismarine_bricks|drowned
 Kho Thần Binh|Thợ rèn trời|Thanh kiếm bị bẻ thành ba đoạn.|Rèn kiếm thề|iron_block|piglin_brute
 Đài Nhật Miện|Sứ giả nắng|Mặt trời dừng giữa trưa.|Xoay nhật miện|yellow_terracotta|husk
 Cung Nguyệt Quế|Cung thủ trăng|Trăng khuyết giấu một phần mật thư.|Giải mật thư|calcite|stray
 Điện Thề|Vệ sĩ phản thệ|Một vị thần đã phản bội.|Xác nhận lời thề|chiseled_quartz_block|wither_skeleton
 Hành Lang Thiên Luật|Kẻ chép luật|Điều luật cuối bị xóa.|Khắc lại luật|smooth_sandstone|pillager
 Ngai Trời Trống|Tổng lãnh vệ|Các thần đã rời đi trước đại nạn.|Thu thập thần dụ|quartz_pillar|vindicator
 Bờ Tro|Tàn binh|Mưa tro rơi xuống quê nhà.|Dựng lều cứu nạn|basalt|husk
 Cầu Gãy|Kẻ phá cầu|Đoàn người mắc kẹt bên kia vực.|Nối nhịp cầu|cracked_stone_bricks|skeleton
 Hang Rồng Cuối|Long hồn|Rồng cuối cùng trao lại hơi thở.|Hứng lửa rồng|nether_bricks|wither_skeleton
 Phố Ngập|Người chìm|Biển dâng qua mái nhà.|Mở cống thoát|weathered_copper|drowned
 Rừng Hóa Đá|Thú hóa thạch|Rễ cây ôm mầm sống cuối.|Cứu mầm xanh|tuff|spider
 Vết Nứt Đỏ|Kỵ binh tận diệt|Bầu trời vỡ thành những mảnh gương.|Vá trời|red_concrete|piglin_brute
 Hầm Bình Minh|Lính đào ngũ|Bình minh bị nhốt dưới lòng đất.|Giải phóng ánh sáng|deepslate_bricks|pillager
 Đài Tưởng Niệm|Vong linh tuyết|Tiếng gọi đồng đội vọng từ bia đá.|Ghi danh người ngã xuống|snow_block|stray
 Lò Tái Tạo|Kẻ luyện tro|Tro tàn có thể đúc thành chìa khóa.|Đúc chìa Khởi Nguyên|chiseled_polished_blackstone|witch
 Ngưỡng Sáng Thế|Thủ vệ hạt giống|Chỉ còn một hạt giống để viết lại thế giới.|Trao hạt giống|obsidian|vindicator
 """.lines().map(line->line.split("[|]")).map(a->new Zone(a[0],a[1],a[2],a[3],a[4],a[5])).toList();
 static int index(int floor){return Math.floorMod((floor-501)/10,50);}
 static Zone zone(int floor){
  var base=ALL.get(index(floor));
  if(floor<=1000||floor>2500)return base;
  int chapter=(floor-1001)/500;
  String stone=new String[]{"crying_obsidian","quartz_block","amethyst_block"}[chapter];
  return new Zone(PactChapters.area(floor),base.enemy(),base.story(),base.task(),stone,base.mob());
 }
 enum Kind { BATTLE, REST, TREASURE, TRADE, PUZZLE, DEFEND, SURVIVE, CLAIM, HUNT, RACE, MINI, ESCORT, COLLAPSE, BREACH }
 static Kind kind(TowerDirector.Objective o){
  return switch(o.family()){
   case BATTLE->Kind.BATTLE; case HUNT->Kind.HUNT; case PROTECT->Kind.DEFEND;
   case SURVIVE->Kind.SURVIVE; case CAPTURE->Kind.CLAIM; case ESCORT->Kind.ESCORT;
   case RUNE->Kind.PUZZLE; case COLLAPSE->Kind.COLLAPSE; case BREACH->Kind.BREACH;
   case MINI->Kind.MINI; case TREASURE->Kind.TREASURE; case REST->Kind.REST;
   case TRADE->Kind.TRADE; case RACE->Kind.RACE;
  };
 }
 static Kind round(int floor,int wave,int total){
  if(wave<=0||wave>total)return Kind.BATTLE;
  return kind(TowerDirector.preview(java.math.BigInteger.valueOf(floor),wave,total,Math.floorMod(floor,5)==0,false).objective());
 }
}

package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ScreenEvent;
import java.nio.file.*;
/** Test JAR ONLY. The actual GUI item renderer receives isolated stacks, never writes inventory. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public class CelestialStudioQA {
 static final int[][] sets={{1,2,16,7,8,14,15},{3,5,6,19,24,32,13},{10,11,12,13,9,25,26},{4,17,18,20,21,22,23},{27,28,29,30,31,32,15},{1,2,3,4,5,6,7},{},{}};
 static final String[][] labels={{"Bình Minh","Vũ Nguyệt","Long Hỏa","Sao Băng","Sương Lam","Hộ thuẫn","Ngân Hà"},{"Lưu Quang","Vân Hải","Dạ Khúc","Vân Long","Tinh Vân","Hắc Tinh","Thiên Sơn"},{"Mạch Sao","Thời Vũ","Tĩnh Tâm","Thiên Sơn","Hồng Nguyệt","Tuyết Linh","Lôi Vũ"},{"Thiên Thạch","Bạch Phong","Phá Sơn","Liên Hoa","Song Nguyệt","Xích Ảnh","Băng Tâm"},{"U Minh","Nhật Thực","Tinh Hà","Phượng Viêm","Lôi Vực","Hắc Tinh","Ngân Hà"},{"Mũ","Giáp","Quần","Giày","Mạch Sao","Thiên Sơn","Hộ thuẫn"},{"Kiếm","Dao găm","Rìu","Chùy","Đinh ba","Liềm","Chiến trượng"},{"Vuốt","Quyền giáp","Trọng khí","Pháo","Cưa","Chảo","Đũa phép"}};
 static final String[] ids={"minecraft:diamond_sword","aquaculture:diamond_fillet_knife","minecraft:diamond_axe","simplyswords:frostfall","cataclysm:astrape","simplyswords:livyatan","simplyswords:magiblade","cataclysm:tidal_claws","cataclysm:gauntlet_of_bulwark","cataclysm:the_annihilator","cataclysm:laser_gatling","cataclysm:meat_shredder","farmersdelight:skillet","irons_spellbooks:cinderous_soulcaller"};
 static ItemStack extra(String id){return new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id)));}
 static boolean tested;
 static void verifyAll(){
  int checked=0,states=0;
  for(String group:CelestialForge.GROUPS)for(int i=0;i<24;i++)for(int g=1;g<=12;g++)
   for(int d=0;d<(group.equals("shield")?2:group.equals("bow")||group.equals("crossbow")?4:1);d++){
    var loc=new net.minecraft.resources.ResourceLocation("isekai","item/celestial/"+group+"/"+i+"_"+g+"_"+d);
    if(!PactGearModelClient.models.containsKey(loc))throw new AssertionError(loc);states++;
   }
  for(String id:ids){
   var x=extra(id);int old=CelestialWardrobe.style(id);
   var tag=x.m_41783_()==null?null:x.m_41783_().m_6426_();
   try{
    CelestialWardrobe.set(id,-1);
    if(PactGearModelClient.model(x,null)!=null)throw new AssertionError("opt-out "+id);
    for(int n=0;n<288;n++){
     CelestialWardrobe.set(id,n);
     var loc=new net.minecraft.resources.ResourceLocation("isekai","item/celestial/"+CelestialForge.category(id)+"/"+(n/12)+"_"+(n%12+1)+"_0");
     var expected=PactGearModelClient.models.get(loc);
     if(expected==null||expected!=PactGearModelClient.model(x,null)||!java.util.Objects.equals(tag,x.m_41783_()))throw new AssertionError(loc);
     checked++;
    }
    x.m_41784_().m_128405_("CustomModelData",1);
    if(PactGearModelClient.model(x,null)!=null)throw new AssertionError("custom "+id);
   }finally{CelestialWardrobe.set(id,old);}
  }
  System.out.println("CF EXTENDED states="+states+" selected="+checked+" controls="+ids.length);
  tested=true;
 }
 static int last=-2;static long at;
 static ItemStack[][] cache;
 static ItemStack stack(int id,int grade){
  var x=new ItemStack(ForgeRegistries.ITEMS.getValue(TowerKit.key(id,grade)));
  x.m_41784_().m_128405_("vtGear",id);x.m_41784_().m_128405_("vtGrade",grade);
  return x;
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||!(mc.f_91080_ instanceof net.minecraft.client.gui.screens.PauseScreen))return;
  if(System.currentTimeMillis()>at){
   at=System.currentTimeMillis()+450;
   int page=-1;
   try{page=Integer.parseInt(Files.readString(Path.of("studio.txt")).trim());}catch(Exception ignored){}
   if(page!=last){
    last=page;
    if(page>=0&&page<sets.length){
     if(!tested)verifyAll();
     cache=new ItemStack[3][7];
     for(int row=0;row<3;row++)for(int j=0;j<7;j++){
      if(page>=6)cache[row][j]=extra(ids[(page-6)*7+j]);
      else if(page!=5)cache[row][j]=stack(sets[page][j],4+4*row);
      else if(j>=4)cache[row][j]=stack(new int[]{10,13,14}[j-4],new int[]{4,8,10}[row]);
      else{
       var x=new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond_"+new String[]{"helmet","chestplate","leggings","boots"}[j])));
       x.m_41784_().m_128405_("ikRelic",1);x.m_41784_().m_128405_("ikTier",new int[]{4,8,10}[row]);
       if(row==2)x.m_41784_().m_128405_("ikGearArmor313",43+j);
       cache[row][j]=x;
       System.out.println("STUDIO armor "+PactGearAffixes.family(x)+" "+PactGearAffixes.grade(x));
      }
     }
     int valid=0;
     for(int t=1;t<=32;t++)for(int g=1;g<=12;g++){
      var x=stack(t,g);var before=x.m_41783_().m_6426_();
      var model=PactGearModelClient.model(x,null);
      var key=CelestialForge.preview(x).orElse(null);
      if(key!=null){
       String name="item/celestial/"+key.group()+"/"+CelestialForge.DESIGNS.indexOf(key.design())+"_"+g+"_0";
       if(PactGearModelClient.models.get(new net.minecraft.resources.ResourceLocation("isekai",name))!=model)throw new AssertionError(name);
      }
      if(model!=null&&before.equals(x.m_41783_()))valid++;
     }
     System.out.println("STUDIO baked="+PactGearModelClient.models.size()+" valid="+valid);
    }
   }
  }
  if(last<0||last>=sets.length)return;
  var gg=e.getGuiGraphics();var font=mc.f_91062_;
  gg.m_280262_();gg.m_280168_().m_85836_();gg.m_280168_().m_252880_(0,0,300);
  int w=gg.m_280182_(),h=gg.m_280206_();
  int cell=Math.min((w-72)/7,(h-95)/3),left=(w-7*cell)/2,top=(h-3*cell)/2;
  gg.m_280509_(0,0,w,h,0xff091326);
  gg.m_280509_(left,top-14,w-left,top-13,0xffd8b779);
  gg.m_280509_(left,h-top+9,w-left,h-top+10,0xffd8b779);
  gg.m_280137_(font,"I S E K A I     /     C E L E S T I A L   F O R G E",w/2,top-32,0xfff9dc98);
  for(int r=0;r<3;r++){
   int y=top+r*cell;
   gg.m_280137_(font,new String[]{"IV","VIII",last==5?"X":"XII"}[r],left/2,y+cell/2,0xffefcd88);
   for(int j=0;j<7;j++){
    int x=left+j*cell;
    gg.m_280509_(x+1,y+1,x+cell-1,y+cell-1,r==2?0xff162941:0xff112037);
    var p=gg.m_280168_();p.m_85836_();p.m_252880_(x+4,y+3,0);
    float q=(cell-8)/16f;p.m_85841_(q,q,1);
    if(last>=6){
     String id=ids[(last-6)*7+j];int old=CelestialWardrobe.style(id);
     try{CelestialWardrobe.set(id,(j*3+last)%24*12+4*r+3);gg.m_280480_(cache[r][j],0,0);}
     finally{CelestialWardrobe.set(id,old);}
    }else gg.m_280480_(cache[r][j],0,0);
    p.m_85849_();
    if(r==2)gg.m_280137_(font,labels[last][j],x+cell/2,h-top+20,0xffa8e4ed);
   }
  }
  gg.m_280262_();gg.m_280168_().m_85849_();
 }
}

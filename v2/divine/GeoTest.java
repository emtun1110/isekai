package vn.isekai;
import software.bernie.geckolib.loading.json.raw.Model;
import software.bernie.geckolib.util.JsonUtil;
import software.bernie.geckolib.loading.object.*;
import software.bernie.geckolib.cache.object.*;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
class GeoTest implements DivineGeo.Output {
    static String read(String path)throws Exception{
        try(var in=GeoTest.class.getResourceAsStream("/assets/isekai/"+path)){
            return new String(in.readAllBytes(),StandardCharsets.UTF_8);
        }
    }
    static BakedGeoModel model(String id)throws Exception{
        return BakedModelFactory.DEFAULT_FACTORY.constructGeoModel(GeometryTree.fromModel(
            JsonUtil.GEO_GSON.fromJson(read("geo/"+id+".geo.json"),Model.class)));
    }
    static BakedAnimations animation(String id)throws Exception{
        return JsonUtil.GEO_GSON.fromJson(JsonParser.parseString(read("animations/"+id+".animation.json"))
            .getAsJsonObject().get("animations"),BakedAnimations.class);
    }
    int count;long hash;
    public void cube(GeoCube c,double x,double y,double z,double r,int tile){
        assert tile>=0&&tile<6&&Double.isFinite(x+y+z+r)&&Math.abs(x)<40&&Math.abs(y)<40;
        assert c.quads().length==6;
        for(var face:c.quads())for(var v:face.vertices()){
            assert v.texU()>=0&&v.texU()<=1&&v.texV()>=0&&v.texV()<=1;
        }
        hash=hash*31+Double.doubleToLongBits(x+y+z+r);count++;
    }
    public static void main(String[] args)throws Exception{
        int total=0;
        for(int k=0;k<5;k++){
            String id=DivineGeo.IDS[k];
            var geo=model(id);var animation=animation(id);
            var img=ImageIO.read(GeoTest.class.getResource("/assets/isekai/textures/entity/"+id+".png"));
            assert img.getWidth()==256&&img.getHeight()==256;
            for(int detail=2;detail<=3;detail++)for(int motion=0;motion<=2;motion++){
                var plan=new DivinePlan(null,(k+1)*500,1,2,1,4,25,20,motion,detail,true,1);
                var rig=new DivineBody(plan,2,1,4,25,20,motion,0);
                GeoTest start=new GeoTest(),end=new GeoTest();
                DivineGeo.sample(geo,animation,rig,0,motion,start);
                DivineGeo.sample(geo,animation,rig,15,motion,end);
                assert start.count==end.count&&start.count>50;
                assert (start.hash==end.hash)==(motion==0):id;
                if(detail==3&&motion==2)total+=start.count;
            }
        }
        assert total==744:total;
        System.out.println("PASS GeckoLib 5 models, 744 cubes, UV, animations and LOD");
    }
}

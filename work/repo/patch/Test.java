package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;

class Isekai {
    static int free;
    static String[] result;
    static int freeSlots(ServerPlayer p) { return free; }
    static void btn(ServerPlayer p, String... pairs) {result=pairs;}
}
class Realm {
    static boolean warned;
    static void msg(ServerPlayer p,String s) {warned=true;}
}
class Shop14 {
    static boolean store(List<Object> stacks,String key,int count) {
        int max=key.equals("minecraft:torch") || key.equals("minecraft:stone_bricks") ? 64 : 1;
        for (;count>0;count-=max) {
            if(stacks.size()==36)return false;
            stacks.add(key);
        }
        return true;
    }
}
public class Test {
    public static void main(String[] args) {
        int checks=0;
        for(int id:new int[]{24,5}) for(int free=0;free<=36;free++) {
            var g=Catalog.ALL[id];
            Isekai.free=free;
            Isekai.result=null;
            Realm.warned=false;
            List<String> pairs=new ArrayList<>(), expected=new ArrayList<>();
            for(int n:new int[]{1,5,10,64}) {
                var pair=List.of("×"+n,"vbb"+id+"_"+n);
                pairs.addAll(pair);
                int slots=id==24?n:g.count()*n+2*n+(9*n+63)/64;
                if(slots<=free)expected.addAll(pair);
            }
            Capacity.buttons(null,pairs.toArray(new String[0]),g);
            if(Realm.warned!=expected.isEmpty() || !Arrays.equals(Isekai.result,
               expected.isEmpty()?null:expected.toArray(new String[0])))throw new AssertionError(id+" "+free);
            checks++;
        }
        System.out.println(checks+" capacity checks passed");
    }
}

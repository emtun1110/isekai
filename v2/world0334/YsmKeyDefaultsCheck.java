public class YsmKeyDefaultsCheck{
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  String key="key_key.yes_steve_model.animation_roulette.desc:",base="key_Khế Ước • Chiêu 1:key.keyboard.z\r\nfov:0.9\r\n";
  String fresh=Update.ysmOptions(base);need(fresh.equals(base+key+"key.keyboard.f10\r\n"),"only new YSM binding");
  String old=base+key+"key.keyboard.z\r\n";need(Update.ysmOptions(old).equals(fresh),"plain Z conflict resolved");
  String custom=base+key+"key.keyboard.p\r\n";need(Update.ysmOptions(custom).equals(custom),"existing custom preserved");
  String occupied=base+"key_test:key.keyboard.f10\r\n";need(Update.ysmOptions(occupied).endsWith(key+"key.keyboard.unknown\r\n"),"no new conflict");
  String modifier=base+key+"key.keyboard.z:ALT\r\n";need(Update.ysmOptions(modifier).equals(modifier),"intentional modifier preserved");
  need(Update.ysmOptions(fresh).equals(fresh),"idempotent");
  System.out.println("YSM Z KEY DEFAULT PASS");
 }
}

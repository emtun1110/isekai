package vn.isekai;

import java.nio.file.*;
import java.util.*;

final class PackKeyProfileCheck {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 static void run()throws Exception{
  var expected=PactKeyProfile.read(Files.newBufferedReader(Path.of("v2/key-profile.tsv")));
  check("key.keyboard.apostrophe".equals(expected.get("Khế Ước • Tháp Vọng Tinh")),"Apostrophe is quick tower menu");
  check(PactKeyProfile.isekaiCode("Tháp Vọng Tinh")==39,"GLFW apostrophe code");
  check(expected.size()>=115,"Expected full photographed profile");
  check(expected.equals(PactKeyProfile.defaults()),"Packaged reset profile must equal photographed table");
  check("key.keyboard.n".equals(expected.get("Khế Ước • Tinh bàn")),"N is menu");
  check("key.keyboard.m".equals(expected.get("gui.xaero_open_map")),"M is Xaero map");
  check("key.keyboard.i".equals(expected.get("Khế Ước • Tuyệt kỹ")),"I is ultimate");
  check("key.keyboard.unknown".equals(expected.get("Khế Ước • Lướt")),"Unbound defaults remain unbound");
  check("key.keyboard.unknown".equals(expected.get("key.trashslot.delete_all")),"Do not bind destructive delete all");
  check("key.keyboard.x".equals(expected.get("key.cataclysm.ability"))&&"key.keyboard.x".equals(expected.get("Khế Ước • Chiêu 2")),"Intentional screenshot overlap retained");
  check(!expected.containsKey("key.sophisticatedbackpacks.toggle_upgrade_5")&&!expected.containsKey("key.irons_spellbooks.spell_quick_cast_1"),"Unseen cropped entries must remain unchanged");
  // Real shared applyDefaults path, with explicit options loaded afterwards.
  class Entry implements PactKeyProfile.Binding{
   String id,reset,current;
   Entry(String id,String reset,String current){this.id=id;this.reset=reset;this.current=current;}
   public String id(){return id;}
   public boolean usesCurrentDefault(){return reset.equals(current);}
   public void setResetDefault(String x){reset=x;}
   public void setCurrent(String x){current=x;}
  }
  var fresh=new Entry("Khế Ước • Tinh bàn","key.keyboard.m","key.keyboard.m");
  var custom=new Entry("Khế Ước • Tinh bàn","key.keyboard.m","key.keyboard.j");
  var disabled=new Entry("Khế Ước • Kho","key.keyboard.b","key.keyboard.b");
  var tower=new Entry("Khế Ước • Tháp Vọng Tinh","key.keyboard.unknown","key.keyboard.unknown");
  var towerCustom=new Entry("Khế Ước • Tháp Vọng Tinh","key.keyboard.apostrophe","key.keyboard.f9");
  var unseen=new Entry("unseen","key.keyboard.f8","key.keyboard.f12");
  PactKeyProfile.applyDefaults(List.of(fresh,custom,disabled,unseen,tower,towerCustom));
  check(fresh.reset.equals("key.keyboard.n")&&fresh.current.equals("key.keyboard.n"),"Fresh default + reset both N");
  check(custom.reset.equals("key.keyboard.n")&&custom.current.equals("key.keyboard.j"),"Existing custom current untouched");
  check(disabled.reset.equals("key.keyboard.unknown")&&disabled.current.equals("key.keyboard.unknown"),"Reset to unbound");
  check(tower.reset.equals("key.keyboard.apostrophe")&&tower.current.equals("key.keyboard.apostrophe"),"Tower fresh default");
  check(towerCustom.reset.equals("key.keyboard.apostrophe")&&towerCustom.current.equals("key.keyboard.f9"),"Tower custom remap preserved");
  check(unseen.reset.equals("key.keyboard.f8")&&unseen.current.equals("key.keyboard.f12"),"Unseen untouched");
  fresh.current="key.keyboard.m"; // Explicit old options line restored by Forge loader.
  PactKeyProfile.applyDefaults(List.of(fresh,custom,disabled,unseen,tower,towerCustom));
  check(fresh.current.equals("key.keyboard.m")&&fresh.reset.equals("key.keyboard.n"),"Explicit existing M remains custom");
  check(PactKeyProfile.isekaiCode("Tinh bàn")==78&&PactKeyProfile.isekaiCode("Tuyệt kỹ")==73&&PactKeyProfile.isekaiCode("Lướt")==-1,"Actual registration codes");
  System.out.println("PACK KEY PROFILE PASS "+expected.size());
 }
 public static void main(String[] args)throws Exception{run();}
}

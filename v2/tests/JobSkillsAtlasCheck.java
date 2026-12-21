package vn.isekai;
import java.util.List;
public final class JobSkillsAtlasCheck {
 public static void main(String[] args){
  var view=new PactAtlas(null);
  view.tab=1;
  view.live.add(PactIndex.entry(1,"khue jobskill 1","Bước vô thanh • Khóa Lv50"));
  view.live.add(PactIndex.entry(1,"khue jobskill 2","Ám kích • Khóa Lv58"));
  view.live.add(PactIndex.entry(1,"khue bindskill 1","Bước vô thanh"));
  view.live.add(PactIndex.entry(1,"khue hoc 8","Chiêu cũ"));
  view.skillInfo.put(1,new PactSkillInfo.Detail("Bước vô thanh",List.of("Ẩn thân 3 giây.")));
  view.filter();
  for(var e:view.shownRows)if(e.cmd().startsWith("khue hoc ")||e.cmd().startsWith("khue bindskill "))throw new AssertionError("legacy/cross menu rows visible");
  var first=view.shownRows.stream().filter(e->e.cmd().equals("khue jobskill 1")).findFirst().orElseThrow();
  if(PactAtlas.skillId(first)!=1)throw new AssertionError("locked move must have hover detail");
  view.pick(first);
  if(view.choice!=first)throw new AssertionError("open detail without closing");
  System.out.println("JOB SKILLS MENU PASS");
 }
}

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
  view.live.add(PactIndex.entry(1,"khue evo 26 2","Hỗ trợ"));
  view.filter();
  if(view.shownRows.stream().noneMatch(e->e.cmd().equals("khue evo 26 2")))throw new AssertionError("evolution choice");
  for(var e:view.shownRows)if(e.cmd().startsWith("khue hoc ")||e.cmd().startsWith("khue bindskill "))throw new AssertionError("legacy/cross menu rows visible");
  var first=view.shownRows.stream().filter(e->e.cmd().equals("khue jobskill 1")).findFirst().orElseThrow();
  if(PactAtlas.skillId(first)!=1)throw new AssertionError("locked move must have hover detail");
  view.pick(first);
  if(view.choice!=first)throw new AssertionError("open detail without closing");
  view.back();
  var legacy=new PactAtlas.JobMeta(7,3,"Đã tối đa");
  var dash=new PactAtlas.JobMeta(26,4,"Nâng • 4 SP");
  var locked=new PactAtlas.JobMeta(26,0,"Cần Lv30");
  if(legacy.max()!=3||legacy.canUpgrade()||!dash.canUpgrade()||!dash.badge().equals("4/10")||locked.canUpgrade()
     ||!new PactAtlas.JobMeta(26,10,"Nâng").badge().equals("MAX")
     ||new PactAtlas.JobMeta(26,10,"Nâng").canUpgrade())throw new AssertionError("rank UI");
  view.jobMeta.put(1,legacy);
  view.filter();
  if(view.shownRows.stream().anyMatch(e->e.cmd().equals(PactAtlas.RESET_JOB)))throw new AssertionError("reset must not show for another job");
  view.jobMeta.put(1,dash);
  view.filter();
  var reset=view.shownRows.stream().filter(e->e.cmd().equals(PactAtlas.RESET_JOB)).findFirst().orElseThrow();
  view.pick(reset);
  if(!view.resetJobChoice())throw new AssertionError("reset must open confirmation");
  view.m_7933_(257,0,0);
  if(!view.resetJobChoice())throw new AssertionError("repeated Enter must not confirm");
  view.back();
  if(view.resetJobChoice())throw new AssertionError("cancel must leave confirmation");
  System.out.println("JOB SKILLS MENU PASS");
 }
}

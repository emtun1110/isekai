package vn.isekai;
final class SkillPulseCheck {
 static void must(boolean b,String label){if(!b)throw new AssertionError(label);}
 public static void main(String[] args){
  var state=new PactSkillPulse();
  long s=1_000_000_000L;
  must(state.press(1,true,true,0),"first");
  must(state.reject(1,"Chưa học kỹ năng.",10),"first popup");
  for(int i=1;i<=29;i++){
   long t=i*s/10;
   must(!state.press(1,true,true,t),"held key");
   state.press(1,false,false,t);
   must(!state.press(1,true,true,t),"same rejected key");
   must(!state.reject(1,"Không đổi",t),"popup must not reset");
  }
  must(state.notice(3*s+9).equals("Chưa học kỹ năng."),"visible at 3s minus 1");
  must(state.notice(3*s+10).isEmpty(),"expires exactly");
  must(!state.press(1,true,true,4*s),"held across expiry");
  state.press(1,false,false,4*s);
  must(state.press(1,true,true,4*s+1),"new press after expiry");
  must(state.reject(1,"Thiếu mana",4*s+2),"show after new press");
  must(state.press(2,true,true,4*s+3),"other skill still works");
  must(!state.reject(2,"Hồi chiêu",4*s+4),"different refusal cannot replace current popup");
  state.clear();
  must(state.notice(4*s+5).isEmpty()&&state.press(1,true,true,4*s+5),"clear on disconnect");
  System.out.println("SKILL HOTBAR 3S PASS");
 }
}

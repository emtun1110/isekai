package vn.isekai;
final class ShadowVeilClockCheck {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  Object a=new Object(), b=new Object();int[] done={0};
  var state=new PactShadowVeilClock(a,100,5,()->done[0]++);
  check(state.valid(a,100,true)&&state.valid(a,199,true)&&!state.valid(a,200,true));
  check(!state.valid(a,99,true)&&!state.valid(b,101,true)&&!state.valid(a,101,false));
  state.finish();state.finish();check(done[0]==1&&!state.valid(a,100,true));
  System.out.println("SHADOW VEIL CLOCK PASS");
 }
}

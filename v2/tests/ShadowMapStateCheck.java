package vn.isekai;
import java.util.UUID;
final class ShadowMapStateCheck {
 public static void main(String[] args){
  var s=new PactShadowMapState();var a=UUID.randomUUID();var b=UUID.randomUUID();
  s.receive("42|1|"+a);s.receive("19|1|"+b);
  check(s.hidden(42)&&s.hidden(a)&&s.hidden(b)&&!s.hidden(41));
  s.receive("42|0|"+b);
  check(s.hidden(a)&&s.hidden(b));
  s.receive("42|0|"+a);
  check(!s.hidden(42)&&!s.hidden(a)&&s.hidden(b));
  s.receive("3|1|garbage");
  check(!s.hidden(3));
  s.clear();
  check(!s.hidden(b));System.out.println("SHADOW XAERO STATE PASS");
 }
 static void check(boolean c){if(!c)throw new AssertionError();}
}

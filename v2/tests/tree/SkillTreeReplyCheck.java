package vn.isekai;
final class SkillTreeReplyCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[]a){
  String digits="1"+"0".repeat(399);
  String p="17|4|24|22|10300|77|1|Đã xem\n"+digits+"\nDAMAGE,GUARD";
  var r=PactTreeReply.parse(p,17);
  check(r!=null&&r.state().rank(1)==1&&r.state().available()==22&&r.status().equals("Đã xem")&&r.quote()==77,"read only server snapshot");
  check(r.canUse(2)&&!r.canUse(17),"only hooked stats visible as actionable");
  check(PactTreeReply.parse(p,18)==null,"stale reply ignored");
  check(PactTreeReply.parse(p.replace(digits,"1"),17)==null,"truncated map rejected");
  check(PactTreeReply.parse(p.replace("|22|","|99|"),17)==null,"inconsistent point safety");
  check(PactTreeReply.parse(p.replace("|77|1|","|0|1|"),17)==null,"no phantom quote");
  System.out.println("SKILL TREE REPLY PASS");
 }
}

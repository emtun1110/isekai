package vn.isekai;
final class AtlasMemoryProbe {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var mem=new AtlasSessionMemory<String>();
  var a=new Object();var b=new Object();
  mem.put(a,"filter/page/rail");
  need(mem.get(a).equals("filter/page/rail"),"same connection resumes");
  need(mem.get(b)==null&&mem.get(a)==null,"different connection cannot inherit");
  mem.put(b,"new");need(mem.get(b).equals("new"),"new connection state");
  need(mem.get(null)==null&&mem.get(b)==null,"disconnect clears");
  mem.put(null,"unsafe");need(mem.get(null)==null,"no session no memory");
  System.out.println("Atlas same-connection view memory PASS");
 }
}

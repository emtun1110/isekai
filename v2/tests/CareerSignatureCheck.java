package vn.isekai;
import java.util.*;
final class CareerSignatureCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var names=new HashSet<String>();
  for(int kit=0;kit<32;kit++)if(kit!=26){
   var d=PactCareerSignature.design(kit);ok(names.add(d.name()),"distinct identity");
   ok((d.buildMask()&d.spendMask())==0&&d.cap()>=2&&d.cap()<=4&&d.lifetime()<=300,"bounded combo");
   var p=PactCareerSignature.Progress.EMPTY;long clock=10;
   var builds=new ArrayList<Integer>();
   for(int s=0;s<5;s++)if(d.build(s))builds.add(s);
   for(int i=0;i<d.cap();i++){
    p=PactCareerSignature.after(d,p,builds.get(i%builds.size()),clock++,true,PactCareerSignature.ALL,42);
   }
   ok(p.charges()==d.cap(),"each design reaches cap "+d.name());
   int spend=0;while(!d.spend(spend))spend++;
   ok(PactCareerSignature.ready(d,p,spend,clock),"finisher ready");
   var miss=PactCareerSignature.after(d,p,spend,clock,false,0,0);
   ok(miss.equals(p),"miss cannot spend");
   var used=PactCareerSignature.after(d,p,spend,clock,true,PactCareerSignature.ALL,42);
   ok(used.charges()==0&&!PactCareerSignature.ready(d,used,spend,clock),"consume exactly once");
   ok(!PactCareerSignature.ready(d,p,spend,clock+d.lifetime()+1),"expires");
  }
  ok(names.size()==31,"all 31 signature designs");
  System.out.println("31 CAREER SIGNATURES BUILD SPEND EXPIRY PASS");
 }
}

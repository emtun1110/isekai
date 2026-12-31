"""Compare extracted production preference and numeric parsing against the frozen prior semantics."""
from pathlib import Path as P
import tempfile, subprocess
s=P('v2/hud038/src/Royal.java').read_text()
def cut(a,b):
 i=s.index(a)
 return s[i:s.index(b,i)]
code='''import java.util.*;
public class Royal053Audit {
 static Properties cfg=new Properties();
 '''+cut(' static int get(', ' static int val(')+cut(' static int num(', ' private static final String[] EMPTY')+'''
 static int oldGet(String key,int def){try{int n=Integer.parseInt(cfg.getProperty(key));return key.equals("slot")&&(n<0||n>2)?def:n;}catch(Exception x){return def;}}
 static int oldNum(String s){try{return Integer.parseInt(s.replaceAll("[^0-9]",""));}catch(Exception e){return 0;}}
 static void eq(int a,int b,String name){if(a!=b)throw new AssertionError(name+": "+a+" vs "+b);}
 public static void main(String[] args){
  for(String s:new String[]{null,"","0","-3","+4","2147483647","2147483648","0000000000000001","١٢٣","9 7 x 23","-1/20","1.000.000"," 3","NaN","-2147483648","２","9223372036854775807"}){
   eq(num(s),oldNum(s),"num "+s);
   for(String k:new String[]{"slot","0.off0","0.theme"}){if(s==null)cfg.remove(k);else cfg.setProperty(k,s);eq(get(k,17),oldGet(k,17),"preference "+s);}
  }
  Random rng=new Random(391);String chars="abc0123456789 +-,./á١１";
  for(int n=0;n<12000;n++){int len=rng.nextInt(30);StringBuilder b=new StringBuilder();for(int i=0;i<len;i++)b.append(chars.charAt(rng.nextInt(chars.length())));String s=b.toString();eq(num(s),oldNum(s),"random "+s);}
  cfg.clear();eq(get(null,17),oldGet(null,17),"null key");eq(get("0.theme",0),0,"unset theme");cfg.setProperty("slot","1");cfg.setProperty("1.theme","4");eq(get("1.theme",0),4,"live change");cfg.setProperty("1.theme","2");eq(get("1.theme",0),2,"live change");
  System.out.println("ROYAL PARSE PASS 12000 randomized and missing/malformed/live preference cases");
 }
}
'''
with tempfile.TemporaryDirectory() as d:
 f=P(d)/'Royal053Audit.java';f.write_text(code)
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-encoding','UTF-8','-d',d,str(f)],check=True)
 subprocess.run(['java','-cp',d,'Royal053Audit'],check=True)

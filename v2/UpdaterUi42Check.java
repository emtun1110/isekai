/** Pure tests for the visual progress formatter. Never opens a world or network. */
public class UpdaterUi42Check {
 static void ck(boolean x,String what){if(!x)throw new AssertionError(what);}
 public static void main(String[] args){
  for(int percent=0;percent<=100;percent++){
   String line=Update.progressLine(percent*1048576L,100*1048576L,12.5*1048576.);
   ck(line.contains("Da tai "+percent+"%")&&line.contains("MiB/s")&&line.contains("con "),"format "+percent);
   var m=java.util.regex.Pattern.compile("\\[([#.]{24})\\]").matcher(line);
   ck(m.find()&&m.group(1).chars().filter(c->c=='#').count()==percent*24/100,"bar "+percent);
  }
  ck(Update.progressLine(0,0,0).contains("--"),"unknown size");
  ck(!Update.progressLine(0,-1,Double.NaN).contains("NaN"),"invalid rate");
  ck(Update.progressLine(Long.MAX_VALUE,1,1).contains("100%"),"clamp");
  ck(!Update.progressLine(5,1,1).contains("con -"),"eta nonnegative");
  ck(Update.displayMode("both").equals("CLIENT + SERVER")&&Update.displayMode("server").equals("SERVER"),"modes");
  System.out.println("UPDATER UI 4.3 PASS 101 percentages, unknown length, zero/invalid speed, bounds and all modes");
 }
}

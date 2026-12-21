package vn.isekai;

/** Active spell time is separate from cooldowns and uses bound physical slots. */
final class PactSkillActiveHud {
 static final int SLOTS=5, COLOR=0xffd4a5ff;
 static int seconds(long ticks){return (int)((Math.max(0L,Math.min(300L,ticks))+19)/20);}
 static int[] decode(String payload){
  if(payload==null||payload.length()>14)return new int[SLOTS];
  String[] fields=payload.split(",",-1);
  if(fields.length!=SLOTS)return new int[SLOTS];
  int[] value=new int[SLOTS];
  for(int i=0;i<SLOTS;i++){
   if(!fields[i].matches("[0-9]{1,2}"))return new int[SLOTS];
   int seconds=Integer.parseInt(fields[i]);
   if(seconds>15)return new int[SLOTS];
   value[i]=seconds;
  }
  return value;
 }
 private PactSkillActiveHud(){}
}

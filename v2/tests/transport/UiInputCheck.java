package vn.isekai;
import java.util.*;
/** Bounded transport contracts; real client RED is stage3 paced-fast/rapid-lock/rapid-atlas/career-keys. */
final class UiInputCheck {
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] args){
  var pick=PactUiInput.parseAppraisal("appraisal pick 12 34 35 1",0);
  ok(pick!=null&&pick.valid()&&pick.command().equals("appraisal pick 12 34 35 1"),"exact pick");
  var lock=PactUiInput.parseAppraisal("appraisal lock 12 34 35",1);
  ok(lock!=null&&lock.valid()&&lock.command().equals("appraisal lock 12 34 35 1"),"desired idempotent lock");
  for(String invalid:List.of("op AuditGuest","appraisal pick 12 34 36 1","appraisal pick 12 34 4 2","appraisal pick -1 34 4 1","appraisal sell 1 1 0","appraisal open 0","appraisal confirm 2 3 2147483648","appraisal open 4 extra","appraisal lock 12 34 36"))ok(PactUiInput.parseAppraisal(invalid,1)==null,"invalid "+invalid);
  ok(!new PactUiInput.Request(100,1,2,3,4).valid(),"unknown opcode");
  ok(!new PactUiInput.Request(PactUiInput.SKILL,6,1,0,0).valid(),"career slot bounds");
  ok(!new PactUiInput.Request(PactUiInput.ATLAS,45,1,0,0).valid(),"atlas bounds");
  ok(new PactUiInput.Request(PactUiInput.ATLAS,44,1,0,0).command().equals("atlas 0 1 44"),"atlas panel derivation");
  ok(new PactUiInput.Request(PactUiInput.ATLAS,12,33,0,0).command().equals("atlas 12 33 12"),"atlas normal tab");
  var rate=new PactUiInput.Rates();long t=1000000000L;
  for(int i=0;i<35;i++){var r=new PactUiInput.Request(PactUiInput.PICK,12,i+1,i,1);ok(rate.allow(r,t+i*250000000L),"full ordinary selection "+i);}
  long now=t+9000000000L;int sent=0;for(int i=0;i<1000;i++)if(rate.allow(pick,now))sent++;ok(sent==PactUiInput.SHOP_BURST,"shop bounded "+sent);
  ok(rate.allow(new PactUiInput.Request(PactUiInput.ABANDON,17,0,0,0),now),"close not blocked by selection traffic");
  var openRate=new PactUiInput.Rates();var open=new PactUiInput.Request(PactUiInput.OPEN,17,0,0,0);ok(openRate.allow(open,t),"first open");ok(!openRate.allow(open,t),"replayed open");ok(!openRate.allow(new PactUiInput.Request(PactUiInput.OPEN,16,0,0,0),t),"old open");ok(openRate.allow(new PactUiInput.Request(PactUiInput.OPEN,18,0,0,0),t),"retry nonce");
  var skillRate=new PactUiInput.Rates();for(int round=0;round<6;round++)for(int i=1;i<=5;i++)ok(skillRate.allow(new PactUiInput.Request(PactUiInput.SKILL,i,round*5+i,0,0),t+round*3400000000L+i*15000000L),"physical burst");
  ok(!skillRate.allow(new PactUiInput.Request(PactUiInput.SKILL,5,30,0,0),t+30000000000L),"skill duplicate after cooldown");
  var atlasRate=new PactUiInput.Rates();for(int i=1;i<=35;i++)ok(atlasRate.allow(new PactUiInput.Request(PactUiInput.ATLAS,i%45,i,0,0),t+i*250000000L),"rapid atlas");
  ok(!atlasRate.allow(new PactUiInput.Request(PactUiInput.ATLAS,1,33,0,0),t+20000000000L),"stale atlas");
  var wrap=new PactUiInput.Rates();ok(wrap.allow(new PactUiInput.Request(PactUiInput.SKILL,1,Integer.MAX_VALUE,0,0),t),"serial MAX");ok(wrap.allow(new PactUiInput.Request(PactUiInput.SKILL,1,1,0,0),t+1000000000L),"serial wrap");ok(!wrap.allow(new PactUiInput.Request(PactUiInput.SKILL,1,Integer.MAX_VALUE,0,0),t+2000000000L),"stale prewrap");
  System.out.println("BOUNDED UI TRANSPORT PASS 35 SELECTION, 35 ATLAS, PHYSICAL CAREER BURSTS, NONCE/REPLAY/BUDGET/CLOSE");
 }
}

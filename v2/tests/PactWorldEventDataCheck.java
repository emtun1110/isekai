package vn.isekai;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
public final class PactWorldEventDataCheck{
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[]args){
  var d=new PactWorldEventData(new CompoundTag());BlockPos a=new BlockPos(500,80,500),b=new BlockPos(900,80,900);
  var event=d.schedule(a,"minecraft:plains",PactWorldRules.Kind.METEOR,1000,2);
  need(event!=null&&event.due()==1400&&event.expires()==6200&&!event.active(),"notice timing");
  need(d.schedule(a.m_7918_(20,0,20),"minecraft:plains",PactWorldRules.Kind.PORTAL,1000,3)==null,"regional cooldown");
  var other=d.schedule(b,"minecraft:forest",PactWorldRules.Kind.MERCHANT,1000,1);
  need(other!=null&&d.schedule(new BlockPos(1500,80,1500),"minecraft:plains",PactWorldRules.Kind.INVASION,1000,2)==null,"global cap");
  need(!d.activate(event.id(),1399),"no early start");need(d.activate(event.id(),1400),"activate on time");
  var p=UUID.randomUUID();
  need(d.progress(event.id(),p,0)==1&&d.progress(event.id(),p,0)==1,"same node cannot count twice");
  need(d.progress(event.id(),p,1)==3,"distinct nodes count");
  d.home(p,new BlockPos(210,64,220));
  var reload=new PactWorldEventData(d.m_7176_(new CompoundTag()));
  need(reload.events().size()==2&&reload.events().get(0).active(),"restart retains event");
  need(reload.progress(event.id(),p,2)==7,"restart retains progress");
  need(reload.nearHome(new BlockPos(240,80,240),64),"home persists from offline index");
  need(reload.expire(6199)==0&&reload.expire(6200)==2,"expiry deterministic");
  need(reload.schedule(a,"minecraft:plains",PactWorldRules.Kind.INVASION,6201,2)==null,"cooldown survives expiry");
  need(reload.schedule(a,"minecraft:plains",PactWorldRules.Kind.INVASION,13200,2)!=null,"cooldown eventually releases");
  System.out.println("WORLD EVENT JOURNAL PASS");
 }
}

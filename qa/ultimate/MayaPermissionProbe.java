package vn.isekai;
public class MayaPermissionProbe{
 static void need(boolean value,String msg){if(!value)throw new AssertionError(msg);}
 public static void main(String[] args){
  need(PactMayaPermissions.visit(false,0)&&!PactMayaPermissions.build(false,0)&&!PactMayaPermissions.store(false,0),"default visit only");
  need(PactMayaPermissions.build(false,1)&&!PactMayaPermissions.store(false,1),"build cannot grant storage");
  need(PactMayaPermissions.store(false,2)&&!PactMayaPermissions.build(false,2),"store cannot grant building");
  need(!PactMayaPermissions.visit(false,7)&&!PactMayaPermissions.build(false,7)&&!PactMayaPermissions.store(false,7),"revoked visit blocks both");
  need(!PactMayaPermissions.visit(false,8)&&!PactMayaPermissions.build(false,-1),"invalid fails closed");
  need(PactMayaPermissions.visit(true,7)&&PactMayaPermissions.build(true,7)&&PactMayaPermissions.store(true,7),"owner access");
  need(PactMayaPermissions.toggle(1,1,2)==3&&PactMayaPermissions.toggle(1,3,2)==-1,"compare and toggle");
  need(PactMayaPermissions.buildYard(-5,1,10)&&PactMayaPermissions.buildYard(-3,6,12),"bounded yard");
  need(!PactMayaPermissions.buildYard(-4,0,11)&&!PactMayaPermissions.buildYard(-2,1,11)&&!PactMayaPermissions.buildYard(0,1,-6),"ground/house outside");
  System.out.println("Maya guest ACL: separate visit/build/storage, stale quote, scope PASS");
 }
}

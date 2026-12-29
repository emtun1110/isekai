package vn.isekai;
public final class PactTowerXpCheck {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] a){
  int normal=PactTowerXpModel.pool(6,2.5,100,7,1,false,false,false,false);
  int boss=PactTowerXpModel.pool(6,2.5,100,7,1,true,false,false,false);
  int elite=PactTowerXpModel.pool(6,2.5,100,7,1,false,true,false,false);
  need(normal>0&&boss>elite&&elite>normal,"difficulty ordering");
  need(PactTowerXpModel.pool(6,2.5,500,30,1,false,false,false,false)>normal,"deep floor XP rewards scale");
  need(PactTowerXpModel.pool(6,2.5,100,7,1,false,false,true,true)>normal,"risk premium");
  need(PactTowerXpModel.pool(6,2.5,100,40,1,false,false,false,false)<normal,"many waves cannot multiply uncapped pool");
  need(PactTowerXpModel.rate(0,false)==1&&PactTowerXpModel.rate(1,false)==.5&&PactTowerXpModel.rate(2,false)==.25,"retry decline");
  need(PactTowerXpModel.rate(0,true)==.25&&PactTowerXpModel.rate(1,true)==.125&&PactTowerXpModel.rate(20,true)==.025,"old floor decline and floor");
  need(PactTowerXpModel.discount(normal,.5)<normal,"retry payout discount");
  need(PactTowerXpModel.discount(0,1)==0&&PactTowerXpModel.discount(100,0)==0,"zero no XP");
  need(PactTowerXpModel.pool(6,2.5,Integer.MAX_VALUE,40,12,true,true,true,true)>0,"bounded integer safety");
  System.out.println("TOWER XP MODEL PASS normal="+normal+" elite="+elite+" boss="+boss);
 }
}

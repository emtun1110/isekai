package vn.isekai;
public final class PactTowerXpCheck {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] a){
  int normal=PactTowerXpModel.pool(6,2.5,100,7,1,false,false,false,false);
  int boss=PactTowerXpModel.pool(6,2.5,100,7,1,true,false,false,false);
  int elite=PactTowerXpModel.pool(6,2.5,100,7,1,false,true,false,false);
  need(normal==1500&&elite==4500&&boss==15000,"final Tower multiplier "+normal+"/"+elite+"/"+boss);
  need(PactTowerXpModel.pool(6,2.5,500,30,1,false,false,false,false)>normal,"deep floor XP rewards scale");
  need(PactTowerXpModel.pool(6,2.5,100,7,1,false,false,true,true)==normal,"same floor kill XP independent of red/risk mode");
  need(PactTowerXpModel.pool(6,2.5,100,40,1,false,false,false,false)==normal,"same level XP independent of wave count");
  for(double species:new double[]{1,2,4,8})for(int role=0;role<3;role++)for(int mode=0;mode<3;mode++){
   int last=0;
   for(int lv=1;lv<=10000;lv++){
    int waves=lv<=25?3:lv<=50?5:lv<=100?7:lv<=200?10:lv<=300?15:lv<=400?20:lv<=500?25:lv<=1000?36:40;
    int value=PactTowerXpModel.pool(6,2.5,lv,waves,species,role==2,role==1,mode>0,mode==2);
    need(value>=last,"no XP regression at higher level "+lv+" role="+role+" difficulty="+mode);
    last=value;
   }
  }
  need(PactTowerXpModel.rate(0,false)==1&&PactTowerXpModel.rate(1,false)==.5&&PactTowerXpModel.rate(2,false)==.25,"retry decline");
  need(PactTowerXpModel.rate(0,true)==.25&&PactTowerXpModel.rate(1,true)==.125&&PactTowerXpModel.rate(20,true)==.025,"old floor decline and floor");
  need(PactTowerXpModel.discount(normal,.5)<normal,"retry payout discount");
  need(PactTowerXpModel.discount(0,1)==0&&PactTowerXpModel.discount(100,0)==0,"zero no XP");
  need(PactTowerXpModel.pool(6,2.5,Integer.MAX_VALUE,40,12,true,true,true,true)>0,"bounded integer safety");
  System.out.println("TOWER XP MODEL PASS normal="+normal+" elite="+elite+" boss="+boss);
 }
}

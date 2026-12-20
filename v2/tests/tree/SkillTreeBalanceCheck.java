package vn.isekai;
final class SkillTreeBalanceCheck {
 static void require(boolean x,String why){if(!x)throw new AssertionError(why);}
 public static void main(String[] args){
  var s=new PactTreeBalance.State(1,new int[PactTreeBalance.COUNT],0);
  require(s.available()==0,"start level");
  require(s.observe(24).available()==23,"one per level");
  require(s.observe(24).observe(17).available()==23,"can't re-earn after losing levels");
  s=s.observe(24);
  require(PactTreeBalance.node(1).cost()==1&&PactTreeBalance.node(2).cost()==3&&PactTreeBalance.node(3).cost()==5&&PactTreeBalance.node(4).cost()==6,"cost tiers");
  require(PactTreeBalance.node(2).effect()==100,"Đòn chuẩn is +1%");
  require(s.buy(2,0)==s,"must unlock parent first");
  require(s.buy(-1,0)==s,"bad key");
  s=s.buy(1,0);
  require(s.available()==22,"foundation costs one point");
  var next=s.buy(2,1);
  require(next.available()==19&&next.buy(2,1)==next,"three points; replay rejected");
  require(next.buy(2,next.revision())==next,"finite node cannot be bought twice");
  require(s.observe(Integer.MAX_VALUE).available()>1_000_000,"endgame does not hit an artificial points cap");
  for(int branch=0;branch<3;branch++){
   double a=PactTreeBalance.endgame(0),b=PactTreeBalance.endgame(5),c=PactTreeBalance.endgame(10);
   require(b>a&&c>b&&b-a>c-b,"diminishing not flat");
   require(PactTreeBalance.endgame(Integer.MAX_VALUE)<1.0,"never reach the bonus ceiling");
  }
  int[] finished=new int[PactTreeBalance.COUNT];
  java.util.Arrays.fill(finished,99);
  var full=new PactTreeBalance.State(5000,finished,0);
  require(full.rank(8)==5&&!full.can(8)&&!full.can(16)&&!full.can(24),"mastery has a finite cap per branch");
  require(full.available()>0&&full.basis(PactTreeBalance.Stat.DAMAGE)<500,"extra points never create unlimited power");
  require(PactTreeBalance.node(25).parent()==0&&s.buy(28,1)==s,"support starts at root and gates keystone");
  require(full.basis(PactTreeBalance.Stat.SUPPORT_HEAL)<400&&full.basis(PactTreeBalance.Stat.SUPPORT_WARD)<300,"support ceilings are narrow");
  require(!full.can(32),"support mastery is finite");
  System.out.println("SKILL TREE BALANCE PASS");
 }
}

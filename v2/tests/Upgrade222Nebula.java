package vn.isekai;
import java.math.BigInteger;
import net.minecraft.world.item.ItemStack;
import static vn.isekai.Pact.*;
import static vn.isekai.PactNebula.*;

final class Upgrade222Nebula {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError("Nebula "+msg);}
 static void click(PactHarbor h,String prefix){
  h.lines.clear();h.actions.clear();estate(h);
  for(int i=0;i<h.lines.size();i++)if(h.lines.get(i).startsWith(prefix)){h.actions.get(i).get();return;}
  throw new AssertionError(prefix);
 }
 static void run(net.minecraft.server.MinecraftServer server){
  var p=Upgrade222Evolution.probe(server);
  var legacy=Upgrade222Evolution.probe(server);
  Upgrade222Evolution.select(legacy,26);
  var wallet=Isekai.book(legacy);
  var money=new BigInteger("12345678901234567890");
  wallet.save("coin",money);
  wallet.save("floor",BigInteger.valueOf(712));wallet.save("best",BigInteger.valueOf(712));
  set(legacy,"career1.26.0.r2",1);
  var sword=new ItemStack(Economy.item("minecraft:iron_sword"));
  Dawn.put(sword,"Lock",1);
  legacy.m_150109_().m_6836_(0,sword);
  PactFrontier.migrate(legacy);PactFrontier.migrate(legacy);
  check(legacy.m_21205_()==sword&&locked(sword)&&money.equals(wallet.coin()),"item and wallet");
  check(PactJobCombat.rank(legacy,2)==1&&wallet.best().intValue()==500&&
        "712".equals(d(legacy).m_128461_("legacy/best")),"skills and legacy");
  set(p,"skyEpoch",2);
  Upgrade222Evolution.select(p,26);
  PactSaga.progress(p,30);set(p,SHARDS,0); // Isolate record loot from season milestones.
  int sum=0;
  for(int[] pair:new int[][]{{500,1},{501,3},{601,4},{701,5},{801,6},{901,8},{999,8},{1000,100},{1001,3},{1101,4}}){
   var d=BigInteger.valueOf(pair[0]);
   Isekai.book(p).save("best",d);
   var stage=new Stage(d,false,false);
   int tickets=n(p,"trader010");
   check(PactFrontier.award(p,stage,false,1),"award "+d);
   sum+=pair[1]+2;
   check(!PactFrontier.award(p,stage,true,2)&&n(p,SHARDS)==sum,"repeat "+d);
   if(pair[0]==1000)check(n(p,"skyOrigin")==1&&n(p,"trader010")==tickets+2,"origin");
  }
  var b=new PactBloom(world(p),p.m_20148_().toString());
  var h=new PactHarbor(p,b);
  var x=new ItemStack(Economy.item("minecraft:iron_sword"));
  p.m_150109_().m_6836_(0,x);
  set(p,SHARDS,0);forge(h);
  var buy=h.actions.get(1);
  buy.get();check(tier(x)==0,"poor");
  set(p,SHARDS,500);
  x.m_41784_().m_128405_("forge11rank",2);
  buy.get();check(n(p,SHARDS)==500&&tier(x)==0,"stale");
  Dawn.put(x,"Lock",1);h.actions.clear();h.lines.clear();forge(h);
  h.actions.get(1).get();check(n(p,SHARDS)==500&&tier(x)==0,"lock");Dawn.put(x,"Lock",0);
  for(int i=0;i<3;i++){
   h.actions.clear();h.lines.clear();forge(h);
   var act=h.actions.get(1);act.get();act.get();
   check(tier(x)==i+1,"tier "+i);
  }
  check(n(p,SHARDS)==378&&x.m_41783_().m_128451_("forge11rank")==2,"cost");
  b.put("pet0",1);b.put("batch",20);b.put("m0",5);
  for(int i=0;i<5;i++){
   click(h,FOOD[i]);click(h,QUEST[i]);click(h,"Nâng thú");
   check(b.g("star020.0")==i+1&&b.g("rare")==i+1,"quest "+i);
  }
  click(h,"Hộ chủ");click(h,"Áo Tinh Vân");click(h,"Dư âm");
  b.put("coat020.0",0); // legacy owner, no unlock flag
  b.put("color0",0);
  click(h,"Áo Tinh Vân");
  check(guard(b,0)==5&&b.g("color0")==4&&n(p,"variant020.26")==1&&n(p,SHARDS)==253,"estate");
  b.put("runPet0",1);check(guard(b,0)==0,"away");
  var armor=new ItemStack(Economy.item("minecraft:iron_chestplate"));
  p.m_150109_().m_6836_(0,armor);
  h.actions.clear();h.lines.clear();forge(h);h.actions.get(1).get();
  check(tier(armor)==1&&n(p,SHARDS)==241,"armor");
  System.out.println("NEBULA PASS");
 }
}

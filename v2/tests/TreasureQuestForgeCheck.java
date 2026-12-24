package vn.isekai;
import java.util.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="isekai")
public class TreasureQuestForgeCheck{
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var s=e.getServer();var p=TreasureTowerForgeCheck.player(s,Isekai.tower(s),"ChestQuest");
   Isekai.set(p,"inside",1);check(Guild.valid(p),"Guild eligibility");
   var a=Guild.open(p);
   for(int period=0;period<3;period++){
    var page=a.page[period];
    int target=-1;for(int i=0;i<page.count;i++){int type=page.at(i);if(type!=Agenda.BIOME){target=type;break;}}
    check(target>=0,"task fixture");
    for(int i=0;i<page.count;i++){
     int t=page.at(i);if(t!=target)page.hit(t,Agenda.need(period,t),"test:unique/"+i);
    }
    // Biome tasks require distinct observations, not a single large increment.
    for(int i=0;i<page.count;i++)if(page.at(i)==Agenda.BIOME)for(int k=0;k<Agenda.need(period,Agenda.BIOME);k++)page.hit(Agenda.BIOME,1,"test:biome/"+k);
    check(page.done()==page.count-1,"one unfinished task "+period+" "+page.done()+"/"+page.count);
    int type=target;Guild.event(p,type,Agenda.need(period,type),"minecraft:plains");
    var key="quest:page:"+period+":"+page.date;
    check(PactTreasure.live(p).visible().stream().filter(v->v.source().equals(key)).count()==1,"new quest chest "+key);
    Guild.event(p,type,Agenda.need(period,type),"minecraft:plains");
    check(PactTreasure.live(p).visible().stream().filter(v->v.source().equals(key)).count()==1,"quest no repeat");
    a=Guild.open(p);
   }
   var contract=TreasureTowerForgeCheck.player(s,Isekai.tower(s),"ChestContract");
   Isekai.set(contract,"inside",1);
   for(int i=0;i<3;i++){
    var page=Guild.open(contract);int before=page.root.m_128451_("lettersDone"+i);
    for(int step=0;step<6&&page.root.m_128451_("lettersDone"+i)==before;step++){
     var task=Letters.task(page.root,i);Guild.event(contract,task.type(),task.goal(),"minecraft:plains");page=Guild.open(contract);
    }
    int after=page.root.m_128451_("lettersDone"+i);check(after>before,"letter contract completion "+i);
    String source="quest:letter:"+i+":"+after;
    check(PactTreasure.live(contract).visible().stream().filter(v->v.source().equals(source)).count()==1,"earned contract chest");
   }
   var eventPlayer=TreasureTowerForgeCheck.player(s,s.m_129783_(),"ChestSeason");
   PactSaga.progress(eventPlayer,30);
   check(PactTreasure.live(eventPlayer).visible().stream().filter(v->v.source().startsWith("event:season:")).count()==3,"season milestone chests");
   PactSaga.progress(eventPlayer,30);
   check(PactTreasure.live(eventPlayer).visible().stream().filter(v->v.source().startsWith("event:season:")).count()==3,"season no repeat");
   System.out.println("TREASURE QUEST FORGE PASS");
  }catch(Throwable t){System.out.println("TREASURE QUEST FORGE FAIL");t.printStackTrace();}
 }
}

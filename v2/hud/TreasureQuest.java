package vn.isekai;
import net.minecraft.server.level.ServerPlayer;

/** Surround the existing real Agenda award path; only newly completed earned
 * pages/contracts grant additional chests. No tick-based retroactive grant. */
public final class TreasureQuest {
 public static void hit(Agenda agenda,int type,int amount,String value,Agenda.Notice notice,ServerPlayer p){
  int[] before=new int[agenda.page.length],letters=new int[3];
  for(int i=0;i<before.length;i++)before[i]=agenda.page[i].done();
  for(int i=0;i<3;i++)letters[i]=agenda.root.m_128451_("lettersDone"+i);
  agenda.hit(type,amount,value,notice);
  for(int i=0;i<before.length;i++){
   var page=agenda.page[i];
   if(before[i]<page.count&&page.done()>=page.count){
    String key=switch(page.p){case 0->"grade_ii";case 1->"weekly";default->"monthly";};
    PactTreasure.earned(p,"quest:page:"+page.p+":"+page.date,key);
   }
  }
  for(int i=0;i<3;i++){
   int after=agenda.root.m_128451_("lettersDone"+i);
   if(after>letters[i])PactTreasure.earned(p,"quest:letter:"+i+":"+after,"grade_iii");
  }
 }
 private TreasureQuest(){}
}

package vn.isekai;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import java.util.Comparator;
import net.minecraft.server.level.ServerPlayer;

final class DailyShop341Check {
    static void verify(ServerPlayer p){
        var t=Instant.now();
        var oldPool=new ArrayList<PactDailyMarket.Item>();var ceilings=new HashMap<Integer,Integer>();
        for(var g:Catalog.ALL){
            if(g.gate()!=0||g.id()==5||g.group()==3||g.group()==18)continue;
            int floor=Math.max(1,g.price()*(g.id()<36?80:85)/100);
            oldPool.add(new PactDailyMarket.Item(g.id(),g.group(),floor,g.sell()));
            int ceiling=PactAppraisal.freshUnitCeiling(g.key());ceilings.put(g.id(),ceiling);
            var sample=new ItemStack(Economy.item(g.key()));
            if(!sample.m_41619_())for(int k=0;k<5;k++){
                int n=Math.min(sample.m_41741_(),g.count());
                var fresh=new ItemStack(Economy.item(g.key()),n);
                int actual=PactAppraisal.price(fresh,n);
                if((long)actual*100>(long)ceiling*n)throw new AssertionError("fresh appraisal ceiling "+g.key()+" "+actual+"/"+ceiling);
            }
        }
        int cases=0,coal=0,changed=0;long maxProfit=Long.MIN_VALUE;
        for(int day=0;day<730;day++){
            var now=LocalDate.of(2027,1,1).plusDays(day).atTime(12,0).atZone(PactDailyMarket.ZONE).toInstant();
            var list=PactDailyShop.offers(now);var old=PactDailyMarket.offers(oldPool,now,341_104_007L);
            if(!list.stream().map(d->d.item().id()).toList().equals(old.stream().map(d->d.item().id()).toList()))
                throw new AssertionError("daily roster changed "+now);
            for(int i=0;i<list.size();i++){
                var d=list.get(i);var g=Catalog.ALL[d.item().id()];int ceiling=ceilings.get(g.id());
                if(d.discount()!=Math.min(old.get(i).discount(),PactDailyMarket.highestSafeDiscount(d.item())))throw new AssertionError("safe daily discount changed unnecessarily");
                if(d.discount()!=old.get(i).discount())changed++;
                for(int volume=-15;volume<=15;volume++){
                    int regular=Catalog.cost(g,(int)d.day().toEpochDay(),volume);
                    for(int lots:new int[]{1,5,10}){
                        var q=PactDailyQuote.make(d,regular,lots,now).orElseThrow();
                        long merged=(long)ceiling*g.count()*lots/100;
                        maxProfit=Math.max(maxProfit,merged-q.total());
                        if(q.unit()>=regular||q.unit()<=g.sell()||q.total()!=q.unit()*lots||
                           (long)q.total()*10000<=(long)ceiling*g.count()*lots*105)
                            throw new AssertionError("daily appraisal guard "+d+" volume="+volume+" lots="+lots);
                        cases++;
                    }
                }
                if(g.id()==72&&(d.day().equals(LocalDate.of(2027,7,2))||d.day().equals(LocalDate.of(2027,8,10)))){
                    int cost=PactDailyQuote.make(d,30,1,now).orElseThrow().unit();
                    int actual=PactAppraisal.price(new ItemStack(Economy.item(g.key()),g.count()),g.count());
                    if(actual!=22||cost<24||cost<=actual)throw new AssertionError("coal edge "+d.day()+" "+cost+"/"+actual);
                    coal++;
                }
            }
            if(list.size()!=8 || list.stream().map(d->d.item().id()).distinct().count()!=8 ||
                list.stream().map(d->d.item().group()).distinct().count()<4)throw new AssertionError("catalog coverage "+day);
        }
        if(coal!=2||cases!=543120||maxProfit>=0)throw new AssertionError("daily coverage "+coal+"/"+cases+"/"+maxProfit);
        System.out.println("DAILY APPRAISAL GUARD PASS 5840 offers 543120 cases two coal dates stable roster changed discounts="+changed+" worstProfit="+maxProfit);
        var deal=PactDailyShop.offers(t).stream().min(Comparator.comparingInt(d->d.item().price())).orElseThrow();
        int id=deal.item().id();
        var good=Catalog.ALL[id];
        String buy="vbdailyb"+id+"_1";
        Realm.credit(p,1000);
        BigInteger balance=Isekai.book(p).coin();
        int normal=Shop14.price(p,good);
        int finalPrice=PactDailyQuote.make(deal,normal,1,t).orElseThrow().unit();
        int initial=count(p,good);
        if(!Shop14.route(p,"vbdailyp"+id) || Realm.get(Shop14.bag(p),"dealg"+id)!=1)
            throw new AssertionError("pin");
        if(!Shop14.route(p,buy) || !balance.equals(Isekai.book(p).coin()) || initial!=count(p,good))
            throw new AssertionError("request must not debit or deliver");
        var quote=Shop14.quotes.get(p);
        if(quote==null)throw new AssertionError("missing quote");
        Shop14.route(p,quote.code());
        var after=balance.subtract(BigInteger.valueOf(finalPrice));
        if(!after.equals(Isekai.book(p).coin())||count(p,good)!=initial+good.count())
            throw new AssertionError("wrong debit or item "+good.key()+": "+balance+" -> "+Isekai.book(p).coin());
        Shop14.route(p,quote.code());
        if(!after.equals(Isekai.book(p).coin())||count(p,good)!=initial+good.count())
            throw new AssertionError("duplicate confirmation");
        Shop14.route(p,buy);
        quote=Shop14.quotes.get(p);
        if(quote==null)throw new AssertionError("missing second quote");
        Shop14.quotes.put(p,new Shop14.Quote(quote.code(),System.nanoTime()-1,quote.day(),quote.commit()));
        Shop14.route(p,quote.code());
        if(!after.equals(Isekai.book(p).coin())||count(p,good)!=initial+good.count())
            throw new AssertionError("expired confirmation");
        if(PactDailyShop.tradePrice(p,good)!=Shop14.price(p,good))
            throw new AssertionError("discount leaked to ordinary shop");
        // Actual discounted coal transactions at the two audited future offer dates, using
        // the identical server commit routine and lowest legitimate market-flow price.
        var coalGood=Catalog.ALL[72];var flow=Shop14.flow(p,coalGood);var flowBefore=flow.m_6426_();
        try{
            for(var date:List.of(LocalDate.of(2027,7,2),LocalDate.of(2027,8,10))){
                var now=date.atTime(12,0).atZone(PactDailyMarket.ZONE).toInstant();
                var offer=PactDailyShop.offers(now).stream().filter(d->d.item().id()==72).findFirst().orElseThrow();
                Realm.put(flow,"date",Cycle.day());Realm.put(flow,"value",0);
                int regular=Shop14.price(p,coalGood);
                if(regular!=30)throw new AssertionError("minimum coal flow "+regular);
                var coalQuote=PactDailyQuote.make(offer,regular,1,now).orElseThrow();
                var inv=p.m_150109_();var emptySlots=new HashSet<Integer>();
                for(int i=0;i<36;i++)if(inv.m_8020_(i).m_41619_())emptySlots.add(i);
                var before=Isekai.book(p).coin();int beforeQty=count(p,coalGood);
                PactDailyShop.commit(p,coalGood,coalQuote,now);
                if(!Isekai.book(p).coin().equals(before.subtract(BigInteger.valueOf(coalQuote.total())))||count(p,coalGood)!=beforeQty+16)
                    throw new AssertionError("actual coal purchase "+date);
                int slot=emptySlots.stream().filter(i->!inv.m_8020_(i).m_41619_()&&inv.m_8020_(i).m_41720_()==Economy.item(coalGood.key())).findFirst().orElseThrow();
                int previousHand=inv.f_35977_;
                if(slot==previousHand)inv.f_35977_=(previousHand+1)%9;
                try{
                    if(PactAppraisal.action(p,"appraisal open 341")!=1)throw new AssertionError("coal appraisal open");
                    var f=PactAppraisalShop.frame(p);
                    if(PactAppraisal.action(p,"appraisal pick "+f.session()+" "+f.revision()+" "+slot+" 0")!=1)throw new AssertionError("coal appraisal selection");
                    f=PactAppraisalShop.frame(p);int resale=f.coins();
                    String sell="appraisal sell "+f.session()+" "+f.revision()+" "+f.quote();
                    if(resale!=22||resale>=coalQuote.total()||PactAppraisal.action(p,sell)!=1||PactAppraisal.action(p,sell)!=0||
                       !Isekai.book(p).coin().equals(before.subtract(BigInteger.valueOf(coalQuote.total()-resale)))||count(p,coalGood)!=beforeQty)
                        throw new AssertionError("actual coal buy/resale loss or replay "+date);
                    System.out.println("DAILY APPRAISAL TRANSACTION PASS "+date+" buy="+coalQuote.total()+" resale="+resale);
                }finally{PactAppraisalShop.close(p);inv.f_35977_=previousHand;}
            }
        }finally{Realm.of(p).root.m_128365_("vb14_72",flowBefore);}
        System.out.println("DAILY341 PASS: catalog, pins, exact debit and item, duplicate and expiry rejected");
    }
    static int count(ServerPlayer p,Catalog.Goods g){
        int amount=0;
        var item=Economy.item(g.key());
        for(var stack:p.m_150109_().f_35974_)
            if(!stack.m_41619_()&&stack.m_41720_()==item)amount+=stack.m_41613_();
        return amount;
    }
}

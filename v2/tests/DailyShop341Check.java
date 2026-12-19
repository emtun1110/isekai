package vn.isekai;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Comparator;
import net.minecraft.server.level.ServerPlayer;

final class DailyShop341Check {
    static void verify(ServerPlayer p){
        var t=Instant.now();
        for(int day=0;day<365;day++){
            var now=Instant.parse("2026-12-18T17:00:00Z").plusSeconds(86400L*day);
            var list=PactDailyShop.offers(now);
            for(var d:list){
                var g=Catalog.ALL[d.item().id()];
                for(int volume=-15;volume<=15;volume++){
                    int regular=Catalog.cost(g,(int)d.day().toEpochDay(),volume);
                    for(int lots:new int[]{1,5,10}){
                        var q=PactDailyQuote.make(d,regular,lots,now).orElseThrow();
                        if(q.unit()>=regular||q.unit()<=g.sell()||q.total()!=q.unit()*lots)throw new AssertionError("visible deal "+d);
                    }
                }
            }
            if(list.size()!=8 || list.stream().map(d->d.item().id()).distinct().count()!=8 ||
                list.stream().map(d->d.item().group()).distinct().count()<4)throw new AssertionError("catalog coverage "+day);
        }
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

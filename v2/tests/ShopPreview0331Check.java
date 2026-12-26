package vn.isekai;

import java.util.Arrays;
import java.util.Set;
import java.time.Instant;

final class ShopPreview0331Check {
    public static void main(String[] args) {
        var commands=Set.of("~9","vqmm","vbticket","vbcards","vbboxes","vbbag","night",
            "~mktprice","vb","scgear","scmoney","farm","sctravel","zm","shop");
        if(!Set.of(Boutique.cmd).equals(commands) || PactMayDao.SHOP_TITLE.length!=commands.size())
            throw new AssertionError("shop routes");
        if(Catalog.ALL.length!=216 || Arrays.stream(Catalog.ALL).map(Catalog.Goods::group).distinct().count()!=21)
            throw new AssertionError("catalog");
        var now=Instant.parse("2026-12-25T12:00:00Z");
        int checked=0;
        for(var g:Catalog.ALL){
            if(Catalog.ALL[g.id()]!=g || g.count()<1)throw new AssertionError(g);
            if(g.gate()!=0 || g.id()==5 || g.group()==3 || g.group()==18)continue;
            int floor=Math.max(1,g.price()*(g.id()<36?80:85)/100);
            var item=new PactDailyMarket.Item(g.id(),g.group(),floor,g.sell());
            for(int discount=10;discount<=30;discount++){
                int unit=PactDailyMarket.discounted(floor,discount);
                var deal=new PactDailyMarket.Deal(PactDailyMarket.day(now),item,discount,unit);
                for(int lots:new int[]{1,5,10}){
                    var q=PactDailyQuote.make(deal,floor,lots,now);
                    long total=(long)unit*lots;
                    if(q.isPresent()!=(unit>g.sell() && unit<floor && total<=Integer.MAX_VALUE))
                        throw new AssertionError(g);
                    if(q.isPresent() && !q.get().lotLabel().equals(lots+" lô • "+total+" xu"))
                        throw new AssertionError(g);
                    checked++;
                }
            }
        }
        if(checked==0)throw new AssertionError();
        System.out.println("PASS 15 routes, 216 goods, 21 groups, "+checked+" floor-price cases");
    }
}

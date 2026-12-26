package vn.isekai;

import java.time.Instant;
import java.util.Optional;

/** Immutable offer snapshot; Shop14 itself owns one-time confirmation and debit. */
record PactDailyQuote(PactDailyMarket.Deal deal,int regular,int unit,int lots,Instant created) {
    static Optional<PactDailyQuote> make(PactDailyMarket.Deal deal,int regular,int lots,Instant now) {
        if(deal==null || !PactDailyMarket.isCurrent(deal,now) || regular<=0 ||
                (lots!=1 && lots!=5 && lots!=10)) return Optional.empty();
        int unit=PactDailyMarket.discounted(regular,deal.discount());
        if(unit<=deal.item().resale() || unit>=regular || (long)unit*lots>Integer.MAX_VALUE)
            return Optional.empty();
        return Optional.of(new PactDailyQuote(deal,regular,unit,lots,now));
    }
    int total(){return unit*lots;}
    String lotLabel(){return lots+" lô • "+total()+" xu";}
    boolean matches(PactDailyMarket.Deal other,int currentRegular,Instant now){
        return deal.equals(other) && regular==currentRegular && !now.isBefore(created)
            && now.isBefore(created.plusSeconds(30)) && PactDailyMarket.isCurrent(deal,now);
    }
}

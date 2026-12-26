package vn.isekai;

import java.time.Instant;

final class DailyQuote341Check {
    public static void main(String[] args) {
        var before = Instant.parse("2026-12-19T16:59:59Z");
        var after = before.plusSeconds(1);
        var item = new PactDailyMarket.Item(4, 8, 100, 20);
        var deal = new PactDailyMarket.Deal(PactDailyMarket.day(before), item, 25, 75);
        var q = PactDailyQuote.make(deal, 100, 5, before).orElseThrow();
        if (q.unit() != 75 || q.total() != 375 || !q.matches(deal, 100, before)) throw new AssertionError("wrong total");
        if (q.matches(deal, 101, before) || q.matches(deal, 100, after) || q.matches(deal, 100, before.minusSeconds(1))) throw new AssertionError("stale quote");
        if (PactDailyQuote.make(deal, 26, 1, before).isPresent() ||
            PactDailyQuote.make(deal, 100, 64, before).isPresent() ||
            PactDailyQuote.make(deal, Integer.MAX_VALUE, 10, before).isPresent()) throw new AssertionError("unsafe price or quantity");
        var start = before.minusSeconds(120);
        for(int lots:new int[]{1,5,10}){
            var option=PactDailyQuote.make(deal,101,lots,start).orElseThrow();
            if(!option.lotLabel().equals(lots+" lô • "+(76*lots)+" xu") ||
                !option.matches(deal,101,start.plusSeconds(29)) ||
                option.matches(deal,101,start.plusSeconds(30))) throw new AssertionError("lot display or TTL");
        }
        System.out.println("DAILY QUOTE PASS: totals, resale, permitted sizes, expiry, stale prices");
    }
}

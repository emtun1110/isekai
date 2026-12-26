package vn.isekai;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** Runs only after Shop14's existing route has validated play mode and world state. */
final class PactDailyShop {
    private static final long SELECTION=341_104_007L;
    private static final ThreadLocal<Override> active=new ThreadLocal<>();
    private record Override(ServerPlayer player,Catalog.Goods goods,int unit){}
    // Immutable catalog values, initialized on first server-side use after registries
    // are ready. No random roll or player save access required for the daily roster.
    private record Pools(List<PactDailyMarket.Item> original,java.util.Map<Integer,PactDailyMarket.Item> guarded){}
    private static final class Pool {
        static final Pools DATA=buildPool();
    }
    private static Pools buildPool() {
        var list=new ArrayList<PactDailyMarket.Item>();var guarded=new java.util.HashMap<Integer,PactDailyMarket.Item>();
        for(var g:Catalog.ALL){
            if(g.gate()!=0 || g.id()==5 || g.group()==3 || g.group()==18) continue;
            // Use the lowest possible normal price to bound discounts without varying the roster by volume.
            int floor=Math.max(1,g.price()*(g.id()<36?80:85)/100);
            int guard=PactAppraisalMath.dailyResaleGuard(g.sell(),PactAppraisal.freshUnitCeiling(g.key()),g.count());
            list.add(new PactDailyMarket.Item(g.id(),g.group(),floor,g.sell()));
            guarded.put(g.id(),new PactDailyMarket.Item(g.id(),g.group(),floor,guard));
        }
        return new Pools(List.copyOf(list),java.util.Map.copyOf(guarded));
    }
    static List<PactDailyMarket.Deal> offers(Instant now){
        var old=PactDailyMarket.offers(Pool.DATA.original(),now,SELECTION);
        var result=new ArrayList<PactDailyMarket.Deal>();
        for(var deal:old){
            var safe=PactDailyMarket.guarded(deal,Pool.DATA.guarded().get(deal.item().id()));
            // Future catalog changes may make an item ineligible at even 10%.
            // In that case fall back to the guarded deterministic selection.
            if(safe.isEmpty())return PactDailyMarket.offers(Pool.DATA.guarded().values(),now,SELECTION);
            result.add(safe.get());
        }
        return List.copyOf(result);
    }
    private static PactDailyMarket.Deal selected(int id,Instant now){
        return offers(now).stream().filter(d->d.item().id()==id).findFirst().orElse(null);
    }
    private static void refresh(ServerPlayer p){
        Realm.msg(p,"Ưu đãi hoặc giá đã đổi. Chọn lại để mua.");
        Isekai.btn(p,"Ưu đãi hôm nay","vbdaily");
    }
    static void menu(ServerPlayer p,String action){
        if(action.equals("vbticket")){
            var wallet=Shop14.bag(p);
            Realm.msg(p,"Vé thường "+Realm.get(wallet,"ticket")+" • Vé cao "+Realm.get(wallet,"gold")+" • "+Isekai.book(p).coin()+" xu");
            Isekai.btn(p,Realm.get(wallet,"free")==Cycle.day()?"Đã nhận":"Vé ngày","vbfree",PactStore.total(20,1)+" xu / vé","vbtk0",PactStore.total(21,1)+" xu / vé cao","vbtk1","VQMM","vqmm");
            return;
        }
        if(action.matches("vbtk[01]")){
            int id=20+action.charAt(4)-48;
            Shop14.ask(p,PactStore.goods[id].label()+" • "+PactStore.total(id,1)+" xu","vbticket",u->PactStore.buy(u,id,1));
            return;
        }
        if(action.matches("vbspin[01]")){PactStore.spin(p,action.charAt(6)-48,1);return;}
        if(!action.startsWith("vbdaily")){Luck.menu(p,action);return;}
        var now=Instant.now();
        var bag=Shop14.bag(p);
        if(action.equals("vbdaily")){
            var pins=new HashSet<Integer>();
            for(var g:Catalog.ALL)if(Realm.get(bag,"dealg"+g.id())>0)pins.add(g.id());
            long min=(Duration.between(now,PactDailyMarket.nextReset(now)).toSeconds()+59)/60;
            Realm.msg(p,"Ưu đãi hôm nay • đổi lúc 00:00 giờ Việt Nam • còn "+min/60+"g "+min%60+"p");
            var buttons=new ArrayList<String>();
            for(var d:PactDailyMarket.pinFirst(offers(now),pins)){
                int id=d.item().id();
                var g=Catalog.ALL[id];
                int price=Shop14.price(p,g);
                PactDailyQuote.make(d,price,1,now).ifPresent(q->{
                    buttons.add((pins.contains(id)?"★ ":"")+g.name()+" ×"+g.count()+" • "+q.regular()+" → "+q.unit()+" xu");
                    buttons.add("vbdailyi"+id);
                });
            }
            buttons.add("Vạn Bảo");buttons.add("vb");
            Isekai.btn(p,buttons.toArray(String[]::new));
            return;
        }
        if(!action.matches("vbdaily(?:[ip][0-9]{1,3}|b[0-9]{1,3}_(?:1|5|10))"))return;
        String[] path=action.substring(8).split("_");
        int id=Integer.parseInt(path[0]);
        var deal=selected(id,now);
        if(deal==null){refresh(p);return;}
        var goods=Catalog.ALL[id];
        if(action.charAt(7)=='p'){
            String key="dealg"+id;
            Realm.put(bag,key,Realm.get(bag,key)>0?0:1);
            menu(p,"vbdaily");return;
        }
        int price=Shop14.price(p,goods);
        if(action.charAt(7)=='i'){
            var maybe=PactDailyQuote.make(deal,price,1,now);
            if(maybe.isEmpty()){refresh(p);return;}
            var q=maybe.get();
            Realm.msg(p,goods.name()+" ×"+goods.count()+" mỗi lô • "+q.regular()+" → "+q.unit()+" xu");
            Realm.msg(p,"Ví: "+Isekai.book(p).coin()+" xu • Chọn lô để xem xác nhận");
            var choices=new ArrayList<String>();
            for(int lots:new int[]{1,5,10}){
                PactDailyQuote.make(deal,price,lots,now).ifPresent(option->{
                    choices.add(option.lotLabel());
                    choices.add("vbdailyb"+id+"_"+lots);
                });
            }
            choices.add(Realm.get(bag,"dealg"+id)>0?"Bỏ ghim":"Ghim món");
            choices.add("vbdailyp"+id);
            choices.add("Về ưu đãi");
            choices.add("vbdaily");
            Isekai.btn(p,choices.toArray(String[]::new));
            return;
        }
        int lots=Integer.parseInt(path[1]);
        var maybe=PactDailyQuote.make(deal,price,lots,now);
        if(maybe.isEmpty()){refresh(p);return;}
        if(!Shop14.canBuy(p,goods))return;
        var q=maybe.get();
        Shop14.ask(p,"Mua "+goods.name()+" ×"+(long)goods.count()*lots+" • "+q.total()+" xu",
            "vbdailyi"+id, player->commit(player,goods,q,Instant.now()));
    }
    static void commit(ServerPlayer p,Catalog.Goods goods,PactDailyQuote q,Instant now){
        if(!q.matches(selected(goods.id(),now),Shop14.price(p,goods),now)){refresh(p);return;}
        active.set(new Override(p,goods,q.unit()));
        try{Shop14.trade(p,goods,q.lots(),false,q.unit());}
        finally{active.remove();}
    }
    static int tradePrice(ServerPlayer p,Catalog.Goods goods){
        var o=active.get();
        return o!=null && o.player()==p && o.goods()==goods ? o.unit() : Shop14.price(p,goods);
    }
}

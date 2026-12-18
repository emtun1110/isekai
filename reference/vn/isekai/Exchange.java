/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Bazaar;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Guardian;
import vn.isekai.Isekai;
import vn.isekai.Retreat;

final class Exchange {
    static final Map<ServerPlayer, Listing> listing = new WeakHashMap<ServerPlayer, Listing>();
    static final Map<Integer, Offer> stalls = new LinkedHashMap<Integer, Offer>();
    static final Map<ServerPlayer, Order> orders = new WeakHashMap<ServerPlayer, Order>();
    static int serial = 0;
    static final Map<Integer, Bid> bids = new HashMap<Integer, Bid>();
    static final Pattern actions = Pattern.compile("fair|cancelstall|(price|postlot)[1234]|(viewlot|getlot|bidlot)[0-9]{1,9}");

    Exchange() {
    }

    static void settle(ServerPlayer serverPlayer, int n, Offer offer) {
        if (!(Exchange.ready(serverPlayer) && serverPlayer != offer.seller && Exchange.ready(offer.seller) && ItemStack.m_41728_((ItemStack)offer.item, (ItemStack)offer.seller.m_21205_()))) {
            return;
        }
        int n2 = -1;
        Inventory inventory = serverPlayer.m_150109_();
        for (int i = 0; i < inventory.f_35974_.size(); ++i) {
            if (!((ItemStack)inventory.f_35974_.get(i)).m_41619_()) continue;
            n2 = i;
            break;
        }
        if (n2 < 0) {
            Isekai.bar(serverPlayer, "T\u00fai \u0111\u1ea7y. Ch\u01b0a tr\u1eeb xu.");
        } else if (!Isekai.book((Player)serverPlayer).spend(offer.price)) {
            Isekai.bar(serverPlayer, "Thi\u1ebfu xu.");
        } else {
            stalls.remove(n);
            bids.remove(n);
            ItemStack itemStack = offer.seller.m_21205_();
            offer.seller.m_21008_(InteractionHand.MAIN_HAND, ItemStack.f_41583_);
            inventory.m_6836_(n2, itemStack);
            inventory.m_6596_();
            offer.seller.m_150109_().m_6596_();
            int n3 = offer.price * 95 / 100;
            Isekai.book((Player)offer.seller).add("coin", n3);
            Guardian.flush(serverPlayer);
            Dawn.record(serverPlayer, "Mua t\u1ea1i ch\u1ee3  \u2212" + offer.price + " xu");
            Dawn.record(offer.seller, "B\u00e1n t\u1ea1i ch\u1ee3  +" + n3 + " xu");
            Isekai.bar(serverPlayer, "\u00a7aMua th\u00e0nh c\u00f4ng.");
            Isekai.bar(offer.seller, "\u00a7a\u0110\u00e3 b\u00e1n \u2022 +" + n3 + " xu sau ph\u00ed");
        }
    }

    static void expire(long l) {
        if (stalls.isEmpty()) {
            bids.clear();
            return;
        }
        for (int n : new ArrayList<Integer>(stalls.keySet())) {
            Offer offer = stalls.get(n);
            if (offer == null) continue;
            if (!Exchange.ready(offer.seller) || !ItemStack.m_41728_((ItemStack)offer.item, (ItemStack)offer.seller.m_21205_())) {
                stalls.remove(n);
                bids.remove(n);
                continue;
            }
            if (l < offer.end) continue;
            Bid bid = bids.remove(n);
            stalls.remove(n);
            if (bid == null || bid.buyer == null) continue;
            Exchange.settle(bid.buyer, n, new Offer(offer.seller, offer.item, bid.price, offer.end));
        }
        bids.keySet().retainAll(stalls.keySet());
    }

    static boolean ready(ServerPlayer serverPlayer) {
        return !serverPlayer.m_213877_() && serverPlayer.m_6084_() && Retreat.player(serverPlayer) && Isekai.val((Player)serverPlayer, "inside") == 0 && Guardian.tradeMarket(serverPlayer);
    }

    static boolean valid(Offer offer) {
        return offer != null && System.nanoTime() < offer.end && Exchange.ready(offer.seller) && ItemStack.m_41728_((ItemStack)offer.item, (ItemStack)offer.seller.m_21205_());
    }

    static void closeShop(ServerPlayer serverPlayer) {
        stalls.entrySet().removeIf(entry -> {
            if (((Offer)entry.getValue()).seller != serverPlayer) {
                return false;
            }
            Bid bid = bids.remove(entry.getKey());
            if (bid != null && bid.buyer != null) {
                Isekai.bar(bid.buyer, "\u00a7eGian \u0111\u00e3 \u0111\u00f3ng. Ch\u01b0a tr\u1eeb xu.");
            }
            return true;
        });
    }

    static void clear(ServerPlayer serverPlayer) {
        orders.remove(serverPlayer);
        listing.remove(serverPlayer);
        Exchange.closeShop(serverPlayer);
        bids.replaceAll((n, bid) -> bid.buyer == serverPlayer ? new Bid(null, 0) : bid);
    }

    static long committed(ServerPlayer serverPlayer) {
        long l = 0L;
        for (Bid bid : bids.values()) {
            if (bid.buyer != serverPlayer) continue;
            l += (long)bid.price;
        }
        return l;
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        Record record;
        Order order = orders.remove(serverPlayer);
        Listing listing = Exchange.listing.remove(serverPlayer);
        if (!actions.matcher(string).matches()) {
            return false;
        }
        Economy.pending.remove(serverPlayer);
        Bazaar.pending.remove(serverPlayer);
        Dawn.holds.remove(serverPlayer);
        Exchange.expire(System.nanoTime());
        if (!Exchange.ready(serverPlayer)) {
            Isekai.say(serverPlayer, "Gh\u00e9 ch\u1ee3 \u0110\u00e8n Hoa tr\u00ean \u0111\u1ea3o, ngo\u00e0i th\u00e1p \u0111\u1ec3 giao d\u1ecbch.");
            Isekai.btn(serverPlayer, "\u0110\u1ebfn ch\u1ee3", "chomay");
            return true;
        }
        if (string.startsWith("price") || string.startsWith("postlot")) {
            var4_4 = string.charAt(string.length() - 1) - 49;
            ItemStack object = serverPlayer.m_21205_();
            if (!Economy.gear(object) || object.m_41613_() != 1 || Dawn.read(object, "Lock") != 0) {
                Isekai.say(serverPlayer, "C\u1ea7m m\u1ed9t m\u00f3n th\u00e1p ch\u01b0a kh\u00f3a tr\u00ean tay ch\u00ednh.");
            } else {
                int n = (new int[]{300, 1500, 6000, 300})[var4_4];
                if (string.startsWith("price")) {
                    Exchange.listing.put(serverPlayer, new Listing(object.m_41777_(), var4_4, System.nanoTime() + 30000000000L));
                    Isekai.say(serverPlayer, "\u00a76" + object.m_41786_().getString() + " +" + Economy.plus(object) + " \u2022 B\u1eadc " + Dawn.tier(object));
                    Isekai.say(serverPlayer, Dawn.stats(object));
                    Isekai.say(serverPlayer, (var4_4 == 3 ? "\u0110\u1ea5u t\u1eeb " : "B\u00e1n ") + n + " xu \u2022 Nh\u1eadn " + (var4_4 == 3 ? "t\u1eeb " : "") + n * 95 / 100 + " xu sau ph\u00ed. Thay gian hi\u1ec7n c\u00f3.");
                    Isekai.btn(serverPlayer, "X\u00e1c nh\u1eadn \u0111\u0103ng", "postlot" + (var4_4 + 1), "H\u1ee7y", "fair");
                    return true;
                }
                if (listing == null || listing.index != var4_4 || listing.until < System.nanoTime() || !ItemStack.m_41728_((ItemStack)object, (ItemStack)listing.item)) {
                    Isekai.say(serverPlayer, "M\u00f3n \u0111\u00e3 thay \u0111\u1ed5i ho\u1eb7c qu\u00e1 30 gi\u00e2y. Ch\u01b0a \u0111\u0103ng.");
                    Isekai.btn(serverPlayer, "Tr\u1edf v\u1ec1", "fair");
                    return true;
                }
                Exchange.closeShop(serverPlayer);
                if (stalls.size() < 10) {
                    stalls.put(++serial, new Offer(serverPlayer, object.m_41777_(), n, System.nanoTime() + 120000000000L));
                    if (var4_4 == 3) {
                        bids.put(serial, new Bid(null, 0));
                    }
                    Isekai.say(serverPlayer, (var4_4 == 3 ? "\u0110\u1ea5u gi\u00e1 t\u1eeb " : "\u0110ang b\u00e1n ") + n + " xu trong 120 gi\u00e2y. Gi\u1eef m\u00f3n tr\u00ean tay, \u1edf trong ch\u1ee3.");
                } else {
                    Isekai.say(serverPlayer, "\u0110\u1ee7 10 gian. H\u00e3y th\u1eed l\u1ea1i sau.");
                }
            }
        } else if (string.equals("cancelstall")) {
            Exchange.closeShop(serverPlayer);
            Isekai.say(serverPlayer, "\u0110\u00e3 g\u1ee1 gian.");
        } else if (string.startsWith("viewlot") || string.startsWith("getlot") || string.startsWith("bidlot")) {
            var4_4 = Integer.parseInt(string.substring(string.startsWith("view") ? 7 : 6));
            Offer offer = stalls.get(var4_4);
            if (!Exchange.valid(offer) || offer.seller == serverPlayer) {
                Isekai.say(serverPlayer, "Gian \u0111\u00e3 \u0111\u00f3ng ho\u1eb7c \u0111\u00e2y l\u00e0 \u0111\u1ed3 c\u1ee7a b\u1ea1n.");
            } else {
                if (string.startsWith("view")) {
                    int n;
                    Isekai.say(serverPlayer, offer.item.m_41786_().getString() + " +" + Economy.plus(offer.item) + " \u2022 B\u1eadc " + Dawn.tier(offer.item));
                    Isekai.say(serverPlayer, Dawn.stats(offer.item));
                    Isekai.say(serverPlayer, "Ng\u01b0\u1eddi b\u00e1n \u2022 " + offer.seller.m_7755_().getString());
                    Bid bid = bids.get(var4_4);
                    int n2 = n = bid == null ? offer.price : Math.max(300, bid.price + 100);
                    if (bid != null) {
                        Isekai.say(serverPlayer, "C\u00f2n " + (1L + (offer.end - System.nanoTime()) / 1000000000L) + "s \u2022 Gi\u1eef \u0111\u1ee7 xu v\u00e0 m\u1ed9t \u00f4 tr\u1ed1ng, \u1edf l\u1ea1i ch\u1ee3 t\u1edbi cu\u1ed1i.");
                    }
                    orders.put(serverPlayer, new Order(var4_4, System.nanoTime() + 30000000000L, n));
                    Isekai.btn(serverPlayer, (bid == null ? "Tr\u1ea3 " : "\u0110\u1eb7t gi\u00e1 ") + n + " xu", (bid == null ? "getlot" : "bidlot") + var4_4, "Quay l\u1ea1i", "fair");
                    return true;
                }
                if (order == null || order.key != var4_4 || order.deadline < System.nanoTime()) {
                    Isekai.say(serverPlayer, "M\u1edf l\u1ea1i gian v\u00e0 x\u00e1c nh\u1eadn trong 30 gi\u00e2y.");
                } else {
                    Bid bid = bids.get(var4_4);
                    if (string.startsWith("bid") && bid != null) {
                        if (bid.buyer == serverPlayer || order.price != Math.max(300, bid.price + 100)) {
                            Isekai.say(serverPlayer, "B\u1ea1n \u0111ang d\u1eabn ho\u1eb7c gi\u00e1 \u0111\u00e3 thay \u0111\u1ed5i.");
                        } else if (Isekai.book((Player)serverPlayer).coin().compareTo(BigInteger.valueOf((long)order.price + Exchange.committed(serverPlayer))) < 0) {
                            Isekai.say(serverPlayer, "Thi\u1ebfu xu khi t\u00ednh c\u1ea3 c\u00e1c gian \u0111ang d\u1eabn.");
                        } else if (Isekai.freeSlots(serverPlayer) < 1) {
                            Isekai.say(serverPlayer, "C\u1ea7n m\u1ed9t \u00f4 tr\u1ed1ng tr\u01b0\u1edbc khi \u0111\u1eb7t gi\u00e1.");
                        } else {
                            if (bid.buyer != null) {
                                Isekai.bar(bid.buyer, "\u00a7eC\u00f3 ng\u01b0\u1eddi tr\u1ea3 cao h\u01a1n \u2022 " + order.price + " xu");
                            }
                            if ((record = offer.extend(System.nanoTime())) != offer) {
                                stalls.put(var4_4, (Offer)record);
                                Isekai.say(serverPlayer, "\u00a76Gia h\u1ea1n 10 gi\u00e2y.");
                            }
                            bids.put(var4_4, new Bid(serverPlayer, order.price));
                            Isekai.say(serverPlayer, "\u0110\u00e3 \u0111\u1eb7t " + order.price + " xu. Ch\u1ed1t khi h\u1ebft gi\u1edd n\u1ebfu hai b\u00ean \u0111\u1ee7 \u0111i\u1ec1u ki\u1ec7n.");
                        }
                    } else if (bid == null && string.startsWith("get")) {
                        Exchange.settle(serverPlayer, var4_4, offer);
                    }
                }
            }
        }
        Isekai.say(serverPlayer, "Ph\u00ed b\u00e1n 5% \u2022 2 ph\u00fat \u2022 T\u1ed5ng gi\u00e1 \u0111ang d\u1eabn " + Exchange.committed(serverPlayer) + " xu");
        Isekai.btn(serverPlayer, "B\u00e1n 300", "price1", "B\u00e1n 1.500", "price2", "B\u00e1n 6.000", "price3", "\u0110\u1ea5u gi\u00e1 t\u1eeb 300", "price4", "G\u1ee1 gian", "cancelstall", "L\u00e0m m\u1edbi", "fair");
        for (Map.Entry<Integer, Offer> entry : stalls.entrySet()) {
            Offer offer = entry.getValue();
            record = bids.get(entry.getKey());
            Isekai.btn(serverPlayer, (record == null ? "" : (record.buyer == serverPlayer ? "D\u1eabn \u2022 " : "\u0110\u1ea5u \u2022 ")) + offer.item.m_41786_().getString() + " +" + Economy.plus(offer.item) + " \u2022 " + (record == null ? offer.price : Math.max(300, record.price)) + " xu", "viewlot" + String.valueOf(entry.getKey()));
        }
        Isekai.btn(serverPlayer, "V\u1ec1 \u0111\u1ea3o", "maydao");
        return true;
    }

    record Offer(ServerPlayer seller, ItemStack item, int price, long end, int extra) {
        Offer(ServerPlayer serverPlayer, ItemStack itemStack, int n, long l) {
            this(serverPlayer, itemStack, n, l, 0);
        }

        Offer extend(long l) {
            return this.extra < 3 && this.end > l && this.end - l <= 10000000000L ? new Offer(this.seller, this.item, this.price, this.end + 10000000000L, this.extra + 1) : this;
        }
    }

    record Bid(ServerPlayer buyer, int price) {
    }

    record Order(int key, long deadline, int price) {
    }

    record Listing(ItemStack item, int index, long until) {
    }
}


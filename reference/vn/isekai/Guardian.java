/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.IntTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import vn.isekai.Artisan;
import vn.isekai.Bazaar;
import vn.isekai.Beacon;
import vn.isekai.Constellation;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Exchange;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Keeper;
import vn.isekai.Realm;
import vn.isekai.Rift;
import vn.isekai.Saga;

final class Guardian {
    static CompletableFuture<Boolean> observing;
    static boolean retryUsed;
    static final Map<ServerPlayer, CompoundTag> stash;
    static final Map<ServerPlayer, String> approval;

    Guardian() {
    }

    static BigInteger read(CompoundTag compoundTag, String string) {
        String string2 = compoundTag.m_128461_("big_" + string);
        if (compoundTag.m_128441_("big_" + string)) {
            if (!string2.isEmpty() && string2.length() < 65000 && string2.chars().allMatch(n -> n >= 48 && n <= 57)) {
                return string2.length() <= 18 ? BigInteger.valueOf(Long.parseLong(string2)) : new BigInteger(string2);
            }
            if (!compoundTag.m_128441_("v8raw_" + string)) {
                compoundTag.m_128365_("v8raw_" + string, compoundTag.m_128423_("big_" + string));
            }
            compoundTag.m_128473_("big_" + string);
            Realm.put(compoundTag, "repair8", 1);
            System.err.println("[ISEKAI] Invalid saved integer. Using the nonnegative mirror for " + string);
        }
        return BigInteger.valueOf(Realm.get(compoundTag, string));
    }

    static boolean spend(CompoundTag compoundTag, int n) {
        if (n < 0 || Realm.get(compoundTag, "repair8") != 0) {
            return false;
        }
        BigInteger bigInteger = BigInteger.valueOf(n);
        BigInteger bigInteger2 = Guardian.read(compoundTag, "coin");
        if (Realm.get(compoundTag, "repair8") != 0 || bigInteger2.compareTo(bigInteger) < 0) {
            return false;
        }
        if (n != 0) {
            new Journey(compoundTag).save("coin", bigInteger2.subtract(bigInteger));
        }
        return true;
    }

    static boolean tradeMarket(ServerPlayer serverPlayer) {
        return Realm.get(Isekai.data((Player)serverPlayer), "repair8") == 0 && Economy.market(serverPlayer);
    }

    static void dispatch(Isekai isekai, ServerPlayer serverPlayer, String string) {
        if (Realm.get(Isekai.data((Player)serverPlayer), "repair8") != 0 && !Set.of("", "ve", "huy", "help", "hd", "zhome", "zperf", "top", "hanhtrinh").contains(string)) {
            Realm.msg(serverPlayer, "\u00a7eT\u1ea1m ng\u1eebng thao t\u00e1c do d\u1eef li\u1ec7u b\u1ea5t th\u01b0\u1eddng. B\u00e1o ch\u1ee7 m\u00e1y ki\u1ec3m tra b\u1ea3n l\u01b0u. C\u00f3 th\u1ec3 d\u00f9ng R\u00fat lui.");
            Isekai.btn(serverPlayer, "R\u00fat lui", "ve", "H\u1ee7y h\u00e0ng ch\u1edd", "huy");
            return;
        }
        if (!Saga.route(serverPlayer, string)) {
            Economy.route(isekai, serverPlayer, string);
        }
    }

    static int nextAge(boolean bl, boolean bl2, int n) {
        return !bl && !bl2 ? Math.max(n, 1500) : n;
    }

    static void completed(boolean bl) {
        Keeper.age = Guardian.nextAge(bl, retryUsed, Keeper.age);
        retryUsed = !bl && !retryUsed;
    }

    static void clock(MinecraftServer minecraftServer) {
        if (observing != null && observing.isDone()) {
            Guardian.completed(!observing.isCompletedExceptionally() && Boolean.TRUE.equals(observing.getNow(false)));
            observing = null;
        }
        int n = Keeper.age;
        CompletableFuture<Boolean> completableFuture = Keeper.task;
        Keeper.check(minecraftServer);
        if (minecraftServer.m_6846_().m_11314_().isEmpty()) {
            Keeper.age = n;
        } else if (completableFuture != Keeper.task) {
            observing = Keeper.task;
        } else if (n >= 1799 && Keeper.age == 0) {
            Guardian.completed(false);
        }
    }

    static boolean validProgress(CompoundTag compoundTag) {
        if (!compoundTag.m_128441_("eternal8")) {
            return true;
        }
        Tag tag = compoundTag.m_128423_("eternal8");
        if (!(tag instanceof CompoundTag)) {
            return false;
        }
        CompoundTag compoundTag2 = (CompoundTag)tag;
        for (String string : compoundTag2.m_128431_()) {
            int n;
            if (!(compoundTag2.m_128423_(string) instanceof IntTag) || compoundTag2.m_128451_(string) < 0) {
                return false;
            }
            switch (string) {
                case "path0": 
                case "path1": 
                case "path2": {
                    int n2 = 10;
                    break;
                }
                case "story": 
                case "relic": 
                case "road": {
                    int n2 = 2;
                    break;
                }
                case "village": {
                    int n2 = 6;
                    break;
                }
                case "medals": {
                    int n2 = 4095;
                    break;
                }
                case "zones": {
                    int n2 = 31;
                    break;
                }
                case "peaks": {
                    int n2 = 15;
                    break;
                }
                case "parent": 
                case "cross": 
                case "blood": 
                case "pendingParent": 
                case "pendingPet": {
                    int n2 = 14;
                    break;
                }
                default: {
                    int n2 = string.startsWith("class") || string.startsWith("link") ? 2 : (n = string.startsWith("charm") ? 1 : Integer.MAX_VALUE);
                }
            }
            if (Realm.get(compoundTag2, string) <= n) continue;
            return false;
        }
        return true;
    }

    static void login(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        if (!Beacon.valid(compoundTag) || !Guardian.validProgress(compoundTag)) {
            Realm.put(compoundTag, "repair8", 1);
        }
        for (String string : new HashSet(compoundTag.m_128431_())) {
            if (!string.startsWith("big_")) continue;
            Guardian.read(compoundTag, string.substring(4));
        }
        for (String string : new String[]{"race", "job", "quest"}) {
            if (compoundTag.m_128451_(string) >= 0 && Realm.get(compoundTag, string) <= (string.equals("quest") ? Isekai.GOALS.length : 8)) continue;
            Realm.put(compoundTag, "v8raw_" + string, compoundTag.m_128451_(string));
            Realm.put(compoundTag, string, 0);
            Realm.put(compoundTag, "repair8", 1);
        }
        if (Realm.get(compoundTag, "repair8") > 0) {
            Realm.msg(serverPlayer, "\u00a7eD\u1eef li\u1ec7u b\u1ea5t th\u01b0\u1eddng. H\u00e3y ki\u1ec3m tra b\u1ea3n l\u01b0u tr\u01b0\u1edbc khi giao d\u1ecbch.");
        } else {
            Cycle.migrate(compoundTag);
            Saga.login(serverPlayer);
        }
    }

    static void flush(ServerPlayer serverPlayer) {
        MinecraftServer minecraftServer = serverPlayer.m_20194_();
        if (minecraftServer == null || !minecraftServer.m_6982_()) {
            return;
        }
        try {
            minecraftServer.m_6846_().m_11302_();
            minecraftServer.m_129783_().m_8895_().m_78151_();
        }
        catch (RuntimeException runtimeException) {
            System.err.println("[ISEKAI] SAVE ERROR " + String.valueOf(runtimeException));
            Realm.msg(serverPlayer, "\u00a7cL\u1ed7i ghi d\u1eef li\u1ec7u. B\u00e1o ch\u1ee7 m\u00e1y v\u00e0 ng\u1eebng giao d\u1ecbch.");
        }
    }

    static boolean allowed(ServerPlayer serverPlayer) {
        if (Realm.get(Isekai.data((Player)serverPlayer), "repair8") == 0) {
            return true;
        }
        Realm.msg(serverPlayer, "\u00a7eT\u1ea1m d\u1eebng giao d\u1ecbch. Ki\u1ec3m tra d\u1eef li\u1ec7u v\u00e0 kh\u00f4i ph\u1ee5c b\u1ea3n t\u1ed1t.");
        return false;
    }

    static void market(Realm realm, ServerPlayer serverPlayer, String string, boolean bl) {
        if (!Guardian.allowed(serverPlayer)) {
            return;
        }
        if (string.matches("zbank(in|out)(100|1000|10000)")) {
            boolean bl2 = string.startsWith("zbankin");
            int n = Integer.parseInt(string.substring(bl2 ? 7 : 8));
            if (!bl) {
                Realm.confirm(serverPlayer, string, (bl2 ? "G\u1eedi " : "R\u00fat ") + n + " xu?", false);
                return;
            }
            if (Cycle.transfer(Isekai.book((Player)serverPlayer), n, bl2)) {
                Realm.log(serverPlayer, (bl2 ? "G\u1eedi " : "R\u00fat ") + n + " xu");
                Guardian.flush(serverPlayer);
            } else {
                Realm.msg(serverPlayer, "\u00a7eS\u1ed1 d\u01b0 kh\u00f4ng \u0111\u1ee7.");
            }
            realm.market(serverPlayer, "zbank", false);
            return;
        }
        if (string.equals("zmget") && !bl) {
            Realm.confirm(serverPlayer, string, "Nh\u1eadn s\u1ed1 d\u01b0 k\u00fd g\u1eedi?", false);
            return;
        }
        realm.market(serverPlayer, string, bl);
        if (bl) {
            Guardian.flush(serverPlayer);
        }
    }

    static boolean sameGuild(String string, String string2) {
        return string != null && string.equals(string2);
    }

    static void guild(Realm realm, ServerPlayer serverPlayer, String string, boolean bl) {
        if (!Guardian.allowed(serverPlayer)) {
            return;
        }
        String string2 = realm.group(serverPlayer);
        if (bl && !Guardian.sameGuild(approval.remove(serverPlayer), string2)) {
            stash.remove(serverPlayer);
            Realm.msg(serverPlayer, "\u00a7eBang h\u1ed9i \u0111\u00e3 thay \u0111\u1ed5i, vui l\u00f2ng ch\u1ecdn l\u1ea1i.");
            return;
        }
        if (!bl) {
            approval.put(serverPlayer, string2);
        }
        if (string.matches("zgout[0-8]")) {
            CompoundTag compoundTag = realm.clan(serverPlayer).m_128469_("bin").m_128469_("s" + string.charAt(5)).m_6426_();
            if (!bl) {
                compoundTag.m_128359_("v8Group", realm.group(serverPlayer));
                stash.put(serverPlayer, compoundTag);
                Realm.confirm(serverPlayer, string, "R\u00fat m\u00f3n hi\u1ec7n c\u00f3 trong \u00f4 " + (string.charAt(5) - 47) + " c\u1ee7a kho bang?", false);
                return;
            }
            compoundTag.m_128359_("v8Group", realm.group(serverPlayer));
            if (!compoundTag.equals((Object)stash.remove(serverPlayer))) {
                Realm.msg(serverPlayer, "\u00a7e\u00d4 kho \u0111\u00e3 thay \u0111\u1ed5i. H\u00e3y ki\u1ec3m tra l\u1ea1i.");
                return;
            }
        }
        realm.guild(serverPlayer, string, bl);
        if (bl) {
            Guardian.flush(serverPlayer);
        }
    }

    static void leave(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            approval.remove(serverPlayer);
            stash.remove(serverPlayer);
            Realm.pending.remove(serverPlayer);
            Eternal.other.remove(serverPlayer);
            Exchange.closeShop(serverPlayer);
            Exchange.bids.entrySet().removeIf(entry -> ((Exchange.Bid)entry.getValue()).buyer() == serverPlayer);
            Exchange.orders.remove(serverPlayer);
            Exchange.listing.remove(serverPlayer);
            Dawn.holds.remove(serverPlayer);
            Artisan.burst.remove(serverPlayer);
            Artisan.next.remove(serverPlayer);
            Economy.pending.remove(serverPlayer);
            Constellation.quotes.remove(serverPlayer);
            Bazaar.pending.remove(serverPlayer);
        }
    }

    static void reset() {
        observing = null;
        retryUsed = false;
        approval.clear();
        stash.clear();
        Rift.runs.clear();
        Rift.rosters.clear();
        Rift.paid.clear();
        Eternal.other.clear();
    }

    static {
        stash = new WeakHashMap<ServerPlayer, CompoundTag>();
        approval = new WeakHashMap<ServerPlayer, String>();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.NonNullList
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.saveddata.SavedData
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import vn.isekai.Bazaar;
import vn.isekai.Catalog;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Exchange;
import vn.isekai.Frontier;
import vn.isekai.Guardian;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Keeper;
import vn.isekai.Retreat;
import vn.isekai.Routes;
import vn.isekai.Village;

final class Realm
extends SavedData {
    final CompoundTag root;
    static final WeakHashMap<ServerPlayer, Ask> pending = new WeakHashMap();
    static final int[] PRICE = new int[]{300, 1500, 6000, 15000};

    Realm(CompoundTag compoundTag) {
        this.root = compoundTag;
    }

    public CompoundTag m_7176_(CompoundTag compoundTag) {
        compoundTag.m_128365_("sky", (Tag)this.root);
        return compoundTag;
    }

    static Realm of(MinecraftServer minecraftServer) {
        return (Realm)minecraftServer.m_129783_().m_8895_().m_164861_(compoundTag -> new Realm(compoundTag.m_128469_("sky")), () -> new Realm(new CompoundTag()), "isekai_world7");
    }

    static Realm of(ServerPlayer serverPlayer) {
        return Realm.of(serverPlayer.m_20194_());
    }

    static CompoundTag child(CompoundTag compoundTag, String string) {
        if (!compoundTag.m_128441_(string)) {
            compoundTag.m_128365_(string, (Tag)new CompoundTag());
        }
        return compoundTag.m_128469_(string);
    }

    static int get(CompoundTag compoundTag, String string) {
        return Math.max(0, compoundTag.m_128451_(string));
    }

    static void put(CompoundTag compoundTag, String string, int n) {
        compoundTag.m_128405_(string, n);
    }

    static String str(CompoundTag compoundTag, String string) {
        return compoundTag.m_128461_(string);
    }

    static void put(CompoundTag compoundTag, String string, String string2) {
        compoundTag.m_128359_(string, string2);
    }

    static String uid(ServerPlayer serverPlayer) {
        return Isekai.id((Entity)serverPlayer).toString();
    }

    static String name(ServerPlayer serverPlayer) {
        return serverPlayer.m_36316_().getName();
    }

    static boolean ready7(ServerPlayer serverPlayer) {
        return serverPlayer.m_6084_() && Retreat.player(serverPlayer) && Isekai.val((Player)serverPlayer, "inside") == 0;
    }

    static boolean spend(ServerPlayer serverPlayer, int n) {
        return n >= 0 && Isekai.book((Player)serverPlayer).spend(n);
    }

    static void credit(ServerPlayer serverPlayer, int n) {
        Isekai.book((Player)serverPlayer).add("coin", n);
    }

    static void add(ServerPlayer serverPlayer, String string, int n) {
        Isekai.set((Player)serverPlayer, string, Constellation.addCap(Math.max(0, Isekai.val((Player)serverPlayer, string)), n));
    }

    static int slot(ServerPlayer serverPlayer) {
        NonNullList nonNullList = serverPlayer.m_150109_().f_35974_;
        for (int i = 0; i < nonNullList.size(); ++i) {
            if (!((ItemStack)nonNullList.get(i)).m_41619_()) continue;
            return i;
        }
        return -1;
    }

    static void deliver(ServerPlayer serverPlayer, int n, ItemStack itemStack) {
        serverPlayer.m_150109_().m_6836_(n, itemStack);
        serverPlayer.m_150109_().m_6596_();
    }

    static void nav(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "\u2726 Th\u1ebf gi\u1edbi", "zhome", "C\u1eeda h\u00e0ng", "shop");
    }

    static void msg(ServerPlayer serverPlayer, String string) {
        Isekai.say(serverPlayer, string);
    }

    static void log(ServerPlayer serverPlayer, String string) {
        Dawn.record(serverPlayer, string);
        Isekai.say(serverPlayer, "\u00a7a" + string);
    }

    static void confirm(ServerPlayer serverPlayer, String string, String string2, boolean bl) {
        pending.put(serverPlayer, new Ask(string, System.nanoTime() + 30000000000L, bl ? serverPlayer.m_21205_().m_41777_() : null, Economy.day()));
        Isekai.say(serverPlayer, "\u00a76" + string2);
        Isekai.say(serverPlayer, "Ki\u1ec3m tra tr\u01b0\u1edbc khi \u0111\u1ed3ng \u00fd \u2022 30 gi\u00e2y");
        Isekai.btn(serverPlayer, "X\u00e1c nh\u1eadn", "zy" + string.substring(1), "H\u1ee7y", "zhome");
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        String string2;
        Ask ask = pending.remove(serverPlayer);
        if (!string.startsWith("z")) {
            return false;
        }
        if (!string.matches("z[a-z0-9_]{1,90}")) {
            return false;
        }
        Constellation.quotes.remove(serverPlayer);
        Dawn.holds.remove(serverPlayer);
        Economy.pending.remove(serverPlayer);
        Bazaar.pending.remove(serverPlayer);
        Exchange.orders.remove(serverPlayer);
        Exchange.listing.remove(serverPlayer);
        if (!Realm.ready7(serverPlayer)) {
            Isekai.say(serverPlayer, "V\u1ec1 ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n ngo\u00e0i th\u00e1p \u0111\u1ec3 m\u1edf Th\u1ebf gi\u1edbi.");
            return true;
        }
        boolean bl = string.startsWith("zy");
        String string3 = string2 = bl ? "z" + string.substring(2) : string;
        if (bl && (ask == null || !string2.equals(ask.key) || ask.end < System.nanoTime() || ask.day != Economy.day() || ask.stack != null && !ItemStack.m_41728_((ItemStack)ask.stack, (ItemStack)serverPlayer.m_21205_()))) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u00e3 \u0111\u1ed5i m\u00f3n, qu\u00e1 h\u1ea1n ho\u1eb7c y\u00eau c\u1ea7u \u0111\u00e3 d\u00f9ng.");
            Realm.nav(serverPlayer);
            return true;
        }
        Realm realm = Realm.of(serverPlayer);
        if (string2.equals("zhome")) {
            Isekai.say(serverPlayer, "\u00a7b\u2726  TH\u1ebe GI\u1edaI   /   " + Routes.seasonName() + "   \u2022   " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
            Isekai.say(serverPlayer, "\u00a76" + Routes.badge(serverPlayer) + "    \u00a7d" + Frontier.forecast());
            Eternal.front(serverPlayer, new String[]{"Bang h\u1ed9i", "zg", "\u0110\u1ea5t & c\u0103n c\u1ee9", "zgland", "Kho bang", "zgstore", "Ch\u1ee3 k\u00fd g\u1eedi", "zm", "Ng\u00e2n h\u00e0ng", "zbank", "S\u1ef1 ki\u1ec7n", "ze", "Th\u00e1p m\u00f9a", "zr", "B\u1ea3ng h\u1ea1ng", "zrtop", "Linh th\u00fa", "zpet", "B\u1ed9 ngh\u1ec1", "zarmor", "S\u01b0u t\u1ea7m", "zalbum", "Ngh\u1ec1 ph\u1ee5", "zwork", "L\u00e0ng & l\u1ec5 h\u1ed9i", "zv", "Nh\u00e0 & v\u01b0\u1eddn", "zfarm", "Qu\u1ea3n l\u00fd t\u00fai", "zbag", "Hi\u1ec7u n\u0103ng", "zperf", "C\u1eeda h\u00e0ng", "shop"});
        } else if (string2.startsWith("zg")) {
            Guardian.guild(realm, serverPlayer, string2, bl);
        } else if (string2.startsWith("zm") || string2.startsWith("zbank")) {
            Guardian.market(realm, serverPlayer, string2, bl);
        } else if (string2.startsWith("ze")) {
            Frontier.menu(serverPlayer, string2, bl);
        } else if (string2.startsWith("zr")) {
            Routes.menu(serverPlayer, string2, bl);
        } else if (string2.startsWith("zv") || string2.startsWith("zwork") || string2.startsWith("zfarm")) {
            Village.menu(serverPlayer, string2, bl);
        } else if (string2.equals("zperf")) {
            Keeper.stats(serverPlayer);
        } else {
            Eternal.menu(serverPlayer, string2, bl);
        }
        return true;
    }

    CompoundTag guilds() {
        return Realm.child(this.root, "guilds");
    }

    String group(ServerPlayer serverPlayer) {
        return Realm.str(Realm.child(this.root, "member"), Realm.uid(serverPlayer));
    }

    CompoundTag clan(ServerPlayer serverPlayer) {
        return this.guilds().m_128469_(this.group(serverPlayer));
    }

    static String tile(int n, int n2) {
        return (n >> 4) + "_" + (n2 >> 4);
    }

    static String tile(BlockPos blockPos) {
        return Realm.tile(blockPos.m_123341_(), blockPos.m_123343_());
    }

    CompoundTag plots() {
        return Realm.child(this.root, "plots");
    }

    boolean allowed(ServerPlayer serverPlayer, BlockPos blockPos) {
        String string = Realm.str(this.plots(), Realm.tile(blockPos));
        return string.isEmpty() || string.equals("p" + Realm.uid(serverPlayer)) || string.equals("g" + this.group(serverPlayer));
    }

    int count(String string) {
        int n = 0;
        for (String string2 : this.plots().m_128431_()) {
            if (!string.equals(Realm.str(this.plots(), string2))) continue;
            ++n;
        }
        return n;
    }

    void guildPoint(ServerPlayer serverPlayer, int n) {
        int n2;
        if (this.group(serverPlayer).isEmpty()) {
            return;
        }
        CompoundTag compoundTag = this.clan(serverPlayer);
        int n3 = Constellation.week();
        if (Realm.get(compoundTag, "week") != n3) {
            Realm.put(compoundTag, "week", n3);
            Realm.put(compoundTag, "score", 0);
        }
        if ((n2 = Realm.get(compoundTag, "score")) >= 60) {
            return;
        }
        int n4 = Math.min(60, n2 + n);
        Realm.put(compoundTag, "score", n4);
        for (int n5 : new int[]{12, 30, 60}) {
            if (n2 >= n5 || n4 < n5) continue;
            Realm.put(compoundTag, "fund", Math.min(100000, Realm.get(compoundTag, "fund") + n5 * 10));
            Isekai.bar(serverPlayer, "\u00a76Bang \u0111\u1ea1t " + n5 + " \u0111i\u1ec3m \u2022 +" + n5 * 10 + " xu qu\u1ef9");
        }
        this.m_77762_();
    }

    static String gname(CompoundTag compoundTag) {
        return "H\u1ed9i " + Realm.str(compoundTag, "name");
    }

    void guild(ServerPlayer serverPlayer, String string, boolean bl) {
        CompoundTag compoundTag = Realm.child(this.root, "member");
        String string3 = Realm.uid(serverPlayer);
        String string4 = this.group(serverPlayer);
        CompoundTag compoundTag2 = this.guilds();
        CompoundTag compoundTag3 = this.clan(serverPlayer);
        boolean bl2 = string3.equals(string4);
        int n = Realm.get(compoundTag3, "lv");
        String string5 = Realm.tile(serverPlayer.m_20183_());
        if (string.startsWith("zgland") || string.matches("zg(person|shared|remove)")) {
            if (serverPlayer.m_284548_() != serverPlayer.m_20194_().m_129783_()) {
                Realm.msg(serverPlayer, "H\u00e3y v\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh.");
                Realm.nav(serverPlayer);
                return;
            }
            String string6 = Realm.str(this.plots(), string5);
            String string7 = "p" + string3;
            String string8 = "g" + string4;
            if (string.equals("zgremove") && (string6.equals(string7) || bl2 && string6.equals(string8))) {
                this.plots().m_128473_(string5);
                this.m_77762_();
                Realm.msg(serverPlayer, "\u0110\u00e3 b\u1ecf b\u1ea3o v\u1ec7 khu hi\u1ec7n t\u1ea1i.");
            } else if (string6.isEmpty() && (string.equals("zgperson") && this.count(string7) == 0 || string.equals("zgshared") && bl2 && this.count(string8) < 1 + n)) {
                Realm.put(this.plots(), string5, string.equals("zgperson") ? string7 : string8);
                this.m_77762_();
                Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 b\u1ea3o v\u1ec7 khu " + string5);
            }
            string6 = Realm.str(this.plots(), string5);
            Realm.msg(serverPlayer, "Khu 16\u00d716 \u2022 " + string5 + " \u2022 " + (string6.isEmpty() ? "\u0110\u1ea5t tr\u1ed1ng" : (string6.equals(string7) ? "C\u00e1 nh\u00e2n" : (string6.equals(string8) ? "Bang c\u1ee7a b\u1ea1n" : "\u0110\u00e3 c\u00f3 ch\u1ee7"))));
            Realm.msg(serverPlayer, "1 khu ri\u00eang \u2022 Bang \u0111\u01b0\u1ee3c 1 khu + 1 m\u1ed7i c\u1ea5p c\u0103n c\u1ee9.");
            if (string6.isEmpty()) {
                Isekai.btn(serverPlayer, "Nh\u1eadn \u0111\u1ea5t c\u00e1 nh\u00e2n", "zgperson");
                if (bl2) {
                    Isekai.btn(serverPlayer, "Nh\u1eadn \u0111\u1ea5t bang", "zgshared");
                }
            } else if (string6.equals(string7) || bl2 && string6.equals(string8)) {
                Isekai.btn(serverPlayer, "B\u1ecf b\u1ea3o v\u1ec7 khu n\u00e0y", "zgremove");
            }
            for (String string9 : new TreeSet(this.plots().m_128431_())) {
                if (!Realm.str(this.plots(), string9).equals(string7) && !Realm.str(this.plots(), string9).equals(string8)) continue;
                Realm.msg(serverPlayer, string9 + " \u2022 " + (Realm.str(this.plots(), string9).equals(string7) ? "Ri\u00eang" : "Bang"));
            }
            Isekai.btn(serverPlayer, "Bang h\u1ed9i", "zg");
            Realm.nav(serverPlayer);
            return;
        }
        if (string4.isEmpty()) {
            if (string.equals("zgnew")) {
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "L\u1eadp H\u1ed9i " + Realm.name(serverPlayer) + " \u2022 150 xu", false);
                    return;
                }
                if (!compoundTag2.m_128441_(string3) && Realm.spend(serverPlayer, 150)) {
                    Realm.child(this.root, "requests").m_128473_(string3);
                    compoundTag3 = Realm.child(compoundTag2, string3);
                    Realm.put(compoundTag3, "name", Realm.name(serverPlayer));
                    Realm.put(compoundTag, string3, string3);
                    this.m_77762_();
                    Realm.log(serverPlayer, "\u0110\u00e3 l\u1eadp " + Realm.gname(compoundTag3));
                    this.guild(serverPlayer, "zg", false);
                    return;
                }
                Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u1ee7 xu ho\u1eb7c h\u1ed9i \u0111\u00e3 t\u1ed3n t\u1ea1i.");
            }
            if (string.matches("zgjoin[a-f0-9]{32}")) {
                for (String string10 : compoundTag2.m_128431_()) {
                    if (!string.equals("zgjoin" + string10.replace("-", ""))) continue;
                    CompoundTag compoundTag4 = Realm.child(this.root, "requests");
                    Realm.put(compoundTag4, string3, string10);
                    Realm.put(Realm.child(this.root, "names"), string3, Realm.name(serverPlayer));
                    this.m_77762_();
                    Realm.msg(serverPlayer, "\u0110\u00e3 g\u1eedi \u0111\u01a1n, ch\u1edd tr\u01b0\u1edfng h\u1ed9i duy\u1ec7t.");
                }
            }
            Realm.msg(serverPlayer, "M\u1ed7i h\u1ed9i t\u1ed1i \u0111a 5 th\u00e0nh vi\u00ean. Tr\u01b0\u1edfng h\u1ed9i duy\u1ec7t \u0111\u01a1n.");
            Isekai.btn(serverPlayer, "L\u1eadp h\u1ed9i \u2022 150 xu", "zgnew", "\u0110\u1ea5t c\u00e1 nh\u00e2n", "zgland");
            for (String string10 : compoundTag2.m_128431_()) {
                Isekai.btn(serverPlayer, "Xin v\u00e0o " + Realm.gname(compoundTag2.m_128469_(string10)), "zgjoin" + string10.replace("-", ""));
            }
            Realm.nav(serverPlayer);
            return;
        }
        CompoundTag compoundTag5 = Realm.child(this.root, "requests");
        if (bl2 && string.startsWith("zgaccept")) {
            long l = compoundTag.m_128431_().stream().filter(string2 -> Realm.str(compoundTag, string2).equals(string4)).count();
            for (Object object : new HashSet(compoundTag5.m_128431_())) {
                if (!Realm.str(compoundTag5, (String)object).equals(string4) || !string.equals("zgaccept" + ((String)object).replace("-", "")) || l >= 5L || compoundTag.m_128441_((String)object)) continue;
                Realm.put(compoundTag, (String)object, string4);
                compoundTag5.m_128473_((String)object);
                this.m_77762_();
                Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 duy\u1ec7t th\u00e0nh vi\u00ean.");
            }
        }
        if (bl2 && string.matches("zgkick[a-f0-9]{32}")) {
            for (String string11 : new HashSet(compoundTag.m_128431_())) {
                if (string11.equals(string3) || !Realm.str(compoundTag, string11).equals(string4) || !string.equals("zgkick" + string11.replace("-", ""))) continue;
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "M\u1eddi " + Realm.str(Realm.child(this.root, "names"), string11) + " r\u1eddi h\u1ed9i v\u00e0 thu h\u1ed3i quy\u1ec1n v\u00e0o kho?", false);
                    return;
                }
                compoundTag.m_128473_(string11);
                this.m_77762_();
                Realm.msg(serverPlayer, "\u0110\u00e3 thu h\u1ed3i quy\u1ec1n th\u00e0nh vi\u00ean.");
            }
        }
        if (string.equals("zgleave")) {
            if (!bl) {
                Realm.confirm(serverPlayer, string, bl2 ? "Gi\u1ea3i t\u00e1n bang v\u00e0 m\u1ea5t qu\u1ef9?" : "R\u1eddi bang hi\u1ec7n t\u1ea1i?", false);
                return;
            }
            if (bl2 && (this.count("g" + string4) > 0 || !Realm.child(compoundTag3, "bin").m_128431_().isEmpty() || compoundTag.m_128431_().stream().anyMatch(string2 -> !string2.equals(string3) && Realm.str(compoundTag, string2).equals(string3)))) {
                Realm.msg(serverPlayer, "C\u1ea7n tr\u1ea3 \u0111\u1ea5t bang, l\u1ea5y h\u1ebft kho v\u00e0 l\u00e0 th\u00e0nh vi\u00ean cu\u1ed1i.");
                Realm.nav(serverPlayer);
                return;
            }
            if (bl2) {
                compoundTag2.m_128473_(string4);
                for (String string11 : new HashSet(compoundTag5.m_128431_())) {
                    if (!Realm.str(compoundTag5, string11).equals(string4)) continue;
                    compoundTag5.m_128473_(string11);
                }
            }
            compoundTag.m_128473_(string3);
            this.m_77762_();
            Realm.msg(serverPlayer, "\u0110\u00e3 r\u1eddi h\u1ed9i.");
            Realm.nav(serverPlayer);
            return;
        }
        if (string.equals("zgfund")) {
            if (!bl) {
                Realm.confirm(serverPlayer, string, "G\u00f3p 100 xu v\u00e0o qu\u1ef9 bang", false);
                return;
            }
            if (Realm.get(compoundTag3, "fund") <= 99900 && Realm.spend(serverPlayer, 100)) {
                Realm.put(compoundTag3, "fund", Realm.get(compoundTag3, "fund") + 100);
                this.m_77762_();
                Realm.log(serverPlayer, "G\u00f3p qu\u1ef9 \u2212100 xu");
            } else {
                Realm.msg(serverPlayer, "H\u1ebft ch\u1ed7 trong qu\u1ef9 ho\u1eb7c thi\u1ebfu xu.");
            }
        }
        if (string.equals("zgup") && bl2 && n < 3) {
            int n2 = 500 * (1 << n);
            if (!bl) {
                Realm.confirm(serverPlayer, string, "N\u00e2ng c\u0103n c\u1ee9 \u2022 " + n2 + " xu qu\u1ef9", false);
                return;
            }
            if (Realm.get(compoundTag3, "fund") >= n2) {
                Realm.put(compoundTag3, "fund", Realm.get(compoundTag3, "fund") - n2);
                Realm.put(compoundTag3, "lv", ++n);
                this.m_77762_();
            } else {
                Realm.msg(serverPlayer, "Qu\u1ef9 ch\u01b0a \u0111\u1ee7.");
            }
        }
        if (string.startsWith("zgstore") || string.matches("zg(in|out)[0-8]")) {
            int n3;
            Object object;
            CompoundTag compoundTag6 = Realm.child(compoundTag3, "bin");
            int n4 = 3 + n * 2;
            for (n3 = 0; n3 < n4; ++n3) {
                ItemStack itemStack;
                object = "s" + n3;
                if (string.equals("zgin" + n3) && !compoundTag6.m_128441_((String)object)) {
                    itemStack = serverPlayer.m_21205_();
                    if (!Realm.stock(itemStack)) {
                        Realm.msg(serverPlayer, "Ch\u1ec9 nh\u1eadn m\u1ed9t m\u00f3n th\u00e1p ch\u01b0a kh\u00f3a.");
                        continue;
                    }
                    if (!bl) {
                        Realm.confirm(serverPlayer, string, "G\u1eedi " + itemStack.m_41786_().getString() + " cho to\u00e0n h\u1ed9i?", true);
                        return;
                    }
                    compoundTag6.m_128365_((String)object, (Tag)itemStack.m_41739_(new CompoundTag()));
                    serverPlayer.m_21008_(InteractionHand.MAIN_HAND, ItemStack.f_41583_);
                    Realm.put(compoundTag3, "audit", Realm.name(serverPlayer) + " g\u1eedi \u00f4 " + (n3 + 1));
                    this.m_77762_();
                    continue;
                }
                if (!string.equals("zgout" + n3) || !compoundTag6.m_128441_((String)object)) continue;
                itemStack = ItemStack.m_41712_((CompoundTag)compoundTag6.m_128469_((String)object));
                if (!itemStack.m_41619_() && serverPlayer.m_21205_().m_41619_()) {
                    serverPlayer.m_21008_(InteractionHand.MAIN_HAND, itemStack);
                    compoundTag6.m_128473_((String)object);
                    Realm.put(compoundTag3, "audit", Realm.name(serverPlayer) + " l\u1ea5y \u00f4 " + (n3 + 1));
                    this.m_77762_();
                    continue;
                }
                Realm.msg(serverPlayer, "C\u1ea7n tay ch\u00ednh tr\u1ed1ng.");
            }
            Realm.msg(serverPlayer, "Kho chung \u2022 " + n4 + " \u00f4 \u2022 " + Realm.str(compoundTag3, "audit"));
            for (n3 = 0; n3 < n4; ++n3) {
                object = "s" + n3;
                boolean bl3 = compoundTag6.m_128441_((String)object);
                Isekai.btn(serverPlayer, "\u00d4 " + (n3 + 1) + (String)(bl3 ? " \u2022 " + ItemStack.m_41712_((CompoundTag)compoundTag6.m_128469_((String)object)).m_41786_().getString() : " \u2022 G\u1eedi"), "zg" + (bl3 ? "out" : "in") + n3);
            }
            Isekai.btn(serverPlayer, "Bang h\u1ed9i", "zg");
            Realm.nav(serverPlayer);
            return;
        }
        Realm.msg(serverPlayer, "\u00a76" + Realm.gname(compoundTag3) + " \u2022 C\u0103n c\u1ee9 " + n + "/3 \u2022 Qu\u1ef9 " + Realm.get(compoundTag3, "fund"));
        Realm.msg(serverPlayer, "Tu\u1ea7n " + (Realm.get(compoundTag3, "week") == Constellation.week() ? Realm.get(compoundTag3, "score") : 0) + "/60 \u2022 M\u1ed1c 12, 30, 60 t\u1ef1 c\u1ed9ng qu\u1ef9");
        Realm.msg(serverPlayer, "Boss m\u1edbi +3 \u2022 s\u1ef1 ki\u1ec7n +3 \u2022 giao \u0111\u01a1n +1 \u2022 1 l\u00f4 +1");
        for (String string11 : compoundTag.m_128431_()) {
            if (!Realm.str(compoundTag, string11).equals(string4)) continue;
            Realm.msg(serverPlayer, string11.equals(string4) ? "\u265b " + Realm.str(compoundTag3, "name") : "\u2022 " + Realm.str(Realm.child(this.root, "names"), string11));
        }
        if (bl2) {
            for (String string11 : compoundTag5.m_128431_()) {
                if (!Realm.str(compoundTag5, string11).equals(string4) || compoundTag.m_128441_(string11)) continue;
                Isekai.btn(serverPlayer, "Duy\u1ec7t " + Realm.str(Realm.child(this.root, "names"), string11), "zgaccept" + string11.replace("-", ""));
            }
            for (String string11 : compoundTag.m_128431_()) {
                if (string11.equals(string3) || !Realm.str(compoundTag, string11).equals(string4)) continue;
                Isekai.btn(serverPlayer, "M\u1eddi r\u1eddi \u2022 " + Realm.str(Realm.child(this.root, "names"), string11), "zgkick" + string11.replace("-", ""));
            }
            if (n < 3) {
                Isekai.btn(serverPlayer, "N\u00e2ng c\u0103n c\u1ee9 \u2022 " + (500 << n), "zgup");
            }
        }
        Isekai.btn(serverPlayer, "G\u00f3p qu\u1ef9", "zgfund", "Kho chung", "zgstore", "L\u00e3nh \u0111\u1ecba", "zgland", bl2 ? "Gi\u1ea3i t\u00e1n" : "R\u1eddi h\u1ed9i", "zgleave");
        Realm.nav(serverPlayer);
    }

    static boolean stock(ItemStack itemStack) {
        return !itemStack.m_41619_() && itemStack.m_41613_() == 1 && Dawn.tier(itemStack) > 0 && Dawn.read(itemStack, "Lock") == 0;
    }

    void market(ServerPlayer serverPlayer, String string, boolean bl) {
        CompoundTag compoundTag;
        String string22;
        int n;
        String string3 = Realm.uid(serverPlayer);
        Journey journey = Isekai.book((Player)serverPlayer);
        if (string.startsWith("zbank")) {
            BigInteger bigInteger = journey.read("vault7");
            for (int n2 : new int[]{100, 1000, 10000}) {
                if (string.equals("zbankin" + n2) && Realm.spend(serverPlayer, n2)) {
                    bigInteger = bigInteger.add(BigInteger.valueOf(n2));
                    journey.save("vault7", bigInteger);
                    Realm.log(serverPlayer, "G\u1eedi " + n2 + " xu");
                }
                if (!string.equals("zbankout" + n2) || bigInteger.compareTo(BigInteger.valueOf(n2)) < 0) continue;
                bigInteger = bigInteger.subtract(BigInteger.valueOf(n2));
                journey.save("vault7", bigInteger);
                Realm.credit(serverPlayer, n2);
                Realm.log(serverPlayer, "R\u00fat " + n2 + " xu");
            }
            Realm.msg(serverPlayer, "\u00a76Ng\u00e2n h\u00e0ng \u2022 " + String.valueOf(bigInteger) + " xu \u2022 V\u00ed " + String.valueOf(journey.coin()) + " xu");
            Realm.msg(serverPlayer, "X\u00e1c nh\u1eadn g\u1eedi ho\u1eb7c r\u00fat trong 30 gi\u00e2y. Kh\u00f4ng l\u00e3i. Mua h\u00e0ng ch\u1ec9 d\u00f9ng xu trong v\u00ed.");
            for (int n2 : new int[]{100, 1000, 10000}) {
                Isekai.btn(serverPlayer, "G\u1eedi " + n2, "zbankin" + n2, "R\u00fat " + n2, "zbankout" + n2);
            }
            Realm.nav(serverPlayer);
            return;
        }
        CompoundTag compoundTag2 = Realm.child(this.root, "lots");
        CompoundTag compoundTag3 = Realm.child(this.root, "payout");
        if (string.equals("zmget") && Realm.get(compoundTag3, string3) > 0) {
            n = Realm.get(compoundTag3, string3);
            compoundTag3.m_128473_(string3);
            Realm.credit(serverPlayer, n);
            this.m_77762_();
            Realm.log(serverPlayer, "Nh\u1eadn ti\u1ec1n k\u00fd g\u1eedi +" + n + " xu");
        }
        if (string.matches("zmpost([0-3]|p[1-9][0-9]{2,5})")) {
            n = Catalog.ask(PRICE, string.charAt(6) - 48, string);
            Object object = serverPlayer.m_21205_();
            if (!Realm.stock((ItemStack)object) || compoundTag2.m_128441_(string3) || compoundTag2.m_128431_().size() >= 12 || Realm.get(compoundTag3, string3) > 0) {
                Realm.msg(serverPlayer, "C\u1ea7n \u0111\u1ed3 th\u00e1p ch\u01b0a kh\u00f3a, gian tr\u1ed1ng v\u00e0 \u0111\u00e3 nh\u1eadn ti\u1ec1n.");
            } else {
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "K\u00fd g\u1eedi " + object.m_41786_().getString() + " \u2022 nh\u1eadn " + n * 95 / 100 + " xu", true);
                    return;
                }
                string22 = Realm.child(compoundTag2, string3);
                Realm.put((CompoundTag)string22, "seller", Realm.name(serverPlayer));
                Realm.put((CompoundTag)string22, "price", n);
                Realm.put((CompoundTag)string22, "code", UUID.randomUUID().toString().replace("-", ""));
                string22.m_128365_("item", (Tag)object.m_41739_(new CompoundTag()));
                serverPlayer.m_21008_(InteractionHand.MAIN_HAND, ItemStack.f_41583_);
                Exchange.closeShop(serverPlayer);
                this.m_77762_();
                Realm.log(serverPlayer, "\u0110\u00e3 k\u00fd g\u1eedi \u2022 " + n + " xu");
            }
        }
        if (string.matches("zmdeal[0-9a-f]{32}")) {
            n = 0;
            for (String string22 : new HashSet(compoundTag2.m_128431_())) {
                compoundTag = compoundTag2.m_128469_(string22);
                if (!string.equals("zmdeal" + Realm.str(compoundTag, "code"))) continue;
                n = 1;
                int n3 = Realm.get(compoundTag, "price");
                int n4 = Realm.slot(serverPlayer);
                boolean bl2 = string3.equals(string22);
                ItemStack itemStack = ItemStack.m_41712_((CompoundTag)compoundTag.m_128469_("item"));
                if (n4 < 0 || !Realm.stock(itemStack) || n3 < 1) {
                    Realm.msg(serverPlayer, "T\u00fai \u0111\u1ea7y ho\u1eb7c m\u00f3n ch\u01b0a s\u1eb5n s\u00e0ng.");
                    break;
                }
                if (!bl) {
                    Realm.msg(serverPlayer, "\u00a7b" + itemStack.m_41786_().getString() + " \u2022 B\u1eadc " + Dawn.tier(itemStack) + " +" + Economy.plus(itemStack));
                    Realm.msg(serverPlayer, Dawn.stats(itemStack));
                    Realm.confirm(serverPlayer, string, (String)(bl2 ? "Thu h\u1ed3i gian c\u1ee7a m\u00ecnh?" : "Mua t\u1eeb " + Realm.str(compoundTag, "seller") + " \u2022 " + n3 + " xu"), false);
                    return;
                }
                if (!bl2 && !Realm.spend(serverPlayer, n3)) {
                    Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u1ee7 xu.");
                    break;
                }
                compoundTag2.m_128473_(string22);
                if (!bl2) {
                    Realm.put(compoundTag3, string22, Realm.get(compoundTag3, string22) + n3 * 95 / 100);
                }
                Realm.deliver(serverPlayer, n4, itemStack);
                this.m_77762_();
                Realm.log(serverPlayer, (String)(bl2 ? "Thu h\u1ed3i m\u00f3n k\u00fd g\u1eedi" : "Mua k\u00fd g\u1eedi \u2212" + n3 + " xu"));
                break;
            }
            if (n == 0) {
                Realm.msg(serverPlayer, "Gian \u0111\u00e3 \u0111\u01b0\u1ee3c x\u1eed l\u00fd, kh\u00f4ng tr\u1eeb xu.");
            }
        }
        Realm.msg(serverPlayer, "\u00a76K\u00fd g\u1eedi \u2022 " + compoundTag2.m_128431_().size() + "/12 \u2022 Ph\u00ed 5% \u2022 " + String.valueOf(journey.coin()) + " xu");
        Realm.msg(serverPlayer, "M\u1ed7i ng\u01b0\u1eddi 1 m\u00f3n. C\u1ea5t trong ch\u1ee3 k\u1ec3 c\u1ea3 khi tho\u00e1t game.");
        if (Realm.get(compoundTag3, string3) > 0) {
            Isekai.btn(serverPlayer, "Nh\u1eadn " + Realm.get(compoundTag3, string3) + " xu", "zmget");
        } else if (!compoundTag2.m_128441_(string3)) {
            for (n = 0; n < 4; ++n) {
                Isekai.btn(serverPlayer, "Rao " + PRICE[n], "zmpost" + n);
            }
        }
        for (Object object : new TreeSet(compoundTag2.m_128431_())) {
            string22 = compoundTag2.m_128469_((String)object);
            compoundTag = ItemStack.m_41712_((CompoundTag)string22.m_128469_("item"));
            Isekai.btn(serverPlayer, (((String)object).equals(string3) ? "Thu h\u1ed3i \u2022 " : "") + compoundTag.m_41786_().getString() + " \u2022 " + Realm.get((CompoundTag)string22, "price") + " xu", "zmdeal" + Realm.str((CompoundTag)string22, "code"));
        }
        Isekai.btn(serverPlayer, "L\u00e0m m\u1edbi", "zm", "Ng\u00e2n h\u00e0ng", "zbank");
        Realm.nav(serverPlayer);
    }

    record Ask(String key, long end, ItemStack stack, int day) {
    }
}


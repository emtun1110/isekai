/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.Isekai;
import vn.isekai.Menagerie;
import vn.isekai.Myth;
import vn.isekai.Nova;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Saga;

final class Frontier10 {
    static final String WORLD = "isekai:tamthanh";
    static final String[] HOST = new String[]{"M\u1ed9c", "Lam", "H\u1ea1"};
    static final String[] LINES = new String[]{"Gi\u00f3 n\u00fai \u0111\u01b0a tin t\u1eeb b\u1ebfn. Th\u1eed t\u00ecm ng\u00f4i \u0111\u00e8n \u1edf ph\u00eda nam.", "\u0110o\u00e0n l\u1eef h\u00e0nh \u0111i d\u1ecdc \u0111\u01b0\u1eddng l\u1edbn. H\u00e3y nh\u00ecn v\u1ec1 ph\u00eda T\u00e2y.", "C\u00e1t \u0111\u1ecf v\u00f9i ng\u1ecdn th\u00e1p. Th\u1ee3 r\u00e8n \u0111ang ch\u1edd m\u1ed9t chuy\u1ebfn h\u00e0ng."};
    static final int MAX_STAFF = 3;
    static final Map<ServerPlayer, Ask> offers = new WeakHashMap<ServerPlayer, Ask>();

    Frontier10() {
    }

    static boolean here(ServerPlayer serverPlayer) {
        return WORLD.equals(Isekai.dim(serverPlayer.m_284548_()));
    }

    static boolean ground(ServerPlayer serverPlayer) {
        return Frontier10.here(serverPlayer) && serverPlayer.m_20186_() >= 63.0 && serverPlayer.m_20186_() <= 69.0;
    }

    static int city(ServerPlayer serverPlayer) {
        return Frontier10.ground(serverPlayer) ? Myth.city(serverPlayer.m_20185_(), serverPlayer.m_20189_()) : -1;
    }

    static int[] landing(int n, int n2, int n3, Safe safe) {
        for (int i = 0; i <= 4; ++i) {
            for (int n4 : new int[]{0, 1, -1, 2, -2}) {
                for (int j = -i; j <= i; ++j) {
                    for (int k = -i; k <= i; ++k) {
                        if (Math.max(Math.abs(j), Math.abs(k)) != i || n2 + n4 < -63 || n2 + n4 > 318 || !safe.test(n + j, n2 + n4, n3 + k)) continue;
                        return new int[]{n + j, n2 + n4, n3 + k};
                    }
                }
            }
        }
        return null;
    }

    static void back(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        String[] stringArray = Realm.str(compoundTag, "origin").split(" ");
        if (stringArray.length != 3) {
            Realm.msg(serverPlayer, "Thi\u1ebfu \u0111i\u1ec3m v\u1ec1. Nh\u1edd ch\u1ee7 m\u00e1y h\u1ed7 tr\u1ee3.");
            return;
        }
        try {
            double d = Double.parseDouble(stringArray[0]);
            double d2 = Double.parseDouble(stringArray[1]);
            double d3 = Double.parseDouble(stringArray[2]);
            if (!(Math.abs(d) < 3.0E7 && Math.abs(d3) < 3.0E7 && d2 >= -64.0 && d2 < 320.0)) {
                throw new NumberFormatException();
            }
            ServerLevel serverLevel = serverPlayer.m_20194_().m_129783_();
            int[] nArray = Frontier10.landing((int)Math.floor(d), (int)Math.floor(d2), (int)Math.floor(d3), (n, n2, n3) -> Retreat.safe(serverLevel, n, n2, n3));
            if (nArray == null) {
                Realm.msg(serverPlayer, "\u0110i\u1ec3m v\u1ec1 b\u1ecb ch\u1eafn. B\u1ea1n v\u1eabn \u1edf Tam Th\u00e0nh. H\u00e3y nh\u1edd d\u1ecdn ch\u1ed7 c\u0169.");
                return;
            }
            d = (double)nArray[0] + 0.5;
            d2 = nArray[1];
            d3 = (double)nArray[2] + 0.5;
            Isekai.cmd(serverPlayer, "ride @s dismount");
            if (Isekai.cmd(serverPlayer, "execute in minecraft:overworld run tp @s " + d + " " + d2 + " " + d3) <= 0) {
                Realm.msg(serverPlayer, "Ch\u01b0a th\u1ec3 tr\u1edf v\u1ec1. Ki\u1ec3m tra \u0111i\u1ec3m v\u1ec1.");
            }
        }
        catch (NumberFormatException numberFormatException) {
            Realm.msg(serverPlayer, "T\u1ecda \u0111\u1ed9 tr\u1edf v\u1ec1 kh\u00f4ng h\u1ee3p l\u1ec7. B\u00e1o qu\u1ea3n tr\u1ecb vi\u00ean.");
        }
    }

    static void enter(ServerPlayer serverPlayer) {
        if (!Isekai.dim(serverPlayer.m_284548_()).equals("minecraft:overworld") || !Isekai.ready(serverPlayer)) {
            Realm.msg(serverPlayer, "\u0110\u1ee9ng an to\u00e0n trong th\u1ebf gi\u1edbi ch\u00ednh r\u1ed3i th\u1eed l\u1ea1i.");
            return;
        }
        Realm.put(Saga.bag(serverPlayer), "origin", serverPlayer.m_20185_() + " " + serverPlayer.m_20186_() + " " + serverPlayer.m_20189_());
        if (Isekai.cmd(serverPlayer, "execute in isekai:tamthanh run tp @s 0.5 65 0.5") <= 0) {
            Realm.msg(serverPlayer, "Kh\u00f4ng t\u00ecm th\u1ea5y Tam Th\u00e0nh. Ki\u1ec3m tra mod tr\u00ean m\u00e1y ch\u1ee7.");
            return;
        }
        Realm.msg(serverPlayer, "\u00a7b\u0110\u00e3 \u0111\u1ebfn Ng\u1ecdc C\u1ea3ng. \u0110i d\u1ecdc tr\u1ee5c X t\u1edbi -64 ho\u1eb7c 64. M\u1edf Tam th\u00e0nh \u0111\u1ec3 tr\u1edf v\u1ec1.");
    }

    static void stock(CompoundTag compoundTag, int n) {
        int n2 = Realm.get(compoundTag, "day");
        if (n2 == 0) {
            Realm.put(compoundTag, "day", n);
            Realm.put(compoundTag, "stock", Math.max(2, Realm.get(compoundTag, "stock")));
            Realm.put(compoundTag, "house", 1);
        } else if (n > n2) {
            Realm.put(compoundTag, "stock", Myth.production(n - n2, Realm.get(compoundTag, "staff"), Realm.get(compoundTag, "house"), Realm.get(compoundTag, "stock")));
            Realm.put(compoundTag, "day", n);
        }
    }

    static int market(CompoundTag compoundTag, int n, int n2) {
        if (Realm.get(compoundTag, "day") < n) {
            Realm.put(compoundTag, "day", n);
            for (int i = 0; i < 3; ++i) {
                Realm.put(compoundTag, "s" + i, 0);
            }
        }
        return Myth.price(n, n2, Realm.get(compoundTag, "s" + n2));
    }

    static String gid(ServerPlayer serverPlayer) {
        return Realm.of(serverPlayer).group(serverPlayer);
    }

    static int cost(String string, int n, int n2) {
        return switch (string) {
            case "tenhire" -> (n2 + 1) * 75;
            case "tenup" -> n * 120;
            default -> 0;
        };
    }

    static void menu(ServerPlayer serverPlayer, String string) {
        int n = Cycle.day();
        int n2 = Cycle.week(n);
        int n3 = Frontier10.city(serverPlayer);
        int n4 = Math.floorMod(n, 4);
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag2 = Realm.child(realm.root, "myth10");
        Frontier10.stock(compoundTag, n);
        int n5 = Math.min(3, Realm.get(compoundTag, "staff"));
        int n6 = Math.min(3, Realm.get(compoundTag, "house"));
        Ask ask = offers.remove(serverPlayer);
        boolean bl = false;
        if (string.startsWith("tenok")) {
            if (ask == null || System.nanoTime() > ask.expiry || !string.equals(ask.button()) || ask.target >= 0 && ask.target != n3 || ask.day != n || !ask.guild.equals(Frontier10.gid(serverPlayer)) || ask.cost != Frontier10.cost(ask.action, n6, n5)) {
                Realm.msg(serverPlayer, "X\u00e1c nh\u1eadn \u0111\u00e3 h\u1ebft h\u1ea1n. M\u1edf l\u1ea1i m\u1ee5c n\u00e0y.");
                Saga.nav(serverPlayer);
                return;
            }
            string = ask.action;
            bl = true;
        }
        if (!bl && Set.of("tenhire", "tenup", "tenfort", "tenclaim", "tenenter", "tensiege").contains(string)) {
            int n7;
            int n8 = n7 = string.equals("tenclaim") ? n3 : -1;
            if (string.equals("tenclaim") && n7 < 0) {
                Realm.msg(serverPlayer, "\u0110\u1ebfn trung t\u00e2m th\u00e0nh mu\u1ed1n tranh c\u1edd r\u1ed3i m\u1edf l\u1ea1i.");
                Saga.nav(serverPlayer);
                return;
            }
            int n9 = Frontier10.cost(string, n6, n5);
            Realm.msg(serverPlayer, (String)(switch (string) {
                case "tenfort" -> "D\u00f9ng 3 c\u00f4ng hu\u00e2n chung \u0111\u1ec3 n\u00e2ng th\u00e0nh?";
                case "tenclaim" -> "D\u00f9ng 2 c\u00f4ng hu\u00e2n tranh c\u1edd t\u1ea1i " + Myth.TOWN[n7] + "? H\u00e3y \u1edf l\u1ea1i th\u00e0nh \u0111\u1ec3 x\u00e1c nh\u1eadn.";
                case "tenenter" -> "\u0110\u1ebfn Tam Th\u00e0nh? \u0110\u00e1nh d\u1ea5u v\u1ecb tr\u00ed n\u00e0y \u0111\u1ec3 quay v\u1ec1.";
                case "tensiege" -> "M\u1edf \u0111\u1ee3t qu\u00e1i tr\u00ean \u0111\u1ea5u tr\u01b0\u1eddng ph\u00eda nam? H\u00e3y chu\u1ea9n b\u1ecb.";
                default -> "Chi " + n9 + " xu t\u1eeb v\u00ed? V\u00ed hi\u1ec7n c\u00f3 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu.";
            }));
            Object object = new Ask(string, n9, Frontier10.gid(serverPlayer), n, System.nanoTime() + 30000000000L, n7);
            offers.put(serverPlayer, (Ask)object);
            Isekai.btn(serverPlayer, "\u0110\u1ed3ng \u00fd trong 30 gi\u00e2y", ((Ask)object).button(), "H\u1ee7y", "ten");
            return;
        }
        switch (string) {
            case "tenenter": {
                Frontier10.enter(serverPlayer);
                string = "tenworld";
                n3 = Frontier10.city(serverPlayer);
                break;
            }
            case "tenmount": {
                int n10 = Myth.tier(Realm.get(compoundTag, "bond" + Eternal.pet(serverPlayer)));
                if (n3 < 0 || n10 < 2) {
                    Realm.msg(serverPlayer, "\u0110\u1ebfn m\u1ed9t th\u00e0nh v\u00e0 \u0111\u1ea1t b\u1eadc th\u00fa 2.");
                } else {
                    Menagerie.mount(serverPlayer, n10);
                }
                string = "tenworld";
                break;
            }
            case "tentalk": {
                if (n3 < 0) {
                    Realm.msg(serverPlayer, "\u0110\u1ebfn khu trung t\u00e2m m\u1ed9t th\u00e0nh.");
                } else {
                    Realm.msg(serverPlayer, "\u00a7b" + HOST[n3] + " \u2022 " + LINES[n3]);
                    Realm.put(compoundTag, "visit", Realm.get(compoundTag, "visit") | 1 << n3);
                    if (Realm.get(compoundTag, "meet" + n3) < n) {
                        Realm.put(compoundTag, "meet" + n3, n);
                        Saga.inc(compoundTag, "rep" + n3, 1);
                        Saga.inc(compoundTag, "supplies", 1);
                    }
                }
                string = "tenworld";
                break;
            }
            case "tenruin": {
                if (Frontier10.ground(serverPlayer) && Math.hypot(serverPlayer.m_20185_(), serverPlayer.m_20189_() - 40.0) < 5.0) {
                    Realm.msg(serverPlayer, "\u00a76Th\u01b0 c\u1ed5 \u2022 Ba ng\u01b0\u1eddi g\u00e1c t\u1eebng l\u00e0 m\u1ed9t \u0111o\u00e0n l\u1eef kh\u00e1ch. H\u1ecd chia \u0111\u00e8n \u0111\u1ec3 kh\u00f4ng th\u00e0nh n\u00e0o l\u1ea1c trong \u0111\u00eam.");
                    if (Realm.get(compoundTag, "ruin") == 0) {
                        Realm.put(compoundTag, "ruin", 1);
                        Dawn.give(serverPlayer, 8);
                    }
                } else {
                    Realm.msg(serverPlayer, "T\u00ecm th\u00e1p nh\u1ecf \u1edf X 0, Z 40 t\u1ea1i Tam Th\u00e0nh.");
                }
                string = "tenworld";
                break;
            }
            case "tenhire": 
            case "tenup": {
                boolean bl2 = string.equals("tenhire");
                if ((bl2 ? n5 : n6) >= 3) {
                    Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ea1t gi\u1edbi h\u1ea1n 3.");
                } else if (Realm.spend(serverPlayer, ask.cost)) {
                    Saga.inc(compoundTag, bl2 ? "staff" : "house", 1);
                } else {
                    Realm.msg(serverPlayer, "Kh\u00f4ng \u0111\u1ee7 xu.");
                }
                string = "tenhome";
                break;
            }
            case "tencraft": {
                if (Realm.get(compoundTag, "supplies") >= 3 && Realm.get(compoundTag, "stock") < 30) {
                    Saga.inc(compoundTag, "supplies", -3);
                    Saga.inc(compoundTag, "stock", 1);
                } else {
                    Realm.msg(serverPlayer, "C\u1ea7n 3 v\u1eadt t\u01b0 v\u00e0 ch\u1ed7 tr\u1ed1ng trong kho.");
                }
                string = "tenhome";
                break;
            }
            case "tenload": {
                if (n3 >= 0 && Realm.get(compoundTag, "stock") > 0 && Realm.get(compoundTag, "cargo") == 0) {
                    int n11 = (n3 + 1 + Math.floorMod(n, 2)) % 3;
                    Realm.put(compoundTag, "cargo", n11 + 1);
                    Realm.put(compoundTag, "originCity", n3);
                    Saga.inc(compoundTag, "stock", -1);
                } else {
                    Realm.msg(serverPlayer, "\u0110\u1ebfn trung t\u00e2m th\u00e0nh, c\u1ea7n 1 ki\u1ec7n v\u00e0 ch\u01b0a nh\u1eadn chuy\u1ebfn.");
                }
                string = "tenmarket";
                break;
            }
            case "tendrop": {
                if (n3 >= 0 && Realm.get(compoundTag, "cargo") == n3 + 1 && Realm.get(compoundTag, "originCity") != n3) {
                    int n12 = Frontier10.market(compoundTag2, n, n3) + (n4 == 3 ? 10 : 0) + Math.min(5, Realm.get(compoundTag, "rep" + n3) / 3);
                    Realm.put(compoundTag, "cargo", 0);
                    Saga.inc(compoundTag, "trade", 1);
                    Saga.inc(compoundTag, "rep" + n3, 2);
                    Saga.inc(compoundTag2, "s" + n3, 1);
                    realm.m_77762_();
                    Realm.credit(serverPlayer, n12);
                    Nova.trade(serverPlayer, n3);
                    Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 giao \u2022 +" + n12 + " xu, +2 danh v\u1ecdng");
                    Realm.log(serverPlayer, "Tam Th\u00e0nh +" + n12 + " xu");
                } else {
                    Realm.msg(serverPlayer, "Ki\u1ec3m tra \u0111\u00edch \u0111\u1ebfn c\u1ee7a ki\u1ec7n h\u00e0ng.");
                }
                string = "tenmarket";
                break;
            }
            case "tenfort": 
            case "tenclaim": {
                int n13;
                CompoundTag compoundTag3 = realm.clan(serverPlayer);
                boolean bl3 = string.equals("tenfort");
                int n14 = n13 = bl3 ? 3 : 2;
                if (!Frontier10.gid(serverPlayer).equals(Realm.uid(serverPlayer)) || Realm.get(compoundTag3, "hero10") < n13) {
                    Realm.msg(serverPlayer, "C\u1ea7n l\u00e0 tr\u01b0\u1edfng bang v\u00e0 c\u00f3 \u0111\u1ee7 c\u00f4ng hu\u00e2n.");
                } else if (bl3 && Realm.get(compoundTag3, "fort10") >= 3) {
                    Realm.msg(serverPlayer, "Th\u00e0nh tr\u00ec \u0111\u00e3 \u0111\u1ea1t b\u1eadc 3.");
                } else if (!bl3 && (n3 < 0 || Realm.get(compoundTag2, "flagWeek" + n3) == n2 && Realm.str(compoundTag2, "flag" + n3).equals(Frontier10.gid(serverPlayer)))) {
                    Realm.msg(serverPlayer, "\u0110\u1ebfn trung t\u00e2m th\u00e0nh ch\u01b0a gi\u1eef c\u1edd.");
                } else {
                    Saga.inc(compoundTag3, "hero10", -n13);
                    if (bl3) {
                        Saga.inc(compoundTag3, "fort10", 1);
                    } else {
                        Realm.put(compoundTag2, "flagWeek" + n3, n2);
                        Realm.put(compoundTag2, "flag" + n3, Frontier10.gid(serverPlayer));
                    }
                    realm.m_77762_();
                }
                string = "tenguild";
                break;
            }
            case "tenpay": {
                if (!Frontier10.gid(serverPlayer).isEmpty() && n3 >= 0 && Realm.get(compoundTag2, "flagWeek" + n3) == n2 && Frontier10.gid(serverPlayer).equals(Realm.str(compoundTag2, "flag" + n3)) && Realm.get(compoundTag, "pay" + n3) < n2) {
                    Realm.put(compoundTag, "pay" + n3, n2);
                    Dawn.give(serverPlayer, 3);
                    Realm.msg(serverPlayer, "Nh\u1eadn 3 m\u1ea3nh gi\u1eef c\u1edd.");
                } else {
                    Realm.msg(serverPlayer, "C\u1ea7n \u0111ang gi\u1eef c\u1edd v\u00e0 ch\u01b0a nh\u1eadn t\u1ea1i th\u00e0nh trong tu\u1ea7n.");
                }
                string = "tenguild";
                break;
            }
            case "tensiege": {
                if (!Frontier10.ground(serverPlayer) || Math.hypot(serverPlayer.m_20185_(), serverPlayer.m_20189_() - 24.0) > 8.0) {
                    Realm.msg(serverPlayer, "T\u1edbi \u0111\u1ea5u tr\u01b0\u1eddng X 0, Z 24.");
                } else if (Realm.get(compoundTag2, "siege") >= n) {
                    Realm.msg(serverPlayer, "\u0110\u00e3 m\u1edf \u0111\u1ee3t h\u00f4m nay.");
                } else if (Isekai.cmd(serverPlayer, "execute if block 0 61 24 minecraft:bedrock unless entity @e[tag=myth_raid,distance=..60] run function isekai:myth/raid" + n4) > 0) {
                    Realm.put(compoundTag2, "siege", n);
                    realm.m_77762_();
                    Realm.put(compoundTag, "challenge", n);
                    Realm.msg(serverPlayer, "H\u1ea1 c\u1ea3 \u0111\u1ee3t r\u1ed3i quay l\u1ea1i \u0111\u00e2y nh\u1eadn th\u01b0\u1edfng.");
                } else {
                    Realm.msg(serverPlayer, "\u0110\u1ee3i \u0111\u1ea5u tr\u01b0\u1eddng s\u1eb5n s\u00e0ng v\u00e0 d\u1ecdn \u0111\u1ee3t c\u0169.");
                }
                string = "tenevent";
                break;
            }
            case "tenreward": {
                if (Frontier10.ground(serverPlayer) && Math.hypot(serverPlayer.m_20185_(), serverPlayer.m_20189_() - 24.0) <= 8.0 && Realm.get(compoundTag, "challenge") == n && Realm.get(compoundTag, "reward") < n && Isekai.cmd(serverPlayer, "execute unless entity @e[tag=myth_raid] run particle minecraft:happy_villager ~ ~1 ~ 1 1 1 0 15") > 0) {
                    Realm.put(compoundTag, "reward", n);
                    Nova.raid(serverPlayer);
                    Dawn.give(serverPlayer, 6);
                    Realm.msg(serverPlayer, "+6 m\u1ea3nh b\u1ea3o v\u1ec7 th\u00e0nh.");
                } else {
                    Realm.msg(serverPlayer, "Ch\u1ec9 ng\u01b0\u1eddi m\u1edf \u0111\u1ee3t h\u00f4m nay nh\u1eadn t\u1ea1i \u0111\u1ea5u tr\u01b0\u1eddng khi \u0111\u00e3 d\u1ecdn qu\u00e1i.");
                }
                string = "tenevent";
            }
        }
        switch (string) {
            case "tenworld": {
                if (!Frontier10.here(serverPlayer)) {
                    Realm.msg(serverPlayer, "\u00a7bTam Th\u00e0nh \u2022 M\u1ed9t c\u00f5i ri\u00eang. \u0110i t\u1eeb th\u1ebf gi\u1edbi ch\u00ednh.");
                    Isekai.btn(serverPlayer, "\u0110\u1ebfn Ng\u1ecdc C\u1ea3ng", "tenenter");
                } else {
                    Realm.msg(serverPlayer, "\u00a7b" + (n3 < 0 ? "\u0110\u01b0\u1eddng li\u00ean th\u00e0nh" : Myth.TOWN[n3]) + " \u2022 X -64 / 0 / 64, Z 0");
                    Realm.msg(serverPlayer, "Danh v\u1ecdng \u2022 " + Realm.get(compoundTag, "rep0") + " / " + Realm.get(compoundTag, "rep1") + " / " + Realm.get(compoundTag, "rep2"));
                    Isekai.btn(serverPlayer, "Tr\u00f2 chuy\u1ec7n", "tentalk", "Di t\u00edch", "tenruin", "Th\u00fa c\u01b0\u1ee1i", "tenmount", "V\u1ec1 nh\u00e0", "tenback");
                }
                Isekai.btn(serverPlayer, "\u0110i\u1ec1n trang", "tencourt", "V\u1eadn chuy\u1ec3n", "tenmarket", "S\u1ef1 ki\u1ec7n", "tenevent", "Bang h\u1ed9i", "tenguild");
                break;
            }
            case "tenhome": {
                Realm.msg(serverPlayer, "\u00a7bX\u01b0\u1edfng b\u1eadc " + Realm.get(compoundTag, "house") + "/3 \u2022 " + Realm.get(compoundTag, "staff") + "/3 th\u1ee3 \u2022 " + Realm.get(compoundTag, "stock") + "/30 ki\u1ec7n");
                Realm.msg(serverPlayer, "M\u1ed7i ng\u00e0y m\u1ed7i th\u1ee3 l\u00e0m s\u1ed1 ki\u1ec7n b\u1eb1ng b\u1eadc x\u01b0\u1edfng. T\u00edch t\u1ed1i \u0111a 3 ng\u00e0y.");
                Realm.msg(serverPlayer, "V\u1eadt t\u01b0 " + Realm.get(compoundTag, "supplies") + " \u2022 Thu \u0111\u00e0o, c\u00e2u, b\u00e1n, giao \u0111\u01a1n, g\u1eb7p ng\u01b0\u1eddi gi\u1eef th\u00e0nh.");
                Isekai.btn(serverPlayer, "Thu\u00ea th\u1ee3", "tenhire", "N\u00e2ng x\u01b0\u1edfng", "tenup", "\u0110\u00f3ng 1 ki\u1ec7n / 3 v\u1eadt t\u01b0", "tencraft", "Ch\u1edf h\u00e0ng", "tenmarket", "\u0110i\u1ec1n trang", "tencourt");
                break;
            }
            case "tenmarket": {
                Realm.msg(serverPlayer, "\u00a7bKho " + Realm.get(compoundTag, "stock") + " \u2022 " + (String)(Realm.get(compoundTag, "cargo") > 0 ? "Giao t\u1ea1i " + Myth.TOWN[Math.min(2, Realm.get(compoundTag, "cargo") - 1)] : "Ch\u01b0a nh\u1eadn chuy\u1ebfn"));
                for (int i = 0; i < 3; ++i) {
                    Realm.msg(serverPlayer, Myth.TOWN[i] + " \u2022 X " + (i - 1) * 64 + " \u2022 " + (Frontier10.market(compoundTag2, n, i) + (n4 == 3 ? 10 : 0) + Math.min(5, Realm.get(compoundTag, "rep" + i) / 3)) + " xu");
                }
                Realm.msg(serverPlayer, "Gi\u00e1 gi\u1ea3m khi nhi\u1ec1u ng\u01b0\u1eddi giao. Gi\u00e1 cu\u1ed1i t\u00ednh khi t\u1edbi n\u01a1i.");
                Isekai.btn(serverPlayer, "X\u1ebfp 1 ki\u1ec7n", "tenload", "Giao h\u00e0ng", "tendrop", "X\u01b0\u1edfng", "tenhome", "Tam Th\u00e0nh", "tenworld");
                break;
            }
            case "tenguild": {
                CompoundTag compoundTag4 = realm.clan(serverPlayer);
                Realm.msg(serverPlayer, "\u00a7bTh\u00e0nh tr\u00ec " + Realm.get(compoundTag4, "fort10") + "/3 \u2022 " + Realm.get(compoundTag4, "hero10") + " c\u00f4ng hu\u00e2n");
                Realm.msg(serverPlayer, "Th\u1eafng boss m\u1edbi v\u1edbi \u00edt nh\u1ea5t hai ng\u01b0\u1eddi v\u1ec1 \u0111\u00edch. M\u1ed7i th\u00e0nh vi\u00ean nh\u1eadn c\u00f4ng cho bang.");
                Realm.msg(serverPlayer, "Vi\u1ec5n chinh tu\u1ea7n " + (Realm.get(compoundTag, "raidWeek") == n2 ? Realm.get(compoundTag, "raidPts") : 0) + "/3 \u2022 Kh\u1edfi h\u00e0nh c\u00f9ng ng\u01b0\u1eddi trong bang, l\u00e0m m\u1ee5c ti\u00eau ph\u1ee5 v\u00e0 th\u1eafng boss nh\u00f3m.");
                Realm.msg(serverPlayer, "Tr\u01b0\u1edfng bang n\u00e2ng th\u00e0nh ho\u1eb7c t\u1edbi trung t\u00e2m tranh c\u1edd tu\u1ea7n.");
                if (n3 >= 0) {
                    Realm.msg(serverPlayer, Realm.get(compoundTag2, "flagWeek" + n3) != n2 ? "Ch\u01b0a c\u00f3 c\u1edd" : (Frontier10.gid(serverPlayer).equals(Realm.str(compoundTag2, "flag" + n3)) ? "Bang b\u1ea1n \u0111ang gi\u1eef c\u1edd" : "Bang kh\u00e1c \u0111ang gi\u1eef c\u1edd"));
                }
                Isekai.btn(serverPlayer, "N\u00e2ng th\u00e0nh", "tenfort", "Tranh c\u1edd", "tenclaim", "Nh\u1eadn m\u1ed1c c\u1edd", "tenpay", "Bang h\u1ed9i", "zhome");
                break;
            }
            case "tenevent": {
                Realm.msg(serverPlayer, "\u00a76" + Myth.EVENT[n4] + " \u2022 \u0111\u1ed5i ng\u00e0y theo gi\u1edd Vi\u1ec7t Nam.");
                Realm.msg(serverPlayer, "Boss th\u00e1p m\u1edbi \u0111\u1ea7u ng\u00e0y +" + (n4 + 1) + " m\u1ea3nh. \u0110\u00eam h\u1ed9i +10 xu m\u1ed7i chuy\u1ebfn.");
                Realm.msg(serverPlayer, "\u0110\u1ea5u tr\u01b0\u1eddng Tam Th\u00e0nh X 0, Z 24. M\u1ed9t \u0111\u1ee3t chung m\u1ed7i ng\u00e0y. \u0110\u1ebfn g\u1ea7n \u0111\u1ec3 m\u1edf.");
                Isekai.btn(serverPlayer, "M\u1edf \u0111\u1ee3t", "tensiege", "Nh\u1eadn th\u01b0\u1edfng", "tenreward", "Tam Th\u00e0nh", "tenworld");
                break;
            }
            default: {
                Saga.main(serverPlayer);
                return;
            }
        }
        Saga.nav(serverPlayer);
    }

    static interface Safe {
        public boolean test(int var1, int var2, int var3);
    }

    record Ask(String action, int cost, String guild, int day, long expiry, int target) {
        String button() {
            return "tenok" + this.action + (this.target >= 0 ? Integer.toString(this.target) : "");
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Archipelago;
import vn.isekai.Chimes;
import vn.isekai.CloudDay;
import vn.isekai.Coast;
import vn.isekai.Cycle;
import vn.isekai.Isekai;
import vn.isekai.MoonBuild;
import vn.isekai.MoonFair;
import vn.isekai.Port;
import vn.isekai.Quay110;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Saga;

final class HarborFix {
    static final Map<ServerPlayer, Quote> pending;
    static final Map<ServerLevel, long[]> locks;
    static final Map<ServerLevel, BitSet> checked;
    static final List<Tile> tiles;

    HarborFix() {
    }

    static boolean menu(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        Quote quote = pending.remove(serverPlayer);
        if (!(string.equals("mdpshop") || string.equals("mdptrade") || string.startsWith("mdpok") || string.equals("mdplight") || string.equals("mdpcancel"))) {
            return Port.menu(serverPlayer, string, compoundTag);
        }
        if (!CloudDay.active(serverPlayer)) {
            return true;
        }
        long l = MoonFair.time(serverPlayer);
        int n = Realm.get(compoundTag, "coin");
        int n2 = Cycle.day();
        Object object = "Ch\u1ecdn \u0111\u1ed5i c\u00e1nh ho\u1eb7c m\u1edf h\u1ed9i.";
        if (string.equals("mdptrade")) {
            if (n >= 5) {
                String string2 = "mdpok" + UUID.randomUUID().toString().replace("-", "");
                pending.put(serverPlayer, new Quote(string2, n2, l, n));
                Realm.msg(serverPlayer, "V\u00ed T\u00e2n C\u1ea3ng \u2022 " + n + " xu \u2022 Sau \u0111\u1ed5i c\u00f2n " + (n - 5) + " xu");
                Realm.msg(serverPlayer, "\u0110\u1ed5i 5 xu l\u1ea5y 1 c\u00e1nh \u0111\u00e0o? Hi\u1ec7u l\u1ef1c 30 gi\u00e2y \u1edf 20 TPS.");
                Isekai.btn(serverPlayer, "H\u1ee7y", "mdpcancel", "V\u1ec1 T\u00e2n C\u1ea3ng", "mdport", "X\u00e1c nh\u1eadn \u0111\u1ed5i", string2);
                return true;
            }
            object = "Ch\u01b0a \u0111\u1ee7 5 xu.";
        } else if (string.startsWith("mdpok")) {
            if (quote != null && quote.id.equals(string) && quote.day == n2 && l - quote.start >= 6L && l - quote.start <= 600L && n == quote.coins && n >= 5) {
                Saga.inc(compoundTag, "coin", -5);
                Saga.inc(compoundTag, "petal", 1);
                object = "\u0110\u00e3 tr\u1eeb 5 xu v\u00e0 nh\u1eadn 1 c\u00e1nh \u0111\u00e0o.";
            } else {
                object = "Phi\u1ebfu kh\u00f4ng c\u00f2n h\u1ee3p l\u1ec7. Ch\u01b0a tr\u1eeb xu.";
            }
        } else if (string.equals("mdpcancel")) {
            object = "\u0110\u00e3 h\u1ee7y \u2022 Kh\u00f4ng tr\u1eeb xu.";
        } else if (string.equals("mdplight")) {
            CompoundTag compoundTag2 = Quay110.world(serverPlayer);
            int n3 = Quay110.total(compoundTag2);
            if (n3 != 8) {
                object = "L\u00e0ng \u0111\u1ea1t " + n3 + "/8 m\u1ed1c. C\u1ea7n x\u00e2y \u0111\u1ee7 8.";
            } else if (!MoonFair.close(serverPlayer, 0, 86, 12.0)) {
                object = "\u0110\u1ebfn Qu\u1ea3ng tr\u01b0\u1eddng \u2022 X 0 Z 86.";
            } else if (compoundTag2.m_128454_("lights") > l) {
                object = "H\u1ed9i \u0111\u00e8n \u0111ang di\u1ec5n ra.";
            } else {
                compoundTag2.m_128356_("lights", l + 1200L);
                Realm.of(serverPlayer).m_77762_();
                object = "\u0110\u00e3 m\u1edf h\u1ed9i 60 gi\u00e2y t\u1ea1i qu\u1ea3ng tr\u01b0\u1eddng.";
            }
        }
        Realm.msg(serverPlayer, "V\u00ed T\u00e2n C\u1ea3ng \u2022 " + Realm.get(compoundTag, "coin") + " xu \u2022 " + Realm.get(compoundTag, "petal") + " c\u00e1nh \u0111\u00e0o");
        Realm.msg(serverPlayer, (String)object);
        Isekai.btn(serverPlayer, "\u0110\u1ed5i 5 xu l\u1ea5y 1 c\u00e1nh", "mdptrade", "Th\u1eafp \u0111\u00e8n l\u00e0ng", "mdplight", "T\u00e2n C\u1ea3ng", "mdport");
        return true;
    }

    static void plant(ServerPlayer serverPlayer, int n, boolean bl) {
        if (!bl || n < 0 || n >= Coast.farms.length) {
            if (!bl && n >= 0 && n < Coast.farms.length) {
                Port.plant(serverPlayer, n, false);
            }
            return;
        }
        long l = MoonFair.time(serverPlayer);
        long[] lArray = locks.computeIfAbsent(serverPlayer.m_284548_(), serverLevel -> new long[Coast.farms.length]);
        if (lArray[n] > l && lArray[n] - l <= 30L) {
            return;
        }
        int n2 = Realm.get(CloudDay.dataMD(serverPlayer), "skill2");
        Port.plant(serverPlayer, n, true);
        if (Realm.get(CloudDay.dataMD(serverPlayer), "skill2") > n2) {
            lArray[n] = l + 30L;
        }
    }

    static boolean pad(ServerPlayer serverPlayer, int n, int n2, int n3) {
        CloudDay.Game game = CloudDay.games.get(serverPlayer);
        return game != null && game.type == 3 && game.day == Cycle.day() && n2 == 285 && n >= 21 && n <= 29 && (n3 == 44 || n3 == 45) && Math.abs(n - (21 + 2 * game.state)) <= 1 && MoonFair.close(serverPlayer, n, n3, 5.0);
    }

    static boolean block(ServerPlayer serverPlayer, int n, int n2, int n3) {
        return CloudDay.block(serverPlayer, n, n2, n3) || HarborFix.pad(serverPlayer, n, n2, n3);
    }

    static void touch(ServerPlayer serverPlayer, int n, int n2, int n3) {
        if (HarborFix.pad(serverPlayer, n, n2, n3)) {
            CloudDay.touch(serverPlayer, 21 + 2 * CloudDay.games.get((Object)serverPlayer).state, 287, 46);
        } else {
            CloudDay.touch(serverPlayer, n, n2, n3);
        }
    }

    static void mark(ServerPlayer serverPlayer, int n, int n2, int n3) {
        CloudDay.glow(serverPlayer, n, n2, n3);
        if (n2 == 46 && n3 == 288 && n >= 21 && n <= 29) {
            CloudDay.glow(serverPlayer, n, 44, 286);
        }
    }

    static void plank(int n, int n2) {
        tiles.add(new Tile(n, 0, n2, "spruce_planks"));
    }

    static void rail(int n, int n2) {
        HarborFix.plank(n, n2);
        tiles.add(new Tile(n, 1, n2, "dark_oak_fence"));
    }

    static void plan(Archipelago archipelago) {
        for (Tile tile : tiles) {
            archipelago.blocks.putIfAbsent(new Archipelago.P(tile.x, tile.h, tile.z), tile.id);
        }
    }

    static boolean empty(ServerLevel serverLevel, int n, int n2, int n3) {
        return serverLevel.m_8055_(new BlockPos(n, n2, n3)).m_60795_();
    }

    static void add(ServerLevel serverLevel, int n, int n2, int n3, String string) {
        BlockPos blockPos = new BlockPos(n, n2, n3);
        if (serverLevel.m_6857_().m_61937_(blockPos) && serverLevel.m_8055_(blockPos).m_60795_()) {
            serverLevel.m_7731_(blockPos, MoonBuild.state(string), 2);
        }
    }

    static void maintain(ServerPlayer serverPlayer, long l) {
        if (l % 40L != 0L || !Retreat.here(serverPlayer)) {
            return;
        }
        ServerLevel serverLevel2 = serverPlayer.m_284548_();
        BitSet bitSet = checked.computeIfAbsent(serverLevel2, serverLevel -> new BitSet());
        for (int i = 0; i < 3; ++i) {
            int n;
            int n2;
            int n3;
            int n4 = i == 0 ? -5 : (n3 = i == 1 ? -44 : 12);
            int n5 = i == 0 ? 51 : (n2 = i == 1 ? 15 : 50);
            if (bitSet.get(i) || !MoonFair.close(serverPlayer, n3, n2, 24.0)) continue;
            if (!serverLevel2.m_46749_(new BlockPos(n3, 285, n2)) || !Chimes.match(serverPlayer, new BlockPos(n3, 285, n2), i == 0 ? "spruce_planks" : (i == 1 ? "grass_block" : "spruce_planks"))) {
                int n6;
                if (i == 0) continue;
                n = i == 1 ? -44 : 11;
                int n7 = n6 = i == 1 ? 14 : 50;
                if (!serverLevel2.m_46749_(new BlockPos(n, 285, n6)) || !serverLevel2.m_8055_(new BlockPos(n, 285, n6)).m_280296_()) continue;
            }
            n = 1;
            for (Tile tile : tiles) {
                if ((tile.x < -20 ? 1 : (tile.x < 0 ? 0 : 2)) != i) continue;
                if (!serverLevel2.m_46749_(new BlockPos(tile.x, 285, tile.z))) {
                    n = 0;
                    continue;
                }
                if (tile.h != 0 && !serverLevel2.m_8055_(new BlockPos(tile.x, 285, tile.z)).m_280296_()) continue;
                HarborFix.add(serverLevel2, tile.x, 285 + tile.h, tile.z, tile.id);
            }
            if (i == 0) {
                if (!Chimes.match(serverPlayer, new BlockPos(-5, 285, 49), "cherry_planks") && !Chimes.match(serverPlayer, new BlockPos(-5, 286, 49), "cherry_fence")) continue;
                for (Object object : (Object)new int[]{-6, -5, -4}) {
                    int n8;
                    if (!Chimes.match(serverPlayer, new BlockPos((int)object, 286, 49), "cherry_fence")) continue;
                    boolean bl = true;
                    for (int j = -2; j <= 2; ++j) {
                        for (n8 = 288; n8 <= 289; ++n8) {
                            bl &= HarborFix.empty(serverLevel2, (int)object, n8, 49 + j);
                        }
                    }
                    if (!bl) continue;
                    int[] nArray = new int[]{-1, 1};
                    n8 = nArray.length;
                    for (int j = 0; j < n8; ++j) {
                        int n9 = nArray[j];
                        if (object != -5 || n9 < 0) {
                            HarborFix.add(serverLevel2, (int)object, 286, 49 + n9 * 2, "cherry_slab");
                        }
                        HarborFix.add(serverLevel2, (int)object, 286, 49 + n9, "cherry_planks");
                    }
                    HarborFix.add(serverLevel2, (int)object, 287, 49, "cherry_slab");
                }
            }
            if (n == 0) continue;
            bitSet.set(i);
        }
    }

    static {
        int n;
        int n2;
        pending = new WeakHashMap<ServerPlayer, Quote>();
        locks = new WeakHashMap<ServerLevel, long[]>();
        checked = new WeakHashMap<ServerLevel, BitSet>();
        tiles = new ArrayList<Tile>();
        for (n2 = -6; n2 <= -5; ++n2) {
            HarborFix.plank(n2, 54);
        }
        for (n2 = 53; n2 <= 54; ++n2) {
            HarborFix.rail(-7, n2);
        }
        for (n2 = -46; n2 <= -41; ++n2) {
            for (n = 14; n <= 16; ++n) {
                if (n2 == -46 || n == 16) {
                    HarborFix.rail(n2, n);
                    continue;
                }
                HarborFix.plank(n2, n);
            }
        }
        HarborFix.rail(-46, 13);
        HarborFix.rail(-47, 13);
        HarborFix.rail(-48, 13);
        HarborFix.rail(-47, 14);
        for (n2 = 9; n2 <= 17; ++n2) {
            for (n = 46; n <= 51; ++n) {
                if (n == 51 && n2 >= 10 && n2 <= 16) {
                    HarborFix.rail(n2, n);
                    continue;
                }
                HarborFix.plank(n2, n);
            }
        }
        for (n2 = 5; n2 <= 10; ++n2) {
            for (n = 51; n <= 54; ++n) {
                if (n == 54 || n2 == 10 && n >= 52) {
                    HarborFix.rail(n2, n);
                    continue;
                }
                HarborFix.plank(n2, n);
            }
        }
        for (n2 = 1; n2 <= 6; ++n2) {
            HarborFix.rail(n2, 55);
        }
    }

    record Quote(String id, int day, long start, int coins) {
    }

    record Tile(int x, int h, int z, String id) {
    }
}


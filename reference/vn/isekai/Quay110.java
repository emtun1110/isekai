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

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Chimes;
import vn.isekai.Coast;
import vn.isekai.Isekai;
import vn.isekai.MoonBuild;
import vn.isekai.MoonFair;
import vn.isekai.Realm;
import vn.isekai.Saga;

final class Quay110 {
    static final String[] titles = new String[]{"B\u1ebfp M\u00e2y", "X\u01b0\u1edfng bu\u1ed3m", "Nh\u00e0 tr\u1ecd", "H\u1ea3i \u0111\u0103ng"};
    static final String[] bonus = new String[]{"Thu th\u00eam 1 n\u00f4ng s\u1ea3n", "M\u1ed7i m\u1ecf th\u00eam 1 nguy\u00ean li\u1ec7u", "\u0110\u01a1n h\u00e0ng th\u00eam 1 xu", "Th\u1ee7 th\u00e0nh th\u00eam 1 tim"};
    static final String[] costs = new String[]{"g\u1ed7", "qu\u1eb7ng", "n\u00f4ng s\u1ea3n"};
    static final int[][] fee = new int[][]{{2, 1, 2}, {3, 2, 1}, {2, 2, 3}, {3, 3, 2}};

    Quay110() {
    }

    static CompoundTag world(ServerPlayer serverPlayer) {
        return Realm.child(Realm.of((ServerPlayer)serverPlayer).root, "harbor110");
    }

    static int level(CompoundTag compoundTag, int n) {
        return Math.min(2, Realm.get(compoundTag, "stage" + n));
    }

    static int total(CompoundTag compoundTag) {
        int n = 0;
        for (int i = 0; i < 4; ++i) {
            n += Quay110.level(compoundTag, i);
        }
        return n;
    }

    static int open(CompoundTag compoundTag, int n) {
        return Quay110.level(compoundTag, n) == 2 ? 1 : 0;
    }

    static String wallet(CompoundTag compoundTag) {
        return "G\u1ed7 " + Realm.get(compoundTag, "res0") + " \u2022 Qu\u1eb7ng " + Realm.get(compoundTag, "res1") + " \u2022 N\u00f4ng s\u1ea3n " + Realm.get(compoundTag, "res2") + " \u2022 Xu " + Realm.get(compoundTag, "coin");
    }

    static void give(ServerPlayer serverPlayer, CompoundTag compoundTag, int n, int n2) {
        Object object;
        int n3;
        if (!MoonFair.close(serverPlayer, 0, 86, 23.0)) {
            Realm.msg(serverPlayer, "H\u00e3y \u0111\u1ebfn qu\u1ea3ng tr\u01b0\u1eddng \u0111\u1ec3 g\u00f3p v\u1eadt li\u1ec7u.");
            return;
        }
        CompoundTag compoundTag2 = Quay110.world(serverPlayer);
        int n4 = Quay110.level(compoundTag2, n);
        if (n4 >= 2 || n4 != n2) {
            return;
        }
        int[] nArray = new int[3];
        boolean bl = true;
        for (n3 = 0; n3 < 3; ++n3) {
            object = "bank" + n + n3;
            int n5 = fee[n][n3] + n4 - Realm.get(compoundTag2, (String)object);
            nArray[n3] = Math.min(1, Math.min(n5, Realm.get(compoundTag, "res" + n3)));
            if (n5 <= nArray[n3]) continue;
            bl = false;
        }
        if (bl) {
            ServerLevel serverLevel = serverPlayer.m_284548_();
            object = new Plan(n, n4);
            for (Map.Entry<BlockPos, String> serverPlayer2 : ((Plan)object).m.entrySet()) {
                BlockPos blockPos = serverPlayer2.getKey();
                if (!serverLevel.m_46749_(blockPos) || !serverLevel.m_6857_().m_61937_(blockPos) || !serverLevel.m_8055_(blockPos).m_60795_() && !Chimes.match(serverPlayer, blockPos, serverPlayer2.getValue())) {
                    Realm.msg(serverPlayer, "Khu \u0111\u1ea5t ch\u01b0a s\u1eb5n s\u00e0ng ho\u1eb7c c\u00f3 v\u1eadt c\u1ea3n. \u0110\u00e3 gi\u1eef l\u1ea1i v\u1eadt li\u1ec7u.");
                    return;
                }
                for (ServerPlayer serverPlayer3 : serverLevel.m_6907_()) {
                    if (serverPlayer3.m_146903_() != blockPos.m_123341_() || serverPlayer3.m_146907_() != blockPos.m_123343_() || Math.abs(serverPlayer3.m_146904_() - blockPos.m_123342_()) > 1) continue;
                    Realm.msg(serverPlayer, "C\u00f3 ng\u01b0\u1eddi \u0111\u1ee9ng \u1edf v\u1ecb tr\u00ed x\u00e2y. H\u00e3y ra ngo\u00e0i n\u1ec1n nh\u00e0 r\u1ed3i th\u1eed l\u1ea1i.");
                    return;
                }
            }
            for (Map.Entry<BlockPos, String> entry : ((Plan)object).m.entrySet()) {
                serverLevel.m_7731_(entry.getKey(), MoonBuild.state(entry.getValue()), 2);
            }
            Realm.put(compoundTag2, "stage" + n, n4 + 1);
            for (ServerPlayer serverPlayer4 : serverLevel.m_6907_()) {
                if (!MoonFair.here(serverPlayer4)) continue;
                Realm.msg(serverPlayer4, "\u00a76" + Realm.name(serverPlayer) + " c\u00f9ng l\u00e0ng ho\u00e0n t\u1ea5t " + titles[n] + " \u2022 " + (n4 == 0 ? "Khung nh\u00e0" : "M\u1edf c\u1eeda!"));
            }
            MoonFair.sound(serverPlayer, "entity.player.levelup", 1.0f);
        }
        n3 = 0;
        for (int i = 0; i < 3; ++i) {
            n3 += nArray[i];
            Saga.inc(compoundTag, "res" + i, -nArray[i]);
            String string = "bank" + n + i;
            Realm.put(compoundTag2, string, bl ? 0 : Realm.get(compoundTag2, string) + nArray[i]);
        }
        Saga.inc(compoundTag, "helpPort", n3);
        Saga.inc(compoundTag, "coin", n3);
        Realm.of(serverPlayer).m_77762_();
        Realm.msg(serverPlayer, (String)(n3 > 0 ? "G\u00f3p " + n3 + " v\u1eadt li\u1ec7u \u2022 +" + n3 + " xu" : "Ch\u01b0a c\u00f3 lo\u1ea1i l\u00e0ng \u0111ang c\u1ea7n."));
    }

    static void page(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        CompoundTag compoundTag2 = Quay110.world(serverPlayer);
        int n2 = Quay110.level(compoundTag2, n);
        Realm.msg(serverPlayer, titles[n] + " \u2022 " + n2 + "/2 \u2022 " + bonus[n]);
        Realm.msg(serverPlayer, Quay110.wallet(compoundTag));
        if (n2 < 2) {
            Object object = "C\u00f2n thi\u1ebfu";
            for (int i = 0; i < 3; ++i) {
                object = (String)object + " \u2022 " + (fee[n][i] + n2 - Realm.get(compoundTag2, "bank" + n + i)) + " " + costs[i];
            }
            Realm.msg(serverPlayer, (String)object);
            Isekai.btn(serverPlayer, "G\u00f3p t\u1ed1i \u0111a 1 m\u1ed7i lo\u1ea1i", "mdpg" + n + n2);
        }
        Isekai.btn(serverPlayer, "L\u00e0ng chung", "mdpbuild", "T\u00e2n C\u1ea3ng", "mdport");
    }

    static void board(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        CompoundTag compoundTag2 = Quay110.world(serverPlayer);
        Realm.msg(serverPlayer, "L\u00e0ng chung \u2022 " + Quay110.total(compoundTag2) + "/8 \u2022 \u0110\u00e3 g\u00f3p " + Realm.get(compoundTag, "helpPort"));
        Realm.msg(serverPlayer, Quay110.wallet(compoundTag));
        Realm.msg(serverPlayer, "Nh\u1ea5p g\u1ed7 ho\u1eb7c qu\u1eb7ng \u1edf tr\u1ee5. Gieo v\u00e0 h\u00e1i t\u1ea1i \u0111\u1ea3o ph\u00eda \u0111\u00f4ng.");
        for (int i = 0; i < 4; ++i) {
            Isekai.btn(serverPlayer, titles[i] + " \u2022 " + Quay110.level(compoundTag2, i) + "/2", "mdplot" + i);
        }
        Isekai.btn(serverPlayer, "T\u00e2n C\u1ea3ng", "mdport");
    }

    static final class Plan {
        Map<BlockPos, String> m = new LinkedHashMap<BlockPos, String>();
        int x;
        int z;
        int s;

        void b(int n, int n2, int n3, String string) {
            this.m.put(new BlockPos(this.x + n, 285 + n2, this.z + this.s * n3), string);
        }

        Plan(int n, int n2) {
            int n32;
            int n4;
            int n5;
            this.x = Coast.lots[n][0];
            this.z = Coast.lots[n][1];
            this.s = n < 2 ? 1 : -1;
            String string = (new String[]{"red_nether_bricks", "warped_planks", "cherry_planks", "red_concrete"})[n];
            if (n2 == 0) {
                for (int n6 : new int[]{-3, 3}) {
                    for (int n7 : new int[]{-3, 3}) {
                        for (int i = 1; i <= 4; ++i) {
                            this.b(n6, i, n7, "stripped_dark_oak_log");
                        }
                    }
                }
                for (int i = -3; i <= 3; ++i) {
                    for (int n8 : new int[]{-3, 3}) {
                        this.b(i, 5, n8, "stripped_dark_oak_log");
                        this.b(n8, 5, i, "stripped_dark_oak_log");
                        this.b(n8, 1, i, "spruce_planks");
                        this.b(i, 1, -3, "spruce_planks");
                    }
                }
                this.b(-2, 1, 3, "stripped_dark_oak_log");
                this.b(2, 1, 3, "stripped_dark_oak_log");
                return;
            }
            for (n5 = -2; n5 <= 2; ++n5) {
                for (n4 = 2; n4 <= 4; ++n4) {
                    String string2 = n4 == 4 || n5 == 0 ? "calcite" : "glass";
                    this.b(-3, n4, n5, string2);
                    this.b(3, n4, n5, string2);
                    this.b(n5, n4, -3, string2);
                }
            }
            for (n5 = -4; n5 <= 4; ++n5) {
                for (n4 = -4; n4 <= 4; ++n4) {
                    int n9 = Math.max(Math.abs(n5), Math.abs(n4));
                    n32 = n == 3 ? 6 : 10 - n9;
                    this.b(n5, n32, n4, n9 == 4 ? "dark_prismarine" : string);
                    if (n9 != 4 || n == 3 || Math.abs(n5) != 4 || Math.abs(n4) != 4) continue;
                    this.b(n5, n32 + 1, n4, "gold_block");
                }
            }
            this.b(0, 5, 2, "pearlescent_froglight");
            this.b(-2, 1, -2, "bookshelf");
            this.b(2, 1, -2, "bookshelf");
            if (n == 0) {
                for (n5 = -2; n5 <= 2; ++n5) {
                    this.b(n5, 1, 0, "spruce_slab");
                }
                this.b(0, 1, -2, "polished_andesite");
                this.b(0, 2, -2, "shroomlight");
                for (n5 = 8; n5 <= 12; ++n5) {
                    this.b(2, n5, -2, "bricks");
                }
            }
            if (n == 1) {
                for (n5 = 6; n5 <= 12; ++n5) {
                    this.b(0, n5, 0, "stripped_dark_oak_log");
                }
                for (n5 = 0; n5 <= 4; ++n5) {
                    for (int n10 : new int[]{-1, 1}) {
                        this.b(n10 * n5, 11, 4, "stripped_dark_oak_log");
                        this.b(0, 11 + n5 * n10, 4, "stripped_dark_oak_log");
                        if (n5 <= 0) continue;
                        this.b(n10 * n5, 11 + n10, 4, "white_wool");
                        this.b(-n10, 11 + n10 * n5, 4, "white_wool");
                    }
                }
                for (n5 = 0; n5 <= 4; ++n5) {
                    this.b(0, 11, n5, "gold_block");
                }
            }
            if (n == 2) {
                for (int n32 : new int[]{-1, 1}) {
                    for (int n10 = -1; n10 <= 1; ++n10) {
                        this.b(2 * n32, 1, n10, n10 == -1 ? "white_wool" : "pink_wool");
                    }
                    this.b(n32, 2, -2, "flowering_azalea_leaves");
                }
                this.b(0, 1, 0, "pink_stained_glass_pane");
            }
            if (n == 3) {
                int n11;
                for (n11 = 7; n11 <= 18; ++n11) {
                    for (int i = -2; i <= 2; ++i) {
                        for (int j = -2; j <= 2; ++j) {
                            n32 = Math.max(Math.abs(i), Math.abs(j));
                            if (n32 < 2 && n11 != 14 && n11 != 18) continue;
                            this.b(i, n11, j, n11 == 14 || n11 == 18 ? "dark_prismarine" : (n11 >= 15 ? (Math.abs(i) == 2 && Math.abs(j) == 2 ? "stripped_dark_oak_log" : "glass") : (n11 % 4 < 2 ? "calcite" : string)));
                        }
                    }
                }
                for (n11 = 15; n11 <= 17; ++n11) {
                    this.b(0, n11, 0, "ochre_froglight");
                }
                this.b(0, 19, 0, "gold_block");
                this.b(0, 20, 0, "pearlescent_froglight");
            }
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Chimes;
import vn.isekai.CloudCast;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.HarborFix;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Neighbors;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Shop14;
import vn.isekai.SkyLetters;

final class CloudDay {
    static final String[] INTRO = new String[]{"B\u1ebfp \u1ea5m r\u1ed3i. Sora \u0111\u1ec3 qu\u00ean m\u1ed9t l\u00e1 th\u01b0 tr\u00ean b\u00e0n cu\u1ed1i qu\u00e1n.", "M\u1eb7t h\u1ed3 ph\u1eb3ng l\u1eb7ng. \u0110\u00f4i l\u00fac ta th\u1ea5y c\u1ea3 con thuy\u1ec1n tr\u00ean tr\u1eddi.", "\u0110\u1eebng h\u00e1i hoa trong v\u01b0\u1eddn. M\u1ed9c \u0111ang t\u00ecm ng\u01b0\u1eddi \u0111\u00e1nh th\u1ee9c nh\u1eefng m\u1ea7m ng\u1ee7.", "Gi\u00f3 xo\u00e1y l\u00e0m l\u1ea1c t\u00fai th\u01b0. Gi\u00fap m\u00ecnh mang hai l\u00e1 \u0111\u1ebfn \u0111\u00fang tay nh\u00e9!", "C\u00f3 b\u1ed1n chu\u00f4ng m\u00e0 gi\u00f3 bi\u1ebft h\u00e1t c\u1ea3 tr\u0103m kh\u00fac. Nghe r\u1ed3i g\u00f5 theo nh\u00e9.", "\u0110\u1eebng k\u00e9o ngay khi th\u1ea5y c\u00e1. Ch\u1edd phao l\u00f3e s\u00e1ng v\u00e0 ch\u1eef K\u00c9O.", "Sao r\u01a1i kh\u00f4ng m\u1ea5t \u0111i. Ch\u00fang n\u1eb1m tr\u00ean con \u0111\u01b0\u1eddng t\u1edbi \u0111i\u1ec7n.", "H\u01b0\u01a1ng tr\u00e0 thay \u0111\u1ed5i m\u1ed7i ng\u00e0y. Th\u1eed ph\u1ed1i ba v\u1ecb theo c\u00f4ng th\u1ee9c m\u1edbi nh\u00e9.", "M\u1ed7i m\u1ea7m hoa n\u1ed1i v\u1edbi b\u1ed1n h\u00e0ng x\u00f3m. Th\u1eafp s\u00e1ng c\u1ea3 ch\u00edn, v\u01b0\u1eddn s\u1ebd n\u1edf.", "Gi\u00f3 k\u00e9o l\u1ec7ch c\u00e1nh bu\u1ed3m. Ch\u1ea1m \u0111\u00e8n \u0111ang ph\u00e1t s\u00e1ng tr\u00ean boong \u0111\u1ec3 ch\u1ec9nh h\u01b0\u1edbng."};
    static final String[] SECRET = new String[]{"M\u1eb9 t\u1eebng d\u00f9ng c\u00e1nh hoa \u0111\u1ea7u m\u00f9a l\u00e0m d\u1ea5u trang. \u0110\u00f3 l\u00e0 l\u00fd do qu\u00e1n m\u00ecnh c\u00f3 t\u00ean M\u00e2y \u0110\u00e0o.", "Con c\u00e1 to nh\u1ea5t \u1edf \u0111\u00e2y l\u00e0 b\u00f3ng kh\u00ed c\u1ea7u \u0111\u1ea5y. Ta \u0111\u00e3 ch\u1edd ba m\u00f9a m\u1edbi bi\u1ebft!", "M\u1ea7m \u0111\u1ea7u ti\u00ean tr\u00ean \u0111\u1ea3o \u0111\u01b0\u1ee3c mang t\u1edbi trong chi\u1ebfc t\u00fai th\u01b0 c\u1ee7a Sora.", "L\u00e1 th\u01b0 kh\u00f4ng \u0111\u1ec1 t\u00ean \u1ea5y g\u1eedi cho ng\u01b0\u1eddi s\u1ebd th\u1eafp l\u1ea1i \u0111\u00e8n \u1edf c\u1ea7u t\u00e0u.", "N\u1ed1t cu\u1ed1i kh\u00fac h\u00e1t l\u00e0 ti\u1ebfng chu\u00f4ng c\u1ed5 tr\u00ean thuy\u1ec1n c\u1ee7a Lam Phong.", "D\u01b0\u1edbi h\u1ed3 c\u00f3 m\u1ed9t tr\u1eddi sao kh\u00e1c. T\u1ed1i nay h\u00e3y nh\u1edb ng\u01b0\u1edbc nh\u00ecn c\u1ea3 hai.", "T\u1eebng ch\u1ea5m tr\u00ean b\u1ea3n \u0111\u1ed3 l\u00e0 m\u1ed9t ng\u1ecdn \u0111\u00e8n m\u00e0 b\u1ea1n b\u00e8 \u0111\u1ec3 l\u1ea1i.", "Yui lu\u00f4n g\u1ecdi m\u00f3n \u00edt m\u1eadt. H\u00f4m nay m\u00ecnh pha d\u01b0 m\u1ed9t ch\u00e9n cho b\u1ea1n.", "G\u1ea1c c\u1ee7a m\u00ecnh n\u1edf l\u00e1 m\u1ed7i khi c\u00f3 ng\u01b0\u1eddi gi\u1ea3i \u0111\u01b0\u1ee3c b\u00ed m\u1eadt c\u1ee7a v\u01b0\u1eddn.", "C\u00e1nh bu\u1ed3m kia may t\u1eeb th\u01b0 c\u0169. M\u1ed7i l\u1ea7n \u0111\u00f3n gi\u00f3, m\u00ecnh l\u1ea1i \u0111\u01b0\u1ee3c nghe chuy\u1ec7n c\u1ee7a \u0111\u1ea3o."};
    static final String[] TEA = new String[]{"\u0110\u00e0o", "Sen", "M\u1eadt", "Qu\u1ebf"};
    static final String[] TASK = new String[]{"Th\u01b0 gi\u00f3", "Tr\u00e0 b\u1ed1n v\u1ecb", "V\u01b0\u1eddn \u00f4 s\u00e1ng", "Bu\u1ed3m \u0111\u00f3n gi\u00f3", "K\u00fd h\u1ecda"};
    static final int[][] VIEW = new int[][]{{-38, 5}, {38, 7}, {0, -29}, {-25, 39}, {25, 39}};
    static final String[] VISTA = new String[]{"C\u1ed1i gi\u00f3", "B\u1edd h\u1ed3", "\u0110i\u1ec7n Nguy\u1ec7t", "Nh\u00e0 k\u00ednh", "B\u1ebfn bu\u1ed3m"};
    static final Map<ServerPlayer, Game> games = new WeakHashMap<ServerPlayer, Game>();
    static final Map<ServerPlayer, Long> lights = new WeakHashMap<ServerPlayer, Long>();

    CloudDay() {
    }

    static int signal(ServerPlayer serverPlayer) {
        CompoundTag compoundTag;
        int n;
        Game game = games.get(serverPlayer);
        if (game != null && game.day == Cycle.day()) {
            if (game.type == 2) {
                return -1000 - game.state;
            }
            if (game.type == 3) {
                return -2000 - game.index * 10 - game.state;
            }
            if (game.type == 1) {
                return -3000 - game.index;
            }
        }
        return (n = Realm.get(compoundTag = CloudDay.dataMD(serverPlayer), "post")) == 1 || n == 2 ? -10 - CloudDay.recipient(Cycle.day(), n) : 0;
    }

    static void lights(ServerPlayer serverPlayer, long l) {
        Long l2 = lights.get(serverPlayer);
        if (l2 == null) {
            return;
        }
        long l3 = l - l2;
        if (l3 < 0L || l3 > 160L || !MoonFair.close(serverPlayer, 0, 50, 18.0)) {
            lights.remove(serverPlayer);
            return;
        }
        if (l3 % 8L >= 4L) {
            return;
        }
        if (l3 % 32L < 4L) {
            MoonFair.sound(serverPlayer, "block.note_block.chime", (new float[]{0.7f, 0.88f, 1.05f, 1.32f, 1.57f, 1.76f})[(int)l3 / 32]);
        }
        for (int i = 0; i < 6; ++i) {
            double d = (double)i * Math.PI / 3.0 + (double)l3 * 0.019;
            double d2 = 3.0 + (double)l3 * 0.04;
            double d3 = d2 * Math.cos(d);
            double d4 = 50.0 + d2 * Math.sin(d);
            int n = 289 + (int)l3 / 10 + i % 2 * 2;
            Isekai.cmd(serverPlayer, "particle minecraft:" + (i % 2 == 0 ? "end_rod" : "cherry_leaves") + " " + String.format(Locale.ROOT, "%.2f %d %.2f", d3, n, d4) + " .25 .45 .25 .02 5 normal @a[distance=..36,tag=!ik_light13]");
        }
    }

    static CompoundTag dataMD(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Realm.child(Isekai.data((Player)serverPlayer), "maydao100");
        int n = Cycle.day();
        if (Realm.get(compoundTag, "day") < n) {
            for (String string : new String[]{"seen", "done", "post", "sketch", "encore", "circle", "trailStep", "windStep", "windChat"}) {
                Realm.put(compoundTag, string, 0);
            }
            Realm.put(compoundTag, "day", n);
        }
        return compoundTag;
    }

    static boolean active(ServerPlayer serverPlayer) {
        return MoonFair.live(serverPlayer) && !Eternal.held(serverPlayer) && Realm.get(CloudDay.dataMD(serverPlayer), "day") == Cycle.day();
    }

    static int cross(int n) {
        int n2 = 1 << n;
        for (int i = 0; i < 9; ++i) {
            if (Math.abs(i % 3 - n % 3) + Math.abs(i / 3 - n / 3) != 1) continue;
            n2 |= 1 << i;
        }
        return n2;
    }

    static int garden(int n) {
        Random random = new Random(1417L * (long)n);
        int n2 = 511;
        for (int i = 0; i < 5; ++i) {
            n2 ^= CloudDay.cross(random.nextInt(9));
        }
        return n2 == 511 ? 0x1FF ^ CloudDay.cross(4) : n2;
    }

    static int hint(int n) {
        for (int i = 0; i < 512; ++i) {
            int n2 = n;
            for (int j = 0; j < 9; ++j) {
                if ((i & 1 << j) == 0) continue;
                n2 ^= CloudDay.cross(j);
            }
            if (n2 != 511) continue;
            return Integer.numberOfTrailingZeros(i);
        }
        return -1;
    }

    static int lamp(int n, int n2) {
        return Math.floorMod(n * 3 + (new int[]{0, 3, 1, 2, 4, 2, 0, 4})[n2 % 8], 5);
    }

    static int tea(int n, int n2) {
        return Math.floorMod(n + (n2 == 0 ? 0 : (n2 == 1 ? 1 : (n % 2 == 0 ? 3 : 2))), 4);
    }

    static int recipient(int n, int n2) {
        return n2 == 1 ? (new int[]{0, 1, 2, 7})[Math.floorMod(n, 4)] : (new int[]{4, 5, 6, 8, 9})[Math.floorMod(n, 5)];
    }

    static String dest(int n) {
        return CloudCast.NAME[n] + " \u2022 X " + CloudCast.POS[n][0] + " Z " + CloudCast.POS[n][1];
    }

    static void winDay(ServerPlayer serverPlayer, int n) {
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        int n2 = Realm.get(compoundTag, "done");
        games.remove(serverPlayer);
        if ((n2 & 1 << n) != 0) {
            MoonFair.tell(serverPlayer, "\u00a7b" + TASK[n] + " \u2022 \u0110\u00e3 nh\u1eadn qu\u00e0 h\u00f4m nay");
            return;
        }
        Realm.put(compoundTag, "done", n2 |= 1 << n);
        Realm.put(compoundTag, "album", Realm.get(compoundTag, "album") | 1 << n);
        Saga.inc(compoundTag, "petal", 2);
        Dawn.give(serverPlayer, 1);
        int n3 = Integer.bitCount(n2);
        String string = "";
        if (n3 == 3) {
            Shop14.add(Shop14.bag(serverPlayer), "ticket", 1);
            string = " \u2022 +1 v\u00e9 th\u01b0\u1eddng";
        }
        if (n3 == 5) {
            Shop14.add(Shop14.bag(serverPlayer), "silver", 1);
            string = " \u2022 +1 r\u01b0\u01a1ng b\u1ea1c";
        }
        MoonFair.sound(serverPlayer, "entity.player.levelup", 1.2f);
        String string2 = "\u00a76" + TASK[n] + " \u2022 " + n3 + "/5 \u2022 +2 c\u00e1nh \u0111\u00e0o, +1 m\u1ea3nh" + string;
        MoonFair.tell(serverPlayer, string2);
        Realm.msg(serverPlayer, string2);
        Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md", "Qu\u00e0 \u0111\u1ea3o", "mdshop");
    }

    static void visit(ServerPlayer serverPlayer, int n) {
        CloudDay.visit(serverPlayer, n, true);
    }

    static void visit(ServerPlayer serverPlayer, int n, boolean bl) {
        if (!CloudDay.active(serverPlayer) || !CloudCast.near(serverPlayer, n)) {
            return;
        }
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        int n2 = 1 << n;
        if ((Realm.get(compoundTag, "seen") & n2) == 0) {
            Realm.put(compoundTag, "seen", Realm.get(compoundTag, "seen") | n2);
            Realm.put(compoundTag, "met", Realm.get(compoundTag, "met") | n2);
            Saga.inc(compoundTag, "heart" + n, 1);
            Saga.inc(compoundTag, "petal", 1);
            MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 0.8f + (float)n * 0.05f);
        }
        int n3 = Realm.get(compoundTag, "heart" + n);
        Realm.msg(serverPlayer, "\u00a7e" + CloudCast.NAME[n] + "  \u2022  " + CloudCast.ROLE[n] + "  \u2022  Th\u00e2n thi\u1ebft " + n3);
        Realm.msg(serverPlayer, n3 >= 3 ? SECRET[n] : INTRO[n]);
        MoonFair.tell(serverPlayer, "\u00a7e" + CloudCast.NAME[n] + " \u00a7f\u2022 " + (n3 >= 3 ? SECRET[n] : INTRO[n]));
        int n4 = Realm.get(compoundTag, "post");
        if (n4 > 0 && n4 <= 2 && CloudDay.recipient(Cycle.day(), n4) == n) {
            Realm.put(compoundTag, "post", ++n4);
            if (n4 == 3) {
                CloudDay.winDay(serverPlayer, 0);
            } else {
                Realm.msg(serverPlayer, "Th\u01b0 ti\u1ebfp theo \u2022 " + CloudDay.dest(CloudDay.recipient(Cycle.day(), n4)));
                MoonFair.tell(serverPlayer, "\u00a7a\u0110\u00e3 giao! \u2022 " + CloudDay.dest(CloudDay.recipient(Cycle.day(), n4)));
            }
        }
        if (bl) {
            SkyLetters.meet(serverPlayer, n, compoundTag);
            Neighbors.greet(serverPlayer, n);
        }
        if (bl && (n == 3 || n >= 7)) {
            Isekai.btn(serverPlayer, (new String[]{"Nh\u1eadn th\u01b0", "Pha tr\u00e0", "\u01af\u01a1m m\u1ea7m", "L\u00e1i bu\u1ed3m"})[n == 3 ? 0 : n - 6], "mdgame" + (n == 3 ? 0 : n - 6));
        }
    }

    static void recipe(ServerPlayer serverPlayer) {
        Game game = games.get(serverPlayer);
        int n = Cycle.day();
        Realm.msg(serverPlayer, "\u00a7d" + TEA[CloudDay.tea(n, 0)] + " \u203a " + TEA[CloudDay.tea(n, 1)] + " \u203a " + TEA[CloudDay.tea(n, 2)] + "  \u2022  \u0110\u00e3 pha " + game.index + "/3");
        if (game.index < 3) {
            Isekai.btn(serverPlayer, "\u0110\u00e0o", "mdtea0", "Sen", "mdtea1", "M\u1eadt", "mdtea2", "Qu\u1ebf", "mdtea3");
        } else {
            Realm.msg(serverPlayer, "Ch\u1edd 3 \u0111\u1ebfn 7 gi\u00e2y t\u1eeb v\u1ecb cu\u1ed1i, khi hi\u1ec7n R\u00d3T th\u00ec b\u1ea5m R\u00f3t tr\u00e0.");
            Isekai.btn(serverPlayer, "R\u00f3t tr\u00e0", "mdpour");
        }
    }

    static void start(ServerPlayer serverPlayer, int n) {
        int n2;
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        long l = MoonFair.time(serverPlayer);
        int n3 = Cycle.day();
        if (n == 4) {
            int n4;
            int n5 = Realm.get(compoundTag, "sketch");
            for (n4 = 0; n4 < VIEW.length; ++n4) {
                if ((n5 & 1 << n4) != 0 || !MoonFair.close(serverPlayer, VIEW[n4][0], VIEW[n4][1], 4.0)) continue;
                Realm.put(compoundTag, "sketch", n5 |= 1 << n4);
                Realm.msg(serverPlayer, "Ghi v\u00e0o s\u1ed5 \u2022 " + VISTA[n4]);
                MoonFair.sound(serverPlayer, "item.book.page_turn", 1.0f);
                break;
            }
            if (n5 == 31) {
                CloudDay.winDay(serverPlayer, 4);
                return;
            }
            Realm.msg(serverPlayer, "\u0110\u1ee9ng c\u00e1ch \u0111i\u1ec3m t\u1ed1i \u0111a 4 kh\u1ed1i, b\u1ea5m K\u00fd h\u1ecda. C\u00f2n l\u1ea1i");
            for (n4 = 0; n4 < VIEW.length; ++n4) {
                if ((n5 & 1 << n4) != 0) continue;
                Realm.msg(serverPlayer, VISTA[n4] + " \u2022 X " + VIEW[n4][0] + " Z " + VIEW[n4][1]);
            }
            Isekai.btn(serverPlayer, "K\u00fd h\u1ecda", "mdgame4", "B\u1ebfn H\u1ed9i Tr\u0103ng", "moon", "Nh\u1eadt tr\u00ecnh", "md");
            return;
        }
        int n6 = n2 = n == 0 ? 3 : n + 6;
        if (n == 0 && Realm.get(compoundTag, "post") != 0) {
            int n7 = Realm.get(compoundTag, "post");
            Realm.msg(serverPlayer, (String)(n7 == 3 ? "\u0110\u00e3 giao c\u1ea3 hai th\u01b0." : "Chu\u1ed9t ph\u1ea3i \u2022 " + CloudDay.dest(CloudDay.recipient(n3, n7))));
            Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md");
            return;
        }
        if (!CloudCast.near(serverPlayer, n2)) {
            Realm.msg(serverPlayer, "\u0110\u1ebfn g\u1ea7n " + CloudDay.dest(n2) + " r\u1ed3i ch\u1ecdn l\u1ea1i.");
            Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md");
            return;
        }
        CloudDay.visit(serverPlayer, n2, false);
        if (n == 0) {
            Realm.put(compoundTag, "post", 1);
            Realm.msg(serverPlayer, "Giao hai l\u00e1 th\u01b0 theo th\u1ee9 t\u1ef1. Nh\u1ea5p ph\u1ea3i " + CloudDay.dest(CloudDay.recipient(n3, 1)));
            Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md");
            return;
        }
        Game game = new Game(n, l);
        games.put(serverPlayer, game);
        if (n == 1) {
            CloudDay.recipe(serverPlayer);
            return;
        }
        Realm.msg(serverPlayer, n == 2 ? "\u0110\u00f3ng b\u1ea3ng, nh\u1ea5p ph\u1ea3i \u00f4 hoa \u0111\u1ec3 \u0111\u1ea3o s\u00e1ng t\u1ed1i \u00f4 \u0111\u00f3 v\u00e0 c\u00e1c \u00f4 k\u1ec1 c\u1ea1nh. S\u00e1ng c\u1ea3 9 \u0111\u1ec3 th\u1eafng." : "\u0110\u1ee9ng g\u1ea7n Z 44. Nh\u1ea5p \u0111\u00e8n ho\u1eb7c s\u00e0n s\u00e1ng \u1edf Z 44\u201345. C\u1ea7n 8 l\u1ea7n \u0111\u00fang.");
        Isekai.btn(serverPlayer, n == 2 ? "G\u1ee3i \u00fd" : "Th\u1eed l\u1ea1i", n == 2 ? "mdhint" : "mdgame3", "Nh\u1eadt tr\u00ecnh", "md");
    }

    static boolean block(ServerPlayer serverPlayer, int n, int n2, int n3) {
        return n2 == 285 && n >= -27 && n <= -23 && (n + 27) % 2 == 0 && n3 >= 42 && n3 <= 46 && n3 % 2 == 0 || n2 == 287 && n >= 21 && n <= 29 && (n - 21) % 2 == 0 && n3 == 46;
    }

    static void touch(ServerPlayer serverPlayer, int n, int n2, int n3) {
        int n4;
        if (!(CloudDay.active(serverPlayer) && CloudDay.block(serverPlayer, n, n2, n3) && MoonFair.close(serverPlayer, n, n3, 5.0))) {
            return;
        }
        Game game = games.get(serverPlayer);
        long l = MoonFair.time(serverPlayer);
        int n5 = n4 = n < 0 ? 2 : 3;
        if (game == null || game.type != n4 || game.day != Cycle.day()) {
            MoonFair.tell(serverPlayer, "\u00a7eB\u1eaft \u0111\u1ea7u t\u1ea1i " + CloudCast.NAME[n4 + 6] + " \u2022 /hoi mdgame" + n4);
            return;
        }
        if (game.next > l) {
            return;
        }
        game.next = l + 3L;
        if (n4 == 2) {
            game.state ^= CloudDay.cross((n + 27) / 2 + 3 * ((n3 - 42) / 2));
            ++game.index;
            if (game.state == 511) {
                CloudDay.winDay(serverPlayer, n4);
                return;
            }
            MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 0.7f + 0.1f * (float)Integer.bitCount(game.state));
        } else {
            if (l > game.until || game.state != (n - 21) / 2) {
                games.remove(serverPlayer);
                MoonFair.tell(serverPlayer, "\u00a7cL\u1ec7ch h\u01b0\u1edbng \u2022 Th\u1eed l\u1ea1i t\u1ea1i Lam Phong");
                return;
            }
            if (++game.index == 8) {
                CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
                int n6 = (int)(l - game.start);
                if (Realm.get(compoundTag, "best") == 0 || Realm.get(compoundTag, "best") > n6) {
                    Realm.put(compoundTag, "best", Math.max(1, n6));
                }
                CloudDay.winDay(serverPlayer, n4);
                return;
            }
            MoonFair.sound(serverPlayer, "block.note_block.chime", 0.8f + 0.1f * (float)game.index);
            game.state = CloudDay.lamp(game.day, game.index);
            game.until = l + 94L - (long)(game.index * 5);
        }
    }

    static void glow(ServerPlayer serverPlayer, int n, int n2, int n3) {
        MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)n + 0.5, (double)n3 + 0.24, (double)n2 + 0.5, 4, 0.17);
    }

    static void tick(ServerPlayer serverPlayer, long l) {
        CloudDay.lights(serverPlayer, l);
        Neighbors.pulse(serverPlayer, l);
        Game game = games.get(serverPlayer);
        if (game == null) {
            return;
        }
        if (game.day != Cycle.day() || !CloudDay.active(serverPlayer) || !MoonFair.close(serverPlayer, game.type == 1 ? -4 : (game.type == 2 ? -25 : 25), game.type == 1 ? 37 : 44, game.type == 1 ? 5.0 : 10.0)) {
            games.remove(serverPlayer);
            return;
        }
        if (game.type == 1) {
            if (game.index == 3) {
                if (l > game.until) {
                    games.remove(serverPlayer);
                    MoonFair.tell(serverPlayer, "\u00a7cTr\u00e0 \u0111\u00e3 ngu\u1ed9i \u2022 Pha l\u1ea1i");
                } else {
                    MoonFair.tell(serverPlayer, l - game.start >= 60L ? "\u00a7aR\u00d3T \u2022 B\u1ea5m R\u00f3t tr\u00e0" : "\u00a76Ch\u1edd h\u01b0\u01a1ng tr\u00e0\u2026");
                }
            }
        } else if (game.type == 2) {
            if (l % 8L == 0L) {
                for (int i = 0; i < 9; ++i) {
                    if ((game.state & 1 << i) == 0) continue;
                    HarborFix.mark(serverPlayer, -27 + i % 3 * 2, 42 + i / 3 * 2, 286);
                }
            }
            if (l % 20L == 0L) {
                MoonFair.tell(serverPlayer, "\u00a7aV\u01b0\u1eddn \u2022 " + Integer.bitCount(game.state) + "/9  \u2022  /hoi mdhint");
            }
        } else if (game.type == 3) {
            if (l > game.until) {
                games.remove(serverPlayer);
                MoonFair.tell(serverPlayer, "\u00a7cH\u1ebft gi\u1edd \u2022 G\u1eb7p l\u1ea1i Lam Phong");
                return;
            }
            HarborFix.mark(serverPlayer, 21 + 2 * game.state, 46, 288);
            MoonFair.tell(serverPlayer, "\u00a7bBu\u1ed3m " + game.index + "/8 \u2022 \u0110\u00e8n X " + (21 + 2 * game.state) + " \u2022 " + (game.until - l + 19L) / 20L + "s");
        }
    }

    static void tale(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        boolean bl;
        int n = Realm.get(compoundTag, "chapter");
        int n2 = Integer.bitCount(Realm.get(compoundTag, "met"));
        int n3 = Integer.bitCount(Realm.get(compoundTag, "album"));
        if (n >= 4) {
            Realm.msg(serverPlayer, "\u00a76\u0110\u00e8n tr\u1eddi \u0111\u00e3 tr\u1edf l\u1ea1i. Ng\u1eafm h\u1ed9i t\u1ea1i X 0 Z 50 d\u01b0\u1edbi v\u00f2m tr\u1eddi ph\u00eda nam.");
            Isekai.btn(serverPlayer, "Th\u1eafp \u0111\u00e8n", "mdlight", "Nh\u1eadt tr\u00ecnh", "md");
            return;
        }
        String[] stringArray = new String[]{"B\u1ed1n ng\u01b0\u1eddi \u1edf b\u1ebfn \u2022 G\u1eb7p Yui, Ren, Hana v\u00e0 Sora.", "Ch\u1eef tr\u00ean c\u00e1nh hoa \u2022 Giao th\u01b0 v\u00e0 pha tr\u00e0.", "Hai n\u1eeda h\u1ea3i \u0111\u1ed3 \u2022 Gi\u1ea3i v\u01b0\u1eddn v\u00e0 l\u00e1i bu\u1ed3m.", "Ng\u01b0\u1eddi th\u1eafp \u0111\u00e8n \u2022 G\u1eb7p \u0111\u1ee7 10 ng\u01b0\u1eddi v\u00e0 k\u00fd h\u1ecda 5 c\u1ea3nh."};
        Realm.msg(serverPlayer, stringArray[n]);
        Realm.msg(serverPlayer, "G\u1eb7p g\u1ee1 " + n2 + "/10 \u2022 Tr\u1ea3i nghi\u1ec7m " + n3 + "/5");
        switch (n) {
            case 0: {
                boolean bl2;
                if ((Realm.get(compoundTag, "met") & 0xF) == 15) {
                    bl2 = true;
                    break;
                }
                bl2 = false;
                break;
            }
            case 1: {
                boolean bl2;
                if ((Realm.get(compoundTag, "album") & 3) == 3) {
                    bl2 = true;
                    break;
                }
                bl2 = false;
                break;
            }
            case 2: {
                boolean bl2;
                if ((Realm.get(compoundTag, "album") & 0xC) == 12) {
                    bl2 = true;
                    break;
                }
                bl2 = false;
                break;
            }
            default: {
                boolean bl2 = bl = n3 == 5 && n2 == 10;
            }
        }
        if (bl) {
            Isekai.btn(serverPlayer, "\u0110\u1ecdc th\u01b0 v\u00e0 nh\u1eadn qu\u00e0", "mdread" + n);
        }
        Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md", "S\u1ed5 b\u1ea1n", "mdfriends");
    }

    static boolean route(ServerPlayer serverPlayer2, String string) {
        if (!string.startsWith("md")) {
            return false;
        }
        if (!CloudDay.active(serverPlayer2)) {
            Realm.msg(serverPlayer2, "L\u00ean M\u00e2y \u0110\u00e0o \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n, xu\u1ed1ng th\u00fa v\u00e0 \u0111\u1ee9ng tr\u00ean \u0111\u1ea3o.");
            Isekai.btn(serverPlayer2, "L\u00ean \u0111\u1ea3o", "dao", "B\u1ebfn c\u0169", "maydao");
            return true;
        }
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer2);
        Game game = games.get(serverPlayer2);
        int n = Cycle.day();
        long l = MoonFair.time(serverPlayer2);
        if (Chimes.handle(serverPlayer2, string, compoundTag)) {
            return true;
        }
        if (SkyLetters.handle(serverPlayer2, string, compoundTag)) {
            return true;
        }
        if (Neighbors.handle(serverPlayer2, string, compoundTag)) {
            return true;
        }
        if (game != null && n != game.day) {
            games.remove(serverPlayer2);
            game = null;
        }
        if (string.matches("mdgame[0-4]")) {
            CloudDay.start(serverPlayer2, string.charAt(6) - 48);
        } else if (string.equals("mdhint")) {
            if (game != null && game.type == 2) {
                int n2 = CloudDay.hint(game.state);
                Realm.msg(serverPlayer2, "\u00d4 ti\u1ebfp theo \u2022 X " + (-27 + n2 % 3 * 2) + " Z " + (42 + n2 / 3 * 2));
            } else {
                Realm.msg(serverPlayer2, "B\u1eaft \u0111\u1ea7u V\u01b0\u1eddn \u00f4 s\u00e1ng t\u1ea1i M\u1ed9c.");
            }
            Isekai.btn(serverPlayer2, "Nh\u1eadt tr\u00ecnh", "md");
        } else if (string.matches("mdtea[0-3]") || string.equals("mdpour")) {
            if (game == null || game.type != 1 || !CloudCast.near(serverPlayer2, 7)) {
                Realm.msg(serverPlayer2, "B\u1eaft \u0111\u1ea7u l\u1ea1i t\u1ea1i Tr\u00e0.");
                Isekai.btn(serverPlayer2, "Pha tr\u00e0", "mdgame1");
                return true;
            }
            boolean bl = string.equals("mdpour");
            if (bl && game.index == 3 && l - game.start >= 60L && l <= game.until) {
                CloudDay.winDay(serverPlayer2, 1);
            } else if (!bl && game.index < 3 && string.charAt(5) - 48 == CloudDay.tea(n, game.index)) {
                if (++game.index == 3) {
                    game.start = l;
                    game.until = l + 140L;
                }
                CloudDay.recipe(serverPlayer2);
            } else {
                games.remove(serverPlayer2);
                Realm.msg(serverPlayer2, "Ch\u01b0a \u0111\u00fang v\u1ecb ho\u1eb7c th\u1eddi \u0111i\u1ec3m. Th\u1eed l\u1ea1i!");
                Isekai.btn(serverPlayer2, "Pha l\u1ea1i", "mdgame1");
            }
        } else if (string.startsWith("mdfriends")) {
            int n3;
            for (int i = n3 = string.endsWith("2") ? 5 : 0; i < n3 + 5; ++i) {
                Realm.msg(serverPlayer2, ((Realm.get(compoundTag, "seen") & 1 << i) == 0 ? "\u25c7 " : "\u2713 ") + CloudDay.dest(i) + " \u2022 " + Realm.get(compoundTag, "heart" + i) + " tim");
            }
            Realm.msg(serverPlayer2, "M\u1ed7i ng\u00e0y g\u1eb7p m\u1ed9t ng\u01b0\u1eddi l\u1ea7n \u0111\u1ea7u \u0111\u01b0\u1ee3c 1 tim v\u00e0 1 c\u00e1nh \u0111\u00e0o. 3 tim m\u1edf l\u1eddi t\u00e2m s\u1ef1.");
            Isekai.btn(serverPlayer2, "\u0110\u1ed5i trang", n3 == 0 ? "mdfriends2" : "mdfriends", "Nh\u1eadt tr\u00ecnh", "md");
        } else if (string.equals("mdstory")) {
            CloudDay.tale(serverPlayer2, compoundTag);
        } else if (string.matches("mdread[0-3]")) {
            int n4 = string.charAt(6) - 48;
            int n5 = Realm.get(compoundTag, "met");
            int n6 = Realm.get(compoundTag, "album");
            if (!(Realm.get(compoundTag, "chapter") != n4 || (n5 & 0xF) != 15 || n4 != 0 && (n6 & 3) != 3 || n4 >= 2 && (n6 & 0xF) != 15 || n4 >= 3 && (n5 != 1023 || n6 != 31))) {
                Realm.put(compoundTag, "chapter", n4 + 1);
                Saga.inc(compoundTag, "petal", 4);
                Realm.msg(serverPlayer2, (new String[]{"Yui m\u1edf ng\u0103n b\u00e0n. B\u1ee9c th\u01b0 b\u00ean trong thi\u1ebfu m\u1ed9t g\u00f3c, nh\u01b0ng c\u00f2n n\u00e9t v\u1ebd m\u1ed9t chi\u1ebfc \u1ea5m.", "H\u01a1i n\u00f3ng t\u1eeb tr\u00e0 hi\u1ec7n ra hai n\u00e9t m\u1ef1c. M\u1ed9c gi\u1eef n\u1eeda h\u1ea3i \u0111\u1ed3, hoa ti\u00eau gi\u1eef n\u1eeda c\u00f2n l\u1ea1i.", "Hai m\u1ea3nh gh\u00e9p th\u00e0nh n\u0103m c\u1eeda s\u1ed5. H\u00e3y ghi c\u1ea3nh th\u1eadt c\u1ee7a m\u1ed7i n\u01a1i v\u00e0o s\u1ed5.", "Sora \u0111\u1ecdc d\u00f2ng cu\u1ed1i. Ng\u01b0\u1eddi nh\u1eadn l\u00e0 b\u1ea1n. H\u00e3y mang \u0111\u00e8n \u0111\u1ebfn c\u1ea7u t\u00e0u \u0111\u1ec3 c\u1ea3 \u0111\u1ea3o th\u1ea5y \u0111\u01b0\u1eddng v\u1ec1."})[n4]);
                if (n4 == 3) {
                    Shop14.add(Shop14.bag(serverPlayer2), "star", 1);
                }
                Realm.msg(serverPlayer2, "+4 c\u00e1nh \u0111\u00e0o" + (n4 == 3 ? " \u2022 +1 r\u01b0\u01a1ng sao" : ""));
            }
            Isekai.btn(serverPlayer2, "Xem ch\u01b0\u01a1ng", "mdstory");
        } else if (string.equals("mdlight")) {
            if (Realm.get(compoundTag, "chapter") == 4 && MoonFair.close(serverPlayer2, 0, 50, 4.0) && Realm.get(compoundTag, "encore") == 0) {
                Realm.put(compoundTag, "encore", 1);
                lights.put(serverPlayer2, l);
                MoonFair.sound(serverPlayer2, "block.bell.resonate", 1.0f);
                Realm.msg(serverPlayer2, "\u00a76M\u00e2y \u0110\u00e0o \u2022 \u0110\u00e8n s\u00e1ng, ng\u01b0\u1eddi v\u1ec1.");
            } else {
                Realm.msg(serverPlayer2, "C\u1ea7n xong truy\u1ec7n v\u00e0 \u0111\u1ee9ng \u1edf X 0 Z 50. M\u1ed7i ng\u00e0y m\u1ed9t l\u1ea7n.");
            }
            Isekai.btn(serverPlayer2, "Nh\u1eadt tr\u00ecnh", "md");
        } else if (string.startsWith("mdshop")) {
            int[] nArray = new int[]{6, 12, 18};
            String[] stringArray = new String[]{"ticket", "skill", "gold"};
            if (string.matches("mdshop[0-2]")) {
                int n7 = string.charAt(6) - 48;
                if (Realm.get(compoundTag, "petal") >= nArray[n7]) {
                    Shop14.ask(serverPlayer2, "\u0110\u1ed5i " + nArray[n7] + " c\u00e1nh \u0111\u00e0o \u2022 " + (new String[]{"V\u00e9 th\u01b0\u1eddng", "Th\u1ebb k\u1ef9 n\u0103ng", "V\u00e9 cao c\u1ea5p"})[n7], "mdshop", serverPlayer -> {
                        if (!CloudDay.active(serverPlayer)) {
                            return;
                        }
                        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
                        if (Realm.get(compoundTag, "petal") < nArray[n7]) {
                            return;
                        }
                        Saga.inc(compoundTag, "petal", -nArray[n7]);
                        Shop14.add(Shop14.bag(serverPlayer), stringArray[n7], 1);
                        Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i v\u00e0o kho qu\u00e0.");
                        Isekai.btn(serverPlayer, "Kho qu\u00e0", "vbbag", "Qu\u00e0 \u0111\u1ea3o", "mdshop");
                    });
                    return true;
                }
                Realm.msg(serverPlayer2, "Ch\u01b0a \u0111\u1ee7 c\u00e1nh \u0111\u00e0o.");
            }
            Realm.msg(serverPlayer2, "Qu\u00e0 \u0111\u1ea3o \u2022 C\u00f2n " + Realm.get(compoundTag, "petal") + " c\u00e1nh \u0111\u00e0o");
            Isekai.btn(serverPlayer2, "V\u00e9 th\u01b0\u1eddng \u2022 6", "mdshop0", "K\u1ef9 n\u0103ng \u2022 12", "mdshop1", "V\u00e9 cao \u2022 18", "mdshop2", "Nh\u1eadt tr\u00ecnh", "md");
        } else {
            int n8 = Realm.get(compoundTag, "done");
            Realm.msg(serverPlayer2, "\u00a7dM\u00e2y \u0110\u00e0o \u2022 " + Integer.bitCount(n8) + "/5 vi\u1ec7c \u2022 " + Realm.get(compoundTag, "petal") + " c\u00e1nh \u2022 " + Realm.get(compoundTag, "chapter") + "/4 ch\u01b0\u01a1ng");
            Realm.msg(serverPlayer2, "M\u1ed7i vi\u1ec7c +2 c\u00e1nh v\u00e0 1 m\u1ea3nh. \u0110\u1ee7 3 vi\u1ec7c th\u00eam v\u00e9 th\u01b0\u1eddng, \u0111\u1ee7 5 th\u00eam r\u01b0\u01a1ng b\u1ea1c. L\u00e0m m\u1edbi m\u1ed7i ng\u00e0y.");
            if (Realm.get(compoundTag, "best") > 0) {
                Realm.msg(serverPlayer2, "K\u1ef7 l\u1ee5c l\u00e1i bu\u1ed3m \u2022 " + (double)Realm.get(compoundTag, "best") / 20.0 + " gi\u00e2y");
            }
            if (Realm.get(compoundTag, "post") == 1 || Realm.get(compoundTag, "post") == 2) {
                Realm.msg(serverPlayer2, "Th\u01b0 \u0111\u1ebfn \u2022 " + CloudDay.dest(CloudDay.recipient(n, Realm.get(compoundTag, "post"))));
            }
            Chimes.invite(serverPlayer2);
            Isekai.btn(serverPlayer2, "Nh\u1ecbp s\u1ed1ng \u2022 C\u00f9ng gi\u00fap b\u1ea1n", "mdpair", "L\u1ecbch c\u01b0 d\u00e2n", "mdhours");
            Isekai.btn(serverPlayer2, "Th\u01b0 t\u1eeb tr\u1eddi", "mde", "D\u1ea5u ch\u00e2n b\u00ed m\u1eadt", "mdtrail");
            Isekai.btn(serverPlayer2, "\u0110\u1ed1 vui quanh \u0111\u1ea3o \u2022 " + Integer.bitCount(Realm.get(compoundTag, "circle")) + "/10", "mdcircle");
            Isekai.btn(serverPlayer2, "Truy\u1ec7n \u0111\u1ea3o", "mdstory", "S\u1ed5 b\u1ea1n", "mdfriends", "Qu\u00e0 \u0111\u1ea3o", "mdshop", "H\u1ed9i Tr\u0103ng", "moon");
            for (int i = 0; i < 5; ++i) {
                Isekai.btn(serverPlayer2, ((n8 & 1 << i) == 0 ? "" : "\u2713 ") + TASK[i], "mdgame" + i);
            }
            Isekai.btn(serverPlayer2, "G\u1ee3i \u00fd v\u01b0\u1eddn", "mdhint", "B\u1ebfn c\u0169", "maydao", "Kho qu\u00e0", "vbbag");
        }
        return true;
    }

    static class Game {
        final int day = Cycle.day();
        final int type;
        int state;
        int index;
        long start;
        long until;
        long next;

        Game(int n, long l) {
            this.type = n;
            this.start = l;
            this.state = n == 2 ? CloudDay.garden(this.day) : CloudDay.lamp(this.day, 0);
            this.until = l + 160L;
        }
    }
}


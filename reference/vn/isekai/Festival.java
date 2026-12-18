/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Isekai;
import vn.isekai.Journey;

final class Festival {
    static final String[] TITLE = new String[]{"B\u1eefa s\u00e1ng \u1edf qu\u00e1n Yui", "H\u1eb9n b\u00ean h\u1ed3", "M\u00f9a hoa \u0111\u1ea7u ti\u00ean", "L\u00e1 th\u01b0 tr\u00ean m\u00e2y", "\u0110\u00eam h\u1ed9i \u0111\u00e8n sao"};
    static final String[] END = new String[]{"Yui chia \u1ed5 b\u00e1nh cu\u1ed1i c\u00f9ng. Gh\u1ebf b\u00ean c\u1eeda s\u1ed5 \u0111\u00e3 d\u00e0nh cho b\u1ea1n.", "Ren k\u00e9o l\u00ean m\u1ed9t chi\u1ebfc chu\u00f4ng nh\u1ecf c\u00f3 kh\u1eafc t\u00ean b\u1ea1n.", "Hana th\u1ea5y m\u1ed9t b\u00f4ng hoa m\u1ecdc gi\u1eefa trang nh\u1eadt k\u00fd.", "Sora kh\u1ebd c\u01b0\u1eddi. B\u1ee9c th\u01b0 n\u00e0y \u0111\u1ebfn t\u1eeb b\u00ean kia bi\u1ec3n.", "\u0110\u00e8n tr\u00ean h\u1ed3 r\u1ef1c s\u00e1ng. Ng\u00e0y mai ch\u00fang m\u00ecnh l\u1ea1i g\u1eb7p nhau nh\u00e9!"};
    static final int[] NEED = new int[]{8, 10, 12, 14, 16};

    Festival() {
    }

    static int chapter(Journey journey) {
        return journey.read("festRounds").mod(BigInteger.valueOf(5L)).intValue();
    }

    static int points(Journey journey) {
        return journey.read("festPoints").min(BigInteger.valueOf(15L)).intValue();
    }

    static int apply(Journey journey, int n) {
        if (n < 1 || n > 6) {
            throw new IllegalArgumentException();
        }
        int n2 = Festival.chapter(journey);
        int n3 = Festival.points(journey) + n;
        if (n3 < NEED[n2]) {
            journey.save("festPoints", BigInteger.valueOf(n3));
            return -1;
        }
        journey.add("festRounds", 1);
        journey.save("festPoints", BigInteger.valueOf(n3 - NEED[n2]));
        journey.add("coin", 10 + n2 * 5);
        journey.add("starlight", 10 + n2 * 5);
        if (n2 == 4) {
            journey.add("seeds", 2);
        }
        return n2;
    }

    static void gain(ServerPlayer serverPlayer, int n) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n2 = Festival.apply(journey, n);
        if (n2 == -1) {
            return;
        }
        Isekai.activity(serverPlayer, 7);
        Isekai.say(serverPlayer, "\u00a7d\u273f " + END[n2]);
        Isekai.say(serverPlayer, "\u00a76+" + (10 + n2 * 5) + " xu \u2022 \u00a7b+" + (10 + n2 * 5) + " \u00e1nh sao" + (n2 == 4 ? " \u2022 \u00a7d+2 H\u1ea1t sao" : ""));
        Isekai.btn(serverPlayer, "Ch\u01b0\u01a1ng ti\u1ebfp", "hanhtrinh");
    }

    static void show(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = Festival.chapter(journey);
        Isekai.say(serverPlayer, "\u00a7d\u273f M\u00f9a " + Journey.fmt(journey.read("festRounds").divide(BigInteger.valueOf(5L)).add(BigInteger.ONE)) + " \u2022 " + TITLE[n] + " \u00a7f" + Festival.points(journey) + "/" + NEED[n]);
        Isekai.say(serverPlayer, "\u00a77C\u00e2u c\u00e1 +1 \u2022 Giao \u0111\u01a1n +2 \u2022 T\u1ea7ng m\u1edbi +3 \u2022 T\u1ea7ng th\u1ee7 l\u0129nh m\u1edbi +6");
        Isekai.say(serverPlayer, "\u00a76Qu\u00e0 ch\u01b0\u01a1ng \u2022 " + (10 + n * 5) + " xu v\u00e0 \u00e1nh sao" + (n == 4 ? " c\u00f9ng 2 H\u1ea1t sao" : "") + " \u00a77\u2022 \u0110i\u1ec3m d\u01b0 gi\u1eef sang ch\u01b0\u01a1ng sau.");
        if (Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.btn(serverPlayer, "Giao h\u00e0ng", "song", "S\u1ed5 h\u1ed9i", "menu");
        }
    }
}


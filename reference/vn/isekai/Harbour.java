/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Eclipse;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Retreat;
import vn.isekai.Voyage;

final class Harbour {
    Harbour() {
    }

    static void gain(ServerPlayer serverPlayer, int n, boolean bl, boolean bl2) {
        Journey journey = Isekai.book((Player)serverPlayer);
        Voyage.Gain gain = Voyage.earn(journey, n, bl, bl2);
        int n2 = gain.finished();
        if (bl2) {
            Isekai.say(serverPlayer, "\u00a7b\u2726 Gi\u1ea3i \u1ea5n \u2022 +4 \u0111i\u1ec3m B\u1ebfn Sao v\u00e0 2 Ng\u1ecdc bi\u1ec3n");
        }
        if (n2 >= 0) {
            Isekai.say(serverPlayer, "\u00a76\u2726 " + Voyage.PORT[n2] + "  \u00a7f" + Voyage.NOTE[n2]);
            Isekai.say(serverPlayer, "\u00a7b+" + Voyage.reward(n2) + " \u00e1nh sao \u2022 +" + (n2 == 5 ? 6 : 2) + " Ng\u1ecdc bi\u1ec3n" + (n2 == 5 ? " \u2022 +2 H\u1ea1t sao" : ""));
            Isekai.btn(serverPlayer, "B\u1ebfn Sao", "ben", "\u0110\u1ed5i ng\u1ecdc", "ngoc");
        } else if (n < 2) {
            Isekai.bar(serverPlayer, "\u00a7b" + Voyage.PORT[Voyage.port(journey)] + " \u2022 " + Voyage.current(journey) + "/" + Voyage.need(Voyage.port(journey)) + (String)(gain.extraCoin() > 0 ? "   \u00a76+" + gain.extraCoin() + " xu" : ""));
        }
    }

    static boolean handle(ServerPlayer serverPlayer, String string2) {
        boolean bl = Isekai.choose(string2, "uoc", 3);
        boolean bl2 = Isekai.choose(string2, "ngoc", 6);
        if (!(bl || bl2 || string2.equals("ben") || string2.equals("ngoc"))) {
            return false;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        if (!(!bl && !bl2 || Retreat.player(serverPlayer) && Isekai.val((Player)serverPlayer, "inside") == 0)) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y r\u1eddi th\u00e1p v\u00e0 v\u1ec1 ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
            return true;
        }
        if (bl) {
            int n = Voyage.choose(journey, string2.charAt(3) - 49);
            Isekai.say(serverPlayer, "\u00a7d\u2726 \u0110\u00e3 ch\u1ecdn " + Voyage.OATH[n] + ". C\u00f3 th\u1ec3 \u0111\u1ed5i mi\u1ec5n ph\u00ed khi \u1edf ngo\u00e0i th\u00e1p.");
            return true;
        }
        if (bl2) {
            int n = string2.charAt(4) - 49;
            if (Isekai.freeSlots(serverPlayer) < 1) {
                Isekai.say(serverPlayer, "\u00a7eC\u1ea7n \u00edt nh\u1ea5t 1 \u00f4 tr\u1ed1ng.");
            } else if (Voyage.buy(journey, n, string -> Isekai.cmd(serverPlayer, "give @s minecraft:" + string) > 0)) {
                Isekai.say(serverPlayer, "\u00a7b\u0110\u00e3 nh\u1eadn " + Voyage.GIFTS[n] + " \u2022 C\u00f2n " + Journey.fmt(journey.read("pearls")) + " Ng\u1ecdc bi\u1ec3n.");
            } else {
                Isekai.say(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ee7 ng\u1ecdc ho\u1eb7c ch\u01b0a giao \u0111\u01b0\u1ee3c qu\u00e0. S\u1ed1 d\u01b0 kh\u00f4ng \u0111\u1ed5i.");
            }
            return true;
        }
        if (string2.equals("ngoc")) {
            Isekai.say(serverPlayer, "\u00a7bNg\u1ecdc bi\u1ec3n \u2022 " + Journey.fmt(journey.read("pearls")));
            for (int i = 0; i < 6; i += 2) {
                Isekai.btn(serverPlayer, Voyage.GIFTS[i] + " \u2022 " + Voyage.PRICE[i], "ngoc" + (i + 1), Voyage.GIFTS[i + 1] + " \u2022 " + Voyage.PRICE[i + 1], "ngoc" + (i + 2));
            }
            Isekai.btn(serverPlayer, "B\u1ebfn Sao", "ben");
            return true;
        }
        int n = Voyage.port(journey);
        int n2 = Voyage.power(journey);
        Isekai.say(serverPlayer, "\u00a76B\u1ebeN SAO \u2022 V\u00f2ng " + Journey.fmt(journey.read("harbour").divide(Voyage.SIX).add(BigInteger.ONE)) + " \u00a7b" + Voyage.PORT[n] + " " + Voyage.current(journey) + "/" + Voyage.need(n));
        Isekai.say(serverPlayer, "\u00a77C\u00e2u c\u00e1 +1 \u2022 Giao \u0111\u01a1n +3 \u2022 T\u1ea7ng m\u1edbi +4 ho\u1eb7c boss +8 \u2022 T\u1ed5 \u0111\u1ed9i +1 \u2022 Gi\u1ea3i \u1ea5n +4");
        Isekai.say(serverPlayer, "\u00a7eL\u1eddi nguy\u1ec7n: " + Voyage.OATH[Voyage.oath(journey)] + " \u00a77\u2022 Mi\u1ec5n ph\u00ed \u0111\u1ed5i b\u00ean ngo\u00e0i th\u00e1p");
        Isekai.say(serverPlayer, "\u00a7fTi\u00ean phong +" + n2 + "% s\u00e1t th\u01b0\u01a1ng \u2022 H\u1ed9 m\u1ec7nh \u2212" + n2 + "% s\u00e1t th\u01b0\u01a1ng nh\u1eadn trong th\u00e1p");
        Isekai.say(serverPlayer, "\u00a7fAn c\u01b0 +" + n2 / 2 + " xu m\u1ed7i l\u01b0\u1ee3t c\u00e1, +" + n2 + " xu m\u1ed7i \u0111\u01a1n h\u00e0ng");
        Isekai.say(serverPlayer, "\u00a7b" + Journey.fmt(journey.read("pearls")) + " Ng\u1ecdc bi\u1ec3n \u2022 " + Journey.fmt(journey.read("eclipses")) + " t\u1ea7ng \u0111\u00e3 gi\u1ea3i \u1ea5n.");
        Isekai.btn(serverPlayer, "Ti\u00ean phong", "uoc1", "H\u1ed9 m\u1ec7nh", "uoc2", "An c\u01b0", "uoc3");
        Isekai.btn(serverPlayer, "\u0110\u1ed5i ng\u1ecdc", "ngoc", "Nhi\u1ec7m v\u1ee5", "hd", "S\u1ed5 h\u1ed9i", "menu");
        return true;
    }

    static void tick(Isekai.Room room, List<ServerPlayer> list) {
        Eclipse eclipse = room.eclipse;
        if (!Eclipse.eligible(room.plan, room.training) || room.chief == null || !room.chief.m_6084_() || room.chief.m_213877_()) {
            eclipse.stop();
            return;
        }
        int n = eclipse.pulse(room.plan);
        if (eclipse.timer == 5 || eclipse.timer == 2) {
            for (int[] nArray : Eclipse.lights(eclipse.signal)) {
                Isekai.at(list.get(0).m_284548_(), room, "particle minecraft:end_rod ~" + (int)nArray[0] + " ~0.3 ~" + (int)nArray[1] + " 0.24 0.3 0.24 0.01 9 normal @a[distance=..30]");
            }
        }
        if (eclipse.timer == 5) {
            Object object = list.iterator();
            while (object.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)object.next();
                Isekai.bar(serverPlayer, "\u00a76\u2726 Nh\u1eadt th\u1ef1c \u2022 " + Eclipse.LABEL[eclipse.signal] + " \u2022 5s");
                Isekai.cmd(serverPlayer, "playsound minecraft:block.amethyst_block.chime player @s ~ ~ ~ 0.6 0.75");
            }
        }
        if (n == 0) {
            return;
        }
        int n2 = 0;
        for (ServerPlayer serverPlayer : list) {
            if (Eclipse.safe(n, serverPlayer.m_146903_() - room.x, serverPlayer.m_146907_())) {
                ++n2;
                eclipse.attuned.add(Isekai.id((Entity)serverPlayer));
                Isekai.fx(serverPlayer, "regeneration", 4, 0);
                Isekai.bar(serverPlayer, "\u00a7b\u2726 \u0110\u00fang v\u1ecb tr\u00ed \u2022 H\u1ed3i m\u00e1u");
                continue;
            }
            Isekai.fx(serverPlayer, "slowness", 3, 0);
            Isekai.bar(serverPlayer, "\u00a7eCh\u1eadm ch\u00e2n \u2022 Th\u1eed l\u1ea1i \u1edf nh\u1ecbp sau");
        }
        room.spire.resolve(room, list, n2);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.rpgleveling.player.PlayerLevelData
 *  com.rpgleveling.player.PlayerLevelProvider
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import com.rpgleveling.player.PlayerLevelData;
import com.rpgleveling.player.PlayerLevelProvider;
import java.math.BigInteger;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Ascension;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Retreat;
import vn.isekai.Tale;

final class Chapter {
    Chapter() {
    }

    static void migrate(CompoundTag compoundTag) {
        compoundTag.m_128473_("memory");
        compoundTag.m_128473_("big_memory");
    }

    static int index(Journey journey) {
        return journey.read("scene").min(BigInteger.valueOf(8L)).intValue();
    }

    static int bonds(Journey journey) {
        return journey.read("guildDone").add(journey.read("harbour").multiply(BigInteger.valueOf(3L))).add(journey.read("contracts")).min(BigInteger.valueOf(999999L)).intValue();
    }

    static boolean decide(Journey journey, int n, int n2) {
        if (n != Chapter.index(journey) || n < 0 || n >= 8 || Chapter.bonds(journey) < Tale.NEED[n] || n2 < 0 || n2 > 1) {
            return false;
        }
        journey.add("scene", 1);
        journey.add("answers", n2 << n);
        journey.add("seeds", 2);
        journey.add("pearls", 3);
        return true;
    }

    static boolean handle(ServerPlayer serverPlayer, String string) {
        if (!Set.of("truyen", "album", "cap").contains(string) && !string.matches("tr[1-8][12]")) {
            return false;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        if (string.equals("cap")) {
            serverPlayer.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(playerLevelData -> {
                if (playerLevelData.getLevel() < 500) {
                    Isekai.say(serverPlayer, "\u00a7bC\u1ea5p " + playerLevelData.getLevel() + " \u2022 " + (long)playerLevelData.getXp() + "/" + (long)Math.ceil(PlayerLevelData.xpForNextLevel((int)playerLevelData.getLevel())) + " EXP");
                } else {
                    Ascension.start(journey, playerLevelData.getXp());
                    Isekai.say(serverPlayer, "\u00a7bC\u1ea5p " + Ascension.level(journey) + " \u2022 " + Journey.fmt(journey.read("ascXP")) + "/" + Journey.fmt(Ascension.need(journey.read("ascN"))) + " EXP");
                }
            });
            Isekai.say(serverPlayer, "\u00a77T\u1eeb 500, m\u1ed7i c\u1ea5p ti\u1ebfp theo th\u00eam 25 \u00e1nh sao v\u00e0 t\u0103ng s\u00e1t th\u01b0\u01a1ng trong th\u00e1p. B\u1ea3ng K gi\u1eef 500 c\u1ea5p n\u1ec1n.");
            return true;
        }
        if (string.equals("album")) {
            for (int i = 0; i < Chapter.index(journey); ++i) {
                Isekai.say(serverPlayer, "\u00a76" + Tale.NAME[i] + " \u00a7f" + Tale.SCENE[i] + " \u00a7b\u2192 " + (journey.read("answers").testBit(i) ? Tale.RIGHT[i] : Tale.LEFT[i]));
            }
            Isekai.btn(serverPlayer, "Ti\u1ebfp c\u00e2u chuy\u1ec7n", "truyen");
            return true;
        }
        if (!Retreat.player(serverPlayer) || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "\u00a77H\u00e3y tr\u1edf v\u1ec1 ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n ngo\u00e0i th\u00e1p.");
            return true;
        }
        if (string.startsWith("tr") && Chapter.decide(journey, string.charAt(2) - 49, string.charAt(3) - 49)) {
            Isekai.say(serverPlayer, "\u00a7d\u0110\u00e3 l\u01b0u l\u1ef1a ch\u1ecdn \u2022 +2 H\u1ea1t sao, +3 Ng\u1ecdc bi\u1ec3n");
        }
        int n = Chapter.index(journey);
        Isekai.say(serverPlayer, "\u00a7dDuy\u00ean " + Chapter.bonds(journey) + " \u00a77\u2022 1 m\u1ed7i vi\u1ec7c h\u1ed9i ho\u1eb7c nhi\u1ec7m v\u1ee5, 3 m\u1ed7i ch\u1eb7ng B\u1ebfn Sao");
        if (n > 0) {
            Isekai.say(serverPlayer, "\u00a77" + Tale.answer(n - 1, journey.read("answers").intValue()));
        }
        if (n == 8) {
            Isekai.say(serverPlayer, "\u00a76" + Tale.ending(journey.read("answers").intValue()) + " \u00a7f\u2022 T\u00e0u r\u1eddi b\u1ebfn. Ngo\u00e0i kia, chuy\u1ebfn phi\u00eau l\u01b0u c\u1ee7a b\u1ea1n v\u1eabn ti\u1ebfp t\u1ee5c.");
        } else if (Chapter.bonds(journey) < Tale.NEED[n]) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0\u01a1ng " + (n + 1) + " \u2022 " + Tale.NAME[n] + " \u2022 C\u1ea7n " + Tale.NEED[n] + " duy\u00ean");
        } else {
            Isekai.say(serverPlayer, "\u00a76" + (n + 1) + " \u2022 " + Tale.NAME[n] + " \u00a7f" + Tale.SCENE[n]);
            Isekai.btn(serverPlayer, Tale.LEFT[n], "tr" + (n + 1) + "1", Tale.RIGHT[n], "tr" + (n + 1) + "2");
        }
        Isekai.btn(serverPlayer, "\u0110\u1ecdc l\u1ea1i", "album", "Vi\u1ec7c h\u1ed9i", "ngay", "C\u1ea5p nh\u00e2n v\u1eadt", "cap");
        return true;
    }
}


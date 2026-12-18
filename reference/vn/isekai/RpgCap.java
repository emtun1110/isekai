/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.rpgleveling.network.NetworkHandler
 *  com.rpgleveling.player.PlayerLevelData
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import com.rpgleveling.network.NetworkHandler;
import com.rpgleveling.player.PlayerLevelData;
import java.math.BigInteger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Ascension;
import vn.isekai.Isekai;
import vn.isekai.Journey;

final class RpgCap {
    static final int CAP = 500;
    static final int OLD = 300;
    static final BigInteger ZERO = BigInteger.ZERO;
    static final BigInteger ONE = BigInteger.ONE;
    static final BigInteger OFFSET = BigInteger.valueOf(200L);

    RpgCap() {
    }

    static BigInteger oldNeed(BigInteger bigInteger) {
        return BigInteger.valueOf((long)Math.ceil(34.0 * Math.pow(300.0, 1.32))).add(bigInteger.multiply(BigInteger.valueOf(290L))).add(bigInteger.multiply(bigInteger.subtract(ONE)).divide(BigInteger.TWO));
    }

    static void login(ServerPlayer serverPlayer, PlayerLevelData playerLevelData) {
        if (!RpgCap.configured()) {
            Isekai.say(serverPlayer, "\u00a7cISEKAI \u2022 H\u00e3y \u0111\u1eb7t gi\u1edbi h\u1ea1n RPG l\u00e0 500. Ch\u01b0a chuy\u1ec3n h\u1ed3 s\u01a1 c\u0169.");
            return;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        if (RpgCap.upgrade(journey, playerLevelData)) {
            NetworkHandler.sync((ServerPlayer)serverPlayer);
        }
        if (playerLevelData.getLevel() >= 500) {
            Ascension.start(journey, playerLevelData.getXp());
        }
    }

    static boolean configured() {
        PlayerLevelData playerLevelData = new PlayerLevelData();
        playerLevelData.setLevel(501);
        return playerLevelData.getLevel() == 500;
    }

    static boolean upgrade(Journey journey, PlayerLevelData playerLevelData) {
        boolean bl;
        if (!RpgCap.configured()) {
            return false;
        }
        if (journey.read("rpg500").signum() != 0) {
            return false;
        }
        if (journey.read("asc").signum() == 0) {
            journey.save("rpg500", ONE);
            return false;
        }
        BigInteger bigInteger = journey.read("ascN");
        BigInteger bigInteger2 = journey.read("ascXP");
        BigInteger bigInteger3 = RpgCap.oldNeed(bigInteger);
        int n = 300 + bigInteger.min(OFFSET).intValue();
        double d = PlayerLevelData.xpForNextLevel((int)n);
        playerLevelData.setLevel(n);
        if (playerLevelData.getLevel() != n) {
            throw new IllegalStateException("Set config/rpgleveling/player.toml maxLevel = 500 before updating ISEKAI");
        }
        BigInteger bigInteger4 = bigInteger.subtract(OFFSET).max(ZERO);
        boolean bl2 = bl = n == 500;
        if (!bl) {
            double d2 = bigInteger2.doubleValue() / bigInteger3.doubleValue();
            playerLevelData.addXp(Math.min(Math.nextDown(d), d * d2));
        }
        journey.save("legacyAscBonus", bigInteger);
        journey.save("ascN", bigInteger4);
        journey.save("ascXP", bl ? bigInteger2.multiply(Ascension.need(bigInteger4)).divide(bigInteger3) : ZERO);
        journey.save("asc", bl ? ONE : ZERO);
        journey.save("rpg500", ONE);
        return true;
    }

    static BigInteger bonusRank(Journey journey, String string) {
        return journey.read(string).max(journey.read("legacyAscBonus"));
    }
}


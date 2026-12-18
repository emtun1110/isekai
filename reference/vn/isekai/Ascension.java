/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.math.BigInteger;
import vn.isekai.Journey;
import vn.isekai.RpgCap;

final class Ascension {
    static final BigInteger BASE = BigInteger.valueOf((long)Math.ceil(34.0 * Math.pow(500.0, 1.32)));

    Ascension() {
    }

    static BigInteger need(BigInteger bigInteger) {
        return BASE.add(bigInteger.multiply(BigInteger.valueOf(290L))).add(bigInteger.multiply(bigInteger.subtract(BigInteger.ONE)).divide(BigInteger.TWO));
    }

    static BigInteger total(BigInteger bigInteger) {
        BigInteger bigInteger2 = bigInteger.multiply(bigInteger.subtract(BigInteger.ONE));
        return bigInteger.multiply(BASE).add(bigInteger2.multiply(BigInteger.valueOf(145L))).add(bigInteger2.multiply(bigInteger.subtract(BigInteger.TWO)).divide(BigInteger.valueOf(6L)));
    }

    static BigInteger rank(BigInteger bigInteger) {
        BigInteger bigInteger2 = BigInteger.ZERO;
        BigInteger bigInteger3 = BigInteger.ONE.shiftLeft(bigInteger.bitLength() / 3 + 3);
        while (bigInteger3.subtract(bigInteger2).compareTo(BigInteger.ONE) > 0) {
            BigInteger bigInteger4 = bigInteger3.add(bigInteger2).shiftRight(1);
            if (Ascension.total(bigInteger4).compareTo(bigInteger) <= 0) {
                bigInteger2 = bigInteger4;
                continue;
            }
            bigInteger3 = bigInteger4;
        }
        return bigInteger2;
    }

    static void start(Journey journey, double d) {
        if (journey.read("asc").signum() != 0) {
            return;
        }
        journey.add("asc", 1);
        Ascension.give(journey, BigInteger.valueOf(Math.max(0L, (long)d)));
    }

    static BigInteger give(Journey journey, BigInteger bigInteger) {
        if (bigInteger.signum() < 0) {
            throw new IllegalArgumentException();
        }
        BigInteger bigInteger2 = journey.read("ascN");
        BigInteger bigInteger3 = journey.read("ascXP").add(bigInteger);
        BigInteger bigInteger4 = bigInteger2;
        if (bigInteger3.compareTo(Ascension.need(bigInteger2)) >= 0) {
            bigInteger3 = bigInteger3.add(Ascension.total(bigInteger2));
            bigInteger2 = Ascension.rank(bigInteger3);
            bigInteger3 = bigInteger3.subtract(Ascension.total(bigInteger2));
            journey.save("ascN", bigInteger2);
            journey.save("starlight", journey.stars().add(bigInteger2.subtract(bigInteger4).multiply(BigInteger.valueOf(25L))));
        }
        journey.save("ascXP", bigInteger3);
        return bigInteger2.subtract(bigInteger4);
    }

    static double bonus(Journey journey) {
        double d = RpgCap.bonusRank(journey, "ascN").min(BigInteger.valueOf(1000000000L)).doubleValue();
        return 0.25 * d / (d + 200.0);
    }

    static String level(Journey journey) {
        return journey.read("asc").signum() == 0 ? "" : Journey.fmt(BigInteger.valueOf(500L).add(journey.read("ascN")));
    }

    static int percent(Journey journey) {
        return Math.min(99, journey.read("ascXP").multiply(BigInteger.valueOf(100L)).divide(Ascension.need(journey.read("ascN"))).intValue());
    }
}


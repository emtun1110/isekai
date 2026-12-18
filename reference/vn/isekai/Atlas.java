/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.math.BigInteger;
import vn.isekai.Journey;

final class Atlas {
    static final BigInteger FIVE = BigInteger.valueOf(5L);
    static final String[] COUNTER = new String[]{"", "\u0110\u00e1nh g\u1ea7n trong 5 \u00f4", "\u0110\u00e1nh xa t\u1eeb 5 \u00f4", "\u0110\u1ee9ng ngo\u00e0i \u00f4 s\u00e1ng", "\u0110\u1ee9ng trong \u00f4 s\u00e1ng"};
    static final String[] NAME = new String[]{"D\u01b0 ch\u1ea5n", "T\u00e0n l\u1eeda", "S\u0103n sao", "L\u01b0\u1ee1i li\u1ec1m", "Su\u1ed1i b\u1ea1c", "Gi\u00f3 l\u1ed1c", "V\u1ecf ng\u1ecdc", "H\u1ed3i \u00e2m", "Tr\u1ea3m nguy\u1ec7t", "H\u1ed9 tinh", "Nh\u1eadt quang", "Tinh v\u00e2n"};
    static final String[] NOTE = new String[]{"+30% m\u1ed7i \u0111\u00f2n th\u1ee9 3", "+25% khi \u0111\u1ecbch tr\u00ean 70% m\u00e1u", "+18% n\u1ebfu c\u00e1ch \u0111\u1ecbch t\u1eeb 6 \u00f4", "+16% khi \u1edf trong \u00f4 s\u00e1ng", "H\u1ed3i 2 HP khi sang \u0111\u1ee3t", "K\u1ef9 n\u0103ng h\u1ed3i nhanh h\u01a1n 4s", "Gi\u1ea3m 15% \u0111\u00f2n \u0111\u00e1nh xa", "D\u00f9ng k\u1ef9 n\u0103ng h\u1ed3i 3 HP", "+30% khi boss c\u00f2n n\u1eeda m\u00e1u", "Gi\u1ea3m 15% s\u00e1t th\u01b0\u01a1ng t\u1eeb boss", "+16% khi ngo\u00e0i \u00f4 s\u00e1ng", "D\u00f9ng chi\u00eau t\u0103ng 35% l\u1ef1c 6s"};
    static final String[] GOAL = new String[]{"", "Th\u1eafng trong 100s", "Tr\u00fang t\u1ed1i \u0111a 3 \u0111\u00f2n", "D\u00f9ng k\u1ef9 n\u0103ng ngh\u1ec1", "K\u1ebft tr\u1eadn c\u00f2n \u226560% HP", "Gi\u1ea3i \u1ea5n ho\u1eb7c h\u1ea1 boss \u226415s"};
    static final String[] ROW = new String[]{"C\u00f4ng", "Tr\u1ee3", "Quy\u1ebft"};

    Atlas() {
    }

    static int pos(int n) {
        return n >>> 12 & 7;
    }

    static int rows(int n) {
        return 1 + Atlas.pos(n) / 2;
    }

    static int trial(int n) {
        return n >>> 15 & 7;
    }

    static int marks(int n) {
        return n >>> 18 & 7;
    }

    static int selected(int n, int n2) {
        return n >>> n2 * 2 & 3;
    }

    static int card(int n, int n2, int n3) {
        return n2 * 4 + ((n >>> 6 + n2 * 2 & 3) + n3 & 3);
    }

    static int active(int n, int n2) {
        return n2 < Atlas.rows(n) ? Atlas.card(n, n2, Atlas.selected(n, n2)) : -1;
    }

    static boolean valid(int n) {
        if (n >>> 21 != 0 || Atlas.pos(n) > 4 || Atlas.trial(n) > 5 || Atlas.marks(n) > Atlas.pos(n)) {
            return false;
        }
        for (int i = 0; i < 3; ++i) {
            if (Atlas.selected(n, i) <= 2) continue;
            return false;
        }
        return true;
    }

    static int plan(Journey journey) {
        int n;
        BigInteger[] bigIntegerArray = journey.depth().divideAndRemainder(FIVE);
        int n2 = bigIntegerArray[1].intValue();
        int n3 = bigIntegerArray[0].hashCode() * -1640531527;
        int n4 = (n3 ^ n3 >>> 16) & 0x3F;
        int n5 = journey.read("atlas").intValue() & 0x3F;
        for (n = 0; n < 3; ++n) {
            if (Atlas.selected(n5, n) != 3) continue;
            n5 &= ~(3 << 2 * n);
        }
        n = n2 == 4 && journey.depth().compareTo(BigInteger.valueOf(19L)) >= 0 ? 5 : 1 + Math.floorMod(bigIntegerArray[0].hashCode() + n2, 4);
        return n5 | n4 << 6 | n2 << 12 | n << 15 | Math.min(n2, journey.read("sigils").min(FIVE).intValue()) << 18;
    }

    static int mask(int n) {
        int n2 = 0;
        for (int i = 0; i < Atlas.rows(n); ++i) {
            n2 |= 1 << Atlas.active(n, i);
        }
        return n2;
    }

    static boolean select(Journey journey, int n, int n2) {
        int n3 = Atlas.plan(journey);
        if (n < 0 || n >= Atlas.rows(n3) || n2 < 0 || n2 >= 3) {
            return false;
        }
        journey.save("atlas", BigInteger.valueOf(n3 & 0x3F & ~(3 << n * 2) | n2 << n * 2));
        return true;
    }

    static Payout settle(Journey journey, int n, boolean bl) {
        int n2 = Atlas.marks(n) + (bl ? 1 : 0);
        int n3 = bl ? 3 : 0;
        int n4 = 0;
        int n5 = 0;
        if (Atlas.pos(n) == 4) {
            if (n2 >= 3) {
                n3 += 12;
                n5 = 2;
            }
            if (n2 == 5) {
                n3 += 13;
                n4 = 1;
                n5 += 2;
                journey.add("perfectRuns", 1);
            }
            journey.save("atlas", BigInteger.ZERO);
            journey.save("sigils", BigInteger.ZERO);
        } else {
            journey.save("sigils", BigInteger.valueOf(n2));
        }
        if (n3 > 0) {
            journey.add("starlight", n3);
        }
        if (n4 > 0) {
            journey.add("seeds", n4);
        }
        if (n5 > 0) {
            journey.add("pearls", n5);
        }
        return new Payout(n2, n3, n4, n5);
    }

    record Payout(int marks, int stars, int seeds, int pearls) {
    }

    static final class Run {
        final int map;
        final int bits;
        int strikes;
        int hits;
        int burst;
        boolean cast;

        Run(int n) {
            this.map = n;
            this.bits = Atlas.mask(n);
        }

        boolean has(int n) {
            return (this.bits & 1 << n) != 0;
        }

        void skill() {
            this.cast = true;
            if (this.has(11)) {
                this.burst = 120;
            }
        }

        double outgoing(boolean bl, boolean bl2, double d, float f) {
            ++this.strikes;
            return 1.0 + (this.has(0) && this.strikes % 3 == 0 ? 0.3 : (this.has(1) && f > 0.7f ? 0.25 : (this.has(2) && d >= 36.0 ? 0.18 : (this.has(3) && bl2 ? 0.16 : 0.0)))) + (this.has(8) && bl && (double)f <= 0.5 ? 0.3 : (this.has(10) && !bl2 ? 0.16 : (this.burst > 0 ? 0.35 : 0.0)));
        }

        double guard(boolean bl, boolean bl2) {
            return (this.has(6) && bl2 ? 0.85 : 1.0) * (this.has(9) && bl ? 0.85 : 1.0);
        }

        boolean success(int n, double d, boolean bl, int n2) {
            return switch (Atlas.trial(this.map)) {
                case 1 -> {
                    if (n <= 100) {
                        yield true;
                    }
                    yield false;
                }
                case 2 -> {
                    if (this.hits <= 3) {
                        yield true;
                    }
                    yield false;
                }
                case 3 -> this.cast;
                case 4 -> {
                    if (d >= 0.6) {
                        yield true;
                    }
                    yield false;
                }
                case 5 -> {
                    if (bl || n2 >= 0 && n2 <= 15) {
                        yield true;
                    }
                    yield false;
                }
                default -> false;
            };
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.network.FriendlyByteBuf;
import vn.isekai.Ascension;
import vn.isekai.Atlas;
import vn.isekai.Chapter;
import vn.isekai.Journey;
import vn.isekai.Spirits;
import vn.isekai.Tale;

final class Voyage {
    static final String[] PORT = new String[]{"B\u1ebfn thuy\u1ec1n", "V\u01b0\u1eddn \u0111om \u0111\u00f3m", "Qu\u00e1n tr\u1ecd", "\u0110\u00e0i thi\u00ean v\u0103n", "Th\u00e1p chu\u00f4ng", "H\u1ea3i \u0111\u0103ng"};
    static final String[] NOTE = new String[]{"M\u1ed9t chi\u1ebfc thuy\u1ec1n gi\u1ea5y tr\u00f4i ng\u01b0\u1ee3c d\u00f2ng. Tr\u00ean bu\u1ed3m c\u00f3 t\u00ean b\u1ea1n.", "\u0110om \u0111\u00f3m v\u1ebd l\u1ea1i ch\u00f2m sao \u0111\u1ea7u ti\u00ean b\u1ea1n t\u1eebng th\u1ea5y \u1edf qu\u00ea nh\u00e0.", "Yui gi\u1eef cho b\u1ea1n m\u1ed9t ch\u1ed7 ng\u1ed3i. Chi\u1ebfc gh\u1ebf b\u00ean c\u1ea1nh v\u1eabn c\u00f2n \u1ea5m.", "Qua \u1ed1ng k\u00ednh, b\u1ea1n th\u1ea5y ch\u00ednh m\u00ecnh \u0111ang \u0111\u1eb7t ch\u00e2n l\u00ean t\u1ea7ng \u0111\u1ea7u ti\u00ean.", "Chu\u00f4ng reo s\u00e1u l\u1ea7n. M\u1ed7i ti\u1ebfng g\u1ecdi v\u1ec1 m\u1ed9t l\u1eddi h\u1eb9n \u0111\u00e3 qu\u00ean.", "\u00c1nh \u0111\u00e8n r\u1ecdi sang b\u1edd b\u00ean kia. Ng\u01b0\u1eddi g\u00e1c b\u1ebfn v\u1eaby tay t\u1eeb xa."};
    static final String[] OATH = new String[]{"Ti\u00ean phong", "H\u1ed9 m\u1ec7nh", "An c\u01b0"};
    static final int FISH = 0;
    static final int ORDER = 1;
    static final int FLOOR = 2;
    static final int BOSS = 3;
    static final BigInteger SIX = BigInteger.valueOf(6L);
    static final int[] POINTS = new int[]{1, 3, 4, 8};
    static final String[] GIFTS = new String[]{"\u0110\u00e8n bi\u1ec3n \u00d74", "C\u00e2y anh \u0111\u00e0o \u00d74", "\u0110\u00e1 th\u1ea1ch anh \u00d716", "\u0110\u0129a nh\u1ea1c Relic", "V\u1ecf \u1ed1c anh v\u0169", "Th\u1ebb \u0111\u1eb7t t\u00ean"};
    static final String[] ITEMS = new String[]{"sea_lantern 4", "cherry_sapling 4", "quartz_block 16", "music_disc_relic", "nautilus_shell", "name_tag"};
    static final int[] PRICE = new int[]{3, 2, 3, 12, 6, 5};

    Voyage() {
    }

    static int port(Journey journey) {
        return journey.read("harbour").mod(SIX).intValue();
    }

    static int power(Journey journey) {
        return 4 + 2 * journey.read("harbour").min(BigInteger.valueOf(4L)).intValue();
    }

    static int oath(Journey journey) {
        return journey.read("oath").mod(BigInteger.valueOf(3L)).intValue();
    }

    static int need(int n) {
        return 20 + n * 4;
    }

    static int current(Journey journey) {
        return journey.read("lantern").min(BigInteger.valueOf(Voyage.need(Voyage.port(journey)) - 1)).intValue();
    }

    static int choose(Journey journey, int n) {
        if (n < 0 || n > 2) {
            throw new IllegalArgumentException();
        }
        journey.save("oath", BigInteger.valueOf(n));
        return n;
    }

    static double boost(Journey journey, int n) {
        return Voyage.oath(journey) == n ? (double)Voyage.power(journey) * 0.01 : 0.0;
    }

    static int reward(int n) {
        return 20 + 5 * n;
    }

    static Gain earn(Journey journey, int n, boolean bl, boolean bl2) {
        int n2;
        int n3;
        if (n < 0 || n >= POINTS.length) {
            throw new IllegalArgumentException();
        }
        int n4 = Voyage.port(journey);
        int n5 = POINTS[n] + (n >= 2 && bl ? 1 : 0) + (n == 3 && bl2 ? 4 : 0);
        int n6 = n3 = n < 2 && Voyage.oath(journey) == 2 ? Voyage.power(journey) / 2 * (n + 1) : 0;
        if (n3 > 0) {
            journey.add("coin", n3);
        }
        int n7 = Voyage.current(journey) + n5;
        int n8 = -1;
        int n9 = n2 = n == 3 && bl2 ? 2 : 0;
        if (bl2 && n == 3) {
            journey.add("eclipses", 1);
        }
        if (n7 >= Voyage.need(n4)) {
            n7 -= Voyage.need(n4);
            n8 = n4;
            journey.add("harbour", 1);
            journey.add("starlight", Voyage.reward(n4));
            n2 += n4 == 5 ? 6 : 2;
            if (n4 == 5) {
                journey.add("seeds", 2);
            }
        }
        if (n2 != 0) {
            journey.add("pearls", n2);
        }
        journey.save("lantern", BigInteger.valueOf(n7));
        return new Gain(n5, n3, n8, n2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean buy(Journey journey, int n, Delivery delivery) {
        if (n < 0 || n >= PRICE.length || journey.read("pearls").compareTo(BigInteger.valueOf(PRICE[n])) < 0) {
            return false;
        }
        journey.add("pearls", -PRICE[n]);
        boolean bl = false;
        try {
            boolean bl2 = bl = delivery.give(ITEMS[n]);
            return bl2;
        }
        finally {
            if (!bl) {
                journey.add("pearls", PRICE[n]);
            }
        }
    }

    static View view(Journey journey, int n, int n2) {
        return Voyage.view(journey, n, n2, 0);
    }

    static View view(Journey journey, int n, int n2, int n3) {
        BigInteger bigInteger = journey.read("harbour");
        BigInteger[] bigIntegerArray = bigInteger.divideAndRemainder(SIX);
        int n4 = bigIntegerArray[1].intValue();
        return new View(n4, journey.read("lantern").min(BigInteger.valueOf(Voyage.need(n4) - 1)).intValue(), Voyage.oath(journey), 4 + 2 * bigInteger.min(BigInteger.valueOf(4L)).intValue(), Spirits.small(journey, "pearls"), bigIntegerArray[0].add(BigInteger.ONE).min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue(), n, n2, journey.seals(), journey.stride(), journey.boon(), Ascension.level(journey), Ascension.level(journey).isEmpty() ? 0 : Ascension.percent(journey), Tale.pack(Chapter.index(journey), journey.read("answers").intValue(), Chapter.bonds(journey)), Atlas.plan(journey), n3);
    }

    record Gain(int points, int extraCoin, int finished, int pearls) {
    }

    static interface Delivery {
        public boolean give(String var1);
    }

    record View(int port, int points, int oath, int strength, int pearls, int season, int signal, int timer, int stamps, int milestone, int reward, String level, int percent, int story, int atlas, int hint) {
        static final View EMPTY = new View(0, 0, 0, 4, 0, 1, 0, 0, 0, 0, 0);

        View(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, String string, int n12, int n13) {
            this(n, n2, n3, n4, n5, n6, n7, n8, n9, n10, n11, string, n12, n13, 0, 0);
        }

        View(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11) {
            this(n, n2, n3, n4, n5, n6, n7, n8, n9, n10, n11, "", 0, 0);
        }

        View {
            if (n13 < 0 || n13 >>> 14 > 60 || (n13 >>> 2 & 0xF) > 8 || n12 < 0 || n12 > 99 || n < 0 || n >= 6 || n2 < 0 || n2 >= Voyage.need(n) || n3 < 0 || n3 >= 3 || n4 < 4 || n4 > 12 || n5 < 0 || n6 < 1 || !Atlas.valid(n14) || n15 < 0 || n15 > 26 || n7 < -8 || n7 > 8 || n8 < 0 || n8 > 5 || n9 < 0 || n9 > 255 || n10 < 0 || n10 > 4 || n11 < 0 || n11 > 2) {
                throw new IllegalArgumentException("Invalid voyage");
            }
        }

        void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(this.port);
            friendlyByteBuf.writeByte(this.points);
            friendlyByteBuf.writeByte(this.oath);
            friendlyByteBuf.writeByte(this.strength);
            friendlyByteBuf.m_130130_(this.pearls);
            friendlyByteBuf.m_130130_(this.season);
            friendlyByteBuf.writeByte(this.signal);
            friendlyByteBuf.writeByte(this.timer);
            friendlyByteBuf.writeByte(this.stamps);
            friendlyByteBuf.writeByte(this.milestone);
            friendlyByteBuf.writeByte(this.reward);
            friendlyByteBuf.m_130072_(this.level, 64);
            friendlyByteBuf.writeByte(this.percent);
            friendlyByteBuf.m_130130_(this.story);
            friendlyByteBuf.m_130130_(this.atlas);
            friendlyByteBuf.writeByte(this.hint);
        }

        static View read(FriendlyByteBuf friendlyByteBuf) {
            return new View(friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.readByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.m_130136_(64), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.readUnsignedByte());
        }
    }
}


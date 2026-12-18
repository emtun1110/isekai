/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

final class Hud110 {
    Hud110() {
    }

    static String hint(String string, int[] nArray) {
        int n = nArray[7];
        int n2 = nArray[8];
        if (n2 < 55) {
            return string;
        }
        if (n2 < 68) {
            return "C\u1ea7u Nam \u2022 /hoi md";
        }
        if (n2 > 109) {
            return "Th\u1ee7 th\u00e0nh \u2022 Tr\u1ee5 0, 115";
        }
        if (n < -25) {
            return "M\u00ea cung \u2022 3 \u1ea5n s\u00e0n";
        }
        if (n > 25) {
            return "N\u00f4ng tr\u1ea1i \u2022 Nh\u1ea5p lu\u1ed1ng";
        }
        return "T\u00e2n C\u1ea3ng \u2022 /hoi md";
    }
}


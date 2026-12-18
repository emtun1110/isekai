/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

final class Readout {
    static final String SEP = "~M1~";
    static int[] values = new int[37];

    Readout() {
    }

    static String plain(String string) {
        int n = string.lastIndexOf(SEP);
        return n < 0 ? string : string.substring(0, n);
    }

    static void accept(String string) {
        int[] nArray = new int[37];
        int n = string.lastIndexOf(SEP);
        if (n >= 0) {
            String[] stringArray = string.substring(n + 4).split(",", 38);
            try {
                for (int i = 0; i < nArray.length && i < stringArray.length; ++i) {
                    nArray[i] = Integer.parseInt(stringArray[i]);
                }
            }
            catch (NumberFormatException numberFormatException) {
                nArray = new int[37];
            }
        }
        values = nArray;
    }

    static String append(String string, int ... nArray) {
        StringBuilder stringBuilder = new StringBuilder(SEP);
        for (int n : nArray) {
            stringBuilder.append(n).append(',');
        }
        int n = Math.min(string.length(), Math.min(180, 640 - stringBuilder.length()));
        if (n > 0 && Character.isHighSurrogate(string.charAt(n - 1))) {
            --n;
        }
        return string.substring(0, Math.max(0, n)) + String.valueOf(stringBuilder);
    }

    static int get(int n) {
        return n < values.length ? values[n] : 0;
    }
}


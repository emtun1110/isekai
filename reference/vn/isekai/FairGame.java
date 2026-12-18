/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Archipelago;

final class FairGame {
    static final String[] NAMES = new String[]{"\u00a7c\u0110\u1ecf", "\u00a7eV\u00e0ng", "\u00a7aL\u1ee5c", "\u00a7bLam"};
    static final String[] AREAS = new String[]{"Chu\u00f4ng Gi\u00f3", "H\u1ed3 L\u01b0u Ly", "\u0110i\u1ec7n Nguy\u1ec7t", "M\u00e2y \u0110\u00e0o"};

    FairGame() {
    }

    static int note(int n, int n2) {
        return (new int[]{0, 2, 1, 3, 1})[(n2 + Math.floorMod(n, 5)) % 5] ^ Math.floorMod(n / 5, 4);
    }

    static String song(int n, int n2) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < 5; ++i) {
            if (i > 0) {
                stringBuilder.append(" \u00a77\u203a ");
            }
            stringBuilder.append(i < n2 ? "\u00a7a\u2713" : NAMES[FairGame.note(n, i)]);
        }
        return stringBuilder.toString();
    }

    static int zone(double d, double d2) {
        for (int i = 0; i < 3; ++i) {
            int[] nArray = Archipelago.FERRY[i];
            double d3 = Math.hypot(d - (double)nArray[0] - 0.5, d2 - (double)nArray[1] - 0.5);
            int n = i == 2 ? 12 : 11;
            if (!(d3 < (double)n)) continue;
            return i;
        }
        return 3;
    }

    static int gift(int n, int n2) {
        int n3 = 1 << n2;
        return (n & n3) != 0 ? 0 : ((n | n3) == 7 ? 5 : 1);
    }

    static class Round {
        int day;
        int notes;
        int fish;
        int step;
        long bite;
        long start;
        long lock;

        Round() {
        }

        boolean waiting(long l) {
            return this.bite > 0L && l < this.bite;
        }

        boolean hit(long l) {
            return this.bite > 0L && l >= this.bite && l <= this.bite + 36L;
        }

        void reset() {
            this.step = 0;
            this.fish = 0;
            this.notes = 0;
            this.start = 0L;
            this.bite = 0L;
        }

        boolean bell(int n, int n2) {
            int n3 = this.notes = FairGame.note(n, this.notes) == n2 ? this.notes + 1 : 0;
            if (this.notes == 5) {
                this.notes = 0;
                return true;
            }
            return false;
        }

        boolean reel(long l) {
            if (!this.hit(l)) {
                this.fish = 0;
                this.bite = 0L;
                return false;
            }
            this.bite = 0L;
            if (++this.fish < 3) {
                return false;
            }
            this.fish = 0;
            return true;
        }

        boolean run(int n, long l) {
            if (n != this.step || this.step > 0 && l - this.start > 600L) {
                return false;
            }
            if (this.step == 0) {
                this.start = l;
            }
            if (++this.step < 5) {
                return false;
            }
            this.step = 0;
            return true;
        }
    }
}


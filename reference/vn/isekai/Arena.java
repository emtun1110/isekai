/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Titan;

final class Arena {
    Arena() {
    }

    static boolean danger(int n, double d, double d2, double d3, double d4) {
        double d5 = d - d3;
        double d6 = d2 - d4;
        return Titan.unsafe(n, d, d2, d5 * d5 + d6 * d6);
    }

    static final class Route {
        int oldMove = -1;
        int oldX;
        int oldZ;
        double fromX;
        double fromZ;
        int toX;
        int toZ;
        int rebuilds;

        Route() {
        }

        double find(int n, double d, double d2, int n2, int n3) {
            if (n != this.oldMove || n2 != this.oldX || n3 != this.oldZ || Math.abs(this.fromX - d) > 0.25 || Math.abs(this.fromZ - d2) > 0.25) {
                this.oldMove = n;
                this.oldX = n2;
                this.oldZ = n3;
                this.fromX = d;
                this.fromZ = d2;
                ++this.rebuilds;
                double d3 = Double.MAX_VALUE;
                for (int i = -8; i <= 8; ++i) {
                    for (int j = -8; j <= 8; ++j) {
                        double d4 = (double)i - d;
                        double d5 = (double)j - d2;
                        double d6 = d4 * d4 + d5 * d5;
                        if (!(d6 < d3) || Arena.danger(n, i, j, n2, n3)) continue;
                        d3 = d6;
                        this.toX = i;
                        this.toZ = j;
                    }
                }
            }
            return Math.atan2((double)this.toX - d, d2 - (double)this.toZ);
        }
    }
}


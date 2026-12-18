/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.LinkedHashMap;
import java.util.Map;

final class District {
    final Map<V, String> blocks = new LinkedHashMap<V, String>();
    static final String wall = "calcite";
    static final String timber = "stripped_spruce_log";
    static final String gold = "gold_block";
    static final String light = "sea_lantern";
    static final String stone = "stone_bricks";
    static final String blue = "dark_prismarine";
    static final String brick = "bricks";
    static final String wood = "spruce_planks";
    static final String path = "polished_andesite";

    District() {
    }

    void fill(int n, int n2, int n3, int n4, int n5, int n6, String string) {
        for (int i = n; i <= n4; ++i) {
            for (int j = n2; j <= n5; ++j) {
                for (int k = n3; k <= n6; ++k) {
                    this.blocks.put(new V(i, j, k), string);
                }
            }
        }
    }

    void point(int n, int n2, int n3, String string) {
        this.fill(n, n2, n3, n, n2, n3, string);
    }

    void lamp(int n, int n2) {
        this.fill(n, 0, n2, n, 2, n2, timber);
        this.point(n, 3, n2, light);
        this.point(n, 4, n2, blue);
    }

    void hut(int n, int n2, int n3, String string, int n4) {
        int n5;
        this.fill(n - n3, -1, n2 - n3, n + n3, -1, n2 + n3, wood);
        for (n5 = -n3; n5 <= n3; ++n5) {
            for (int n6 : new int[]{-1, 1}) {
                for (int i = 0; i < 4; ++i) {
                    String string2;
                    String string3 = Math.abs(n5) == n3 ? timber : (string2 = i == 1 && Math.abs(n5) == n3 - 1 ? "light_blue_stained_glass" : wall);
                    if (n6 != n4 || n5 != 0 || i >= 3) {
                        this.point(n + n5, i, n2 + n6 * n3, string2);
                    }
                    this.point(n + n6 * n3, i, n2 + n5, string2);
                }
            }
        }
        for (n5 = 0; n5 <= n3; ++n5) {
            int n7 = n3 + 1 - n5;
            this.fill(n - n7, 4 + n5, n2 - n7, n + n7, 4 + n5, n2 + n7, string);
        }
        this.point(n, 5 + n3, n2, light);
        this.point(n, 3, n2 + n4 * n3, light);
        this.point(n - n3 + 1, 0, n2, "crafting_table");
        this.point(n + n3 - 1, 0, n2, "bookshelf");
        this.point(n, 0, n2 - n4 * (n3 - 1), "loom");
    }

    void stall(int n) {
        String string = (new String[]{"pink_wool", "cyan_wool", "yellow_wool"})[n - 1];
        this.fill(8, -1, 5, 14, -1, 10, wood);
        this.fill(10, -1, 2, 12, -1, 4, path);
        for (int n2 : new int[]{9, 13}) {
            for (int n3 : new int[]{6, 9}) {
                this.fill(n2, 0, n3, n2, 3, n3, timber);
            }
        }
        this.fill(9, 0, 6, 13, 0, 6, "chiseled_bookshelf");
        this.fill(10, 0, 9, 12, 0, 9, "bookshelf");
        for (int i = 8; i <= 14; ++i) {
            this.fill(i, 3, 5, i, 3, 10, i % 2 == 0 ? string : "white_wool");
        }
        this.fill(9, 4, 6, 13, 4, 9, string);
        this.point(9, 2, 5, light);
        this.point(13, 2, 5, light);
    }

    void estate(int n, int n2, int n3, int n4) {
        int n5;
        int n6;
        this.fill(-19, -1, -1, 19, -1, 1, path);
        this.fill(-1, -1, -23, 1, -1, 22, path);
        for (int n7 : new int[]{-4, 4}) {
            for (int n8 : new int[]{-3, 3}) {
                this.lamp(n7, n8);
            }
        }
        if (n >= 1) {
            this.hut(-11, -7, 4, "cherry_planks", 1);
            this.fill(-12, -1, -3, -10, -1, -2, path);
            this.point(-14, 0, -9, "cartography_table");
        }
        if (n >= 2) {
            this.hut(-21, -7, 3, blue, 1);
            this.fill(-22, -1, -3, -20, -1, 0, path);
            this.fill(-23, 0, -9, -19, 1, -9, "bookshelf");
        }
        if (n >= 3) {
            this.tower(-22, 6, 9);
            this.fill(-22, 4, -1, -6, 4, 1, "cherry_planks");
            for (int n7 : new int[]{-19, -15, -9, -6}) {
                for (int n8 : new int[]{-2, 2}) {
                    this.lamp(n7, n8);
                }
            }
        }
        for (n6 = 0; n6 < n2; ++n6) {
            n5 = -16 + 5 * n6;
            this.fill(n5 - 1, -1, 5, n5 + 1, -1, 11, "moss_block");
            for (int n9 : new int[]{6, 10}) {
                this.fill(n5, 0, n9, n5, 2, n9, "cherry_log");
                this.fill(n5 - 1, 3, n9 - 1, n5 + 1, 4, n9 + 1, "pink_wool");
                this.point(n5, 3, n9, light);
            }
        }
        this.hut(11, -7, 4, brick, 1);
        this.fill(10, -1, -3, 12, -1, -2, path);
        this.point(9, 0, -8, "smithing_table");
        if (n3 >= 2) {
            this.fill(16, 0, -8, 17, 9, -7, brick);
            this.fill(16, 7, -8, 17, 7, -7, light);
            this.hut(22, -7, 3, "cut_copper", 1);
            this.fill(20, -1, -3, 22, -1, 0, path);
        }
        if (n3 >= 3) {
            this.fill(19, 0, -2, 19, 10, -2, timber);
            this.fill(12, 10, -2, 23, 10, -2, timber);
            this.fill(13, 6, -2, 13, 9, -2, "chain");
            this.point(13, 5, -2, "raw_copper_block");
            this.point(19, 11, -2, light);
        }
        for (n6 = 0; n6 < n4; ++n6) {
            int n9;
            int n7;
            n5 = n6 % 2 == 0 ? -1 : 1;
            int n10 = n5 * (5 + 8 * (n6 / 2));
            n7 = n6 < 4 ? -19 : 18;
            int n11 = n6 < 4 ? 1 : -1;
            this.hut(n10, n7, 2, (new String[]{"warped_planks", "crimson_planks", "acacia_planks", "cherry_planks", blue, brick})[n6], n11);
            n9 = n7 + n11 * 4;
            this.fill(Math.min(0, n10), -1, n9, Math.max(0, n10), -1, n9, path);
            this.point(n10, -1, n9 - n11, path);
            this.lamp(n10 + n5 * 2, n9);
        }
    }

    void tower(int n, int n2, int n3) {
        for (int n4 : new int[]{-1, 1}) {
            this.fill(n + 2 * n4, 0, n2 - 2, n + 2 * n4, n3, n2 + 2, stone);
            this.fill(n - 2, 0, n2 + 2 * n4, n + 2, n3, n2 + 2 * n4, stone);
            for (int n5 : new int[]{-1, 1}) {
                this.fill(n + 2 * n4, 0, n2 + 2 * n5, n + 2 * n4, n3 + 1, n2 + 2 * n5, "deepslate_bricks");
                this.point(n + 2 * n4, n3 + 2, n2 + 2 * n5, light);
            }
        }
        this.fill(n - 2, n3, n2 - 2, n + 2, n3, n2 + 2, blue);
        for (int n4 : new int[]{-1, 1}) {
            this.point(n, n3 - 2, n2 + 2 * n4, light);
        }
        this.fill(n, n3 + 1, n2, n, n3 + 4, n2, timber);
        this.fill(n + 1, n3 + 3, n2, n + 3, n3 + 4, n2, "cyan_wool");
    }

    void keep(int n) {
        if (n < 1) {
            return;
        }
        this.fill(-2, -1, -15, 2, -1, 21, path);
        for (int n2 : new int[]{-1, 1}) {
            this.tower(n2 * 6, 11, 7);
            this.fill(n2 * 3, 0, 11, n2 * 3, 5, 11, stone);
            this.lamp(3 * n2, -5);
        }
        this.fill(-4, 5, 10, 4, 6, 12, blue);
        this.point(0, 5, 11, gold);
        this.hut(0, -11, 5, blue, 1);
        if (n >= 2) {
            for (int n2 : new int[]{-1, 1}) {
                this.tower(n2 * 16, -16, 10);
                this.tower(n2 * 16, 11, 9);
                this.fill(16 * n2, 0, -13, 16 * n2, 4, 8, stone);
                this.fill(Math.min(9 * n2, 13 * n2), 0, 11, Math.max(9 * n2, 13 * n2), 4, 11, stone);
                for (int i = -12; i <= 7; i += 3) {
                    this.point(16 * n2, 5, i, blue);
                }
            }
        }
        if (n >= 3) {
            this.fill(-13, 0, -16, 13, 5, -16, stone);
            for (int n2 : new int[]{-1, 1}) {
                this.tower(n2 * 10, -10, 13);
                this.hut(n2 * 10, 1, 3, "polished_blackstone_bricks", 1);
            }
            this.fill(-7, 11, -11, 7, 11, -11, gold);
            this.point(0, 12, -11, light);
        }
    }

    record V(int x, int y, int z) {
    }
}


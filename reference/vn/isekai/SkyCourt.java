/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Archipelago;

final class SkyCourt {
    final Archipelago a;
    final int s;
    final String wood = "dark_oak_planks";
    final String g = "gold_block";
    final String red = "stripped_mangrove_log";
    final String light = "ochre_froglight";
    final String iv = "calcite";
    final String teal = "dark_prismarine";
    final String ink = "deepslate_tiles";
    final String rose = "cherry_planks";

    SkyCourt(Archipelago archipelago, int n) {
        this.a = archipelago;
        this.s = n;
    }

    void b(int n, int n2, int n3, String string) {
        this.a.blocks.putIfAbsent(new Archipelago.P((27 + n) * this.s, n2, 20 + n3), string);
    }

    void col(int n, int n2, int n3, int n4, String string) {
        for (int i = n3; i <= n4; ++i) {
            this.b(n, i, n2, string);
        }
    }

    void deck() {
        int n;
        int n2;
        int n3;
        for (n3 = -7; n3 <= 7; ++n3) {
            for (n2 = -7; n2 <= 7; ++n2) {
                double d = Math.hypot(n3, n2);
                if (d > 7.55) continue;
                n = (int)(2.0 + (7.6 - d) * 0.92 + Math.sin(n3 * 2 + n2) * 0.76);
                for (int i = 1; i <= n; ++i) {
                    this.b(n3, -i, n2, i == n && (n3 + 2 * n2 & 7) == 0 ? "amethyst_block" : (i <= 2 ? "moss_block" : (i % 3 == 0 ? "tuff" : "smooth_basalt")));
                }
                this.b(n3, 0, n2, d >= 6.6 ? "dark_oak_planks" : (d < 1.0 ? "ochre_froglight" : (Math.abs(d - 3.0) < 0.45 || Math.abs(d - 5.0) < 0.38 ? (this.s < 0 ? "cherry_planks" : "dark_prismarine") : (Math.abs(n3) == Math.abs(n2) ? "calcite" : (this.s < 0 ? "birch_planks" : "smooth_quartz")))));
                if (!(d >= 6.6) || n3 > 0 && Math.abs(n2) <= 1 || n2 > 0 && Math.abs(n3) <= 1) continue;
                this.b(n3, 1, n2, "dark_oak_fence");
                if ((n3 + n2) % 4 != 0) continue;
                this.b(n3, 2, n2, "ochre_froglight");
                this.b(n3, 3, n2, "daylight_detector");
            }
        }
        for (n3 = 0; n3 < 2; ++n3) {
            for (n2 = 7; n2 <= 10; ++n2) {
                for (int i = -2; i <= 2; ++i) {
                    int n4 = n3 == 0 ? n2 : i;
                    int n5 = n = n3 == 0 ? i : n2;
                    this.b(n4, 0, n, Math.abs(i) == 2 ? "dark_oak_planks" : (i == 0 ? "cherry_planks" : "bamboo_planks"));
                    this.b(n4, -1, n, "stripped_dark_oak_log");
                    if (Math.abs(i) != 2) continue;
                    this.b(n4, 1, n, "dark_oak_fence");
                }
            }
        }
        for (int n4 : Archipelago.S) {
            this.b(8, 1, n4, "cherry_slab");
            this.b(9, 2, n4, "pink_carpet");
            this.b(10, 1, n4, "cherry_slab");
            this.b(n4, 1, 7, "cherry_slab");
            this.b(n4, 2, 8, "pink_carpet");
            this.b(n4, 1, 9, "cherry_slab");
        }
        this.a.blocks.remove(new Archipelago.P(36 * this.s, 1, 20), "dark_oak_fence");
        this.a.blocks.remove(new Archipelago.P(27 * this.s, 1, 28), "dark_oak_fence");
    }

    void pavilion() {
        int n;
        for (int n2 : Archipelago.S) {
            for (int n3 : Archipelago.S) {
                int n4;
                int n5 = n2 * 3;
                int n6 = n3 * 3;
                this.col(n5, n6, 1, 1, "deepslate_tiles");
                this.col(n5, n6, 2, 5, "stripped_mangrove_log");
                this.b(n5, 6, n6, "gold_block");
                this.b(n5 + n2, 5, n6, "dark_oak_planks");
                this.b(n5, 5, n6 + n3, "dark_oak_planks");
                this.b(n5 + n2, 4, n6 + n3, "ochre_froglight");
                for (n4 = -2; n4 <= 2; ++n4) {
                    this.b(n5, 6, n4, "stripped_mangrove_log");
                    this.b(n4, 6, n6, "stripped_mangrove_log");
                }
                for (n4 = 0; n4 < 3; ++n4) {
                    this.b(5 * n2, 6 + n4, 5 * n3, "pink_stained_glass");
                    this.b(5 * n2, 5 - n4, 5 * n3, n4 == 1 ? "ochre_froglight" : "cherry_planks");
                }
            }
        }
        for (n = 0; n < 2; ++n) {
            int n7 = 5 - n * 3;
            for (int i = -n7; i <= n7; ++i) {
                for (int n2 = -n7; n2 <= n7; ++n2) {
                    int n8 = Math.max(Math.abs(i), Math.abs(n2));
                    int n9 = Math.min(Math.abs(i), Math.abs(n2));
                    int n10 = 7 + n * 4 + (n7 - n8) / 2 + (n9 == n7 ? 1 : 0);
                    this.b(i, n10, n2, n8 == n7 ? (n9 == n7 ? "gold_block" : "dark_prismarine") : (n9 == n8 ? "dark_prismarine" : "deepslate_tiles"));
                    if (n8 == n7) {
                        this.b(i, n10 - 1, n2, "stripped_mangrove_log");
                    }
                    if (n != 0 || n8 != 1) continue;
                    this.b(i, 10, n2, n9 == 1 ? "stripped_mangrove_log" : "pink_stained_glass");
                }
            }
        }
        this.col(0, 0, 13, 14, "gold_block");
        this.b(0, 15, 0, "ochre_froglight");
        for (n = -2; n <= 2; ++n) {
            this.b(n, 1, -2, n == 0 ? "bookshelf" : "cherry_slab");
        }
        for (int n2 : Archipelago.S) {
            this.b(n2 * 2, 2, -2, "flower_pot");
            this.b(n2 * 2, 1, -4, "bookshelf");
        }
        this.col(0, 0, 4, 6, "chain");
        this.b(0, 3, 0, "ochre_froglight");
    }

    void orrery() {
        int n;
        int n2;
        for (n2 = 0; n2 < 128; ++n2) {
            double d = (double)n2 * Math.PI / 64.0;
            int n3 = (int)Math.round(5.0 * Math.cos(d));
            this.b(n3, 8 + n, -2, (n = (int)Math.round(5.0 * Math.sin(d))) == 0 || n3 == 0 ? "ochre_froglight" : (Math.abs(n3) == Math.abs(n) ? "gold_block" : "dark_prismarine"));
            this.b(n3, 8 + (int)Math.round((double)n * 0.5), (int)Math.round((double)n * 0.8) - 2, Math.abs(n) == 5 ? "ochre_froglight" : "cut_copper");
        }
        for (n2 = -2; n2 <= 2; ++n2) {
            for (int i = -2; i <= 2; ++i) {
                if (n2 * n2 + i * i > 5 || (n2 - 1) * (n2 - 1) + (i - 1) * (i - 1) <= 3) continue;
                this.b(n2, 8 + i, -2, (n2 + i) % 2 == 0 ? "pearlescent_froglight" : "calcite");
            }
        }
        for (int n3 : Archipelago.S) {
            for (int n4 : Archipelago.S) {
                this.col(n3 * 4, n4 * 4, 1, 2, "deepslate_tiles");
                this.col(n3 * 4, n4 * 4, 3, 5, "quartz_pillar");
                this.b(n3 * 4, 6, n4 * 4, "dark_prismarine");
                this.b(n3 * 4, 7, n4 * 4, "ochre_froglight");
                this.b(n3 * 4, 8, n4 * 4, "amethyst_block");
            }
            this.col(n3 * 2, -3, 1, 3, "dark_prismarine");
            this.b(n3 * 2, 4, -3, "ochre_froglight");
            for (n = 1; n <= 3; ++n) {
                this.b(n * n3, 1, -5, "dark_prismarine_slab");
            }
        }
        for (int i = -4; i <= 4; ++i) {
            this.b(i, 5 + Math.abs(i) / 2, 4, i % 2 == 0 ? "sea_lantern" : "gold_block");
        }
    }

    void addGate() {
        for (int n : Archipelago.S) {
            this.col(7, n * 2, 2, 5, "stripped_mangrove_log");
            this.b(7, 6, n * 2, "gold_block");
            this.b(7, 4, n, "ochre_froglight");
        }
        for (int i = -3; i <= 3; ++i) {
            this.b(7, 5, i, "dark_oak_planks");
            this.b(7, 6, i, "dark_prismarine");
            if (Math.abs(i) != 3) continue;
            this.b(7, 7, i, "gold_block");
        }
    }

    static void add(Archipelago archipelago) {
        for (int n : Archipelago.S) {
            SkyCourt skyCourt = new SkyCourt(archipelago, n);
            skyCourt.deck();
            skyCourt.addGate();
            if (n < 0) {
                skyCourt.pavilion();
                continue;
            }
            skyCourt.orrery();
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Album;
import vn.isekai.Spirits;

final class Pix {
    static final String[][] FACE = new String[][]{{"..a.....a..", "..aa...aa..", "..aaaaaaa..", ".aaaaaaaaa.", ".aawaaawaa.", ".awwwawwwa.", ".awxwwwxwa.", ".awwwgwwwa.", "..awwwwwa..", "...aagaa...", "..gg...gg.."}, {".gg.....gg.", ".agga.agga.", ".aagggggaa.", ".aaaaaaaaa.", "..aaaaaaa..", ".awwwwwwwa.", ".awxwwwxwa.", "..wwwxwww..", "...abbba...", "..abbbbba..", "..ww...ww.."}, {".....g.....", "....ggg....", "..aaagaaa..", ".aaaaaaaaa.", ".aawaaaaaa.", "aawaaaaaaaa", "aaaxaaaxaaa", "aapaaaaapaa", ".aaawwwaaa.", "..aaaaaaa..", ".aa.....aa."}, {".....w.....", "..w..g..w..", "g..ggggg..g", ".ggaaaaagg.", "..aaaaaaa..", ".aawawawaa.", ".aaxaaaxaa.", ".apwwwwwpa.", "..awwwwwa..", "...aggga...", "...a...a..."}, {"...g...g...", "..gag.gag..", "..aaaaaaa..", "..abababa..", ".aaaaaaaaa.", ".abaaaaaba.", ".abxaaaxba.", ".apwwwwwpa.", "..awwxwwa..", "...aaaaa...", "..aw...wa.."}, {".....g.....", "..g..g..g..", "..aaaaaaa..", ".aawaaaaaa.", ".awaaaaaaa.", ".aaaaaaaaa.", "aaaxaaaxaaa", ".gpaaaaapg.", ".aawwwwwaa.", "..aaaaaaa..", "..g.g.g.g.."}, {"..g.....g..", ".gag...gag.", ".gagggggag.", "..aaaaaaa..", ".aagaaagaa.", ".aaaaaaaaa.", ".awxwwwxwa.", ".awwwgwwwa.", "..awwwwwa..", ".g.aggga.g.", "..aa...aa.."}, {".....g.....", "...g.g.g...", "..gaagaag..", ".gaaaaaaag.", "gaawaaaaaag", ".awaaaaaaa.", ".aaxaaaxaa.", "gaapwwwpaag", ".gawwwwwag.", "..gaaaaag..", "...gg.gg..."}};

    Pix() {
    }

    static void draw(Album.Ink ink, int n, int n2, int n3, int n4, boolean bl) {
        if (n < 4) {
            ink.portrait(n, n2, n3, n4, bl);
            return;
        }
        String[] stringArray = FACE[n - 4];
        int n5 = n4 / 11;
        int n6 = (n4 - 11 * n5) / 2;
        for (int i = 0; i < 11; ++i) {
            String string = stringArray[i];
            int n7 = 0;
            while (n7 < 11) {
                char c = string.charAt(n7);
                int n8 = n7++;
                while (n7 < 11 && string.charAt(n7) == c) {
                    ++n7;
                }
                if (c == '.') continue;
                int n9 = switch (c) {
                    case 'g' -> -12702;
                    case 'x' -> -15461593;
                    case 'w' -> -68642;
                    case 'p' -> -227682;
                    case 'b' -> -9084535;
                    default -> Spirits.COLOR[n];
                };
                ink.box(n2 + n6 + n8 * n5, n3 + n6 + i * n5, (n7 - n8) * n5, bl && c == 'x' ? 1 : n5, n9, n9);
            }
        }
    }
}


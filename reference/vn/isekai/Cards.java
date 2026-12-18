/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Catalog;
import vn.isekai.DeskGuide;
import vn.isekai.Finder;
import vn.isekai.Lantern;
import vn.isekai.SmartDesk;
import vn.isekai.Style;

final class Cards {
    Cards() {
    }

    static Info describe(String string, String string2) {
        int n;
        String string3 = Finder.norm(string2);
        if (string.equals("mdport")) {
            return new Info(15, -6829825, "T\u00e2n C\u1ea3ng", "V\u1ec1 b\u1ebfn ph\u00e0, x\u00e2y l\u00e0ng v\u00e0 nh\u1eadt k\u00fd", "Quay v\u1ec1");
        }
        if (string.equals("mdptrade")) {
            return new Info(10, -12933, "\u0110\u1ed5i c\u00e1nh \u0111\u00e0o", "Xem tr\u01b0\u1edbc s\u1ed1 d\u01b0 \u2022 Ch\u01b0a tr\u1eeb xu", "5 xu");
        }
        if (string.startsWith("mdpok")) {
            return new Info(12, -12933, "X\u00e1c nh\u1eadn \u0111\u1ed5i", "Tr\u1eeb 5 xu T\u00e2n C\u1ea3ng, nh\u1eadn 1 c\u00e1nh \u0111\u00e0o", "\u0110\u1ed3ng \u00fd");
        }
        if (string.equals("mdplight")) {
            return new Info(17, -9771836, "Th\u1eafp \u0111\u00e8n l\u00e0ng", "C\u1ea7n 8 m\u1ed1c \u2022 T\u1ea1i qu\u1ea3ng tr\u01b0\u1eddng", "Mi\u1ec5n ph\u00ed");
        }
        if (string.equals("mdpcancel")) {
            return new Info(12, -27768, "H\u1ee7y giao d\u1ecbch", "Gi\u1eef nguy\u00ean s\u1ed1 d\u01b0", "H\u1ee7y");
        }
        if (string.matches("vb[bs][0-9]{1,3}_[0-9]+")) {
            int n2 = string.indexOf(95);
            int n3 = Integer.parseInt(string.substring(3, n2));
            n = Integer.parseInt(string.substring(n2 + 1));
            if (n3 < Catalog.ALL.length) {
                Catalog.Goods goods = Catalog.ALL[n3];
                boolean bl = string.startsWith("vbs");
                return new Info(10, bl ? -9771836 : -12933, (bl ? "B\u00e1n " : "Mua ") + goods.name() + " \u00d7" + n * goods.count(), n + " l\u00f4  \u2022  " + (String)(bl ? "Nh\u1eadn " + n * goods.sell() + " xu" : "Xem t\u1ed5ng ti\u1ec1n tr\u01b0\u1edbc khi x\u00e1c nh\u1eadn"), "B\u00e1o gi\u00e1");
            }
        }
        if (string.startsWith("vbok")) {
            return new Info(12, -12933, string2, "Th\u1ef1c hi\u1ec7n giao d\u1ecbch theo b\u00e1o gi\u00e1 \u1edf tr\u00ean", "\u0110\u1ed3ng \u00fd");
        }
        if (string.startsWith("vbopen")) {
            return new Info(4, -12933, "R\u01b0\u01a1ng " + string2, "Ki\u1ec3m tra s\u1ed1 r\u01b0\u01a1ng v\u00e0 ph\u1ea7n th\u01b0\u1edfng tr\u01b0\u1edbc khi m\u1edf", "M\u1edf");
        }
        if (string.startsWith("vbuse")) {
            return new Info(7, -6829825, string2, "Ki\u1ec3m tra th\u1ebb c\u1ea7n d\u00f9ng v\u00e0 hi\u1ec7u \u1ee9ng ph\u00eda tr\u00ean", "D\u00f9ng th\u1ebb");
        }
        if (string.startsWith("mdgame")) {
            return new Info(17, -9771836, string2, switch (string) {
                case "mdgame0" -> "Nh\u1eadn th\u01b0 c\u1ee7a Sora r\u1ed3i t\u00ecm hai ng\u01b0\u1eddi nh\u1eadn";
                case "mdgame1" -> "\u0110\u1ebfn Tr\u00e0, ch\u1ecdn ba v\u1ecb r\u1ed3i canh l\u00fac r\u00f3t";
                case "mdgame2" -> "G\u1eb7p M\u1ed9c v\u00e0 th\u1eafp \u0111\u1ee7 ch\u00edn \u00f4";
                case "mdgame3" -> "G\u1eb7p Lam Phong, ch\u1ea1m \u0111\u00e8n tr\u00ean boong";
                default -> "Ki\u1ec3m tra ti\u1ebfn \u0111\u1ed9 trong nh\u1eadt tr\u00ecnh";
            }, "Ho\u1ea1t \u0111\u1ed9ng");
        }
        if (string.startsWith("mdrest")) {
            return new Info(22, -27768, string2, "D\u1eebng ch\u00e2n c\u00f9ng ng\u01b0\u1eddi b\u1ea1n n\u00e0y m\u1ed9t l\u1ea7n m\u1ed7i ng\u00e0y", "Tr\u00f2 chuy\u1ec7n");
        }
        if (string.startsWith("mdpair")) {
            return new Info(7, -27768, string2, "G\u1eb7p hai c\u01b0 d\u00e2n v\u00e0 gh\u00e9 \u0111i\u1ec3m \u0111\u00f3ng d\u1ea5u trong ng\u00e0y", "B\u1ea1n \u0111\u1ea3o");
        }
        if (string.equals("mdhours")) {
            return new Info(14, -12933, string2, "Xem c\u00f4ng vi\u1ec7c v\u00e0 \u0111\u1ecba ch\u1ec9 c\u1ee7a 10 c\u01b0 d\u00e2n", "L\u1ecbch \u0111\u1ea3o");
        }
        if (string.startsWith("mdtrail")) {
            return new Info(15, -9771836, string2, "T\u00ecm ba \u0111\u1ecba \u0111i\u1ec3m trong ng\u00e0y \u0111\u1ec3 nh\u1eadn 3 c\u00e1nh \u0111\u00e0o", "D\u1ea5u ch\u00e2n");
        }
        if (string.startsWith("mde")) {
            return new Info(7, -27768, string2, string.startsWith("mdep") ? "\u0110\u1ed1i chi\u1ebfu hai l\u1eddi k\u1ec3 r\u1ed3i ch\u1ecdn c\u00e1ch gi\u1ea3i" : (string.startsWith("mdey") ? "K\u1ebft th\u00fac n\u00e0y s\u1ebd \u0111\u01b0\u1ee3c l\u01b0u v\u0129nh vi\u1ec5n" : "G\u1eb7p c\u01b0 d\u00e2n v\u00e0 t\u00ecm l\u1ea1i b\u1ee9c th\u01b0 c\u1ee7a m\u1eb9 Sora"), "Th\u01b0 t\u1eeb tr\u1eddi");
        }
        return switch (string) {
            case "vbfree" -> new Info(4, -9771836, string2.contains("\u0110\u00e3") ? "\u0110\u00e3 nh\u1eadn v\u00e9 h\u00f4m nay" : "Nh\u1eadn 1 v\u00e9 th\u01b0\u1eddng", "M\u1ed7i ng\u00e0y m\u1ed9t l\u1ea7n \u2022 D\u00f9ng \u1edf v\u00f2ng quay th\u01b0\u1eddng", string2.contains("\u0110\u00e3") ? "\u0110\u00e3 nh\u1eadn" : "Mi\u1ec5n ph\u00ed");
            case "vbtk0" -> new Info(20, -6829825, "Mua 1 v\u00e9 th\u01b0\u1eddng", "D\u00f9ng cho m\u1ed9t l\u01b0\u1ee3t quay th\u01b0\u1eddng", "100 xu");
            case "vbtk1" -> new Info(5, -12933, "Mua 1 v\u00e9 cao c\u1ea5p", "D\u00f9ng cho m\u1ed9t l\u01b0\u1ee3t quay cao c\u1ea5p", "350 xu");
            case "vqmm" -> new Info(21, -2903041, "V\u00f2ng quay may m\u1eafn", "Ch\u1ecdn lo\u1ea1i v\u00e9, xem t\u1ef7 l\u1ec7 v\u00e0 l\u1ecbch s\u1eed quay", "VQMM");
            case "vbticket" -> new Info(20, -12933, "Nh\u1eadn ho\u1eb7c mua v\u00e9", "Nh\u1eadn v\u00e9 ng\u00e0y mi\u1ec5n ph\u00ed ho\u1eb7c \u0111\u1ed5i xu l\u1ea5y v\u00e9", "Qu\u1ea7y v\u00e9");
            case "vbspin0", "vbspin1" -> new Info(21, -12933, string2, string.endsWith("1") ? "C\u1ea7n m\u1ed9t v\u00e9 cao c\u1ea5p" : "C\u1ea7n m\u1ed9t v\u00e9 th\u01b0\u1eddng", "Quay");
            case "vbbag" -> new Info(4, -12933, "Kho qu\u00e0", "Ki\u1ec3m tra v\u00e9, th\u1ebb v\u00e0 c\u00e1c r\u01b0\u01a1ng \u0111ang gi\u1eef", "M\u1edf kho");
            case "vbchance" -> new Info(8, -6829825, "T\u1ef7 l\u1ec7 ph\u1ea7n th\u01b0\u1edfng", "Xem c\u01a1 h\u1ed9i nh\u1eadn qu\u00e0 tr\u01b0\u1edbc khi ch\u1ecdn v\u00e9", "Tra c\u1ee9u");
            case "vbcards" -> new Info(7, -6829825, "B\u1ed9 th\u1ebb", "Tri\u1ec7u h\u1ed3i, k\u1ef9 n\u0103ng v\u00e0 trang b\u1ecb", "Xem th\u1ebb");
            case "vbboxes" -> new Info(4, -12933, "R\u01b0\u01a1ng may m\u1eafn", "Xem r\u01b0\u01a1ng g\u1ed7, b\u1ea1c v\u00e0 sao", "Xem kho");
            case "md" -> new Info(7, -9771836, "Nh\u1eadt tr\u00ecnh M\u00e2y \u0110\u00e0o", "Th\u01b0 t\u1eeb tr\u1eddi, D\u1ea5u ch\u00e2n, 5 vi\u1ec7c v\u00e0 qu\u00e0", "M\u1edf s\u1ed5");
            case "mdfriends" -> new Info(2, -27768, "S\u1ed5 b\u1ea1n", "Xem tim, \u0111\u1ecba \u0111i\u1ec3m v\u00e0 ng\u01b0\u1eddi ch\u01b0a g\u1eb7p", "C\u01b0 d\u00e2n");
            case "mdstory" -> new Info(8, -12933, "Truy\u1ec7n \u0111\u1ea3o", "Ki\u1ec3m tra \u0111i\u1ec1u ki\u1ec7n \u0111\u1ecdc ch\u01b0\u01a1ng ti\u1ebfp theo", "4 ch\u01b0\u01a1ng");
            case "mdshop" -> new Info(17, -27768, "\u0110\u1ed5i c\u00e1nh \u0111\u00e0o", "Xem qu\u00e0 v\u00e0 s\u1ed1 c\u00e1nh hoa c\u1ea7n d\u00f9ng", "Qu\u00e0 \u0111\u1ea3o");
            case "ve" -> new Info(15, -27768, string2, "R\u1eddi khu v\u1ef1c hi\u1ec7n t\u1ea1i \u2022 Ki\u1ec3m tra ti\u1ebfn \u0111\u1ed9 tr\u01b0\u1edbc", "R\u1eddi \u0111i");
            default -> {
                if (string3.contains("huy")) {
                    yield new Info(12, -27768, string2, "B\u1ecf l\u1ef1a ch\u1ecdn hi\u1ec7n t\u1ea1i", "H\u1ee7y");
                }
                if (DeskGuide.TIPS.containsKey(string)) {
                    yield new Info(Style.icon(string), -6829825, string2, DeskGuide.TIPS.get(string), "Chi ti\u1ebft");
                }
                if (string.startsWith("mdsay")) {
                    yield new Info(22, -27768, string2, "Nghe c\u00e2u tr\u1ea3 l\u1eddi c\u1ee7a ng\u01b0\u1eddi b\u1ea1n b\u00ean c\u1ea1nh", "Tr\u00f2 chuy\u1ec7n");
                }
                if (string.startsWith("mdquiz")) {
                    yield new Info(13, -12933, string2, "Ch\u1ecdn \u0111\u00e1p \u00e1n cho c\u00e2u \u0111\u1ed1 c\u1ee7a c\u01b0 d\u00e2n", "Tr\u1ea3 l\u1eddi");
                }
                if (string.startsWith("vbp")) {
                    yield new Info(8, -6829825, string2, "\u0110\u1ed1i chi\u1ebfu gi\u00e1 t\u1eebng ng\u00e0y c\u1ee7a m\u00f3n n\u00e0y", "L\u1ecbch s\u1eed");
                }
                int v2 = string3.contains("boss") ? 16 : (string3.contains("nghe") ? 1 : (string3.contains("ruong") || string3.contains("qua") ? 4 : (string3.contains("bang") ? 5 : (string3.contains("dao") ? 6 : (string3.contains("thu") ? 9 : (string3.contains("xu") ? 10 : (string3.contains("trang bi") ? 18 : (string3.contains("thap") ? 3 : (n = string3.contains("nha") ? 15 : Style.icon(string))))))))));
                yield new Info(n, n == 10 ? -12933 : (n == 16 ? -27768 : (n == 19 ? -6829825 : -9771836)), string2, "", n == 10 ? "Giao d\u1ecbch" : (n == 16 ? "Th\u1eed th\u00e1ch" : (n == 4 ? "Ph\u1ea7n th\u01b0\u1edfng" : (n == 6 ? "\u0110i\u1ec3m \u0111\u1ebfn" : (n == 9 ? "\u0110\u1ed3ng h\u00e0nh" : "Ch\u1ecdn")))));
            }
        };
    }

    static void row(SmartDesk smartDesk, String string, String string2, int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
        boolean bl2;
        Info info = Cards.describe(string, string2);
        int n7 = info.color;
        boolean bl3 = Lantern.hot(smartDesk, n, n2, n3, n4);
        smartDesk.button(string, "", n, n2, n3, n4, n7, -1, false);
        smartDesk.box(n, n2, n3, n4, bl3 ? -14662054 : -15390659);
        smartDesk.box(n, n2 + 2, 2, n4 - 4, n7);
        smartDesk.box(n + 5, n2 + 2, 20, 19, -16049877);
        Style.glyph(smartDesk, info.icon, n + 8, n2 + 5, n7, 2);
        int n8 = Math.min(76, 12 + info.badge.length() * 6);
        boolean bl4 = bl2 = !info.desc.isEmpty();
        if (!bl2 && string2.length() * 6 > n3 - n8 - 38) {
            smartDesk.line(string2, n + 30, n2, n3 - 35);
            return;
        }
        smartDesk.label(info.name, n + 30, n2 + (bl2 ? 2 : 7), n3 - n8 - 38, -722689);
        if (bl2) {
            smartDesk.label(info.desc, n + 30, n2 + 13, n3 - 34, -4797992);
        }
        smartDesk.box(n + n3 - n8 - 4, n2 + 1, n8, 11, -16049877);
        smartDesk.label(info.badge, n + n3 - n8, n2 + 2, n8 - 3, n7);
    }

    record Info(int icon, int color, String name, String desc, String badge) {
    }
}


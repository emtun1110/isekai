/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vn.isekai.Catalog;
import vn.isekai.Economy;
import vn.isekai.Finder;
import vn.isekai.Lantern;
import vn.isekai.SmartDesk;
import vn.isekai.Style;
import vn.isekai.Uses;

final class Boutique {
    static final Map<SmartDesk, View> views = new WeakHashMap<SmartDesk, View>();
    static final String[] cmd = new String[]{"~9", "vqmm", "vbticket", "vbcards", "vbboxes", "vbbag", "night", "~mktprice", "vb", "scgear", "scmoney", "farm", "sctravel", "zm", "shop"};
    static final String[] labels = new String[]{"Danh m\u1ee5c", "VQMM", "Nh\u1eadn v\u00e9", "D\u00f9ng th\u1ebb", "M\u1edf r\u01b0\u01a1ng", "Kho qu\u00e0", "Ch\u1ee3 \u0111en", "\u0110\u1eb7t gi\u00e1", "\u0110\u1eb7c bi\u1ec7t", "R\u00e8n \u0111\u1ed3", "Ch\u1ee3 & v\u00ed", "N\u00f4ng s\u1ea3n", "Th\u1ebf gi\u1edbi", "K\u00fd g\u1eedi", "Qu\u1ea7y c\u0169"};
    static final String[] tips = new String[]{"T\u00ecm v\u00e0 mua theo l\u00f4, xem gi\u00e1 7 ng\u00e0y.", "Quay th\u01b0\u1eddng ho\u1eb7c cao c\u1ea5p, xem t\u1ef7 l\u1ec7.", "Nh\u1eadn v\u00e9 ng\u00e0y ho\u1eb7c \u0111\u1ed5i xu l\u1ea5y v\u00e9.", "Tri\u1ec7u h\u1ed3i, trang b\u1ecb v\u00e0 k\u1ef9 n\u0103ng.", "Xem t\u1ef7 l\u1ec7 r\u1ed3i ch\u1ecdn g\u1ed7, b\u1ea1c ho\u1eb7c sao.", "Ki\u1ec3m k\u00ea v\u00e9, th\u1ebb v\u00e0 r\u01b0\u01a1ng.", "L\u1eadt th\u1ebb \u1edf ch\u1ee3 \u0111\u00eam.", "G\u00f5 gi\u00e1 k\u00fd g\u1eedi m\u00f3n th\u00e1p c\u1ea7m tay.", "Ngh\u1ec1, th\u00fa, bang, boss, s\u1ef1 ki\u1ec7n v\u00e0 gian ri\u00eang.", "Gia c\u1ed1 v\u00e0 n\u00e2ng c\u1ea5p trang b\u1ecb.", "Ng\u00e2n h\u00e0ng v\u00e0 giao d\u1ecbch ng\u01b0\u1eddi ch\u01a1i.", "Thu mua n\u00f4ng s\u1ea3n theo quy t\u1eafc c\u0169.", "Nhi\u1ec7m v\u1ee5 v\u00e0 \u0111i\u1ec3m \u0111\u1ebfn.", "Xem ch\u1ee3 v\u00e0 qu\u1ea3n l\u00fd m\u00f3n \u0111\u00e3 \u0111\u0103ng.", "M\u1edf s\u00e1u qu\u1ea7y g\u1ed1c v\u00e0 c\u00e1c d\u1ecbch v\u1ee5."};
    static final int[] icons = new int[]{11, 14, 10, 7, 4, 8, 13, 10, 15, 1, 5, 17, 6, 18, 11};
    static final Map<Integer, ItemStack> pictures = new HashMap<Integer, ItemStack>();
    static final int[] colors = new int[]{-14264712, -14587801, -7320526, -10534521, -14322600, -8239517, -12295546, -6790630};
    static final List<int[]> disc = new ArrayList<int[]>();

    Boutique() {
    }

    static View view(SmartDesk smartDesk2) {
        return views.computeIfAbsent(smartDesk2, smartDesk -> new View());
    }

    static List<Catalog.Goods> goods(View view) {
        if (view.list == null) {
            ArrayList<Catalog.Goods> arrayList = new ArrayList<Catalog.Goods>();
            String string = Finder.norm(view.query);
            for (Catalog.Goods goods2 : Catalog.ALL) {
                if (view.group >= 0 && goods2.group() != view.group || view.sell && goods2.sell() <= 0 || !string.isEmpty() && !Finder.norm(goods2.name() + " " + goods2.key()).contains(string)) continue;
                arrayList.add(goods2);
            }
            Comparator<Catalog.Goods> comparator = Comparator.comparingInt(goods -> view.sell ? goods.sell() : goods.price());
            if (view.sort > 0) {
                arrayList.sort((Comparator<Catalog.Goods>)(view.sort == 1 ? comparator : (view.sort == 2 ? comparator.reversed() : Comparator.comparing(goods -> Finder.norm(goods.name())))));
            }
            view.list = arrayList;
        }
        return view.list;
    }

    static void reset(SmartDesk smartDesk, View view) {
        view.page = 0;
        view.list = null;
        smartDesk.zones.clear();
    }

    static boolean type(SmartDesk smartDesk, int n) {
        View view = Boutique.view(smartDesk);
        if (Lantern.state((SmartDesk)smartDesk).tab == 10) {
            if (!(n < 48 || n > 57 || view.price.length() >= 6 || n == 48 && view.price.isEmpty())) {
                view.price = view.price + (char)n;
            }
        } else if (view.query.length() < 26 && (Character.isLetterOrDigit(n) || n == 32 || Character.getType(n) == 6 || n == 95)) {
            view.query = view.query + (char)n;
        }
        Boutique.reset(smartDesk, view);
        return true;
    }

    static boolean key(SmartDesk smartDesk, int n) {
        boolean bl;
        View view = Boutique.view(smartDesk);
        boolean bl2 = bl = Lantern.state((SmartDesk)smartDesk).tab == 10;
        if (n == 259 || n == 261) {
            String string;
            String string2 = bl ? view.price : view.query;
            String string3 = string = n == 261 ? "" : string2.substring(0, Math.max(0, string2.length() - 1));
            if (bl) {
                view.price = string;
            } else {
                view.query = string;
            }
            Boutique.reset(smartDesk, view);
            return true;
        }
        if (n == 257 || n == 335) {
            if (bl) {
                Boutique.click(smartDesk, Lantern.state(smartDesk), "~mktpost");
            } else {
                List<Catalog.Goods> list = Boutique.goods(view);
                if (!list.isEmpty()) {
                    smartDesk.act("vbi" + list.get(Math.floorMod(view.page, (list.size() + 5) / 6) * 6).id());
                }
            }
            return true;
        }
        if (!(bl || n != 262 && n != 263)) {
            view.page = view.page + (n == 262 ? 1 : -1);
            smartDesk.zones.clear();
            return true;
        }
        return false;
    }

    static void click(SmartDesk smartDesk, Lantern.State state, String string) {
        View view = Boutique.view(smartDesk);
        switch (string) {
            case "~mktprice": {
                state.tab = 10;
                view.price = "";
                break;
            }
            case "~mktpost": {
                if (state.tab == 10 && view.price.matches("[1-9][0-9]{2,5}")) {
                    smartDesk.act("zmpostp" + view.price);
                }
                return;
            }
            case "~mktsort": {
                view.sort = (view.sort + 1) % 4;
                break;
            }
            case "~mktsell": {
                view.sell = !view.sell;
                break;
            }
            case "~mktclear": {
                view.query = "";
                view.group = -1;
                view.sell = false;
                view.sort = 0;
                break;
            }
            case "~mktprev": 
            case "~mktnext": {
                view.page = view.page + (string.endsWith("prev") ? -1 : 1);
                return;
            }
            case "~mktleft": 
            case "~mktright": {
                view.group = Math.floorMod(view.group + (string.endsWith("left") ? 0 : 2), Catalog.GROUP.length + 1) - 1;
            }
        }
        Boutique.reset(smartDesk, view);
    }

    static void show(SmartDesk smartDesk, Lantern.State state) {
        int n2 = smartDesk.w;
        View view = Boutique.view(smartDesk);
        if (state.tab == 8) {
            state.hint = "V\u1ea1n B\u1ea3o  /  R\u00ea chu\u1ed9t l\u00ean m\u1ee5c c\u1ea7n xem.";
            int n3 = (n2 - 24) / 3;
            for (int i = 0; i < cmd.length; ++i) {
                int n4 = smartDesk.x + 9 + i % 3 * (n3 + 3);
                int n5 = smartDesk.y + 48 + i / 3 * 26;
                int n6 = i < 3 ? -12933 : (i < 6 ? -9771836 : (i < 9 ? -27768 : -6829825));
                boolean bl = Lantern.hot(smartDesk, n4, n5, n3, 23);
                smartDesk.button(cmd[i], "", n4, n5, n3, 23, n6, -1, false);
                smartDesk.box(n4, n5, n3, 23, bl ? -13611162 : -15192510);
                Style.glyph(smartDesk, i == 1 ? 21 : (i == 2 ? 20 : icons[i]), n4 + 6, n5 + 8, n6, 1);
                smartDesk.box(n4, n5 + 4, 2, 15, n6);
                smartDesk.label(labels[i], n4 + 19, n5 + 7, n3 - 22, bl ? n6 : -722689);
                if (!bl) continue;
                state.hint = tips[i];
            }
            return;
        }
        if (state.tab == 10) {
            Lantern.status(smartDesk, "K\u00fd g\u1eedi  /  C\u1ea7m m\u00f3n \u0111\u1ed3 th\u00e1p \u1edf tay ch\u00ednh", -12933);
            smartDesk.label("G\u00f5 gi\u00e1 t\u1eeb 100 \u0111\u1ebfn 999.999 xu \u2022 Ph\u00ed 5%", smartDesk.x + 14, smartDesk.y + 77, n2 - 28, -722689);
            smartDesk.box(smartDesk.x + 10, smartDesk.y + 94, n2 - 20, 27, -15255477);
            smartDesk.label(view.price + "|  xu", smartDesk.x + 18, smartDesk.y + 103, n2 - 36, -9771836);
            if (view.price.length() >= 3) {
                int n7 = Integer.parseInt(view.price);
                smartDesk.label("Gi\u00e1 \u0111\u0103ng " + n7 + " xu \u2022 Xem l\u1ea1i tr\u01b0\u1edbc khi x\u00e1c nh\u1eadn", smartDesk.x + 14, smartDesk.y + 129, n2 - 28, -12933);
            }
            Lantern.chip(smartDesk, 9, 149, 92, 24, "~8", "Tr\u1edf v\u1ec1", -6829825, false);
            if (view.price.length() >= 3) {
                Lantern.chip(smartDesk, 106, 149, n2 - 115, 24, "~mktpost", "Xem tr\u01b0\u1edbc", -9771836, true);
            }
            state.hint = "Backspace x\u00f3a s\u1ed1 \u2022 Delete x\u00f3a h\u1ebft.";
            return;
        }
        List<Catalog.Goods> list = Boutique.goods(view);
        int n8 = Math.max(1, (list.size() + 5) / 6);
        view.page = Math.floorMod(view.page, n8);
        Lantern.chip(smartDesk, 9, 48, n2 - 174, 18, "~mktclear", (String)(view.query.isEmpty() ? "G\u00f5 t\u00ean \u2022 X\u00f3a l\u1ecdc" : view.query + "|"), -6829825, true);
        Lantern.chip(smartDesk, n2 - 162, 48, 77, 18, "~mktsort", (new String[]{"M\u1eb7c \u0111\u1ecbnh", "Gi\u00e1 t\u0103ng", "Gi\u00e1 gi\u1ea3m", "T\u00ean A\u2013Z"})[view.sort], -12933, view.sort != 0);
        Lantern.chip(smartDesk, n2 - 82, 48, 73, 18, "~mktsell", view.sell ? "B\u00e1n l\u1ea1i" : "Thu mua", -9771836, view.sell);
        int n9 = (n2 - 22) / 2;
        state.hint = view.sell ? "Gi\u00e1 b\u00e1n m\u1ed7i l\u00f4 \u2022 T\u1ed1i \u0111a 24 l\u00f4/ng\u00e0y." : "Gi\u00e1 g\u1ed1c m\u1ed7i l\u00f4 \u2022 Ch\u1ecdn m\u00f3n xem gi\u00e1 hi\u1ec7n t\u1ea1i.";
        for (int i = 0; i < 6 && view.page * 6 + i < list.size(); ++i) {
            Catalog.Goods goods = list.get(view.page * 6 + i);
            int n10 = smartDesk.x + 9 + i % 2 * (n9 + 4);
            int n11 = smartDesk.y + 69 + i / 2 * 28;
            boolean bl = Lantern.hot(smartDesk, n10, n11, n9, 26);
            smartDesk.button("vbi" + goods.id(), "", n10, n11, n9, 26, -6829825, -1, false);
            smartDesk.box(n10, n11, n9, 26, bl ? -14069142 : -15258303);
            int n12 = (new int[]{-9771836, -12933, -6829825, -27768, -3297793})[goods.group() % 5];
            smartDesk.box(n10, n11 + 2, 2, 22, n12);
            smartDesk.box(n10 + 4, n11 + 3, 20, 20, -16180949);
            if (smartDesk.gui != null) {
                ItemStack itemStack = pictures.computeIfAbsent(goods.id(), n -> new ItemStack((ItemLike)Economy.item(goods.key()), 1));
                if (!itemStack.m_41619_()) {
                    smartDesk.gui.m_280480_(itemStack, n10 + 6, n11 + 5);
                }
            } else {
                Style.glyph(smartDesk, 18, n10 + 5, n11 + 6, -6829825, 2);
            }
            smartDesk.label(goods.name(), n10 + 25, n11 + 3, n9 - 28, -722689);
            smartDesk.label("\u00d7" + goods.count() + "  \u2022  " + String.valueOf(view.sell ? "+" + goods.sell() : Integer.valueOf(goods.price())) + " xu" + (String)(goods.gate() > 0 ? "  T" + goods.gate() : ""), n10 + 25, n11 + 15, n9 - 28, view.sell ? -9771836 : -12933);
            if (!bl) continue;
            state.hint = Uses.tip(goods);
        }
        if (list.isEmpty()) {
            smartDesk.label("Kh\u00f4ng th\u1ea5y m\u00f3n. B\u1ea5m \u00f4 t\u00ecm \u0111\u1ec3 x\u00f3a l\u1ecdc.", smartDesk.x + 16, smartDesk.y + 98, n2 - 32, -4797992);
        }
        Lantern.chip(smartDesk, 9, 156, 42, 19, "~8", "Qu\u1ea7y", -6829825, false);
        Lantern.chip(smartDesk, 53, 156, n2 - 195, 19, "~mktright", view.group == -1 ? "L\u1ecdc \u2022 T\u1ea5t c\u1ea3" : Catalog.GROUP[view.group], -9771836, true);
        Lantern.chip(smartDesk, n2 - 140, 156, 27, 19, "~mktleft", "L\u00f9i", -9771836, false);
        Lantern.chip(smartDesk, n2 - 111, 156, 39, 19, "~mktprev", "Tr\u01b0\u1edbc", -12933, false);
        smartDesk.label(view.page + 1 + "/" + n8, smartDesk.x + n2 - 69, smartDesk.y + 161, 31, -722689);
        Lantern.chip(smartDesk, n2 - 38, 156, 29, 19, "~mktnext", "Sau", -12933, false);
        if (Lantern.hot(smartDesk, smartDesk.x + 53, smartDesk.y + 156, n2 - 166, 19)) {
            state.hint = "B\u1ea5m t\u00ean nh\u00f3m \u0111\u1ec3 \u0111\u1ed5i \u2022 L\u00f9i v\u1ec1 nh\u00f3m tr\u01b0\u1edbc";
        }
    }

    static int dx(double d, int n) {
        return (int)Math.round(Math.sin(d * Math.PI / 4.0) * (double)n);
    }

    static boolean wheel(SmartDesk smartDesk) {
        boolean bl;
        Object object;
        ArrayList<SmartDesk.Row> arrayList = SmartDesk.reply;
        if (arrayList.size() < 4) {
            return false;
        }
        int n = -1;
        String string = "";
        for (int i = 0; i < arrayList.size(); ++i) {
            object = arrayList.get(i).label();
            if (!((String)object).contains("VB14#")) continue;
            n = i;
            string = ((String)object).substring(((String)object).indexOf("VB14#"));
            break;
        }
        if (n < 0 || n + 3 >= arrayList.size()) {
            return false;
        }
        String[] stringArray = string.split("#", 4);
        if (stringArray.length != 4 || !stringArray[1].matches("[0-8]")) {
            return false;
        }
        object = Boutique.view(smartDesk);
        if (!((View)object).spin.equals(string)) {
            ((View)object).spin = string;
            ((View)object).time = System.nanoTime();
        }
        int n2 = stringArray[1].charAt(0) - 48;
        double d = Math.min(1.0, (double)(System.nanoTime() - ((View)object).time) / 1.5E9);
        double d2 = n2 == 8 ? 0.0 : (double)(16 + n2) * (1.0 - Math.pow(1.0 - d, 3.0));
        int n3 = (int)Math.round(d2) % 8;
        int n4 = smartDesk.x + 64;
        int n5 = smartDesk.y + 93;
        int n6 = smartDesk.x + 123;
        int n7 = smartDesk.y;
        int n8 = smartDesk.w - 133;
        smartDesk.pages = 1;
        smartDesk.page = 0;
        boolean bl2 = bl = smartDesk.h < 210;
        if (bl) {
            smartDesk.label(stringArray[3], smartDesk.x + 12, n7 + 28, smartDesk.w - 24, -12933);
            for (int i = 1; i <= 3; ++i) {
                smartDesk.label(arrayList.get(n + i).label(), smartDesk.x + 12, n7 + 31 + i * 14, smartDesk.w - 24, i == 1 ? -9771836 : -722689);
            }
        } else {
            int n9;
            for (int[] nArray : disc) {
                smartDesk.box(n4 + nArray[0], n5 + nArray[1], nArray[2], 1, nArray[3] == 8 ? -15720658 : (nArray[3] == n3 && n2 != 8 ? -3635672 : colors[nArray[3]]));
            }
            for (n9 = 0; n9 < 8; ++n9) {
                smartDesk.label("" + (n9 + 1), n4 + Boutique.dx(n9, 31) - 3, n5 - Boutique.dx(n9 + 2, 31) - 4, 9, -722689);
            }
            Style.glyph(smartDesk, 14, n4 - 7, n5 - 7, -12933, 2);
            if (n2 != 8) {
                smartDesk.box(n4 + Boutique.dx(d2, 49) - 2, n5 - Boutique.dx(d2 + 2.0, 49) - 2, 5, 5, -722689);
            }
            smartDesk.label(n2 < 8 && d < 1.0 ? "\u0110ang quay\u2026" : stringArray[3], smartDesk.x + 12, n7 + 28, smartDesk.w - 24, -12933);
            for (n9 = 1; n9 <= 3; ++n9) {
                smartDesk.label(arrayList.get(n + n9).label(), n6, n7 + 31 + n9 * 13, n8, n9 == 1 ? -9771836 : -722689);
            }
            String[] stringArray2 = new String[]{"Xu", "M\u1ea3nh", "R\u01b0\u01a1ng g\u1ed7", "K\u1ef9 n\u0103ng", "Tri\u1ec7u h\u1ed3i", "Trang b\u1ecb", "R\u01b0\u01a1ng b\u1ea1c", "R\u01b0\u01a1ng sao"};
            for (int i = 0; i < 8; ++i) {
                smartDesk.label(i + 1 + "  " + stringArray2[i], n6 + i % 2 * n8 / 2, n7 + 88 + i / 2 * 13, n8 / 2 - 2, n2 == i && d >= 1.0 ? -12933 : -4797992);
            }
            if (smartDesk.h >= 245) {
                smartDesk.label("B\u1ea3o \u0111\u1ea3m  /  Th\u1ebb trang b\u1ecb, r\u01b0\u01a1ng b\u1ea1c ho\u1eb7c r\u01b0\u01a1ng sao", smartDesk.x + 12, n7 + 191, smartDesk.w - 24, -9771836);
                if (smartDesk.h >= 268) {
                    smartDesk.label("K\u1ebft qu\u1ea3 \u0111\u00e3 l\u01b0u \u2022 Xem l\u1ea1i \u1edf L\u1ecbch s\u1eed", smartDesk.x + 12, n7 + 207, smartDesk.w - 24, -4797992);
                }
            }
        }
        String[] stringArray3 = new String[]{"vbspin0", "vbspin1", "vbchance", "vbticket", "vbbag", "vbh0"};
        String[] stringArray4 = new String[]{"Quay th\u01b0\u1eddng", "Cao c\u1ea5p", "T\u1ef7 l\u1ec7", "Nh\u1eadn v\u00e9", "Kho qu\u00e0", "L\u1ecbch s\u1eed"};
        int n10 = (smartDesk.w - 24) / 3;
        for (int i = 0; i < 6; ++i) {
            Lantern.chip(smartDesk, 9 + i % 3 * (n10 + 3), (bl ? 92 : 146) + i / 3 * 20, n10, 18, stringArray3[i], stringArray4[i], i == 0 ? -9771836 : -12933, i < 2);
        }
        Lantern.chip(smartDesk, 9, smartDesk.h - 24, 86, 18, "!home", "Trang \u0111\u1ea7u", -6829825, false);
        Lantern.chip(smartDesk, smartDesk.w - 74, smartDesk.h - 24, 65, 18, "!close", "\u0110\u00f3ng", -27768, false);
        return true;
    }

    static {
        for (int i = -47; i <= 47; ++i) {
            int n = -1;
            int n2 = -48;
            for (int j = -48; j <= 48; ++j) {
                int n3;
                int n4 = j * j + i * i;
                int n5 = n4 > 2209 ? -1 : (n3 = n4 < 121 ? 8 : Math.floorMod((int)Math.round(Math.atan2(j, -i) * 4.0 / Math.PI), 8));
                if (n3 == n) continue;
                if (n >= 0) {
                    disc.add(new int[]{n2, i, j - n2, n});
                }
                n2 = j;
                n = n3;
            }
        }
    }

    static final class View {
        String query = "";
        String price = "";
        String spin = "";
        int group = -1;
        int sort;
        int page;
        boolean sell;
        List<Catalog.Goods> list;
        long time;

        View() {
        }
    }
}


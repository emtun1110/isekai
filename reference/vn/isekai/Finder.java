/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import vn.isekai.Boutique;
import vn.isekai.Lantern;
import vn.isekai.Myth;
import vn.isekai.SmartDesk;
import vn.isekai.Style;

final class Finder {
    static final List<Entry> book;
    static final Set<String> favorites;
    static final List<String> recent;
    static final Path file;
    static int pin;
    static final String[] pins;

    Finder() {
    }

    static int index(String string) {
        for (int i = 0; i < book.size(); ++i) {
            if (!Finder.book.get((int)i).cmd.equals(string)) continue;
            return i;
        }
        return -1;
    }

    static void save() {
        try {
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            Files.writeString(file, (CharSequence)("pin=" + pin + "\nstars=" + String.join((CharSequence)",", favorites) + "\nrecent=" + String.join((CharSequence)",", recent) + "\n"), new OpenOption[0]);
        }
        catch (Exception exception) {
            System.err.println("ISEKAI: " + String.valueOf(exception));
        }
    }

    static void remember(String string) {
        if (Finder.index(string) < 0 || !recent.isEmpty() && recent.get(0).equals(string)) {
            return;
        }
        recent.remove(string);
        recent.add(0, string);
        if (recent.size() > 8) {
            recent.remove(8);
        }
        Finder.save();
    }

    static String norm(String string) {
        return Normalizer.normalize(string.toLowerCase(Locale.ROOT).replace('\u0111', 'd'), Normalizer.Form.NFD).replaceAll("\\p{M}+", "").trim();
    }

    static List<Integer> list(Lantern.State state) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        String string = Finder.norm(state.query);
        if (state.filter == 2) {
            for (String string2 : recent) {
                if (Finder.index(string2) < 0) continue;
                arrayList.add(Finder.index(string2));
            }
            return arrayList;
        }
        for (int i = 0; i < book.size(); ++i) {
            Entry entry = book.get(i);
            if (state.filter == 1 && !favorites.contains(entry.cmd) || !Finder.norm(entry.name + " " + entry.hint).contains(string)) continue;
            arrayList.add(i);
        }
        return arrayList;
    }

    static boolean character(SmartDesk smartDesk, int n) {
        if (smartDesk.kind == 0 && Lantern.state((SmartDesk)smartDesk).tab >= 9 && Lantern.state((SmartDesk)smartDesk).tab <= 10) {
            return Boutique.type(smartDesk, n);
        }
        if (smartDesk.kind != 0 || Lantern.state((SmartDesk)smartDesk).tab != 6) {
            return false;
        }
        Lantern.State state = Lantern.state(smartDesk);
        if ((Character.isLetterOrDigit(n) || n == 32 || Character.getType(n) == 6) && state.query.length() < 26) {
            state.query = state.query + (char)n;
            state.page = 0;
            state.filter = 0;
            smartDesk.zones.clear();
        }
        return true;
    }

    static boolean key(SmartDesk smartDesk, int n) {
        if (smartDesk.kind != 0) {
            return false;
        }
        Lantern.State state = Lantern.state(smartDesk);
        if (state.tab >= 9 && state.tab <= 10) {
            return Boutique.key(smartDesk, n);
        }
        if (state.tab != 6) {
            return false;
        }
        if (n == 259 || n == 261) {
            if (!state.query.isEmpty()) {
                state.query = n == 261 ? "" : state.query.substring(0, state.query.length() - 1);
            }
            state.page = 0;
            smartDesk.zones.clear();
            return true;
        }
        if (n == 257 || n == 335) {
            List<Integer> list = Finder.list(state);
            if (!list.isEmpty()) {
                Finder.open(smartDesk, list.get(Math.floorMod(state.page, (list.size() + 3) / 4) * 4));
            }
            return true;
        }
        if (n == 263 || n == 262) {
            state.page = state.page + (n == 263 ? -1 : 1);
            smartDesk.zones.clear();
            return true;
        }
        return false;
    }

    static void open(SmartDesk smartDesk, int n) {
        Entry entry = book.get(n);
        Lantern.State state = Lantern.state(smartDesk);
        state.confirm = "";
        smartDesk.zones.clear();
        Finder.remember(entry.cmd);
        if (entry.cmd.startsWith("~")) {
            state.tab = entry.cmd.equals("~isle") ? 11 : entry.cmd.charAt(1) - 48;
            state.guide = 0;
            return;
        }
        smartDesk.act(entry.cmd);
    }

    static void click(SmartDesk smartDesk, Lantern.State state, String string) {
        if (string.startsWith("~go")) {
            Finder.open(smartDesk, Integer.parseInt(string.substring(3)));
        } else if (string.startsWith("~fav")) {
            String string2 = Finder.book.get((int)Integer.parseInt((String)string.substring((int)4))).cmd;
            if (!favorites.remove(string2)) {
                favorites.add(string2);
            }
            Finder.save();
        } else {
            switch (string) {
                case "~all": 
                case "~stars": 
                case "~last": {
                    state.query = "";
                    state.page = 0;
                    state.filter = string.equals("~stars") ? 1 : (string.equals("~last") ? 2 : 0);
                    break;
                }
                case "~pin": {
                    pin = (pin + 1) % pins.length;
                    Finder.save();
                    break;
                }
                case "~back": {
                    --state.page;
                    break;
                }
                case "~more": {
                    ++state.page;
                    break;
                }
                case "~prevform": 
                case "~nextform": {
                    state.drill = Math.floorMod(state.drill + (string.equals("~nextform") ? 1 : -1), 12);
                    state.selected = -1;
                    break;
                }
                case "~again": {
                    state.selected = -1;
                    break;
                }
                default: {
                    if (!string.startsWith("~dot")) break;
                    state.selected = Integer.parseInt(string.substring(4));
                }
            }
        }
    }

    static void draw(SmartDesk smartDesk, Lantern.State state) {
        int n;
        int n2 = smartDesk.w;
        int n3 = smartDesk.x;
        int n4 = smartDesk.y;
        List<Integer> list = Finder.list(state);
        int n5 = Math.max(1, (list.size() + 3) / 4);
        state.page = Math.floorMod(state.page, n5);
        Lantern.chip(smartDesk, 9, 48, n2 - 193, 18, "~all", (String)(state.query.isBlank() ? "T\u00ecm \u2022 G\u00f5 t\u00ean..." : state.query + " |"), -6829825, state.filter == 0);
        Lantern.chip(smartDesk, n2 - 181, 48, 77, 18, "~stars", "Y\u00eau th\u00edch", -12933, state.filter == 1);
        Lantern.chip(smartDesk, n2 - 101, 48, 92, 18, "~last", "G\u1ea7n \u0111\u00e2y", -9771836, state.filter == 2);
        for (int i = 0; i < 4 && (n = state.page * 4 + i) < list.size(); ++i) {
            int n6 = list.get(n);
            Entry entry = book.get(n6);
            int n7 = 70 + i * 21;
            boolean bl = Lantern.hot(smartDesk, n3 + 9, n4 + n7, n2 - 50, 19);
            smartDesk.button("~go" + n6, "", n3 + 9, n4 + n7, n2 - 50, 19, -6829825, -1, false);
            smartDesk.box(n3 + 9, n4 + n7, n2 - 50, 19, bl ? -14464678 : -15390661);
            Style.glyph(smartDesk, Style.icon(entry.cmd), n3 + 16, n4 + n7 + 6, -9771836, 1);
            smartDesk.label(entry.name, n3 + 29, n4 + n7 + 5, n2 / 2 - 38, -722689);
            smartDesk.label(entry.hint, n3 + n2 / 2, n4 + n7 + 5, n2 / 2 - 45, bl ? -9771836 : -4797992);
            Lantern.chip(smartDesk, n2 - 38, n7, 29, 19, "~fav" + n6, favorites.contains(entry.cmd) ? "\u2713" : "+", -12933, favorites.contains(entry.cmd));
            if (!bl) continue;
            state.hint = entry.name + "  /  " + entry.hint;
        }
        if (list.isEmpty()) {
            smartDesk.label(state.filter == 1 ? "B\u1ea5m + \u1edf danh s\u00e1ch \u0111\u1ec3 l\u01b0u m\u1ee5c y\u00eau th\u00edch." : (state.filter == 2 ? "Ch\u01b0a c\u00f3 m\u1ee5c v\u1eeba m\u1edf." : "Kh\u00f4ng t\u00ecm th\u1ea5y. B\u1ea5m T\u00ecm \u0111\u1ec3 x\u00f3a."), n3 + 17, n4 + 91, n2 - 34, -4797992);
        }
        Lantern.chip(smartDesk, 9, 157, 33, 18, "~back", "<", -6829825, false);
        smartDesk.label(state.page + 1 + " / " + n5, n3 + 49, n4 + 162, 46, -4797992);
        Lantern.chip(smartDesk, 99, 157, 33, 18, "~more", ">", -6829825, false);
        Lantern.chip(smartDesk, 138, 157, n2 - 147, 18, "~pin", "Ghim HUD \u2022 " + pins[pin], -9771836, pin > 0);
    }

    static void drill(SmartDesk smartDesk, Lantern.State state) {
        int n;
        int n2 = state.drill;
        int n3 = state.selected;
        boolean bl = n3 >= 0 && Myth.safe(n2, (n3 % 11 - 5) * 2, (n3 / 11 - 5) * 2, 0.0, 0.0);
        Lantern.status(smartDesk, n2 + 1 + " / 12   " + Myth.FORM[n2] + "    \u2022    " + (n3 < 0 ? "Ch\u1ecdn \u00f4 \u0111\u1ec3 n\u00e9" : (bl ? "An to\u00e0n" : "Tr\u00fang chi\u00eau")), n3 < 0 ? -12933 : (bl ? -9771836 : -27768));
        for (n = 0; n < 121; ++n) {
            int n4 = smartDesk.x + 10 + n % 11 * 9;
            int n5 = smartDesk.y + 71 + n / 11 * 9;
            boolean bl2 = Myth.safe(n2, (n % 11 - 5) * 2, (n / 11 - 5) * 2, 0.0, 0.0);
            smartDesk.button("~dot" + n, "", n4, n5, 9, 9, -6829825, -1, false);
            smartDesk.box(n4, n5, 9, 9, -15720658);
            smartDesk.box(n4, n5, 8, 8, n3 == n ? -722689 : (Lantern.hot(smartDesk, n4, n5, 9, 9) ? -12933 : (n3 < 0 ? -14072740 : (bl2 ? -14384266 : -4634280))));
            if (n != 60) continue;
            smartDesk.box(n4 + 2, n5 + 2, 4, 4, -12933);
        }
        smartDesk.label(Myth.HINT[n2], smartDesk.x + 119, smartDesk.y + 75, smartDesk.w - 130, -722689);
        smartDesk.label("B\u1eafc \u1edf tr\u00ean \u2022 T\u00e2m v\u00e0ng", smartDesk.x + 119, smartDesk.y + 91, smartDesk.w - 130, -4797992);
        smartDesk.label(n3 < 0 ? "1 \u00f4 = 2 kh\u1ed1i" : "Xanh an to\u00e0n \u2022 \u0110\u1ecf nguy hi\u1ec3m", smartDesk.x + 119, smartDesk.y + 107, smartDesk.w - 130, -9771836);
        Lantern.chip(smartDesk, 119, 126, smartDesk.w - 128, 20, "~again", "Th\u1eed l\u1ea1i", -6829825, false);
        n = (smartDesk.w - 132) / 2;
        Lantern.chip(smartDesk, 119, 151, n, 20, "~prevform", "< Tr\u01b0\u1edbc", -6829825, false);
        Lantern.chip(smartDesk, 123 + n, 151, n, 20, "~nextform", "Ti\u1ebfp >", -12933, true);
        state.hint = n2 == 3 ? "Thi\u00ean th\u1ea1ch gi\u1ea3 l\u1eadp kh\u00f3a t\u00e2m. Trong tr\u1eadn, tr\u00e1nh d\u1ea5u ch\u00e2n." : "T\u1eadp kh\u00f4ng nh\u1eadn th\u01b0\u1edfng. \u00d4 tr\u1eafng l\u00e0 v\u1ecb tr\u00ed b\u1ea1n ch\u1ecdn.";
    }

    static {
        block11: {
            book = new ArrayList<Entry>();
            favorites = new LinkedHashSet<String>();
            recent = new ArrayList<String>();
            file = Path.of("config", "isekai-quick13.properties");
            pins = new String[]{"T\u1ef1 \u0111\u1ed9ng", "C\u1ed1t truy\u1ec7n", "Thi\u00ean Quang", "Ki\u1ec7n h\u00e0ng", "T\u01b0\u1ee3ng c\u00e1o", "Boss m\u1edbi"};
            String[] stringArray = new String[]{"ten13|Thi\u00ean Quang|N\u1ed9i dung m\u1edbi 13.0", "~7|T\u1eadp n\u00e9 boss|12 s\u01a1 \u0111\u1ed3 t\u01b0\u01a1ng t\u00e1c", "ten13story|N\u0103m ch\u01b0\u01a1ng m\u1edbi|Thi\u00ean Quang v\u00e0 qu\u00e0", "ten13fx|Hi\u1ec7u \u1ee9ng boss|\u0110\u1ed5i \u00edt h\u1ea1t ho\u1eb7c \u0111\u1ea7y \u0111\u1ee7", "ten13spec|Th\u1ee9c t\u1ec9nh II|N\u00e2ng ngh\u1ec1 sau 12 t\u1ea7ng", "ten13forge|\u1ea4n v\u00e0 v\u00f2ng|Trang b\u1ecb v\u00e0 linh th\u00fa", "ten13road|Nh\u00e1nh ph\u1ee5|Ba \u1ea5n, Su\u1ed1i, Canh g\u00e1c", "ten13trade|H\u1ee3p \u0111\u1ed3ng|Giao h\u00e0ng v\u00e0 th\u1ee3 c\u1ea3", "ten13team|Ti\u1ebfp s\u1ee9c|H\u1ed9i Tr\u0103ng v\u00e0 H\u1ed9 th\u00e0nh", "moon|H\u1ed9i Tr\u0103ng|Chu\u00f4ng Gi\u00f3, H\u1ed3 L\u01b0u Ly, \u0110\u01b0\u1eddng sao", "~isle|M\u00e2y \u0110\u00e0o|B\u1ea3n \u0111\u1ed3 v\u00e0 ch\u1ec9 \u0111\u01b0\u1eddng", "tencourt|\u0110i\u1ec1n trang|Nh\u00e0, l\u00e0ng, th\u00e0nh tr\u00ec", "tenstory|C\u1ed1t truy\u1ec7n|S\u00e1u ch\u01b0\u01a1ng c\u1ee7a Lam", "tenjob|Th\u1ee9c t\u1ec9nh|24 nh\u00e1nh ngh\u1ec1", "tenpet|Linh th\u00fa|B\u1ea1n \u0111\u1ed3ng h\u00e0nh, th\u00fa c\u01b0\u1ee1i", "tengear|Ng\u1ecdc v\u00e0 b\u1ed9 gi\u00e1p|Trang b\u1ecb th\u00e1p", "tenhome|X\u01b0\u1edfng|Thu\u00ea th\u1ee3, v\u1eadt t\u01b0, \u0111\u00f3ng ki\u1ec7n", "tenmarket|Th\u01b0\u01a1ng \u0111o\u00e0n|Gi\u00e1 v\u00e0 giao h\u00e0ng", "tenworld|Tam Th\u00e0nh|Di t\u00edch v\u00e0 danh v\u1ecdng", "tenguild|Bang h\u1ed9i|C\u00f4ng hu\u00e2n, tranh c\u1edd", "tenevent|S\u1ef1 ki\u1ec7n|\u0110\u1ea5u tr\u01b0\u1eddng v\u00e0 l\u1ecbch", "tenroad|\u0110\u01b0\u1eddng th\u00e1p|\u0110\u1ed9c h\u00e0nh, \u0111\u1ed3ng h\u00e0nh", "scmap|Xem t\u1ea7ng k\u1ebf|Lu\u1eadt, ph\u00f2ng v\u00e0 boss", "~8|C\u1eeda h\u00e0ng|V\u1ea1n B\u1ea3o, mua, b\u00e1n, r\u00e8n", "scgear|R\u00e8n|N\u00e2ng c\u1ea5p trang b\u1ecb", "scmoney|Ng\u00e2n h\u00e0ng|Ch\u1ee3 v\u00e0 k\u00fd g\u1eedi", "nv|\u1ee6y th\u00e1c|M\u1ed1c nhi\u1ec7m v\u1ee5", "qua|Nh\u1eadn \u0111\u1ed3 th\u00e1p|Qu\u00e0 ch\u1edd nh\u1eadn", "trangbi|Trang b\u1ecb|\u0110\u1ed3 \u0111ang m\u1eb7c", "zq|H\u1ea3i \u0110\u0103ng|Ba l\u1ed1i th\u1eed th\u00e1ch", "!port|B\u1ebfn Sao|L\u1eddi nguy\u1ec7n", "zx|V\u0129nh H\u1eb1ng|Di s\u1ea3n v\u00e0 b\u00ed c\u1ea3nh", "!log|Nh\u1eadt k\u00fd|K\u1ebft qu\u1ea3 v\u00e0 th\u01b0\u1edfng", "!atlas|Tinh \u0111\u1ed3|\u0110i\u1ec1u ki\u1ec7n m\u1edf \u00f4", "~5|B\u1ed1 c\u1ee5c HUD|C\u1ee1, v\u1ecb tr\u00ed v\u00e0 s\u01a1 \u0111\u1ed3", "~3|H\u01b0\u1edbng d\u1eabn|B\u00e0i h\u1ecdc t\u1eebng b\u01b0\u1edbc", "toc|Ch\u1ecdn t\u1ed9c|B\u1eaft \u0111\u1ea7u", "nghe|Ch\u1ecdn ngh\u1ec1|Ngh\u1ec1 g\u1ed1c", "!team|Gh\u00e9p \u0111\u1ed9i|Th\u00e1p 2 \u0111\u1ebfn 5 ng\u01b0\u1eddi", "!guild|B\u1ea3ng h\u1ed9i|Ho\u1ea1t \u0111\u1ed9ng chung", "ten13hunt|V\u1ec7 th\u1ea7n|Boss chung t\u1ea1i \u0111\u1ea5u tr\u01b0\u1eddng", "ten13land|L\u00e3nh \u0111\u1ecba|Tranh c\u1edd v\u00e0 th\u00e0nh tr\u00ec", "ten13sky|\u0110\u1ed3ng minh|\u0110\u1ea3o, l\u1ecbch, danh v\u1ecdng", "~9|Danh m\u1ee5c|T\u00ecm h\u00e0ng v\u00e0 thu mua", "vqmm|V\u00f2ng quay may m\u1eafn|VQMM, l\u01b0\u1ee3t t\u00edch l\u0169y", "night|Ch\u1ee3 \u0111en|L\u1eadt s\u00e1u th\u1ebb", "vbcards|Th\u1ebb|Tri\u1ec7u h\u1ed3i, k\u1ef9 n\u0103ng, trang b\u1ecb", "vbboxes|R\u01b0\u01a1ng may m\u1eafn|G\u1ed7, b\u1ea1c, sao", "vbticket|Nh\u1eadn v\u00e9|V\u00e9 ng\u00e0y v\u00e0 cao c\u1ea5p", "vbbag|Kho qu\u00e0|Th\u1ebb, v\u00e9, r\u01b0\u01a1ng", "vbh0|L\u1ecbch s\u1eed quay|24 l\u1ea7n d\u00f9ng g\u1ea7n nh\u1ea5t", "vb|Qu\u1ea7y \u0111\u1eb7c bi\u1ec7t|C\u1eeda h\u00e0ng V\u1ea1n B\u1ea3o", "vbxjob|Qu\u1ea7y ngh\u1ec1|So s\u00e1nh trang b\u1ecb", "vbxpet|Qu\u1ea7y linh th\u00fa|Cho \u0103n v\u00e0 tri\u1ec7u h\u1ed3i", "vbxstyle|Th\u1eddi trang|M\u0169 v\u00e0 h\u00e0o quang", "vbxguild|Qu\u1ea7y bang|R\u01b0\u01a1ng tu\u1ea7n", "vbxboss|\u0110\u1ed5i huy hi\u1ec7u|Boss th\u00e1p", "vbxevent|Qu\u1ea7y s\u1ef1 ki\u1ec7n|\u01afu \u0111\u00e3i ng\u00e0y", "vbxwand|Th\u01b0\u01a1ng nh\u00e2n b\u00ed \u1ea9n|Tam Th\u00e0nh", "vbxstall|Gian ri\u00eang|Qu\u1ea7y \u1edf \u0111i\u1ec1n trang", "maydao|B\u1ebfn M\u00e2y \u0110\u00e0o|L\u00ean \u0111\u1ea3o v\u00e0 v\u1ec1 nh\u00e0", "md|Nh\u1eadt tr\u00ecnh|N\u0103m vi\u1ec7c tr\u00ean \u0111\u1ea3o", "mdstory|Truy\u1ec7n \u0111\u1ea3o|Th\u01b0 v\u00e0 \u0111\u00e8n tr\u1eddi", "mdfriends|S\u1ed5 b\u1ea1n|10 ng\u01b0\u1eddi gi\u1eef \u0111\u1ea3o", "mdshop|Qu\u00e0 \u0111\u1ea3o|\u0110\u1ed5i c\u00e1nh \u0111\u00e0o", "mdgame0|Th\u01b0 gi\u00f3|Sora", "mdgame1|Pha tr\u00e0|Tr\u00e0 b\u1ed1n v\u1ecb", "mdgame2|V\u01b0\u1eddn \u00f4 s\u00e1ng|M\u1ed9c", "mdgame3|L\u00e1i bu\u1ed3m|Lam Phong", "mdgame4|K\u00fd h\u1ecda|N\u0103m phong c\u1ea3nh"};
            for (String string : stringArray) {
                String[] object = string.split("[|]");
                book.add(new Entry(object[0], object[1], object[2]));
            }
            try {
                if (!Files.isRegularFile(file, new LinkOption[0])) break block11;
                Properties properties = new Properties();
                try (String[] stringArray2 = Files.newInputStream(file, new OpenOption[0]);){
                    properties.load((InputStream)stringArray2);
                }
                pin = Math.floorMod(Integer.parseInt(properties.getProperty("pin", "0")), pins.length);
                for (String string : properties.getProperty("stars", "").split(",")) {
                    if (Finder.index(string) < 0) continue;
                    favorites.add(string);
                }
                for (String string : properties.getProperty("recent", "").split(",")) {
                    if (Finder.index(string) < 0 || recent.contains(string) || recent.size() >= 8) continue;
                    recent.add(string);
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    record Entry(String cmd, String name, String hint) {
    }
}


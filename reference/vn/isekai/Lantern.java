/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Map;
import java.util.WeakHashMap;
import vn.isekai.Boutique;
import vn.isekai.ClientHud;
import vn.isekai.CloudMap;
import vn.isekai.Finder;
import vn.isekai.HudLink;
import vn.isekai.Inspect;
import vn.isekai.Myth;
import vn.isekai.Overlay;
import vn.isekai.Painter;
import vn.isekai.Readout;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;
import vn.isekai.Studio;
import vn.isekai.Style;

final class Lantern {
    static final int MINT = -9771836;
    static final int ICE = -6829825;
    static final int GOLD = -12933;
    static final int PINK = -27768;
    static final int WHITE = -722689;
    static final int MUTED = -4797992;
    static final int TRACK = -13875880;
    static final int DARK = -15720658;
    static final String[] TABS = new String[]{"H\u00e0nh tr\u00ecnh", "Th\u1ebf gi\u1edbi", "C\u00e1 nh\u00e2n", "H\u01b0\u1edbng d\u1eabn", "Th\u1ea7n tho\u1ea1i", "HUD", "T\u00ecm"};
    static final String[][] GUIDE = new String[][]{{"B\u1eaft \u0111\u1ea7u", "Ch\u1ecdn t\u1ed9c trong H\u00e0nh tr\u00ecnh, r\u1ed3i ch\u1ecdn ngh\u1ec1.", "M\u1edf Trang b\u1ecb \u0111\u1ec3 xem ch\u1ec9 s\u1ed1 hi\u1ec7n c\u00f3.", "Xem t\u1ea7ng k\u1ebf tr\u01b0\u1edbc khi quy\u1ebft \u0111\u1ecbnh v\u00e0o th\u00e1p."}, {"V\u00e0o th\u00e1p", "\u0110\u1ee9ng tr\u00ean n\u1ec1n ch\u1eafc, ch\u1eeba hai \u00f4 tr\u1ed1ng tr\u00ean \u0111\u1ea7u.", "Ch\u1edd 10 gi\u00e2y sau giao tranh n\u1ebfu b\u1ecb ch\u1eb7n.", "Ch\u1ecdn V\u00e0o th\u00e1p solo, sau \u0111\u00f3 b\u1ea5m V\u00e0o ngay."}, {"\u0110i c\u00f9ng b\u1ea1n", "C\u1ea3 nh\u00f3m ch\u1ecdn Gh\u00e9p \u0111\u1ed9i v\u00e0 c\u00f9ng c\u1ee1 \u0111\u1ed9i.", "Khi \u0111\u00e3 v\u00e0o ph\u00f2ng, m\u1ed7i ng\u01b0\u1eddi b\u1ea5m S\u1eb5n s\u00e0ng.", "Qua t\u1ea7ng, ch\u1ecdn \u0110i ti\u1ebfp \u0111\u1ec3 gi\u1eef nh\u00f3m."}, {"Chi\u1ebfn \u0111\u1ea5u", "Xem \u0111\u1ee3t, s\u1ed1 qu\u00e1i v\u00e0 th\u1eddi gian tr\u00ean HUD.", "\u0110\u00f3ng b\u1ea3ng. Alt+G d\u00f9ng k\u1ef9 n\u0103ng, Alt+B ch\u1ecdn ph\u00fac.", "R\u00fat lui s\u1ebd b\u1ecf ti\u1ebfn \u0111\u1ed9 c\u1ee7a t\u1ea7ng \u0111ang \u0111\u00e1nh."}, {"Nh\u1eadn th\u01b0\u1edfng", "V\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh, \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.", "D\u1ecdn ch\u1ed7 trong t\u00fai r\u1ed3i b\u1ea5m Nh\u1eadn \u0111\u1ed3 th\u00e1p.", "M\u1edf \u1ee6y th\u00e1c khi \u0111\u1ee7 m\u1ed1c. Alt+I xem l\u1ea1i k\u1ebft qu\u1ea3."}, {"Giao d\u1ecbch", "C\u1eeda h\u00e0ng > Danh m\u1ee5c > Ch\u1ecdn m\u00f3n v\u00e0 s\u1ed1 l\u00f4.", "Xem gi\u00e1 c\u1ea3 g\u00f3i, y\u00eau c\u1ea7u v\u00e0 s\u1ed1 d\u01b0 d\u1ef1 ki\u1ebfn.", "X\u00e1c nh\u1eadn trong 30 gi\u00e2y ho\u1eb7c b\u1ea5m H\u1ee7y."}, {"R\u00e8n v\u00e0 b\u00e1n", "M\u1edf C\u1eeda h\u00e0ng r\u1ed3i ch\u1ecdn R\u00e8n \u0111\u1ed3.", "B\u00e1n n\u00f4ng s\u1ea3n theo l\u00f4, t\u1ed1i \u0111a 12 l\u00f4 m\u1ed7i ng\u00e0y.", "Mua h\u00e0ng d\u00f9ng xu trong v\u00ed. R\u00fat \u1edf ng\u00e2n h\u00e0ng."}, {"Kh\u00e1m ph\u00e1", "Th\u1ebf gi\u1edbi > M\u00e2y \u0110\u00e0o \u0111\u1ec3 xem b\u1ebfn \u0111\u1ea3o v\u00e0 ch\u1ee3.", "H\u1ea3i \u0110\u0103ng c\u00f3 ba l\u1ed1i. Ch\u1ecdn m\u1ed9t l\u1ed1i \u0111\u1ec3 b\u1eaft \u0111\u1ea7u.", "M\u1edf B\u1ea3ng h\u1ed9i \u0111\u1ec3 xem nhi\u1ec7m v\u1ee5 chung."}, {"Nh\u00e2n v\u1eadt", "M\u1edf C\u00e1 nh\u00e2n > Tinh \u0111\u1ed3 \u0111\u1ec3 xem c\u00e1c \u00f4 c\u00f3 th\u1ec3 m\u1edf.", "S\u1ed5 d\u1ecb gi\u1edbi c\u00f3 h\u1ed3 s\u01a1 nh\u00e2n v\u1eadt v\u00e0 m\u1ee5c ti\u00eau.", "Alt+N m\u1edf b\u1ea3ng linh th\u00fa khi \u0111\u00e3 \u0111\u00f3ng menu."}, {"T\u00f9y ch\u1ec9nh HUD", "Alt+H \u0111\u1ed5i \u0110\u1ea7y \u0111\u1ee7, G\u1ecdn, \u1ea8n. Alt+K \u0111\u1ed5i b\u00ean.", "Alt+L \u0111\u1ed5i c\u1ee1. Alt+J \u0111\u1ed5i m\u1ee5c ti\u00eau theo d\u00f5i.", "D\u00f9ng ph\u00edm khi \u0111\u00e3 \u0111\u00f3ng menu. Alt+V m\u1edf l\u1ea1i."}, {"\u0110\u00e0o theo c\u1ee5m", "Ngo\u00e0i th\u00e1p, gi\u1eef ph\u00edm d\u01b0\u1edbi Esc tr\u00ean b\u00e0n ph\u00edm US.", "Nh\u00ecn \u0111\u01b0\u1eddng vi\u1ec1n tr\u01b0\u1edbc khi \u0111\u00e0o. Nh\u1ea3 \u0111\u1ec3 \u0111\u00e0o \u0111\u01a1n.", "N\u1ebfu tr\u00f9ng ph\u00edm, t\u00ecm Ultimine trong \u0110i\u1ec1u khi\u1ec3n."}, {"Th\u1ea7n tho\u1ea1i", "M\u1edf Th\u1ea7n tho\u1ea1i > C\u1ed1t truy\u1ec7n \u0111\u1ec3 g\u1eb7p Lam.", "Khi \u0111\u1ee7 \u0111i\u1ec1u ki\u1ec7n, b\u1ea5m nh\u1eadn qu\u00e0 \u0111\u1ec3 m\u1edf ch\u01b0\u01a1ng.", "Sau ch\u01b0\u01a1ng 3, l\u1eddi th\u1ec1 s\u1ebd thay \u0111\u1ed5i ph\u1ea7n th\u01b0\u1edfng."}, {"Li\u00ean chi\u00eau", "\u0110\u00e1nh qu\u00e1i trong th\u00e1p, m\u1ed7i \u0111\u00f2n c\u00e1ch d\u01b0\u1edbi 3,2 gi\u00e2y.", "\u0110\u00f2n th\u1ee9 n\u0103m t\u0103ng s\u00e1t th\u01b0\u01a1ng v\u00e0 ph\u00e1 gi\u00e1p boss.", "\u0110\u1ee7 10 \u0111i\u1ec3m, Alt+G k\u00edch ho\u1ea1t tuy\u1ec7t k\u1ef9 \u0111\u00e3 th\u1ee9c t\u1ec9nh."}, {"D\u1ea5u hi\u1ec7u boss", "\u0110\u1ecdc c\u00e1ch n\u00e9 \u1edf d\u1ea3i c\u1ea3nh b\u00e1o khi \u0111\u1ebfm ng\u01b0\u1ee3c.", "\u0110\u1ecf b\u00e1o nguy hi\u1ec3m. Xanh x\u00e1c nh\u1eadn v\u1ecb tr\u00ed an to\u00e0n.", "N\u00e9 \u0111\u00fang r\u1ed3i \u0111\u00e1nh boss trong 3 gi\u00e2y \u0111\u1ec3 ph\u1ea3n k\u00edch."}, {"Tam Th\u00e0nh", "V\u00e0o t\u1eeb th\u1ebf gi\u1edbi ch\u00ednh. G\u1eb7p NPC \u1edf tr\u1ee5c Z 0.", "T\u1ecda \u0111\u1ed9 X c\u1ee7a ba th\u00e0nh l\u00e0 -64, 0 v\u00e0 64.", "Th\u1ea7n tho\u1ea1i > V\u1ec1 nh\u00e0 \u0111\u01b0a b\u1ea1n v\u1ec1 \u0111i\u1ec3m kh\u1edfi h\u00e0nh."}, {"X\u01b0\u1edfng v\u00e0 ch\u1ee3", "M\u1edf X\u01b0\u1edfng \u0111\u1ec3 t\u1ea1o ki\u1ec7n h\u00e0ng t\u1eeb 3 v\u1eadt t\u01b0.", "T\u1ea5t c\u1ea3 > Th\u01b0\u01a1ng \u0111o\u00e0n > X\u1ebfp 1 ki\u1ec7n t\u1ea1i m\u1ed9t th\u00e0nh.", "T\u1edbi \u0111\u00fang \u0111\u00edch r\u1ed3i ch\u1ecdn Giao h\u00e0ng \u0111\u1ec3 nh\u1eadn xu."}, {"T\u00ecm nhanh", "M\u1edf T\u00ecm, g\u00f5 t\u00ean c\u00f3 ho\u1eb7c kh\u00f4ng d\u1ea5u.", "B\u1ea5m + \u0111\u1ec3 y\u00eau th\u00edch. Enter m\u1edf k\u1ebft qu\u1ea3 \u0111\u1ea7u.", "N\u00fat Ghim \u0111\u1ed5i m\u1ee5c ti\u00eau tr\u00ean HUD ngo\u00e0i th\u00e1p."}, {"T\u1eadp n\u00e9 chi\u00eau", "B\u1ea5m T\u00ecm r\u1ed3i ch\u1ecdn T\u1eadp n\u00e9 boss.", "\u0110\u1ecdc ch\u1ec9 d\u1eabn, ch\u1ecdn m\u1ed9t \u00f4. T\u00e2m c\u00f3 m\u00e0u v\u00e0ng.", "T\u1eadp ngo\u1ea1i tuy\u1ebfn kh\u00f4ng t\u1ed1n \u0111\u1ed3 ho\u1eb7c nh\u1eadn qu\u00e0."}, {"B\u01b0\u1edbc \u1ea3nh", "Khi th\u1ea5y \u0111\u1ebfm ng\u01b0\u1ee3c, nh\u1ea5n gi\u1eef Shift.", "\u0110\u1ee1 trong hai nh\u1ecbp v\u00e0 h\u1ed3i sau 12 gi\u00e2y.", "Nh\u1ea3 Shift tr\u01b0\u1edbc l\u01b0\u1ee3t sau. V\u1eabn n\u00ean n\u00e9 \u0111\u00fang."}, {"Thi\u00ean Quang", "Th\u1ea7n tho\u1ea1i > Thi\u00ean Quang m\u1edf trang m\u1edbi.", "Ch\u1ecdn Nh\u00e1nh ph\u1ee5 tr\u01b0\u1edbc khi v\u00e0o th\u00e1p.", "Sau 12 t\u1ea7ng, ch\u1ecdn Th\u1ee9c t\u1ec9nh II cho nh\u00e1nh ngh\u1ec1."}, {"H\u1ed9i Tr\u0103ng", "Th\u1ebf gi\u1edbi > M\u00e2y \u0110\u00e0o r\u1ed3i T\u00ecm > H\u1ed9i Tr\u0103ng.", "Ch\u1ecdn Chu\u00f4ng Gi\u00f3, H\u1ed3 L\u01b0u Ly ho\u1eb7c \u0110\u01b0\u1eddng sao.", "G\u00f3p ba d\u1ea5u c\u00f9ng bang \u0111\u1ec3 nh\u1eadn c\u00f4ng hu\u00e2n."}, {"V\u1ec7 th\u1ea7n", "T\u1ea1i Tam Th\u00e0nh, \u0111\u1ebfn X 0 Z 24 r\u1ed3i T\u00ecm > V\u1ec7 th\u1ea7n.", "M\u1ed9t ng\u01b0\u1eddi m\u1edf \u0111\u1ee3t. \u0110\u1ed3ng \u0111\u1ed9i ch\u1ecdn Ti\u1ebfp vi\u1ec7n.", "H\u1ea1 h\u1ebft qu\u00e1i, v\u1ec1 trong 8 \u00f4 \u0111\u1ec3 nh\u1eadn qu\u00e0."}, {"\u1ea4n v\u00e0 v\u00f2ng", "M\u1edf T\u00ecm > \u1ea4n v\u00e0 v\u00f2ng \u1edf ngo\u00e0i th\u00e1p.", "Th\u1eafng 6 t\u1ea7ng v\u1edbi c\u00f9ng linh th\u00fa \u0111\u1ec3 m\u1edf v\u00f2ng.", "Th\u1eafng 3 boss m\u1edbi r\u1ed3i ch\u1ecdn \u1ea5n cho b\u1ed9 4 m\u00f3n."}, {"B\u1ed1 c\u1ee5c", "C\u00e1 nh\u00e2n > B\u1ed1 c\u1ee5c HUD \u0111\u1ec3 ch\u1ecdn ki\u1ec3u hi\u1ec3n th\u1ecb.", "Alt+K \u0111\u1ed5i b\u00ean. Alt+L \u0111\u1ed5i c\u1ee1. Alt+H thu g\u1ecdn.", "Ch\u1ecdn 17 m\u1ee5c \u0111\u1ec3 ch\u1ec9nh t\u1eebng b\u1ea3ng r\u1ed3i b\u1ea5m L\u01b0u."}};
    static final Map<SmartDesk, State> screens = new WeakHashMap<SmartDesk, State>();
    static boolean classic;

    Lantern() {
    }

    static State state(SmartDesk smartDesk2) {
        return screens.computeIfAbsent(smartDesk2, smartDesk -> new State());
    }

    static void click(SmartDesk smartDesk, String string) {
        if (smartDesk.kind == 2 && string.equals("~stock")) {
            Inspect.restore = true;
            SmartDesk.show(0);
            return;
        }
        if (smartDesk.kind == 0 && string.startsWith("vbi")) {
            Inspect.last = Boutique.view(smartDesk);
        }
        if (!string.startsWith("~") || smartDesk.kind != 0) {
            if (smartDesk.kind == 0) {
                Finder.remember(string);
            }
            smartDesk.act(string);
            return;
        }
        State state = Lantern.state(smartDesk);
        smartDesk.zones.clear();
        if (string.startsWith("~hud")) {
            Studio.of(smartDesk).click(smartDesk, string.substring(4));
            return;
        }
        switch (string) {
            case "~0": 
            case "~1": 
            case "~2": 
            case "~3": 
            case "~4": 
            case "~5": 
            case "~6": 
            case "~7": 
            case "~8": 
            case "~9": {
                state.tab = string.charAt(1) - 48;
                state.confirm = "";
                break;
            }
            case "~isle": {
                state.tab = 11;
                state.confirm = "";
                break;
            }
            case "~unpin": {
                CloudMap.pin = -1;
                CloudMap.friend = -1;
                break;
            }
            case "~people": {
                state.tab = 12;
                break;
            }
            default: {
                if (string.startsWith("~pal")) {
                    CloudMap.friend = string.charAt(4) - 48;
                    CloudMap.pin = -1;
                    break;
                }
                if (string.startsWith("~spot")) {
                    CloudMap.pin = Integer.parseInt(string.substring(5));
                    CloudMap.friend = -1;
                    break;
                }
                if (string.startsWith("~mkt")) {
                    Boutique.click(smartDesk, state, string);
                    break;
                }
                Finder.click(smartDesk, state, string);
                break;
            }
            case "~prev": {
                state.guide = Math.floorMod(state.guide - 1, GUIDE.length);
                break;
            }
            case "~next": {
                state.guide = (state.guide + 1) % GUIDE.length;
                break;
            }
            case "~skin": {
                classic = !classic;
                break;
            }
            case "~p0": 
            case "~p1": 
            case "~p2": {
                Style.profile = string.charAt(2) - 48;
                classic = false;
                Style.store();
                break;
            }
            case "~map": {
                Style.map = !Style.map;
                Style.store();
                break;
            }
            case "~solo": 
            case "~exit": {
                state.confirm = string;
                break;
            }
            case "~cancel": {
                state.confirm = "";
                break;
            }
            case "~yes": {
                HudLink.Frame frame = HudLink.current;
                String string2 = state.confirm;
                state.confirm = "";
                if (frame == null || !frame.floor().equals(state.floor)) {
                    return;
                }
                if (string2.equals("~exit") && !state.floor.isBlank()) {
                    smartDesk.act("ve");
                }
                if (!string2.equals("~solo") || !state.floor.isBlank() || frame.job() <= 0 || frame.group().replay() || frame.group().waiting() != 0) break;
                smartDesk.act("nhanh");
            }
        }
    }

    static boolean hot(SmartDesk smartDesk, int n, int n2, int n3, int n4) {
        return smartDesk.mouseX >= n && smartDesk.mouseX < n + n3 && smartDesk.mouseY >= n2 && smartDesk.mouseY < n2 + n4;
    }

    static void chip(SmartDesk smartDesk, int n, int n2, int n3, int n4, String string, String string2, int n5, boolean bl) {
        boolean bl2 = Lantern.hot(smartDesk, n += smartDesk.x, n2 += smartDesk.y, n3, n4);
        smartDesk.button(string, "", n, n2, n3, n4, n5, -1, false);
        smartDesk.box(n, n2, n3, n4, bl2 ? -13610646 : (bl ? -15450557 : -14864060));
        if (bl || bl2) {
            smartDesk.box(n, n2 + n4 - 2, n3, 2, n5);
        }
        smartDesk.label(string2, n + 6, n2 + (n4 - 8) / 2, n3 - 12, bl2 || bl ? n5 : -722689);
    }

    static void card(SmartDesk smartDesk, State state, int n, String string, String string2, String string3, int n2, String string4) {
        Style.tile(smartDesk, state, n, string, string2, string3, n2, string4);
    }

    static void status(SmartDesk smartDesk, String string, int n) {
        smartDesk.box(smartDesk.x + 9, smartDesk.y + 48, smartDesk.w - 18, 18, -15654095);
        smartDesk.box(smartDesk.x + 13, smartDesk.y + 55, 4, 4, n);
        smartDesk.label(string, smartDesk.x + 22, smartDesk.y + 53, smartDesk.w - 36, n);
    }

    static void home(SmartDesk smartDesk, HudLink.Frame frame) {
        boolean bl;
        State state = Lantern.state(smartDesk);
        boolean bl2 = !frame.floor().isBlank();
        boolean bl3 = frame.job() <= 0;
        boolean bl4 = bl = frame.quest() > 0 && frame.cleared() >= frame.quest();
        if (!state.floor.equals(frame.floor())) {
            state.floor = frame.floor();
            state.confirm = "";
            state.tab = 0;
        }
        if (Inspect.restore) {
            Inspect.restore = false;
            state.tab = 9;
            state.confirm = "";
            if (Inspect.last != null) {
                Boutique.views.put(smartDesk, Inspect.last);
            }
        }
        if (state.tab == 5) {
            Style.prefs(smartDesk, state);
            return;
        }
        Style.head(smartDesk, state);
        int[] nArray = Readout.values;
        state.focus = Style.profile != 0 ? "" : (state.tab == 4 ? (bl2 ? "~0" : (nArray[9] > 0 ? "tenworld" : (nArray[10] < 6 ? "tenstory" : "ten13"))) : (state.tab != 0 ? "" : (bl2 ? (frame.phase() == 0 ? "san" : (frame.cd() > 0 ? "" : "skill")) : (bl3 ? (nArray[11] == 0 ? "toc" : "nghe") : (bl ? "nv" : (frame.group().replay() ? "tiep" : (frame.group().waiting() > 0 ? "!team" : "scmap")))))));
        state.hint = "\u00d4 vi\u1ec1n s\u00e1ng l\u00e0 g\u1ee3i \u00fd ti\u1ebfp theo.";
        if (!state.confirm.isEmpty()) {
            boolean bl5 = state.confirm.equals("~exit");
            Lantern.status(smartDesk, (String)(bl5 ? "B\u1ea1n mu\u1ed1n r\u00fat kh\u1ecfi t\u1ea7ng " + frame.floor() + "?" : "B\u1ea1n \u0111\u00e3 s\u1eb5n s\u00e0ng v\u00e0o th\u00e1p m\u1ed9t m\u00ecnh?"), bl5 ? -27768 : -12933);
            smartDesk.label(bl5 ? "T\u1ea7ng \u0111ang \u0111\u00e1nh d\u1edf s\u1ebd kh\u00f4ng \u0111\u01b0\u1ee3c t\u00ednh." : "Ki\u1ec3m tra trang b\u1ecb, m\u00e1u v\u00e0 ch\u1ed7 tr\u1ed1ng trong t\u00fai.", smartDesk.x + 14, smartDesk.y + 85, smartDesk.w - 28, -722689);
            smartDesk.label(bl5 ? "Ch\u1ecdn \u1ede l\u1ea1i \u0111\u1ec3 ti\u1ebfp t\u1ee5c chi\u1ebfn \u0111\u1ea5u." : "Mu\u1ed1n bi\u1ebft \u0111\u1ecba h\u00ecnh? Quay l\u1ea1i v\u00e0 ch\u1ecdn Xem t\u1ea7ng k\u1ebf.", smartDesk.x + 14, smartDesk.y + 105, smartDesk.w - 28, -4797992);
            int n = (smartDesk.w - 24) / 2;
            Lantern.chip(smartDesk, 9, 141, n, 29, "~cancel", bl5 ? "\u1ede l\u1ea1i" : "Quay l\u1ea1i", -9771836, true);
            Lantern.chip(smartDesk, 15 + n, 141, n, 29, "~yes", bl5 ? "X\u00e1c nh\u1eadn r\u00fat" : "V\u00e0o ngay", bl5 ? -27768 : -12933, true);
            state.hint = "\u0110\u00f3ng b\u1ea3ng \u0111\u1ec3 b\u1ecf qua thao t\u00e1c n\u00e0y.";
        } else if (state.tab == 12) {
            CloudMap.people(smartDesk, state);
        } else if (state.tab == 11) {
            state.hint = "B\u1eafc \u1edf tr\u00ean \u2022 Ch\u1ea5m tr\u1eafng l\u00e0 b\u1ea1n.";
            CloudMap.draw(smartDesk, state);
        } else if (state.tab >= 8) {
            Boutique.show(smartDesk, state);
        } else if (state.tab == 6) {
            state.hint = "G\u00f5 t\u00ean \u2022 Enter m\u1edf \u2022 + l\u01b0u \u2022 Ghim \u0111\u1ed5i m\u1ee5c ti\u00eau";
            Finder.draw(smartDesk, state);
        } else if (state.tab == 7) {
            Finder.drill(smartDesk, state);
        } else if (state.tab == 4) {
            Style.myth(smartDesk, state, bl2);
        } else if (state.tab == 3) {
            int n;
            String[] stringArray = GUIDE[state.guide];
            Lantern.status(smartDesk, "B\u00e0i " + (state.guide + 1) + " / " + GUIDE.length + "    " + stringArray[0], -12933);
            for (n = 1; n <= 3; ++n) {
                int n2 = smartDesk.y + 75 + (n - 1) * 24;
                smartDesk.box(smartDesk.x + 11, n2, 16, 16, -15056567);
                smartDesk.label("" + n, smartDesk.x + 16, n2 + 4, 8, -9771836);
                smartDesk.label(stringArray[n], smartDesk.x + 34, n2 + 4, smartDesk.w - 47, -722689);
            }
            n = (smartDesk.w - 24) / 2;
            Lantern.chip(smartDesk, 9, 151, n, 21, "~prev", "<   B\u00e0i tr\u01b0\u1edbc", -6829825, false);
            Lantern.chip(smartDesk, 15 + n, 151, n, 21, "~next", state.guide == GUIDE.length - 1 ? "V\u1ec1 b\u00e0i \u0111\u1ea7u   >" : "B\u00e0i ti\u1ebfp   >", -9771836, true);
            state.hint = "Ch\u1ecdn th\u1ebb ph\u00eda tr\u00ean \u0111\u1ec3 th\u1ef1c h\u00e0nh.";
        } else if (state.tab == 1) {
            Lantern.status(smartDesk, "Kh\u00e1m ph\u00e1 \u0111\u1ea3o, linh th\u00fa v\u00e0 c\u00e1c ho\u1ea1t \u0111\u1ed9ng chung", -6829825);
            Lantern.card(smartDesk, state, 0, "~isle", "M\u00e2y \u0110\u00e0o", "B\u1ea3n \u0111\u1ed3 \u2022 10 c\u01b0 d\u00e2n", -9771836, "Ghim \u0111i\u1ec3m \u0111\u1ebfn, g\u1eb7p c\u01b0 d\u00e2n, theo d\u00f5i nh\u1eadt tr\u00ecnh v\u00e0 truy\u1ec7n \u0111\u1ea3o.");
            Lantern.card(smartDesk, state, 1, "zq", "H\u1ea3i \u0110\u0103ng", "Ba l\u1ed1i th\u1eed th\u00e1ch", -12933, "Ch\u1ecdn B\u1ebfn, Ki\u1ebfm ho\u1eb7c \u0110\u00e8n r\u1ed3i \u0111i h\u1ebft ba ch\u1eb7ng.");
            Lantern.card(smartDesk, state, 2, "zhome", "Th\u1ebf gi\u1edbi & bang", "\u0110\u1ea5t, kho v\u00e0 s\u1ef1 ki\u1ec7n", -6829825, "M\u1edf c\u00e1c ho\u1ea1t \u0111\u1ed9ng bang h\u1ed9i, th\u00e1p m\u00f9a v\u00e0 \u0111\u1ea5t.");
            Lantern.card(smartDesk, state, 3, "!guild", "B\u1ea3ng h\u1ed9i", "Vi\u1ec7c chung v\u00e0 \u0111i\u1ec3m h\u1ed9i", -6829825, "Xem c\u00f4ng vi\u1ec7c v\u00e0 m\u1ee5c ti\u00eau c\u1ee7a c\u1ea3 h\u1ed9i.");
            Lantern.card(smartDesk, state, 4, "!port", "B\u1ebfn Sao", "H\u00e0nh tr\u00ecnh v\u00e0 qu\u00e0", -722689, "Xem ti\u1ebfn \u0111\u1ed9 v\u00e0 ph\u1ea7n th\u01b0\u1edfng t\u1ea1i B\u1ebfn Sao.");
            Lantern.card(smartDesk, state, 5, "pet", "Linh th\u00fa", "Alt+N khi \u0111\u00f3ng b\u1ea3ng", -722689, "\u0110\u1ecdc k\u1ef9 n\u0103ng r\u1ed3i ch\u1ecdn b\u1ea1n \u0111\u1ed3ng h\u00e0nh.");
        } else if (state.tab == 2) {
            Lantern.status(smartDesk, "H\u1ed3 s\u01a1, nhi\u1ec7m v\u1ee5 v\u00e0 l\u1ecbch s\u1eed c\u1ee7a b\u1ea1n", -6829825);
            Lantern.card(smartDesk, state, 0, "!journal", "S\u1ed5 d\u1ecb gi\u1edbi", "H\u1ed3 s\u01a1 v\u00e0 m\u1ee5c ti\u00eau", -9771836, "Xem th\u00f4ng tin nh\u00e2n v\u1eadt v\u00e0 c\u00e1c trang ch\u1ec9 d\u1eabn.");
            Lantern.card(smartDesk, state, 1, "!atlas", "Tinh \u0111\u1ed3", "\u0110i\u1ec1u ki\u1ec7n m\u1edf \u00f4", -12933, "Ch\u1ecdn m\u1ed9t \u00f4 \u0111\u1ec3 ki\u1ec3m tra \u0111i\u1ec1u ki\u1ec7n v\u00e0 ph\u1ea7n th\u01b0\u1edfng.");
            Lantern.card(smartDesk, state, 2, "menu", "S\u1ed5 h\u1ed9i", "Ti\u1ebfn \u0111\u1ed9 c\u00e1 nh\u00e2n", -6829825, "Xem nhi\u1ec7m v\u1ee5 c\u00e1 nh\u00e2n v\u00e0 c\u00e1c l\u1ec7nh c\u1ee7a h\u1ed9i.");
            Lantern.card(smartDesk, state, 3, "!log", "Nh\u1eadt k\u00fd & th\u01b0\u1edfng", "Alt+I khi \u0111\u00f3ng b\u1ea3ng", -6829825, "\u0110\u1ecdc l\u1ea1i th\u00f4ng b\u00e1o v\u00e0 ph\u1ea7n th\u01b0\u1edfng trong phi\u00ean.");
            Lantern.card(smartDesk, state, 4, "!reply", "G\u1ee3i \u00fd g\u1ea7n \u0111\u00e2y", "M\u1edf l\u1ea1i ph\u1ea3n h\u1ed3i", -722689, "Xem l\u1ea1i n\u00fat h\u00e0nh \u0111\u1ed9ng. B\u00e1o gi\u00e1 c\u0169 c\u00f3 th\u1ec3 h\u1ebft h\u1ea1n.");
            Lantern.card(smartDesk, state, 5, "~5", "B\u1ed1 c\u1ee5c HUD", Style.PROFILES[Style.profile], -12933, "K\u00e9o c\u00e1c b\u1ea3ng, ch\u1ec9nh m\u00e0u v\u00e0 l\u01b0u ba b\u1ed1 c\u1ee5c.");
        } else if (bl2) {
            boolean bl6 = frame.phase() == 0;
            boolean bl7 = frame.voyage().signal() != 0 && frame.voyage().timer() > 0;
            int n = Math.abs(nArray[0]) - 1;
            if (bl7) {
                Lantern.status(smartDesk, (frame.voyage().signal() > 0 ? "Gi\u1eef v\u1ecb tr\u00ed" : "Di chuy\u1ec3n") + " \u2022 " + frame.voyage().timer() + "s", frame.voyage().signal() > 0 ? -9771836 : -27768);
            } else if (nArray[1] > 0 && n >= 0 && n < 12) {
                Lantern.status(smartDesk, Myth.FORM[n] + " \u2022 " + nArray[1] + "s \u2022 " + (nArray[0] > 0 ? "Gi\u1eef v\u1ecb tr\u00ed" : Myth.HINT[n]), nArray[0] > 0 ? -9771836 : -27768);
            } else {
                Lantern.status(smartDesk, "T\u1ea7ng " + frame.floor() + "   /   " + (String)(bl6 ? "Ch\u1edd s\u1eb5n s\u00e0ng" : "\u0110\u1ee3t " + frame.phase() + "/" + frame.waves() + "    C\u00f2n " + frame.left() + " qu\u00e1i") + "    " + SmartPanel.time(frame.time()), -9771836);
            }
            Lantern.card(smartDesk, state, 0, bl6 ? "san" : "skill", bl6 ? "S\u1eb5n s\u00e0ng" : "K\u1ef9 n\u0103ng", (String)(bl6 ? "X\u00e1c nh\u1eadn v\u00e0o tr\u1eadn" : (frame.cd() > 0 ? "H\u1ed3i chi\u00eau " + frame.cd() + " gi\u00e2y" : "Alt+G \u0111\u1ec3 d\u00f9ng")), -9771836, (String)(bl6 ? "C\u1ea3 \u0111\u1ed9i c\u1ea7n s\u1eb5n s\u00e0ng \u0111\u1ec3 b\u1eaft \u0111\u1ea7u." : (frame.cd() > 0 ? "\u0110ang h\u1ed3i \u2022 Ch\u1edd " + frame.cd() + " gi\u00e2y." : "\u0110\u00f3ng b\u1ea3ng r\u1ed3i b\u1ea5m Alt+G \u0111\u1ec3 d\u00f9ng nhanh.")));
            Lantern.card(smartDesk, state, 1, "phuc", "Ch\u00fac ph\u00fac", "Alt+B khi \u0111\u00f3ng b\u1ea3ng", -12933, "Xem v\u00e0 ch\u1ecdn ch\u00fac ph\u00fac cho tr\u1eadn.");
            Lantern.card(smartDesk, state, 2, "thap", "Lu\u1eadt t\u1ea7ng n\u00e0y", "\u0110i\u1ec1u ki\u1ec7n c\u1ee7a l\u01b0\u1ee3t", -6829825, "Ki\u1ec3m tra th\u1eed th\u00e1ch ph\u1ee5 v\u00e0 m\u1ee5c ti\u00eau ch\u00ednh.");
            Lantern.card(smartDesk, state, 3, "pet", "Linh th\u00fa", "B\u1ea1n \u0111\u1ed3ng h\u00e0nh", -6829825, "Ki\u1ec3m tra kh\u1ea3 n\u0103ng c\u1ee7a linh th\u00fa.");
            Lantern.card(smartDesk, state, 4, "!log", "Nh\u1eadt k\u00fd & th\u01b0\u1edfng", "L\u1ecbch s\u1eed trong phi\u00ean", -722689, "\u0110\u1ecdc k\u1ebft qu\u1ea3 nh\u1eefng l\u01b0\u1ee3t th\u00e1p v\u1eeba qua.");
            Lantern.card(smartDesk, state, 5, "~exit", "R\u00fat lui", "B\u1ecf t\u1ea7ng \u0111ang \u0111\u00e1nh", -27768, "C\u1ea7n x\u00e1c nh\u1eadn. T\u1ea7ng d\u1edf dang s\u1ebd kh\u00f4ng \u0111\u01b0\u1ee3c t\u00ednh.");
        } else {
            Object object;
            boolean bl8 = frame.group().replay();
            boolean bl9 = frame.group().waiting() > 0;
            Object object2 = object = Finder.pin == 0 ? SmartPanel.focus(frame, ClientHud.story).action() : "\u0110ang ghim \u2022 " + Finder.pins[Finder.pin] + "   /   T\u00ecm > Ghim HUD \u0111\u1ec3 \u0111\u1ed5i";
            if (Finder.pin == 1 && Readout.get(16) > 0) {
                object = "C\u1ed1t truy\u1ec7n \u2022 \u0110\u1ee7 m\u1ed1c, m\u1edf Th\u1ea7n tho\u1ea1i \u0111\u1ec3 nh\u1eadn qu\u00e0";
            }
            if (Finder.pin == 2 && Readout.get(36) > 0) {
                object = "Thi\u00ean Quang \u2022 Nh\u1eadn qu\u00e0 t\u1ea1i N\u0103m ch\u01b0\u01a1ng m\u1edbi";
            }
            Lantern.status(smartDesk, (String)(bl3 ? (nArray[11] == 0 ? "B\u01b0\u1edbc 1  \u2022  Ch\u1ecdn t\u1ed9c \u0111\u1ec3 m\u1edf t\u00e1m ngh\u1ec1." : "Lam  /  Ti\u1ebfp theo, ch\u1ecdn m\u1ed9t trong t\u00e1m ngh\u1ec1.") : (bl8 ? "\u0110\u1ed3ng \u00fd \u0111i ti\u1ebfp ho\u1eb7c r\u1eddi nh\u00f3m v\u1eeba qua t\u1ea7ng." : (bl9 ? "\u0110ang gh\u00e9p \u0111\u1ed9i. Ch\u1edd c\u00e1c th\u00e0nh vi\u00ean kh\u00e1c." : (bl ? "\u0110\u00e3 \u0111\u1ee7 m\u1ed1c. M\u1edf \u1ee6y th\u00e1c \u0111\u1ec3 ki\u1ec3m tra ph\u1ea7n th\u01b0\u1edfng." : object)))), bl ? -12933 : -9771836);
            if (bl3) {
                Lantern.card(smartDesk, state, 0, "toc", "1. Ch\u1ecdn t\u1ed9c", "B\u1eaft \u0111\u1ea7u t\u1ea1i \u0111\u00e2y", -9771836, "\u0110\u1ecdc \u0111\u1eb7c \u0111i\u1ec3m t\u1eebng t\u1ed9c r\u1ed3i ch\u1ecdn t\u1ed9c b\u1ea1n th\u00edch.");
                Lantern.card(smartDesk, state, 1, "nghe", "2. Ch\u1ecdn ngh\u1ec1", "C\u1ea7n ch\u1ecdn t\u1ed9c tr\u01b0\u1edbc", -6829825, "Xem t\u00e1m ngh\u1ec1 v\u00e0 ch\u1ecdn c\u00e1ch chi\u1ebfn \u0111\u1ea5u ph\u00f9 h\u1ee3p.");
            } else if (bl8 || bl9) {
                Lantern.card(smartDesk, state, 0, bl8 ? "tiep" : "!team", bl8 ? "\u0110i ti\u1ebfp" : "\u0110ang gh\u00e9p \u0111\u1ed9i", bl8 ? "Gi\u1eef \u0111\u1ed9i v\u1eeba ch\u01a1i" : "Xem h\u00e0ng ch\u1edd", -9771836, "\u0110\u1ee3i \u0111\u1ed3ng \u0111\u1ed9i x\u00e1c nh\u1eadn v\u00e0 c\u00f9ng s\u1eb5n s\u00e0ng.");
                Lantern.card(smartDesk, state, 1, "huy", bl8 ? "Gi\u1ea3i t\u00e1n" : "H\u1ee7y gh\u00e9p \u0111\u1ed9i", "D\u1eebng ch\u1edd", -27768, "R\u1eddi h\u00e0ng ch\u1edd ho\u1eb7c h\u1ee7y l\u01b0\u1ee3t \u0111i ti\u1ebfp c\u1ee7a nh\u00f3m.");
            } else {
                Lantern.card(smartDesk, state, 0, "~solo", "V\u00e0o th\u00e1p solo", "Ch\u01a1i m\u1ed9t m\u00ecnh", -9771836, "Ki\u1ec3m tra trang b\u1ecb r\u1ed3i x\u00e1c nh\u1eadn v\u00e0o th\u00e1p.");
                Lantern.card(smartDesk, state, 1, "!team", "Gh\u00e9p \u0111\u1ed9i", "Nh\u00f3m 2 \u0111\u1ebfn 5 ng\u01b0\u1eddi", -6829825, "Ch\u1ecdn c\u00f9ng c\u1ee1 \u0111\u1ed9i. Khi v\u00e0o ph\u00f2ng, b\u1ea5m S\u1eb5n s\u00e0ng.");
            }
            Lantern.card(smartDesk, state, 2, "scmap", "Xem t\u1ea7ng k\u1ebf", "Xem qu\u00e1i v\u00e0 \u0111\u1ecba h\u00ecnh", -6829825, "Xem \u0111\u1ee3t \u0111\u1ea7u, lu\u1eadt v\u00e0 boss tr\u01b0\u1edbc khi v\u00e0o.");
            Lantern.card(smartDesk, state, 3, "~8", "C\u1eeda h\u00e0ng", "Mua \u0111\u1ed3, v\u00e9 v\u00e0 r\u01b0\u01a1ng", -12933, "Xem m\u00f3n v\u00e0 gi\u00e1 tr\u01b0\u1edbc. Ch\u1ec9 tr\u1ea3 xu khi x\u00e1c nh\u1eadn.");
            Lantern.card(smartDesk, state, 4, "nv", "\u1ee6y th\u00e1c", (String)(bl ? "\u0110\u00e3 \u0111\u1ee7 m\u1ed1c" : (frame.quest() > 0 ? "Ti\u1ebfn \u0111\u1ed9 " + frame.cleared() + " / " + frame.quest() : "Xem m\u1ed1c ti\u1ebfp theo")), bl ? -12933 : -722689, "M\u1edf m\u1ed1c \u0111\u1ec3 xem y\u00eau c\u1ea7u v\u00e0 nh\u1eadn qu\u00e0 khi \u0111\u1ee7 \u0111i\u1ec1u ki\u1ec7n.");
            Lantern.card(smartDesk, state, 5, "qua", "Nh\u1eadn \u0111\u1ed3 th\u00e1p", "D\u1ecdn ch\u1ed7 trong t\u00fai", -722689, "V\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n tr\u01b0\u1edbc khi nh\u1eadn.");
        }
        if (Lantern.hot(smartDesk, smartDesk.x + smartDesk.w - 184, smartDesk.y + 3, 76, 18)) {
            state.hint = "Ki\u1ec3m tra \u0111\u1ed3 \u0111ang m\u1eb7c v\u00e0 h\u01b0\u1edbng n\u00e2ng c\u1ea5p.";
        }
        smartDesk.box(smartDesk.x + 9, smartDesk.y + 180, smartDesk.w - 74, 23, -15720658);
        smartDesk.label(state.hint, smartDesk.x + 15, smartDesk.y + 187, smartDesk.w - 86, -12933);
        Lantern.chip(smartDesk, smartDesk.w - 60, 180, 51, 23, "!close", "\u0110\u00f3ng", -6829825, false);
    }

    static void meter(SmartPanel smartPanel, int n, int n2, int n3, double d, double d2, int n4) {
        int n5;
        smartPanel.box(n, n2, n3, 3, -13875880);
        int n6 = n5 = d2 <= 0.0 ? 0 : (int)Math.round((double)n3 * Math.min(1.0, Math.max(0.0, d / d2)));
        if (n5 > 0) {
            smartPanel.box(n, n2, n5, 3, n4);
            smartPanel.box(n, n2, n5, 1, 0x44FFFFFF);
        }
        if (n3 >= 65) {
            for (int i = 1; i < 5; ++i) {
                smartPanel.box(n + n3 * i / 5, n2, 1, 3, 1745294632);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void render(SmartPanel smartPanel, HudLink.Frame frame, int n, boolean bl, int n2, double d, double d2, int n3, int n4, int n5, int n6, int n7, String string, long l, long l2, int n8) {
        if (classic) {
            smartPanel.render(frame, n, bl, n2, d, d2, n3, n4, n5, n6, n7, string, l, l2, n8);
            return;
        }
        try {
            Overlay.paint(smartPanel, frame, n, bl, n2, d, d2, n3, n4, n5, n6, n7, string, l, l2, Painter.running ? 4096 : n8);
        }
        finally {
            Painter.finish();
        }
    }

    static final class State {
        int tab;
        int guide;
        int page;
        int filter;
        int drill;
        int selected = -1;
        String query = "";
        String confirm = "";
        String floor = "";
        String hint = "";
        String focus = "";

        State() {
        }
    }
}


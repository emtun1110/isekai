/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import vn.isekai.Boutique;
import vn.isekai.Cards;
import vn.isekai.Gala;
import vn.isekai.HudLink;
import vn.isekai.Inspect;
import vn.isekai.Lantern;
import vn.isekai.PortPanel;
import vn.isekai.SmartDesk;
import vn.isekai.Style;

final class DeskGuide {
    static final int GOLD = -11138;
    static final int SEA = -8985649;
    static final int INK = -1181953;
    static final int BLUE = -5449985;
    static final int SOFT = -4732195;
    static final int ROSE = -26478;
    static final Map<String, String> TIPS = Map.ofEntries(Map.entry("nhanh", "B\u1eaft \u0111\u1ea7u m\u1ed9t m\u00ecnh ngay. D\u00f9ng Xem t\u1ea7ng \u0111\u1ec3 chu\u1ea9n b\u1ecb tr\u01b0\u1edbc."), Map.entry("!team", "Ch\u1ecdn c\u00f9ng c\u1ee1 \u0111\u1ed9i, gh\u00e9p ph\u00f2ng r\u1ed3i c\u00f9ng b\u1ea5m S\u1eb5n s\u00e0ng."), Map.entry("huy", "R\u1eddi h\u00e0ng ch\u1edd ho\u1eb7c h\u1ee7y l\u01b0\u1ee3t \u0111i ti\u1ebfp c\u1ee7a nh\u00f3m."), Map.entry("tiep", "Ti\u1ebfp t\u1ee5c v\u1edbi nh\u00f3m v\u1eeba v\u01b0\u1ee3t t\u1ea7ng. Ch\u1edd \u0111\u1ed3ng \u0111\u1ed9i x\u00e1c nh\u1eadn."), Map.entry("toc", "Ch\u1ecdn t\u1ed9c tr\u01b0\u1edbc, sau \u0111\u00f3 ch\u1ecdn ngh\u1ec1 \u0111\u1ec3 v\u00e0o th\u00e1p."), Map.entry("nghe", "Xem h\u01b0\u1edbng chi\u1ebfn \u0111\u1ea5u v\u00e0 ch\u1ecdn m\u1ed9t trong t\u00e1m ngh\u1ec1."), Map.entry("nv", "Xem m\u1ed1c \u1ee7y th\u00e1c. Sau t\u1ea7ng 100, m\u1ed1c m\u1edbi c\u00e1ch 25 t\u1ea7ng."), Map.entry("qua", "D\u1ecdn \u00f4 t\u00fai r\u1ed3i nh\u1eadn \u0111\u1ed3 th\u00e1p \u1edf th\u1ebf gi\u1edbi ch\u00ednh, ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n."), Map.entry("!guild", "M\u1edf vi\u1ec7c h\u1ed9i, \u0111i\u1ec3m h\u1ed9i v\u00e0 c\u00e1c m\u1ee5c ti\u00eau chung."), Map.entry("!atlas", "Theo d\u00f5i Tinh \u0111\u1ed3, \u0111i\u1ec1u ki\u1ec7n m\u1edf v\u00e0 ph\u1ea7n th\u01b0\u1edfng."), Map.entry("!journal", "Xem nh\u00e2n v\u1eadt, m\u1ee5c ti\u00eau, h\u1ed3 s\u01a1 v\u00e0 c\u00e1c trang ch\u1ec9 d\u1eabn."), Map.entry("menu", "Xem ti\u1ebfn \u0111\u1ed9, nhi\u1ec7m v\u1ee5 c\u00e1 nh\u00e2n v\u00e0 c\u00e1c l\u1ec7nh c\u1ee7a h\u1ed9i."), Map.entry("!log", "\u0110\u1ecdc l\u1ea1i k\u1ebft qu\u1ea3 th\u00e1p, qu\u00e0 v\u00e0 th\u00f4ng b\u00e1o trong phi\u00ean."), Map.entry("!reply", "M\u1edf l\u1ea1i c\u00e1c n\u00fat h\u00e0nh \u0111\u1ed9ng g\u1ea7n \u0111\u00e2y. Gi\u00e1 c\u0169 c\u00f3 th\u1ec3 h\u1ebft h\u1ea1n."), Map.entry("zhome", "Bang h\u1ed9i, th\u00e1p m\u00f9a, s\u1ef1 ki\u1ec7n, \u0111\u1ea5t v\u00e0 kho chung."), Map.entry("zq", "Ch\u1ecdn l\u1ed1i B\u1ebfn, Ki\u1ebfm ho\u1eb7c \u0110\u00e8n. Ho\u00e0n t\u1ea5t 3 ch\u1eb7ng \u0111\u1ec3 nh\u1eadn qu\u00e0."), Map.entry("zx", "Di s\u1ea3n, ngh\u1ec1 n\u00e2ng cao, th\u00fa v\u00e0 l\u1ef1a ch\u1ecdn b\u00ed c\u1ea3nh."), Map.entry("trangbi", "Ki\u1ec3m tra \u0111\u1ed3 \u0111ang m\u1eb7c, ch\u1ec9 s\u1ed1 v\u00e0 h\u01b0\u1edbng n\u00e2ng c\u1ea5p."), Map.entry("shop", "Xem m\u00f3n, gi\u00e1 v\u00e0 \u0111i\u1ec1u ki\u1ec7n. Ch\u1ec9 tr\u1ea3 ti\u1ec1n khi x\u00e1c nh\u1eadn."), Map.entry("scmap", "Xem tr\u01b0\u1edbc \u0111\u1ecba h\u00ecnh, qu\u00e1i \u0111\u1ee3t \u0111\u1ea7u v\u00e0 lu\u1eadt t\u1ea7ng k\u1ebf."), Map.entry("!port", "Xem h\u00e0nh tr\u00ecnh v\u00e0 ph\u1ea7n th\u01b0\u1edfng t\u1ea1i B\u1ebfn Sao."), Map.entry("pet", "Ch\u1ecdn b\u1ea1n \u0111\u1ed3ng h\u00e0nh v\u00e0 xem kh\u1ea3 n\u0103ng c\u1ee7a th\u00fa."), Map.entry("maydao", "M\u1edf b\u1ebfn \u0111\u1ea3o \u0111\u1ec3 \u0111i ch\u1ee3, l\u00e0m vi\u1ec7c v\u00e0 t\u0103ng th\u00e2n thi\u1ebft."), Map.entry("thap", "Xem th\u1eed th\u00e1ch v\u00e0 quy lu\u1eadt c\u1ee7a l\u01b0\u1ee3t \u0111ang ch\u01a1i."), Map.entry("san", "X\u00e1c nh\u1eadn v\u00e0o tr\u1eadn. C\u1ea3 \u0111\u1ed9i c\u1ea7n s\u1eb5n s\u00e0ng."), Map.entry("skill", "K\u00edch ho\u1ea1t k\u1ef9 n\u0103ng ngh\u1ec1. Ph\u00edm nhanh Alt + G."), Map.entry("phuc", "Ch\u1ecdn ch\u00fac ph\u00fac. C\u00f3 th\u1ec3 m\u1edf nhanh b\u1eb1ng Alt + B."), Map.entry("ve", "R\u1eddi ph\u00f2ng ngay. T\u1ea7ng ch\u01b0a ho\u00e0n th\u00e0nh s\u1ebd kh\u00f4ng \u0111\u01b0\u1ee3c t\u00ednh."), Map.entry("!close", "\u0110\u00f3ng b\u1ea3ng. D\u00f9ng Alt + V \u0111\u1ec3 m\u1edf l\u1ea1i."));

    DeskGuide() {
    }

    static Map<String, String> labels(Map<String, String> map) {
        int n;
        HashMap<String, String> hashMap = new HashMap<String, String>(map);
        hashMap.put("md", "NH\u1eacT TR\u00ccNH");
        hashMap.put("mdfriends", "S\u1ed4 B\u1ea0N");
        hashMap.put("mdstory", "TH\u01af TR\u00caN M\u00c2Y");
        hashMap.put("mdshop", "QU\u00c0 \u0110\u1ea2O");
        hashMap.put("vqmm", "V\u00d2NG QUAY");
        hashMap.put("vb", "QU\u1ea6Y \u0110\u1eb6C BI\u1ec6T");
        hashMap.put("vbcards", "D\u00d9NG TH\u1eba");
        hashMap.put("vbticket", "NH\u1eacN V\u00c9");
        hashMap.put("vbchance", "T\u1ef6 L\u1ec6");
        hashMap.put("vbbag", "KHO QU\u00c0");
        hashMap.put("vbboxes", "M\u1ede R\u01af\u01a0NG");
        hashMap.put("shop", "C\u1eecA H\u00c0NG");
        hashMap.put("scbuy", "MUA  /  CH\u1eccN QU\u1ea6Y");
        hashMap.put("farm", "B\u00c1N  /  THU MUA");
        hashMap.put("scmoney", "CH\u1ee2 & NG\u00c2N H\u00c0NG");
        hashMap.put("scgear", "R\u00c8N & N\u00c2NG C\u1ea4P");
        hashMap.put("sctravel", "TH\u1ebe GI\u1edaI & NHI\u1ec6M V\u1ee4");
        hashMap.put("scmap", "XEM TR\u01af\u1edaC T\u1ea6NG");
        for (n = 0; n < 6; ++n) {
            hashMap.put("tab" + n, "MUA  /  QU\u1ea6Y " + (n + 1));
        }
        for (n = 0; n < 216; ++n) {
            hashMap.put("vbi" + n, "CHI TI\u1ebeT V\u1eacT PH\u1ea8M");
            hashMap.put("vbp" + n, "GI\u00c1 7 NG\u00c0Y");
        }
        for (n = 0; n < 36; ++n) {
            hashMap.put("buy" + n, "MUA  /  CHI TI\u1ebeT");
            hashMap.put("ok_buy" + n, "K\u1ebeT QU\u1ea2 MUA");
        }
        for (n = 0; n < 8; ++n) {
            hashMap.put("sell" + n, "B\u00c1N  /  CHI TI\u1ebeT");
            hashMap.put("ok_sell" + n, "K\u1ebeT QU\u1ea2 B\u00c1N");
        }
        for (String string : "ten tenjob tenpet tengear tenworld tenhome tenstory tenmarket tenguild tenevent tenroad tentalk".split(" ")) {
            hashMap.put(string, "TH\u1ea6N THO\u1ea0I");
        }
        return Map.copyOf(hashMap);
    }

    static void home(SmartDesk smartDesk, HudLink.Frame frame) {
        Lantern.home(smartDesk, frame);
    }

    static boolean shelf(String string) {
        return string.equals("shop") || string.equals("scbuy") || string.equals("scmoney") || string.equals("scgear") || string.equals("sctravel") || string.equals("farm") || string.length() == 4 && string.startsWith("tab") && string.charAt(3) >= '0' && string.charAt(3) <= '5';
    }

    static void results(SmartDesk smartDesk) {
        int n;
        int n2;
        if (PortPanel.draw(smartDesk)) {
            return;
        }
        if (Inspect.tickets(smartDesk)) {
            return;
        }
        if (Inspect.show(smartDesk)) {
            return;
        }
        if (smartDesk.kind == 2 && Boutique.wheel(smartDesk)) {
            return;
        }
        String string = SmartDesk.awaiting;
        ArrayList<SmartDesk.Row> arrayList = SmartDesk.reply;
        if (smartDesk.kind != 2 || !DeskGuide.shelf(string) || arrayList.size() < 2 || arrayList.size() > 9 || !arrayList.get(0).id().isEmpty()) {
            Gala.results(smartDesk);
            return;
        }
        for (n2 = 1; n2 < arrayList.size(); ++n2) {
            if (!arrayList.get(n2).id().isEmpty() && arrayList.get(n2).label().contains("\u2022")) continue;
            Gala.results(smartDesk);
            return;
        }
        smartDesk.pages = 1;
        smartDesk.page = 0;
        smartDesk.label(arrayList.get(0).label(), smartDesk.x + 10, smartDesk.y + 29, smartDesk.w - 20, -5449985);
        n2 = (smartDesk.w - 24) / 2;
        int n3 = (smartDesk.h - 70) / (arrayList.size() / 2);
        n3 = Math.min(n3, 60);
        for (n = 0; n < arrayList.size() - 1; ++n) {
            boolean bl;
            SmartDesk.Row row = arrayList.get(n + 1);
            String string2 = row.label();
            int n4 = string2.indexOf(8226);
            String string3 = string2.substring(0, n4).trim();
            String string4 = string2.substring(n4 + 1).trim();
            int n5 = smartDesk.x + 9 + n % 2 * (n2 + 6);
            int n6 = smartDesk.y + 44 + n / 2 * n3;
            boolean bl2 = bl = smartDesk.mouseX >= n5 && smartDesk.mouseX < n5 + n2 && smartDesk.mouseY >= n6 && smartDesk.mouseY < n6 + n3 - 3;
            int n7 = string4.contains("thi\u1ebfu") || string4.contains("c\u1ea7n T") || string4.contains("\u0111\u1ebfn ch\u1ee3") ? -26478 : (string4.contains("\u2193") || row.id().startsWith("sell") ? -11138 : -8985649);
            smartDesk.button(row.id(), "", n5, n6, n2, n3 - 3, n7, -1, false);
            smartDesk.box(n5 + 1, n6 + 2, 2, n3 - 7, n7);
            int n8 = n6 + (n3 - 23) / 2;
            Style.glyph(smartDesk, Cards.describe(row.id(), string3).icon(), n5 + 6, n8 + 4, n7, 2);
            smartDesk.label(string3, n5 + 24, n8, n2 - 27, bl ? -11138 : -1181953);
            smartDesk.label(string4, n5 + 24, n8 + 11, n2 - 27, n7);
        }
        n = smartDesk.x + 9;
        int n9 = smartDesk.y + smartDesk.h - 24;
        smartDesk.button("!home", "B\u1ea3ng ch\u00ednh", n, n9, 73, 19, -5449985, -1, false);
        if (!string.equals("shop")) {
            smartDesk.button(string.startsWith("tab") ? "scbuy" : "shop", string.startsWith("tab") ? "\u0110\u1ed5i qu\u1ea7y" : "C\u1eeda h\u00e0ng", n + 77, n9, 73, 19, -8985649, -1, false);
        }
        if (string.equals("tab3")) {
            smartDesk.button("chomay", "\u0110\u1ebfn ch\u1ee3", n + 154, n9, 63, 19, -11138, -1, false);
        }
        smartDesk.button("!close", "\u0110\u00f3ng", smartDesk.x + smartDesk.w - 62, n9, 53, 19, -4732195, -1, false);
    }
}


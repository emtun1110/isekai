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
import java.util.Properties;
import vn.isekai.HudLink;
import vn.isekai.Lantern;
import vn.isekai.Plan;
import vn.isekai.Readout;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;
import vn.isekai.Studio;

final class Style {
    static final String[] PROFILES;
    static final String[] keys;
    static final int[][] GL;
    static final Path config;
    static int profile;
    static boolean map;

    Style() {
    }

    static int icon(String string) {
        return switch (string) {
            case "toc", "!journal" -> 0;
            case "nghe", "tenjob", "skill", "~solo", "tiep" -> 1;
            case "!team", "!guild" -> 2;
            case "scmap", "thap", "tenroad" -> 3;
            case "qua", "!reply" -> 4;
            case "zhome", "tenguild" -> 5;
            case "!port", "~isle", "maydao", "tenworld" -> 6;
            case "menu", "tenstory", "nv" -> 7;
            case "!log" -> 8;
            case "pet", "tenpet", "tenpetuse" -> 9;
            case "tenmarket" -> 10;
            case "shop", "~8" -> 11;
            case "san", "~skin" -> 12;
            case "zq" -> 13;
            case "!atlas", "phuc", "ten" -> 14;
            case "tenhome" -> 15;
            case "tenevent", "~exit" -> 16;
            case "tengear", "ten13forge" -> 18;
            case "ten13", "ten13story" -> 14;
            case "~7", "ten13hunt" -> 16;
            case "moon" -> 13;
            default -> 19;
        };
    }

    static void glyph(SmartDesk smartDesk, int n, int n2, int n3, int n4, int n5) {
        for (int i = 0; i < 7; ++i) {
            for (int j = 0; j < 7; ++j) {
                if ((GL[n][i] & 64 >> j) == 0) continue;
                smartDesk.box(n2 + j * n5, n3 + i * n5, n5, n5, n4);
            }
        }
    }

    static void sigil(SmartPanel smartPanel, int n, int n2, int n3, int n4) {
        for (int i = 0; i < 7; ++i) {
            for (int j = 0; j < 7; ++j) {
                if ((GL[n][i] & 64 >> j) == 0) continue;
                smartPanel.box(n2 + j, n3 + i, 1, 1, n4);
            }
        }
    }

    static void store() {
        try {
            Files.createDirectories(config.getParent(), new FileAttribute[0]);
            Files.writeString(config, (CharSequence)("profile=" + profile + "\nmap=" + (map ? "on" : "off") + "\n"), new OpenOption[0]);
        }
        catch (Exception exception) {
            System.err.println("[ISEKAI] HUD preferences not saved " + String.valueOf(exception));
        }
    }

    static void head(SmartDesk smartDesk, Lantern.State state) {
        int n = smartDesk.x;
        int n2 = smartDesk.y;
        int n3 = smartDesk.w;
        smartDesk.box(n + 2, n2 + 22, n3 - 4, 187, -15985114);
        smartDesk.box(n + 8, n2 + 23, n3 - 16, 1, -14271662);
        int n4 = 2;
        int n5 = (n3 - 28) / 6;
        int[] nArray = new int[]{0, 4, 1, 2, 3, 6};
        for (int i = 0; i < 6; ++i) {
            int n6 = nArray[i];
            int n7 = n + 9 + i * (n5 + n4);
            int n8 = n6 == 4 ? -12933 : (n6 == 6 ? -6829825 : -9771836);
            boolean bl = n6 == state.tab || n6 == 1 && (state.tab == 11 || state.tab == 12) || n6 == 0 && state.tab >= 8 && state.tab <= 10 || n6 == 6 && state.tab == 7 || n6 == 2 && state.tab == 5;
            boolean bl2 = Lantern.hot(smartDesk, n7, n2 + 26, n5, 18);
            smartDesk.button("~" + n6, "", n7, n2 + 26, n5, 18, n8, -1, false);
            smartDesk.box(n7, n2 + 26, n5, 18, bl ? -14661289 : (bl2 ? -14400934 : -15390661));
            if (bl) {
                smartDesk.box(n7, n2 + 42, n5, 2, n8);
            }
            Style.glyph(smartDesk, (new int[]{6, 14, 15, 0, 7, 24})[i], n7 + 4, n2 + 31, bl ? n8 : -4797992, 1);
            String[] stringArray = new String[]{"Ch\u01a1i", "Th\u1ea7n", "V\u00f9ng", "T\u00f4i", "H\u1ecdc", "T\u00ecm"};
            String[] stringArray2 = new String[]{"H\u00e0nh tr\u00ecnh", "Th\u1ea7n tho\u1ea1i", "Th\u1ebf gi\u1edbi", "C\u00e1 nh\u00e2n", "H\u01b0\u1edbng d\u1eabn", "T\u00ecm"};
            if (n5 >= 60 && i < 2) {
                smartDesk.box(n7 + 2, n2 + 28, 12, 13, bl ? -14661289 : (bl2 ? -14400934 : -15390661));
            }
            int n9 = n5 >= 60 && i < 2 ? 4 : 14;
            smartDesk.label(n5 < 60 ? stringArray[i] : stringArray2[i], n7 + n9, n2 + 31, n5 - n9 - 1, bl ? n8 : -722689);
        }
    }

    static void tile(SmartDesk smartDesk, Lantern.State state, int n, String string, String string2, String string3, int n2, String string4) {
        int n3;
        int n4 = (smartDesk.w - 24) / 2;
        int n5 = smartDesk.x + 9 + n % 2 * (n4 + 6);
        int n6 = smartDesk.y + 71 + n / 2 * 35;
        boolean bl = Lantern.hot(smartDesk, n5, n6, n4, 31);
        boolean bl2 = string.equals(state.focus);
        int n7 = n3 = bl2 ? -9771836 : n2;
        int n8 = bl ? -14597287 : (bl2 ? -15648706 : -15390914);
        smartDesk.button(string, "", n5, n6, n4, 31, n3, -1, false);
        smartDesk.box(n5 + 2, n6, n4 - 4, 31, bl || bl2 ? n3 : -13548195);
        smartDesk.box(n5, n6 + 2, n4, 27, bl || bl2 ? n3 : -13548195);
        smartDesk.box(n5 + 2, n6 + 1, n4 - 4, 29, n8);
        smartDesk.box(n5 + 1, n6 + 2, n4 - 2, 27, n8);
        smartDesk.box(n5 + 3, n6 + 3, 26, 25, -15983827);
        smartDesk.box(n5 + 4, n6 + 4, 24, 2, n3);
        Style.glyph(smartDesk, Style.icon(string), n5 + 9, n6 + 10, n3, 2);
        smartDesk.label(string2, n5 + 34, n6 + 5, n4 - 40, -722689);
        smartDesk.label(string3, n5 + 34, n6 + 18, n4 - 38, bl || bl2 ? n3 : -4797992);
        if (bl2) {
            smartDesk.box(n5 + n4 - 13, n6 + 2, 10, 2, n3);
            smartDesk.box(n5 + n4 - 5, n6 + 2, 2, 6, n3);
        }
        if (bl) {
            state.hint = string4;
        }
    }

    static void myth(SmartDesk smartDesk, Lantern.State state, boolean bl) {
        if (bl) {
            Lantern.status(smartDesk, "Trong th\u00e1p  /  \u01afu ti\u00ean giao tranh v\u00e0 n\u00e9 chi\u00eau", -12933);
            Lantern.card(smartDesk, state, 0, "tenpetuse", "G\u1ecdi linh th\u00fa", (String)(HudLink.current != null && HudLink.current.phase() == 0 ? "Ch\u1edd v\u00e0o tr\u1eadn" : (Readout.values[14] > 0 ? "H\u1ed3i " + Readout.values[14] + " gi\u00e2y" : "Th\u00fa b\u1eadc 1 tr\u1edf l\u00ean")), -9771836, "K\u1ef9 n\u0103ng ch\u1ee7 \u0111\u1ed9ng c\u00f3 chung h\u1ed3i chi\u00eau v\u1edbi \u0111\u00f2n ph\u1ed1i h\u1ee3p.");
            Lantern.card(smartDesk, state, 1, "thap", "Lu\u1eadt t\u1ea7ng", "Xem th\u1eed th\u00e1ch", -12933, "Ki\u1ec3m tra \u0111i\u1ec1u ki\u1ec7n tr\u01b0\u1edbc khi chi\u1ebfn \u0111\u1ea5u.");
            Lantern.card(smartDesk, state, 2, "!atlas", "Tinh \u0111\u1ed3", "\u00d4 v\u00e0 ph\u1ea7n th\u01b0\u1edfng", -6829825, "Xem ti\u1ebfn \u0111\u1ed9 c\u1ee7a b\u1ea1n.");
            Lantern.card(smartDesk, state, 3, "!log", "Nh\u1eadt k\u00fd", "Th\u00f4ng b\u00e1o trong phi\u00ean", -6829825, "Xem l\u1ea1i h\u01b0\u1edbng d\u1eabn khi v\u00e0o ph\u00f2ng.");
            Lantern.card(smartDesk, state, 4, "~0", "V\u1ec1 tr\u1eadn", "M\u1edf H\u00e0nh tr\u00ecnh", -722689, "Xem k\u1ef9 n\u0103ng v\u00e0 ch\u00fac ph\u00fac.");
            Lantern.card(smartDesk, state, 5, "~7", "T\u1eadp n\u00e9 boss", "12 v\u00f9ng chi\u00eau", -722689, "B\u1ea3ng t\u1eadp kh\u00f4ng t\u1ea1m d\u1eebng tr\u1eadn th\u1eadt.");
            return;
        }
        boolean bl2 = Readout.values[9] > 0;
        Lantern.status(smartDesk, bl2 ? "Tam Th\u00e0nh   /   G\u1eb7p ng\u01b0\u1eddi gi\u1eef th\u00e0nh ho\u1eb7c v\u1ec1 nh\u00e0" : "Ch\u1ecdn m\u1ed9t h\u01b0\u1edbng ph\u00e1t tri\u1ec3n ho\u1eb7c m\u1edf T\u1ea5t c\u1ea3", -12933);
        Lantern.card(smartDesk, state, 0, "tenstory", "C\u1ed1t truy\u1ec7n", (String)(Readout.get(16) > 0 ? "\u0110\u1ee7 m\u1ed1c \u2022 Nh\u1eadn qu\u00e0" : (Readout.get(10) >= 6 ? "Ho\u00e0n t\u1ea5t" : "Ch\u01b0\u01a1ng " + Math.min(6, Readout.values[10] + 1) + " / 6")), -9771836, "\u0110\u1ecdc l\u1eddi Lam v\u00e0 nh\u1eadn th\u01b0\u1edfng khi \u0111\u1ee7 m\u1ee5c ti\u00eau.");
        Lantern.card(smartDesk, state, 1, "tenjob", "Th\u1ee9c t\u1ec9nh", "Ba nh\u00e1nh m\u1ed7i ngh\u1ec1", -12933, "M\u1edf sau khi ho\u00e0n th\u00e0nh m\u1ed9t t\u1ea7ng m\u1edbi.");
        Lantern.card(smartDesk, state, 2, "tenworld", "Tam Th\u00e0nh", "G\u1eb7p NPC v\u00e0 giao h\u00e0ng", -6829825, "Kh\u1edfi h\u00e0nh t\u1eeb th\u1ebf gi\u1edbi ch\u00ednh, tr\u1edf v\u1ec1 t\u1eeb Tam Th\u00e0nh.");
        Lantern.card(smartDesk, state, 3, "ten13", "Thi\u00ean Quang", (String)(Readout.get(36) > 0 ? "\u0110\u1ee7 m\u1ed1c \u2022 Nh\u1eadn qu\u00e0" : "Ch\u01b0\u01a1ng " + Readout.get(29) + "/5  \u2022  13.0"), -12933, "Th\u1ee9c t\u1ec9nh II, ngh\u1ec1, h\u1ee3p \u0111\u1ed3ng, ho\u1ea1t \u0111\u1ed9ng bang v\u00e0 hi\u1ec7u \u1ee9ng.");
        Lantern.card(smartDesk, state, 4, bl2 ? "tenback" : "tenevent", bl2 ? "V\u1ec1 nh\u00e0" : "S\u1ef1 ki\u1ec7n", bl2 ? "R\u1eddi Tam Th\u00e0nh" : "\u0110\u1ea5u tr\u01b0\u1eddng m\u1ed7i ng\u00e0y", -722689, "Ki\u1ec3m tra \u0111i\u1ec3m \u0111\u1ebfn v\u00e0 \u0111i\u1ec1u ki\u1ec7n.");
        Lantern.card(smartDesk, state, 5, "ten", "T\u1ea5t c\u1ea3", "Ng\u1ecdc, th\u00fa, bang, ch\u1ee3", -12933, "M\u1edf to\u00e0n b\u1ed9 t\u00ednh n\u0103ng m\u1edbi, g\u1ed3m c\u1ea3 l\u1ed9 tr\u00ecnh th\u00e1p.");
    }

    static void prefs(SmartDesk smartDesk, Lantern.State state) {
        Studio.of(smartDesk).draw(smartDesk);
    }

    static {
        block9: {
            PROFILES = new String[]{"Ng\u01b0\u1eddi m\u1edbi", "Ti\u00eau chu\u1ea9n", "Chuy\u00ean s\u00e2u"};
            keys = new String[]{"T\u1ed9c", "Ngh\u1ec1", "\u0110\u1ed9i", "Th\u00e1p", "Th\u01b0\u1edfng", "Bang", "B\u1ebfn", "S\u1ed5", "Nh\u1eadt k\u00fd", "Linh th\u00fa", "Ti\u1ec1n", "C\u1eeda h\u00e0ng", "Khi\u00ean", "\u0110\u00e8n", "Sao", "Nh\u00e0", "L\u1eeda", "Hoa", "\u0110\u00e1", "H\u01b0\u1edbng"};
            GL = new int[][]{{28, 62, 107, 127, 54, 34, 20}, {1, 3, 6, 76, 56, 24, 36}, {34, 85, 34, 8, 54, 85, 85}, {8, 28, 8, 62, 28, 28, 127}, {34, 85, 62, 127, 42, 42, 62}, {65, 99, 119, 127, 42, 62, 62}, {8, 12, 14, 8, 127, 62, 85}, {65, 119, 73, 73, 73, 119, 65}, {63, 33, 45, 33, 45, 33, 63}, {34, 85, 8, 54, 127, 127, 54}, {28, 34, 73, 85, 73, 34, 28}, {62, 127, 85, 34, 34, 42, 62}, {8, 62, 127, 107, 62, 28, 8}, {28, 34, 42, 42, 28, 8, 28}, {8, 8, 127, 62, 28, 54, 34}, {8, 28, 62, 127, 34, 42, 42}, {8, 12, 44, 62, 127, 119, 62}, {8, 42, 28, 119, 28, 42, 8}, {28, 54, 107, 85, 42, 20, 8}, {28, 34, 65, 73, 65, 34, 28}, {127, 73, 62, 42, 62, 73, 127}, {28, 42, 93, 119, 93, 42, 28}, {54, 127, 127, 62, 28, 8, 0}, {8, 28, 62, 127, 127, 62, 28}, {28, 34, 66, 34, 29, 2, 1}};
            config = Path.of("config", "isekai-myth-hud.properties");
            profile = 0;
            map = true;
            try {
                if (!Files.isRegularFile(config, new LinkOption[0])) break block9;
                Properties properties = new Properties();
                try (InputStream inputStream = Files.newInputStream(config, new OpenOption[0]);){
                    properties.load(inputStream);
                }
                profile = Math.max(0, Math.min(2, Integer.parseInt(properties.getProperty("profile", "0"))));
                map = !"off".equals(properties.getProperty("map"));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        if (Plan.live.custom) {
            profile = Plan.live.active().profile;
            map = Plan.live.active().parts[11].enabled;
        }
    }
}


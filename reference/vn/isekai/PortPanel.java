/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Cards;
import vn.isekai.SmartDesk;

final class PortPanel {
    PortPanel() {
    }

    static boolean draw(SmartDesk smartDesk) {
        String[] stringArray;
        boolean bl;
        if (smartDesk.kind != 2 || smartDesk.h < 194) {
            return false;
        }
        String string = null;
        String string2 = "";
        String string3 = "";
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;
        for (SmartDesk.Row row : SmartDesk.reply) {
            String string4 = row.id();
            if (string4.equals("mdptrade")) {
                bl2 = true;
                continue;
            }
            if (string4.startsWith("mdpok")) {
                string = string4;
                continue;
            }
            if (string4.equals("mdport")) {
                bl3 = true;
                continue;
            }
            if (string4.equals("mdplight")) {
                bl4 = true;
                continue;
            }
            if (string4.equals("mdpcancel")) {
                bl5 = true;
                continue;
            }
            if (!string4.isEmpty()) continue;
            if (row.label().contains("V\u00ed T\u00e2n C\u1ea3ng")) {
                string2 = row.label();
                continue;
            }
            string3 = row.label();
        }
        boolean bl6 = bl = string != null;
        if (!bl3 || string2.isEmpty() || !(!bl ? bl2 && bl4 : bl5)) {
            return false;
        }
        smartDesk.page = 0;
        smartDesk.pages = 1;
        int n = smartDesk.x + 10;
        int n2 = smartDesk.w - 20;
        int n3 = smartDesk.y;
        smartDesk.box(n, n3 + 25, n2, 20, -15652037);
        smartDesk.label(string2, n + 6, n3 + 31, n2 - 12, -11138);
        smartDesk.label(string3, n + 4, n3 + 51, n2 - 8, bl ? -26478 : -8985649);
        if (bl) {
            String[] stringArray2 = new String[3];
            stringArray2[0] = "mdpcancel";
            stringArray2[1] = "mdport";
            stringArray = stringArray2;
            stringArray2[2] = string;
        } else {
            String[] stringArray3 = new String[3];
            stringArray3[0] = "mdptrade";
            stringArray3[1] = "mdplight";
            stringArray = stringArray3;
            stringArray3[2] = "mdport";
        }
        String[] stringArray4 = stringArray;
        for (int i = 0; i < 3; ++i) {
            Cards.row(smartDesk, stringArray4[i], "T\u00e2n C\u1ea3ng", n, n3 + 66 + 33 * i, n2, 30, -8985649, 0, false);
        }
        smartDesk.button("!home", "B\u1ea3ng ch\u00ednh", n, n3 + smartDesk.h - 24, 85, 19, -5449985, -1, false);
        smartDesk.button("!close", "\u0110\u00f3ng", n + n2 - 51, n3 + smartDesk.h - 24, 51, 19, -4732195, -1, false);
        return true;
    }
}


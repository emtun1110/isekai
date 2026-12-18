/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Properties;
import java.util.WeakHashMap;
import vn.isekai.ClientHud;
import vn.isekai.Demo;
import vn.isekai.Lantern;
import vn.isekai.Painter;
import vn.isekai.Plan;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;
import vn.isekai.Style;

final class Studio {
    static final Map<SmartDesk, Studio> drafts = new WeakHashMap<SmartDesk, Studio>();
    Plan.Book edit = Plan.Book.decode(Plan.live.encode());
    int selected = 1;
    int drag = -1;
    int scene = 0;
    boolean list;
    boolean reset;
    boolean changed;
    boolean full;
    String message = "";
    String hover = "";
    int x;
    int y;
    int w;
    int h;
    int worldW;
    int worldH;
    boolean mirror;
    double ox;
    double oy;
    Plan.Rect[] placed;
    long stamp;
    final ArrayDeque<Properties> history = new ArrayDeque();
    boolean moving;
    static final int BG = -16050135;
    static final int CARD = -15258301;
    static final int HOVER = -14072227;

    static Studio of(SmartDesk smartDesk2) {
        return drafts.computeIfAbsent(smartDesk2, smartDesk -> new Studio());
    }

    Studio() {
        if (!Plan.live.custom) {
            this.edit.plans[0].profile = Style.profile;
            this.edit.plans[0].parts[11].enabled = Style.map;
        }
    }

    void remember() {
        if (this.history.size() >= 32) {
            this.history.removeFirst();
        }
        this.history.addLast(this.edit.encode());
        this.changed = true;
    }

    void say(String string) {
        this.stamp = System.currentTimeMillis();
        this.message = string;
    }

    void choose(int n) {
        this.selected = n;
        this.reset = false;
        this.list = false;
        this.message = "";
    }

    void click(SmartDesk smartDesk, String string) {
        this.drag = -1;
        this.message = "";
        if (!string.equals("reset")) {
            this.reset = false;
        }
        Plan plan = this.edit.active();
        Plan.Part part = plan.parts[this.selected];
        if (string.startsWith("pick")) {
            this.choose(Integer.parseInt(string.substring(4)));
            return;
        }
        if (string.startsWith("move")) {
            int n = Integer.parseInt(string.substring(4));
            this.choose(n);
            if (this.placed == null || this.placed[n] == null) {
                return;
            }
            this.drag = n;
            Plan.Rect rect = this.placed[n];
            this.ox = (double)(smartDesk.mouseX - this.x) - (double)rect.x() * (double)this.w / (double)this.worldW;
            this.oy = (double)(smartDesk.mouseY - this.y) - (double)rect.y() * (double)this.h / (double)this.worldH;
            return;
        }
        if (string.startsWith("slot")) {
            this.remember();
            this.edit.slot = string.charAt(4) - 48;
            this.list = false;
            this.say("\u0110ang xem " + Plan.SLOT[this.edit.slot] + " \u2022 B\u1ea5m L\u01b0u \u0111\u1ec3 d\u00f9ng");
            return;
        }
        switch (string) {
            case "full": {
                this.full = !this.full;
                return;
            }
            case "list": {
                this.list = !this.list;
                return;
            }
            case "scene": {
                this.scene = (this.scene + 1) % 3;
                return;
            }
            case "back": {
                drafts.remove((Object)smartDesk);
                Lantern.state((SmartDesk)smartDesk).tab = 2;
                return;
            }
            case "undo": {
                if (!this.history.isEmpty()) {
                    this.edit = Plan.Book.decode(this.history.removeLast());
                    this.changed = !this.history.isEmpty();
                    this.say("\u0110\u00e3 ho\u00e0n t\u00e1c m\u1ed9t b\u01b0\u1edbc");
                } else {
                    this.say("Ch\u01b0a c\u00f3 thay \u0111\u1ed5i");
                }
                return;
            }
            case "save": {
                this.edit.custom = true;
                try {
                    this.edit.save(Plan.FILE);
                    Plan.live = Plan.Book.decode(this.edit.encode());
                    Lantern.classic = false;
                    Style.profile = Plan.live.active().profile;
                    Style.map = Plan.live.active().parts[11].enabled;
                    Painter.invalidate();
                    this.history.clear();
                    this.changed = false;
                    this.say("\u0110\u00e3 l\u01b0u \u2022 " + Plan.SLOT[this.edit.slot] + " \u0111ang d\u00f9ng");
                }
                catch (Exception exception) {
                    this.say("L\u1ed7i ghi config \u2022 Ch\u01b0a \u00e1p d\u1ee5ng");
                }
                return;
            }
            case "reset": {
                if (!this.reset) {
                    this.reset = true;
                    this.say("B\u1ea5m M\u1eb7c \u0111\u1ecbnh l\u1ea7n n\u1eefa \u0111\u1ec3 \u0111\u1eb7t l\u1ea1i \u00f4 n\u00e0y");
                    return;
                }
                this.remember();
                this.edit.plans[this.edit.slot] = new Plan(this.edit.slot);
                this.reset = false;
                this.say("\u0110\u00e3 \u0111\u1eb7t l\u1ea1i \u00f4 \u2022 C\u00f3 th\u1ec3 ho\u00e0n t\u00e1c");
                return;
            }
        }
        this.remember();
        switch (string) {
            case "grid": {
                plan.snap = !plan.snap;
                break;
            }
            case "mode": {
                plan.profile = (plan.profile + 1) % 3;
                break;
            }
            case "show": {
                boolean bl = part.enabled = !part.enabled;
                if (part.enabled || this.selected != 6 && this.selected != 15) break;
                this.say("\u0110\u00e3 t\u1eaft c\u1ea3nh b\u00e1o \u2022 Ch\u00fa \u00fd khi \u0111\u00e1nh boss");
                break;
            }
            case "smaller": 
            case "larger": {
                part.size = Plan.clamp(part.size + (string.equals("larger") ? 10 : -10), 70, 150);
                break;
            }
            case "dim": 
            case "lit": {
                part.alpha = Plan.clamp(part.alpha + (string.equals("lit") ? 5 : -5), 25, 100);
                break;
            }
            case "origin": {
                plan.parts[this.selected] = new Plan((int)this.edit.slot).parts[this.selected];
                break;
            }
            default: {
                if (!string.startsWith("tone")) break;
                part.hue = string.charAt(4) - 48;
            }
        }
    }

    static void press(Object object) {
        Studio studio = drafts.get(object);
        if (studio != null) {
            studio.drag = -1;
            studio.moving = false;
        }
    }

    static void move(Object object, double d, double d2, int n) {
        SmartDesk smartDesk;
        block7: {
            block6: {
                if (!(object instanceof SmartDesk)) break block6;
                smartDesk = (SmartDesk)((Object)object);
                if (n == 0 && smartDesk.kind == 0 && Lantern.state((SmartDesk)smartDesk).tab == 5) break block7;
            }
            return;
        }
        Studio studio = drafts.get((Object)smartDesk);
        if (studio == null || studio.drag < 0 || studio.placed == null) {
            return;
        }
        Plan.Rect rect = studio.placed[studio.drag];
        if (rect == null) {
            return;
        }
        if (!studio.moving) {
            studio.remember();
            studio.moving = true;
        }
        Plan.Part part = studio.edit.active().parts[studio.drag];
        int n2 = (int)Math.round(1000.0 * (d - (double)studio.x - studio.ox) * (double)studio.worldW / (double)studio.w / (double)Math.max(1, studio.worldW - rect.w()));
        part.x = Plan.clamp(studio.mirror ? 1000 - n2 : n2, 0, 1000);
        part.y = Plan.clamp((int)Math.round(1000.0 * (d2 - (double)studio.y - studio.oy) * (double)studio.worldH / (double)studio.h / (double)Math.max(1, studio.worldH - rect.h())), 0, 1000);
    }

    void btn(SmartDesk smartDesk, String string, String string2, int n, int n2, int n3, int n4, int n5, boolean bl, String string3) {
        int n6 = smartDesk.x + n;
        int n7 = smartDesk.y + n2;
        boolean bl2 = Lantern.hot(smartDesk, n6, n7, n3, n4);
        smartDesk.button((String)(string.startsWith("~") ? string : "~hud" + string), "", n6, n7, n3, n4, n5, -1, false);
        smartDesk.box(n6, n7, n3, n4, bl2 ? -14072227 : (bl ? -14990006 : -15258301));
        if (bl || bl2) {
            smartDesk.box(n6, n7 + n4 - 2, n3, 2, n5);
        }
        smartDesk.label(string2, n6 + 4, n7 + (n4 - 8) / 2, n3 - 7, bl || bl2 ? n5 : -722689);
        if (bl2) {
            this.hover = string3;
        }
    }

    void canvas(SmartDesk smartDesk, int n) {
        int n2;
        this.x = smartDesk.x + 9;
        this.y = smartDesk.y + 62;
        this.w = n;
        this.h = 98;
        int n3 = smartDesk.gui == null ? 640 : smartDesk.gui.m_280182_();
        int n4 = smartDesk.gui == null ? 360 : smartDesk.gui.m_280206_();
        float f = smartDesk.gui == null ? 1.0f : SmartPanel.scale(n3, n4);
        this.worldW = (int)((float)n3 / f) - 16;
        this.worldH = (int)((float)n4 / f) - (int)Math.ceil(49.0f / f) - 11;
        this.mirror = smartDesk.gui != null && ClientHud.right;
        Plan plan = this.edit.active();
        this.placed = plan.solve(this.worldW, this.worldH, this.mirror);
        smartDesk.box(this.x, this.y, this.w, this.h, -16050135);
        if (plan.snap) {
            for (n2 = 1; n2 < 16; ++n2) {
                smartDesk.box(this.x + this.w * n2 / 16, this.y, 1, this.h, -15390405);
            }
            for (n2 = 1; n2 < 9; ++n2) {
                smartDesk.box(this.x, this.y + this.h * n2 / 9, this.w, 1, -15390405);
            }
        }
        smartDesk.box(this.x + this.w / 2 - 3, this.y + this.h / 2, 7, 1, -10059115);
        smartDesk.box(this.x + this.w / 2, this.y + this.h / 2 - 3, 1, 7, -10059115);
        for (n2 = 0; n2 < Plan.N; ++n2) {
            Plan.Rect rect = this.placed[n2];
            if (rect == null || !this.shown(n2)) continue;
            int n5 = this.x + (int)Math.round((double)rect.x() * (double)this.w / (double)this.worldW);
            int n6 = this.y + (int)Math.round((double)rect.y() * (double)this.h / (double)this.worldH);
            int n7 = Math.max(1, this.x + (int)Math.round((double)(rect.x() + rect.w()) * (double)this.w / (double)this.worldW) - n5);
            int n8 = Math.max(1, this.y + (int)Math.round((double)(rect.y() + rect.h()) * (double)this.h / (double)this.worldH) - n6);
            boolean bl = Lantern.hot(smartDesk, n5, n6, n7, n8);
            int n9 = plan.parts[n2].color(n2);
            int n10 = n2 == this.selected ? -14334624 : -15191735;
            smartDesk.zones.add(new SmartDesk.Hot(n5, n6, n7, n8, "~hudmove" + n2));
            smartDesk.box(n5, n6, n7, n8, -16050135);
            smartDesk.box(n5, n6, n7, n8, plan.parts[n2].alpha * 255 / 100 << 24 | n10 & 0xFFFFFF);
            smartDesk.box(n5, n6, Math.min(n7, 2), n8, n9);
            if (n2 == this.selected || bl) {
                smartDesk.box(n5, n6, n7, 1, n9);
                smartDesk.box(n5, n6 + n8 - 1, n7, 1, n9);
                smartDesk.box(n5 + n7 - 1, n6, 1, n8, n9);
            }
            if (n8 >= 11 && n7 >= 35) {
                smartDesk.label(Plan.NAME[n2], n5 + 4, n6 + (n8 - 8) / 2, n7 - 6, n9);
            } else if (n7 > 9 && n8 > 2) {
                smartDesk.box(n5 + 4, n6 + n8 / 2, n7 - 7, 1, -13875880);
                smartDesk.box(n5 + 4, n6 + n8 / 2, Math.max(1, (n7 - 7) * (5 + n2 % 5) / 10), 1, n9);
            }
            if (!bl) continue;
            this.hover = Plan.NAME[n2] + " \u2022 Gi\u1eef chu\u1ed9t tr\u00e1i \u0111\u1ec3 k\u00e9o";
        }
        if (this.drag >= 0 && this.moving) {
            this.hover = "\u0110ang k\u00e9o \u2022 " + Plan.NAME[this.selected];
        }
    }

    boolean shown(int n) {
        if (n == this.selected || this.scene == 0) {
            return true;
        }
        if (this.scene == 1) {
            return n <= 3 || n == 5 || n == 10 || n == 12 || n == 13;
        }
        return n != 3 && n != 13;
    }

    void draw(SmartDesk smartDesk) {
        int n;
        this.hover = "";
        if (this.full && smartDesk.gui != null) {
            Demo.draw(this, smartDesk);
            return;
        }
        int n2 = smartDesk.w;
        Plan plan = this.edit.active();
        Plan.Part part = plan.parts[this.selected];
        smartDesk.box(smartDesk.x + 3, smartDesk.y + 23, n2 - 6, 185, -16050135);
        int n3 = (n2 - 24) / 3;
        for (n = 0; n < 3; ++n) {
            this.btn(smartDesk, "slot" + n, n + 1 + "  " + Plan.SLOT[n], 9 + n * (n3 + 3), 25, n3, 17, n == 1 ? -12933 : -9771836, n == this.edit.slot, "\u00d4 ri\u00eang \u2022 " + Plan.SLOT[n] + " \u2022 L\u01b0u \u0111\u1ec3 ch\u1ecdn");
        }
        if (this.list) {
            n = (n2 - 24) / 3;
            for (var7_7 = 0; var7_7 <= Plan.N; ++var7_7) {
                int n4 = 9 + var7_7 % 3 * (n + 3);
                int n5 = 46 + var7_7 / 3 * 20;
                if (var7_7 == Plan.N) {
                    this.btn(smartDesk, "list", "Tr\u1edf v\u1ec1", n4, n5, n, 18, -6829825, false, "V\u1ec1 khung xem tr\u01b0\u1edbc");
                    continue;
                }
                int n6 = plan.parts[var7_7].enabled ? plan.parts[var7_7].color(var7_7) : -4797992;
                int n7 = smartDesk.x + n4;
                int n8 = smartDesk.y + n5;
                boolean bl = Lantern.hot(smartDesk, n7, n8, n, 18);
                smartDesk.button("~hudpick" + var7_7, "", n7, n8, n, 18, n6, -1, false);
                smartDesk.box(n7, n8, n, 18, bl ? -14072227 : (var7_7 == this.selected ? -14595504 : -15258301));
                Style.glyph(smartDesk, Plan.SYMBOL[var7_7], n7 + 4, n8 + 5, n6, 1);
                smartDesk.label(Plan.NAME[var7_7], n7 + 14, n8 + 5, n - 18, plan.parts[var7_7].enabled ? -722689 : -4797992);
                smartDesk.box(n7 + 2, n8 + 16, n - 4, 1, plan.parts[var7_7].enabled ? n6 : -13875880);
                if (!bl) continue;
                this.hover = (plan.parts[var7_7].enabled ? "B\u1eadt \u2022 " : "\u1ea8n \u2022 ") + Plan.HELP[var7_7];
            }
        } else {
            int n9;
            int n10;
            n = n2 - 129;
            var7_7 = n + 4;
            int n11 = n2 - var7_7 - 9;
            int n12 = n - 11;
            boolean bl = n12 < 196;
            this.btn(smartDesk, "list", "17 m\u1ee5c", 9, 45, bl ? 40 : 48, 15, -9771836, true, "Ch\u1ecdn c\u1ea3 nh\u1eefng m\u1ee5c \u0111\u00e3 \u1ea9n");
            this.btn(smartDesk, "full", "Xem th\u1eed", bl ? 51 : 59, 45, bl ? 45 : 52, 15, -9771836, false, "To\u00e0n m\u00e0n h\u00ecnh \u2022 K\u00e9o tr\u00ean d\u1eef li\u1ec7u m\u1eabu");
            this.btn(smartDesk, "scene", (new String[]{bl ? "\u0110\u1ee7" : "T\u1ea5t c\u1ea3", "\u0110\u1ea3o", "Boss"})[this.scene], bl ? 98 : 113, 45, bl ? n12 - 129 : n12 - 155, 15, -6829825, false, "\u0110\u1ed5i c\u1ea3nh m\u00f4 ph\u1ecfng \u2022 Lu\u00f4n hi\u1ec7n m\u1ee5c ch\u1ecdn");
            this.btn(smartDesk, "grid", bl ? (plan.snap ? "L\u01b0\u1edbi +" : "L\u01b0\u1edbi -") : (plan.snap ? "L\u01b0\u1edbi b\u1eadt" : "L\u01b0\u1edbi t\u1eaft"), bl ? n - 42 : n - 53, 45, bl ? 40 : 51, 15, -12933, plan.snap, "H\u00edt v\u00e0o l\u01b0\u1edbi 8 \u0111\u01a1n v\u1ecb v\u00e0 tr\u00e1nh ch\u1ed3ng");
            this.canvas(smartDesk, n12);
            int n13 = part.color(this.selected);
            smartDesk.box(smartDesk.x + var7_7, smartDesk.y + 45, n11, 18, -15258301);
            Style.glyph(smartDesk, Plan.SYMBOL[this.selected], smartDesk.x + var7_7 + 4, smartDesk.y + 50, n13, 1);
            smartDesk.label(Plan.NAME[this.selected], smartDesk.x + var7_7 + 15, smartDesk.y + 50, n11 - 17, n13);
            this.btn(smartDesk, "show", part.enabled ? "\u0110ang b\u1eadt" : "\u0110\u00e3 \u1ea9n", var7_7, 65, n11 - 41, 16, part.enabled ? -9771836 : -27768, part.enabled, Plan.HELP[this.selected]);
            this.btn(smartDesk, "origin", "G\u1ed1c", var7_7 + n11 - 39, 65, 39, 16, -6829825, false, "\u0110\u1eb7t l\u1ea1i ri\u00eang m\u1ee5c \u0111ang ch\u1ecdn");
            for (n10 = 0; n10 < 2; ++n10) {
                n9 = 83 + n10 * 19;
                this.btn(smartDesk, n10 == 0 ? "smaller" : "dim", "\u2212", var7_7, n9, 18, 17, -6829825, false, n10 == 0 ? "Thu nh\u1ecf \u2022 T\u1ed1i thi\u1ec3u 70%" : "Gi\u1ea3m \u0111\u1ed9 \u0111\u1eadm \u2022 T\u1ed1i thi\u1ec3u 25%");
                smartDesk.label((n10 == 0 ? "C\u1ee1 " : "\u0110\u1eadm ") + (n10 == 0 ? part.size : part.alpha) + "%", smartDesk.x + var7_7 + 22, smartDesk.y + n9 + 4, n11 - 43, -722689);
                this.btn(smartDesk, n10 == 0 ? "larger" : "lit", "+", var7_7 + n11 - 18, n9, 18, 17, -6829825, false, n10 == 0 ? "Ph\u00f3ng to \u2022 T\u1ed1i \u0111a 150%" : "T\u0103ng \u0111\u1ed9 \u0111\u1eadm \u2022 T\u1ed1i \u0111a 100%");
            }
            smartDesk.label("M\u00e0u \u2022 " + Plan.TONES[part.hue], smartDesk.x + var7_7 + 2, smartDesk.y + 122, n11 - 3, n13);
            n10 = n11 / 7;
            for (n9 = 0; n9 < 7; ++n9) {
                int n14 = smartDesk.x + var7_7 + n9 * n10;
                int n15 = smartDesk.y + 134;
                int n16 = n9 == 0 ? Plan.COLORS[Plan.BASE[this.selected]] : Plan.COLORS[n9];
                smartDesk.button("~hudtone" + n9, "", n14, n15, n10 - 1, 12, n16, -1, false);
                smartDesk.box(n14, n15, n10 - 1, 12, part.hue == n9 ? -722689 : -16050135);
                smartDesk.box(n14 + 2, n15 + 2, n10 - 5, 8, n16);
                if (part.hue == n9) {
                    smartDesk.box(n14 + n10 / 2 - 2, n15 + 4, 3, 4, -16050135);
                }
                if (!Lantern.hot(smartDesk, n14, n15, n10 - 1, 12)) continue;
                this.hover = "M\u00e0u nh\u1ea5n \u2022 " + Plan.TONES[n9];
            }
            smartDesk.label(!part.enabled ? "Ch\u1ecdn b\u1eadt \u0111\u1ec3 hi\u1ec7n" : (plan.snap ? "K\u00e9o \u0111\u1ec3 c\u0103n l\u01b0\u1edbi" : "K\u00e9o t\u1ef1 do"), smartDesk.x + var7_7 + 1, smartDesk.y + 151, n11 - 1, -4797992);
        }
        n = n2 - 216;
        this.btn(smartDesk, "mode", Style.PROFILES[plan.profile], 9, 166, n, 16, -6829825, false, "\u0110\u1ed5i m\u1ee9c th\u00f4ng tin \u2022 " + Style.PROFILES[plan.profile]);
        this.btn(smartDesk, "~skin", Lantern.classic ? "C\u1ed5 \u0111i\u1ec3n" : "M\u1edbi", 11 + n, 166, 52, 16, -12933, false, "\u0110\u1ed5i ki\u1ec3u trong phi\u00ean \u2022 L\u01b0u d\u00f9ng HUD m\u1edbi");
        this.btn(smartDesk, "undo", "Ho\u00e0n t\u00e1c", 65 + n, 166, 57, 16, -6829825, false, "L\u00f9i m\u1ed9t thay \u0111\u1ed5i trong b\u1ea3n nh\u00e1p");
        this.btn(smartDesk, "reset", this.reset ? "\u0110\u1eb7t l\u1ea1i?" : "M\u1eb7c \u0111\u1ecbnh", 124 + n, 166, 83, 16, -27768, this.reset, "\u0110\u1eb7t l\u1ea1i \u00f4 \u0111ang ch\u1ecdn \u2022 B\u1ea5m hai l\u1ea7n");
        this.btn(smartDesk, "back", "H\u1ee7y", n2 - 100, 186, 38, 18, -4797992, false, "B\u1ecf b\u1ea3n nh\u00e1p v\u00e0 v\u1ec1 C\u00e1 nh\u00e2n");
        this.btn(smartDesk, "save", this.changed ? "L\u01b0u *" : "L\u01b0u", n2 - 60, 186, 51, 18, -9771836, true, "L\u01b0u ba \u00f4 v\u00e0 d\u00f9ng \u00f4 \u0111ang ch\u1ecdn");
        String string = System.currentTimeMillis() - this.stamp < 2200L && !this.message.isEmpty() ? this.message : (!this.hover.isEmpty() ? this.hover : (this.list ? "Ch\u1ecdn m\u1ed9t b\u1ea3ng \u0111\u1ec3 ch\u1ec9nh ri\u00eang" : Plan.HELP[this.selected]));
        smartDesk.label(string, smartDesk.x + 10, smartDesk.y + 191, n2 - 114, -12933);
    }
}


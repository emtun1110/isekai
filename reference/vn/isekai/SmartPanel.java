/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.player.LocalPlayer
 */
package vn.isekai;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import vn.isekai.Agenda;
import vn.isekai.Album;
import vn.isekai.Atlas;
import vn.isekai.Aurora;
import vn.isekai.Bulletin;
import vn.isekai.ClientHud;
import vn.isekai.Compass;
import vn.isekai.Eclipse;
import vn.isekai.Gala;
import vn.isekai.HudArt;
import vn.isekai.HudLink;
import vn.isekai.HudPrefs;
import vn.isekai.Journey;
import vn.isekai.Lantern;
import vn.isekai.Letters;
import vn.isekai.Life;
import vn.isekai.Painter;
import vn.isekai.Rules;
import vn.isekai.SkyIcons;
import vn.isekai.SmartDesk;
import vn.isekai.SmartLog;
import vn.isekai.SmartText;
import vn.isekai.Spirits;
import vn.isekai.Squad;
import vn.isekai.Voyage;

final class SmartPanel {
    static final int W = 182;
    static final int WHITE = -788481;
    static final int SOFT = -4337696;
    static final int MINT = -9638960;
    static final int GOLD = -11139;
    static final int ROSE = -30050;
    static final int BLUE = -8074497;
    static final int PURPLE = -3294721;
    static final int ALERT = -21131;
    static final int BORDER = -715951998;
    static final int TRACK = -13613476;
    static final String[] TASK = new String[]{"V\u01b0\u1ee3t t\u1ea7ng m\u1edbi", "H\u1ea1 boss \u1edf t\u1ea7ng m\u1edbi", "V\u01b0\u1ee3t c\u1ed5ng \u0111\u1ecf m\u1edbi", "V\u01b0\u1ee3t t\u1ea7ng trong 90 gi\u00e2y", "C\u00e2u c\u00e1", "Giao \u0111\u01a1n \u1edf M\u00e2y \u0110\u00e0o", "V\u01b0\u1ee3t t\u1ea7ng c\u00f9ng \u0111\u1ed9i", "Xong ch\u01b0\u01a1ng nh\u1eadt k\u00fd m\u00f9a"};
    final Album.Ink g;
    final Font font;
    final int x;
    final int top;

    SmartPanel(Album.Ink ink, Font font, int n, int n2) {
        this.g = ink;
        this.font = font;
        this.x = n;
        this.top = n2;
    }

    static float scale(int n, int n2) {
        float f = Math.min(1.0f, Math.min((float)n / 610.0f, (float)n2 / 340.0f));
        float f2 = HudPrefs.size == 0 ? 0.83f : (HudPrefs.size == 2 ? 1.19f : 1.0f);
        return Math.min(f * f2, Math.min((float)n / 496.0f, (float)n2 / 289.0f));
    }

    static void draw(HudArt.Canvas canvas, int n, int n2, float f, HudLink.Frame frame, int n3, boolean bl, boolean bl2, int n4, double d, double d2, int n5, int n6, int n7, int n8, int n9, String string, long l, long l2) {
        if (!(canvas instanceof ClientHud.Surface)) {
            return;
        }
        ClientHud.Surface surface = (ClientHud.Surface)canvas;
        LocalPlayer localPlayer = Minecraft.m_91087_().f_91074_;
        int n10 = 7;
        if (bl2 && localPlayer != null && !localPlayer.m_21220_().isEmpty()) {
            n10 = (int)Math.ceil(53.0f / f) + 3;
        }
        int n11 = n2 - (int)Math.ceil(49.0f / f) - 4;
        SmartPanel smartPanel = new SmartPanel(surface, surface.font(), bl2 ? n - 182 - 8 : 8, n10);
        Painter.start(n, n2, f, bl2);
        Lantern.render(smartPanel, frame, n3, bl, n4, d, d2, n5, n6, n7, n8, n9, string, l, l2, n11);
        Painter.compass(surface, n, n2, frame, bl2, n10);
    }

    void box(int n, int n2, int n3, int n4, int n5) {
        n5 = Painter.tint(n5);
        n2 += Painter.dy;
        n += Painter.dx;
        if (n3 > 0 && n4 > 0) {
            this.g.box(this.x + n, n2, n3, n4, n5, n5);
        }
    }

    void frame(int n, int n2, int n3) {
        Aurora.frame(this, n, n2, n3);
    }

    void txt(String string, int n, int n2, int n3, int n4) {
        n4 = Painter.tint(n4);
        n2 += Painter.dy;
        n += Painter.dx;
        Album.Ink ink = this.g;
        if (ink instanceof ClientHud.Surface) {
            ClientHud.Surface surface = (ClientHud.Surface)ink;
            SmartText.draw(surface, string, this.x + n, n2, n3, n4, false);
        }
    }

    void end(String string, int n, int n2, int n3, int n4) {
        n4 = Painter.tint(n4);
        n2 += Painter.dy;
        n += Painter.dx;
        Album.Ink ink = this.g;
        if (ink instanceof ClientHud.Surface) {
            ClientHud.Surface surface = (ClientHud.Surface)ink;
            SmartText.draw(surface, string, this.x + n, n2, n3, n4, true);
        }
    }

    void middle(String string, int n, int n2) {
        this.g.label(string, this.x + 91, n, 166, n2);
    }

    void bar(int n, int n2, int n3, int n4, double d, double d2, int n5) {
        Aurora.bar(this, n, n2, n3, n4, d, d2, n5);
    }

    void icon(int n, int n2, int n3, int n4) {
        n3 += Painter.dy;
        n2 += Painter.dx;
        Album.Ink ink = this.g;
        if (ink instanceof ClientHud.Surface) {
            ClientHud.Surface surface = (ClientHud.Surface)ink;
            SkyIcons.draw(surface.g(), n, this.x + n2, n3, n4);
        }
    }

    static String time(int n) {
        int n2 = Math.max(0, n);
        return n2 / 60 + ":" + (n2 % 60 < 10 ? "0" : "") + n2 % 60;
    }

    static int bound(int n, int n2) {
        return Math.max(0, Math.min(n2 - 1, n));
    }

    static Job focus(HudLink.Frame frame, boolean bl) {
        if (frame.job() <= 0) {
            return new Job("B\u1eaeT \u0110\u1ea6U", "Alt+V  \u00b7  Ch\u1ecdn t\u1ed9c r\u1ed3i ch\u1ecdn ngh\u1ec1", 0, 0);
        }
        Bulletin bulletin = frame.board();
        if (bulletin.pin() >= 0) {
            String string = bulletin.pin() < 8 ? "VI\u1ec6C NG\u00c0Y" : (bulletin.pin() < 24 ? "VI\u1ec6C TU\u1ea6N" : (bulletin.pin() < 48 ? "VI\u1ec6C TH\u00c1NG" : "TH\u01af " + Letters.AUTHOR[bulletin.pin() - 48].toUpperCase(Locale.ROOT)));
            String string2 = Agenda.NAME[SmartPanel.bound(bulletin.held(), Agenda.NAME.length)];
            if (string2.equals("D\u00f9ng k\u1ef9 n\u0103ng ngh\u1ec1 khi th\u00e1p v\u00e0o tr\u1eadn")) {
                string2 = "D\u00f9ng k\u1ef9 n\u0103ng trong th\u00e1p";
            }
            return new Job("GHIM  /  " + string, string2, bulletin.current(), bulletin.target());
        }
        if (bl) {
            if (frame.quest() == 0) {
                return new Job("\u1ee6Y TH\u00c1C", "Ho\u00e0n t\u1ea5t ch\u1eb7ng 25 t\u1ea7ng", frame.cleared(), 25);
            }
            return new Job("\u1ee6Y TH\u00c1C", (String)(frame.cleared() >= frame.quest() ? "Alt+V  \u00b7  Nh\u1eadn qu\u00e0 \u1ee7y th\u00e1c" : "V\u01b0\u1ee3t t\u1ea7ng " + frame.quest()), Math.min(frame.cleared(), frame.quest()), frame.quest());
        }
        if (HudPrefs.islandCaption(frame)) {
            return new Job("M\u00c2Y \u0110\u00c0O  /  " + Life.TITLE[SmartPanel.bound(frame.trust(), Life.TITLE.length)], "Giao \u0111\u01a1n \u0111\u1ec3 nh\u1eadn \u00e1nh sao", frame.progress(), 10);
        }
        int n = SmartPanel.bound(frame.goal(), TASK.length);
        return new Job("NHI\u1ec6M V\u1ee4", TASK[n], frame.done(), Journey.NEED[n]);
    }

    static String hint(HudLink.Frame frame) {
        int n = frame.voyage().hint();
        if (n > 0 && n <= 4) {
            return "Tinh anh  \u00b7  " + Atlas.COUNTER[n];
        }
        if (n >= 5 && n <= 10) {
            return "Ph\u00e1 th\u1ebf  \u00b7  +35% s\u00e1t th\u01b0\u01a1ng  " + (n - 4) + "s";
        }
        if (n >= 21 && n <= 26) {
            return "Ph\u00e1 th\u1ebf  \u00b7  +50% s\u00e1t th\u01b0\u01a1ng  " + (n - 20) + "s";
        }
        if (n == 11) {
            return "Cu\u1ed3ng n\u1ed9  \u00b7  N\u00e9 \u0111\u00f2n boss";
        }
        if (n == 12) {
            return frame.phase() == 0 ? "Th\u01b0\u1edfng th\u00eam  \u00b7  Th\u1eafng trong 100s" : "Th\u01b0\u1edfng th\u00eam  \u00b7  C\u00f2n " + Math.max(0, frame.time() - 320) + "s \u0111\u1ec3 th\u1eafng";
        }
        if (n == 16) {
            return "\u0110\u1eebng tr\u00fang th\u00eam \u0111\u00f2n \u0111\u1ec3 l\u1ea5y d\u1ea5u";
        }
        if (n >= 13 && n < 16) {
            return "\u0110\u00e3 tr\u00fang " + (n - 13) + " \u0111\u00f2n  \u00b7  T\u1ed1i \u0111a 3 \u0111\u1ec3 l\u1ea5y d\u1ea5u";
        }
        if (n == 17) {
            return "\u0110\u00e3 \u0111\u1ea1t  \u00b7  Th\u1eafng \u0111\u1ec3 l\u1ea5y d\u1ea5u";
        }
        if (n == 18) {
            return "Th\u01b0\u1edfng th\u00eam  \u00b7  D\u00f9ng Alt+G khi \u0111\u00e1nh";
        }
        if (n == 19) {
            return "K\u1ebft tr\u1eadn c\u00f2n \u00edt nh\u1ea5t 60% m\u00e1u";
        }
        if (n == 20) {
            return "Gi\u1ea3i \u1ea5n ho\u1eb7c h\u1ea1 boss trong 15s";
        }
        return "";
    }

    void render(HudLink.Frame frame, int n, boolean bl, int n2, double d, double d2, int n3, int n4, int n5, int n6, int n7, String string, long l, long l2, int n8) {
        boolean bl2;
        boolean bl3;
        int n9;
        boolean bl4;
        int n10;
        String string2;
        Voyage.View view = frame.voyage();
        boolean bl5 = !frame.floor().isBlank();
        boolean bl6 = bl5 && frame.phase() > 0;
        boolean bl7 = bl6 && frame.max() > 0;
        boolean bl8 = bl6 && view.signal() != 0 && view.timer() > 0 && Math.abs((long)view.signal()) < (long)Eclipse.LABEL.length;
        boolean bl9 = n4 > 0 && (double)n3 <= (double)n4 * 0.3;
        boolean bl10 = n != 0 || n8 - this.top < 155;
        List<Squad.Row> list = frame.group().rows();
        boolean bl11 = !list.isEmpty();
        boolean bl12 = !bl5 && bl11 && (frame.group().waiting() > 0 || frame.group().replay());
        boolean bl13 = !bl5 && frame.quest() > 0 && frame.cleared() >= frame.quest();
        boolean bl14 = !bl5 && SmartLog.alertUntil != 0L && l2 < SmartLog.alertUntil;
        boolean bl15 = !bl5 && SmartLog.nextUntil != 0L && l2 < SmartLog.nextUntil;
        String string3 = string2 = view.level().isEmpty() ? String.valueOf(n2) : view.level();
        if (!view.level().isEmpty()) {
            d = view.percent();
            d2 = 100.0;
        }
        int n11 = n10 = d2 > 0.0 ? (int)Math.min(100.0, Math.max(0.0, 100.0 * d / d2)) : 0;
        int n12 = bl8 ? (view.signal() > 0 ? -9638960 : -21131) : (bl9 ? -30050 : (bl5 ? -11139 : (bl12 ? -3294721 : -9638960)));
        String string4 = bl5 ? SmartPanel.hint(frame) : "";
        boolean bl16 = bl5 && !bl8 && !string4.isBlank();
        boolean bl17 = bl6 && !bl8 && !bl10 && frame.board().pin() >= 0 && (frame.board().held() == 67 || frame.board().held() == 24);
        boolean bl18 = bl4 = bl17 && frame.board().current() < frame.board().target();
        int n13 = bl5 ? 19 + (bl7 ? 17 : 0) + (bl8 ? 29 : (bl16 ? 16 : 0)) : (bl14 ? 37 : (bl12 ? 29 : (bl10 ? 19 : 34)));
        int n14 = 40 + n13 + (bl10 ? 0 : 16) + 17;
        boolean bl19 = bl11 && !bl10 && this.top + n14 + list.size() * 12 + 6 <= n8 - 33;
        int n15 = bl19 ? list.size() * 12 + 6 : 0;
        int n16 = n14 + n15;
        this.frame(this.top, n16, n12);
        int n17 = this.top;
        this.box(2, n17 + 2, 178, 16, -349880747);
        this.icon(bl5 ? 3 : 12, 5, n17 + 3, 14);
        if (bl5) {
            this.txt("T\u1ea6NG " + frame.floor(), 22, n17 + 6, 65, n12);
            if (bl6) {
                this.txt("\u0110\u1ee3t " + frame.phase() + "/" + frame.waves(), 77, n17 + 6, 48, -788481);
            } else {
                this.txt("Chu\u1ea9n b\u1ecb", 77, n17 + 6, 48, -788481);
            }
            this.icon(13, 131, n17 + 4, 11);
            this.end((String)(bl6 ? SmartPanel.time(frame.time()) : frame.time() + "s"), 174, n17 + 6, 32, frame.time() <= 10 ? -21131 : -788481);
        } else {
            this.txt("C\u1ea5p " + string2, 22, n17 + 6, 57, -788481);
            this.icon(2, 73, n17 + 4, 12);
            this.txt("H\u1ea1ng " + Rules.RANK[SmartPanel.bound(frame.rank(), Rules.RANK.length)], 87, n17 + 6, 43, -11139);
            this.end("XP " + n10 + "%", 174, n17 + 6, 43, -9638960);
            this.bar(2, n17 + 18, 178, 1, d, d2, -9638960);
        }
        Aurora.vitals(this, n17, n3, n4, n5, n6, n7);
        n17 += 40;
        if (bl5) {
            if (!bl6) {
                this.icon(13, 6, n17 + 2, 13);
                this.txt(bl11 ? "Alt+V  \u00b7  B\u1ea5m S\u1eb5n s\u00e0ng" : "Chu\u1ea9n b\u1ecb v\u00e0o tr\u1eadn", 22, n17 + 5, 116, -788481);
                this.end((String)(bl11 ? list.size() + "/" + frame.group().target() : "Solo"), 174, n17 + 5, 33, -11139);
            } else {
                var46_42 = bl7 ? "H\u1ea1 th\u1ee7 l\u0129nh" : (frame.left() > 0 ? "H\u1ea1 " + frame.left() + " qu\u00e1i c\u00f2n l\u1ea1i" : (frame.phase() < frame.waves() ? "Ch\u1edd \u0111\u1ee3t ti\u1ebfp theo" : "\u0110ang k\u1ebft th\u00fac t\u1ea7ng"));
                this.icon(15, 6, n17 + 1, 14);
                this.txt((String)((Object)var46_42), 23, n17 + 5, 95, -788481);
                this.end((String)(bl11 ? "\u0110\u1ed9i " + list.size() + " ng\u01b0\u1eddi" : "Solo"), 174, n17 + 5, 55, -11139);
            }
            n17 += 19;
            if (bl7) {
                this.txt(Compass.detail(frame, n2, d, d2), 8, n17, 108, -30050);
                this.end(Gala.health(Compass.hp(frame), Compass.max(frame)), 174, n17, 54, -788481);
                this.bar(8, n17 + 11, 166, 3, Compass.hp(frame), Compass.max(frame), -30050);
                n17 += 17;
            }
            if (bl8) {
                this.box(5, n17, 172, 26, view.signal() > 0 ? -15186369 : -10404818);
                this.icon(view.signal() > 0 ? 16 : 20, 8, n17 + 1, 12);
                this.txt(view.signal() > 0 ? "\u0110\u00daNG  \u00b7  Gi\u1eef v\u1ecb tr\u00ed" : "NH\u1eacT TH\u1ef0C  \u00b7  Di chuy\u1ec3n", 23, n17 + 3, 122, n12);
                this.end(view.timer() + "s", 173, n17 + 3, 28, -788481);
                this.txt(Eclipse.LABEL[Math.abs(view.signal())], 9, n17 + 14, 164, -788481);
                this.bar(5, n17 + 25, 172, 2, view.timer(), 5.0, n12);
                n17 += 29;
            } else if (bl16) {
                this.box(5, n17, 172, 14, -14272178);
                this.middle(string4, n17 + 3, view.hint() <= 11 ? -11139 : -9638960);
                n17 += 16;
            }
        } else if (bl14) {
            this.icon(25, 7, n17, 12);
            this.txt("CH\u01afA TH\u1ec2 V\u00c0O TH\u00c1P", 23, n17 + 2, 147, -21131);
            this.txt("\u0110\u1ee9ng tr\u00ean n\u1ec1n \u0111\u1eb7c, tr\u00ean \u0111\u1ea7u tr\u1ed1ng 2 \u00f4.", 8, n17 + 14, 166, -788481);
            this.txt("Ch\u1edd 10 gi\u00e2y sau giao tranh.", 8, n17 + 25, 166, -788481);
            n17 += 37;
        } else if (bl12) {
            this.icon(14, 6, n17, 13);
            this.txt(frame.group().replay() ? "\u0110I TI\u1ebeP C\u00d9NG \u0110\u1ed8I" : "\u0110ANG GH\u00c9P \u0110\u1ed8I", 22, n17 + 3, 92, -3294721);
            this.end(list.size() + "/" + frame.group().target() + "  \u00b7  " + frame.group().waiting() + "s", 174, n17 + 3, 60, -788481);
            this.txt(frame.group().replay() ? "Alt+V  \u00b7  X\u00e1c nh\u1eadn \u0111i ti\u1ebfp" : "Alt+V  \u00b7  H\u1ee7y t\u00ecm \u0111\u1ed9i", 8, n17 + 16, 163, -788481);
            n17 += 29;
        } else {
            var46_42 = SmartPanel.focus(frame, bl);
            this.icon(frame.board().pin() >= 48 ? 18 : (frame.board().pin() >= 0 ? 21 : (bl ? 4 : (frame.island() ? 28 : 30))), 7, n17 + 1, 12);
            if (!bl10) {
                this.txt(((Job)((Object)var46_42)).tag(), 23, n17 + 3, 105, -9638960);
                this.end((String)(((Job)((Object)var46_42)).goal() > 0 ? ((Job)((Object)var46_42)).done() + "/" + ((Job)((Object)var46_42)).goal() : "Alt+V"), 174, n17 + 3, 44, -788481);
            }
            n9 = bl10 ? 3 : 16;
            this.txt(((Job)((Object)var46_42)).action(), bl10 ? 22 : 8, n17 + n9, bl10 ? 113 : 166, -788481);
            if (bl10 && ((Job)((Object)var46_42)).goal() > 0) {
                this.end(((Job)((Object)var46_42)).done() + "/" + ((Job)((Object)var46_42)).goal(), 174, n17 + n9, 36, -9638960);
            }
            if (((Job)((Object)var46_42)).goal() > 0) {
                this.bar(8, n17 + n9 + 11, 166, bl10 ? 2 : 3, ((Job)((Object)var46_42)).done(), ((Job)((Object)var46_42)).goal(), -9638960);
            }
            n17 += n13;
        }
        if (bl19) {
            this.box(8, n17 + 1, 166, 1, -13613476);
            n17 += 5;
            for (Squad.Row row : list) {
                this.txt(row.name(), 8, n17, 74, -788481);
                this.bar(87, n17 + 3, 47, 3, row.percent(), 100.0, row.percent() <= 30 ? -30050 : -9638960);
                this.end((String)(!bl6 && row.ready() ? "OK" : row.percent() + "%"), 174, n17, 36, -4337696);
                n17 += 12;
            }
            ++n17;
        }
        if (!bl10) {
            this.box(8, n17 + 1, 166, 1, -13613476);
            if (bl5) {
                this.icon(9, 6, n17 + 3, 13);
                this.txt(bl4 ? "Alt+G  \u00b7  \u0110\u00e3 d\u00f9ng " + frame.board().current() + "/" + frame.board().target() : "Alt+G  " + Rules.SKILL[SmartPanel.bound(frame.job(), Rules.SKILL.length)], 22, n17 + 5, 92, -788481);
                this.end((String)(frame.cd() > 0 ? "Ch\u1edd " + frame.cd() + "s" : (bl4 ? "D\u00f9ng ti\u1ebfp" : "S\u1eb5n s\u00e0ng")), 174, n17 + 5, 71, frame.cd() > 0 ? -11139 : -9638960);
            } else if (bl13) {
                this.icon(24, 7, n17 + 3, 12);
                this.txt("C\u00f3 qu\u00e0 \u1ee7y th\u00e1c", 22, n17 + 5, 90, -11139);
                this.end("Alt+V  Nh\u1eadn", 174, n17 + 5, 60, -788481);
            } else if (bl15) {
                this.icon(3, 7, n17 + 3, 12);
                this.txt("Ti\u1ebfp theo  \u00b7  T\u1ea7ng " + SmartLog.nextFloor, 22, n17 + 5, 112, -11139);
                this.end("Alt+V", 174, n17 + 5, 42, -788481);
            } else {
                this.icon(4, 6, n17 + 3, 13);
                this.txt("Vi\u1ec7c ng\u00e0y  " + frame.board().done(0) + "/8", 21, n17 + 5, 67, -4337696);
                this.icon(10, 99, n17 + 3, 12);
                this.end(Spirits.NAME[SmartPanel.bound(frame.spirits().pet(), Spirits.NAME.length)] + "  \u00b7  " + (String)(frame.spirits().cd() > 0 ? frame.spirits().cd() + "s" : "Alt+B"), 174, n17 + 5, 62, -3294721);
            }
            n17 += 16;
        }
        this.box(2, n17 + 1, 178, 14, -14864060);
        this.icon(11, 5, n17 + 2, 12);
        this.txt("Alt+V  B\u1ea3ng", 19, n17 + 4, 61, -9638960);
        this.icon(SmartDesk.keep ? 5 : 25, 83, n17 + 1, 14);
        if (bl5 && bl10) {
            this.end("Alt+G  " + (String)(frame.cd() > 0 ? frame.cd() + "s" : "K\u1ef9 n\u0103ng"), 176, n17 + 4, 72, -4337696);
        } else if (bl5) {
            this.icon(10, 103, n17 + 2, 11);
            this.end("Alt+B  " + (String)(frame.spirits().cd() > 0 ? frame.spirits().cd() + "s" : Spirits.NAME[SmartPanel.bound(frame.spirits().pet(), Spirits.NAME.length)]), 176, n17 + 4, 60, -4337696);
        } else {
            this.icon(8, 102, n17 + 2, 12);
            this.end("Alt+I  Nh\u1eadt k\u00fd", 176, n17 + 4, 60, -4337696);
        }
        n17 = this.top + n16 + 4;
        if (bl9 && !bl8 && !bl14 && n17 + 30 <= n8) {
            this.frame(n17, 30, -30050);
            this.icon(0, 7, n17 + 7, 15);
            this.txt("M\u00c1U TH\u1ea4P", 27, n17 + 5, 95, -30050);
            this.end(Math.max(0, n3) * 100 / n4 + "%", 174, n17 + 5, 42, -788481);
            this.txt("H\u1ed3i m\u00e1u tr\u01b0\u1edbc khi ti\u1ebfp t\u1ee5c", 27, n17 + 17, 144, -788481);
            n17 += 34;
        }
        if (bl8 || bl14 || n17 + 30 > n8) {
            return;
        }
        boolean bl20 = !SmartLog.award.isEmpty() && l2 - SmartLog.lastPay >= 0L && l2 - SmartLog.lastPay < 6500L;
        n9 = SmartLog.noteUntil != 0L && l2 < SmartLog.noteUntil && (!bl13 || bl10 || !SmartLog.note.equals("C\u00f3 th\u01b0\u1edfng \u1ee7y th\u00e1c")) ? 1 : 0;
        boolean bl21 = bl3 = string != null && !string.isBlank() && l >= 0L && l < 4300L;
        if (!bl20 && n9 == 0 && !bl3) {
            return;
        }
        int n18 = (bl20 ? 1 : 0) + (n9 != 0 ? 1 : 0) + (bl3 ? 1 : 0);
        int n19 = Math.min(n18, Math.max(1, (n8 - n17 - 18) / 12));
        int n20 = bl3 ? -3294721 : (bl20 ? -11139 : -9638960);
        this.frame(n17, 18 + 12 * n19, n20);
        boolean bl22 = bl2 = n9 != 0 && SmartLog.note.equals("C\u00f3 th\u01b0\u1edfng \u1ee7y th\u00e1c");
        this.icon(bl3 ? 6 : (bl20 ? 24 : 18), 6, n17 + 2, 13);
        this.txt(bl3 ? "TRANG B\u1eca M\u1edaI" : (bl20 ? "PH\u1ea6N TH\u01af\u1edeNG" : SmartLog.note), 22, n17 + 5, 111, n20);
        this.end("Alt+I", 174, n17 + 5, 44, -4337696);
        n17 += 17;
        if (bl3 && n19-- > 0) {
            this.txt(string, 8, n17, 166, -788481);
            n17 += 12;
        }
        if (bl20 && n19-- > 0) {
            int n21 = 0;
            for (long l3 : SmartLog.sums) {
                if (l3 <= 0L) continue;
                ++n21;
            }
            int n22 = 168 / Math.max(1, n21);
            int n23 = 7;
            for (int i = 0; i < 5; ++i) {
                if (SmartLog.sums[i] <= 0L) continue;
                this.icon(switch (i) {
                    case 0 -> 7;
                    case 1 -> 2;
                    case 2 -> 26;
                    case 3 -> 28;
                    default -> 31;
                }, n23, n17 - 2, 11);
                String string5 = switch (i) {
                    case 0 -> " xu";
                    case 1 -> " sao";
                    case 2 -> " XP";
                    case 3 -> " h\u1ea1t";
                    default -> " ng\u1ecdc";
                };
                this.txt("+" + SmartLog.sums[i] + string5, n23 + 13, n17, n22 - 15, i == 0 ? -11139 : (i == 1 ? -8074497 : -9638960));
                n23 += n22;
            }
            n17 += 12;
        }
        if (n9 != 0 && n19 > 0) {
            Object object = SmartLog.description;
            if (bl2) {
                object = "Alt+V  \u00b7  Nh\u1eadn qu\u00e0 \u1ee7y th\u00e1c";
            } else if ((bl20 || bl3) && SmartLog.note.startsWith("\u00d4 Tinh")) {
                object = "Alt+V  \u00b7  Ch\u1ecdn \u00f4 Tinh \u0111\u1ed3 m\u1edbi";
            } else if ((bl20 || bl3) && SmartLog.note.equals("Nh\u1eadt k\u00fd m\u00f9a")) {
                object = "Alt+I  \u00b7  \u0110\u1ecdc th\u01b0 m\u00f9a m\u1edbi";
            } else if (bl20 || bl3) {
                object = SmartLog.note.split("  \u00b7  ")[0] + "  \u00b7  " + (String)object;
            }
            this.txt((String)object, 8, n17, 166, -788481);
        }
    }

    record Job(String tag, String action, int done, int goal) {
    }
}


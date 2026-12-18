/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.isekai.Aurora;
import vn.isekai.Cards;
import vn.isekai.ClientHud;
import vn.isekai.CloudJournal;
import vn.isekai.DeskGuide;
import vn.isekai.Finder;
import vn.isekai.HudLink;
import vn.isekai.JournalScreen;
import vn.isekai.Lantern;
import vn.isekai.SkyIcons;
import vn.isekai.SmartLog;
import vn.isekai.SmartPanel;
import vn.isekai.SmartText;
import vn.isekai.SpiritScreen;
import vn.isekai.Studio;

final class SmartDesk
extends Screen {
    static final int HOME = 0;
    static final int LOG = 1;
    static final int REPLY = 2;
    static final int OPTIONS = 3;
    static final Map<String, String> LABEL = DeskGuide.labels(Aurora.labels(Map.ofEntries(Map.entry("ngay", "Vi\u1ec7c h\u00f4m nay"), Map.entry("tuan", "Vi\u1ec7c tu\u1ea7n"), Map.entry("thang", "Vi\u1ec7c th\u00e1ng"), Map.entry("toc", "Ch\u1ecdn t\u1ed9c"), Map.entry("nghe", "Ch\u1ecdn ngh\u1ec1"), Map.entry("menu", "H\u1ed9i V\u1ecdng Tinh"), Map.entry("trangbi", "TRANG B\u1eca TH\u00c1P"), Map.entry("vongthuong", "V\u00d2NG TH\u01af\u1edeNG"), Map.entry("shop", "C\u1eeda h\u00e0ng"), Map.entry("hd", "Nhi\u1ec7m v\u1ee5"), Map.entry("nv", "\u1ee6y th\u00e1c"), Map.entry("qua", "Qu\u00e0 \u0111ang gi\u1eef"), Map.entry("thuhoi", "Th\u01b0 h\u1ed9i"), Map.entry("song", "Giao \u0111\u01a1n"), Map.entry("thuque", "Th\u01b0 nh\u00e0"), Map.entry("thap", "Th\u00f4ng tin t\u1ea7ng"), Map.entry("hanhtrinh", "Nh\u1eadt k\u00fd m\u00f9a"), Map.entry("nhacua", "Nh\u00e0 c\u1ee7a t\u00f4i"), Map.entry("sao", "Tinh T\u00fa"), Map.entry("top", "X\u1ebfp h\u1ea1ng"), Map.entry("diemhoi", "\u0110i\u1ec3m h\u1ed9i"), Map.entry("doi", "T\u1ed5 \u0111\u1ed9i"), Map.entry("may", "Hi\u1ec7u n\u0103ng"))));
    static final Set<String> DIRECT = Set.of("san", "nhanh", "skill", "ve", "tiep", "phuc", "dao", "rung", "trove", "hai", "ba", "bon", "nam", "huy", "luyen", "vao", "thu");
    static final ArrayList<Row> reply = new ArrayList();
    static final LinkedHashMap<String, Row> extras = new LinkedHashMap();
    static String topic = "G\u1ee3i \u00fd t\u1eeb h\u1ed9i";
    static String awaiting = "";
    static int replyRevision;
    static boolean keep;
    int kind;
    int page;
    int x;
    int y;
    int w;
    int h;
    int perPage;
    int pages = 1;
    final ArrayList<Hot> zones = new ArrayList();
    final ArrayList<Row> rows = new ArrayList();
    final long opened = SmartLog.now();
    int filter = 0;
    int seen = -1;
    int layoutWidth = -1;
    final ArrayList<Row> data = new ArrayList();
    static final String[] tabName;
    static final int[] tabIcon;
    ClientHud.Surface surface;
    GuiGraphics gui;
    int mouseX;
    int mouseY;

    static void reset() {
        keep = false;
        reply.clear();
        extras.clear();
        awaiting = "";
        ++replyRevision;
        topic = "G\u1ee3i \u00fd t\u1eeb h\u1ed9i";
    }

    static boolean valid(String string) {
        return string != null && string.matches("[a-zA-Z0-9_]{1,150}");
    }

    /*
     * Could not resolve type clashes
     * Unable to fully structure code
     */
    static void receive(String var0, List<Row> var1_1, long var2_2, boolean var4_3, String var5_4) {
        CloudJournal.onReply(var5_4);
        if (var5_4.isEmpty() || !SmartDesk.awaiting.equals(var5_4) || !((var8_5 /* !! */  = Minecraft.m_91087_().f_91080_) instanceof SmartDesk)) ** GOTO lbl-1000
        var7_6 = (SmartDesk)var8_5 /* !! */ ;
        if (var7_6.kind == 2) {
            v0 = true;
        } else lbl-1000:
        // 2 sources

        {
            v0 = var6_8 = false;
        }
        if (var6_8) {
            ++SmartDesk.replyRevision;
        }
        if (!var1_1.isEmpty()) {
            if (var6_8) {
                for (Screen var8_5 : var1_1) {
                    if (SmartDesk.reply.size() >= 120) continue;
                    SmartDesk.reply.add((Row)var8_5 /* !! */ );
                }
            } else {
                for (Screen var8_5 : var1_1) {
                    if (SmartDesk.extras.containsKey(var8_5 /* !! */ .id)) {
                        SmartDesk.extras.remove(var8_5 /* !! */ .id);
                    }
                    SmartDesk.extras.put(var8_5 /* !! */ .id, (Row)var8_5 /* !! */ );
                    if (SmartDesk.extras.size() <= 42) continue;
                    SmartDesk.extras.remove(SmartDesk.extras.keySet().iterator().next());
                }
            }
        } else if (var6_8) {
            v1 = var7_7 = var4_3 != false ? 24 : 27;
            if (var5_4.equals("trangbi")) {
                switch (SmartDesk.reply.size()) {
                    case 0: {
                        v2 = 12;
                        break;
                    }
                    case 1: {
                        v2 = 3;
                        break;
                    }
                    case 2: {
                        v2 = 9;
                        break;
                    }
                    case 3: {
                        v2 = 26;
                        break;
                    }
                    default: {
                        v2 = 2;
                    }
                }
                var7_7 = v2;
            } else if (var5_4.equals("vongthuong")) {
                switch (SmartDesk.reply.size()) {
                    case 0: {
                        v3 = 24;
                        break;
                    }
                    case 1: {
                        v3 = 6;
                        break;
                    }
                    case 2: {
                        v3 = 3;
                        break;
                    }
                    case 3: {
                        v3 = 12;
                        break;
                    }
                    case 4: {
                        v3 = 26;
                        break;
                    }
                    default: {
                        v3 = var7_7 = 8;
                    }
                }
            }
            if (SmartDesk.reply.size() < 120) {
                SmartDesk.reply.add(new Row(var0, "", var7_7));
            }
        } else if (!(var4_3 || var0.isBlank() || var0.startsWith("Alt + V") || var0.startsWith("\u2726 V\u1eccNG TINH"))) {
            SmartLog.note("Th\u00f4ng b\u00e1o h\u1ed9i", var0, var2_2);
        }
    }

    static void show(int n) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && HudLink.current != null) {
            minecraft.m_91152_((Screen)new SmartDesk(n));
        }
    }

    static void journal(String string) {
        Minecraft minecraft = Minecraft.m_91087_();
        HudLink.Frame frame = HudLink.current;
        if (frame == null || minecraft.f_91074_ == null || string == null) {
            return;
        }
        if (string.matches("@[0-9]{1,2}")) {
            int n = Integer.parseInt(string.substring(1));
            if (n <= 16) {
                minecraft.m_91152_((Screen)new JournalScreen(frame, n));
            }
            return;
        }
        if (string.equals("pet")) {
            minecraft.m_91152_((Screen)new SpiritScreen());
            return;
        }
        if (!SmartDesk.valid(string) || minecraft.m_91403_() == null) {
            return;
        }
        awaiting = "";
        if (DIRECT.contains(string) || string.matches("g[0-9]+")) {
            minecraft.m_91152_(null);
        } else {
            reply.clear();
            topic = LABEL.getOrDefault(string, "Ph\u1ea3n h\u1ed3i c\u1ee7a h\u1ed9i");
            awaiting = string;
            ++replyRevision;
            SmartDesk.show(2);
        }
        minecraft.m_91403_().m_246623_("hoi " + string);
    }

    SmartDesk(HudLink.Frame frame) {
        this(0);
    }

    SmartDesk(int n) {
        super((Component)Component.m_237113_((String)"H\u1ed9i V\u1ecdng Tinh"));
        this.kind = n;
        if (n == 3) {
            ArrayList<Row> arrayList = new ArrayList<Row>(extras.values());
            Collections.reverse(arrayList);
            this.rows.addAll(arrayList);
        }
    }

    void fillLog() {
        int n;
        this.rows.clear();
        if (this.filter == 4) {
            this.rows.add(new Row("Th\u1eafng  " + SmartLog.wins + "    \u00b7    T\u1ea7ng m\u1edbi  " + SmartLog.firsts + "    \u00b7    Luy\u1ec7n boss  " + SmartLog.practice, "", 12));
            this.rows.add(new Row("S\u1ed1 l\u1ea7n g\u1ee5c trong th\u00e1p    " + SmartLog.deaths, "", 15));
            if (SmartLog.best > 0) {
                this.rows.add(new Row("T\u1ea7ng m\u1edbi nhanh nh\u1ea5t    " + SmartPanel.time(SmartLog.best), "", 13));
            }
        }
        if (this.filter == 1) {
            String[] stringArray = new String[]{"xu", "\u00e1nh sao", "EXP", "H\u1ea1t sao", "Ng\u1ecdc bi\u1ec3n"};
            int[] object = new int[]{7, 2, 26, 28, 31};
            for (n = 0; n < 5; ++n) {
                if (SmartLog.totals[n] <= 0L) continue;
                this.rows.add(new Row("C\u1ea3 phi\u00ean    +" + SmartLog.totals[n] + " " + stringArray[n], "", object[n]));
            }
        }
        for (SmartLog.Entry entry : SmartLog.entries) {
            List<Row> list;
            if (this.filter == 1 && entry.kind() != SmartLog.Kind.REWARD && entry.kind() != SmartLog.Kind.QUEST || this.filter == 2 && entry.kind() != SmartLog.Kind.QUEST && entry.kind() != SmartLog.Kind.STORY || this.filter == 3 && entry.button() == null || this.filter == 4 && entry.kind() != SmartLog.Kind.RESULT) continue;
            if (entry.button() != null && !(list = entry.button()).isEmpty()) {
                for (Row row : list) {
                    this.rows.add(new Row(entry.clock() + "   " + row.label, row.id, row.icon));
                }
                continue;
            }
            n = switch (entry.kind()) {
                case SmartLog.Kind.ACTION -> 23;
                case SmartLog.Kind.STORY -> 20;
                case SmartLog.Kind.QUEST -> 18;
                case SmartLog.Kind.WARNING -> 25;
                case SmartLog.Kind.REWARD -> 24;
                default -> 3;
            };
            this.rows.add(new Row(entry.clock() + "   " + entry.text(), "", n));
        }
    }

    public boolean m_6050_(double d, double d2, double d3) {
        if (this.kind == 0 || d3 == 0.0) {
            return false;
        }
        this.act(d3 > 0.0 ? "!prev" : "!next");
        return true;
    }

    public boolean m_7043_() {
        return false;
    }

    void act(String string) {
        if (string.startsWith("!filter")) {
            this.filter = string.charAt(string.length() - 1) - 48;
            this.page = 0;
            this.seen = -1;
            this.zones.clear();
            return;
        }
        if (string.equals("!prev")) {
            this.page = Math.max(0, this.page - 1);
            this.zones.clear();
            return;
        }
        if (string.equals("!next")) {
            this.page = Math.min(this.pages - 1, this.page + 1);
            this.zones.clear();
            return;
        }
        if (string.equals("!close")) {
            Minecraft.m_91087_().m_91152_(null);
            return;
        }
        switch (string) {
            case "!home": {
                SmartDesk.show(0);
                break;
            }
            case "!log": {
                SmartDesk.show(1);
                break;
            }
            case "!reply": {
                SmartDesk.show(3);
                break;
            }
            case "!team": {
                SmartDesk.journal("@2");
                break;
            }
            case "!journal": {
                SmartDesk.journal("@0");
                break;
            }
            case "!atlas": {
                SmartDesk.journal("@8");
                break;
            }
            case "!tasks": {
                SmartDesk.journal("@3");
                break;
            }
            case "!guild": {
                SmartDesk.journal("@6");
                break;
            }
            case "!port": {
                SmartDesk.journal("@1");
                break;
            }
            default: {
                SmartDesk.journal(string);
            }
        }
    }

    public boolean m_6375_(double d, double d2, int n) {
        Studio.press((Object)this);
        if (n != 0 || Minecraft.m_91087_().f_91080_ != this) {
            return false;
        }
        for (Hot hot : this.zones) {
            if (!hot.inside(d, d2)) continue;
            Lantern.click(this, hot.cmd);
            return true;
        }
        return false;
    }

    void box(int n, int n2, int n3, int n4, int n5) {
        this.gui.m_280509_(n, n2, n + n3, n2 + n4, n5);
    }

    void label(String string, int n, int n2, int n3, int n4) {
        SmartText.draw(this.surface, string, n, n2, n3, n4, false);
    }

    void button(String string, String string2, int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
        int n7;
        Hot hot = new Hot(n, n2, n3, n4, string);
        boolean bl2 = hot.inside(this.mouseX, this.mouseY);
        this.zones.add(hot);
        this.box(n, n2 + 1, n3, n4 - 2, bl2 ? n5 : (bl ? -11757427 : -13152921));
        this.box(n + 1, n2, n3 - 2, n4, bl2 ? n5 : (bl ? -11757427 : -13152921));
        this.gui.m_280024_(n + 1, n2 + 1, n + n3 - 1, n2 + n4 - 1, bl2 ? -13347723 : (bl ? -15120573 : -14666677), bl2 ? -14401700 : (bl ? -15387335 : -15391174));
        int n8 = n6 < 0 ? 0 : (n7 = n4 > 22 ? 16 : 12);
        if (n7 > 0) {
            SkyIcons.draw(this.gui, n6, n + 6, n2 + (n4 - n7) / 2, n7);
            this.label(string2, n + n7 + 11, n2 + (n4 - 8) / 2, n3 - n7 - 17, bl2 ? -788481 : n5);
        } else {
            this.surface.label(string2, n + n3 / 2, n2 + (n4 - 8) / 2, n3 - 6, n5);
        }
    }

    void pair(int n, String string, String string2, String string3, String string4, int n2) {
        int n3 = (this.w - 25) / 2;
        int n4 = this.y + 46 + n * 28;
        this.button(string, string2, this.x + 10, n4, n3, 24, n2, SkyIcons.id(string), n == 0);
        this.button(string3, string4, this.x + 15 + n3, n4, n3, 24, string3.equals("ve") ? -30050 : n2, SkyIcons.id(string3), n == 0);
    }

    void home(HudLink.Frame frame) {
        boolean bl;
        boolean bl2 = bl = !frame.floor().isBlank();
        String string = bl ? "T\u1ea7ng " + frame.floor() + "   /   " + (String)(frame.phase() == 0 ? "Chu\u1ea9n b\u1ecb" : "\u0110\u1ee3t " + frame.phase() + "/" + frame.waves()) : (frame.job() <= 0 ? "B\u1eaft \u0111\u1ea7u b\u1eb1ng c\u00e1ch ch\u1ecdn t\u1ed9c, r\u1ed3i ch\u1ecdn ngh\u1ec1" : SmartPanel.focus(frame, ClientHud.story).action());
        SkyIcons.draw(this.gui, bl ? 3 : 30, this.x + 11, this.y + 25, 13);
        this.label(string, this.x + 29, this.y + 28, this.w - 127, -4337696);
        Aurora.port(this, bl);
        if (bl) {
            if (frame.phase() == 0) {
                this.pair(0, "san", "S\u1eb5n s\u00e0ng", "phuc", "Ch\u00fac ph\u00fac", -9638960);
            } else {
                this.pair(0, "skill", (String)(frame.cd() > 0 ? "K\u1ef9 n\u0103ng  " + frame.cd() + "s" : "D\u00f9ng k\u1ef9 n\u0103ng"), "phuc", "Ch\u00fac ph\u00fac", -9638960);
            }
            this.pair(1, "thap", "Xem th\u1eed th\u00e1ch", "!atlas", "Tinh \u0111\u1ed3", -788481);
            this.pair(2, "pet", "Linh th\u00fa", "!guild", "B\u1ea3ng h\u1ed9i", -788481);
            this.pair(3, "!log", "Nh\u1eadt k\u00fd & th\u01b0\u1edfng", "!journal", "S\u1ed5 d\u1ecb gi\u1edbi", -788481);
            this.pair(4, "!reply", "G\u1ee3i \u00fd g\u1ea7n \u0111\u00e2y", "ve", "R\u00fat kh\u1ecfi th\u00e1p", -4337696);
        } else {
            boolean bl3;
            boolean bl4 = bl3 = frame.quest() > 0 && frame.cleared() >= frame.quest();
            if (frame.job() <= 0) {
                this.pair(0, "toc", "Ch\u1ecdn t\u1ed9c", "nghe", "Ch\u1ecdn ngh\u1ec1", -9638960);
            } else if (frame.group().replay()) {
                this.pair(0, "tiep", "\u0110i ti\u1ebfp c\u00f9ng \u0111\u1ed9i", "huy", "Gi\u1ea3i t\u00e1n", -9638960);
            } else if (frame.group().waiting() > 0) {
                this.pair(0, "!team", "T\u1ed5 \u0111\u1ed9i", "huy", "H\u1ee7y gh\u00e9p \u0111\u1ed9i", -9638960);
            } else {
                this.pair(0, "nhanh", (String)(SmartLog.nextUntil > SmartLog.now() ? "Solo t\u1ea7ng " + SmartLog.nextFloor : "Leo th\u00e1p solo"), "!team", "Gh\u00e9p \u0111\u1ed9i", -9638960);
            }
            this.pair(1, "nv", bl3 ? "Nh\u1eadn qu\u00e0 \u1ee7y th\u00e1c" : "\u1ee6y th\u00e1c", "qua", "Nh\u1eadn \u0111\u1ed3 th\u00e1p", -11139);
            this.pair(2, "!guild", "B\u1ea3ng h\u1ed9i", "!atlas", "Tinh \u0111\u1ed3", -788481);
            this.pair(3, "!journal", "S\u1ed5 d\u1ecb gi\u1edbi", "menu", "S\u1ed5 h\u1ed9i", -788481);
            this.pair(4, "!log", "Nh\u1eadt k\u00fd & th\u01b0\u1edfng", "!reply", "G\u1ee3i \u00fd g\u1ea7n \u0111\u00e2y", -4337696);
        }
        if (bl) {
            this.label("Alt+G  K\u1ef9 n\u0103ng      Alt+B  Ch\u00fac ph\u00fac", this.x + 11, this.y + this.h - 17, this.w - 85, -4337696);
        } else {
            this.button("shop", "C\u1eeda h\u00e0ng", this.x + 10, this.y + this.h - 23, 90, 18, -11139, 7, false);
            this.button("!port", "B\u1ebfn Sao", this.x + 104, this.y + this.h - 23, 78, 18, -9638960, 28, false);
            this.button("pet", "Linh th\u00fa", this.x + 186, this.y + this.h - 23, this.w - 253, 18, -3294721, 10, false);
        }
        this.button("!close", "\u0110\u00f3ng", this.x + this.w - 63, this.y + this.h - 23, 53, 18, -4337696, -1, false);
    }

    void line(String string, int n, int n2, int n3) {
        if (this.f_96547_.m_92895_(string) <= n3) {
            this.label(string, n, n2 + 6, n3, -788481);
            return;
        }
        int n4 = string.length() / 2;
        int n5 = string.indexOf(32, n4);
        if (n5 < n4 || n5 > n4 + 9) {
            n5 = n4;
        }
        this.label(string.substring(0, n5), n, n2 + 1, n3, -788481);
        this.label(string.substring(n5).trim(), n, n2 + 12, n3, -4337696);
    }

    void results() {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        int n7 = this.kind == 2 ? replyRevision : (n6 = this.kind == 1 ? SmartLog.revision : 0);
        if (n6 != this.seen || this.w != this.layoutWidth) {
            if (this.kind == 1) {
                this.fillLog();
            }
            this.data.clear();
            this.seen = n6;
            this.layoutWidth = this.w;
            for (Row row : this.kind == 2 ? reply : this.rows) {
                String string = row.label;
                if (row.id.isEmpty()) {
                    n5 = (this.w - 55) * 2;
                    while (this.f_96547_.m_92895_(string) > n5) {
                        for (n4 = Math.min(string.length(), n5 / 6); n4 > 1 && this.f_96547_.m_92895_(string.substring(0, n4)) > n5; --n4) {
                        }
                        n3 = string.lastIndexOf(32, n4);
                        if (n3 > n4 / 2) {
                            n4 = n3;
                        }
                        this.data.add(new Row(string.substring(0, n4), "", row.icon));
                        string = string.substring(n4).stripLeading();
                    }
                }
                this.data.add(string == row.label ? row : new Row(string, row.id, row.icon));
            }
        }
        int n8 = n2 = this.kind == 1 ? 24 : 0;
        if (this.kind == 1) {
            this.button("!filter4", "K\u1ebft qu\u1ea3 th\u00e1p", this.x + this.w - 162, this.y + 3, 88, 18, this.filter == 4 ? -9638960 : -11139, 3, this.filter == 4);
            int n9 = (this.w - 15) / 4;
            for (int i = 0; i < 4; ++i) {
                this.button("!filter" + i, tabName[i], this.x + 9 + i * n9, this.y + 26, n9 - 3, 20, this.filter == i ? -9638960 : -4337696, tabIcon[i], this.filter == i);
            }
        }
        this.perPage = Math.max(1, (this.h - 63 - n2) / 25);
        this.pages = Math.max(1, (this.data.size() + this.perPage - 1) / this.perPage);
        this.page = Math.max(0, Math.min(this.page, this.pages - 1));
        this.label(this.page + 1 + " / " + this.pages, this.x + this.w - 66, this.y + 8, 47, -9638960);
        if (this.data.isEmpty()) {
            String string = this.kind == 2 && SmartLog.now() - this.opened < 2500L ? "\u0110ang \u0111\u1ee3i ph\u1ea3n h\u1ed3i..." : (this.kind == 2 ? "Ch\u01b0a c\u00f3 ph\u1ea3n h\u1ed3i. Quay l\u1ea1i b\u1ea3ng ch\u00ednh." : "Ch\u01b0a c\u00f3 m\u1ee5c n\u00e0o trong phi\u00ean n\u00e0y.");
            this.surface.label(string, this.x + this.w / 2, this.y + 77, this.w - 34, -4337696);
        }
        for (n = 0; n < this.perPage && this.page * this.perPage + n < this.data.size(); ++n) {
            boolean bl;
            Row row = this.data.get(this.page * this.perPage + n);
            n5 = this.y + 28 + n2 + n * 25;
            if (!row.id.isEmpty()) {
                Cards.row(this, row.id, row.label, this.x + 9, n5, this.w - 18, 23, row.id.equals("ve") ? -30050 : -9638960, row.icon, false);
                continue;
            }
            n4 = this.kind == 2 && (awaiting.equals("trangbi") || awaiting.equals("vongthuong")) ? 1 : 0;
            n3 = this.page * this.perPage + n;
            boolean bl2 = bl = n4 != 0 && n3 == 0;
            this.box(this.x + 9, n5, this.w - 18, 23, bl ? -15120573 : (n % 2 == 0 ? -15128002 : -15456967));
            if (n4 != 0) {
                this.box(this.x + 9, n5, 2, 23, bl ? -9638960 : (n3 == 1 ? -11139 : -13151894));
            }
            SkyIcons.draw(this.gui, row.icon, this.x + 14, n5 + 5, 13);
            if (bl) {
                boolean bl3 = awaiting.equals("trangbi");
                this.label(row.label, this.x + 34, n5 + 7, this.w - (bl3 ? 95 : 50), -9638960);
                if (!bl3) continue;
                int n10 = row.label.indexOf("/4");
                int n11 = n10 > 0 ? row.label.charAt(n10 - 1) - 48 : 0;
                for (int i = 0; i < 4; ++i) {
                    this.box(this.x + this.w - 55 + 10 * i, n5 + 8, 7, 7, i < n11 ? -11139 : -16112592);
                }
                continue;
            }
            this.line(row.label, this.x + 34, n5 + 1, this.w - 50);
        }
        n = this.y + this.h - 28;
        this.button("!home", "B\u1ea3ng ch\u00ednh", this.x + 9, n, 92, 20, -9638960, 19, false);
        if (this.page > 0) {
            this.button("!prev", "Tr\u01b0\u1edbc", this.x + 106, n, 55, 20, -4337696, -1, false);
        }
        if (this.page < this.pages - 1) {
            this.button("!next", "Sau", this.x + 166, n, 54, 20, -11139, -1, false);
        }
        this.button("!close", "\u0110\u00f3ng", this.x + this.w - 64, n, 55, 20, -4337696, -1, false);
    }

    public void m_88315_(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.gui = guiGraphics;
        this.surface = new ClientHud.Surface(guiGraphics, this.f_96547_);
        this.mouseX = n;
        this.mouseY = n2;
        this.w = Math.min(this.f_96543_ - 12, this.kind == 0 ? 396 : 390);
        this.h = this.kind == 0 ? 211 : Math.min(288, this.f_96544_ - 10);
        this.h = Math.max(168, this.h);
        this.x = (this.f_96543_ - this.w) / 2;
        this.y = (this.f_96544_ - this.h) / 2;
        this.zones.clear();
        this.box(0, 0, this.f_96543_, this.f_96544_, -2147087852);
        this.box(this.x - 1, this.y - 1, this.w + 2, this.h + 2, -11507847);
        guiGraphics.m_280024_(this.x, this.y, this.x + this.w, this.y + this.h, -99407813, -66382811);
        this.box(this.x, this.y, this.w, 2, -9638960);
        this.box(this.x + 2, this.y + 2, this.w - 4, 20, -14666165);
        SkyIcons.draw(guiGraphics, this.kind == 0 ? 11 : (this.kind == 1 ? 8 : 4), this.x + 9, this.y + 5, 14);
        this.label(this.kind == 0 ? "M\u00c2Y \u0110\u00c0O" : (this.kind == 1 ? "NH\u1eacT K\u00dd PHI\u00caN" : (this.kind == 2 ? topic : "G\u1ee2I \u00dd G\u1ea6N \u0110\u00c2Y")), this.x + 29, this.y + 8, this.kind == 0 ? this.w - 218 : (this.kind == 1 ? this.w - 196 : this.w - 115), -788481);
        HudLink.Frame frame = HudLink.current;
        if (this.kind == 0 && frame != null) {
            this.button("trangbi", "Trang b\u1ecb", this.x + this.w - 184, this.y + 3, 76, 18, -11139, 12, false);
            SkyIcons.draw(guiGraphics, keep ? 5 : 25, this.x + this.w - 102, this.y + 5, 14);
            this.label(keep ? "Gi\u1eef \u0111\u1ed3 \u0111\u00e3 b\u1eadt" : "Ch\u01b0a r\u00f5 gi\u1eef \u0111\u1ed3", this.x + this.w - 84, this.y + 8, 79, keep ? -9638960 : -21131);
            DeskGuide.home(this, frame);
        } else {
            DeskGuide.results(this);
        }
        super.m_88315_(guiGraphics, n, n2, f);
    }

    static {
        tabName = new String[]{"T\u1ea5t c\u1ea3", "Th\u01b0\u1edfng", "Vi\u1ec7c & th\u01b0", "N\u00fat nhanh"};
        tabIcon = new int[]{8, 24, 18, 9};
    }

    public boolean m_5534_(char c, int n) {
        if (Finder.character(this, c)) {
            return true;
        }
        return super.m_5534_(c, n);
    }

    public boolean m_7933_(int n, int n2, int n3) {
        if (Finder.key(this, n)) {
            return true;
        }
        return super.m_7933_(n, n2, n3);
    }

    record Row(String label, String id, int icon) {
    }

    record Hot(int x, int y, int w, int h, String cmd) {
        boolean inside(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}


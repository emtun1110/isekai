/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.Button$OnPress
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package vn.isekai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.isekai.Agenda;
import vn.isekai.Atlas;
import vn.isekai.Bulletin;
import vn.isekai.HudLink;
import vn.isekai.Journey;
import vn.isekai.SmartDesk;
import vn.isekai.Tale;
import vn.isekai.Voyage;

final class JournalScreen
extends Screen {
    final HudLink.Frame state;
    final int page;
    static final int GOLD = -11636;
    static final int PINK = -19506;
    static final int SEA = -7215377;
    static final String[] HEADING = new String[]{"S\u1ed4 D\u1eca GI\u1edaI", "B\u1ebeN SAO", "T\u1ed4 \u0110\u1ed8I", "NHI\u1ec6M V\u1ee4", "\u0110\u1ed4I NG\u1eccC", "QU\u00c0 C\u1ed8T M\u1ed0C", "B\u1ea2NG H\u1ed8I", "HAI M\u1eb6T TR\u0102NG", "TINH \u0110\u1ed2", "TINH \u0110\u1ed2", "TINH \u0110\u1ed2", "H\u00d4M NAY", "TU\u1ea6N \u2022 1/2", "TU\u1ea6N \u2022 2/2", "TH\u00c1NG \u2022 1/3", "TH\u00c1NG \u2022 2/3", "TH\u00c1NG \u2022 3/3"};
    static final String[] TEAM = new String[]{"hai", "ba", "bon", "nam"};

    JournalScreen(HudLink.Frame frame) {
        this(frame, 0);
    }

    JournalScreen(HudLink.Frame frame, int n) {
        super((Component)Component.m_237113_((String)"S\u1ed5 d\u1ecb gi\u1edbi"));
        this.state = frame;
        this.page = n;
    }

    public boolean m_7043_() {
        return false;
    }

    void tab(int n, int n2, String string, String string2) {
        boolean bl;
        int n3;
        int n4;
        int n5 = n4 = n == 0 ? -19506 : -7215377;
        if (string2.startsWith("@")) {
            n4 = -11636;
        }
        int n6 = n3 = (bl = string2.startsWith("xem")) ? Integer.parseInt(string2.substring(3)) : 0;
        if (bl) {
            n4 = this.state.board().pin() == n3 ? -11636 : (this.state.board().progress(n3) >= this.state.board().goal(n3) ? -8192582 : -7215377);
        }
        Tab tab = new Tab(this.f_96543_ / 2 - 126 + n * 130, this.f_96544_ / 2 - 45 + n2 * 21, string, n4, button -> SmartDesk.journal(string2));
        if (bl) {
            tab.progress = 118 * this.state.board().progress(n3) / this.state.board().goal(n3);
        }
        this.m_142416_((GuiEventListener)tab);
    }

    void back() {
        this.tab(0, 6, "\u2039  S\u1ed5 d\u1ecb gi\u1edbi", "@0");
        this.tab(1, 6, "S\u1ed5 h\u1ed9i", "menu");
    }

    String active(boolean bl, String string) {
        return (bl ? "\u2022 " : "") + string;
    }

    protected void m_7856_() {
        boolean bl;
        Voyage.View view = this.state.voyage();
        boolean bl2 = bl = !this.state.floor().isEmpty();
        if (this.page >= 11) {
            int n;
            Bulletin bulletin = this.state.board();
            int n2 = (this.page - 11) * 8;
            int n3 = Bulletin.period(n2);
            for (n = 0; n < 8; ++n) {
                int n4 = n2 + n;
                String string = Agenda.SHORT[bulletin.kind(n4)];
                String string2 = bulletin.progress(n4) >= bulletin.goal(n4) ? " \u2713" : " " + bulletin.progress(n4) + "/" + bulletin.goal(n4);
                this.tab(n % 2, n / 2, (n4 == bulletin.pin() ? "\u2022 " : "") + string + string2, "xem" + n4);
            }
            n = 11 + Bulletin.base(n3) / 8;
            if (n3 == 0) {
                this.tab(0, 4, "Vi\u1ec7c tu\u1ea7n", "@12");
                this.tab(1, 4, "Vi\u1ec7c th\u00e1ng", "@14");
            } else {
                this.tab(0, 4, this.page == n ? "H\u00f4m nay" : "\u2039 Trang tr\u01b0\u1edbc", (String)(this.page == n ? "@11" : "@" + (this.page - 1)));
                this.tab(1, 4, this.page == n + n3 ? "H\u00f4m nay" : "Trang sau \u203a", (String)(this.page == n + n3 ? "@11" : "@" + (this.page + 1)));
            }
            this.tab(0, 5, "Th\u01b0 h\u1ed9i", "thuhoi");
            this.tab(1, 5, "N\u0103ng \u0111\u1ed9ng " + bulletin.activity(), "diemhoi");
            this.tab(0, 6, "\u2039 B\u1ea3ng h\u1ed9i", "@6");
            this.tab(1, 6, bulletin.pin() < 0 ? "Nhi\u1ec7m v\u1ee5 l\u1eb7p" : "B\u1ecf ghim HUD", bulletin.pin() < 0 ? "@3" : "boghim");
            return;
        }
        if (this.page >= 8) {
            int n = this.page - 8;
            int n5 = view.atlas();
            for (int i = 0; i < 3; ++i) {
                int n6 = Atlas.card(n5, n, i);
                boolean bl3 = n < Atlas.rows(n5);
                this.tab(0, i * 2, this.active(bl3 && Atlas.selected(n5, n) == i, Atlas.NAME[n6]), !bl3 || bl ? "@" + this.page : "anhtinh" + (n * 3 + i + 1));
                this.tab(1, i * 2, this.active(n == i, Atlas.ROW[i]) + (String)(i >= Atlas.rows(n5) ? " \u2022 B\u01b0\u1edbc " + (1 + 2 * i) : "  \u203a"), "@" + (8 + i));
            }
            this.tab(0, 6, "\u2039  S\u1ed5 d\u1ecb gi\u1edbi", "@0");
            this.tab(1, 6, "Xem t\u1ea7ng m\u1edbi", "thap");
            return;
        }
        if (this.page == 1) {
            this.tab(0, 0, this.active(view.oath() == 0, "Ti\u00ean phong"), "uoc1");
            this.tab(1, 0, this.active(view.oath() == 1, "H\u1ed9 m\u1ec7nh"), "uoc2");
            this.tab(0, 1, this.active(view.oath() == 2, "An c\u01b0"), "uoc3");
            this.tab(1, 1, "\u0110\u1ed5i ng\u1ecdc", "@4");
            this.tab(0, 2, "Chi ti\u1ebft B\u1ebfn Sao", "ben");
            this.tab(1, 2, "Nh\u1eadt k\u00fd m\u00f9a", "hanhtrinh");
            this.tab(0, 3, "Giao \u0111\u01a1n", "song");
            this.tab(1, 3, "Th\u01b0 v\u00e0 qu\u00e0", "thuque");
            this.tab(0, 4, "B\u1ed9 d\u00e3 ngo\u1ea1i", "tui");
            this.tab(1, 4, "Nhi\u1ec7m v\u1ee5", "@3");
            this.back();
            return;
        }
        if (this.page == 2) {
            for (int i = 0; i < 4; ++i) {
                this.tab(i % 2, i / 2, (String)(i == 0 ? "\u0110i \u0111\u00f4i" : "\u0110\u1ed9i " + (i + 2) + " ng\u01b0\u1eddi"), TEAM[i]);
            }
            this.tab(0, 2, "M\u1edf ph\u00f2ng 1\u20135", "vao");
            this.tab(1, 2, "Danh s\u00e1ch ph\u00f2ng", "doi");
            this.tab(0, 3, "\u0110i ti\u1ebfp c\u00f9ng \u0111\u1ed9i", "tiep");
            this.tab(1, 3, "H\u1ee7y / gi\u1ea3i t\u00e1n", "huy");
            this.tab(0, 4, "B\u1ea3ng x\u1ebfp h\u1ea1ng", "top");
            this.tab(1, 4, "Hi\u1ec7u n\u0103ng", "may");
            this.back();
            return;
        }
        if (this.page == 7) {
            int n = view.story();
            int n7 = n >> 2 & 0xF;
            if (n7 < 8 && n >> 14 >= Tale.NEED[n7]) {
                this.tab(0, 5, Tale.LEFT[n7], "tr" + (n7 + 1) + "1");
                this.tab(1, 5, Tale.RIGHT[n7], "tr" + (n7 + 1) + "2");
            } else {
                this.tab(0, 5, "\u0110\u1ecdc l\u1ea1i", "album");
                this.tab(1, 5, "Vi\u1ec7c h\u00f4m nay", "ngay");
            }
            this.tab(0, 6, "\u2039  B\u1ea3ng h\u1ed9i", "@6");
            this.tab(1, 6, "S\u1ed5 d\u1ecb gi\u1edbi", "@0");
            return;
        }
        if (this.page == 6) {
            this.tab(0, 0, "Vi\u1ec7c h\u00f4m nay", "@11");
            this.tab(1, 0, "Vi\u1ec7c tu\u1ea7n", "@12");
            this.tab(0, 1, "Vi\u1ec7c th\u00e1ng", "@14");
            this.tab(1, 1, "N\u0103ng \u0111\u1ed9ng tu\u1ea7n", "diemhoi");
            this.tab(0, 2, "Hai M\u1eb7t Tr\u0103ng", "@7");
            this.tab(1, 2, "\u0110\u1ecdc l\u1ea1i truy\u1ec7n", "album");
            this.tab(0, 3, "C\u1ea5p nh\u00e2n v\u1eadt", "cap");
            this.tab(1, 3, "\u0110\u1ed3 \u0111ang gi\u1eef", "qua");
            this.tab(0, 4, "Nhi\u1ec7m v\u1ee5 l\u1eb7p", "@3");
            this.tab(1, 4, "Luy\u1ec7n boss", "luyen");
            this.tab(0, 5, "Th\u01b0 h\u1ed9i", "thuhoi");
            this.tab(1, 5, "B\u1ecf ghim HUD", "boghim");
            this.back();
            return;
        }
        if (this.page == 3) {
            for (int i = 0; i < 8; ++i) {
                this.tab(i % 2, i / 2, this.active(this.state.goal() == i, Journey.SHORT[i]) + ((view.stamps() & 1 << i) == 0 ? "" : " \u2605"), "hd" + (i + 1));
            }
            this.tab(0, 4, "Ch\u1ecdn qu\u00e0 m\u1ed1c", "@5");
            this.tab(1, 4, "Nh\u1eadn \u1ee7y th\u00e1c", "nv");
            this.tab(0, 5, "\u0110\u1ed3 th\u00e1p \u0111ang gi\u1eef", "qua");
            this.tab(1, 5, "B\u1ea3ng h\u00f4m nay", "@11");
            this.back();
            return;
        }
        if (this.page == 4) {
            for (int i = 0; i < 6; ++i) {
                this.tab(i % 2, i / 2, Voyage.GIFTS[i] + " \u00b7 " + Voyage.PRICE[i], "ngoc" + (i + 1));
            }
            this.tab(0, 4, "\u2039  B\u1ebfn Sao", "@1");
            this.tab(1, 4, "C\u1eeda h\u00e0ng xu", "shop");
            this.back();
            return;
        }
        if (this.page == 5) {
            for (int i = 0; i < 3; ++i) {
                this.tab(i % 2, i / 2, this.active(view.reward() == i, Journey.BOON[i]), "qua" + (i + 1));
            }
            this.tab(1, 1, "Xem ti\u1ebfn \u0111\u1ed9", "hd");
            this.tab(0, 4, "\u2039  Nhi\u1ec7m v\u1ee5", "@3");
            this.tab(1, 4, "\u0110\u1ed5i ng\u1ecdc", "@4");
            this.back();
            return;
        }
        if (bl) {
            this.tab(0, 0, "S\u1eb5n s\u00e0ng", "san");
            this.tab(1, 0, "D\u00f9ng k\u1ef9 n\u0103ng", "skill");
            this.tab(0, 1, "Ch\u00fac ph\u00fac", "phuc");
            this.tab(1, 1, "Linh th\u00fa", "pet");
            this.tab(0, 2, "S\u1ed5 h\u1ed9i", "menu");
            this.tab(1, 2, "Hi\u1ec7u n\u0103ng", "may");
            this.tab(0, 3, "Tinh \u0111\u1ed3", "@8");
            this.tab(1, 3, "Xem t\u1ea7ng m\u1edbi", "thap");
            this.tab(0, 4, "Nh\u1eadt k\u00fd m\u00f9a", "hanhtrinh");
            this.tab(1, 4, "R\u00fat kh\u1ecfi th\u00e1p", "ve");
            return;
        }
        this.tab(0, 0, "B\u1ebfn Sao", "@1");
        this.tab(1, 0, "Nhi\u1ec7m v\u1ee5", "@3");
        this.tab(0, 1, this.state.island() ? "L\u00ean \u0111\u1ea3o" : "\u0110\u1ebfn M\u00e2y \u0110\u00e0o", "dao");
        this.tab(0, 2, "Giao h\u00e0ng", "song");
        this.tab(0, 3, "Th\u01b0 v\u00e0 qu\u00e0", "thuque");
        this.tab(0, 4, "B\u1ea3ng h\u1ed9i", "@6");
        this.tab(0, 5, this.state.island() ? "Xu\u1ed1ng r\u1eebng" : "C\u1eeda h\u00e0ng", this.state.island() ? "rung" : "shop");
        this.tab(0, 6, "Linh th\u00fa \u2022 Alt + N", "pet");
        if (this.state.island()) {
            this.tab(1, 1, "V\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh", "trove");
            this.tab(1, 2, "C\u1eeda h\u00e0ng", "shop");
            this.tab(1, 3, "Tinh T\u00fa", "sao");
            this.tab(1, 4, "Nh\u1eadt k\u00fd m\u00f9a", "hanhtrinh");
        } else {
            this.tab(1, 1, "Leo th\u00e1p solo", "nhanh");
            this.tab(1, 2, "T\u1ed5 \u0111\u1ed9i 2\u20135", "@2");
            this.tab(1, 3, this.state.group().replay() ? "\u0110i ti\u1ebfp c\u00f9ng \u0111\u1ed9i" : (this.state.group().waiting() > 0 ? "H\u1ee7y ch\u1edd" : "\u0110i \u0111\u00f4i"), this.state.group().replay() ? "tiep" : (this.state.group().waiting() > 0 ? "huy" : "hai"));
            this.tab(1, 4, "Tinh T\u00fa", "sao");
        }
        this.tab(1, 5, "Nh\u00e0 c\u1ee7a t\u00f4i", "nhacua");
        this.tab(1, 6, this.state.job() == 0 ? "Ch\u1ecdn t\u1ed9c / ngh\u1ec1" : "Tinh \u0111\u1ed3  \u2726", (String)(this.state.job() == 0 ? "menu" : "@" + (7 + Atlas.rows(view.atlas()))));
    }

    public void m_88315_(GuiGraphics guiGraphics, int n, int n2, float f) {
        int n3;
        int n4;
        this.m_280273_(guiGraphics);
        int n5 = this.f_96543_ / 2;
        int n6 = this.f_96544_ / 2;
        guiGraphics.m_280509_(n5 - 136, n6 - 92, n5 + 136, n6 + 108, -4353444);
        guiGraphics.m_280024_(n5 - 135, n6 - 91, n5 + 135, n6 + 107, -97508545, -49736661);
        guiGraphics.m_280509_(n5 - 125, n6 - 68, n5 + 125, n6 - 67, -8365712);
        for (int n7 : new int[]{-1, 1}) {
            n4 = n5 + n7 * 83;
            guiGraphics.m_280509_(n4 - 3, n6 - 80, n4 + 3, n6 - 79, -11636);
            guiGraphics.m_280509_(n4 - 1, n6 - 82, n4 + 1, n6 - 77, -11636);
        }
        Object object = this.state.voyage();
        guiGraphics.m_280137_(this.f_96547_, HEADING[this.page], n5, n6 - 83, -11636);
        Object object2 = switch (this.page) {
            case 1 -> Voyage.PORT[((Voyage.View)object).port()] + "  " + ((Voyage.View)object).points() + "/" + Voyage.need(((Voyage.View)object).port()) + "  \u2022  " + ((Voyage.View)object).pearls() + " ng\u1ecdc";
            case 2 -> {
                if (this.state.group().rows().isEmpty()) {
                    yield "C\u1ea3 \u0111\u1ed9i c\u00f9ng b\u1ea5m m\u1ed9t c\u1ee1 \u0111\u1ed9i";
                }
                yield "\u0110ang t\u1eadp h\u1ee3p " + this.state.group().rows().size() + "/" + this.state.group().target();
            }
            case 3 -> "D\u1ea5u Sao " + Integer.bitCount(((Voyage.View)object).stamps()) + "/8  \u2022  Qu\u00e0 m\u1ed1c " + ((Voyage.View)object).milestone() + "/5";
            case 4 -> ((Voyage.View)object).pearls() + " Ng\u1ecdc bi\u1ec3n  \u2022  B\u1ea5m \u0111\u1ec3 mua";
            case 7, 8, 9, 10 -> "";
            case 6 -> "Ng\u00e0y " + this.state.board().done(0) + "/8   \u2022   Tu\u1ea7n " + this.state.board().done(1) + "/16   \u2022   Th\u00e1ng " + this.state.board().done(2) + "/24";
            case 11, 12, 13, 14, 15, 16 -> {
                n3 = Bulletin.period((this.page - 11) * 8);
                Bulletin var10_12 = this.state.board();
                yield var10_12.done(n3) + "/" + 8 * (n3 + 1) + "  \u2022  B\u1ea5m \u0111\u1ec3 ghim ho\u1eb7c \u0111\u1ed5i  \u2022  " + var10_12.remaining(n3) + " l\u01b0\u1ee3t";
            }
            case 5 -> "M\u1ed1c " + ((Voyage.View)object).milestone() + "/5   \u2022   \u0110\u00e3 ch\u1ecdn " + Journey.BOON[((Voyage.View)object).reward()];
            default -> this.state.floor().isEmpty() ? Voyage.OATH[((Voyage.View)object).oath()] + "   \u2022   V\u00f2ng " + ((Voyage.View)object).season() + "   \u2022   " + ((Voyage.View)object).pearls() + " ng\u1ecdc" : "T\u1ea7ng " + this.state.floor() + "   \u2022   " + Voyage.OATH[((Voyage.View)object).oath()];
        };
        guiGraphics.m_280137_(this.f_96547_, (String)object2, n5, n6 - 60, -7215377);
        if (this.page >= 11) {
            super.m_88315_(guiGraphics, n, n2, f);
            return;
        }
        if (this.page >= 8) {
            int n8;
            int n9;
            int n10;
            n3 = ((Voyage.View)object).atlas();
            int n11 = this.page - 8;
            n4 = n11 == 0 ? -19506 : (n11 == 1 ? -7215377 : -11636);
            for (int i = 0; i < 5; ++i) {
                n10 = n5 - 115 + 10 * i;
                n9 = n6 - 56;
                n8 = i < Atlas.marks(n3) ? -11636 : -9936511;
                guiGraphics.m_280509_(n10 - 2, n9, n10 + 3, n9 + 1, n8);
                guiGraphics.m_280509_(n10, n9 - 2, n10 + 1, n9 + 3, n8);
            }
            String string = !this.state.floor().isEmpty() ? "\u0110\u1ed5i khi r\u1eddi th\u00e1p" : (n11 >= Atlas.rows(n3) ? "M\u1edf \u1edf b\u01b0\u1edbc " + (1 + 2 * n11) : "Ch\u1ecdn 1  \u2022  " + Atlas.ROW[n11]);
            guiGraphics.m_280137_(this.f_96547_, "B\u01b0\u1edbc " + (1 + Atlas.pos(n3)) + "/5  \u2022  " + string, n5 + 26, n6 - 60, n4);
            for (n10 = 0; n10 < 3; ++n10) {
                n9 = Atlas.card(n3, n11, n10);
                n8 = n6 - 24 + n10 * 42;
                boolean bl = n11 < Atlas.rows(n3) && Atlas.selected(n3, n11) == n10;
                guiGraphics.m_280024_(n5 - 125, n8, n5 + 125, n8 + 16, bl ? -12175016 : -14867390, -15657165);
                if (bl) {
                    guiGraphics.m_280509_(n5 - 125, n8, n5 - 123, n8 + 16, n4);
                }
                guiGraphics.m_280137_(this.f_96547_, Atlas.NOTE[n9], n5, n8 + 4, bl ? -11636 : -2696449);
            }
            super.m_88315_(guiGraphics, n, n2, f);
            return;
        }
        if (this.page == 7) {
            this.drawStory(guiGraphics, n5, n6, ((Voyage.View)object).story());
            super.m_88315_(guiGraphics, n, n2, f);
            return;
        }
        if (this.page == 1) {
            n3 = 236 * ((Voyage.View)object).points() / Voyage.need(((Voyage.View)object).port());
            guiGraphics.m_280509_(n5 - 118, n6 + 62, n5 + 118, n6 + 64, -12036749);
            if (n3 > 0) {
                guiGraphics.m_280509_(n5 - 118, n6 + 62, n5 - 118 + n3, n6 + 64, -11636);
            }
            String string = switch (((Voyage.View)object).oath()) {
                case 0 -> "Ti\u00ean phong  \u2022  +" + ((Voyage.View)object).strength() + "% s\u00e1t th\u01b0\u01a1ng trong th\u00e1p";
                case 1 -> "H\u1ed9 m\u1ec7nh  \u2022  Gi\u1ea3m " + ((Voyage.View)object).strength() + "% s\u00e1t th\u01b0\u01a1ng trong th\u00e1p";
                default -> "An c\u01b0  \u2022  +" + ((Voyage.View)object).strength() / 2 + " xu m\u1ed7i c\u00e1, +" + ((Voyage.View)object).strength() + " xu m\u1ed7i \u0111\u01a1n";
            };
            guiGraphics.m_280137_(this.f_96547_, string, n5, n6 + 69, -599094);
        } else if (this.page == 2) {
            guiGraphics.m_280137_(this.f_96547_, "Ch\u1edd 120 gi\u00e2y \u2022 \u0110i ti\u1ebfp trong 60 gi\u00e2y", n5, n6 + 67, -19506);
        } else if (this.page == 4) {
            guiGraphics.m_280137_(this.f_96547_, "Ch\u1eeba m\u1ed9t \u00f4 tr\u1ed1ng tr\u01b0\u1edbc khi mua", n5, n6 + 25, -19506);
        } else if (this.page == 5) {
            for (n3 = 0; n3 < 5; ++n3) {
                guiGraphics.m_280509_(n5 - 108 + n3 * 44, n6 + 10, n5 - 68 + n3 * 44, n6 + 15, n3 < ((Voyage.View)object).milestone() ? -11636 : -11315336);
            }
            guiGraphics.m_280137_(this.f_96547_, "T\u1ef1 nh\u1eadn khi ho\u00e0n th\u00e0nh \u0111\u1ee7 5 nhi\u1ec7m v\u1ee5", n5, n6 + 24, -7215377);
            guiGraphics.m_280137_(this.f_96547_, "\u0110\u1ed5i qu\u00e0 v\u1eabn gi\u1eef ti\u1ebfn \u0111\u1ed9", n5, n6 + 39, -19506);
        } else if (!this.state.floor().isEmpty()) {
            guiGraphics.m_280137_(this.f_96547_, "Gi\u1ea3i \u1ea5n theo ch\u1ec9 d\u1eabn tr\u00ean HUD", n5, n6 + 75, -19506);
        }
        super.m_88315_(guiGraphics, n, n2, f);
    }

    void drawStory(GuiGraphics guiGraphics, int n, int n2, int n3) {
        String string;
        int n4;
        int n5;
        int n6;
        int n7;
        int n8 = n3 >> 2 & 0xF;
        int n9 = n3 >> 6 & 0xFF;
        int n10 = n3 >> 14;
        int n11 = n2 - 64;
        guiGraphics.m_280024_(n - 126, n11, n + 126, n2 - 12, -15591881, -8300917);
        for (n7 = 0; n7 < 39; ++n7) {
            n6 = n - 122 + (n7 * 31 + 17 * n8) % 244;
            n5 = n11 + 3 + (n7 * n7 * 3 + n8) % 32;
            guiGraphics.m_280509_(n6, n5, n6 + 1, n5 + 1, n7 % 3 == 0 ? -19506 : -7215377);
        }
        for (n7 = 0; n7 < 2; ++n7) {
            n6 = n7 == 0 ? 12 : 6;
            n5 = n + (n7 == 0 ? -57 : 72);
            int n12 = n11 + (n7 == 0 ? 19 : 25);
            for (int i = -n6; i <= n6; ++i) {
                n4 = (int)Math.sqrt(n6 * n6 - i * i);
                guiGraphics.m_280509_(n5 - n4, n12 + i, n5 + n4 + 1, n12 + i + 1, n7 == 0 ? -5956 : -5441793);
            }
        }
        for (n7 = 0; n7 < 63; ++n7) {
            n6 = n - 126 + n7 * 4;
            n5 = 5 + (int)(4.0 * Math.sin((double)n7 * 0.41 + (double)n8)) + n7 * 9 % 5;
            guiGraphics.m_280509_(n6, n2 - 12 - n5, n6 + 4, n2 - 12, -14672579);
            if (n7 % 4 != 2) continue;
            guiGraphics.m_280509_(n6 + 1, n2 - 12 - n5 + 1, n6 + 2, n2 - 12 - n5 + 2, -11636);
        }
        n7 = n + 31;
        guiGraphics.m_280509_(n7, n2 - 40, n7 + 8, n2 - 14, -15921887);
        guiGraphics.m_280509_(n7 - 2, n2 - 41, n7 + 10, n2 - 38, -11636);
        for (n6 = 0; n6 < 3; ++n6) {
            guiGraphics.m_280509_(n7 + 3, n2 - 36 + n6 * 7, n7 + 5, n2 - 34 + n6 * 7, -19506);
        }
        n6 = n8 < 8 && n10 >= Tale.NEED[n8] ? 1 : 0;
        String string2 = string = n8 >= 8 ? Tale.ending(n9) : "Ch\u01b0\u01a1ng " + (n8 + 1) + "  \u2022  " + Tale.NAME[n8];
        String string3 = n8 >= 8 ? "T\u00e0u r\u1eddi b\u1ebfn. Ngo\u00e0i kia, chuy\u1ebfn phi\u00eau l\u01b0u c\u1ee7a b\u1ea1n v\u1eabn ti\u1ebfp t\u1ee5c." : (n6 != 0 ? Tale.SCENE[n8] : "T\u00edch th\u00eam " + (Tale.NEED[n8] - n10) + " duy\u00ean t\u1eeb nhi\u1ec7m v\u1ee5, vi\u1ec7c h\u1ed9i ho\u1eb7c B\u1ebfn Sao \u0111\u1ec3 m\u1edf ch\u01b0\u01a1ng n\u00e0y.");
        guiGraphics.m_280137_(this.f_96547_, string, n, n2 - 8, -11636);
        String[] stringArray = Tale.lines(string3);
        for (n4 = 0; n4 < stringArray.length; ++n4) {
            guiGraphics.m_280137_(this.f_96547_, stringArray[n4], n, n2 + 6 + n4 * 11, -397075);
        }
        guiGraphics.m_280137_(this.f_96547_, n8 == 0 ? Tale.PROMPT[0] : Tale.answer(n8 - 1, n9), n, n2 + 47, -7215377);
    }

    static final class Tab
    extends Button {
        final int edge;
        int progress = -1;

        Tab(int n, int n2, String string, int n3, Button.OnPress onPress) {
            super(n, n2, 122, 19, (Component)Component.m_237113_((String)string), onPress, f_252438_);
            this.edge = n3;
        }

        protected void m_87963_(GuiGraphics guiGraphics, int n, int n2, float f) {
            int n3 = this.m_252754_();
            int n4 = this.m_252907_();
            boolean bl = this.m_198029_();
            guiGraphics.m_280509_(n3 + 1, n4, n3 + 121, n4 + 19, bl ? this.edge : -11972234);
            guiGraphics.m_280509_(n3, n4 + 1, n3 + 122, n4 + 18, bl ? this.edge : -11972234);
            guiGraphics.m_280024_(n3 + 1, n4 + 1, n3 + 121, n4 + 18, bl ? -11646866 : -14408638, -15656910);
            guiGraphics.m_280509_(n3 + 5, n4 + 8, n3 + 8, n4 + 11, this.edge);
            if (this.progress >= 0) {
                guiGraphics.m_280509_(n3 + 2, n4 + 16, n3 + 120, n4 + 18, -13089687);
                if (this.progress > 0) {
                    guiGraphics.m_280509_(n3 + 2, n4 + 16, n3 + 2 + this.progress, n4 + 18, this.progress == 118 ? -9240643 : this.edge);
                }
            }
            guiGraphics.m_280653_(Minecraft.m_91087_().f_91062_, this.m_6035_(), n3 + 62, n4 + 6, bl ? this.edge : -331027);
        }
    }
}


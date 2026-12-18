/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 */
package vn.isekai;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import vn.isekai.Bulletin;
import vn.isekai.Journey;
import vn.isekai.Letters;

final class Agenda {
    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    static final String[] PERIOD = new String[]{"H\u00f4m nay", "Tu\u1ea7n n\u00e0y", "Th\u00e1ng n\u00e0y"};
    static final int FISH = 0;
    static final int ORDER = 1;
    static final int CROP = 2;
    static final int BREED = 3;
    static final int TRADE = 4;
    static final int COAL = 5;
    static final int IRON = 6;
    static final int LOG = 7;
    static final int ORE = 8;
    static final int SMELT = 9;
    static final int FOOD = 10;
    static final int BAKE = 11;
    static final int CRAFT = 12;
    static final int LIGHT = 13;
    static final int PLANK = 14;
    static final int MON = 15;
    static final int UNDEAD = 16;
    static final int SKEL = 17;
    static final int SPIDER = 18;
    static final int THREAT = 19;
    static final int FLOOR = 20;
    static final int BOSS = 21;
    static final int GROUP = 22;
    static final int RED = 23;
    static final int SKILL = 24;
    static final int BLESS = 25;
    static final int BIOME = 26;
    static final int DEEP = 27;
    static final int SUMMIT = 28;
    static final int SEA = 29;
    static final int WHEAT = 30;
    static final int CARROT = 31;
    static final int COD = 32;
    static final int GOLD = 33;
    static final int REDSTONE = 34;
    static final int STONE = 35;
    static final int STAIRS = 36;
    static final int COOK = 37;
    static final int STICK = 38;
    static final int NIGHT = 39;
    static final int RANGED = 40;
    static final int MELEE = 41;
    static final int SEAL = 42;
    static final int SPEED = 43;
    static final int TOWER = 44;
    static final int NETHER = 45;
    static final int SPRING = 46;
    static final int INN = 47;
    static final int POTATO = 48;
    static final int BEET = 49;
    static final int SALMON = 50;
    static final int DAYFISH = 51;
    static final int COPPER = 52;
    static final int LAPIS = 53;
    static final int SAND = 54;
    static final int CLAY = 55;
    static final int FENCE = 56;
    static final int CHEST = 57;
    static final int GLASS = 58;
    static final int BAKED = 59;
    static final int DROWN = 60;
    static final int LONG = 61;
    static final int DAY = 62;
    static final int CAVE = 63;
    static final int MARK = 64;
    static final int ELITE = 65;
    static final int BREAK = 66;
    static final int CAST = 67;
    static final int DAWN = 68;
    static final int FLOWER = 69;
    static final int RIVER = 70;
    static final int BEACH = 71;
    static final String[] NAME = new String[]{"C\u00e2u \u0111\u01b0\u1ee3c c\u00e1", "Giao \u0111\u01a1n M\u00e2y \u0110\u00e0o", "G\u1eb7t c\u00e2y ch\u00edn", "Cho v\u1eadt nu\u00f4i sinh con", "Giao d\u1ecbch d\u00e2n l\u00e0ng", "\u0110\u00e0o qu\u1eb7ng than", "\u0110\u00e0o qu\u1eb7ng s\u1eaft", "\u0110\u1ed1n th\u00e2n c\u00e2y", "\u0110\u00e0o qu\u1eb7ng b\u1ea5t k\u1ef3", "L\u1ea5y s\u1ea3n ph\u1ea9m t\u1eeb l\u00f2", "\u0102n th\u1ee9c \u0103n", "Ch\u1ebf t\u1ea1o b\u00e1nh m\u00ec", "L\u01b0\u1ee3t ch\u1ebf t\u1ea1o", "Ch\u1ebf t\u1ea1o \u0111u\u1ed1c", "Ch\u1ebf t\u1ea1o v\u00e1n g\u1ed7", "H\u1ea1 qu\u00e1i th\u00f9 \u0111\u1ecbch", "H\u1ea1 zombie ho\u1eb7c husk", "H\u1ea1 b\u1ed9 x\u01b0\u01a1ng ho\u1eb7c stray", "H\u1ea1 nh\u1ec7n", "H\u1ea1 creeper", "V\u01b0\u1ee3t t\u1ea7ng m\u1edbi", "Th\u1eafng t\u1ea7ng boss k\u1ec3 c\u1ea3 luy\u1ec7n", "V\u01b0\u1ee3t t\u1ea7ng c\u00f9ng \u0111\u1ed9i", "Qua c\u1ed5ng \u0111\u1ecf m\u1edbi", "D\u00f9ng k\u1ef9 n\u0103ng ngh\u1ec1", "D\u00f9ng ch\u00fac ph\u00fac", "Kh\u00e1m ph\u00e1 qu\u1ea7n x\u00e3 kh\u00e1c nhau", "\u0110\u1ebfn d\u01b0\u1edbi Y \u221220", "\u0110\u1ee9ng ngo\u00e0i tr\u1eddi t\u1eeb Y 150", "L\u1eb7n d\u01b0\u1edbi bi\u1ec3n", "Thu ho\u1ea1ch l\u00faa m\u00ec ch\u00edn", "Thu ho\u1ea1ch c\u00e0 r\u1ed1t ch\u00edn", "C\u00e2u c\u00e1 tuy\u1ebft ho\u1eb7c c\u00e1 h\u1ed3i", "\u0110\u00e0o qu\u1eb7ng v\u00e0ng", "\u0110\u00e0o qu\u1eb7ng \u0111\u00e1 \u0111\u1ecf", "\u0110\u00e0o \u0111\u00e1 ho\u1eb7c \u0111\u00e1 s\u00e2u", "Ch\u1ebf t\u1ea1o b\u1eadc thang", "L\u1ea5y m\u00f3n \u0103n t\u1eeb l\u00f2", "Ch\u1ebf t\u1ea1o g\u1eady", "S\u0103n qu\u00e1i ban \u0111\u00eam ngo\u00e0i th\u00e1p", "H\u1ea1 qu\u00e1i b\u1eb1ng \u0111\u1ea1n bay", "H\u1ea1 qu\u00e1i tr\u1ef1c ti\u1ebfp", "Gi\u1ea3i \u1ea5n r\u1ed3i th\u1eafng boss m\u1edbi", "T\u1ea7ng m\u1edbi trong 90 gi\u00e2y", "H\u1ea1 qu\u00e1i trong th\u00e1p", "T\u1edbi Nether", "Gh\u00e9 su\u1ed1i \u1ea5m M\u00e2y \u0110\u00e0o", "Gh\u00e9 qu\u00e1n tr\u1ecd Yui", "Thu ho\u1ea1ch khoai t\u00e2y ch\u00edn", "Thu ho\u1ea1ch c\u1ee7 d\u1ec1n ch\u00edn", "C\u00e2u \u0111\u01b0\u1ee3c c\u00e1 h\u1ed3i", "C\u00e2u c\u00e1 ban ng\u00e0y \u1edf Overworld", "\u0110\u00e0o qu\u1eb7ng \u0111\u1ed3ng", "\u0110\u00e0o qu\u1eb7ng l\u01b0u ly", "\u0110\u00e0o c\u00e1t th\u01b0\u1eddng ho\u1eb7c \u0111\u1ecf", "\u0110\u00e0o kh\u1ed1i \u0111\u1ea5t s\u00e9t", "L\u00e0m h\u00e0ng r\u00e0o", "Ch\u1ebf t\u1ea1o r\u01b0\u01a1ng th\u01b0\u1eddng", "L\u1ea5y k\u00ednh trong t\u1eeb l\u00f2", "L\u1ea5y khoai n\u01b0\u1edbng t\u1eeb l\u00f2", "H\u1ea1 th\u00e2y ma \u0111u\u1ed1i n\u01b0\u1edbc", "H\u1ea1 b\u1eb1ng \u0111\u1ea1n t\u1eeb 8 \u00f4 tr\u1edf l\u00ean", "S\u0103n ban ng\u00e0y \u1edf Overworld", "H\u1ea1 qu\u00e1i d\u01b0\u1edbi Y 0 \u1edf Overworld", "L\u1ea5y d\u1ea5u Tinh \u0111\u1ed3 t\u1ea7ng m\u1edbi", "Th\u1eafng t\u1ea7ng c\u00f3 tinh anh", "Ph\u00e1 th\u1ebf r\u1ed3i th\u1eafng t\u1ea7ng m\u1edbi", "D\u00f9ng k\u1ef9 n\u0103ng ngh\u1ec1 khi th\u00e1p v\u00e0o tr\u1eadn", "Ng\u1eafm b\u00ecnh minh ngo\u00e0i tr\u1eddi", "\u0110\u1ebfn \u0111\u1ed3ng c\u1ecf, r\u1eebng hoa ho\u1eb7c anh \u0111\u00e0o", "\u0110\u1ebfn qu\u1ea7n x\u00e3 s\u00f4ng", "\u0110\u1ebfn qu\u1ea7n x\u00e3 b\u00e3i bi\u1ec3n"};
    static final String[] SHORT = new String[]{"C\u00e2u c\u00e1", "Giao \u0111\u01a1n", "C\u00e2y ch\u00edn", "Nh\u00e2n gi\u1ed1ng", "Mua b\u00e1n", "Qu\u1eb7ng than", "Qu\u1eb7ng s\u1eaft", "\u0110\u1ed1n c\u00e2y", "\u0110\u00e0o qu\u1eb7ng", "L\u1ea5y \u0111\u1ed3 l\u00f2", "\u0102n m\u00f3n", "B\u00e1nh m\u00ec", "Ch\u1ebf t\u1ea1o", "\u0110u\u1ed1c", "V\u00e1n g\u1ed7", "S\u0103n qu\u00e1i", "Zombie", "B\u1ed9 x\u01b0\u01a1ng", "Nh\u1ec7n", "Creeper", "T\u1ea7ng m\u1edbi", "Th\u1eafng boss", "C\u00f9ng \u0111\u1ed9i", "C\u1ed5ng \u0111\u1ecf", "K\u1ef9 n\u0103ng", "Ch\u00fac ph\u00fac", "Qu\u1ea7n x\u00e3", "D\u01b0\u1edbi \u221220", "\u0110\u1ec9nh 150", "L\u1eb7n bi\u1ec3n", "G\u1eb7t l\u00faa", "C\u00e0 r\u1ed1t", "Tuy\u1ebft/h\u1ed3i", "Qu\u1eb7ng v\u00e0ng", "\u0110\u00e1 \u0111\u1ecf", "\u0110\u00e0o \u0111\u00e1", "B\u1eadc thang", "M\u00f3n t\u1eeb l\u00f2", "G\u1eady", "S\u0103n \u0111\u00eam", "B\u1eafn h\u1ea1", "C\u1eadn chi\u1ebfn", "Gi\u1ea3i \u1ea5n", "T\u1ed1c h\u00e0nh", "Qu\u00e1i th\u00e1p", "Nether", "Su\u1ed1i \u1ea5m", "Qu\u00e1n Yui", "Khoai t\u00e2y", "C\u1ee7 d\u1ec1n", "C\u00e1 h\u1ed3i", "C\u00e2u ban ng\u00e0y", "Qu\u1eb7ng \u0111\u1ed3ng", "L\u01b0u ly", "\u0110\u00e0o c\u00e1t", "\u0110\u1ea5t s\u00e9t", "H\u00e0ng r\u00e0o", "R\u01b0\u01a1ng", "Nung k\u00ednh", "Khoai n\u01b0\u1edbng", "Drowned", "B\u1eafn xa", "S\u0103n ng\u00e0y", "Hang s\u00e2u", "D\u1ea5u th\u00e1p", "Tinh anh", "Ph\u00e1 th\u1ebf", "Chi\u00eau th\u00e1p", "B\u00ecnh minh", "R\u1eebng hoa", "D\u00f2ng s\u00f4ng", "B\u00e3i bi\u1ec3n"};
    static final int[] BASE = new int[]{3, 1, 8, 1, 2, 5, 4, 12, 9, 6, 3, 3, 6, 12, 24, 6, 3, 2, 2, 1, 2, 1, 1, 1, 3, 2, 3, 1, 1, 1, 5, 5, 2, 2, 3, 32, 8, 3, 12, 3, 2, 4, 1, 1, 8, 1, 1, 1, 5, 4, 1, 2, 5, 2, 16, 4, 6, 2, 6, 3, 1, 2, 3, 2, 1, 1, 1, 2, 1, 1, 1, 1};
    static final int[] MILE = new int[]{60, 150, 240, 360, 500};
    final CompoundTag root;
    final Page[] page = new Page[3];
    final Journey j;

    static int[] dates(LocalDate localDate) {
        int n = Math.toIntExact(localDate.toEpochDay());
        return new int[]{n, n - localDate.getDayOfWeek().getValue() + 1, localDate.getYear() * 12 + localDate.getMonthValue() - 1};
    }

    static int need(int n, int n2) {
        if (n2 >= 27 && n2 <= 29 || n2 >= 45 && n2 <= 47 || n2 >= 68) {
            return 1;
        }
        if (n2 == 42 || n2 == 23 || n2 == 66) {
            return 1 + n;
        }
        if (n2 == 26) {
            return (new int[]{3, 6, 10})[n];
        }
        return BASE[n2] * (new int[]{1, 4, 12})[n];
    }

    static int id(int n, int n2, int n3) {
        int n4 = n3 % 6;
        int n5 = n == 1 ? Math.floorDiv(n2, 7) : n2;
        int n6 = Math.floorDiv(n5, 8);
        int n7 = Math.floorMod(n5 * (1 + 2 * (n4 % 4)) + n4 * n4 + 2 * n + 3 * (n3 / 6) + 2 * n6 * (n4 + 1), 8);
        return n7 < 5 ? n4 * 5 + n7 : 30 + n4 * 3 + n7 - 5;
    }

    static int type(int n, int n2) {
        return n2 < 5 ? 5 * n + n2 : (n2 < 8 ? 30 + 3 * n + n2 - 5 : 48 + 4 * n + n2 - 8);
    }

    static int group(int n) {
        return n < 30 ? n / 5 : (n < 48 ? (n - 30) / 3 : (n - 48) / 4);
    }

    static boolean allowed(int n, int n2, int n3) {
        if ((n == 42 || n == 66) && n2 < 19 || n == 23 && n2 < 14 || n == 65 && n2 < 5 || n == 21 && n2 < 4) {
            return false;
        }
        return n3 != 0 || n != 22 && n != 23 && n != 45 && n != 28 && n != 29 && n != 60 && n != 71 && n != 69 && n != 53;
    }

    void clearPin() {
        this.root.m_128473_("pinned");
    }

    boolean pin(int n) {
        if (n < 0 || n > 50) {
            return false;
        }
        if (n < 48) {
            int n2;
            int n3 = Bulletin.period(n);
            Page page = this.page[n3];
            if (page.progress(n2 = page.at(n - Bulletin.base(n3))) >= Agenda.need(n3, n2)) {
                return false;
            }
            this.root.m_128405_("pinDate", page.date);
            this.root.m_128405_("pinType", n2);
        }
        this.root.m_128405_("pinned", n + 1);
        return true;
    }

    Bulletin view() {
        int n = this.root.m_128451_("pinned") - 1;
        int n2 = 0;
        int n3 = 0;
        int n4 = 1;
        if (n > 50 || n < 0) {
            n = -1;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>(48);
        for (Page page : this.page) {
            for (int i = 0; i < page.count; ++i) {
                int n5 = page.at(i);
                int n6 = Math.min(Agenda.need(page.p, n5), Math.max(0, page.progress(n5)));
                if (arrayList.size() == n) {
                    if (this.root.m_128451_("pinDate") != page.date || this.root.m_128451_("pinType") != n5 || n6 >= Agenda.need(page.p, n5)) {
                        n = -1;
                        this.clearPin();
                    } else {
                        n2 = n5;
                        n3 = n6;
                        n4 = Agenda.need(page.p, n5);
                    }
                }
                arrayList.add(n5 | n6 << 7);
            }
        }
        if (n >= 48) {
            Letters.Task task = Letters.task(this.root, n - 48);
            n2 = task.type();
            n3 = task.value();
            n4 = task.goal();
        }
        return new Bulletin(arrayList, n, n2, n3, n4, this.page[1].activity(), this.page[0].left(), this.page[1].left(), this.page[2].left());
    }

    Agenda(CompoundTag compoundTag, LocalDate localDate) {
        this.root = compoundTag;
        this.j = new Journey(compoundTag);
        int[] nArray = Agenda.dates(localDate);
        for (int i = 0; i < 3; ++i) {
            this.page[i] = new Page(compoundTag, i, nArray[i]);
        }
    }

    void recover(Notice notice) {
        for (Page page : this.page) {
            if (page.n.m_128451_("carry") != 1) continue;
            page.n.m_128473_("carry");
            if (page.done() >= 6 * (page.p + 1)) {
                this.second(page, notice);
            }
            if (page.p != 1) continue;
            for (int i = 3; i < MILE.length; ++i) {
                if (page.activity() < MILE[i]) continue;
                this.weekly(i, notice);
            }
        }
    }

    void second(Page page, Notice notice) {
        int n = page.p == 0 ? 1 : (page.p == 1 ? 4 : 10);
        this.j.add("starlight", 15 * n);
        this.j.add("coin", 30 * n);
        notice.win(PERIOD[page.p] + " \u2022 M\u1ed1c " + 6 * (page.p + 1) + " \u2022 +" + 15 * n + " \u00e1nh sao, +" + 30 * n + " xu", n * 120);
    }

    void weekly(int n, Notice notice) {
        int n2 = n + 1;
        this.j.add("seeds", n2 * 2);
        this.j.add("starlight", n2 * 45);
        this.j.add("pearls", n2 * 2);
        notice.win("N\u0103ng \u0111\u1ed9ng " + MILE[n] + " \u2022 +" + n2 * 2 + " H\u1ea1t sao, +" + n2 * 2 + " ng\u1ecdc, +" + n2 * 45 + " \u00e1nh sao", n2 * 400);
    }

    void hit(int n, int n2, String string, Notice notice) {
        if (n < 0 || n >= NAME.length || n2 <= 0) {
            return;
        }
        this.recover(notice);
        Letters.hit(this, n, n2, notice);
        for (Page page : this.page) {
            if (!page.hit(n, n2, string)) continue;
            int n3 = page.p;
            int n4 = n3 == 0 ? 1 : (n3 == 1 ? 4 : 10);
            this.j.add("coin", n4 * 18);
            this.j.add("starlight", n4 * 7);
            this.j.add("guildDone", 1);
            notice.win(PERIOD[n3] + " \u2022 " + NAME[n] + "  +" + n4 * 18 + " xu  +" + n4 * 7 + " \u00e1nh sao", n4 * 100);
            if (page.done() == 4 * (n3 + 1)) {
                this.j.add("pearls", 2 * n4);
                this.j.add("seeds", n4);
                notice.win("M\u1ed1c " + page.done() + "/" + page.count + " \u2022 +" + 2 * n4 + " Ng\u1ecdc bi\u1ec3n v\u00e0 " + n4 + " H\u1ea1t sao", n4 * 200);
            }
            if (page.done() == 6 * (n3 + 1)) {
                this.second(page, notice);
            }
            if (n3 == 2) continue;
            Page page2 = this.page[1];
            int n5 = page2.activity();
            int n6 = n5 + (n3 == 0 ? 10 : 20);
            page2.n.m_128405_("active", n6);
            for (int i = 0; i < MILE.length; ++i) {
                if (n5 >= MILE[i] || n6 < MILE[i]) continue;
                this.weekly(i, notice);
            }
        }
    }

    static final class Page {
        final CompoundTag n;
        final int p;
        final int date;
        final int count;
        final int depth;

        Page(CompoundTag compoundTag, int n, int n2) {
            boolean bl;
            this.p = n;
            this.count = 8 * (this.p + 1);
            String string = "agenda" + this.p;
            CompoundTag compoundTag2 = compoundTag.m_128469_(string);
            boolean bl2 = bl = compoundTag2.m_128441_("date") && compoundTag2.m_128451_("date") >= n2;
            if (!bl) {
                compoundTag2 = new CompoundTag();
                compoundTag2.m_128405_("date", n2);
                compoundTag.m_128365_(string, (Tag)compoundTag2);
            }
            this.n = compoundTag2;
            this.date = this.n.m_128451_("date");
            this.depth = compoundTag.m_128451_("floor");
            if (!this.n.m_128441_("edition")) {
                int n3;
                int n4 = bl ? 6 * (this.p + 1) : 0;
                for (n3 = 0; n3 < n4; ++n3) {
                    this.store(n3, Agenda.id(this.p, this.date, n3));
                }
                n3 = this.p == 1 ? Math.floorDiv(this.date, 7) : this.date;
                for (int i = n4; i < this.count; ++i) {
                    int n5 = i % 8 < 6 ? i % 8 : Math.floorMod(n3 * 2 + i / 8 * 2 + i % 8 - 6, 6);
                    int n6 = this.pick(n5, n3 * 31 + n5 * 7 + this.p * 3 + i / 8 * 5 + (i % 8 >= 6 ? 3 : 0));
                    if (n6 < 0) {
                        throw new IllegalStateException("No task");
                    }
                    this.store(i, n6);
                }
                if (bl) {
                    this.n.m_128405_("carry", 1);
                }
                this.n.m_128405_("edition", 32);
            }
        }

        void store(int n, int n2) {
            this.n.m_128405_("s" + n, n2);
            this.n.m_128405_("idx" + n2, n + 1);
        }

        int pick(int n, int n2) {
            for (int i = 0; i < 12; ++i) {
                int n3 = Agenda.type(n, Math.floorMod(n2 + i * 5, 12));
                if (this.has(n3) || !Agenda.allowed(n3, this.depth, this.p)) continue;
                return n3;
            }
            return -1;
        }

        int done() {
            return this.n.m_128451_("done");
        }

        int activity() {
            return this.n.m_128451_("active");
        }

        int progress(int n) {
            return this.n.m_128451_("p" + n);
        }

        int at(int n) {
            return this.n.m_128451_("s" + n);
        }

        boolean has(int n) {
            return this.n.m_128451_("idx" + n) > 0;
        }

        int swaps() {
            return this.n.m_128451_("swaps");
        }

        int left() {
            return 2 * (this.p + 1) - this.swaps();
        }

        int offer(int n, int n2) {
            if (n < 0 || n >= this.count || n2 < 0 || n2 >= 3 || this.left() <= 0 || this.progress(this.at(n)) != 0) {
                return -1;
            }
            int n3 = this.date + n * 7 + n2 * 5 + this.swaps() * 3;
            int n4 = (new int[]{0, 2, 3, 4, 1, 5})[2 * n2 + (n3 & 1)];
            int n5 = this.pick(n4, n3);
            return n5 < 0 ? this.pick((new int[]{2, 0, 4, 3, 5, 1})[2 * n2 + (n3 & 1)], n3 + 1) : n5;
        }

        boolean swap(int n, int n2, int n3) {
            if (n3 < 0 || n3 >= NAME.length || this.offer(n, n2) != n3) {
                return false;
            }
            this.n.m_128473_("idx" + this.at(n));
            this.store(n, n3);
            this.n.m_128405_("swaps", this.swaps() + 1);
            return true;
        }

        boolean hit(int n, int n2, String string) {
            int n3;
            if (n2 <= 0 || !this.has(n)) {
                return false;
            }
            int n4 = Agenda.need(this.p, n);
            int n5 = this.progress(n);
            if (n5 >= n4) {
                return false;
            }
            if (n == 26) {
                if (string == null || string.isBlank()) {
                    return false;
                }
                for (n3 = 0; n3 < n5; ++n3) {
                    if (!this.n.m_128461_("bio" + n3).equals(string)) continue;
                    return false;
                }
                this.n.m_128359_("bio" + n5, string);
                n2 = 1;
            }
            n3 = n5 + Math.min(n4 - n5, n2);
            this.n.m_128405_("p" + n, n3);
            if (n3 < n4) {
                return false;
            }
            this.n.m_128405_("done", this.done() + 1);
            return true;
        }
    }

    static interface Notice {
        public void win(String var1, int var2);
    }
}


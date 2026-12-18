/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.client.event.InputEvent$Key
 */
package vn.isekai;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import vn.isekai.Festival;
import vn.isekai.HudBundle;
import vn.isekai.HudLink;
import vn.isekai.SkyIcons;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;

final class SmartLog {
    static final int CAP = 96;
    static final ArrayDeque<Entry> entries = new ArrayDeque();
    static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern STYLE = Pattern.compile("\u00a7[0-9a-fk-orx]", 2);
    private static final Pattern SPACE = Pattern.compile("\\s+");
    private static final Pattern PAY = Pattern.compile("\\+([0-9]{1,9})\\s+(xu|EXP|\u00e1nh sao|Ng\u1ecdc bi\u1ec3n|ng\u1ecdc|H\u1ea1t sao)(?=\\s|,|\\.|$)");
    private static final Pattern LETTER = Pattern.compile("^\u2726 (Yui|Sora|Ren) \u2022 B\u01b0\u1edbc ([123])/3 \u2022 (.+?) \u00d7(\\d+)(?: \\+\\d+ EXP)?$");
    private static final Pattern PRIZE = Pattern.compile("^(?:\\+\\d+ xu \u2022 \\+\\d+ (?:EXP c\u01a1 b\u1ea3n \u2022 \\+\\d+ )?\u00e1nh sao|\\+\\d+ \u00e1nh sao \u2022 \\+\\d+ Ng\u1ecdc bi\u1ec3n)(?: \u2022 .*)?$");
    private static final Pattern START = Pattern.compile("^(?:Solo \u2022 T\u1ea7ng .{1,42} b\u1eaft \u0111\u1ea7u sau 4 gi\u00e2y\\.|\u0110\u1ee7 [2-5] ng\u01b0\u1eddi \u2022 T\u1ea7ng .{1,42} b\u1eaft \u0111\u1ea7u trong 8 gi\u00e2y\\.|\u0110\u1ed9i \\d+ \u2022 T\u1ea7ng .{1,36} \u2022 [1-5]/5)$");
    private static final Pattern BOARD = Pattern.compile("^\u2726 (?:H\u00f4m nay|Tu\u1ea7n n\u00e0y|Th\u00e1ng n\u00e0y|M\u1ed1c |N\u0103ng \u0111\u1ed9ng |Yui |Sora |Ren ).*\\+\\d+ EXP$");
    private static final Pattern STARS = Pattern.compile("^\u2726 (?:D\u1ea5u sao|H\u1ebft ch\u1eb7ng|Tr\u1ecdn v\u1eb9n) [0-5]/5 \\+\\d+ \u00e1nh sao.*");
    private static final Pattern RETURN = Pattern.compile("^\\[S\u1ed5 h\u1ed9i\\] \\[\u1ee6y th\u00e1c\\] \\[Solo t\u1ea7ng ([^\\[\\]]{1,30})\\]$");
    static final String READY = "[S\u1eb5n s\u00e0ng] [K\u1ef9 n\u0103ng] [R\u00fat lui]";
    static final String CLAIM = "[Nh\u1eadn th\u01b0\u1edfng \u1ee7y th\u00e1c]";
    static final String STAR = "[\u00d4 Tinh \u0111\u1ed3 m\u1edbi \u2022 Alt + V]";
    static final String NEXT = "[Ch\u01b0\u01a1ng ti\u1ebfp]";
    static final String SAFE = "C\u1ea7n \u0111\u1ee9ng tr\u00ean kh\u1ed1i \u0111\u1eb7c c\u00f3 hai \u00f4 tr\u1ed1ng, ngh\u1ec9 10 gi\u00e2y sau giao tranh.";
    static final long[] sums = new long[5];
    static final long[] totals = new long[5];
    static int revision;
    static int wins;
    static int firsts;
    static int practice;
    static int deaths;
    static int best;
    static long lastPay;
    static long startPay;
    static long alertUntil;
    static long noteUntil;
    static long nextUntil;
    static long joinedUntil;
    static String note;
    static String description;
    static String award;
    static String nextFloor;

    SmartLog() {
    }

    static void clear() {
        entries.clear();
        ++revision;
        best = 0;
        deaths = 0;
        practice = 0;
        firsts = 0;
        wins = 0;
        Arrays.fill(totals, 0L);
        Arrays.fill(sums, 0L);
        joinedUntil = 0L;
        nextUntil = 0L;
        noteUntil = 0L;
        alertUntil = 0L;
        startPay = 0L;
        lastPay = 0L;
        nextFloor = "";
        award = "";
        description = "";
        note = "";
        SmartDesk.reset();
    }

    static long now() {
        return System.nanoTime() / 1000000L;
    }

    static String plain(String string) {
        return SPACE.matcher(STYLE.matcher(string).replaceAll("")).replaceAll(" ").trim();
    }

    static void onData(HudBundle hudBundle) {
        long l = SmartLog.now();
        for (List<String> list : hudBundle.lines()) {
            Object object;
            if (list.isEmpty()) {
                SmartDesk.keep = true;
                continue;
            }
            if (list.size() == 3) {
                object = list.get(0);
                if (((String)object).equals("down")) {
                    ++deaths;
                    SmartLog.add(Kind.RESULT, "\u0110\u00e3 g\u1ee5c trong th\u00e1p", null, l);
                    SmartLog.note("\u0110\u00e3 g\u1ee5c trong th\u00e1p", SmartDesk.keep ? "Gi\u1eef \u0111\u1ed3 \u0111\u00e3 b\u1eadt  \u00b7  Alt+I xem k\u1ebft qu\u1ea3" : "Alt+I  \u00b7  Xem k\u1ebft qu\u1ea3", l);
                    continue;
                }
                int n = Integer.parseInt(list.get(2));
                ++wins;
                if (((String)object).equals("practice")) {
                    ++practice;
                }
                if (((String)object).equals("new")) {
                    ++firsts;
                    if (n > 0 && (best == 0 || n < best)) {
                        best = n;
                    }
                }
                String string = ((String)object).equals("new") ? "V\u01b0\u1ee3t t\u1ea7ng m\u1edbi" : (((String)object).equals("practice") ? "Luy\u1ec7n boss" : "V\u01b0\u1ee3t l\u1ea1i");
                SmartLog.add(Kind.RESULT, string + "  \u00b7  T\u1ea7ng " + list.get(1) + "  \u00b7  " + SmartPanel.time(n), null, l);
                continue;
            }
            if (list.size() == 1) {
                SmartLog.receive(list.get(0), List.of(), hudBundle.request(), l);
                continue;
            }
            object = new ArrayList();
            StringJoiner stringJoiner = new StringJoiner(" ");
            int n = 0;
            while (n + 1 < list.size()) {
                String string = list.get(n + 1);
                String string2 = SmartLog.plain(list.get(n));
                if (SmartDesk.valid(string) && !string2.isBlank() && string2.length() <= 145) {
                    ((ArrayList)object).add(new SmartDesk.Row(string2, string, SkyIcons.id(string)));
                    stringJoiner.add("[" + string2 + "]");
                }
                n += 2;
            }
            if (((ArrayList)object).isEmpty()) continue;
            SmartLog.receive(stringJoiner.toString(), List.copyOf(object), hudBundle.request(), l);
        }
    }

    static void receive(String string, List<SmartDesk.Row> list, String string2, long l) {
        List<SmartDesk.Row> list2;
        if (string.isBlank()) {
            return;
        }
        if (string.contains("/hoi")) {
            string = string.replace("G\u00f5 /hoi sao \u0111\u1ec3 c\u1ed9ng \u0111i\u1ec3m, /hoi hd \u0111\u1ec3 ch\u1ecdn nhi\u1ec7m v\u1ee5.", "V\u00e0o S\u1ed5 d\u1ecb gi\u1edbi \u0111\u1ec3 ch\u1ecdn Tinh T\u00fa ho\u1eb7c Nhi\u1ec7m v\u1ee5.").replace("/hoi ve \u0111\u1ec3 r\u00fat.", "Alt+V \u0111\u1ec3 r\u00fat kh\u1ecfi th\u00e1p.").replace("ch\u1ecdn /hoi qua", "ch\u1ecdn Nh\u1eadn \u0111\u1ed3 th\u00e1p").replace("M\u1edf /hoi \u0111\u1ec3 \u0111\u1ed5i ngh\u1ec1", "M\u1edf S\u1ed5 h\u1ed9i \u0111\u1ec3 \u0111\u1ed5i ngh\u1ec1");
        }
        List<SmartDesk.Row> list3 = list2 = list.isEmpty() ? null : list;
        if (string2.equals("trangbi") || string2.equals("vongthuong")) {
            SmartDesk.receive(SmartLog.plain(string), list, l, true, string2);
            return;
        }
        if (list.isEmpty() && SmartLog.plain(string).startsWith("\u2726 Trang b\u1ecb \u00b7 ")) {
            String string3 = SmartLog.plain(string).substring("\u2726 Trang b\u1ecb \u00b7 ".length());
            SmartLog.add(Kind.REWARD, string3, null, l);
            SmartDesk.receive(string3, list, l, true, string2);
            if (string2.isEmpty()) {
                SmartLog.note("Nh\u1eadn trang b\u1ecb th\u00e1p", string3, l);
            }
            return;
        }
        boolean bl = SmartLog.accept(string, list2, l);
        String string4 = SmartLog.plain(string);
        if (!bl) {
            SmartLog.add(list2 == null ? Kind.STORY : Kind.ACTION, string4, list2, l);
        }
        SmartDesk.receive(string4, list, l, bl, string2);
    }

    static void keys(InputEvent.Key key) {
        if (key.getAction() != 1 || key.getKey() != 73 || (key.getModifiers() & 4) == 0) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && minecraft.f_91080_ == null && HudLink.current != null) {
            SmartDesk.show(1);
        }
    }

    static void add(Kind kind, String string, List<SmartDesk.Row> list, long l) {
        Entry entry = entries.peekFirst();
        if (entry != null && kind != Kind.REWARD && kind != Kind.RESULT && string.equals(entry.text) && Objects.equals(list, entry.button) && l - entry.at < 900L) {
            return;
        }
        if (entries.size() >= 96) {
            entries.removeLast();
        }
        ++revision;
        entries.addFirst(new Entry(LocalTime.now().format(CLOCK), kind, string, list, l));
    }

    static void note(String string, String string2, long l) {
        note = string;
        description = string2;
        noteUntil = l + 6200L;
    }

    static void pay(String string, long l) {
        int n;
        Matcher matcher = PAY.matcher(string);
        if (!matcher.find()) {
            return;
        }
        if (award.isEmpty() || l - lastPay > 2400L || l - startPay > 6500L || l < lastPay) {
            startPay = l;
            Arrays.fill(sums, 0L);
        }
        do {
            String string2 = matcher.group(2);
            n = -1;
            switch (string2.hashCode()) {
                case 3837: {
                    if (!string2.equals("xu")) break;
                    n = 0;
                    break;
                }
                case 1071185052: {
                    if (!string2.equals("\u00e1nh sao")) break;
                    n = 1;
                    break;
                }
                case 69117: {
                    if (!string2.equals("EXP")) break;
                    n = 2;
                    break;
                }
                case 726824572: {
                    if (!string2.equals("H\u1ea1t sao")) break;
                    n = 3;
                }
            }
            int n2 = switch (n) {
                case 0 -> 0;
                case 1 -> 1;
                case 2 -> 2;
                case 3 -> 3;
                default -> 4;
            };
            long l2 = Long.parseLong(matcher.group(1));
            int n3 = n2;
            sums[n3] = sums[n3] + l2;
            int n4 = n2;
            totals[n4] = totals[n4] + l2;
        } while (matcher.find());
        lastPay = l;
        StringJoiner stringJoiner = new StringJoiner("  \u00b7  ");
        String[] stringArray = new String[]{"xu", "\u00e1nh sao", "EXP", "h\u1ea1t", "ng\u1ecdc"};
        for (n = 0; n < 5; ++n) {
            if (sums[n] <= 0L) continue;
            stringJoiner.add("+" + sums[n] + " " + stringArray[n]);
        }
        award = stringJoiner.toString();
    }

    static boolean accept(String string, List<SmartDesk.Row> list, long l) {
        String string2 = SmartLog.plain(string);
        if (string2.isEmpty()) {
            return false;
        }
        Matcher matcher = RETURN.matcher(string2);
        if (string2.startsWith("[")) {
            if (matcher.matches()) {
                nextFloor = matcher.group(1);
                nextUntil = l + 13500L;
                joinedUntil = 0L;
            } else if (string2.equals(READY)) {
                if (joinedUntil == 0L || l > joinedUntil) {
                    return false;
                }
                joinedUntil = 0L;
            } else if (string2.equals(STAR)) {
                SmartLog.note("\u00d4 Tinh \u0111\u1ed3 m\u1edbi", "Alt+V  \u00b7  Ch\u1ecdn Tinh \u0111\u1ed3", l);
            } else if (string2.equals(CLAIM)) {
                SmartLog.note("C\u00f3 th\u01b0\u1edfng \u1ee7y th\u00e1c", "Alt+V  \u00b7  Nh\u1eadn qu\u00e0 \u1ee7y th\u00e1c", l);
            } else if (!string2.equals(NEXT)) {
                return false;
            }
            SmartLog.add(Kind.ACTION, string2, list, l);
            return true;
        }
        if (string2.equals(SAFE)) {
            alertUntil = l + 8500L;
            SmartLog.add(Kind.WARNING, string2, null, l);
            return true;
        }
        if (START.matcher(string2).matches()) {
            joinedUntil = l + 3500L;
            noteUntil = 0L;
            alertUntil = 0L;
            nextUntil = 0L;
            SmartLog.add(Kind.TOWER, string2, null, l);
            return true;
        }
        if (string2.startsWith("\u2726 D\u1ea5u ") && string2.endsWith("\u2022 Th\u01b0\u1edfng th\u00eam, c\u00f3 th\u1ec3 b\u1ecf qua")) {
            SmartLog.add(Kind.TOWER, string2, null, l);
            return true;
        }
        if (string2.startsWith("\u273f ") && Arrays.asList(Festival.END).contains(string2.substring(2))) {
            SmartLog.add(Kind.STORY, string2, null, l);
            if (l >= noteUntil) {
                SmartLog.note("Nh\u1eadt k\u00fd m\u00f9a", "Alt+I  \u00b7  \u0110\u1ecdc l\u1eddi nh\u1eafn", l);
            }
            return true;
        }
        Matcher matcher2 = LETTER.matcher(string2);
        if (matcher2.matches()) {
            String string3 = matcher2.group(3).replace("D\u00f9ng k\u1ef9 n\u0103ng ngh\u1ec1 khi th\u00e1p v\u00e0o tr\u1eadn", "D\u00f9ng k\u1ef9 n\u0103ng trong th\u00e1p");
            SmartLog.note(matcher2.group(1) + "  \u00b7  B\u01b0\u1edbc " + matcher2.group(2) + "/3", string3 + " \u00d7" + matcher2.group(4), l);
            SmartLog.add(Kind.QUEST, string2, null, l);
            SmartLog.pay(string2, l);
            return true;
        }
        if (STARS.matcher(string2).matches() || PRIZE.matcher(string2).matches() || BOARD.matcher(string2).matches() || string2.startsWith("\u2726 \u1ee6y th\u00e1c t\u1ea7ng ") && string2.contains(" \u2022 +95 xu, +40 \u00e1nh sao, +2 H\u1ea1t sao") || string2.startsWith("\u2726 ") && string2.contains(" ho\u00e0n t\u1ea5t! +") && string2.endsWith(" \u00e1nh sao") || string2.startsWith("Qu\u00e0 m\u1ed1c 5 nhi\u1ec7m v\u1ee5 \u2022 +") || string2.startsWith("\u2605 Tr\u1ecdn b\u1ed9 D\u1ea5u Sao l\u1ea7n ") && string2.endsWith(" \u2022 +5 H\u1ea1t sao") || string2.startsWith("\u2726 Du k\u00fd \u2022 ") && string2.endsWith(" +1 H\u1ea1t sao") || string2.startsWith("\u2726 C\u1ea5p ") && string2.contains(" \u2022 +") && string2.endsWith(" \u00e1nh sao")) {
            SmartLog.add(Kind.REWARD, string2, null, l);
            SmartLog.pay(string2, l);
            return true;
        }
        return false;
    }

    static {
        note = "";
        description = "";
        award = "";
        nextFloor = "";
    }

    static enum Kind {
        TOWER,
        QUEST,
        REWARD,
        STORY,
        ACTION,
        WARNING,
        RESULT;

    }

    record Entry(String clock, Kind kind, String text, List<SmartDesk.Row> button, long at) {
    }
}


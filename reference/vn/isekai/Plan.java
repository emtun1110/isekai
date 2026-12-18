/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import java.util.Properties;
import vn.isekai.Lantern;

final class Plan {
    static final String[] NAME = new String[]{"Khu v\u1ef1c & c\u1ea5p", "M\u00e1u & khi\u00ean", "Mana", "Kinh nghi\u1ec7m", "K\u1ef9 n\u0103ng", "Nhi\u1ec7m v\u1ee5", "C\u1ea3nh b\u00e1o", "Thanh boss", "N\u00e9 & \u0111\u1ee1", "Li\u00ean chi\u00eau", "T\u1ed5 \u0111\u1ed9i", "S\u01a1 \u0111\u1ed3 v\u00f9ng", "Th\u00f4ng b\u00e1o", "Ph\u00edm t\u1eaft", "\u0110\u1ed1i th\u1ee7", "Ph\u1ea3n k\u00edch", "S\u00e1t th\u01b0\u01a1ng"};
    static final String[] HELP = new String[]{"T\u00ean v\u00f9ng, c\u1ea5p ho\u1eb7c th\u1eddi gian trong th\u00e1p.", "M\u00e1u hi\u1ec7n t\u1ea1i, t\u1ed1i \u0111a v\u00e0 l\u01b0\u1ee3ng khi\u00ean.", "N\u0103ng l\u01b0\u1ee3ng c\u00f2n l\u1ea1i \u0111\u1ec3 d\u00f9ng k\u1ef9 n\u0103ng.", "Ti\u1ebfn \u0111\u1ed9 l\u00ean c\u1ea5p khi \u1edf ngo\u00e0i th\u00e1p.", "H\u1ed3i chi\u00eau v\u00e0 tuy\u1ec7t k\u1ef9 trong th\u00e1p.", "B\u01b0\u1edbc ti\u1ebfp theo ho\u1eb7c \u0111i\u1ec3m \u0111\u00e3 ghim.", "Chi\u00eau nguy hi\u1ec3m, m\u00e1u th\u1ea5p v\u00e0 th\u1eddi gian.", "Pha, m\u00e1u v\u00e0 gi\u00e1p c\u1ee7a th\u1ee7 l\u0129nh.", "Nh\u1ecbp n\u00e9, th\u1eddi gian \u0111\u1ee1 v\u00e0 linh th\u00fa.", "Chu\u1ed7i \u0111\u00f2n \u1edf m\u1ee9c Chuy\u00ean s\u00e2u.", "M\u00e1u \u0111\u1ed3ng \u0111\u1ed9i khi \u0111ang c\u00f3 nh\u00f3m.", "Hi\u1ec7n \u1edf Tam Th\u00e0nh v\u00e0 trong th\u00e1p.", "Ph\u1ea7n th\u01b0\u1edfng v\u00e0 l\u1eddi nh\u1eafc g\u1ea7n \u0111\u00e2y.", "G\u1ee3i \u00fd Alt+V v\u00e0 Alt+H \u1edf m\u1ee9c Ng\u01b0\u1eddi m\u1edbi.", "Sinh v\u1eadt \u0111ang ng\u1eafm ho\u1eb7c boss.", "V\u00f9ng n\u00e9 v\u00e0 c\u01a1 h\u1ed9i ph\u1ea3n c\u00f4ng.", "Ch\u00ed m\u1ea1ng, s\u00e1t th\u01b0\u01a1ng v\u00e0 DPS 5 gi\u00e2y."};
    static final int N = NAME.length;
    static final int[] H = new int[]{17, 19, 19, 17, 17, 34, 30, 31, 28, 19, 24, 38, 19, 15, 35, 34, 33};
    static final int[] SYMBOL = new int[]{15, 22, 23, 14, 1, 7, 16, 5, 12, 1, 2, 6, 4, 8, 0, 12, 16};
    static final int[] COLORS = new int[]{0, -9771836, -7813377, -13196, -27736, -4021761, -722689};
    static final String[] TONES = new String[]{"G\u1ed1c", "Ng\u1ecdc", "Lam", "V\u00e0ng", "H\u1ed3ng", "T\u00edm", "Tr\u1eafng"};
    static final String[] SLOT = new String[]{"Kh\u00e1m ph\u00e1", "Chi\u1ebfn \u0111\u1ea5u", "T\u1ed1i gi\u1ea3n"};
    static final int[] BASE = new int[]{1, 4, 2, 3, 3, 1, 4, 4, 2, 5, 2, 2, 3, 1, 5, 4, 3};
    Part[] parts = new Part[N];
    boolean snap = true;
    int profile;
    static final Path FILE = Path.of("config", "isekai-hud-studio.properties");
    static Book live = Book.load(FILE);

    static int width(int n) {
        return n == 1 ? 92 : (n == 2 ? 90 : 182);
    }

    static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    Plan(int n) {
        this.profile = (new int[]{0, 2, 1})[n];
        int[] nArray = new int[]{0, 68, 68, 149, 149, 239, 398, 0, 143, 283, 397, 580, 760, 925, 0, 221, 438};
        for (int i = 0; i < N; ++i) {
            Part part = this.parts[i] = new Part();
            part.x = switch (i) {
                case 2 -> 194;
                case 7, 8, 9, 10, 11, 16 -> 1000;
                case 14, 15 -> 500;
                default -> 0;
            };
            part.y = nArray[i];
            if (n == 1) {
                if (i == 6) {
                    part.x = 500;
                    part.y = 800;
                }
                if (i == 5 || i == 11 || i == 13) {
                    part.enabled = false;
                }
                if (i == 4 || i == 7) {
                    part.hue = 3;
                }
            }
            if (n != 2) continue;
            part.size = 85;
            part.alpha = 85;
            part.enabled = i < 4 || i == 5 || i == 6 || i == 7 || i == 15;
        }
    }

    Rect[] solve(int n, int n2, boolean bl) {
        for (int i = 100; i >= 20; i -= 5) {
            Object object;
            int n3;
            Rect[] rectArray = new Rect[N];
            boolean bl2 = true;
            int[] nArray = new int[2 * N + 5];
            int[] nArray2 = new int[2 * N + 5];
            for (n3 = 0; n3 < N; ++n3) {
                object = this.parts[n3];
                if (!((Part)object).enabled) continue;
                float f = (float)(((Part)object).size * i) / 10000.0f;
                int n4 = (int)Math.ceil((float)Plan.width(n3) * f);
                int n5 = (int)Math.ceil((float)H[n3] * f);
                if (n4 > n || n5 > n2) {
                    bl2 = false;
                    break;
                }
                int n6 = (int)Math.round((double)(((Part)object).x * (n - n4)) / 1000.0);
                int n7 = (int)Math.round((double)(((Part)object).y * (n2 - n5)) / 1000.0);
                if (this.snap) {
                    n6 = Plan.clamp(8 * Math.round((float)n6 / 8.0f), 0, n - n4);
                    n7 = Plan.clamp(8 * Math.round((float)n7 / 8.0f), 0, n2 - n5);
                }
                int n8 = 3;
                nArray[0] = n6;
                nArray[1] = 0;
                nArray[2] = n - n4;
                nArray2[0] = n7;
                nArray2[1] = 0;
                nArray2[2] = n2 - n5;
                for (int j = 0; j < n3; ++j) {
                    if (rectArray[j] == null) continue;
                    Rect rect = rectArray[j];
                    nArray[n8] = rect.x + rect.w + 3;
                    nArray2[n8++] = rect.y + rect.h + 3;
                    nArray[n8] = rect.x - n4 - 3;
                    nArray2[n8++] = rect.y - n5 - 3;
                }
                double d = Double.POSITIVE_INFINITY;
                block3: for (int j = 0; j < n8; ++j) {
                    for (int k = 0; k < n8; ++k) {
                        double d2;
                        int n9 = nArray[j];
                        int n10 = nArray2[k];
                        if (n9 < 0 || n10 < 0 || n9 + n4 > n || n10 + n5 > n2 || (d2 = (double)(n6 - n9) * (double)(n6 - n9) + (double)(n7 - n10) * (double)(n7 - n10)) >= d) continue;
                        Rect rect = new Rect(n9, n10, n4, n5, f);
                        boolean bl3 = true;
                        for (int i2 = 0; i2 < n3; ++i2) {
                            if (rectArray[i2] == null || !rect.hits(rectArray[i2])) continue;
                            bl3 = false;
                            break;
                        }
                        if (!bl3) continue;
                        d = d2;
                        rectArray[n3] = rect;
                        if (d2 == 0.0) break block3;
                    }
                }
                if (rectArray[n3] != null) continue;
                bl2 = false;
                break;
            }
            if (!bl2) continue;
            if (bl) {
                for (n3 = 0; n3 < N; ++n3) {
                    if (rectArray[n3] == null) continue;
                    object = rectArray[n3];
                    rectArray[n3] = new Rect(n - ((Rect)object).w - ((Rect)object).x, ((Rect)object).y, ((Rect)object).w, ((Rect)object).h, ((Rect)object).scale);
                }
            }
            return rectArray;
        }
        return new Rect[N];
    }

    static boolean current() {
        return Plan.live.custom && !Lantern.classic;
    }

    static class Part {
        int x;
        int y;
        int size = 100;
        int alpha = 100;
        int hue;
        boolean enabled = true;

        Part() {
        }

        int color(int n) {
            return COLORS[this.hue == 0 ? BASE[n] : this.hue];
        }

        String encode() {
            return this.x + "," + this.y + "," + this.size + "," + this.alpha + "," + this.hue + "," + (this.enabled ? 1 : 0);
        }

        void read(String string) {
            if (string == null) {
                return;
            }
            try {
                String[] stringArray = string.split(",");
                if (stringArray.length != 6) {
                    return;
                }
                int[] nArray = Arrays.stream(stringArray).mapToInt(Integer::parseInt).toArray();
                this.x = Plan.clamp(nArray[0], 0, 1000);
                this.y = Plan.clamp(nArray[1], 0, 1000);
                this.size = Plan.clamp(nArray[2], 70, 150);
                this.alpha = Plan.clamp(nArray[3], 25, 100);
                this.hue = Plan.clamp(nArray[4], 0, COLORS.length - 1);
                this.enabled = nArray[5] != 0;
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
    }

    record Rect(int x, int y, int w, int h, float scale) {
        boolean hits(Rect rect) {
            return this.x < rect.x + rect.w + 3 && this.x + this.w + 3 > rect.x && this.y < rect.y + rect.h + 3 && this.y + this.h + 3 > rect.y;
        }
    }

    static final class Book {
        Plan[] plans = new Plan[]{new Plan(0), new Plan(1), new Plan(2)};
        int slot;
        boolean custom;

        Book() {
        }

        Plan active() {
            return this.plans[this.slot];
        }

        Properties encode() {
            Properties properties = new Properties();
            properties.setProperty("slot", "" + this.slot);
            properties.setProperty("custom", "" + this.custom);
            for (int i = 0; i < 3; ++i) {
                Plan plan = this.plans[i];
                properties.setProperty(i + ".grid", "" + plan.snap);
                properties.setProperty(i + ".profile", "" + plan.profile);
                for (int j = 0; j < N; ++j) {
                    properties.setProperty(i + "." + j, plan.parts[j].encode());
                }
            }
            return properties;
        }

        static int index(String string, int n) {
            try {
                return Plan.clamp(Integer.parseInt(string), 0, 2);
            }
            catch (Exception exception) {
                return n;
            }
        }

        static Book decode(Properties properties) {
            Book book = new Book();
            book.slot = Book.index(properties.getProperty("slot"), 0);
            book.custom = "true".equals(properties.getProperty("custom"));
            for (int i = 0; i < 3; ++i) {
                Plan plan = book.plans[i];
                plan.snap = !"false".equals(properties.getProperty(i + ".grid"));
                plan.profile = Book.index(properties.getProperty(i + ".profile"), plan.profile);
                for (int j = 0; j < N; ++j) {
                    plan.parts[j].read(properties.getProperty(i + "." + j));
                }
            }
            return book;
        }

        static Book load(Path path) {
            Properties properties = new Properties();
            if (Files.isRegularFile(path, new LinkOption[0])) {
                try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
                    properties.load(inputStream);
                }
                catch (Exception exception) {
                    return new Book();
                }
            }
            return Book.decode(properties);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        void save(Path path) throws IOException {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Path path2 = Files.createTempFile(path.getParent(), "isekai-layout-", ".tmp", new FileAttribute[0]);
            try {
                try (OutputStream outputStream = Files.newOutputStream(path2, new OpenOption[0]);){
                    this.encode().store(outputStream, "ISEKAI HUD / 1.0.4");
                }
                try {
                    Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                }
                catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                    Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            finally {
                Files.deleteIfExists(path2);
            }
        }
    }
}


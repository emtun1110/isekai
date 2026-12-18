/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import vn.isekai.Legend;
import vn.isekai.Stage;

final class Eclipse {
    static final String[] LABEL = new String[]{"", "V\u00e0o trong \u00f4 s\u00e1ng", "Ra ngo\u00e0i \u00f4 s\u00e1ng", "Sang ph\u00eda \u0110\u00f4ng (+X)", "Sang ph\u00eda T\u00e2y (-X)", "\u0110\u1ebfn m\u1ed9t g\u00f3c ph\u00f2ng", "B\u00e1m \u0111\u01b0\u1eddng ch\u00e9o", "\u0110\u1ee9ng d\u1ecdc vi\u1ec1n s\u00e1ng", "Tr\u00e1nh hai \u0111\u01b0\u1eddng ch\u00e9o"};
    static final int WINDOW = 5;
    final Set<UUID> attuned = new HashSet<UUID>();
    int age;
    int signal;
    int timer;
    int round;
    boolean fast;

    Eclipse() {
    }

    static boolean eligible(Stage stage, boolean bl) {
        return Stage.eligible(stage, bl);
    }

    static boolean safe(int n, int n2, int n3) {
        int n4 = Math.max(Math.abs(n2), Math.abs(n3));
        if (n4 > 12) {
            return false;
        }
        return switch (n) {
            case 1 -> {
                if (n4 <= 5) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (n4 >= 6) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (n2 >= 2) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if (n2 <= -2) {
                    yield true;
                }
                yield false;
            }
            case 5 -> {
                if (Math.min(Math.abs(n2), Math.abs(n3)) >= 6) {
                    yield true;
                }
                yield false;
            }
            case 6 -> {
                if (Math.abs(Math.abs(n2) - Math.abs(n3)) <= 2) {
                    yield true;
                }
                yield false;
            }
            case 7 -> {
                if (n4 >= 4 && n4 <= 6) {
                    yield true;
                }
                yield false;
            }
            case 8 -> {
                if (Math.abs(Math.abs(n2) - Math.abs(n3)) >= 5) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    static int types(Stage stage) {
        return Stage.types(stage);
    }

    static int kind(Stage stage, int n) {
        int n2 = stage.late ? Legend.form(stage, stage.waves) : stage.zone;
        return 1 + Math.floorMod(stage.local / 5 + (stage.late ? n2 : 0) + n * ((n2 & 1) == 0 ? 1 : -1), Eclipse.types(stage));
    }

    static int[][] lights(int n) {
        Object object;
        switch (n) {
            case 1: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{1, 1};
                nArrayArray[1] = new int[]{-1, 1};
                nArrayArray[2] = new int[]{-1, -1};
                object = nArrayArray;
                nArrayArray[3] = new int[]{1, -1};
                break;
            }
            case 2: 
            case 8: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{8, 0};
                nArrayArray[1] = new int[]{-8, 0};
                nArrayArray[2] = new int[]{0, -8};
                object = nArrayArray;
                nArrayArray[3] = new int[]{0, 8};
                break;
            }
            case 3: 
            case 4: {
                int[][] nArrayArray = new int[2][];
                nArrayArray[0] = new int[]{n == 3 ? 7 : -7, 4};
                object = nArrayArray;
                nArrayArray[1] = new int[]{n == 3 ? 7 : -7, -4};
                break;
            }
            case 5: 
            case 6: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{7, 7};
                nArrayArray[1] = new int[]{-7, 7};
                nArrayArray[2] = new int[]{7, -7};
                object = nArrayArray;
                nArrayArray[3] = new int[]{-7, -7};
                break;
            }
            case 7: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{0, 5};
                nArrayArray[1] = new int[]{0, -5};
                nArrayArray[2] = new int[]{4, 0};
                object = nArrayArray;
                nArrayArray[3] = new int[]{-4, 0};
                break;
            }
            default: {
                object = new int[0][0];
            }
        }
        return object;
    }

    void hasten() {
        this.fast = true;
        if (this.age < -4) {
            this.age = -4;
        }
    }

    int pulse(Stage stage) {
        if (this.signal == 0) {
            if (this.age++ == 0) {
                this.signal = Eclipse.kind(stage, this.round++);
                this.timer = 5;
            }
            return 0;
        }
        if (--this.timer > 0) {
            return 0;
        }
        int n = this.signal;
        this.signal = 0;
        this.age = -(this.fast ? 5 : (stage.risk ? 7 : (stage.late ? 10 : 14)));
        return n;
    }

    void stop() {
        this.age = 0;
        this.signal = 0;
        this.timer = 0;
        this.fast = false;
    }

    int hint(int n, int n2) {
        return Eclipse.safe(this.signal, n, n2) ? this.signal : -this.signal;
    }
}


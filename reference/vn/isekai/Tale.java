/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.ArrayList;

final class Tale {
    static final String[] NAME = new String[]{"V\u00e9 m\u1ed9t chi\u1ec1u", "M\u1ed9t ch\u1ed7 b\u00ean l\u00f2 s\u01b0\u1edfi", "Kh\u00f3i b\u1ebfp tr\u00ean \u0111\u1ed3i", "L\u00e1 th\u01b0 kh\u00f4ng \u0111\u1ecba ch\u1ec9", "M\u1ed9t c\u00e1i t\u00ean \u0111\u01b0\u1ee3c g\u1ecdi", "Ng\u01b0\u1eddi k\u1ec3 chuy\u1ec7n b\u00ean s\u00f4ng", "T\u1ea5m v\u00e9 th\u1ee9 hai", "\u0110\u01b0\u1eddng v\u1ec1 nh\u00e0"};
    static final String[] SCENE = new String[]{"Ti\u1ebfng phanh t\u00e0u d\u1ee9t h\u1eb3n. Trong tay b\u1ea1n l\u00e0 m\u1ed9t chi\u1ebfc v\u00e9 \u0111\u00e3 b\u1ea5m l\u1ed7. B\u00ean kia c\u1eeda s\u1ed5 l\u00e0 hai m\u1eb7t tr\u0103ng.", "Yui \u0111\u1eb7t hai b\u00e1t canh tr\u00ean b\u00e0n. \u00abTa kh\u00f4ng bi\u1ebft c\u1eadu \u0111\u1ebfn t\u1eeb \u0111\u00e2u. Nh\u01b0ng t\u1ed1i nay c\u1eadu c\u00f3 th\u1ec3 ng\u1ee7 \u1edf \u0111\u00e2y.\u00bb", "M\u1ed9t \u0111\u1ee9a tr\u1ebb v\u1ebd l\u1ea1i c\u0103n nh\u00e0 trong gi\u1ea5c m\u01a1 c\u1ee7a b\u1ea1n. Tr\u00ean m\u00e1i c\u00f3 m\u1ed9t chi\u1ebfc chu\u00f4ng gi\u1ed1ng h\u1ec7t chi\u1ebfc \u1edf ga t\u00e0u.", "Ren \u0111\u01b0a b\u1ea1n m\u1ed9t phong th\u01b0 b\u1ecb \u01b0\u1edbt. \u00abNg\u01b0\u1eddi g\u1eedi ghi ng\u00e0y mai. Ch\u1eef vi\u1ebft n\u00e0y tr\u00f4ng quen ch\u1ee9?\u00bb", "Linh th\u00fa d\u1ee5i \u0111\u1ea7u v\u00e0o tay b\u1ea1n. T\u1eeb s\u00e2u trong r\u1eebng, c\u00f3 ai g\u1ecdi \u0111\u00fang t\u00ean b\u1ea1n \u1edf th\u1ebf gi\u1edbi c\u0169.", "Hana c\u01b0\u1eddi. \u00abTh\u1ee9 g\u1ecdi c\u1eadu \u0111\u1ebfn \u0111\u00e2y l\u00e0 l\u1eddi \u01b0\u1edbc c\u1ee7a nh\u1eefng ng\u01b0\u1eddi ch\u01b0a k\u1ecbp n\u00f3i l\u1eddi t\u1ea1m bi\u1ec7t.\u00bb", "\u0110\u00e8n h\u1ea3i \u0111\u0103ng qu\u00e9t qua m\u1eb7t n\u01b0\u1edbc. Ga t\u00e0u hi\u1ec7n ra, v\u1eabn s\u00e1ng nh\u01b0 \u0111\u00eam \u1ea5y. M\u1ed9t ch\u1ed7 ng\u1ed3i c\u00f2n \u0111\u1ec3 tr\u1ed1ng.", "Ng\u01b0\u1eddi so\u00e1t v\u00e9 \u0111\u01b0a b\u1ea1n con d\u1ea5u. \u00abMu\u1ed1n t\u00ecm \u0111\u01b0\u1eddng v\u1ec1, tr\u01b0\u1edbc h\u1ebft ph\u1ea3i bi\u1ebft \u0111\u00e2u l\u00e0 nh\u00e0.\u00bb"};
    static final String[] LEFT = new String[]{"Gi\u1eef chi\u1ebfc v\u00e9", "Chia canh v\u1edbi kh\u00e1ch", "Treo chu\u00f4ng \u1edf l\u00e0ng", "\u0110\u1ecdc th\u01b0", "Tr\u1ea3 l\u1eddi ti\u1ebfng g\u1ecdi", "Vi\u1ebft th\u01b0 v\u1ec1 nh\u00e0", "\u0110\u01b0a v\u00e9 cho kh\u00e1ch", "Th\u1eafp \u0111\u00e8n \u0111\u00f3n kh\u00e1ch"};
    static final String[] RIGHT = new String[]{"G\u1ea5p v\u00e9 th\u00e0nh h\u1ea1c", "\u0110\u1ec3 d\u00e0nh cho Yui", "Mang chu\u00f4ng l\u00ean th\u00e1p", "G\u1eedi cho ng\u00e0y mai", "\u00d4m l\u1ea5y linh th\u00fa", "Ghi v\u00e0o nh\u1eadt k\u00fd", "Gi\u1eef ch\u1ed7 c\u1ea1nh m\u00ecnh", "B\u01b0\u1edbc ra kh\u00e1m ph\u00e1"};
    static final String EPILOGUE = "T\u00e0u r\u1eddi b\u1ebfn. Ngo\u00e0i kia, chuy\u1ebfn phi\u00eau l\u01b0u c\u1ee7a b\u1ea1n v\u1eabn ti\u1ebfp t\u1ee5c.";
    static final int[] NEED = new int[]{0, 2, 5, 10, 18, 28, 40, 60};
    static final String[] PROMPT = new String[]{"T\u1ea5m v\u00e9 trong tay v\u1eabn c\u00f2n \u1ea5m.", "H\u01a1i canh ph\u1ee7 m\u1edd \u00f4 c\u1eeda k\u00ednh.", "D\u01b0\u1edbi chu\u00f4ng l\u00e0 m\u1ed9t m\u1ea9u gi\u1ea5y g\u1ea5p t\u01b0.", "B\u1ea1n nghe ti\u1ebfng gi\u1ea5y s\u1ed9t so\u1ea1t.", "Trong b\u00f3ng c\u00e2y, c\u00f3 ng\u01b0\u1eddi \u0111\u00e1p l\u1ea1i.", "Ng\u1ecdn b\u00fat rung l\u00ean tr\u00ean trang gi\u1ea5y.", "M\u1ed9t ng\u01b0\u1eddi \u0111\u1ee9ng ch\u1edd \u1edf cu\u1ed1i s\u00e2n ga.", "Sau l\u01b0ng b\u1ea1n, tr\u1eddi v\u1eeba s\u00e1ng."};
    static final String[] DAWN = new String[]{"T\u1ea5m v\u00e9 hi\u1ec7n t\u00ean qu\u00e1n c\u1ee7a Yui.", "V\u1ecb kh\u00e1ch \u0111\u1ec3 l\u1ea1i m\u1ed9t chi\u1ebfc chu\u00f4ng.", "B\u1ecdn tr\u1ebb t\u1ee5 l\u1ea1i d\u01b0\u1edbi ti\u1ebfng chu\u00f4ng.", "\u0110\u00f3 l\u00e0 th\u01b0 c\u1ee7a b\u1ea1n t\u1eeb t\u01b0\u01a1ng lai.", "M\u1ed9t \u0111\u1ee9a tr\u1ebb ch\u1ea1y ra t\u1eeb r\u1eebng.", "Hana \u0111em th\u01b0 ra b\u01b0u \u0111i\u1ec7n.", "Ng\u01b0\u1eddi kh\u00e1ch quay l\u1ea1i c\u00fai \u0111\u1ea7u.", "Yui ch\u1eeba m\u1ed9t gh\u1ebf c\u1ea1nh l\u00f2 s\u01b0\u1edfi."};
    static final String[] DUSK = new String[]{"H\u1ea1c gi\u1ea5y bay v\u1ec1 ph\u00eda qu\u00e1n tr\u1ecd.", "Yui g\u00f3i b\u00e1nh cho chuy\u1ebfn \u0111i sau.", "Ti\u1ebfng chu\u00f4ng \u0111\u00e1nh th\u1ee9c ng\u1ecdn th\u00e1p.", "Ng\u00e0y mai c\u00f3 ng\u01b0\u1eddi ch\u1edd \u1edf b\u1ebfn.", "Linh th\u00fa ch\u1ec9 l\u00ean hai m\u1eb7t tr\u0103ng.", "M\u1ef1c kh\u00f4 th\u00e0nh h\u00ecnh m\u1ed9t b\u1ea3n \u0111\u1ed3.", "M\u1ed9t ch\u00fa m\u00e8o nh\u1ea3y l\u00ean gh\u1ebf tr\u1ed1ng.", "Ngo\u00e0i kh\u01a1i, \u0111\u00e8n t\u00e0u v\u1eeba s\u00e1ng."};

    Tale() {
    }

    static String answer(int n, int n2) {
        return (n2 & 1 << n) != 0 ? DUSK[n] : DAWN[n];
    }

    static String ending(int n) {
        return Integer.bitCount(n) >= 4 ? "L\u1eef kh\u00e1ch c\u1ee7a hai b\u1ea7u tr\u1eddi" : "Ng\u01b0\u1eddi gi\u1eef m\u00e1i nh\u00e0 th\u1ee9 hai";
    }

    static int pack(int n, int n2, int n3) {
        return n << 2 | (n2 & 0xFF) << 6 | Math.min(60, n3) << 14;
    }

    static String[] lines(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        Object object = "";
        for (String string2 : string.split(" ")) {
            if (((String)object).length() + string2.length() > 36) {
                arrayList.add((String)object);
                object = "";
            }
            object = (String)object + (String)(((String)object).isEmpty() ? string2 : " " + string2);
        }
        arrayList.add((String)object);
        return (String[])arrayList.toArray(String[]::new);
    }
}


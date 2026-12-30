package vn.isekai;
/** R2 ribbon trajectory retained; refined taper, colored core, hero readability. */
final class RibbonPolish {
    static int highlight(int rgb) {
      int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
      return ((r+(255-r)*35/100)<<16)|((g+(255-g)*35/100)<<8)|(b+(255-b)*35/100);
    }
    static void silk(SigilFx fx, PactCareerMeshPlan.V v, double d, int n, int n2, int n3, boolean bl) {
        // Keep the explicitly requested hero silhouettes clear of extra ribbons.
        if (n2 == 4 && (n == 2 || n == 9)) return;
        if (n2 < 0 || n2 > 4 || n >= 32 || n == 26) return;
        double d2;
        if (fx.distant() || n3 == 0) {
            return;
        }
        Score score = n < 0 ? Score.all[60 + Math.floorMod(n2, 5)] : Score.all[5 * n + n2];
        if (score == null) return;
        double d3 = (fx.t - score.start()) / score.span();
        if (d3 <= 0.0 || d3 >= 1.0) {
            return;
        }
        double d4 = SigilFx.smooth(d3 * 2.9);
        double d5 = d4 * (d2 = 1.0 - SigilFx.smooth((d3 - 0.58) / 0.42)) * (n3 == 1 ? 0.51 : 1.0);
        if (d5 < 0.045) {
            return;
        }
        int n4 = Math.abs(score.beat());
        int n5 = Integer.signum(score.beat());
        double d6 = fx.scale * (n2 == 0 ? 0.74 : 1.06) * (0.57 + 0.43 * d4);
        double d7 = SigilFx.smooth(d3);
        double d8 = (double)n5 * d7 * (1.7 + 0.29 * (double)n4);
        double d9 = Math.cos(d);
        double d10 = Math.sin(d);
        int n6 = bl ? 3 : (FrameBudget.quality == 2 ? 4 : (FrameBudget.quality == 1 ? 6 : 10));
        int n7 = n6 >= 6 && (n2 == 4 || score.kind().equals("cross") || score.kind().equals("wing")) ? 2 : 1;
        for (int i = 0; i < n7; ++i) {
            PactCareerMeshPlan.V v2 = null;
            PactCareerMeshPlan.V v3 = null;
            int n8 = i == 0 ? n5 : -n5;
            for (int j = 0; j <= n6; ++j) {
                double d11;
                double d12;
                double d13;
                double d14;
                double d15;
                double d16 = (double)j / (double)n6;
                double d17 = Math.sin(Math.PI * d16);
                double d18 = 2.0 * d16 - 1.0;
                double d19 = d8 + (double)i * Math.PI + (double)n8 * d16 * (2.1 + 0.42 * (double)n4);
                double d20 = d6 * (0.55 + 0.52 * d16);
                double d21 = Math.sin(d16 * (double)n4 * Math.PI - d3 * (Math.PI * 2));
                double d22 = 0.37;
                switch (score.kind()) {
                    case "cut": 
                    case "fan": 
                    case "axe": 
                    case "moon": 
                    case "cross": 
                    case "blades": 
                    case "split": 
                    case "dagger": {
                        d15 = (double)n8 * (d18 * (score.kind().equals("fan") ? 2.15 : 1.49) + d7 * 1.45 - 0.68);
                        d14 = score.kind().equals("axe") ? 1.62 : (score.kind().equals("dagger") ? 0.91 : 1.29);
                        d13 = d6 * d14 * Math.cos(d15);
                        d12 = d6 * d14 * Math.sin(d15);
                        d11 = 1.05 + (double)n8 * d18 * (score.kind().equals("cross") ? 0.95 : 0.17 * (double)n4) + d17 * (score.kind().equals("moon") ? 0.92 : 0.18);
                        if (score.kind().equals("split")) {
                            d12 += (double)n8 * d7 * 0.52;
                        }
                        if (score.kind().equals("blades")) {
                            d11 += d21 * 0.19;
                        }
                        d22 = 1.2;
                        break;
                    }
                    case "arrow": 
                    case "spear": 
                    case "track": 
                    case "hunt": 
                    case "ray": 
                    case "dash": 
                    case "step": 
                    case "gust": 
                    case "feather": {
                        d13 = d6 * (d16 * 1.88 - 1.0 + d7 * 0.72);
                        d12 = (double)n8 * (0.07 * (double)n4 + d17 * (score.kind().equals("track") ? 0.65 : 0.17));
                        double d23 = d11 = score.kind().equals("step") ? 0.18 + 0.14 * d17 : 0.86 + 0.14 * d17;
                        if (score.kind().equals("feather")) {
                            d11 += d18 * 1.02;
                        }
                        if (score.kind().equals("gust") || score.kind().equals("hunt")) {
                            d12 += d21 * 0.26;
                        }
                        if (score.kind().equals("ray")) {
                            d11 += d16 * 0.87;
                        }
                        if (score.kind().equals("dash")) {
                            d11 -= 0.43;
                        }
                        if (!score.kind().equals("spear")) break;
                        d12 *= 0.35;
                        break;
                    }
                    case "rain": 
                    case "swords": 
                    case "snow": 
                    case "prism": 
                    case "frost": 
                    case "burst": 
                    case "flare": 
                    case "ember": 
                    case "fountain": {
                        boolean bl2 = score.kind().equals("rain") || score.kind().equals("swords") || score.kind().equals("snow");
                        double d24 = bl2 ? 1.0 - d7 : d7;
                        d13 = (double)n8 * (d16 - 0.5) * (0.22 * (double)n4);
                        d12 = (double)n8 * d6 * (0.24 + d17 * 0.47);
                        d11 = 0.12 + (0.46 * d16 + 0.54 * d24) * (1.27 + 0.27 * (double)n4);
                        if (score.kind().equals("snow")) {
                            d12 += d21 * 0.22;
                        }
                        if (score.kind().equals("prism") || score.kind().equals("frost")) {
                            d12 *= d16 * 1.53;
                        }
                        if (score.kind().equals("burst") || score.kind().equals("fountain")) {
                            d11 += d17 * (score.kind().equals("burst") ? 0.35 : 1.12);
                        }
                        if (score.kind().equals("flare") || score.kind().equals("ember")) {
                            d13 += 0.24 * d21;
                        }
                        if (score.kind().equals("rain")) {
                            d13 -= d24 * 0.78;
                        }
                        d22 = 0.0;
                        break;
                    }
                    case "guard": 
                    case "wall": 
                    case "dome": 
                    case "shield": 
                    case "fortress": 
                    case "cloak": 
                    case "wing": 
                    case "veil": {
                        d13 = d6 * (0.5 + 0.54 * d17);
                        d12 = (double)n8 * d18 * d6;
                        d11 = 0.15 + d17 * (1.1 + 0.22 * (double)n4);
                        if (score.kind().equals("wall") || score.kind().equals("fortress")) {
                            d11 = 0.52 + d4 + 0.17 * Math.cos((double)n4 * d16 * (Math.PI * 2));
                        }
                        if (score.kind().equals("shield")) {
                            d13 += 0.39 * d4;
                        }
                        if (score.kind().equals("cloak") || score.kind().equals("veil")) {
                            d13 = -d13;
                        }
                        if (score.kind().equals("wing")) {
                            d12 = (double)n8 * (0.19 + 1.55 * d16);
                            d11 = 0.97 + 1.14 * d16 + 0.34 * d17;
                        }
                        if (i == 1) {
                            d11 *= 0.79;
                        }
                        d22 = 1.0;
                        break;
                    }
                    case "bind": 
                    case "trap": 
                    case "root": 
                    case "shock": 
                    case "wash": 
                    case "seal": 
                    case "halo": 
                    case "wave": 
                    case "tide": 
                    case "echo": 
                    case "song": 
                    case "chord": 
                    case "roar": {
                        d20 = d6 * (0.48 + d7 * 0.98);
                        if (score.kind().equals("bind") || score.kind().equals("trap")) {
                            d20 *= 1.24 - d7 * 0.81;
                        }
                        d13 = d20 * Math.cos(d19);
                        d12 = d20 * Math.sin(d19);
                        d11 = 0.14 + (score.kind().equals("bind") ? 1.28 * d16 : (score.kind().equals("wash") ? d7 * 1.6 : 0.12));
                        if (score.kind().equals("song") || score.kind().equals("chord") || score.kind().equals("echo")) {
                            d11 += 0.82 + 0.38 * d21;
                        }
                        if (score.kind().equals("wave") || score.kind().equals("tide")) {
                            d11 += 0.64 * d17;
                        }
                        if (score.kind().equals("roar")) {
                            d11 += 1.06;
                        }
                        if (score.kind().equals("seal")) {
                            d11 += 0.21 * d16;
                        }
                        if (score.kind().equals("halo")) {
                            d11 += 1.35;
                        }
                        d22 = 1.4;
                        break;
                    }
                    case "siphon": 
                    case "well": 
                    case "sacrifice": 
                    case "rift": 
                    case "eclipse": 
                    case "pact": 
                    case "hex": 
                    case "mark": 
                    case "focus": 
                    case "twist": {
                        d20 = d6 * (1.42 - 0.87 * d7) * (0.75 + 0.25 * d17);
                        d13 = d20 * Math.cos(d19);
                        d12 = d20 * Math.sin(d19);
                        d11 = 0.39 + 1.52 * (1.0 - d16);
                        if (score.kind().equals("well") || score.kind().equals("pact")) {
                            d11 *= 0.26;
                        }
                        if (score.kind().equals("mark") || score.kind().equals("focus") || score.kind().equals("eclipse")) {
                            d11 = 1.33 + d13;
                            d13 = 0.12;
                        }
                        if (score.kind().equals("siphon")) {
                            d13 -= d7 * 1.4;
                        }
                        if (score.kind().equals("rift")) {
                            d12 *= 0.18;
                        }
                        if (score.kind().equals("hex")) {
                            d11 += 0.21 * d21;
                        }
                        if (!score.kind().equals("sacrifice")) break;
                        d11 = 2.0 - d11;
                        break;
                    }
                    default: {
                        d15 = d7 * 0.84;
                        switch (score.kind()) {
                            case "venom": 
                            case "rot": 
                            case "melt": 
                            case "fog": {
                                d15 = 0.27 * d21 - 0.5 * d7;
                                d20 += 0.14 * d21;
                                break;
                            }
                            case "lotus": 
                            case "blessing": 
                            case "crown": {
                                d15 += d17 * 0.72;
                                d20 *= 0.66 + 0.42 * d17;
                                break;
                            }
                            case "soul": 
                            case "souls": 
                            case "bone": 
                            case "beast": 
                            case "flock": {
                                d15 += 0.43 * Math.sin(d19);
                                d20 += 0.41 * d17;
                                break;
                            }
                            case "storm": 
                            case "orbit": 
                            case "stars": 
                            case "spiral": {
                                d15 += 0.49 * Math.cos(d19);
                                d20 += d7 * 0.38;
                            }
                        }
                        d13 = d20 * Math.cos(d19);
                        d12 = d20 * Math.sin(d19);
                        d11 = 0.68 + d15 + d16 * 0.85;
                    }
                }
                if (n == 18 && n2 == 4) {
                    d11 += 0.48 * d17;
                    d12 *= 1.31 - 0.42 * d7;
                }
                if (n == 22 && n2 == 1) {
                    d13 += 0.55 * Math.cos(d19);
                    d12 *= 1.24 - d7 * 0.78;
                }
                if (n == 23 && n2 == 4) {
                    d13 *= 0.75 + 0.57 * d16;
                    d11 += 0.74 * d16 * d16;
                }
                if (n == 25 && n2 == 0) {
                    d12 += 0.28 * Math.sin(d19);
                    d11 += 0.34 * d18;
                }
                if (n == 25 && n2 == 4) {
                    d11 += (double)n8 * 0.61 * Math.sin(d19);
                    d13 *= 1.16;
                }
                double d25 = Math.pow(d17, 1.35) * (n2 == 4 ? 0.112 : 0.071) * d5;
                d15 = d9 * d13 - d10 * d12 + v.x();
                d14 = d10 * d13 + d9 * d12 + v.z();
                double d26 = d11 + v.y();
                double d27 = (0.11 * (double)n4 + d7 * 0.65) * (double)n8;
                double d28 = (-d10 + d9 * d27) * d25;
                double d29 = (d9 + d10 * d27) * d25;
                double d30 = d25 * d22;
                PactCareerMeshPlan.V v4 = new PactCareerMeshPlan.V(d15 + d28, d26 + d30, d14 + d29);
                PactCareerMeshPlan.V v5 = new PactCareerMeshPlan.V(d15 - d28, d26 - d30, d14 - d29);
                if (j > 0) {
                    fx.face(v2, v4, v5, v3, highlight(score.color()), score.color(), d5 * (0.22 + 0.48 * d16));
                }
                if (j == n6 && n6 >= 6 && i == 0 && n2 < 4 && !bl) {
                    int n9 = switch (score.kind()) {
                        case "frost", "snow", "prism", "bind" -> 63;
                        case "arrow", "spear", "track", "hunt", "rain" -> 69;
                        case "venom", "rot", "fog", "melt", "siphon", "pact" -> 12;
                        case "song", "chord", "roar", "echo" -> 65;
                        case "wing", "heal", "wash", "lotus", "blessing", "crown", "fountain" -> 50;
                        case "ember", "flare", "burst" -> 17;
                        default -> 3;
                    };
                    double d31 = 0.18 + 0.058 * (double)n4;
                    fx.sprite(n9, v4, fx.look(v4, d), d8, d31, d31 * 1.24, score.color(), d5 * 0.81);
                }
                v2 = v4;
                v3 = v5;
            }
        }
    }

}

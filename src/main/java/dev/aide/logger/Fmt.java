package dev.aide.logger;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Fmt {
    public static String fmt(String s, Object[] o, int i) {
        if (s == null) return null;
        if (o == null || i == 0) return s;

        StringBuilder sb = new StringBuilder();
        int i1 = 0;
        int i2 = o.length;
        int i3 = s.length();

        for (int i4 = 0; i4 < i3; i4++) {
            char c = s.charAt(i4);
            if (c == '\\') {
                if (i4 + 1 < i3) {
                    char c1 = s.charAt(i4 + 1);
                    if (c1 == '\\' || c1 == '{') {
                        sb.append(c1);
                        i4++;
                        continue;
                    }
                }
                sb.append(c);
            } else if (c == '{') {
                int i5 = -1;
                for (int i6 = i4 + 1; i6 < i3; i6++) {
                    if (s.charAt(i6) == '}') {
                        i5 = i6;
                        break;
                    }
                }
                if (i5 < 0) {
                    sb.append(c);
                    continue;
                }
                String s1 = s.substring(i4 + 1, i5);
                i4 = i5;

                if (i1 >= i2) {
                    sb.append("{").append(s1).append("}");
                    continue;
                }
                Object o1 = o[i1++];

                if (s1.isEmpty()) {
                    sb.append(o1);
                } else if (s1.matches("^\\.\\d+f$")) {
                    try {
                        DecimalFormat df = getDecimalFormat(s1, false);
                        sb.append(df.format(o1));
                    } catch (Exception _) {
                        sb.append(o1);
                    }
                } else if (s1.matches("^,\\.\\d+f$")) {
                    try {
                        DecimalFormat df = getDecimalFormat(s1, true);
                        sb.append(df.format(o1));
                    } catch (Exception _) {
                        sb.append(o1);
                    }
                } else if (s1.matches("^d$")) {
                    try {
                        DecimalFormatSymbols dfs = new DecimalFormatSymbols(Locale.US);
                        DecimalFormat df = new DecimalFormat("0", dfs);
                        df.setRoundingMode(RoundingMode.HALF_UP);
                        sb.append(df.format(o1));
                    } catch (Exception _) {
                        sb.append(o1);
                    }
                } else if (s1.matches("^,d$")) {
                    try {
                        DecimalFormatSymbols dfs = new DecimalFormatSymbols(Locale.US);
                        DecimalFormat df = new DecimalFormat("#,##0", dfs);
                        df.setRoundingMode(RoundingMode.HALF_UP);
                        sb.append(df.format(o1));
                    } catch (Exception _) {
                        sb.append(o1);
                    }
                } else {
                    sb.append(o1);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static DecimalFormat getDecimalFormat(String s, boolean b) {
        String s1 = s.startsWith(",") ? s.substring(1) : s;
        int i = Integer.parseInt(s1.substring(1, s1.length() - 1));
        String s2;
        if (b) {
            if (i <= 0) {
                s2 = "#,##0";
            } else {
                s2 = "#,##0." + "0".repeat(i);
            }
        } else {
            if (i <= 0) {
                s2 = "0";
            } else {
                s2 = "0." + "0".repeat(i);
            }
        }
        DecimalFormatSymbols dfs = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat(s2, dfs);
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df;
    }
}

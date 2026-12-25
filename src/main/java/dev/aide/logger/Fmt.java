package dev.aide.logger;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Fmt {
    private static final int MAX_CACHED_PRECISION = 32;

    private static final ThreadLocal<Formats> FORMATS = ThreadLocal.withInitial(Formats::new);

    public static String fmt(String s, Object[] o, int i) {
        if (s == null) return null;
        if (o == null || i == 0) return s;
        if (s.indexOf('{') < 0 && s.indexOf('\\') < 0) return s;

        StringBuilder sb = new StringBuilder(s.length() + 16);
        int argIndex = 0;
        int len = s.length();

        for (int pos = 0; pos < len; pos++) {
            char c = s.charAt(pos);
            if (c == '\\') {
                if (pos + 1 < len) {
                    char next = s.charAt(pos + 1);
                    if (next == '\\' || next == '{') {
                        sb.append(next);
                        pos++;
                        continue;
                    }
                }
                sb.append(c);
            } else if (c == '{') {
                int close = s.indexOf('}', pos + 1);
                if (close < 0) {
                    sb.append(c);
                    continue;
                }
                if (argIndex >= i) {
                    sb.append(s, pos, close + 1);
                    pos = close;
                    continue;
                }
                Object arg = o[argIndex++];
                if (close == pos + 1) {
                    sb.append(arg);
                    pos = close;
                    continue;
                }
                int precision = parsePrecision(s, pos + 1, close);
                if (precision < 0) {
                    sb.append(arg);
                } else {
                    try {
                        boolean grouped = s.charAt(pos + 1) == ',';
                        sb.append(fixedFormat(precision, grouped).format(arg));
                    } catch (Exception _) {
                        sb.append(arg);
                    }
                }
                pos = close;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Returns the number of fractional digits for a numeric placeholder, or -1 if the
     * placeholder is not a supported numeric format.
     */
    private static int parsePrecision(String s, int start, int end) {
        if (start >= end) return -1;
        char first = s.charAt(start);
        if (first == 'd') {
            return end == start + 1 ? 0 : -1;
        }
        int digitsStart;
        if (first == ',') {
            if (start + 2 == end && s.charAt(start + 1) == 'd') return 0;
            if (start + 2 >= end || s.charAt(start + 1) != '.') return -1;
            digitsStart = start + 2;
        } else if (first == '.') {
            digitsStart = start + 1;
        } else {
            return -1;
        }

        int digitsEnd = end - 1;
        if (digitsEnd <= digitsStart || s.charAt(digitsEnd) != 'f') return -1;
        int precision = 0;
        for (int j = digitsStart; j < digitsEnd; j++) {
            char c = s.charAt(j);
            if (c < '0' || c > '9') return -1;
            int digit = c - '0';
            if (precision > (Integer.MAX_VALUE - digit) / 10) return -1;
            precision = precision * 10 + digit;
        }
        return precision;
    }

    private static DecimalFormat fixedFormat(int precision, boolean grouped) {
        Formats formats = FORMATS.get();
        DecimalFormat[] cache = grouped ? formats.groupedFixed : formats.fixed;
        if (precision > MAX_CACHED_PRECISION) {
            return createFormat(precision, grouped);
        }
        DecimalFormat df = cache[precision];
        if (df == null) {
            df = createFormat(precision, grouped);
            cache[precision] = df;
        }
        return df;
    }

    private static DecimalFormat createFormat(int precision, boolean grouped) {
        String pattern;
        if (grouped) {
            pattern = precision <= 0 ? "#,##0" : "#,##0." + "0".repeat(precision);
        } else {
            pattern = precision <= 0 ? "0" : "0." + "0".repeat(precision);
        }
        DecimalFormatSymbols dfs = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat(pattern, dfs);
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df;
    }

    private static final class Formats {
        private final DecimalFormat[] fixed = new DecimalFormat[MAX_CACHED_PRECISION + 1];
        private final DecimalFormat[] groupedFixed = new DecimalFormat[MAX_CACHED_PRECISION + 1];
    }
}

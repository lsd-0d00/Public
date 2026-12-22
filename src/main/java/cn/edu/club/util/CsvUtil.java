package cn.edu.club.util;

import java.util.List;

/**
 * CSV 单元格转义：
 * 1) 以 = + - @ 或制表符/回车开头的文本前加单引号，防止 Excel 公式注入；
 * 2) 含逗号、双引号、换行的字段用双引号包裹并将双引号转义为两个双引号。
 */
public final class CsvUtil {

    public static final String BOM = "\uFEFF";
    private static final String LINE_END = "\r\n";

    private CsvUtil() {
    }

    public static String cell(String value) {
        if (value == null) {
            return "";
        }
        String v = value;
        if (!v.isEmpty()) {
            char c = v.charAt(0);
            if (c == '=' || c == '+' || c == '-' || c == '@' || c == '\t' || c == '\r') {
                v = "'" + v;
            }
        }
        boolean needQuote = v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r");
        if (!needQuote) {
            return v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    public static String line(List<String> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(cell(cells.get(i)));
        }
        sb.append(LINE_END);
        return sb.toString();
    }

    public static String line(String... cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(cell(cells[i]));
        }
        sb.append(LINE_END);
        return sb.toString();
    }
}

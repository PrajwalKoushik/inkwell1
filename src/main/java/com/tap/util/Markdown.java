package com.tap.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small, safe Markdown renderer: headings (#..###), bold, italic, inline code, code blocks,
 * links (http/https only), quotes and lists. All text is HTML-escaped first, so a post can never inject HTML.
 */
public final class Markdown {
    private static final Pattern UL = Pattern.compile("^\\s*[-*]\\s+");
    private static final Pattern OL = Pattern.compile("^\\s*\\d+\\.\\s+");
    private static final Pattern BQ = Pattern.compile("^>\\s?");
    private static final Pattern HEAD = Pattern.compile("^(#{1,3})\\s+(.*)$");
    private static final Pattern CODE = Pattern.compile("`([^`\\n]+)`");
    private static final Pattern BOLD = Pattern.compile("\\*\\*([^*\\n]+)\\*\\*");
    private static final Pattern ITALIC = Pattern.compile("(^|[^*])\\*([^*\\n]+)\\*");
    private static final Pattern LINK = Pattern.compile("\\[([^\\]\\n]+)]\\((https?://[^\\s)]+)\\)");
    private static final Pattern HOLE = Pattern.compile("\u0000(\\d+)\u0000");

    private Markdown() {}

    public static String toHtml(String src) {
        if (src == null) return "";
        String[] lines = src.replace("\r", "").replace("\u0000", "").split("\n", -1);
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < lines.length) {
            String l = lines[i];
            if (blank(l)) { i++; continue; }
            if (l.startsWith("```")) {
                StringBuilder code = new StringBuilder();
                i++;
                while (i < lines.length && !lines[i].startsWith("```")) { if (code.length() > 0) code.append('\n'); code.append(lines[i++]); }
                i++;
                out.append("<pre><code>").append(Text.escape(code)).append("</code></pre>");
                continue;
            }
            Matcher h = HEAD.matcher(l);
            if (h.matches()) {
                int n = h.group(1).length() + 1;
                out.append("<h").append(n).append('>').append(inline(h.group(2))).append("</h").append(n).append('>');
                i++;
                continue;
            }
            if (BQ.matcher(l).find()) {
                List<String> q = new ArrayList<>();
                while (i < lines.length && BQ.matcher(lines[i]).find()) q.add(inline(BQ.matcher(lines[i++]).replaceFirst("")));
                out.append("<blockquote><p>").append(String.join("<br>", q)).append("</p></blockquote>");
                continue;
            }
            if (UL.matcher(l).find()) { i = list(out, lines, i, UL, "ul"); continue; }
            if (OL.matcher(l).find()) { i = list(out, lines, i, OL, "ol"); continue; }
            List<String> para = new ArrayList<>();
            while (i < lines.length && !blank(lines[i]) && (para.isEmpty() || !special(lines[i]))) para.add(inline(lines[i++]));
            out.append("<p>").append(String.join("<br>", para)).append("</p>");
        }
        return out.toString();
    }

    private static int list(StringBuilder out, String[] lines, int i, Pattern marker, String tag) {
        out.append('<').append(tag).append('>');
        while (i < lines.length && marker.matcher(lines[i]).find())
            out.append("<li>").append(inline(marker.matcher(lines[i++]).replaceFirst(""))).append("</li>");
        out.append("</").append(tag).append('>');
        return i;
    }

    private static boolean blank(String l) { return l.strip().isEmpty(); }

    private static boolean special(String l) {
        return l.startsWith("```") || HEAD.matcher(l).matches() || BQ.matcher(l).find() || UL.matcher(l).find() || OL.matcher(l).find();
    }

    private static String inline(String s) {
        List<String> codes = new ArrayList<>();
        Matcher m = CODE.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) { codes.add(m.group(1)); m.appendReplacement(sb, Matcher.quoteReplacement("\u0000" + (codes.size() - 1) + "\u0000")); }
        m.appendTail(sb);
        String t = Text.escape(sb.toString());
        t = BOLD.matcher(t).replaceAll("<strong>$1</strong>");
        t = ITALIC.matcher(t).replaceAll("$1<em>$2</em>");
        t = LINK.matcher(t).replaceAll("<a href=\"$2\" target=\"_blank\" rel=\"noopener noreferrer\">$1</a>");
        Matcher r = HOLE.matcher(t);
        StringBuilder res = new StringBuilder();
        while (r.find()) r.appendReplacement(res, Matcher.quoteReplacement("<code>" + Text.escape(codes.get(Integer.parseInt(r.group(1)))) + "</code>"));
        r.appendTail(res);
        return res.toString();
    }
}

package com.tap.util;

import java.util.Locale;

/** Generated decorative art (inline SVG) for posts without a cover image, and for the home hero. */
public final class CoverArt {
    private static String hero;

    private CoverArt() {}

    private static final class Rnd {
        long s;
        Rnd(long seed) { s = seed; }
        double next() { s = (s * 16807L) % 2147483647L; return s / 2147483647.0; }
    }

    public static String svg(long id, String cls) {
        Rnd r = new Rnd(((id * 9301 + 49297) % 233280) + 1);
        StringBuilder g = new StringBuilder();
        int n = 16 + (int) Math.floor(r.next() * 8);
        for (int i = 0; i < n; i++) {
            double x = r.next() * 640, y = r.next() * 360, len = 90 + r.next() * 240;
            g.append(String.format(Locale.ROOT, "<line x1=\"%.0f\" y1=\"%.0f\" x2=\"%.0f\" y2=\"%.0f\" style=\"stroke:var(--white)\" stroke-opacity=\"%.2f\" stroke-width=\"%.1f\" stroke-linecap=\"round\"/>",
                    x, y, x + len * .82, y + len * .58, .06 + r.next() * .42, 2 + r.next() * 4));
        }
        int qx = 36 + (int) Math.floor(r.next() * 5) * 112, qy = 36 + (int) Math.floor(r.next() * 2) * 200;
        g.append("<rect x=\"").append(qx).append("\" y=\"").append(qy).append("\" width=\"44\" height=\"44\" fill=\"#FFD11A\"/>")
         .append("<rect x=\"").append(qx + 52).append("\" y=\"").append(qy).append("\" width=\"44\" height=\"44\" style=\"fill:var(--icon)\"/>")
         .append("<rect x=\"").append(qx).append("\" y=\"").append(qy + 52).append("\" width=\"44\" height=\"44\" style=\"fill:var(--icon)\"/>");
        return "<svg class=\"" + Text.escape(cls) + "\" viewBox=\"0 0 640 360\" preserveAspectRatio=\"xMidYMid slice\" role=\"img\" aria-label=\"Decorative cover\">"
                + "<rect width=\"640\" height=\"360\" style=\"fill:var(--surface)\"/>" + g + "</svg>";
    }

    /** Diagonal streaks for the hero panel (built once, then reused). */
    public static synchronized String heroStreaks() {
        if (hero == null) {
            Rnd r = new Rnd(7);
            StringBuilder h = new StringBuilder();
            for (int i = 0; i < 64; i++)
                h.append(String.format(Locale.ROOT, "<i style=\"left:%.1f%%;top:%.1f%%;width:%.1f%%;opacity:%.2f\"></i>",
                        8 + r.next() * 62, 6 + r.next() * 78, 14 + r.next() * 36, .12 + r.next() * .7));
            hero = h.toString();
        }
        return hero;
    }
}

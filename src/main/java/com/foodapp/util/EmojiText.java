package com.foodapp.util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fixes the "square box" (tofu) problem with emoji in Java Swing.
 * <p>
 * Swing draws a component's text using a single AWT {@link Font}. Fonts
 * like "Segoe UI" don't contain glyphs for emoji such as 🍽️ or 🛒, and
 * unlike a browser, Swing does NOT automatically fall back to another
 * font for the missing characters — it just draws an empty box.
 * <p>
 * The fix: wrap the label text in simple HTML (which JLabel/JButton/etc.
 * already know how to render) and mark just the emoji characters with a
 * font-family that ships with real emoji glyphs on the current OS
 * (Segoe UI Emoji on Windows, Apple Color Emoji on macOS, Noto Color
 * Emoji on most Linux distros). Everything else keeps using the app's
 * normal theme font.
 */
public final class EmojiText {

    // Matches emoji code points, variation selectors and ZWJ joiners
    // used to build multi-part emoji (e.g. the "plate with cutlery" 🍽️).
    private static final Pattern EMOJI_RUN = Pattern.compile(
            "[\\x{2190}-\\x{21FF}\\x{2300}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{1F000}-\\x{1FFFF}\\uFE0F\\u200D]+");

    /** Public so components (e.g. a raw JTextField that can't render HTML) can use it directly. */
    public static final String EMOJI_FONT_FAMILY = pickEmojiFont();

    private static String pickEmojiFont() {
        String[] candidates = {"Segoe UI Emoji", "Noto Color Emoji", "Apple Color Emoji", "Noto Emoji", "Symbola"};
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String c : candidates) {
            if (installed.contains(c)) return c;
        }
        // Last resort: still better than nothing on a machine with no emoji font
        return "Dialog";
    }

    /**
     * Converts plain text that may contain emoji into an HTML string ready
     * for setText() on a JLabel / JButton / JRadioButton / JCheckBox, using
     * {@code baseFont} for normal text and the detected emoji font for the
     * emoji runs.
     */
    public static String html(String rawText, Font baseFont) {
        return html(rawText, baseFont.getFamily(), baseFont.getSize());
    }

    public static String html(String rawText, String baseFontFamily, int sizePt) {
        StringBuilder out = new StringBuilder();
        out.append("<html><body style='font-family:").append(baseFontFamily)
           .append(";font-size:").append(sizePt).append("pt;white-space:nowrap;'>");

        Matcher m = EMOJI_RUN.matcher(rawText);
        int last = 0;
        while (m.find()) {
            appendEscaped(out, rawText.substring(last, m.start()));
            out.append("<span style='font-family:").append(EMOJI_FONT_FAMILY).append(";'>");
            appendEscaped(out, m.group());
            out.append("</span>");
            last = m.end();
        }
        appendEscaped(out, rawText.substring(last));
        out.append("</body></html>");
        return out.toString();
    }

    private static void appendEscaped(StringBuilder out, String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                default: out.append(c);
            }
        }
    }

    private EmojiText() { }
}

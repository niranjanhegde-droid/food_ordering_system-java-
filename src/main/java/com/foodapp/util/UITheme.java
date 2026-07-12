package com.foodapp.util;

import java.awt.Color;
import java.awt.Font;

/** Centralised color palette & typography so every screen looks consistent. */
public class UITheme {

    // ---- Brand palette (warm red/orange, food-delivery style) ----
    public static final Color PRIMARY        = new Color(0xE23744); // Zomato-ish red
    public static final Color PRIMARY_DARK   = new Color(0xC22A36);
    public static final Color ACCENT         = new Color(0xFC8019); // Swiggy-ish orange
    public static final Color SUCCESS        = new Color(0x2E7D32);
    public static final Color WARNING        = new Color(0xF2A93B);
    public static final Color DANGER         = new Color(0xD32F2F);

    public static final Color BACKGROUND     = new Color(0xF7F7F9);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER         = new Color(0xE6E6EA);

    public static final Color TEXT_PRIMARY   = new Color(0x2D2D2D);
    public static final Color TEXT_SECONDARY = new Color(0x7A7A7A);
    public static final Color TEXT_ON_PRIMARY = Color.WHITE;

    // ---- Typography ----
    public static final String FONT_FAMILY = "Segoe UI";

    public static Font h1()   { return new Font(FONT_FAMILY, Font.BOLD, 28); }
    public static Font h2()   { return new Font(FONT_FAMILY, Font.BOLD, 20); }
    public static Font h3()   { return new Font(FONT_FAMILY, Font.BOLD, 16); }
    public static Font body() { return new Font(FONT_FAMILY, Font.PLAIN, 14); }
    public static Font small(){ return new Font(FONT_FAMILY, Font.PLAIN, 12); }
    public static Font bold() { return new Font(FONT_FAMILY, Font.BOLD, 14); }

    private UITheme() { }
}

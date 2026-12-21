package com.bodyweightplanner.ui.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Pusat token desain (warna, tipografi, FlatLaf setup, dan helper format)
 * agar seluruh komponen UI Bodyweight Planner tampil konsisten dan modern.
 */
public final class AppTheme {

    // Palette utama: Slate (sidebar/teks) + Emerald (brand kebugaran/nutrisi)
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);         // #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);      // #1E293B
    public static final Color SIDEBAR_DIVIDER = new Color(51, 65, 85);    // #334155
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);    // #CBD5E1
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184);   // #94A3B8

    public static final Color PRIMARY = new Color(5, 150, 105);           // #059669 Emerald 600
    public static final Color PRIMARY_HOVER = new Color(4, 120, 87);      // #047857 Emerald 700
    public static final Color PRIMARY_SOFT = new Color(209, 250, 229);    // #D1FAE5 Emerald 100

    public static final Color ACCENT_BLUE = new Color(2, 132, 199);       // #0284C7 Sky 600
    public static final Color ACCENT_BLUE_SOFT = new Color(224, 242, 254);// #E0F2FE Sky 100

    public static final Color ACCENT_AMBER = new Color(217, 119, 6);      // #D97706 Amber 600
    public static final Color ACCENT_AMBER_SOFT = new Color(254, 243, 199);// #FEF3C7 Amber 100

    public static final Color DANGER = new Color(220, 38, 38);            // #DC2626 Red 600
    public static final Color DANGER_HOVER = new Color(185, 28, 28);      // #B91C1C Red 700
    public static final Color DANGER_SOFT = new Color(254, 226, 226);     // #FEE2E2 Red 100

    public static final Color BG_APP = new Color(241, 245, 249);          // #F1F5F9 Slate 100
    public static final Color BG_CARD = Color.WHITE;                      // #FFFFFF
    public static final Color BG_ROW_ALT = new Color(248, 250, 252);      // #F8FAFC Slate 50
    public static final Color BG_HEADER = new Color(241, 245, 249);       // #F1F5F9

    public static final Color BORDER = new Color(226, 232, 240);          // #E2E8F0 Slate 200
    public static final Color BORDER_STRONG = new Color(203, 213, 225);   // #CBD5E1 Slate 300

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);       // #0F172A Slate 900
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);    // #475569 Slate 600
    public static final Color TEXT_MUTED = new Color(100, 116, 139);      // #64748B Slate 500

    public static final int CARD_RADIUS = 12;
    public static final int BUTTON_RADIUS = 8;

    private static final String FONT_FAMILY = pickFontFamily();
    public static final Font FONT_BRAND = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_TINY = new Font(FONT_FAMILY, Font.PLAIN, 11);

    private static final NumberFormat RUPIAH_FORMAT =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    private AppTheme() {
    }

    /**
     * Mengaktifkan Look & Feel open-source FlatLaf dengan kustomisasi token tema.
     */
    public static void setup() {
        try {
            FlatLightLaf.setup();
        } catch (Exception ignored) {
            // Gunakan default Look & Feel jika FlatLaf gagal dimuat
        }

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ProgressBar.arc", 999);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.showButtons", false);

        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("Component.borderColor", BORDER_STRONG);
        UIManager.put("Component.focusWidth", 1);

        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("TabbedPane.selectedBackground", BG_CARD);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("TabbedPane.hoverColor", BG_ROW_ALT);

        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", PRIMARY_SOFT);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("TableHeader.background", BG_HEADER);
        UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("TableHeader.height", 36);
        UIManager.put("TableHeader.separatorColor", BORDER);
    }

    public static String formatRupiah(double amount) {
        long rounded = Math.round(amount);
        if (rounded < 0) {
            return "-Rp " + RUPIAH_FORMAT.format(Math.abs(rounded));
        }
        return "Rp " + RUPIAH_FORMAT.format(rounded);
    }

    public static String toTitleCase(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        String lower = text.trim().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public static String getTodayIndonesianName() {
        DayOfWeek day = LocalDate.now().getDayOfWeek();
        switch (day) {
            case MONDAY:
                return "Senin";
            case TUESDAY:
                return "Selasa";
            case WEDNESDAY:
                return "Rabu";
            case THURSDAY:
                return "Kamis";
            case FRIDAY:
                return "Jumat";
            case SATURDAY:
                return "Sabtu";
            default:
                return "Minggu";
        }
    }

    private static String pickFontFamily() {
        String[] preferred = {"Segoe UI", "Inter", "SansSerif"};
        java.awt.GraphicsEnvironment ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] available = ge.getAvailableFontFamilyNames();
        for (String candidate : preferred) {
            for (String f : available) {
                if (f.equalsIgnoreCase(candidate)) {
                    return f;
                }
            }
        }
        return "SansSerif";
    }
}

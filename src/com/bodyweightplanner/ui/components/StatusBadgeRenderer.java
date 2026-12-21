package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Renderer sel JTable reusable untuk menampilkan label status / goal / level
 * dalam bentuk pill badge berwarna.
 */
public class StatusBadgeRenderer extends JLabel implements TableCellRenderer {

    private Color pillBg = AppTheme.BG_APP;
    private Color pillFg = AppTheme.TEXT_SECONDARY;
    private boolean rowSelected = false;

    public StatusBadgeRenderer() {
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(AppTheme.FONT_SMALL_BOLD);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        String text = value == null ? "" : value.toString().trim();
        setText(text);
        rowSelected = isSelected;

        String upper = text.toUpperCase();
        if (upper.equals("SELESAI") || upper.equals("AMAN") || upper.equals("PEMULA")) {
            pillBg = AppTheme.PRIMARY_SOFT;
            pillFg = AppTheme.PRIMARY_HOVER;
        } else if (upper.equals("OVER BUDGET") || upper.equals("LANJUTAN")) {
            pillBg = AppTheme.DANGER_SOFT;
            pillFg = AppTheme.DANGER;
        } else if (upper.equals("BELUM") || upper.equals("MENENGAH") || upper.equals("CUTTING")) {
            pillBg = AppTheme.ACCENT_AMBER_SOFT;
            pillFg = AppTheme.ACCENT_AMBER;
        } else if (upper.equals("BULKING") || upper.equals("MAINTAIN")) {
            pillBg = AppTheme.ACCENT_BLUE_SOFT;
            pillFg = AppTheme.ACCENT_BLUE;
        } else {
            pillBg = AppTheme.BG_APP;
            pillFg = AppTheme.TEXT_SECONDARY;
        }

        if (isSelected) {
            setBackground(table.getSelectionBackground());
        } else {
            setBackground(row % 2 == 0 ? AppTheme.BG_CARD : AppTheme.BG_ROW_ALT);
        }

        setForeground(pillFg);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        int pillW = Math.min(getWidth() - 10, Math.max(76, getFontMetrics(getFont()).stringWidth(getText()) + 24));
        int pillH = 22;
        int x = (getWidth() - pillW) / 2;
        int y = (getHeight() - pillH) / 2;

        g2.setColor(pillBg);
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);
        g2.dispose();

        super.paintComponent(g);
    }
}

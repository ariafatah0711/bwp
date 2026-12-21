package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.LayoutManager;

/**
 * Factory helper untuk membangun tombol, tabel, header halaman, dan dialog
 * validasi dengan gaya visual konsisten di seluruh aplikasi.
 */
public final class UIHelper {

    private UIHelper() {
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_SMALL_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppTheme.PRIMARY);
        btn.putClientProperty("FlatLaf.style",
                "background: #059669; hoverBackground: #047857; pressedBackground: #065F46; "
                        + "foreground: #FFFFFF; borderWidth: 0; arc: 10; margin: 7,16,7,16");
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_SMALL_BOLD);
        btn.setForeground(AppTheme.TEXT_PRIMARY);
        btn.setBackground(AppTheme.BG_CARD);
        btn.putClientProperty("FlatLaf.style",
                "background: #FFFFFF; hoverBackground: #F1F5F9; pressedBackground: #E2E8F0; "
                        + "foreground: #0F172A; borderColor: #CBD5E1; borderWidth: 1; arc: 10; margin: 7,14,7,14");
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_SMALL_BOLD);
        btn.setForeground(AppTheme.DANGER);
        btn.setBackground(AppTheme.DANGER_SOFT);
        btn.putClientProperty("FlatLaf.style",
                "background: #FEE2E2; hoverBackground: #FECACA; pressedBackground: #FCA5A5; "
                        + "foreground: #DC2626; borderColor: #FCA5A5; borderWidth: 1; arc: 10; margin: 7,14,7,14");
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel createPagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(AppTheme.BG_APP);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        return panel;
    }

    public static JPanel createPageHeader(String title, JLabel subtitleLabel) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(AppTheme.TEXT_PRIMARY);

        subtitleLabel.setFont(AppTheme.FONT_BODY);
        subtitleLabel.setForeground(AppTheme.TEXT_MUTED);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitleLabel);
        return header;
    }

    public static RoundedPanel createCard(LayoutManager layout) {
        RoundedPanel card = new RoundedPanel(layout);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        return card;
    }

    public static void styleTable(JTable table) {
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(AppTheme.BORDER);
        table.setFillsViewportHeight(true);
        table.setBackground(AppTheme.BG_CARD);
        table.setForeground(AppTheme.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(AppTheme.PRIMARY_SOFT);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer stripedRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                c.setFont(AppTheme.FONT_BODY);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? AppTheme.BG_CARD : AppTheme.BG_ROW_ALT);
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, stripedRenderer);
        table.setDefaultRenderer(String.class, stripedRenderer);
        table.setDefaultRenderer(Integer.class, stripedRenderer);
    }

    public static JScrollPane wrapTable(JTable table) {
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1, true));
        return scroll;
    }

    public static void addGridField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, Component input) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    public static double parsePositiveDouble(String raw, String field) {
        try {
            double val = Double.parseDouble(raw.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(field + " harus lebih dari 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa angka yang valid.");
        }
    }

    public static double parseNonNegativeDouble(String raw, String field) {
        try {
            double val = Double.parseDouble(raw.trim());
            if (val < 0) {
                throw new IllegalArgumentException(field + " tidak boleh negatif.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa angka yang valid.");
        }
    }

    public static int parsePositiveInt(String raw, String field) {
        try {
            int val = Integer.parseInt(raw.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(field + " harus berupa bilangan bulat > 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa bilangan bulat yang valid.");
        }
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarn(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }
}

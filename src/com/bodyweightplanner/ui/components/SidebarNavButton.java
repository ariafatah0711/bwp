package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tombol navigasi sidebar custom dengan state active/hover yang konsisten
 * di semua OS (tidak tertimpa Windows Look & Feel).
 */
public class SidebarNavButton extends JButton {

    private boolean active = false;
    private boolean hovered = false;

    public SidebarNavButton(String text) {
        super(text);
        setFont(AppTheme.FONT_BODY_BOLD);
        setForeground(AppTheme.SIDEBAR_TEXT);
        setHorizontalAlignment(SwingConstants.LEFT);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        setPreferredSize(new Dimension(210, 40));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? Color.WHITE : AppTheme.SIDEBAR_TEXT);
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (active) {
            g2.setColor(AppTheme.PRIMARY);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        } else if (hovered) {
            g2.setColor(AppTheme.SIDEBAR_HOVER);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}

package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Komponen panel kartu modern dengan sudut membulat, border tipis opsional,
 * dan aksen garis warna opsional (kiri/atas).
 */
public class RoundedPanel extends JPanel {

    private int cornerRadius = AppTheme.CARD_RADIUS;
    private Color borderColor = AppTheme.BORDER;
    private Color accentColor = null;
    private int accentThickness = 4;
    private boolean accentLeft = false;

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(AppTheme.BG_CARD);
    }

    public RoundedPanel() {
        this(null);
    }

    public RoundedPanel withCornerRadius(int radius) {
        this.cornerRadius = radius;
        return this;
    }

    public RoundedPanel withBorderColor(Color color) {
        this.borderColor = color;
        return this;
    }

    public RoundedPanel withTopAccent(Color color) {
        this.accentColor = color;
        this.accentLeft = false;
        return this;
    }

    public RoundedPanel withLeftAccent(Color color) {
        this.accentColor = color;
        this.accentLeft = true;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D rect = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, cornerRadius, cornerRadius);

        g2.setColor(getBackground());
        g2.fill(rect);

        if (accentColor != null) {
            g2.setClip(rect);
            g2.setColor(accentColor);
            if (accentLeft) {
                g2.fillRect(0, 0, accentThickness, h);
            } else {
                g2.fillRect(0, 0, w, accentThickness);
            }
            g2.setClip(null);
        }

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(rect);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}

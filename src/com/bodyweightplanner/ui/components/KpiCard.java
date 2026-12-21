package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Kartu KPI reusable untuk halaman Dashboard dengan aksen warna, nilai besar,
 * subtitle, dan progress bar visual.
 */
public class KpiCard extends RoundedPanel {

    private final JLabel valueLabel;
    private final JLabel subLabel;
    private final JProgressBar progressBar;

    public KpiCard(String title, Color accentColor) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(18, 18, 16, 18));
        withTopAccent(accentColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_SMALL_BOLD);
        titleLabel.setForeground(AppTheme.TEXT_MUTED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel = new JLabel("-");
        valueLabel.setFont(AppTheme.FONT_KPI);
        valueLabel.setForeground(AppTheme.TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel = new JLabel("-");
        subLabel.setFont(AppTheme.FONT_SMALL);
        subLabel.setForeground(AppTheme.TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setForeground(accentColor);
        progressBar.setBackground(AppTheme.BG_APP);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 7));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(titleLabel);
        add(Box.createVerticalStrut(8));
        add(valueLabel);
        add(Box.createVerticalStrut(10));
        add(progressBar);
        add(Box.createVerticalStrut(6));
        add(subLabel);
    }

    public void updateMetric(String value, String subtitle, Color valueColor, int progressPercent, Color barColor) {
        valueLabel.setText(value);
        valueLabel.setForeground(valueColor);
        subLabel.setText(subtitle);
        progressBar.setValue(Math.max(0, Math.min(100, progressPercent)));
        progressBar.setForeground(barColor);
    }
}

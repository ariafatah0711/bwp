package com.bodyweightplanner.ui.components;

import com.bodyweightplanner.ui.theme.AppTheme;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Banner peringatan / informasi inline dengan aksen garis kiri.
 */
public class AlertBanner extends RoundedPanel {

    private final JLabel messageLabel;

    public AlertBanner(String message, Color accentColor, Color bgColor) {
        super(new BorderLayout());
        setBackground(bgColor);
        withCornerRadius(8);
        withBorderColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 70));
        withLeftAccent(accentColor);
        setBorder(new EmptyBorder(10, 16, 10, 14));

        messageLabel = new JLabel(message);
        messageLabel.setFont(AppTheme.FONT_SMALL_BOLD);
        messageLabel.setForeground(accentColor);
        add(messageLabel, BorderLayout.CENTER);
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }
}

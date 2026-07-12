package com.foodapp.util;

import javax.swing.*;
import java.awt.*;

/** A JPanel with rounded corners and an optional drop shadow, used for "card" UI elements. */
public class RoundedPanel extends JPanel {

    private final int cornerRadius;
    private Color backgroundColorOverride = UITheme.CARD_BG;
    private Color borderColor = UITheme.BORDER;

    public RoundedPanel(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    public void setCardBackground(Color c) { this.backgroundColorOverride = c; repaint(); }
    public void setBorderColor(Color c) { this.borderColor = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColorOverride);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(g);
    }
}

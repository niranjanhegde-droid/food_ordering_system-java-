package com.foodapp.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** A JTextField styled with rounded corners and a placeholder (ghost) text. */
public class RoundedTextField extends JTextField {

    private final String placeholder;

    public RoundedTextField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(UITheme.body());
        setBorder(new EmptyBorder(10, 14, 10, 14));
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(isFocusOwner() ? UITheme.PRIMARY : UITheme.BORDER);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null && !isFocusOwner()) {
            Graphics2D pg = (Graphics2D) g.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pg.setColor(UITheme.TEXT_SECONDARY);
            pg.setFont(getFont());
            FontMetrics fm = pg.getFontMetrics();
            pg.drawString(placeholder, 14, (getHeight() + fm.getAscent()) / 2 - 2);
            pg.dispose();
        }
    }

    @Override
    public void repaint() { super.repaint(); }
}

package com.foodapp.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** A flat, rounded, modern-styled JButton with hover/press color feedback. */
public class RoundedButton extends JButton {

    private Color baseColor;
    private Color hoverColor;
    private Color pressColor;
    private Color textColor;
    private int cornerRadius = 10;
    private boolean hovering = false;
    private boolean pressing = false;

    public RoundedButton(String text) {
        this(text, UITheme.PRIMARY, UITheme.PRIMARY_DARK, UITheme.TEXT_ON_PRIMARY);
    }

    public RoundedButton(String text, Color base, Color hover, Color textColor) {
        super(text);
        this.baseColor = base;
        this.hoverColor = hover;
        this.pressColor = hover.darker();
        this.textColor = textColor;
        setFont(UITheme.bold());
        setForeground(textColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 22, 10, 22));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hovering = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressing = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e){ pressing = false; repaint(); }
        });
    }

    public void setCornerRadius(int r) { this.cornerRadius = r; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = isEnabled() ? (pressing ? pressColor : (hovering ? hoverColor : baseColor))
                                  : new Color(0xBDBDBD);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(g);
    }
}

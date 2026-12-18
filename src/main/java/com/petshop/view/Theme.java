package com.petshop.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class Theme {
    // Palet warna modern & kalem
    public static final Color BG       = new Color(244, 247, 245); // #F4F7F5
    public static final Color CREAM    = BG;
    public static final Color WHITE    = Color.WHITE;
    public static final Color SIDEBAR  = new Color(235, 242, 238); // #EBF2EE
    public static final Color MINT     = new Color(220, 235, 227);
    public static final Color PRIMARY  = new Color(30, 86, 65);    // #1E5641
    public static final Color GREEN    = PRIMARY;
    public static final Color ACCENT   = new Color(232, 152, 94);  // #E8985E
    public static final Color ORANGE   = ACCENT;
    public static final Color DARK     = new Color(28, 43, 37);
    public static final Color TEXT     = DARK;                     // untuk LoginFrame
    public static final Color MUTED    = new Color(102, 118, 111);
    public static final Color BORDER   = new Color(216, 227, 221); // #D8E3DD

    // Font bersih & proporsional
    public static final Font TITLE     = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font H2        = new Font("Segoe UI", Font.BOLD, 17); // untuk MainFrame
    public static final Font SUBTITLE  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font KPI_NUM   = new Font("Segoe UI", Font.BOLD, 22);

    private Theme() {}

    public static Border cardBorder() {
        return new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        );
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(cardBorder());
        return p;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SUBTITLE);
        l.setForeground(DARK);
        return l;
    }

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY_BOLD);
        b.setBackground(PRIMARY);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setBackground(WHITE);
        b.setForeground(DARK);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return b;
    }

    public static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(DARK);
        b.setBackground(SIDEBAR);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(200, 34));
        b.setPreferredSize(new Dimension(200, 34));
        b.setBorder(new EmptyBorder(6, 12, 6, 10));
        return b;
    }
}
package com.kamusgimmick.ui;

import com.kamusgimmick.model.KamusEntry;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/** Kartu hasil terjemahan dengan efek kaca transparan (glassmorphism). */
public final class ResultCard extends JPanel {
    private final boolean compact;
    private final boolean special;

    public ResultCard(KamusEntry entry, String direction, boolean compact, String gimmickLabel) {
        this.compact = compact;
        this.special = gimmickLabel != null && !gimmickLabel.isEmpty();
        setLayout(new BorderLayout(6, 4));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(compact ? 10 : 14, 16, compact ? 10 : 14, 16));

        JPanel head = new JPanel(new BorderLayout(8, 2));
        head.setOpaque(false);
        int size = compact ? 14 : 17;
        JLabel words = new JLabel("<html><b style='font-size:" + size + "px;color:#FFFFFF'>"
                + escape(entry.indonesia()) + "</b> <font color='#93C5FD'>&rarr;</font> "
                + "<b style='font-size:" + size + "px;color:#60A5FA'>"
                + escape(entry.inggris()) + "</b></html>");
        head.add(words, BorderLayout.WEST);
        add(head, BorderLayout.NORTH);

        if (!compact) {
            JPanel body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setOpaque(false);
            JTextArea definisi = area("Definisi: " + entry.definisi(), false);
            body.add(definisi);
            if (!entry.contoh().isEmpty()) {
                body.add(javax.swing.Box.createVerticalStrut(8));
                body.add(area("Contoh: " + entry.contoh(), true));
            }
            add(body, BorderLayout.CENTER);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        footer.setOpaque(false);
        JLabel badge = new JLabel(entry.jenis());
        badge.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        badge.setForeground(new Color(0xDBEAFE));
        badge.setOpaque(true);
        badge.setBackground(new Color(59, 130, 246, 90));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        footer.add(badge);
        if (direction != null && !direction.isEmpty()) {
            footer.add(small(direction, new Color(0xCBD5E1)));
        }
        if (gimmickLabel != null && !gimmickLabel.isEmpty()) {
            JLabel g = small("★ Gimmick: " + gimmickLabel, new Color(0xFDE68A));
            g.setOpaque(true);
            g.setBackground(new Color(217, 119, 6, 90));
            g.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            footer.add(g);
        }
        add(footer, BorderLayout.SOUTH);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int radius = 18;

        // Lapisan kaca semi-transparan
        int alphaTop = compact ? 30 : 50;
        int alphaBottom = compact ? 15 : 22;
        GradientPaint glassGrad = new GradientPaint(
                0, 0, new Color(255, 255, 255, alphaTop),
                width, height, new Color(255, 255, 255, alphaBottom)
        );
        g2.setPaint(glassGrad);
        g2.fillRoundRect(0, 0, width - 1, height - 1, radius, radius);

        // Kartu special memakai garis pelangi sebagai penanda item gimmick.
        if (special) {
            g2.setStroke(new BasicStroke(2.2f));
            Color[] rainbow = {
                    new Color(0xEF4444), new Color(0xF97316), new Color(0xFACC15),
                    new Color(0x22C55E), new Color(0x38BDF8), new Color(0xA855F7)
            };
            int segmentWidth = Math.max(1, (width - 1) / rainbow.length);
            for (int i = 0; i < rainbow.length; i++) {
                g2.setColor(rainbow[i]);
                int x1 = i * segmentWidth;
                int x2 = i == rainbow.length - 1 ? width - 1 : (i + 1) * segmentWidth;
                g2.drawLine(x1, 0, x2, 0);
                g2.drawLine(x1, height - 1, x2, height - 1);
            }
        } else {
            g2.setColor(new Color(255, 255, 255, compact ? 60 : 105));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);
        }

        g2.dispose();
        super.paintComponent(g);
    }

    private static JTextArea area(String text, boolean italic) {
        JTextArea area = new JTextArea(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setColumns(46);
        area.setRows(2);
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        area.setFont(italic ? font.deriveFont(Font.ITALIC) : font);
        area.setForeground(italic ? new Color(0xCBD5E1) : new Color(0xF1F5F9));
        area.setBorder(BorderFactory.createEmptyBorder(4, 0, 3, 0));
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, area.getPreferredSize().height));
        return area;
    }

    private static JLabel small(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        label.setForeground(color);
        return label;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
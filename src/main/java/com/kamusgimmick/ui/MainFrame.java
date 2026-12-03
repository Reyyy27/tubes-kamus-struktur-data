package com.kamusgimmick.ui;

import com.kamusgimmick.data.KamusRepository;
import com.kamusgimmick.data.RedBlackTree;
import com.kamusgimmick.gimmick.GimmickRegistry;
import com.kamusgimmick.gimmick.GimmickScene;
import com.kamusgimmick.model.KamusEntry;
import com.kamusgimmick.model.SearchResult;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Jendela utama: tampilan awal ala Google, hasil + efek gimmick setelah mencari. */
public final class MainFrame extends JFrame {
    private static final String PLACEHOLDER = "Cari kata Indonesia atau Inggris...";

    private final KamusRepository repo;
    private final JTextField field = new JTextField();
    private final JPanel suggestions = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
    private final JPanel homeFieldHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    private final JPanel resultFieldHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JPanel homeSuggestions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    private final JPanel resultSuggestions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JPanel results = new JPanel();
    private final JPanel homeResults = new JPanel();
    private final JScrollPane homeResultScroll = new JScrollPane(homeResults);
    private final JScrollPane resultScroll;
    private final GimmickOverlay overlay = new GimmickOverlay();
    private final JLabel status = new JLabel("Kamus Indonesia ⇄ Inggris  •  ketik kata lalu tekan ENTER");

    private final JPanel topCards = new JPanel(new CardLayout());
    private final JPanel centerCards = new JPanel(new CardLayout());
    private Supplier<GimmickScene> lastGimmick;
    private JButton ulangiButton;
    private JButton homeUlangiButton;
    private boolean settingText;

    public MainFrame() throws IOException {
        repo = new KamusRepository();

        JLayeredPane layer = new JLayeredPane();
        setContentPane(layer);

        // Background utama dengan gradasi warna modern (biru tua -> ungu)
        JPanel page = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0x0F172A),
                        getWidth(), getHeight(), new Color(0x312E81)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        layer.add(page, Integer.valueOf(0));
        overlay.setBounds(0, 0, 1000, 660);
        layer.add(overlay, Integer.valueOf(1));

        layer.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Dimension size = layer.getSize();
                page.setBounds(0, 0, size.width, size.height);
                overlay.setBounds(0, 0, size.width, size.height);
            }
        });
        page.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                overlay.dismiss();
            }
        });

        setTitle(repo.judul() + "  |  KamusNORMAL v" + repo.versi());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 560));
        setSize(1000, 660);
        setLocationRelativeTo(null);

        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setOpaque(false);
        results.setBorder(BorderFactory.createEmptyBorder(8, 4, 24, 4));

        homeResults.setLayout(new BoxLayout(homeResults, BoxLayout.Y_AXIS));
        homeResults.setOpaque(false);
        homeResults.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        homeResultScroll.setPreferredSize(new Dimension(820, 150));
        homeResultScroll.setMaximumSize(new Dimension(820, 150));
        homeResultScroll.setBorder(null);
        homeResultScroll.setOpaque(false);
        homeResultScroll.getViewport().setOpaque(false);
        homeResultScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        homeResultScroll.getVerticalScrollBar().setUnitIncrement(16);
        homeResultScroll.setVisible(false);

        JPanel wrap = new JPanel(null) {
            @Override
            public void doLayout() {
                Dimension size = getSize();
                int width = Math.min(820, size.width - 48);
                results.setBounds(Math.max(0, (size.width - width) / 2), 0, width, size.height);
            }
        };
        wrap.setOpaque(false);
        wrap.add(results);
        resultScroll = new JScrollPane(wrap);
        resultScroll.setBorder(null);
        resultScroll.setOpaque(false);
        resultScroll.getViewport().setOpaque(false);
        resultScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        resultScroll.getVerticalScrollBar().setUnitIncrement(16);

        topCards.setOpaque(false);
        topCards.add(homeTop(), "home");
        topCards.add(resultTop(), "results");
        centerCards.setOpaque(false);
        centerCards.add(homeCenter(), "home");
        centerCards.add(resultScroll, "results");

        JPanel statusBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 40)));
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        status.setForeground(new Color(0xCBD5E1));
        status.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        JLabel count = new JLabel(repo.jumlahEnt() + " entri  •  v" + repo.versi());
        count.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        count.setForeground(new Color(0x94A3B8));
        count.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        statusBar.add(status, BorderLayout.WEST);
        statusBar.add(count, BorderLayout.EAST);

        page.add(topCards, BorderLayout.NORTH);
        page.add(centerCards, BorderLayout.CENTER);
        page.add(statusBar, BorderLayout.SOUTH);

        suggestions.setOpaque(false);
        setupField();
        homeFieldHolder.add(field);
        homeSuggestions.add(suggestions);
        setMode(false);
    }

    private JPanel homeTop() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        panel.setOpaque(false);
        return panel;
    }

    private JPanel resultTop() {
        JPanel panel = new JPanel(new BorderLayout(12, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 40)),
                BorderFactory.createEmptyBorder(12, 20, 8, 20)
        ));

        JLabel brand = new JLabel("KamusNORMAL");
        brand.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        brand.setForeground(Color.WHITE);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.setOpaque(false);
        resultFieldHolder.setOpaque(false);
        row.add(resultFieldHolder);

        JButton cari = new JButton("Cari");
        style(cari, new Color(0x3B82F6));
        cari.addActionListener(e -> search());
        row.add(cari);

        JButton acak = new JButton("Kata Acak");
        style(acak, new Color(0x14B8A6));
        acak.addActionListener(e -> randomSearch());
        row.add(acak);

        ulangiButton = new JButton("Ulangi efek");
        style(ulangiButton, new Color(0x8B5CF6));
        ulangiButton.setVisible(false);
        ulangiButton.addActionListener(e -> replayGimmick());
        row.add(ulangiButton);

        JButton beranda = new JButton("Beranda");
        style(beranda, new Color(0x64748B));
        beranda.addActionListener(e -> keBeranda());
        row.add(beranda);

        resultSuggestions.setOpaque(false);
        panel.add(brand, BorderLayout.WEST);
        panel.add(row, BorderLayout.CENTER);
        panel.add(resultSuggestions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel homeCenter() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("KamusNORMAL");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        box.add(title);

        JLabel subtitle = new JLabel("Kamus Indonesia ⇄ Inggris dengan kejutan saat pencarian");
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        subtitle.setForeground(new Color(0xCBD5E1));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        box.add(Box.createVerticalStrut(6));
        box.add(subtitle);
        box.add(Box.createVerticalStrut(30));

        homeFieldHolder.setOpaque(false);
        box.add(homeFieldHolder);
        box.add(Box.createVerticalStrut(14));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(CENTER_ALIGNMENT);
        JButton cari = new JButton("Cari");
        style(cari, new Color(0x3B82F6));
        cari.addActionListener(e -> search());
        JButton acak = new JButton("Kata Acak");
        style(acak, new Color(0x14B8A6));
        acak.addActionListener(e -> randomSearch());
        homeUlangiButton = new JButton("Ulangi efek");
        style(homeUlangiButton, new Color(0x8B5CF6));
        homeUlangiButton.setVisible(false);
        homeUlangiButton.addActionListener(e -> replayGimmick());
        buttons.add(cari);
        buttons.add(acak);
        buttons.add(homeUlangiButton);
        box.add(buttons);
        box.add(Box.createVerticalStrut(10));

        homeSuggestions.setOpaque(false);
        box.add(homeSuggestions);
        box.add(Box.createVerticalStrut(8));
        homeResultScroll.setAlignmentX(CENTER_ALIGNMENT);
        box.add(homeResultScroll);
        box.add(Box.createVerticalStrut(20));

        JPanel gimmickTips = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(new Color(255, 255, 255, 35));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        gimmickTips.setOpaque(false);
        gimmickTips.setLayout(new BoxLayout(gimmickTips, BoxLayout.Y_AXIS));
        gimmickTips.setAlignmentX(CENTER_ALIGNMENT);
        gimmickTips.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(box, gbc);
        return panel;
    }

    private void setupField() {
        settingText = true;
        field.setText(PLACEHOLDER);
        field.setForeground(new Color(0x64748B));
        settingText = false;
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        field.setPreferredSize(new Dimension(560, 46));
        field.setBackground(new Color(255, 255, 255, 230));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 160), 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }

            private void changed() {
                if (!settingText) {
                    updateSuggestions(field.getText());
                }
            }
        });

        field.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (PLACEHOLDER.equals(field.getText())) {
                    settingText = true;
                    field.setText("");
                    field.setForeground(new Color(0x0F172A));
                    settingText = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    settingText = true;
                    field.setText(PLACEHOLDER);
                    field.setForeground(new Color(0x64748B));
                    settingText = false;
                }
            }
        });

        field.addActionListener(e -> search());
    }

    private void updateSuggestions(String text) {
        suggestions.removeAll();
        String key = RedBlackTree.normalize(text);
        if (key.length() < 2 || PLACEHOLDER.equals(text)) {
            suggestions.revalidate();
            return;
        }
        List<String> words = repo.suggest(key, 7);
        if (!words.isEmpty()) {
            JLabel label = new JLabel("Saran:");
            label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            label.setForeground(new Color(0xCBD5E1));
            suggestions.add(label);
            for (String word : words) {
                String labelText = word.length() > 26 ? word.substring(0, 25) + "…" : word;
                JButton button = createSpecialSuggestionButton(word, labelText);
                button.addActionListener(e -> {
                    field.setText(word);
                    search();
                });
                suggestions.add(button);
            }
        }
        suggestions.revalidate();
        suggestions.repaint();
    }

    private void setMode(boolean showResults) {
        ((CardLayout) topCards.getLayout()).show(topCards, showResults ? "results" : "home");
        ((CardLayout) centerCards.getLayout()).show(centerCards, showResults ? "results" : "home");

        Container fieldTarget = showResults ? resultFieldHolder : homeFieldHolder;
        Container suggestTarget = showResults ? resultSuggestions : homeSuggestions;
        fieldTarget.add(field);
        suggestTarget.add(suggestions);
        field.setHorizontalAlignment(showResults ? SwingConstants.LEFT : SwingConstants.CENTER);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, showResults ? 15 : 18));
        field.setPreferredSize(new Dimension(showResults ? 380 : 560, showResults ? 38 : 46));
        field.revalidate();
        fieldTarget.revalidate();
        suggestTarget.revalidate();
        revalidate();
        repaint();
    }

    private void search() {
        String query = field.getText().trim();
        if (query.isEmpty() || PLACEHOLDER.equals(query)) {
            status.setText("Ketik kata dulu, ya.");
            return;
        }
        setMode(false);
        SearchResult result = repo.search(query);
        renderResults(query, result);

        GimmickScene gimmick = result.found()
                ? GimmickRegistry.sceneFor(query, result.primary()) : null;
        lastGimmick = gimmick == null ? null
                : () -> GimmickRegistry.sceneFor(query, result.primary());
        ulangiButton.setVisible(gimmick != null);
        homeUlangiButton.setVisible(gimmick != null);
        overlay.dismiss();

        if (gimmick != null) {
            overlay.show(gimmick);
            status.setText("Ditemukan '" + query + "'  •  " + result.direction()
                    + "  •  klik di mana saja untuk menutup efek");
        } else if (result.found()) {
            status.setText("Ditemukan '" + query + "'  •  " + result.direction());
        } else {
            status.setText("Tidak ditemukan: '" + query + "'  •  coba saran di atas");
        }
    }

    private void randomSearch() {
        KamusEntry entry = repo.randomEntry();
        if (entry != null) {
            field.setText(entry.indonesia());
            search();
        }
    }

    private void keBeranda() {
        overlay.dismiss();
        lastGimmick = null;
        ulangiButton.setVisible(false);
        homeUlangiButton.setVisible(false);
        results.removeAll();
        homeResults.removeAll();
        homeResultScroll.setVisible(false);
        results.revalidate();
        homeResults.revalidate();
        setMode(false);
        status.setText("Kamus Indonesia ⇄ Inggris  •  ketik kata lalu tekan ENTER");
    }

    private void renderResults(String query, SearchResult result) {
        renderResultsInto(results, query, result);
        renderResultsInto(homeResults, query, result);
        homeResultScroll.setVisible(true);
        homeResultScroll.revalidate();
        homeResultScroll.getVerticalScrollBar().setValue(0);
        resultScroll.getVerticalScrollBar().setValue(0);
    }

    private void renderResultsInto(JPanel target, String query, SearchResult result) {
        target.removeAll();
        JLabel summary = new JLabel("<html><span style='color:#E2E8F0;font-size:12px'>"
                + "Hasil untuk <b>" + escape(query) + "</b>"
                + (result.found() ? "" : "  •  tidak ditemukan") + "</span></html>");
        summary.setAlignmentX(LEFT_ALIGNMENT);
        target.add(summary);
        target.add(Box.createVerticalStrut(12));

        if (result.found()) {
            target.add(new ResultCard(result.primary(), result.direction(), false,
                    gimmickLabel(result.primary())));
            for (KamusEntry alt : result.alternatives()) {
                target.add(new ResultCard(alt, "", true, gimmickLabel(alt)));
            }
        } else {
            target.add(notFoundCard(query, result.suggestions()));
        }
        target.revalidate();
        target.repaint();
    }

    private void replayGimmick() {
        if (lastGimmick != null) {
            overlay.show(lastGimmick.get());
        } else {
            status.setText("Belum ada gimmick untuk kata ini.");
        }
    }

    private String gimmickLabel(KamusEntry entry) {
        if (!entry.punyaGimmick()) {
            return "";
        }
        Map<String, Object> info = repo.gimmickInfo(entry.gimmick());
        Object label = info.get("label");
        return label == null ? entry.gimmick() : String.valueOf(label);
    }

    private JPanel notFoundCard(String query, List<String> suggestions) {
        JPanel card = infoCard();
        card.add(html("<html><b style='font-size:15px;color:#FCA5A5'>"
                + "Kata '" + escape(query) + "' belum ada di kamus.</b><br><br>"
                + "<span style='color:#E2E8F0;font-size:13px'>Mungkin maksudmu:</span></html>"));
        if (suggestions.isEmpty()) {
            card.add(html("<html><i style='color:#CBD5E1'>Tidak ada saran. Coba kata kunci lain.</i></html>"));
        } else {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            for (String word : suggestions) {
                JButton b = createSpecialSuggestionButton(word, word);
                b.addActionListener(e -> {
                    field.setText(word);
                    search();
                });
                row.add(b);
            }
            card.add(row);
        }
        return card;
    }

    private JPanel infoCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 50),
                        getWidth(), getHeight(), new Color(255, 255, 255, 20)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.setColor(new Color(255, 255, 255, 100));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return card;
    }

    private JLabel html(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private JButton createSpecialSuggestionButton(String word, String labelText) {
        boolean special = GimmickRegistry.isGimmickWord(word);
        JButton button = new JButton(special ? "★ " + labelText : labelText) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (special) {
                    g2.setPaint(new GradientPaint(
                            0, 0, new Color(0xEF4444),
                            getWidth(), 0,
                            new Color(0x8B5CF6)));
                } else {
                    g2.setColor(new Color(255, 255, 255, 35));
                }
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                if (!special) {
                    super.paintBorder(g);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(2f));
                Color[] rainbow = {
                        new Color(0xEF4444), new Color(0xF97316),
                        new Color(0xFACC15), new Color(0x22C55E),
                        new Color(0x38BDF8), new Color(0xA855F7)
                };
                int segmentWidth = Math.max(1, (getWidth() - 1) / rainbow.length);
                for (int i = 0; i < rainbow.length; i++) {
                    g2.setColor(rainbow[i]);
                    g2.drawLine(i * segmentWidth, 0,
                            Math.min(getWidth() - 1, (i + 1) * segmentWidth), 0);
                    g2.drawLine(i * segmentWidth, getHeight() - 1,
                            Math.min(getWidth() - 1, (i + 1) * segmentWidth), getHeight() - 1);
                }
                g2.dispose();
            }
        };
        button.setFont(new Font(Font.SANS_SERIF, special ? Font.BOLD : Font.PLAIN, special ? 12 : 11));
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 0),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        return button;
    }

    private void style(JButton button, Color background) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
package kamusmini;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Antarmuka Java Swing (flat, tema gelap) untuk Kamus Mini Inggris-Indonesia.
 * Mengacu pada livery helm George Russell: biru krom elektrik, pita hitam diagonal,
 * nomor pembalap 63 sebagai watermark latar, garis tipis biru, dan aksen merah.
 */
public class KamusGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // Palet warna (terinspirasi livery helm George Russell)
    private static final Color LATAR = new Color(0x060B16);        // biru-hitam gelap
    private static final Color PANEL = new Color(0x0F1B31);        // navy gelap
    private static final Color GARIS = new Color(0x24385F);        // garis tipis biru kelabu
    private static final Color TEKS = new Color(0xF5F8FF);         // putih kebiruan
    private static final Color TEKS_REDUP = new Color(0x8FA3C7);   // abu kebiruan
    private static final Color AKSEN = new Color(0x2E9BFF);        // biru krom elektrik
    private static final Color AKSEN_HOVER = new Color(0x63B5FF);  // biru lebih terang
    private static final Color ERROR = new Color(0xFF4D5E);        // merah (aksen pada helm)
    private static final Color BIRU_DASAR = new Color(0x1263D6);   // pantulan krom: dasar
    private static final Color BIRU_TUA = new Color(0x0B4FB3);     // pantulan krom: gelap
    private static final Color BIRU_TERANG = new Color(0x8FD0FF);  // pantulan krom: terang
    private static final Color HITAM_PITA = new Color(0x05070D);   // pita hitam pada helm

    // Font: sans-serif geometris yang lebar dan tebal seperti angka dan huruf pada helm.
    // Dipilih dari kandidat pertama yang terpasang di komputer; jika tidak ada, pakai SansSerif.
    private static final String FAMILI = pilihFamili(
            "Montserrat", "Gotham", "Poppins", "Century Gothic", "Verdana", "Segoe UI", "Helvetica Neue");

    private final KamusMini kamus = new KamusMini();

    private final JComboBox<KamusMini.Arah> cmbArah = new JComboBox<>(KamusMini.Arah.values());
    private final JLabel lblInput = labelKecil("");
    // Kolom input dan area hasil sedikit transparan agar watermark nomor 63 tetap samar terlihat
    private final JTextField txtInput = new JTextField() {
        private static final long serialVersionUID = 1L;
        @Override protected void paintComponent(Graphics g) { isiLatarTransparan(g, this); super.paintComponent(g); }
    };
    private final JTextArea areaHasil = new JTextArea(1, 20) { // 1 baris: seukuran kolom input
        private static final long serialVersionUID = 1L;
        @Override protected void paintComponent(Graphics g) { isiLatarTransparan(g, this); super.paintComponent(g); }
    };
    private final JButton btnTerjemah = new TombolModern("Terjemahkan", AKSEN, AKSEN_HOVER, LATAR);

    public KamusGUI() {
        super("Kamus Mini Inggris-Indonesia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
        pasangEvent();
        perbaruiLabel();
        pack();
        setMinimumSize(new Dimension(380, getHeight()));
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        // Input kata
        styleField(txtInput);
        tambah(root, lblInput, c, 0, 4);
        tambah(root, txtInput, c, 1, 14);

        // Hasil terjemahan (kecil, non-editable)
        areaHasil.setEditable(false);
        areaHasil.setLineWrap(true);
        areaHasil.setWrapStyleWord(true);
        areaHasil.setFont(fontUI(Font.PLAIN, 15f));
        areaHasil.setForeground(TEKS);
        areaHasil.setOpaque(false);
        areaHasil.setBackground(PANEL);
        areaHasil.setSelectionColor(AKSEN);
        areaHasil.setSelectedTextColor(LATAR);
        areaHasil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, AKSEN),      // strip teal seperti pada livery
                BorderFactory.createEmptyBorder(8, 10, 8, 11)));
        tambah(root, labelKecil("Terjemahan"), c, 2, 4);
        tambah(root, areaHasil, c, 3, 16);

        // Baris bawah: pilihan arah terjemahan + tombol Terjemahkan
        styleCombo(cmbArah);
        JPanel baris = new JPanel(new GridLayout(1, 2, 8, 0));
        baris.setOpaque(false);
        baris.add(cmbArah);
        baris.add(btnTerjemah);
        tambah(root, baris, c, 4, 0);

        // Latar bergaris diagonal + header (judul dan nomor 63) + footer
        LatarGaris wadah = new LatarGaris();
        wadah.add(new HeaderLivery(), BorderLayout.NORTH);
        wadah.add(root, BorderLayout.CENTER);
        wadah.add(new FooterBar(kamus.jumlahEntri()), BorderLayout.SOUTH);
        setContentPane(wadah);
        getRootPane().setDefaultButton(btnTerjemah);
    }

    /** Menambah komponen pada baris tertentu dengan jarak bawah (px). */
    private static void tambah(JPanel p, JComponent comp, GridBagConstraints c, int baris, int jarakBawah) {
        c.gridy = baris;
        c.insets = new Insets(0, 0, jarakBawah, 0);
        p.add(comp, c);
    }

    private static JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(fontUI(Font.PLAIN, 12f));
        l.setForeground(TEKS_REDUP);
        return l;
    }

    /** Kolom input datar dengan garis tipis; garis menjadi biru saat fokus. */
    private static void styleField(JTextField f) {
        f.setFont(fontUI(Font.PLAIN, 15f));
        f.setForeground(TEKS);
        f.setOpaque(false);
        f.setBackground(PANEL);
        f.setCaretColor(AKSEN);
        f.setSelectionColor(AKSEN);
        f.setSelectedTextColor(LATAR);
        f.setBorder(borderField(GARIS));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(borderField(AKSEN)); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(borderField(GARIS)); }
        });
    }

    /** ComboBox datar bertema gelap: latar grafit, panah teal, daftar pilihan ikut tema. */
    private static void styleCombo(JComboBox<KamusMini.Arah> cb) {
        cb.setFont(fontUI(Font.PLAIN, 13f));
        cb.setBackground(PANEL);
        cb.setForeground(TEKS);
        cb.setBorder(BorderFactory.createLineBorder(GARIS, 1));
        cb.setFocusable(false);
        cb.setUI(new BasicComboBoxUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                squareButton = false;                 // tombol panah dibuat ramping agar teks muat
            }

            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    private static final long serialVersionUID = 1L;
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(PANEL);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(AKSEN);
                        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                b.setPreferredSize(new Dimension(28, 20));
                b.setContentAreaFilled(false);
                b.setFocusable(false);
                return b;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(PANEL);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        cb.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setFont(cb.getFont().deriveFont(Font.PLAIN, 13f));
                setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
                setBackground(selected ? AKSEN : PANEL);
                setForeground(selected ? LATAR : TEKS);
                return this;
            }
        });
    }

    private static Border borderField(Color warna) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10));
    }

    private void pasangEvent() {
        btnTerjemah.addActionListener(e -> terjemahkan());
        txtInput.addActionListener(e -> terjemahkan());      // tekan Enter di kolom input
        cmbArah.addActionListener(e -> {
            perbaruiLabel();
            tampilkan("", false);
        });
    }

    private void perbaruiLabel() {
        boolean en = cmbArah.getSelectedItem() == KamusMini.Arah.INGGRIS_KE_INDONESIA;
        lblInput.setText(en ? "Kata (Inggris)" : "Kata (Indonesia)");
    }

    private void terjemahkan() {
        KamusMini.Arah arah = (KamusMini.Arah) cmbArah.getSelectedItem();
        try {
            tampilkan(kamus.terjemahkan(arah, txtInput.getText()), false);
        } catch (KosaKataTidakDitemukanException ex) {
            // Exception handling: tampilkan pesan pada area hasil (warna merah)
            tampilkan(ex.getMessage(), true);
        }
        txtInput.requestFocusInWindow();
        txtInput.selectAll();
    }

    private void tampilkan(String teks, boolean galat) {
        areaHasil.setForeground(galat ? ERROR : TEKS);
        areaHasil.setText(teks);
    }

    /**
     * Font angka nomor pembalap: huruf tebal dan lebar bergaya decal pada helm. Dipilih yang pertama
     * terpasang di sistem; bila tidak ada, dipakai sans-serif tebal yang dilebarkan (lihat faktorLebar).
     */
    private static Font fontAngka(float ukuran) {
        String[] pilihan = {"Eurostile Extended", "Eurostile", "Archivo Black",
                            "Montserrat Black", "Arial Black", "Segoe UI Black"};
        for (String nama : pilihan) {
            int gaya = nama.contains("Black") ? Font.PLAIN : Font.BOLD;
            Font f = new Font(nama, gaya, 1);
            // Jika font tidak terpasang, Java memberi font logis bernama lain (Dialog)
            if (f.getFamily().equalsIgnoreCase(nama)) {
                return f.deriveFont(ukuran);
            }
        }
        return huruf(ukuran, true, 0f);
    }

    /** Pelebaran horizontal tambahan, hanya untuk font cadangan yang tidak cukup lebar. */
    private static double faktorLebar(Font f) {
        return Font.SANS_SERIF.equals(f.getFamily()) ? 1.15 : 1.0;
    }

    private static final Font FONT_ANGKA = fontAngka(200f);

    /** Mengisi latar komponen dengan warna panel yang sedikit transparan. */
    private static void isiLatarTransparan(Graphics g, JComponent c) {
        g.setColor(new Color(PANEL.getRed(), PANEL.getGreen(), PANEL.getBlue(), 225));
        g.fillRect(0, 0, c.getWidth(), c.getHeight());
    }

    /** Mengembalikan nama keluarga font pertama dari kandidat yang tersedia di sistem. */
    private static String pilihFamili(String... kandidat) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String k : kandidat) {
            if (ada.contains(k)) return k;
        }
        return Font.SANS_SERIF;
    }

    /** Font biasa untuk komponen (label, input, combobox, tombol). */
    private static Font fontUI(int gaya, float ukuran) {
        return new Font(FAMILI, gaya, 12).deriveFont(gaya, ukuran);
    }

    /** Font bertracking (jarak antarhuruf) untuk teks bergaya decal. */
    private static Font huruf(float ukuran, boolean tebal, float tracking) {
        return huruf(ukuran, tebal, false, tracking);
    }

    /** Sama seperti di atas, dengan pilihan miring (italic) seperti angka pada helm. */
    private static Font huruf(float ukuran, boolean tebal, boolean miring, float tracking) {
        Map<TextAttribute, Object> a = new HashMap<>();
        a.put(TextAttribute.FAMILY, FAMILI);
        if (miring) a.put(TextAttribute.POSTURE, TextAttribute.POSTURE_OBLIQUE);
        a.put(TextAttribute.SIZE, ukuran);
        a.put(TextAttribute.WEIGHT, tebal ? TextAttribute.WEIGHT_BOLD : TextAttribute.WEIGHT_REGULAR);
        a.put(TextAttribute.TRACKING, tracking);
        return new Font(a);
    }

    /** Menggambar teks dan mengembalikan lebarnya; rataKanan = true menjadikan x sebagai tepi kanan. */
    private static double teks(Graphics2D g2, String t, Font f, double x, double y, boolean rataKanan) {
        TextLayout tl = new TextLayout(t, f, g2.getFontRenderContext());
        double lebar = tl.getAdvance();
        tl.draw(g2, (float) (rataKanan ? x - lebar : x), (float) y);
        return lebar;
    }

    /** Bintang empat sudut berpusat di (cx, cy), motif khas pada bodi livery hitam. */
    private static Path2D bintang(double cx, double cy, double r) {
        double k = r * 0.25;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + k, cy - k);
        p.lineTo(cx + r, cy);
        p.lineTo(cx + k, cy + k);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - k, cy + k);
        p.lineTo(cx - r, cy);
        p.lineTo(cx - k, cy - k);
        p.closePath();
        return p;
    }

    private static void aktifkanAntialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Latar gelap dengan garis diagonal tipis dan kilau kecil seperti serpihan krom. */
    private static class LatarGaris extends JPanel {
        private static final long serialVersionUID = 1L;

        LatarGaris() {
            super(new BorderLayout());
            setBackground(LATAR);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntialias(g2);
            int w = getWidth();
            int h = getHeight();

            // Garis diagonal tipis (pinstripe biru pada helm)
            g2.setColor(new Color(0x2E, 0x9B, 0xFF, 16));
            g2.setStroke(new BasicStroke(1f));
            for (int x = -h; x < w; x += 26) {
                g2.draw(new Line2D.Double(x, h, x + h, 0));
            }

            // Nomor pembalap 63 raksasa sebagai watermark: kontur biru tipis + isian samar
            TextLayout tl = new TextLayout("63", FONT_ANGKA, g2.getFontRenderContext());
            double lebar = faktorLebar(FONT_ANGKA);
            Rectangle2D b = tl.getOutline(null).getBounds2D();
            double tengahY = 90 + (h - 30 - 90) / 2.0;                 // tengah area badan jendela
            AffineTransform at = new AffineTransform();
            at.translate(w - 12 - b.getMaxX() * lebar - 0.22 * b.getHeight(),
                         tengahY + b.getHeight() / 2 - b.getMaxY());
            at.shear(-0.22, 0);                                         // miring seperti pita header
            at.scale(lebar, 1);
            Shape angka = at.createTransformedShape(tl.getOutline(null));
            g2.setColor(new Color(0x2E, 0x9B, 0xFF, 22));
            g2.fill(angka);
            g2.setColor(new Color(0x2E, 0x9B, 0xFF, 90));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(angka);

            // Kilau kecil tersebar
            g2.setColor(new Color(0x8F, 0xD0, 0xFF, 55));
            for (int baris = 0; baris * 44 < h + 44; baris++) {
                for (int kolom = 0; kolom * 52 < w + 52; kolom++) {
                    if ((baris * 5 + kolom * 3) % 4 != 0) continue;
                    double r = ((baris + kolom) % 2 == 0) ? 2.6 : 1.8;
                    g2.fill(bintang(kolom * 52 + (baris % 2) * 26 + 14, baris * 44 + 12, r));
                }
            }
            g2.dispose();
        }
    }

    /** Header: facet biru krom, pita hitam berisi judul, dan pita visor tipis berisi subjudul. */
    private static class HeaderLivery extends JPanel {
        private static final long serialVersionUID = 1L;

        HeaderLivery() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 90));
        }

        /** Facet berbentuk jajar genjang miring; parameter berupa pecahan lebar (atas a-b, bawah c-d). */
        private static void facet(Graphics2D g2, Color warna, int w, int h,
                                  double a, double b, double c, double d) {
            Path2D p = new Path2D.Double();
            p.moveTo(a * w, 0);
            p.lineTo(b * w, 0);
            p.lineTo(d * w, h);
            p.lineTo(c * w, h);
            p.closePath();
            g2.setColor(warna);
            g2.fill(p);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntialias(g2);
            int w = getWidth();
            int h = getHeight();

            // Pantulan krom biru: potongan facet datar dengan nuansa berbeda
            g2.setColor(BIRU_DASAR);
            g2.fillRect(0, 0, w, h);
            facet(g2, AKSEN, w, h, 0.00, 0.30, 0.00, 0.14);
            facet(g2, BIRU_TERANG, w, h, 0.30, 0.40, 0.14, 0.24);
            facet(g2, BIRU_TUA, w, h, 0.40, 0.72, 0.24, 0.56);
            facet(g2, AKSEN, w, h, 0.72, 0.86, 0.56, 0.70);
            facet(g2, BIRU_TERANG, w, h, 0.86, 0.90, 0.70, 0.74);
            g2.setColor(new Color(255, 255, 255, 170));
            g2.fill(bintang(0.12 * w, 0.2 * h, 2.4));
            g2.fill(bintang(0.50 * w, 0.88 * h, 2.4));
            g2.fill(bintang(0.78 * w, 0.14 * h, 2.4));
            g2.fill(bintang(0.94 * w, 0.82 * h, 2.4));

            // Pita hitam utama (miring) dengan judul dan nomor pembalap
            Path2D pita = new Path2D.Double();
            pita.moveTo(30, 12);
            pita.lineTo(w - 18, 12);
            pita.lineTo(w - 30, 56);
            pita.lineTo(18, 56);
            pita.closePath();
            g2.setColor(HITAM_PITA);
            g2.fill(pita);
            g2.setColor(AKSEN);                                  // garis tipis biru di tepi pita
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new Line2D.Double(30, 12, w - 18, 12));
            g2.draw(new Line2D.Double(18, 56, w - 30, 56));

            // Judul pada pita hitam utama
            g2.setColor(TEKS);
            teks(g2, "Kamus Mini", huruf(22f, true, true, 0f), 44, 41, false);

            // Dua garis merah miring di ujung kanan pita utama
            g2.setColor(KamusGUI.ERROR);
            for (int i = 0; i < 2; i++) {
                double x0 = w - 74 + i * 12;
                Path2D merah = new Path2D.Double();
                merah.moveTo(x0 + 6, 24);
                merah.lineTo(x0 + 12, 24);
                merah.lineTo(x0 + 6, 44);
                merah.lineTo(x0, 44);
                merah.closePath();
                g2.fill(merah);
            }

            // Pita tipis bergaya visor berisi subjudul dan dua garis merah miring
            Path2D tipis = new Path2D.Double();
            tipis.moveTo(24, 62);
            tipis.lineTo(w - 14, 62);
            tipis.lineTo(w - 24, 78);
            tipis.lineTo(14, 78);
            tipis.closePath();
            g2.setColor(HITAM_PITA);
            g2.fill(tipis);
            g2.setColor(AKSEN);
            teks(g2, "INGGRIS - INDONESIA", huruf(10f, true, true, 0.18f), 30, 74, false);
            g2.dispose();
        }
    }

    /** Footer pita hitam: jumlah kosakata di kiri dan tiga garis miring biru sebagai dekorasi. */
    private static class FooterBar extends JPanel {
        private static final long serialVersionUID = 1L;
        private final String info;

        FooterBar(int jumlah) {
            this.info = jumlah + " kosakata";
            setOpaque(false);
            setPreferredSize(new Dimension(380, 30));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntialias(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(HITAM_PITA);
            g2.fillRect(0, 0, w, h);
            g2.setColor(AKSEN);
            g2.fillRect(0, 0, w, 1);

            g2.setColor(TEKS_REDUP);
            teks(g2, info, huruf(11f, false, 0f), 24, 19, false);

            // Tiga garis miring biru yang makin redup
            int[] alfa = {255, 170, 100};
            for (int i = 0; i < 3; i++) {
                double x0 = w - 29 - i * 8;
                Path2D garis = new Path2D.Double();
                garis.moveTo(x0 + 3, 9);
                garis.lineTo(x0 + 5.5, 9);
                garis.lineTo(x0 + 2.5, 21);
                garis.lineTo(x0, 21);
                garis.closePath();
                g2.setColor(new Color(0x2E, 0x9B, 0xFF, alfa[i]));
                g2.fill(garis);
            }
            g2.dispose();
        }
    }

    /** Tombol datar dengan sudut membulat dan efek hover. */
    private static class TombolModern extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color warna;
        private final Color warnaHover;
        private boolean hover;

        TombolModern(String teks, Color warna, Color warnaHover, Color teksWarna) {
            super(teks);
            this.warna = warna;
            this.warnaHover = warnaHover;
            setForeground(teksWarna);
            setFont(fontUI(Font.BOLD, 13f));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? warnaHover : warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KamusGUI().setVisible(true));
    }
}

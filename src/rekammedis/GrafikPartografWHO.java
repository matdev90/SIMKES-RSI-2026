package rekammedis;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CancellationException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import rekammedis.PartografGrafikEngine.ChartKind;
import rekammedis.PartografGrafikEngine.Observation;
import rekammedis.PartografGrafikEngine.Snapshot;

/**
 * Form grafik partograf WHO interaktif.
 *
 * Pengambilan data memakai satu query melalui PartografGrafikEngine dan
 * dilakukan pada SwingWorker. Auto-refresh hanya berjalan ketika dialog
 * terlihat dan selalu dihentikan ketika dialog ditutup.
 */
public class GrafikPartografWHO extends javax.swing.JDialog {
    private final Connection koneksi;
    private String noRawat = "";
    private String namaPasien = "";
    private String umurPasien = "";
    private String petugasPenolong = "";
    private Snapshot snapshot = new Snapshot();
    private Timer autoRefresh;
    private SwingWorker<Snapshot, Void> loadWorker;
    private boolean loading;
    private long loadGeneration;

    private widget.InternalFrame internalFrame1;
    private widget.panelisi panelHeader;
    private widget.panelisi panelKontrol;
    private widget.Label jLabel1;
    private widget.Label lblInfoPasien;
    private javax.swing.JTabbedPane TabGrafik;
    private ChartCanvas canvasCervix;
    private ChartCanvas canvasDJJ;
    private ChartCanvas canvasVital;
    private ChartCanvas canvasGabungan;
    private JScrollPane scrollGabungan;
    private widget.Button BtnRefresh;
    private widget.Button BtnExportImage;
    private widget.Button BtnExportCSV;
    private widget.Button BtnPrint;
    private widget.Button BtnSummary;
    private widget.Button BtnKeluar;
    private javax.swing.JPopupMenu jPopupMenuGrafik;
    private javax.swing.JMenuItem MenuRefresh;
    private javax.swing.JMenuItem MenuExportImage;
    private javax.swing.JMenuItem MenuExportCSV;
    private javax.swing.JMenuItem MenuPrint;
    private javax.swing.JMenuItem MenuSummary;

    public GrafikPartografWHO(java.awt.Frame parent, boolean modal) {
        this(parent, modal, koneksiDB.condb());
    }

    private GrafikPartografWHO(java.awt.Frame parent, boolean modal, Connection connection) {
        super(parent, modal);
        this.koneksi = connection;
        initComponents();
        setupEventHandlers();
        setupKeyboardShortcuts();
        setupAutoRefresh();
        setLocationRelativeTo(null);
    }

    public GrafikPartografWHO(java.awt.Frame parent, boolean modal, String noRawat,
            String namaPasien, String umurPasien, String petugasPenolong) {
        this(parent, modal);
        setPatientData(noRawat, namaPasien, umurPasien, petugasPenolong);
        reloadData(false);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Grafik Partograf WHO");
        setResizable(true);
        getContentPane().setLayout(new BorderLayout());

        jPopupMenuGrafik = new javax.swing.JPopupMenu();
        MenuRefresh = menuItem("Refresh Data", "/picture/refresh.png", e -> reloadData(true));
        MenuExportImage = menuItem("Export Gambar", "/picture/save-16x16.png", e -> exportAsImage());
        MenuExportCSV = menuItem("Export CSV", "/picture/accept.png", e -> exportToCSV());
        MenuPrint = menuItem("Print Grafik", "/picture/b_print.png", e -> printChart());
        MenuSummary = menuItem("Ringkasan Statistik", "/picture/category.png", e -> showSummary());
        jPopupMenuGrafik.add(MenuRefresh);
        jPopupMenuGrafik.add(MenuExportImage);
        jPopupMenuGrafik.add(MenuExportCSV);
        jPopupMenuGrafik.addSeparator();
        jPopupMenuGrafik.add(MenuPrint);
        jPopupMenuGrafik.add(MenuSummary);

        internalFrame1 = new widget.InternalFrame();
        internalFrame1.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 210)),
                "::[ Grafik Partograf WHO - Monitoring Persalinan ]::",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Tahoma", Font.PLAIN, 11), new Color(50, 70, 50)));
        internalFrame1.setLayout(new BorderLayout(6, 6));

        panelHeader = new widget.panelisi();
        panelHeader.setLayout(new BorderLayout(2, 2));
        panelHeader.setPreferredSize(new Dimension(0, 64));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(7, 10, 5, 10));
        jLabel1 = new widget.Label();
        jLabel1.setFont(new Font("Tahoma", Font.BOLD, 16));
        jLabel1.setForeground(new Color(0, 100, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("GRAFIK PARTOGRAF WHO");
        lblInfoPasien = new widget.Label();
        lblInfoPasien.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblInfoPasien.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInfoPasien.setText("Pilih pasien untuk menampilkan grafik");
        panelHeader.add(jLabel1, BorderLayout.NORTH);
        panelHeader.add(lblInfoPasien, BorderLayout.CENTER);
        internalFrame1.add(panelHeader, BorderLayout.NORTH);

        TabGrafik = new javax.swing.JTabbedPane();
        TabGrafik.setFont(new Font("Tahoma", Font.PLAIN, 11));
        canvasCervix = new ChartCanvas(ChartKind.CERVIX, false);
        canvasDJJ = new ChartCanvas(ChartKind.DJJ, false);
        canvasVital = new ChartCanvas(ChartKind.VITAL, false);
        canvasGabungan = new ChartCanvas(null, true);
        canvasGabungan.setBorder(BorderFactory.createTitledBorder("Semua Grafik & Observasi Pendukung"));
        canvasCervix.setPreferredSize(new Dimension(900, 430));
        canvasDJJ.setPreferredSize(new Dimension(900, 430));
        canvasVital.setPreferredSize(new Dimension(900, 430));
        canvasGabungan.setPreferredSize(new Dimension(1000, PartografGrafikEngine.combinedHeight(snapshot)));
        TabGrafik.addTab("Pembukaan & Penurunan", createChartTab("Pembukaan Serviks & Penurunan Kepala", canvasCervix));
        TabGrafik.addTab("DJJ", createChartTab("Denyut Jantung Janin", canvasDJJ));
        TabGrafik.addTab("Vital Signs", createChartTab("Tekanan Darah & Nadi Maternal", canvasVital));
        scrollGabungan = new JScrollPane(canvasGabungan);
        scrollGabungan.getVerticalScrollBar().setUnitIncrement(20);
        scrollGabungan.getHorizontalScrollBar().setUnitIncrement(20);
        TabGrafik.addTab("Gabungan & Observasi", scrollGabungan);
        internalFrame1.add(TabGrafik, BorderLayout.CENTER);

        panelKontrol = new widget.panelisi();
        panelKontrol.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 8));
        panelKontrol.setPreferredSize(new Dimension(0, 46));
        BtnRefresh = button("Refresh", "/picture/refresh.png", 'R', e -> reloadData(true));
        BtnExportImage = button("Export Gambar", "/picture/save-16x16.png", 'I', e -> exportAsImage());
        BtnExportCSV = button("Export CSV", "/picture/accept.png", 'C', e -> exportToCSV());
        BtnPrint = button("Print", "/picture/b_print.png", 'P', e -> printChart());
        BtnSummary = button("Summary", "/picture/category.png", 'S', e -> showSummary());
        BtnKeluar = button("Keluar", "/picture/exit.png", 'K', e -> dispose());
        panelKontrol.add(BtnRefresh);
        panelKontrol.add(BtnExportImage);
        panelKontrol.add(BtnExportCSV);
        panelKontrol.add(BtnPrint);
        panelKontrol.add(BtnSummary);
        panelKontrol.add(BtnKeluar);
        internalFrame1.add(panelKontrol, BorderLayout.SOUTH);
        getContentPane().add(internalFrame1, BorderLayout.CENTER);
        setSize(1100, 760);
        setMinimumSize(new Dimension(900, 620));
    }

    private JPanel createChartTab(String title, javax.swing.JComponent chartCanvas) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        javax.swing.border.TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 210)), title);
        titleBorder.setTitleFont(new Font("Tahoma", Font.PLAIN, 11));
        titleBorder.setTitleColor(new Color(50, 70, 50));
        wrapper.setBorder(BorderFactory.createCompoundBorder(titleBorder,
                BorderFactory.createEmptyBorder(4, 5, 5, 5)));
        wrapper.add(chartCanvas, BorderLayout.CENTER);
        return wrapper;
    }

    private javax.swing.JMenuItem menuItem(String text, String icon, java.awt.event.ActionListener listener) {
        javax.swing.JMenuItem item = new javax.swing.JMenuItem(text);
        try {
            item.setIcon(new javax.swing.ImageIcon(getClass().getResource(icon)));
        } catch (Exception ignored) {
            // Teks tetap dapat digunakan jika icon tidak tersedia.
        }
        item.addActionListener(listener);
        return item;
    }

    private widget.Button button(String text, String icon, char mnemonic, java.awt.event.ActionListener listener) {
        widget.Button button = new widget.Button();
        try {
            button.setIcon(new javax.swing.ImageIcon(getClass().getResource(icon)));
        } catch (Exception ignored) {
            // Teks tetap dapat digunakan jika icon tidak tersedia.
        }
        button.setText(text);
        button.setMnemonic(mnemonic);
        button.setPreferredSize(new Dimension(text.length() > 8 ? 135 : 105, 30));
        button.addActionListener(listener);
        return button;
    }

    private void setupEventHandlers() {
        TabGrafik.addChangeListener(e -> refreshCanvases());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                if (!noRawat.isEmpty() && snapshot.isEmpty()) {
                    reloadData(false);
                }
            }
        });
    }

    private void setupKeyboardShortcuts() {
        bindKey(KeyEvent.VK_F5, 0, "refreshPartograf", () -> reloadData(true));
        bindKey(KeyEvent.VK_E, java.awt.event.InputEvent.CTRL_DOWN_MASK, "exportPartograf", this::exportAsImage);
    }

    private void bindKey(int key, int modifiers, String name, Runnable action) {
        javax.swing.KeyStroke stroke = javax.swing.KeyStroke.getKeyStroke(key, modifiers);
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, name);
        getRootPane().getActionMap().put(name, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void setupAutoRefresh() {
        autoRefresh = new Timer(30000, e -> {
            if (isVisible() && isDisplayable() && !noRawat.isEmpty()) {
                reloadData(false);
            }
        });
        autoRefresh.setCoalesce(true);
        // Timer distart melalui setVisible(true), bukan saat konstruktor.
    }

    private void setPatientData(String noRawat, String namaPasien, String umurPasien, String petugasPenolong) {
        this.noRawat = noRawat == null ? "" : noRawat.trim();
        this.namaPasien = namaPasien == null ? "" : namaPasien;
        this.umurPasien = umurPasien == null ? "" : umurPasien;
        this.petugasPenolong = petugasPenolong == null ? "" : petugasPenolong;
        updatePatientInfo("Menunggu pemuatan data");
    }

    public void setData(String noRawat, String namaPasien, String umurPasien, String petugasPenolong) {
        loadGeneration++;
        if (loadWorker != null && !loadWorker.isDone()) {
            loadWorker.cancel(true);
        }
        loading = false;
        setPatientData(noRawat, namaPasien, umurPasien, petugasPenolong);
        snapshot = new Snapshot();
        resizeCombinedCanvas();
        refreshCanvases();
        reloadData(false);
    }

    private void reloadData(boolean showSuccessMessage) {
        if (loading || noRawat.isEmpty()) {
            return;
        }
        loading = true;
        BtnRefresh.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        updatePatientInfo("Memuat data grafik...");
        final String requestedNoRawat = noRawat;
        final String requestedName = namaPasien;
        final long requestedGeneration = ++loadGeneration;
        loadWorker = new SwingWorker<Snapshot, Void>() {
            @Override
            protected Snapshot doInBackground() throws Exception {
                return PartografGrafikEngine.load(koneksi, requestedNoRawat, requestedName);
            }

            @Override
            protected void done() {
                try {
                    if (requestedGeneration != loadGeneration) {
                        return;
                    }
                    Snapshot loaded = get();
                    if (requestedNoRawat.equals(noRawat)) {
                        snapshot = loaded;
                        updatePatientInfo(snapshot.isEmpty() ? "Tidak ada data observasi"
                                : snapshot.size() + " observasi • satu query");
                        resizeCombinedCanvas();
                        refreshCanvases();
                        if (showSuccessMessage) {
                            JOptionPane.showMessageDialog(GrafikPartografWHO.this,
                                    "Data grafik berhasil diperbarui.");
                        }
                    }
                } catch (CancellationException ignored) {
                    // Dibatalkan ketika dialog ditutup.
                } catch (Exception ex) {
                    Throwable cause = ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null
                            ? ex.getCause() : ex;
                    updatePatientInfo("Gagal memuat data");
                    if (showSuccessMessage) {
                        JOptionPane.showMessageDialog(GrafikPartografWHO.this,
                                "Gagal memuat grafik: " + cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        System.out.println("Auto-refresh partograf: " + cause);
                    }
                } finally {
                    if (requestedGeneration == loadGeneration) {
                        loading = false;
                        BtnRefresh.setEnabled(true);
                        setCursor(Cursor.getDefaultCursor());
                    }
                }
            }
        };
        loadWorker.execute();
    }

    private void updatePatientInfo(String status) {
        if (lblInfoPasien == null) {
            return;
        }
        lblInfoPasien.setText("Nama: " + emptyDash(namaPasien) + " | No.Rawat: " + emptyDash(noRawat)
                + " | Umur: " + emptyDash(umurPasien) + " | Penolong: " + emptyDash(petugasPenolong)
                + " | " + status);
    }

    private String emptyDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private void resizeCombinedCanvas() {
        canvasGabungan.setPreferredSize(new Dimension(1000, PartografGrafikEngine.combinedHeight(snapshot)));
        canvasGabungan.revalidate();
    }

    private void refreshCanvases() {
        switch (TabGrafik.getSelectedIndex()) {
            case 0:
                canvasCervix.repaint();
                break;
            case 1:
                canvasDJJ.repaint();
                break;
            case 2:
                canvasVital.repaint();
                break;
            case 3:
                canvasGabungan.repaint();
                break;
            default:
                break;
        }
    }

    public void scrollToChart(int chartNumber) {
        TabGrafik.setSelectedIndex(3);
        int y = PartografGrafikEngine.chartOffset(chartNumber);
        javax.swing.SwingUtilities.invokeLater(() -> canvasGabungan.scrollRectToVisible(
                new java.awt.Rectangle(0, Math.max(0, y - 20), canvasGabungan.getWidth(), 320)));
    }

    public void scrollToAlertChart() {
        for (Observation observation : snapshot.observations) {
            if (observation.djj != null && (observation.djj < 110 || observation.djj > 160)) {
                TabGrafik.setSelectedIndex(1);
                return;
            }
            if (observation.systolic != null && (observation.systolic >= 160
                    || (observation.diastolic != null && observation.diastolic >= 110))) {
                TabGrafik.setSelectedIndex(2);
                return;
            }
        }
        scrollToChart(1);
    }

    private boolean hasData() {
        return snapshot != null && !snapshot.isEmpty();
    }

    private void exportAsImage() {
        if (!hasData()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Grafik sebagai Gambar");
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Images", "png"));
        chooser.setSelectedFile(new File("Partograf_" + safeFileName(noRawat) + "_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".png"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".png")) {
            target = new File(target.getParentFile(), target.getName() + ".png");
        }
        try {
            int selected = TabGrafik.getSelectedIndex();
            BufferedImage image;
            if (selected == 3) {
                image = PartografGrafikEngine.renderReport(snapshot, 1400);
            } else {
                ChartKind kind = selected == 0 ? ChartKind.CERVIX : selected == 1 ? ChartKind.DJJ : ChartKind.VITAL;
                image = new BufferedImage(1400, 750, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
                PartografGrafikEngine.renderChart(graphics, snapshot, kind, image.getWidth(), image.getHeight());
                graphics.dispose();
            }
            ImageIO.write(image, "png", target);
            JOptionPane.showMessageDialog(this, "Grafik berhasil disimpan:\n" + target.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error export gambar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safeFileName(String value) {
        return value == null ? "pasien" : value.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    private void exportToCSV() {
        if (!hasData()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Data ke CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        chooser.setSelectedFile(new File("Partograf_Data_" + safeFileName(noRawat) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getParentFile(), target.getName() + ".csv");
        }
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            writer.println("No_Rawat,Nama_Pasien,Tanggal_Jam,Jam_Ke,Pembukaan_cm,Penurunan,DJJ_bpm,"
                    + "Tensi,Nadi,Kontraksi_per_10m,Durasi_Kontraksi,Suhu,Ketuban,Moulage,Oksitosin,Obat,Cairan_IV,Protein_Urin,Volume_Urin");
            for (Observation o : snapshot.observations) {
                String[] values = {noRawat, namaPasien, PartografGrafikEngine.formatDateTime(o.dateTime),
                    PartografGrafikEngine.formatNumber(snapshot.hours(o)), number(o.cervix), number(o.descent), number(o.djj),
                    o.systolic == null || o.diastolic == null ? "" : number(o.systolic) + "/" + number(o.diastolic),
                    number(o.pulse), number(o.contractionFrequency), number(o.contractionDuration), number(o.temperature),
                    o.amnioticFluid, o.moulding, number(o.oxytocin), o.otherMedication, o.intravenousFluid,
                    o.urineProtein, number(o.urineVolume)};
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < values.length; i++) {
                    if (i > 0) {
                        line.append(',');
                    }
                    line.append(csv(values[i]));
                }
                writer.println(line);
            }
            JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + target.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error export CSV: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String number(Double value) {
        return value == null ? "" : PartografGrafikEngine.formatNumber(value);
    }

    private String csv(String value) {
        String text = value == null ? "" : value;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private void printChart() {
        if (!hasData()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
            return;
        }
        final int selected = TabGrafik.getSelectedIndex();
        final Snapshot printSnapshot = snapshot;
        final String printName = namaPasien;
        final String printNoRawat = noRawat;
        final BufferedImage printImage;
        if (selected == 3) {
            printImage = PartografGrafikEngine.renderReport(printSnapshot, 1000);
        } else {
            ChartKind kind = selected == 0 ? ChartKind.CERVIX : selected == 1 ? ChartKind.DJJ : ChartKind.VITAL;
            printImage = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D imageGraphics = printImage.createGraphics();
            PartografGrafikEngine.renderChart(imageGraphics, printSnapshot, kind, 1000, 600);
            imageGraphics.dispose();
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                double scale = Math.min(1.0, pageFormat.getImageableWidth() / printImage.getWidth());
                int sourcePageHeight = Math.max(1, (int) ((pageFormat.getImageableHeight() - 44) / scale));
                int pageCount = (printImage.getHeight() + sourcePageHeight - 1) / sourcePageHeight;
                if (pageIndex < 0 || pageIndex >= pageCount) {
                    return NO_SUCH_PAGE;
                }
                int sourceY1 = pageIndex * sourcePageHeight;
                int sourceY2 = Math.min(printImage.getHeight(), sourceY1 + sourcePageHeight);
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString("PARTOGRAF WHO - " + printName, 0, 16);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString("No.Rawat: " + printNoRawat + " | Halaman grafik " + (pageIndex + 1) + "/" + pageCount
                        + " | " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), 0, 33);
                int destinationWidth = (int) Math.ceil(printImage.getWidth() * scale);
                int destinationHeight = (int) Math.ceil((sourceY2 - sourceY1) * scale);
                g2.drawImage(printImage, 0, 44, destinationWidth, 44 + destinationHeight,
                        0, sourceY1, printImage.getWidth(), sourceY2, null);
                g2.dispose();
                return PAGE_EXISTS;
            }
        });
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error printing: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSummary() {
        if (!hasData()) {
            JOptionPane.showMessageDialog(this, "Belum ada data untuk dianalisis.");
            return;
        }
        StringBuilder summary = new StringBuilder();
        summary.append("RINGKASAN PARTOGRAF WHO\n\n");
        summary.append("Pasien       : ").append(namaPasien).append('\n');
        summary.append("No. Rawat    : ").append(noRawat).append('\n');
        summary.append("Penolong     : ").append(emptyDash(petugasPenolong)).append('\n');
        summary.append("Observasi    : ").append(snapshot.size()).append('\n');
        summary.append("Waktu mulai  : ").append(PartografGrafikEngine.formatDateTime(snapshot.getStartTime())).append("\n\n");

        Observation firstCervix = null;
        Observation lastCervix = null;
        int abnormalDjj = 0;
        int djjCount = 0;
        double djjTotal = 0;
        double minDjj = Double.MAX_VALUE;
        double maxDjj = -Double.MAX_VALUE;
        for (Observation o : snapshot.observations) {
            if (o.cervix != null) {
                if (firstCervix == null) {
                    firstCervix = o;
                }
                lastCervix = o;
            }
            if (o.djj != null) {
                djjCount++;
                djjTotal += o.djj;
                minDjj = Math.min(minDjj, o.djj);
                maxDjj = Math.max(maxDjj, o.djj);
                if (o.djj < 110 || o.djj > 160) {
                    abnormalDjj++;
                }
            }
        }
        if (firstCervix != null) {
            double duration = snapshot.hours(lastCervix) - snapshot.hours(firstCervix);
            double progress = lastCervix.cervix - firstCervix.cervix;
            summary.append("PEMBUKAAN SERVIKS\n");
            summary.append("Awal         : ").append(number(firstCervix.cervix)).append(" cm\n");
            summary.append("Akhir        : ").append(number(lastCervix.cervix)).append(" cm\n");
            summary.append("Kemajuan     : ").append(PartografGrafikEngine.formatNumber(progress)).append(" cm\n");
            summary.append("Durasi       : ").append(PartografGrafikEngine.formatNumber(duration)).append(" jam\n");
            if (duration > 0) {
                summary.append("Kecepatan    : ").append(PartografGrafikEngine.formatNumber(progress / duration)).append(" cm/jam\n");
            }
            summary.append("Status WHO   : ").append(PartografGrafikEngine.whoStatusAt(snapshot, lastCervix)).append("\n\n");
        }
        if (djjCount > 0) {
            summary.append("DENYUT JANTUNG JANIN\n");
            summary.append("Jumlah       : ").append(djjCount).append(" observasi\n");
            summary.append("Rata-rata    : ").append(PartografGrafikEngine.formatNumber(djjTotal / djjCount)).append(" bpm\n");
            summary.append("Rentang      : ").append(number(minDjj)).append("–").append(number(maxDjj)).append(" bpm\n");
            summary.append("Di luar 110–160: ").append(abnormalDjj).append(" observasi\n\n");
        }
        summary.append("Catatan: Interpretasi garis WHO mengikuti baseline pembukaan pertama\n");
        summary.append("dan menggunakan model yang sama untuk grafik, export, dan laporan.");
        JTextArea area = new JTextArea(summary.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(650, 500));
        JOptionPane.showMessageDialog(this, scroll, "Ringkasan Partograf", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Dipakai RMPartografWHO untuk membuat gambar laporan dengan renderer bersama. */
    public static BufferedImage createPartografImage(Connection connection, String noRawat, String namaPasien) throws Exception {
        Snapshot reportSnapshot = PartografGrafikEngine.load(connection, noRawat, namaPasien);
        return PartografGrafikEngine.renderReport(reportSnapshot, 1400);
    }

    @Override
    public void setVisible(boolean visible) {
        if (autoRefresh != null) {
            if (visible) {
                autoRefresh.start();
            } else {
                autoRefresh.stop();
            }
        }
        super.setVisible(visible);
    }

    @Override
    public void dispose() {
        loadGeneration++;
        if (autoRefresh != null) {
            autoRefresh.stop();
            autoRefresh = null;
        }
        if (loadWorker != null && !loadWorker.isDone()) {
            loadWorker.cancel(true);
        }
        super.dispose();
    }

    private final class ChartCanvas extends JPanel {
        private final ChartKind kind;
        private final boolean combined;

        ChartCanvas(ChartKind kind, boolean combined) {
            this.kind = kind;
            this.combined = combined;
            setBackground(Color.WHITE);
            setComponentPopupMenu(jPopupMenuGrafik);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (loading && snapshot.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Tahoma", Font.PLAIN, 14));
                g2.drawString("Memuat data grafik...", 30, 40);
            } else if (combined) {
                PartografGrafikEngine.renderCombined(g2, snapshot, getWidth(), getHeight());
            } else {
                PartografGrafikEngine.renderChart(g2, snapshot, kind, getWidth(), getHeight());
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            GrafikPartografWHO dialog = new GrafikPartografWHO(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
}

package simrskhanza;

import fungsi.WarnaTable;
import fungsi.WarnaTableRalan;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Month;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import static javafx.concurrent.Worker.State.FAILED;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.PopupFeatures;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 *
 * @author dosen
 */
public final class DlgGabungBerkasKlaimRalan extends javax.swing.JDialog {

    private final DefaultTableModel tabModekasir;
    private final Connection connect = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement pskasir, ps, ps3, ps2, ps4, ps5, pspermintaan, pslab, psrad;
    private ResultSet rskasir, rs, rs2, rs3, rs5, rspermintaan, rslab, rsrad;
    private String order = "reg_periksa.no_rawat desc", terbitsep = "", tanggal = "", finger = "", kamar = "", namakamar = "", pemeriksaan = "",
            kdpenjab = "", kdpetugas = "", datatriase = "", pilihan = "", kodeoperator = "";
    private int i = 0, row = 0;
    private boolean semua;
    private String sep = "", nmdokter = "";
    private final Properties prop = new Properties();
    private WebEngine engine;
    private final JFXPanel jfxPanelinacbg = new JFXPanel();
    private final JFXPanel jfxinvoices = new JFXPanel();

    /**
     * Creates new form DlgReg
     *
     * @param parent
     * @param modal
     */
    public DlgGabungBerkasKlaimRalan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8, 1);
        setSize(885, 674);

        tabModekasir = new DefaultTableModel(null, new String[]{
            "No. Rawat", "Kode Dokter", "Dokter Dituju", "No.RM", "Pasien",
            "Poliklinik", "Jenis Bayar", "Tgl Daftar", "No. SEP", "Resume", "Lab", "Radiologi", "Triase IGD", "Awal Medis IGD", "No. Nota", "Grouping"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbRalan.setModel(tabModekasir);

        tbRalan.setPreferredScrollableViewportSize(new Dimension(800, 800));
        tbRalan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 16; i++) {
            TableColumn column = tbRalan.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(120);
            } else if (i == 1) {
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 2) {
                column.setPreferredWidth(230);
            } else if (i == 3) {
                column.setPreferredWidth(65);
            } else if (i == 4) {
                column.setPreferredWidth(170);
            } else if (i == 5) {
                column.setPreferredWidth(140);
            } else if (i == 6) {
                column.setPreferredWidth(70);
            } else if (i == 7) {
                column.setPreferredWidth(110);
            } else if (i == 8) {
                column.setPreferredWidth(130);
            } else if (i == 9) {
                column.setPreferredWidth(70);
            } else if (i == 10) {
                column.setPreferredWidth(50);
            } else if (i == 11) {
                column.setPreferredWidth(70);
            } else if (i == 12) {
                column.setPreferredWidth(70);
            } else if (i == 13) {
                column.setPreferredWidth(100);
            } else if (i == 14) {
                column.setPreferredWidth(100);
            } else if (i == 15) {
                column.setPreferredWidth(50);
            } else {
                column.setPreferredWidth(50);
            }
        }
        try {
            if (koneksiDB.AKTIFKANWARNARALAN().equals("yes")) {
                tbRalan.setDefaultRenderer(Object.class, new WarnaTableRalan());
            } else {
                tbRalan.setDefaultRenderer(Object.class, new WarnaTable());
            }
        } catch (Exception e) {
            tbRalan.setDefaultRenderer(Object.class, new WarnaTable());
        }

        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));
        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        BtnCariActionPerformed(null);
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        BtnCariActionPerformed(null);
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        BtnCariActionPerformed(null);
                    }
                }
            });
        }

        ChkInput.setSelected(false);
        isForm();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        Petugas = new widget.TextBox();
        HasilPeriksa = new widget.TextArea();
        Nota = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        jPanel5 = new javax.swing.JPanel();
        PanelPasien = new widget.PanelBiasa();
        Scroll1 = new widget.ScrollPane();
        tbRalan = new widget.Table();
        PanelBerkas = new widget.PanelBiasa();
        jScrollPane1 = new javax.swing.JScrollPane();
        FormMenu1 = new widget.PanelBiasa();
        jPanel6 = new javax.swing.JPanel();
        panelDiagnosa1 = new laporan.PanelDiagnosa();
        jPanel9 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblNoRawat = new widget.Label();
        lblNoRM = new widget.Label();
        lblNamaPasien = new widget.Label();
        jLabel23 = new widget.Label();
        jLabel16 = new widget.Label();
        jLabel18 = new widget.Label();
        jLabel19 = new widget.Label();
        jLabel20 = new widget.Label();
        jLabel21 = new widget.Label();
        jLabel22 = new widget.Label();
        jLabel13 = new widget.Label();
        btnResume = new widget.Button();
        btnSEP = new widget.Button();
        btnLab = new widget.Button();
        btnRad = new widget.Button();
        btnBilling = new widget.Button();
        jLabel24 = new widget.Label();
        btnTriase = new widget.Button();
        jLabel26 = new widget.Label();
        btnAwalMedis = new widget.Button();
        jPanel8 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        lblDiagnosa6 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jLabel42 = new javax.swing.JLabel();
        lblDiagnosa7 = new javax.swing.JLabel();
        lblDiagnosa8 = new javax.swing.JLabel();
        lblDiagnosa9 = new javax.swing.JLabel();
        lblDiagnosa10 = new javax.swing.JLabel();
        lblProsedur5 = new javax.swing.JLabel();
        lblProsedur6 = new javax.swing.JLabel();
        lblProsedur7 = new javax.swing.JLabel();
        lblProsedur8 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblDiagnosa1 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        lblDiagnosa2 = new javax.swing.JLabel();
        lblDiagnosa3 = new javax.swing.JLabel();
        lblDiagnosa4 = new javax.swing.JLabel();
        lblDiagnosa5 = new javax.swing.JLabel();
        lblProsedur1 = new javax.swing.JLabel();
        lblProsedur2 = new javax.swing.JLabel();
        lblProsedur3 = new javax.swing.JLabel();
        lblProsedur4 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        BtnSimpanDiagnosa = new widget.Button();
        BtnHapusDiagnosa = new widget.Button();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel10 = new javax.swing.JPanel();
        btnGabung = new widget.Button();
        PanelINACBG = new widget.PanelBiasa();
        jPanel3 = new javax.swing.JPanel();
        panelInacbg = new widget.panelisi();
        ChkInput = new widget.CekBox();
        panelInvoices = new widget.panelisi();
        jPanel2 = new javax.swing.JPanel();
        panelGlass6 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel10 = new widget.Label();
        LCount = new widget.Label();
        BtnKeluar = new widget.Button();
        lblCoderNIK = new javax.swing.JLabel();

        Petugas.setEditable(false);
        Petugas.setFocusTraversalPolicyProvider(true);
        Petugas.setName("Petugas"); // NOI18N

        HasilPeriksa.setBorder(null);
        HasilPeriksa.setColumns(25);
        HasilPeriksa.setRows(40);
        HasilPeriksa.setName("HasilPeriksa"); // NOI18N

        Nota.setEditable(false);
        Nota.setFocusTraversalPolicyProvider(true);
        Nota.setName("Nota"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "Klaim Ralan", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setPreferredSize(new java.awt.Dimension(1215, 1001));
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setName("jPanel5"); // NOI18N
        jPanel5.setLayout(new javax.swing.BoxLayout(jPanel5, javax.swing.BoxLayout.LINE_AXIS));

        PanelPasien.setBackground(new java.awt.Color(255, 255, 255));
        PanelPasien.setBorder(null);
        PanelPasien.setMinimumSize(new java.awt.Dimension(300, 39));
        PanelPasien.setName("PanelPasien"); // NOI18N
        PanelPasien.setPreferredSize(new java.awt.Dimension(350, 43));
        PanelPasien.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Data Pasien", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11))); // NOI18N
        Scroll1.setForeground(new java.awt.Color(255, 255, 255));
        Scroll1.setToolTipText("Klik data di table, kemudian klik kanan untuk memilih menu yang diinginkan");
        Scroll1.setName("Scroll1"); // NOI18N
        Scroll1.setOpaque(true);
        Scroll1.setPreferredSize(new java.awt.Dimension(410, 421));

        tbRalan.setAutoCreateRowSorter(true);
        tbRalan.setToolTipText("Klik 2X Kd.Dokter= Jendela Tindakan, Dokter Dituju=Jendela Obat, Nomer RM=Jendela Billing, Pasien=Jendela Total Obat, Poliklinik=Set Sudah Periksa, Penanggung Jawab=Masukan tindakan otomatis");
        tbRalan.setName("tbRalan"); // NOI18N
        tbRalan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbRalanMouseClicked(evt);
            }
        });
        Scroll1.setViewportView(tbRalan);

        PanelPasien.add(Scroll1, java.awt.BorderLayout.CENTER);

        jPanel5.add(PanelPasien);

        PanelBerkas.setBackground(new java.awt.Color(255, 255, 255));
        PanelBerkas.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Kelengkapan Berkas", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11))); // NOI18N
        PanelBerkas.setMinimumSize(new java.awt.Dimension(400, 62));
        PanelBerkas.setName("PanelBerkas"); // NOI18N
        PanelBerkas.setPreferredSize(new java.awt.Dimension(300, 43));
        PanelBerkas.setLayout(new java.awt.BorderLayout(1, 1));

        jScrollPane1.setBorder(null);
        jScrollPane1.setMinimumSize(new java.awt.Dimension(300, 15));
        jScrollPane1.setName("jScrollPane1"); // NOI18N

        FormMenu1.setBackground(new java.awt.Color(255, 255, 255));
        FormMenu1.setBorder(null);
        FormMenu1.setMinimumSize(new java.awt.Dimension(300, 0));
        FormMenu1.setName("FormMenu1"); // NOI18N
        FormMenu1.setPreferredSize(new java.awt.Dimension(550, 800));
        FormMenu1.setLayout(new java.awt.BorderLayout());

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setName("jPanel6"); // NOI18N
        jPanel6.setPreferredSize(new java.awt.Dimension(300, 300));
        jPanel6.setLayout(new java.awt.BorderLayout());

        panelDiagnosa1.setBorder(null);
        panelDiagnosa1.setName("panelDiagnosa1"); // NOI18N
        panelDiagnosa1.setPreferredSize(new java.awt.Dimension(350, 380));
        jPanel6.add(panelDiagnosa1, java.awt.BorderLayout.CENTER);

        FormMenu1.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setName("jPanel9"); // NOI18N
        jPanel9.setPreferredSize(new java.awt.Dimension(450, 310));
        jPanel9.setRequestFocusEnabled(false);
        jPanel9.setLayout(new javax.swing.BoxLayout(jPanel9, javax.swing.BoxLayout.LINE_AXIS));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setMinimumSize(new java.awt.Dimension(100, 100));
        jPanel1.setName("jPanel1"); // NOI18N
        jPanel1.setPreferredSize(new java.awt.Dimension(300, 100));
        jPanel1.setLayout(null);

        lblNoRawat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNoRawat.setText("-");
        lblNoRawat.setName("lblNoRawat"); // NOI18N
        lblNoRawat.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(lblNoRawat);
        lblNoRawat.setBounds(100, 10, 160, 23);

        lblNoRM.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNoRM.setText("-");
        lblNoRM.setName("lblNoRM"); // NOI18N
        lblNoRM.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(lblNoRM);
        lblNoRM.setBounds(100, 40, 110, 23);

        lblNamaPasien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNamaPasien.setText("-");
        lblNamaPasien.setName("lblNamaPasien"); // NOI18N
        lblNamaPasien.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(lblNamaPasien);
        lblNamaPasien.setBounds(100, 70, 210, 23);

        jLabel23.setText("No. Rawat :");
        jLabel23.setName("jLabel23"); // NOI18N
        jLabel23.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel23);
        jLabel23.setBounds(0, 10, 90, 23);

        jLabel16.setText("No. RM :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel16);
        jLabel16.setBounds(0, 40, 90, 23);

        jLabel18.setText("Nama :");
        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel18);
        jLabel18.setBounds(0, 70, 90, 23);

        jLabel19.setText("Resume :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel19);
        jLabel19.setBounds(0, 100, 90, 23);

        jLabel20.setText("SEP :");
        jLabel20.setName("jLabel20"); // NOI18N
        jLabel20.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel20);
        jLabel20.setBounds(0, 130, 90, 23);

        jLabel21.setText("Hasil Lab :");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel21);
        jLabel21.setBounds(0, 160, 90, 23);

        jLabel22.setText("Hasil Radiologi :");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel22);
        jLabel22.setBounds(0, 190, 90, 23);

        jLabel13.setText("Invoice :");
        jLabel13.setName("jLabel13"); // NOI18N
        jLabel13.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel13);
        jLabel13.setBounds(0, 220, 90, 20);

        btnResume.setMnemonic('T');
        btnResume.setText("Tidak Ada");
        btnResume.setToolTipText("Alt+T");
        btnResume.setEnabled(false);
        btnResume.setGlassColor(new java.awt.Color(153, 204, 255));
        btnResume.setName("btnResume"); // NOI18N
        btnResume.setPreferredSize(new java.awt.Dimension(100, 30));
        btnResume.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResumeActionPerformed(evt);
            }
        });
        btnResume.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnResumeKeyPressed(evt);
            }
        });
        jPanel1.add(btnResume);
        btnResume.setBounds(100, 100, 100, 20);

        btnSEP.setMnemonic('T');
        btnSEP.setText("Tidak Ada");
        btnSEP.setToolTipText("Alt+T");
        btnSEP.setEnabled(false);
        btnSEP.setGlassColor(new java.awt.Color(153, 204, 255));
        btnSEP.setName("btnSEP"); // NOI18N
        btnSEP.setPreferredSize(new java.awt.Dimension(100, 30));
        btnSEP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSEPActionPerformed(evt);
            }
        });
        btnSEP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnSEPKeyPressed(evt);
            }
        });
        jPanel1.add(btnSEP);
        btnSEP.setBounds(100, 130, 100, 20);

        btnLab.setMnemonic('T');
        btnLab.setText("Tidak Ada");
        btnLab.setToolTipText("Alt+T");
        btnLab.setEnabled(false);
        btnLab.setGlassColor(new java.awt.Color(153, 204, 255));
        btnLab.setName("btnLab"); // NOI18N
        btnLab.setPreferredSize(new java.awt.Dimension(100, 30));
        btnLab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLabActionPerformed(evt);
            }
        });
        btnLab.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnLabKeyPressed(evt);
            }
        });
        jPanel1.add(btnLab);
        btnLab.setBounds(100, 160, 100, 20);

        btnRad.setMnemonic('T');
        btnRad.setText("Tidak Ada");
        btnRad.setToolTipText("Alt+T");
        btnRad.setEnabled(false);
        btnRad.setGlassColor(new java.awt.Color(153, 204, 255));
        btnRad.setName("btnRad"); // NOI18N
        btnRad.setPreferredSize(new java.awt.Dimension(100, 30));
        btnRad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRadActionPerformed(evt);
            }
        });
        btnRad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnRadKeyPressed(evt);
            }
        });
        jPanel1.add(btnRad);
        btnRad.setBounds(100, 190, 100, 20);

        btnBilling.setMnemonic('T');
        btnBilling.setText("Tidak Ada");
        btnBilling.setToolTipText("Alt+T");
        btnBilling.setEnabled(false);
        btnBilling.setGlassColor(new java.awt.Color(153, 204, 255));
        btnBilling.setName("btnBilling"); // NOI18N
        btnBilling.setPreferredSize(new java.awt.Dimension(100, 30));
        btnBilling.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBillingActionPerformed(evt);
            }
        });
        btnBilling.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnBillingKeyPressed(evt);
            }
        });
        jPanel1.add(btnBilling);
        btnBilling.setBounds(100, 220, 100, 20);

        jLabel24.setText("Triase IGD :");
        jLabel24.setName("jLabel24"); // NOI18N
        jLabel24.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel24);
        jLabel24.setBounds(0, 250, 90, 20);

        btnTriase.setMnemonic('T');
        btnTriase.setText("Tidak Ada");
        btnTriase.setToolTipText("Alt+T");
        btnTriase.setEnabled(false);
        btnTriase.setGlassColor(new java.awt.Color(153, 204, 255));
        btnTriase.setName("btnTriase"); // NOI18N
        btnTriase.setPreferredSize(new java.awt.Dimension(100, 30));
        btnTriase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTriaseActionPerformed(evt);
            }
        });
        btnTriase.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnTriaseKeyPressed(evt);
            }
        });
        jPanel1.add(btnTriase);
        btnTriase.setBounds(100, 250, 100, 20);

        jLabel26.setText("Awal Medis IGD :");
        jLabel26.setName("jLabel26"); // NOI18N
        jLabel26.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel26);
        jLabel26.setBounds(0, 280, 90, 20);

        btnAwalMedis.setMnemonic('T');
        btnAwalMedis.setText("Tidak Ada");
        btnAwalMedis.setToolTipText("Alt+T");
        btnAwalMedis.setEnabled(false);
        btnAwalMedis.setGlassColor(new java.awt.Color(153, 204, 255));
        btnAwalMedis.setName("btnAwalMedis"); // NOI18N
        btnAwalMedis.setPreferredSize(new java.awt.Dimension(100, 30));
        btnAwalMedis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAwalMedisActionPerformed(evt);
            }
        });
        btnAwalMedis.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnAwalMedisKeyPressed(evt);
            }
        });
        jPanel1.add(btnAwalMedis);
        btnAwalMedis.setBounds(100, 280, 100, 20);

        jPanel9.add(jPanel1);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setName("jPanel8"); // NOI18N
        jPanel8.setPreferredSize(new java.awt.Dimension(500, 100));
        jPanel8.setLayout(null);

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(50, 50, 50));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel8.setText("Prosedur Resume :");
        jLabel8.setName("jLabel8"); // NOI18N
        jPanel8.add(jLabel8);
        jLabel8.setBounds(20, 140, 120, 14);

        jLabel33.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(50, 50, 50));
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel33.setText("5.");
        jLabel33.setName("jLabel33"); // NOI18N
        jPanel8.add(jLabel33);
        jLabel33.setBounds(10, 110, 20, 19);

        jLabel34.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(50, 50, 50));
        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel34.setText("1.");
        jLabel34.setName("jLabel34"); // NOI18N
        jPanel8.add(jLabel34);
        jLabel34.setBounds(10, 30, 20, 14);

        jLabel35.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(50, 50, 50));
        jLabel35.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel35.setText("3.");
        jLabel35.setName("jLabel35"); // NOI18N
        jPanel8.add(jLabel35);
        jLabel35.setBounds(10, 70, 20, 19);

        jLabel36.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(50, 50, 50));
        jLabel36.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel36.setText("2.");
        jLabel36.setName("jLabel36"); // NOI18N
        jPanel8.add(jLabel36);
        jLabel36.setBounds(10, 50, 20, 19);

        jLabel37.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(50, 50, 50));
        jLabel37.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel37.setText("4.");
        jLabel37.setName("jLabel37"); // NOI18N
        jPanel8.add(jLabel37);
        jLabel37.setBounds(10, 90, 20, 19);

        lblDiagnosa6.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa6.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa6.setText("-");
        lblDiagnosa6.setName("lblDiagnosa6"); // NOI18N
        jPanel8.add(lblDiagnosa6);
        lblDiagnosa6.setBounds(30, 30, 170, 14);

        jLabel38.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(50, 50, 50));
        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel38.setText("1.");
        jLabel38.setName("jLabel38"); // NOI18N
        jPanel8.add(jLabel38);
        jLabel38.setBounds(10, 160, 20, 14);

        jLabel39.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(50, 50, 50));
        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel39.setText("2.");
        jLabel39.setName("jLabel39"); // NOI18N
        jPanel8.add(jLabel39);
        jLabel39.setBounds(10, 180, 20, 19);

        jLabel40.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(50, 50, 50));
        jLabel40.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel40.setText("3.");
        jLabel40.setName("jLabel40"); // NOI18N
        jPanel8.add(jLabel40);
        jLabel40.setBounds(10, 200, 20, 19);

        jLabel41.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel41.setForeground(new java.awt.Color(50, 50, 50));
        jLabel41.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel41.setText("4.");
        jLabel41.setName("jLabel41"); // NOI18N
        jPanel8.add(jLabel41);
        jLabel41.setBounds(10, 220, 20, 19);

        jLabel42.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(50, 50, 50));
        jLabel42.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel42.setText("Diagnosa Resume :");
        jLabel42.setName("jLabel42"); // NOI18N
        jPanel8.add(jLabel42);
        jLabel42.setBounds(20, 10, 120, 14);

        lblDiagnosa7.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa7.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa7.setText("-");
        lblDiagnosa7.setName("lblDiagnosa7"); // NOI18N
        jPanel8.add(lblDiagnosa7);
        lblDiagnosa7.setBounds(30, 50, 170, 14);

        lblDiagnosa8.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa8.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa8.setText("-");
        lblDiagnosa8.setName("lblDiagnosa8"); // NOI18N
        jPanel8.add(lblDiagnosa8);
        lblDiagnosa8.setBounds(30, 70, 170, 14);

        lblDiagnosa9.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa9.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa9.setText("-");
        lblDiagnosa9.setName("lblDiagnosa9"); // NOI18N
        jPanel8.add(lblDiagnosa9);
        lblDiagnosa9.setBounds(30, 90, 170, 14);

        lblDiagnosa10.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa10.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa10.setText("-");
        lblDiagnosa10.setName("lblDiagnosa10"); // NOI18N
        jPanel8.add(lblDiagnosa10);
        lblDiagnosa10.setBounds(30, 110, 170, 14);

        lblProsedur5.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur5.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur5.setText("-");
        lblProsedur5.setName("lblProsedur5"); // NOI18N
        jPanel8.add(lblProsedur5);
        lblProsedur5.setBounds(30, 160, 170, 14);

        lblProsedur6.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur6.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur6.setText("-");
        lblProsedur6.setName("lblProsedur6"); // NOI18N
        jPanel8.add(lblProsedur6);
        lblProsedur6.setBounds(30, 180, 170, 14);

        lblProsedur7.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur7.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur7.setText("-");
        lblProsedur7.setName("lblProsedur7"); // NOI18N
        jPanel8.add(lblProsedur7);
        lblProsedur7.setBounds(30, 200, 170, 14);

        lblProsedur8.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur8.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur8.setText("-");
        lblProsedur8.setName("lblProsedur8"); // NOI18N
        jPanel8.add(lblProsedur8);
        lblProsedur8.setBounds(30, 220, 170, 14);

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(50, 50, 50));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("Prosedur Resume :");
        jLabel1.setName("jLabel1"); // NOI18N
        jPanel8.add(jLabel1);
        jLabel1.setBounds(20, 140, 120, 14);

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(50, 50, 50));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel2.setText("5.");
        jLabel2.setName("jLabel2"); // NOI18N
        jPanel8.add(jLabel2);
        jLabel2.setBounds(10, 110, 20, 19);

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(50, 50, 50));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel3.setText("1.");
        jLabel3.setName("jLabel3"); // NOI18N
        jPanel8.add(jLabel3);
        jLabel3.setBounds(10, 30, 20, 14);

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(50, 50, 50));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("3.");
        jLabel4.setName("jLabel4"); // NOI18N
        jPanel8.add(jLabel4);
        jLabel4.setBounds(10, 70, 20, 19);

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(50, 50, 50));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel5.setText("2.");
        jLabel5.setName("jLabel5"); // NOI18N
        jPanel8.add(jLabel5);
        jLabel5.setBounds(10, 50, 20, 19);

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(50, 50, 50));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel7.setText("4.");
        jLabel7.setName("jLabel7"); // NOI18N
        jPanel8.add(jLabel7);
        jLabel7.setBounds(10, 90, 20, 19);

        lblDiagnosa1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa1.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa1.setText("-");
        lblDiagnosa1.setName("lblDiagnosa1"); // NOI18N
        jPanel8.add(lblDiagnosa1);
        lblDiagnosa1.setBounds(30, 30, 170, 14);

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(50, 50, 50));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel9.setText("1.");
        jLabel9.setName("jLabel9"); // NOI18N
        jPanel8.add(jLabel9);
        jLabel9.setBounds(10, 160, 20, 14);

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(50, 50, 50));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel11.setText("2.");
        jLabel11.setName("jLabel11"); // NOI18N
        jPanel8.add(jLabel11);
        jLabel11.setBounds(10, 180, 20, 19);

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(50, 50, 50));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel12.setText("3.");
        jLabel12.setName("jLabel12"); // NOI18N
        jPanel8.add(jLabel12);
        jLabel12.setBounds(10, 200, 20, 19);

        jLabel14.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(50, 50, 50));
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel14.setText("4.");
        jLabel14.setName("jLabel14"); // NOI18N
        jPanel8.add(jLabel14);
        jLabel14.setBounds(10, 220, 20, 19);

        jLabel25.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(50, 50, 50));
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel25.setText("Diagnosa Resume :");
        jLabel25.setName("jLabel25"); // NOI18N
        jPanel8.add(jLabel25);
        jLabel25.setBounds(20, 10, 120, 14);

        lblDiagnosa2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa2.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa2.setText("-");
        lblDiagnosa2.setName("lblDiagnosa2"); // NOI18N
        jPanel8.add(lblDiagnosa2);
        lblDiagnosa2.setBounds(30, 50, 170, 14);

        lblDiagnosa3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa3.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa3.setText("-");
        lblDiagnosa3.setName("lblDiagnosa3"); // NOI18N
        jPanel8.add(lblDiagnosa3);
        lblDiagnosa3.setBounds(30, 70, 170, 14);

        lblDiagnosa4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa4.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa4.setText("-");
        lblDiagnosa4.setName("lblDiagnosa4"); // NOI18N
        jPanel8.add(lblDiagnosa4);
        lblDiagnosa4.setBounds(30, 90, 170, 14);

        lblDiagnosa5.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa5.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDiagnosa5.setText("-");
        lblDiagnosa5.setName("lblDiagnosa5"); // NOI18N
        jPanel8.add(lblDiagnosa5);
        lblDiagnosa5.setBounds(30, 110, 170, 14);

        lblProsedur1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur1.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur1.setText("-");
        lblProsedur1.setName("lblProsedur1"); // NOI18N
        jPanel8.add(lblProsedur1);
        lblProsedur1.setBounds(30, 160, 170, 14);

        lblProsedur2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur2.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur2.setText("-");
        lblProsedur2.setName("lblProsedur2"); // NOI18N
        jPanel8.add(lblProsedur2);
        lblProsedur2.setBounds(30, 180, 170, 14);

        lblProsedur3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur3.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur3.setText("-");
        lblProsedur3.setName("lblProsedur3"); // NOI18N
        jPanel8.add(lblProsedur3);
        lblProsedur3.setBounds(30, 200, 170, 14);

        lblProsedur4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur4.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblProsedur4.setText("-");
        lblProsedur4.setName("lblProsedur4"); // NOI18N
        jPanel8.add(lblProsedur4);
        lblProsedur4.setBounds(30, 220, 170, 14);

        jPanel9.add(jPanel8);

        FormMenu1.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setViewportView(FormMenu1);
        FormMenu1.getAccessibleContext().setAccessibleParent(PanelBerkas);

        PanelBerkas.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(10);  // Adjust for unit scroll speed
        jScrollPane1.getVerticalScrollBar().setBlockIncrement(50);  // Adjust for block scroll speed

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jPanel4.setName("jPanel4"); // NOI18N
        jPanel4.setPreferredSize(new java.awt.Dimension(55, 80));
        jPanel4.setLayout(new javax.swing.BoxLayout(jPanel4, javax.swing.BoxLayout.PAGE_AXIS));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));
        jPanel7.setName("jPanel7"); // NOI18N
        jPanel7.setPreferredSize(new java.awt.Dimension(200, 40));
        jPanel7.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 50, 5));

        BtnSimpanDiagnosa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpanDiagnosa.setMnemonic('S');
        BtnSimpanDiagnosa.setText("Simpan");
        BtnSimpanDiagnosa.setToolTipText("Alt+S");
        BtnSimpanDiagnosa.setAlignmentY(0.0F);
        BtnSimpanDiagnosa.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        BtnSimpanDiagnosa.setGlassColor(new java.awt.Color(0, 102, 102));
        BtnSimpanDiagnosa.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        BtnSimpanDiagnosa.setIconTextGap(0);
        BtnSimpanDiagnosa.setMargin(new java.awt.Insets(0, 2, 2, 0));
        BtnSimpanDiagnosa.setName("BtnSimpanDiagnosa"); // NOI18N
        BtnSimpanDiagnosa.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnSimpanDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpanDiagnosaActionPerformed(evt);
            }
        });
        jPanel7.add(BtnSimpanDiagnosa);

        BtnHapusDiagnosa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapusDiagnosa.setMnemonic('H');
        BtnHapusDiagnosa.setText("Hapus");
        BtnHapusDiagnosa.setToolTipText("Alt+H");
        BtnHapusDiagnosa.setAlignmentY(0.0F);
        BtnHapusDiagnosa.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        BtnHapusDiagnosa.setGlassColor(new java.awt.Color(153, 0, 0));
        BtnHapusDiagnosa.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        BtnHapusDiagnosa.setIconTextGap(0);
        BtnHapusDiagnosa.setMargin(new java.awt.Insets(0, 2, 2, 0));
        BtnHapusDiagnosa.setName("BtnHapusDiagnosa"); // NOI18N
        BtnHapusDiagnosa.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapusDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusDiagnosaActionPerformed(evt);
            }
        });
        jPanel7.add(BtnHapusDiagnosa);

        jPanel4.add(jPanel7);

        jSeparator1.setName("jSeparator1"); // NOI18N
        jPanel4.add(jSeparator1);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setName("jPanel10"); // NOI18N
        jPanel10.setPreferredSize(new java.awt.Dimension(200, 40));

        btnGabung.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/item.png"))); // NOI18N
        btnGabung.setMnemonic('G');
        btnGabung.setText("Gabung Berkas");
        btnGabung.setToolTipText("Alt+G");
        btnGabung.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnGabung.setGlassColor(new java.awt.Color(0, 153, 51));
        btnGabung.setName("btnGabung"); // NOI18N
        btnGabung.setPreferredSize(new java.awt.Dimension(150, 30));
        btnGabung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGabungActionPerformed(evt);
            }
        });
        btnGabung.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnGabungKeyPressed(evt);
            }
        });
        jPanel10.add(btnGabung);

        jPanel4.add(jPanel10);

        PanelBerkas.add(jPanel4, java.awt.BorderLayout.PAGE_END);

        jPanel5.add(PanelBerkas);

        PanelINACBG.setBackground(new java.awt.Color(255, 255, 255));
        PanelINACBG.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Bridging E-Klaim", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11))); // NOI18N
        PanelINACBG.setName("PanelINACBG"); // NOI18N
        PanelINACBG.setPreferredSize(new java.awt.Dimension(500, 43));
        PanelINACBG.setLayout(new java.awt.BorderLayout(1, 1));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setPreferredSize(new java.awt.Dimension(192, 620));
        jPanel3.setLayout(new java.awt.BorderLayout());

        panelInacbg.setName("panelInacbg"); // NOI18N
        panelInacbg.setPreferredSize(new java.awt.Dimension(55, 100));
        panelInacbg.setLayout(new java.awt.BorderLayout());
        jPanel3.add(panelInacbg, java.awt.BorderLayout.CENTER);

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setActionCommand("Lihat Billing");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setLabel("Lihat Billing");
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        jPanel3.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        PanelINACBG.add(jPanel3, java.awt.BorderLayout.CENTER);

        panelInvoices.setName("panelInvoices"); // NOI18N
        panelInvoices.setPreferredSize(new java.awt.Dimension(55, 350));
        panelInvoices.setLayout(new java.awt.BorderLayout());
        PanelINACBG.add(panelInvoices, java.awt.BorderLayout.PAGE_END);

        jPanel5.add(PanelINACBG);

        internalFrame1.add(jPanel5, java.awt.BorderLayout.CENTER);

        jPanel2.setName("jPanel2"); // NOI18N
        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass6.setName("panelGlass6"); // NOI18N
        panelGlass6.setPreferredSize(new java.awt.Dimension(55, 55));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Periode :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass6.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass6.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass6.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass6.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass6.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(200, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass6.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnCari);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnAll);

        jLabel10.setText("Record :");
        jLabel10.setName("jLabel10"); // NOI18N
        jLabel10.setPreferredSize(new java.awt.Dimension(100, 30));
        panelGlass6.add(jLabel10);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(100, 30));
        panelGlass6.add(LCount);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setGlassColor(new java.awt.Color(255, 0, 51));
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnKeluar);

        lblCoderNIK.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblCoderNIK.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCoderNIK.setText("Coder");
        lblCoderNIK.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblCoderNIK.setName("lblCoderNIK"); // NOI18N
        lblCoderNIK.setPreferredSize(new java.awt.Dimension(300, 16));
        panelGlass6.add(lblCoderNIK);

        jPanel2.add(panelGlass6, java.awt.BorderLayout.PAGE_END);

        internalFrame1.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        Window[] wins = Window.getWindows();
        for (Window win : wins) {
            if (win instanceof JDialog) {
                win.dispose();
            }
        }
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        }
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        terbitsep = "";
        BtnCariActionPerformed(null);
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            TCari.setText("");
        } else {
            Valid.pindah(evt, TCari, BtnKeluar);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCari.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        tampilkasir();
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void tbRalanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbRalanMouseClicked
        if (tabModekasir.getRowCount() != 0) {
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbRalanMouseClicked

    private void btnGabungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGabungActionPerformed
        // Validasi: pastikan ada baris yang dipilih
        if (tbRalan.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null,
                    "Silahkan Pilih Data Yang Akan Anda Gabungkan...!!!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Set cursor wait di EDT sebelum mulai proses berat
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // Jalankan semua proses berat di background thread
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private String errorMsg = null;

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // 🔹 FIX: Reset counter agar logika dokter ke-2 & ke-3 berjalan benar
                    i = 0;

                    // 🔹 FIX: Inisialisasi variabel 'tanggal' di awal agar tidak null di section Resep
                    tanggal = "";
                    if (Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?", lblNoRawat.getText()).equals("Ralan")) {
                        tanggal = Sequel.cariIsi("select DATE_FORMAT(tgl_registrasi, '%d-%m-%Y') from reg_periksa where no_rawat=?", lblNoRawat.getText());
                    } else {
                        tanggal = Sequel.cariIsi("select DATE_FORMAT(tgl_keluar, '%d-%m-%Y') from kamar_inap where no_rawat=? order by tgl_keluar desc limit 1 ", lblNoRawat.getText());
                    }

                    // Ambil nilai SEP
                    if (tbRalan.getValueAt(tbRalan.getSelectedRow(), 8) != null) {
                        sep = tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString();
                    } else {
                        sep = tbRalan.getValueAt(tbRalan.getSelectedRow(), 3).toString() + " " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 4).toString();
                    }

                    List<JasperPrint> jasperPrintList = new ArrayList<JasperPrint>();
                    Map<String, Object> param = new HashMap<>();

                    // ================== RESUME PASIEN ==================
                    if (Sequel.cariInteger("select count(*) from resume_pasien where no_rawat=?", lblNoRawat.getText()) > 0) {
                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("emailrs", akses.getemailrs());
                        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                        param.put("norawat", lblNoRawat.getText());

                        if (Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?", lblNoRawat.getText()).equals("Ralan")) {
                            param.put("ruang", Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on reg_periksa.kd_poli=poliklinik.kd_poli where reg_periksa.no_rawat=?", lblNoRawat.getText()));
                            param.put("tanggalkeluar", tanggal);
                        } else {
                            param.put("ruang", Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1 ", lblNoRawat.getText()));
                            param.put("tanggalkeluar", tanggal);
                        }

                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", lblNoRawat.getText());
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + lblNoRawat.getText() + "\nID " + (finger.equals("") ? tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString() : finger) + "\n" + tanggal);

                        try {
                            JasperPrint resume = JasperFillManager.fillReport("./report/rptLaporanResume.jasper", param, connect);
                            jasperPrintList.add(resume);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    // end of cari resume

                    // ================== SURAT KONTROL ==================
                    String noRM = tbRalan.getValueAt(tbRalan.getSelectedRow(), 3).toString();
                    String tglSEP = tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(0, 10);
                    if (Sequel.cariInteger(
                            "SELECT COUNT(*) FROM bridging_sep sep "
                            + "INNER JOIN bridging_surat_kontrol_bpjs sk ON sk.no_sep = sep.no_sep "
                            + "INNER JOIN pasien p ON p.no_rkm_medis = sep.nomr "
                            + "WHERE p.no_rkm_medis=? AND DATE(sk.tgl_rencana)=?",
                            noRM, tglSEP) > 0) {

                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
                        param.put("norawat", lblNoRawat.getText());
                        param.put("noRM", noRM);
                        param.put("tglSEP", tglSEP);

                        try {
                            JasperPrint surkon = JasperFillManager.fillReport(
                                    "./report/rptBridgingSuratKontrol2.jasper", param, connect);
                            jasperPrintList.add(surkon);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName())
                                    .log(Level.SEVERE, null, ex);
                        }
                    }
                    // ================== End Surat Kontrol ==================

                    // ================== SEP ==================
                    if (Sequel.cariInteger("select count(*) from bridging_sep where no_rawat=? and jnspelayanan='2'", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from bridging_sep_internal where no_rawat=? and jnspelayanan='2'", lblNoRawat.getText()) > 0) {
                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("prb", Sequel.cariIsi("select bpjs_prb.prb from bpjs_prb where bpjs_prb.no_sep=?", sep));
                        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
                        param.put("parameter", sep);
                        try {
                            JasperPrint sepReport = JasperFillManager.fillReport("./report/rptBridgingSEP2.jasper", param, connect);
                            jasperPrintList.add(sepReport);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    // end of cari sep

                    // ================== HASIL PERIKSA LAB ==================
                    if (Sequel.cariInteger("select count(*) from periksa_lab where no_rawat=? and status='Ralan'", lblNoRawat.getText()) > 0) {
                        try (PreparedStatement pslab = koneksi.prepareStatement(
                                "select no_rawat,tgl_periksa,jam from periksa_lab where no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)")) {
                            pslab.setString(1, lblNoRawat.getText());
                            try (ResultSet rslab = pslab.executeQuery()) {
                                while (rslab.next()) {
                                    try (PreparedStatement ps4 = koneksi.prepareStatement(
                                            "select periksa_lab.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.umur,petugas.nama,DATE_FORMAT(periksa_lab.tgl_periksa,'%d-%m-%Y') as tgl_periksa,periksa_lab.jam,periksa_lab.nip,"
                                            + "periksa_lab.dokter_perujuk,periksa_lab.kd_dokter,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat,dokter.nm_dokter,DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') as lahir "
                                            + "from periksa_lab inner join reg_periksa inner join pasien inner join petugas  inner join dokter inner join kelurahan inner join kecamatan inner join kabupaten "
                                            + "on periksa_lab.no_rawat=reg_periksa.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and periksa_lab.nip=petugas.nip and periksa_lab.kd_dokter=dokter.kd_dokter "
                                            + "and pasien.kd_kel=kelurahan.kd_kel and pasien.kd_kec=kecamatan.kd_kec and pasien.kd_kab=kabupaten.kd_kab where periksa_lab.kategori='PK' and "
                                            + "periksa_lab.tgl_periksa=? and periksa_lab.jam=? and periksa_lab.no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)")) {
                                        ps4.setString(1, rslab.getString("tgl_periksa"));
                                        ps4.setString(2, rslab.getString("jam"));
                                        ps4.setString(3, rslab.getString("no_rawat"));
                                        try (ResultSet rs = ps4.executeQuery()) {
                                            while (rs.next()) {
                                                kamar = Sequel.cariIsi("select ifnull(kamar_inap.kd_kamar,'') from kamar_inap where kamar_inap.no_rawat='" + rs.getString("no_rawat") + "' order by kamar_inap.tgl_masuk desc limit 1");
                                                if (!kamar.equals("")) {
                                                    namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal "
                                                            + " where kamar.kd_kamar='" + kamar + "' ");
                                                    kamar = "Kamar";
                                                } else if (kamar.equals("")) {
                                                    kamar = "Poli";
                                                    namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli "
                                                            + "where reg_periksa.no_rawat='" + rs.getString("no_rawat") + "'");
                                                }
                                                param.put("noperiksa", rs.getString("no_rawat"));
                                                param.put("norm", rs.getString("no_rkm_medis"));
                                                param.put("namapasien", rs.getString("nm_pasien"));
                                                param.put("jkel", rs.getString("jk"));
                                                param.put("umur", rs.getString("umur"));
                                                param.put("pengirim", Sequel.cariIsi("select dokter.nm_dokter from dokter where dokter.kd_dokter=?", rs.getString("dokter_perujuk")));
                                                param.put("tanggal", rs.getString("tgl_periksa"));
                                                param.put("penjab", rs.getString("nm_dokter"));
                                                param.put("petugas", rs.getString("nama"));
                                                param.put("jam", rs.getString("jam"));
                                                param.put("alamat", rs.getString("alamat"));
                                                param.put("kamar", kamar);
                                                param.put("namakamar", namakamar);
                                                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("kd_dokter"));
                                                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nm_dokter") + "\nID " + (finger.equals("") ? rs.getString("kd_dokter") : finger) + "\n" + rs.getString("tgl_periksa"));
                                                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nip"));
                                                param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nip") : finger) + "\n" + rs.getString("tgl_periksa"));
                                                Sequel.queryu("delete from temporary_lab");

                                                try (PreparedStatement ps2 = koneksi.prepareStatement(
                                                        "select jns_perawatan_lab.kd_jenis_prw,jns_perawatan_lab.nm_perawatan,periksa_lab.biaya from periksa_lab inner join jns_perawatan_lab "
                                                        + "on periksa_lab.kd_jenis_prw=jns_perawatan_lab.kd_jenis_prw where periksa_lab.kategori='PK' and periksa_lab.no_rawat=? and periksa_lab.tgl_periksa=? "
                                                        + "and periksa_lab.jam=?")) {
                                                    ps2.setString(1, rs.getString("no_rawat"));
                                                    ps2.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
                                                    ps2.setString(3, rs.getString("jam"));
                                                    try (ResultSet rs2 = ps2.executeQuery()) {
                                                        while (rs2.next()) {
                                                            Sequel.menyimpan("temporary_lab", "'0','" + rs2.getString("nm_perawatan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");
                                                            try (PreparedStatement ps3 = koneksi.prepareStatement(
                                                                    "select template_laboratorium.Pemeriksaan, detail_periksa_lab.nilai,template_laboratorium.satuan,detail_periksa_lab.nilai_rujukan,detail_periksa_lab.biaya_item,"
                                                                    + "detail_periksa_lab.keterangan,detail_periksa_lab.kd_jenis_prw from detail_periksa_lab inner join template_laboratorium on detail_periksa_lab.id_template=template_laboratorium.id_template "
                                                                    + "where detail_periksa_lab.no_rawat=? and detail_periksa_lab.kd_jenis_prw=? and detail_periksa_lab.tgl_periksa=? and detail_periksa_lab.jam=? order by template_laboratorium.urut")) {
                                                                ps3.setString(1, rs.getString("no_rawat"));
                                                                ps3.setString(2, rs2.getString("kd_jenis_prw"));
                                                                ps3.setString(3, Valid.SetTgl(rs.getString("tgl_periksa")));
                                                                ps3.setString(4, rs.getString("jam"));
                                                                try (ResultSet rs3 = ps3.executeQuery()) {
                                                                    while (rs3.next()) {
                                                                        Sequel.menyimpan("temporary_lab", "'0','  " + rs3.getString("Pemeriksaan") + "','" + rs3.getString("nilai").replaceAll("'", "`") + "','" + rs3.getString("satuan")
                                                                                + "','" + rs3.getString("nilai_rujukan") + "','" + rs3.getString("keterangan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                param.put("namars", akses.getnamars());
                                                param.put("alamatrs", akses.getalamatrs());
                                                param.put("kotars", akses.getkabupatenrs());
                                                param.put("propinsirs", akses.getpropinsirs());
                                                param.put("kontakrs", akses.getkontakrs());
                                                param.put("emailrs", akses.getemailrs());
                                                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                                try (PreparedStatement pspermintaan = koneksi.prepareStatement(
                                                        "select noorder,DATE_FORMAT(tgl_permintaan,'%d-%m-%Y') as tgl_permintaan,jam_permintaan,diagnosa_klinis from permintaan_lab where "
                                                        + "no_rawat=? and tgl_hasil=? and jam_hasil=?")) {
                                                    pspermintaan.setString(1, rs.getString("no_rawat"));
                                                    pspermintaan.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
                                                    pspermintaan.setString(3, rs.getString("jam"));
                                                    try (ResultSet rspermintaan = pspermintaan.executeQuery()) {
                                                        if (rspermintaan.next()) {
                                                            param.put("nopermintaan", rspermintaan.getString("noorder"));
                                                            param.put("tanggalpermintaan", rspermintaan.getString("tgl_permintaan"));
                                                            param.put("jampermintaan", rspermintaan.getString("jam_permintaan"));
                                                            param.put("indikasiklinis", rspermintaan.getString("diagnosa_klinis"));
                                                            try {
                                                                JasperPrint hasilLab = JasperFillManager.fillReport("./report/rptPeriksaLabPermintaan.jasper", param, connect);
                                                                jasperPrintList.add(hasilLab);
                                                            } catch (JRException ex) {
                                                                Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                                                            }
                                                        } else {
                                                            try {
                                                                JasperPrint hasilLab = JasperFillManager.fillReport("./report/rptPeriksaLab.jasper", param, connect);
                                                                jasperPrintList.add(hasilLab);
                                                            } catch (JRException ex) {
                                                                Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Notif Lab : " + e);
                        }
                    }
                    //end of hasil periksa lab

                    // ================== HASIL PERIKSA RADIOLOGI ==================
                    if (Sequel.cariInteger("select count(*) from periksa_radiologi where no_rawat=? and status='Ralan'", lblNoRawat.getText()) > 0) {
                        pemeriksaan = "";
                        try (PreparedStatement psrad = koneksi.prepareStatement(
                                "select no_rawat,tgl_periksa,jam from periksa_radiologi where no_rawat=?")) {
                            psrad.setString(1, lblNoRawat.getText());
                            try (ResultSet rsrad = psrad.executeQuery()) {
                                while (rsrad.next()) {
                                    try (PreparedStatement ps2 = koneksi.prepareStatement(
                                            "select jns_perawatan_radiologi.kd_jenis_prw,jns_perawatan_radiologi.nm_perawatan,periksa_radiologi.biaya,"
                                            + "periksa_radiologi.kd_dokter,periksa_radiologi.nip,periksa_radiologi.proyeksi,periksa_radiologi.kV,periksa_radiologi.mAS,periksa_radiologi.FFD,"
                                            + "periksa_radiologi.BSF,periksa_radiologi.inak,periksa_radiologi.jml_penyinaran,periksa_radiologi.dosis from periksa_radiologi inner join jns_perawatan_radiologi "
                                            + "on periksa_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw where periksa_radiologi.no_rawat=? and periksa_radiologi.tgl_periksa=? "
                                            + "and periksa_radiologi.jam=?")) {
                                        ps2.setString(1, rsrad.getString("no_rawat"));
                                        ps2.setString(2, rsrad.getString("tgl_periksa"));
                                        ps2.setString(3, rsrad.getString("jam"));
                                        try (ResultSet rs2 = ps2.executeQuery()) {
                                            while (rs2.next()) {
                                                pemeriksaan = rs2.getString("nm_perawatan") + ", " + pemeriksaan;
                                                kdpenjab = rs2.getString("kd_dokter");
                                                kdpetugas = rs2.getString("nip");
                                            }
                                        }
                                    }
                                    kamar = Sequel.cariIsi("select ifnull(kd_kamar,'') from kamar_inap where no_rawat='" + lblNoRawat.getText() + "' order by tgl_masuk desc limit 1");
                                    if (!kamar.equals("")) {
                                        namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal "
                                                + " where kamar.kd_kamar='" + kamar + "' ");
                                        kamar = "Kamar";
                                    } else if (kamar.equals("")) {
                                        kamar = "Poli";
                                        namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli "
                                                + "where reg_periksa.no_rawat='" + lblNoRawat.getText() + "'");
                                    }

                                    try (PreparedStatement ps5 = koneksi.prepareStatement("select hasil_radiologi.hasil from hasil_radiologi where hasil_radiologi.no_rawat=? and hasil_radiologi.tgl_periksa=? and hasil_radiologi.jam=?")) {
                                        ps5.setString(1, rsrad.getString("no_rawat"));
                                        ps5.setString(2, rsrad.getString("tgl_periksa"));
                                        ps5.setString(3, rsrad.getString("jam"));
                                        try (ResultSet rs5 = ps5.executeQuery()) {
                                            // ✅ FIX: Update UI component via SwingUtilities.invokeLater
                                            final String hasilRadiologi = rs5.next() ? rs5.getString("hasil") : "";
                                            SwingUtilities.invokeLater(() -> HasilPeriksa.setText(hasilRadiologi));
                                        }
                                    }

                                    // ✅ FIX: Update Petugas via SwingUtilities.invokeLater
                                    final String namaPetugas = Sequel.cariIsi("select petugas.nama from periksa_radiologi inner join petugas on petugas.nip=periksa_radiologi.nip where periksa_radiologi.no_rawat=? ", rsrad.getString("no_rawat"));
                                    SwingUtilities.invokeLater(() -> Petugas.setText(namaPetugas));

                                    param.put("noperiksa", lblNoRawat.getText());
                                    param.put("norm", lblNoRM.getText());
                                    param.put("namapasien", Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                                    param.put("jkel", Sequel.cariIsi("select pasien.jk from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                                    param.put("umur", Sequel.cariIsi("select pasien.umur from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                                    param.put("lahir", Sequel.cariIsi("select DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                                    param.put("pengirim", tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString());
                                    param.put("tanggal", Valid.SetTgl3(Sequel.cariIsi("select tgl_periksa from periksa_radiologi where no_rawat=? ", lblNoRawat.getText())));
                                    param.put("penjab", Sequel.cariIsi("select dokter.nm_dokter from periksa_radiologi inner join dokter on dokter.kd_dokter=periksa_radiologi.kd_dokter where periksa_radiologi.no_rawat=? ", lblNoRawat.getText()));
                                    param.put("petugas", Petugas.getText());
                                    param.put("alamat", Sequel.cariIsi("select pasien.alamat from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                                    param.put("kamar", kamar);
                                    param.put("namakamar", namakamar);
                                    param.put("pemeriksaan", pemeriksaan);
                                    param.put("jam", rsrad.getString("jam"));
                                    param.put("namars", akses.getnamars());
                                    param.put("alamatrs", akses.getalamatrs());
                                    param.put("kotars", akses.getkabupatenrs());
                                    param.put("propinsirs", akses.getpropinsirs());
                                    param.put("kontakrs", akses.getkontakrs());
                                    param.put("emailrs", akses.getemailrs());
                                    param.put("hasil", HasilPeriksa.getText());
                                    param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                    finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpenjab);
                                    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString() + "\nID " + (finger.equals("") ? kdpenjab : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));
                                    finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpetugas);
                                    param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + Petugas.getText() + "\nID " + (finger.equals("") ? kdpetugas : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));
                                    try {
                                        JasperPrint hasilrad = JasperFillManager.fillReport("./report/rptPeriksaRadiologi.jasper", param, connect);
                                        jasperPrintList.add(hasilrad);
                                    } catch (JRException ex) {
                                        Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                                    }
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Notif Radiologi : " + e);
                        }
                    }
                    // end of hasil radiologi

                    // ================== TRIASE IGD ==================
                    if (Sequel.cariInteger("select count(*) from data_triase_igd where no_rawat=?", lblNoRawat.getText()) > 0) {
                        try {
                            param.put("namars", akses.getnamars());
                            param.put("alamatrs", akses.getalamatrs());
                            param.put("kotars", akses.getkabupatenrs());
                            param.put("propinsirs", akses.getpropinsirs());
                            param.put("kontakrs", akses.getkontakrs());
                            param.put("emailrs", akses.getemailrs());
                            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                            // ====== QUERY SKALA 1 & 2 (data_triase_igdprimer) ======
                            PreparedStatement ps = koneksi.prepareStatement(
                                    "select data_triase_igdprimer.keluhan_utama,data_triase_igdprimer.kebutuhan_khusus,data_triase_igdprimer.catatan,"
                                    + "data_triase_igdprimer.plan,data_triase_igdprimer.tanggaltriase,data_triase_igdprimer.nik,data_triase_igd.tekanan_darah,"
                                    + "data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,"
                                    + "data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan, "
                                    + "data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdprimer inner join data_triase_igd "
                                    + "inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on "
                                    + "data_triase_igd.no_rawat=data_triase_igdprimer.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat "
                                    + "and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdprimer.nik "
                                    + "and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?");
                            try {
                                ps.setString(1, lblNoRawat.getText());
                                rs = ps.executeQuery();

                                if (rs.next()) {
                                    // Set parameters for report
                                    param.put("norawat", rs.getString("no_rawat"));
                                    param.put("norm", rs.getString("no_rkm_medis"));
                                    param.put("namapasien", rs.getString("nm_pasien"));
                                    param.put("tanggallahir", rs.getDate("tgl_lahir"));
                                    param.put("jk", rs.getString("jk").replaceAll("L", "Laki-Laki").replaceAll("P", "Perempuan"));
                                    param.put("tanggalkunjungan", rs.getDate("tgl_kunjungan"));
                                    param.put("jamkunjungan", rs.getString("tgl_kunjungan").toString().substring(11, 19));
                                    param.put("caradatang", rs.getString("cara_masuk"));
                                    param.put("macamkasus", rs.getString("macam_kasus"));
                                    param.put("keluhanutama", rs.getString("keluhan_utama"));
                                    param.put("kebutuhankhusus", rs.getString("kebutuhan_khusus"));
                                    param.put("plan", rs.getString("plan"));
                                    param.put("tanggaltriase", rs.getDate("tanggaltriase"));
                                    param.put("jamtriase", rs.getString("tanggaltriase").toString().substring(11, 19));
                                    param.put("pegawai", rs.getString("nama"));
                                    param.put("catatan", rs.getString("catatan"));
                                    param.put("tandavital", "Suhu (C) : " + rs.getString("suhu") + ", Nyeri : " + rs.getString("nyeri") + ", Tensi : " + rs.getString("tekanan_darah") + ", Nadi(/menit) : " + rs.getString("nadi") + ", Saturasi O²(%) : " + rs.getString("saturasi_o2") + ", Respirasi(/menit) : " + rs.getString("pernapasan"));

                                    String finger = Sequel.cariIsi("SELECT sha1(sidikjari.sidikjari) FROM sidikjari INNER JOIN pegawai ON pegawai.id = sidikjari.id WHERE pegawai.nik = ?", rs.getString("nik"));
                                    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nik") : finger) + "\n" + Valid.SetTgl3(rs.getString("tanggaltriase")));

                                    // Loop through scales 1 and 2
                                    for (int skala = 1; skala <= 2; skala++) {
                                        // Kosongkan tabel temporary sebelum menambahkan data baru
                                        Sequel.queryu("TRUNCATE TABLE temporary");

                                        String tableName = "data_triase_igddetail_skala" + skala;
                                        String scaleName = "master_triase_skala" + skala;

                                        // ====== QUERY DETAIL SKALA (ps6, rs6) ======
                                        PreparedStatement ps6 = koneksi.prepareStatement(
                                                "SELECT master_triase_pemeriksaan.kode_pemeriksaan, master_triase_pemeriksaan.nama_pemeriksaan "
                                                + "FROM master_triase_pemeriksaan "
                                                + "INNER JOIN " + scaleName + " ON master_triase_pemeriksaan.kode_pemeriksaan = " + scaleName + ".kode_pemeriksaan "
                                                + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                                + "WHERE " + tableName + ".no_rawat = ? "
                                                + "GROUP BY master_triase_pemeriksaan.kode_pemeriksaan "
                                                + "ORDER BY master_triase_pemeriksaan.kode_pemeriksaan");
                                        try {
                                            ps6.setString(1, lblNoRawat.getText());
                                            ResultSet rs6 = ps6.executeQuery();
                                            try {
                                                while (rs6.next()) {
                                                    String datatriase = "";

                                                    // ====== QUERY PENGKAJIAN SKALA (ps7, rs7) ======
                                                    PreparedStatement ps7 = koneksi.prepareStatement(
                                                            "SELECT " + scaleName + ".pengkajian_skala" + skala + " "
                                                            + "FROM " + scaleName + " "
                                                            + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                                            + "WHERE " + scaleName + ".kode_pemeriksaan = ? AND " + tableName + ".no_rawat = ? "
                                                            + "ORDER BY " + tableName + ".kode_skala" + skala);
                                                    try {
                                                        ps7.setString(1, rs6.getString("kode_pemeriksaan"));
                                                        ps7.setString(2, lblNoRawat.getText());
                                                        ResultSet rs7 = ps7.executeQuery();
                                                        try {
                                                            while (rs7.next()) {
                                                                datatriase = rs7.getString("pengkajian_skala" + skala) + ", " + datatriase;
                                                            }
                                                        } finally {
                                                            if (rs7 != null) {
                                                                try {
                                                                    rs7.close();
                                                                } catch (SQLException e) {
                                                                }
                                                            }
                                                            if (ps7 != null) {
                                                                try {
                                                                    ps7.close();
                                                                } catch (SQLException e) {
                                                                }
                                                            }
                                                        }
                                                    } catch (Exception e) {
                                                        System.out.println("Notif ps7 Skala " + skala + " : " + e);
                                                    }

                                                    if (datatriase.endsWith(", ")) {
                                                        datatriase = datatriase.substring(0, datatriase.length() - 2);
                                                    }

                                                    Sequel.menyimpan2("temporary", "'1','" + rs6.getString("nama_pemeriksaan") + "','" + datatriase + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + akses.getalamatip() + "'", "Transaksi");
                                                }
                                            } finally {
                                                if (rs6 != null) {
                                                    try {
                                                        rs6.close();
                                                    } catch (SQLException e) {
                                                    }
                                                }
                                                if (ps6 != null) {
                                                    try {
                                                        ps6.close();
                                                    } catch (SQLException e) {
                                                    }
                                                }
                                            }
                                        } catch (Exception e) {
                                            System.out.println("Notif ps6 Skala " + skala + " : " + e);
                                        }

                                        try {
                                            JasperPrint triase = JasperFillManager.fillReport("./report/rptLembarTriaseSkala" + skala + ".jasper", param, connect);
                                            jasperPrintList.add(triase);
                                        } catch (JRException ex) {
                                            Logger.getLogger(DlgGabungBerkasKlaimRanap.class.getName()).log(Level.SEVERE, null, ex);
                                        }
                                        // Exit loop after generating report for skala 1 only
                                        if (skala == 1) {
                                            break;
                                        }
                                    }
                                } else {
                                    // ====== QUERY SKALA 3, 4, 5 (data_triase_igdsekunder) ======
                                    PreparedStatement ps1 = koneksi.prepareStatement(
                                            "select data_triase_igdsekunder.anamnesa_singkat,data_triase_igdsekunder.catatan,"
                                            + "data_triase_igdsekunder.plan,data_triase_igdsekunder.tanggaltriase,data_triase_igdsekunder.nik,data_triase_igd.tekanan_darah,"
                                            + "data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,"
                                            + "data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan, "
                                            + "data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdsekunder inner join data_triase_igd "
                                            + "inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on "
                                            + "data_triase_igd.no_rawat=data_triase_igdsekunder.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat "
                                            + "and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdsekunder.nik "
                                            + "and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?");
                                    try {
                                        ps1.setString(1, lblNoRawat.getText());
                                        rs = ps1.executeQuery();

                                        if (rs.next()) {
                                            param.put("norawat", rs.getString("no_rawat"));
                                            param.put("norm", rs.getString("no_rkm_medis"));
                                            param.put("namapasien", rs.getString("nm_pasien"));
                                            param.put("tanggallahir", rs.getDate("tgl_lahir"));
                                            param.put("jk", rs.getString("jk").replaceAll("L", "Laki-Laki").replaceAll("P", "Perempuan"));
                                            param.put("tanggalkunjungan", rs.getDate("tgl_kunjungan"));
                                            param.put("jamkunjungan", rs.getString("tgl_kunjungan").toString().substring(11, 19));
                                            param.put("caradatang", rs.getString("cara_masuk"));
                                            param.put("macamkasus", rs.getString("macam_kasus"));
                                            param.put("keluhanutama", rs.getString("anamnesa_singkat"));
                                            param.put("plan", rs.getString("plan"));
                                            param.put("tanggaltriase", rs.getDate("tanggaltriase"));
                                            param.put("jamtriase", rs.getString("tanggaltriase").toString().substring(11, 19));
                                            param.put("pegawai", rs.getString("nama"));
                                            param.put("catatan", rs.getString("catatan"));
                                            param.put("tandavital", "Suhu (C) : " + rs.getString("suhu") + ", Nyeri : " + rs.getString("nyeri") + ", Tensi : " + rs.getString("tekanan_darah") + ", Nadi(/menit) : " + rs.getString("nadi") + ", Saturasi O²(%) : " + rs.getString("saturasi_o2") + ", Respirasi(/menit) : " + rs.getString("pernapasan"));
                                            finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nik"));
                                            param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nik") : finger) + "\n" + Valid.SetTgl3(rs.getString("tanggaltriase")));

                                            // Loop through scales 3, 4, and 5
                                            for (int skala = 3; skala <= 5; skala++) {
                                                // Kosongkan tabel temporary sebelum menambahkan data baru
                                                Sequel.queryu("TRUNCATE TABLE temporary");
                                                String tableName = "data_triase_igddetail_skala" + skala;
                                                String scaleName = "master_triase_skala" + skala;

                                                // ====== QUERY DETAIL SKALA (ps6, rs6) ======
                                                PreparedStatement ps6 = koneksi.prepareStatement(
                                                        "SELECT master_triase_pemeriksaan.kode_pemeriksaan, master_triase_pemeriksaan.nama_pemeriksaan "
                                                        + "FROM master_triase_pemeriksaan "
                                                        + "INNER JOIN " + scaleName + " ON master_triase_pemeriksaan.kode_pemeriksaan = " + scaleName + ".kode_pemeriksaan "
                                                        + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                                        + "WHERE " + tableName + ".no_rawat = ? "
                                                        + "GROUP BY master_triase_pemeriksaan.kode_pemeriksaan "
                                                        + "ORDER BY master_triase_pemeriksaan.kode_pemeriksaan");
                                                try {
                                                    ps6.setString(1, lblNoRawat.getText());
                                                    ResultSet rs6 = ps6.executeQuery();
                                                    try {
                                                        while (rs6.next()) {
                                                            String datatriase = "";

                                                            // ====== QUERY PENGKAJIAN SKALA (ps7, rs7) ======
                                                            PreparedStatement ps7 = koneksi.prepareStatement(
                                                                    "SELECT " + scaleName + ".pengkajian_skala" + skala + " "
                                                                    + "FROM " + scaleName + " "
                                                                    + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                                                    + "WHERE " + scaleName + ".kode_pemeriksaan = ? AND " + tableName + ".no_rawat = ? "
                                                                    + "ORDER BY " + tableName + ".kode_skala" + skala);
                                                            try {
                                                                ps7.setString(1, rs6.getString("kode_pemeriksaan"));
                                                                ps7.setString(2, lblNoRawat.getText());
                                                                ResultSet rs7 = ps7.executeQuery();
                                                                try {
                                                                    while (rs7.next()) {
                                                                        datatriase = rs7.getString("pengkajian_skala" + skala) + ", " + datatriase;
                                                                    }
                                                                } finally {
                                                                    if (rs7 != null) {
                                                                        try {
                                                                            rs7.close();
                                                                        } catch (SQLException e) {
                                                                        }
                                                                    }
                                                                    if (ps7 != null) {
                                                                        try {
                                                                            ps7.close();
                                                                        } catch (SQLException e) {
                                                                        }
                                                                    }
                                                                }
                                                            } catch (Exception e) {
                                                                System.out.println("Notif ps7 Skala " + skala + " : " + e);
                                                            }

                                                            if (datatriase.endsWith(", ")) {
                                                                datatriase = datatriase.substring(0, datatriase.length() - 2);
                                                            }
                                                            Sequel.menyimpan2("temporary", "'" + i + "','" + rs6.getString("nama_pemeriksaan") + "','" + datatriase + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + akses.getalamatip() + "'", "Transaksi");
                                                        }
                                                    } finally {
                                                        if (rs6 != null) {
                                                            try {
                                                                rs6.close();
                                                            } catch (SQLException e) {
                                                            }
                                                        }
                                                        if (ps6 != null) {
                                                            try {
                                                                ps6.close();
                                                            } catch (SQLException e) {
                                                            }
                                                        }
                                                    }
                                                } catch (Exception e) {
                                                    System.out.println("Notif ps6 Skala " + skala + " : " + e);
                                                }

                                                try {
                                                    JasperPrint triase = JasperFillManager.fillReport("./report/rptLembarTriaseSkala" + skala + ".jasper", param, connect);
                                                    jasperPrintList.add(triase);
                                                } catch (JRException ex) {
                                                    Logger.getLogger(DlgGabungBerkasKlaimRanap.class.getName()).log(Level.SEVERE, null, ex);
                                                }
                                                // Exit loop after generating report for skala 3 only
                                                if (skala == 3) {
                                                    break;
                                                }
                                            }
                                        } else {
                                            JOptionPane.showMessageDialog(null, "Data Triase Tidak Ditemukan..!!");
                                        }
                                    } finally {
                                        if (rs != null) {
                                            try {
                                                rs.close();
                                            } catch (SQLException e) {
                                            }
                                        }
                                        if (ps1 != null) {
                                            try {
                                                ps1.close();
                                            } catch (SQLException e) {
                                            }
                                        }
                                    }
                                }
                            } finally {
                                if (rs != null) {
                                    try {
                                        rs.close();
                                    } catch (SQLException e) {
                                    }
                                }
                                if (ps != null) {
                                    try {
                                        ps.close();
                                    } catch (SQLException e) {
                                    }
                                }
                            }
                        } catch (Exception ex) {
                            System.out.println("Notifikasi Triase : " + ex);
                        }
                    }
// ================== END TRIASE IGD ==================
                    // ================== AWAL MEDIS IGD ==================
                    if (Sequel.cariInteger("select count(*) from penilaian_medis_igd where no_rawat=?", lblNoRawat.getText()) > 0) {
                        String kodedokterregis = Sequel.cariIsi("SELECT reg_periksa.kd_dokter FROM reg_periksa WHERE reg_periksa.no_rawat = ?", lblNoRawat.getText());
                        String namadokterregis = Sequel.cariIsi("SELECT dokter.nm_dokter FROM dokter WHERE dokter.kd_dokter = ?", kodedokterregis);

                        try {
                            param.put("lokalis", getClass().getResource("/picture/semua.png").openStream());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        String nik = tbRalan.getValueAt(tbRalan.getSelectedRow(), 5).toString();
                        String finger = Sequel.cariIsi("SELECT sha1(sidikjari.sidikjari) FROM sidikjari INNER JOIN pegawai ON pegawai.id = sidikjari.id WHERE pegawai.nik = ?", nik);
                        String namaPegawai = tbRalan.getValueAt(tbRalan.getSelectedRow(), 6).toString();
                        String tanggalTriase = tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString();

                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs()
                                + "\nDitandatangani secara elektronik oleh " + namaPegawai
                                + "\nID " + (finger.isEmpty() ? nik : finger)
                                + "\n" + Valid.SetTgl3(tanggalTriase));

                        try {
                            JasperPrint awalmedis = JasperFillManager.fillReport("./report/rptCetakPenilaianAwalMedisIGD.jasper", param, connect);
                            jasperPrintList.add(awalmedis);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    // End Awal Medis IGD      

                    // ================== SKE ==================
                    if (Sequel.cariInteger("select count(*) from reg_periksa where no_rawat=? and kd_poli='IGDK'", lblNoRawat.getText()) > 0) {
                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("emailrs", akses.getemailrs());
                        param.put("norawat", lblNoRawat.getText());
                        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 1).toString() + "\nID " + (finger.equals("") ? tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString() : finger) + "\n" + Valid.SetTgl3(tbRalan.getValueAt(tbRalan.getSelectedRow(), 12).toString()));
                        try {
                            JasperPrint ske = JasperFillManager.fillReport("./report/rptSuratSehat2.jasper", param, connect);
                            jasperPrintList.add(ske);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    //End SKE             

                    // ================== SBPK ==================
                    if (Sequel.cariInteger("select count(*) from reg_periksa where no_rawat=? and kd_poli='IGDK'", lblNoRawat.getText()) > 0) {
                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("emailrs", akses.getemailrs());
                        param.put("norawat", lblNoRawat.getText());
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 1).toString() + "\nID " + (finger.equals("") ? tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString() : finger) + "\n" + Valid.SetTgl3(tbRalan.getValueAt(tbRalan.getSelectedRow(), 12).toString()));
                        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                        try {
                            JasperPrint sbpk = JasperFillManager.fillReport("./report/rptSBPK3.jasper", param, connect);
                            jasperPrintList.add(sbpk);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    // End SBPK 

                    // ================== LAPORAN OPERASI ==================
                    if (Sequel.cariInteger("select count(*) from laporan_operasi where no_rawat=?", lblNoRawat.getText()) > 0) {
                        String tgloperasi = Sequel.cariIsi("select tgl_operasi from operasi where no_rawat='" + lblNoRawat.getText() + "'");
                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("emailrs", akses.getemailrs());
                        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                        param.put("norawat", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0));
                        param.put("tanggaloperasi", tgloperasi);
                        kodeoperator = Sequel.cariIsi("select operasi.operator1 from operasi where operasi.no_rawat='" + lblNoRawat.getText() + "' and tgl_operasi='" + tgloperasi + "'");
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kodeoperator);
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + nmdokter + "\nID " + (finger.equals("") ? kodeoperator : finger) + "\n" + Valid.SetTgl3(tgloperasi));

                        try (PreparedStatement psOp = koneksi.prepareStatement(
                                "select no_rawat, tgl_perawatan, jam_rawat, suhu_tubuh, tensi, nadi, respirasi, tinggi, berat, gcs, keluhan, pemeriksaan, alergi, "
                                + "rtl, penilaian from pemeriksaan_ralan where no_rawat='" + lblNoRawat.getText() + "' "
                                + "order by tgl_perawatan, jam_rawat desc limit 1")) {
                            try (ResultSet rsOp = psOp.executeQuery()) {
                                if (rsOp.next()) {
                                    param.put("tgl_perawatan", rsOp.getDate("tgl_perawatan"));
                                    param.put("jam_rawat", rsOp.getString("jam_rawat"));
                                    param.put("alergi", rsOp.getString("alergi"));
                                    param.put("keluhan", rsOp.getString("keluhan"));
                                    param.put("pemeriksaan", rsOp.getString("pemeriksaan"));
                                    param.put("penilaian", rsOp.getString("penilaian"));
                                    param.put("rtl", rsOp.getString("rtl"));
                                    param.put("ruang", Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on reg_periksa.kd_poli=poliklinik.kd_poli where reg_periksa.no_rawat=?", rsOp.getString("no_rawat")));
                                    param.put("suhu_tubuh", rsOp.getString("suhu_tubuh"));
                                    param.put("tensi", rsOp.getString("tensi"));
                                    param.put("tinggi", rsOp.getString("tinggi"));
                                    param.put("berat", rsOp.getString("berat"));
                                    param.put("nadi", rsOp.getString("nadi"));
                                    param.put("respirasi", rsOp.getString("respirasi"));
                                    param.put("gcs", rsOp.getString("gcs"));
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Notif Operasi : " + e);
                        }
                        try {
                            JasperPrint operasi = JasperFillManager.fillReport("./report/rptLaporanOperasi.jasper", param, connect);
                            jasperPrintList.add(operasi);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    //end of laporan operasi

                    // ================== RESEP ==================
                    if (Sequel.cariInteger("select count(*) from resep_obat where no_rawat=?", lblNoRawat.getText()) > 0) {
                        Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");
                        try {
                            int iResep = 0;
                            try (PreparedStatement ps = koneksi.prepareStatement(
                                    "select databarang.nama_brng,aturan_pakai.aturan,detail_pemberian_obat.jml,kodesatuan.satuan "
                                    + "from resep_obat inner join reg_periksa inner join "
                                    + "aturan_pakai inner join databarang inner join detail_pemberian_obat "
                                    + "inner join kodesatuan on resep_obat.no_rawat=reg_periksa.no_rawat  "
                                    + "and databarang.kode_brng=aturan_pakai.kode_brng and "
                                    + "detail_pemberian_obat.kode_brng=databarang.kode_brng "
                                    + "and resep_obat.no_rawat=aturan_pakai.no_rawat and "
                                    + "resep_obat.tgl_perawatan=aturan_pakai.tgl_perawatan and "
                                    + "resep_obat.jam=aturan_pakai.jam and resep_obat.no_rawat=detail_pemberian_obat.no_rawat "
                                    + "and resep_obat.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "
                                    + "resep_obat.jam=detail_pemberian_obat.jam and kodesatuan.kode_sat=databarang.kode_sat "
                                    + "where resep_obat.no_rawat=? and aturan_pakai.aturan<>''")) {
                                ps.setString(1, lblNoRawat.getText());
                                try (ResultSet rs = ps.executeQuery()) {
                                    while (rs.next()) {
                                        Sequel.menyimpan("temporary_resep", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                                                38, new String[]{
                                                    "" + iResep, rs.getString("nama_brng"), rs.getString("aturan"), rs.getString("jml"), rs.getString("satuan"),
                                                    "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", akses.getalamatip()
                                                });
                                        iResep++;
                                    }
                                }
                            }

                            try (PreparedStatement psracikan = koneksi.prepareStatement(
                                    "select obat_racikan.no_racik,obat_racikan.nama_racik,obat_racikan.tgl_perawatan,obat_racikan.jam,"
                                    + "obat_racikan.no_rawat,obat_racikan.aturan_pakai,obat_racikan.jml_dr,metode_racik.nm_racik "
                                    + "from resep_obat inner join reg_periksa inner join "
                                    + "obat_racikan inner join metode_racik on resep_obat.no_rawat=reg_periksa.no_rawat "
                                    + "and obat_racikan.kd_racik=metode_racik.kd_racik "
                                    + "and resep_obat.no_rawat=obat_racikan.no_rawat and "
                                    + "resep_obat.tgl_perawatan=obat_racikan.tgl_perawatan and "
                                    + "resep_obat.jam=obat_racikan.jam "
                                    + "where resep_obat.no_rawat=?")) {
                                psracikan.setString(1, lblNoRawat.getText());
                                try (ResultSet rsracikan = psracikan.executeQuery()) {
                                    while (rsracikan.next()) {
                                        String rincianobat = "";
                                        try (PreparedStatement ps2 = koneksi.prepareStatement(
                                                "select databarang.nama_brng,detail_pemberian_obat.jml from "
                                                + "detail_pemberian_obat inner join databarang inner join detail_obat_racikan "
                                                + "on detail_pemberian_obat.kode_brng=databarang.kode_brng and "
                                                + "detail_pemberian_obat.kode_brng=detail_obat_racikan.kode_brng and "
                                                + "detail_pemberian_obat.tgl_perawatan=detail_obat_racikan.tgl_perawatan and "
                                                + "detail_pemberian_obat.jam=detail_obat_racikan.jam and "
                                                + "detail_pemberian_obat.no_rawat=detail_obat_racikan.no_rawat "
                                                + "where detail_pemberian_obat.tgl_perawatan=? and detail_pemberian_obat.jam=? and "
                                                + "detail_pemberian_obat.no_rawat=? and detail_obat_racikan.no_racik=? order by databarang.kode_brng")) {
                                            ps2.setString(1, rsracikan.getString("tgl_perawatan"));
                                            ps2.setString(2, rsracikan.getString("jam"));
                                            ps2.setString(3, rsracikan.getString("no_rawat"));
                                            ps2.setString(4, rsracikan.getString("no_racik"));
                                            try (ResultSet rs2 = ps2.executeQuery()) {
                                                while (rs2.next()) {
                                                    rincianobat = rs2.getString("nama_brng") + " " + rs2.getString("jml") + "," + rincianobat;
                                                }
                                            }
                                        }
                                        if (!rincianobat.equals("")) {
                                            rincianobat = rincianobat.substring(0, rincianobat.length() - 1);
                                        }
                                        Sequel.menyimpan("temporary_resep", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                                                38, new String[]{
                                                    "" + iResep, rsracikan.getString("nama_racik") + " (" + rincianobat + ")", rsracikan.getString("aturan_pakai"),
                                                    rsracikan.getString("jml_dr"), rsracikan.getString("nm_racik"),
                                                    "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", akses.getalamatip()
                                                });
                                        iResep++;
                                    }
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Notif Gabung Resep : " + e);
                        }

                        String KdDokter = tbRalan.getValueAt(tbRalan.getSelectedRow(), 1).toString();
                        String NmDokter = tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString();
                        String NoResep = Sequel.cariIsi("SELECT no_resep FROM resep_obat WHERE no_rawat=? ORDER BY tgl_perawatan DESC, jam DESC", lblNoRawat.getText());

                        param.put("namars", akses.getnamars());
                        param.put("alamatrs", akses.getalamatrs());
                        param.put("kotars", akses.getkabupatenrs());
                        param.put("propinsirs", akses.getpropinsirs());
                        param.put("emailrs", akses.getemailrs());
                        param.put("kontakrs", akses.getkontakrs());
                        param.put("penanggung", Sequel.cariIsi("select penjab.png_jawab from penjab where penjab.kd_pj=?",
                                Sequel.cariIsi("select reg_periksa.kd_pj from reg_periksa where reg_periksa.no_rawat=?", lblNoRawat.getText())));
                        param.put("norawat", lblNoRawat.getText());
                        param.put("pasien", lblNamaPasien.getText());
                        param.put("norm", lblNoRM.getText());
                        param.put("peresep", NmDokter);
                        param.put("noresep", NoResep);
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", KdDokter);
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + NmDokter + "\nID " + (finger.equals("") ? KdDokter : finger) + "\n" + tanggal);
                        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                        try {
                            JasperPrint resep = JasperFillManager.fillReport(
                                    "./report/rptLembarObat2.jasper", param, connect);
                            jasperPrintList.add(resep);
                        } catch (JRException ex) {
                            Logger.getLogger(DlgGabungBerkasKlaimRalan.class.getName())
                                    .log(Level.SEVERE, null, ex);
                        }
                        Sequel.queryu("TRUNCATE TABLE temporary_resep");
                    }
                    // ================= END RESEP =================

                    // ================== EKSPOR & GABUNG PDF ==================
                    if (Sequel.cariInteger("select count(*) from resume_pasien where no_rawat=?", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger(
                                    "SELECT COUNT(*) FROM bridging_sep sep "
                                    + "INNER JOIN bridging_surat_kontrol_bpjs sk ON sk.no_sep = sep.no_sep "
                                    + "INNER JOIN pasien p ON p.no_rkm_medis = sep.nomr "
                                    + "WHERE p.no_rkm_medis=? AND DATE(sk.tgl_rencana)=?", noRM, tglSEP) > 0
                            || Sequel.cariInteger("select count(*) from bridging_sep where no_rawat=?", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from bridging_sep_internal where no_rawat=?", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from periksa_lab where no_rawat=? and status='Ralan'", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from periksa_radiologi where no_rawat=? and status='Ralan'", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from resep_obat where no_rawat=?", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from data_triase_igd where no_rawat=?", lblNoRawat.getText()) > 0
                            || Sequel.cariInteger("select count(*) from penilaian_medis_igd where no_rawat=?", lblNoRawat.getText()) > 0) {

                        if (!jasperPrintList.isEmpty()) {
                            JRPdfExporter exporter = new JRPdfExporter();
                            exporter.setExporterInput(SimpleExporterInput.getInstance(jasperPrintList));
                            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput("resume-" + sep + ".pdf"));
                            SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
                            configuration.setCreatingBatchModeBookmarks(true);
                            exporter.setConfiguration(configuration);
                            exporter.exportReport();
                        }
                    }

                    if (Sequel.cariInteger("select count(*) from berkas_digital_perawatan where no_rawat=?", lblNoRawat.getText()) > 0) {
                        GabungBerkas();
                    }
                    Base64ToPDFInvoice(tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString());
                    getGrouper();
                    combinepdf();

                } catch (Exception e) {
                    errorMsg = e.getMessage();
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                // 🔹 Kembalikan cursor di EDT
                setCursor(Cursor.getDefaultCursor());
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(DlgGabungBerkasKlaimRalan.this,
                            "Gagal menggabung berkas:\n" + errorMsg,
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(DlgGabungBerkasKlaimRalan.this,
                            "Gabung Berkas Sukses",
                            "Informasi",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };

        // 🔹 Jalankan worker di background thread
        worker.execute();
    }//GEN-LAST:event_btnGabungActionPerformed

    private void btnGabungKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGabungKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnGabungKeyPressed

    private void btnResumeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResumeActionPerformed
        dataResume();
    }//GEN-LAST:event_btnResumeActionPerformed

    private void btnResumeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnResumeKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnResumeKeyPressed

    private void btnSEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSEPActionPerformed
        dataSEP();
    }//GEN-LAST:event_btnSEPActionPerformed

    private void btnSEPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnSEPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSEPKeyPressed

    private void btnLabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabActionPerformed
        hasilLab();
    }//GEN-LAST:event_btnLabActionPerformed

    private void btnLabKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnLabKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLabKeyPressed

    private void btnBillingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBillingActionPerformed
        tampilInvoice();
    }//GEN-LAST:event_btnBillingActionPerformed

    private void btnBillingKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnBillingKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBillingKeyPressed

    private void BtnSimpanDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanDiagnosaActionPerformed
        if (!lblNoRawat.getText().equals("")) {
            panelDiagnosa1.setRM(lblNoRawat.getText(), lblNoRM.getText(), Valid.SetTgl(DTPCari1.getSelectedItem() + ""),
                    Valid.SetTgl(DTPCari2.getSelectedItem() + ""), "Ralan", TCari.getText().trim());
            panelDiagnosa1.simpan();
            tampilINACBG();
        }
    }//GEN-LAST:event_BtnSimpanDiagnosaActionPerformed

    private void BtnHapusDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusDiagnosaActionPerformed
        if (!lblNoRawat.getText().equals("")) {
            panelDiagnosa1.setRM(lblNoRawat.getText(), lblNoRM.getText(), Valid.SetTgl(DTPCari1.getSelectedItem() + ""),
                    Valid.SetTgl(DTPCari2.getSelectedItem() + ""), "Ralan", TCari.getText().trim());
            panelDiagnosa1.hapus();
            tampilINACBG();
        }
    }//GEN-LAST:event_BtnHapusDiagnosaActionPerformed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void btnRadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRadActionPerformed
        hasilRadiologi();
    }//GEN-LAST:event_btnRadActionPerformed

    private void btnRadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnRadKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRadKeyPressed

    private void btnTriaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTriaseActionPerformed
        btnTriase();
    }//GEN-LAST:event_btnTriaseActionPerformed

    private void btnTriaseKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnTriaseKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTriaseKeyPressed

    private void btnAwalMedisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAwalMedisActionPerformed
        btnAwalMedis();
    }//GEN-LAST:event_btnAwalMedisActionPerformed

    private void btnAwalMedisKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnAwalMedisKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAwalMedisKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgGabungBerkasKlaimRalan dialog = new DlgGabungBerkasKlaimRalan(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnHapusDiagnosa;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpanDiagnosa;
    private widget.CekBox ChkInput;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.PanelBiasa FormMenu1;
    private widget.TextArea HasilPeriksa;
    private widget.Label LCount;
    private widget.TextBox Nota;
    private widget.PanelBiasa PanelBerkas;
    private widget.PanelBiasa PanelINACBG;
    private widget.PanelBiasa PanelPasien;
    private widget.TextBox Petugas;
    private widget.ScrollPane Scroll1;
    private widget.TextBox TCari;
    private widget.Button btnAwalMedis;
    private widget.Button btnBilling;
    private widget.Button btnGabung;
    private widget.Button btnLab;
    private widget.Button btnRad;
    private widget.Button btnResume;
    private widget.Button btnSEP;
    private widget.Button btnTriase;
    private javax.swing.ButtonGroup buttonGroup1;
    private widget.InternalFrame internalFrame1;
    private javax.swing.JLabel jLabel1;
    private widget.Label jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private widget.Label jLabel13;
    private javax.swing.JLabel jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private javax.swing.JLabel jLabel2;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private javax.swing.JLabel jLabel25;
    private widget.Label jLabel26;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel5;
    private widget.Label jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblCoderNIK;
    private javax.swing.JLabel lblDiagnosa1;
    private javax.swing.JLabel lblDiagnosa10;
    private javax.swing.JLabel lblDiagnosa2;
    private javax.swing.JLabel lblDiagnosa3;
    private javax.swing.JLabel lblDiagnosa4;
    private javax.swing.JLabel lblDiagnosa5;
    private javax.swing.JLabel lblDiagnosa6;
    private javax.swing.JLabel lblDiagnosa7;
    private javax.swing.JLabel lblDiagnosa8;
    private javax.swing.JLabel lblDiagnosa9;
    private widget.Label lblNamaPasien;
    private widget.Label lblNoRM;
    private widget.Label lblNoRawat;
    private javax.swing.JLabel lblProsedur1;
    private javax.swing.JLabel lblProsedur2;
    private javax.swing.JLabel lblProsedur3;
    private javax.swing.JLabel lblProsedur4;
    private javax.swing.JLabel lblProsedur5;
    private javax.swing.JLabel lblProsedur6;
    private javax.swing.JLabel lblProsedur7;
    private javax.swing.JLabel lblProsedur8;
    private laporan.PanelDiagnosa panelDiagnosa1;
    private widget.panelisi panelGlass6;
    private widget.panelisi panelInacbg;
    private widget.panelisi panelInvoices;
    private widget.Table tbRalan;
    // End of variables declaration//GEN-END:variables

    private void tampilkasir() {
        Valid.tabelKosong(tabModekasir);
        try {
            semua = TCari.getText().trim().equals("");
            pskasir = koneksi.prepareStatement("select reg_periksa.no_rawat,concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) as tgl_registrasi,reg_periksa.jam_reg,reg_periksa.kd_dokter,reg_periksa.no_rkm_medis,reg_periksa.kd_poli,reg_periksa.kd_pj,"
                    + "concat(reg_periksa.umurdaftar,' ',reg_periksa.sttsumur)as umur,pasien.nm_pasien,poliklinik.nm_poli,bridging_sep.no_sep as sep,bridging_sep_internal.no_sep as sep_internal,penjab.png_jawab,dokter.nm_dokter, "
                    + "if((select count(*) from resume_pasien where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as resume,"
                    + "if((select count(*) from periksa_lab where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as hasillab,"
                    + "if((select count(*) from periksa_radiologi where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as hasilrad, "
                    + "if((select count(*) from data_triase_igd where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as triase_igd, "
                    + "if((select count(*) from penilaian_medis_igd where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as medis_igd, "
                    + "if((select count(*) from inacbg_klaim_baru2 where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as status_grouper "
                    + "from reg_periksa inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                    + "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli "
                    + "left join bridging_sep on bridging_sep.no_rawat=reg_periksa.no_rawat and bridging_sep.jnspelayanan='2' "
                    + "left join bridging_sep_internal on bridging_sep_internal.no_rawat=reg_periksa.no_rawat "
                    + "inner join penjab on reg_periksa.kd_pj=penjab.kd_pj "
                    + "where reg_periksa.tgl_registrasi between ? and ? and reg_periksa.status_lanjut='Ralan' and reg_periksa.kd_pj='BPJ' and reg_periksa.stts<>'Batal'"
                    + (semua ? "" : "and (reg_periksa.kd_pj like ? or poliklinik.nm_poli like ? or dokter.nm_dokter like ? or reg_periksa.no_rkm_medis like ? or pasien.nm_pasien like ? or bridging_sep.no_sep like ?) "));
            try {
                pskasir.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                pskasir.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                if (!semua) {
                    pskasir.setString(3, "%" + TCari.getText().trim() + "%");
                    pskasir.setString(4, "%" + TCari.getText().trim() + "%");
                    pskasir.setString(5, "%" + TCari.getText().trim() + "%");
                    pskasir.setString(6, "%" + TCari.getText().trim() + "%");
                    pskasir.setString(7, "%" + TCari.getText().trim() + "%");
                    pskasir.setString(8, "%" + TCari.getText().trim() + "%");
                }

                rskasir = pskasir.executeQuery();
                while (rskasir.next()) {
                    String sep = "";
                    if (rskasir.getString("sep") == null) {
                        sep = rskasir.getString("sep_internal");
                    } else {
                        sep = rskasir.getString("sep");
                    }
                    tabModekasir.addRow(new String[]{
                        rskasir.getString("no_rawat"), rskasir.getString("kd_dokter"), rskasir.getString("nm_dokter"), rskasir.getString("no_rkm_medis"),
                        rskasir.getString("nm_pasien") + " (" + rskasir.getString("umur") + ")", rskasir.getString("nm_poli"),
                        rskasir.getString("png_jawab"), rskasir.getString("tgl_registrasi"), sep, rskasir.getString("resume"),
                        rskasir.getString("hasillab"), rskasir.getString("hasilrad"), rskasir.getString("triase_igd"), rskasir.getString("medis_igd"),
                        Sequel.cariIsi("select nota_jalan.no_nota from nota_jalan where nota_jalan.no_rawat=?",
                        rskasir.getString("no_rawat")), rskasir.getString("status_grouper")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            } finally {
                if (rskasir != null) {
                    rskasir.close();
                }
                if (pskasir != null) {
                    pskasir.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        LCount.setText("" + tabModekasir.getRowCount());
    }

    public JButton getButton() {
        return BtnKeluar;
    }

    public void setCariKosong() {
        TCari.setText("");
        tampilkasir();

    }

    private void getData() {
        if (tbRalan.getSelectedRow() != -1) {
            Nota.setText(tbRalan.getValueAt(tbRalan.getSelectedRow(), 14).toString());
            lblNoRawat.setText(tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
            lblNoRM.setText(tbRalan.getValueAt(tbRalan.getSelectedRow(), 3).toString());
            lblNamaPasien.setText(tbRalan.getValueAt(tbRalan.getSelectedRow(), 4).toString());

            if (Sequel.cariInteger("select count(*) from resume_pasien where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnResume.setText("Ada");
                btnResume.setEnabled(true);
            } else {
                btnResume.setText("Tidak Ada");
                btnResume.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from bridging_sep where no_rawat=? and jnspelayanan='2'", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnSEP.setText("Ada");
                btnSEP.setEnabled(true);
            } else if (Sequel.cariInteger("select count(*) from bridging_sep_internal where no_rawat=? and jnspelayanan='2'", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnSEP.setText("Ada");
                btnSEP.setEnabled(true);
            } else {
                btnSEP.setText("Tidak Ada");
                btnSEP.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from periksa_lab where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnLab.setText("Ada");
                btnLab.setEnabled(true);
            } else {
                btnLab.setText("Tidak Ada");
                btnLab.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from periksa_radiologi where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnRad.setText("Ada");
                btnRad.setEnabled(true);
            } else {
                btnRad.setText("Tidak Ada");
                btnRad.setEnabled(false);
            }

            if (!Nota.getText().equals("")) {
                btnBilling.setText("Ada");
                btnBilling.setEnabled(true);
            } else {
                btnBilling.setText("Tidak Ada");
                btnBilling.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from data_triase_igd where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnTriase.setText("Ada");
                btnTriase.setEnabled(true);
            } else {
                btnTriase.setText("Tidak Ada");
                btnTriase.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from penilaian_medis_igd where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()) > 0) {
                btnAwalMedis.setText("Ada");
                btnAwalMedis.setEnabled(true);
            } else {
                btnAwalMedis.setText("Tidak Ada");
                btnAwalMedis.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from resume_pasien where no_rawat=?", lblNoRawat.getText()) > 0) {
                try {
                    ps = koneksi.prepareStatement(
                            "select diagnosa_utama,diagnosa_sekunder,diagnosa_sekunder2,diagnosa_sekunder3,diagnosa_sekunder4,"
                            + "prosedur_utama,prosedur_sekunder,prosedur_sekunder2,prosedur_sekunder3 from resume_pasien "
                            + "where no_rawat=?"
                    );
                    try {
                        ps.setString(1, lblNoRawat.getText());
                        rs = ps.executeQuery();
                        while (rs.next()) {
                            lblDiagnosa1.setText(rs.getString(1));
                            lblDiagnosa2.setText(rs.getString(2));
                            lblDiagnosa3.setText(rs.getString(3));
                            lblDiagnosa4.setText(rs.getString(4));
                            lblDiagnosa5.setText(rs.getString(5));
                            lblProsedur1.setText(rs.getString(6));
                            lblProsedur2.setText(rs.getString(7));
                            lblProsedur3.setText(rs.getString(8));
                            lblProsedur4.setText(rs.getString(9));
                        }
                    } catch (Exception e) {
                        System.out.println("Error :" + e);
                    } finally {
                        if (rs != null) {
                            rs.close();
                        }
                        if (ps != null) {
                            ps.close();
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error :" + e);
                }
            } else {
                lblDiagnosa1.setText("-");
                lblDiagnosa2.setText("-");
                lblDiagnosa3.setText("-");
                lblDiagnosa4.setText("-");
                lblDiagnosa5.setText("-");
                lblProsedur1.setText("-");
                lblProsedur2.setText("-");
                lblProsedur3.setText("-");
                lblProsedur4.setText("-");
            }

            tampilINACBG();
            tampilInvoice();
        }
    }

    private void dataResume() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
        param.put("norawat", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
        tanggal = "";
        if (Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()).equals("Ralan")) {
            param.put("ruang", Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on reg_periksa.kd_poli=poliklinik.kd_poli where reg_periksa.no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()));
            tanggal = Sequel.cariIsi("select DATE_FORMAT(tgl_registrasi, '%d-%m-%Y') from reg_periksa where no_rawat=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
            param.put("tanggalkeluar", tanggal);
        } else {
            param.put("ruang", Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1 ", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()));
            tanggal = Sequel.cariIsi("select DATE_FORMAT(tgl_keluar, '%d-%m-%Y') from kamar_inap where no_rawat=? order by tgl_keluar desc limit 1 ", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
            param.put("tanggalkeluar", tanggal);
        }
        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 1).toString());
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString() + "\nID " + (finger.equals("") ? tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString() : finger) + "\n" + tanggal);

        Valid.MyReport("rptLaporanResume.jasper", "report", "::[ Laporan Resume Pasien ]::", param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void dataSEP() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("prb", Sequel.cariIsi("select bpjs_prb.prb from bpjs_prb where bpjs_prb.no_sep=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString()));
        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
        param.put("parameter", tbRalan.getValueAt(tbRalan.getSelectedRow(), 8));

        Valid.MyReport("rptBridgingSEP2.jasper", "report", "::[ Cetak SEP ]::", param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void hasilRadiologi() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        pemeriksaan = "";
        try {
            psrad = koneksi.prepareStatement(
                    "select no_rawat,tgl_periksa,jam from periksa_radiologi where no_rawat=?");
            try {
                psrad.setString(1, tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
                rsrad = psrad.executeQuery();
                while (rsrad.next()) {
                    try {
                        ps2 = koneksi.prepareStatement(
                                "select jns_perawatan_radiologi.kd_jenis_prw,jns_perawatan_radiologi.nm_perawatan,periksa_radiologi.biaya,"
                                + "periksa_radiologi.kd_dokter,periksa_radiologi.nip,periksa_radiologi.proyeksi,periksa_radiologi.kV,periksa_radiologi.mAS,periksa_radiologi.FFD,"
                                + "periksa_radiologi.BSF,periksa_radiologi.inak,periksa_radiologi.jml_penyinaran,periksa_radiologi.dosis from periksa_radiologi inner join jns_perawatan_radiologi "
                                + "on periksa_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw where periksa_radiologi.no_rawat=? and periksa_radiologi.tgl_periksa=? "
                                + "and periksa_radiologi.jam=?");
                        try {
                            ps2.setString(1, rsrad.getString("no_rawat"));
                            ps2.setString(2, rsrad.getString("tgl_periksa"));
                            ps2.setString(3, rsrad.getString("jam"));
                            rs2 = ps2.executeQuery();
                            while (rs2.next()) {
                                pemeriksaan = rs2.getString("nm_perawatan") + ", " + pemeriksaan;
                                kdpenjab = rs2.getString("kd_dokter");
                                kdpetugas = rs2.getString("nip");
                            }
                        } catch (Exception e) {
                            System.out.println("simrskhanza.DlgGabungBerkasKlaim.BtnRad() ps2 : " + e);
                        } finally {
                            if (rs2 != null) {
                                rs2.close();
                            }
                            if (ps2 != null) {
                                ps2.close();
                            }
                        }

                    } catch (Exception e) {
                        System.out.println("Notifikasi Pemeriksaan : " + e);
                    }
                    kamar = Sequel.cariIsi("select ifnull(kd_kamar,'') from kamar_inap where no_rawat='" + tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString() + "' order by tgl_masuk desc limit 1");
                    if (!kamar.equals("")) {
                        namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal "
                                + " where kamar.kd_kamar='" + kamar + "' ");
                        kamar = "Kamar";
                    } else if (kamar.equals("")) {
                        kamar = "Poli";
                        namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli "
                                + "where reg_periksa.no_rawat='" + tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString() + "'");
                    }

                    try {
                        ps5 = koneksi.prepareStatement("select hasil_radiologi.hasil from hasil_radiologi where hasil_radiologi.no_rawat=? and hasil_radiologi.tgl_periksa=? and hasil_radiologi.jam=?");
                        try {
                            ps5.setString(1, rsrad.getString("no_rawat"));
                            ps5.setString(2, rsrad.getString("tgl_periksa"));
                            ps5.setString(3, rsrad.getString("jam"));
                            rs5 = ps5.executeQuery();
                            if (rs5.next()) {
                                HasilPeriksa.setText(rs5.getString("hasil"));
                            } else {
                                HasilPeriksa.setText("");
                            }
                        } catch (Exception e) {
                            System.out.println("Notif ps5 : " + e);
                        } finally {
                            if (rs5 != null) {
                                rs5.close();
                            }
                            if (ps5 != null) {
                                ps5.close();
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Notif : " + e);
                    }

                    Sequel.cariIsi("select petugas.nama from periksa_radiologi inner join petugas on petugas.nip=periksa_radiologi.nip where periksa_radiologi.no_rawat=? ", Petugas, rsrad.getString("no_rawat"));
                    Map<String, Object> param = new HashMap<>();
                    param.put("noperiksa", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
                    param.put("norm", lblNoRM.getText());
                    param.put("namapasien", Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("jkel", Sequel.cariIsi("select pasien.jk from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("umur", Sequel.cariIsi("select pasien.umur from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("lahir", Sequel.cariIsi("select DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("pengirim", tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString());
                    param.put("tanggal", rsrad.getString("tgl_periksa"));
                    param.put("penjab", Sequel.cariIsi("select dokter.nm_dokter from periksa_radiologi inner join dokter on dokter.kd_dokter=periksa_radiologi.kd_dokter where periksa_radiologi.no_rawat=? ", tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString()));
                    param.put("petugas", Petugas.getText());
                    param.put("alamat", Sequel.cariIsi("select pasien.alamat from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("kamar", kamar);
                    param.put("namakamar", namakamar);
                    param.put("pemeriksaan", pemeriksaan);
                    param.put("jam", rsrad.getString("jam"));
                    param.put("namars", akses.getnamars());
                    param.put("alamatrs", akses.getalamatrs());
                    param.put("kotars", akses.getkabupatenrs());
                    param.put("propinsirs", akses.getpropinsirs());
                    param.put("kontakrs", akses.getkontakrs());
                    param.put("emailrs", akses.getemailrs());
                    param.put("hasil", HasilPeriksa.getText());
                    param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                    finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpenjab);
                    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 2).toString() + "\nID " + (finger.equals("") ? kdpenjab : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));
                    finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpetugas);
                    param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + Petugas.getText() + "\nID " + (finger.equals("") ? kdpetugas : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));
                    Valid.MyReport("rptPeriksaRadiologi.jasper", "report", "::[ Pemeriksaan Radiologi ]::", param);
                }
            } catch (Exception e) {

            }
        } catch (Exception e) {

        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void hasilLab() {
        try {
            pslab = koneksi.prepareStatement(
                    "select no_rawat,tgl_periksa,jam from periksa_lab where no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)");
            try {
                pslab.setString(1, tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString());
                rslab = pslab.executeQuery();
                while (rslab.next()) {
                    try {
                        ps4 = koneksi.prepareStatement(
                                "select periksa_lab.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.umur,petugas.nama,DATE_FORMAT(periksa_lab.tgl_periksa,'%d-%m-%Y') as tgl_periksa,periksa_lab.jam,periksa_lab.nip,"
                                + "periksa_lab.dokter_perujuk,periksa_lab.kd_dokter,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat,dokter.nm_dokter,DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') as lahir "
                                + "from periksa_lab inner join reg_periksa inner join pasien inner join petugas  inner join dokter inner join kelurahan inner join kecamatan inner join kabupaten "
                                + "on periksa_lab.no_rawat=reg_periksa.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and periksa_lab.nip=petugas.nip and periksa_lab.kd_dokter=dokter.kd_dokter "
                                + "and pasien.kd_kel=kelurahan.kd_kel and pasien.kd_kec=kecamatan.kd_kec and pasien.kd_kab=kabupaten.kd_kab where periksa_lab.kategori='PK' and "
                                + "periksa_lab.tgl_periksa=? and periksa_lab.jam=? and periksa_lab.no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)");
                        try {
                            ps4.setString(1, rslab.getString("tgl_periksa"));
                            ps4.setString(2, rslab.getString("jam"));
                            ps4.setString(3, rslab.getString("no_rawat"));
                            rs = ps4.executeQuery();
                            while (rs.next()) {
                                kamar = Sequel.cariIsi("select ifnull(kamar_inap.kd_kamar,'') from kamar_inap where kamar_inap.no_rawat='" + rs.getString("no_rawat") + "' order by kamar_inap.tgl_masuk desc limit 1");
                                if (!kamar.equals("")) {
                                    namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal "
                                            + " where kamar.kd_kamar='" + kamar + "' ");
                                    kamar = "Kamar";
                                } else if (kamar.equals("")) {
                                    kamar = "Poli";
                                    namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli "
                                            + "where reg_periksa.no_rawat='" + rs.getString("no_rawat") + "'");
                                }
                                Map<String, Object> param = new HashMap<>();
                                param.put("noperiksa", rs.getString("no_rawat"));
                                param.put("norm", rs.getString("no_rkm_medis"));
                                param.put("namapasien", rs.getString("nm_pasien"));
                                param.put("jkel", rs.getString("jk"));
                                param.put("umur", rs.getString("umur"));
                                param.put("pengirim", Sequel.cariIsi("select dokter.nm_dokter from dokter where dokter.kd_dokter=?", rs.getString("dokter_perujuk")));
                                param.put("tanggal", rs.getString("tgl_periksa"));
                                param.put("penjab", rs.getString("nm_dokter"));
                                param.put("petugas", rs.getString("nama"));
                                param.put("jam", rs.getString("jam"));
                                param.put("alamat", rs.getString("alamat"));
                                param.put("kamar", kamar);
                                param.put("namakamar", namakamar);
                                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("kd_dokter"));
                                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nm_dokter") + "\nID " + (finger.equals("") ? rs.getString("kd_dokter") : finger) + "\n" + rs.getString("tgl_periksa"));
                                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nip"));
                                param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nip") : finger) + "\n" + rs.getString("tgl_periksa"));
                                Sequel.queryu("delete from temporary_lab");

                                ps2 = koneksi.prepareStatement(
                                        "select jns_perawatan_lab.kd_jenis_prw,jns_perawatan_lab.nm_perawatan,periksa_lab.biaya from periksa_lab inner join jns_perawatan_lab "
                                        + "on periksa_lab.kd_jenis_prw=jns_perawatan_lab.kd_jenis_prw where periksa_lab.kategori='PK' and periksa_lab.no_rawat=? and periksa_lab.tgl_periksa=? "
                                        + "and periksa_lab.jam=?");
                                try {
                                    ps2.setString(1, rs.getString("no_rawat"));
                                    ps2.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
                                    ps2.setString(3, rs.getString("jam"));
                                    rs2 = ps2.executeQuery();
                                    while (rs2.next()) {
                                        Sequel.menyimpan("temporary_lab", "'0','" + rs2.getString("nm_perawatan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");
                                        ps3 = koneksi.prepareStatement(
                                                "select template_laboratorium.Pemeriksaan, detail_periksa_lab.nilai,template_laboratorium.satuan,detail_periksa_lab.nilai_rujukan,detail_periksa_lab.biaya_item,"
                                                + "detail_periksa_lab.keterangan,detail_periksa_lab.kd_jenis_prw from detail_periksa_lab inner join template_laboratorium on detail_periksa_lab.id_template=template_laboratorium.id_template "
                                                + "where detail_periksa_lab.no_rawat=? and detail_periksa_lab.kd_jenis_prw=? and detail_periksa_lab.tgl_periksa=? and detail_periksa_lab.jam=? order by template_laboratorium.urut");
                                        try {
                                            ps3.setString(1, rs.getString("no_rawat"));
                                            ps3.setString(2, rs2.getString("kd_jenis_prw"));
                                            ps3.setString(3, Valid.SetTgl(rs.getString("tgl_periksa")));
                                            ps3.setString(4, rs.getString("jam"));
                                            rs3 = ps3.executeQuery();
                                            while (rs3.next()) {
                                                Sequel.menyimpan("temporary_lab", "'0','  " + rs3.getString("Pemeriksaan") + "','" + rs3.getString("nilai").replaceAll("'", "`") + "','" + rs3.getString("satuan")
                                                        + "','" + rs3.getString("nilai_rujukan") + "','" + rs3.getString("keterangan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");
                                            }
                                        } catch (Exception e) {
                                            System.out.println("Notif ps3 : " + e);
                                        } finally {
                                            if (rs3 != null) {
                                                rs3.close();
                                            }
                                            if (ps3 != null) {
                                                ps3.close();
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    System.out.println("Notif ps2 : " + e);
                                } finally {
                                    if (rs2 != null) {
                                        rs2.close();
                                    }
                                    if (ps2 != null) {
                                        ps2.close();
                                    }
                                }

                                param.put("namars", akses.getnamars());
                                param.put("alamatrs", akses.getalamatrs());
                                param.put("kotars", akses.getkabupatenrs());
                                param.put("propinsirs", akses.getpropinsirs());
                                param.put("kontakrs", akses.getkontakrs());
                                param.put("emailrs", akses.getemailrs());
                                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                pspermintaan = koneksi.prepareStatement(
                                        "select noorder,DATE_FORMAT(tgl_permintaan,'%d-%m-%Y') as tgl_permintaan,jam_permintaan,diagnosa_klinis from permintaan_lab where "
                                        + "no_rawat=? and tgl_hasil=? and jam_hasil=?");
                                try {
                                    pspermintaan.setString(1, rs.getString("no_rawat"));
                                    pspermintaan.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
                                    pspermintaan.setString(3, rs.getString("jam"));
                                    rspermintaan = pspermintaan.executeQuery();
                                    if (rspermintaan.next()) {
                                        param.put("nopermintaan", rspermintaan.getString("noorder"));
                                        param.put("tanggalpermintaan", rspermintaan.getString("tgl_permintaan"));
                                        param.put("jampermintaan", rspermintaan.getString("jam_permintaan"));
                                        param.put("indikasiklinis", rspermintaan.getString("diagnosa_klinis"));
                                        Valid.MyReport("rptPeriksaLabPermintaan.jasper", "report", "::[ Pemeriksaan Laboratorium ]::", param);
                                    } else {
                                        Valid.MyReport("rptPeriksaLab.jasper", "report", "::[ Pemeriksaan Laboratorium ]::", param);
                                    }
                                } catch (Exception e) {
                                    System.out.println("Notif : " + e);
                                } finally {
                                    if (rspermintaan != null) {
                                        rspermintaan.close();
                                    }
                                    if (pspermintaan != null) {
                                        pspermintaan.close();
                                    }
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Notif ps4 : " + e);
                        } finally {
                            if (rs != null) {
                                rs.close();
                            }
                            if (ps4 != null) {
                                ps4.close();
                            }
                        }
                    } catch (SQLException ex) {
                        System.out.println(ex);
                    }
                }
            } catch (Exception e) {

            }
        } catch (Exception e) {

        }

    }

    public void isCek() {
        tampilkasir();
        lblCoderNIK.setText(
                Sequel.cariIsi("select inacbg_coder_nik.no_ik from inacbg_coder_nik where inacbg_coder_nik.nik='"
                        + akses.getkode() + "'"));
    }

    public void setCoderNik(String nik) {
        lblCoderNIK.setText(nik);
    }

    public void tampilINACBG() {
        try {
            String baseUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB();

            // Debug: Print URL yang akan diakses
            String url = baseUrl + "/inacbg/login.php?act=login"
                    + "&usere=" + URLEncoder.encode(koneksiDB.USERHYBRIDWEB(), StandardCharsets.UTF_8)
                    + "&passwordte=" + URLEncoder.encode(koneksiDB.PASHYBRIDWEB(), StandardCharsets.UTF_8)
                    + "&page=DetailKirimMod"
                    + "&codernik=" + URLEncoder.encode(lblCoderNIK.getText(), StandardCharsets.UTF_8)
                    + "&norawat=" + URLEncoder.encode(lblNoRawat.getText(), StandardCharsets.UTF_8);

            //System.out.println("🔗 URL INACBG: " + url);
            Platform.runLater(() -> {
                WebView view = new WebView();
                engine = view.getEngine();

                // PENTING: Aktifkan JavaScript dan Cookies
                engine.setJavaScriptEnabled(true);
                engine.setCreatePopupHandler(p -> null);

                // Track loading state
//            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
//                if (newState == Worker.State.SUCCEEDED) {
//                    System.out.println("✅ Halaman berhasil dimuat: " + engine.getLocation());
//                    System.out.println("📄 HTML Title: " + engine.getTitle());
//                    
//                    // Cek apakah redirect ke DetailKirimMod berhasil
//                    if (engine.getLocation().contains("DetailKirimMod")) {
//                        System.out.println("✅ Redirect ke DetailKirimMod berhasil!");
//                    } else {
//                        System.out.println("⚠️ Redirect gagal! Lokasi saat ini: " + engine.getLocation());
//                    }
//                } else if (newState == Worker.State.FAILED) {
//                    System.err.println("❌ Gagal memuat halaman");
//                } else if (newState == Worker.State.RUNNING) {
//                    System.out.println("⏳ Loading: " + engine.getLocation());
//                }
//            });
                // Handle error
                engine.getLoadWorker().exceptionProperty().addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        System.err.println("❌ Exception: " + newVal.getMessage());
                        newVal.printStackTrace();
                    }
                });

                // Set scene
                jfxPanelinacbg.setScene(new Scene(view, 800, 600));

                // Load URL
                engine.load(url);
            });

            // Tambahkan panel ke Swing
            SwingUtilities.invokeLater(() -> {
                panelInacbg.removeAll();
                panelInacbg.add(jfxPanelinacbg, BorderLayout.CENTER);
                panelInacbg.revalidate();
                panelInacbg.repaint();
            });

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(panelInacbg,
                    "Error: " + e.getMessage(),
                    "Gagal Load Form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void tampilInvoice() {
        String url = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/"
                + koneksiDB.HYBRIDWEB() + "/berkasrawat/pages/billingtampil.php?"
                + "user=" + koneksiDB.USERHYBRIDWEB()
                + "&password=" + koneksiDB.PASHYBRIDWEB()
                + "&norawat=" + lblNoRawat.getText()
                + "&page=Billing";

        Platform.runLater(() -> {
            WebView view = new WebView();
            engine = view.getEngine();
            engine.setJavaScriptEnabled(true);
            engine.setCreatePopupHandler(new Callback<PopupFeatures, WebEngine>() {
                @Override
                public WebEngine call(PopupFeatures p) {
                    Stage stage = new Stage(StageStyle.TRANSPARENT);
                    return view.getEngine();
                }
            });
            engine.getLoadWorker().exceptionProperty()
                    .addListener((ObservableValue<? extends Throwable> o, Throwable old, final Throwable value) -> {
                        if (engine.getLoadWorker().getState() == FAILED) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(panelInvoices,
                                        (value != null)
                                                ? engine.getLocation() + "\n" + value.getMessage()
                                                : engine.getLocation() + "\nUnexpected Error.",
                                        "Loading Error...",
                                        JOptionPane.ERROR_MESSAGE);
                            });
                        }
                    });
            jfxinvoices.setScene(new Scene(view));
            try {
                engine.load(url);
                System.out.println("Engine loaded successfully");
            } catch (Exception exception) {
                System.out.println("Error loading engine: " + exception.getMessage());
                engine.load(url);
            }
        });
        panelInvoices.add(jfxinvoices, BorderLayout.CENTER);
    }

    private void btnTriase() {
        if (tbRalan.getSelectedRow() > -1) {
            try {
                String noRawat = tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString();
                Map<String, Object> param = new HashMap<>();
                param.put("namars", akses.getnamars());
                param.put("alamatrs", akses.getalamatrs());
                param.put("kotars", akses.getkabupatenrs());
                param.put("propinsirs", akses.getpropinsirs());
                param.put("kontakrs", akses.getkontakrs());
                param.put("emailrs", akses.getemailrs());
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                // Query untuk Skala 1 dan 2
                PreparedStatement ps = koneksi.prepareStatement(
                        "select data_triase_igdprimer.keluhan_utama,data_triase_igdprimer.kebutuhan_khusus,data_triase_igdprimer.catatan,"
                        + "data_triase_igdprimer.plan,data_triase_igdprimer.tanggaltriase,data_triase_igdprimer.nik,data_triase_igd.tekanan_darah,"
                        + "data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,"
                        + "data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan, "
                        + "data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdprimer inner join data_triase_igd "
                        + "inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on "
                        + "data_triase_igd.no_rawat=data_triase_igdprimer.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat "
                        + "and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdprimer.nik "
                        + "and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?");
                ps.setString(1, noRawat);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Set parameters for report
                    param.put("norawat", rs.getString("no_rawat"));
                    param.put("norm", rs.getString("no_rkm_medis"));
                    param.put("namapasien", rs.getString("nm_pasien"));
                    param.put("tanggallahir", rs.getDate("tgl_lahir"));
                    param.put("jk", rs.getString("jk").replaceAll("L", "Laki-Laki").replaceAll("P", "Perempuan"));
                    param.put("tanggalkunjungan", rs.getDate("tgl_kunjungan"));
                    param.put("jamkunjungan", rs.getString("tgl_kunjungan").toString().substring(11, 19));
                    param.put("caradatang", rs.getString("cara_masuk"));
                    param.put("macamkasus", rs.getString("macam_kasus"));
                    param.put("keluhanutama", rs.getString("keluhan_utama"));
                    param.put("kebutuhankhusus", rs.getString("kebutuhan_khusus"));
                    param.put("plan", rs.getString("plan"));
                    param.put("tanggaltriase", rs.getDate("tanggaltriase"));
                    param.put("jamtriase", rs.getString("tanggaltriase").toString().substring(11, 19));
                    param.put("pegawai", rs.getString("nama"));
                    param.put("catatan", rs.getString("catatan"));
                    param.put("tandavital", "Suhu (C) : " + rs.getString("suhu") + ", Nyeri : " + rs.getString("nyeri") + ", Tensi : " + rs.getString("tekanan_darah") + ", Nadi(/menit) : " + rs.getString("nadi") + ", Saturasi O²(%) : " + rs.getString("saturasi_o2") + ", Respirasi(/menit) : " + rs.getString("pernapasan"));

                    String finger = Sequel.cariIsi("SELECT sha1(sidikjari.sidikjari) FROM sidikjari INNER JOIN pegawai ON pegawai.id = sidikjari.id WHERE pegawai.nik = ?", rs.getString("nik"));
                    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nik") : finger) + "\n" + Valid.SetTgl3(rs.getString("tanggaltriase")));

                    // Loop through scales 1 and 2
                    for (int skala = 1; skala <= 2; skala++) {
                        // Kosongkan tabel temporary sebelum menambahkan data baru
                        Sequel.queryu("TRUNCATE TABLE temporary");

                        String tableName = "data_triase_igddetail_skala" + skala;
                        String scaleName = "master_triase_skala" + skala;

                        PreparedStatement ps6 = koneksi.prepareStatement(
                                "SELECT master_triase_pemeriksaan.kode_pemeriksaan, master_triase_pemeriksaan.nama_pemeriksaan "
                                + "FROM master_triase_pemeriksaan "
                                + "INNER JOIN " + scaleName + " ON master_triase_pemeriksaan.kode_pemeriksaan = " + scaleName + ".kode_pemeriksaan "
                                + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                + "WHERE " + tableName + ".no_rawat = ? "
                                + "GROUP BY master_triase_pemeriksaan.kode_pemeriksaan "
                                + "ORDER BY master_triase_pemeriksaan.kode_pemeriksaan");
                        ps6.setString(1, noRawat);
                        ResultSet rs6 = ps6.executeQuery();

                        while (rs6.next()) {
                            String datatriase = "";
                            PreparedStatement ps7 = koneksi.prepareStatement(
                                    "SELECT " + scaleName + ".pengkajian_skala" + skala + " "
                                    + "FROM " + scaleName + " "
                                    + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                    + "WHERE " + scaleName + ".kode_pemeriksaan = ? AND " + tableName + ".no_rawat = ? "
                                    + "ORDER BY " + tableName + ".kode_skala" + skala);
                            ps7.setString(1, rs6.getString("kode_pemeriksaan"));
                            ps7.setString(2, noRawat);
                            ResultSet rs7 = ps7.executeQuery();

                            while (rs7.next()) {
                                datatriase = rs7.getString("pengkajian_skala" + skala) + ", " + datatriase;
                            }

                            if (datatriase.endsWith(", ")) {
                                datatriase = datatriase.substring(0, datatriase.length() - 2);
                            }

                            Sequel.menyimpan2("temporary", "'1','" + rs6.getString("nama_pemeriksaan") + "','" + datatriase + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + akses.getalamatip() + "'", "Transaksi");

                            rs7.close();
                            ps7.close();
                        }
                        rs6.close();
                        ps6.close();

                        // Display report for the current scale
                        Valid.MyReportqry("rptLembarTriaseSkala" + skala + ".jasper", "report", "::[ Triase Skala " + skala + " ]::", "SELECT * FROM temporary WHERE temporary.temp37 = '" + akses.getalamatip() + "' ORDER BY temporary.no", param);

                        // Exit loop after generating report for the desired scale (e.g., skala 1)
                        if (skala == 1) {
                            break;
                            // Remove this if you want to generate reports for other scales
                        }
                    }

                } else {
                    // Que}ry untuk Skala 3, 4, dan 5
                    PreparedStatement ps1 = koneksi.prepareStatement(
                            "select data_triase_igdsekunder.anamnesa_singkat,data_triase_igdsekunder.catatan,"
                            + "data_triase_igdsekunder.plan,data_triase_igdsekunder.tanggaltriase,data_triase_igdsekunder.nik,data_triase_igd.tekanan_darah,"
                            + "data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,"
                            + "data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan, "
                            + "data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdsekunder inner join data_triase_igd "
                            + "inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on "
                            + "data_triase_igd.no_rawat=data_triase_igdsekunder.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat "
                            + "and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdsekunder.nik "
                            + "and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?");
                    ps1.setString(1, noRawat);
                    rs = ps1.executeQuery();

                    if (rs.next()) {
                        param.put("norawat", rs.getString("no_rawat"));
                        param.put("norm", rs.getString("no_rkm_medis"));
                        param.put("namapasien", rs.getString("nm_pasien"));
                        param.put("tanggallahir", rs.getDate("tgl_lahir"));
                        param.put("jk", rs.getString("jk").replaceAll("L", "Laki-Laki").replaceAll("P", "Perempuan"));
                        param.put("tanggalkunjungan", rs.getDate("tgl_kunjungan"));
                        param.put("jamkunjungan", rs.getString("tgl_kunjungan").toString().substring(11, 19));
                        param.put("caradatang", rs.getString("cara_masuk"));
                        param.put("macamkasus", rs.getString("macam_kasus"));
                        param.put("keluhanutama", rs.getString("anamnesa_singkat"));
                        param.put("plan", rs.getString("plan"));
                        param.put("tanggaltriase", rs.getDate("tanggaltriase"));
                        param.put("jamtriase", rs.getString("tanggaltriase").toString().substring(11, 19));
                        param.put("pegawai", rs.getString("nama"));
                        param.put("catatan", rs.getString("catatan"));
                        param.put("tandavital", "Suhu (C) : " + rs.getString("suhu") + ", Nyeri : " + rs.getString("nyeri") + ", Tensi : " + rs.getString("tekanan_darah") + ", Nadi(/menit) : " + rs.getString("nadi") + ", Saturasi O²(%) : " + rs.getString("saturasi_o2") + ", Respirasi(/menit) : " + rs.getString("pernapasan"));
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nik"));
                        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nik") : finger) + "\n" + Valid.SetTgl3(rs.getString("tanggaltriase")));

                        // Loop through scales 3, 4, and 5
                        for (int skala = 3; skala <= 5; skala++) {
                            // Kosongkan tabel temporary sebelum menambahkan data baru
                            Sequel.queryu("TRUNCATE TABLE temporary");
                            String tableName = "data_triase_igddetail_skala" + skala;
                            String scaleName = "master_triase_skala" + skala;
                            PreparedStatement ps6 = koneksi.prepareStatement(
                                    "SELECT master_triase_pemeriksaan.kode_pemeriksaan, master_triase_pemeriksaan.nama_pemeriksaan "
                                    + "FROM master_triase_pemeriksaan "
                                    + "INNER JOIN " + scaleName + " ON master_triase_pemeriksaan.kode_pemeriksaan = " + scaleName + ".kode_pemeriksaan "
                                    + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                    + "WHERE " + tableName + ".no_rawat = ? "
                                    + "GROUP BY master_triase_pemeriksaan.kode_pemeriksaan "
                                    + "ORDER BY master_triase_pemeriksaan.kode_pemeriksaan");
                            ps6.setString(1, rs.getString("no_rawat"));
                            ResultSet rs6 = ps6.executeQuery();

                            while (rs6.next()) {
                                String datatriase = "";
                                PreparedStatement ps7 = koneksi.prepareStatement(
                                        "SELECT " + scaleName + ".pengkajian_skala" + skala + " "
                                        + "FROM " + scaleName + " "
                                        + "INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " "
                                        + "WHERE " + scaleName + ".kode_pemeriksaan = ? AND " + tableName + ".no_rawat = ? "
                                        + "ORDER BY " + tableName + ".kode_skala" + skala);
                                ps7.setString(1, rs6.getString("kode_pemeriksaan"));
                                ps7.setString(2, rs.getString("no_rawat"));
                                ResultSet rs7 = ps7.executeQuery();

                                while (rs7.next()) {
                                    datatriase = rs7.getString("pengkajian_skala" + skala) + ", " + datatriase;
                                }

                                if (datatriase.endsWith(", ")) {
                                    datatriase = datatriase.substring(0, datatriase.length() - 2);
                                }
                                Sequel.menyimpan2("temporary", "'" + i + "','" + rs6.getString("nama_pemeriksaan") + "','" + datatriase + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + akses.getalamatip() + "'", "Transaksi");

                                rs7.close();
                                ps7.close();
                            }
                            rs6.close();
                            ps6.close();

                            // Display report for the current scale
                            Valid.MyReportqry("rptLembarTriaseSkala" + skala + ".jasper", "report", "::[ Triase Skala " + skala + " ]::", "SELECT * FROM temporary WHERE temporary.temp37 = '" + akses.getalamatip() + "' ORDER BY temporary.no", param);

                            // Exit loop after generating report for the desired scale (e.g., skala 3)
                            if (skala == 3) {
                                break;
                                // Remove this if you want to generate reports for other scales
                            }
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Data Triase Tidak Ditemukan..!!");
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notifikasi : " + ex);
            }
        }
    }

    private void btnAwalMedis() {
        if (tbRalan.getSelectedRow() > -1) {
            try {
                String kodedokterregis = Sequel.cariIsi("select reg_periksa.kd_dokter from reg_periksa where reg_periksa.no_rawat='" + lblNoRawat.getText() + "'");
                String namadokterregis = Sequel.cariIsi("select dokter.nm_dokter from dokter where dokter.kd_dokter='" + kodedokterregis + "'");
                Map<String, Object> param = new HashMap<>();
                param.put("namars", akses.getnamars());
                param.put("alamatrs", akses.getalamatrs());
                param.put("kotars", akses.getkabupatenrs());
                param.put("propinsirs", akses.getpropinsirs());
                param.put("kontakrs", akses.getkontakrs());
                param.put("emailrs", akses.getemailrs());
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                try {
                    param.put("lokalis", getClass().getResource("/picture/semua.png").openStream());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 5).toString());
                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRalan.getValueAt(tbRalan.getSelectedRow(), 6).toString() + "\nID " + (finger.equals("") ? tbRalan.getValueAt(tbRalan.getSelectedRow(), 5).toString() : finger) + "\n" + Valid.SetTgl3(tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString()));

                Valid.MyReportqry("rptCetakPenilaianAwalMedisIGD.jasper", "report", "::[ Penilaian Awal Medis IGD ]::",
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,if(pasien.jk='L','Laki-Laki','Perempuan') as jk,pasien.tgl_lahir,penilaian_medis_igd.tanggal,"
                        + "penilaian_medis_igd.kd_dokter,penilaian_medis_igd.anamnesis,penilaian_medis_igd.hubungan,penilaian_medis_igd.keluhan_utama,penilaian_medis_igd.rps,penilaian_medis_igd.rpk,penilaian_medis_igd.rpd,penilaian_medis_igd.rpo,penilaian_medis_igd.alergi,"
                        + "penilaian_medis_igd.keadaan,penilaian_medis_igd.gcs,penilaian_medis_igd.kesadaran,penilaian_medis_igd.td,penilaian_medis_igd.nadi,penilaian_medis_igd.rr,penilaian_medis_igd.suhu,penilaian_medis_igd.spo,penilaian_medis_igd.bb,penilaian_medis_igd.tb,"
                        + "penilaian_medis_igd.kepala,penilaian_medis_igd.mata,penilaian_medis_igd.gigi,penilaian_medis_igd.leher,penilaian_medis_igd.thoraks,penilaian_medis_igd.abdomen,penilaian_medis_igd.ekstremitas,penilaian_medis_igd.genital,penilaian_medis_igd.ket_fisik,"
                        + "penilaian_medis_igd.ket_lokalis,penilaian_medis_igd.ekg,penilaian_medis_igd.rad,penilaian_medis_igd.lab,penilaian_medis_igd.diagnosis,penilaian_medis_igd.tata,dokter.nm_dokter "
                        + "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                        + "inner join penilaian_medis_igd on reg_periksa.no_rawat=penilaian_medis_igd.no_rawat "
                        + "inner join dokter on penilaian_medis_igd.kd_dokter=dokter.kd_dokter where penilaian_medis_igd.no_rawat='" + tbRalan.getValueAt(tbRalan.getSelectedRow(), 0).toString() + "'", param);
            } catch (Exception ex) {
                System.out.println("Notifikasi : " + ex);
            }
        }
    }

    private void Base64ToPDFInvoice(String nosep) {
        String base64EncodedData = Sequel.cariIsi("select inacbg_data_printinvoice.filepdf from inacbg_data_printinvoice where inacbg_data_printinvoice.no_sep='" + nosep + "'");
        Properties systemProp = System.getProperties();
        String currentDir = systemProp.getProperty("user.dir");
//        String folderPath = currentDir + "/BERKAS KLAIM/RALAN/"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(0,10)+
//                "/"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 3)+"-"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 4); // Replace this with the actual folder path
//        String outputFilePath = folderPath + "/Billing-" + nosep.replaceAll("/", "") + ".pdf"; // Replace
        String outputFilePath = "billing-" + nosep.replaceAll("/", "") + ".pdf"; // Replace
        try {
            // Decode the Base64 data
            byte[] decodedBytes = Base64.getDecoder().decode(base64EncodedData);

            // Create a FileOutputStream to write the decoded data to the PDF file
            try (FileOutputStream fos = new FileOutputStream(outputFilePath)) {
                fos.write(decodedBytes);
            }
            File f = new File(outputFilePath);
//            Desktop.getDesktop().open(f);

            System.out.println("PDF file has been successfully decoded and saved.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void GabungBerkas() {
        try {
            ps = koneksi.prepareStatement("SELECT berkas_digital_perawatan.lokasi_file "
                    + "from berkas_digital_perawatan inner join master_berkas_digital "
                    + "on berkas_digital_perawatan.kode=master_berkas_digital.kode "
                    + "where berkas_digital_perawatan.no_rawat=? ORDER BY master_berkas_digital.nama ASC ");
            try {
                PDFMergerUtility ut = new PDFMergerUtility();
                URL url;
                List<String> imageUrls = new ArrayList<>();
                ps.setString(1, lblNoRawat.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    url = new URL("http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/berkasrawat/" + rs.getString("lokasi_file"));
                    if (rs.getString("lokasi_file").endsWith(".jpg") || rs.getString("lokasi_file").endsWith(".jpeg")) {
                        imageUrls.add("http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/berkasrawat/" + rs.getString("lokasi_file"));
                    } else {
                        InputStream is = url.openStream();
                        ut.addSource(is);
                    }
                }
                ut.setDestinationFileName("berkasdigital.pdf");
                ut.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
                try {
                    File pdfFile = new File("berkasdigital.pdf");
                    PDDocument pdfDocument;

                    if (pdfFile.exists()) {
                        pdfDocument = PDDocument.load(pdfFile);
                    } else {
                        pdfDocument = new PDDocument();
                        PDDocumentInformation info = new PDDocumentInformation();
                        info.setAuthor("RSI S. Anggoro");
                        info.setTitle("Berkas Digital");
                        pdfDocument.setDocumentInformation(info);
                    }

                    for (String imageUrl : imageUrls) {
                        BufferedImage image = ImageIO.read(new URL(imageUrl));
                        float scale = 0.5f;
                        float imageWidth = image.getWidth() * scale;
                        float imageHeight = image.getHeight() * scale;

                        PDPage page = new PDPage(new org.apache.pdfbox.pdmodel.common.PDRectangle(imageWidth, imageHeight));
                        pdfDocument.addPage(page);

                        PDImageXObject pdImage = LosslessFactory.createFromImage(pdfDocument, image);

                        PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page);

                        contentStream.drawImage(pdImage, 0, 0, imageWidth, imageHeight);
                        contentStream.close();
                    }
//                    File f = new File("BERKAS KLAIM/RALAN/"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(0,10)+"/"
//                            +tbRalan.getValueAt(tbRalan.getSelectedRow(), 3)+"-"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 4));
//                    if(!f.exists()){
//                        f.mkdirs();
//                    }
//                    pdfDocument.save(f+"/berkasdigital.pdf");
                    pdfDocument.save("berkas-" + tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString() + ".pdf");
                    pdfDocument.close();
                    pdfFile.delete();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (SQLException e) {
                System.out.println("Notif : " + e);
            } catch (IOException e) {
                System.out.println("Notif : " + e);
                JOptionPane.showMessageDialog(null, "Gagal menggabungkan file, cek kembali file apakah sudah dalam bentuk PDF.\nAtau cek kembali hak akses file di server dokumen..!!");
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {

        }
    }

    private void getGrouper() {
        String patient_id = Sequel.cariIsi("select patient_id from inacbg_klaim_baru2 where no_sep=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString());
        String admission_id = Sequel.cariIsi("select admission_id from inacbg_klaim_baru2 where no_sep=?", tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString());
        String pdfUrl = "http://" + koneksiDB.HOSTINACBG() + ":" + koneksiDB.PORTINACBG() + "/E-Klaim/print/klaim.php?pid=" + patient_id + "&adm=" + admission_id + ""; // Your specific PDF URL
//        File f = new File("BERKAS KLAIM/RALAN/"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(0,10)+"/"
//                +tbRalan.getValueAt(tbRalan.getSelectedRow(), 3)+"-"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 4));
//        if(!f.exists()){
//            f.mkdirs();
//        }
//        String destinationPath = f+"/grouping_"+tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString()+".pdf"; // Replace with your desired file path
        String destinationPath = "grouping-" + tbRalan.getValueAt(tbRalan.getSelectedRow(), 8).toString() + ".pdf"; // Replace with your desired file path
        try {
            URL url = new URL(pdfUrl);
            URLConnection connection = url.openConnection();
            InputStream inputStream = new BufferedInputStream(connection.getInputStream());

            FileOutputStream fileOutputStream = new FileOutputStream(destinationPath);
            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, bytesRead);
            }

            fileOutputStream.close();
            inputStream.close();

            System.out.println("Grouper saved successfully.");

            // You can also load and manipulate the PDF using a library like PDFBox here
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal Mendapatkan Grouper");
        }
    }

    private static boolean fileExists(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.isFile();
    }

    private static void deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            if (file.delete()) {
                System.out.println("File deleted: " + filePath);
            } else {
                System.err.println("Unable to delete the file: " + filePath);
            }
        }
    }

    private void combinepdf() {
        // Ambil tahun
        String tahun = tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(0, 4);

        // Ambil bulan (pastikan mengambil dua karakter)
        String monthStr = tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(5, 7);
        int monthValue = Integer.parseInt(monthStr);

        // Validasi bulan
        if (monthValue < 1 || monthValue > 12) {
            throw new IllegalArgumentException("Bulan tidak valid: " + monthValue);
        }

        Month month = Month.of(monthValue);
        String monthName = month.toString();

        // Ambil tanggal
        String tanggal = tbRalan.getValueAt(tbRalan.getSelectedRow(), 7).toString().substring(8, 10);
        try {
            // Replace these paths with your file paths
            String grouping = "grouping-" + sep + ".pdf";
            String resume = "resume-" + sep + ".pdf";
            String berkas = "berkas-" + sep + ".pdf";
            String billing = "billing-" + sep + ".pdf";

            File f = new File("BERKAS KLAIM/RALAN/" + tahun + "/" + monthName + "/" + tanggal);
            if (!f.exists()) {
                f.mkdirs();
            }
            String mergedFilePath = f + "/" + sep + ".pdf";

            // Check if the input files exist
            // Create a PDFMergerUtility object
            PDFMergerUtility pdfMerger = new PDFMergerUtility();

            // Add the PDF files to be combined
            pdfMerger.addSource(new File(grouping));
            pdfMerger.addSource(new File(resume));
            if (fileExists(berkas)) {
                pdfMerger.addSource(new File(berkas));
            }
            pdfMerger.addSource(new File(billing));
            // Add more files if needed

            // Set the destination file where the merged PDF will be saved
            pdfMerger.setDestinationFileName(mergedFilePath);

            // Merge the PDF files
            pdfMerger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());

            System.out.println("PDF files merged successfully.");
            deleteFile(grouping);
            deleteFile(resume);
            deleteFile(berkas);
            deleteFile(billing);

        } catch (IOException e) {
            System.err.println("Error merging PDF files: " + e.getMessage());
        }
    }

    private void isForm() {
        if (ChkInput.isSelected() == true) {
            ChkInput.setVisible(false);
            panelInacbg.setPreferredSize(new Dimension(WIDTH, this.getHeight() - 122));
            panelInvoices.setVisible(true);
            ChkInput.setVisible(true);
        } else if (ChkInput.isSelected() == false) {
            ChkInput.setVisible(false);
            panelInacbg.setPreferredSize(new Dimension(WIDTH, 20));
            panelInvoices.setVisible(false);
            ChkInput.setVisible(true);
        }
    }

}

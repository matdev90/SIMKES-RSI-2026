package simrskhanza;

import fungsi.WarnaTable;
import fungsi.WarnaTableRanap;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 *
 * @author dosen
 */
public final class DlgGabungBerkasKlaimRanap extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private final Connection connect = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps, ps3, ps2, ps4, ps5, pspermintaan, pslab, psrad, psanak;
    private ResultSet rs, rs2, rs3, rs5, rspermintaan, rslab, rsrad;
    private String tanggal = "", finger = "", kamar = "", namakamar = "", pemeriksaan = "", kdpenjab = "", kdpetugas = "", kmr = "", key = "", cekSEP = "", kodeoperator = "", order = "order by bangsal.nm_bangsal,kamar_inap.tgl_masuk,kamar_inap.jam_masuk";
    private int i = 0, row = 0, a = 0;
    private String kddokter = "", nmdokter = "", sep = "";
    private WebEngine engine;
    private final JFXPanel jfxPanelinacbg = new JFXPanel();
    private final JFXPanel jfxinvoices = new JFXPanel();

    /**
     * Creates new form DlgReg
     *
     * @param parent
     * @param modal
     */
    public DlgGabungBerkasKlaimRanap(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        
        // ========================
        // TAMBAHKAN KODE INI
        // ========================
        javax.swing.JPopupMenu popupMenuRanap = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem menuItemSetPJP = new javax.swing.JMenuItem("Set DPJP Pasien");
        popupMenuRanap.add(menuItemSetPJP);
        
        menuItemSetPJP.addActionListener(e -> menuSetPJPActionPerformed(e));
        
        tbRanap.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (javax.swing.SwingUtilities.isRightMouseButton(evt)) {
                    int row = tbRanap.rowAtPoint(evt.getPoint());
                    if (row >= 0 && row < tbRanap.getRowCount()) {
                        tbRanap.setRowSelectionInterval(row, row);
                        popupMenuRanap.show(evt.getComponent(), evt.getX(), evt.getY());
                    }
                }
            }
        });

        this.setLocation(8, 1);
        setSize(885, 674);

        tabMode = new DefaultTableModel(null, new String[]{
            "No. Rawat", "No.RM", "Pasien", "Kd DPJP", "DPJP", "Alamat", "Kamar", "Jenis Bayar", "Tgl Masuk", "Tgl Keluar", "No. SEP",
            "SPRI", "Resume", "Hasil Lab", "Radiologi", "Operasi", "Triase IGD", "Awal Medis IGD", "Konsul", "No. Nota", "Keterangan"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbRanap.setModel(tabMode);

        tbRanap.setPreferredScrollableViewportSize(new Dimension(800, 800));
        tbRanap.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 20; i++) {
            TableColumn column = tbRanap.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(100);
            } else if (i == 1) {
                column.setPreferredWidth(65);
            } else if (i == 2) {
                column.setPreferredWidth(200);
            } else if (i == 3) {
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 4) {
                column.setPreferredWidth(200);
            } else if (i == 5) {
                column.setPreferredWidth(250);
            } else if (i == 6) {
                column.setPreferredWidth(110);
            } else if (i == 7) {
                column.setPreferredWidth(50);
            } else if (i == 8) {
                column.setPreferredWidth(110);
            } else if (i == 9) {
                column.setPreferredWidth(110);
            } else if (i == 10) {
                column.setPreferredWidth(120);
            } else if (i == 11) {
                column.setPreferredWidth(50);
            } else if (i == 12) {
                column.setPreferredWidth(60);
            } else if (i == 13) {
                column.setPreferredWidth(60);
            } else if (i == 14) {
                column.setPreferredWidth(60);
            } else if (i == 15) {
                column.setPreferredWidth(60);
            } else if (i == 16) {
                column.setPreferredWidth(60);
            } else if (i == 17) {
                column.setPreferredWidth(80);
            } else if (i == 18) {
                column.setPreferredWidth(50);
            } else if (i == 19) {
                column.setPreferredWidth(80);
            } else {
                column.setPreferredWidth(50);
            }
        }
        try {
            if (koneksiDB.AKTIFKANWARNARALAN().equals("yes")) {
                tbRanap.setDefaultRenderer(Object.class, new WarnaTableRanap());
            } else {
                tbRanap.setDefaultRenderer(Object.class, new WarnaTable());
            }
        } catch (Exception e) {
            tbRanap.setDefaultRenderer(Object.class, new WarnaTable());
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
        jPanel1 = new javax.swing.JPanel();
        PanelPasien = new widget.PanelBiasa();
        Scroll1 = new widget.ScrollPane();
        tbRanap = new widget.Table();
        PanelBerkas = new widget.PanelBiasa();
        jScrollPane1 = new javax.swing.JScrollPane();
        FormMenu1 = new widget.PanelBiasa();
        jPanel3 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel23 = new widget.Label();
        lblNoRawat = new widget.Label();
        jLabel16 = new widget.Label();
        lblNoRM = new widget.Label();
        jLabel18 = new widget.Label();
        lblNamaPasien = new widget.Label();
        jLabel19 = new widget.Label();
        btnResume = new widget.Button();
        jLabel20 = new widget.Label();
        btnSEP = new widget.Button();
        btnSPRI = new widget.Button();
        btnLab = new widget.Button();
        btnRad = new widget.Button();
        btnOperasi = new widget.Button();
        btnBilling = new widget.Button();
        jLabel14 = new widget.Label();
        jLabel13 = new widget.Label();
        jLabel22 = new widget.Label();
        jLabel21 = new widget.Label();
        jLabel24 = new widget.Label();
        jLabel25 = new widget.Label();
        btnTriase = new widget.Button();
        btnAwalMedis = new widget.Button();
        jLabel26 = new widget.Label();
        jLabel29 = new widget.Label();
        btnKonsul = new widget.Button();
        jPanel8 = new javax.swing.JPanel();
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
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        lblDiagnosa2 = new javax.swing.JLabel();
        lblDiagnosa3 = new javax.swing.JLabel();
        lblDiagnosa4 = new javax.swing.JLabel();
        lblDiagnosa5 = new javax.swing.JLabel();
        lblProsedur1 = new javax.swing.JLabel();
        lblProsedur2 = new javax.swing.JLabel();
        lblProsedur3 = new javax.swing.JLabel();
        lblProsedur4 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        panelDiagnosa2 = new laporan.PanelDiagnosa();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        BtnSimpanDiagnosa = new widget.Button();
        BtnHapusDiagnosa = new widget.Button();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel9 = new javax.swing.JPanel();
        btnGabung = new widget.Button();
        PanelINACBG = new widget.PanelBiasa();
        jPanel2 = new javax.swing.JPanel();
        panelInacbg = new widget.panelisi();
        ChkInput = new widget.CekBox();
        panelInvoices = new widget.panelisi();
        PanelCariUtama = new javax.swing.JPanel();
        panelCari1 = new widget.panelisi();
        R3 = new widget.RadioButton();
        DTPCari3 = new widget.Tanggal();
        jLabel28 = new widget.Label();
        DTPCari4 = new widget.Tanggal();
        R2 = new widget.RadioButton();
        DTPCari1 = new widget.Tanggal();
        jLabel27 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        lblCoderNIK = new javax.swing.JLabel();
        panelGlass6 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel10 = new widget.Label();
        LCount = new widget.Label();
        BtnKeluar = new widget.Button();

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

        internalFrame1.setBackground(new java.awt.Color(255, 255, 255));
        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "Klaim Rawat Inap", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout());

        jPanel1.setName("jPanel1"); // NOI18N
        jPanel1.setLayout(new javax.swing.BoxLayout(jPanel1, javax.swing.BoxLayout.LINE_AXIS));

        PanelPasien.setBackground(new java.awt.Color(255, 255, 255));
        PanelPasien.setBorder(null);
        PanelPasien.setName("PanelPasien"); // NOI18N
        PanelPasien.setPreferredSize(new java.awt.Dimension(350, 43));
        PanelPasien.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Data Pasien", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11))); // NOI18N
        Scroll1.setForeground(new java.awt.Color(255, 255, 255));
        Scroll1.setToolTipText("Klik data di table, kemudian klik kanan untuk memilih menu yang diinginkan");
        Scroll1.setName("Scroll1"); // NOI18N
        Scroll1.setOpaque(true);

        tbRanap.setAutoCreateRowSorter(true);
        tbRanap.setToolTipText("Klik 2X Kd.Dokter= Jendela Tindakan, Dokter Dituju=Jendela Obat, Nomer RM=Jendela Billing, Pasien=Jendela Total Obat, Poliklinik=Set Sudah Periksa, Penanggung Jawab=Masukan tindakan otomatis");
        tbRanap.setName("tbRanap"); // NOI18N
        tbRanap.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbRanapMouseClicked(evt);
            }
        });
        Scroll1.setViewportView(tbRanap);

        PanelPasien.add(Scroll1, java.awt.BorderLayout.CENTER);

        jPanel1.add(PanelPasien);

        PanelBerkas.setBackground(new java.awt.Color(255, 255, 255));
        PanelBerkas.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Kelengkapan Berkas", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11))); // NOI18N
        PanelBerkas.setMinimumSize(new java.awt.Dimension(400, 51));
        PanelBerkas.setName("PanelBerkas"); // NOI18N
        PanelBerkas.setPreferredSize(new java.awt.Dimension(300, 43));
        PanelBerkas.setLayout(new java.awt.BorderLayout(1, 1));

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(null);
        jScrollPane1.setMinimumSize(new java.awt.Dimension(300, 16));
        jScrollPane1.setName("jScrollPane1"); // NOI18N
        jScrollPane1.setPreferredSize(new java.awt.Dimension(550, 832));

        FormMenu1.setBackground(new java.awt.Color(255, 255, 255));
        FormMenu1.setBorder(null);
        FormMenu1.setMinimumSize(new java.awt.Dimension(300, 135));
        FormMenu1.setName("FormMenu1"); // NOI18N
        FormMenu1.setPreferredSize(new java.awt.Dimension(550, 830));
        FormMenu1.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setPreferredSize(new java.awt.Dimension(30, 390));
        jPanel3.setLayout(new javax.swing.BoxLayout(jPanel3, javax.swing.BoxLayout.LINE_AXIS));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setMinimumSize(new java.awt.Dimension(100, 0));
        jPanel7.setName("jPanel7"); // NOI18N
        jPanel7.setPreferredSize(new java.awt.Dimension(350, 0));
        jPanel7.setLayout(null);

        jLabel23.setText("No. Rawat :");
        jLabel23.setName("jLabel23"); // NOI18N
        jLabel23.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel23);
        jLabel23.setBounds(0, 0, 90, 23);

        lblNoRawat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNoRawat.setText("-");
        lblNoRawat.setName("lblNoRawat"); // NOI18N
        lblNoRawat.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(lblNoRawat);
        lblNoRawat.setBounds(100, 0, 160, 23);

        jLabel16.setText("No. RM :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel16);
        jLabel16.setBounds(0, 30, 90, 23);

        lblNoRM.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNoRM.setText("-");
        lblNoRM.setName("lblNoRM"); // NOI18N
        lblNoRM.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(lblNoRM);
        lblNoRM.setBounds(100, 30, 110, 23);

        jLabel18.setText("Nama :");
        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel18);
        jLabel18.setBounds(0, 60, 90, 23);

        lblNamaPasien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNamaPasien.setText("-");
        lblNamaPasien.setName("lblNamaPasien"); // NOI18N
        lblNamaPasien.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(lblNamaPasien);
        lblNamaPasien.setBounds(100, 60, 220, 23);

        jLabel19.setText("Resume :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel19);
        jLabel19.setBounds(0, 90, 90, 23);

        btnResume.setMnemonic('T');
        btnResume.setText("Lihat");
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
        jPanel7.add(btnResume);
        btnResume.setBounds(100, 90, 100, 20);

        jLabel20.setText("SEP :");
        jLabel20.setName("jLabel20"); // NOI18N
        jLabel20.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel20);
        jLabel20.setBounds(0, 120, 90, 23);

        btnSEP.setMnemonic('T');
        btnSEP.setText("Lihat");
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
        jPanel7.add(btnSEP);
        btnSEP.setBounds(100, 120, 100, 20);

        btnSPRI.setMnemonic('T');
        btnSPRI.setText("Lihat");
        btnSPRI.setToolTipText("Alt+T");
        btnSPRI.setEnabled(false);
        btnSPRI.setGlassColor(new java.awt.Color(153, 204, 255));
        btnSPRI.setName("btnSPRI"); // NOI18N
        btnSPRI.setPreferredSize(new java.awt.Dimension(100, 30));
        btnSPRI.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSPRIActionPerformed(evt);
            }
        });
        btnSPRI.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnSPRIKeyPressed(evt);
            }
        });
        jPanel7.add(btnSPRI);
        btnSPRI.setBounds(100, 150, 100, 20);

        btnLab.setMnemonic('T');
        btnLab.setText("Lihat");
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
        jPanel7.add(btnLab);
        btnLab.setBounds(100, 180, 100, 20);

        btnRad.setMnemonic('T');
        btnRad.setText("Lihat");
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
        jPanel7.add(btnRad);
        btnRad.setBounds(100, 210, 100, 20);

        btnOperasi.setMnemonic('T');
        btnOperasi.setText("Lihat");
        btnOperasi.setToolTipText("Alt+T");
        btnOperasi.setEnabled(false);
        btnOperasi.setGlassColor(new java.awt.Color(153, 204, 255));
        btnOperasi.setName("btnOperasi"); // NOI18N
        btnOperasi.setPreferredSize(new java.awt.Dimension(100, 30));
        btnOperasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOperasiActionPerformed(evt);
            }
        });
        btnOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnOperasiKeyPressed(evt);
            }
        });
        jPanel7.add(btnOperasi);
        btnOperasi.setBounds(100, 240, 100, 20);

        btnBilling.setMnemonic('T');
        btnBilling.setText("Lihat");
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
        jPanel7.add(btnBilling);
        btnBilling.setBounds(100, 270, 100, 20);

        jLabel14.setText("Invoice :");
        jLabel14.setName("jLabel14"); // NOI18N
        jLabel14.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel14);
        jLabel14.setBounds(0, 270, 90, 20);

        jLabel13.setText("Laporan Operasi :");
        jLabel13.setName("jLabel13"); // NOI18N
        jLabel13.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel13);
        jLabel13.setBounds(0, 240, 90, 23);

        jLabel22.setText("Hasil Radiologi :");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel22);
        jLabel22.setBounds(0, 210, 90, 23);

        jLabel21.setText("Hasil Lab :");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel21);
        jLabel21.setBounds(0, 180, 90, 23);

        jLabel24.setText("SPRI :");
        jLabel24.setName("jLabel24"); // NOI18N
        jLabel24.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel24);
        jLabel24.setBounds(0, 150, 90, 23);

        jLabel25.setText("Triase IGD :");
        jLabel25.setName("jLabel25"); // NOI18N
        jLabel25.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel25);
        jLabel25.setBounds(0, 300, 90, 20);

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
        jPanel7.add(btnTriase);
        btnTriase.setBounds(100, 300, 100, 20);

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
        jPanel7.add(btnAwalMedis);
        btnAwalMedis.setBounds(100, 330, 100, 20);

        jLabel26.setText("Awal Medis IGD :");
        jLabel26.setName("jLabel26"); // NOI18N
        jLabel26.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel26);
        jLabel26.setBounds(0, 330, 90, 20);

        jLabel29.setText("Konsultasi :");
        jLabel29.setName("jLabel29"); // NOI18N
        jLabel29.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel7.add(jLabel29);
        jLabel29.setBounds(0, 360, 90, 20);

        btnKonsul.setMnemonic('T');
        btnKonsul.setText("Tidak Ada");
        btnKonsul.setToolTipText("Alt+T");
        btnKonsul.setEnabled(false);
        btnKonsul.setGlassColor(new java.awt.Color(153, 204, 255));
        btnKonsul.setName("btnKonsul"); // NOI18N
        btnKonsul.setPreferredSize(new java.awt.Dimension(100, 30));
        btnKonsul.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKonsulActionPerformed(evt);
            }
        });
        btnKonsul.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnKonsulKeyPressed(evt);
            }
        });
        jPanel7.add(btnKonsul);
        btnKonsul.setBounds(100, 360, 100, 20);

        jPanel3.add(jPanel7);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setName("jPanel8"); // NOI18N
        jPanel8.setPreferredSize(new java.awt.Dimension(400, 0));
        jPanel8.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(50, 50, 50));
        jLabel1.setText("Prosedur Resume :");
        jLabel1.setName("jLabel1"); // NOI18N
        jPanel8.add(jLabel1);
        jLabel1.setBounds(30, 140, 120, 14);

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(50, 50, 50));
        jLabel2.setText("5.");
        jLabel2.setName("jLabel2"); // NOI18N
        jPanel8.add(jLabel2);
        jLabel2.setBounds(20, 110, 20, 19);

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(50, 50, 50));
        jLabel3.setText("1.");
        jLabel3.setName("jLabel3"); // NOI18N
        jPanel8.add(jLabel3);
        jLabel3.setBounds(20, 30, 20, 14);

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(50, 50, 50));
        jLabel4.setText("3.");
        jLabel4.setName("jLabel4"); // NOI18N
        jPanel8.add(jLabel4);
        jLabel4.setBounds(20, 70, 20, 19);

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(50, 50, 50));
        jLabel5.setText("2.");
        jLabel5.setName("jLabel5"); // NOI18N
        jPanel8.add(jLabel5);
        jLabel5.setBounds(20, 50, 20, 19);

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(50, 50, 50));
        jLabel7.setText("4.");
        jLabel7.setName("jLabel7"); // NOI18N
        jPanel8.add(jLabel7);
        jLabel7.setBounds(20, 90, 20, 19);

        lblDiagnosa1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa1.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa1.setText("-");
        lblDiagnosa1.setName("lblDiagnosa1"); // NOI18N
        jPanel8.add(lblDiagnosa1);
        lblDiagnosa1.setBounds(40, 30, 170, 14);

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(50, 50, 50));
        jLabel9.setText("1.");
        jLabel9.setName("jLabel9"); // NOI18N
        jPanel8.add(jLabel9);
        jLabel9.setBounds(20, 160, 20, 14);

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(50, 50, 50));
        jLabel11.setText("2.");
        jLabel11.setName("jLabel11"); // NOI18N
        jPanel8.add(jLabel11);
        jLabel11.setBounds(20, 180, 20, 19);

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(50, 50, 50));
        jLabel12.setText("3.");
        jLabel12.setName("jLabel12"); // NOI18N
        jPanel8.add(jLabel12);
        jLabel12.setBounds(20, 200, 20, 19);

        jLabel33.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(50, 50, 50));
        jLabel33.setText("4.");
        jLabel33.setName("jLabel33"); // NOI18N
        jPanel8.add(jLabel33);
        jLabel33.setBounds(20, 220, 20, 19);

        jLabel34.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(50, 50, 50));
        jLabel34.setText("Diagnosa Resume :");
        jLabel34.setName("jLabel34"); // NOI18N
        jPanel8.add(jLabel34);
        jLabel34.setBounds(30, 10, 120, 14);

        lblDiagnosa2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa2.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa2.setText("-");
        lblDiagnosa2.setName("lblDiagnosa2"); // NOI18N
        jPanel8.add(lblDiagnosa2);
        lblDiagnosa2.setBounds(40, 50, 170, 14);

        lblDiagnosa3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa3.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa3.setText("-");
        lblDiagnosa3.setName("lblDiagnosa3"); // NOI18N
        jPanel8.add(lblDiagnosa3);
        lblDiagnosa3.setBounds(40, 70, 170, 14);

        lblDiagnosa4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa4.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa4.setText("-");
        lblDiagnosa4.setName("lblDiagnosa4"); // NOI18N
        jPanel8.add(lblDiagnosa4);
        lblDiagnosa4.setBounds(40, 90, 170, 14);

        lblDiagnosa5.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblDiagnosa5.setForeground(new java.awt.Color(50, 50, 50));
        lblDiagnosa5.setText("-");
        lblDiagnosa5.setName("lblDiagnosa5"); // NOI18N
        jPanel8.add(lblDiagnosa5);
        lblDiagnosa5.setBounds(40, 110, 170, 14);

        lblProsedur1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur1.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur1.setText("-");
        lblProsedur1.setName("lblProsedur1"); // NOI18N
        jPanel8.add(lblProsedur1);
        lblProsedur1.setBounds(40, 160, 170, 14);

        lblProsedur2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur2.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur2.setText("-");
        lblProsedur2.setName("lblProsedur2"); // NOI18N
        jPanel8.add(lblProsedur2);
        lblProsedur2.setBounds(40, 180, 170, 14);

        lblProsedur3.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur3.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur3.setText("-");
        lblProsedur3.setName("lblProsedur3"); // NOI18N
        jPanel8.add(lblProsedur3);
        lblProsedur3.setBounds(40, 200, 170, 14);

        lblProsedur4.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblProsedur4.setForeground(new java.awt.Color(50, 50, 50));
        lblProsedur4.setText("-");
        lblProsedur4.setName("lblProsedur4"); // NOI18N
        jPanel8.add(lblProsedur4);
        lblProsedur4.setBounds(40, 220, 170, 14);

        jPanel3.add(jPanel8);

        FormMenu1.add(jPanel3, java.awt.BorderLayout.PAGE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setName("jPanel4"); // NOI18N
        jPanel4.setPreferredSize(new java.awt.Dimension(300, 300));
        jPanel4.setLayout(new java.awt.BorderLayout());

        panelDiagnosa2.setBorder(null);
        panelDiagnosa2.setName("panelDiagnosa2"); // NOI18N
        panelDiagnosa2.setPreferredSize(new java.awt.Dimension(350, 380));
        jPanel4.add(panelDiagnosa2, java.awt.BorderLayout.CENTER);

        FormMenu1.add(jPanel4, java.awt.BorderLayout.CENTER);

        jScrollPane1.setViewportView(FormMenu1);

        PanelBerkas.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jPanel5.setName("jPanel5"); // NOI18N
        jPanel5.setPreferredSize(new java.awt.Dimension(55, 80));
        jPanel5.setLayout(new javax.swing.BoxLayout(jPanel5, javax.swing.BoxLayout.PAGE_AXIS));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setName("jPanel6"); // NOI18N
        jPanel6.setPreferredSize(new java.awt.Dimension(200, 40));
        jPanel6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 5));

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
        jPanel6.add(BtnSimpanDiagnosa);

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
        BtnHapusDiagnosa.setMaximumSize(new java.awt.Dimension(73, 28));
        BtnHapusDiagnosa.setMinimumSize(new java.awt.Dimension(73, 28));
        BtnHapusDiagnosa.setName("BtnHapusDiagnosa"); // NOI18N
        BtnHapusDiagnosa.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapusDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusDiagnosaActionPerformed(evt);
            }
        });
        jPanel6.add(BtnHapusDiagnosa);

        jPanel5.add(jPanel6);

        jSeparator1.setName("jSeparator1"); // NOI18N
        jPanel5.add(jSeparator1);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setName("jPanel9"); // NOI18N
        jPanel9.setPreferredSize(new java.awt.Dimension(200, 40));

        btnGabung.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/item.png"))); // NOI18N
        btnGabung.setMnemonic('G');
        btnGabung.setText("Gabung Berkas");
        btnGabung.setToolTipText("Alt+G");
        btnGabung.setActionCommand(" Gabung Berkas");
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
        jPanel9.add(btnGabung);

        jPanel5.add(jPanel9);

        PanelBerkas.add(jPanel5, java.awt.BorderLayout.PAGE_END);

        jPanel1.add(PanelBerkas);

        PanelINACBG.setBackground(new java.awt.Color(255, 255, 255));
        PanelINACBG.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Bridging E-Klaim", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11))); // NOI18N
        PanelINACBG.setName("PanelINACBG"); // NOI18N
        PanelINACBG.setPreferredSize(new java.awt.Dimension(500, 43));
        PanelINACBG.setLayout(new java.awt.BorderLayout(1, 1));

        jPanel2.setName("jPanel2"); // NOI18N
        jPanel2.setLayout(new java.awt.BorderLayout());

        panelInacbg.setName("panelInacbg"); // NOI18N
        panelInacbg.setPreferredSize(new java.awt.Dimension(55, 125));
        panelInacbg.setLayout(new java.awt.BorderLayout());
        jPanel2.add(panelInacbg, java.awt.BorderLayout.CENTER);

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setLabel("Lihat Billing");
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 30));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        jPanel2.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        PanelINACBG.add(jPanel2, java.awt.BorderLayout.CENTER);

        panelInvoices.setName("panelInvoices"); // NOI18N
        panelInvoices.setPreferredSize(new java.awt.Dimension(55, 350));
        panelInvoices.setLayout(new java.awt.BorderLayout());
        PanelINACBG.add(panelInvoices, java.awt.BorderLayout.PAGE_END);

        jPanel1.add(PanelINACBG);

        internalFrame1.add(jPanel1, java.awt.BorderLayout.CENTER);

        PanelCariUtama.setName("PanelCariUtama"); // NOI18N
        PanelCariUtama.setOpaque(false);
        PanelCariUtama.setPreferredSize(new java.awt.Dimension(100, 103));
        PanelCariUtama.setLayout(new java.awt.BorderLayout(1, 1));

        panelCari1.setName("panelCari1"); // NOI18N
        panelCari1.setPreferredSize(new java.awt.Dimension(44, 43));
        panelCari1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 9));

        R3.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R3);
        R3.setSelected(true);
        R3.setText("Pulang :");
        R3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        R3.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R3.setName("R3"); // NOI18N
        R3.setPreferredSize(new java.awt.Dimension(75, 23));
        panelCari1.add(R3);

        DTPCari3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari3.setDisplayFormat("dd-MM-yyyy");
        DTPCari3.setName("DTPCari3"); // NOI18N
        DTPCari3.setOpaque(false);
        DTPCari3.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPCari3.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari3ItemStateChanged(evt);
            }
        });
        panelCari1.add(DTPCari3);

        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("s.d");
        jLabel28.setName("jLabel28"); // NOI18N
        jLabel28.setPreferredSize(new java.awt.Dimension(25, 23));
        panelCari1.add(jLabel28);

        DTPCari4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari4.setDisplayFormat("dd-MM-yyyy");
        DTPCari4.setName("DTPCari4"); // NOI18N
        DTPCari4.setOpaque(false);
        DTPCari4.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPCari4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari4ItemStateChanged(evt);
            }
        });
        panelCari1.add(DTPCari4);

        R2.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R2);
        R2.setText("Tgl.Masuk :");
        R2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        R2.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R2.setName("R2"); // NOI18N
        R2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelCari1.add(R2);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPCari1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari1ItemStateChanged(evt);
            }
        });
        DTPCari1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ssed(evt);
            }
        });
        panelCari1.add(DTPCari1);

        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel27.setText("s.d");
        jLabel27.setName("jLabel27"); // NOI18N
        jLabel27.setPreferredSize(new java.awt.Dimension(25, 23));
        panelCari1.add(jLabel27);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "22-10-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPCari2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari2DTPCari1ItemStateChanged(evt);
            }
        });
        panelCari1.add(DTPCari2);

        lblCoderNIK.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblCoderNIK.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCoderNIK.setText("Coder");
        lblCoderNIK.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblCoderNIK.setName("lblCoderNIK"); // NOI18N
        lblCoderNIK.setPreferredSize(new java.awt.Dimension(300, 16));
        panelCari1.add(lblCoderNIK);

        PanelCariUtama.add(panelCari1, java.awt.BorderLayout.PAGE_START);

        panelGlass6.setName("panelGlass6"); // NOI18N
        panelGlass6.setPreferredSize(new java.awt.Dimension(55, 55));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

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
        LCount.setPreferredSize(new java.awt.Dimension(80, 30));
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

        PanelCariUtama.add(panelGlass6, java.awt.BorderLayout.PAGE_END);

        internalFrame1.add(PanelCariUtama, java.awt.BorderLayout.PAGE_END);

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

    private void tbRanapMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbRanapMouseClicked
        if (tabMode.getRowCount() != 0) {
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbRanapMouseClicked

    private void btnOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnOperasiKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {

        } else {
            Valid.pindah(evt, BtnCari, BtnAll);
        }
    }//GEN-LAST:event_btnOperasiKeyPressed

    private void btnOperasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOperasiActionPerformed
        lihatLaporanOperasi();
    }//GEN-LAST:event_btnOperasiActionPerformed

    private void btnResumeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResumeActionPerformed
        lihatResume();
    }//GEN-LAST:event_btnResumeActionPerformed

    private void btnResumeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnResumeKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnResumeKeyPressed

    private void btnSEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSEPActionPerformed
        lihatSEP();
    }//GEN-LAST:event_btnSEPActionPerformed

    private void btnLabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabActionPerformed
        lihatHasilLab();
    }//GEN-LAST:event_btnLabActionPerformed

    private void btnLabKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnLabKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLabKeyPressed

    private void btnRadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRadActionPerformed
        lihatHasilRadiologi();
    }//GEN-LAST:event_btnRadActionPerformed

    private void btnRadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnRadKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRadKeyPressed

    private void DTPCari1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari1ItemStateChanged
        R2.setSelected(true);
    }//GEN-LAST:event_DTPCari1ItemStateChanged

    private void ssed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ssed

    }//GEN-LAST:event_ssed

    private void DTPCari2DTPCari1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari2DTPCari1ItemStateChanged
        R2.setSelected(true);

    }//GEN-LAST:event_DTPCari2DTPCari1ItemStateChanged

    private void DTPCari3ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari3ItemStateChanged
        R3.setSelected(true);
    }//GEN-LAST:event_DTPCari3ItemStateChanged

    private void DTPCari4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari4ItemStateChanged
        R3.setSelected(true);
    }//GEN-LAST:event_DTPCari4ItemStateChanged

    private void btnSPRIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSPRIActionPerformed
        lihatSPRI();
    }//GEN-LAST:event_btnSPRIActionPerformed

    private void btnSPRIKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnSPRIKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSPRIKeyPressed

    private void BtnSimpanDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanDiagnosaActionPerformed
        if (!lblNoRawat.getText().equals("")) {
            panelDiagnosa2.setRM(lblNoRawat.getText(), lblNoRM.getText(), Valid.SetTgl(tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString().substring(0, 10) + ""),
                    Valid.SetTgl(DTPCari4.getSelectedItem() + ""), "Ranap", TCari.getText().trim());
            panelDiagnosa2.simpan();
            tampilINACBG();
        }
    }//GEN-LAST:event_BtnSimpanDiagnosaActionPerformed

    private void BtnHapusDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusDiagnosaActionPerformed
        if (!lblNoRawat.getText().equals("")) {
            panelDiagnosa2.setRM(lblNoRawat.getText(), lblNoRM.getText(), Valid.SetTgl(tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString().substring(0, 10) + ""),
                    Valid.SetTgl(DTPCari4.getSelectedItem() + ""), "Ranap", TCari.getText().trim());
            panelDiagnosa2.hapus();
            tampilINACBG();
        }
    }//GEN-LAST:event_BtnHapusDiagnosaActionPerformed

    private void btnGabungKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGabungKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnGabungKeyPressed

    private void btnGabungActionPerformed(java.awt.event.ActionEvent evt) {
        // Validasi awal
        if (tbRanap.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null,
                    "Silahkan Pilih Data Yang Akan Anda Gabungkan...!!!",
                    "Peringatan!!!", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tbRanap.getValueAt(tbRanap.getSelectedRow(), 10) == null
                || tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Data SEP Belum Tersedia!!!",
                    "Peringatan!!!", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ✅ VALIDASI TAMBAHAN: Cek Nama Dokter (Kolom index 4)
        Object dokterObj = tbRanap.getValueAt(tbRanap.getSelectedRow(), 4);
        if (dokterObj == null || dokterObj.toString().trim().isEmpty() || "null".equalsIgnoreCase(dokterObj.toString())) {
            JOptionPane.showMessageDialog(null,
                    "Dokter Penanggung Jawab Tidak Ditemukan!\n\n"
                    + "Silahkan Hubungi Petugas Rawat Inap Untuk Set DPJP Pasien.",
                    "Peringatan!!!", JOptionPane.WARNING_MESSAGE);
            return; // Hentikan proses
        }

        // Konfirmasi dari user
        int confirm = JOptionPane.showConfirmDialog(null,
                "Proses ini Akan Membutuhkan Waktu,Mohon Sabar Menunggu.\nLanjutkan?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // ✅ PROGRESS DIALOG
        final JDialog progressDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Proses Gabung Berkas", true);
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Memproses Data Pasien...");

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Mohon Menunggu, Sedang Menggabungkan Berkas..."), BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);

        progressDialog.add(panel);
        progressDialog.setSize(400, 120);
        progressDialog.setLocationRelativeTo(this);
        progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            private String errorMsg = null;
            private List<String> successMessages = new ArrayList<>();

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // 🔹 RESET COUNTER
                    i = 0;

                    // 🔹 AMBIL DATA PASIEN
                    publish("Mengambil Data Pasien...");
                    kddokter = (tbRanap.getValueAt(tbRanap.getSelectedRow(), 3) != null)
                            ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 3).toString() : "";
                    nmdokter = (tbRanap.getValueAt(tbRanap.getSelectedRow(), 4) != null)
                            ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 4).toString() : "";
                    sep = (tbRanap.getValueAt(tbRanap.getSelectedRow(), 10) != null)
                            ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString()
                            : tbRanap.getValueAt(tbRanap.getSelectedRow(), 1).toString() + " "
                            + tbRanap.getValueAt(tbRanap.getSelectedRow(), 2).toString();
                    tanggal = Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString());

                    List<JasperPrint> jasperPrintList = new ArrayList<>();
                    Map<String, Object> param = new HashMap<>();
                    
                    // ================== Grouper ke E-Klaim ==================
                    publish("Mengunduh Grouper...");
                    getGrouperOptimized();
                    successMessages.add("✓ Grouper");

                    // ================== RESUME PASIEN ==================
                    publish("Generate Resume Medis...");
                    if (Sequel.cariInteger("select count(*) from resume_pasien_ranap where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateResumePasien(param, jasperPrintList);
                        successMessages.add("✓ Resume Pasien");
                    }

                    // ================== SPRI ==================
                    publish("Generate SPRI...");
                    if (Sequel.cariInteger("select count(*) from bridging_surat_pri_bpjs where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateSPRI(param, jasperPrintList);
                        successMessages.add("✓ SPRI");
                    }

                    // ================== SEP ==================
                    publish("Generate SEP...");
                    if (Sequel.cariInteger("select count(*) from bridging_sep where no_rawat=? and jnspelayanan='1'", lblNoRawat.getText()) > 0) {
                        generateSEP(param, jasperPrintList);
                        successMessages.add("✓ SEP");
                    }

                    // ================== LAB ==================
                    publish("Generate Hasil Laboratorium...");
                    if (Sequel.cariInteger("select count(*) from periksa_lab where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateHasilLab(param, jasperPrintList);
                        successMessages.add("✓ Hasil Lab");
                    }

                    // ================== RADIOLOGI ==================
                    publish("Generate Hasil Radiologi...");
                    if (Sequel.cariInteger("select count(*) from periksa_radiologi where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateHasilRadiologi(param, jasperPrintList);
                        successMessages.add("✓ Hasil Radiologi");
                    }

                    // ================== LAPORAN OPERASI ==================
                    publish("Generate Laporan Operasi...");
                    if (Sequel.cariInteger("select count(*) from laporan_operasi where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateLaporanOperasi(param, jasperPrintList);
                        successMessages.add("✓ Laporan Operasi");
                    }

                    // ================== TRIASE IGD ==================
                    publish("Generate Triase IGD...");
                    if (Sequel.cariInteger("select count(*) from data_triase_igd where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateTriaseIGD(param, jasperPrintList);
                        successMessages.add("✓ Triase IGD");
                    }

                    // ================== AWAL MEDIS IGD ==================
                    publish("Generate Awal Medis IGD...");
                    if (Sequel.cariInteger("select count(*) from penilaian_medis_igd where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateAwalMedisIGD(param, jasperPrintList);
                        successMessages.add("✓ Penilaian Medis IGD");
                    }

                    // ================== KONSULTASI MEDIK ==================
                    publish("Generate Konsultasi Medik...");
                    if (Sequel.cariInteger("select count(*) from konsultasi_medik where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateKonsultasiMedik(param, jasperPrintList);
                        successMessages.add("✓ Konsultasi Medik");
                    }

                    // ================== RESEP ==================
                    publish("Generate Resep Obat...");
                    if (Sequel.cariInteger("select count(*) from resep_obat where no_rawat=?", lblNoRawat.getText()) > 0) {
                        generateResepObat(param, jasperPrintList);
                        successMessages.add("✓ Resep Obat");
                    }

                    // ================== EXPORT PDF INTERNAL ==================
                    publish("Generate Berkas Internal...");
                    if (!jasperPrintList.isEmpty()) {
                        exportToPDF(jasperPrintList, "resume-" + sanitizeFilename(sep) + ".pdf");
                    }

                    // ================== BERKAS DIGITAL ==================
                    publish("Mengunduh Berkas Digital...");
                    if (Sequel.cariInteger("select count(*) from berkas_digital_perawatan where no_rawat=?", lblNoRawat.getText()) > 0) {
                        GabungBerkasOptimized();
                        successMessages.add("✓ Berkas Digital");
                    }

                    // ================== BILLING ==================
                    publish("Mengunduh Billing...");
                    Base64ToPDFInvoiceOptimized(sep);
                    successMessages.add("✓ Billing");

                    // ================== FINAL MERGE ==================
                    publish("Menggabungkan Semua File PDF...");
                    combinePDFOptimized();

                } catch (Exception e) {
                    errorMsg = e.getMessage();
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                // Update progress bar dengan pesan terbaru
                if (!chunks.isEmpty()) {
                    progressBar.setString(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                progressDialog.dispose();
                setCursor(Cursor.getDefaultCursor());

                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(DlgGabungBerkasKlaimRanap.this,
                            "Gagal Menggabung Berkas:\n" + errorMsg,
                            "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    StringBuilder message = new StringBuilder("✅ Gabung Berkas Sukses!\n\n");
                    message.append("File Yang Berhasil Digabung:\n");
                    for (String msg : successMessages) {
                        message.append(msg).append("\n");
                    }
                    JOptionPane.showMessageDialog(DlgGabungBerkasKlaimRanap.this,
                            message.toString(),
                            "Informasi Penggabungan", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };

        worker.execute();

        // Tampilkan progress dialog (blocking)
        progressDialog.setVisible(true);
    }

    private void generateResumePasien(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
        param.put("norawat", lblNoRawat.getText());

        String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kddokter);
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs()
                + "\nDitandatangani secara elektronik oleh " + nmdokter + "\nID " + (finger.equals("") ? kddokter : finger) + "\n" + tanggal);

        try (PreparedStatement psDokter = koneksi.prepareStatement(
                "select dpjp_ranap.kd_dokter, dokter.nm_dokter from dpjp_ranap inner join dokter on dpjp_ranap.kd_dokter = dokter.kd_dokter where dpjp_ranap.no_rawat = ? and dpjp_ranap.kd_dokter <> ?")) {

            // 1. Set parameter DULU sebelum execute
            psDokter.setString(1, lblNoRawat.getText());
            psDokter.setString(2, kddokter);

            // 2. Baru eksekusi query
            try (ResultSet rsDokter = psDokter.executeQuery()) {
                int dokterCount = 0;
                while (rsDokter.next()) {
                    dokterCount++;
                    String kd = rsDokter.getString("kd_dokter");
                    String nm = rsDokter.getString("nm_dokter");
                    String f = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kd);
                    String fingerStr = "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs()
                            + "\nDitandatangani secara elektronik oleh " + nm + "\nID " + (f.equals("") ? kd : f) + "\n" + tanggal;

                    if (dokterCount == 1) {
                        param.put("finger2", fingerStr);
                        param.put("namadokter2", nm);
                    } else if (dokterCount == 2) {
                        param.put("finger3", fingerStr);
                        param.put("namadokter3", nm);
                    }
                }
            }
        }

        param.put("ruang", tbRanap.getValueAt(tbRanap.getSelectedRow(), 5).toString());
        param.put("tanggalkeluar", Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString()));
        param.put("jamkeluar", tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString().substring(11, 19));

        jasperPrintList.add(JasperFillManager.fillReport("./report/rptLaporanResumeRanap.jasper", param, koneksi));
    }

    private void generateSPRI(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    try {
        // Setup parameter report
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
        param.put("parameter", lblNoRawat.getText());
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs()
                + "\nDitandatangani secara elektronik oleh " + nmdokter + "\nID " + kddokter + "\n" + tanggal);

        String reportPath = "./report/rptBridgingSuratPRI2.jasper";
        
        // Cek apakah file.jasper ada
        File reportFile = new File(reportPath);
        if (!reportFile.exists()) {
            System.err.println("File Report Tidak Ditemukan: " + reportFile.getAbsolutePath());
            return;
        }

        try (PreparedStatement psSPRI = koneksi.prepareStatement(
                "select bridging_surat_pri_bpjs.no_rawat, bridging_surat_pri_bpjs.no_kartu, " +
                "reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.tgl_lahir, pasien.jk, " +
                "bridging_surat_pri_bpjs.diagnosa, bridging_surat_pri_bpjs.tgl_surat, " +
                "bridging_surat_pri_bpjs.no_surat, bridging_surat_pri_bpjs.tgl_rencana, " +
                "bridging_surat_pri_bpjs.kd_dokter_bpjs, bridging_surat_pri_bpjs.nm_dokter_bpjs, " +
                "bridging_surat_pri_bpjs.kd_poli_bpjs, bridging_surat_pri_bpjs.nm_poli_bpjs " +
                "from reg_periksa " +
                "inner join bridging_surat_pri_bpjs on bridging_surat_pri_bpjs.no_rawat=reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "where bridging_surat_pri_bpjs.no_rawat=?")) {
            
            psSPRI.setString(1, lblNoRawat.getText());
            
            try (ResultSet rsSPRI = psSPRI.executeQuery()) {
                // ✅ JANGAN panggil rsSPRI.next() di sini!
                // Biarkan JRResultSetDataSource yang handle iterasi
                JRDataSource dataSource = new JRResultSetDataSource(rsSPRI);
                
                JasperPrint jasperPrint = JasperFillManager.fillReport(
                        reportPath, 
                        param, 
                        dataSource
                );
                
                // Opsional: cek apakah data kosong
                if (jasperPrint.getPages().isEmpty()) {
                    System.out.println("Report Ter-Generate Tapi Tidak Ada Halaman (Data Kosong)");
                }
                
                jasperPrintList.add(jasperPrint);
            }
        }
        
    } catch (JRException e) {
        System.err.println("JasperReports Error: " + e.getMessage());
        e.printStackTrace();
        throw e;
    } catch (SQLException e) {
        System.err.println("Database Error: " + e.getMessage());
        e.printStackTrace();
        throw e;
    }
}

    private void generateSEP(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("prb", Sequel.cariIsi("select bpjs_prb.prb from bpjs_prb where bpjs_prb.no_sep=?", sep));
        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
        param.put("parameter", sep);

        jasperPrintList.add(JasperFillManager.fillReport("./report/rptBridgingSEP2.jasper", param, koneksi));
    }

    private void generateHasilLab(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    // 1. DECLARE PreparedStatement dulu
    try (PreparedStatement pslab = koneksi.prepareStatement(
            "select no_rawat,tgl_periksa,jam from periksa_lab where no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)")) {
        
        // 2. SET parameter
        pslab.setString(1, lblNoRawat.getText());
        
        // 3. BARU eksekusi & proses ResultSet
        try (ResultSet rslab = pslab.executeQuery()) {
            while (rslab.next()) {
                // Nested PreparedStatement ps4
                try (PreparedStatement ps4 = koneksi.prepareStatement(
                        "select periksa_lab.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.umur,petugas.nama,DATE_FORMAT(periksa_lab.tgl_periksa,'%d-%m-%Y') as tgl_periksa,periksa_lab.jam,periksa_lab.nip,periksa_lab.dokter_perujuk,periksa_lab.kd_dokter,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat,dokter.nm_dokter,DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') as lahir from periksa_lab inner join reg_periksa inner join pasien inner join petugas inner join dokter inner join kelurahan inner join kecamatan inner join kabupaten on periksa_lab.no_rawat=reg_periksa.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and periksa_lab.nip=petugas.nip and periksa_lab.kd_dokter=dokter.kd_dokter and pasien.kd_kel=kelurahan.kd_kel and pasien.kd_kec=kecamatan.kd_kec and pasien.kd_kab=kabupaten.kd_kab where periksa_lab.kategori='PK' and periksa_lab.tgl_periksa=? and periksa_lab.jam=? and periksa_lab.no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)")) {
                    
                    ps4.setString(1, rslab.getString("tgl_periksa"));
                    ps4.setString(2, rslab.getString("jam"));
                    ps4.setString(3, rslab.getString("no_rawat"));
                    
                    try (ResultSet rs = ps4.executeQuery()) {
                        while (rs.next()) {
                            String kamar = Sequel.cariIsi("select ifnull(kamar_inap.kd_kamar,'') from kamar_inap where kamar_inap.no_rawat=? order by kamar_inap.tgl_masuk desc limit 1", rs.getString("no_rawat"));
                            String namakamar;

                            if (!kamar.equals("")) {
                                namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal where kamar.kd_kamar=?", kamar);
                                kamar = "Kamar";
                            } else {
                                kamar = "Poli";
                                namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli where reg_periksa.no_rawat=?", rs.getString("no_rawat"));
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

                            String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("kd_dokter"));
                            param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nm_dokter") + "\nID " + (finger.equals("") ? rs.getString("kd_dokter") : finger) + "\n" + rs.getString("tgl_periksa"));

                            finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nip"));
                            param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nip") : finger) + "\n" + rs.getString("tgl_periksa"));

                            Sequel.queryu("delete from temporary_lab");
                            processDetailLab(rs, param);

                            param.put("namars", akses.getnamars());
                            param.put("alamatrs", akses.getalamatrs());
                            param.put("kotars", akses.getkabupatenrs());
                            param.put("propinsirs", akses.getpropinsirs());
                            param.put("kontakrs", akses.getkontakrs());
                            param.put("emailrs", akses.getemailrs());
                            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                            // Nested PreparedStatement pspermintaan
                            try (PreparedStatement pspermintaan = koneksi.prepareStatement(
                                    "select noorder,DATE_FORMAT(tgl_permintaan,'%d-%m-%Y') as tgl_permintaan,jam_permintaan,diagnosa_klinis from permintaan_lab where no_rawat=? and tgl_hasil=? and jam_hasil=?")) {
                                
                                pspermintaan.setString(1, rs.getString("no_rawat"));
                                pspermintaan.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
                                pspermintaan.setString(3, rs.getString("jam"));
                                
                                try (ResultSet rspermintaan = pspermintaan.executeQuery()) {
                                    if (rspermintaan.next()) {
                                        param.put("nopermintaan", rspermintaan.getString("noorder"));
                                        param.put("tanggalpermintaan", rspermintaan.getString("tgl_permintaan"));
                                        param.put("jampermintaan", rspermintaan.getString("jam_permintaan"));
                                        param.put("indikasiklinis", rspermintaan.getString("diagnosa_klinis"));
                                        jasperPrintList.add(JasperFillManager.fillReport("./report/rptPeriksaLabPermintaan.jasper", param, koneksi));
                                    } else {
                                        jasperPrintList.add(JasperFillManager.fillReport("./report/rptPeriksaLab.jasper", param, koneksi));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

    private void processDetailLab(ResultSet rs, Map<String, Object> param) throws Exception {
    // 1. PreparedStatement ps2
    try (PreparedStatement ps2 = koneksi.prepareStatement(
            "select jns_perawatan_lab.kd_jenis_prw,jns_perawatan_lab.nm_perawatan,periksa_lab.biaya from periksa_lab inner join jns_perawatan_lab on periksa_lab.kd_jenis_prw=jns_perawatan_lab.kd_jenis_prw where periksa_lab.kategori='PK' and periksa_lab.no_rawat=? and periksa_lab.tgl_periksa=? and periksa_lab.jam=?")) {
        
        ps2.setString(1, rs.getString("no_rawat"));
        ps2.setString(2, Valid.SetTgl(rs.getString("tgl_periksa")));
        ps2.setString(3, rs.getString("jam"));
        
        try (ResultSet rs2 = ps2.executeQuery()) {
            while (rs2.next()) {
                Sequel.menyimpan("temporary_lab", "'0','" + rs2.getString("nm_perawatan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");

                // 2. Nested PreparedStatement ps3
                try (PreparedStatement ps3 = koneksi.prepareStatement(
                        "select template_laboratorium.Pemeriksaan, detail_periksa_lab.nilai,template_laboratorium.satuan,detail_periksa_lab.nilai_rujukan,detail_periksa_lab.biaya_item,detail_periksa_lab.keterangan,detail_periksa_lab.kd_jenis_prw from detail_periksa_lab inner join template_laboratorium on detail_periksa_lab.id_template=template_laboratorium.id_template where detail_periksa_lab.no_rawat=? and detail_periksa_lab.kd_jenis_prw=? and detail_periksa_lab.tgl_periksa=? and detail_periksa_lab.jam=? order by template_laboratorium.urut")) {
                    
                    ps3.setString(1, rs.getString("no_rawat"));
                    ps3.setString(2, rs2.getString("kd_jenis_prw"));
                    ps3.setString(3, Valid.SetTgl(rs.getString("tgl_periksa")));
                    ps3.setString(4, rs.getString("jam"));
                    
                    try (ResultSet rs3 = ps3.executeQuery()) {
                        while (rs3.next()) {
                            Sequel.menyimpan("temporary_lab", "'0','  " + rs3.getString("Pemeriksaan") + "','" + rs3.getString("nilai").replaceAll("'", "`") + "','" + rs3.getString("satuan") + "','" + rs3.getString("nilai_rujukan") + "','" + rs3.getString("keterangan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", "Data User");
                        }
                    }
                }
            }
        }
    }
}

    private void generateHasilRadiologi(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    String pemeriksaan = "";
    String kdpenjab = "";
    String kdpetugas = "";

    // ✅ 1. psrad: DECLARE dulu
    try (PreparedStatement psrad = koneksi.prepareStatement("select no_rawat,tgl_periksa,jam from periksa_radiologi where no_rawat=?")) {
        
        // ✅ SET parameter
        psrad.setString(1, lblNoRawat.getText());
        
        // ✅ BARU eksekusi
        try (ResultSet rsrad = psrad.executeQuery()) {
            while (rsrad.next()) {
                
                // ✅ 2. ps2: DECLARE dulu
                try (PreparedStatement ps2 = koneksi.prepareStatement(
                        "select jns_perawatan_radiologi.kd_jenis_prw,jns_perawatan_radiologi.nm_perawatan,periksa_radiologi.biaya,periksa_radiologi.kd_dokter,periksa_radiologi.nip,periksa_radiologi.proyeksi,periksa_radiologi.kV,periksa_radiologi.mAS,periksa_radiologi.FFD,periksa_radiologi.BSF,periksa_radiologi.inak,periksa_radiologi.jml_penyinaran,periksa_radiologi.dosis from periksa_radiologi inner join jns_perawatan_radiologi on periksa_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw where periksa_radiologi.no_rawat=? and periksa_radiologi.tgl_periksa=? and periksa_radiologi.jam=?")) {
                    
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

                String kamar = Sequel.cariIsi("select ifnull(kd_kamar,'') from kamar_inap where no_rawat=? order by tgl_masuk desc limit 1", lblNoRawat.getText());
                String namakamar;

                if (!kamar.equals("")) {
                    namakamar = kamar + ", " + Sequel.cariIsi("select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal where kamar.kd_kamar=?", kamar);
                    kamar = "Kamar";
                } else {
                    kamar = "Poli";
                    namakamar = Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli where reg_periksa.no_rawat=?", lblNoRawat.getText());
                }

                // ✅ 3. ps5: DECLARE dulu
                String hasilRadiologi = "";
                try (PreparedStatement ps5 = koneksi.prepareStatement("select hasil_radiologi.hasil from hasil_radiologi where hasil_radiologi.no_rawat=? and hasil_radiologi.tgl_periksa=? and hasil_radiologi.jam=?")) {
                    
                    ps5.setString(1, rsrad.getString("no_rawat"));
                    ps5.setString(2, rsrad.getString("tgl_periksa"));
                    ps5.setString(3, rsrad.getString("jam"));
                    
                    try (ResultSet rs5 = ps5.executeQuery()) {
                        if (rs5.next()) {
                            hasilRadiologi = rs5.getString("hasil");
                        }
                    }
                }

                // ✅ Update UI hanya sekali di akhir via EDT
                final String finalHasil = hasilRadiologi;
                final String namaPetugas = Sequel.cariIsi("select petugas.nama from periksa_radiologi inner join petugas on petugas.nip=periksa_radiologi.nip where periksa_radiologi.no_rawat=?", rsrad.getString("no_rawat"));

                SwingUtilities.invokeLater(() -> {
                    HasilPeriksa.setText(finalHasil);
                    Petugas.setText(namaPetugas);
                });

                param.put("noperiksa", lblNoRawat.getText());
                param.put("norm", lblNoRM.getText());
                param.put("namapasien", Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=?", lblNoRM.getText()));
                param.put("jkel", Sequel.cariIsi("select pasien.jk from pasien where pasien.no_rkm_medis=?", lblNoRM.getText()));
                param.put("umur", Sequel.cariIsi("select pasien.umur from pasien where pasien.no_rkm_medis=?", lblNoRM.getText()));
                param.put("lahir", Sequel.cariIsi("select DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') from pasien where pasien.no_rkm_medis=?", lblNoRM.getText()));
                param.put("pengirim", Sequel.cariIsi("select nm_dokter from periksa_radiologi inner join dokter on dokter.kd_dokter=periksa_radiologi.dokter_perujuk where periksa_radiologi.no_rawat=?", lblNoRawat.getText()));
                param.put("tanggal", rsrad.getString("tgl_periksa"));
                param.put("penjab", Sequel.cariIsi("select dokter.nm_dokter from periksa_radiologi inner join dokter on dokter.kd_dokter=periksa_radiologi.kd_dokter where periksa_radiologi.no_rawat=?", lblNoRawat.getText()));
                param.put("petugas", namaPetugas);
                param.put("alamat", Sequel.cariIsi("select pasien.alamat from pasien where pasien.no_rkm_medis=?", lblNoRM.getText()));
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
                param.put("hasil", hasilRadiologi);
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpenjab);
                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + namaPetugas + "\nID " + (finger.equals("") ? kdpenjab : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));

                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kdpetugas);
                param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + namaPetugas + "\nID " + (finger.equals("") ? kdpetugas : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));

                jasperPrintList.add(JasperFillManager.fillReport("./report/rptPeriksaRadiologi.jasper", param, koneksi));
            }
        }
    }
}

    private void generateLaporanOperasi(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    // ✅ Validasi selected row
    int selectedRow = tbRanap.getSelectedRow();
    if (selectedRow < 0) {
        JOptionPane.showMessageDialog(null, "Pilih Data Pasien Terlebih Dahulu!");
        return;
    }

    String tgloperasi = Sequel.cariIsi("select tgl_operasi from operasi where no_rawat=?", lblNoRawat.getText());
    param.put("namars", akses.getnamars());
    param.put("alamatrs", akses.getalamatrs());
    param.put("kotars", akses.getkabupatenrs());
    param.put("propinsirs", akses.getpropinsirs());
    param.put("kontakrs", akses.getkontakrs());
    param.put("emailrs", akses.getemailrs());
    param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
    param.put("norawat", tbRanap.getValueAt(selectedRow, 0)); // ✅ gunakan selectedRow yang sudah divalidasi
    param.put("tanggaloperasi", tgloperasi);

    // ✅ Ambil kodeoperator dengan PreparedStatement manual (aman untuk multi-parameter)
    String kodeoperator = "";
    try (PreparedStatement psOp = koneksi.prepareStatement(
            "select operasi.operator1 from operasi where operasi.no_rawat=? and tgl_operasi=?")) {
        psOp.setString(1, lblNoRawat.getText());
        psOp.setString(2, tgloperasi);
        try (ResultSet rsOp = psOp.executeQuery()) {
            if (rsOp.next()) {
                kodeoperator = rsOp.getString("operator1");
            }
        }
    }
    
    // Validasi kodeoperator tidak kosong sebelum dipakai di query finger
    String fingerId = "";
    if (kodeoperator != null && !kodeoperator.isEmpty()) {
        String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kodeoperator);
        fingerId = finger.equals("") ? kodeoperator : finger;
    } else {
        fingerId = kodeoperator;
    }
    
    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + nmdokter + "\nID " + fingerId + "\n" + Valid.SetTgl3(tgloperasi));

    // ✅ DECLARE PreparedStatement dulu
    try (PreparedStatement ps = koneksi.prepareStatement(
            "select no_rawat, tgl_perawatan, jam_rawat, suhu_tubuh, tensi, nadi, respirasi, tinggi, berat, gcs, keluhan, pemeriksaan, alergi, rtl, penilaian from pemeriksaan_ranap where no_rawat=? order by tgl_perawatan, jam_rawat desc limit 1")) {
        
        // ✅ SET parameter DULU
        ps.setString(1, lblNoRawat.getText());
        
        // ✅ BARU eksekusi & proses ResultSet
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                param.put("tgl_perawatan", rs.getDate("tgl_perawatan"));
                param.put("jam_rawat", rs.getString("jam_rawat"));
                param.put("alergi", rs.getString("alergi"));
                param.put("keluhan", rs.getString("keluhan"));
                param.put("pemeriksaan", rs.getString("pemeriksaan"));
                param.put("penilaian", rs.getString("penilaian"));
                param.put("rtl", rs.getString("rtl"));
                param.put("ruang", Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1", rs.getString("no_rawat")));
                param.put("suhu_tubuh", rs.getString("suhu_tubuh"));
                param.put("tensi", rs.getString("tensi"));
                param.put("tinggi", rs.getString("tinggi"));
                param.put("berat", rs.getString("berat"));
                param.put("nadi", rs.getString("nadi"));
                param.put("respirasi", rs.getString("respirasi"));
                param.put("gcs", rs.getString("gcs"));
            }
        }
    }

    jasperPrintList.add(JasperFillManager.fillReport("./report/rptLaporanOperasi.jasper", param, koneksi));
}

    private void generateTriaseIGD(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    param.put("namars", akses.getnamars());
    param.put("alamatrs", akses.getalamatrs());
    param.put("kotars", akses.getkabupatenrs());
    param.put("propinsirs", akses.getpropinsirs());
    param.put("kontakrs", akses.getkontakrs());
    param.put("emailrs", akses.getemailrs());
    param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

    // ✅ 1. ps: DECLARE dulu
    try (PreparedStatement ps = koneksi.prepareStatement(
            "select data_triase_igdprimer.keluhan_utama,data_triase_igdprimer.kebutuhan_khusus,data_triase_igdprimer.catatan,data_triase_igdprimer.plan,data_triase_igdprimer.tanggaltriase,data_triase_igdprimer.nik,data_triase_igd.tekanan_darah,data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan,data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdprimer inner join data_triase_igd inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on data_triase_igd.no_rawat=data_triase_igdprimer.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdprimer.nik and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?")) {
        
        ps.setString(1, lblNoRawat.getText());
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                setupTriaseParams(param, rs);

                for (int skala = 1; skala <= 1; skala++) {
                    Sequel.queryu("TRUNCATE TABLE temporary");
                    processTriaseSkala(skala, lblNoRawat.getText());
                    jasperPrintList.add(JasperFillManager.fillReport("./report/rptLembarTriaseSkala" + skala + ".jasper", param, koneksi));
                }
            } else {
                // ✅ 2. ps1: DECLARE dulu (blok else)
                try (PreparedStatement ps1 = koneksi.prepareStatement(
                        "select data_triase_igdsekunder.anamnesa_singkat,data_triase_igdsekunder.catatan,data_triase_igdsekunder.plan,data_triase_igdsekunder.tanggaltriase,data_triase_igdsekunder.nik,data_triase_igd.tekanan_darah,data_triase_igd.nadi,data_triase_igd.pernapasan,data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri,data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan,data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus from data_triase_igdsekunder inner join data_triase_igd inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on data_triase_igd.no_rawat=data_triase_igdsekunder.no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=data_triase_igdsekunder.nik and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus where data_triase_igd.no_rawat=?")) {
                    
                    ps1.setString(1, lblNoRawat.getText());
                    
                    try (ResultSet rs1 = ps1.executeQuery()) {
                        if (rs1.next()) {
                            setupTriaseParamsSekunder(param, rs1);

                            for (int skala = 3; skala <= 3; skala++) {
                                Sequel.queryu("TRUNCATE TABLE temporary");
                                processTriaseSkala(skala, lblNoRawat.getText());
                                jasperPrintList.add(JasperFillManager.fillReport("./report/rptLembarTriaseSkala" + skala + ".jasper", param, koneksi));
                            }
                        }
                    }
                }
            }
        }
    }
}

    private void setupTriaseParams(Map<String, Object> param, ResultSet rs) throws Exception {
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
    }

    private void setupTriaseParamsSekunder(Map<String, Object> param, ResultSet rs) throws Exception {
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

        String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("nik"));
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nama") + "\nID " + (finger.equals("") ? rs.getString("nik") : finger) + "\n" + Valid.SetTgl3(rs.getString("tanggaltriase")));
    }

    private void processTriaseSkala(int skala, String noRawat) throws Exception {
    String tableName = "data_triase_igddetail_skala" + skala;
    String scaleName = "master_triase_skala" + skala;

    // ✅ 3. ps6: DECLARE dulu
    try (PreparedStatement ps6 = koneksi.prepareStatement(
            "SELECT master_triase_pemeriksaan.kode_pemeriksaan, master_triase_pemeriksaan.nama_pemeriksaan FROM master_triase_pemeriksaan INNER JOIN " + scaleName + " ON master_triase_pemeriksaan.kode_pemeriksaan = " + scaleName + ".kode_pemeriksaan INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " WHERE " + tableName + ".no_rawat = ? GROUP BY master_triase_pemeriksaan.kode_pemeriksaan ORDER BY master_triase_pemeriksaan.kode_pemeriksaan")) {
        
        ps6.setString(1, noRawat);
        
        try (ResultSet rs6 = ps6.executeQuery()) {
            while (rs6.next()) {
                StringBuilder datatriase = new StringBuilder();

                // ✅ 4. ps7: DECLARE dulu (nested)
                try (PreparedStatement ps7 = koneksi.prepareStatement(
                        "SELECT " + scaleName + ".pengkajian_skala" + skala + " FROM " + scaleName + " INNER JOIN " + tableName + " ON " + scaleName + ".kode_skala" + skala + " = " + tableName + ".kode_skala" + skala + " WHERE " + scaleName + ".kode_pemeriksaan = ? AND " + tableName + ".no_rawat = ? ORDER BY " + tableName + ".kode_skala" + skala)) {
                    
                    ps7.setString(1, rs6.getString("kode_pemeriksaan"));
                    ps7.setString(2, noRawat);
                    
                    try (ResultSet rs7 = ps7.executeQuery()) {
                        while (rs7.next()) {
                            if (datatriase.length() > 0) {
                                datatriase.append(", ");
                            }
                            datatriase.append(rs7.getString("pengkajian_skala" + skala));
                        }
                    }
                }

                Sequel.menyimpan2("temporary", "'1','" + rs6.getString("nama_pemeriksaan") + "','" + datatriase.toString() + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + akses.getalamatip() + "'", "Transaksi");
            }
        }
    }
}
        
    private void generateAwalMedisIGD(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    param.put("namars", akses.getnamars());
    param.put("alamatrs", akses.getalamatrs());
    param.put("kotars", akses.getkabupatenrs());
    param.put("propinsirs", akses.getpropinsirs());
    param.put("kontakrs", akses.getkontakrs());
    param.put("emailrs", akses.getemailrs());
    param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
    param.put("norawat", lblNoRawat.getText());

    try {
        param.put("lokalis", getClass().getResource("/picture/semua.png").openStream());
    } catch (Exception e) {
        // Ignore jika gambar tidak ditemukan
    }

    // ✅ Query dengan WHERE parameterized
    String query = "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien," +
                   "if(pasien.jk='L','Laki-Laki','Perempuan') as jk,pasien.tgl_lahir," +
                   "penilaian_medis_igd.tanggal,penilaian_medis_igd.kd_dokter," +
                   "COALESCE(penilaian_medis_igd.anamnesis,'') as anamnesis," +
                   "COALESCE(penilaian_medis_igd.hubungan,'') as hubungan," +
                   "penilaian_medis_igd.keluhan_utama,penilaian_medis_igd.rps," +
                   "penilaian_medis_igd.rpk,penilaian_medis_igd.rpd,penilaian_medis_igd.rpo," +
                   "penilaian_medis_igd.alergi,penilaian_medis_igd.keadaan," +
                   "penilaian_medis_igd.gcs,penilaian_medis_igd.kesadaran," +
                   "penilaian_medis_igd.td,penilaian_medis_igd.nadi,penilaian_medis_igd.rr," +
                   "penilaian_medis_igd.suhu,penilaian_medis_igd.spo,penilaian_medis_igd.bb," +
                   "penilaian_medis_igd.tb,penilaian_medis_igd.kepala,penilaian_medis_igd.mata," +
                   "penilaian_medis_igd.gigi,penilaian_medis_igd.leher,penilaian_medis_igd.thoraks," +
                   "penilaian_medis_igd.abdomen,penilaian_medis_igd.ekstremitas," +
                   "penilaian_medis_igd.genital,penilaian_medis_igd.ket_fisik," +
                   "penilaian_medis_igd.ket_lokalis,penilaian_medis_igd.ekg," +
                   "penilaian_medis_igd.rad,penilaian_medis_igd.lab," +
                   "penilaian_medis_igd.diagnosis,penilaian_medis_igd.tata,dokter.nm_dokter " +
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                   "inner join penilaian_medis_igd on reg_periksa.no_rawat=penilaian_medis_igd.no_rawat " +
                   "inner join dokter on penilaian_medis_igd.kd_dokter=dokter.kd_dokter " +
                   "where penilaian_medis_igd.no_rawat=?";

    // ✅ Eksekusi query dengan filter, lalu bungkus ke JRResultSetDataSource
    try (PreparedStatement ps = koneksi.prepareStatement(query)) {
        ps.setString(1, lblNoRawat.getText());
        jasperPrintList.add(JasperFillManager.fillReport(
            "./report/rptCetakPenilaianAwalMedisIGD.jasper", 
            param, 
            new JRResultSetDataSource(ps.executeQuery())  // ✅ Data sudah difilter!
        ));
    }
}

    private void generateKonsultasiMedik(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());

        String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString());
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 11).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString()));

        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 12).toString());
        param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 13).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 12).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 16).toString()));

        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

        jasperPrintList.add(JasperFillManager.fillReport("./report/rptDokumentasiKonsultasiMedik.jasper", param, koneksi));
    }

    private void generateResepObat(Map<String, Object> param, List<JasperPrint> jasperPrintList) throws Exception {
    // ✅ Validasi: pastikan ada baris yang dipilih
    int selectedRow = tbRanap.getSelectedRow();
    if (selectedRow < 0) {
        JOptionPane.showMessageDialog(null, "Pilih data pasien terlebih dahulu!");
        return;
    }
    
    String KdDokter = tbRanap.getValueAt(selectedRow, 3).toString();
    String NmDokter = tbRanap.getValueAt(selectedRow, 4).toString();

    // ✅ 1. psResep: DECLARE dulu
    try (PreparedStatement psResep = koneksi.prepareStatement("SELECT no_resep FROM resep_obat WHERE no_rawat=? ORDER BY tgl_perawatan, jam")) {
        
        psResep.setString(1, lblNoRawat.getText());
        
        try (ResultSet rsResep = psResep.executeQuery()) {
            while (rsResep.next()) {
                String NoResep = rsResep.getString("no_resep");

                Sequel.queryu("DELETE FROM temporary_resep WHERE temp37='" + akses.getalamatip() + "'");

                int itemCount = 0;

                // ✅ 2. Resep Biasa: ps - DECLARE dulu
                try (PreparedStatement ps = koneksi.prepareStatement(
                        "select databarang.nama_brng,aturan_pakai.aturan,detail_pemberian_obat.jml,kodesatuan.satuan from resep_obat inner join reg_periksa inner join aturan_pakai inner join databarang inner join detail_pemberian_obat inner join kodesatuan on resep_obat.no_rawat=reg_periksa.no_rawat and databarang.kode_brng=aturan_pakai.kode_brng and detail_pemberian_obat.kode_brng=databarang.kode_brng and resep_obat.no_rawat=aturan_pakai.no_rawat and resep_obat.tgl_perawatan=aturan_pakai.tgl_perawatan and resep_obat.jam=aturan_pakai.jam and resep_obat.no_rawat=detail_pemberian_obat.no_rawat and resep_obat.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and resep_obat.jam=detail_pemberian_obat.jam and kodesatuan.kode_sat=databarang.kode_sat where resep_obat.no_rawat=? and resep_obat.no_resep=? and aturan_pakai.aturan<>''")) {
                    
                    ps.setString(1, lblNoRawat.getText());
                    ps.setString(2, NoResep);
                    
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Sequel.menyimpan("temporary_resep", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                                    38, new String[]{
                                        "" + itemCount, rs.getString("nama_brng"), rs.getString("aturan"), rs.getString("jml"), rs.getString("satuan"),
                                        "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", akses.getalamatip()
                                    });
                            itemCount++;
                        }
                    }
                }

                // ✅ 3. Resep Racikan: psracikan - DECLARE dulu
                try (PreparedStatement psracikan = koneksi.prepareStatement(
                        "select obat_racikan.no_racik,obat_racikan.nama_racik,obat_racikan.tgl_perawatan,obat_racikan.jam,obat_racikan.no_rawat,obat_racikan.aturan_pakai,obat_racikan.jml_dr,metode_racik.nm_racik from resep_obat inner join reg_periksa inner join obat_racikan inner join metode_racik on resep_obat.no_rawat=reg_periksa.no_rawat and obat_racikan.kd_racik=metode_racik.kd_racik and resep_obat.no_rawat=obat_racikan.no_rawat and resep_obat.tgl_perawatan=obat_racikan.tgl_perawatan and resep_obat.jam=obat_racikan.jam where resep_obat.no_rawat=? and resep_obat.no_resep=?")) {
                    
                    psracikan.setString(1, lblNoRawat.getText());
                    psracikan.setString(2, NoResep);
                    
                    try (ResultSet rsracikan = psracikan.executeQuery()) {
                        while (rsracikan.next()) {
                            StringBuilder rincianobat = new StringBuilder();

                            // ✅ 4. ps2 (nested): DECLARE dulu
                            try (PreparedStatement ps2 = koneksi.prepareStatement(
                                    "select databarang.nama_brng,detail_pemberian_obat.jml from detail_pemberian_obat inner join databarang inner join detail_obat_racikan on detail_pemberian_obat.kode_brng=databarang.kode_brng and detail_pemberian_obat.kode_brng=detail_obat_racikan.kode_brng and detail_pemberian_obat.tgl_perawatan=detail_obat_racikan.tgl_perawatan and detail_pemberian_obat.jam=detail_obat_racikan.jam and detail_pemberian_obat.no_rawat=detail_obat_racikan.no_rawat where detail_pemberian_obat.tgl_perawatan=? and detail_pemberian_obat.jam=? and detail_pemberian_obat.no_rawat=? and detail_obat_racikan.no_racik=? order by databarang.kode_brng")) {
                                
                                ps2.setString(1, rsracikan.getString("tgl_perawatan"));
                                ps2.setString(2, rsracikan.getString("jam"));
                                ps2.setString(3, rsracikan.getString("no_rawat"));
                                ps2.setString(4, rsracikan.getString("no_racik"));
                                
                                try (ResultSet rs2 = ps2.executeQuery()) {
                                    while (rs2.next()) {
                                        if (rincianobat.length() > 0) {
                                            rincianobat.append(",");
                                        }
                                        rincianobat.append(rs2.getString("nama_brng")).append(" ").append(rs2.getString("jml"));
                                    }
                                }
                            }

                            Sequel.menyimpan("temporary_resep", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                                    38, new String[]{
                                        "" + itemCount, rsracikan.getString("nama_racik") + " (" + rincianobat.toString() + ")", rsracikan.getString("aturan_pakai"),
                                        rsracikan.getString("jml_dr"), rsracikan.getString("nm_racik"),
                                        "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", akses.getalamatip()
                                    });
                            itemCount++;
                        }
                    }
                }

                // Generate Report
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

                String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", KdDokter);
                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs()
                        + "\nDitandatangani secara elektronik oleh " + NmDokter + "\nID " + (finger.equals("") ? KdDokter : finger) + "\n" + tanggal);
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                jasperPrintList.add(JasperFillManager.fillReport("./report/rptLembarObat2.jasper", param, koneksi));

                Sequel.queryu("TRUNCATE TABLE temporary_resep");
            }
        }
    }
}
    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void btnBillingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBillingActionPerformed
        tampilInvoice();// TODO add your handling code here:
    }//GEN-LAST:event_btnBillingActionPerformed

    private void btnBillingKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnBillingKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBillingKeyPressed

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

    private void btnKonsulActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKonsulActionPerformed
        btnKonsul();
    }//GEN-LAST:event_btnKonsulActionPerformed

    private void btnKonsulKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnKonsulKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnKonsulKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgGabungBerkasKlaimRanap dialog = new DlgGabungBerkasKlaimRanap(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
    
             private void menuSetPJPActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tbRanap.getSelectedRow();
        if (row != -1) {
            // Ambil data aman (cegah NPE)
            String noRawat = getValueSafe(row, 0); // Kolom 0: No. Rawat
            String noRM = getValueSafe(row, 1); // Kolom 1: No.RM
            String namaPasien = getValueSafe(row, 2); // Kolom 2: Pasien
            String tglRawat = getValueSafe(row, 8); // Kolom 8: Tgl Masuk

            // Validasi: tolak jika yang diklik adalah baris anak/gabungan
            if (noRawat.isEmpty() || noRawat.equals("null")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Silahkan Pilih Baris Utama Pasien.",
                        "Peringatan!!!", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Panggil DlgDpjp
            DlgDpjp dlg = new DlgDpjp(
                    (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);

            // 1. Tampilkan di Tengah
            dlg.setLocationRelativeTo(this);

            // 2. Perkecil Ukuran
            dlg.setSize(1000, 400);

            // 3. Auto-Fill Data ke Form DlgDpjp (Nama variabel disesuaikan: TNoRw & Tanggal)
            setTextToComponent(dlg, "TNoRw", noRawat);
            setTextToComponent(dlg, "TNoRM", noRM);
            setTextToComponent(dlg, "TPasien", namaPasien);

            // Format tanggal hanya yyyy-MM-dd
            String tglFormat = (tglRawat.length() > 10) ? tglRawat.substring(0, 10) : tglRawat;
            setTextToComponent(dlg, "Tanggal", tglFormat);

            // Tampilkan Dialog
            dlg.setVisible(true);

            // 4. Refresh Tabel setelah dialog ditutup
            tampilkasir();

            // Kembalikan seleksi & update panel kanan
            if (row >= 0 && row < tbRanap.getRowCount()) {
                tbRanap.setRowSelectionInterval(row, row);
                getData();
            }
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Silahkan Pilih Data Pasien Terlebih Dahulu.");
        }
    }

    // Helper 1: Konversi aman dari Object ke String (cegah NPE saat getValueAt)
    private String getValueSafe(int row, int col) {
        Object val = tbRanap.getValueAt(row, col);
        return (val != null) ? val.toString().trim() : "";
    }

    // Helper 2: Isi komponen di dialog lain via Reflection (tanpa ubah DlgDpjp.java)
    private void setTextToComponent(Object dialogInstance, String variableName, String text) {
        try {
            java.lang.reflect.Field field = dialogInstance.getClass().getDeclaredField(variableName);
            field.setAccessible(true); // Bypass private/protected access
            Object component = field.get(dialogInstance);

            if (component instanceof javax.swing.JTextField) {
                ((javax.swing.JTextField) component).setText(text);
            } else if (component instanceof javax.swing.JTextArea) {
                ((javax.swing.JTextArea) component).setText(text);
            }
        } catch (Exception e) {
            // Silently ignore jika nama variabel tidak ditemukan, tidak mengganggu program
        }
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
    private widget.Tanggal DTPCari3;
    private widget.Tanggal DTPCari4;
    private widget.PanelBiasa FormMenu1;
    private widget.TextArea HasilPeriksa;
    private widget.Label LCount;
    private widget.TextBox Nota;
    private widget.PanelBiasa PanelBerkas;
    private javax.swing.JPanel PanelCariUtama;
    private widget.PanelBiasa PanelINACBG;
    private widget.PanelBiasa PanelPasien;
    private widget.TextBox Petugas;
    private widget.RadioButton R2;
    private widget.RadioButton R3;
    private widget.ScrollPane Scroll1;
    private widget.TextBox TCari;
    private widget.Button btnAwalMedis;
    private widget.Button btnBilling;
    private widget.Button btnGabung;
    private widget.Button btnKonsul;
    private widget.Button btnLab;
    private widget.Button btnOperasi;
    private widget.Button btnRad;
    private widget.Button btnResume;
    private widget.Button btnSEP;
    private widget.Button btnSPRI;
    private widget.Button btnTriase;
    private javax.swing.ButtonGroup buttonGroup1;
    private widget.InternalFrame internalFrame1;
    private javax.swing.JLabel jLabel1;
    private widget.Label jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private javax.swing.JLabel jLabel2;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
    private widget.Label jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private widget.Label jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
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
    private javax.swing.JLabel lblDiagnosa2;
    private javax.swing.JLabel lblDiagnosa3;
    private javax.swing.JLabel lblDiagnosa4;
    private javax.swing.JLabel lblDiagnosa5;
    private widget.Label lblNamaPasien;
    private widget.Label lblNoRM;
    private widget.Label lblNoRawat;
    private javax.swing.JLabel lblProsedur1;
    private javax.swing.JLabel lblProsedur2;
    private javax.swing.JLabel lblProsedur3;
    private javax.swing.JLabel lblProsedur4;
    private widget.panelisi panelCari1;
    private laporan.PanelDiagnosa panelDiagnosa2;
    private widget.panelisi panelGlass6;
    private widget.panelisi panelInacbg;
    private widget.panelisi panelInvoices;
    private widget.Table tbRanap;
    // End of variables declaration//GEN-END:variables

    private void tampilkasir() {
        if (R2.isSelected() == true) {
            kmr = " kamar_inap.tgl_masuk between '" + Valid.SetTgl(DTPCari1.getSelectedItem() + "") + "' and '" + Valid.SetTgl(DTPCari2.getSelectedItem() + "") + "' and kamar_inap.stts_pulang<>'Gabung' and reg_periksa.kd_pj='BPJ' and kamar_inap.tgl_keluar<>'0000-00-00' ";
        } else if (R3.isSelected() == true) {
            kmr = " kamar_inap.tgl_keluar between '" + Valid.SetTgl(DTPCari3.getSelectedItem() + "") + "' and '" + Valid.SetTgl(DTPCari4.getSelectedItem() + "") + "' and kamar_inap.stts_pulang<>'Gabung' and reg_periksa.kd_pj='BPJ' and kamar_inap.tgl_keluar<>'0000-00-00' ";
        }

        key = kmr + " ";
        if (!TCari.getText().equals("")) {
            key = kmr + "and (kamar_inap.no_rawat like '%" + TCari.getText().trim() + "%' or reg_periksa.no_rkm_medis like '%" + TCari.getText().trim() + "%' or pasien.nm_pasien like '%" + TCari.getText().trim() + "%' or "
                    + "concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) like '%" + TCari.getText().trim() + "%' or kamar_inap.kd_kamar like '%" + TCari.getText().trim() + "%' or "
                    + "bangsal.nm_bangsal like '%" + TCari.getText().trim() + "%' or dokter.nm_dokter like '%" + TCari.getText().trim() + "%' or bridging_sep.no_sep like '%" + TCari.getText().trim() + "%') ";
        }

        Valid.tabelKosong(tabMode);
        try {
            cekSEP = "left join bridging_sep on bridging_sep.no_rawat=reg_periksa.no_rawat and bridging_sep.jnspelayanan='1'";
            ps = koneksi.prepareStatement(
                    "select kamar_inap.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat,"
                    + "penjab.png_jawab,concat(kamar_inap.kd_kamar,' ',bangsal.nm_bangsal) as kamar,dokter.kd_dokter,"
                    + "concat(kamar_inap.tgl_masuk,' ',kamar_inap.jam_masuk) as tgl_masuk,concat(kamar_inap.tgl_keluar,' ',kamar_inap.jam_keluar) as tgl_keluar,"
                    + "if((select count(*) from resume_pasien_ranap where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as resume,"
                    + "if((select count(*) from bridging_surat_pri_bpjs where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as spri,"
                    + "if((select count(*) from periksa_lab where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as hasillab,"
                    + "if((select count(*) from periksa_radiologi where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as hasilrad,"
                    + "if((select count(*) from laporan_operasi where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as laporan_operasi,"
                    + "if((select count(*) from data_triase_igd where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as triase_igd, "
                    + "if((select count(*) from penilaian_medis_igd where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as medis_igd, "
                    + "if((select count(*) from konsultasi_medik where no_rawat=reg_periksa.no_rawat)>0,'Sudah','') as konsultasi, "
                    + "if((select count(*) from inacbg_klaim_baru2 where no_rawat=reg_periksa.no_rawat)>0,'Sudah Dikirim','') as status_grouper,"
                    + "concat(reg_periksa.umurdaftar,' ',reg_periksa.sttsumur)as umur,bridging_sep.no_sep,"
                    + "group_concat(dokter.nm_dokter) as nm_dokter "
                    + "from kamar_inap inner join reg_periksa on kamar_inap.no_rawat=reg_periksa.no_rawat "
                    + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                    + "left join dpjp_ranap on dpjp_ranap.no_rawat=kamar_inap.no_rawat "
                    + "inner join kamar on kamar_inap.kd_kamar=kamar.kd_kamar inner join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal "
                    + "inner join kelurahan on pasien.kd_kel=kelurahan.kd_kel inner join kecamatan on pasien.kd_kec=kecamatan.kd_kec "
                    + "inner join kabupaten on pasien.kd_kab=kabupaten.kd_kab left join dokter on dpjp_ranap.kd_dokter=dokter.kd_dokter "
                    + "inner join penjab on reg_periksa.kd_pj=penjab.kd_pj " + cekSEP + " where " + key + " group by reg_periksa.no_rawat " + order);
            try {
                rs = ps.executeQuery();
                while (rs.next()) {
                    String nota = Sequel.cariIsi("select nota_inap.no_nota from nota_inap where nota_inap.no_rawat=?", rs.getString("no_rawat"));
                    tabMode.addRow(new String[]{
                        rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien") + " (" + rs.getString("umur") + ")", rs.getString("kd_dokter"), rs.getString("nm_dokter"),
                        rs.getString("alamat"), rs.getString("kamar"), rs.getString("png_jawab"), rs.getString("tgl_masuk"), rs.getString("tgl_keluar"), rs.getString("no_sep"),
                        rs.getString("spri"), rs.getString("resume"), rs.getString("hasillab"), rs.getString("hasilrad"), rs.getString("laporan_operasi"), rs.getString("triase_igd"), rs.getString("medis_igd"), rs.getString("konsultasi"), nota,
                        rs.getString("status_grouper")
                    });
                    psanak = koneksi.prepareStatement(
                            "select pasien.no_rkm_medis,pasien.nm_pasien,ranap_gabung.no_rawat2,concat(reg_periksa.umurdaftar,' ',reg_periksa.sttsumur)as umur,pasien.no_peserta, "
                            + "concat(pasien.alamatpj,', ',pasien.kelurahanpj,', ',pasien.kecamatanpj,', ',pasien.kabupatenpj) as alamat,group_concat(dokter.nm_dokter) as nm_dokter,dokter.kd_dokter, "
                            + "if((select count(*) from resume_pasien_ranap where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as resume,"
                            + "if((select count(*) from periksa_lab where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as hasillab,"
                            + "if((select count(*) from periksa_radiologi where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as hasilrad,"
                            + "if((select count(*) from laporan_operasi where no_rawat=reg_periksa.no_rawat)>0,'Ada','') as laporan_operasi "
                            + "from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis "
                            + "inner join ranap_gabung on ranap_gabung.no_rawat2=reg_periksa.no_rawat "
                            + "left join dpjp_ranap on dpjp_ranap.no_rawat=ranap_gabung.no_rawat2 "
                            + "left join dokter on dpjp_ranap.kd_dokter=dokter.kd_dokter "
                            + "where ranap_gabung.no_rawat=? group by reg_periksa.no_rawat");
                    try {
                        psanak.setString(1, rs.getString(1));
                        rs2 = psanak.executeQuery();
                        if (rs2.next()) {
                            tabMode.addRow(new String[]{
                                "", rs2.getString("no_rkm_medis"), rs2.getString("nm_pasien") + " (" + rs2.getString("umur") + ")", rs2.getString("kd_dokter"), rs2.getString("nm_dokter"),
                                rs.getString("alamat"), rs.getString("kamar"), rs.getString("png_jawab"), rs.getString("tgl_masuk"), rs.getString("tgl_keluar"), rs.getString("no_sep"),
                                "", rs2.getString("resume"), rs2.getString("hasillab"), rs2.getString("hasilrad"), rs2.getString("laporan_operasi"), nota
                            });
                        }
                    } catch (Exception ex) {
                        System.out.println("Notifikasi : " + ex);
                    } finally {
                        if (rs2 != null) {
                            rs2.close();
                        }
                        if (psanak != null) {
                            psanak.close();
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    public JButton getButton() {
        return BtnKeluar;
    }

    public void setCariKosong() {
        TCari.setText("");
        tampilkasir();

    }

    private void getData() {
        if (tbRanap.getSelectedRow() != -1) {
            Nota.setText(tbRanap.getValueAt(tbRanap.getSelectedRow(), 19).toString());
            lblNoRM.setText(tbRanap.getValueAt(tbRanap.getSelectedRow(), 1).toString());
            lblNamaPasien.setText(tbRanap.getValueAt(tbRanap.getSelectedRow(), 2).toString());

            if (tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).equals("")) {
                lblNoRawat.setText(Sequel.cariIsi("select no_rawat2 from ranap_gabung where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow() - 1, 0).toString()));
            } else {
                lblNoRawat.setText(tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString());
            }

            if (tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).equals("")) {
                if (Sequel.cariInteger("select count(*) from resume_pasien_ranap where no_rawat=?", Sequel.cariIsi("select no_rawat2 from ranap_gabung where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow() - 1, 0).toString())) > 0) {
                    btnResume.setText("Sudah Ada");
                    btnResume.setEnabled(true);
                } else {
                    btnResume.setText("Tidak Ada");
                    btnResume.setEnabled(false);
                }
            } else {
                if (Sequel.cariInteger("select count(*) from resume_pasien_ranap where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                    btnResume.setText("Sudah Ada");
                    btnResume.setEnabled(true);
                } else {
                    btnResume.setText("Tidak Ada");
                    btnResume.setEnabled(false);
                }
            }

            if (Sequel.cariInteger("select count(*) from bridging_sep where no_rawat=? and jnspelayanan='1'", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnSEP.setText("Sudah Ada");
                btnSEP.setEnabled(true);
            } else {
                btnSEP.setText("Tidak Ada");
                btnSEP.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from bridging_surat_pri_bpjs where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnSPRI.setText("Sudah Ada");
                btnSPRI.setEnabled(true);
            } else {
                btnSPRI.setText("Tidak Ada");
                btnSPRI.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from periksa_lab where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnLab.setText("Sudah Ada");
                btnLab.setEnabled(true);
            } else {
                btnLab.setText("Tidak Ada");
                btnLab.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from periksa_radiologi where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnRad.setText("Sudah Ada");
                btnRad.setEnabled(true);
            } else {
                btnRad.setText("Tidak Ada");
                btnRad.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from laporan_operasi where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnOperasi.setText("Sudah Ada");
                btnOperasi.setEnabled(true);
            } else {
                btnOperasi.setText("Tidak Ada");
                btnOperasi.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from data_triase_igd where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnTriase.setText("Sudah Ada");
                btnTriase.setEnabled(true);
            } else {
                btnTriase.setText("Tidak Ada");
                btnTriase.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from penilaian_medis_igd where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnAwalMedis.setText("Sudah Ada");
                btnAwalMedis.setEnabled(true);
            } else {
                btnAwalMedis.setText("Tidak Ada");
                btnAwalMedis.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from konsultasi_medik where no_rawat=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString()) > 0) {
                btnKonsul.setText("Sudah Ada");
                btnKonsul.setEnabled(true);
            } else {
                btnKonsul.setText("Tidak Ada");
                btnKonsul.setEnabled(false);
            }

            if (!Nota.getText().equals("")) {
                btnBilling.setText("Sudah Ada");
                btnBilling.setEnabled(true);
            } else {
                btnBilling.setText("Tidak Ada");
                btnBilling.setEnabled(false);
            }

            if (Sequel.cariInteger("select count(*) from resume_pasien_ranap where no_rawat=?", lblNoRawat.getText()) > 0) {
                try {
                    ps = koneksi.prepareStatement(
                            "select diagnosa_utama,diagnosa_sekunder,diagnosa_sekunder2,diagnosa_sekunder3,diagnosa_sekunder4,"
                            + "prosedur_utama,prosedur_sekunder,prosedur_sekunder2,prosedur_sekunder3 from resume_pasien_ranap "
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

    private void lihatResume() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
        param.put("norawat", lblNoRawat.getText());
        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 3).toString());
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 4).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 3).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString()));
        try {
            ps = koneksi.prepareStatement("select dpjp_ranap.kd_dokter,dokter.nm_dokter from dpjp_ranap inner join dokter on dpjp_ranap.kd_dokter=dokter.kd_dokter where dpjp_ranap.no_rawat=? and dpjp_ranap.kd_dokter<>?");
            try {
                ps.setString(1, lblNoRawat.getText());
                ps.setString(2, tbRanap.getValueAt(tbRanap.getSelectedRow(), 3).toString());
                rs = ps.executeQuery();
                i = 2;
                while (rs.next()) {
                    if (i == 2) {
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("kd_dokter"));
                        param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nm_dokter") + "\nID " + (finger.equals("") ? rs.getString("kd_dokter") : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString()));
                        param.put("namadokter2", rs.getString("nm_dokter"));
                    }
                    if (i == 3) {
                        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", rs.getString("kd_dokter"));
                        param.put("finger3", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + rs.getString("nm_dokter") + "\nID " + (finger.equals("") ? rs.getString("kd_dokter") : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString()));
                        param.put("namadokter3", rs.getString("nm_dokter"));
                    }
                    i++;
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
        param.put("ruang", tbRanap.getValueAt(tbRanap.getSelectedRow(), 5).toString());
        param.put("tanggalkeluar", Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString()));
        param.put("jamkeluar", tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString().substring(11, 19));
        Valid.MyReport("rptLaporanResumeRanap.jasper", "report", "::[ Laporan Resume Pasien ]::", param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void lihatSEP() {
        if (!tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString().equals("")) {
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("prb", Sequel.cariIsi("select bpjs_prb.prb from bpjs_prb where bpjs_prb.no_sep=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString()));
            param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
            param.put("parameter", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString());
            Valid.MyReport("rptBridgingSEP2.jasper", "report", "::[ Cetak SEP ]::", param);
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void lihatSPRI() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String kd_dokter = Sequel.cariIsi("select kd_dokter_bpjs from bridging_surat_pri_bpjs where no_rawat=?", lblNoRawat.getText());
        String nm_dokter = Sequel.cariIsi("select nm_dokter_bpjs from bridging_surat_pri_bpjs where no_rawat=?", lblNoRawat.getText());
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
        param.put("parameter", lblNoRawat.getText());
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + nm_dokter + "\nID " + kd_dokter + "\n" + Valid.SetTgl3(Sequel.cariIsi("select tgl_rencana from bridging_surat_pri_bpjs where no_rawat=?", lblNoRawat.getText())));
        Valid.MyReportqry("rptBridgingSuratPRI2.jasper", "report", "::[ Data Surat PRI VClaim ]::",
                "select bridging_surat_pri_bpjs.no_rawat,bridging_surat_pri_bpjs.no_kartu,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,"
                + "pasien.jk,bridging_surat_pri_bpjs.diagnosa,bridging_surat_pri_bpjs.tgl_surat,bridging_surat_pri_bpjs.no_surat,"
                + "bridging_surat_pri_bpjs.tgl_rencana,bridging_surat_pri_bpjs.kd_dokter_bpjs,bridging_surat_pri_bpjs.nm_dokter_bpjs,"
                + "bridging_surat_pri_bpjs.kd_poli_bpjs,bridging_surat_pri_bpjs.nm_poli_bpjs from reg_periksa inner join bridging_surat_pri_bpjs "
                + "on bridging_surat_pri_bpjs.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                + "where bridging_surat_pri_bpjs.no_rawat='" + lblNoRawat.getText() + "'", param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void lihatHasilRadiologi() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        pemeriksaan = "";
        try {
            psrad = koneksi.prepareStatement(
                    "select no_rawat,tgl_periksa,jam from periksa_radiologi where no_rawat=?");
            try {
                psrad.setString(1, lblNoRawat.getText());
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
                            System.out.println("simrskhanza.DlgGabungBerkasKlaimRanap.BtnRad() ps2 : " + e);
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

                    try {
                        ps5 = koneksi.prepareStatement("select hasil_radiologi.hasil from hasil_radiologi where hasil_radiologi.no_rawat=? and hasil_radiologi.tgl_periksa=? and hasil_radiologi.jam=?");
                        try {
                            ps5.setString(1, rsrad.getString("no_rawat"));
                            ps5.setString(2, rsrad.getString("tgl_periksa"));
                            ps5.setString(3, rsrad.getString("jam"));
                            rs5 = ps5.executeQuery();

                            // ✅ BENAR: Ambil data dulu, lalu update UI via SwingUtilities.invokeLater
                            final String hasilRadiologi = rs5.next() ? rs5.getString("hasil") : "";
                            SwingUtilities.invokeLater(() -> HasilPeriksa.setText(hasilRadiologi));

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

                    // ✅ Ambil nama petugas, lalu update UI via EDT
                    final String namaPetugas = Sequel.cariIsi("select petugas.nama from periksa_radiologi inner join petugas on petugas.nip=periksa_radiologi.nip where periksa_radiologi.no_rawat=? ", rsrad.getString("no_rawat"));
                    SwingUtilities.invokeLater(() -> Petugas.setText(namaPetugas));
                    Map<String, Object> param = new HashMap<>();
                    param.put("noperiksa", lblNoRawat.getText());
                    param.put("norm", lblNoRM.getText());
                    param.put("namapasien", Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("jkel", Sequel.cariIsi("select pasien.jk from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("umur", Sequel.cariIsi("select pasien.umur from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("lahir", Sequel.cariIsi("select DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') from pasien where pasien.no_rkm_medis=? ", lblNoRM.getText()));
                    param.put("pengirim", Sequel.cariIsi("select nm_dokter from periksa_radiologi inner join dokter on dokter.kd_dokter=periksa_radiologi.dokter_perujuk where periksa_radiologi.no_rawat=?", lblNoRawat.getText()));
                    param.put("tanggal", rsrad.getString("tgl_periksa"));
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
                    param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + Petugas.getText() + "\nID " + (finger.equals("") ? kdpenjab : finger) + "\n" + Valid.SetTgl3(rsrad.getString("tgl_periksa")));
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

    private void lihatHasilLab() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            pslab = koneksi.prepareStatement(
                    "select no_rawat,tgl_periksa,jam from periksa_lab where no_rawat=? group by concat(periksa_lab.no_rawat,periksa_lab.tgl_periksa,periksa_lab.jam)");
            pslab.setString(1, lblNoRawat.getText());
            try (ResultSet rslab = pslab.executeQuery()) {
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
                System.out.println(e);
            } finally {
                if (rslab != null) {
                    rslab.close();
                }
                if (pslab != null) {
                    pslab.close();
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void lihatLaporanOperasi() {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String nm_dokter = Sequel.cariIsi("select nm_dokter from operasi inner join dokter on dokter.kd_dokter=operasi.operator1 where no_rawat=?", lblNoRawat.getText());
        String tgloperasi = Sequel.cariIsi("select tgl_operasi from operasi where no_rawat='" + lblNoRawat.getText() + "'");
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
        param.put("norawat", tbRanap.getValueAt(tbRanap.getSelectedRow(), 0));
        param.put("tanggaloperasi", tgloperasi);
        kodeoperator = Sequel.cariIsi("select operasi.operator1 from operasi where operasi.no_rawat='" + lblNoRawat.getText() + "' and tgl_operasi='" + tgloperasi + "'");
        finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", kodeoperator);
        param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + nm_dokter + "\nID " + (finger.equals("") ? kodeoperator : finger) + "\n" + Valid.SetTgl3(tgloperasi));

        try {
            try {
                rs = koneksi.prepareStatement(
                        "select no_rawat, tgl_perawatan, jam_rawat, suhu_tubuh, tensi, nadi, respirasi, tinggi, berat, gcs, keluhan, pemeriksaan, alergi, "
                        + "rtl, penilaian from pemeriksaan_ranap where no_rawat='" + lblNoRawat.getText() + "' "
                        + "order by tgl_perawatan, jam_rawat desc limit 1").executeQuery();
                if (rs.next()) {
                    param.put("tgl_perawatan", rs.getDate("tgl_perawatan"));
                    param.put("jam_rawat", rs.getString("jam_rawat"));
                    param.put("alergi", rs.getString("alergi"));
                    param.put("keluhan", rs.getString("keluhan"));
                    param.put("pemeriksaan", rs.getString("pemeriksaan"));
                    param.put("penilaian", rs.getString("penilaian"));
                    param.put("rtl", rs.getString("rtl"));
                    param.put("ruang", Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1 ", rs.getString("no_rawat")));
                    param.put("suhu_tubuh", rs.getString("suhu_tubuh"));
                    param.put("tensi", rs.getString("tensi"));
                    param.put("tinggi", rs.getString("tinggi"));
                    param.put("berat", rs.getString("berat"));
                    param.put("nadi", rs.getString("nadi"));
                    param.put("respirasi", rs.getString("respirasi"));
                    param.put("gcs", rs.getString("gcs"));
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }

        Valid.MyReport("rptLaporanOperasi.jasper", "report", "::[ Laporan Operasi ]::", param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void btnTriase() {
        if (tbRanap.getSelectedRow() > -1) {
            try {
                String noRawat = tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString();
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
        if (tbRanap.getSelectedRow() > -1) {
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

                String finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 5).toString());
                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 6).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 5).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 7).toString()));

                // ✅ FIX: Gunakan COALESCE untuk handle NULL pada field anamnesis dan hubungan
                Valid.MyReportqry("rptCetakPenilaianAwalMedisIGD.jasper", "report", "::[ Penilaian Awal Medis IGD ]::",
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,if(pasien.jk='L','Laki-Laki','Perempuan') as jk,pasien.tgl_lahir,penilaian_medis_igd.tanggal,"
                        + "penilaian_medis_igd.kd_dokter,COALESCE(penilaian_medis_igd.anamnesis,'') as anamnesis,COALESCE(penilaian_medis_igd.hubungan,'') as hubungan,penilaian_medis_igd.keluhan_utama,penilaian_medis_igd.rps,penilaian_medis_igd.rpk,penilaian_medis_igd.rpd,penilaian_medis_igd.rpo,penilaian_medis_igd.alergi,"
                        + "penilaian_medis_igd.keadaan,penilaian_medis_igd.gcs,penilaian_medis_igd.kesadaran,penilaian_medis_igd.td,penilaian_medis_igd.nadi,penilaian_medis_igd.rr,penilaian_medis_igd.suhu,penilaian_medis_igd.spo,penilaian_medis_igd.bb,penilaian_medis_igd.tb,"
                        + "penilaian_medis_igd.kepala,penilaian_medis_igd.mata,penilaian_medis_igd.gigi,penilaian_medis_igd.leher,penilaian_medis_igd.thoraks,penilaian_medis_igd.abdomen,penilaian_medis_igd.ekstremitas,penilaian_medis_igd.genital,penilaian_medis_igd.ket_fisik,"
                        + "penilaian_medis_igd.ket_lokalis,penilaian_medis_igd.ekg,penilaian_medis_igd.rad,penilaian_medis_igd.lab,penilaian_medis_igd.diagnosis,penilaian_medis_igd.tata,dokter.nm_dokter "
                        + "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                        + "inner join penilaian_medis_igd on reg_periksa.no_rawat=penilaian_medis_igd.no_rawat "
                        + "inner join dokter on penilaian_medis_igd.kd_dokter=dokter.kd_dokter where penilaian_medis_igd.no_rawat='" + tbRanap.getValueAt(tbRanap.getSelectedRow(), 0).toString() + "'", param);
            } catch (Exception ex) {
                System.out.println("Notifikasi : " + ex);
            }
        }
    }

    private void btnKonsul() {
        if (tbRanap.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, table masih kosong...!!!!");
            TCari.requestFocus();
        } else {
            if (tbRanap.getSelectedRow() != -1) {
                Map<String, Object> param = new HashMap<>();
                param.put("namars", akses.getnamars());
                param.put("alamatrs", akses.getalamatrs());
                param.put("kotars", akses.getkabupatenrs());
                param.put("propinsirs", akses.getpropinsirs());
                param.put("kontakrs", akses.getkontakrs());
                param.put("emailrs", akses.getemailrs());
                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString());
                param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 11).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString()));
                finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 12).toString());
                param.put("finger2", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + "\nDitandatangani secara elektronik oleh " + tbRanap.getValueAt(tbRanap.getSelectedRow(), 13).toString() + "\nID " + (finger.equals("") ? tbRanap.getValueAt(tbRanap.getSelectedRow(), 12).toString() : finger) + "\n" + Valid.SetTgl3(tbRanap.getValueAt(tbRanap.getSelectedRow(), 16).toString()));
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                Valid.MyReportqry("rptDokumentasiKonsultasiMedik.jasper", "report", "::[ Dokumentasi Konsultasi Medik ]::",
                        "select konsultasi_medik.no_permintaan,konsultasi_medik.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,reg_periksa.umurdaftar,"
                        + "reg_periksa.sttsumur,pasien.no_tlp,penjab.png_jawab,konsultasi_medik.tanggal as tanggalkonsultasi,konsultasi_medik.jenis_permintaan,pasien.tgl_lahir,"
                        + "konsultasi_medik.kd_dokter,dokterkonsul.nm_dokter as dokterkonsul,konsultasi_medik.kd_dokter_dikonsuli,dokterdikonsuli.nm_dokter as dokterdikonsuli,"
                        + "konsultasi_medik.diagnosa_kerja as diagnosakerjakonsul,konsultasi_medik.uraian_konsultasi,jawaban_konsultasi_medik.tanggal as tanggaljawaban,"
                        + "jawaban_konsultasi_medik.diagnosa_kerja as diagnosakerjajawaban,jawaban_konsultasi_medik.uraian_jawaban "
                        + "from konsultasi_medik inner join reg_periksa on konsultasi_medik.no_rawat=reg_periksa.no_rawat "
                        + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join penjab on reg_periksa.kd_pj=penjab.kd_pj  "
                        + "inner join dokter as dokterkonsul on konsultasi_medik.kd_dokter=dokterkonsul.kd_dokter "
                        + "inner join dokter as dokterdikonsuli on konsultasi_medik.kd_dokter_dikonsuli=dokterdikonsuli.kd_dokter "
                        + "inner join jawaban_konsultasi_medik on jawaban_konsultasi_medik.no_permintaan=konsultasi_medik.no_permintaan "
                        + "where konsultasi_medik.no_rawat", param);
                this.setCursor(Cursor.getDefaultCursor());
            } else {
                JOptionPane.showMessageDialog(null, "Maaf, belum ada jawaban dokter yang dikonsuli...!!!!");
            }
        }
    }

    private void Base64ToPDFInvoiceOptimized(String nosep) {
        try {
            String base64EncodedData = Sequel.cariIsi(
                    "select inacbg_data_printinvoice.filepdf from inacbg_data_printinvoice where inacbg_data_printinvoice.no_sep=?", nosep);

            if (base64EncodedData != null && !base64EncodedData.isEmpty()) {
                String outputFilePath = "billing-" + sanitizeFilename(nosep) + ".pdf";
                byte[] decodedBytes = Base64.getDecoder().decode(base64EncodedData);

                try (FileOutputStream fos = new FileOutputStream(outputFilePath)) {
                    fos.write(decodedBytes);
                }

                System.out.println("✓ Billing PDF Berhasil Disimpan");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Gagal Convert Billing: " + e.getMessage());
        }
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
                + koneksiDB.HYBRIDWEB() + "/berkasrawat/pages/billingtampil.php?norawat=" + koneksiDB.USERHYBRIDWEB() + "&passwordte=" + koneksiDB.PASHYBRIDWEB()
                + "&norawat=" + lblNoRawat.getText() + "&page=Billing";
//        System.out.println("url invoce : "+url);
        Platform.runLater(() -> {
            // System.out.println("panel invoice dipanggil : " + url);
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
                                                : engine.getLocation() + "\nUnexpected Catatan.",
                                        "Loading Catatan...",
                                        JOptionPane.ERROR_MESSAGE);
                            });
                        }
                    });

            jfxinvoices.setScene(new Scene(view));

            try {
                engine.load(url);
            } catch (Exception exception) {
                engine.load(url);
            }
        });

        panelInvoices.add(jfxinvoices, BorderLayout.CENTER);

    }

    public void isCek() {
        tampilkasir();
        lblCoderNIK.setText(Sequel.cariIsi("select inacbg_coder_nik.no_ik from inacbg_coder_nik where inacbg_coder_nik.nik='" + akses.getkode() + "'"));
    }

    public void setCoderNik(String nik) {
        lblCoderNIK.setText(nik);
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

    private void GabungBerkasOptimized() throws Exception {
    PDFMergerUtility ut = new PDFMergerUtility();
    List<String> imageUrls = new ArrayList<>();
    List<File> tempFiles = new ArrayList<>(); // ✅ Track file temporary untuk cleanup nanti

    try {
        // ✅ 1. Ambil daftar berkas digital dari database
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT berkas_digital_perawatan.lokasi_file from berkas_digital_perawatan inner join master_berkas_digital on berkas_digital_perawatan.kode=master_berkas_digital.kode where berkas_digital_perawatan.no_rawat=? ORDER BY master_berkas_digital.nama ASC")) {
            
            ps.setString(1, lblNoRawat.getText());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String fileUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/berkasrawat/" + rs.getString("lokasi_file");
                    String lokasiFile = rs.getString("lokasi_file");

                    if (lokasiFile.endsWith(".jpg") || lokasiFile.endsWith(".jpeg")) {
                        imageUrls.add(fileUrl);
                    } else {
                        // ✅ Download ke file temporary, bukan InputStream langsung
                        File tempFile = File.createTempFile("berkas_", "_" + System.currentTimeMillis() + ".pdf");
                        tempFile.deleteOnExit(); // Auto-delete jika JVM exit abnormal
                        
                        try (InputStream is = new BufferedInputStream(new URL(fileUrl).openStream(), 16384);
                             FileOutputStream fos = new FileOutputStream(tempFile)) {
                            
                            byte[] buffer = new byte[8192];
                            int bytesRead;
                            while ((bytesRead = is.read(buffer)) != -1) {
                                fos.write(buffer, 0, bytesRead);
                            }
                            fos.flush();
                        }
                        
                        // ✅ Tambahkan FILE (bukan InputStream) ke merger
                        ut.addSource(tempFile);
                        tempFiles.add(tempFile); // Track untuk cleanup manual nanti
                        System.out.println("✓ Ditambahkan Ke Merge: " + lokasiFile);
                    }
                }
            }
        }

        // ✅ 2. Set destination & merge
        String safeSep = sanitizeFilename(sep);
        String destFile = "berkas-" + safeSep + ".pdf";
        ut.setDestinationFileName(destFile);
        ut.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
        System.out.println("✅ PDF Berkas Digital Berhasil Digabung: " + destFile);

        // ✅ 3. Convert images to PDF (jika ada)
        if (!imageUrls.isEmpty()) {
            PDDocument pdfDocument = new PDDocument();

            for (String imageUrl : imageUrls) {
                try {
                    BufferedImage image = ImageIO.read(new URL(imageUrl));
                    if (image == null) continue;
                    
                    float scale = 0.5f;
                    float imageWidth = image.getWidth() * scale;
                    float imageHeight = image.getHeight() * scale;

                    PDPage page = new PDPage(new org.apache.pdfbox.pdmodel.common.PDRectangle(imageWidth, imageHeight));
                    pdfDocument.addPage(page);

                    PDImageXObject pdImage = LosslessFactory.createFromImage(pdfDocument, image);

                    try (PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page)) {
                        contentStream.drawImage(pdImage, 0, 0, imageWidth, imageHeight);
                    }
                } catch (IOException e) {
                    System.err.println("⚠️ Gagal Proses Image: " + imageUrl + " - " + e.getMessage());
                }
            }

            // Simpan PDF gambar
            pdfDocument.save("berkasdigital_temp.pdf");
            pdfDocument.close();

            // ✅ Merge PDF gambar ke hasil utama (jika hasil merge sebelumnya sudah ada)
            File mainPdf = new File(destFile);
            File imagePdf = new File("berkasdigital_temp.pdf");
            
            if (mainPdf.exists() && imagePdf.exists()) {
                PDFMergerUtility merger = new PDFMergerUtility();
                merger.addSource(mainPdf);
                merger.addSource(imagePdf);
                merger.setDestinationFileName(destFile);
                merger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
                System.out.println("✅ Gambar Berhasil Ditambahkan Ke PDF Utama");
            } else if (imagePdf.exists()) {
                // Jika hanya ada PDF gambar, rename saja
                imagePdf.renameTo(mainPdf);
            }
            
            // Cleanup temp image PDF
            if (imagePdf.exists()) imagePdf.delete();
        }

    } finally {
        // ✅ 4. Cleanup semua file temporary
        for (File f : tempFiles) {
            if (f != null && f.exists()) {
                f.delete();
            }
        }
        // Juga hapus file temp intermediate jika ada
        File tempBerkas = new File("berkasdigital_temp.pdf");
        if (tempBerkas.exists()) tempBerkas.delete();
    }
}

    private void getGrouperOptimized() {
        String patient_id = Sequel.cariIsi("select patient_id from inacbg_klaim_baru2 where no_sep=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString());
        String admission_id = Sequel.cariIsi("select admission_id from inacbg_klaim_baru2 where no_sep=?", tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString());
        String pdfUrl = "http://" + koneksiDB.HOSTINACBG() + ":" + koneksiDB.PORTINACBG() + "/E-Klaim/print/klaim.php?pid=" + patient_id + "&adm=" + admission_id + ""; // Your specific PDF URL
//        File dir = new File("BERKAS KLAIM/RANAP/"+tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString().substring(0,10)+"/"+
//            tbRanap.getValueAt(tbRanap.getSelectedRow(), 1)+"-"+tbRanap.getValueAt(tbRanap.getSelectedRow(), 2));
//        if(!dir.exists()){
//            dir.mkdirs();
//        }
        String destinationPath = "grouping-" + sep + ".pdf"; // Replace with your desired file path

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

            System.out.println("Grouper Saved Successfully.");

            // You can also load and manipulate the PDF using a library like PDFBox here
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal Mendapatkan Grouper");
        }
    }

    private void getBilling() {
        String pdfUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/"
                + koneksiDB.HYBRIDWEB() + "/berkasrawat/pages/billingtampil.php?norawat=" + koneksiDB.USERHYBRIDWEB() + "&passwordte=" + koneksiDB.PASHYBRIDWEB()
                + "&norawat=" + lblNoRawat.getText() + "&page=Billing"; // Your specific PDF URL
        File dir = new File("BERKAS KLAIM/RANAP/" + tbRanap.getValueAt(tbRanap.getSelectedRow(), 8).toString().substring(0, 10) + "/"
                + tbRanap.getValueAt(tbRanap.getSelectedRow(), 1) + "-" + tbRanap.getValueAt(tbRanap.getSelectedRow(), 2));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String destinationPath = dir + "/billing_" + tbRanap.getValueAt(tbRanap.getSelectedRow(), 10).toString() + ".pdf"; // Replace with your desired file path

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

            System.out.println("Billing Saved Successfully.");

            // You can also load and manipulate the PDF using a library like PDFBox here
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal Mendapatkan Billing");
        }
    }

    private static boolean fileExists(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        File file = new File(filePath);
        // Cek: exist + is file + ukuran > 0 + bisa dibaca
        return file.exists() && file.isFile() && file.length() > 0 && file.canRead();
    }

    private static void deleteFile(String filePath) {
        try {
            if (filePath != null && !filePath.isEmpty()) {
                File file = new File(filePath);
                if (file.exists() && file.isFile()) {
                    if (file.delete()) {
                        System.out.println("🗑️ Dihapus: " + filePath);
                    } else {
                        System.err.println("⚠️ Gagal Hapus: " + filePath);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error Deleting " + filePath + ": " + e.getMessage());
        }
    }

    private void exportToPDF(List<JasperPrint> jasperPrintList, String filename) throws Exception {
    if (jasperPrintList.isEmpty()) return;
    
    List<File> tempPdfs = new ArrayList<>();
    
    try {
        // ✅ Step 1: Export tiap JasperPrint ke file temporary (parallel jika perlu)
        for (int i = 0; i < jasperPrintList.size(); i++) {
            JasperPrint jp = jasperPrintList.get(i);
            File tempFile = File.createTempFile("report_" + i + "_", ".pdf");
            tempFile.deleteOnExit();
            
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(jp));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(tempFile));
            
            SimplePdfExporterConfiguration config = new SimplePdfExporterConfiguration();
            config.setCompressed(true);
            config.setCreatingBatchModeBookmarks(false);
            exporter.setConfiguration(config);
            
            exporter.exportReport();
            tempPdfs.add(tempFile);
            System.out.println("✓ Exported Temp PDF #" + (i+1) + ": " + tempFile.getName());
        }
        
        // ✅ Step 2: Merge semua file temporary dengan PDFMergerUtility (lebih efisien)
        if (!tempPdfs.isEmpty()) {
            PDFMergerUtility merger = new PDFMergerUtility();
            for (File f : tempPdfs) {
                if (f.exists() && f.length() > 0) {
                    merger.addSource(f);
                }
            }
            merger.setDestinationFileName(filename);
            merger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
            System.out.println("✅ Merged " + tempPdfs.size() + " files → " + filename);
        }
        
    } finally {
        // ✅ Step 3: Cleanup file temporary
        for (File f : tempPdfs) {
            if (f != null && f.exists()) {
                f.delete();
            }
        }
    }
}

    private void combinePDFOptimized() {
    try {
        String safeSep = sanitizeFilename(sep);
        if (safeSep.isEmpty()) {
            throw new IllegalArgumentException("No SEP Tidak Valid!");
        }

        // Parse tanggal: DD-MM-YYYY HH:mm:ss
        String tglKeluar = tbRanap.getValueAt(tbRanap.getSelectedRow(), 9).toString();
        String[] parts = tglKeluar.split(" ")[0].split("-");
        
        if (parts.length != 3) {
            throw new IllegalArgumentException("Format Tanggal Tidak Dikenali: " + tglKeluar);
        }
        
        int tanggal = Integer.parseInt(parts[0]);
        int monthValue = Integer.parseInt(parts[1]);
        int tahun = Integer.parseInt(parts[2]);
        
        if (monthValue < 1 || monthValue > 12) {
            throw new IllegalArgumentException("Bulan Tidak Valid: " + monthValue);
        }
        
        // ✅ Get nama bulan dalam Bahasa Indonesia
        String monthName = getNamaBulanIndonesia(monthValue);
        
        // ✅ Build path: BERKAS KLAIM/RANAP/TAHUN/NAMA_BULAN/TANGGAL
        String baseDir = System.getProperty("user.dir", ".");
        File folderTujuan = new File(baseDir, 
            "BERKAS KLAIM/RANAP/" + String.format("%02d", tanggal) + "/" + monthName + "/" + tahun );
        
        if (!folderTujuan.exists() && !folderTujuan.mkdirs()) {
            throw new IOException("Gagal Membuat Folder: " + folderTujuan.getAbsolutePath());
        }

        // Prepare file sources
        String grouping = Paths.get(baseDir, "grouping-" + safeSep + ".pdf").toString();
        String resume = Paths.get(baseDir, "resume-" + safeSep + ".pdf").toString();
        String berkas = Paths.get(baseDir, "berkas-" + safeSep + ".pdf").toString();
        String billing = Paths.get(baseDir, "billing-" + safeSep + ".pdf").toString();

        String mergedFilePath = Paths.get(folderTujuan.getAbsolutePath(), safeSep + ".pdf").toString();

        // Merge PDF
        PDFMergerUtility pdfMerger = new PDFMergerUtility();
        boolean hasSource = false;
        List<String> validSources = new ArrayList<>();

        String[] sources = {grouping, resume, berkas, billing};
        String[] labels = {"Grouping", "Resume", "Berkas Digital", "Billing"};

        for (int i = 0; i < sources.length; i++) {
            if (fileExists(sources[i])) {
                File file = new File(sources[i]);
                if (file.length() > 0) {
                    pdfMerger.addSource(file);
                    validSources.add(labels[i]);
                    hasSource = true;
                    System.out.println("✓ Ditambahkan: " + labels[i]);
                } else {
                    System.err.println("⚠️ File Kosong, Dilewati: " + labels[i]);
                }
            } else {
                System.err.println("⚠️ File Tidak Ditemukan: " + labels[i]);
            }
        }

        if (!hasSource) {
            throw new IllegalStateException("Tidak Ada File PDF Valid Yang Bisa Digabungkan!");
        }

        pdfMerger.setDestinationFileName(mergedFilePath);
        pdfMerger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());

        System.out.println("✅ PDF Berhasil Digabung: " + mergedFilePath);

        // Cleanup source files
        for (String src : sources) {
            deleteFile(src);
        }

    } catch (Exception e) {
        System.err.println("❌ Error: " + e.getMessage());
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, 
            "Gagal Membuat Berkas Klaim:\n" + e.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private String getNamaBulanIndonesia(int monthValue) {
    String[] bulanIndonesia = {
        "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    return (monthValue >= 1 && monthValue <= 12) ? bulanIndonesia[monthValue] : "Unknown";
}
private String sanitizeFilename(String filename) {
    if (filename == null) return "";
    return filename.replaceAll("[^a-zA-Z0-9._\\-]", "_").trim();
}
}

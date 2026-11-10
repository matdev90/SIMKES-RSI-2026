/*
 * Modul SATUSEHAT Rekam Medis Elektronik (SSRME) untuk SIMRS Khanza.
 *
 * Mengikuti Petunjuk Teknis SATUSEHAT Rekam Medis Elektronik (SSRME) Kemenkes V2.0, 1 September 2026 :
 *   - CHLink : POST {URLSSRMESATUSEHAT}/chl  -> alamat halaman persetujuan pasien / form akses emergency
 *   - SHLink : POST {URLSSRMESATUSEHAT}/shl  -> alamat viewer Rekam Medis Elektronik pasien
 *
 * Catatan keamanan (sesuai Juknis) :
 *   - Token akses, verificationUrl dan shlinkUrl TIDAK dicetak ke console dan TIDAK disimpan ke database.
 *   - Setiap permintaan dicatat di tabel satu_sehat_rme_akses (siapa, kapan, pasien, DPJP, hasil, request_id).
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

/**
 *
 * @author modul tambahan SSRME
 */
public final class SatuSehatRekamMedisElektronik extends javax.swing.JDialog {
    private static final String PERSETUJUAN="Persetujuan",BUKARME="Buka RME",NORMAL="Normal",EMERGENCY="Emergency";
    private static final int[] LEBAR={120,105,60,150,65,75,55,300,120,160,160,235};
    private static final String TABELBELUMADA="Tabel satu_sehat_rme_akses belum ada. Silahkan jalankan dulu file SQL modul SSRME di database...!!!";
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private ObjectMapper mapper=new ObjectMapper();
    private final Map<String,String> idsatusehat=new HashMap<>();
    private final ExecutorService latar=Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t=new Thread(r,"SSRME");
            t.setDaemon(true);
            return t;
        }
    });
    private Pasien pasien=null;
    private String urlssrme="",urlfhir="",idorganisasi="",namafaskes="";
    private boolean hakakses=false,sibuk=false,saringpasien=false,riwayatsiap=true;
    private volatile boolean ditutup=false;
    private boolean tertanam=false;      //true : tampilan modul ini ditanam di form lain (tab Satu Sehat RME di Riwayat Perawatan)
    private String normtab=null;         //No.RM yang dikunci selagi ditanam, null bila form dibuka sebagai dialog biasa
    private String gagalbaca="";         //pesan kesalahan database saat membaca registrasi pasien
    private Pasien sedangdiproses=null;  //kunjungan yang permintaannya ke Satu Sehat sedang berjalan
    private int i=0;

    /** Data kunjungan yang sedang ditampilkan di form */
    private static final class Pasien {
        private String norawat="",norm="",nama="",nik="",kddokter="",nmdokter="",nikdokter="";
        private volatile String id="",iddokter="";
        private volatile boolean ditinggal=false;   //true : selagi ditanam, form induk sudah berpindah ke pasien lain
    }

    /** Pencarian ID Satu Sehat dijawab server dengan status selain 2xx */
    private static final class Ditolak extends Exception {
        private final int kode;
        private Ditolak(int kode) {
            super("HTTP "+kode);
            this.kode=kode;
        }
    }

    /** Hasil satu kali permintaan ke Satu Sehat */
    private static final class Jawaban {
        private int kode=0;
        private boolean berhasil=false,perlupersetujuan=false,terbuka=false,batal=false;
        private String pesan="",url="",berlaku="",berlakuutc="",requestid="",peringatan="";
    }

    /** Creates new form SatuSehatRekamMedisElektronik
     * @param parent
     * @param modal */
    public SatuSehatRekamMedisElektronik(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(885,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "Tanggal & Jam","No.Rawat","No.RM","Nama Pasien","Jenis","Proses","Hasil","Keterangan","Berlaku Sampai","DPJP","Petugas","Request ID"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbRiwayat.setModel(tabMode);

        tbRiwayat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbRiwayat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < LEBAR.length; i++) {
            TableColumn column = tbRiwayat.getColumnModel().getColumn(i);
            column.setPreferredWidth(LEBAR[i]);
        }
        tbRiwayat.setDefaultRenderer(Object.class, new WarnaTable());

        //kotak No.Rawat memakai pembatas sendiri (paling banyak 17 huruf, tanpa tanda petik dan garis miring terbalik)
        //supaya pemisah "/" pada nomor rawat selalu utuh, apa pun isi fungsi.batasInput di tempat modul ini dipasang
        TNoRw.setDocument(new javax.swing.text.PlainDocument(){
            @Override
            public void insertString(int offs,String str,javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException{
                if(str!=null){
                    String bersih=str.replace("'","").replace("\\","");
                    int sisa=17-getLength();
                    if(sisa>0){
                        super.insertString(offs,bersih.length()>sisa?bersih.substring(0,sisa):bersih,a);
                    }
                }
            }
        });
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));

        try {
            //pengaturan dibaca di sini (thread tampilan) karena koneksiDB tidak aman dipanggil dari thread lain
            urlssrme=alamatSSRME();
            urlfhir=teks(koneksiDB.URLFHIRSATUSEHAT());
            idorganisasi=teks(koneksiDB.IDSATUSEHAT());
            namafaskes=teks(akses.getnamars());
            if(namafaskes.isEmpty()){
                namafaskes=teks(Sequel.cariIsi("select setting.nama_instansi from setting"));
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
        }
        NmFaskes.setText(namafaskes);
        IDOrganisasi.setText(idorganisasi);
        hakakses=akses.getsatu_sehat_rekam_medis_elektronik();
        setTombol(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        FormInput = new widget.panelisi();
        jLabel3 = new widget.Label();
        TNoRw = new widget.TextBox();
        TNoRM = new widget.TextBox();
        TPasien = new widget.TextBox();
        jLabel4 = new widget.Label();
        NIKPasien = new widget.TextBox();
        jLabel5 = new widget.Label();
        IDPasien = new widget.TextBox();
        jLabel6 = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        jLabel7 = new widget.Label();
        NIKDokter = new widget.TextBox();
        jLabel8 = new widget.Label();
        IDPraktisi = new widget.TextBox();
        jLabel9 = new widget.Label();
        NmFaskes = new widget.TextBox();
        jLabel10 = new widget.Label();
        IDOrganisasi = new widget.TextBox();
        jLabel11 = new widget.Label();
        Status = new widget.TextBox();
        Scroll = new widget.ScrollPane();
        tbRiwayat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel12 = new widget.Label();
        LCount = new widget.Label();
        BtnPersetujuan = new widget.Button();
        BtnBuka = new widget.Button();
        BtnEmergency = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Rekam Medis Elektronik Satu Sehat (SSRME) ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 134));
        FormInput.setLayout(null);

        jLabel3.setText("No.Rawat :");
        jLabel3.setName("jLabel3"); // NOI18N
        FormInput.add(jLabel3);
        jLabel3.setBounds(0, 10, 75, 23);

        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(79, 10, 125, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(206, 10, 75, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        FormInput.add(TPasien);
        TPasien.setBounds(283, 10, 245, 23);

        jLabel4.setText("NIK :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(530, 10, 40, 23);

        NIKPasien.setEditable(false);
        NIKPasien.setHighlighter(null);
        NIKPasien.setName("NIKPasien"); // NOI18N
        FormInput.add(NIKPasien);
        NIKPasien.setBounds(574, 10, 120, 23);

        jLabel5.setText("ID Satu Sehat :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(696, 10, 90, 23);

        IDPasien.setEditable(false);
        IDPasien.setHighlighter(null);
        IDPasien.setName("IDPasien"); // NOI18N
        FormInput.add(IDPasien);
        IDPasien.setBounds(790, 10, 140, 23);

        jLabel6.setText("DPJP :");
        jLabel6.setName("jLabel6"); // NOI18N
        FormInput.add(jLabel6);
        jLabel6.setBounds(0, 40, 75, 23);

        KdDokter.setEditable(false);
        KdDokter.setHighlighter(null);
        KdDokter.setName("KdDokter"); // NOI18N
        FormInput.add(KdDokter);
        KdDokter.setBounds(79, 40, 125, 23);

        NmDokter.setEditable(false);
        NmDokter.setHighlighter(null);
        NmDokter.setName("NmDokter"); // NOI18N
        FormInput.add(NmDokter);
        NmDokter.setBounds(206, 40, 322, 23);

        jLabel7.setText("NIK :");
        jLabel7.setName("jLabel7"); // NOI18N
        FormInput.add(jLabel7);
        jLabel7.setBounds(530, 40, 40, 23);

        NIKDokter.setEditable(false);
        NIKDokter.setHighlighter(null);
        NIKDokter.setName("NIKDokter"); // NOI18N
        FormInput.add(NIKDokter);
        NIKDokter.setBounds(574, 40, 120, 23);

        jLabel8.setText("ID Satu Sehat :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(696, 40, 90, 23);

        IDPraktisi.setEditable(false);
        IDPraktisi.setHighlighter(null);
        IDPraktisi.setName("IDPraktisi"); // NOI18N
        FormInput.add(IDPraktisi);
        IDPraktisi.setBounds(790, 40, 140, 23);

        jLabel9.setText("Faskes :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 70, 75, 23);

        NmFaskes.setEditable(false);
        NmFaskes.setHighlighter(null);
        NmFaskes.setName("NmFaskes"); // NOI18N
        FormInput.add(NmFaskes);
        NmFaskes.setBounds(79, 70, 449, 23);

        jLabel10.setText("ID Satu Sehat :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(696, 70, 90, 23);

        IDOrganisasi.setEditable(false);
        IDOrganisasi.setHighlighter(null);
        IDOrganisasi.setName("IDOrganisasi"); // NOI18N
        FormInput.add(IDOrganisasi);
        IDOrganisasi.setBounds(790, 70, 140, 23);

        jLabel11.setText("Status :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(0, 100, 75, 23);

        Status.setEditable(false);
        Status.setHighlighter(null);
        Status.setName("Status"); // NOI18N
        FormInput.add(Status);
        Status.setBounds(79, 100, 851, 23);

        internalFrame1.add(FormInput, java.awt.BorderLayout.PAGE_START);

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbRiwayat.setToolTipText("Klik data di table untuk menampilkan kembali pasien tersebut");
        tbRiwayat.setName("tbRiwayat"); // NOI18N
        tbRiwayat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbRiwayatMouseClicked(evt);
            }
        });
        tbRiwayat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbRiwayatKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbRiwayat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel12.setText("Record :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel12);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

        BtnPersetujuan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/63.png"))); // NOI18N
        BtnPersetujuan.setMnemonic('P');
        BtnPersetujuan.setText("Persetujuan");
        BtnPersetujuan.setToolTipText("Alt+P");
        BtnPersetujuan.setName("BtnPersetujuan"); // NOI18N
        BtnPersetujuan.setPreferredSize(new java.awt.Dimension(120, 30));
        BtnPersetujuan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPersetujuanActionPerformed(evt);
            }
        });
        BtnPersetujuan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPersetujuanKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnPersetujuan);

        BtnBuka.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/preview-16x16.png"))); // NOI18N
        BtnBuka.setMnemonic('B');
        BtnBuka.setText("Buka RME");
        BtnBuka.setToolTipText("Alt+B");
        BtnBuka.setName("BtnBuka"); // NOI18N
        BtnBuka.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnBuka.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBukaActionPerformed(evt);
            }
        });
        BtnBuka.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnBukaKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnBuka);

        BtnEmergency.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/FirstAidKit.png"))); // NOI18N
        BtnEmergency.setMnemonic('E');
        BtnEmergency.setText("Emergency");
        BtnEmergency.setToolTipText("Alt+E");
        BtnEmergency.setName("BtnEmergency"); // NOI18N
        BtnEmergency.setPreferredSize(new java.awt.Dimension(120, 30));
        BtnEmergency.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEmergencyActionPerformed(evt);
            }
        });
        BtnEmergency.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnEmergencyKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnEmergency);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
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
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Akses :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "10-11-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "10-11-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(250, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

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
        panelGlass9.add(BtnCari);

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
        panelGlass9.add(BtnAll);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        tampil();
        if(pasien==null){
            TNoRw.requestFocus();
        }else{
            BtnBuka.requestFocus();
        }
    }//GEN-LAST:event_formWindowOpened

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(TNoRw.getText().trim().equals("")){
                JOptionPane.showMessageDialog(induk(),"Maaf, silahkan isi No.Rawat terlebih dahulu...!!!");
            }else if(!sibuk){
                tampilPasien(TNoRw.getText().trim(),true);
                if(pasien!=null){
                    BtnBuka.requestFocus();
                }
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            TCari.requestFocus();
        }
    }//GEN-LAST:event_TNoRwKeyPressed

    private void tbRiwayatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbRiwayatMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
    }//GEN-LAST:event_tbRiwayatMouseClicked

    private void tbRiwayatKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbRiwayatKeyReleased
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbRiwayatKeyReleased

    private void BtnPersetujuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPersetujuanActionPerformed
        if(siap()){
            proses(PERSETUJUAN,false);
        }
    }//GEN-LAST:event_BtnPersetujuanActionPerformed

    private void BtnPersetujuanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPersetujuanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPersetujuanActionPerformed(null);
        }else{
            Valid.pindah(evt,BtnAll,BtnBuka);
        }
    }//GEN-LAST:event_BtnPersetujuanKeyPressed

    private void BtnBukaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBukaActionPerformed
        if(siap()){
            proses(BUKARME,false);
        }
    }//GEN-LAST:event_BtnBukaActionPerformed

    private void BtnBukaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBukaKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnBukaActionPerformed(null);
        }else{
            Valid.pindah(evt,BtnPersetujuan,BtnEmergency);
        }
    }//GEN-LAST:event_BtnBukaKeyPressed

    private void BtnEmergencyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEmergencyActionPerformed
        if(siap()){
            if(JOptionPane.showConfirmDialog(induk(),
                    "Akses Emergency hanya untuk kondisi gawat darurat dan tercatat atas nama Anda.\n"+
                    "Alasan serta data pengantar / wali pasien diisi pada halaman Satu Sehat.\n"+
                    "Lanjutkan akses Emergency..??","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                proses(PERSETUJUAN,true);
            }
        }
    }//GEN-LAST:event_BtnEmergencyActionPerformed

    private void BtnEmergencyKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEmergencyKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEmergencyActionPerformed(null);
        }else{
            Valid.pindah(evt,BtnBuka,BtnKeluar);
        }
    }//GEN-LAST:event_BtnEmergencyKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{
            Valid.pindah(evt,BtnEmergency,TCari);
        }
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        kursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        kursor(sibuk?Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR):Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,TCari,BtnAll);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        if(normtab==null){
            saringpasien=false;
        }else{
            //selagi ditanam di form lain, riwayat tetap hanya milik pasien yang sedang ditampilkan form itu
            aturTanggalRiwayat();
        }
        BtnCariActionPerformed(null);
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnAllActionPerformed(null);
        }else{
            Valid.pindah(evt,BtnCari,BtnPersetujuan);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatRekamMedisElektronik dialog = new SatuSehatRekamMedisElektronik(new javax.swing.JFrame(), true);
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
    private widget.Button BtnBuka;
    private widget.Button BtnCari;
    private widget.Button BtnEmergency;
    private widget.Button BtnKeluar;
    private widget.Button BtnPersetujuan;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.panelisi FormInput;
    private widget.TextBox IDOrganisasi;
    private widget.TextBox IDPasien;
    private widget.TextBox IDPraktisi;
    private widget.TextBox KdDokter;
    private widget.Label LCount;
    private widget.TextBox NIKDokter;
    private widget.TextBox NIKPasien;
    private widget.TextBox NmDokter;
    private widget.TextBox NmFaskes;
    private widget.ScrollPane Scroll;
    private widget.TextBox Status;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel3;
    private widget.Label jLabel4;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbRiwayat;
    // End of variables declaration//GEN-END:variables

    /** Mengatur tombol sesuai hak akses user yang login. Dipanggil oleh form pemanggil sebelum dialog ditampilkan. */
    public void isCek(){
        hakakses=akses.getsatu_sehat_rekam_medis_elektronik();
        setTombol(!sibuk);
    }

    /** Dipanggil dari daftar pasien (Rawat Jalan, IGD, Kamar Inap, Registrasi) dengan nomor rawat pasien yang dipilih.
     * @param norwt nomor rawat */
    public void setNoRm(String norwt){
        saringpasien=true;
        TCari.setText("");
        Calendar sebulanlalu=Calendar.getInstance();
        sebulanlalu.add(Calendar.MONTH,-1);
        DTPCari1.setDate(sebulanlalu.getTime());
        DTPCari2.setDate(new Date());
        tampilPasien(norwt,true);
    }

    /**
     * Dipakai form lain (misalnya tab Satu Sehat RME di Riwayat Perawatan) untuk menanam tampilan modul ini di dalam form tersebut.
     * Dialog ini sendiri tidak ditampilkan. Form pemanggil mengisi pasien lewat setPasien() dan wajib memanggil dispose() saat ditutup.
     * @return panel berisi seluruh tampilan modul */
    public javax.swing.JComponent getPanel(){
        if(!tertanam){
            tertanam=true;
            normtab="";
            saringpasien=true;
            internalFrame1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240,245,235)));
            BtnKeluar.setVisible(false);
            //Alt+K dan Alt+M biasanya sudah dipakai tombol di form induk
            BtnKeluar.setMnemonic(KeyEvent.VK_UNDEFINED);
            BtnAll.setMnemonic(KeyEvent.VK_UNDEFINED);
            BtnAll.setToolTipText("Semua riwayat akses pasien ini");
            setTombol(!sibuk);
        }
        return internalFrame1;
    }

    /**
     * Untuk tampilan yang ditanam di form lain : menampilkan pasien berdasarkan No.RM memakai kunjungan (registrasi) terakhirnya.
     * Riwayat akses dan pilihan kunjungan di form ini lalu dikunci pada pasien tersebut.
     * @param norm nomor rekam medis, kosong untuk mengosongkan tampilan */
    public void setPasien(String norm){
        String normbaru=teks(norm);
        if(sibuk&&(pasien!=null)&&pasien.norm.equals(normbaru)&&normbaru.equals(normtab)){
            //pasien yang sama dan permintaannya masih berjalan : tidak dimuat ulang, supaya hasil permintaan itu tetap sampai ke tampilan
            tampil();
            return;
        }
        if((sedangdiproses!=null)&&(!sedangdiproses.norm.equals(normbaru))){
            //pasien di form induk diganti selagi permintaan berjalan : halaman pasien sebelumnya tidak jadi dibuka dan hasilnya tidak ditampilkan
            sedangdiproses.ditinggal=true;
        }
        normtab=normbaru;
        saringpasien=true;
        TCari.setText("");
        TNoRw.setText("");
        kosong();
        gagalbaca="";
        String norawat=normtab.isEmpty()?"":kunjunganTerakhir(normtab);
        aturTanggalRiwayat();
        if(!norawat.isEmpty()){
            tampilPasien(norawat,true);
        }else if(!gagalbaca.isEmpty()){
            Status.setText("Gagal membaca kunjungan pasien dari database : "+gagalbaca);
        }else if(!normtab.isEmpty()){
            Status.setText("Pasien ini belum mempunyai kunjungan (registrasi), akses SSRME belum bisa diminta");
        }
        tampil();
    }

    @Override
    public void dispose() {
        ditutup=true;
        latar.shutdown();
        super.dispose();
    }

    // ------------------------------------------------------------------------------------------------------ tampilan

    /** Koneksi database yang masih hidup. koneksiDB menyambung ulang sendiri bila koneksi lama terputus selagi form terbuka. */
    private Connection kon() {
        Connection c=koneksiDB.condb();
        if(c!=null){
            koneksi=c;
        }
        return koneksi;
    }

    private void tampil() {
        Valid.tabelKosong(tabMode);
        //selagi ditanam di form lain riwayat selalu dikunci pada pasien form itu, juga ketika pasiennya belum mempunyai kunjungan
        final String normsaring=(normtab!=null)?normtab:((saringpasien&&pasien!=null)?pasien.norm:null);
        try {
            String sql="select date_format(satu_sehat_rme_akses.tanggal,'%Y-%m-%d %H:%i:%s') as tanggal,satu_sehat_rme_akses.no_rawat,satu_sehat_rme_akses.no_rkm_medis,"+
                       "satu_sehat_rme_akses.nm_pasien,satu_sehat_rme_akses.jenis,satu_sehat_rme_akses.proses,satu_sehat_rme_akses.hasil,satu_sehat_rme_akses.keterangan,"+
                       "ifnull(date_format(satu_sehat_rme_akses.berlaku_sampai,'%Y-%m-%d %H:%i:%s'),'') as berlaku_sampai,satu_sehat_rme_akses.nm_dokter,"+
                       "satu_sehat_rme_akses.nama_petugas,satu_sehat_rme_akses.request_id from satu_sehat_rme_akses "+
                       "where satu_sehat_rme_akses.tanggal between ? and ? "+
                       (normsaring!=null?"and satu_sehat_rme_akses.no_rkm_medis=? ":"")+
                       (TCari.getText().trim().equals("")?"":
                           "and (satu_sehat_rme_akses.no_rawat like ? or satu_sehat_rme_akses.no_rkm_medis like ? or satu_sehat_rme_akses.nm_pasien like ? or "+
                           "satu_sehat_rme_akses.jenis like ? or satu_sehat_rme_akses.proses like ? or satu_sehat_rme_akses.hasil like ? or "+
                           "satu_sehat_rme_akses.keterangan like ? or satu_sehat_rme_akses.nm_dokter like ? or satu_sehat_rme_akses.nama_petugas like ? or "+
                           "satu_sehat_rme_akses.request_id like ?) ")+
                       "order by satu_sehat_rme_akses.tanggal desc,satu_sehat_rme_akses.id desc";
            try (PreparedStatement ps=kon().prepareStatement(sql)) {
                int urut=1;
                ps.setString(urut++,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                ps.setString(urut++,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                if(normsaring!=null){
                    ps.setString(urut++,normsaring);
                }
                if(!TCari.getText().trim().equals("")){
                    for(i=0;i<10;i++){
                        ps.setString(urut++,"%"+TCari.getText().trim()+"%");
                    }
                }
                try (ResultSet rs=ps.executeQuery()) {
                    riwayatsiap=true;
                    while(rs.next()){
                        tabMode.addRow(new Object[]{
                            rs.getString("tanggal"),rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getString("jenis"),
                            rs.getString("proses"),rs.getString("hasil"),rs.getString("keterangan"),rs.getString("berlaku_sampai"),rs.getString("nm_dokter"),
                            rs.getString("nama_petugas"),rs.getString("request_id")
                        });
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
            if(e.toString().contains("satu_sehat_rme_akses")){
                //tanpa tabel riwayat akses tidak bisa dicatat, jadi permintaan ke Satu Sehat tidak dilayani
                riwayatsiap=false;
                Status.setText(TABELBELUMADA);
            }
        }
        LCount.setText(""+tabMode.getRowCount());
    }

    private void getData() {
        if((tbRiwayat.getSelectedRow()!= -1)&&(!sibuk)){
            tampilPasien(tbRiwayat.getValueAt(tbRiwayat.getSelectedRow(),1).toString(),false);
        }
    }

    private void kosong() {
        pasien=null;
        TNoRM.setText("");
        TPasien.setText("");
        NIKPasien.setText("");
        IDPasien.setText("");
        KdDokter.setText("");
        NmDokter.setText("");
        NIKDokter.setText("");
        IDPraktisi.setText("");
        Status.setText("");
    }

    private void tampilPasien(String norawat,boolean cariid) {
        norawat=teks(norawat);
        Pasien p=cariPasien(norawat);
        if((p!=null)&&(normtab!=null)&&(!p.norm.equals(normtab))){
            //selagi ditanam di form lain, hanya kunjungan milik pasien yang sedang ditampilkan form itu yang boleh dipilih
            System.out.println("Notifikasi SSRME : kunjungan "+p.norawat+" bukan milik pasien yang sedang ditampilkan");
            return;
        }
        if(p==null){
            kosong();
            if(gagalbaca.isEmpty()){
                JOptionPane.showMessageDialog(induk(),"Maaf, data pasien dengan No.Rawat "+norawat+" tidak ditemukan...!!!");
            }else{
                //kesalahan database jangan sampai terbaca sebagai "pasien tidak ditemukan"
                JOptionPane.showMessageDialog(induk(),"Maaf, data pasien dengan No.Rawat "+norawat+" gagal dibaca dari database...!!!\n"+gagalbaca);
            }
            if(normtab==null){
                TNoRw.requestFocus();
            }
        }else{
            pasien=p;
            TNoRw.setText(p.norawat);
            TNoRM.setText(p.norm);
            TPasien.setText(p.nama);
            NIKPasien.setText(p.nik);
            IDPasien.setText(p.id);
            KdDokter.setText(p.kddokter);
            NmDokter.setText(p.nmdokter);
            NIKDokter.setText(p.nikdokter);
            IDPraktisi.setText(p.iddokter);
            Status.setText(statusTerakhir(p));
            if(cariid){
                cariID();
            }
        }
    }

    /**
     * Mencari registrasi dari nomor rawat yang diterima. Nomor dicoba apa adanya lebih dulu. Bila tidak ada, dicoba bentuk lain
     * dari nomor yang sama : dengan pemisah "/" seperti nomor rawat Khanza (yyyy/mm/dd/nnnnnn), lalu angka saja. Dengan begitu
     * pasien tetap ditemukan walaupun nomor rawat yang diterima kehilangan pemisahnya (misalnya 20261110000106).
     */
    private Pasien cariPasien(String norawat) {
        gagalbaca="";
        Pasien p=bacaPasien(norawat);
        if((p==null)&&gagalbaca.isEmpty()){
            for(String lain:bentukLain(norawat)){
                p=bacaPasien(lain);
                if((p!=null)||(!gagalbaca.isEmpty())){
                    break;
                }
            }
            if(p!=null){
                System.out.println("Notifikasi SSRME : No.Rawat "+norawat+" tidak ada di registrasi, dibaca sebagai "+p.norawat);
            }
        }
        return p;
    }

    /** Bentuk lain dari nomor rawat yang sama. Hanya untuk nomor berisi 14 angka dengan atau tanpa pemisah, selain itu daftar kosong. */
    private List<String> bentukLain(String norawat) {
        List<String> daftar=new ArrayList<>();
        String angka=norawat.replaceAll("[^0-9]","");
        if((angka.length()==14)&&norawat.matches("[0-9/. -]+")){
            String baku=angka.substring(0,4)+"/"+angka.substring(4,6)+"/"+angka.substring(6,8)+"/"+angka.substring(8);
            if(!baku.equals(norawat)){
                daftar.add(baku);
            }
            if(!angka.equals(norawat)){
                daftar.add(angka);
            }
        }
        return daftar;
    }

    /** Nomor rawat kunjungan terakhir pasien yang tidak dibatalkan, kosong bila belum ada */
    private String kunjunganTerakhir(String norm) {
        String norawat="";
        try (PreparedStatement ps=kon().prepareStatement(
                "select reg_periksa.no_rawat from reg_periksa where reg_periksa.no_rkm_medis=? and reg_periksa.stts<>'Batal' "+
                "order by reg_periksa.tgl_registrasi desc,reg_periksa.jam_reg desc,reg_periksa.no_rawat desc limit 1")) {
            ps.setString(1,norm);
            try (ResultSet rs=ps.executeQuery()) {
                if(rs.next()){
                    norawat=teks(rs.getString(1));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
            gagalbaca=pesanGalat(e);
        }
        return norawat;
    }

    /** Selagi ditanam di form lain, riwayat akses ditampilkan sejak akses pertama pasien itu (paling dekat sebulan terakhir) */
    private void aturTanggalRiwayat() {
        Calendar awal=Calendar.getInstance();
        awal.add(Calendar.MONTH,-1);
        Date mulai=awal.getTime();
        if((normtab!=null)&&(!normtab.isEmpty())){
            try (PreparedStatement ps=kon().prepareStatement(
                    "select date_format(min(satu_sehat_rme_akses.tanggal),'%Y-%m-%d') from satu_sehat_rme_akses where satu_sehat_rme_akses.no_rkm_medis=?")) {
                ps.setString(1,normtab);
                try (ResultSet rs=ps.executeQuery()) {
                    if(rs.next()&&(rs.getString(1)!=null)){
                        Date pertama=java.sql.Date.valueOf(rs.getString(1));
                        if(pertama.before(mulai)){
                            mulai=pertama;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : "+e);
            }
        }
        DTPCari1.setDate(mulai);
        DTPCari2.setDate(new Date());
    }

    private String pesanGalat(Exception e) {
        String pesan=teks(e.getMessage());
        if(pesan.isEmpty()){
            pesan=e.getClass().getSimpleName();
        }
        return pesan.length()>300?pesan.substring(0,300):pesan;
    }

    /** Induk kotak pesan : dialog ini, atau panelnya bila tampilan sedang ditanam di form lain */
    private java.awt.Component induk() {
        return tertanam?internalFrame1:rootPane;
    }

    private void kursor(Cursor c) {
        if(tertanam){
            internalFrame1.setCursor(c);
        }else{
            this.setCursor(c);
        }
    }

    private Pasien bacaPasien(String norawat) {
        Pasien p=null;
        String kddokterreg="",statuslanjut="";
        try (PreparedStatement ps=kon().prepareStatement(
                "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,reg_periksa.status_lanjut "+
                "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?")) {
            ps.setString(1,norawat);
            try (ResultSet rs=ps.executeQuery()) {
                if(rs.next()){
                    p=new Pasien();
                    p.norawat=teks(rs.getString("no_rawat"));
                    p.norm=teks(rs.getString("no_rkm_medis"));
                    p.nama=teks(rs.getString("nm_pasien"));
                    p.nik=teks(rs.getString("no_ktp"));
                    kddokterreg=teks(rs.getString("kd_dokter"));
                    statuslanjut=teks(rs.getString("status_lanjut"));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
            gagalbaca=pesanGalat(e);
        }
        if(p!=null){
            p.kddokter=pilihDPJP(p.norawat,kddokterreg,statuslanjut);
            try (PreparedStatement ps=kon().prepareStatement(
                    "select dokter.nm_dokter,pegawai.no_ktp from dokter left join pegawai on pegawai.nik=dokter.kd_dokter where dokter.kd_dokter=?")) {
                ps.setString(1,p.kddokter);
                try (ResultSet rs=ps.executeQuery()) {
                    if(rs.next()){
                        p.nmdokter=teks(rs.getString("nm_dokter"));
                        p.nikdokter=teks(rs.getString("no_ktp"));
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : "+e);
            }
            p.id=teks(idsatusehat.get("Patient|"+p.nik));
            p.iddokter=teks(idsatusehat.get("Practitioner|"+p.nikdokter));
        }
        return p;
    }

    /**
     * DPJP yang identitasnya dikirim ke Satu Sehat sebagai practitioner :
     * 1. user yang sedang login, bila dia salah satu dokter yang menangani kunjungan ini
     *    (dokter registrasi, DPJP rawat inap, atau dokter tujuan rujukan internal poli);
     * 2. kunjungan rawat inap : DPJP rawat inap yang pertama menurut urutan kode dokter;
     * 3. selain itu : dokter pada registrasi.
     */
    private String pilihDPJP(String norawat,String kddokterreg,String statuslanjut) {
        List<String> dpjpranap=daftarDokter("select dpjp_ranap.kd_dokter from dpjp_ranap where dpjp_ranap.no_rawat=? order by dpjp_ranap.kd_dokter",norawat);
        List<String> rujukaninternal=daftarDokter("select rujukan_internal_poli.kd_dokter from rujukan_internal_poli where rujukan_internal_poli.no_rawat=?",norawat);
        String login=teks(akses.getkode());
        if((!login.isEmpty())&&(login.equals(kddokterreg)||dpjpranap.contains(login)||rujukaninternal.contains(login))){
            return login;
        }
        if(statuslanjut.equals("Ranap")&&(!dpjpranap.isEmpty())){
            return dpjpranap.get(0);
        }
        return kddokterreg;
    }

    private List<String> daftarDokter(String sql,String norawat) {
        List<String> daftar=new ArrayList<>();
        try (PreparedStatement ps=kon().prepareStatement(sql)) {
            ps.setString(1,norawat);
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()){
                    daftar.add(teks(rs.getString(1)));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
        }
        return daftar;
    }

    private String statusTerakhir(Pasien p) {
        String status="Belum ada akses SSRME untuk pasien ini";
        try (PreparedStatement ps=kon().prepareStatement(
                "select satu_sehat_rme_akses.proses,satu_sehat_rme_akses.hasil,date_format(satu_sehat_rme_akses.tanggal,'%Y-%m-%d %H:%i:%s'),"+
                "ifnull(date_format(satu_sehat_rme_akses.berlaku_sampai,'%Y-%m-%d %H:%i:%s'),'') from satu_sehat_rme_akses "+
                "where satu_sehat_rme_akses.no_rkm_medis=? order by satu_sehat_rme_akses.tanggal desc,satu_sehat_rme_akses.id desc limit 1")) {
            ps.setString(1,p.norm);
            try (ResultSet rs=ps.executeQuery()) {
                if(rs.next()){
                    status="Terakhir : "+rs.getString(1)+" "+rs.getString(2)+" pada "+rs.getString(3)+(rs.getString(4).equals("")?"":", berlaku sampai "+rs.getString(4));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
            if(e.toString().contains("satu_sehat_rme_akses")){
                riwayatsiap=false;
            }
        }
        return riwayatsiap?status:TABELBELUMADA;
    }

    /** Jenis persetujuan terakhir yang berhasil dibuat untuk pasien dan DPJP ini (Normal / Emergency) */
    private String jenisPersetujuanTerakhir(Pasien p) {
        String jenis=NORMAL;
        try (PreparedStatement ps=kon().prepareStatement(
                "select satu_sehat_rme_akses.jenis from satu_sehat_rme_akses where satu_sehat_rme_akses.no_rkm_medis=? and satu_sehat_rme_akses.kd_dokter=? "+
                "and satu_sehat_rme_akses.proses='Persetujuan' and satu_sehat_rme_akses.hasil='Berhasil' "+
                "order by satu_sehat_rme_akses.tanggal desc,satu_sehat_rme_akses.id desc limit 1")) {
            ps.setString(1,p.norm);
            ps.setString(2,p.kddokter);
            try (ResultSet rs=ps.executeQuery()) {
                if(rs.next()){
                    jenis=teks(rs.getString(1));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : "+e);
        }
        return jenis.equals(EMERGENCY)?EMERGENCY:NORMAL;
    }

    private void setTombol(boolean aktif) {
        BtnPersetujuan.setEnabled(aktif&&hakakses);
        BtnBuka.setEnabled(aktif&&hakakses);
        BtnEmergency.setEnabled(aktif&&hakakses);
        TNoRw.setEditable(aktif&&(normtab==null));
    }

    // ------------------------------------------------------------------------------------------------- proses utama

    private boolean siap() {
        if(sibuk){
            return false;
        }else if(!hakakses){
            JOptionPane.showMessageDialog(induk(),"Maaf, Anda tidak mempunyai hak akses Rekam Medis Elektronik Satu Sehat...!!!");
        }else if(!riwayatsiap){
            JOptionPane.showMessageDialog(induk(),"Maaf, tabel riwayat akses SSRME (satu_sehat_rme_akses) belum ada sehingga akses tidak bisa dicatat.\nSilahkan jalankan dulu file SQL modul SSRME pada database...!!!");
        }else if((pasien==null)&&(normtab!=null)){
            JOptionPane.showMessageDialog(induk(),"Maaf, pasien belum dipilih atau belum mempunyai kunjungan...!!!");
        }else if(pasien==null){
            JOptionPane.showMessageDialog(induk(),"Maaf, silahkan pilih pasien terlebih dahulu.\nIsi No.Rawat lalu tekan Enter, atau klik salah satu data di table...!!!");
            TNoRw.requestFocus();
        }else if(urlssrme.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, alamat API SSRME belum diatur.\nSilahkan isi URLSSRMESATUSEHAT pada file setting/database.xml...!!!");
        }else if(urlfhir.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, alamat FHIR Satu Sehat belum diatur.\nSilahkan isi URLFHIRSATUSEHAT pada file setting/database.xml...!!!");
        }else if(idorganisasi.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, ID Organisasi Satu Sehat belum diatur.\nSilahkan isi IDSATUSEHAT pada file setting/database.xml...!!!");
        }else if(pasien.nik.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, NIK pasien masih kosong. Silahkan lengkapi No.KTP di data pasien...!!!");
        }else if(pasien.kddokter.isEmpty()||pasien.nmdokter.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, DPJP pasien tidak ditemukan. Silahkan periksa dokter pada registrasi pasien...!!!");
        }else if(pasien.nikdokter.isEmpty()){
            JOptionPane.showMessageDialog(induk(),"Maaf, NIK DPJP masih kosong. Silahkan lengkapi No.KTP di data pegawai...!!!");
        }else{
            return true;
        }
        return false;
    }

    /** Mencari ID Satu Sehat pasien dan DPJP di latar belakang begitu pasien dipilih, supaya langsung terlihat bila ada yang belum terdaftar */
    private void cariID() {
        final Pasien p=pasien;
        if(p!=null){
            //ID yang sudah ditemukan selama form ini terbuka langsung dipakai
            if(p.id.isEmpty()){
                p.id=teks(idsatusehat.get("Patient|"+p.nik));
            }
            if(p.iddokter.isEmpty()){
                p.iddokter=teks(idsatusehat.get("Practitioner|"+p.nikdokter));
            }
            IDPasien.setText(p.id);
            IDPraktisi.setText(p.iddokter);
        }
        if((p==null)||sibuk||(!hakakses)||urlssrme.isEmpty()||urlfhir.isEmpty()||idorganisasi.isEmpty()||p.nik.isEmpty()||p.nikdokter.isEmpty()||((!p.id.isEmpty())&&(!p.iddokter.isEmpty()))){
            return;
        }
        Status.setText("Mencari ID Satu Sehat pasien dan DPJP ...");
        final ApiSatuSehat api=new ApiSatuSehat();
        jalankan(new Callable<Runnable>() {
            @Override
            public Runnable call() {
                final Jawaban j=hubungi(api,null,p,false,false);
                return new Runnable() {
                    @Override
                    public void run() {
                        ingatID(p);
                        if((!ditutup)&&(p==pasien)){
                            Status.setText(j.pesan.isEmpty()?statusTerakhir(p):"Gagal : "+j.pesan);
                            if(TNoRw.isFocusOwner()){
                                BtnBuka.requestFocus();
                            }
                        }else if(!ditutup){
                            //selagi pencarian berjalan form sudah menampilkan kunjungan lain : ID untuk kunjungan itu dicari sekarang
                            cariID();
                        }
                    }
                };
            }
        });
    }

    /** Meminta halaman persetujuan (CHLink) atau viewer RME (SHLink), membukanya di browser, lalu mencatat hasilnya */
    private void proses(final String proses,final boolean emergency) {
        final Pasien p=pasien;
        sedangdiproses=p;
        //jenis akses saat membuka RME mengikuti persetujuan terakhir yang dibuat untuk pasien dan DPJP ini
        final String jenis=proses.equals(BUKARME)?jenisPersetujuanTerakhir(p):(emergency?EMERGENCY:NORMAL);
        final boolean ulangemergency=proses.equals(BUKARME)&&jenis.equals(EMERGENCY);
        Status.setText(proses.equals(BUKARME)?"Meminta akses Rekam Medis Elektronik ke Satu Sehat ...":
                (emergency?"Meminta form akses Emergency ke Satu Sehat ...":"Meminta halaman persetujuan pasien ke Satu Sehat ..."));
        final ApiSatuSehat api=new ApiSatuSehat();
        jalankan(new Callable<Runnable>() {
            @Override
            public Runnable call() {
                final Jawaban j=hubungi(api,proses,p,emergency,ulangemergency);
                return new Runnable() {
                    @Override
                    public void run() {
                        selesai(proses,jenis,p,j);
                    }
                };
            }
        });
    }

    private void selesai(String proses,String jenis,Pasien p,Jawaban j) {
        boolean emergency=jenis.equals(EMERGENCY);
        String keterangan;
        sedangdiproses=null;
        if(j.batal){
            j.berhasil=false;
            j.berlaku="";
            j.berlakuutc="";
            keterangan=ditutup?"Dibatalkan, form ditutup sebelum halaman dibuka di browser":"Dibatalkan, pasien diganti sebelum halaman dibuka di browser";
        }else if(j.berhasil){
            if(proses.equals(BUKARME)){
                keterangan=j.terbuka?"RME dibuka di browser":"RME siap, browser tidak bisa dibuka otomatis";
            }else if(emergency){
                keterangan=j.terbuka?"Form akses emergency dibuka di browser":"Form akses emergency siap, browser tidak bisa dibuka otomatis";
            }else{
                keterangan=j.terbuka?"Halaman persetujuan dibuka, menunggu persetujuan pasien":"Halaman persetujuan siap, browser tidak bisa dibuka otomatis";
            }
            if(!j.peringatan.isEmpty()){
                keterangan=keterangan+" ("+j.peringatan+")";
            }
        }else{
            keterangan=j.pesan;
        }
        ingatID(p);
        boolean tercatat=catat(p,jenis,proses,j.berhasil,keterangan,j.berlakuutc,j.requestid);
        if(ditutup){
            return;
        }
        tampil();
        if(p.ditinggal){
            //form induk sudah menampilkan pasien lain : hasil permintaan pasien sebelumnya cukup tercatat di riwayat
            cariID();
            return;
        }
        if(p==pasien){
            if(j.berhasil){
                Status.setText("Berhasil : "+(proses.equals(BUKARME)?"RME pasien":(emergency?"form akses emergency":"halaman persetujuan pasien"))+
                        (j.terbuka?" sudah dibuka di browser":" sudah siap")+(j.berlaku.isEmpty()?"":", berlaku sampai "+j.berlaku));
            }else{
                Status.setText("Gagal : "+(j.perlupersetujuan?"pasien belum memberikan persetujuan akses ("+j.pesan+")":j.pesan));
            }
        }
        if(!tercatat){
            Status.setText(Status.getText()+" | PERINGATAN : riwayat akses gagal dicatat ke database");
        }
        if(j.berhasil){
            if(!j.terbuka){
                tampilAlamat(j.url);
            }else if(proses.equals(PERSETUJUAN)){
                JOptionPane.showMessageDialog(induk(),emergency?
                        "Form akses Emergency sudah dibuka di browser.\nSetelah form diisi dan diajukan, silahkan klik Buka RME bila RME belum tampil.":
                        "Halaman persetujuan sudah dibuka di browser.\nSetelah pasien menyetujui, silahkan klik Buka RME.");
            }
        }else if(j.perlupersetujuan&&proses.equals(BUKARME)){
            if(JOptionPane.showConfirmDialog(induk(),
                    "Pasien belum memberikan persetujuan akses Rekam Medis Elektronik Satu Sehat.\nBuka halaman persetujuan pasien sekarang..??",
                    "Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                if((p==pasien)&&siap()){
                    proses(PERSETUJUAN,false);
                }
            }
        }else if(j.kode==0&&j.pesan.startsWith("ID Satu Sehat pasien")){
            JOptionPane.showMessageDialog(induk(),"Maaf, ID Satu Sehat pasien tidak ditemukan. Silahkan periksa NIK pasien...!!!");
        }else if(j.kode==0&&j.pesan.startsWith("ID Satu Sehat DPJP")){
            JOptionPane.showMessageDialog(induk(),"Maaf, ID Satu Sehat DPJP tidak ditemukan. Silahkan periksa NIK dokter...!!!");
        }else if(j.kode==0){
            JOptionPane.showMessageDialog(induk(),"Maaf, koneksi ke server Satu Sehat bermasalah. Silahkan ulangi beberapa saat lagi...!!!\n"+j.pesan);
        }else{
            JOptionPane.showMessageDialog(induk(),"Maaf, permintaan ditolak Satu Sehat : "+j.pesan);
        }
    }

    private void ingatID(Pasien p) {
        if(!p.id.isEmpty()){
            idsatusehat.put("Patient|"+p.nik,p.id);
        }
        if(!p.iddokter.isEmpty()){
            idsatusehat.put("Practitioner|"+p.nikdokter,p.iddokter);
        }
        if((!ditutup)&&(p==pasien)){
            IDPasien.setText(p.id);
            IDPraktisi.setText(p.iddokter);
        }
    }

    /** Mencatat satu permintaan ke riwayat. Tanggal dan batas berlaku sama-sama memakai jam server database supaya seragam di semua komputer. */
    private boolean catat(Pasien p,String jenis,String proses,boolean berhasil,String keterangan,String berlakuutc,String requestid) {
        try (PreparedStatement ps=kon().prepareStatement(
                "insert into satu_sehat_rme_akses (tanggal,no_rawat,no_rkm_medis,nm_pasien,kd_dokter,nm_dokter,jenis,proses,hasil,keterangan,berlaku_sampai,"+
                "request_id,nip,nama_petugas) values (now(),?,?,?,?,?,?,?,?,?,convert_tz(?,'+00:00',@@session.time_zone),?,?,?)")) {
            String nip=teks(akses.getkode());
            String petugas=teks(akses.getnamauser());
            if(petugas.isEmpty()){
                petugas=teks(Sequel.cariIsi("select pegawai.nama from pegawai where pegawai.nik=?",nip));
            }
            if(petugas.isEmpty()){
                petugas=nip;
            }
            ps.setString(1,potong(p.norawat,17));
            ps.setString(2,potong(p.norm,15));
            ps.setString(3,potong(p.nama,40));
            ps.setString(4,potong(p.kddokter,20));
            ps.setString(5,potong(p.nmdokter,50));
            ps.setString(6,jenis);
            ps.setString(7,proses);
            ps.setString(8,berhasil?"Berhasil":"Gagal");
            ps.setString(9,potong(keterangan,255));
            if(berlakuutc.isEmpty()){
                ps.setNull(10,java.sql.Types.VARCHAR);
            }else{
                ps.setString(10,berlakuutc);
            }
            ps.setString(11,potong(requestid,100));
            ps.setString(12,potong(nip,30));
            ps.setString(13,potong(petugas,50));
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Notifikasi : riwayat akses SSRME gagal dicatat : "+e);
            return false;
        }
    }

    /** Menjalankan pekerjaan jaringan di luar thread tampilan supaya aplikasi tidak macet, hasilnya dikembalikan ke thread tampilan */
    private void jalankan(final Callable<Runnable> kerja) {
        if(sibuk){
            return;
        }
        sibuk=true;
        setTombol(false);
        kursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            latar.execute(new Runnable() {
                @Override
                public void run() {
                    Runnable hasil=null;
                    try {
                        hasil=kerja.call();
                    } catch (Throwable e) {
                        System.out.println("Notifikasi SSRME : "+e.getClass().getName());
                    }
                    final Runnable lanjut=hasil;
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            sibuk=false;
                            setTombol(true);
                            kursor(Cursor.getDefaultCursor());
                            if(lanjut!=null){
                                lanjut.run();
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            sibuk=false;
            setTombol(true);
            kursor(Cursor.getDefaultCursor());
            System.out.println("Notifikasi SSRME : "+e.getClass().getName());
        }
    }

    // -------------------------------------------------------------------------- komunikasi dengan Satu Sehat (thread latar)

    /**
     * Dijalankan di thread latar dan tidak menyentuh tampilan, database maupun koneksiDB :
     * mengambil token, melengkapi ID Satu Sehat pasien dan DPJP dari NIK, mengirim permintaan CHLink / SHLink, lalu membuka browser.
     * Bila proses null yang dikerjakan hanya pencarian ID. Objek api selalu baru untuk setiap permintaan, dibuat di thread tampilan.
     */
    private Jawaban hubungi(ApiSatuSehat api,String proses,Pasien p,boolean emergency,boolean ulangemergency) {
        Jawaban j=new Jawaban();
        RestTemplate rest=null;
        try {
            String token=teks(api.TokenSatuSehat());
            if(token.isEmpty()){
                j.pesan="Token Satu Sehat gagal didapatkan, periksa koneksi internet serta Client ID dan Secret Key Satu Sehat";
                return j;
            }
            rest=api.getRest();
            aturBatasWaktu(rest);
            //status 4xx / 5xx dibaca sendiri supaya Spring tidak mencetak alamat permintaan (yang memuat NIK) ke console
            rest.setErrorHandler(new ResponseErrorHandler() {
                @Override
                public boolean hasError(ClientHttpResponse response) {
                    return false;
                }
                @Override
                public void handleError(ClientHttpResponse response) {
                }
            });
            if(p.id.isEmpty()){
                p.id=cariIDSatuSehat(rest,token,"Patient",p.nik);
                if(p.id.isEmpty()){
                    j.pesan="ID Satu Sehat pasien tidak ditemukan, periksa NIK pasien";
                    return j;
                }
            }
            if(p.iddokter.isEmpty()){
                p.iddokter=cariIDSatuSehat(rest,token,"Practitioner",p.nikdokter);
                if(p.iddokter.isEmpty()){
                    j.pesan="ID Satu Sehat DPJP tidak ditemukan, periksa NIK dokter";
                    return j;
                }
            }
            if(proses!=null){
                j=kirim(rest,token,proses,p,emergency);
                if(j.kode==401){
                    //token ditolak : ambil token baru lalu ulangi satu kali
                    token=teks(api.TokenSatuSehat());
                    if(!token.isEmpty()){
                        j=kirim(rest,token,proses,p,emergency);
                    }
                }
                if(j.perlupersetujuan&&ulangemergency&&(!emergency)){
                    //persetujuan terakhir pasien ini berjenis emergency : ulangi satu kali sebagai permintaan emergency
                    Jawaban k=kirim(rest,token,proses,p,true);
                    if(k.berhasil){
                        j=k;
                    }
                }
                if(j.berhasil){
                    if(ditutup||p.ditinggal){
                        //form sudah ditutup, atau pasien di form induk sudah diganti, selagi menunggu jawaban : halaman tidak jadi dibuka
                        j.batal=true;
                    }else{
                        j.terbuka=bukaBrowser(j.url);
                    }
                }
            }
        } catch (Ditolak e) {
            j.berhasil=false;
            j.kode=e.kode;
            j.pesan=j.kode+" pencarian ID Satu Sehat ditolak server";
        } catch (HttpStatusCodeException e) {
            j.berhasil=false;
            j.kode=e.getStatusCode().value();
            j.pesan=j.kode+" pencarian ID Satu Sehat ditolak server";
        } catch (Throwable e) {
            j.berhasil=false;
            j.kode=0;
            j.pesan="Tidak terhubung ke server Satu Sehat ("+penyebab(e)+")";
            System.out.println("Notifikasi SSRME : "+penyebab(e));
        } finally {
            tutup(rest);
        }
        return j;
    }

    private String cariIDSatuSehat(RestTemplate rest,String token,String jenis,String nik) throws Exception {
        String id="";
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization","Bearer "+token);
        HttpEntity<String> entity=new HttpEntity<>(headers);
        ResponseEntity<byte[]> jawab=rest.exchange(urlfhir+"/"+jenis+"?identifier=https://fhir.kemkes.go.id/id/nik|"+nik,HttpMethod.GET,entity,byte[].class);
        int kode=jawab.getStatusCode().value();
        if((kode<200)||(kode>=300)){
            throw new Ditolak(kode);
        }
        byte[] balasan=jawab.getBody();
        if(balasan!=null){
            JsonNode root=mapper.readTree(new String(balasan,StandardCharsets.UTF_8));
            for(JsonNode list:root.path("entry")){
                if(!teks(list.path("resource").path("id")).isEmpty()){
                    id=teks(list.path("resource").path("id"));
                }
            }
        }
        return id;
    }

    private Jawaban kirim(RestTemplate rest,String token,String proses,Pasien p,boolean emergency) throws Exception {
        Jawaban j=new Jawaban();
        ObjectNode isi=mapper.createObjectNode();
        isi.put("patient_id",p.id);
        isi.put("patient_name",p.nama);
        isi.put("practitioner_id",p.iddokter);
        isi.put("practitioner_name",p.nmdokter);
        isi.put("organization_id",idorganisasi);
        isi.put("organization_name",namafaskes);
        if(emergency){
            isi.put("type_medical_summary","EMERGENCY");
        }
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("Authorization","Bearer "+token);
        HttpEntity<byte[]> entity=new HttpEntity<>(mapper.writeValueAsString(isi).getBytes(StandardCharsets.UTF_8),headers);
        byte[] balasan;
        try {
            ResponseEntity<byte[]> jawab=rest.exchange(urlssrme+(proses.equals(PERSETUJUAN)?"/chl":"/shl"),HttpMethod.POST,entity,byte[].class);
            j.kode=jawab.getStatusCode().value();
            balasan=jawab.getBody();
        } catch (HttpStatusCodeException e) {
            j.kode=e.getStatusCode().value();
            balasan=e.getResponseBodyAsByteArray();
        }
        JsonNode root=null;
        try {
            if((balasan!=null)&&(balasan.length>0)){
                root=mapper.readTree(new String(balasan,StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            root=null;
        }
        if(root==null){
            j.pesan=j.kode+" jawaban server Satu Sehat tidak bisa dibaca";
        }else{
            JsonNode data=root.path("data");
            j.requestid=teks(root.path("request_id"));
            if(j.requestid.isEmpty()){
                //pada jawaban fault (misalnya 401) request_id berada di dalam objek fault
                j.requestid=teks(root.path("fault").path("request_id"));
            }
            if(j.requestid.isEmpty()){
                j.requestid=teks(root.path("fault").path("detail").path("request_id"));
            }
            j.url=teks(data.path(proses.equals(PERSETUJUAN)?"verificationUrl":"shlinkUrl"));
            j.berlaku=waktu(teks(data.path("expiredAt")),ZoneId.systemDefault());
            j.berlakuutc=waktu(teks(data.path("expiredAt")),ZoneOffset.UTC);
            j.berhasil=(j.kode>=200)&&(j.kode<300)&&(!j.url.isEmpty())&&root.path("success").asBoolean(true);
            if(j.berhasil){
                StringBuilder peringatan=new StringBuilder();
                for(JsonNode list:data.path("warnings")){
                    String isiperingatan=list.isValueNode()?teks(list):list.toString();
                    if(!isiperingatan.isEmpty()){
                        peringatan.append(peringatan.length()==0?"":"; ").append(isiperingatan);
                    }
                }
                if(peringatan.length()>0){
                    j.peringatan="peringatan : "+peringatan;
                }else if(data.path("partial").asBoolean(false)){
                    j.peringatan="data ditampilkan sebagian";
                }
            }else{
                j.url="";
                j.berlaku="";
                j.berlakuutc="";
                String pesan=teks(root.path("fault").path("faultstring"));
                if(pesan.isEmpty()){
                    pesan=teks(root.path("message"));
                }
                String kodedata=data.isTextual()?teks(data):teks(data.path("code"));
                if(pesan.isEmpty()){
                    pesan=kodedata;
                }else if((!kodedata.isEmpty())&&(!pesan.contains(kodedata))){
                    pesan=pesan+" ("+kodedata+")";
                }
                if((j.kode>=200)&&(j.kode<300)&&root.path("success").asBoolean(true)){
                    pesan="jawaban server Satu Sehat tidak berisi alamat halaman yang harus dibuka";
                }else if(pesan.isEmpty()){
                    pesan="permintaan tidak berhasil";
                }
                j.pesan=j.kode+" "+pesan;
                j.perlupersetujuan=proses.equals(BUKARME)&&(kodedata.equalsIgnoreCase("CONSENT_REQUIRED")||pesan.toLowerCase().contains("consent required"));
            }
        }
        return j;
    }

    /** Batas waktu sambung 15 detik dan tunggu jawaban 60 detik. Lewat reflection supaya cocok dengan versi Spring manapun yang dipakai Khanza. */
    private void aturBatasWaktu(RestTemplate rest) {
        Object factory=rest.getRequestFactory();
        try {
            factory.getClass().getMethod("setReadTimeout",int.class).invoke(factory,60000);
        } catch (Throwable e) {
        }
        try {
            factory.getClass().getMethod("setConnectTimeout",int.class).invoke(factory,15000);
        } catch (Throwable e) {
            try {
                ((HttpComponentsClientHttpRequestFactory)factory).getHttpClient().getParams().setIntParameter("http.connection.timeout",15000);
            } catch (Throwable ex) {
            }
        }
    }

    private void tutup(RestTemplate rest) {
        try {
            if(rest!=null){
                ((HttpComponentsClientHttpRequestFactory)rest.getRequestFactory()).destroy();
            }
        } catch (Throwable e) {
        }
    }

    /** Membuka alamat di browser bawaan komputer. Alamat tidak pernah dicetak ke console. */
    private boolean bukaBrowser(String url) {
        try {
            if(Desktop.isDesktopSupported()&&Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)){
                Desktop.getDesktop().browse(new URI(url));
                return true;
            }
        } catch (Throwable e) {
            System.out.println("Notifikasi SSRME : browser bawaan tidak bisa dibuka ("+e.getClass().getSimpleName()+")");
        }
        String os=System.getProperty("os.name","").toLowerCase();
        String[][] perintah;
        if(os.contains("win")){
            perintah=new String[][]{{"rundll32","url.dll,FileProtocolHandler",url}};
        }else if(os.contains("mac")){
            perintah=new String[][]{{"open",url}};
        }else{
            perintah=new String[][]{{"xdg-open",url},{"x-www-browser",url},{"firefox",url},{"google-chrome",url},{"chromium-browser",url},{"chromium",url}};
        }
        for(String[] p:perintah){
            try {
                //keluaran program browser dibuang supaya tidak menumpuk dan membuat browser macet
                ProcessBuilder pb=new ProcessBuilder(p);
                pb.redirectErrorStream(true);
                pb.redirectOutput(new java.io.File(os.contains("win")?"NUL":"/dev/null"));
                pb.start();
                return true;
            } catch (Throwable e) {
            }
        }
        return false;
    }

    /** Dipakai hanya bila browser tidak bisa dibuka otomatis : alamat ditampilkan supaya bisa disalin petugas */
    private void tampilAlamat(String url) {
        JTextArea alamat=new JTextArea(url,6,60);
        alamat.setLineWrap(true);
        alamat.setEditable(false);
        alamat.setFont(new java.awt.Font("Tahoma",0,11));
        alamat.selectAll();
        JOptionPane.showMessageDialog(induk(),new Object[]{
            "Browser tidak bisa dibuka otomatis. Silahkan salin alamat berikut ke browser :",new JScrollPane(alamat),
            "Alamat ini bersifat rahasia dan hanya berlaku sementara, jangan dibagikan ke pihak lain."
        },"Informasi",JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------------------------------------------ pembantu

    /** Alamat dasar API SSRME : URLSSRMESATUSEHAT di setting/database.xml, bila kosong diturunkan dari URLAUTHSATUSEHAT */
    private String alamatSSRME() {
        String url=teks(koneksiDB.URLSSRMESATUSEHAT());
        if(url.isEmpty()){
            String auth=teks(koneksiDB.URLAUTHSATUSEHAT());
            if(auth.contains("/oauth2/")){
                url=auth.substring(0,auth.indexOf("/oauth2/"))+"/ssrme/v2/ntl";
            }
        }
        while(url.endsWith("/")){
            url=url.substring(0,url.length()-1);
        }
        return url;
    }

    /** expiredAt dari Satu Sehat (ISO 8601, UTC atau +07:00) dijadikan jam pada zona waktu yang diminta dengan format yyyy-MM-dd HH:mm:ss */
    private String waktu(String iso,ZoneId zona) {
        try {
            return OffsetDateTime.parse(iso).atZoneSameInstant(zona).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return "";
        }
    }

    private String penyebab(Throwable e) {
        Throwable akar=e;
        while((akar.getCause()!=null)&&(akar.getCause()!=akar)){
            akar=akar.getCause();
        }
        String nama=akar.getClass().getSimpleName();
        if(nama.contains("UnknownHost")){
            return "alamat server tidak dikenal, periksa koneksi internet";
        }else if(nama.contains("Timeout")){
            return "waktu tunggu habis";
        }else if(nama.contains("Connect")||nama.contains("NoRouteToHost")){
            return "sambungan ditolak atau terputus";
        }else if(nama.contains("SSL")){
            return "sambungan aman SSL gagal";
        }
        return nama;
    }

    private String teks(String s) {
        return s==null?"":s.trim();
    }

    private String teks(JsonNode n) {
        return ((n==null)||n.isMissingNode()||n.isNull())?"":n.asText().trim();
    }

    /** Menyesuaikan teks dengan ukuran dan charset latin1 kolom database */
    private String potong(String s,int panjang) {
        StringBuilder sb=new StringBuilder();
        for(char c:teks(s).toCharArray()){
            sb.append(c>255?'?':(c<32?' ':c));
        }
        return sb.length()>panjang?sb.substring(0,panjang):sb.toString();
    }
}

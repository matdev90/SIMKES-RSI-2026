/*
  By Mas Elkhanza
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.Dimension;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.util.ArrayList;
import java.util.List;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimVaksin extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;   
    private int i=0;
    private String link="",json="",idpasien="",iddokter="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();   
    private StringBuilder htmlContent; 
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;  
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public SatuSehatKirimVaksin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","Tanggal Registrasi","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","Stts Rawat","Stts Lanjut",
                "ID Encounter","Vaksin Code","Vaksin System","Kode Vaksin","Vaksin Display","Route Code","Route System",
                "Route Display","Dose Code","Dose System","Dose Unit","No.Batch","Tanggal & Jam Beri","Jml/Kps","Dosis/No",
                "ID Lokasi Satu Sehat","Nama Unit/Poli","Dokter Penanggung Jawab","No.KTP Praktisi","ID Imunisasi Satu Sehat",
                "No.Faktur"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbObat.setModel(tabMode);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 29; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(150);
            }else if(i==2){
                column.setPreferredWidth(105);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(110);
            }else if(i==6){
                column.setPreferredWidth(63);
            }else if(i==7){
                column.setPreferredWidth(63);
            }else if(i==8){
                column.setPreferredWidth(210);
            }else if(i==9){
                column.setPreferredWidth(80);
            }else if(i==10){
                column.setPreferredWidth(170);
            }else if(i==11){
                column.setPreferredWidth(80);
            }else if(i==12){
                column.setPreferredWidth(170);
            }else if(i==13){
                column.setPreferredWidth(90);
            }else if(i==14){
                column.setPreferredWidth(170);
            }else if(i==15){
                column.setPreferredWidth(170);
            }else if(i==16){
                column.setPreferredWidth(60);
            }else if(i==17){
                column.setPreferredWidth(170);
            }else if(i==18){
                column.setPreferredWidth(60);
            }else if(i==19){
                column.setPreferredWidth(70);
            }else if(i==20){
                column.setPreferredWidth(150);
            }else if(i==21){
                column.setPreferredWidth(50);
            }else if(i==22){
                column.setPreferredWidth(50);
            }else if(i==23){
                column.setPreferredWidth(210);
            }else if(i==24){
                column.setPreferredWidth(150);
            }else if(i==25){
                column.setPreferredWidth(150);
            }else if(i==26){
                column.setPreferredWidth(105);
            }else if(i==27){
                column.setPreferredWidth(210);
            }else if(i==28){
                column.setMinWidth(0);
                column.setMaxWidth(0);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        
        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }   
        
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }
    
    

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new widget.PopupMenu();
        ppPilihSemua = new widget.MenuItem();
        ppBersihkan = new widget.MenuItem();
        LoadHTML = new widget.editorpane();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnKirim = new widget.Button();
        BtnUpdate = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel12 = new widget.Label();
        cmbStatus = new widget.ComboBox();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua"); // NOI18N
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(150, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBersihkan.setText("Hilangkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan"); // NOI18N
        ppBersihkan.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data Imunisasi Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(100, 30));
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
        panelGlass8.add(BtnAll);

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png"))); // NOI18N
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim"); // NOI18N
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png"))); // NOI18N
        BtnUpdate.setText("Update");
        BtnUpdate.setToolTipText("Alt+U");
        BtnUpdate.setName("BtnUpdate"); // NOI18N
        BtnUpdate.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnUpdateActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnUpdate);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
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

        jLabel15.setText("Tgl.Registrasi :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel12.setText("Status Kirim :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel12);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Terkirim", "Belum Terkirim", "Belum Lengkap" }));
        cmbStatus.setName("cmbStatus"); // NOI18N
        cmbStatus.setPreferredSize(new java.awt.Dimension(150, 23));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });
        panelGlass9.add(cmbStatus);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(210, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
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

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnPrint,BtnKeluar);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            TCari.requestFocus();
        }else if(tabMode.getRowCount()!=0){            
            try{
                htmlContent = new StringBuilder();
                htmlContent.append(                             
                    "<tr class='isi'>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Lanjut</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Vaksin</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin Display</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route Display</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose Unit</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Batch</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal & Jam Beri</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jml/Kps</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dosis/No</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Lokasi Satu Sehat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Unit/Poli</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Penanggung Jawab</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Praktisi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Imunisasi Satu Sehat</b></td>"+
                    "</tr>"
                );
                for (i = 0; i < tabMode.getRowCount(); i++) {
                    htmlContent.append(
                        "<tr class='isi'>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,16).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,17).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,18).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,19).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,23).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,24).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,25).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,26).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,27).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,28).toString()+"</td>"+
                        "</tr>");
                }
                LoadHTML.setText(
                    "<html>"+
                      "<table width='3000px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                       htmlContent.toString()+
                      "</table>"+
                    "</html>"
                );
                htmlContent=null;

                File g = new File("file2.css");            
                BufferedWriter bg = new BufferedWriter(new FileWriter(g));
                bg.write(
                    ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                    ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                    ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                    ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                    ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                    ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
                );
                bg.close();

                File f = new File("DataSatuSehatImunisasi.html");            
                BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
                bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                            "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                            "<table width='3000px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                "<tr class='isi2'>"+
                                    "<td valign='top' align='center'>"+
                                        "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                        akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                        akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                        "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT IMUNISAS<br><br></font>"+        
                                    "</td>"+
                               "</tr>"+
                            "</table>")
                );
                bw.close();                         
                Desktop.getDesktop().browse(f.toURI());
            }catch(Exception e){
                System.out.println("Notifikasi : "+e);
            }           
        }
        this.setCursor(Cursor.getDefaultCursor());       
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        runBackground(() ->tampil());
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,TCari,BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
        /* ---------------------------------------------------------------
         *  Tahap 1 (di thread tampilan): kumpulkan nomor baris yang dicentang.
         *  Tahap 2 (di latar belakang): kirim satu per satu.
         *
         *  Sebelumnya seluruh pengiriman berjalan di thread tampilan, jadi
         *  jendela membeku selama proses. Untuk puluhan baris - masing-masing
         *  2 kali pencarian IHS ditambah 1 kali POST - itu bisa berjalan
         *  beberapa menit dan terlihat seperti macet.
         * --------------------------------------------------------------- */
        final List<Integer> dipilih = new ArrayList<Integer>();
        for (i = 0; i < tbObat.getRowCount(); i++) {
            if (nz(tbObat.getValueAt(i, 0)).equals("true")
                    && nz(tbObat.getValueAt(i, 27)).equals("")) {
                dipilih.add(Integer.valueOf(i));
            }
        }

        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Tidak ada baris yang dicentang.\n\n"
                    + "Baris yang sudah terkirim tidak perlu dicentang lagi. "
                    + "Untuk melihat baris yang datanya belum lengkap, pakai filter "
                    + "Status Kirim -> \"Belum Lengkap\".");
            return;
        }

        /* Tanpa dialog konfirmasi, sama seperti form kirim SATUSEHAT lain di
         * Khanza. Jumlah baris yang diproses tetap terlihat di console. */
        System.out.println("=== KIRIM Imunisasi | " + dipilih.size()
                + " baris dipilih | mulai " + new java.util.Date() + " ===");

        runBackground(() -> kirimTerpilih(dipilih));
    }//GEN-LAST:event_BtnKirimActionPerformed

    /**
     * Mengirim baris-baris terpilih. Dijalankan di latar belakang supaya
     * jendela tetap bisa digeser dan tidak terlihat macet.
     */
    private void kirimTerpilih(List<Integer> dipilih) {
        int sukses = 0, gagal = 0, dilewati = 0;
        StringBuilder alasanLewat = new StringBuilder();
        StringBuilder alasanGagal = new StringBuilder();

        for (int urut = 0; urut < dipilih.size(); urut++) {
            int r = dipilih.get(urut).intValue();
            String noRawat = nz(tbObat.getValueAt(r, 2));
            String nikPasien = nz(tbObat.getValueAt(r, 5));
            String idEncounter = nz(tbObat.getValueAt(r, 8));
            String kodeVaksin = nz(tbObat.getValueAt(r, 9));
            String nikDokter = nz(tbObat.getValueAt(r, 26));

            System.out.println("[Imunisasi " + (urut + 1) + "/" + dipilih.size() + "] " + noRawat);

            if (nikPasien.length() != 16) {
                dilewati++;
                alasanLewat.append("- ").append(noRawat).append(" : NIK pasien bukan 16 digit\n");
                continue;
            }
            if (nikDokter.length() != 16) {
                dilewati++;
                alasanLewat.append("- ").append(noRawat).append(" : NIK dokter bukan 16 digit\n");
                continue;
            }
            if (idEncounter.equals("")) {
                dilewati++;
                alasanLewat.append("- ").append(noRawat).append(" : Encounter belum terkirim\n");
                continue;
            }
            if (kodeVaksin.equals("")) {
                dilewati++;
                alasanLewat.append("- ").append(noRawat).append(" : mapping vaksin tanpa kode KFA\n");
                continue;
            }
            String sebabBatch = alasanBatch(r);
            if (!sebabBatch.equals("")) {
                dilewati++;
                alasanLewat.append("- ").append(noRawat).append(" : ").append(sebabBatch).append("\n");
                System.out.println("    DILEWATI: " + sebabBatch);
                continue;
            }

            try {
                String idPasien = cekViaSatuSehat.tampilIDPasien(nikPasien);
                if (idPasien.equals("")) {
                    gagal++;
                    alasanGagal.append("- ").append(noRawat).append(" : IHS pasien tidak ditemukan\n");
                    System.out.println("    GAGAL: IHS pasien tidak ditemukan");
                    continue;
                }
                String idPraktisi = cekViaSatuSehat.tampilIDParktisi(nikDokter);
                if (idPraktisi.equals("")) {
                    gagal++;
                    alasanGagal.append("- ").append(noRawat).append(" : IHS praktisi tidak ditemukan\n");
                    System.out.println("    GAGAL: IHS praktisi tidak ditemukan");
                    continue;
                }

                String jsonKirim = payloadImmunization(r, idPasien, idPraktisi, "");
                System.out.println("    Request : " + jsonKirim);

                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                requestEntity = new HttpEntity(jsonKirim, headers);

                String hasilKirim;
                try {
                    hasilKirim = api.getRest().exchange(link + "/Immunization",
                            HttpMethod.POST, requestEntity, String.class).getBody();
                } catch (Exception e) {
                    gagal++;
                    String sebab = potong(pesanGalat(e), 800);
                    alasanGagal.append("- ").append(noRawat).append(" : ").append(sebab).append("\n");
                    System.out.println("    GAGAL: " + sebab);
                    continue;
                }
                System.out.println("    Result  : " + hasilKirim);

                root = mapper.readTree(hasilKirim == null ? "{}" : hasilKirim);
                String idImmunization = root.path("id").asText();
                if (idImmunization.equals("")) {
                    gagal++;
                    alasanGagal.append("- ").append(noRawat).append(" : respons tanpa id : ")
                               .append(potong(hasilKirim, 300)).append("\n");
                    continue;
                }

                String waktu = nz(tbObat.getValueAt(r, 20));
                String tglBeri = (waktu.length() >= 10) ? waktu.substring(0, 10) : "";
                String jamBeri = (waktu.length() >= 19) ? waktu.substring(11, 19) : "00:00:00";

                if (Sequel.menyimpantf2("satu_sehat_immunization", "?,?,?,?,?,?,?", "Imunisasi/Vaksin", 7,
                        new String[]{noRawat, tglBeri, jamBeri,
                            nz(tbObat.getValueAt(r, 11)),
                            nz(tbObat.getValueAt(r, 19)),
                            nz(tbObat.getValueAt(r, 28)),
                            idImmunization})) {
                    tbObat.setValueAt(idImmunization, r, 27);
                    tbObat.setValueAt(false, r, 0);
                    sukses++;
                    System.out.println("    TERKIRIM: " + idImmunization);
                } else {
                    gagal++;
                    alasanGagal.append("- ").append(noRawat)
                               .append(" : terkirim tapi gagal menyimpan ID lokal\n");
                }
            } catch (Exception e) {
                gagal++;
                alasanGagal.append("- ").append(noRawat).append(" : ")
                           .append(potong(e.toString(), 300)).append("\n");
                System.out.println("    GAGAL: " + e);
            }
        }

        /* Hasil lengkap dicetak ke console (cmd), tanpa jendela dialog,
         * sama seperti form kirim SATUSEHAT lain di Khanza. */
        System.out.println("=== SELESAI Imunisasi | terkirim=" + sukses
                + " gagal=" + gagal + " dilewati=" + dilewati + " ===");
        if (alasanLewat.length() > 0) {
            System.out.println("--- Dilewati (data belum lengkap) ---");
            System.out.print(alasanLewat);
        }
        if (alasanGagal.length() > 0) {
            System.out.println("--- Ditolak SATUSEHAT ---");
            System.out.print(alasanGagal);
        }

        tampil();
    }

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemuaActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(true,i,0);
        }
    }//GEN-LAST:event_ppPilihSemuaActionPerformed

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkanActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(false,i,0);
        }
    }//GEN-LAST:event_ppBersihkanActionPerformed

    private void BtnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnUpdateActionPerformed
        final List<Integer> dipilih = new ArrayList<Integer>();
        for (i = 0; i < tbObat.getRowCount(); i++) {
            if (nz(tbObat.getValueAt(i, 0)).equals("true")
                    && !nz(tbObat.getValueAt(i, 27)).equals("")) {
                dipilih.add(Integer.valueOf(i));
            }
        }
        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Centang baris yang sudah terkirim dan ingin diperbarui.");
            return;
        }
        runBackground(() -> updateTerpilih(dipilih));
    }//GEN-LAST:event_BtnUpdateActionPerformed

    /** Memperbarui (PUT) resource Immunization yang sudah ada. */
    private void updateTerpilih(List<Integer> dipilih) {
        int sukses = 0, gagal = 0;
        StringBuilder alasanGagal = new StringBuilder();

        for (int urut = 0; urut < dipilih.size(); urut++) {
            int r = dipilih.get(urut).intValue();
            String noRawat = nz(tbObat.getValueAt(r, 2));
            String idImmunization = nz(tbObat.getValueAt(r, 27));
            String sebabBatch = alasanBatch(r);
            if (!sebabBatch.equals("")) {
                gagal++;
                alasanGagal.append("- ").append(noRawat).append(" : ").append(sebabBatch).append("\n");
                System.out.println("[Update Imunisasi] " + noRawat + " GAGAL: " + sebabBatch);
                continue;
            }
            try {
                String idPasien = cekViaSatuSehat.tampilIDPasien(nz(tbObat.getValueAt(r, 5)));
                String idPraktisi = cekViaSatuSehat.tampilIDParktisi(nz(tbObat.getValueAt(r, 26)));
                if (idPasien.equals("") || idPraktisi.equals("")) {
                    gagal++;
                    alasanGagal.append("- ").append(noRawat).append(" : IHS pasien/praktisi tidak ditemukan\n");
                    continue;
                }

                String jsonKirim = payloadImmunization(r, idPasien, idPraktisi, idImmunization);

                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                requestEntity = new HttpEntity(jsonKirim, headers);

                try {
                    api.getRest().exchange(link + "/Immunization/" + idImmunization,
                            HttpMethod.PUT, requestEntity, String.class).getBody();
                    tbObat.setValueAt(false, r, 0);
                    sukses++;
                    System.out.println("[Update Imunisasi] " + noRawat + " OK");
                } catch (Exception e) {
                    gagal++;
                    String sebab = potong(pesanGalat(e), 800);
                    alasanGagal.append("- ").append(noRawat).append(" : ").append(sebab).append("\n");
                    System.out.println("[Update Imunisasi] " + noRawat + " GAGAL: " + sebab);
                }
            } catch (Exception e) {
                gagal++;
                alasanGagal.append("- ").append(noRawat).append(" : ")
                           .append(potong(e.toString(), 300)).append("\n");
            }
        }

        System.out.println("=== SELESAI Update Imunisasi | diperbarui=" + sukses
                + " gagal=" + gagal + " ===");
        if (alasanGagal.length() > 0) {
            System.out.println("--- Ditolak SATUSEHAT ---");
            System.out.print(alasanGagal);
        }

        tampil();
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
        }
    }//GEN-LAST:event_formWindowOpened

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        if (isDisplayable()) {
            runBackground(() -> tampil());
        }
    }//GEN-LAST:event_cmbStatusActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimVaksin dialog = new SatuSehatKirimVaksin(new javax.swing.JFrame(), true);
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
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Button BtnUpdate;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.ComboBox cmbStatus;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel12;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private widget.PopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.MenuItem ppBersihkan;
    private widget.MenuItem ppPilihSemua;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    /* =====================================================================
     *  Helper: perakit payload + pembersih teks.
     *  Diletakkan di file yang sama supaya tidak ada file/folder baru.
     * ===================================================================== */

    /** Ubah nilai sel tabel jadi String yang aman (null -> ""). */
    private String nz(Object o) {
        return (o == null) ? "" : o.toString();
    }

    /** Escape supaya teks tidak merusak JSON. */
    private String esc(String teks) {
        if (teks == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(teks.length() + 16);
        for (int k = 0; k < teks.length(); k++) {
            char c = teks.charAt(k);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /** Ambil angka saja dari teks; kosong kalau tidak ada angka. */
    private String angka(String teks) {
        if (teks == null) {
            return "";
        }
        String bersih = teks.replaceAll("[^0-9.]", "");
        if (bersih.equals("")) {
            return "";
        }
        try {
            double d = Double.parseDouble(bersih);
            if (d == Math.rint(d)) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Ambil hanya teks pesan dari OperationOutcome.
     *
     * Respons 400 SATUSEHAT berisi beberapa issue; yang penting cuma
     * "details.text", mis. "Element not found: Immunization.lotNumber
     * (RuleNumber: 10306)". Tanpa ini pesan di layar penuh dengan JSON.
     */
    private String ringkasGalat(String body) {
        StringBuilder sb = new StringBuilder();
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\"text\"\\s*:\\s*\"([^\"]*)\"").matcher(body);
            while (m.find()) {
                String t = m.group(1);
                if (t.equalsIgnoreCase("generated") || t.length() < 8) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append(" | ");
                }
                sb.append(t);
            }
        } catch (Exception e) {
            // biarkan kosong, body dipakai apa adanya
        }
        if (sb.length() == 0) {
            return potong(body, 400);
        }
        return sb.toString();
    }

    private String potong(String teks, int maks) {
        if (teks == null) {
            return "";
        }
        return (teks.length() <= maks) ? teks : teks.substring(0, maks);
    }

    /**
     * Ambil pesan galat HTTP beserta isi OperationOutcome-nya.
     *
     * Memakai refleksi dan TIDAK menyebut kelas Spring apa pun, supaya tidak
     * error di semua versi library:
     *   - Spring lama : kelas HttpStatusCodeException belum ada
     *   - Spring baru : method getRawStatusCode() sudah dihapus
     */
    private String pesanGalat(Exception e) {
        if (e == null) {
            return "";
        }
        String status = "";
        String body = "";

        try {
            java.lang.reflect.Method m = e.getClass().getMethod("getStatusCode");
            Object v = m.invoke(e);
            if (v != null) {
                status = v.toString();
            }
        } catch (Exception abaikan) {
            // bukan exception Spring, atau versi berbeda
        }
        if (status.equals("")) {
            try {
                java.lang.reflect.Method m = e.getClass().getMethod("getRawStatusCode");
                Object v = m.invoke(e);
                if (v != null) {
                    status = v.toString();
                }
            } catch (Exception abaikan) {
                // tidak tersedia
            }
        }
        try {
            java.lang.reflect.Method m = e.getClass().getMethod("getResponseBodyAsString");
            Object v = m.invoke(e);
            if (v != null) {
                body = v.toString();
            }
        } catch (Exception abaikan) {
            // tidak tersedia
        }

        StringBuilder sb = new StringBuilder();
        if (!status.equals("")) {
            sb.append("HTTP ").append(status);
        }
        if (!body.equals("")) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(ringkasGalat(body));
        }
        if (sb.length() == 0) {
            sb.append(e.getClass().getSimpleName()).append(": ")
              .append(e.getMessage() == null ? "" : e.getMessage());
        }
        return sb.toString();
    }

    /* ==================================================================
     * CADANGAN LOT & TANGGAL KADALUARSA
     * ------------------------------------------------------------------
     * Hasil cek database: SELURUH baris vaksin (175 baris) tidak punya
     * no_batch, dan data_batch tidak menyimpan tanggal kadaluarsa untuk
     * obat-obat itu. Padahal SATUSEHAT WAJIB menerima:
     *   - Immunization.lotNumber      (RuleNumber 10306)
     *   - Immunization.expirationDate (RuleNumber 10307)
     *
     * Solusinya BERTINGKAT, jadi kalau data batch hanya diisi sekali saja
     * untuk obat vaksin, semua baris lama ikut terpakai:
     *
     *   1. no_batch pada baris itu, dicocokkan persis ke data_batch
     *   2. kalau kosong / tidak ketemu: ambil baris data_batch untuk
     *      kode_brng yang sama (yang tanggal kadaluarsanya paling akhir).
     *      Cukup isi satu baris batch per obat vaksin, selesai.
     *   3. kalau data_batch tetap kosong: BATCH_CADANGAN / ED_CADANGAN
     * ================================================================== */
    private static final String BATCH_CADANGAN = "TIDAK-DICATAT";

    /**
     * Pengganti bila tanggal kadaluarsa tidak ada di data_batch.
     *
     * KOSONG ("") = baris seperti itu DILEWATI dan dicatat alasannya.
     * Isi mis. "2030-12-31" kalau Anda memutuskan tetap mengirim walau
     * tanggalnya bukan tanggal sebenarnya. Kosongkan lagi kapan saja.
     */
    private static final String ED_CADANGAN = "";

    /**
     * true kalau teks berbentuk tanggal MySQL yang sah (yyyy-MM-dd).
     *
     * Data lama sering menyimpan "0000-00-00"; kalau itu dikirim sebagai
     * expirationDate, SATUSEHAT membalas 400 karena bukan tanggal FHIR.
     */
    private boolean validTanggal(String teks) {
        if (teks == null || teks.length() != 10) {
            return false;
        }
        if (!teks.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        return !teks.startsWith("0000") && !teks.startsWith("1000");
    }

    /**
     * Alasan satu baris belum bisa dikirim sebagai Immunization.
     *
     * SATUSEHAT mewajibkan Immunization.lotNumber (RuleNumber 10306) dan
     * Immunization.expirationDate (RuleNumber 10307) untuk dosis yang benar
     * benar diberikan di fasyankes ini. Kalau salah satunya tidak ada,
     * request pasti ditolak 400 - jadi baris seperti ini DILEWATI lebih awal
     * supaya tidak membuang kuota panggilan API.
     *
     * @return string kosong kalau baris siap dikirim
     */
    private String alasanBatch(int r) {
        String[] batch = batchKirim(r);
        if (batch[0].equals("")) {
            return "lotNumber tidak bisa diisi (obat tanpa kode barang)";
        }
        if (batch[1].equals("")) {
            return "obat ini belum punya batch di data_batch, isi satu baris "
                    + "batch untuk obat vaksin tersebut (RuleNumber 10307)";
        }
        return "";
    }

    /**
     * Pasangan lotNumber + expirationDate yang akan dikirim untuk satu baris.
     *
     * @return array 2 elemen: [0] lotNumber, [1] expirationDate
     */
    private String[] batchKirim(int r) {
        String noBatch = nz(tbObat.getValueAt(r, 19)).trim();
        String kodeBrng = nz(tbObat.getValueAt(r, 11)).trim();
        String noFaktur = nz(tbObat.getValueAt(r, 28)).trim();

        String lot = "";
        String ed = "";

        if (!noBatch.equals("")) {
            lot = noBatch;
            ed = nz(Sequel.cariIsi("SELECT data_batch.tgl_kadaluarsa FROM data_batch "
                    + "WHERE data_batch.no_batch='" + noBatch + "' and data_batch.kode_brng='"
                    + kodeBrng + "' and data_batch.no_faktur='" + noFaktur + "'"));
            if (!validTanggal(ed)) {
                ed = "";
            }
        }

        if ((lot.equals("") || ed.equals("")) && !kodeBrng.equals("")) {
            String[] cadangan = batchDariDataBatch(kodeBrng, tanggalBaris(r));
            if (lot.equals("")) {
                lot = cadangan[0];
            }
            if (ed.equals("")) {
                ed = cadangan[1];
            }
        }

        if (lot.equals("") && !kodeBrng.equals("")) {
            lot = BATCH_CADANGAN;
        }
        if (!validTanggal(ed)) {
            ed = validTanggal(ED_CADANGAN) ? ED_CADANGAN : "";
        }
        return new String[]{lot, ed};
    }

    /** Tanggal pemberian obat pada satu baris tabel, format yyyy-MM-dd. */
    private String tanggalBaris(int r) {
        String waktu = nz(tbObat.getValueAt(r, 20));
        return (waktu.length() >= 10) ? waktu.substring(0, 10) : "";
    }

    /**
     * Perkirakan batch yang dipakai untuk sebuah kode barang pada tanggal
     * tertentu, kalau detail_pemberian_obat tidak menyimpan no_batch.
     *
     * Aturannya FEFO (First Expired First Out), sama dengan cara farmasi
     * mengambil obat dari rak:
     *   1. batch yang TANGGAL KADALUARSANYA PALING AWAL dan masih berlaku
     *      pada tanggal pemberian  -> batch yang seharusnya terpakai
     *   2. kalau tidak ada yang mencakup tanggal itu, batch yang tanggal
     *      kadaluarsanya paling dekat dengan tanggal pemberian
     *
     * Batas 1000-01-01 membuang tanggal "0000-00-00" yang banyak terdapat
     * di data lama, supaya tidak terpilih sebagai batch.
     *
     * concat() dipakai karena Sequel.cariIsi() hanya mengembalikan satu
     * kolom; hasilnya "no_batch|tgl_kadaluarsa".
     *
     * @return array 2 elemen: [0] no_batch, [1] tgl_kadaluarsa (bisa kosong)
     */
    private String[] batchDariDataBatch(String kodeBrng, String tanggal) {
        String isi = "";
        if (kodeBrng.equals("")) {
            return new String[]{"", ""};
        }
        String kolom = "SELECT concat(ifnull(data_batch.no_batch,''),'|',"
                + "ifnull(data_batch.tgl_kadaluarsa,'')) FROM data_batch "
                + "WHERE data_batch.kode_brng='" + kodeBrng + "' "
                + "and data_batch.tgl_kadaluarsa>='1000-01-01' ";
        try {
            if (validTanggal(tanggal)) {
                isi = nz(Sequel.cariIsi(kolom + "and data_batch.tgl_kadaluarsa>='"
                        + tanggal + "' ORDER BY data_batch.tgl_kadaluarsa ASC LIMIT 1"));
            }
            if (isi.equals("") && validTanggal(tanggal)) {
                isi = nz(Sequel.cariIsi(kolom + "ORDER BY abs(datediff(data_batch.tgl_kadaluarsa,'"
                        + tanggal + "')) ASC LIMIT 1"));
            }
            if (isi.equals("")) {
                isi = nz(Sequel.cariIsi(kolom + "ORDER BY data_batch.tgl_kadaluarsa ASC LIMIT 1"));
            }
        } catch (Exception e) {
            isi = "";
        }
        int batas = isi.indexOf('|');
        if (batas < 0) {
            return new String[]{"", ""};
        }
        String lot = isi.substring(0, batas).trim();
        String ed = isi.substring(batas + 1).trim();
        if (!validTanggal(ed)) {
            ed = "";
        }
        return new String[]{lot, ed};
    }

    /**
     * Rakit payload Immunization dari satu baris tabel.
     *
     * Field opsional hanya disertakan kalau datanya memang ada, sehingga tidak
     * ada lagi "expirationDate": "" yang membuat SATUSEHAT menolak dengan 400.
     *
     * @param idImmunization kosongkan untuk POST, isi untuk PUT (update)
     */
    private String payloadImmunization(int r, String idPasien, String idPraktisi,
            String idImmunization) {

        String waktu = nz(tbObat.getValueAt(r, 20));
        String[] batch = batchKirim(r);
        String lotKirim = batch[0];
        String tglKadaluarsa = batch[1];

        StringBuilder j = new StringBuilder();
        j.append("{");
        j.append("\"resourceType\":\"Immunization\",");
        if (!idImmunization.equals("")) {
            j.append("\"id\":\"").append(esc(idImmunization)).append("\",");
        }
        j.append("\"status\":\"completed\",");

        j.append("\"vaccineCode\":{\"coding\":[{");
        j.append("\"system\":\"").append(esc(nz(tbObat.getValueAt(r, 10)))).append("\",");
        j.append("\"code\":\"").append(esc(nz(tbObat.getValueAt(r, 9)))).append("\",");
        j.append("\"display\":\"").append(esc(nz(tbObat.getValueAt(r, 12)))).append("\"");
        j.append("}]},");

        j.append("\"patient\":{\"reference\":\"Patient/").append(esc(idPasien)).append("\"},");
        j.append("\"encounter\":{\"reference\":\"Encounter/")
         .append(esc(nz(tbObat.getValueAt(r, 8)))).append("\"},");
        j.append("\"occurrenceDateTime\":\"").append(esc(waktu)).append("\",");
        j.append("\"recorded\":\"").append(esc(waktu)).append("\",");
        j.append("\"primarySource\":true,");

        /* Dua field ini WAJIB (RuleNumber 10306 dan 10307). Selalu ditulis. */
        j.append("\"lotNumber\":\"").append(esc(lotKirim)).append("\",");
        j.append("\"expirationDate\":\"").append(esc(tglKadaluarsa)).append("\",");

        String idLokasi = nz(tbObat.getValueAt(r, 23));
        if (!idLokasi.equals("")) {
            j.append("\"location\":{\"reference\":\"Location/").append(esc(idLokasi));
            j.append("\",\"display\":\"").append(esc(nz(tbObat.getValueAt(r, 24)))).append("\"},");
        }

        String routeCode = nz(tbObat.getValueAt(r, 13));
        if (!routeCode.equals("")) {
            j.append("\"route\":{\"coding\":[{");
            j.append("\"system\":\"").append(esc(nz(tbObat.getValueAt(r, 14)))).append("\",");
            j.append("\"code\":\"").append(esc(routeCode)).append("\",");
            j.append("\"display\":\"").append(esc(nz(tbObat.getValueAt(r, 15)))).append("\"");
            j.append("}]},");
        }

        String jml = angka(nz(tbObat.getValueAt(r, 21)));
        String doseCode = nz(tbObat.getValueAt(r, 16));
        if (!jml.equals("") && !doseCode.equals("")) {
            j.append("\"doseQuantity\":{");
            j.append("\"value\":").append(jml).append(",");
            j.append("\"unit\":\"").append(esc(nz(tbObat.getValueAt(r, 18)))).append("\",");
            j.append("\"system\":\"").append(esc(nz(tbObat.getValueAt(r, 17)))).append("\",");
            j.append("\"code\":\"").append(esc(doseCode)).append("\"");
            j.append("},");
        }

        j.append("\"performer\":[{\"function\":{\"coding\":[{");
        j.append("\"system\":\"http://terminology.hl7.org/CodeSystem/v2-0443\",");
        j.append("\"code\":\"AP\",\"display\":\"Administering Provider\"");
        j.append("}]},");
        j.append("\"actor\":{\"reference\":\"Practitioner/").append(esc(idPraktisi)).append("\"}}],");

        j.append("\"reasonCode\":[{\"coding\":[{");
        j.append("\"system\":\"http://terminology.kemkes.go.id/CodeSystem/immunization-reason\",");
        j.append("\"code\":\"IM-Program\",\"display\":\"Imunisasi Program\"");
        j.append("}]}],");

        /* Kolom aturan_pakai.aturan berisi teks seperti "1 x 1". Versi lama
         * mengambil semua angkanya sehingga "1 x 1" menjadi 11 dan terkirim
         * sebagai doseNumberPositiveInt 11. Khanza tidak menyimpan nomor dosis
         * ke berapa, jadi dipakai 1 (dosis yang diberikan pada kunjungan ini). */
        String dosis = "1";
        j.append("\"protocolApplied\":[{\"doseNumberPositiveInt\":").append(dosis).append("}]");

        j.append("}");
        return j.toString();
    }

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            /* --------------------------------------------------------------
             *  SATU query saja.
             *
             *  Versi sebelumnya punya queryRalan dan queryRanap yang isinya
             *  IDENTIK, sehingga setiap baris muncul dua kali. Kalau petugas
             *  klik "Pilih Semua" lalu "Kirim", resource yang sama dikirim dua
             *  kali ke SATUSEHAT -> Immunization duplikat.
             *
             *  Semua prasyarat LEFT JOIN supaya baris yang belum lengkap tetap
             *  tampil (lihat filter Status Kirim -> "Belum Lengkap").
             * -------------------------------------------------------------- */
            StringBuilder sql = new StringBuilder();
            sql.append("select r.tgl_registrasi,r.jam_reg,r.no_rawat,r.no_rkm_medis,p.nm_pasien,p.no_ktp,");
            sql.append("r.stts,r.status_lanjut,ifnull(e.id_encounter,'') as id_encounter,");
            sql.append("ifnull(mv.vaksin_code,'') as vaksin_code,mv.vaksin_system,mv.kode_brng,");
            sql.append("ifnull(mv.vaksin_display,'') as vaksin_display,mv.route_code,mv.route_system,");
            sql.append("mv.route_display,mv.dose_quantity_code,mv.dose_quantity_system,mv.dose_quantity_unit,");
            sql.append("ifnull(d.no_batch,'') as no_batch,d.tgl_perawatan,d.jam,d.jml,");
            sql.append("ifnull(a.aturan,'') as aturan,ifnull(ml.id_lokasi_satusehat,'') as id_lokasi_satusehat,");
            sql.append("ifnull(pl.nm_poli,'') as nm_poli,ifnull(pg.nama,'') as nama,");
            sql.append("ifnull(pg.no_ktp,'') as ktppraktisi,ifnull(si.id_immunization,'') as id_immunization,");
            sql.append("ifnull(d.no_faktur,'') as no_faktur ");
            sql.append("from detail_pemberian_obat d ");
            sql.append("inner join reg_periksa r on r.no_rawat=d.no_rawat ");
            sql.append("inner join pasien p on p.no_rkm_medis=r.no_rkm_medis ");
            sql.append("inner join satu_sehat_mapping_vaksin mv on mv.kode_brng=d.kode_brng ");
            sql.append("left join satu_sehat_encounter e on e.no_rawat=r.no_rawat ");
            sql.append("left join satu_sehat_mapping_lokasi_ralan ml on ml.kd_poli=r.kd_poli ");
            sql.append("left join poliklinik pl on pl.kd_poli=r.kd_poli ");
            sql.append("left join pegawai pg on pg.nik=r.kd_dokter ");
            sql.append("left join aturan_pakai a on a.no_rawat=d.no_rawat ");
            sql.append("     and a.tgl_perawatan=d.tgl_perawatan and a.jam=d.jam and a.kode_brng=d.kode_brng ");
            sql.append("left join data_batch db on db.no_batch=d.no_batch ");
            sql.append("     and db.kode_brng=d.kode_brng and db.no_faktur=d.no_faktur ");
            sql.append("left join satu_sehat_immunization si on si.no_rawat=d.no_rawat ");
            sql.append("     and si.tgl_perawatan=d.tgl_perawatan and si.jam=d.jam ");
            sql.append("     and si.kode_brng=d.kode_brng and si.no_batch=d.no_batch and si.no_faktur=d.no_faktur ");
            sql.append("where r.tgl_registrasi between ? and ? ");

            if(!TCari.getText().equals("")){
                sql.append("and (r.no_rawat like ? or r.no_rkm_medis like ? or p.nm_pasien like ? or ");
                sql.append("p.no_ktp like ? or mv.kode_brng like ? or mv.vaksin_display like ? or ");
                sql.append("r.stts like ? or r.status_lanjut like ?) ");
            }

            String filter = cmbStatus.getSelectedItem().toString();
            if(filter.equals("Terkirim")){
                sql.append("and si.id_immunization is not null ");
            }else if(filter.equals("Belum Terkirim")){
                sql.append("and si.id_immunization is null ");
            }else if(filter.equals("Belum Lengkap")){
                sql.append("and si.id_immunization is null and (e.id_encounter is null ");
                sql.append("or ifnull(pg.no_ktp,'')='' or ifnull(p.no_ktp,'')='' ");
                sql.append("or ifnull(mv.vaksin_code,'')='' ");
                sql.append("or ifnull(d.no_batch,'')='' or db.tgl_kadaluarsa is null ");
                sql.append("or db.tgl_kadaluarsa<'1000-01-01') ");
            }
            sql.append("order by r.tgl_registrasi,r.no_rawat,d.jam");

            ps = koneksi.prepareStatement(sql.toString());
            try {
                ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(!TCari.getText().equals("")){
                    for(int pidx=3;pidx<=10;pidx++){
                        ps.setString(pidx,"%"+TCari.getText()+"%");
                    }
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        false,rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00",rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("no_ktp"),rs.getString("stts"),rs.getString("status_lanjut"),rs.getString("id_encounter"),rs.getString("vaksin_code"),rs.getString("vaksin_system"),
                        rs.getString("kode_brng"),rs.getString("vaksin_display"),rs.getString("route_code"),rs.getString("route_system"),rs.getString("route_display"),rs.getString("dose_quantity_code"),
                        rs.getString("dose_quantity_system"),rs.getString("dose_quantity_unit"),rs.getString("no_batch"),rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00",
                        rs.getString("jml"),rs.getString("aturan"),rs.getString("id_lokasi_satusehat"),rs.getString("nm_poli"),rs.getString("nama"),rs.getString("ktppraktisi"),
                        rs.getString("id_immunization"),rs.getString("no_faktur")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_Immunization());
        BtnUpdate.setEnabled(akses.getsatu_sehat_kirim_Immunization());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_Immunization());
    }
    
    public JTable getTable(){
        return tbObat;
    }
    
    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> {
                        if (isDisplayable()) {
                            setCursor(Cursor.getDefaultCursor());
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
        }
    }
    
    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }
}

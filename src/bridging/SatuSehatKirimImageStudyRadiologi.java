/*
  by Mas Elkhanza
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
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
public final class SatuSehatKirimImageStudyRadiologi extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;   
    private int i=0;
    private String link="",json="",iddokter="",idpasien="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();  
    private StringBuilder htmlContent;    
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public SatuSehatKirimImageStudyRadiologi(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","Kode Dokter","Nama Dokter Perujuk",
                "No.KTP Dokter","ID Encounter","No.Permintaan","Tgl & Jam Permintaan","Diagnosa Klinis",
                "Nama Pemeriksaan","Radiologi Code","Radiologi System","Radiologi Display","ID Service Request",
                "Kode Pemeriksaan","ID Imaging"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class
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

        for (i = 0; i < 19; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(105);
            }else if(i==2){
                column.setPreferredWidth(70);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(110);
            }else if(i==5){
                column.setPreferredWidth(80);
            }else if(i==6){
                column.setPreferredWidth(150);
            }else if(i==7){
                column.setPreferredWidth(110);
            }else if(i==8){
                column.setPreferredWidth(210);
            }else if(i==9){
                column.setPreferredWidth(110);
            }else if(i==10){
                column.setPreferredWidth(120);
            }else if(i==11){
                column.setPreferredWidth(150);
            }else if(i==12){
                column.setPreferredWidth(150);
            }else if(i==13){
                column.setPreferredWidth(150);
            }else if(i==14){
                column.setPreferredWidth(150);
            }else if(i==15){
                column.setPreferredWidth(150);
            }else if(i==16){
                column.setPreferredWidth(210);
            }else if(i==17){
                column.setMinWidth(0);
                column.setMaxWidth(0);
            }else if(i==18){
                column.setPreferredWidth(110);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
            });
        } 
        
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

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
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
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel18 = new widget.Label();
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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data Service Request Radiologi Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "08-02-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "08-02-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel18.setText("Key Word :");
        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel18);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Terkirim", "Belum Terkirim" }));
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
        internalFrame1.getAccessibleContext().setAccessibleName("::[ Pengiriman Data Imaging Study Radiologi Satu Sehat ]::");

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
        try{
            htmlContent = new StringBuilder();
            htmlContent.append(                             
                "<tr class='isi'>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter Perujuk</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Dokter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Permintaan</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl & Jam Permintaan</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Klinis</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pemeriksaan</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi Code</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi System</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi Display</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Service Request</b></td>"+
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
                    "</tr>");
            }
            LoadHTML.setText(
                "<html>"+
                  "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                   htmlContent.toString()+
                  "</table>"+
                "</html>"
            );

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

            File f = new File("DataSatuSehatServiceRequestRadiologi.html");            
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
            bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                        "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                        "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                            "<tr class='isi2'>"+
                                "<td valign='top' align='center'>"+
                                    "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                    akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                    akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                    "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT SERVICE REQUEST RADIOLOGI<br><br></font>"+        
                                "</td>"+
                           "</tr>"+
                        "</table>")
            );
            bw.close();                         
            Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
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
        tampil();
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
        /* ------------------------------------------------------------------
         *  Kenapa method ini ditulis ulang
         *
         *  1. Orthanc di Khanza memakai Basic Auth (USERORTHANC :
         *     PASSORTHANC). Versi lama memanggil /tools/find TANPA header
         *     Authorization, jadi Orthanc yang mengaktifkan autentikasi
         *     membalas 401 dan SELURUH baris gagal tanpa penjelasan -
         *     exception-nya ditelan catch dan hanya tercetak sebagai
         *     "Notifikasi ImagingStudy : ...".
         *
         *  2. StudyDate / StudyTime kosong membuat substring(0,2) melempar
         *     StringIndexOutOfBounds, sehingga study tanpa jam dicatat
         *     sebagai gagal padahal Orthanc punya datanya.
         *
         *  3. Pencarian hanya lewat AccessionNumber. Kalau modalitas tidak
         *     mengirim accession number ke PACS, study tidak pernah
         *     ditemukan. Sekarang ada pencarian cadangan lewat PatientID
         *     + StudyDate.
         *
         *  4. Setiap instance diambil satu per satu (1 HTTP per instance),
         *     untuk CT 300 slice itu 300 panggilan. Sekarang memakai
         *     ?expand sehingga cukup 1 panggilan per series.
         *
         *  5. Tidak ada ringkasan, tidak ada alasan per baris, dan baris
         *     kembar (ralan + ranap) bisa terkirim dua kali.
         * ------------------------------------------------------------------ */
        int sukses = 0, gagal = 0, dilewati = 0;
        StringBuilder lewat = new StringBuilder();
        StringBuilder galat = new StringBuilder();
        java.util.Set<String> sudah = new java.util.HashSet<String>();

        System.out.println("=== KIRIM ImagingStudy | mulai " + new java.util.Date() + " ===");

        for (i = 0; i < tbObat.getRowCount(); i++) {
            if (!nz(tbObat.getValueAt(i, 0)).equals("true")) {
                continue;
            }

            String noOrder = nz(tbObat.getValueAt(i, 9));
            String kdJenis = nz(tbObat.getValueAt(i, 17));
            String idServiceRequest = nz(tbObat.getValueAt(i, 16));
            String idLama = nz(tbObat.getValueAt(i, 18));
            String nikPasien = nz(tbObat.getValueAt(i, 4));
            String noRM = nz(tbObat.getValueAt(i, 2));
            String tanggalMinta = nz(tbObat.getValueAt(i, 10));

            if (!idLama.equals("")) {
                dilewati++;
                lewat.append("- ").append(noOrder).append(" / ").append(kdJenis)
                     .append(" : sudah pernah dikirim (").append(idLama).append(")\n");
                continue;
            }
            if (idServiceRequest.equals("")) {
                dilewati++;
                lewat.append("- ").append(noOrder).append(" / ").append(kdJenis)
                     .append(" : ServiceRequest radiologi belum terkirim\n");
                continue;
            }
            if (!sudah.add(noOrder + "|" + kdJenis)) {
                dilewati++;
                lewat.append("- ").append(noOrder).append(" / ").append(kdJenis)
                     .append(" : baris kembar (rawat jalan & rawat inap), dikirim sekali saja\n");
                continue;
            }
            if (nikPasien.length() != 16) {
                dilewati++;
                lewat.append("- ").append(noOrder).append(" : NIK pasien bukan 16 digit\n");
                continue;
            }

            try {
                String idPasien = cekViaSatuSehat.tampilIDPasien(nikPasien);
                if (idPasien.equals("")) {
                    gagal++;
                    galat.append("- ").append(noOrder).append(" : IHS pasien tidak ditemukan\n");
                    continue;
                }

                orthancGalat = "";
                JsonNode study = cariStudyOrthanc(noOrder, noRM, tanggalMinta);
                if (study == null) {
                    if (orthancGalat.equals("")) {
                        dilewati++;
                        lewat.append("- ").append(noOrder)
                             .append(" : study tidak ditemukan di Orthanc (accession ")
                             .append(noOrder).append(")\n");
                    } else {
                        gagal++;
                        galat.append("- ").append(noOrder).append(" : ").append(orthancGalat).append("\n");
                    }
                    continue;
                }

                String jsonKirim = rakitImagingStudy(study, idPasien, idServiceRequest,
                        noOrder, tanggalMinta);
                if (jsonKirim.equals("")) {
                    gagal++;
                    galat.append("- ").append(noOrder).append(" : tanggal study tidak terbaca\n");
                    continue;
                }

                headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType("application/fhir+json"));
                headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                requestEntity = new HttpEntity(jsonKirim, headers);

                System.out.println("URL : " + link + "/ImagingStudy");
                System.out.println("Request JSON : " + jsonKirim);

                String hasil;
                try {
                    hasil = api.getRest().exchange(link + "/ImagingStudy",
                            HttpMethod.POST, requestEntity, String.class).getBody();
                } catch (Exception e) {
                    gagal++;
                    String sebab = potong(pesanGalat(e), 500);
                    galat.append("- ").append(noOrder).append(" : ").append(sebab).append("\n");
                    System.out.println("    GAGAL: " + sebab);
                    continue;
                }
                System.out.println("Result JSON : " + hasil);

                root = mapper.readTree(hasil == null ? "{}" : hasil);
                String idImaging = root.path("id").asText();
                if (idImaging.equals("")) {
                    gagal++;
                    galat.append("- ").append(noOrder).append(" : respons tanpa id : ")
                         .append(potong(hasil, 300)).append("\n");
                    continue;
                }

                if (Sequel.menyimpantf2("satu_sehat_imagingstudy_radiologi", "?,?,?,?", "No.Order", 4,
                        new String[]{noOrder, kdJenis, idServiceRequest, idImaging})) {
                    tbObat.setValueAt(idImaging, i, 18);
                    tbObat.setValueAt(false, i, 0);
                    sukses++;
                    System.out.println("    TERKIRIM: " + idImaging);
                } else {
                    gagal++;
                    galat.append("- ").append(noOrder)
                         .append(" : terkirim tapi gagal menyimpan ID lokal\n");
                }
            } catch (Exception e) {
                gagal++;
                galat.append("- ").append(noOrder).append(" : ")
                     .append(potong(pesanGalat(e), 400)).append("\n");
            }
        }

        System.out.println("=== SELESAI ImagingStudy | terkirim=" + sukses
                + " gagal=" + gagal + " dilewati=" + dilewati + " ===");
        if (lewat.length() > 0) {
            System.out.println("--- Dilewati ---");
            System.out.print(lewat);
        }
        if (galat.length() > 0) {
            System.out.println("--- Gagal ---");
            System.out.print(galat);
        }
    }//GEN-LAST:event_BtnKirimActionPerformed

    /* Pesan galat Orthanc terakhir, supaya baris yang tidak menemukan study
     * bisa dibedakan dari baris yang Orthanc-nya tidak bisa dihubungi. */
    private String orthancGalat = "";

    private String nz(Object o) {
        return (o == null) ? "" : o.toString().trim();
    }

    private String potong(String teks, int maks) {
        if (teks == null) {
            return "";
        }
        return (teks.length() <= maks) ? teks : teks.substring(0, maks);
    }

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

    /**
     * Ambil status + isi badan respons dari exception Spring, tanpa menyebut
     * kelas versi tertentu (getStatusCode ada di Spring lama dan baru,
     * getRawStatusCode sudah dihapus di Spring 6).
     */
    private String pesanGalat(Exception e) {
        if (e == null) {
            return "";
        }
        String status = "";
        String body = "";
        try {
            Object v = e.getClass().getMethod("getStatusCode").invoke(e);
            if (v != null) {
                status = v.toString();
            }
        } catch (Exception abaikan) {
            // bukan exception Spring
        }
        if (status.equals("")) {
            try {
                Object v = e.getClass().getMethod("getRawStatusCode").invoke(e);
                if (v != null) {
                    status = v.toString();
                }
            } catch (Exception abaikan) {
                // tidak tersedia
            }
        }
        try {
            Object v = e.getClass().getMethod("getResponseBodyAsString").invoke(e);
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
            sb.append(body);
        }
        if (sb.length() == 0) {
            sb.append(e.getClass().getSimpleName()).append(": ")
              .append(e.getMessage() == null ? "" : e.getMessage());
        }
        return sb.toString();
    }

    /** URL Orthanc lengkap, port hanya ditambahkan kalau belum ada. */
    private String urlOrthanc() {
        String url = koneksiDB.URLORTHANC();
        String port = koneksiDB.PORTORTHANC();
        if (url == null) {
            return "";
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (port == null || port.trim().equals("")) {
            return url;
        }
        String tanpaSkema = url.contains("://") ? url.substring(url.indexOf("://") + 3) : url;
        if (tanpaSkema.contains(":")) {
            return url;
        }
        return url + ":" + port.trim();
    }

    /** Header Orthanc lengkap dengan Basic Auth dari setting koneksiDB. */
    private HttpHeaders headersOrthanc() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        try {
            String dasar = koneksiDB.USERORTHANC() + ":" + koneksiDB.PASSORTHANC();
            String token = java.util.Base64.getEncoder().encodeToString(dasar.getBytes("UTF-8"));
            h.add("Authorization", "Basic " + token);
        } catch (Exception e) {
            System.out.println("Notif : gagal menyiapkan auth Orthanc : " + e);
        }
        return h;
    }

    /** GET ke Orthanc, null kalau gagal (alasan masuk ke orthancGalat). */
    private JsonNode bacaOrthanc(String path) {
        String url = urlOrthanc() + path;
        try {
            String hasil = api.getRest().exchange(url, HttpMethod.GET,
                    new HttpEntity(headersOrthanc()), String.class).getBody();
            return mapper.readTree(hasil == null ? "{}" : hasil);
        } catch (Exception e) {
            orthancGalat = "Orthanc " + url + " : " + potong(pesanGalat(e), 300);
            System.out.println("    GAGAL Orthanc: " + orthancGalat);
            return null;
        }
    }

    /**
     * Cari study di Orthanc.
     *
     * Pertama lewat AccessionNumber, karena itu yang menghubungkan order
     * Khanza dengan study DICOM. Kalau tidak ketemu (banyak modalitas tidak
     * mengirim accession), dicoba lagi lewat PatientID + StudyDate.
     */
    private JsonNode cariStudyOrthanc(String noOrder, String noRM, String tanggalMinta) {
        JsonNode study = cariStudyOrthancSatu("{\"Level\":\"Study\",\"Expand\":true,\"Query\":{\"AccessionNumber\":\""
                + esc(noOrder) + "\"}}");
        if (study != null) {
            System.out.println("    Study ditemukan lewat AccessionNumber " + noOrder);
            return study;
        }
        String studyDate = "";
        if (tanggalMinta.length() >= 10) {
            studyDate = tanggalMinta.substring(0, 10).replaceAll("-", "");
        }
        if (!noRM.equals("") && studyDate.length() == 8) {
            orthancGalat = "";
            study = cariStudyOrthancSatu("{\"Level\":\"Study\",\"Expand\":true,\"Query\":{\"StudyDate\":\""
                    + studyDate + "\",\"PatientID\":\"" + esc(noRM) + "\"}}");
            if (study != null) {
                System.out.println("    Study ditemukan lewat PatientID " + noRM + " tanggal " + studyDate);
                return study;
            }
        }
        return null;
    }

    private JsonNode cariStudyOrthancSatu(String queryJson) {
        String url = urlOrthanc() + "/tools/find";
        try {
            System.out.println("    Orthanc : " + url + " | " + queryJson);
            String hasil = api.getRest().exchange(url, HttpMethod.POST,
                    new HttpEntity(queryJson, headersOrthanc()), String.class).getBody();
            JsonNode akar = mapper.readTree(hasil == null ? "[]" : hasil);
            if (akar.size() == 0) {
                return null;
            }
            return akar.get(0);
        } catch (Exception e) {
            orthancGalat = "Orthanc " + url + " : " + potong(pesanGalat(e), 300);
            System.out.println("    GAGAL Orthanc: " + orthancGalat);
            return null;
        }
    }

    /** StudyDate (yyyyMMdd) + StudyTime (HHmmss.fff) -> ISO 8601 +07:00. */
    private String waktuStudi(String studyDate, String studyTime, String cadangan) {
        String tanggal = "";
        if (studyDate != null && studyDate.trim().length() >= 8) {
            String d = studyDate.trim();
            tanggal = d.substring(0, 4) + "-" + d.substring(4, 6) + "-" + d.substring(6, 8);
        } else if (cadangan != null && cadangan.length() >= 10) {
            tanggal = cadangan.substring(0, 10);
        }
        if (tanggal.equals("")) {
            return "";
        }

        String jam = "";
        if (studyTime != null && !studyTime.trim().equals("")) {
            String t = studyTime.trim();
            if (t.contains(".")) {
                t = t.substring(0, t.indexOf('.'));
            }
            if (t.length() >= 6) {
                jam = t.substring(0, 2) + ":" + t.substring(2, 4) + ":" + t.substring(4, 6);
            } else if (t.length() == 4) {
                jam = t.substring(0, 2) + ":" + t.substring(2, 4) + ":00";
            }
        }
        if (jam.equals("") && cadangan != null && cadangan.length() >= 19) {
            jam = cadangan.substring(11, 19);
        }
        if (jam.equals("")) {
            jam = "00:00:00";
        }
        return tanggal + "T" + jam + "+07:00";
    }

    /**
     * Rakit payload ImagingStudy dari satu study Orthanc.
     *
     * Instance diambil lewat ?expand supaya tidak perlu satu panggilan HTTP
     * per slice. Kalau expand tidak tersedia, jatuh ke cara lama per
     * instance.
     *
     * @return string kosong kalau tanggal study tidak bisa ditentukan
     */
    private String rakitImagingStudy(JsonNode study, String idPasien, String idServiceRequest,
            String accessionNumber, String tanggalMinta) throws Exception {

        JsonNode mainTags = study.path("MainDicomTags");
        String studyUID = mainTags.path("StudyInstanceUID").asText();
        String started = waktuStudi(mainTags.path("StudyDate").asText(),
                mainTags.path("StudyTime").asText(), tanggalMinta);
        if (started.equals("") || studyUID.equals("")) {
            return "";
        }

        JsonNode seriesNode = study.path("Series");
        StringBuilder jsonSeries = new StringBuilder();
        java.util.Set<String> modalitas = new java.util.LinkedHashSet<String>();
        int totalInstance = 0;
        int jumlahSeries = 0;

        for (int s = 0; s < seriesNode.size(); s++) {
            String seriesID = seriesNode.get(s).asText();
            JsonNode seriesRoot = bacaOrthanc("/series/" + seriesID);
            if (seriesRoot == null) {
                continue;
            }
            String seriesUID = seriesRoot.path("MainDicomTags").path("SeriesInstanceUID").asText();
            String modality = seriesRoot.path("MainDicomTags").path("Modality").asText();
            if (modality.equals("")) {
                modality = "OT";
            }
            modalitas.add(modality);

            JsonNode instNode = bacaOrthanc("/series/" + seriesID + "/instances?expand");
            if (instNode == null) {
                continue;
            }

            StringBuilder jsonInstance = new StringBuilder();
            int jumlahInstance = 0;
            for (int x = 0; x < instNode.size(); x++) {
                JsonNode inst = instNode.get(x);
                String sopUID = inst.path("MainDicomTags").path("SOPInstanceUID").asText();
                String sopClass = inst.path("MainDicomTags").path("SOPClassUID").asText();

                if (sopUID.equals("")) {
                    /* expand tidak tersedia: ambil satu per satu seperti versi lama */
                    String instId = inst.path("ID").asText();
                    if (instId.equals("")) {
                        continue;
                    }
                    JsonNode detail = bacaOrthanc("/instances/" + instId);
                    if (detail == null) {
                        continue;
                    }
                    sopUID = detail.path("MainDicomTags").path("SOPInstanceUID").asText();
                    sopClass = detail.path("MainDicomTags").path("SOPClassUID").asText();
                }
                if (sopUID.equals("")) {
                    continue;
                }
                if (sopClass.equals("")) {
                    sopClass = "1.2.840.10008.5.1.4.1.1.7";
                }

                if (jsonInstance.length() > 0) {
                    jsonInstance.append(",");
                }
                jsonInstance.append("{")
                           .append("\"uid\":\"").append(esc(sopUID)).append("\",")
                           .append("\"sopClass\":{")
                           .append("\"system\":\"urn:ietf:rfc:3986\",")
                           .append("\"code\":\"urn:oid:").append(esc(sopClass)).append("\"")
                           .append("},")
                           .append("\"number\":").append(x + 1)
                           .append("}");
                jumlahInstance++;
                totalInstance++;
            }

            if (jumlahInstance == 0) {
                continue;
            }

            if (jsonSeries.length() > 0) {
                jsonSeries.append(",");
            }
            jumlahSeries++;
            jsonSeries.append("{")
                      .append("\"uid\":\"").append(esc(seriesUID)).append("\",")
                      .append("\"number\":").append(jumlahSeries).append(",")
                      .append("\"modality\":{")
                      .append("\"system\":\"http://dicom.nema.org/resources/ontology/DCM\",")
                      .append("\"code\":\"").append(esc(modality)).append("\"")
                      .append("},")
                      .append("\"numberOfInstances\":").append(jumlahInstance).append(",")
                      .append("\"started\":\"").append(started).append("\",")
                      .append("\"instance\":[").append(jsonInstance).append("]")
                      .append("}");
        }

        if (jumlahSeries == 0) {
            return "";
        }

        StringBuilder modalitasJson = new StringBuilder();
        for (String m : modalitas) {
            if (modalitasJson.length() > 0) {
                modalitasJson.append(",");
            }
            modalitasJson.append("{\"system\":\"http://dicom.nema.org/resources/ontology/DCM\",\"code\":\"")
                         .append(esc(m)).append("\"}");
        }

        StringBuilder j = new StringBuilder();
        j.append("{");
        j.append("\"resourceType\":\"ImagingStudy\",");
        j.append("\"identifier\":[");
        j.append("{\"system\":\"http://sys-ids.kemkes.go.id/acsn/").append(esc(koneksiDB.IDSATUSEHAT()))
         .append("\",\"value\":\"").append(esc(accessionNumber)).append("\"},");
        j.append("{\"system\":\"urn:dicom:uid\",\"value\":\"urn:oid:").append(esc(studyUID)).append("\"}");
        j.append("],");
        j.append("\"status\":\"available\",");
        j.append("\"modality\":[").append(modalitasJson).append("],");
        j.append("\"subject\":{\"reference\":\"Patient/").append(esc(idPasien)).append("\"},");
        j.append("\"basedOn\":[{\"reference\":\"ServiceRequest/").append(esc(idServiceRequest)).append("\"}],");
        j.append("\"started\":\"").append(started).append("\",");
        j.append("\"numberOfSeries\":").append(jumlahSeries).append(",");
        j.append("\"numberOfInstances\":").append(totalInstance).append(",");
        j.append("\"series\":[").append(jsonSeries).append("]");
        j.append("}");
        return j.toString();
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

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        tampil();
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            tampil();
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimImageStudyRadiologi dialog = new SatuSehatKirimImageStudyRadiologi(new javax.swing.JFrame(), true);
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
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.ComboBox cmbStatus;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppPilihSemua;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    
   private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        String queryRalan
                = "select reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, "
                + "reg_periksa.kd_dokter, pegawai.nama, pegawai.no_ktp as ktpdokter, "
                + "satu_sehat_encounter.id_encounter, permintaan_radiologi.noorder, "
                + "permintaan_radiologi.tgl_permintaan, permintaan_radiologi.jam_permintaan, "
                + "permintaan_radiologi.diagnosa_klinis, jns_perawatan_radiologi.nm_perawatan, "
                + "satu_sehat_mapping_radiologi.code, satu_sehat_mapping_radiologi.system, "
                + "satu_sehat_mapping_radiologi.display, "
                + "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest, "
                + "permintaan_pemeriksaan_radiologi.kd_jenis_prw, "
                + "ifnull(satu_sehat_imagingstudy_radiologi.id_imaging,'') as id_imaging "
                + "from reg_periksa "
                + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                + "inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "
                + "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "
                + "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "
                + "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "
                + "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "
                + "left join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "
                + "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "left join satu_sehat_imagingstudy_radiologi on satu_sehat_imagingstudy_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "
                + "and satu_sehat_imagingstudy_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "where exists (select 1 from mutasi_berkas "
                + "where mutasi_berkas.no_rawat=reg_periksa.no_rawat "
                + "and mutasi_berkas.kembali >= ? "
                + "and mutasi_berkas.kembali < date_add(?, interval 1 day)) "
                + (TCari.getText().equals("") ? ""
                : "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "
                + "pasien.nm_pasien like ? or pasien.no_ktp like ? or pegawai.nama like ? or "
                + "jns_perawatan_radiologi.nm_perawatan like ? or satu_sehat_mapping_radiologi.code like ? or permintaan_radiologi.noorder like ?)");
     
        String queryRanap
                = "select reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, "
                + "reg_periksa.kd_dokter, pegawai.nama, pegawai.no_ktp as ktpdokter, "
                + "satu_sehat_encounter.id_encounter, permintaan_radiologi.noorder, "
                + "permintaan_radiologi.tgl_permintaan, permintaan_radiologi.jam_permintaan, "
                + "permintaan_radiologi.diagnosa_klinis, jns_perawatan_radiologi.nm_perawatan, "
                + "satu_sehat_mapping_radiologi.code, satu_sehat_mapping_radiologi.system, "
                + "satu_sehat_mapping_radiologi.display, "
                + "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest, "
                + "permintaan_pemeriksaan_radiologi.kd_jenis_prw, "
                + "ifnull(satu_sehat_imagingstudy_radiologi.id_imaging,'') as id_imaging "
                + "from reg_periksa "
                + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                + "inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "
                + "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "
                + "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "
                + "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "
                + "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "
                + "left join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "
                + "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "left join satu_sehat_imagingstudy_radiologi on satu_sehat_imagingstudy_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "
                + "and satu_sehat_imagingstudy_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "where exists (select 1 from kamar_inap "
                + "where kamar_inap.no_rawat=reg_periksa.no_rawat "
                + "and kamar_inap.tgl_keluar between ? and ?)";
        
        // Add conditions based on cmbStatus selection
            if (cmbStatus.getSelectedItem().toString().equals("Terkirim")) {
                queryRalan += " and satu_sehat_imagingstudy_radiologi.id_imaging IS NOT NULL";
                queryRanap += " and satu_sehat_imagingstudy_radiologi.id_imaging IS NOT NULL";
            }

            if (cmbStatus.getSelectedItem().toString().equals("Belum Terkirim")) {
                queryRalan += " and satu_sehat_imagingstudy_radiologi.id_imaging IS NULL";
                queryRanap += " and satu_sehat_imagingstudy_radiologi.id_imaging IS NULL";
            }

            // Prepare and execute the query for Ralan
            ps = koneksi.prepareStatement(queryRalan);

        ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
        ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));

        if (!TCari.getText().equals("")) {
            for (int i = 3; i <= 10; i++) {
                ps.setString(i, "%" + TCari.getText() + "%");
            }
        }

        rs = ps.executeQuery();
        while (rs.next()) {
            tabMode.addRow(new Object[]{
                false,
                rs.getString("no_rawat"),
                rs.getString("no_rkm_medis"),
                rs.getString("nm_pasien"),
                rs.getString("no_ktp"),
                rs.getString("kd_dokter"),
                rs.getString("nama"),
                rs.getString("ktpdokter"),
                rs.getString("id_encounter"),
                rs.getString("noorder"),
                rs.getString("tgl_permintaan") + " " + rs.getString("jam_permintaan"),
                rs.getString("diagnosa_klinis"),
                rs.getString("nm_perawatan"),
                rs.getString("code"),
                rs.getString("system"),
                rs.getString("display"),
                rs.getString("id_servicerequest"),
                rs.getString("kd_jenis_prw"),
                rs.getString("id_imaging")   // <<< TAMBAHAN BARU
            });
        }

        rs.close();
        ps.close();


        
        ps = koneksi.prepareStatement(queryRanap);
        
        ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
        ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));

        rs = ps.executeQuery();
        while (rs.next()) {
            tabMode.addRow(new Object[]{
                false,
                rs.getString("no_rawat"),
                rs.getString("no_rkm_medis"),
                rs.getString("nm_pasien"),
                rs.getString("no_ktp"),
                rs.getString("kd_dokter"),
                rs.getString("nama"),
                rs.getString("ktpdokter"),
                rs.getString("id_encounter"),
                rs.getString("noorder"),
                rs.getString("tgl_permintaan") + " " + rs.getString("jam_permintaan"),
                rs.getString("diagnosa_klinis"),
                rs.getString("nm_perawatan"),
                rs.getString("code"),
                rs.getString("system"),
                rs.getString("display"),
                rs.getString("id_servicerequest"),
                rs.getString("kd_jenis_prw"),
                rs.getString("id_imaging")   // <<< TAMBAHAN BARU
            });
        }

        rs.close();
        ps.close();

    } catch (Exception e) {
        System.out.println("Notifikasi : " + e);
    }

    LCount.setText("" + tabMode.getRowCount());
}
 

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
    }
    
    public JTable getTable(){
        return tbObat;
    }
}

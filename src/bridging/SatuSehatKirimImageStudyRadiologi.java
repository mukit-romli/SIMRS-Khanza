/*
  by Mas Elkhanza
 */
package bridging;

import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;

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
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private String link = "", json = "", iddokter = "", idpasien = "";
    private ApiSatuSehat api = new ApiSatuSehat();
    private ApiOrthanc apiOrthanc = new ApiOrthanc();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat = new SatuSehatCekNIK();
    private StringBuilder htmlContent;

    /**
     * Creates new form DlgKamar
     *
     * @param parent
     * @param modal
     */
    public SatuSehatKirimImageStudyRadiologi(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10, 2);
        setSize(628, 674);

        tabMode = new DefaultTableModel(null, new String[]{
            "P", "No.Rawat", "No.RM", "Nama Pasien", "No.KTP Pasien", "Kode Dokter", "Nama Dokter Perujuk",
            "No.KTP Dokter", "ID Encounter", "No.Permintaan", "Tgl & Jam Permintaan", "Diagnosa Klinis",
            "Nama Pemeriksaan", "Radiologi Code", "Radiologi System", "Radiologi Display", "ID Service Request",
            "Kode Pemeriksaan", "ID Imaging"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                boolean a = false;
                if (colIndex == 0) {
                    a = true;
                }
                return a;
            }
            Class[] types = new Class[]{
                java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
        tbObat.setModel(tabMode);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 19; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(20);
            } else if (i == 1) {
                column.setPreferredWidth(105);
            } else if (i == 2) {
                column.setPreferredWidth(70);
            } else if (i == 3) {
                column.setPreferredWidth(150);
            } else if (i == 4) {
                column.setPreferredWidth(110);
            } else if (i == 5) {
                column.setPreferredWidth(80);
            } else if (i == 6) {
                column.setPreferredWidth(150);
            } else if (i == 7) {
                column.setPreferredWidth(110);
            } else if (i == 8) {
                column.setPreferredWidth(210);
            } else if (i == 9) {
                column.setPreferredWidth(110);
            } else if (i == 10) {
                column.setPreferredWidth(120);
            } else if (i == 11) {
                column.setPreferredWidth(150);
            } else if (i == 12) {
                column.setPreferredWidth(150);
            } else if (i == 13) {
                column.setPreferredWidth(150);
            } else if (i == 14) {
                column.setPreferredWidth(150);
            } else if (i == 15) {
                column.setPreferredWidth(150);
            } else if (i == 16) {
                column.setPreferredWidth(210);
            } else if (i == 17) {
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 18) {
                column.setPreferredWidth(110);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
            });
        }

        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }

        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"
                + ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"
                + ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"
                + ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
                + ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"
                + ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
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
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        BtnCekImaging = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data ImagingStudy Radiologi Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        BtnAll.setMnemonic('M');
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
        BtnKirim.setMnemonic('K');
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
        BtnPrint.setMnemonic('T');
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

        BtnCekImaging.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnCekImaging.setMnemonic('K');
        BtnCekImaging.setText("Cek ID ImagingStudy");
        BtnCekImaging.setToolTipText("Alt+K");
        BtnCekImaging.setName("BtnCekImaging"); // NOI18N
        BtnCekImaging.setPreferredSize(new java.awt.Dimension(170, 30));
        BtnCekImaging.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCekImagingActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnCekImaging);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Registrasi :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "19-04-2026" }));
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

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "19-04-2026" }));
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
        TCari.setPreferredSize(new java.awt.Dimension(210, 23));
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
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            htmlContent = new StringBuilder();
            htmlContent.append(
                    "<tr class='isi'>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter Perujuk</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Dokter</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Permintaan</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl & Jam Permintaan</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Klinis</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pemeriksaan</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi Code</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi System</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Radiologi Display</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Service Request</b></td>"
                    + "</tr>"
            );
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                        "<tr class='isi'>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 1).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 2).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 3).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 4).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 5).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 6).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 7).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 8).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 9).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 10).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 11).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 12).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 13).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 14).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 15).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 16).toString() + "</td>"
                        + "</tr>");
            }
            LoadHTML.setText(
                    "<html>"
                    + "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"
                    + htmlContent.toString()
                    + "</table>"
                    + "</html>"
            );

            File g = new File("file2.css");
            BufferedWriter bg = new BufferedWriter(new FileWriter(g));
            bg.write(
                    ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"
                    + ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"
                    + ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"
                    + ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
                    + ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"
                    + ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
            );
            bg.close();

            File f = new File("DataSatuSehatServiceRequestRadiologi.html");
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(LoadHTML.getText().replaceAll("<head>", "<head>"
                    + "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"
                    + "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"
                    + "<tr class='isi2'>"
                    + "<td valign='top' align='center'>"
                    + "<font size='4' face='Tahoma'>" + akses.getnamars() + "</font><br>"
                    + akses.getalamatrs() + ", " + akses.getkabupatenrs() + ", " + akses.getpropinsirs() + "<br>"
                    + akses.getkontakrs() + ", E-mail : " + akses.getemailrs() + "<br><br>"
                    + "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT SERVICE REQUEST RADIOLOGI<br><br></font>"
                    + "</td>"
                    + "</tr>"
                    + "</table>")
            );
            bw.close();
            Desktop.getDesktop().browse(f.toURI());
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
         for (i = 0; i < tbObat.getRowCount(); i++) {
            if (tbObat.getValueAt(i, 0).toString().equals("true")
                    && !tbObat.getValueAt(i, 16).toString().equals("")
                    && tbObat.getValueAt(i, 18).toString().equals("")) {
                try {
                    String idServiceRequest = tbObat.getValueAt(i, 16).toString();
                    String accessionNumber = tbObat.getValueAt(i, 9).toString();
                    String kdJenisPrw = tbObat.getValueAt(i, 17).toString();
                    String namaPasien = tbObat.getValueAt(i, 3).toString();
                    String baseOrthanc = koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC();

                    /* ==========================
                       HEADER ORTHANC DENGAN AUTH
                    ========================== */
                    HttpHeaders orthancHeaders = new HttpHeaders();
                    orthancHeaders.setContentType(MediaType.APPLICATION_JSON);
                    orthancHeaders.add("Authorization", "Basic " + apiOrthanc.Auth());

                    /* ==========================
                       0. CEK / SET ACCESSION NUMBER
                          DI ORTHANC OTOMATIS
                          Query: PatientID (Orthanc) = No.RM (SIMRS)
                          + Filter StudyDate = Tgl Permintaan
                    ========================== */
                    String noRM = tbObat.getValueAt(i, 2).toString(); // kolom 2 = No.RM

                    // TODO: sesuaikan index kolom tanggal permintaan di tbObat
                    // Format tanggal di tbObat kemungkinan "yyyy-MM-dd" atau "dd-MM-yyyy" - perlu dikonversi ke format DICOM "yyyyMMdd"
                    String tglPermintaanRaw = tbObat.getValueAt(i,10).toString();
                    String tglPermintaanDicom = "";
                    try {
                        // Asumsi format asal "yyyy-MM-dd HH:mm:ss" atau "yyyy-MM-dd" - sesuaikan pattern kalau beda
                        java.text.SimpleDateFormat sdfAsal = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        java.text.SimpleDateFormat sdfDicom = new java.text.SimpleDateFormat("yyyyMMdd");
                        java.util.Date tglParsed = sdfAsal.parse(tglPermintaanRaw.split(" ")[0]);
                        tglPermintaanDicom = sdfDicom.format(tglParsed);
                    } catch (Exception exTgl) {
                        System.out.println("Gagal parse tanggal permintaan: " + tglPermintaanRaw + " | " + exTgl.getMessage());
                    }

                    // Cari study di Orthanc berdasarkan PatientID = No.RM (+ StudyDate kalau berhasil diparse)
                    String queryFindByRM;
                    if (!tglPermintaanDicom.isEmpty()) {
                        queryFindByRM = "{\"PatientID\":\"" + noRM + "\",\"StudyDate\":\"" + tglPermintaanDicom + "\"}";
                    } else {
                        queryFindByRM = "{\"PatientID\":\"" + noRM + "\"}";
                    }
                    String jsonFindByRM = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":" + queryFindByRM + "}";
                    HttpEntity findByRMEntity = new HttpEntity(jsonFindByRM, orthancHeaders);
                    String hasilFindByRM = apiOrthanc.getRest().exchange(
                            baseOrthanc + "/tools/find", HttpMethod.POST, findByRMEntity, String.class
                    ).getBody();
                    System.out.println("Find by No.RM [" + noRM + "] + StudyDate [" + tglPermintaanDicom + "] Result : " + hasilFindByRM);

                    JsonNode rootFindByRM = mapper.readTree(hasilFindByRM);

                    // Fallback: kalau filter tanggal tidak ketemu, coba lagi tanpa filter tanggal
                    if (rootFindByRM.size() == 0 && !tglPermintaanDicom.isEmpty()) {
                        System.out.println("Tidak ditemukan dengan filter tanggal, coba ulang tanpa filter tanggal...");
                        String jsonFindByRMFallback = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":{\"PatientID\":\"" + noRM + "\"}}";
                        HttpEntity findByRMFallbackEntity = new HttpEntity(jsonFindByRMFallback, orthancHeaders);
                        hasilFindByRM = apiOrthanc.getRest().exchange(
                                baseOrthanc + "/tools/find", HttpMethod.POST, findByRMFallbackEntity, String.class
                        ).getBody();
                        rootFindByRM = mapper.readTree(hasilFindByRM);
                    }

                    if (rootFindByRM.size() == 0) {
                        System.out.println("Study tidak ditemukan di Orthanc untuk No.RM: " + noRM + ", skip.");
                        continue;
                    }

                    // Kalau hasil > 1 (misal filter tanggal gagal tadi & fallback dapat banyak study),
                    // prioritaskan study yang AccessionNumber-nya masih kosong
                    String studyOrthancID = "";
                    String stAccSekarang = "";
                    for (JsonNode study : rootFindByRM) {
                        String accCandidate = study.path("MainDicomTags").path("AccessionNumber").asText();
                        if (accCandidate.trim().isEmpty()) {
                            studyOrthancID = study.path("ID").asText();
                            stAccSekarang = accCandidate;
                            break;
                        }
                    }
                    if (studyOrthancID.isEmpty()) {
                        studyOrthancID = rootFindByRM.get(0).path("ID").asText();
                        stAccSekarang = rootFindByRM.get(0).path("MainDicomTags").path("AccessionNumber").asText();
                    }
                    System.out.println("Study ditemukan | ID: " + studyOrthancID + " | AccessionNumber saat ini: [" + stAccSekarang + "]");

                    if (stAccSekarang.trim().isEmpty()) {
                        // AccessionNumber kosong — isi dengan No.Permintaan langsung di data Orthanc
                        // KeepSource:false agar study lama diganti study baru (in-place replace)
                        System.out.println("AccessionNumber kosong, auto-set ke: " + accessionNumber);
                        String jsonModify = "{\"Replace\":{\"AccessionNumber\":\"" + accessionNumber + "\"},\"Force\":true,\"Synchronous\":true,\"KeepSource\":false}";
                        HttpEntity modifyEntity = new HttpEntity(jsonModify, orthancHeaders);
                        String hasilModify = apiOrthanc.getRest().exchange(
                                baseOrthanc + "/studies/" + studyOrthancID + "/modify",
                                HttpMethod.POST, modifyEntity, String.class
                        ).getBody();
                        System.out.println("Auto-modify Result : " + hasilModify);

                        // Ambil Study ID baru dari response
                        JsonNode modifyRoot = mapper.readTree(hasilModify);
                        String studyIdBaru = modifyRoot.path("ID").asText();
                        if (studyIdBaru != null && !studyIdBaru.isEmpty()) {
                            studyOrthancID = studyIdBaru;
                        }
                        System.out.println("Study ID setelah auto-modify: " + studyOrthancID);
                    } else {
                        System.out.println("AccessionNumber sudah ada [" + stAccSekarang + "], tidak perlu modify.");
                    }

                    if (studyOrthancID.isEmpty()) {
                        System.out.println("Study Orthanc ID kosong, skip baris: " + accessionNumber);
                        continue;
                    }

                    /* ==========================
                       1. KIRIM FILE DICOM KE DCMROUTER
                    ========================== */
                    String jsonSend = "{"
                            + "\"Resources\":[\"" + studyOrthancID + "\"],"
                            + "\"Synchronous\":true"
                            + "}";

                    HttpEntity sendEntity = new HttpEntity(jsonSend, orthancHeaders);

                    System.out.println("Mengirim file DICOM ke DCMROUTER...");

                    String hasilSend = apiOrthanc.getRest().exchange(
                            baseOrthanc + "/modalities/DCMROUTER/store",
                            HttpMethod.POST,
                            sendEntity,
                            String.class
                    ).getBody();

                    System.out.println("Send to DCMROUTER Result: " + hasilSend);

                    JsonNode sendRoot = mapper.readTree(hasilSend);
                    String jobStatus = sendRoot.path("State").asText();

                    if (!jobStatus.equals("Success") && !jobStatus.equals("")) {
                        System.out.println("Job gagal dengan status: " + jobStatus);
                        continue;
                    }

                    /* ==========================
                       2. POLLING ID IMAGINGSTUDY
                          DARI SATU SEHAT
                    ========================== */
                    System.out.println("Menunggu DICOM Router memproses...");

                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                    HttpEntity queryEntity = new HttpEntity(headers);

                    String urlQuery = link + "/ImagingStudy?identifier=" + accessionNumber;
                    System.out.println("Query ImagingStudy URL: " + urlQuery);

                    String idImaging = "";
                    String statusImaging = "";
                    int maxRetry = 3;
                    int retryCount = 0;
                    int waitSeconds = 5;

                    while (idImaging.equals("") && retryCount < maxRetry) {
                        retryCount++;
                        System.out.println("Polling ke-" + retryCount + " dari " + maxRetry + "...");
                        Thread.sleep(waitSeconds * 1000);

                        try {
                            String hasilQuery = api.getRest().exchange(
                                    urlQuery,
                                    HttpMethod.GET,
                                    queryEntity,
                                    String.class
                            ).getBody();

                            System.out.println("Query ImagingStudy Result: " + hasilQuery);

                            JsonNode queryRoot = mapper.readTree(hasilQuery);
                            int total = queryRoot.path("total").asInt(0);

                            if (total > 0) {
                                for (JsonNode entry : queryRoot.path("entry")) {
                                    String tempId = entry.path("resource").path("id").asText();
                                    String tempStatus = entry.path("resource").path("status").asText();
                                    String tempDesc = entry.path("resource").path("description").asText();
                                    if (!tempDesc.equals("") || idImaging.equals("")) {
                                        idImaging = tempId;
                                        statusImaging = tempStatus;
                                    }
                                }
                                System.out.println("ID ImagingStudy ditemukan: " + idImaging + " | Status: " + statusImaging);
                            } else {
                                System.out.println("ImagingStudy belum tersedia, coba lagi...");
                            }
                        } catch (Exception ex) {
                            System.out.println("Gagal query ImagingStudy: " + ex.getMessage());
                        }
                    }

                    if (idImaging.equals("")) {
                        System.out.println("ImagingStudy tidak ditemukan setelah " + maxRetry + " percobaan. Gunakan tombol Cek ID Imaging nanti.");

                        try {
                            HttpEntity labelPendingEntity = new HttpEntity(orthancHeaders);
                            apiOrthanc.getRest().exchange(
                                    baseOrthanc + "/studies/" + studyOrthancID + "/labels/SatuSehat-Pending",
                                    HttpMethod.PUT, labelPendingEntity, String.class
                            );
                            System.out.println("Label SatuSehat-Pending ditambahkan ke study: " + studyOrthancID);
                        } catch (Exception exLabel) {
                            System.out.println("Gagal set label Pending Orthanc: " + exLabel.getMessage());
                        }
                    }

                    /* ==========================
                       3. SIMPAN ID IMAGINGSTUDY
                          KE DATABASE
                    ========================== */
                    if (!idImaging.equals("")) {
                        if (Sequel.menyimpantf2(
                                "satu_sehat_imagingstudy_radiologi",
                                "?,?,?,?",
                                "No.Order",
                                4,
                                new String[]{
                                    accessionNumber,
                                    kdJenisPrw,
                                    idServiceRequest,
                                    idImaging
                                }
                        ) == true) {
                            tbObat.setValueAt(idImaging, i, 18);
                            tbObat.setValueAt(false, i, 0);
                            System.out.println("ID ImagingStudy berhasil disimpan ke database: " + idImaging);

                            try {
                                HttpEntity deletePendingEntity = new HttpEntity(orthancHeaders);
                                apiOrthanc.getRest().exchange(
                                        baseOrthanc + "/studies/" + studyOrthancID + "/labels/SatuSehat-Pending",
                                        HttpMethod.DELETE, deletePendingEntity, String.class
                                );
                                System.out.println("Label SatuSehat-Pending dihapus dari study: " + studyOrthancID);
                            } catch (Exception exDelLabel) {
                                System.out.println("Gagal hapus label Pending (mungkin memang belum ada): " + exDelLabel.getMessage());
                            }

                            try {
                                HttpEntity labelEntity = new HttpEntity(orthancHeaders);
                                apiOrthanc.getRest().exchange(
                                        baseOrthanc + "/studies/" + studyOrthancID + "/labels/SatuSehat-Terkirim",
                                        HttpMethod.PUT, labelEntity, String.class
                                );
                                System.out.println("Label SatuSehat-Terkirim ditambahkan ke study: " + studyOrthancID);
                            } catch (Exception exLabel) {
                                System.out.println("Gagal set label OK Orthanc: " + exLabel.getMessage());
                            }
                        }
                    }

                } catch (org.springframework.web.client.HttpClientErrorException ex) {
                    System.out.println("Notifikasi row " + i + " HTTP Error: " + ex.getStatusCode());
                    System.out.println("Response Body: " + ex.getResponseBodyAsString());
                } catch (Exception e) {
                    System.out.println("Notifikasi row " + i + " : " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }//GEN-LAST:event_BtnKirimActionPerformed

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemuaActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(true, i, 0);
        }
    }//GEN-LAST:event_ppPilihSemuaActionPerformed

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkanActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(false, i, 0);
        }
    }//GEN-LAST:event_ppBersihkanActionPerformed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        tampil();
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            TCari.setText("");
            tampil();
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void BtnCekImagingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCekImagingActionPerformed

        int berhasil = 0;
        int belumAda = 0;
        int error = 0;

        for (i = 0; i < tbObat.getRowCount(); i++) {
            if (tbObat.getValueAt(i, 0).toString().equals("true")
                    && !tbObat.getValueAt(i, 16).toString().equals("")) {
                String idServiceRequest = tbObat.getValueAt(i, 16).toString();
                String accessionNumber = tbObat.getValueAt(i, 9).toString();
                String kdJenisPrw = tbObat.getValueAt(i, 17).toString();

                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                    requestEntity = new HttpEntity(headers);

                    // Query berdasarkan accession number langsung
                    String url = link + "/ImagingStudy?identifier=" + accessionNumber;
                    System.out.println("Cek ImagingStudy URL: " + url);

                    json = api.getRest().exchange(
                            url,
                            HttpMethod.GET,
                            requestEntity,
                            String.class
                    ).getBody();

                    System.out.println("Cek ImagingStudy Result: " + json);

                    root = mapper.readTree(json);

                    String idImaging = "";
                    String statusImaging = "";
                    int total = root.path("total").asInt(0);

                    if (total > 0) {
                        // Ambil ImagingStudy yang dibuat DICOM Router
                        // (yang punya description, lebih lengkap)
                        for (JsonNode entry : root.path("entry")) {
                            String tempId = entry.path("resource").path("id").asText();
                            String tempStatus = entry.path("resource").path("status").asText();
                            String tempDesc = entry.path("resource").path("description").asText();
                            // Prioritaskan yang punya description (dari DICOM Router)
                            if (!tempDesc.equals("") || idImaging.equals("")) {
                                idImaging = tempId;
                                statusImaging = tempStatus;
                            }
                        }
                    }

                    if (!idImaging.equals("")) {
                        tbObat.setValueAt(idImaging, i, 18);
                        System.out.println("ID ImagingStudy ditemukan: " + idImaging + " | Status: " + statusImaging);

                        // Cek dulu apakah sudah ada di DB pakai fungsi cariInteger yang sudah tersedia di Sequel
                        int jumlahAda = Sequel.cariInteger(
                                "select count(*) from satu_sehat_imagingstudy_radiologi where noorder=? and kd_jenis_prw=?",
                                accessionNumber,
                                kdJenisPrw
                        );

                        if (jumlahAda == 0) {
                            Sequel.menyimpantf2(
                                    "satu_sehat_imagingstudy_radiologi",
                                    "?,?,?,?",
                                    "No.Order",
                                    4,
                                    new String[]{
                                        accessionNumber,
                                        kdJenisPrw,
                                        idServiceRequest,
                                        idImaging
                                    }
                            );
                            System.out.println("Data baru disimpan: " + accessionNumber + "-" + kdJenisPrw);
                        } else {
                            System.out.println("Data sudah ada sebelumnya untuk: " + accessionNumber + "-" + kdJenisPrw + ", skip insert, lanjut update label.");
                        }

                        berhasil++;

                        /* ==========================
                           UPDATE LABEL DI ORTHANC:
                           TANDAI TERKIRIM, HAPUS PENDING
                           (cari by AccessionNumber, fallback ke No.RM + StudyDate)
                        ========================== */
                        try {
                            String baseOrthanc = koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC();

                            HttpHeaders orthancHeaders = new HttpHeaders();
                            orthancHeaders.setContentType(MediaType.APPLICATION_JSON);
                            orthancHeaders.add("Authorization", "Basic " + apiOrthanc.Auth());

                            // 1. Coba cari langsung by AccessionNumber
                            String jsonFindByAcc = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":{\"AccessionNumber\":\"" + accessionNumber + "\"}}";
                            HttpEntity findByAccEntity = new HttpEntity(jsonFindByAcc, orthancHeaders);
                            String hasilFindByAcc = apiOrthanc.getRest().exchange(
                                    baseOrthanc + "/tools/find", HttpMethod.POST, findByAccEntity, String.class
                            ).getBody();

                            JsonNode rootFindByAcc = mapper.readTree(hasilFindByAcc);
                            String studyOrthancID = "";

                            if (rootFindByAcc.size() > 0) {
                                studyOrthancID = rootFindByAcc.get(0).path("ID").asText();
                            } else {
                                // 2. Fallback: cari by No.RM + StudyDate (tgl_permintaan)
                                System.out.println("Study tidak ditemukan by AccessionNumber, coba cari by No.RM + StudyDate...");

                                String noRM = tbObat.getValueAt(i, 2).toString(); // kolom 2 = No.RM
                                String tglPermintaanRaw = tbObat.getValueAt(i, 10).toString(); // kolom 10 = tgl_permintaan + jam_permintaan

                                String tglPermintaanDicom = "";
                                try {
                                    java.text.SimpleDateFormat sdfAsal = new java.text.SimpleDateFormat("yyyy-MM-dd");
                                    java.text.SimpleDateFormat sdfDicom = new java.text.SimpleDateFormat("yyyyMMdd");
                                    java.util.Date tglParsed = sdfAsal.parse(tglPermintaanRaw.split(" ")[0]);
                                    tglPermintaanDicom = sdfDicom.format(tglParsed);
                                } catch (Exception exTgl) {
                                    System.out.println("Gagal parse tanggal permintaan: " + tglPermintaanRaw + " | " + exTgl.getMessage());
                                }

                                String queryFindByRM;
                                if (!tglPermintaanDicom.isEmpty()) {
                                    queryFindByRM = "{\"PatientID\":\"" + noRM + "\",\"StudyDate\":\"" + tglPermintaanDicom + "\"}";
                                } else {
                                    queryFindByRM = "{\"PatientID\":\"" + noRM + "\"}";
                                }
                                String jsonFindByRM = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":" + queryFindByRM + "}";
                                HttpEntity findByRMEntity = new HttpEntity(jsonFindByRM, orthancHeaders);
                                String hasilFindByRM = apiOrthanc.getRest().exchange(
                                        baseOrthanc + "/tools/find", HttpMethod.POST, findByRMEntity, String.class
                                ).getBody();
                                System.out.println("Find by No.RM [" + noRM + "] + StudyDate [" + tglPermintaanDicom + "] Result : " + hasilFindByRM);

                                JsonNode rootFindByRM = mapper.readTree(hasilFindByRM);

                                // Fallback lapis 2: kalau dengan filter tanggal tidak ketemu, coba tanpa filter tanggal
                                if (rootFindByRM.size() == 0 && !tglPermintaanDicom.isEmpty()) {
                                    System.out.println("Tidak ditemukan dengan filter tanggal, coba ulang tanpa filter tanggal...");
                                    String jsonFindByRMFallback = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":{\"PatientID\":\"" + noRM + "\"}}";
                                    HttpEntity findByRMFallbackEntity = new HttpEntity(jsonFindByRMFallback, orthancHeaders);
                                    hasilFindByRM = apiOrthanc.getRest().exchange(
                                            baseOrthanc + "/tools/find", HttpMethod.POST, findByRMFallbackEntity, String.class
                                    ).getBody();
                                    rootFindByRM = mapper.readTree(hasilFindByRM);
                                }

                                if (rootFindByRM.size() > 0) {
                                    String studyIdSementara = "";
                                    String accSekarang = "";

                                    // Prioritaskan study yang AccessionNumber-nya masih kosong
                                    for (JsonNode study : rootFindByRM) {
                                        String accCandidate = study.path("MainDicomTags").path("AccessionNumber").asText();
                                        if (accCandidate.trim().isEmpty()) {
                                            studyIdSementara = study.path("ID").asText();
                                            accSekarang = accCandidate;
                                            break;
                                        }
                                    }
                                    if (studyIdSementara.isEmpty()) {
                                        studyIdSementara = rootFindByRM.get(0).path("ID").asText();
                                        accSekarang = rootFindByRM.get(0).path("MainDicomTags").path("AccessionNumber").asText();
                                    }

                                    System.out.println("Study ditemukan by No.RM ["+noRM+"] | ID: "+studyIdSementara+" | AccessionNumber saat ini: ["+accSekarang+"]");

                                    if (accSekarang.trim().isEmpty()) {
    // AccessionNumber kosong, set jadi No.Permintaan
    System.out.println("AccessionNumber kosong, auto-set ke: " + accessionNumber);
    String jsonModify = "{\"Replace\":{\"AccessionNumber\":\"" + accessionNumber + "\"},\"Force\":true,\"Synchronous\":true,\"KeepSource\":false}";
    HttpEntity modifyEntity = new HttpEntity(jsonModify, orthancHeaders);

    try {
        String hasilModify = apiOrthanc.getRest().exchange(
                baseOrthanc + "/studies/" + studyIdSementara + "/modify",
                HttpMethod.POST, modifyEntity, String.class
        ).getBody();
        System.out.println("Auto-modify Result : " + hasilModify);

        JsonNode modifyRoot = mapper.readTree(hasilModify);
        String studyIdBaru = modifyRoot.path("ID").asText();
        studyOrthancID = (studyIdBaru != null && !studyIdBaru.isEmpty()) ? studyIdBaru : studyIdSementara;
        System.out.println("Study ID setelah auto-modify: " + studyOrthancID);

    } catch (org.springframework.web.client.HttpServerErrorException exModifyServer) {
        System.out.println("Modify gagal (500) untuk study " + studyIdSementara + ": " + exModifyServer.getResponseBodyAsString());
        studyOrthancID = studyIdSementara; // tetap lanjut pakai study lama meski modify gagal, supaya label tetap bisa di-set
    } catch (org.springframework.web.client.HttpClientErrorException exModifyClient) {
        System.out.println("Modify gagal (4xx) untuk study " + studyIdSementara + ": " + exModifyClient.getResponseBodyAsString());
        studyOrthancID = studyIdSementara;
    } catch (Exception exModify) {
        System.out.println("Modify gagal untuk study " + studyIdSementara + ": " + exModify.getMessage());
        studyOrthancID = studyIdSementara;
    }
} else {
    System.out.println("AccessionNumber sudah ada tapi berbeda [" + accSekarang + "], tetap lanjut label dengan study ini.");
    studyOrthancID = studyIdSementara;
}
                                } else {
                                    System.out.println("Study Orthanc tidak ditemukan sama sekali (baik by AccessionNumber maupun No.RM) untuk: " + accessionNumber);
                                }
                            }

                            if (!studyOrthancID.isEmpty()) {
                                try {
                                    HttpEntity deletePendingEntity = new HttpEntity(orthancHeaders);
                                    apiOrthanc.getRest().exchange(
                                            baseOrthanc + "/studies/" + studyOrthancID + "/labels/SatuSehat-Pending",
                                            HttpMethod.DELETE, deletePendingEntity, String.class
                                    );
                                    System.out.println("Label SatuSehat-Pending dihapus dari study: " + studyOrthancID);
                                } catch (Exception exDelLabel) {
                                    System.out.println("Gagal hapus label Pending (mungkin memang belum ada): " + exDelLabel.getMessage());
                                }

                                try {
                                    HttpEntity labelEntity = new HttpEntity(orthancHeaders);
                                    apiOrthanc.getRest().exchange(
                                            baseOrthanc + "/studies/" + studyOrthancID + "/labels/SatuSehat-Terkirim",
                                            HttpMethod.PUT, labelEntity, String.class
                                    );
                                    System.out.println("Label SatuSehat-Terkirim ditambahkan ke study: " + studyOrthancID);
                                } catch (Exception exLabel) {
                                    System.out.println("Gagal set label Terkirim Orthanc: " + exLabel.getMessage());
                                }
                            } else {
                                System.out.println("Study Orthanc benar-benar tidak ditemukan untuk AccessionNumber: " + accessionNumber + ", label dilewati.");
                            }
                        } catch (Exception exOrthanc) {
                            System.out.println("Gagal update label Orthanc untuk " + accessionNumber + ": " + exOrthanc.getMessage());
                        }

                    } else {
                        System.out.println("ImagingStudy belum tersedia untuk: " + accessionNumber);
                        belumAda++;
                    }

                    tbObat.setValueAt(false, i, 0);

                } catch (org.springframework.web.client.HttpClientErrorException ex) {
                    System.out.println("HTTP Error: " + ex.getStatusCode() + " | " + ex.getResponseBodyAsString());
                    error++;
                    tbObat.setValueAt(false, i, 0);
                } catch (Exception e) {
                    System.out.println("Notifikasi Cek ImagingStudy: " + e.getMessage());
                    error++;
                    tbObat.setValueAt(false, i, 0);
                }
            }
        }

        javax.swing.JOptionPane.showMessageDialog(this,
                "Cek ID Imaging selesai!\n"
                + "Ditemukan: " + berhasil + " | Belum ada: " + belumAda + " | Error: " + error,
                "Info",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );


    }//GEN-LAST:event_BtnCekImagingActionPerformed

    // Handler menu Kirim DICOM SatuSehat
    private void ppKirimDICOMActionPerformed(java.awt.event.ActionEvent evt) {
        // Pastikan ada baris yang dipilih di tabel
        int selectedRow = tbObat.getSelectedRow();
        if (selectedRow < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih baris data terlebih dahulu!", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ambil NIK pasien dari kolom tabel (kolom 4 = No.KTP Pasien)
        String nikPasien = tbObat.getValueAt(selectedRow, 4).toString();
        if (nikPasien.equals("")) {
            javax.swing.JOptionPane.showMessageDialog(this, "No.KTP Pasien kosong pada baris ini!", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Lookup ID Patient Satu Sehat dari NIK
        String idPasienSatuSehat = "";
        try {
            idPasienSatuSehat = cekViaSatuSehat.tampilIDPasien(nikPasien);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal lookup ID Pasien Satu Sehat dari NIK: " + nikPasien + "\n" + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (idPasienSatuSehat == null || idPasienSatuSehat.equals("")) {
            javax.swing.JOptionPane.showMessageDialog(this, "ID Pasien Satu Sehat tidak ditemukan untuk NIK: " + nikPasien, "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Pilih file DICOM (.dcm)");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("DICOM Files", "dcm"));
        int returnVal = chooser.showOpenDialog(this);
        if (returnVal == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File file = chooser.getSelectedFile();
            try {
                // Ekstrak metadata DICOM pakai dcm4che
                DicomInputStream din = new DicomInputStream(file);
                Attributes attrs = din.readDataset(-1, -1);
                din.close();
                String studyInstanceUID = attrs.getString(Tag.StudyInstanceUID);
                String seriesInstanceUID = attrs.getString(Tag.SeriesInstanceUID);
                String sopInstanceUID = attrs.getString(Tag.SOPInstanceUID);
                String patientID = attrs.getString(Tag.PatientID);
                String patientName = attrs.getString(Tag.PatientName);
                String dcmModality = attrs.getString(Tag.Modality, "OT");
                String sopClassUID = attrs.getString(Tag.SOPClassUID, "1.2.840.10008.5.1.4.1.1.7");
                String studyDate = attrs.getString(Tag.StudyDate, "");
                String studyTime = attrs.getString(Tag.StudyTime, "");

                // Ambil data dari baris tabel yang dipilih
                String idEncounter = tbObat.getValueAt(selectedRow, 8).toString();
                String idServiceReq = tbObat.getValueAt(selectedRow, 16).toString();
                String accNumber = tbObat.getValueAt(selectedRow, 9).toString();
                String orgId = koneksiDB.IDSATUSEHAT();

                // Format started dari DICOM StudyDate/StudyTime
                String startedDcm = "";
                if (studyDate.length() >= 8) {
                    startedDcm = studyDate.substring(0, 4) + "-"
                            + studyDate.substring(4, 6) + "-"
                            + studyDate.substring(6, 8);
                    if (studyTime.length() >= 6) {
                        String cleanTime = studyTime.split("\\.")[0];
                        startedDcm += "T" + cleanTime.substring(0, 2) + ":"
                                + cleanTime.substring(2, 4) + ":"
                                + cleanTime.substring(4, 6) + "+07:00";
                    } else {
                        startedDcm += "T00:00:00+07:00";
                    }
                }

                // Tampilkan hasil utama ke user
                String info = "File: " + file.getName()
                        + "\nStudyInstanceUID: " + studyInstanceUID
                        + "\nSeriesInstanceUID: " + seriesInstanceUID
                        + "\nSOPInstanceUID: " + sopInstanceUID
                        + "\nModality: " + dcmModality
                        + "\nSOPClassUID: " + sopClassUID
                        + "\nPatientID (DICOM): " + patientID
                        + "\nPatientName: " + patientName
                        + "\nNIK Pasien: " + nikPasien
                        + "\nID Patient SatuSehat: " + idPasienSatuSehat;
                javax.swing.JOptionPane.showMessageDialog(this, info, "Metadata DICOM", javax.swing.JOptionPane.INFORMATION_MESSAGE);

                // Bangun JSON ImagingStudy lengkap sesuai standar Satu Sehat
                String imagingStudyJson = "{"
                        + "\"resourceType\":\"ImagingStudy\","
                        + "\"identifier\":["
                        + "{"
                        + "\"use\":\"usual\","
                        + "\"system\":\"http://sys-ids.kemkes.go.id/accessionno/" + orgId + "\","
                        + "\"value\":\"" + accNumber + "\""
                        + "},"
                        + "{"
                        + "\"system\":\"urn:dicom:uid\","
                        + "\"value\":\"urn:oid:" + studyInstanceUID + "\""
                        + "}"
                        + "],"
                        + "\"status\":\"available\","
                        + "\"modality\":["
                        + "{"
                        + "\"system\":\"http://dicom.nema.org/resources/ontology/DCM\","
                        + "\"code\":\"" + dcmModality + "\""
                        + "}"
                        + "],"
                        + "\"subject\":{"
                        + "\"reference\":\"Patient/" + idPasienSatuSehat + "\""
                        + "},"
                        + (!idEncounter.equals("") ? "\"encounter\":{"
                        + "\"reference\":\"Encounter/" + idEncounter + "\""
                        + "}," : "")
                        + (!idServiceReq.equals("") ? "\"basedOn\":["
                        + "{"
                        + "\"reference\":\"ServiceRequest/" + idServiceReq + "\""
                        + "}"
                        + "]," : "")
                        + (!startedDcm.equals("") ? "\"started\":\"" + startedDcm + "\"," : "")
                        + "\"numberOfSeries\":1,"
                        + "\"numberOfInstances\":1,"
                        + "\"series\":["
                        + "{"
                        + "\"uid\":\"" + seriesInstanceUID + "\","
                        + "\"number\":1,"
                        + "\"modality\":{"
                        + "\"system\":\"http://dicom.nema.org/resources/ontology/DCM\","
                        + "\"code\":\"" + dcmModality + "\""
                        + "},"
                        + "\"numberOfInstances\":1,"
                        + "\"instance\":["
                        + "{"
                        + "\"uid\":\"" + sopInstanceUID + "\","
                        + "\"sopClass\":{"
                        + "\"system\":\"urn:ietf:rfc:3986\","
                        + "\"code\":\"urn:oid:" + sopClassUID + "\""
                        + "},"
                        + "\"number\":1"
                        + "}"
                        + "]"
                        + "}"
                        + "]"
                        + "}";
                // ==========================================
                // Tampilkan JSON dalam dialog scrollable
                // ==========================================
                // Format JSON agar mudah dibaca
                String formattedJson = imagingStudyJson;
                try {
                    ObjectMapper fmtMapper = new ObjectMapper();
                    Object jsonObj = fmtMapper.readValue(imagingStudyJson, Object.class);
                    formattedJson = fmtMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObj);
                } catch (Exception fmtEx) {
                    // Jika gagal format, gunakan JSON mentah
                }

                javax.swing.JTextArea textArea = new javax.swing.JTextArea(formattedJson);
                textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(textArea);
                scrollPane.setPreferredSize(new java.awt.Dimension(600, 400));

                Object[] options = {"Preview", "Kirim ke SatuSehat", "Edit JSON"};
                int choice = javax.swing.JOptionPane.showOptionDialog(this, scrollPane, "JSON ImagingStudy",
                        javax.swing.JOptionPane.YES_NO_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                if (choice == 0) {
                    // Preview saja
                    return;
                } else if (choice == 2) {
                    // Edit JSON manual dalam JTextArea scrollable
                    javax.swing.JTextArea editArea = new javax.swing.JTextArea(formattedJson);
                    editArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
                    editArea.setEditable(true);
                    editArea.setLineWrap(true);
                    editArea.setWrapStyleWord(true);
                    javax.swing.JScrollPane editScroll = new javax.swing.JScrollPane(editArea);
                    editScroll.setPreferredSize(new java.awt.Dimension(600, 400));

                    int editResult = javax.swing.JOptionPane.showConfirmDialog(this, editScroll, "Edit JSON ImagingStudy",
                            javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
                    if (editResult != javax.swing.JOptionPane.OK_OPTION) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Batal mengirim.");
                        return;
                    }
                    imagingStudyJson = editArea.getText().trim();
                    if (imagingStudyJson.isEmpty()) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Batal mengirim.");
                        return;
                    }
                } else if (choice == javax.swing.JOptionPane.CLOSED_OPTION) {
                    return;
                }

                // Kirim ke SatuSehat
                try {
                    String endpoint = link + "/ImagingStudy";
                    String token = api.TokenSatuSehat();
                    HttpHeaders sendHeaders = new HttpHeaders();
                    sendHeaders.setContentType(MediaType.parseMediaType("application/fhir+json"));
                    sendHeaders.add("Authorization", "Bearer " + token);
                    HttpEntity<String> sendEntity = new HttpEntity<>(imagingStudyJson, sendHeaders);
                    String hasil = api.getRest().exchange(endpoint, HttpMethod.POST, sendEntity, String.class).getBody();

                    System.out.println("Result JSON DICOM : " + hasil);

                    // Parse response untuk ambil ID
                    JsonNode rootResp = mapper.readTree(hasil);
                    String idImaging = rootResp.path("id").asText();

                    if (!idImaging.equals("")) {
                        // Simpan ke tabel database
                        if (Sequel.menyimpantf2(
                                "satu_sehat_imagingstudy_radiologi",
                                "?,?,?,?",
                                "No.Order",
                                4,
                                new String[]{
                                    tbObat.getValueAt(selectedRow, 9).toString(),
                                    tbObat.getValueAt(selectedRow, 17).toString(),
                                    idServiceReq,
                                    idImaging
                                }
                        ) == true) {
                            tbObat.setValueAt(idImaging, selectedRow, 18);
                            tbObat.setValueAt(false, selectedRow, 0);
                            javax.swing.JOptionPane.showMessageDialog(this, "Berhasil dikirim dan disimpan ke database!\nID Imaging: " + idImaging);
                        } else {
                            javax.swing.JOptionPane.showMessageDialog(this, "Berhasil dikirim ke SatuSehat (ID: " + idImaging + "),\ntetapi GAGAL menyimpan ke tabel database.\nSilakan cek log error di console.", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
                        }
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(this, "Berhasil dikirim ke SatuSehat, tapi response tidak berisi ID.\nResponse:\n" + hasil, "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                } catch (org.springframework.web.client.HttpClientErrorException ex) {
                    System.out.println("HTTP Error Status: " + ex.getStatusCode());
                    System.out.println("HTTP Error Body: " + ex.getResponseBodyAsString());
                    javax.swing.JOptionPane.showMessageDialog(this, "Gagal kirim ke SatuSehat!\nHTTP " + ex.getStatusCode() + "\n" + ex.getResponseBodyAsString(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Gagal kirim ke SatuSehat: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal membaca file DICOM: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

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
    private widget.Button BtnCekImaging;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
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

            /* =======================
           RAWAT JALAN
        ======================= */
//        ps = koneksi.prepareStatement(
//            "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp," +
//            "reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter," +
//            "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder," +
//            "permintaan_radiologi.tgl_permintaan,permintaan_radiologi.jam_permintaan," +
//            "permintaan_radiologi.diagnosa_klinis,jns_perawatan_radiologi.nm_perawatan," +
//            "satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system," +
//            "satu_sehat_mapping_radiologi.display," +
//            "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest," +
//            "permintaan_pemeriksaan_radiologi.kd_jenis_prw," +
//            "ifnull(satu_sehat_imagingstudy_radiologi.id_imaging,'') as id_imaging " +
//            "from reg_periksa " +
//            "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
//            "inner join pegawai on pegawai.nik=reg_periksa.kd_dokter " +
//            "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat " +
//            "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat " +
//            "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder " +
//            "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
//            "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw " +
//            "left join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder " +
//            "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
//            "left join satu_sehat_imagingstudy_radiologi on satu_sehat_imagingstudy_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder " +
//            "and satu_sehat_imagingstudy_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
//            "inner join mutasi_berkas on mutasi_berkas.no_rawat=reg_periksa.no_rawat " +
//            "where date_format(mutasi_berkas.kembali,'%Y-%m-%d') between ? and ? " +
//            (TCari.getText().equals("") ? "" :
//            "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or " +
//            "pasien.nm_pasien like ? or pasien.no_ktp like ? or pegawai.nama like ? or " +
//            "jns_perawatan_radiologi.nm_perawatan like ? or satu_sehat_mapping_radiologi.code like ? or permintaan_radiologi.noorder like ?)"));
            ps = koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"
                    + "reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"
                    + "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder,"
                    + "permintaan_radiologi.tgl_permintaan,permintaan_radiologi.jam_permintaan,"
                    + "permintaan_radiologi.diagnosa_klinis,jns_perawatan_radiologi.nm_perawatan,"
                    + "satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,"
                    + "satu_sehat_mapping_radiologi.display,"
                    + "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest,"
                    + "permintaan_pemeriksaan_radiologi.kd_jenis_prw,"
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
                    + // ✅ mutasi_berkas dihapus, ganti filter ke tgl_permintaan
                    "where date_format(permintaan_radiologi.tgl_permintaan,'%Y-%m-%d') between ? and ? "
                    + (TCari.getText().equals("") ? ""
                    : "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "
                    + "pasien.nm_pasien like ? or pasien.no_ktp like ? or pegawai.nama like ? or "
                    + "jns_perawatan_radiologi.nm_perawatan like ? or satu_sehat_mapping_radiologi.code like ? or permintaan_radiologi.noorder like ?)"));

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
                    rs.getString("id_imaging") // <<< TAMBAHAN BARU
                });
            }

            rs.close();
            ps.close();


            /* =======================
           RAWAT INAP
        ======================= */
            ps = koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"
                    + "reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"
                    + "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder,"
                    + "permintaan_radiologi.tgl_permintaan,permintaan_radiologi.jam_permintaan,"
                    + "permintaan_radiologi.diagnosa_klinis,jns_perawatan_radiologi.nm_perawatan,"
                    + "satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,"
                    + "satu_sehat_mapping_radiologi.display,"
                    + "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest,"
                    + "permintaan_pemeriksaan_radiologi.kd_jenis_prw,"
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
                    + "inner join kamar_inap on kamar_inap.no_rawat=reg_periksa.no_rawat "
                    + "where kamar_inap.tgl_keluar between ? and ?");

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
                    rs.getString("id_imaging") // <<< TAMBAHAN BARU
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }

        LCount.setText("" + tabMode.getRowCount());
    }

    public void isCek() {
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
    }

    public JTable getTable() {
        return tbObat;
    }
}

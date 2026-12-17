/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile 
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami 
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import javax.net.ssl.SSLContext;
import javax.net.ssl.X509TrustManager;
import javax.swing.ImageIcon;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
/**
 *
 * @author dosen
 */
public final class BPJSSuratKontrolData extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private sekuel Sequel=new sekuel();
    private int i=0;
    private ApiBPJSAplicare api=new ApiBPJSAplicare();
    private String URL="",utc="",user="",requestJson = "";
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;
    private java.sql.Connection koneksi = koneksiDB.condb();
    private final java.util.Map<String, String> mapKdPoli = new java.util.HashMap<>();

public static class HttpEntityEnclosingDeleteRequest extends HttpEntityEnclosingRequestBase {
        public HttpEntityEnclosingDeleteRequest(final URI uri) {
            super();
            setURI(uri);
        }

        @Override
        public String getMethod() {
            return "DELETE";
        }
    }    
    
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public BPJSSuratKontrolData(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(628,674);

tabMode = new DefaultTableModel(null, new Object[]{
            "No.", "No. Surat Kontrol", "Jns. Pelayanan", "Jns. Kontrol",
            "Tgl. Rencana", "Tgl. Terbit", "No. SEP Asal", "Poli Asal",
            "Poli Tujuan", "Tgl. SEP", "Kode Dokter", "Nama Dokter",
            "No. Kartu", "Nama Pasien"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbKamar.setModel(tabMode);
        Valid.tabelKosong(tabMode);
        tbKamar.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbKamar.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 14; i++) {
            TableColumn column = tbKamar.getColumnModel().getColumn(i);
            if (i == 0) column.setPreferredWidth(35);         // No.
            else if (i == 1) column.setPreferredWidth(145);  // No. Surat Kontrol
            else if (i == 2) column.setPreferredWidth(95);   // Jns. Pelayanan
            else if (i == 3) column.setPreferredWidth(100);  // Jns. Kontrol
            else if (i == 4) column.setPreferredWidth(85);   // Tgl. Rencana
            else if (i == 5) column.setPreferredWidth(85);   // Tgl. Terbit
            else if (i == 6) column.setPreferredWidth(145);  // No. SEP Asal
            else if (i == 7) column.setPreferredWidth(120);  // Poli Asal
            else if (i == 8) column.setPreferredWidth(120);  // Poli Tujuan
            else if (i == 9) column.setPreferredWidth(85);   // Tgl. SEP
            else if (i == 10) column.setPreferredWidth(80);  // Kode Dokter
            else if (i == 11) column.setPreferredWidth(160); // Nama Dokter
            else if (i == 12) column.setPreferredWidth(100); // No. Kartu
            else if (i == 13) column.setPreferredWidth(160); // Nama Pasien
        }
        tbKamar.setDefaultRenderer(Object.class, new WarnaTable());
        try {
            user = akses.getkode().replace(" ", "").substring(0, 9);
        } catch (Exception e) {
            user = akses.getkode();
        }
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
        MnCopyNoSurkon = new javax.swing.JMenuItem();
        buttonGroup1 = new javax.swing.ButtonGroup();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbKamar = new widget.Table();
        panelGlass6 = new widget.panelisi();
        R1 = new widget.RadioButton();
        DTPTanggalSurat1 = new widget.Tanggal();
        jLabel22 = new widget.Label();
        DTPTanggalSurat2 = new widget.Tanggal();
        R2 = new widget.RadioButton();
        DTPTanggalKontrol1 = new widget.Tanggal();
        jLabel25 = new widget.Label();
        DTPTanggalKontrol2 = new widget.Tanggal();
        BtnCari = new widget.Button();
        BtnSinkron = new widget.Button();
        BtnKeluar = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnCopyNoSurkon.setBackground(new java.awt.Color(255, 255, 254));
        MnCopyNoSurkon.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCopyNoSurkon.setForeground(new java.awt.Color(50, 50, 50));
        MnCopyNoSurkon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCopyNoSurkon.setText("Copy No Surat Kontrol");
        MnCopyNoSurkon.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnCopyNoSurkon.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnCopyNoSurkon.setName("MnCopyNoSurkon"); // NOI18N
        MnCopyNoSurkon.setPreferredSize(new java.awt.Dimension(160, 26));
        MnCopyNoSurkon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCopyNoSurkonActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCopyNoSurkon);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pencarian Data Surat Kontrol SPRI Online BPJS ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbKamar.setAutoCreateRowSorter(true);
        tbKamar.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbKamar.setComponentPopupMenu(jPopupMenu1);
        tbKamar.setName("tbKamar"); // NOI18N
        Scroll.setViewportView(tbKamar);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        panelGlass6.setName("panelGlass6"); // NOI18N
        panelGlass6.setPreferredSize(new java.awt.Dimension(44, 54));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        R1.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R1);
        R1.setSelected(true);
        R1.setText("Tanggal Surat :");
        R1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        R1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R1.setName("R1"); // NOI18N
        R1.setPreferredSize(new java.awt.Dimension(115, 23));
        panelGlass6.add(R1);

        DTPTanggalSurat1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "01-12-2026" }));
        DTPTanggalSurat1.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalSurat1.setName("DTPTanggalSurat1"); // NOI18N
        DTPTanggalSurat1.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalSurat1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPTanggalSurat1ItemStateChanged(evt);
            }
        });
        DTPTanggalSurat1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DTPTanggalSurat1ActionPerformed(evt);
            }
        });
        DTPTanggalSurat1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalSurat1KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalSurat1);

        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("s.d");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(25, 23));
        panelGlass6.add(jLabel22);

        DTPTanggalSurat2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "01-12-2026" }));
        DTPTanggalSurat2.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalSurat2.setName("DTPTanggalSurat2"); // NOI18N
        DTPTanggalSurat2.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalSurat2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalSurat2KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalSurat2);

        R2.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R2);
        R2.setText("Tanggal Kontrol :");
        R2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        R2.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R2.setName("R2"); // NOI18N
        R2.setPreferredSize(new java.awt.Dimension(120, 23));
        panelGlass6.add(R2);

        DTPTanggalKontrol1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "01-12-2026" }));
        DTPTanggalKontrol1.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalKontrol1.setName("DTPTanggalKontrol1"); // NOI18N
        DTPTanggalKontrol1.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalKontrol1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPTanggalKontrol1ItemStateChanged(evt);
            }
        });
        DTPTanggalKontrol1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalKontrol1KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalKontrol1);

        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel25.setText("s.d");
        jLabel25.setName("jLabel25"); // NOI18N
        jLabel25.setPreferredSize(new java.awt.Dimension(25, 23));
        panelGlass6.add(jLabel25);

        DTPTanggalKontrol2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "01-12-2026" }));
        DTPTanggalKontrol2.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalKontrol2.setName("DTPTanggalKontrol2"); // NOI18N
        DTPTanggalKontrol2.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalKontrol2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPTanggalKontrol2ItemStateChanged(evt);
            }
        });
        DTPTanggalKontrol2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalKontrol2KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalKontrol2);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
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

        BtnSinkron.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/sync.png"))); // NOI18N
        BtnSinkron.setMnemonic('6');
        BtnSinkron.setText("Sinkron");
        BtnSinkron.setToolTipText("Alt+6");
        BtnSinkron.setName("BtnSinkron"); // NOI18N
        BtnSinkron.setPreferredSize(new java.awt.Dimension(90, 23));
        BtnSinkron.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSinkronActionPerformed(evt);
            }
        });
        BtnSinkron.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSinkronKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnSinkron);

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
        panelGlass6.add(BtnKeluar);

        internalFrame1.add(panelGlass6, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnSinkronActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSinkronActionPerformed
        prosesImport();
    }//GEN-LAST:event_BtnSinkronActionPerformed

    private void BtnSinkronKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSinkronKeyPressed
       
    }//GEN-LAST:event_BtnSinkronKeyPressed

private void bodyWithDeleteRequest(String noSuratKontrol, int rowModel) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        SSLContext sslContext = SSLContext.getInstance("SSL");
        javax.net.ssl.TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {}
            }
        };
        sslContext.init(null, trustManagers, new SecureRandom());
        SSLSocketFactory sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        Scheme scheme = new Scheme("https", 443, sslFactory);

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory() {
            @Override
            protected HttpUriRequest createHttpUriRequest(HttpMethod httpMethod, URI uri) {
                if (HttpMethod.DELETE == httpMethod) {
                    return new HttpEntityEnclosingDeleteRequest(uri);
                }
                return super.createHttpUriRequest(httpMethod, uri);
            }
        };
        factory.getHttpClient().getConnectionManager().getSchemeRegistry().register(scheme);
        restTemplate.setRequestFactory(factory);

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("X-Cons-ID", koneksiDB.CONSIDAPIBPJS());
        utc = String.valueOf(api.GetUTCdatetimeAsString());
        headers.add("X-Timestamp", utc);
        headers.add("X-Signature", api.getHmac(utc));
        headers.add("user_key", koneksiDB.USERKEYAPIBPJS());

        URL = koneksiDB.URLAPIBPJS() + "/RencanaKontrol/Delete";
        requestJson = "{\"request\":{\"t_suratkontrol\":{\"noSuratKontrol\":\"" + noSuratKontrol + "\",\"user\":\"" + user + "\"}}}";

        requestEntity = new HttpEntity<>(requestJson, headers);
        root = mapper.readTree(restTemplate.exchange(URL, HttpMethod.DELETE, requestEntity, String.class).getBody());
        nameNode = root.path("metaData");

        System.out.println("code : " + nameNode.path("code").asText());
        System.out.println("message : " + nameNode.path("message").asText());

        if ("200".equals(nameNode.path("code").asText())) {
            Sequel.meghapus("bridging_surat_kontrol_bpjs", "no_surat", noSuratKontrol);
            tabMode.removeRow(rowModel);
            JOptionPane.showMessageDialog(null, "Surat Kontrol " + noSuratKontrol + " berhasil dihapus.");
        } else {
            JOptionPane.showMessageDialog(null, nameNode.path("message").asText());
        }
    }    
    
    private void DTPTanggalSurat1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1ItemStateChanged
    }//GEN-LAST:event_DTPTanggalSurat1ItemStateChanged

    private void DTPTanggalSurat1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1KeyPressed

    }//GEN-LAST:event_DTPTanggalSurat1KeyPressed

    private void DTPTanggalSurat2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalSurat2KeyPressed
    }//GEN-LAST:event_DTPTanggalSurat2KeyPressed

    private void DTPTanggalSurat1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DTPTanggalSurat1ActionPerformed

    private void MnCopyNoSurkonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCopyNoSurkonActionPerformed
        if (tbKamar.getSelectedRow() != -1) {
                    int row = tbKamar.convertRowIndexToModel(tbKamar.getSelectedRow());
                    String noSurkon = tabMode.getValueAt(row, 1).toString();

                    if (!noSurkon.trim().isEmpty()) {
                        StringSelection stringSelection = new StringSelection(noSurkon);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
                        JOptionPane.showMessageDialog(null, "No. Surat Kontrol (" + noSurkon + ") berhasil disalin!");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Silahkan pilih baris data Surat Kontrol pada tabel terlebih dahulu!");
                }
    }//GEN-LAST:event_MnCopyNoSurkonActionPerformed

    private void DTPTanggalKontrol1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPTanggalKontrol1ItemStateChanged
        R2.setSelected(true);
    }//GEN-LAST:event_DTPTanggalKontrol1ItemStateChanged

    private void DTPTanggalKontrol1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalKontrol1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DTPTanggalKontrol1KeyPressed

    private void DTPTanggalKontrol2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPTanggalKontrol2ItemStateChanged
        R2.setSelected(true);
    }//GEN-LAST:event_DTPTanggalKontrol2ItemStateChanged

    private void DTPTanggalKontrol2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalKontrol2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DTPTanggalKontrol2KeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        tampil();
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnSinkron, BtnKeluar);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSSuratKontrolData dialog = new BPJSSuratKontrolData(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnSinkron;
    private widget.Tanggal DTPTanggalKontrol1;
    private widget.Tanggal DTPTanggalKontrol2;
    private widget.Tanggal DTPTanggalSurat1;
    private widget.Tanggal DTPTanggalSurat2;
    private javax.swing.JMenuItem MnCopyNoSurkon;
    private widget.RadioButton R1;
    private widget.RadioButton R2;
    private widget.ScrollPane Scroll;
    private javax.swing.ButtonGroup buttonGroup1;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel22;
    private widget.Label jLabel25;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass6;
    private widget.Table tbKamar;
    // End of variables declaration//GEN-END:variables

public void tampil() {
    try {
        Valid.tabelKosong(tabMode);
        mapKdPoli.clear();

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("X-Cons-ID", koneksiDB.CONSIDAPIBPJS());
        utc = String.valueOf(api.GetUTCdatetimeAsString());
        headers.add("X-Timestamp", utc);
        headers.add("X-Signature", api.getHmac(utc));
        headers.add("user_key", koneksiDB.USERKEYAPIBPJS());

        String tglAwal = "", tglAkhir = "", filterApi = "", fieldDb = "";
        if (R1.isSelected()) {
            tglAwal = Valid.SetTgl(DTPTanggalSurat1.getSelectedItem() + "");
            tglAkhir = Valid.SetTgl(DTPTanggalSurat2.getSelectedItem() + "");
            filterApi = "1"; // Filter Tanggal Terbit Surat di BPJS
            fieldDb = "tgl_surat"; // Filter Tanggal Surat di Database SIMRS
        } else {
            tglAwal = Valid.SetTgl(DTPTanggalKontrol1.getSelectedItem() + "");
            tglAkhir = Valid.SetTgl(DTPTanggalKontrol2.getSelectedItem() + "");
            filterApi = "2"; // Filter Tanggal Rencana Kontrol di BPJS
            fieldDb = "tgl_rencana"; // Filter Tanggal Rencana di Database SIMRS
        }

        java.util.Set<String> sudahAda = new java.util.HashSet<>();
        java.sql.PreparedStatement psCek = null;
        java.sql.ResultSet rsCek = null;
        try {
            psCek = koneksi.prepareStatement(
                "select no_surat from bridging_surat_kontrol_bpjs " +
                "where " + fieldDb + " between ? and ?");
            psCek.setString(1, tglAwal);
            psCek.setString(2, tglAkhir);
            rsCek = psCek.executeQuery();
            while (rsCek.next()) sudahAda.add(rsCek.getString("no_surat"));
        } catch (Exception e) {
            System.out.println("Gagal ambil cache no_surat: " + e);
        } finally {
            if (rsCek != null) try { rsCek.close(); } catch (Exception ignored) {}
            if (psCek != null) try { psCek.close(); } catch (Exception ignored) {}
        }

        URL = koneksiDB.URLAPIBPJS() + "/RencanaKontrol/ListRencanaKontrol/tglAwal/"
              + tglAwal + "/tglAkhir/" + tglAkhir + "/filter/" + filterApi;

        requestEntity = new HttpEntity<>(headers);
        root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
        nameNode = root.path("metaData");

        if (!"200".equals(nameNode.path("code").asText())) {
            JOptionPane.showMessageDialog(null, nameNode.path("message").asText());
            return;
        }

        response = mapper.readTree(api.Decrypt(root.path("response").asText(), utc));
        if (!response.path("list").isArray()) {
            JOptionPane.showMessageDialog(null, "Response BPJS tidak berisi list.");
            return;
        }

        int totalBpjs = 0, totalSimrs = sudahAda.size(), selisih = 0, skipSpri = 0, skipSepNull = 0;
        int sudahAdaDiSimrs = 0;
        i = 1;

        for (JsonNode list : response.path("list")) {
            String noSurat = list.path("noSuratKontrol").asText();
            String jnsKontrol = list.path("namaJnsKontrol").asText();
            String jnsPelayanan = list.path("jnsPelayanan").asText();
            String noSepAsal = list.path("noSepAsalKontrol").asText();
 
            if (jnsKontrol == null || !jnsKontrol.toLowerCase().contains("kontrol")) {
                skipSpri++;
                continue;
            }
            totalBpjs++;
            // CEK APAKAH SUDAH ADA DI SIMRS
            if (sudahAda.contains(noSurat)) {
                sudahAdaDiSimrs++;
                continue;
            }

            mapKdPoli.put(noSurat, list.path("kodePoliTujuan").asText());
            tabMode.addRow(new Object[]{
                i + ".",
                noSurat,
                jnsPelayanan,
                jnsKontrol,
                list.path("tglRencanaKontrol").asText(),
                list.path("tglTerbitKontrol").asText(),
                noSepAsal,
                list.path("namaPoliAsal").asText(),
                list.path("namaPoliTujuan").asText(),
                list.path("tglSEP").asText(),
                list.path("kodeDokter").asText(),
                list.path("namaDokter").asText(),
                list.path("noKartu").asText(),
                list.path("nama").asText()
            });
            selisih++;
            i++;
        }

        if (selisih == 0) {
            JOptionPane.showMessageDialog(null,
                    "Tidak ada selisih pada rentang " + tglAwal + " s.d " + tglAkhir + "\n\n"
                    + "Total Surat Kontrol BPJS   : " + totalBpjs + "\n"
                    + "Total Surat Kontrol SIMRS : " + totalSimrs + "\n\n"
                    + "Status : SEMUA DATA SUDAH SINKRON.");
        } else {
            JOptionPane.showMessageDialog(null,
                    "Hasil pengecekan rentang " + tglAwal + " s.d " + tglAkhir + "\n\n"
                    + "Total Surat Kontrol BPJS   : " + totalBpjs + "\n"
                    + "Total Surat Kontrol SIMRS : " + totalSimrs + "\n"
                    + "Belum Sinkron (Selisih)     : " + selisih + "\n\n");
        }

    } catch (Exception ex) {
        System.out.println("Notifikasi BPJS: " + ex);
        if (ex.toString().contains("UnknownHostException")) {
            JOptionPane.showMessageDialog(rootPane, "Koneksi ke server BPJS terputus...!");
        }
    }
}

private void prosesImport() {
    if (tabMode.getRowCount() == 0) {
    JOptionPane.showMessageDialog(null, "Tidak ada data untuk disinkron");
    return;
    }

    this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

    int sukses = 0, gagal = 0, skipFk = 0;
    StringBuilder detailSkip = new StringBuilder();

    for (int r = 0; r < tabMode.getRowCount(); r++) {
        String noSep      = tabMode.getValueAt(r, 6).toString();
        String noSurat    = tabMode.getValueAt(r, 1).toString();
        String tglRencana = tabMode.getValueAt(r, 4).toString();
        String tglSurat   = tabMode.getValueAt(r, 5).toString();
        String kdDokter   = tabMode.getValueAt(r, 10).toString();
        String nmDokter   = tabMode.getValueAt(r, 11).toString();
        String nmPoli     = tabMode.getValueAt(r, 8).toString();
        String kdPoli     = mapKdPoli.getOrDefault(noSurat, "");

        // safety: skip jika sudah ada
        String cek = Sequel.cariIsi("select no_surat from bridging_surat_kontrol_bpjs where no_surat=?", noSurat);
        if (cek != null && !cek.isEmpty()) continue;

        // cek FK no_sep
        String cekSep = Sequel.cariIsi("select no_sep from bridging_sep where no_sep=?", noSep);
        if (cekSep == null || cekSep.isEmpty()) {
            skipFk++;
            detailSkip.append("- ").append(noSurat).append(" (SEP ").append(noSep).append(" belum ada)\n");
            continue;
        }

        // Simpan ke DB (Langsung pakai tglSurat & tglRencana karena sudah yyyy-MM-dd)
        boolean ok = Sequel.menyimpantf(
            "bridging_surat_kontrol_bpjs", "?,?,?,?,?,?,?,?", "No.Surat", 8,
            new String[]{ noSep, tglSurat, noSurat, tglRencana, kdDokter, nmDokter, kdPoli, nmPoli }
        );
        if (ok) sukses++; else gagal++;
    }

    this.setCursor(Cursor.getDefaultCursor());

    String hasil = "Import selesai.\nBerhasil: " + sukses
                 + "\nGagal: " + gagal;
    if (detailSkip.length() > 0) hasil += "\n\nDetail yang dilewati:\n" + detailSkip;
    
    JOptionPane.showMessageDialog(null, hasil);
    tampil(); // Refresh tabel
}

    public JTable getTable(){
        return tbKamar;
    }
}
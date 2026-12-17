package fungsi;

import java.awt.Color;
import java.awt.Component;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JTable;
import javax.swing.plaf.UIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class WarnaTableModif extends DefaultTableCellRenderer implements UIResource {
    private static final long serialVersionUID = 4L;
    private static final Color PUTIH = new Color(255, 255, 255);
    private static final Color ZEBRA = new Color(245, 250, 245);
    private static final Color HIJAU_SINKRON  = new Color(119, 221, 119);
    private static final String KOLOM_SYNC = "Antrian";
    private int kolomSync = -1;
    
    private static Set<String> listNoSuratHighlight = new HashSet<>();
    
    public static void setHighlightNoSurat(Set<String> listSurat) {
        listNoSuratHighlight = listSurat;
    }
    
    public static void clearHighlight() {
        listNoSuratHighlight.clear();
    }
    
    public WarnaTableModif() { super(); }
    public WarnaTableModif(int kolomSync) { this.kolomSync = kolomSync; }
    public void setKolomSync(int kolomSync) { this.kolomSync = kolomSync; }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
        // 1. Set Warna Dasar (Putih/Zebra)
        if (!isSelected) {
            component.setBackground(row % 2 == 1 ? ZEBRA : PUTIH);
        } else {
            component.setBackground(table.getSelectionBackground());
        }
        
        // 2. Cek Logika Antrian Bawaan
        int idxSync = kolomSync >= 0 ? kolomSync : cariIndexKolom(table, KOLOM_SYNC);
        if (idxSync >= 0 && idxSync < table.getColumnCount()) {
            Object sync = table.getValueAt(row, idxSync);
            if (sync != null && !sync.toString().trim().isEmpty()) {
                component.setBackground(HIJAU_SINKRON);
            }
        }

        // 3. Cek Logika Baru Import (Ditaruh paling bawah agar menimpa semua warna)
        Object noSurat = table.getValueAt(row, 9); 
        if (noSurat != null && listNoSuratHighlight.contains(noSurat.toString())) {
            component.setBackground(HIJAU_SINKRON); 
            component.setForeground(Color.BLACK);
        }
 
        return component;
    }
    
    private int cariIndexKolom(JTable table, String namaKolom) {
        TableColumnModel model = table.getColumnModel();
        for (int i = 0; i < model.getColumnCount(); i++) {
            TableColumn col = model.getColumn(i);
            Object header = col.getHeaderValue();
            if (header != null && namaKolom.equalsIgnoreCase(header.toString())) return i;
        }
        return -1;
    }
}
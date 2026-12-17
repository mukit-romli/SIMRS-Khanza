package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.plaf.UIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class WarnaTable extends DefaultTableCellRenderer implements UIResource {
    private static final long serialVersionUID = 4L;
    private static final Color PUTIH = new Color(255, 255, 255);
    private static final Color ZEBRA = new Color(245, 250, 245);
    private static final Color HIJAU_SINKRON  = new Color(119, 221, 119);
    private static final String KOLOM_SYNC = "Antrian";
    private int kolomSync = -1;
    
    
    public WarnaTable() {
        super();
    }

    public WarnaTable(int kolomSync) {
        this.kolomSync = kolomSync;
    }

    public void setKolomSync(int kolomSync) {
        this.kolomSync = kolomSync;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            component.setBackground(row % 2 == 1 ? ZEBRA : PUTIH);
        }
        int idxSync = kolomSync >= 0 ? kolomSync : cariIndexKolom(table, KOLOM_SYNC);
            if (idxSync >= 0 && idxSync < table.getColumnCount()) {
                Object sync = table.getValueAt(row, idxSync);
                if (sync != null && !sync.toString().trim().isEmpty()) {
                    component.setBackground(HIJAU_SINKRON);
                }
            }
 
        return component;
    }
    private int cariIndexKolom(JTable table, String namaKolom) {
        TableColumnModel model = table.getColumnModel();
        for (int i = 0; i < model.getColumnCount(); i++) {
            TableColumn col = model.getColumn(i);
            Object header = col.getHeaderValue();
            if (header != null && namaKolom.equalsIgnoreCase(header.toString())) {
                return i;
            }
        }
        return -1;
    }
}
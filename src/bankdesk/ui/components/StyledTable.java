package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** A read-only table with taller rows, striped rows, and a highlight on the row under the mouse. */
public class StyledTable extends JTable {

    private static final Color HOVER_ROW = Theme.SURFACE_HOVER;

    private int hoverRow = -1;

    public StyledTable(String... columnNames) {
        super(new ReadOnlyModel(columnNames));
        setRowHeight(38);
        setFont(Theme.font(Font.PLAIN, 13));
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(Theme.PRIMARY_SOFT);
        setSelectionForeground(Theme.TEXT);
        setFillsViewportHeight(true);
        setAutoCreateRowSorter(true);   // click a column header to sort

        JTableHeader header = getTableHeader();
        header.setFont(Theme.font(Font.BOLD, 12));
        header.setForeground(Theme.TEXT_MUTED);
        header.setBackground(Theme.SURFACE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        // MouseMotionListener + MouseListener: track which row the mouse is over.
        MouseAdapter hoverTracker = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                if (row != hoverRow) {
                    hoverRow = row;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                repaint();
            }
        };
        addMouseMotionListener(hoverTracker);
        addMouseListener(hoverTracker);
    }

    /** Sets how wide each column starts (the table still stretches to fill its space). */
    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length; i++) {
            getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public DefaultTableModel getTableModel() {
        return (DefaultTableModel) getModel();
    }

    /** Called for every cell before it is drawn: we set stripes, hover color and padding here. */
    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component cell = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            if (row == hoverRow) {
                cell.setBackground(HOVER_ROW);
            } else {
                cell.setBackground(row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
            }
        }
        if (cell instanceof JComponent) {
            ((JComponent) cell).setBorder(new EmptyBorder(0, 10, 0, 10));
        }
        return cell;
    }

    /** Table model where cells cannot be edited by typing, and numbers sort as numbers. */
    private static class ReadOnlyModel extends DefaultTableModel {

        ReadOnlyModel(String[] columnNames) {
            super(columnNames, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (getRowCount() > 0 && getValueAt(0, column) != null) {
                return getValueAt(0, column).getClass();
            }
            return Object.class;
        }
    }
}

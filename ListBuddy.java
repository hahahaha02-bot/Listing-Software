import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import javax.swing.text.AbstractDocument;

public class ListBuddy {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ListBuddy::createUI);
    }

    private static DefaultTableModel tableModel;

    private static void createUI() {
        JFrame frame = new JFrame("List Buddy");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 550);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("No Title", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(70, 130, 180));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel searchLabel = new JLabel("\uD83D\uDD0D");
        searchLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        JTextField searchField = new JTextField(20);
        searchField.setToolTipText("Search names...");
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        frame.add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel();
        JTable table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 16));
        table.setRowHeight(26);

        table.getTableHeader().setBackground(new Color(100, 149, 237));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (isSelected)
                    c.setBackground(new Color(173, 216, 230));
                else
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(230, 240, 255));
                return c;
            }
        });

        attachSorter(table, searchField);

        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addColumnBtn = new JButton("Add Column");
        JButton renameColumnBtn = new JButton("Rename Column");
        JButton removeColumnBtn = new JButton("Remove Column");
        JButton addRowBtn = new JButton("Add Row");
        JButton removeRowBtn = new JButton("Remove Row");
        JButton setTitleBtn = new JButton("Set Title");
        JButton saveBtn = new JButton("Save Table");
        JButton newBtn = new JButton("New Table");

        buttonPanel.add(addColumnBtn);
        buttonPanel.add(renameColumnBtn);
        buttonPanel.add(removeColumnBtn);
        buttonPanel.add(addRowBtn);
        buttonPanel.add(removeRowBtn);
        buttonPanel.add(setTitleBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(newBtn);

        frame.add(buttonPanel, BorderLayout.SOUTH);

        addColumnBtn.addActionListener(e -> {
            String colName = JOptionPane.showInputDialog(frame, "Enter column name:");
            if (colName != null && !colName.trim().isEmpty()) {
                tableModel.addColumn(colName.trim());
            }
        });

        renameColumnBtn.addActionListener(e -> {
            int colCount = tableModel.getColumnCount();
            if (colCount == 0) { JOptionPane.showMessageDialog(frame, "No columns to rename."); return; }

            String[] colNames = new String[colCount];
            for (int i = 0; i < colCount; i++) colNames[i] = tableModel.getColumnName(i);

            String chosenCol = (String) JOptionPane.showInputDialog(frame,
                    "Select column to rename:", "Rename Column",
                    JOptionPane.PLAIN_MESSAGE, null, colNames, colNames[0]);

            if (chosenCol != null) {
                int colIndex = -1;
                for (int i = 0; i < colCount; i++)
                    if (tableModel.getColumnName(i).equals(chosenCol)) colIndex = i;

                String newName = JOptionPane.showInputDialog(frame,
                        "Enter new name for '" + chosenCol + "':");

                if (newName != null && !newName.trim().isEmpty() && colIndex != -1) {
                    Object[] newColumns = new Object[colCount];
                    for (int i = 0; i < colCount; i++)
                        newColumns[i] = (i == colIndex) ? newName.trim() : tableModel.getColumnName(i);

                    int rowCount = tableModel.getRowCount();
                    Object[][] data = new Object[rowCount][colCount];
                    for (int r = 0; r < rowCount; r++)
                        for (int c = 0; c < colCount; c++)
                            data[r][c] = tableModel.getValueAt(r, c);

                    DefaultTableModel newModel = new DefaultTableModel(data, newColumns);
                    table.setModel(newModel);
                    tableModel = newModel;
                    attachSorter(table, searchField);
                }
            }
        });

        removeColumnBtn.addActionListener(e -> {
            int colCount = tableModel.getColumnCount();
            if (colCount == 0) { JOptionPane.showMessageDialog(frame, "No columns to remove."); return; }

            String[] colNames = new String[colCount];
            for (int i = 0; i < colCount; i++) colNames[i] = tableModel.getColumnName(i);

            String chosenCol = (String) JOptionPane.showInputDialog(frame,
                    "Select column to remove:", "Remove Column",
                    JOptionPane.PLAIN_MESSAGE, null, colNames, colNames[0]);

            if (chosenCol != null) {
                int colIndex = -1;
                for (int i = 0; i < colCount; i++)
                    if (tableModel.getColumnName(i).equals(chosenCol)) colIndex = i;

                if (colIndex != -1) {
                    DefaultTableModel newModel = new DefaultTableModel();
                    for (int i = 0; i < colCount; i++)
                        if (i != colIndex) newModel.addColumn(tableModel.getColumnName(i));

                    for (int r = 0; r < tableModel.getRowCount(); r++) {
                        Object[] rowData = new Object[colCount - 1];
                        int idx = 0;
                        for (int c = 0; c < colCount; c++)
                            if (c != colIndex) rowData[idx++] = tableModel.getValueAt(r, c);
                        newModel.addRow(rowData);
                    }

                    table.setModel(newModel);
                    tableModel = newModel;
                    attachSorter(table, searchField);
                }
            }
        });

        addRowBtn.addActionListener(e -> {
            int colCount = tableModel.getColumnCount();
            if (colCount == 0) { JOptionPane.showMessageDialog(frame, "Add at least one column first!"); return; }

            JPanel panel = new JPanel(new GridLayout(colCount, 2, 5, 5));
            JTextField[] fields = new JTextField[colCount];

            for (int i = 0; i < colCount; i++) {
                panel.add(new JLabel(tableModel.getColumnName(i) + ":"));
                fields[i] = new JTextField(15);
                panel.add(fields[i]);
            }

            if (JOptionPane.showConfirmDialog(frame, panel, "Enter row data",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

                Object[] rowData = new Object[colCount];
                for (int i = 0; i < colCount; i++) rowData[i] = fields[i].getText();
                tableModel.addRow(rowData);
            }
        });

        removeRowBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row to remove.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(row);
            tableModel.removeRow(modelRow);
        });

        setTitleBtn.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(frame, "Enter table title:");
            if (title != null) titleLabel.setText(title);
        });

        saveBtn.addActionListener(e -> {
            if (tableModel.getColumnCount() == 0) { JOptionPane.showMessageDialog(frame, "Nothing to save!"); return; }

            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                try (java.io.PrintWriter pw = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                    pw.println("Title: " + titleLabel.getText());

                    for (int i = 0; i < tableModel.getColumnCount(); i++) {
                        pw.print(tableModel.getColumnName(i));
                        if (i < tableModel.getColumnCount() - 1) pw.print(",");
                    }
                    pw.println();

                    for (int r = 0; r < tableModel.getRowCount(); r++) {
                        for (int c = 0; c < tableModel.getColumnCount(); c++) {
                            Object val = tableModel.getValueAt(r, c);
                            pw.print(val != null ? val : "");
                            if (c < tableModel.getColumnCount() - 1) pw.print(",");
                        }
                        pw.println();
                    }

                    JOptionPane.showMessageDialog(frame, "Table saved successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Save error: " + ex.getMessage());
                }
            }
        });

        newBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to create a new table?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                DefaultTableModel newModel = new DefaultTableModel();
                table.setModel(newModel);
                tableModel = newModel;
                attachSorter(table, searchField);
                titleLabel.setText("No Title");
            }
        });

        frame.setVisible(true);
    }

    private static void attachSorter(JTable table, JTextField searchField) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        AbstractDocument doc = (AbstractDocument) searchField.getDocument();
        for (DocumentListener dl : doc.getDocumentListeners()) doc.removeDocumentListener(dl);

        doc.addDocumentListener(new DocumentListener() {
            private void filter() {
                String txt = searchField.getText().trim();
                if (txt.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)^" + Pattern.quote(txt)));
                }
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
    }
}

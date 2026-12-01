package lostandfound.ui;

import java.awt.BorderLayout;
import java.util.List;
import java.util.function.IntSupplier;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lostandfound.model.ItemReport;
import lostandfound.model.ReportStatus;
import lostandfound.repository.ItemRepository;

public class MyReportsPanel extends JPanel {

    private final ItemRepository repository;
    private final DefaultTableModel tableModel;
    private final JLabel message;
    private final JTable table;
    private final IntSupplier currentUserId;

    public MyReportsPanel(ItemRepository repository, IntSupplier currentUserId) {
        super(new BorderLayout(5, 5));
        this.repository = repository;
        this.currentUserId = currentUserId;

        String[] columns = {"ID", "Item", "Type", "Location", "Date", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        message = new JLabel();
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        
        JComboBox<ReportStatus> statusBox = new JComboBox<>(ReportStatus.values());
        JButton updateButton = new JButton("Update Status");

        JPanel controls = new JPanel();
        controls.add(new JLabel("New status:"));
        controls.add(statusBox);
        controls.add(updateButton);
        add(controls, BorderLayout.NORTH);

        updateButton.addActionListener(event ->
            updateSelectedStatus((ReportStatus) statusBox.getSelectedItem())
        );
    }
    
    private void updateSelectedStatus(ReportStatus newStatus) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            message.setText("Select one of your reports first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int reportId = (Integer) tableModel.getValueAt(modelRow, 0);
        int ownerId = currentUserId.getAsInt();

        try {
            boolean updated = repository.updateStatus(reportId, ownerId, newStatus);

            if (updated) {
                tableModel.setValueAt(newStatus, modelRow, 5);
                message.setText("Report #" + reportId + " updated to " + newStatus + ".");
            } else {
                refreshReports(ownerId);
                message.setText("That report could not be updated. Select it again.");
            }
        } catch (IllegalStateException ex) {
            message.setText("Could not save the status. Check the database connection.");
            ex.printStackTrace();
        }
    }

    public void refreshReports(int ownerId) {
        tableModel.setRowCount(0);

        try {
            List<ItemReport> reports = repository.findByOwnerId(ownerId);

            for (ItemReport report : reports) {
                tableModel.addRow(new Object[] {
                    report.getId(),
                    report.getName(),
                    report.getType(),
                    report.getLocation(),
                    report.getDate(),
                    report.getStatus()
                });
            }

            if (reports.isEmpty()) {
                message.setText("You haven't posted any reports yet.");
            } else {
                message.setText("Your reports: " + reports.size());
            }
        } catch (IllegalStateException ex) {
            message.setText("Could not load your reports. Check the database connection.");
            ex.printStackTrace();
        }
    }
}
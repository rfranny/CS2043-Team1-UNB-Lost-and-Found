package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.IntSupplier;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.model.ReportStatus;
import lostandfound.model.ReportType;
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

        String[] columns = {"ID", "Item", "Type", "Location", "Date", "Status", "Actions"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        int actionsColumn = table.getColumnCount() - 1;
        table.getColumnModel().getColumn(actionsColumn).setMaxWidth(65);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());

                if (!SwingUtilities.isLeftMouseButton(event)
                        || event.getClickCount() != 1
                        || row < 0 || column < 0
                        || table.convertColumnIndexToModel(column) != actionsColumn) {
                    return;
                }

                table.setRowSelectionInterval(row, row);
                int modelRow = table.convertRowIndexToModel(row);
                int reportId = (Integer) tableModel.getValueAt(modelRow, 0);

                JPopupMenu menu = new JPopupMenu();
                menu.add("Edit report").addActionListener(e -> editReport(reportId));
                
                String itemName = (String) tableModel.getValueAt(modelRow, 1);
                menu.add("Delete report").addActionListener(e -> deleteReport(reportId, itemName));
                
                menu.show(table, event.getX(), event.getY());
            }
        });
        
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
    
    private void editReport(int reportId) {
        int ownerId = currentUserId.getAsInt();
        ItemReport original;

        try {
            original = repository.findById(reportId);
        } catch (IllegalStateException ex) {
            message.setText("Could not load this report. Check the database connection.");
            return;
        }

        if (original == null || original.getOwnerId() != ownerId) {
            refreshReports(ownerId);
            message.setText("This report is no longer available to edit.");
            return;
        }

        JTextField name = new JTextField(original.getName(), 24);
        JTextField location = new JTextField(original.getLocation(), 24);
        JTextField date = new JTextField(original.getDate().toString(), 12);

        JTextArea description = new JTextArea(original.getDescription(), 4, 24);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JComboBox<ReportType> type = new JComboBox<>(ReportType.values());
        type.setSelectedItem(original.getType());

        JComboBox<ItemCategory> category = new JComboBox<>(ItemCategory.values());
        category.setSelectedItem(original.getCategory());

        JComboBox<ReportStatus> status = new JComboBox<>(ReportStatus.values());
        status.setSelectedItem(original.getStatus());

        Object[] form = {
            "Item name", name,
            "Description", new JScrollPane(description),
            "Location", location,
            "Date (YYYY-MM-DD)", date,
            "Type", type,
            "Category", category,
            "Status", status
        };
        String[] buttons = {"Save Changes", "Cancel"};

        while (true) {
            int choice = JOptionPane.showOptionDialog(
                    this, form, "Edit report #" + reportId,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, buttons, buttons[0]);

            if (choice != 0) {
                return; // Cancel or closing the window leaves the report untouched.
            }

            String itemName = name.getText().trim();
            String itemLocation = location.getText().trim();

            if (itemName.isEmpty() || itemLocation.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter an item name and location.");
                continue;
            }

            if (itemName.length() > 255 || itemLocation.length() > 255) {
                JOptionPane.showMessageDialog(this, "Keep the name and location under 256 characters.");
                continue;
            }

            try {
                LocalDate reportDate = LocalDate.parse(date.getText().trim());

                ItemReport edited = new ItemReport(
                        reportId, itemName, description.getText().trim(),
                        itemLocation, reportDate,
                        (ReportType) type.getSelectedItem(),
                        (ItemCategory) category.getSelectedItem(),
                        ownerId, (ReportStatus) status.getSelectedItem()
                );

                boolean saved = repository.updateReport(edited, ownerId);
                refreshReports(ownerId);
                message.setText(saved
                        ? "Changes saved to report #" + reportId + "."
                        : "This report is no longer available to edit.");
                return;

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid date, such as 2026-12-01.");
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, "Could not save. Check the database connection.");
            }
        }
    }
    
    private void deleteReport(int reportId, String itemName) {
        String[] options = {"Cancel", "Delete"};

        int choice = JOptionPane.showOptionDialog(
                this,
                "Delete \"" + itemName + "\"? This cannot be undone.",
                "Delete report",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice != 1) {
            return;
        }

        int ownerId = currentUserId.getAsInt();
        boolean deleted;

        try {
            deleted = repository.deleteReport(reportId, ownerId);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete the report. Check the database connection and permissions.",
                    "Delete unavailable",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        refreshReports(ownerId);

        if (deleted) {
            JOptionPane.showMessageDialog(this, "Report deleted.");
        } else {
            JOptionPane.showMessageDialog(this, "That report is no longer available to delete.");
        }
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
                    report.getStatus(),
                    "..."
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
package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.IntSupplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.model.ReportStatus;
import lostandfound.model.ReportType;
import lostandfound.repository.ItemRepository;

public class MyReportsPanel extends JPanel {

    private final ItemRepository repository;
    private final JLabel message;
    private final JPanel cardsPanel = new JPanel();
    private final IntSupplier currentUserId;

    public MyReportsPanel(ItemRepository repository, IntSupplier currentUserId) {
    	
        super(new BorderLayout(5, 5));
        this.repository = repository;
        this.currentUserId = currentUserId;

        Color pageBackground = new Color(0xF5F7FA);
        Color navy = new Color(0x17324D);

        setBackground(pageBackground);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        JLabel title = new JLabel("My Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        add(title, BorderLayout.NORTH);

        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(pageBackground);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(pageBackground);
        content.add(cardsPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        message = new JLabel();
        message.setForeground(navy);
        message.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        add(message, BorderLayout.SOUTH);
        
    }
    
    private JPanel createMyReportCard(ItemReport report) {
    	
        JPanel card = ReportCard.create(report);

        JLabel dateLabel = new JLabel("Date: " + report.getDate());
        dateLabel.setForeground(new Color(0x526270));

        JButton actionsButton = new JButton("⋯");
        actionsButton.setToolTipText("Report actions");
        
        actionsButton.getAccessibleContext().setAccessibleName(
            "Actions for " + report.getName()
        );

        JPopupMenu menu = new JPopupMenu();
        
        menu.add("Edit report").addActionListener(
            event -> editReport(report.getId())
        );
        
        menu.add("Delete report").addActionListener(
            event -> deleteReport(report.getId(), report.getName())
        );

        actionsButton.addActionListener(event -> {
        	
            int x = actionsButton.getWidth() - menu.getPreferredSize().width;
            menu.show(actionsButton, x, actionsButton.getHeight());
            
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(dateLabel, BorderLayout.WEST);
        footer.add(actionsButton, BorderLayout.EAST);

        card.add(footer, BorderLayout.SOUTH);
        return card;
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

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5DDE5)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.gridy = 0;
        cell.gridwidth = 2;
        cell.anchor = GridBagConstraints.LINE_START;
        cell.insets = new Insets(0, 0, 12, 0);

        JLabel heading = new JLabel();
        heading.putClientProperty("html.disable", true);
        heading.setText(original.getName());
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setForeground(new Color(0x17324D));
        form.add(heading, cell);

        String[] labels = {
        		
            "Item name", "Type", "Category", "Description",
            "Location", "Date (YYYY-MM-DD)", "Status"
            
        };

        JComponent[] fields = {
        		
            name, type, category, new JScrollPane(description),
            location, date, status
            
        };

        cell.gridwidth = 1;
        for (int i = 0; i < fields.length; i++) {
        	
            cell.gridy = i + 1;

            JLabel label = new JLabel(labels[i]);
            label.setLabelFor(fields[i] instanceof JScrollPane ? description : fields[i]);

            cell.gridx = 0;
            cell.weightx = 0;
            cell.fill = GridBagConstraints.NONE;
            cell.anchor = GridBagConstraints.FIRST_LINE_START;
            cell.insets = new Insets(4, 0, 7, 14);
            form.add(label, cell);

            cell.gridx = 1;
            cell.weightx = 1;
            cell.fill = GridBagConstraints.HORIZONTAL;
            cell.insets = new Insets(0, 0, 7, 0);
            form.add(fields[i], cell);
            
        }
        
        String[] buttons = {"Save Changes", "Cancel"};

        while (true) {
        	
            int choice = JOptionPane.showOptionDialog(
            		
                    this, form, "Edit report #" + reportId,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, buttons, buttons[0]);

            if (choice != 0) {
                return;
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

    public void refreshReports(int ownerId) {
    	
        cardsPanel.removeAll();

        try {
        	
            List<ItemReport> reports = repository.findByOwnerId(ownerId);

            for (ItemReport report : reports) {
            	
                if (cardsPanel.getComponentCount() > 0) {
                    cardsPanel.add(Box.createVerticalStrut(6));
                }
                
                cardsPanel.add(createMyReportCard(report));
                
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

        cardsPanel.revalidate();
        cardsPanel.repaint();
        
    }
    
}
package lostandfound.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.IntConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.service.FoundItemService;

public class FoundItemPanel extends JPanel {

    private final FoundItemService service;
    private final IntConsumer onReportSaved;

    private final JTextField nameField;
    private final JTextArea descriptionArea;
    private final JTextField locationField;
    private final JTextField dateField;
    private final JComboBox<ItemCategory> categoryBox;

    private final JButton submitButton;

    public FoundItemPanel(FoundItemService service, IntConsumer onReportSaved) {
    	
        this.service = service;
        this.onReportSaved = onReportSaved;

        Color navy = new Color(0x17324D);

        setLayout(new GridBagLayout());
        setBackground(new Color(0xF5F7FA));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD7DCE2)),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.gridy = 0;
        cell.gridwidth = 2;
        cell.anchor = GridBagConstraints.LINE_START;
        cell.insets = new Insets(0, 0, 14, 0);

        JLabel title = new JLabel("Report Found Item");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);
        card.add(title, cell);

        nameField = new JTextField(24);
        categoryBox = new JComboBox<>(ItemCategory.values());
        categoryBox.setSelectedItem(ItemCategory.OTHER);

        descriptionArea = new JTextArea(3, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);

        locationField = new JTextField(24);
        dateField = new JTextField(24);

        Insets textPadding = new Insets(4, 6, 4, 6);
        nameField.setMargin(textPadding);
        descriptionArea.setMargin(textPadding);
        locationField.setMargin(textPadding);
        dateField.setMargin(textPadding);

        String[] labels = {
            "Item name", "Category", "Description", "Location found", "Date found (YYYY-MM-DD)"
        };
        JComponent[] fields = {
            nameField, categoryBox, descriptionScroll, locationField, dateField
        };

        cell.gridwidth = 1;
        for (int i = 0; i < fields.length; i++) {
            cell.gridy = i + 1;

            cell.gridx = 0;
            cell.fill = GridBagConstraints.NONE;
            cell.anchor = GridBagConstraints.FIRST_LINE_START;
            cell.insets = new Insets(4, 0, 8, 14);
            card.add(new JLabel(labels[i]), cell);

            cell.gridx = 1;
            cell.fill = GridBagConstraints.HORIZONTAL;
            cell.insets = new Insets(0, 0, 8, 0);
            card.add(fields[i], cell);
        }

        submitButton = new JButton("Submit Found Item");
        submitButton.setBackground(navy);
        submitButton.setForeground(Color.WHITE);
        submitButton.setMargin(new Insets(7, 12, 7, 12));

        cell.gridx = 1;
        cell.gridy = fields.length + 1;
        cell.fill = GridBagConstraints.NONE;
        cell.anchor = GridBagConstraints.LINE_END;
        cell.insets = new Insets(4, 0, 0, 0);
        card.add(submitButton, cell);

        add(card);

        submitButton.addActionListener(e -> submitReport());
        
    }

    private void submitReport() {
    	
        try {
        	
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            ItemReport report = service.reportFoundItem(
            		
                nameField.getText(),
                descriptionArea.getText(),
                locationField.getText(),
                date,
                (ItemCategory) categoryBox.getSelectedItem()
                
            );

            JOptionPane.showMessageDialog(this, "Found item reported successfully!\n" + "Report ID: " + report.getId());

            clearForm();
            onReportSaved.accept(report.getId());

        } catch (DateTimeParseException ex) {
        	
            JOptionPane.showMessageDialog(
            		
                this,
                "Please enter the date as YYYY-MM-DD.",
                "Invalid Date",
                JOptionPane.ERROR_MESSAGE
                
            );

        } catch (IllegalArgumentException ex) {
        	
            JOptionPane.showMessageDialog(
            		
                this,
                ex.getMessage(),
                "Invalid Report",
                JOptionPane.ERROR_MESSAGE
                
            );
            
        }
        
    }
    
    void clearForm() {
    	
        nameField.setText("");
        descriptionArea.setText("");
        locationField.setText("");
        dateField.setText("");
        categoryBox.setSelectedItem(ItemCategory.OTHER);
        
    }
    
}
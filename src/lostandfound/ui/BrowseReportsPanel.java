package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.model.ReportType;
import lostandfound.repository.ItemRepository;
import lostandfound.service.BrowseReportsService;

public class BrowseReportsPanel extends JPanel {

    private static final String ALL = "All";

    private final BrowseReportsService service;

    private final JComboBox<String> typeFilter;
    private final JTextField searchField;
    private final JComboBox<String> categoryFilter;
    private final DefaultTableModel tableModel;
    private final JTable reportTable;
    private final JLabel browseMessage = new JLabel();
    

    public BrowseReportsPanel(ItemRepository repository) {
    	
        this.service = new BrowseReportsService(repository);

        setLayout(new BorderLayout(5, 5));

        typeFilter = new JComboBox<>(new String[] {ALL, "Lost", "Found"});
        searchField = new JTextField(16);
        
        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("All Categories");
        
        for (ItemCategory category : ItemCategory.values()) {
            categoryFilter.addItem(category.name());
        }
        
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(new JLabel("Show:"));
        topBar.add(typeFilter);
        topBar.add(categoryFilter);
        JLabel searchLabel = new JLabel("Keyword:");
        searchLabel.setLabelFor(searchField);
        topBar.add(searchLabel);
        topBar.add(searchField);
        topBar.add(searchButton);
        topBar.add(refreshButton);
        add(topBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[] {"ID", "Item Name", "Type", "Location", "Category", "Status"}, 0) {
        	
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
        };

        reportTable = new JTable(tableModel);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        add(browseMessage, BorderLayout.SOUTH);

        typeFilter.addActionListener(e -> refreshReports());
        categoryFilter.addActionListener(e -> refreshReports());
        searchButton.addActionListener(e -> refreshReports());
        searchField.addActionListener(e -> refreshReports());
        refreshButton.addActionListener(e -> refreshReports());
        
        reportTable.addMouseListener(new MouseAdapter() {
        	
            @Override
            public void mouseClicked(MouseEvent event) {
            	
                int row = reportTable.rowAtPoint(event.getPoint());

                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1 && row >= 0) {
                    showReportDetails(row);
                }
                
            }
            
        });

        addHierarchyListener(event -> {
        	
            boolean visibilityChanged =
                    (event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;

            if (visibilityChanged && isShowing()) {
                refreshReports();
            }
            
        });
        
    }

    public void refreshReports() {
    	
    	String selection = (String) categoryFilter.getSelectedItem();

    	ItemCategory category = null;
    	
    	if (!"All Categories".equals(selection)) {
    	    category = ItemCategory.valueOf(selection);
    	}

    	List<ItemReport> reports;

    	try {
    		
    	    reports = service.searchReports(searchField.getText(),selectedType(),category);
    	    
    	} catch (IllegalStateException ex) {
    		
    	    browseMessage.setText("Could not load reports. Check that MySQL is running, then click Refresh.");
    	    return;
    	    
    	}

        tableModel.setRowCount(0);

        for (ItemReport report : reports) {
        	
            tableModel.addRow(new Object[] {
            		
                report.getId(),
                report.getName(),
                report.getType(),
                report.getLocation(),
                report.getCategory(),
                report.getStatus()
            });
            
        }

        browseMessage.setText(reports.isEmpty()
                ? "No reports to show."
                : "Click a report to view its details.");
        
    }

    private ReportType selectedType() {
    	
        String choice = (String) typeFilter.getSelectedItem();

        if ("Lost".equals(choice)) {
            return ReportType.LOST;
        }

        if ("Found".equals(choice)) {
            return ReportType.FOUND;
        }

        return null;
        
    }

    private void showReportDetails(int viewRow) {
    	
        int modelRow = reportTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        ItemReport report = service.getReport(id);

        if (report == null) {
        	
            JOptionPane.showMessageDialog(this, "This report is no longer available.");
            refreshReports();
            return;
            
        }

        String description = report.getDescription().isBlank()
                ? "No description provided."
                : report.getDescription();

        JTextArea details = new JTextArea(10, 32);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        
        details.setText(
        		
                report.getName() + "  ·  " + report.getStatus()
                + "\n\nType: " + report.getType()
                + "\nCategory: " + report.getCategory()
                + "\nLocation: " + report.getLocation()
                + "\nDate: " + report.getDate()
                + "\n\nDescription:\n" + description
                
        );
        
        details.setCaretPosition(0);

        JOptionPane.showMessageDialog(
        		
                this,
                new JScrollPane(details),
                "Report details",
                JOptionPane.PLAIN_MESSAGE
                
        );
        
    }
    
    public void highlightSubmittedReport(int reportId) {
    	
        if (selectReport(reportId)) {
            return;
        }

        searchField.setText("");
        typeFilter.setSelectedIndex(0);
        categoryFilter.setSelectedIndex(0);
        refreshReports();
        selectReport(reportId);
        
    }

    private boolean selectReport(int reportId) {
    	
        for (int row = 0; row < tableModel.getRowCount(); row++) {
        	
            int id = (Integer) tableModel.getValueAt(row, 0);

            if (id == reportId) {
            	
                int viewRow = reportTable.convertRowIndexToView(row);
                
                if (viewRow < 0) {
                    return false;
                }

                reportTable.setRowSelectionInterval(viewRow, viewRow);
                reportTable.scrollRectToVisible(reportTable.getCellRect(viewRow, 0, true));
                return true;
                
            }
            
        }
        
        return false;
        
    }
    
}

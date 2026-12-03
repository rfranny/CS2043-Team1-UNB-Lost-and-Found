package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.model.ReportType;
import lostandfound.repository.ItemRepository;
import lostandfound.service.BrowseReportsService;

public class BrowseReportsPanel extends JPanel {

    private static final String ALL = "All types";

    private final BrowseReportsService service;

    private final JComboBox<String> typeFilter;
    private final JTextField searchField;
    private final JComboBox<ItemCategory> categoryFilter;
    private final javax.swing.DefaultListModel<ItemReport> reportListModel = new javax.swing.DefaultListModel<>();
    private final JList<ItemReport> reportList = new JList<>(reportListModel);
    private final JLabel browseMessage = new JLabel();
    

    public BrowseReportsPanel(ItemRepository repository) {
    	
        this.service = new BrowseReportsService(repository);

        Color navy = new Color(0x17324D);
        Color pageBackground = new Color(0xF5F7FA);

        setLayout(new BorderLayout(0, 10));
        setBackground(pageBackground);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        typeFilter = new JComboBox<>(new String[] {ALL, "Lost", "Found"});
        
        searchField = new JTextField(16) {
        	
            @Override
            protected void paintComponent(java.awt.Graphics g) {
            	
                super.paintComponent(g);

                if (getText().isEmpty()) {
                	
                    java.awt.Insets padding = getInsets();
                    java.awt.FontMetrics metrics = g.getFontMetrics(getFont());
                    int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();

                    g.setColor(new Color(0x667585));
                    g.drawString("Search by keyword…", padding.left + 2, y);
                    
                }
                
            }
            
        };
        
        categoryFilter = new JComboBox<>(ItemCategory.values());
        categoryFilter.insertItemAt(null, 0);
        categoryFilter.setSelectedIndex(0);

        categoryFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                return super.getListCellRendererComponent(
                        list, value == null ? "All Categories" : value,
                        index, isSelected, cellHasFocus);
            }
        });
        
        JButton searchButton = new JButton("Search");
        
        JButton refreshButton = new JButton("↻");
        refreshButton.setFont(refreshButton.getFont().deriveFont(Font.BOLD, 16f));
        refreshButton.setMargin(new java.awt.Insets(2, 8, 2, 8));
        refreshButton.setToolTipText("Refresh reports");
        refreshButton.getAccessibleContext().setAccessibleName("Refresh reports");

        searchField.setToolTipText("Search by keyword");
        searchField.getAccessibleContext().setAccessibleName("Search by keyword");
        typeFilter.getAccessibleContext().setAccessibleName("Report type");
        categoryFilter.getAccessibleContext().setAccessibleName("Item category");

        searchButton.setBackground(new Color(0x2468A2));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(searchButton.getFont().deriveFont(Font.BOLD));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setOpaque(false);
        controls.add(searchButton);
        controls.add(typeFilter);
        controls.add(categoryFilter);
        controls.add(refreshButton);

        JPanel topBar = new JPanel(new BorderLayout(2, 0));
        topBar.setOpaque(false);
        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(controls, BorderLayout.EAST);
        
        JLabel heading = new JLabel("Browse Reports");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        heading.setForeground(navy);

        JPanel browseHeader = new JPanel(new BorderLayout(0, 8));
        browseHeader.setOpaque(false);
        browseHeader.add(heading, BorderLayout.NORTH);
        browseHeader.add(topBar, BorderLayout.CENTER);

        add(browseHeader, BorderLayout.NORTH);

        reportList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportList.setBackground(pageBackground);
        reportList.setVisibleRowCount(5);

        reportList.setCellRenderer((list, report, index, selected, hasFocus) -> {
        	
        	JPanel card = ReportCard.create(report);

            if (selected) {
                card.setBackground(new Color(0xDCEBFA));
            }

            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(pageBackground);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
            row.add(card, BorderLayout.CENTER);
            return row;
            
        });

        JScrollPane cardScroll = new JScrollPane(reportList);
        cardScroll.setBorder(BorderFactory.createEmptyBorder());
        cardScroll.getViewport().setBackground(pageBackground);
        add(cardScroll, BorderLayout.CENTER);

        add(browseMessage, BorderLayout.SOUTH);

        typeFilter.addActionListener(e -> refreshReports());
        categoryFilter.addActionListener(e -> refreshReports());
        searchButton.addActionListener(e -> refreshReports());
        searchField.addActionListener(e -> refreshReports());
        refreshButton.addActionListener(e -> refreshReports());
        
        reportList.addMouseListener(new MouseAdapter() {
        	
            @Override
            public void mouseClicked(MouseEvent event) {
            	
                if (!SwingUtilities.isLeftMouseButton(event) || event.getClickCount() != 1) {
                    return;
                }

                int index = reportList.locationToIndex(event.getPoint());
                
                if (index >= 0 && reportList.getCellBounds(index, index).contains(event.getPoint())) {
                    showReportDetails(reportListModel.getElementAt(index).getId());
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
    	
    	ItemCategory category = (ItemCategory) categoryFilter.getSelectedItem();

    	List<ItemReport> reports;

    	try {
    		
    	    reports = service.searchReports(searchField.getText(),selectedType(),category);
    	    
    	} catch (IllegalStateException ex) {
    		
    	    browseMessage.setText("Could not load reports. Check that MySQL is running, then click Refresh.");
    	    return;
    	    
    	}

    	reportListModel.clear();
    	reportListModel.addAll(reports);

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
    
    private void showReportDetails(int id) {
    	
        ItemReport report = service.getReport(id);

        if (report == null) {
        	
            JOptionPane.showMessageDialog(this, "This report is no longer available.");
            refreshReports();
            return;
            
        }

        String description = report.getDescription().isBlank()
                ? "No description provided."
                : report.getDescription();

        Color navy = new Color(0x17324D);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD7DCE2)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JLabel title = new JLabel();
        title.putClientProperty("html.disable", true);
        title.setText(report.getName());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(navy);
        card.add(title, BorderLayout.NORTH);

        JTextArea details = new JTextArea(10, 32);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(title.getFont().deriveFont(Font.PLAIN, 14f));
        details.setText(
            "Type: " + report.getType()
            + "\nStatus: " + report.getStatus()
            + "\nCategory: " + report.getCategory()
            + "\nLocation: " + report.getLocation()
            + "\nDate: " + report.getDate()
            + "\n\nDescription:\n" + description
        );
        details.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(details);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
            this,
            card,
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
    	
        for (int index = 0; index < reportListModel.size(); index++) {
        	
            ItemReport report = reportListModel.getElementAt(index);

            if (report.getId() == reportId) {
            	
                reportList.setSelectedIndex(index);
                reportList.ensureIndexIsVisible(index);
                return true;
                
            }
            
        }
        
        return false;
        
    }
    
}

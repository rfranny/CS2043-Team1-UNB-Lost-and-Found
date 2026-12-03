package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.IntConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import lostandfound.repository.ItemRepository;
import lostandfound.repository.MySqlItemRepository;
import lostandfound.repository.MySqlUserRepository;
import lostandfound.repository.UserRepository;
import lostandfound.service.FoundItemService;
import lostandfound.service.LoginService;
import lostandfound.service.LostItemService;
import lostandfound.service.RegistrationService;

public class MainFrame extends JFrame {

    public MainFrame() {
    	
        setTitle("UNB Lost and Found");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ItemRepository repository = new MySqlItemRepository();
        
        UserRepository users = new MySqlUserRepository();
        
        RegistrationService registrationService = new RegistrationService(users);
        
        LoginService loginService = new LoginService(users);

        LostItemService lostItemService = new LostItemService(repository, loginService::requireCurrentUserId);

        FoundItemService foundItemService = new FoundItemService(repository, loginService::requireCurrentUserId);

        CardLayout layout = new CardLayout();
        JPanel screens = new JPanel(layout);

        CardLayout pageLayout = new CardLayout();
        JPanel pages = new JPanel(pageLayout);

        BrowseReportsPanel browsePanel = new BrowseReportsPanel(repository);
        MyReportsPanel myReportsPanel = new MyReportsPanel(repository, loginService::requireCurrentUserId);

        pages.add(browsePanel, "browse");
        
        IntConsumer showSavedReport = reportId -> {
        	
            pageLayout.show(pages, "browse");
            SwingUtilities.invokeLater(() -> browsePanel.highlightSubmittedReport(reportId));
            
        };

        LostItemPanel lostPanel = new LostItemPanel(lostItemService, showSavedReport);
        FoundItemPanel foundPanel = new FoundItemPanel(foundItemService, showSavedReport);

        pages.add(lostPanel, "lost");
        pages.add(foundPanel, "found");
        
        pages.add(myReportsPanel, "mine");

        JButton homeButton = new JButton("UNB Lost & Found");
        homeButton.addActionListener(event -> pageLayout.show(pages, "browse"));

        JButton addButton = new JButton("+");
        JPopupMenu addMenu = new JPopupMenu();

        addMenu.add("Report Lost Item").addActionListener(event -> pageLayout.show(pages, "lost"));
        addMenu.add("Report Found Item").addActionListener(event -> pageLayout.show(pages, "found"));

        addButton.addActionListener(event -> addMenu.show(addButton, 0, addButton.getHeight()));

        JButton profileButton = new JButton("Profile ▾");
        profileButton.setToolTipText("Open account menu");
        profileButton.getAccessibleContext().setAccessibleName("Account menu");

        JPopupMenu profileMenu = new JPopupMenu();

        profileMenu.add("My Profile").addActionListener(event -> {
        	
            var user = loginService.getCurrentUser();
            
            JPanel profileCard = new JPanel(new BorderLayout(0, 8));
            profileCard.setBackground(Color.WHITE);
            profileCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD7DCE2)),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
            ));

            JLabel nameLabel = new JLabel();
            nameLabel.putClientProperty("html.disable", true);
            nameLabel.setText(user.getName());
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 20f));
            nameLabel.setForeground(new Color(0x17324D));

            JLabel emailLabel = new JLabel("Email: " + user.getEmail());
            emailLabel.setFont(emailLabel.getFont().deriveFont(Font.PLAIN, 14f));

            profileCard.add(nameLabel, BorderLayout.NORTH);
            profileCard.add(emailLabel, BorderLayout.CENTER);

            JOptionPane.showMessageDialog(
                this,
                profileCard,
                "My Profile",
                JOptionPane.PLAIN_MESSAGE
            );
            
        });

        profileMenu.add("My Reports").addActionListener(event -> {
        	
            myReportsPanel.refreshReports(loginService.requireCurrentUserId());
            pageLayout.show(pages, "mine");
            
        });

        profileMenu.addSeparator();
        
        profileMenu.add("Log Out").addActionListener(event -> {
        	
            loginService.logout();
            lostPanel.clearForm();
            foundPanel.clearForm();
            layout.show(screens, "login");
            
        });

        profileButton.addActionListener(event -> {
        	
            int x = profileButton.getWidth() - profileMenu.getPreferredSize().width;
            profileMenu.show(profileButton, x, profileButton.getHeight());
            
        });

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftButtons.add(addButton);

        JPanel centerButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerButtons.add(homeButton);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightButtons.add(profileButton);

        JPanel header = new JPanel(new GridLayout(1, 3));
        header.add(leftButtons);
        header.add(centerButtons);
        header.add(rightButtons);
        
        Color navy = new Color(0x17324D);
        Color buttonBlue = new Color(0x294C6B);

        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        leftButtons.setOpaque(false);
        centerButtons.setOpaque(false);
        rightButtons.setOpaque(false);

        homeButton.setForeground(Color.WHITE);
        homeButton.setFont(homeButton.getFont().deriveFont(Font.BOLD, 18f));
        homeButton.setContentAreaFilled(false);
        homeButton.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        homeButton.setToolTipText("Back to Browse Reports");

        for (JButton button : new JButton[] {addButton, profileButton}) {
        	
            button.setBackground(buttonBlue);
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
            
        }

        addButton.setToolTipText("Report a lost or found item");
        addButton.getAccessibleContext().setAccessibleName("Report a lost or found item");

        JPanel reportsPanel = new JPanel(new BorderLayout());
        reportsPanel.add(header, BorderLayout.NORTH);
        reportsPanel.add(pages, BorderLayout.CENTER);

        LoginPanel loginPanel = new LoginPanel(
        		
                loginService,
                user -> {
                	
                    String[] words = user.getName().trim().split("\\s+");
                    String initials = words[0].substring(0, 1);
                    
                    if (words.length > 1) {
                        initials += words[words.length - 1].substring(0, 1);
                    }
                    
                    profileButton.setText(initials.toUpperCase() + " ▾");
                    pageLayout.show(pages, "browse");
                    layout.show(screens, "reports");
                    
                },
                
                () -> layout.show(screens, "register")
                
        );

        RegisterPanel registerPanel = new RegisterPanel(
        		
                registrationService,
                () -> layout.show(screens, "login")
                
        );

        screens.add(loginPanel, "login");
        screens.add(registerPanel, "register");
        screens.add(reportsPanel, "reports");

        add(screens);
        layout.show(screens, "login");
        
    }
    
}
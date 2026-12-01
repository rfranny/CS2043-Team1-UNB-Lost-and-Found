package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import lostandfound.repository.ItemRepository;
import lostandfound.repository.MySqlItemRepository;
import lostandfound.repository.MySqlUserRepository;
import lostandfound.repository.UserRepository;
import lostandfound.service.FoundItemService;
import lostandfound.service.LoginService;
import lostandfound.service.LostItemService;
import lostandfound.service.RegistrationService;

public class MainFrame extends JFrame {

    private final ItemRepository repository;

    public MainFrame() {
        setTitle("UNB Lost and Found");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Shared repository for all three features
        repository = new MySqlItemRepository();
        
        UserRepository users = new MySqlUserRepository();
        
        RegistrationService registrationService = new RegistrationService(users);
        
        LoginService loginService = new LoginService(users);

        LostItemService lostItemService = new LostItemService(repository, loginService::requireCurrentUserId);

        FoundItemService foundItemService = new FoundItemService(repository, loginService::requireCurrentUserId);

        JTabbedPane tabs = new JTabbedPane();

        // Your feature
        tabs.addTab(
            "Report Lost Item",
            new LostItemPanel(lostItemService)
        );

        // Nathan's feature
        tabs.addTab(
            "Report Found Item",
            new FoundItemPanel(foundItemService)
        );

        // Kamsi's feature
        tabs.addTab(
            "Browse Reports",
            new BrowseReportsPanel(repository)
        );
        
        MyReportsPanel myReportsPanel = new MyReportsPanel(repository, loginService::requireCurrentUserId);
        tabs.addTab("My Reports", myReportsPanel);

        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == myReportsPanel
                    && loginService.isLoggedIn()) {
                myReportsPanel.refreshReports(loginService.requireCurrentUserId());
            }
        });

        CardLayout layout = new CardLayout();
        JPanel screens = new JPanel(layout);

        LoginPanel loginPanel = new LoginPanel(
            loginService,
            user -> {
                tabs.setSelectedIndex(0);
                layout.show(screens, "reports");
            },
            () -> layout.show(screens, "register")
        );

        RegisterPanel registerPanel = new RegisterPanel(
            registrationService,
            () -> layout.show(screens, "login")
        );

        JButton logoutButton = new JButton("Log Out");
        logoutButton.addActionListener(event -> {
            loginService.logout();
            layout.show(screens, "login");
        });

        JPanel accountBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        accountBar.add(logoutButton);

        JPanel reportsPanel = new JPanel(new BorderLayout());
        reportsPanel.add(accountBar, BorderLayout.NORTH);
        reportsPanel.add(tabs, BorderLayout.CENTER);

        screens.add(loginPanel, "login");
        screens.add(registerPanel, "register");
        screens.add(reportsPanel, "reports");

        add(screens);
        layout.show(screens, "login");
        
    }
}

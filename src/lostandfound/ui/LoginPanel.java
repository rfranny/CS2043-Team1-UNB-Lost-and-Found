package lostandfound.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import lostandfound.model.User;
import lostandfound.service.LoginService;

public class LoginPanel extends JPanel {

    private final LoginService service;
    private final Consumer<User> onLoginSuccess;
    private final Runnable onGoToSignUp;

    private final JTextField emailField;
    private final JPasswordField passwordField;

    private final JButton logInButton;
    private final JButton goToSignUpButton;

    public LoginPanel(LoginService service, Consumer<User> onLoginSuccess, Runnable onGoToSignUp) {
    	
        this.service = service;
        this.onLoginSuccess = onLoginSuccess;
        this.onGoToSignUp = onGoToSignUp;

        Color navy = new Color(0x17324D);

        setLayout(new GridBagLayout());
        setBackground(new Color(0xF5F7FA));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD5DDE5)),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)
        ));

        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("UNB Lost & Found");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);

        row.gridy = 0;
        row.insets = new Insets(0, 0, 18, 0);
        form.add(title, row);

        emailField = new JTextField(28);
        emailField.setMargin(new Insets(5, 8, 5, 8));

        
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setLabelFor(emailField);

        row.gridy = 1;
        row.insets = new Insets(0, 0, 4, 0);
        form.add(emailLabel, row);

        row.gridy = 2;
        row.insets = new Insets(0, 0, 12, 0);
        form.add(emailField, row);

        passwordField = new JPasswordField(28);
        passwordField.setMargin(new Insets(5, 8, 5, 8));
        
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setLabelFor(passwordField);

        row.gridy = 3;
        row.insets = new Insets(0, 0, 4, 0);
        form.add(passwordLabel, row);

        row.gridy = 4;
        row.insets = new Insets(0, 0, 16, 0);
        form.add(passwordField, row);

        logInButton = new JButton("Log In");
        logInButton.setBackground(navy);
        logInButton.setForeground(Color.WHITE);
        logInButton.setOpaque(true);
        logInButton.setFont(logInButton.getFont().deriveFont(Font.BOLD));
        logInButton.setMargin(new Insets(6, 12, 6, 12));

        row.gridy = 5;
        row.insets = new Insets(0, 0, 6, 0);
        form.add(logInButton, row);

        goToSignUpButton = new JButton("Create an account");
        goToSignUpButton.setForeground(navy);
        goToSignUpButton.setContentAreaFilled(false);
        goToSignUpButton.setBorderPainted(false);

        row.gridy = 6;
        row.insets = new Insets(0, 0, 0, 0);
        form.add(goToSignUpButton, row);

        add(form);

        logInButton.addActionListener(e -> submitLogin());
        passwordField.addActionListener(e -> submitLogin());
        goToSignUpButton.addActionListener(e -> onGoToSignUp.run());
        
    }

    private void submitLogin() {
    	
        char[] password = passwordField.getPassword();

        try {
        	
            User user = service.login(emailField.getText(), new String(password));

            clearForm();
            onLoginSuccess.accept(user);

        } catch (IllegalArgumentException ex) {
        	
            passwordField.setText("");

            JOptionPane.showMessageDialog(
            		
                this,
                ex.getMessage(),
                "Log In Failed",
                JOptionPane.ERROR_MESSAGE
                
            );

        } catch (IllegalStateException ex) {
        	
            JOptionPane.showMessageDialog(this, "Could not reach the database. Check that MySQL is running, then try again.", "Login unavailable", JOptionPane.ERROR_MESSAGE);
            
        } finally {
        	
            Arrays.fill(password, '\0');
            
        }
        
    }

    private void clearForm() {
    	
        emailField.setText("");
        passwordField.setText("");
        
    }
    
}
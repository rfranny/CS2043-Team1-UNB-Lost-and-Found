package lostandfound.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import lostandfound.service.RegistrationService;

public class RegisterPanel extends JPanel {

    private final RegistrationService service;
    private final Runnable onGoToLogin;

    private final JTextField nameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    private final JButton signUpButton;
    private final JButton goToLoginButton;

    public RegisterPanel(RegistrationService service, Runnable onGoToLogin) {
    	
        this.service = service;
        this.onGoToLogin = onGoToLogin;

        Color navy = new Color(0x17324D);

        setLayout(new GridBagLayout());
        setBackground(new Color(0xF5F7FA));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD7DCE2)),
            BorderFactory.createEmptyBorder(22, 24, 22, 24)
        ));

        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.anchor = GridBagConstraints.WEST;
        row.insets = new Insets(0, 0, 14, 0);

        JLabel title = new JLabel("Create an account");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);
        card.add(title, row);

        nameField = new JTextField(28);
        emailField = new JTextField(28);
        passwordField = new JPasswordField(28);
        confirmPasswordField = new JPasswordField(28);

        String[] labels = {"Name", "Email", "Password", "Confirm password"};
        JTextField[] fields = {nameField, emailField, passwordField, confirmPasswordField};

        for (int i = 0; i < fields.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setLabelFor(fields[i]);

            row.gridy++;
            row.insets = new Insets(0, 0, 3, 0);
            card.add(label, row);

            fields[i].setMargin(new Insets(5, 8, 5, 8));
            row.gridy++;
            row.insets = new Insets(0, 0, 10, 0);
            card.add(fields[i], row);
        }

        signUpButton = new JButton("Sign Up");
        signUpButton.setBackground(navy);
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setMargin(new Insets(7, 12, 7, 12));
        row.gridy++;
        row.insets = new Insets(3, 0, 4, 0);
        card.add(signUpButton, row);

        goToLoginButton = new JButton("Already have an account? Log In");
        goToLoginButton.setForeground(navy);
        goToLoginButton.setContentAreaFilled(false);
        goToLoginButton.setBorderPainted(false);
        row.gridy++;
        row.insets = new Insets(0, 0, 0, 0);
        card.add(goToLoginButton, row);

        add(card);

        signUpButton.addActionListener(e -> submitRegistration());
        goToLoginButton.addActionListener(e -> onGoToLogin.run());
        
    }

    private void submitRegistration() {
    	
        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        try {
        	
            service.register(
                nameField.getText(),
                emailField.getText(),
                new String(password),
                new String(confirmPassword)
                
            );

            JOptionPane.showMessageDialog(
            		
                this,
                "Account created successfully"
                
            );

            clearForm();
            onGoToLogin.run();

        } catch (IllegalArgumentException ex) {
        	
            JOptionPane.showMessageDialog(
            		
                this,
                ex.getMessage(),
                "Sign Up Failed",
                JOptionPane.ERROR_MESSAGE
                
            );

        } finally {
        	
            Arrays.fill(password, '\0');
            Arrays.fill(confirmPassword, '\0');
            
        }
        
    }

    private void clearForm() {
    	
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        
    }
    
}
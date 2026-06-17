package servicedesk.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import servicedesk.model.User;
import servicedesk.service.AuthenticationService;

// First screen of the application. It collects login details before opening the main system.
public class LoginFrame extends JFrame {
    private final AuthenticationService authenticationService;
    private final JTextField usernameField;
    private final JPasswordField passwordField;

    public LoginFrame() {
        super("ServiceDesk Manager - Login");

        this.authenticationService = new AuthenticationService();
        this.usernameField = new JTextField(18);
        this.passwordField = new JPasswordField(18);

        configureFrame();
        buildLayout();
        connectEvents();
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 260);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void buildLayout() {
        // BorderLayout separates the title, form, and button area clearly.
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GuiTheme.stylePanel(mainPanel);

        JLabel titleLabel = new JLabel("ServiceDesk Manager");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        GuiTheme.styleTitle(titleLabel, 18);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GuiTheme.stylePanel(formPanel);
        // GridBagLayout is used because it lines up labels and input fields neatly.
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username");
        GuiTheme.styleLabel(usernameLabel);
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        GuiTheme.styleInput(usernameField);
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passwordLabel = new JLabel("Password");
        GuiTheme.styleLabel(passwordLabel);
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        GuiTheme.styleInput(passwordField);
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        GuiTheme.stylePanel(buttonPanel);
        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");
        GuiTheme.styleButton(loginButton);
        GuiTheme.styleSecondaryButton(exitButton);
        buttonPanel.add(exitButton);
        buttonPanel.add(loginButton);

        loginButton.addActionListener(event -> attemptLogin());
        exitButton.addActionListener(event -> dispose());

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel outerPanel = new JPanel(new BorderLayout());
        GuiTheme.stylePagePanel(outerPanel);
        outerPanel.setBorder(BorderFactory.createLineBorder(GuiTheme.BORDER_BLUE));
        outerPanel.add(mainPanel, BorderLayout.CENTER);
        outerPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(outerPanel);
    }

    private void connectEvents() {
        usernameField.addActionListener(event -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(event -> attemptLogin());
    }

    private void attemptLogin() {
        try {
            // The GUI asks AuthenticationService to check the details instead of checking them itself.
            User user = authenticationService.login(
                    usernameField.getText(),
                    passwordField.getPassword()
            );

            SwingUtilities.invokeLater(() -> {
                // After a successful login, open the main application for that user.
                MainFrame mainFrame = new MainFrame(user);
                mainFrame.setVisible(true);
                dispose();
            });
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            // Clears the password field so the typed password is not left visible in memory on screen.
            passwordField.setText("");
        }
    }
}

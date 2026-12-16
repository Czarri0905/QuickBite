package com.quickbite.ui;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.Quickbite;
import com.quickbite.config.AppConfig;

/** Mobile-style Login & Sign-Up screen for QuickBite. */
class Login extends JPanel {

    private final MobileApp app;
    private final Map<String, String[]> accounts = new HashMap<>();

    private boolean signUpMode = false;
    private boolean showPassword = false;

    private final JLabel formTitle = Design.createLeftLabel("Welcome back", Font.BOLD, 20, Design.NAVY);
    private final JLabel formSubtitle = Design.createLeftLabel("Sign in to order faster", Font.PLAIN, 13, Design.MUTED);
    private final JLabel nameLabel = Design.createLeftLabel("Full Name", Font.BOLD, 12, Design.NAVY);
    private final JTextField nameField = Design.createTextField("e.g. Cedji Teoxon");
    private final JTextField emailField = Design.createTextField("Email or username");
    private final JPasswordField passwordField = Design.createPasswordField("Password");
    private final JLabel errorLabel = Design.createLeftLabel(" ", Font.PLAIN, 12, Design.DANGER);
    private final JButton submitBtn = Design.createPrimaryButton("Sign In", Design.ORANGE, Design.ORANGE_HOVER);
    private final JButton switchModeBtn = new JButton("Don't have an account? Sign Up");
    private final JButton togglePassBtn = new JButton("Show");

    Login(MobileApp app) {
        this.app = app;
        // Demo account ready out of the box
        accounts.put(AppConfig.DEMO_USERNAME, new String[] {
                AppConfig.DEMO_PASSWORD, AppConfig.DEMO_FULL_NAME, AppConfig.DEMO_EMAIL });
        accounts.put(AppConfig.DEMO_EMAIL, new String[] {
                AppConfig.DEMO_PASSWORD, AppConfig.DEMO_FULL_NAME, AppConfig.DEMO_EMAIL });

        setLayout(new BorderLayout());
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 20, 24));

        add(buildBrandHeader(), BorderLayout.NORTH);
        add(buildFormCard(), BorderLayout.CENTER);
        add(buildBottomActions(), BorderLayout.SOUTH);
        updateModeUI();
    }

    private JPanel buildBrandHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(8, 0, 18, 0));

        header.add(Design.createLogo(64));
        header.add(Box.createVerticalStrut(10));
        header.add(Design.createLabel(AppConfig.APP_NAME, Font.BOLD, 26, Design.NAVY));
        header.add(Box.createVerticalStrut(4));
        header.add(Design.createLabel(AppConfig.APP_TAGLINE, Font.PLAIN, 13, Design.MUTED));
        return header;
    }

    private JPanel buildFormCard() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);

        JPanel card = Design.createRoundedCard(new BorderLayout(), 24);
        card.setBorder(new EmptyBorder(22, 20, 22, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 440));

        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);

        fields.add(formTitle);
        fields.add(Box.createVerticalStrut(3));
        fields.add(formSubtitle);
        fields.add(Box.createVerticalStrut(16));

        fields.add(nameLabel);
        fields.add(Box.createVerticalStrut(5));
        fields.add(nameField);
        fields.add(Box.createVerticalStrut(10));

        fields.add(Design.createLeftLabel("Email or Username", Font.BOLD, 12, Design.NAVY));
        fields.add(Box.createVerticalStrut(5));
        fields.add(emailField);
        fields.add(Box.createVerticalStrut(10));

        JPanel passHeader = new JPanel(new BorderLayout());
        passHeader.setOpaque(false);
        passHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        passHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        passHeader.add(Design.createLeftLabel("Password", Font.BOLD, 12, Design.NAVY), BorderLayout.WEST);

        Design.removeDefaultLook(togglePassBtn);
        togglePassBtn.setFont(Design.font(Font.BOLD, 11));
        togglePassBtn.setForeground(Design.ORANGE);
        togglePassBtn.addActionListener(e -> togglePasswordVisibility());
        passHeader.add(togglePassBtn, BorderLayout.EAST);

        fields.add(passHeader);
        fields.add(Box.createVerticalStrut(5));
        fields.add(passwordField);
        fields.add(Box.createVerticalStrut(8));

        errorLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        fields.add(errorLabel);
        fields.add(Box.createVerticalStrut(10));

        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.addActionListener(e -> handleSubmit());
        fields.add(submitBtn);

        fields.add(Box.createVerticalStrut(12));
        Design.removeDefaultLook(switchModeBtn);
        switchModeBtn.setFont(Design.font(Font.BOLD, 12));
        switchModeBtn.setForeground(Design.NAVY);
        switchModeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        switchModeBtn.addActionListener(e -> {
            signUpMode = !signUpMode;
            errorLabel.setText(" ");
            updateModeUI();
        });
        fields.add(switchModeBtn);

        card.add(fields, BorderLayout.CENTER);
        wrapper.add(card);
        wrapper.add(Box.createVerticalStrut(12));

        JLabel hint = Design.createLabel(
                "Demo login: " + AppConfig.DEMO_USERNAME + " / " + AppConfig.DEMO_PASSWORD,
                Font.PLAIN, 12, Design.MUTED);
        wrapper.add(hint);
        return wrapper;
    }

    private JPanel buildBottomActions() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 0, 8, 0));

        JButton guestBtn = Design.createPillButton("Continue as Guest");
        guestBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guestBtn.addActionListener(e -> app.signIn(AppConfig.GUEST_NAME, AppConfig.GUEST_EMAIL));
        bottom.add(guestBtn);
        return bottom;
    }

    private void updateModeUI() {
        nameLabel.setVisible(signUpMode);
        nameField.setVisible(signUpMode);
        if (signUpMode) {
            formTitle.setText("Create account");
            formSubtitle.setText("Join QuickBite in seconds");
            submitBtn.setText("Create Account");
            switchModeBtn.setText("Already have an account? Sign In");
        } else {
            formTitle.setText("Welcome back");
            formSubtitle.setText("Sign in to order faster");
            submitBtn.setText("Sign In");
            switchModeBtn.setText("Don't have an account? Sign Up");
        }
        revalidate();
        repaint();
    }

    private void togglePasswordVisibility() {
        showPassword = !showPassword;
        passwordField.setEchoChar(showPassword ? (char) 0 : '•');
        togglePassBtn.setText(showPassword ? "Hide" : "Show");
    }

    private void handleSubmit() {
        String identifier = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (signUpMode) {
            String fullName = nameField.getText().trim();
            if (fullName.isEmpty() || identifier.isEmpty() || password.length() < 4) {
                errorLabel.setText("Enter name, email/username, and 4+ char password.");
                return;
            }
            accounts.put(identifier.toLowerCase(), new String[] { password, fullName, identifier });
            errorLabel.setText(" ");
            app.signIn(fullName, identifier);
            return;
        }

        if (identifier.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter your username/email and password.");
            return;
        }

        String[] stored = accounts.get(identifier.toLowerCase());
        if (stored != null) {
            if (!stored[0].equals(password)) {
                errorLabel.setText("Incorrect password. Try demo / 1234.");
                return;
            }
            errorLabel.setText(" ");
            app.signIn(stored[1], stored[2]);
        } else if (password.length() >= 4) {
            // Allow smooth onboarding for any 4+ char password on a new username
            String displayName = identifier.contains("@")
                    ? identifier.substring(0, identifier.indexOf('@'))
                    : identifier;
            displayName = displayName.substring(0, 1).toUpperCase() + displayName.substring(1);
            errorLabel.setText(" ");
            app.signIn(displayName, identifier);
        } else {
            errorLabel.setText("Password must be at least 4 characters.");
        }
    }

    public void resetFields() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
        signUpMode = false;
        updateModeUI();
    }

    public static void main(String[] args) {
        Quickbite.main(args);
    }
}

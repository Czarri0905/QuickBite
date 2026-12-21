package com.quickbite.ui;

import java.awt.*;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.Quickbite;
import com.quickbite.config.AppConfig;
import com.quickbite.model.User;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.UserRepository;

/** Mobile-style Login & Sign-Up screen for QuickBite backed by MySQL. */
class Login extends JPanel {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final MobileApp app;
    private final UserRepository userRepository = new UserRepository();

    private boolean signUpMode = false;
    private boolean showPassword = false;

    private final JLabel formTitle = Design.createLeftLabel("Welcome back", Font.BOLD, 20, Design.NAVY);
    private final JLabel formSubtitle = Design.createLeftLabel("Sign in to order faster", Font.PLAIN, 13, Design.MUTED);
    private final JLabel nameLabel = Design.createLeftLabel("Full Name", Font.BOLD, 12, Design.NAVY);
    private final JTextField nameField = Design.createTextField("e.g. Cedji Teoxon");
    private final JLabel usernameLabel = Design.createLeftLabel("Username", Font.BOLD, 12, Design.NAVY);
    private final JTextField usernameField = Design.createTextField("e.g. cedji");
    private final JLabel emailLabel = Design.createLeftLabel("Email or Username", Font.BOLD, 12, Design.NAVY);
    private final JTextField emailField = Design.createTextField("Email or username");
    private final JPasswordField passwordField = Design.createPasswordField("Password");
    private final JLabel errorLabel = Design.createLeftLabel(" ", Font.PLAIN, 12, Design.DANGER);
    private final JButton submitBtn = Design.createPrimaryButton("Sign In", Design.ORANGE, Design.ORANGE_HOVER);
    private final JButton switchModeBtn = new JButton("Don't have an account? Sign Up");
    private final JButton togglePassBtn = new JButton("Show");
    private final Motion.TransitionPanel formTransition = new Motion.TransitionPanel(new BorderLayout());
    private JPanel formCard;

    Login(MobileApp app) {
        this.app = app;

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
        card.setBorder(new EmptyBorder(22, 20, 24, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));
        this.formCard = card;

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

        fields.add(usernameLabel);
        fields.add(Box.createVerticalStrut(5));
        fields.add(usernameField);
        fields.add(Box.createVerticalStrut(10));

        fields.add(emailLabel);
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
            formTransition.triggerTransition();
        });
        fields.add(switchModeBtn);

        card.add(fields, BorderLayout.CENTER);
        formTransition.add(card, BorderLayout.CENTER);
        wrapper.add(formTransition);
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

        bottom.add(Box.createVerticalStrut(6));
        JButton staffBtn = new JButton("Staff Portal");
        Design.removeDefaultLook(staffBtn);
        staffBtn.setFont(Design.font(Font.BOLD, 12));
        staffBtn.setForeground(Design.MUTED);
        staffBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        staffBtn.addActionListener(e -> StaffDashboard.showStaffLogin(this));
        bottom.add(staffBtn);
        return bottom;
    }

    private void updateModeUI() {
        nameLabel.setVisible(signUpMode);
        nameField.setVisible(signUpMode);
        usernameLabel.setVisible(signUpMode);
        usernameField.setVisible(signUpMode);

        if (signUpMode) {
            formTitle.setText("Create account");
            formSubtitle.setText("Join QuickBite in seconds");
            emailLabel.setText("Email");
            submitBtn.setText("Create Account");
            switchModeBtn.setText("Already have an account? Sign In");
        } else {
            formTitle.setText("Welcome back");
            formSubtitle.setText("Sign in to order faster");
            emailLabel.setText("Email or Username");
            submitBtn.setText("Sign In");
            switchModeBtn.setText("Don't have an account? Sign Up");
        }
        revalidate();
        repaint();
    }

    private void togglePasswordVisibility() {
        showPassword = !showPassword;
        passwordField.setEchoChar(showPassword ? (char) 0 : '\u2022');
        togglePassBtn.setText(showPassword ? "Hide" : "Show");
    }

    private void showInlineError(String message) {
        errorLabel.setText(message);
        Motion.shake(formCard);
    }

    private void handleSubmit() {
        if (!DatabaseConnection.isConfigured()) {
            showDatabaseError("Database is not configured. Copy db.properties.example to db.properties to sign in.");
            return;
        }

        if (signUpMode) {
            handleSignUp();
        } else {
            handleSignIn();
        }
    }

    private void handleSignUp() {
        String fullName = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String password = new String(passwordField.getPassword());

        if (fullName.isEmpty()) {
            showInlineError("Please enter your full name.");
            return;
        }
        if (username.length() < MIN_USERNAME_LENGTH || username.contains(" ")) {
            showInlineError("Username must be at least " + MIN_USERNAME_LENGTH + " chars with no spaces.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showInlineError("Please enter a valid email address.");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showInlineError("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            return;
        }

        try {
            if (userRepository.existsByUsername(username)) {
                showInlineError("That username is already taken.");
                return;
            }
            if (userRepository.existsByEmail(email)) {
                showInlineError("That email is already registered.");
                return;
            }

            User newUser = new User(fullName, username, email, password);
            User savedUser = userRepository.save(newUser);
            errorLabel.setText(" ");
            JOptionPane.showMessageDialog(this,
                    "Account created! Welcome, " + savedUser.getFullName() + ".",
                    "Sign Up Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            app.signIn(savedUser);
        } catch (SQLException ex) {
            showDatabaseError("Could not create account: " + ex.getMessage());
        }
    }

    private void handleSignIn() {
        String identifier = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            showInlineError("Please enter your username/email and password.");
            return;
        }

        try {
            User authenticated = userRepository.authenticate(identifier, password);
            if (authenticated == null) {
                showInlineError("Invalid username/email or password.");
                return;
            }
            errorLabel.setText(" ");
            app.signIn(authenticated);
        } catch (SQLException ex) {
            showDatabaseError("Could not sign in: " + ex.getMessage());
        }
    }

    private void showDatabaseError(String message) {
        errorLabel.setText("Database error. Check your connection.");
        JOptionPane.showMessageDialog(this, message, "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public void resetFields() {
        nameField.setText("");
        usernameField.setText("");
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

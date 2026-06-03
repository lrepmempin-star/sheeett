import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginFrame() {
        setTitle("MotorPH Employee App — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().add(buildContent());
        getRootPane().setDefaultButton(null);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // ── LEFT BRANDING PANEL ──────────────────────────────────────
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x6B, 0x00, 0x00),
                        0, getHeight(), new Color(0x05, 0x05, 0x05));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circle
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 10));
                g2.fillOval(-100, -100, 400, 400);
                g2.setColor(new Color(0xFC, 0x65, 0x08, 20));
                g2.fillOval(100, 300, 350, 350);
                g2.dispose();
            }
        };
        left.setOpaque(false);

        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);

        JLabel motorLabel = new JLabel("Motor");
        motorLabel.setFont(new Font("Arial", Font.BOLD, 52));
        motorLabel.setForeground(AppColors.WHITE);
        motorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel phLabel = new JLabel("PH");
        phLabel.setFont(new Font("Arial", Font.BOLD, 52));
        phLabel.setForeground(AppColors.ACCENT_ORANGE);
        phLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.add(motorLabel);
        logoRow.add(phLabel);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appNameLabel = new JLabel("Employee App");
        appNameLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        appNameLabel.setForeground(new Color(0xFF, 0xFF, 0xFF, 200));
        appNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(AppColors.ACCENT_ORANGE);
        sep.setMaximumSize(new Dimension(120, 2));
        sep.setPreferredSize(new Dimension(120, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagLabel = new JLabel("<html>Streamlined Payroll.<br>Simplified Management.</html>");
        tagLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        tagLabel.setForeground(new Color(0xFF, 0xFF, 0xFF, 150));
        tagLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandBox.add(logoRow);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(appNameLabel);
        brandBox.add(Box.createVerticalStrut(16));
        brandBox.add(sep);
        brandBox.add(Box.createVerticalStrut(16));
        brandBox.add(tagLabel);

        left.add(brandBox);
        root.add(left);

        // ── RIGHT LOGIN PANEL ────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(AppColors.LIGHT_BG);

        JPanel card = buildLoginCard();
        right.add(card);
        root.add(right);

        return root;
    }

    private JPanel buildLoginCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppColors.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER_LIGHT, 1),
            new EmptyBorder(40, 48, 40, 48)
        ));
        card.setMaximumSize(new Dimension(380, 440));
        card.setPreferredSize(new Dimension(380, 440));

        JLabel title = new JLabel("Welcome back");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(AppColors.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(AppColors.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username
        JLabel userLbl = makeFieldLabel("Username");
        usernameField = makeTextField("employee  or  payroll_staff");
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password
        JLabel passLbl = makeFieldLabel("Password");
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        addFocusBorder(passwordField);

        // Hint
        JLabel hintLbl = new JLabel("Password: 12345");
        hintLbl.setFont(new Font("Arial", Font.ITALIC, 11));
        hintLbl.setForeground(AppColors.TEXT_MUTED);
        hintLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(0xE0, 0x20, 0x20));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login Button
        JButton loginBtn = makeOrangeButton("Sign In");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        card.add(hintLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(loginBtn);

        return card;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(AppColors.TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(0xBB, 0xBB, 0xBB));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    Insets ins = getInsets();
                    g2.drawString(placeholder, ins.left, getHeight() - ins.bottom - 4);
                }
            }
        };
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        addFocusBorder(field);
        return field;
    }

    private void addFocusBorder(JComponent comp) {
        comp.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                comp.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.ACCENT_ORANGE, 2),
                    new EmptyBorder(9, 11, 9, 11)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                comp.setBorder(new CompoundBorder(
                    new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
                    new EmptyBorder(10, 12, 10, 12)
                ));
            }
        });
    }

    private JButton makeOrangeButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed() ? new Color(0xD0, 0x50, 0x00) :
                             getModel().isRollover() ? new Color(0xFF, 0x78, 0x20) :
                             AppColors.ACCENT_ORANGE;
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(AppColors.WHITE);
                g2.setFont(getFont());
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (!password.equals("12345") ||
                (!username.equals("employee") && !username.equals("payroll_staff"))) {
            errorLabel.setText("Incorrect username or password.");
            passwordField.setText("");
            shake(this);
            return;
        }
        errorLabel.setText(" ");
        dispose();
        new MainFrame(username).setVisible(true);
    }

    private void shake(JFrame frame) {
        final int[] pos = {0};
        Timer timer = new Timer(30, null);
        Point origin = frame.getLocation();
        timer.addActionListener(e -> {
            int offset = pos[0] % 2 == 0 ? 8 : -8;
            frame.setLocation(origin.x + offset, origin.y);
            pos[0]++;
            if (pos[0] > 8) { frame.setLocation(origin); timer.stop(); }
        });
        timer.start();
    }
}

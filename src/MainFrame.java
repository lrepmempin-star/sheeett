import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final String role;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    public MainFrame(String username) {
        this.role = username;
        setTitle("MotorPH Employee App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── TOP HEADER ───────────────────────────────────────────────
        JPanel header = buildHeader(username);
        add(header, BorderLayout.NORTH);

        // ── SIDEBAR ──────────────────────────────────────────────────
        SidebarPanel sidebar = new SidebarPanel(role, this::navigate);
        add(sidebar, BorderLayout.WEST);

        // ── CONTENT AREA ─────────────────────────────────────────────
        contentArea.setBackground(AppColors.LIGHT_BG);
        add(contentArea, BorderLayout.CENTER);

        // Register panels
        contentArea.add(new DashboardPanel(username, role), "Dashboard");

        if (role.equals("employee")) {
            contentArea.add(new EmployeeInfoPanel(role),  "My Profile");
            contentArea.add(new AttendancePanel(role),    "My Attendance");
        } else {
            contentArea.add(new PayrollPanel(),            "Process Payroll");
            contentArea.add(new AllEmployeesPanel(),       "All Employees");
        }

        cardLayout.show(contentArea, "Dashboard");
    }

    private JPanel buildHeader(String username) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, AppColors.PRIMARY_RED,
                        getWidth(), 0, new Color(0x6B, 0x00, 0x00));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 62));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Logo left
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel motorLbl = new JLabel("Motor");
        motorLbl.setFont(new Font("Arial", Font.BOLD, 24));
        motorLbl.setForeground(AppColors.WHITE);

        JLabel phLbl = new JLabel("PH");
        phLbl.setFont(new Font("Arial", Font.BOLD, 24));
        phLbl.setForeground(AppColors.ACCENT_ORANGE);

        JLabel appLbl = new JLabel("  Employee App");
        appLbl.setFont(new Font("Arial", Font.PLAIN, 16));
        appLbl.setForeground(new Color(0xFF, 0xFF, 0xFF, 180));

        logoPanel.add(motorLbl);
        logoPanel.add(phLbl);
        logoPanel.add(appLbl);
        header.add(logoPanel, BorderLayout.WEST);

        // User info right
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        JLabel roleBadge = new JLabel(role.equals("payroll_staff") ? "Payroll Staff" : "Employee");
        roleBadge.setFont(new Font("Arial", Font.BOLD, 11));
        roleBadge.setForeground(AppColors.SIDEBAR_BG);
        roleBadge.setOpaque(true);
        roleBadge.setBackground(AppColors.ACCENT_ORANGE);
        roleBadge.setBorder(new EmptyBorder(3, 10, 3, 10));

        JLabel userLbl = new JLabel(username.replace("_", " ").toUpperCase());
        userLbl.setFont(new Font("Arial", Font.BOLD, 14));
        userLbl.setForeground(AppColors.WHITE);

        userPanel.add(userLbl);
        userPanel.add(roleBadge);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    private void navigate(String page) {
        cardLayout.show(contentArea, page);
    }
}

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {

    public DashboardPanel(String username, String role) {
        setBackground(AppColors.LIGHT_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 36, 32, 36));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Greeting
        JLabel greet = new JLabel("Welcome, " + formatRole(role) + "!");
        greet.setFont(new Font("Arial", Font.BOLD, 28));
        greet.setForeground(AppColors.TEXT_DARK);
        greet.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLbl = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        dateLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLbl.setForeground(AppColors.TEXT_MUTED);
        dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(greet);
        content.add(Box.createVerticalStrut(4));
        content.add(dateLbl);
        content.add(Box.createVerticalStrut(28));

        // Stats cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        int empCount = DataManager.getInstance().getEmployees().size();
        int attCount = DataManager.getInstance().getAttendance().size();

        statsRow.add(makeStatCard("Total Employees", String.valueOf(empCount), AppColors.PRIMARY_RED));
        statsRow.add(makeStatCard("Attendance Records", String.valueOf(attCount), AppColors.ACCENT_ORANGE));
        statsRow.add(makeStatCard("Payroll Months", "7 (Jun–Dec 2024)", AppColors.SIDEBAR_BG));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(28));

        // Quick Access section
        JLabel qaLabel = new JLabel("Quick Access");
        qaLabel.setFont(new Font("Arial", Font.BOLD, 18));
        qaLabel.setForeground(AppColors.TEXT_DARK);
        qaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(qaLabel);
        content.add(Box.createVerticalStrut(12));

        JPanel tipsPanel = buildTipsPanel(role);
        tipsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(tipsPanel);

        add(content, BorderLayout.NORTH);

        // System info footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        JLabel footerLbl = new JLabel("MotorPH Employee App  •  Payroll Period: June – December 2024  •  Version 1.0");
        footerLbl.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLbl.setForeground(AppColors.TEXT_MUTED);
        footer.add(footerLbl);
        add(footer, BorderLayout.SOUTH);
    }

    private String formatRole(String role) {
        if (role.equals("payroll_staff")) return "Payroll Staff";
        return role.substring(0, 1).toUpperCase() + role.substring(1);
    }

    private JPanel makeStatCard(String label, String value, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth()-3, getHeight()-3, 12, 12);
                g2.setColor(AppColors.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-3, getHeight()-3, 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight()-3, 4, 4);
                g2.fillRect(0, 4, 3, getHeight()-3-4);
                g2.dispose();
            }
        };
        card.setLayout(new GridBagLayout());
        card.setOpaque(false);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(16, 24, 16, 16));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Arial", Font.BOLD, 26));
        valLbl.setForeground(AppColors.TEXT_DARK);
        valLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLbl = new JLabel(label);
        lblLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lblLbl.setForeground(AppColors.TEXT_MUTED);
        lblLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(valLbl);
        inner.add(Box.createVerticalStrut(4));
        inner.add(lblLbl);

        card.add(inner);
        return card;
    }

    private JPanel buildTipsPanel(String role) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 0));
        panel.setOpaque(false);

        if (role.equals("employee")) {
            panel.add(makeTipCard("My Profile", "View your personal employee information and records.", AppColors.PRIMARY_RED));
            panel.add(makeTipCard("My Attendance", "Check your attendance logs and computed work hours.", AppColors.ACCENT_ORANGE));
        } else {
            panel.add(makeTipCard("Process Payroll", "Calculate payroll for a specific employee by employee number.", AppColors.PRIMARY_RED));
            panel.add(makeTipCard("All Employees", "Process and view payroll for all employees at once.", AppColors.ACCENT_ORANGE));
        }
        return panel;
    }

    private JPanel makeTipCard(String title, String desc, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 12, 12);
                g2.setColor(AppColors.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 12, 12);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Arial", Font.BOLD, 10));
        dot.setForeground(accent);
        dot.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.BOLD, 15));
        t.setForeground(AppColors.TEXT_DARK);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel d = new JLabel("<html><body style='width:200px'>" + desc + "</body></html>");
        d.setFont(new Font("Arial", Font.PLAIN, 12));
        d.setForeground(AppColors.TEXT_MUTED);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(dot);
        card.add(Box.createVerticalStrut(4));
        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(d);
        return card;
    }
}

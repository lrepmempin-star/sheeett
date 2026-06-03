import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel {

    public interface NavListener {
        void onNavigate(String page);
    }

    private final List<NavItem> items = new ArrayList<>();
    private String activeItem = "Dashboard";
    private NavListener listener;

    public SidebarPanel(String role, NavListener listener) {
        this.listener = listener;
        setBackground(AppColors.SIDEBAR_BG);
        setPreferredSize(new Dimension(220, 0));
        setLayout(new BorderLayout());

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);
        topSection.setBorder(new EmptyBorder(0, 0, 8, 0));

        // Logo area
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 18));
        logoPanel.setOpaque(false);
        logoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel motorLbl = new JLabel("Motor");
        motorLbl.setFont(new Font("Arial", Font.BOLD, 22));
        motorLbl.setForeground(AppColors.WHITE);

        JLabel phLbl = new JLabel("PH");
        phLbl.setFont(new Font("Arial", Font.BOLD, 22));
        phLbl.setForeground(AppColors.ACCENT_ORANGE);

        logoPanel.add(motorLbl);
        logoPanel.add(phLbl);
        topSection.add(logoPanel);

        // Divider
        JPanel div = new JPanel();
        div.setBackground(AppColors.DIVIDER);
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        div.setPreferredSize(new Dimension(220, 1));
        topSection.add(div);
        topSection.add(Box.createVerticalStrut(16));

        // Nav section label
        JLabel navLbl = new JLabel("NAVIGATION");
        navLbl.setFont(new Font("Arial", Font.BOLD, 10));
        navLbl.setForeground(AppColors.TEXT_MUTED);
        navLbl.setBorder(new EmptyBorder(0, 20, 8, 0));
        navLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(navLbl);

        // Nav items based on role
        addNavItem(topSection, "Dashboard", "\u2302");
        if (role.equals("employee")) {
            addNavItem(topSection, "My Profile",    "\u25A0");
            addNavItem(topSection, "My Attendance", "\u25A6");
        } else {
            addNavItem(topSection, "Process Payroll", "\u25A4");
            addNavItem(topSection, "All Employees",   "\u25A3");
        }

        add(topSection, BorderLayout.NORTH);

        // Bottom logout
        JPanel bottomSection = new JPanel();
        bottomSection.setLayout(new BoxLayout(bottomSection, BoxLayout.Y_AXIS));
        bottomSection.setOpaque(false);
        bottomSection.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel div2 = new JPanel();
        div2.setBackground(AppColors.DIVIDER);
        div2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        bottomSection.add(div2);
        bottomSection.add(Box.createVerticalStrut(8));
        addNavItem(bottomSection, "Logout", "\u2716");

        add(bottomSection, BorderLayout.SOUTH);
    }

    private void addNavItem(JPanel parent, String name, String icon) {
        NavItem item = new NavItem(name, icon);
        items.add(item);

        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { item.hovered = true;  item.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { item.hovered = false; item.repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                if (name.equals("Logout")) {
                    int r = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(SidebarPanel.this),
                        "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                    if (r != JOptionPane.YES_OPTION) return;
                    SwingUtilities.getWindowAncestor(SidebarPanel.this).dispose();
                    new LoginFrame().setVisible(true);
                    return;
                }
                activeItem = name;
                repaintAll();
                if (listener != null) listener.onNavigate(name);
            }
        });
        parent.add(item);
    }

    private void repaintAll() {
        for (NavItem i : items) i.repaint();
    }

    public void setActive(String name) {
        activeItem = name;
        repaintAll();
    }

    private class NavItem extends JPanel {
        final String name, icon;
        boolean hovered = false;

        NavItem(String name, String icon) {
            this.name = name;
            this.icon = icon;
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setPreferredSize(new Dimension(220, 48));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean active = name.equals(activeItem);

            if (active) {
                g2.setColor(new Color(0xFC, 0x65, 0x08, 30));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(AppColors.ACCENT_ORANGE);
                g2.fillRect(0, 0, 4, getHeight());
            } else if (hovered) {
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 15));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // Icon
            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.setColor(active ? AppColors.ACCENT_ORANGE : AppColors.TEXT_MUTED);
            g2.drawString(icon, 20, getHeight() / 2 + 5);

            // Text
            g2.setFont(new Font("Arial", active ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(active ? AppColors.WHITE : new Color(0xC4, 0xC4, 0xC4));
            g2.drawString(name, 46, getHeight() / 2 + 5);

            g2.dispose();
        }
    }
}

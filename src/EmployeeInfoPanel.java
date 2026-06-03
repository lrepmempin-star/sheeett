import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class EmployeeInfoPanel extends JPanel {

    private final String role;
    private JTextField searchField;
    private JPanel resultPanel;

    public EmployeeInfoPanel(String role) {
        this.role = role;
        setBackground(AppColors.LIGHT_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 36, 32, 36));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        // Header
        JLabel title = new JLabel("Employee Profile");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(AppColors.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Search for an employee to view their details");
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(AppColors.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createVerticalStrut(4));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(24));

        // Search bar
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
            new EmptyBorder(10, 14, 10, 14)
        ));
        searchField.setPreferredSize(new Dimension(280, 44));
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                searchField.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.ACCENT_ORANGE, 2),
                    new EmptyBorder(9, 13, 9, 13)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                searchField.setBorder(new CompoundBorder(
                    new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
                    new EmptyBorder(10, 14, 10, 14)
                ));
            }
        });

        JButton searchBtn = makeButton("Search");
        searchBtn.setPreferredSize(new Dimension(110, 44));
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());

        searchRow.add(searchField);
        searchRow.add(Box.createHorizontalStrut(10));
        searchRow.add(searchBtn);

        inner.add(searchRow);
        inner.add(Box.createVerticalStrut(24));

        // Result area
        resultPanel = new JPanel();
        resultPanel.setOpaque(false);
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        showPlaceholder();

        inner.add(resultPanel);

        JScrollPane scroll = new JScrollPane(inner);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void showPlaceholder() {
        resultPanel.removeAll();
        JLabel ph = new JLabel("Enter an Employee Number and press Search");
        ph.setFont(new Font("Arial", Font.ITALIC, 14));
        ph.setForeground(AppColors.TEXT_MUTED);
        ph.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultPanel.add(ph);
        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private void doSearch() {
        String empNo = searchField.getText().trim();
        if (empNo.isEmpty()) {
            showPlaceholder();
            return;
        }
        EmployeeRecord emp = DataManager.getInstance().findEmployee(empNo);
        resultPanel.removeAll();
        if (emp == null) {
            JLabel errLbl = new JLabel("No employee found with number: " + empNo);
            errLbl.setFont(new Font("Arial", Font.PLAIN, 14));
            errLbl.setForeground(new Color(0xCC, 0x00, 0x00));
            errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            resultPanel.add(errLbl);
        } else {
            resultPanel.add(buildProfileCard(emp));
        }
        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private JPanel buildProfileCard(EmployeeRecord emp) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth()-3, getHeight()-3, 14, 14);
                g2.setColor(AppColors.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-3, getHeight()-3, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(0, 0, 8, 8));
        card.setMaximumSize(new Dimension(700, 9999));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Card header bar
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.PRIMARY_RED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 10, 14, 14);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 72));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel nameBlock = new JPanel();
        nameBlock.setOpaque(false);
        nameBlock.setLayout(new BoxLayout(nameBlock, BoxLayout.Y_AXIS));

        JLabel nameLbl = new JLabel(emp.getFullName());
        nameLbl.setFont(new Font("Arial", Font.BOLD, 22));
        nameLbl.setForeground(AppColors.WHITE);

        JLabel posLbl = new JLabel(emp.position + " — " + emp.status);
        posLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        posLbl.setForeground(new Color(0xFF, 0xFF, 0xFF, 200));

        nameBlock.add(nameLbl);
        nameBlock.add(posLbl);
        header.add(nameBlock, BorderLayout.WEST);

        JLabel empNoLbl = new JLabel("#" + emp.employeeNumber);
        empNoLbl.setFont(new Font("Arial", Font.BOLD, 18));
        empNoLbl.setForeground(AppColors.ACCENT_ORANGE);
        header.add(empNoLbl, BorderLayout.EAST);

        card.add(header);

        // Info grid
        JPanel grid = new JPanel(new GridLayout(0, 2, 0, 0));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(4, 0, 0, 0));

        addInfoRow(grid, "Birthday",          emp.birthday,         true);
        addInfoRow(grid, "Address",           emp.address,          false);
        addInfoRow(grid, "Phone Number",      emp.phoneNumber,      true);
        addInfoRow(grid, "SSS Number",        emp.sssNumber,        false);
        addInfoRow(grid, "PhilHealth #",      emp.philHealthNumber, true);
        addInfoRow(grid, "TIN Number",        emp.tinNumber,        false);
        addInfoRow(grid, "Pag-IBIG #",        emp.pagIBIGNumber,    true);
        addInfoRow(grid, "Immediate Supervisor", emp.supervisor,    false);
        addInfoRow(grid, "Basic Salary",      "₱ " + emp.basicSalary, true);
        addInfoRow(grid, "Rice Subsidy",      "₱ " + emp.riceSubsidy, false);
        addInfoRow(grid, "Phone Allowance",   "₱ " + emp.phoneAllowance, true);
        addInfoRow(grid, "Clothing Allowance","₱ " + emp.clothingAllowance, false);
        addInfoRow(grid, "Gross Semi-Monthly","₱ " + emp.grossSemiMonthly, true);
        addInfoRow(grid, "Hourly Rate",       String.format("₱ %.2f", emp.hourlyRate), false);

        card.add(grid);
        return card;
    }

    private void addInfoRow(JPanel grid, String label, String value, boolean alt) {
        JPanel left = infoCell(label, true, alt);
        JPanel right = infoCell(value, false, alt);
        grid.add(left);
        grid.add(right);
    }

    private JPanel infoCell(String text, boolean isLabel, boolean alt) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(alt ? AppColors.TABLE_ROW_ALT : AppColors.WHITE);
        cell.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, AppColors.BORDER_LIGHT),
            new EmptyBorder(12, 24, 12, 24)
        ));
        cell.setPreferredSize(new Dimension(0, 44));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", isLabel ? Font.BOLD : Font.PLAIN, 13));
        lbl.setForeground(isLabel ? AppColors.TEXT_MUTED : AppColors.TEXT_DARK);
        cell.add(lbl, BorderLayout.WEST);
        return cell;
    }

    private JButton makeButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed() ? new Color(0x6B, 0x00, 0x00) :
                             getModel().isRollover() ? new Color(0xA0, 0x00, 0x00) :
                             AppColors.PRIMARY_RED;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

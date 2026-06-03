import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AllEmployeesPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JLabel summaryLabel;
    private JProgressBar progressBar;

    public AllEmployeesPanel() {
        setBackground(AppColors.LIGHT_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 36, 32, 36));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        // Header
        JLabel title = new JLabel("All Employees Payroll");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(AppColors.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Process and view payroll summary for all employees (June–December 2024)");
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(AppColors.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createVerticalStrut(4));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(20));

        // Action row
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton processAllBtn = makeButton("Process All Employees", AppColors.PRIMARY_RED);
        processAllBtn.setPreferredSize(new Dimension(210, 42));
        processAllBtn.addActionListener(e -> processAll());

        JButton clearBtn = makeButton("Clear", AppColors.SIDEBAR_BG);
        clearBtn.setPreferredSize(new Dimension(80, 42));
        clearBtn.addActionListener(e -> clearAll());

        actionRow.add(processAllBtn);
        actionRow.add(Box.createHorizontalStrut(10));
        actionRow.add(clearBtn);
        inner.add(actionRow);
        inner.add(Box.createVerticalStrut(10));

        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        progressBar.setForeground(AppColors.ACCENT_ORANGE);
        progressBar.setBackground(AppColors.BORDER_LIGHT);
        progressBar.setBorderPainted(false);
        progressBar.setVisible(false);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(progressBar);
        inner.add(Box.createVerticalStrut(4));

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        summaryLabel.setForeground(AppColors.TEXT_MUTED);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(summaryLabel);
        inner.add(Box.createVerticalStrut(12));

        // Table — one row per employee per month
        String[] cols = {"Emp #", "Name", "Position", "Month",
                         "1st Hours", "1st Gross",
                         "2nd Hours", "2nd Gross",
                         "SSS", "PhilHealth", "Pag-IBIG", "W-Tax",
                         "Total Ded.", "Monthly Net"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(AppColors.BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(AppColors.WHITE);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        inner.add(scroll);

        add(inner, BorderLayout.CENTER);
    }

    private void processAll() {
        List<EmployeeRecord> employees = DataManager.getInstance().getEmployees();
        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employee records found.", "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.setRowCount(0);
        progressBar.setMaximum(employees.size());
        progressBar.setValue(0);
        progressBar.setVisible(true);
        summaryLabel.setText("Processing...");

        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            double totalNetSum = 0;
            int rowCount = 0;

            @Override protected Void doInBackground() {
                for (int i = 0; i < employees.size(); i++) {
                    EmployeeRecord emp = employees.get(i);
                    List<PayrollResult> results = PayrollEngine.computePayroll(emp.employeeNumber);
                    for (PayrollResult r : results) {
                        publish(new Object[]{
                            emp.employeeNumber,
                            emp.getFullName(),
                            emp.position,
                            r.monthName,
                            String.format("%.2f", r.firstCutoffHours),
                            String.format("₱%.2f", r.firstGross),
                            String.format("%.2f", r.secondCutoffHours),
                            String.format("₱%.2f", r.secondGross),
                            String.format("₱%.2f", r.sss),
                            String.format("₱%.2f", r.philHealth),
                            String.format("₱%.2f", r.pagIBIG),
                            String.format("₱%.2f", r.withholdingTax),
                            String.format("₱%.2f", r.totalDeductions),
                            String.format("₱%.2f", r.totalNetPay)
                        });
                        totalNetSum += r.totalNetPay;
                        rowCount++;
                    }
                    final int prog = i + 1;
                    SwingUtilities.invokeLater(() -> progressBar.setValue(prog));
                }
                return null;
            }

            @Override protected void process(java.util.List<Object[]> chunks) {
                for (Object[] row : chunks) model.addRow(row);
            }

            @Override protected void done() {
                progressBar.setVisible(false);
                summaryLabel.setText(String.format(
                    "Processed %d employees  •  %d payroll records  •  Total Net Pay: ₱%.2f",
                    employees.size(), rowCount, totalNetSum));
            }
        };
        worker.execute();
    }

    private void clearAll() {
        model.setRowCount(0);
        summaryLabel.setText(" ");
        progressBar.setVisible(false);
    }

    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Arial", Font.PLAIN, 12));
        tbl.setRowHeight(36);
        tbl.setShowVerticalLines(true);
        tbl.setGridColor(AppColors.BORDER_LIGHT);
        tbl.setSelectionBackground(new Color(0x8B, 0x00, 0x00, 30));
        tbl.setSelectionForeground(AppColors.TEXT_DARK);
        tbl.setFocusable(false);
        tbl.getTableHeader().setReorderingAllowed(false);
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader th = tbl.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 11));
        th.setBackground(AppColors.TABLE_HEADER);
        th.setForeground(AppColors.WHITE);
        th.setPreferredSize(new Dimension(0, 40));
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setBackground(AppColors.TABLE_HEADER);
                lbl.setForeground(AppColors.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 11));
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                boolean monetary = (c >= 5 && c != 6);
                lbl.setHorizontalAlignment(monetary ? JLabel.RIGHT : JLabel.LEFT);
                if (!sel) {
                    lbl.setBackground(r % 2 == 0 ? AppColors.WHITE : AppColors.TABLE_ROW_ALT);
                    lbl.setForeground(c == 13 ? AppColors.PRIMARY_RED : AppColors.TEXT_DARK);
                } else {
                    lbl.setBackground(new Color(0x8B, 0x00, 0x00, 30));
                    lbl.setForeground(AppColors.TEXT_DARK);
                }
                if (c == 13) lbl.setFont(new Font("Arial", Font.BOLD, 12));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        int[] widths = {65, 160, 160, 90, 75, 100, 75, 100, 85, 90, 80, 85, 90, 110};
        for (int i = 0; i < widths.length && i < tbl.getColumnCount(); i++)
            tbl.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed() ? bg.darker() :
                             getModel().isRollover() ? bg.brighter() : bg;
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
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

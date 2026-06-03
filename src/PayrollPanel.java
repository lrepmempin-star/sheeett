import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PayrollPanel extends JPanel {

    private JTextField empNoField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel empInfoLabel;
    private JLabel summaryLabel;

    public PayrollPanel() {
        setBackground(AppColors.LIGHT_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 36, 32, 36));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        // Header
        JLabel title = new JLabel("Process Payroll");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(AppColors.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Enter an employee number to compute payroll for all months (June–December 2024)");
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(AppColors.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createVerticalStrut(4));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(24));

        // Search Row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        empNoField = new JTextField(18);
        empNoField.setFont(new Font("Arial", Font.PLAIN, 14));
        empNoField.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
            new EmptyBorder(9, 14, 9, 14)
        ));
        empNoField.setPreferredSize(new Dimension(260, 42));
        empNoField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                empNoField.setBorder(new CompoundBorder(new LineBorder(AppColors.ACCENT_ORANGE, 2), new EmptyBorder(8, 13, 8, 13)));
            }
            @Override public void focusLost(FocusEvent e) {
                empNoField.setBorder(new CompoundBorder(new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1), new EmptyBorder(9, 14, 9, 14)));
            }
        });

        JButton processBtn = makeButton("Calculate Payroll", AppColors.PRIMARY_RED);
        processBtn.setPreferredSize(new Dimension(170, 42));
        processBtn.addActionListener(e -> processPayroll());
        empNoField.addActionListener(e -> processPayroll());

        JButton clearBtn = makeButton("Clear", AppColors.SIDEBAR_BG);
        clearBtn.setPreferredSize(new Dimension(80, 42));
        clearBtn.addActionListener(e -> clearResults());

        searchRow.add(empNoField);
        searchRow.add(Box.createHorizontalStrut(10));
        searchRow.add(processBtn);
        searchRow.add(Box.createHorizontalStrut(8));
        searchRow.add(clearBtn);
        inner.add(searchRow);
        inner.add(Box.createVerticalStrut(8));

        // Employee info label
        empInfoLabel = new JLabel(" ");
        empInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        empInfoLabel.setForeground(AppColors.PRIMARY_RED);
        empInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(empInfoLabel);
        inner.add(Box.createVerticalStrut(4));

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        summaryLabel.setForeground(AppColors.TEXT_MUTED);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(summaryLabel);
        inner.add(Box.createVerticalStrut(12));

        // Table
        String[] cols = {"Month", "1st Period", "1st Hours", "1st Gross",
                         "2nd Period", "2nd Hours", "2nd Gross",
                         "SSS", "PhilHealth", "Pag-IBIG", "W-Tax",
                         "Total Ded.", "1st Net", "2nd Net", "Monthly Net"};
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

        JScrollPane outerScroll = new JScrollPane(inner);
        outerScroll.setBorder(null);
        outerScroll.setOpaque(false);
        outerScroll.getViewport().setOpaque(false);
        outerScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(outerScroll, BorderLayout.CENTER);
    }

    private void processPayroll() {
        String empNo = empNoField.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Employee Number.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EmployeeRecord emp = DataManager.getInstance().findEmployee(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Employee #" + empNo + " not found.", "Not Found", JOptionPane.ERROR_MESSAGE);
            clearResults();
            return;
        }

        List<PayrollResult> results = PayrollEngine.computePayroll(empNo);
        model.setRowCount(0);

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No attendance records found for employee #" + empNo, "No Records", JOptionPane.WARNING_MESSAGE);
            empInfoLabel.setText(" ");
            summaryLabel.setText(" ");
            return;
        }

        double totalNetAll = 0;
        for (PayrollResult r : results) {
            model.addRow(new Object[]{
                r.monthName,
                r.monthName + " 1–15",
                String.format("%.2f", r.firstCutoffHours),
                String.format("₱%.2f", r.firstGross),
                r.monthName + " 16–" + r.daysInMonth,
                String.format("%.2f", r.secondCutoffHours),
                String.format("₱%.2f", r.secondGross),
                String.format("₱%.2f", r.sss),
                String.format("₱%.2f", r.philHealth),
                String.format("₱%.2f", r.pagIBIG),
                String.format("₱%.2f", r.withholdingTax),
                String.format("₱%.2f", r.totalDeductions),
                String.format("₱%.2f", r.firstNetPay),
                String.format("₱%.2f", r.secondNetPay),
                String.format("₱%.2f", r.totalNetPay)
            });
            totalNetAll += r.totalNetPay;
        }

        empInfoLabel.setText(emp.getFullName() + " — " + emp.position + " (#" + emp.employeeNumber + ")  •  Hourly Rate: ₱" + String.format("%.2f", emp.hourlyRate));
        summaryLabel.setText(String.format("Showing %d months  •  Total Annual Net Pay: ₱%.2f", results.size(), totalNetAll));
    }

    private void clearResults() {
        empNoField.setText("");
        model.setRowCount(0);
        empInfoLabel.setText(" ");
        summaryLabel.setText(" ");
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
                boolean isMonetary = c >= 3 && c != 4 && c != 5;
                lbl.setHorizontalAlignment(isMonetary ? JLabel.RIGHT : JLabel.LEFT);
                if (!sel) {
                    lbl.setBackground(r % 2 == 0 ? AppColors.WHITE : AppColors.TABLE_ROW_ALT);
                    lbl.setForeground(c == 14 ? AppColors.PRIMARY_RED : AppColors.TEXT_DARK);
                } else {
                    lbl.setBackground(new Color(0x8B, 0x00, 0x00, 30));
                    lbl.setForeground(AppColors.TEXT_DARK);
                }
                if (c == 14) lbl.setFont(new Font("Arial", Font.BOLD, 12));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        int[] widths = {90, 110, 75, 100, 110, 75, 100, 90, 90, 85, 90, 95, 100, 100, 110};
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

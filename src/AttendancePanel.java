import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AttendancePanel extends JPanel {

    private JTextField searchField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel summaryLabel;

    public AttendancePanel(String role) {
        setBackground(AppColors.LIGHT_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 36, 32, 36));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Attendance Records");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(AppColors.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("View daily attendance log with computed work hours");
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(AppColors.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        header.add(Box.createVerticalStrut(20));

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchRow.setOpaque(false);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
            new EmptyBorder(9, 14, 9, 14)
        ));
        searchField.setPreferredSize(new Dimension(280, 42));
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                searchField.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.ACCENT_ORANGE, 2),
                    new EmptyBorder(8, 13, 8, 13)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                searchField.setBorder(new CompoundBorder(
                    new LineBorder(new Color(0xDD, 0xDD, 0xDD), 1),
                    new EmptyBorder(9, 14, 9, 14)
                ));
            }
        });

        JButton searchBtn = makeActionButton("Load Records", AppColors.ACCENT_ORANGE);
        searchBtn.setPreferredSize(new Dimension(140, 42));
        searchBtn.addActionListener(e -> loadAttendance());
        searchField.addActionListener(e -> loadAttendance());

        JButton clearBtn = makeActionButton("Clear", AppColors.SIDEBAR_BG);
        clearBtn.setPreferredSize(new Dimension(80, 42));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            model.setRowCount(0);
            summaryLabel.setText(" ");
        });

        searchRow.add(searchField);
        searchRow.add(Box.createHorizontalStrut(10));
        searchRow.add(searchBtn);
        searchRow.add(Box.createHorizontalStrut(8));
        searchRow.add(clearBtn);

        header.add(searchRow);
        header.add(Box.createVerticalStrut(8));

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        summaryLabel.setForeground(AppColors.TEXT_MUTED);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(summaryLabel);
        header.add(Box.createVerticalStrut(12));

        add(header, BorderLayout.NORTH);

        // Table
        String[] columns = {"Date", "Day", "Log In", "Log Out", "Hours Worked", "Period"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(AppColors.BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(AppColors.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadAttendance() {
        String empNo = searchField.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Employee Number.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EmployeeRecord emp = DataManager.getInstance().findEmployee(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Employee #" + empNo + " not found.", "Not Found", JOptionPane.ERROR_MESSAGE);
            model.setRowCount(0);
            summaryLabel.setText(" ");
            return;
        }

        List<AttendanceRecord> records = DataManager.getInstance().getAttendanceFor(empNo);
        model.setRowCount(0);

        double totalHours = 0;

        for (AttendanceRecord a : records) {
            String period = a.day <= 15 ? "1st Cutoff (1–15)" : "2nd Cutoff (16–EOM)";
            java.time.LocalDate ld = null;
            String dayName = "";
            try {
                ld = java.time.LocalDate.of(a.year, a.month, a.day);
                dayName = ld.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
            } catch (Exception ignored) {}

            model.addRow(new Object[]{
                a.date,
                dayName,
                a.logIn,
                a.logOut,
                String.format("%.2f hrs", a.hoursWorked),
                period
            });
            totalHours += a.hoursWorked;
        }

        summaryLabel.setText(String.format("Showing %d records for %s  •  Total Hours: %.2f hrs",
                records.size(), emp.getFullName(), totalHours));
    }

    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Arial", Font.PLAIN, 13));
        tbl.setRowHeight(38);
        tbl.setShowVerticalLines(false);
        tbl.setGridColor(AppColors.BORDER_LIGHT);
        tbl.setSelectionBackground(new Color(0xFC, 0x65, 0x08, 40));
        tbl.setSelectionForeground(AppColors.TEXT_DARK);
        tbl.setFocusable(false);
        tbl.getTableHeader().setReorderingAllowed(false);

        JTableHeader th = tbl.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 13));
        th.setBackground(AppColors.TABLE_HEADER);
        th.setForeground(AppColors.WHITE);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(null);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setBackground(AppColors.TABLE_HEADER);
                lbl.setForeground(AppColors.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));
                if (sel) {
                    lbl.setBackground(new Color(0xFC, 0x65, 0x08, 40));
                    lbl.setForeground(AppColors.TEXT_DARK);
                } else {
                    lbl.setBackground(r % 2 == 0 ? AppColors.WHITE : AppColors.TABLE_ROW_ALT);
                    lbl.setForeground(AppColors.TEXT_DARK);
                }
                lbl.setOpaque(true);
                // Color "Period" column
                if (c == 5) {
                    lbl.setForeground(v != null && v.toString().contains("1st")
                        ? AppColors.PRIMARY_RED : AppColors.ACCENT_ORANGE);
                }
                return lbl;
            }
        });

        // Column widths
        int[] widths = {110, 60, 90, 90, 120, 160};
        for (int i = 0; i < widths.length && i < tbl.getColumnCount(); i++)
            tbl.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    private JButton makeActionButton(String text, Color bg) {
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

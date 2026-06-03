import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static DataManager instance;
    private List<EmployeeRecord> employees = new ArrayList<>();
    private List<AttendanceRecord> attendance = new ArrayList<>();

    private DataManager() {}

    public static DataManager getInstance() {
        if (instance == null) instance = new DataManager();
        return instance;
    }

    public void loadData() {
        employees.clear();
        attendance.clear();
        loadEmployees();
        loadAttendance();
    }

    private static String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(sb.toString().trim());
                sb = new StringBuilder();
            } else {
                sb.append(c);
            }
        }
        fields.add(sb.toString().trim());
        return fields.toArray(new String[0]);
    }

    private void loadEmployees() {
        String[] paths = {
            "data/Employee Details.csv",
            "../data/Employee Details.csv",
            "Employee Details.csv"
        };
        for (String path : paths) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                br.readLine(); // skip header
                String line;
                while ((line = br.readLine()) != null && !line.trim().isEmpty()) {
                    String[] d = parseCSVLine(line);
                    if (d.length < 19) continue;
                    EmployeeRecord r = new EmployeeRecord();
                    r.employeeNumber   = d[0].trim();
                    r.lastName         = d[1].trim();
                    r.firstName        = d[2].trim();
                    r.birthday         = d[3].trim();
                    r.address          = d[4].trim();
                    r.phoneNumber      = d[5].trim();
                    r.sssNumber        = d[6].trim();
                    r.philHealthNumber = d[7].trim();
                    r.tinNumber        = d[8].trim();
                    r.pagIBIGNumber    = d[9].trim();
                    r.status           = d[10].trim();
                    r.position         = d[11].trim();
                    r.supervisor       = d[12].trim();
                    r.basicSalary      = d[13].trim();
                    r.riceSubsidy      = d[14].trim();
                    r.phoneAllowance   = d[15].trim();
                    r.clothingAllowance = d[16].trim();
                    r.grossSemiMonthly = d[17].trim();
                    try { r.hourlyRate = Double.parseDouble(d[18].trim()); } catch (Exception e) { r.hourlyRate = 0; }
                    employees.add(r);
                }
                return;
            } catch (Exception ignored) {}
        }
        System.err.println("Could not load Employee Details.csv");
    }

    private void loadAttendance() {
        String[] paths = {
            "data/Attendance Record.csv",
            "../data/Attendance Record.csv",
            "Attendance Record.csv"
        };
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("H:mm");
        for (String path : paths) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                br.readLine(); // skip header
                String line;
                while ((line = br.readLine()) != null && !line.trim().isEmpty()) {
                    String[] d = parseCSVLine(line);
                    if (d.length < 6) continue;
                    AttendanceRecord r = new AttendanceRecord();
                    r.employeeNumber = d[0].trim();
                    r.lastName       = d[1].trim();
                    r.firstName      = d[2].trim();
                    r.date           = d[3].trim();
                    r.logIn          = d[4].trim();
                    r.logOut         = d[5].trim();
                    try {
                        String[] dateParts = r.date.split("/");
                        r.month = Integer.parseInt(dateParts[0]);
                        r.day   = Integer.parseInt(dateParts[1]);
                        r.year  = Integer.parseInt(dateParts[2]);
                        LocalTime li = LocalTime.parse(r.logIn, fmt);
                        LocalTime lo = LocalTime.parse(r.logOut, fmt);
                        r.hoursWorked = PayrollEngine.computeHours(li, lo);
                    } catch (Exception e) {
                        r.hoursWorked = 0;
                    }
                    attendance.add(r);
                }
                return;
            } catch (Exception ignored) {}
        }
        System.err.println("Could not load Attendance Record.csv");
    }

    public List<EmployeeRecord> getEmployees() { return employees; }
    public List<AttendanceRecord> getAttendance() { return attendance; }

    public EmployeeRecord findEmployee(String empNo) {
        for (EmployeeRecord e : employees)
            if (e.employeeNumber.equals(empNo.trim())) return e;
        return null;
    }

    public List<AttendanceRecord> getAttendanceFor(String empNo) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord a : attendance)
            if (a.employeeNumber.equals(empNo.trim())) result.add(a);
        return result;
    }
}

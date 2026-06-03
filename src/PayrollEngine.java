import java.time.Duration;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PayrollEngine {

    public static double computeHours(LocalTime login, LocalTime logout) {
        LocalTime graceTime      = LocalTime.of(8, 10);
        LocalTime regularStart   = LocalTime.of(8, 0);
        LocalTime regularEnd     = LocalTime.of(17, 0);
        if (logout.isAfter(regularEnd))  logout = regularEnd;
        if (login.isBefore(regularStart)) login = regularStart;
        if (!login.isAfter(graceTime))   login = regularStart;
        long minutes = Duration.between(login, logout).toMinutes();
        if (minutes > 60) minutes -= 60; else minutes = 0;
        return Math.min(minutes / 60.0, 8.0);
    }

    public static double computeSSS(double gross) {
        if (gross < 3250)  return 135.00;
        if (gross >= 24750) return 1125.00;
        double range = 3250, contribution = 135;
        while (gross >= range) { range += 500; contribution += 22.50; }
        return contribution;
    }

    public static double computePhilHealth(double gross) {
        if (gross <= 10000) return 300.0 / 2;
        if (gross < 60000)  return (gross * 0.03) / 2;
        return 1800.0 / 2;
    }

    public static double computePagIBIG(double gross) {
        if (gross >= 1000 && gross <= 1500) return gross * 0.01;
        if (gross > 1500)                   return gross * 0.02;
        return 0;
    }

    public static double computeWithholding(double gross) {
        if (gross < 20832)                        return 0;
        if (gross < 33333)                        return (gross - 20832) * 0.20;
        if (gross < 66667)                        return ((gross - 33333) * 0.25) + 2500;
        if (gross < 166667)                       return ((gross - 66667) * 0.30) + 10833;
        if (gross < 666667)                       return ((gross - 166667) * 0.32) + 40833.33;
        return ((gross - 666667) * 0.35) + 200833.33;
    }

    public static List<PayrollResult> computePayroll(String empNo) {
        DataManager dm = DataManager.getInstance();
        EmployeeRecord emp = dm.findEmployee(empNo);
        List<PayrollResult> results = new ArrayList<>();
        if (emp == null) return results;

        for (int month = 6; month <= 12; month++) {
            double firstHours = 0, secondHours = 0;
            int daysInMonth = YearMonth.of(2024, month).lengthOfMonth();
            boolean found = false;

            for (AttendanceRecord a : dm.getAttendance()) {
                if (!a.employeeNumber.equals(empNo)) continue;
                found = true;
                if (a.year != 2024 || a.month != month) continue;
                if (a.day <= 15) firstHours  += a.hoursWorked;
                else              secondHours += a.hoursWorked;
            }
            if (!found) continue;

            PayrollResult pr = new PayrollResult();
            pr.month        = month;
            pr.monthName    = monthName(month);
            pr.daysInMonth  = daysInMonth;
            pr.firstCutoffHours  = firstHours;
            pr.secondCutoffHours = secondHours;
            pr.firstGross   = firstHours * emp.hourlyRate;
            pr.secondGross  = secondHours * emp.hourlyRate;
            pr.monthlyGross = pr.firstGross + pr.secondGross;
            pr.sss          = computeSSS(pr.monthlyGross);
            pr.philHealth   = computePhilHealth(pr.monthlyGross);
            pr.pagIBIG      = computePagIBIG(pr.monthlyGross);
            pr.withholdingTax = computeWithholding(pr.monthlyGross);
            pr.totalDeductions = pr.sss + pr.philHealth + pr.pagIBIG + pr.withholdingTax;
            pr.firstNetPay  = pr.firstGross;
            pr.secondNetPay = pr.secondGross - pr.totalDeductions;
            pr.totalNetPay  = pr.firstNetPay + pr.secondNetPay;
            results.add(pr);
        }
        return results;
    }

    public static String monthName(int m) {
        String[] names = {"","January","February","March","April","May","June",
                          "July","August","September","October","November","December"};
        return (m >= 1 && m <= 12) ? names[m] : "Unknown";
    }
}

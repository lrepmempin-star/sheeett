public class EmployeeRecord {
    public String employeeNumber;
    public String lastName;
    public String firstName;
    public String birthday;
    public String address;
    public String phoneNumber;
    public String sssNumber;
    public String philHealthNumber;
    public String tinNumber;
    public String pagIBIGNumber;
    public String status;
    public String position;
    public String supervisor;
    public String basicSalary;
    public String riceSubsidy;
    public String phoneAllowance;
    public String clothingAllowance;
    public String grossSemiMonthly;
    public double hourlyRate;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}

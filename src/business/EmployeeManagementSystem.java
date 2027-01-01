
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * Employee Hiring and Payroll Management
 */
public final class EmployeeManagementSystem {

    public enum Role {
        DRIVER,
        CONDUCTOR,
        HOST,
        MECHANIC,
        MANAGER,
        SECURITY,
        OTHER
    }

    public enum Status {
        ACTIVE,
        FIRED
    }

    public static final class Employee {
        private final int id;
        private final String name;
        private final Role role;
        private final long hiredAt;

        private double monthlySalary;
        private double performanceScore = 50.0;
        private double totalSalaryPaid = 0.0;
        private Status status = Status.ACTIVE;
        private String lastPaidPeriod = "";

        private Employee(int id, String name, Role role,
                         double monthlySalary) {
            this.id = id;
            this.name = name;
            this.role = role;
            this.monthlySalary = monthlySalary;
            this.hiredAt = System.currentTimeMillis();
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public Role getRole() { return role; }
        public double getMonthlySalary() { return monthlySalary; }
        public double getPerformanceScore() { return performanceScore; }
        public double getTotalSalaryPaid() { return totalSalaryPaid; }
        public Status getStatus() { return status; }
        public long getHiredAt() { return hiredAt; }
        public String getLastPaidPeriod() { return lastPaidPeriod; }
    }

    public static final class PayrollReport {
        private final String period;
        private final double totalPaid;
        private final int paidEmployees;
        private final int unpaidEmployees;

        private PayrollReport(String period, double totalPaid,
                              int paidEmployees, int unpaidEmployees) {
            this.period = period;
            this.totalPaid = totalPaid;
            this.paidEmployees = paidEmployees;
            this.unpaidEmployees = unpaidEmployees;
        }

        public String getPeriod() { return period; }
        public double getTotalPaid() { return totalPaid; }
        public int getPaidEmployees() { return paidEmployees; }
        public int getUnpaidEmployees() { return unpaidEmployees; }
    }

    private final VehicleServiceEconomy economy;
    private final List<Employee> employees =
            new ArrayList<Employee>();

    private int nextEmployeeId = 1;
    private String lastPayrollPeriod = "";

    public EmployeeManagementSystem(VehicleServiceEconomy economy) {
        if (economy == null) {
            throw new IllegalArgumentException(
                    "Business economy cannot be null");
        }
        this.economy = economy;
    }

    public Employee hireEmployee(String name, Role role,
                                 double monthlySalary) {
        if (name == null || name.trim().length() == 0
                || role == null || !validAmount(monthlySalary)) {
            return null;
        }

        Employee employee = new Employee(
                nextEmployeeId++,
                name.trim(),
                role,
                monthlySalary
        );

        employees.add(employee);
        return employee;
    }

    public boolean fireEmployee(int id) {
        Employee employee = findEmployee(id);

        if (employee == null || employee.status == Status.FIRED) {
            return false;
        }

        employee.status = Status.FIRED;
        return true;
    }

    public boolean rehireEmployee(int id) {
        Employee employee = findEmployee(id);

        if (employee == null || employee.status == Status.ACTIVE) {
            return false;
        }

        employee.status = Status.ACTIVE;
        return true;
    }

    public boolean changeSalary(int id, double salary) {
        Employee employee = findEmployee(id);

        if (employee == null
                || employee.status != Status.ACTIVE
                || !validAmount(salary)) {
            return false;
        }

        employee.monthlySalary = salary;
        return true;
    }

    public boolean adjustPerformance(int id, double change) {
        Employee employee = findEmployee(id);

        if (employee == null
                || employee.status != Status.ACTIVE
                || Double.isNaN(change)
                || Double.isInfinite(change)) {
            return false;
        }

        employee.performanceScore = Math.max(
                0,
                Math.min(100, employee.performanceScore + change)
        );

        return true;
    }

    public PayrollReport processMonthlyPayroll(String period) {
        if (period == null || period.trim().length() == 0) {
            return null;
        }

        String safePeriod = period.trim();
        double totalPaid = 0.0;
        int paid = 0;
        int unpaid = 0;

        for (Employee employee : employees) {
            if (employee.status != Status.ACTIVE
                    || safePeriod.equals(employee.lastPaidPeriod)) {
                continue;
            }

            boolean success = economy.payEmployeeSalary(
                    employee.name,
                    employee.monthlySalary
            );

            if (success) {
                employee.totalSalaryPaid += employee.monthlySalary;
                employee.lastPaidPeriod = safePeriod;
                totalPaid += employee.monthlySalary;
                paid++;
            } else {
                unpaid++;
            }
        }

        lastPayrollPeriod = safePeriod;

        return new PayrollReport(
                safePeriod,
                totalPaid,
                paid,
                unpaid
        );
    }

    public Employee findEmployee(int id) {
        for (Employee employee : employees) {
            if (employee.id == id) {
                return employee;
            }
        }

        return null;
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public int getActiveEmployeeCount() {
        int count = 0;

        for (Employee employee : employees) {
            if (employee.status == Status.ACTIVE) {
                count++;
            }
        }

        return count;
    }

    public int getEmployeeCount() {
        return employees.size();
    }

    public String getLastPayrollPeriod() {
        return lastPayrollPeriod;
    }

    public double getMonthlyPayrollCost() {
        double total = 0.0;

        for (Employee employee : employees) {
            if (employee.status == Status.ACTIVE) {
                total += employee.monthlySalary;
            }
        }

        return total;
    }

    private boolean validAmount(double amount) {
        return !Double.isNaN(amount)
                && !Double.isInfinite(amount)
                && amount > 0;
    }
}

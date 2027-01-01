
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * COMPANY FLEET MANAGEMENT SYSTEM
 * Java 8 compatible.
 */
public final class FleetManagementSystem {

    public enum VehicleType {
        LUXURY_BUS,
        STANDARD_BUS,
        MINIBUS,
        TRUCK,
        PICKUP,
        SERVICE_VEHICLE,
        OTHER
    }

    public enum VehicleStatus {
        AVAILABLE,
        ON_TRIP,
        IN_GARAGE,
        SOLD
    }

    public static final class FleetVehicle {
        private final int id;
        private final String model;
        private final String registration;
        private final VehicleType type;
        private final double purchasePrice;
        private final long purchasedAt;

        private int assignedDriverId;
        private String assignedRoute;
        private VehicleStatus status;

        private double odometerKm;
        private double totalRevenue;
        private double totalExpenses;
        private double conditionPercent;

        private FleetVehicle(int id, String model,
                String registration, VehicleType type,
                double purchasePrice) {

            this.id = id;
            this.model = model;
            this.registration = registration;
            this.type = type;
            this.purchasePrice = purchasePrice;
            this.purchasedAt = System.currentTimeMillis();

            this.assignedDriverId = -1;
            this.assignedRoute = "";
            this.status = VehicleStatus.AVAILABLE;
            this.odometerKm = 0;
            this.totalRevenue = 0;
            this.totalExpenses = 0;
            this.conditionPercent = 100;
        }

        public int getId() { return id; }
        public String getModel() { return model; }
        public String getRegistration() { return registration; }
        public VehicleType getType() { return type; }
        public double getPurchasePrice() { return purchasePrice; }
        public long getPurchasedAt() { return purchasedAt; }
        public int getAssignedDriverId() { return assignedDriverId; }
        public String getAssignedRoute() { return assignedRoute; }
        public VehicleStatus getStatus() { return status; }
        public double getOdometerKm() { return odometerKm; }
        public double getTotalRevenue() { return totalRevenue; }
        public double getTotalExpenses() { return totalExpenses; }
        public double getConditionPercent() { return conditionPercent; }

        public double getNetEarnings() {
            return totalRevenue - totalExpenses;
        }
    }

    private final BusinessManagementSystem business;
    private final EmployeeManagementSystem employees;

    private final List<FleetVehicle> vehicles =
            new ArrayList<FleetVehicle>();

    private int nextVehicleId = 1;

    public FleetManagementSystem(
            BusinessManagementSystem business,
            EmployeeManagementSystem employees) {

        if (business == null || employees == null) {
            throw new IllegalArgumentException(
                    "Business and employee systems are required");
        }

        this.business = business;
        this.employees = employees;
    }

    // PURCHASE AND REGISTRATION

    public synchronized FleetVehicle purchaseVehicle(
            String model,
            String registration,
            VehicleType type,
            double purchasePrice) {

        if (!business.isBusinessActive()
                || model == null
                || registration == null
                || type == null
                || model.trim().length() == 0
                || registration.trim().length() == 0
                || !validPositive(purchasePrice)) {
            return null;
        }

        if (findByRegistration(registration) != null) {
            return null;
        }

        boolean paid = business.payBusinessExpense(
                "Vehicle purchase: " + model
                + " [" + registration + "]",
                purchasePrice
        );

        if (!paid) return null;

        FleetVehicle vehicle = new FleetVehicle(
                nextVehicleId++,
                model.trim(),
                registration.trim().toUpperCase(),
                type,
                purchasePrice
        );

        vehicles.add(vehicle);
        return vehicle;
    }

    // DRIVER ASSIGNMENT

    public synchronized boolean assignDriver(
            int vehicleId, int employeeId) {

        FleetVehicle vehicle = findVehicle(vehicleId);
        EmployeeManagementSystem.Employee driver =
                employees.findEmployee(employeeId);

        if (vehicle == null
                || driver == null
                || vehicle.status == VehicleStatus.SOLD
                || vehicle.status == VehicleStatus.ON_TRIP
                || driver.getStatus()
                    != EmployeeManagementSystem.Status.ACTIVE
                || driver.getRole()
                    != EmployeeManagementSystem.Role.DRIVER) {
            return false;
        }

        vehicle.assignedDriverId = employeeId;
        return true;
    }

    public synchronized boolean removeDriver(int vehicleId) {
        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status == VehicleStatus.ON_TRIP
                || vehicle.status == VehicleStatus.SOLD) {
            return false;
        }

        vehicle.assignedDriverId = -1;
        return true;
    }

    // ROUTE MANAGEMENT

    public synchronized boolean assignRoute(
            int vehicleId, String route) {

        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || route == null
                || route.trim().length() == 0
                || vehicle.status == VehicleStatus.SOLD
                || vehicle.status == VehicleStatus.ON_TRIP
                || vehicle.status == VehicleStatus.IN_GARAGE) {
            return false;
        }

        vehicle.assignedRoute = route.trim();
        return true;
    }

    // TRIP MANAGEMENT

    public synchronized boolean startTrip(int vehicleId) {
        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status != VehicleStatus.AVAILABLE
                || vehicle.assignedDriverId < 0
                || vehicle.assignedRoute.length() == 0
                || vehicle.conditionPercent <= 0) {
            return false;
        }

        EmployeeManagementSystem.Employee driver =
                employees.findEmployee(vehicle.assignedDriverId);

        if (driver == null
                || driver.getStatus()
                    != EmployeeManagementSystem.Status.ACTIVE
                || driver.getRole()
                    != EmployeeManagementSystem.Role.DRIVER) {
            vehicle.assignedDriverId = -1;
            return false;
        }

        vehicle.status = VehicleStatus.ON_TRIP;
        return true;
    }

    public synchronized boolean completeTrip(
            int vehicleId,
            double distanceKm,
            double revenue,
            double expenses) {

        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status != VehicleStatus.ON_TRIP
                || !validNonNegative(distanceKm)
                || !validNonNegative(revenue)
                || !validNonNegative(expenses)) {
            return false;
        }

        if (expenses > 0
                && !business.hasEnoughCash(expenses)) {
            return false;
        }

        if (expenses > 0) {
            if (!business.payBusinessExpense(
                    "Trip expenses: " + vehicle.registration,
                    expenses)) {
                return false;
            }
        }

        if (revenue > 0) {
            if (!business.receiveIncome(
                    "Trip income: " + vehicle.registration,
                    revenue)) {
                return false;
            }
        }

        vehicle.odometerKm += distanceKm;
        vehicle.totalRevenue += revenue;
        vehicle.totalExpenses += expenses;

        vehicle.status = VehicleStatus.AVAILABLE;

        return true;
    }

    // GARAGE MANAGEMENT

    public synchronized boolean sendToGarage(int vehicleId) {
        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status != VehicleStatus.AVAILABLE) {
            return false;
        }

        vehicle.status = VehicleStatus.IN_GARAGE;
        return true;
    }

    public synchronized boolean releaseFromGarage(
            int vehicleId, double conditionPercent) {

        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status != VehicleStatus.IN_GARAGE
                || !validNonNegative(conditionPercent)
                || conditionPercent > 100) {
            return false;
        }

        vehicle.conditionPercent = conditionPercent;
        vehicle.status = VehicleStatus.AVAILABLE;

        return true;
    }

    public synchronized boolean updateCondition(
            int vehicleId, double conditionPercent) {

        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status == VehicleStatus.SOLD
                || !validNonNegative(conditionPercent)
                || conditionPercent > 100) {
            return false;
        }

        vehicle.conditionPercent = conditionPercent;
        return true;
    }

    // VEHICLE SALE

    public synchronized boolean sellVehicle(
            int vehicleId, double sellingPrice) {

        FleetVehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.status == VehicleStatus.SOLD
                || vehicle.status == VehicleStatus.ON_TRIP
                || !validPositive(sellingPrice)) {
            return false;
        }

        if (!business.receiveIncome(
                "Vehicle sold: " + vehicle.registration,
                sellingPrice)) {
            return false;
        }

        vehicle.status = VehicleStatus.SOLD;
        vehicle.assignedDriverId = -1;
        vehicle.assignedRoute = "";

        return true;
    }

    // SEARCH AND REPORTS

    public synchronized FleetVehicle findVehicle(int id) {
        for (FleetVehicle vehicle : vehicles) {
            if (vehicle.id == id) return vehicle;
        }

        return null;
    }

    public synchronized FleetVehicle findByRegistration(
            String registration) {

        if (registration == null) return null;

        String search = registration.trim();

        for (FleetVehicle vehicle : vehicles) {
            if (vehicle.registration.equalsIgnoreCase(search)
                    && vehicle.status != VehicleStatus.SOLD) {
                return vehicle;
            }
        }

        return null;
    }

    public synchronized List<FleetVehicle> getVehicles() {
        return Collections.unmodifiableList(
                new ArrayList<FleetVehicle>(vehicles));
    }

    public synchronized int getTotalVehicleCount() {
        return vehicles.size();
    }

    public synchronized int getActiveFleetCount() {
        int count = 0;

        for (FleetVehicle vehicle : vehicles) {
            if (vehicle.status != VehicleStatus.SOLD) {
                count++;
            }
        }

        return count;
    }

    public synchronized int getAvailableVehicleCount() {
        int count = 0;

        for (FleetVehicle vehicle : vehicles) {
            if (vehicle.status == VehicleStatus.AVAILABLE) {
                count++;
            }
        }

        return count;
    }

    public synchronized double getFleetRevenue() {
        double total = 0;

        for (FleetVehicle vehicle : vehicles) {
            total += vehicle.totalRevenue;
        }

        return total;
    }

    public synchronized double getFleetExpenses() {
        double total = 0;

        for (FleetVehicle vehicle : vehicles) {
            total += vehicle.totalExpenses;
        }

        return total;
    }

    public synchronized double getFleetNetEarnings() {
        return getFleetRevenue() - getFleetExpenses();
    }

    private boolean validPositive(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value > 0;
    }

    private boolean validNonNegative(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value >= 0;
    }
}

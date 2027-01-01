
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import vehicle.VehicleRoadConditionSystem;
import world.RoadEnvironmentSystem;

/**
 * KANIKI LOGISTICS
 * CAR WASH MANAGEMENT SYSTEM
 * Java 8 compatible.
 *
 * Fleet vehicles share the same road-condition data
 * used by VehicleRoadConditionSystem.
 *
 * Customer vehicles maintain separate environments.
 */
public final class CarWashManagementSystem {

    public static final class WashJob {
        private final long jobId;
        private final String vehicleReference;
        private final String registration;
        private final VehicleServiceEconomy.WashType washType;
        private final boolean companyVehicle;
        private final double amount;
        private final long timestamp;

        private WashJob(long jobId, String vehicleReference,
                String registration,
                VehicleServiceEconomy.WashType washType,
                boolean companyVehicle, double amount) {

            this.jobId = jobId;
            this.vehicleReference = vehicleReference;
            this.registration = registration;
            this.washType = washType;
            this.companyVehicle = companyVehicle;
            this.amount = amount;
            this.timestamp = System.currentTimeMillis();
        }

        public long getJobId() { return jobId; }
        public String getVehicleReference() {
            return vehicleReference;
        }
        public String getRegistration() { return registration; }
        public VehicleServiceEconomy.WashType getWashType() {
            return washType;
        }
        public boolean isCompanyVehicle() {
            return companyVehicle;
        }
        public double getAmount() { return amount; }
        public long getTimestamp() { return timestamp; }
    }

    private final FleetManagementSystem fleet;
    private final VehicleServiceEconomy economy;
    private final VehicleRoadConditionSystem roadConditions;

    private final Map<String, RoadEnvironmentSystem>
            customerEnvironments =
            new HashMap<String, RoadEnvironmentSystem>();

    private final Map<VehicleServiceEconomy.WashType, Double>
            customerPrices =
            new EnumMap<VehicleServiceEconomy.WashType, Double>(
                    VehicleServiceEconomy.WashType.class);

    private final List<WashJob> jobs =
            new ArrayList<WashJob>();

    private long nextJobId = 1;
    private boolean operational = true;
    private String businessName = "KANIKI LOGISTICS CAR WASH";

    /**
     * Backward-compatible constructor.
     */
    public CarWashManagementSystem(
            FleetManagementSystem fleet,
            VehicleServiceEconomy economy) {

        this(
            fleet,
            economy,
            new VehicleRoadConditionSystem(fleet)
        );
    }

    /**
     * Shared road-condition constructor.
     */
    public CarWashManagementSystem(
            FleetManagementSystem fleet,
            VehicleServiceEconomy economy,
            VehicleRoadConditionSystem roadConditions) {

        if (fleet == null || economy == null
                || roadConditions == null) {
            throw new IllegalArgumentException(
                    "Fleet, economy and road conditions are required");
        }

        this.fleet = fleet;
        this.economy = economy;
        this.roadConditions = roadConditions;

        customerPrices.put(
                VehicleServiceEconomy.WashType.EXTERIOR, 15000.0);
        customerPrices.put(
                VehicleServiceEconomy.WashType.INTERIOR, 20000.0);
        customerPrices.put(
                VehicleServiceEconomy.WashType.FULL_WASH, 30000.0);
        customerPrices.put(
                VehicleServiceEconomy.WashType.PREMIUM_WASH, 50000.0);
    }

    // BUSINESS SETTINGS

    public synchronized void setBusinessName(String name) {
        if (name != null && name.trim().length() > 0) {
            businessName = name.trim();
        }
    }

    public synchronized String getBusinessName() {
        return businessName;
    }

    public synchronized void setOperational(boolean active) {
        operational = active;
    }

    public synchronized boolean isOperational() {
        return operational;
    }

    // CUSTOMER PRICES

    public synchronized void setCustomerWashPrice(
            VehicleServiceEconomy.WashType type,
            double price) {

        if (type == null || !validPrice(price)) return;
        customerPrices.put(type, price);
    }

    public synchronized double getCustomerWashPrice(
            VehicleServiceEconomy.WashType type) {

        if (type == null) return 0;

        Double price = customerPrices.get(type);
        return price == null ? 0 : price;
    }

    // SHARED COMPANY VEHICLE ENVIRONMENTS

    public synchronized RoadEnvironmentSystem
            getFleetVehicleEnvironment(int vehicleId) {

        FleetManagementSystem.FleetVehicle vehicle =
                fleet.findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.SOLD) {
            return null;
        }

        return roadConditions.getEnvironment(vehicleId);
    }

    // CUSTOMER VEHICLE ENVIRONMENTS

    public synchronized RoadEnvironmentSystem
            getCustomerVehicleEnvironment(String registration) {

        String safeRegistration =
                normalizeRegistration(registration);

        if (safeRegistration == null) return null;

        String key = customerKey(safeRegistration);
        RoadEnvironmentSystem environment =
                customerEnvironments.get(key);

        if (environment == null) {
            environment = new RoadEnvironmentSystem();
            customerEnvironments.put(key, environment);
        }

        return environment;
    }

    // COMPANY VEHICLE WASHING

    public synchronized WashJob washFleetVehicle(
            int vehicleId,
            VehicleServiceEconomy.WashType type) {

        if (!operational || type == null) return null;

        FleetManagementSystem.FleetVehicle vehicle =
                fleet.findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.SOLD
                || vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.ON_TRIP
                || vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.IN_GARAGE) {
            return null;
        }

        RoadEnvironmentSystem environment =
                roadConditions.getEnvironment(vehicleId);

        if (environment == null) return null;

        if (!economy.washVehicle(type)) return null;

        cleanExteriorIfRequired(environment, type);

        WashJob job = new WashJob(
                nextJobId++,
                fleetKey(vehicleId),
                vehicle.getRegistration(),
                type,
                true,
                0
        );

        jobs.add(job);
        return job;
    }

    // CUSTOMER VEHICLE WASHING

    public synchronized WashJob washCustomerVehicle(
            String registration,
            VehicleServiceEconomy.WashType type) {

        if (!operational || type == null) return null;

        String safeRegistration =
                normalizeRegistration(registration);

        if (safeRegistration == null) return null;

        String key = customerKey(safeRegistration);

        RoadEnvironmentSystem environment =
                getCustomerVehicleEnvironment(safeRegistration);

        if (environment == null) return null;

        double price = getCustomerWashPrice(type);

        if (!validPrice(price) || price <= 0) return null;

        boolean paymentReceived = economy.receiveWashPayment(
                "Customer car wash: " + safeRegistration
                + " - " + type.name(),
                price
        );

        if (!paymentReceived) return null;

        cleanExteriorIfRequired(environment, type);

        WashJob job = new WashJob(
                nextJobId++,
                key,
                safeRegistration,
                type,
                false,
                price
        );

        jobs.add(job);
        return job;
    }

    // CLEANING LOGIC

    private void cleanExteriorIfRequired(
            RoadEnvironmentSystem environment,
            VehicleServiceEconomy.WashType type) {

        if (type == VehicleServiceEconomy.WashType.EXTERIOR
                || type == VehicleServiceEconomy.WashType.FULL_WASH
                || type == VehicleServiceEconomy.WashType.PREMIUM_WASH) {

            environment.washVehicle();
        }

        // INTERIOR wash does not remove exterior dirt.
    }

    // JOB HISTORY

    public synchronized List<WashJob> getJobs() {
        return Collections.unmodifiableList(
                new ArrayList<WashJob>(jobs));
    }

    public synchronized WashJob findJob(long jobId) {
        for (WashJob job : jobs) {
            if (job.getJobId() == jobId) return job;
        }

        return null;
    }

    public synchronized int getTotalJobs() {
        return jobs.size();
    }

    public synchronized int getCompanyVehicleWashCount() {
        int count = 0;

        for (WashJob job : jobs) {
            if (job.isCompanyVehicle()) count++;
        }

        return count;
    }

    public synchronized int getCustomerWashCount() {
        int count = 0;

        for (WashJob job : jobs) {
            if (!job.isCompanyVehicle()) count++;
        }

        return count;
    }

    public synchronized double getCustomerWashRevenue() {
        double total = 0;

        for (WashJob job : jobs) {
            if (!job.isCompanyVehicle()) {
                total += job.getAmount();
            }
        }

        return total;
    }

    // HELPERS

    private String fleetKey(int vehicleId) {
        return "FLEET:" + vehicleId;
    }

    private String customerKey(String registration) {
        return "CUSTOMER:" + registration;
    }

    private String normalizeRegistration(String registration) {
        if (registration == null) return null;

        String value = registration.trim().toUpperCase();

        return value.length() == 0 ? null : value;
    }

    private boolean validPrice(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value >= 0;
    }
}

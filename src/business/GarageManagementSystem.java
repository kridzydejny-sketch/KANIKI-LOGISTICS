
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GarageManagementSystem {

    public enum JobStatus {
        IN_PROGRESS, COMPLETED, CANCELLED
    }

    public static final class GarageJob {
        private final int vehicleId;
        private final String registration;
        private final long openedAt;
        private final List<VehicleServiceEconomy.RepairType> repairs =
                new ArrayList<VehicleServiceEconomy.RepairType>();

        private JobStatus status;
        private double conditionAfterRepairs;
        private long completedAt;

        private GarageJob(FleetManagementSystem.FleetVehicle vehicle) {
            vehicleId = vehicle.getId();
            registration = vehicle.getRegistration();
            openedAt = System.currentTimeMillis();
            status = JobStatus.IN_PROGRESS;
            conditionAfterRepairs = vehicle.getConditionPercent();
        }

        public int getVehicleId() { return vehicleId; }
        public String getRegistration() { return registration; }
        public long getOpenedAt() { return openedAt; }
        public JobStatus getStatus() { return status; }
        public double getConditionAfterRepairs() {
            return conditionAfterRepairs;
        }
        public long getCompletedAt() { return completedAt; }

        public List<VehicleServiceEconomy.RepairType> getRepairs() {
            return Collections.unmodifiableList(
                new ArrayList<VehicleServiceEconomy.RepairType>(repairs));
        }
    }

    private final FleetManagementSystem fleet;
    private final VehicleServiceEconomy economy;
    private final List<GarageJob> jobs = new ArrayList<GarageJob>();

    public GarageManagementSystem(FleetManagementSystem fleet,
                                  VehicleServiceEconomy economy) {
        if (fleet == null || economy == null) {
            throw new IllegalArgumentException(
                "Fleet and economy systems are required");
        }
        this.fleet = fleet;
        this.economy = economy;
    }

    public synchronized GarageJob openJob(int vehicleId) {
        if (getActiveJob(vehicleId) != null) return null;

        FleetManagementSystem.FleetVehicle vehicle =
            fleet.findVehicle(vehicleId);

        if (vehicle == null ||
            vehicle.getStatus() != FleetManagementSystem.VehicleStatus.AVAILABLE) {
            return null;
        }

        if (!fleet.sendToGarage(vehicleId)) return null;

        GarageJob job = new GarageJob(vehicle);
        jobs.add(job);
        return job;
    }

    public synchronized boolean performRepair(
            int vehicleId,
            VehicleServiceEconomy.RepairType repairType) {

        GarageJob job = getActiveJob(vehicleId);
        FleetManagementSystem.FleetVehicle vehicle =
            fleet.findVehicle(vehicleId);

        if (job == null || vehicle == null || repairType == null ||
            vehicle.getStatus() != FleetManagementSystem.VehicleStatus.IN_GARAGE) {
            return false;
        }

        if (!economy.repairVehicle(repairType)) return false;

        double updatedCondition = Math.min(
            100.0,
            vehicle.getConditionPercent() + conditionImprovement(repairType));

        if (!fleet.updateCondition(vehicleId, updatedCondition)) {
            return false;
        }

        job.conditionAfterRepairs = updatedCondition;
        job.repairs.add(repairType);
        return true;
    }

    public synchronized boolean completeJob(int vehicleId) {
        GarageJob job = getActiveJob(vehicleId);
        if (job == null) return false;

        if (!fleet.releaseFromGarage(
                vehicleId, job.conditionAfterRepairs)) {
            return false;
        }

        job.status = JobStatus.COMPLETED;
        job.completedAt = System.currentTimeMillis();
        return true;
    }

    public synchronized boolean cancelJob(int vehicleId) {
        GarageJob job = getActiveJob(vehicleId);
        if (job == null) return false;

        if (!fleet.releaseFromGarage(
                vehicleId, job.conditionAfterRepairs)) {
            return false;
        }

        job.status = JobStatus.CANCELLED;
        job.completedAt = System.currentTimeMillis();
        return true;
    }

    public synchronized GarageJob getActiveJob(int vehicleId) {
        for (GarageJob job : jobs) {
            if (job.vehicleId == vehicleId &&
                job.status == JobStatus.IN_PROGRESS) {
                return job;
            }
        }
        return null;
    }

    public synchronized List<GarageJob> getJobs() {
        return Collections.unmodifiableList(
            new ArrayList<GarageJob>(jobs));
    }

    public synchronized List<GarageJob> getActiveJobs() {
        List<GarageJob> active = new ArrayList<GarageJob>();

        for (GarageJob job : jobs) {
            if (job.status == JobStatus.IN_PROGRESS) {
                active.add(job);
            }
        }

        return Collections.unmodifiableList(active);
    }

    private double conditionImprovement(
            VehicleServiceEconomy.RepairType type) {
        switch (type) {
            case ENGINE_SERVICE: return 12.0;
            case OIL_CHANGE: return 5.0;
            case BRAKE_REPAIR: return 10.0;
            case TYRE_REPAIR: return 8.0;
            case SUSPENSION_REPAIR: return 12.0;
            case ELECTRICAL_REPAIR: return 8.0;
            case GENERAL_REPAIR: return 6.0;
            default: return 0.0;
        }
    }
}

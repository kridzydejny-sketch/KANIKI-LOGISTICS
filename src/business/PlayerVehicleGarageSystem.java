
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import vehicle.YutongD14State;
import vehicle.YutongD14VehicleSystem;

/**
 * KANIKI LOGISTICS
 * PLAYER YUTONG D14 GARAGE MANAGEMENT
 * Java 8 compatible.
 */
public final class PlayerVehicleGarageSystem {

    public enum JobStatus {
        IN_PROGRESS, COMPLETED, CANCELLED
    }

    public static final class GarageJob {
        private final long jobId;
        private final String vehicleReference;
        private final long openedAt;
        private final List<VehicleServiceEconomy.RepairType> repairs;
        private JobStatus status;
        private long completedAt;

        private GarageJob(long id) {
            jobId = id;
            vehicleReference = "PLAYER:YUTONG-D14";
            openedAt = System.currentTimeMillis();
            repairs = new ArrayList<VehicleServiceEconomy.RepairType>();
            status = JobStatus.IN_PROGRESS;
        }

        public long getJobId() { return jobId; }
        public String getVehicleReference() { return vehicleReference; }
        public long getOpenedAt() { return openedAt; }
        public long getCompletedAt() { return completedAt; }
        public JobStatus getStatus() { return status; }

        public List<VehicleServiceEconomy.RepairType> getRepairs() {
            return Collections.unmodifiableList(repairs);
        }
    }

    private final YutongD14VehicleSystem vehicleSystem;
    private final VehicleServiceEconomy economy;
    private final List<GarageJob> jobHistory =
            new ArrayList<GarageJob>();

    private GarageJob activeJob;
    private long nextJobId = 1;

    public PlayerVehicleGarageSystem(
            YutongD14VehicleSystem vehicleSystem,
            VehicleServiceEconomy economy) {

        if (vehicleSystem == null || economy == null) {
            throw new IllegalArgumentException(
                    "Vehicle system and economy are required");
        }

        this.vehicleSystem = vehicleSystem;
        this.economy = economy;
    }

    public synchronized boolean openJob() {
        if (!isSafeForGarage()) return false;

        if (activeJob != null
                && activeJob.status == JobStatus.IN_PROGRESS) {
            return false;
        }

        activeJob = new GarageJob(nextJobId++);
        jobHistory.add(activeJob);
        return true;
    }

    public synchronized boolean performRepair(
            VehicleServiceEconomy.RepairType type) {

        if (type == null || activeJob == null) return false;
        if (activeJob.status != JobStatus.IN_PROGRESS) return false;
        if (!isSafeForGarage()) return false;

        if (activeJob.repairs.contains(type)) return false;

        // Charge the real company garage expense.
        if (!economy.repairVehicle(type)) return false;

        YutongD14State state = vehicleSystem.getState();

        switch (type) {
            case ENGINE_SERVICE:
                state.repairEngine(12.0f);
                break;

            case OIL_CHANGE:
                state.repairEngine(2.0f);
                break;

            case BRAKE_REPAIR:
                state.repairBrakes(10.0f);
                break;

            case TYRE_REPAIR:
                state.repairTyres(8.0f);
                break;

            case SUSPENSION_REPAIR:
                state.repairSuspension(12.0f);
                break;

            case ELECTRICAL_REPAIR:
                // Electrical health will be added
                // when the electrical state model is implemented.
                break;

            case GENERAL_REPAIR:
                state.repairEngine(3.0f);
                state.repairBrakes(3.0f);
                state.repairTyres(3.0f);
                state.repairSuspension(3.0f);
                break;

            default:
                return false;
        }

        activeJob.repairs.add(type);
        return true;
    }

    public synchronized boolean completeJob() {
        if (activeJob == null) return false;
        if (activeJob.status != JobStatus.IN_PROGRESS) return false;
        if (!isSafeForGarage()) return false;

        activeJob.status = JobStatus.COMPLETED;
        activeJob.completedAt = System.currentTimeMillis();
        activeJob = null;
        return true;
    }

    public synchronized boolean cancelJob() {
        if (activeJob == null) return false;
        if (activeJob.status != JobStatus.IN_PROGRESS) return false;

        activeJob.status = JobStatus.CANCELLED;
        activeJob.completedAt = System.currentTimeMillis();
        activeJob = null;
        return true;
    }

    public synchronized boolean isSafeForGarage() {
        YutongD14State state = vehicleSystem.getState();

        return !state.isEngineRunning()
                && Math.abs(state.getSpeedKmh()) < 0.1f;
    }

    public synchronized boolean isBusInGarage() {
        return activeJob != null
                && activeJob.status == JobStatus.IN_PROGRESS;
    }

    public synchronized GarageJob getActiveJob() {
        return activeJob;
    }

    public synchronized List<GarageJob> getJobHistory() {
        return Collections.unmodifiableList(
                new ArrayList<GarageJob>(jobHistory));
    }

    public synchronized int getTotalJobs() {
        return jobHistory.size();
    }

    public synchronized double getCompanyCash() {
        return economy.getCompanyCash();
    }

    public synchronized float getEngineHealth() {
        return vehicleSystem.getState().getEngineHealth();
    }

    public synchronized float getBrakeHealth() {
        return vehicleSystem.getState().getBrakeHealth();
    }

    public synchronized float getTyreHealth() {
        return vehicleSystem.getState().getTyreHealth();
    }

    public synchronized float getSuspensionHealth() {
        return vehicleSystem.getState().getSuspensionHealth();
    }
}

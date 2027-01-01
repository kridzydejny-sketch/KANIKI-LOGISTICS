
package vehicle;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import business.FleetManagementSystem;
import world.RoadEnvironmentSystem;

/**
 * KANIKI LOGISTICS
 * VEHICLE ROAD CONDITION SYSTEM
 * Java 8 compatible.
 *
 * Tracks road, weather, dust, dirt and mud
 * separately for each company vehicle.
 */
public final class VehicleRoadConditionSystem {

    private final FleetManagementSystem fleet;

    private final Map<Integer, RoadEnvironmentSystem> environments =
            new HashMap<Integer, RoadEnvironmentSystem>();

    public VehicleRoadConditionSystem(
            FleetManagementSystem fleet) {

        if (fleet == null) {
            throw new IllegalArgumentException(
                    "Fleet management system is required");
        }

        this.fleet = fleet;
    }

    // GET OR CREATE VEHICLE ENVIRONMENT

    public synchronized RoadEnvironmentSystem getEnvironment(
            int vehicleId) {

        FleetManagementSystem.FleetVehicle vehicle =
                fleet.findVehicle(vehicleId);

        if (vehicle == null
                || vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.SOLD) {
            return null;
        }

        RoadEnvironmentSystem environment =
                environments.get(vehicleId);

        if (environment == null) {
            environment = new RoadEnvironmentSystem();
            environments.put(vehicleId, environment);
        }

        return environment;
    }

    // ROAD AND WEATHER SETTINGS

    public synchronized boolean setRoadSurface(
            int vehicleId,
            RoadEnvironmentSystem.Surface surface) {

        if (surface == null) return false;

        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        if (environment == null) return false;

        environment.setSurface(surface);
        return true;
    }

    public synchronized boolean setWeather(
            int vehicleId,
            RoadEnvironmentSystem.Weather weather) {

        if (weather == null) return false;

        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        if (environment == null) return false;

        environment.setWeather(weather);
        return true;
    }

    // VEHICLE MOVEMENT UPDATE

    public synchronized boolean updateVehicle(
            int vehicleId,
            float speedKmh,
            float deltaSeconds) {

        if (Float.isNaN(speedKmh)
                || Float.isInfinite(speedKmh)
                || Float.isNaN(deltaSeconds)
                || Float.isInfinite(deltaSeconds)
                || deltaSeconds <= 0f) {
            return false;
        }

        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        if (environment == null) return false;

        environment.update(
                Math.max(0f, speedKmh),
                Math.min(deltaSeconds, 0.25f)
        );

        return true;
    }

    // VEHICLE CONDITION READINGS

    public synchronized float getDirtiness(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 0f : environment.getTotalDirtiness();
    }

    public synchronized float getDustLevel(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 0f : environment.getDustLevel();
    }

    public synchronized float getMudLevel(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 0f : environment.getMudLevel();
    }

    public synchronized float getDirtLevel(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 0f : environment.getDirtLevel();
    }

    public synchronized float getTyreGrip(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 1f : environment.getTyreGrip();
    }

    public synchronized double getDistanceTravelledKm(
            int vehicleId) {

        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        return environment == null
                ? 0.0 : environment.getDistanceTravelledKm();
    }

    // VEHICLE CLEANING

    public synchronized boolean cleanVehicle(int vehicleId) {
        RoadEnvironmentSystem environment =
                getEnvironment(vehicleId);

        if (environment == null) return false;

        environment.washVehicle();
        return true;
    }

    // REPORTS

    public synchronized int getTrackedVehicleCount() {
        return environments.size();
    }

    public synchronized Map<Integer, Float>
            getFleetDirtinessReport() {

        Map<Integer, Float> report =
                new HashMap<Integer, Float>();

        for (FleetManagementSystem.FleetVehicle vehicle
                : fleet.getVehicles()) {

            if (vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.SOLD) {
                continue;
            }

            RoadEnvironmentSystem environment =
                    getEnvironment(vehicle.getId());

            if (environment != null) {
                report.put(
                        vehicle.getId(),
                        environment.getTotalDirtiness()
                );
            }
        }

        return Collections.unmodifiableMap(report);
    }

    public synchronized void removeSoldVehicleData() {
        for (FleetManagementSystem.FleetVehicle vehicle
                : fleet.getVehicles()) {

            if (vehicle.getStatus()
                    == FleetManagementSystem.VehicleStatus.SOLD) {
                environments.remove(vehicle.getId());
            }
        }
    }
}


package world;

/**
 * KANIKI LOGISTICS
 * Route journey and distance progression.
 * Java 8 compatible.
 */
public final class RouteTripSystem {

    public enum TripStatus {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED
    }

    private TanzaniaWorld.Route activeRoute;

    private TripStatus status = TripStatus.NOT_STARTED;

    private double distanceTravelledKm;
    private double remainingDistanceKm;

    public synchronized boolean startTrip(
            TanzaniaWorld.Route route) {

        if (route == null) {
            return false;
        }

        if (status == TripStatus.IN_PROGRESS) {
            return false;
        }

        activeRoute = route;
        distanceTravelledKm = 0.0;
        remainingDistanceKm = route.getDistanceKm();
        status = TripStatus.IN_PROGRESS;

        return true;
    }

    public synchronized void update(
            float deltaSeconds,
            float speedKmh) {

        if (status != TripStatus.IN_PROGRESS) {
            return;
        }

        if (deltaSeconds <= 0f || speedKmh <= 0f) {
            return;
        }

        double hours = deltaSeconds / 3600.0;
        double distance = speedKmh * hours;

        distanceTravelledKm += distance;

        if (distanceTravelledKm >= activeRoute.getDistanceKm()) {
            distanceTravelledKm = activeRoute.getDistanceKm();
            remainingDistanceKm = 0.0;
            status = TripStatus.COMPLETED;
            return;
        }

        remainingDistanceKm =
                activeRoute.getDistanceKm() - distanceTravelledKm;
    }

    public synchronized void cancelTrip() {

        activeRoute = null;
        distanceTravelledKm = 0.0;
        remainingDistanceKm = 0.0;
        status = TripStatus.NOT_STARTED;
    }

    public synchronized boolean isTripActive() {
        return status == TripStatus.IN_PROGRESS;
    }

    public synchronized boolean isTripCompleted() {
        return status == TripStatus.COMPLETED;
    }

    public synchronized TripStatus getStatus() {
        return status;
    }

    public synchronized TanzaniaWorld.Route getActiveRoute() {
        return activeRoute;
    }

    public synchronized double getDistanceTravelledKm() {
        return distanceTravelledKm;
    }

    public synchronized double getRemainingDistanceKm() {
        return remainingDistanceKm;
    }

    public synchronized double getProgressPercent() {

        if (activeRoute == null ||
                activeRoute.getDistanceKm() <= 0.0) {
            return 0.0;
        }

        return Math.min(
                100.0,
                (distanceTravelledKm /
                activeRoute.getDistanceKm()) * 100.0);
    }
}

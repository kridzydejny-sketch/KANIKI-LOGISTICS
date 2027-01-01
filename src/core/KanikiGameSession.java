
package core;

import business.BusinessManagementSystem;
import vehicle.YutongD14VehicleSystem;

/**
 * KANIKI LOGISTICS
 * MAIN GAME SESSION MANAGER
 * Java 8 compatible.
 */
public final class KanikiGameSession {

    private final YutongD14VehicleSystem vehicleSystem;
    private final BusinessManagementSystem businessSystem;

    private boolean sessionStarted;
    private boolean paused;
    private boolean closed;

    private double elapsedSeconds;

    public KanikiGameSession() {
        vehicleSystem = new YutongD14VehicleSystem();

        // Starting company capital: 0 TZS.
        // Capital can be added through the business system.
        businessSystem = new BusinessManagementSystem(0.0);

        sessionStarted = false;
        paused = false;
        closed = false;
        elapsedSeconds = 0.0;
    }

    public synchronized boolean startSession() {
        if (closed || sessionStarted) {
            return false;
        }

        sessionStarted = true;
        paused = false;

        KanikiEventBus.publish(
            "GAME_SESSION_STARTED",
            null
        );

        return true;
    }

    public synchronized void update(float deltaSeconds) {
        if (!sessionStarted || paused || closed) {
            return;
        }

        if (deltaSeconds <= 0.0f) {
            return;
        }

        float dt = Math.min(deltaSeconds, 0.25f);

        vehicleSystem.update(dt);
        elapsedSeconds += dt;
    }

    public synchronized void pauseSession() {
        if (!sessionStarted || paused || closed) {
            return;
        }

        paused = true;

        KanikiEventBus.publish(
            "GAME_SESSION_PAUSED",
            null
        );
    }

    public synchronized void resumeSession() {
        if (!sessionStarted || !paused || closed) {
            return;
        }

        paused = false;

        KanikiEventBus.publish(
            "GAME_SESSION_RESUMED",
            null
        );
    }

    public synchronized void closeSession() {
        if (closed) {
            return;
        }

        closed = true;
        paused = true;

        vehicleSystem.stopEngine();

        KanikiEventBus.publish(
            "GAME_SESSION_CLOSED",
            null
        );
    }

    public synchronized boolean isStarted() {
        return sessionStarted;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    public synchronized double getElapsedSeconds() {
        return elapsedSeconds;
    }

    public YutongD14VehicleSystem getVehicleSystem() {
        return vehicleSystem;
    }

    public BusinessManagementSystem getBusinessSystem() {
        return businessSystem;
    }
}

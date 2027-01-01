
package world;

import vehicle.YutongD14VehicleSystem;
import vehicle.YutongD14State;

/**
 * KANIKI LOGISTICS
 * Traffic collision damage and recovery response.
 * Java 8 compatible.
 */
public final class TrafficCollisionResponse {

    private boolean collisionHandled;

    public synchronized void update(
            TrafficVehicleSystem.CollisionType collision,
            YutongD14VehicleSystem vehicle) {

        if (collision == null || vehicle == null) return;

        if (collision == TrafficVehicleSystem.CollisionType.NONE) {
            collisionHandled = false;
            return;
        }

        if (collision != TrafficVehicleSystem.CollisionType.COLLISION
                || collisionHandled) {
            return;
        }

        collisionHandled = true;

        YutongD14State state = vehicle.getState();

        float speed = Math.abs(state.getSpeedKmh());

        float severity = clamp(speed / 100f, 0.15f, 1f);

        // Reduce vehicle speed after impact.
        float remainingSpeed = speed * 0.35f;

        if (state.getSpeedKmh() < 0f) {
            remainingSpeed = -remainingSpeed;
        }

        state.setSpeedKmh(remainingSpeed);

        // Apply component damage.
        state.damageEngine(0.5f + severity * 5f);
        state.damageBrakes(1f + severity * 7f);
        state.damageTyres(1.5f + severity * 10f);
        state.damageSuspension(2f + severity * 12f);
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public synchronized void reset() {
        collisionHandled = false;
    }
}

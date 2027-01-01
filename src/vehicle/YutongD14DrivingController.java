
package vehicle;

/**
 * Driving input and movement controller for the Yutong D14.
 * Positive speed means forward; negative speed means reverse.
 */
public final class YutongD14DrivingController {

    private final YutongD14State state;

    private float accelerator;
    private float brake;
    private float steering;
    private float steeringAngle;
    private boolean handbrake;

    private static final float MAX_STEERING_ANGLE = 35.0f;
    private static final float ENGINE_ACCELERATION = 3.0f;
    private static final float SERVICE_BRAKE_DECELERATION = 7.0f;
    private static final float HANDBRAKE_DECELERATION = 10.0f;
    private static final float ROLLING_RESISTANCE = 0.12f;

    public YutongD14DrivingController(YutongD14State state) {
        if (state == null) {
            throw new IllegalArgumentException("Vehicle state cannot be null");
        }
        this.state = state;
    }

    public synchronized void setAccelerator(float value) {
        accelerator = clamp(value, 0.0f, 1.0f);
    }

    public synchronized void setBrake(float value) {
        brake = clamp(value, 0.0f, 1.0f);
    }

    public synchronized void setSteering(float value) {
        steering = clamp(value, -1.0f, 1.0f);
    }

    public synchronized void setHandbrake(boolean active) {
        handbrake = active;
    }

    public synchronized void selectGear(int selectedGear) {
        if (selectedGear < -1 || selectedGear > 6) return;

        // Direction changes must happen only after the bus stops.
        if (Math.abs(state.getSpeedKmh()) > 1.0f) return;

        state.setGear(selectedGear);
    }

    public synchronized boolean startEngine() {
        if (state.getFuelLitres() <= 0.0f ||
            state.getEngineHealth() <= 0.0f) {
            return false;
        }

        state.setEngineRunning(true);
        return state.isEngineRunning();
    }

    public synchronized void stopEngine() {
        accelerator = 0.0f;
        state.setEngineRunning(false);
    }

    public synchronized void update(float deltaSeconds) {
        if (deltaSeconds <= 0.0f || !state.canDrive()) {
            steeringAngle = 0.0f;
            return;
        }

        // Avoid unstable physics after a long pause or dropped frame.
        float remaining = Math.min(deltaSeconds, 1.0f);

        while (remaining > 0.0001f) {
            float step = Math.min(remaining, 0.02f);
            updateStep(step);
            remaining -= step;
        }

        state.updateSimulation(Math.min(deltaSeconds, 1.0f));
    }

    private void updateStep(float dt) {
        float speed = state.getSpeedKmh();
        int gear = state.getGear();

        steeringAngle = steering * MAX_STEERING_ANGLE;

        // Steering becomes less sensitive at high speeds.
        float steeringFactor = 1.0f - Math.min(
            0.65f, Math.abs(speed) / 180.0f
        );
        steeringAngle *= steeringFactor;

        float brakeHealth = state.getBrakeHealth() / 100.0f;
        float brakeEffectiveness = 0.25f + 0.75f * brakeHealth;

        if (handbrake) {
            speed = moveTowardZero(
                speed,
                HANDBRAKE_DECELERATION * dt
            );
            state.setSpeedKmh(speed);
            return;
        }

        if (brake > 0.0f) {
            speed = moveTowardZero(
                speed,
                SERVICE_BRAKE_DECELERATION
                    * brakeEffectiveness * brake * dt
            );
        } else {
            // Forward gears accelerate forward.
            if (gear >= 1 && accelerator > 0.0f && speed >= -0.1f) {
                float gearFactor = 1.0f - (gear - 1) * 0.07f;
                float enginePower = ENGINE_ACCELERATION
                    * Math.max(0.45f, gearFactor);

                speed += enginePower * accelerator * dt;
            }
            // Reverse gear accelerates backwards.
            else if (gear == -1 && accelerator > 0.0f && speed <= 0.1f) {
                speed -= ENGINE_ACCELERATION
                    * 0.55f * accelerator * dt;
            }

            // Neutral and coasting allow gradual speed loss.
            if (accelerator <= 0.0f || gear == 0) {
                speed = moveTowardZero(
                    speed,
                    ROLLING_RESISTANCE * dt
                );
            }
        }

        state.setSpeedKmh(speed);
    }

    private static float moveTowardZero(float value, float amount) {
        if (value > 0.0f) return Math.max(0.0f, value - amount);
        if (value < 0.0f) return Math.min(0.0f, value + amount);
        return 0.0f;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public synchronized float getSteeringAngle() {
        return steeringAngle;
    }

    public synchronized float getAccelerator() {
        return accelerator;
    }

    public synchronized float getBrake() {
        return brake;
    }

    public synchronized float getSteering() {
        return steering;
    }

    public synchronized boolean isHandbrakeActive() {
        return handbrake;
    }
}

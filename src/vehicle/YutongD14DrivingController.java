
package vehicle;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 DRIVING CONTROLLER
 *
 * Processes player driving inputs.
 * Java 8 compatible.
 *
 * Input values must be between 0.0 and 1.0,
 * except steering which ranges from -1.0 to 1.0.
 */
public final class YutongD14DrivingController {

    private final YutongD14State state;

    private float accelerator;
    private float brake;
    private float steering;
    private boolean handbrake;

    private float steeringAngleDegrees;

    private static final float ENGINE_ACCELERATION = 5.5f;
    private static final float SERVICE_BRAKE_DECELERATION = 7.0f;
    private static final float ENGINE_BRAKE_DECELERATION = 1.2f;
    private static final float HANDBRAKE_DECELERATION = 4.5f;
    private static final float MAX_STEERING_ANGLE = 28.0f;

    public YutongD14DrivingController(YutongD14State vehicleState) {
        if (vehicleState == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        state = vehicleState;
    }

    public synchronized void setAccelerator(float value) {
        accelerator = clamp01(value);
    }

    public synchronized void setBrake(float value) {
        brake = clamp01(value);
    }

    public synchronized void setSteering(float value) {
        steering = Math.max(-1.0f, Math.min(1.0f, value));
    }

    public synchronized void setHandbrake(boolean engaged) {
        handbrake = engaged;
    }

    public synchronized float getSteeringAngleDegrees() {
        return steeringAngleDegrees;
    }

    public synchronized void selectGear(int gear) {
        state.setGear(gear);
    }

    public synchronized boolean startEngine() {
        if (state.getFuelLitres() <= 0.0f
                || state.getEngineHealth() <= 0.0f) {
            return false;
        }

        state.setEngineRunning(true);
        return state.isEngineRunning();
    }

    public synchronized void stopEngine() {
        accelerator = 0.0f;
        state.setEngineRunning(false);
    }

    /**
     * Call once per game frame.
     * deltaSeconds is elapsed real time.
     */
    public synchronized void update(float deltaSeconds) {

        if (deltaSeconds <= 0.0f || deltaSeconds > 0.25f) {
            return;
        }

        if (!state.canDrive()) {
            steeringAngleDegrees = 0.0f;
            return;
        }

        float speed = state.getSpeedKmh();
        int gear = state.getGear();

        steeringAngleDegrees =
                steering * MAX_STEERING_ANGLE;

        if (gear == 0) {
            accelerator = 0.0f;
        }

        if (gear == -1 && speed > 0.0f) {
            speed = Math.max(
                    0.0f,
                    speed - SERVICE_BRAKE_DECELERATION * deltaSeconds
            );
        } else if (gear >= 1 && speed < 0.0f) {
            speed = Math.min(
                    0.0f,
                    speed + SERVICE_BRAKE_DECELERATION * deltaSeconds
            );
        } else if (gear >= 1 && accelerator > 0.0f) {

            float gearFactor = 1.0f / (1.0f + gear * 0.08f);

            speed += ENGINE_ACCELERATION
                    * accelerator
                    * gearFactor
                    * deltaSeconds;

        } else if (gear == -1 && accelerator > 0.0f) {

            speed -= ENGINE_ACCELERATION
                    * 0.55f
                    * accelerator
                    * deltaSeconds;
        }

        if (brake > 0.0f) {
            float deceleration =
                    SERVICE_BRAKE_DECELERATION * brake;

            if (speed > 0.0f) {
                speed = Math.max(
                        0.0f,
                        speed - deceleration * deltaSeconds
                );
            } else if (speed < 0.0f) {
                speed = Math.min(
                        0.0f,
                        speed + deceleration * deltaSeconds
                );
            }
        }

        if (handbrake) {
            float deceleration =
                    HANDBRAKE_DECELERATION * deltaSeconds;

            if (speed > 0.0f) {
                speed = Math.max(0.0f, speed - deceleration);
            } else if (speed < 0.0f) {
                speed = Math.min(0.0f, speed + deceleration);
            }
        }

        if (accelerator <= 0.0f && brake <= 0.0f
                && !handbrake) {

            if (speed > 0.0f) {
                speed = Math.max(
                        0.0f,
                        speed - ENGINE_BRAKE_DECELERATION
                                * deltaSeconds
                );
            } else if (speed < 0.0f) {
                speed = Math.min(
                        0.0f,
                        speed + ENGINE_BRAKE_DECELERATION
                                * deltaSeconds
                );
            }
        }

        speed = Math.max(
                -YutongD14Config.REVERSE_MAX_SPEED_KMH,
                Math.min(YutongD14Config.MAX_SPEED_KMH, speed)
        );

        if (state.getBrakeHealth() < 20.0f) {
            speed = Math.max(
                    0.0f,
                    speed - 1.5f * deltaSeconds
            );
        }

        state.setSpeedKmh(Math.abs(speed));

        float rpm = YutongD14Config.IDLE_RPM
                + accelerator * 1500.0f;

        if (speed > 0.0f) {
            rpm += speed * 5.0f;
        }

        state.setEngineRpm(Math.min(
                YutongD14Config.MAX_ENGINE_RPM,
                rpm
        ));

        state.updateSimulation(deltaSeconds);
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}

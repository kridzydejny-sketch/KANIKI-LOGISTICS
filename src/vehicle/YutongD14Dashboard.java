
package vehicle;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 DIGITAL DASHBOARD
 *
 * Read-only dashboard data for the vehicle HUD.
 * Compatible with Java 8.
 */
public final class YutongD14Dashboard {

    public static final int WARNING_NONE = 0;
    public static final int WARNING_LOW_FUEL = 1;
    public static final int WARNING_ENGINE = 2;
    public static final int WARNING_BRAKES = 3;
    public static final int WARNING_TYRES = 4;
    public static final int WARNING_SUSPENSION = 5;
    public static final int WARNING_OVERHEAT = 6;

    private static final float LOW_FUEL_LIMIT = 45.0f;
    private static final float ENGINE_WARNING_LIMIT = 35.0f;
    private static final float BRAKE_WARNING_LIMIT = 35.0f;
    private static final float TYRE_WARNING_LIMIT = 30.0f;
    private static final float SUSPENSION_WARNING_LIMIT = 30.0f;
    private static final float OVERHEAT_LIMIT = 105.0f;

    private YutongD14Dashboard() {
    }

    public static Snapshot capture(
            YutongD14State state,
            float engineTemperatureC) {

        if (state == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        int warning = WARNING_NONE;

        if (state.getFuelLitres() <= LOW_FUEL_LIMIT) {
            warning = WARNING_LOW_FUEL;
        }

        if (state.getEngineHealth() < ENGINE_WARNING_LIMIT) {
            warning = WARNING_ENGINE;
        }

        if (state.getBrakeHealth() < BRAKE_WARNING_LIMIT) {
            warning = WARNING_BRAKES;
        }

        if (state.getTyreHealth() < TYRE_WARNING_LIMIT) {
            warning = WARNING_TYRES;
        }

        if (state.getSuspensionHealth()
                < SUSPENSION_WARNING_LIMIT) {
            warning = WARNING_SUSPENSION;
        }

        if (engineTemperatureC >= OVERHEAT_LIMIT) {
            warning = WARNING_OVERHEAT;
        }

        return new Snapshot(
                state.getSpeedKmh(),
                state.getEngineRpm(),
                state.getGear(),
                state.getFuelLitres(),
                state.getEngineHealth(),
                state.getBrakeHealth(),
                state.getTyreHealth(),
                state.getSuspensionHealth(),
                state.getOdometerKm(),
                state.getTripKm(),
                engineTemperatureC,
                state.isEngineRunning(),
                warning
        );
    }

    public static final class Snapshot {

        public final float speedKmh;
        public final float rpm;
        public final float fuelLitres;

        public final float engineHealth;
        public final float brakeHealth;
        public final float tyreHealth;
        public final float suspensionHealth;

        public final float odometerKm;
        public final float tripKm;
        public final float temperatureC;

        public final int gear;
        public final int warning;

        public final boolean engineRunning;

        private Snapshot(
                float speed,
                float rpm,
                int gear,
                float fuel,
                float engine,
                float brakes,
                float tyres,
                float suspension,
                float odometer,
                float trip,
                float temperature,
                boolean running,
                int warning) {

            this.speedKmh = speed;
            this.rpm = rpm;
            this.gear = gear;
            this.fuelLitres = fuel;

            this.engineHealth = engine;
            this.brakeHealth = brakes;
            this.tyreHealth = tyres;
            this.suspensionHealth = suspension;

            this.odometerKm = odometer;
            this.tripKm = trip;
            this.temperatureC = temperature;

            this.engineRunning = running;
            this.warning = warning;
        }

        public boolean isFuelLow() {
            return fuelLitres <= LOW_FUEL_LIMIT;
        }

        public boolean isEngineOverheating() {
            return temperatureC >= OVERHEAT_LIMIT;
        }

        public String getGearLabel() {

            if (gear == -1) {
                return "R";
            }

            if (gear == 0) {
                return "N";
            }

            return String.valueOf(gear);
        }

        public String getWarningLabel() {

            switch (warning) {

                case WARNING_LOW_FUEL:
                    return "LOW FUEL";

                case WARNING_ENGINE:
                    return "ENGINE FAULT";

                case WARNING_BRAKES:
                    return "BRAKE SYSTEM";

                case WARNING_TYRES:
                    return "TYRE WARNING";

                case WARNING_SUSPENSION:
                    return "SUSPENSION FAULT";

                case WARNING_OVERHEAT:
                    return "ENGINE OVERHEATING";

                default:
                    return "SYSTEM NORMAL";
            }
        }
    }
}

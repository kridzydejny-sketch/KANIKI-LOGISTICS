     

package vehicle;

/** Central runtime state for the Yutong D14. Java 8 compatible. */
public final class YutongD14State {
    private float speedKmh, engineRpm;
    private int gear;
    private float fuelLitres, engineHealth, brakeHealth, tyreHealth, suspensionHealth;
    private float odometerKm, tripKm;
    private boolean engineRunning;

    public YutongD14State() {
        speedKmh = 0.0f;
        engineRpm = YutongD14Config.IDLE_RPM;
        gear = 0;
        fuelLitres = YutongD14Config.INITIAL_FUEL_LITRES;
        engineHealth = brakeHealth = tyreHealth = suspensionHealth = 100.0f;
        odometerKm = tripKm = 0.0f;
        engineRunning = false;
    }

    public synchronized float getSpeedKmh() { return speedKmh; }
    public synchronized float getEngineRpm() { return engineRpm; }
    public synchronized int getGear() { return gear; }
    public synchronized float getFuelLitres() { return fuelLitres; }
    public synchronized float getEngineHealth() { return engineHealth; }
    public synchronized float getBrakeHealth() { return brakeHealth; }
    public synchronized float getTyreHealth() { return tyreHealth; }
    public synchronized float getSuspensionHealth() { return suspensionHealth; }
    public synchronized float getOdometerKm() { return odometerKm; }
    public synchronized float getTripKm() { return tripKm; }
    public synchronized boolean isEngineRunning() { return engineRunning; }

    public synchronized boolean canDrive() {
        return engineRunning && fuelLitres > 0.0f && engineHealth > 0.0f;
    }

    public synchronized void setEngineRunning(boolean running) {
        if (running && fuelLitres > 0.0f && engineHealth > 0.0f) {
            engineRunning = true;
            engineRpm = YutongD14Config.IDLE_RPM;
        } else {
            engineRunning = false;
            speedKmh = 0.0f;
            engineRpm = 0.0f;
        }
    }

    /** Positive speed = forward; negative speed = reverse. */
    public synchronized void setSpeedKmh(float speed) {
        if (!canDrive()) {
            speedKmh = 0.0f;
            return;
        }
        speedKmh = YutongD14Config.clamp(
            speed,
            -YutongD14Config.REVERSE_MAX_SPEED_KMH,
            YutongD14Config.MAX_SPEED_KMH
        );
    }

    public synchronized void setEngineRpm(float rpm) {
        if (!engineRunning) {
            engineRpm = 0.0f;
            return;
        }
        engineRpm = YutongD14Config.clamp(
            rpm, 0.0f, YutongD14Config.MAX_ENGINE_RPM
        );
    }

    public synchronized void setGear(int selectedGear) {
        if (selectedGear < -1 || selectedGear > 6) return;
        if (Math.abs(speedKmh) > 2.0f && selectedGear != gear) return;
        gear = selectedGear;
    }

    public synchronized void consumeFuel(float litres) {
        if (litres <= 0.0f) return;
        fuelLitres = Math.max(0.0f, fuelLitres - litres);
        if (fuelLitres <= 0.0f) {
            engineRunning = false;
            speedKmh = 0.0f;
            engineRpm = 0.0f;
        }
    }

    public synchronized float refuel(float litres) {
        if (litres <= 0.0f) return 0.0f;
        float accepted = Math.min(
            litres,
            Math.max(0.0f, YutongD14Config.FUEL_CAPACITY_LITRES - fuelLitres)
        );
        fuelLitres += accepted;
        return accepted;
    }

    public synchronized void damageEngine(float amount) {
        engineHealth = reduceHealth(engineHealth, amount);
        if (engineHealth <= 0.0f) {
            engineRunning = false;
            speedKmh = 0.0f;
            engineRpm = 0.0f;
        }
    }

    public synchronized void damageBrakes(float amount) {
        brakeHealth = reduceHealth(brakeHealth, amount);
    }

    public synchronized void damageTyres(float amount) {
        tyreHealth = reduceHealth(tyreHealth, amount);
    }

    public synchronized void damageSuspension(float amount) {
        suspensionHealth = reduceHealth(suspensionHealth, amount);
    }

    public synchronized void repairAll() {
        engineHealth = brakeHealth = tyreHealth = suspensionHealth = 100.0f;
    }

    public synchronized void repairEngine(float amount) {
        engineHealth = restoreHealth(engineHealth, amount);
    }

    public synchronized void repairBrakes(float amount) {
        brakeHealth = restoreHealth(brakeHealth, amount);
    }

    public synchronized void repairTyres(float amount) {
        tyreHealth = restoreHealth(tyreHealth, amount);
    }

    public synchronized void repairSuspension(float amount) {
        suspensionHealth = restoreHealth(suspensionHealth, amount);
    }

    /** Mileage and fuel use count both forward and reverse travel. */
    public synchronized void updateSimulation(float deltaSeconds) {
        if (!engineRunning || deltaSeconds <= 0.0f) return;

        float hours = deltaSeconds / 3600.0f;
        float absoluteSpeed = Math.abs(speedKmh);
        float distance = absoluteSpeed * hours;

        odometerKm += distance;
        tripKm += distance;

        float fuelUsed = absoluteSpeed > 1.0f
            ? YutongD14Config.FUEL_LITRES_PER_100KM_BASE
                * (absoluteSpeed / 100.0f) * hours
            : YutongD14Config.FUEL_LITRES_PER_HOUR_IDLE * hours;

        consumeFuel(fuelUsed);
    }

    public synchronized void resetTrip() {
        tripKm = 0.0f;
    }

    private static float reduceHealth(float current, float amount) {
        return amount <= 0.0f ? current : Math.max(0.0f, current - amount);
    }

    private static float restoreHealth(float current, float amount) {
        return amount <= 0.0f ? current : Math.min(100.0f, current + amount);
    }
}

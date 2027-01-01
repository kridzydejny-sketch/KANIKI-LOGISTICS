
package world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * KANIKI LOGISTICS
 * AI TRAFFIC MANAGEMENT SYSTEM
 * Java 8 compatible.
 */
public final class TrafficVehicleSystem {

    public enum VehicleType {
        CAR,
        BUS,
        TRUCK,
        MOTORCYCLE
    }

    public static final class TrafficVehicle {

        private final int id;
        private final VehicleType type;
        private final boolean oncoming;

        private float x;
        private float z;
        private float speedKmh;
        private boolean active;

        private TrafficVehicle(
                int id,
                VehicleType type,
                boolean oncoming,
                float x,
                float z,
                float speedKmh) {

            this.id = id;
            this.type = type;
            this.oncoming = oncoming;
            this.x = x;
            this.z = z;
            this.speedKmh = speedKmh;
            this.active = true;
        }

        public int getId() {
            return id;
        }

        public VehicleType getType() {
            return type;
        }

        public boolean isOncoming() {
            return oncoming;
        }

        public float getX() {
            return x;
        }

        public float getZ() {
            return z;
        }

        public float getSpeedKmh() {
            return speedKmh;
        }

        public boolean isActive() {
            return active;
        }
    }

    public enum CollisionType {
        NONE,
        NEAR_MISS,
        COLLISION
    }

    private final List<TrafficVehicle> vehicles =
            new ArrayList<TrafficVehicle>();

    private final Random random = new Random();

    private int nextId = 1;

    private boolean trafficEnabled = true;

    private float spawnTimer;

    private float spawnInterval = 3.5f;

    private CollisionType lastCollision =
            CollisionType.NONE;

    public TrafficVehicleSystem() {
        createInitialTraffic();
    }

    private void createInitialTraffic() {

        addVehicle(
                VehicleType.CAR,
                false,
                -2.5f,
                -55f,
                65f);

        addVehicle(
                VehicleType.BUS,
                false,
                2.5f,
                -105f,
                75f);

        addVehicle(
                VehicleType.TRUCK,
                true,
                2.5f,
                -155f,
                55f);

        addVehicle(
                VehicleType.MOTORCYCLE,
                true,
                2.5f,
                -85f,
                70f);
    }

    private void addVehicle(
            VehicleType type,
            boolean oncoming,
            float x,
            float z,
            float speedKmh) {

        vehicles.add(new TrafficVehicle(
                nextId++,
                type,
                oncoming,
                x,
                z,
                speedKmh));
    }

    public synchronized void update(
            float deltaSeconds,
            float playerSpeedKmh) {

        if (!trafficEnabled || deltaSeconds <= 0f) {
            return;
        }

        float dt = Math.min(deltaSeconds, 0.25f);

        float playerSpeed =
                Math.max(0f, playerSpeedKmh);

        for (TrafficVehicle vehicle : vehicles) {

            if (!vehicle.active) {
                continue;
            }

            float relativeSpeed;

            if (vehicle.oncoming) {
                relativeSpeed =
                        playerSpeed + vehicle.speedKmh;
            } else {
                relativeSpeed =
                        playerSpeed - vehicle.speedKmh;
            }

            float movement =
                    relativeSpeed * dt * 0.45f;

            vehicle.z += movement;

            if (vehicle.z > 18f) {
                respawn(vehicle);
            }

            if (vehicle.z < -230f) {
                respawn(vehicle);
            }
        }

        spawnTimer += dt;

        if (spawnTimer >= spawnInterval &&
                vehicles.size() < 14) {

            spawnTimer = 0f;
            spawnRandomVehicle();
        }
    }

    private void spawnRandomVehicle() {

        VehicleType[] types = VehicleType.values();

        VehicleType type =
                types[random.nextInt(types.length)];

        boolean oncoming = random.nextBoolean();

        float x = oncoming ? 2.5f : -2.5f;

        if (random.nextBoolean()) {
            x = -x;
        }

        float speed;

        switch (type) {

            case BUS:
                speed = randomRange(55f, 95f);
                break;

            case TRUCK:
                speed = randomRange(35f, 75f);
                break;

            case MOTORCYCLE:
                speed = randomRange(45f, 110f);
                break;

            default:
                speed = randomRange(40f, 100f);
                break;
        }

        addVehicle(
                type,
                oncoming,
                x,
                -randomRange(100f, 210f),
                speed);
    }

    private void respawn(TrafficVehicle vehicle) {

        vehicle.z = -randomRange(130f, 220f);

        vehicle.oncoming = false;

        vehicle.x = random.nextBoolean()
                ? -2.5f : 2.5f;

        vehicle.speedKmh =
                randomRange(40f, 100f);
    }

    private float randomRange(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }

    public synchronized CollisionType checkCollision(
            float playerX,
            float playerZ) {

        lastCollision = CollisionType.NONE;

        for (TrafficVehicle vehicle : vehicles) {

            if (!vehicle.active) {
                continue;
            }

            float dx = Math.abs(vehicle.x - playerX);
            float dz = Math.abs(vehicle.z - playerZ);

            if (dx < 1.8f && dz < 3.5f) {
                lastCollision = CollisionType.COLLISION;
                return lastCollision;
            }

            if (dx < 2.8f && dz < 7f) {
                lastCollision = CollisionType.NEAR_MISS;
            }
        }

        return lastCollision;
    }

    public synchronized List<TrafficVehicle> getVehicles() {

        return Collections.unmodifiableList(
                new ArrayList<TrafficVehicle>(vehicles));
    }

    public synchronized int getVehicleCount() {
        return vehicles.size();
    }

    public synchronized int getActiveVehicleCount() {

        int count = 0;

        for (TrafficVehicle vehicle : vehicles) {
            if (vehicle.active) {
                count++;
            }
        }

        return count;
    }

    public synchronized CollisionType getLastCollision() {
        return lastCollision;
    }

    public synchronized void setTrafficEnabled(boolean enabled) {
        trafficEnabled = enabled;
    }

    public synchronized boolean isTrafficEnabled() {
        return trafficEnabled;
    }

    public synchronized void setSpawnInterval(float seconds) {
        spawnInterval = Math.max(1f, seconds);
    }

    public synchronized void clearTraffic() {
        vehicles.clear();
        spawnTimer = 0f;
    }

    public synchronized void resetTraffic() {
        vehicles.clear();
        nextId = 1;
        spawnTimer = 0f;
        lastCollision = CollisionType.NONE;
        createInitialTraffic();
    }
}

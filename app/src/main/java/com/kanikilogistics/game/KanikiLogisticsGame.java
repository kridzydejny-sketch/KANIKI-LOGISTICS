
package com.kanikilogistics.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

import core.KanikiGameSession;
import vehicle.YutongD14VehicleSystem;
import vehicle.YutongD14State;
import world.TanzaniaWorld;
import world.RouteTripSystem;
import world.TrafficVehicleSystem;
import world.TrafficRenderer;
import world.TrafficCollisionResponse;

import java.util.List;

public class KanikiLogisticsGame extends ApplicationAdapter {

    private static final int WHEEL = 0;
    private static final int ARROWS = 1;
    private static final int TILT = 2;

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private ModelBuilder builder;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private Preferences prefs;
    private GaragePanel garagePanel;

    private final KanikiGameSession session =
            new KanikiGameSession();

    private YutongD14VehicleSystem vehicle;
    private boolean sessionReady;

    private TrafficVehicleSystem trafficSystem;
    private TrafficRenderer trafficRenderer;
    private TrafficCollisionResponse collisionResponse;

    private TrafficVehicleSystem.CollisionType collisionState =
            TrafficVehicleSystem.CollisionType.NONE;

    private final Array<Model> models = new Array<Model>();
    private final Array<ModelInstance> world =
            new Array<ModelInstance>();
    private final Array<ModelInstance> laneMarkers =
            new Array<ModelInstance>();

    private Model busBody;
    private Model busWindows;
    private Model wheel;
    private Model road;
    private Model lane;
    private Model ground;

    private ModelInstance bodyInstance;
    private ModelInstance windowInstance;

    private final ModelInstance[] wheelInstances =
            new ModelInstance[4];

    private int steeringMode = WHEEL;
    private int routeIndex = -1;

    private int wheelPointer = -1;
    private int leftPointer = -1;
    private int rightPointer = -1;
    private int acceleratorPointer = -1;
    private int brakePointer = -1;

    private float busX;
    private float steeringInput;
    private float steeringAngle;
    private float lastWheelX;
    private float distance;

    private boolean engineStarted;
    private boolean keyLeft;
    private boolean keyRight;
    private boolean keyAccelerate;
    private boolean keyBrake;

    private int selectedGear = 1;

    private final Vector3 cameraTarget = new Vector3();
    private final Vector3 markerPosition = new Vector3();

    @Override
    public void create() {

        sessionReady = session.startSession();

        if (!sessionReady) {
            Gdx.app.error(
                    "KANIKI LOGISTICS",
                    "Game session could not start.");
            return;
        }

        vehicle = session.getVehicleSystem();

        modelBatch = new ModelBatch();
        builder = new ModelBuilder();
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();

        font.getData().setScale(1.15f);

        prefs = Gdx.app.getPreferences(
                "kaniki-logistics-settings");

        steeringMode = prefs.getInteger(
                "steeringMode", WHEEL);

        garagePanel = new GaragePanel();

        if (steeringMode < WHEEL || steeringMode > TILT) {
            steeringMode = WHEEL;
        }

        camera = new PerspectiveCamera(
                67,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        camera.position.set(0f, 7f, 13f);
        camera.lookAt(0f, 1f, -8f);
        camera.near = 0.1f;
        camera.far = 300f;
        camera.update();

        environment = new Environment();

        environment.set(new ColorAttribute(
                ColorAttribute.AmbientLight,
                0.75f, 0.75f, 0.75f, 1f));

        environment.add(new DirectionalLight().set(
                1f, 1f, 1f,
                -0.5f, -1f, -0.4f));

        createModels();
        createWorld();
        createVehicleInstances();

        trafficSystem = new TrafficVehicleSystem();
        trafficRenderer = new TrafficRenderer(trafficSystem);
        collisionResponse = new TrafficCollisionResponse();

        setupControls();
    }

    private void createModels() {

        long attr =
                VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal;

        busBody = builder.createBox(
                2.5f, 2.5f, 6.5f,
                new Material(
                        ColorAttribute.createDiffuse(
                                new Color(0.04f, 0.18f, 0.32f, 1f))),
                attr);

        busWindows = builder.createBox(
                2.53f, 1f, 4.7f,
                new Material(
                        ColorAttribute.createDiffuse(
                                new Color(0.08f, 0.17f, 0.22f, 1f))),
                attr);

        wheel = builder.createCylinder(
                0.9f, 0.55f, 0.9f, 20,
                new Material(
                        ColorAttribute.createDiffuse(Color.BLACK)),
                attr);

        road = builder.createBox(
                12f, 0.15f, 220f,
                new Material(
                        ColorAttribute.createDiffuse(
                                new Color(0.19f, 0.19f, 0.19f, 1f))),
                attr);

        lane = builder.createBox(
                0.16f, 0.04f, 5f,
                new Material(
                        ColorAttribute.createDiffuse(Color.WHITE)),
                attr);

        ground = builder.createBox(
                300f, 0.2f, 300f,
                new Material(
                        ColorAttribute.createDiffuse(
                                new Color(0.18f, 0.35f, 0.15f, 1f))),
                attr);

        models.add(busBody);
        models.add(busWindows);
        models.add(wheel);
        models.add(road);
        models.add(lane);
        models.add(ground);
    }

    private void createWorld() {

        ModelInstance grass = new ModelInstance(ground);
        grass.transform.setToTranslation(0f, -0.25f, -80f);
        world.add(grass);

        ModelInstance asphalt = new ModelInstance(road);
        asphalt.transform.setToTranslation(0f, 0f, -80f);
        world.add(asphalt);

        for (int i = 0; i < 35; i++) {
            ModelInstance marker = new ModelInstance(lane);
            marker.transform.setToTranslation(0f, 0.1f, -i * 6f);
            laneMarkers.add(marker);
            world.add(marker);
        }
    }

    private void createVehicleInstances() {

        bodyInstance = new ModelInstance(busBody);
        windowInstance = new ModelInstance(busWindows);

        for (int i = 0; i < wheelInstances.length; i++) {
            wheelInstances[i] = new ModelInstance(wheel);
        }
    }

    private void setupControls() {

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(
                    int x, int y, int pointer, int button) {
                handleTouchDown(x, y, pointer);
                return true;
            }

            @Override
            public boolean touchDragged(
                    int x, int y, int pointer) {
                handleTouchDragged(x, pointer);
                return true;
            }

            @Override
            public boolean touchUp(
                    int x, int y, int pointer, int button) {
                handleTouchUp(pointer);
                return true;
            }

            @Override
            public boolean keyDown(int key) {

                if (key == Input.Keys.LEFT || key == Input.Keys.A)
                    keyLeft = true;

                if (key == Input.Keys.RIGHT || key == Input.Keys.D)
                    keyRight = true;

                if (key == Input.Keys.UP || key == Input.Keys.W)
                    keyAccelerate = true;

                if (key == Input.Keys.DOWN || key == Input.Keys.S)
                    keyBrake = true;

                return true;
            }

            @Override
            public boolean keyUp(int key) {

                if (key == Input.Keys.LEFT || key == Input.Keys.A)
                    keyLeft = false;

                if (key == Input.Keys.RIGHT || key == Input.Keys.D)
                    keyRight = false;

                if (key == Input.Keys.UP || key == Input.Keys.W)
                    keyAccelerate = false;

                if (key == Input.Keys.DOWN || key == Input.Keys.S)
                    keyBrake = false;

                return true;
            }
        });
    }

    private float screenY(int y) {
        return Gdx.graphics.getHeight() - y;
    }

    private void handleTouchDown(
            int screenX, int screenY, int pointer) {

        float x = screenX;
        float y = screenY(screenY);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        if (garagePanel != null &&
                garagePanel.handleTouchDown(x, y, w, h, vehicle)) {
            return;
        }

        if (x > w * 0.76f &&
                y > h * 0.70f &&
                y < h * 0.81f) {
            selectNextRoute();
            return;
        }

        if (x > w * 0.76f &&
                y > h * 0.55f &&
                y <= h * 0.70f) {
            session.startSelectedTrip();
            return;
        }

        if (x > w * 0.82f && y > h * 0.82f) {

            steeringMode = (steeringMode + 1) % 3;

            prefs.putInteger("steeringMode", steeringMode);
            prefs.flush();

            clearSteeringPointers();
            return;
        }

        if (x > w * 0.43f &&
                x < w * 0.57f &&
                y > h * 0.82f) {

            if (engineStarted) {
                vehicle.stopEngine();
                engineStarted = false;
            } else {
                engineStarted = vehicle.startEngine();

                if (engineStarted) {
                    vehicle.selectGear(selectedGear);
                }
            }
            return;
        }

        if (x > w * 0.35f &&
                x < w * 0.65f &&
                y > h * 0.68f &&
                y < h * 0.82f) {

            int gear = MathUtils.clamp(
                    (int)(((x - w * 0.35f) /
                    (w * 0.30f) * 8f) - 1),
                    -1, 6);

            if (Math.abs(vehicle.getState().getSpeedKmh()) < 1f) {
                selectedGear = gear;
                vehicle.selectGear(gear);
            }
            return;
        }

        if (y < h * 0.43f && x > w * 0.48f) {
            if (x < w * 0.75f) {
                acceleratorPointer = pointer;
            } else {
                brakePointer = pointer;
            }
            return;
        }

        if (steeringMode == WHEEL) {

            float cx = w * 0.16f;
            float cy = h * 0.22f;
            float radius = Math.min(w, h) * 0.15f;

            float dx = x - cx;
            float dy = y - cy;

            if (dx * dx + dy * dy <= radius * radius) {
                wheelPointer = pointer;
                lastWheelX = x;
            }

        } else if (steeringMode == ARROWS && y < h * 0.48f) {

            if (x < w * 0.22f) {
                leftPointer = pointer;
            } else if (x < w * 0.42f) {
                rightPointer = pointer;
            }
        }
    }

    private void selectNextRoute() {

        if (session.getTripSystem().isTripActive()) {
            return;
        }

        List<TanzaniaWorld.Route> routes =
                session.getTanzaniaWorld().getRoutes();

        if (routes.isEmpty()) {
            return;
        }

        routeIndex = (routeIndex + 1) % routes.size();

        TanzaniaWorld.Route route = routes.get(routeIndex);

        session.selectRoute(
                route.getFromId(),
                route.getToId());
    }

    private void handleTouchDragged(int x, int pointer) {

        if (pointer == wheelPointer && steeringMode == WHEEL) {

            float difference = x - lastWheelX;

            steeringAngle = MathUtils.clamp(
                    steeringAngle + difference * 0.75f,
                    -135f, 135f);

            lastWheelX = x;
        }
    }

    private void handleTouchUp(int pointer) {

        if (pointer == wheelPointer) wheelPointer = -1;
        if (pointer == leftPointer) leftPointer = -1;
        if (pointer == rightPointer) rightPointer = -1;
        if (pointer == acceleratorPointer) acceleratorPointer = -1;
        if (pointer == brakePointer) brakePointer = -1;
    }

    private void clearSteeringPointers() {

        wheelPointer = -1;
        leftPointer = -1;
        rightPointer = -1;
        steeringAngle = 0f;
        steeringInput = 0f;
    }

    private void updateGame(float delta) {

        boolean accelerating =
                acceleratorPointer != -1 || keyAccelerate;

        boolean braking =
                brakePointer != -1 || keyBrake;

        if (accelerating && !engineStarted) {
            engineStarted = vehicle.startEngine();

            if (engineStarted) {
                vehicle.selectGear(selectedGear);
            }
        }

        vehicle.setAccelerator(
                engineStarted && accelerating ? 1f : 0f);

        vehicle.setBrake(braking ? 1f : 0f);

        if (steeringMode == WHEEL) {

            if (wheelPointer == -1) {
                steeringAngle = MathUtils.lerp(
                        steeringAngle, 0f,
                        Math.min(1f, delta * 2.5f));
            }

            steeringInput = steeringAngle / 135f;

        } else if (steeringMode == ARROWS) {

            steeringInput = 0f;

            if (leftPointer != -1 || keyLeft)
                steeringInput -= 1f;

            if (rightPointer != -1 || keyRight)
                steeringInput += 1f;

        } else {

            steeringInput = MathUtils.clamp(
                    -Gdx.input.getAccelerometerY() / 5f,
                    -1f, 1f);
        }

        vehicle.setSteering(steeringInput);

        session.update(delta);

        YutongD14State state = vehicle.getState();

        float speed = Math.abs(state.getSpeedKmh());

        busX += steeringInput *
                (1.2f + speed * 0.018f) * delta;

        busX = MathUtils.clamp(busX, -4.5f, 4.5f);

        if (trafficSystem != null) {

            trafficSystem.update(delta, speed);

            collisionState = trafficSystem.checkCollision(
                    busX, 0f);

            if (collisionResponse != null) {
                collisionResponse.update(
                        collisionState, vehicle);
            }
        }

        float movement = speed * delta * 0.45f;

        for (ModelInstance marker : laneMarkers) {

            marker.transform.translate(0f, 0f, movement);
            marker.transform.getTranslation(markerPosition);

            if (markerPosition.z > 12f) {
                marker.transform.setToTranslation(
                        0f, 0.1f, -204f);
            }
        }

        distance = state.getTripKm();

        cameraTarget.set(busX * 0.25f, 7f, 13f);
        camera.position.lerp(
                cameraTarget, Math.min(1f, delta * 3f));

        camera.lookAt(busX, 1f, -8f);
        camera.update();
    }

    @Override
    public void render() {

        if (!sessionReady) return;

        float delta = Math.min(
                Gdx.graphics.getDeltaTime(), 0.05f);

        updateGame(delta);

        Gdx.gl.glViewport(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        Gdx.gl.glClearColor(0.45f, 0.68f, 0.86f, 1f);

        Gdx.gl.glClear(
                GL20.GL_COLOR_BUFFER_BIT |
                GL20.GL_DEPTH_BUFFER_BIT);

        modelBatch.begin(camera);

        for (ModelInstance instance : world) {
            modelBatch.render(instance, environment);
        }

        renderBus();

        if (trafficRenderer != null) {
            trafficRenderer.render(modelBatch, environment);
        }

        modelBatch.end();

        renderHud();
        renderControls();

        if (garagePanel != null) {
            garagePanel.render(
                    batch, shapes, font, vehicle,
                    Gdx.graphics.getWidth(),
                    Gdx.graphics.getHeight());
        }
    }

    private void renderBus() {

        bodyInstance.transform.setToTranslation(
                busX, 1.65f, 0f);

        modelBatch.render(bodyInstance, environment);

        windowInstance.transform.setToTranslation(
                busX, 2.55f, 0f);

        modelBatch.render(windowInstance, environment);

        renderWheel(0, busX - 1.2f, 0.65f, 2f);
        renderWheel(1, busX + 1.2f, 0.65f, 2f);
        renderWheel(2, busX - 1.2f, 0.65f, -2f);
        renderWheel(3, busX + 1.2f, 0.65f, -2f);
    }

    private void renderWheel(
            int index, float x, float y, float z) {

        ModelInstance instance = wheelInstances[index];

        instance.transform.setToTranslation(x, y, z);
        instance.transform.rotate(Vector3.Z, 90f);

        modelBatch.render(instance, environment);
    }

    private String gearName() {

        if (selectedGear == -1) return "R";
        if (selectedGear == 0) return "N";

        return String.valueOf(selectedGear);
    }

    private String steeringName() {

        if (steeringMode == WHEEL) return "STEERING WHEEL";
        if (steeringMode == ARROWS) return "ARROW BUTTONS";

        return "TILT STEERING";
    }

    private void renderHud() {

        YutongD14State state = vehicle.getState();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.begin();
        font.setColor(Color.WHITE);

        font.draw(batch, "KANIKI LOGISTICS", 25, h - 25);

        font.draw(
                batch,
                "SPEED: " + (int)Math.abs(state.getSpeedKmh()) + " km/h",
                25, h - 60);

        font.draw(
                batch,
                "RPM: " + (int)state.getEngineRpm(),
                25, h - 90);

        font.draw(
                batch,
                "FUEL: " + (int)state.getFuelLitres() + " L",
                25, h - 120);

        font.draw(
                batch,
                "DISTANCE: " + String.format("%.2f", distance) + " km",
                25, h - 150);

        font.draw(
                batch, "GEAR: " + gearName(),
                w * 0.43f, h - 25);

        font.draw(
                batch,
                "ENGINE: " + (engineStarted ? "ON" : "OFF"),
                w * 0.43f, h - 55);

        font.draw(
                batch, "MODE: " + steeringName(),
                w * 0.70f, h - 25);

        font.draw(
                batch, "CHANGE MODE",
                w * 0.78f, h - 55);

        TanzaniaWorld.Route route = session.getSelectedRoute();

        if (route == null) {

            font.draw(
                    batch, "ROUTE: NOT SELECTED",
                    w * 0.70f, h - 90);

        } else {

            TanzaniaWorld.City from =
                    session.getTanzaniaWorld().findCity(route.getFromId());

            TanzaniaWorld.City to =
                    session.getTanzaniaWorld().findCity(route.getToId());

            String fromName =
                    from == null ? route.getFromId() : from.getName();

            String toName =
                    to == null ? route.getToId() : to.getName();

            font.draw(
                    batch,
                    "FROM: " + fromName,
                    w * 0.70f, h - 90);

            font.draw(
                    batch,
                    "TO: " + toName,
                    w * 0.70f, h - 115);
        }

        RouteTripSystem trip = session.getTripSystem();

        font.draw(
                batch,
                "TRIP: " + trip.getStatus().name(),
                w * 0.70f, h - 145);

        font.draw(
                batch,
                "LEFT: " +
                String.format("%.1f", trip.getRemainingDistanceKm()) +
                " km",
                w * 0.70f, h - 170);

        font.draw(
                batch,
                "PROGRESS: " +
                String.format("%.0f", trip.getProgressPercent()) +
                "%",
                w * 0.70f, h - 195);

        if (trafficSystem != null) {

            font.draw(
                    batch,
                    "TRAFFIC: " + trafficSystem.getVehicleCount(),
                    25, h - 185);

            if (collisionState ==
                    TrafficVehicleSystem.CollisionType.COLLISION) {

                font.setColor(Color.RED);
                font.draw(
                        batch,
                        "WARNING: COLLISION!",
                        25, h - 220);

            } else if (collisionState ==
                    TrafficVehicleSystem.CollisionType.NEAR_MISS) {

                font.setColor(Color.YELLOW);
                font.draw(
                        batch,
                        "WARNING: VEHICLE CLOSE!",
                        25, h - 220);
            }
        }

        // BUS CONDITION MONITOR
        font.setColor(Color.WHITE);
        font.draw(batch, "BUS CONDITION", 25, h - 255);

        font.setColor(
                state.getEngineHealth() < 40f ?
                Color.RED : Color.WHITE);
        font.draw(
                batch,
                "ENGINE: " + (int)state.getEngineHealth() + "%",
                25, h - 280);

        font.setColor(
                state.getBrakeHealth() < 40f ?
                Color.RED : Color.WHITE);
        font.draw(
                batch,
                "BRAKES: " + (int)state.getBrakeHealth() + "%",
                25, h - 305);

        font.setColor(
                state.getTyreHealth() < 40f ?
                Color.RED : Color.WHITE);
        font.draw(
                batch,
                "TYRES: " + (int)state.getTyreHealth() + "%",
                25, h - 330);

        font.setColor(
                state.getSuspensionHealth() < 40f ?
                Color.RED : Color.WHITE);
        font.draw(
                batch,
                "SUSPENSION: " + (int)state.getSuspensionHealth() + "%",
                25, h - 355);

        font.setColor(Color.WHITE);

        font.draw(batch, "ACCELERATOR", w * 0.51f, 35);
        font.draw(batch, "BRAKE", w * 0.83f, 35);

        batch.end();
    }

    private void renderControls() {

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.WHITE);

        if (steeringMode == WHEEL) {

            float cx = w * 0.16f;
            float cy = h * 0.22f;
            float radius = Math.min(w, h) * 0.15f;

            shapes.circle(cx, cy, radius, 48);

            float angle =
                    steeringAngle * MathUtils.degreesToRadians;

            shapes.line(
                    cx, cy,
                    cx + MathUtils.cos(angle) * radius * 0.82f,
                    cy + MathUtils.sin(angle) * radius * 0.82f);

        } else if (steeringMode == ARROWS) {

            shapes.rect(w * 0.04f, h * 0.08f,
                    w * 0.16f, h * 0.32f);

            shapes.rect(w * 0.22f, h * 0.08f,
                    w * 0.16f, h * 0.32f);
        }

        shapes.rect(w * 0.43f, h * 0.84f,
                w * 0.14f, h * 0.12f);

        shapes.rect(w * 0.82f, h * 0.84f,
                w * 0.16f, h * 0.12f);

        shapes.rect(w * 0.76f, h * 0.70f,
                w * 0.22f, h * 0.11f);

        shapes.rect(w * 0.76f, h * 0.55f,
                w * 0.22f, h * 0.15f);

        shapes.end();

        batch.begin();
        font.setColor(Color.WHITE);

        if (steeringMode == ARROWS) {
            font.draw(batch, "LEFT", w * 0.08f, h * 0.25f);
            font.draw(batch, "RIGHT", w * 0.25f, h * 0.25f);
        }

        font.draw(
                batch,
                engineStarted ? "STOP ENGINE" : "START ENGINE",
                w * 0.435f, h * 0.90f);

        font.draw(
                batch, "STEERING MODE",
                w * 0.82f, h * 0.90f);

        font.draw(
                batch, "GEAR: R  N  1  2  3  4  5  6",
                w * 0.35f, h * 0.74f);

        font.draw(
                batch, "NEXT ROUTE",
                w * 0.79f, h * 0.77f);

        font.draw(
                batch, "START TRIP",
                w * 0.79f, h * 0.64f);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {

        if (camera == null) return;

        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void pause() {

        if (sessionReady) {
            session.pauseSession();
        }
    }

    @Override
    public void resume() {

        if (sessionReady) {
            session.resumeSession();
        }
    }

    @Override
    public void dispose() {

        if (sessionReady) {
            session.closeSession();
        }

        if (trafficRenderer != null) {
            trafficRenderer.dispose();
        }

        if (modelBatch != null) modelBatch.dispose();
        if (batch != null) batch.dispose();
        if (shapes != null) shapes.dispose();
        if (font != null) font.dispose();

        for (Model model : models) {
            model.dispose();
        }
    }
}

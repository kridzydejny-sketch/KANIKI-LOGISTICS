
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

public class KanikiLogisticsGame extends ApplicationAdapter {

    private static final int STEERING_WHEEL = 0;
    private static final int ARROW_STEERING = 1;
    private static final int TILT_STEERING = 2;

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private ModelBuilder modelBuilder;
    private SpriteBatch spriteBatch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private Preferences preferences;

    private final Array<Model> models = new Array<>();
    private final Array<ModelInstance> world = new Array<>();

    private Model busBody, busWindow, wheel, road, lane, ground;

    private float busX = 0f;
    private float speed = 0f;
    private float distance = 0f;
    private float steeringAngle = 0f;
    private float steeringInput = 0f;
    private float lastWheelTouchX = 0f;

    private int steeringMode = STEERING_WHEEL;

    private int wheelPointer = -1;
    private int leftPointer = -1;
    private int rightPointer = -1;
    private int accelPointer = -1;
    private int brakePointer = -1;

    private boolean keyLeft;
    private boolean keyRight;
    private boolean keyAccelerate;
    private boolean keyBrake;

    private final Vector3 cameraPosition = new Vector3();

    @Override
    public void create() {
        modelBatch = new ModelBatch();
        modelBuilder = new ModelBuilder();
        spriteBatch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.2f);

        preferences = Gdx.app.getPreferences("kaniki-logistics-settings");
        steeringMode = preferences.getInteger("steeringMode", STEERING_WHEEL);

        if (steeringMode < 0 || steeringMode > 2) {
            steeringMode = STEERING_WHEEL;
        }

        camera = new PerspectiveCamera(
                67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        camera.position.set(0f, 7f, 13f);
        camera.lookAt(0f, 1f, -8f);
        camera.near = 0.1f;
        camera.far = 250f;
        camera.update();

        environment = new Environment();

        environment.set(new ColorAttribute(
                ColorAttribute.AmbientLight,
                0.75f, 0.75f, 0.75f, 1f));

        environment.add(new DirectionalLight().set(
                1f, 1f, 1f, -0.5f, -1f, -0.4f));

        createModels();
        createWorld();
        setupControls();
    }

    private void createModels() {
        long attributes = VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal;

        busBody = modelBuilder.createBox(
                2.5f, 2.5f, 6.5f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.04f, 0.18f, 0.28f, 1f))),
                attributes);

        busWindow = modelBuilder.createBox(
                2.53f, 1f, 4.7f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.08f, 0.16f, 0.20f, 1f))),
                attributes);

        wheel = modelBuilder.createCylinder(
                0.9f, 0.55f, 0.9f, 20,
                new Material(ColorAttribute.createDiffuse(Color.BLACK)),
                attributes);

        road = modelBuilder.createBox(
                12f, 0.15f, 220f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.19f, 0.19f, 0.19f, 1f))),
                attributes);

        lane = modelBuilder.createBox(
                0.16f, 0.04f, 5f,
                new Material(ColorAttribute.createDiffuse(Color.WHITE)),
                attributes);

        ground = modelBuilder.createBox(
                300f, 0.2f, 300f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.18f, 0.35f, 0.15f, 1f))),
                attributes);

        models.add(busBody);
        models.add(busWindow);
        models.add(wheel);
        models.add(road);
        models.add(lane);
        models.add(ground);
    }

    private void createWorld() {
        ModelInstance groundInstance = new ModelInstance(ground);
        groundInstance.transform.setToTranslation(0f, -0.25f, -80f);
        world.add(groundInstance);

        ModelInstance roadInstance = new ModelInstance(road);
        roadInstance.transform.setToTranslation(0f, 0f, -80f);
        world.add(roadInstance);

        for (int i = 0; i < 35; i++) {
            ModelInstance line = new ModelInstance(lane);
            line.transform.setToTranslation(0f, 0.1f, -i * 6f);
            world.add(line);
        }
    }

    private void setupControls() {
        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(
                    int screenX, int screenY, int pointer, int button) {
                handleTouchDown(screenX, screenY, pointer);
                return true;
            }

            @Override
            public boolean touchDragged(
                    int screenX, int screenY, int pointer) {
                handleTouchDragged(screenX, pointer);
                return true;
            }

            @Override
            public boolean touchUp(
                    int screenX, int screenY, int pointer, int button) {
                handleTouchUp(pointer);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.LEFT ||
                        keycode == Input.Keys.A) keyLeft = true;

                if (keycode == Input.Keys.RIGHT ||
                        keycode == Input.Keys.D) keyRight = true;

                if (keycode == Input.Keys.UP ||
                        keycode == Input.Keys.W) keyAccelerate = true;

                if (keycode == Input.Keys.DOWN ||
                        keycode == Input.Keys.S) keyBrake = true;

                return true;
            }

            @Override
            public boolean keyUp(int keycode) {
                if (keycode == Input.Keys.LEFT ||
                        keycode == Input.Keys.A) keyLeft = false;

                if (keycode == Input.Keys.RIGHT ||
                        keycode == Input.Keys.D) keyRight = false;

                if (keycode == Input.Keys.UP ||
                        keycode == Input.Keys.W) keyAccelerate = false;

                if (keycode == Input.Keys.DOWN ||
                        keycode == Input.Keys.S) keyBrake = false;

                return true;
            }
        });
    }

    private float touchY(int screenY) {
        return Gdx.graphics.getHeight() - screenY;
    }

    private void handleTouchDown(int screenX, int screenY, int pointer) {
        float x = screenX;
        float y = touchY(screenY);
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        // Change steering mode
        if (x > width * 0.78f && y > height * 0.78f) {
            steeringMode = (steeringMode + 1) % 3;

            preferences.putInteger("steeringMode", steeringMode);
            preferences.flush();

            clearSteeringPointers();
            return;
        }

        // Accelerator and brake
        if (y < height * 0.42f && x >= width * 0.48f) {
            if (x < width * 0.75f) {
                accelPointer = pointer;
            } else {
                brakePointer = pointer;
            }
            return;
        }

        // Steering wheel touch area
        if (steeringMode == STEERING_WHEEL) {
            float centerX = width * 0.16f;
            float centerY = height * 0.22f;
            float radius = Math.min(width, height) * 0.15f;

            float dx = x - centerX;
            float dy = y - centerY;

            if (dx * dx + dy * dy <= radius * radius) {
                wheelPointer = pointer;
                lastWheelTouchX = x;
            }
        }

        // Arrow steering
        else if (steeringMode == ARROW_STEERING &&
                y < height * 0.48f) {

            if (x < width * 0.22f) {
                leftPointer = pointer;
            } else if (x < width * 0.42f) {
                rightPointer = pointer;
            }
        }
    }

    private void handleTouchDragged(int screenX, int pointer) {
        if (pointer == wheelPointer &&
                steeringMode == STEERING_WHEEL) {

            float difference = screenX - lastWheelTouchX;

            steeringAngle = MathUtils.clamp(
                    steeringAngle + difference * 0.75f,
                    -135f, 135f);

            lastWheelTouchX = screenX;
        }
    }

    private void handleTouchUp(int pointer) {
        if (pointer == wheelPointer) wheelPointer = -1;
        if (pointer == leftPointer) leftPointer = -1;
        if (pointer == rightPointer) rightPointer = -1;
        if (pointer == accelPointer) accelPointer = -1;
        if (pointer == brakePointer) brakePointer = -1;
    }

    private void clearSteeringPointers() {
        wheelPointer = -1;
        leftPointer = -1;
        rightPointer = -1;
    }

    private void updateGame(float delta) {
        boolean accelerating = accelPointer != -1 || keyAccelerate;
        boolean braking = brakePointer != -1 || keyBrake;

        if (accelerating) speed += 18f * delta;
        else speed -= 5f * delta;

        if (braking) speed -= 28f * delta;

        speed = MathUtils.clamp(speed, 0f, 120f);

        if (steeringMode == STEERING_WHEEL) {
            if (wheelPointer == -1) {
                steeringAngle = MathUtils.lerp(
                        steeringAngle, 0f,
                        Math.min(1f, delta * 2.5f));
            }

            steeringInput = steeringAngle / 135f;
        }

        else if (steeringMode == ARROW_STEERING) {
            steeringInput = 0f;

            if (leftPointer != -1 || keyLeft) {
                steeringInput -= 1f;
            }

            if (rightPointer != -1 || keyRight) {
                steeringInput += 1f;
            }
        }

        else {
            // Tilt steering for landscape phone orientation
            steeringInput = MathUtils.clamp(
                    -Gdx.input.getAccelerometerY() / 5f,
                    -1f, 1f);
        }

        busX += steeringInput *
                (2.8f + speed * 0.025f) * delta;

        busX = MathUtils.clamp(busX, -4.5f, 4.5f);

        distance += speed * delta / 3600f;

        cameraPosition.set(busX * 0.25f, 7f, 13f);

        camera.position.lerp(
                cameraPosition, Math.min(1f, 3f * delta));

        camera.lookAt(busX, 1f, -8f);
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);

        updateGame(delta);

        Gdx.gl.glViewport(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        Gdx.gl.glClearColor(0.45f, 0.68f, 0.86f, 1f);

        Gdx.gl.glClear(
                GL20.GL_COLOR_BUFFER_BIT |
                GL20.GL_DEPTH_BUFFER_BIT);

        camera.update();

        modelBatch.begin(camera);

        for (ModelInstance instance : world) {
            modelBatch.render(instance, environment);
        }

        renderBus();

        modelBatch.end();

        renderHud();
        renderSteeringControls();
    }

    private void renderBus() {
        ModelInstance body = new ModelInstance(busBody);
        body.transform.setToTranslation(busX, 1.65f, 0f);
        modelBatch.render(body, environment);

        ModelInstance windows = new ModelInstance(busWindow);
        windows.transform.setToTranslation(busX, 2.55f, 0f);
        modelBatch.render(windows, environment);

        renderWheel(busX - 1.2f, 0.65f, 2f);
        renderWheel(busX + 1.2f, 0.65f, 2f);
        renderWheel(busX - 1.2f, 0.65f, -2f);
        renderWheel(busX + 1.2f, 0.65f, -2f);
    }

    private void renderWheel(float x, float y, float z) {
        ModelInstance instance = new ModelInstance(wheel);
        instance.transform.setToTranslation(x, y, z);
        instance.transform.rotate(Vector3.Z, 90f);
        modelBatch.render(instance, environment);
    }

    private String getSteeringName() {
        if (steeringMode == STEERING_WHEEL) {
            return "STEERING WHEEL";
        }

        if (steeringMode == ARROW_STEERING) {
            return "ARROW BUTTONS";
        }

        return "TILT STEERING";
    }

    private void renderHud() {
        spriteBatch.begin();

        font.setColor(Color.WHITE);

        font.draw(spriteBatch,
                "KANIKI LOGISTICS",
                25, Gdx.graphics.getHeight() - 25);

        font.draw(spriteBatch,
                "SPEED: " + (int) speed + " km/h",
                25, Gdx.graphics.getHeight() - 60);

        font.draw(spriteBatch,
                "DISTANCE: " + String.format("%.2f", distance) + " km",
                25, Gdx.graphics.getHeight() - 95);

        font.draw(spriteBatch,
                "MODE: " + getSteeringName(),
                Gdx.graphics.getWidth() * 0.66f,
                Gdx.graphics.getHeight() - 25);

        font.draw(spriteBatch,
                "TAP HERE TO CHANGE",
                Gdx.graphics.getWidth() * 0.72f,
                Gdx.graphics.getHeight() - 55);

        font.draw(spriteBatch,
                "ACCELERATE",
                Gdx.graphics.getWidth() * 0.51f, 35);

        font.draw(spriteBatch,
                "BRAKE",
                Gdx.graphics.getWidth() * 0.82f, 35);

        spriteBatch.end();
    }

    private void renderSteeringControls() {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        shapes.setProjectionMatrix(spriteBatch.getProjectionMatrix());

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.WHITE);

        if (steeringMode == STEERING_WHEEL) {
            float cx = width * 0.16f;
            float cy = height * 0.22f;
            float radius = Math.min(width, height) * 0.15f;

            shapes.circle(cx, cy, radius, 48);

            float angle =
                    steeringAngle * MathUtils.degreesToRadians;

            shapes.line(cx, cy,
                    cx + MathUtils.cos(angle) * radius * 0.82f,
                    cy + MathUtils.sin(angle) * radius * 0.82f);

            float leftAngle = angle + 2.35f;
            float rightAngle = angle - 2.35f;

            shapes.line(cx, cy,
                    cx - MathUtils.cos(leftAngle) * radius * 0.7f,
                    cy - MathUtils.sin(leftAngle) * radius * 0.7f);

            shapes.line(cx, cy,
                    cx - MathUtils.cos(rightAngle) * radius * 0.7f,
                    cy - MathUtils.sin(rightAngle) * radius * 0.7f);
        }

        else if (steeringMode == ARROW_STEERING) {
            shapes.rect(
                    width * 0.04f, height * 0.08f,
                    width * 0.16f, height * 0.32f);

            shapes.rect(
                    width * 0.22f, height * 0.08f,
                    width * 0.16f, height * 0.32f);
        }

        shapes.end();

        if (steeringMode == ARROW_STEERING) {
            spriteBatch.begin();

            font.setColor(Color.WHITE);

            font.draw(spriteBatch,
                    "LEFT", width * 0.08f, height * 0.25f);

            font.draw(spriteBatch,
                    "RIGHT", width * 0.25f, height * 0.25f);

            spriteBatch.end();
        }
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void dispose() {
        modelBatch.dispose();
        spriteBatch.dispose();
        shapes.dispose();
        font.dispose();

        for (Model model : models) {
            model.dispose();
        }
    }
}

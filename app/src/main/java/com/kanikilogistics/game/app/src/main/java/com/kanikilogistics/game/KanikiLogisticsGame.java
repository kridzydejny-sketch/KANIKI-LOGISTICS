package com.kanikilogistics.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class KanikiLogisticsGame extends ApplicationAdapter {

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private ModelBuilder modelBuilder;
    private SpriteBatch spriteBatch;
    private BitmapFont font;

    private final Array<Model> models = new Array<>();
    private final Array<ModelInstance> world = new Array<>();

    private Model busBody;
    private Model busWindow;
    private Model wheel;
    private Model road;
    private Model lane;
    private Model ground;

    private float busX = 0f;
    private float speed = 0f;
    private float distance = 0f;
    private float roadOffset = 0f;

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean acceleratePressed;
    private boolean brakePressed;

    private final Vector3 cameraPosition = new Vector3();

    @Override
    public void create() {
        modelBatch = new ModelBatch();
        modelBuilder = new ModelBuilder();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();

        font.getData().setScale(1.25f);

        camera = new PerspectiveCamera(
                67,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        camera.position.set(0f, 7f, 13f);
        camera.lookAt(0f, 1f, -8f);
        camera.near = 0.1f;
        camera.far = 250f;
        camera.update();

        environment = new Environment();
        environment.set(new ColorAttribute(
                ColorAttribute.AmbientLight,
                0.75f, 0.75f, 0.75f, 1f
        ));

        environment.add(new DirectionalLight().set(
                1f, 1f, 1f,
                -0.5f, -1f, -0.4f
        ));

        createModels();
        createWorld();
        setupControls();
    }

    private void createModels() {
        long attributes =
                VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal;

        busBody = modelBuilder.createBox(
                2.5f, 2.5f, 6.5f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.04f, 0.18f, 0.28f, 1f)
                )),
                attributes
        );

        busWindow = modelBuilder.createBox(
                2.53f, 1.0f, 4.7f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.08f, 0.16f, 0.20f, 1f)
                )),
                attributes
        );

        wheel = modelBuilder.createCylinder(
                0.9f, 0.55f, 0.9f, 20,
                new Material(ColorAttribute.createDiffuse(Color.BLACK)),
                attributes
        );

        road = modelBuilder.createBox(
                12f, 0.15f, 220f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.19f, 0.19f, 0.19f, 1f)
                )),
                attributes
        );

        lane = modelBuilder.createBox(
                0.16f, 0.04f, 5f,
                new Material(ColorAttribute.createDiffuse(Color.WHITE)),
                attributes
        );

        ground = modelBuilder.createBox(
                300f, 0.2f, 300f,
                new Material(ColorAttribute.createDiffuse(
                        new Color(0.18f, 0.35f, 0.15f, 1f)
                )),
                attributes
        );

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
            line.transform.setToTranslation(
                    0f, 0.1f, -i * 6f
            );
            world.add(line);
        }
    }

    private void setupControls() {
        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
            ) {
                updateTouch(screenX, screenY, true);
                return true;
            }

            @Override
            public boolean touchUp(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
            ) {
                updateTouch(screenX, screenY, false);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.LEFT ||
                        keycode == Input.Keys.A) leftPressed = true;

                if (keycode == Input.Keys.RIGHT ||
                        keycode == Input.Keys.D) rightPressed = true;

                if (keycode == Input.Keys.UP ||
                        keycode == Input.Keys.W) acceleratePressed = true;

                if (keycode == Input.Keys.DOWN ||
                        keycode == Input.Keys.S) brakePressed = true;

                return true;
            }

            @Override
            public boolean keyUp(int keycode) {
                if (keycode == Input.Keys.LEFT ||
                        keycode == Input.Keys.A) leftPressed = false;

                if (keycode == Input.Keys.RIGHT ||
                        keycode == Input.Keys.D) rightPressed = false;

                if (keycode == Input.Keys.UP ||
                        keycode == Input.Keys.W) acceleratePressed = false;

                if (keycode == Input.Keys.DOWN ||
                        keycode == Input.Keys.S) brakePressed = false;

                return true;
            }
        });
    }

    private void updateTouch(int x, int y, boolean pressed) {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        float normalizedX = x / width;
        float normalizedY = y / height;

        if (normalizedY > 0.58f) {
            if (normalizedX < 0.28f) {
                leftPressed = pressed;
            } else if (normalizedX < 0.48f) {
                rightPressed = pressed;
            } else if (normalizedX < 0.78f) {
                acceleratePressed = pressed;
            } else {
                brakePressed = pressed;
            }
        }
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);

        updateGame(delta);

        Gdx.gl.glViewport(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        Gdx.gl.glClearColor(0.45f, 0.68f, 0.86f, 1f);
        Gdx.gl.glClear(
                GL20.GL_COLOR_BUFFER_BIT |
                GL20.GL_DEPTH_BUFFER_BIT
        );

        camera.update();

        modelBatch.begin(camera);
        for (ModelInstance instance : world) {
            modelBatch.render(instance, environment);
        }

        renderBus();
        modelBatch.end();

        renderHud();
    }

    private void updateGame(float delta) {
        if (acceleratePressed) {
            speed += 18f * delta;
        } else {
            speed -= 5f * delta;
        }

        if (brakePressed) {
            speed -= 28f * delta;
        }

        speed = Math.max(0f, Math.min(speed, 120f));

        if (leftPressed) {
            busX -= 4f * delta;
        }

        if (rightPressed) {
            busX += 4f * delta;
        }

        busX = Math.max(-4f, Math.min(4f, busX));

        distance += speed * delta / 3600f;
        roadOffset += speed * delta * 0.08f;

        if (roadOffset > 6f) {
            roadOffset = 0f;
        }

        cameraPosition.set(busX * 0.25f, 7f, 13f);
        camera.position.lerp(cameraPosition, 3f * delta);
        camera.lookAt(busX, 1f, -8f);
    }

    private void renderBus() {
        ModelInstance body = new ModelInstance(busBody);
        body.transform.setToTranslation(busX, 1.65f, 0f);
        modelBatch.render(body, environment);

        ModelInstance windows = new ModelInstance(busWindow);
        windows.transform.setToTranslation(busX, 2.55f, 0f);
        modelBatch.render(windows, environment);

        renderWheel(busX - 1.2f, 0.65f, 2.0f);
        renderWheel(busX + 1.2f, 0.65f, 2.0f);
        renderWheel(busX - 1.2f, 0.65f, -2.0f);
        renderWheel(busX + 1.2f, 0.65f, -2.0f);
    }

    private void renderWheel(float x, float y, float z) {
        ModelInstance instance = new ModelInstance(wheel);
        instance.transform.setToTranslation(x, y, z);
        instance.transform.rotate(Vector3.Z, 90f);
        modelBatch.render(instance, environment);
    }

    private void renderHud() {
        spriteBatch.begin();

        font.setColor(Color.WHITE);
        font.draw(
                spriteBatch,
                "KANIKI LOGISTICS",
                25,
                Gdx.graphics.getHeight() - 25
        );

        font.draw(
                spriteBatch,
                "SPEED: " + (int) speed + " km/h",
                25,
                Gdx.graphics.getHeight() - 60
        );

        font.draw(
                spriteBatch,
                "DISTANCE: " + String.format("%.2f", distance) + " km",
                25,
                Gdx.graphics.getHeight() - 95
        );

        font.draw(
                spriteBatch,
                "LEFT",
                35,
                55
        );

        font.draw(
                spriteBatch,
                "RIGHT",
                Gdx.graphics.getWidth() * 0.22f,
                55
        );

        font.draw(
                spriteBatch,
                "ACCELERATE",
                Gdx.graphics.getWidth() * 0.48f,
                55
        );

        font.draw(
                spriteBatch,
                "BRAKE",
                Gdx.graphics.getWidth() * 0.82f,
                55
        );

        spriteBatch.end();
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
        font.dispose();

        for (Model model : models) {
            model.dispose();
        }
    }
}
package com.kanikilogistics.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

/**
 * KANIKI LOGISTICS - Yutong D14 exterior prototype.
 * Front of bus faces +Z.
 * Bus length: approximately 12 metres.
 */
public final class YutongD14Exterior {

    private static final long ATTR =
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal;

    private static final class Part {
        final ModelInstance instance;
        final float x, y, z;

        Part(ModelInstance instance, float x, float y, float z) {
            this.instance = instance;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private final Array<Model> models = new Array<Model>();
    private final Array<Part> parts = new Array<Part>();

    private final ModelInstance[] wheels = new ModelInstance[6];
    private final ModelInstance[] hubs = new ModelInstance[6];

    private final Model wheelModel;
    private final Model hubModel;

    private float wheelRotation = 0f;

    private final float[] wheelX = {
        -1.27f, 1.27f,
        -1.27f, 1.27f,
        -1.27f, 1.27f
    };

    private final float[] wheelZ = {
        2.45f, 2.45f,
        0.0f, 0.0f,
        -2.45f, -2.45f
    };

    public YutongD14Exterior() {
        ModelBuilder builder = new ModelBuilder();

        Material bodyBlue = material(
                new Color(0.025f, 0.16f, 0.38f, 1f));

        Material lowerBlue = material(
                new Color(0.015f, 0.28f, 0.65f, 1f));

        Material glass = material(
                new Color(0.035f, 0.13f, 0.19f, 1f));

        Material black = material(Color.BLACK);

        Material rubber = material(
                new Color(0.025f, 0.027f, 0.03f, 1f));

        Material silver = material(
                new Color(0.65f, 0.69f, 0.73f, 1f));

        Material white = material(
                new Color(0.92f, 0.92f, 0.82f, 1f));

        Material amber = material(
                new Color(1f, 0.38f, 0.025f, 1f));

        Material red = material(
                new Color(0.65f, 0.025f, 0.025f, 1f));

        // Main coach body and lower panels.
        addBox(builder, 2.48f, 2.72f, 7.25f,
                bodyBlue, 0f, 1.83f, 0f);

        addBox(builder, 2.50f, 0.52f, 7.18f,
                lowerBlue, 0f, 0.60f, 0f);

        addBox(builder, 2.50f, 0.16f, 7.20f,
                silver, 0f, 0.34f, 0f);

        // Roof and roof trim.
        addBox(builder, 2.40f, 0.16f, 7.10f,
                bodyBlue, 0f, 3.23f, 0f);

        addBox(builder, 2.25f, 0.08f, 6.80f,
                silver, 0f, 3.34f, 0f);

        // Front windshield.
        addBox(builder, 2.12f, 0.98f, 0.075f,
                glass, 0f, 2.56f, 3.66f);

        // Rear window.
        addBox(builder, 2.05f, 0.84f, 0.075f,
                glass, 0f, 2.55f, -3.66f);

        // Side passenger windows and pillars.
        for (int side = 0; side < 2; side++) {
            float sideX = side == 0 ? -1.255f : 1.255f;

            for (int i = 0; i < 6; i++) {
                float z = 2.72f - (i * 1.05f);

                addBox(builder, 0.055f, 1.13f, 0.91f,
                        glass, sideX, 2.48f, z);

                addBox(builder, 0.075f, 1.30f, 0.075f,
                        lowerBlue, sideX, 2.48f, z - 0.49f);
            }

            // Lower side trim.
            addBox(builder, 0.07f, 0.12f, 6.90f,
                    silver, sideX, 1.54f, 0f);
        }

        // Front dashboard fascia and grille.
        addBox(builder, 1.60f, 0.46f, 0.09f,
                black, 0f, 1.25f, 3.70f);

        for (int i = 0; i < 4; i++) {
            addBox(builder, 1.28f, 0.035f, 0.11f,
                    silver, 0f, 1.08f + i * 0.105f, 3.75f);
        }

        // Front registration plate.
        addBox(builder, 0.82f, 0.17f, 0.045f,
                white, 0f, 0.91f, 3.77f);

        // Front bumper.
        addBox(builder, 2.15f, 0.23f, 0.22f,
                silver, 0f, 0.55f, 3.70f);

        // Headlights and indicators.
        for (int side = 0; side < 2; side++) {
            float x = side == 0 ? -0.91f : 0.91f;

            addBox(builder, 0.42f, 0.27f, 0.10f,
                    white, x, 1.48f, 3.72f);

            addBox(builder, 0.17f, 0.19f, 0.10f,
                    amber, x * 1.30f, 1.45f, 3.72f);

            // Rear tail lights.
            addBox(builder, 0.25f, 0.43f, 0.10f,
                    red, x * 1.85f, 1.32f, -3.70f);

            addBox(builder, 0.18f, 0.15f, 0.10f,
                    amber, x * 1.85f, 0.96f, -3.70f);
        }

        // Rear bumper.
        addBox(builder, 2.12f, 0.22f, 0.20f,
                silver, 0f, 0.53f, -3.70f);

        // Side mirrors and mirror arms.
        for (int side = 0; side < 2; side++) {
            float x = side == 0 ? -1.53f : 1.53f;

            addBox(builder, 0.19f, 0.36f, 0.24f,
                    black, x, 2.65f, 3.18f);

            addBox(builder, 0.075f, 0.62f, 0.075f,
                    silver, x * 0.94f, 2.30f, 3.27f);
        }

        // Roof air-conditioning units.
        addBox(builder, 0.92f, 0.19f, 1.15f,
                silver, 0f, 3.46f, 1.35f);

        addBox(builder, 0.92f, 0.19f, 1.15f,
                silver, 0f, 3.46f, -1.35f);

        // Wheel arches: dark curved-looking wheel surrounds.
        for (int axle = 0; axle < 3; axle++) {
            float z = wheelZ[axle * 2];

            for (int side = 0; side < 2; side++) {
                float x = wheelX[side];

                addBox(builder, 0.10f, 0.95f, 1.18f,
                        black, x * 0.94f, 0.76f, z);
            }
        }

        // Build wheels and metallic hubs.
        wheelModel = builder.createCylinder(
                0.96f, 0.38f, 0.96f, 28,
                rubber, ATTR);

        hubModel = builder.createCylinder(
                0.48f, 0.40f, 0.48f, 24,
                silver, ATTR);

        models.add(wheelModel);
        models.add(hubModel);

        for (int i = 0; i < 6; i++) {
            wheels[i] = new ModelInstance(wheelModel);
            hubs[i] = new ModelInstance(hubModel);
        }
    }

    private Material material(Color color) {
        return new Material(
                ColorAttribute.createDiffuse(color));
    }

    private void addBox(
            ModelBuilder builder,
            float width,
            float height,
            float depth,
            Material material,
            float x,
            float y,
            float z) {

        Model model = builder.createBox(
                width, height, depth, material, ATTR);

        models.add(model);

        ModelInstance instance = new ModelInstance(model);

        parts.add(new Part(instance, x, y, z));
    }

    /**
     * Render the bus.
     *
     * x = horizontal world position
     * steering = steering input from -1 to +1
     * speed = speed in metres per second
     * delta = frame time
     */
    public void render(
            ModelBatch batch,
            Environment environment,
            float x,
            float steering,
            float speed,
            float delta) {

        float steer = MathUtils.clamp(steering, -1f, 1f);

        wheelRotation += speed * delta * 90f;

        // Rotate the bus body around its own centre.
        float yaw = -steer * 7f;

        for (Part part : parts) {
            ModelInstance instance = part.instance;

            instance.transform.setToTranslation(x, 0f, 0f);
            instance.transform.rotate(Vector3.Y, yaw);
            instance.transform.translate(
                    part.x, part.y, part.z);

            batch.render(instance, environment);
        }

        // Three axles, six wheels.
        for (int i = 0; i < 6; i++) {
            float localSteer = i < 2 ? steer * 25f : 0f;

            wheels[i].transform.idt();
            wheels[i].transform.setToTranslation(
                    x + wheelX[i], 0.52f, wheelZ[i]);

            wheels[i].transform.rotate(
                    Vector3.Y, yaw);

            wheels[i].transform.rotate(
                    Vector3.Y, localSteer);

            wheels[i].transform.rotate(
                    Vector3.Z, 90f);

            wheels[i].transform.rotate(
                    Vector3.X, wheelRotation);

            hubs[i].transform.set(wheels[i].transform);
            hubs[i].transform.scale(0.52f, 1f, 0.52f);

            batch.render(wheels[i], environment);
            batch.render(hubs[i], environment);
        }
    }

    public void dispose() {
        for (Model model : models) {
            model.dispose();
        }
        models.clear();
        parts.clear();
    }
}

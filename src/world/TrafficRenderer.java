
package world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public final class TrafficRenderer implements Disposable {

    private final TrafficVehicleSystem traffic;

    private final Map<Integer, ModelInstance> instances =
            new HashMap<Integer, ModelInstance>();

    private final Map<TrafficVehicleSystem.VehicleType, Model> models =
            new HashMap<TrafficVehicleSystem.VehicleType, Model>();

    public TrafficRenderer(TrafficVehicleSystem traffic) {

        this.traffic = traffic;

        long attributes =
                VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal;

        ModelBuilder builder = new ModelBuilder();

        models.put(
                TrafficVehicleSystem.VehicleType.CAR,
                builder.createBox(
                        1.8f, 1.25f, 3.6f,
                        material(new Color(0.75f, 0.12f, 0.08f, 1f)),
                        attributes));

        models.put(
                TrafficVehicleSystem.VehicleType.BUS,
                builder.createBox(
                        2.2f, 2.7f, 7f,
                        material(new Color(0.05f, 0.25f, 0.65f, 1f)),
                        attributes));

        models.put(
                TrafficVehicleSystem.VehicleType.TRUCK,
                builder.createBox(
                        2.3f, 2.5f, 6f,
                        material(new Color(0.75f, 0.75f, 0.75f, 1f)),
                        attributes));

        models.put(
                TrafficVehicleSystem.VehicleType.MOTORCYCLE,
                builder.createBox(
                        0.7f, 1.1f, 1.8f,
                        material(new Color(0.12f, 0.12f, 0.12f, 1f)),
                        attributes));
    }

    private Material material(Color color) {
        return new Material(
                ColorAttribute.createDiffuse(color));
    }

    public void render(
            ModelBatch batch,
            Environment environment) {

        for (TrafficVehicleSystem.TrafficVehicle vehicle
                : traffic.getVehicles()) {

            Model model = models.get(vehicle.getType());

            if (model == null) continue;

            ModelInstance instance = instances.get(vehicle.getId());

            if (instance == null) {
                instance = new ModelInstance(model);
                instances.put(vehicle.getId(), instance);
            }

            float height =
                    vehicle.getType() ==
                    TrafficVehicleSystem.VehicleType.BUS
                    ? 1.4f : 0.7f;

            instance.transform.setToTranslation(
                    vehicle.getX(),
                    height,
                    vehicle.getZ());

            batch.render(instance, environment);
        }
    }

    @Override
    public void dispose() {

        for (Model model : models.values()) {
            model.dispose();
        }

        models.clear();
        instances.clear();
    }
}

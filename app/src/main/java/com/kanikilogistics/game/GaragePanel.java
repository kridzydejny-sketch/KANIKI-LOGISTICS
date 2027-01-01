
package com.kanikilogistics.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import vehicle.YutongD14VehicleSystem;
import vehicle.VehicleMaintenanceSystem;
import vehicle.YutongD14State;

public final class GaragePanel {

    private boolean open;
    private String message = "Choose a service.";

    private static final VehicleMaintenanceSystem.ServiceType[] SERVICES = {
        VehicleMaintenanceSystem.ServiceType.OIL_CHANGE,
        VehicleMaintenanceSystem.ServiceType.ENGINE_SERVICE,
        VehicleMaintenanceSystem.ServiceType.BRAKE_INSPECTION,
        VehicleMaintenanceSystem.ServiceType.TYRE_INSPECTION,
        VehicleMaintenanceSystem.ServiceType.SUSPENSION_INSPECTION
    };

    private static final String[] LABELS = {
        "OIL CHANGE",
        "ENGINE SERVICE",
        "BRAKE INSPECTION",
        "TYRE SERVICE",
        "SUSPENSION SERVICE"
    };

    public boolean handleTouchDown(
            float x, float y, float w, float h,
            YutongD14VehicleSystem vehicle) {

        if (!open) {
            if (inside(x, y, w * 0.78f, h * 0.43f,
                    w * 0.20f, h * 0.09f)) {
                open = true;
                return true;
            }
            return false;
        }

        // Close button
        if (inside(x, y, w * 0.83f, h * 0.80f,
                w * 0.12f, h * 0.08f)) {
            open = false;
            return true;
        }

        // Service buttons
        for (int i = 0; i < SERVICES.length; i++) {
            float buttonY = h * 0.66f - i * h * 0.115f;

            if (inside(x, y, w * 0.62f, buttonY,
                    w * 0.32f, h * 0.085f)) {

                if (vehicle == null) {
                    message = "Vehicle unavailable.";
                    return true;
                }

                boolean done = vehicle.getMaintenanceSystem()
                        .performService(SERVICES[i]);

                message = done
                        ? LABELS[i] + " COMPLETED"
                        : "SERVICE FAILED";

                return true;
            }
        }

        // Consume touches inside the garage panel.
        if (inside(x, y, w * 0.58f, h * 0.08f,
                w * 0.39f, h * 0.82f)) {
            return true;
        }

        return true;
    }

    public void render(
            SpriteBatch batch,
            ShapeRenderer shapes,
            BitmapFont font,
            YutongD14VehicleSystem vehicle,
            float w, float h) {

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.WHITE);

        if (!open) {
            shapes.rect(w * 0.78f, h * 0.43f,
                    w * 0.20f, h * 0.09f);
            shapes.end();

            batch.begin();
            font.setColor(Color.WHITE);
            font.draw(batch, "GARAGE",
                    w * 0.83f, h * 0.485f);
            batch.end();
            return;
        }

        shapes.rect(w * 0.58f, h * 0.08f,
                w * 0.39f, h * 0.82f);

        shapes.rect(w * 0.83f, h * 0.80f,
                w * 0.12f, h * 0.08f);

        for (int i = 0; i < SERVICES.length; i++) {
            float buttonY = h * 0.66f - i * h * 0.115f;

            shapes.rect(w * 0.62f, buttonY,
                    w * 0.32f, h * 0.085f);
        }

        shapes.end();

        batch.begin();
        font.setColor(Color.WHITE);

        font.draw(batch, "KANIKI GARAGE",
                w * 0.62f, h * 0.865f);

        font.draw(batch, "CLOSE",
                w * 0.855f, h * 0.85f);

        YutongD14State state = vehicle.getState();

        font.draw(batch,
                "ENGINE: " + (int) state.getEngineHealth() + "%",
                w * 0.62f, h * 0.775f);

        font.draw(batch,
                "BRAKES: " + (int) state.getBrakeHealth() + "%",
                w * 0.62f, h * 0.735f);

        font.draw(batch,
                "TYRES: " + (int) state.getTyreHealth() + "%",
                w * 0.62f, h * 0.695f);

        for (int i = 0; i < SERVICES.length; i++) {
            float buttonY = h * 0.66f - i * h * 0.115f;

            VehicleMaintenanceSystem.ServiceStatus status =
                    vehicle.getMaintenanceSystem()
                            .getServiceStatus(SERVICES[i]);

            String statusText = status.name();

            if (SERVICES[i] ==
                    VehicleMaintenanceSystem.ServiceType.OIL_CHANGE) {
                statusText += " | OIL " +
                        (int) vehicle.getOilLife() + "%";
            }

            font.draw(batch, LABELS[i],
                    w * 0.635f, buttonY + h * 0.055f);

            font.draw(batch, statusText,
                    w * 0.635f, buttonY + h * 0.025f);
        }

        font.setColor(Color.YELLOW);
        font.draw(batch, message,
                w * 0.62f, h * 0.145f);

        batch.end();
    }

    private boolean inside(
            float x, float y,
            float left, float bottom,
            float width, float height) {

        return x >= left && x <= left + width
                && y >= bottom && y <= bottom + height;
    }

    public boolean isOpen() {
        return open;
    }
}


package com.kanikilogistics.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import vehicle.YutongD14VehicleSystem;
import vehicle.BusLightingCustomization;
import vehicle.PassengerServiceSystem;

public final class VehicleFeaturePanel {

    private boolean open;

    private String message = "Vehicle features ready.";

    private static final int[] COLORS = {
        BusLightingCustomization.COLOR_WHITE,
        BusLightingCustomization.COLOR_BLUE,
        BusLightingCustomization.COLOR_RED,
        BusLightingCustomization.COLOR_GREEN,
        BusLightingCustomization.COLOR_PURPLE,
        BusLightingCustomization.COLOR_CYAN,
        BusLightingCustomization.COLOR_AMBER,
        BusLightingCustomization.COLOR_PINK
    };

    public boolean handleTouchDown(
            float x,
            float y,
            float w,
            float h,
            YutongD14VehicleSystem vehicle) {

        if (!open) {
            if (inside(x, y,
                    w * 0.78f, h * 0.31f,
                    w * 0.20f, h * 0.09f)) {
                open = true;
                return true;
            }
            return false;
        }

        if (inside(x, y,
                w * 0.84f, h * 0.82f,
                w * 0.12f, h * 0.07f)) {
            open = false;
            return true;
        }

        if (vehicle == null) {
            message = "Vehicle unavailable.";
            return true;
        }

        BusLightingCustomization lights =
                vehicle.getLighting();

        PassengerServiceSystem service =
                vehicle.getPassengerService();

        // HEADLIGHTS
        if (inside(x, y, w * 0.59f, h * 0.68f,
                w * 0.18f, h * 0.075f)) {

            lights.setHeadlightsEnabled(
                    !lights.areHeadlightsEnabled());

            message = "Headlights updated.";
            return true;
        }

        // HEADLIGHT MODE
        if (inside(x, y, w * 0.59f, h * 0.59f,
                w * 0.18f, h * 0.075f)) {

            int mode = lights.getHeadlightMode();

            mode = mode == BusLightingCustomization.LIGHT_LOW
                    ? BusLightingCustomization.LIGHT_HIGH
                    : BusLightingCustomization.LIGHT_LOW;

            lights.setHeadlightMode(mode);

            message = "Headlight mode changed.";
            return true;
        }

        // AUXILIARY LIGHTS
        if (inside(x, y, w * 0.59f, h * 0.50f,
                w * 0.18f, h * 0.075f)) {

            lights.setAuxiliaryLightsEnabled(
                    !lights.areAuxiliaryLightsEnabled());

            message = "Auxiliary lights updated.";
            return true;
        }

        // CABIN LIGHTS
        if (inside(x, y, w * 0.59f, h * 0.41f,
                w * 0.18f, h * 0.075f)) {

            lights.setCabinLightsEnabled(
                    !lights.areCabinLightsEnabled());

            message = "Cabin lights updated.";
            return true;
        }

        // AMBIENT LIGHTS
        if (inside(x, y, w * 0.59f, h * 0.32f,
                w * 0.18f, h * 0.075f)) {

            lights.setPassengerAmbientLightsEnabled(
                    !lights.arePassengerAmbientLightsEnabled());

            message = "Ambient lights updated.";
            return true;
        }

        // INTERIOR COLOUR
        if (inside(x, y, w * 0.59f, h * 0.23f,
                w * 0.18f, h * 0.075f)) {

            int current = lights.getInteriorColor();
            int next = (current + 1) % COLORS.length;

            lights.setInteriorColor(COLORS[next]);

            message = "Interior colour changed.";
            return true;
        }

        // HEADLIGHT DIMMING REQUEST
        if (inside(x, y, w * 0.59f, h * 0.14f,
                w * 0.18f, h * 0.075f)) {

            lights.requestDimHeadlights();

            message = "Passenger requested dim headlights.";
            return true;
        }

        // ANNOUNCE MEAL SERVICE
        if (inside(x, y, w * 0.79f, h * 0.68f,
                w * 0.17f, h * 0.075f)) {

            boolean done = vehicle.announcePassengerService(
                    PassengerServiceSystem.SERVICE_MEAL);

            message = done
                    ? service.getHostAnnouncement()
                    : "Cannot announce service now.";

            return true;
        }

        // ANNOUNCE CHAMPAGNE SERVICE
        if (inside(x, y, w * 0.79f, h * 0.59f,
                w * 0.17f, h * 0.075f)) {

            boolean done = vehicle.announcePassengerService(
                    PassengerServiceSystem.SERVICE_CHAMPAGNE);

            message = done
                    ? service.getHostAnnouncement()
                    : "Cannot announce service now.";

            return true;
        }

        // START ANNOUNCED SERVICE
        if (inside(x, y, w * 0.79f, h * 0.50f,
                w * 0.17f, h * 0.075f)) {

            boolean done = vehicle.startPassengerService();

            message = done
                    ? "Host has started passenger service."
                    : "Announce a service first.";

            return true;
        }

        // CANCEL SERVICE
        if (inside(x, y, w * 0.79f, h * 0.41f,
                w * 0.17f, h * 0.075f)) {

            vehicle.cancelPassengerService(
                    "Cancelled by driver.");

            message = "Passenger service cancelled.";
            return true;
        }

        // Consume touches inside the open panel.
        return inside(x, y,
                w * 0.56f, h * 0.08f,
                w * 0.42f, h * 0.83f);
    }

    public void render(
            SpriteBatch batch,
            ShapeRenderer shapes,
            BitmapFont font,
            YutongD14VehicleSystem vehicle,
            float w,
            float h) {

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.WHITE);

        if (!open) {

            shapes.rect(w * 0.78f, h * 0.31f,
                    w * 0.20f, h * 0.09f);

            shapes.end();

            batch.begin();
            font.setColor(Color.WHITE);
            font.draw(batch, "LIGHTS / SERVICE",
                    w * 0.785f, h * 0.36f);
            batch.end();

            return;
        }

        shapes.rect(w * 0.56f, h * 0.08f,
                w * 0.42f, h * 0.83f);

        shapes.rect(w * 0.84f, h * 0.82f,
                w * 0.12f, h * 0.07f);

        drawButton(shapes, w, h, 0.59f, 0.68f);
        drawButton(shapes, w, h, 0.59f, 0.59f);
        drawButton(shapes, w, h, 0.59f, 0.50f);
        drawButton(shapes, w, h, 0.59f, 0.41f);
        drawButton(shapes, w, h, 0.59f, 0.32f);
        drawButton(shapes, w, h, 0.59f, 0.23f);
        drawButton(shapes, w, h, 0.59f, 0.14f);

        drawButton(shapes, w, h, 0.79f, 0.68f);
        drawButton(shapes, w, h, 0.79f, 0.59f);
        drawButton(shapes, w, h, 0.79f, 0.50f);
        drawButton(shapes, w, h, 0.79f, 0.41f);

        shapes.end();

        batch.begin();
        font.setColor(Color.WHITE);

        font.draw(batch, "VEHICLE LIGHTING",
                w * 0.59f, h * 0.87f);

        font.draw(batch, "PASSENGER SERVICE",
                w * 0.79f, h * 0.87f);

        font.draw(batch, "HEADLIGHTS",
                w * 0.60f, h * 0.72f);

        font.draw(batch, "LOW / HIGH",
                w * 0.60f, h * 0.63f);

        font.draw(batch, "AUXILIARY LIGHTS",
                w * 0.60f, h * 0.54f);

        font.draw(batch, "CABIN LIGHTS",
                w * 0.60f, h * 0.45f);

        font.draw(batch, "AMBIENT LIGHTS",
                w * 0.60f, h * 0.36f);

        font.draw(batch, "INTERIOR COLOUR",
                w * 0.60f, h * 0.27f);

        font.draw(batch, "DIM HEADLIGHTS",
                w * 0.60f, h * 0.18f);

        font.draw(batch, "ANNOUNCE MEAL",
                w * 0.80f, h * 0.72f);

        font.draw(batch, "ANNOUNCE CHAMPAGNE",
                w * 0.80f, h * 0.63f);

        font.draw(batch, "START SERVICE",
                w * 0.80f, h * 0.54f);

        font.draw(batch, "CANCEL SERVICE",
                w * 0.80f, h * 0.45f);

        font.draw(batch, "CLOSE",
                w * 0.86f, h * 0.865f);

        font.setColor(Color.YELLOW);
        font.draw(batch, message,
                w * 0.59f, h * 0.105f);

        if (vehicle != null) {

            PassengerServiceSystem service =
                    vehicle.getPassengerService();

            font.setColor(Color.WHITE);

            font.draw(batch,
                    "SERVICE: " + service.getServiceProgress() * 100f + "%",
                    w * 0.79f, h * 0.32f);

            font.draw(batch,
                    service.getServiceMessage(),
                    w * 0.79f, h * 0.25f);
        }

        batch.end();
    }

    private void drawButton(
            ShapeRenderer shapes,
            float w,
            float h,
            float x,
            float y) {

        shapes.rect(
                w * x,
                h * y,
                w * 0.18f,
                h * 0.075f);
    }

    private boolean inside(
            float x,
            float y,
            float bx,
            float by,
            float bw,
            float bh) {

        return x >= bx && x <= bx + bw
                && y >= by && y <= by + bh;
    }
}

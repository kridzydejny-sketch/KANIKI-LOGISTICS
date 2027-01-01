
package vehicle;

/**
 * KANIKI LOGISTICS
 * BUS LIGHTING CUSTOMIZATION
 *
 * Customizable interior and exterior bus lighting.
 * Java 8 compatible.
 *
 * This class stores lighting settings.
 * ITsMagic must apply the settings to actual 3D lights.
 */
public final class BusLightingCustomization {

    public static final int LIGHT_OFF = 0;
    public static final int LIGHT_LOW = 1;
    public static final int LIGHT_HIGH = 2;

    public static final int COLOR_WHITE = 0;
    public static final int COLOR_BLUE = 1;
    public static final int COLOR_RED = 2;
    public static final int COLOR_GREEN = 3;
    public static final int COLOR_PURPLE = 4;
    public static final int COLOR_CYAN = 5;
    public static final int COLOR_AMBER = 6;
    public static final int COLOR_PINK = 7;

    private boolean headlightsEnabled;
    private boolean auxiliaryLightsEnabled;
    private boolean fogLightsEnabled;

    private boolean cabinLightsEnabled;
    private boolean dashboardLightsEnabled;
    private boolean ceilingLightsEnabled;
    private boolean floorLightsEnabled;
    private boolean passengerAmbientLightsEnabled;

    private int headlightMode;
    private int interiorColor;

    private float headlightBrightness;
    private float auxiliaryBrightness;
    private float cabinBrightness;
    private float dashboardBrightness;
    private float ambientBrightness;

    private boolean passengerRequestedDimLights;

    public BusLightingCustomization() {
        headlightsEnabled = false;
        auxiliaryLightsEnabled = false;
        fogLightsEnabled = false;

        cabinLightsEnabled = false;
        dashboardLightsEnabled = false;
        ceilingLightsEnabled = false;
        floorLightsEnabled = false;
        passengerAmbientLightsEnabled = false;

        headlightMode = LIGHT_LOW;
        interiorColor = COLOR_BLUE;

        headlightBrightness = 0.65f;
        auxiliaryBrightness = 0.50f;
        cabinBrightness = 0.70f;
        dashboardBrightness = 0.45f;
        ambientBrightness = 0.40f;

        passengerRequestedDimLights = false;
    }

    // EXTERIOR LIGHTING

    public synchronized void setHeadlightsEnabled(boolean enabled) {
        headlightsEnabled = enabled;
    }

    public synchronized void setHeadlightMode(int mode) {
        if (mode < LIGHT_OFF || mode > LIGHT_HIGH) {
            return;
        }
        headlightMode = mode;
    }

    public synchronized void setHeadlightBrightness(float value) {
        headlightBrightness = clamp01(value);
    }

    public synchronized void setAuxiliaryLightsEnabled(boolean enabled) {
        auxiliaryLightsEnabled = enabled;
    }

    public synchronized void setAuxiliaryBrightness(float value) {
        auxiliaryBrightness = clamp01(value);
    }

    public synchronized void setFogLightsEnabled(boolean enabled) {
        fogLightsEnabled = enabled;
    }

    // INTERIOR LIGHTING

    public synchronized void setCabinLightsEnabled(boolean enabled) {
        cabinLightsEnabled = enabled;
    }

    public synchronized void setDashboardLightsEnabled(boolean enabled) {
        dashboardLightsEnabled = enabled;
    }

    public synchronized void setCeilingLightsEnabled(boolean enabled) {
        ceilingLightsEnabled = enabled;
    }

    public synchronized void setFloorLightsEnabled(boolean enabled) {
        floorLightsEnabled = enabled;
    }

    public synchronized void setPassengerAmbientLightsEnabled(
            boolean enabled) {
        passengerAmbientLightsEnabled = enabled;
    }

    public synchronized void setInteriorColor(int color) {
        if (color >= COLOR_WHITE && color <= COLOR_PINK) {
            interiorColor = color;
        }
    }

    public synchronized void setCabinBrightness(float value) {
        cabinBrightness = clamp01(value);
    }

    public synchronized void setDashboardBrightness(float value) {
        dashboardBrightness = clamp01(value);
    }

    public synchronized void setAmbientBrightness(float value) {
        ambientBrightness = clamp01(value);
    }

    // PASSENGER REQUESTS

    public synchronized void requestDimHeadlights() {
        passengerRequestedDimLights = true;
        headlightMode = LIGHT_LOW;
        headlightBrightness = Math.min(
                headlightBrightness, 0.45f);
    }

    public synchronized void requestInteriorLights() {
        cabinLightsEnabled = true;
    }

    public synchronized void clearPassengerLightingRequest() {
        passengerRequestedDimLights = false;
    }

    // READ SETTINGS FOR THE GAME ENGINE

    public synchronized boolean areHeadlightsEnabled() {
        return headlightsEnabled;
    }

    public synchronized boolean areAuxiliaryLightsEnabled() {
        return auxiliaryLightsEnabled;
    }

    public synchronized boolean areFogLightsEnabled() {
        return fogLightsEnabled;
    }

    public synchronized boolean areCabinLightsEnabled() {
        return cabinLightsEnabled;
    }

    public synchronized boolean areDashboardLightsEnabled() {
        return dashboardLightsEnabled;
    }

    public synchronized boolean areCeilingLightsEnabled() {
        return ceilingLightsEnabled;
    }

    public synchronized boolean areFloorLightsEnabled() {
        return floorLightsEnabled;
    }

    public synchronized boolean arePassengerAmbientLightsEnabled() {
        return passengerAmbientLightsEnabled;
    }

    public synchronized boolean hasPassengerRequestedDimLights() {
        return passengerRequestedDimLights;
    }

    public synchronized int getHeadlightMode() {
        return headlightMode;
    }

    public synchronized int getInteriorColor() {
        return interiorColor;
    }

    public synchronized float getHeadlightBrightness() {
        return headlightsEnabled ? headlightBrightness : 0.0f;
    }

    public synchronized float getAuxiliaryBrightness() {
        return auxiliaryLightsEnabled ? auxiliaryBrightness : 0.0f;
    }

    public synchronized float getCabinBrightness() {
        return cabinLightsEnabled ? cabinBrightness : 0.0f;
    }

    public synchronized float getDashboardBrightness() {
        return dashboardLightsEnabled ? dashboardBrightness : 0.0f;
    }

    public synchronized float getAmbientBrightness() {
        return passengerAmbientLightsEnabled
                ? ambientBrightness : 0.0f;
    }

    /**
     * Returns RGB color channels as normalized values.
     * The ITsMagic adapter can use these to configure
     * actual interior light components.
     */
    public synchronized float[] getInteriorRgb() {
        switch (interiorColor) {
            case COLOR_WHITE:
                return new float[] {1.0f, 1.0f, 1.0f};
            case COLOR_BLUE:
                return new float[] {0.15f, 0.35f, 1.0f};
            case COLOR_RED:
                return new float[] {1.0f, 0.08f, 0.08f};
            case COLOR_GREEN:
                return new float[] {0.10f, 1.0f, 0.25f};
            case COLOR_PURPLE:
                return new float[] {0.65f, 0.15f, 1.0f};
            case COLOR_CYAN:
                return new float[] {0.05f, 0.90f, 1.0f};
            case COLOR_AMBER:
                return new float[] {1.0f, 0.50f, 0.05f};
            case COLOR_PINK:
                return new float[] {1.0f, 0.20f, 0.55f};
            default:
                return new float[] {1.0f, 1.0f, 1.0f};
        }
    }

    public synchronized void resetToFactorySettings() {
        headlightsEnabled = false;
        auxiliaryLightsEnabled = false;
        fogLightsEnabled = false;

        cabinLightsEnabled = false;
        dashboardLightsEnabled = false;
        ceilingLightsEnabled = false;
        floorLightsEnabled = false;
        passengerAmbientLightsEnabled = false;

        headlightMode = LIGHT_LOW;
        interiorColor = COLOR_BLUE;

        headlightBrightness = 0.65f;
        auxiliaryBrightness = 0.50f;
        cabinBrightness = 0.70f;
        dashboardBrightness = 0.45f;
        ambientBrightness = 0.40f;

        passengerRequestedDimLights = false;
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}

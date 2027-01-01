
package world;

/**
 * KANIKI LOGISTICS
 * Road and Weather Environment System
 * Java 8 compatible.
 *
 * Logical simulation only.
 * A future engine adapter must connect these values
 * to actual 3D roads, tyres, vehicle materials and effects.
 */
public class RoadEnvironmentSystem {

    public enum Weather {
        SUNNY,
        CLOUDY,
        LIGHT_RAIN,
        HEAVY_RAIN,
        FOG
    }

    public enum Surface {
        ASPHALT,
        GRAVEL,
        DIRT,
        MUD
    }

    private Weather weather = Weather.SUNNY;
    private Surface surface = Surface.ASPHALT;

    private float dirtLevel = 0f;
    private float mudLevel = 0f;
    private float dustLevel = 0f;

    private float tyreGrip = 1f;
    private float visibility = 1f;

    private double distanceTravelledKm = 0;

    public void setWeather(Weather value) {
        if (value != null) {
            weather = value;
            updateEnvironmentEffects();
        }
    }

    public void setSurface(Surface value) {
        if (value != null) {
            surface = value;
            updateEnvironmentEffects();
        }
    }

    public void update(float speedKmh, float deltaSeconds) {
        if (deltaSeconds <= 0f) return;

        float speed = Math.max(0f, speedKmh);
        float hours = deltaSeconds / 3600f;

        distanceTravelledKm += speed * hours;

        float movement = Math.min(speed / 100f, 1.5f);
        float timeFactor = deltaSeconds / 60f;

        switch (surface) {
            case ASPHALT:
                if (weather == Weather.HEAVY_RAIN) {
                    dirtLevel += 0.012f * movement * timeFactor;
                } else if (weather == Weather.LIGHT_RAIN) {
                    dirtLevel += 0.006f * movement * timeFactor;
                }
                break;

            case GRAVEL:
                dustLevel += 0.20f * movement * timeFactor;
                dirtLevel += 0.035f * movement * timeFactor;
                break;

            case DIRT:
                dustLevel += 0.28f * movement * timeFactor;
                dirtLevel += 0.045f * movement * timeFactor;

                if (weather == Weather.LIGHT_RAIN ||
                    weather == Weather.HEAVY_RAIN) {
                    mudLevel += 0.035f * movement * timeFactor;
                }
                break;

            case MUD:
                mudLevel += 0.12f * movement * timeFactor;
                dirtLevel += 0.025f * movement * timeFactor;
                break;
        }

        if (weather == Weather.HEAVY_RAIN &&
            surface != Surface.ASPHALT) {
            mudLevel += 0.025f * movement * timeFactor;
        }

        clampLevels();
        updateEnvironmentEffects();
    }

    private void updateEnvironmentEffects() {
        tyreGrip = 1f;
        visibility = 1f;

        if (surface == Surface.GRAVEL) {
            tyreGrip -= 0.12f;
        } else if (surface == Surface.DIRT) {
            tyreGrip -= 0.18f;
        } else if (surface == Surface.MUD) {
            tyreGrip -= 0.40f;
        }

        if (weather == Weather.LIGHT_RAIN) {
            tyreGrip -= 0.15f;
            visibility -= 0.15f;
        } else if (weather == Weather.HEAVY_RAIN) {
            tyreGrip -= 0.30f;
            visibility -= 0.35f;
        } else if (weather == Weather.FOG) {
            visibility -= 0.65f;
        }

        if (weather == Weather.HEAVY_RAIN &&
            surface == Surface.MUD) {
            tyreGrip -= 0.15f;
        }

        tyreGrip = clamp(tyreGrip, 0.20f, 1f);
        visibility = clamp(visibility, 0.15f, 1f);
    }

    public void washVehicle() {
        dirtLevel = 0f;
        mudLevel = 0f;
        dustLevel = 0f;
    }

    private void clampLevels() {
        dirtLevel = clamp(dirtLevel, 0f, 100f);
        mudLevel = clamp(mudLevel, 0f, 100f);
        dustLevel = clamp(dustLevel, 0f, 100f);
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public Weather getWeather() {
        return weather;
    }

    public Surface getSurface() {
        return surface;
    }

    public float getDirtLevel() {
        return dirtLevel;
    }

    public float getMudLevel() {
        return mudLevel;
    }

    public float getDustLevel() {
        return dustLevel;
    }

    public float getTotalDirtiness() {
        return clamp(dirtLevel + mudLevel + dustLevel, 0f, 100f);
    }

    public float getTyreGrip() {
        return tyreGrip;
    }

    public float getVisibility() {
        return visibility;
    }

    public double getDistanceTravelledKm() {
        return distanceTravelledKm;
    }
}

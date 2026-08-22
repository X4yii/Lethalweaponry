package com.x4yi.lethalweaponry.client.event;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.x4yi.lethalweaponry.client.particle.ParticleBloodPact;
import com.x4yi.lethalweaponry.client.render.TetherRenderer;
public class ClientStateManager {
    public static final List<ParticleBloodPact> bloodParticles = new ArrayList<>();
    public static final Map<Integer, TetherRenderer> tethers = new HashMap<>();
    public static int chainBladeDashTicks = 0;
    public static float chainBladeDashSpeed = 0.6f;
    public static void clearAll() {
        bloodParticles.clear();
        tethers.clear();
        chainBladeDashTicks = 0;
    }
}
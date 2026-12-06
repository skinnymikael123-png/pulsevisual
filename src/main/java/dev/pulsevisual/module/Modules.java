package dev.pulsevisual.module;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
	public static final List<Module> ALL = new ArrayList<>();

	// HUD
	public static final Module WATERMARK = reg("Watermark", "HUD", true);
	public static final Module ARRAYLIST = reg("ArrayList", "HUD", true);
	public static final Module COORDS = reg("Coordinates", "HUD", true);
	public static final Module FPS = reg("FPS", "HUD", true);
	// Combat visuals
	public static final Module CROSSHAIR = reg("Crosshair", "Visual", true);
	public static final Module SWING = reg("SwingAnimation", "Animation", true);
	public static final Module SLOW_SWING = reg("SlowSwing", "Animation", false);
	// Particles
	public static final Module HIT_PARTICLES = reg("HitParticles", "Particles", true);
	public static final Module STEP_TRAIL = reg("StepTrail", "Particles", false);
	// World
	public static final Module FULLBRIGHT = reg("Fullbright", "World", false);
	public static final Module CLEAR_WEATHER = reg("ClearWeather", "World", false);

	private Modules() {}

	private static Module reg(String name, String category, boolean def) {
		Module m = new Module(name, category, def);
		ALL.add(m);
		return m;
	}

	public static Module find(String name) {
		for (Module m : ALL) {
			if (m.name.equalsIgnoreCase(name)) return m;
		}
		return null;
	}

	public static List<String> names() {
		List<String> out = new ArrayList<>();
		for (Module m : ALL) out.add(m.name);
		return out;
	}
}

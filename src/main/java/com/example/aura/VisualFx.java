package com.example.aura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

/**
 * Client-side particle visuals: wings behind the back and shooting stars.
 * (Sky, moon, stars and fog are done by EnvironmentAttributeProbeMixin.)
 * Nothing here touches the camera, so there is no screen shake.
 */
public final class VisualFx {

	private static final int FEATHERS = 6;

	private VisualFx() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		ClientLevel level = mc.level;
		if (p == null || level == null || mc.isPaused() || p.isSpectator()) return;
		RandomSource r = p.getRandom();

		if (AuraClient.wings) wings(level, p, r);
		if (AuraClient.stars) shootingStar(level, p, r);
	}

	/** Filled white wings: feathers fan out from the shoulder blades, slowly flapping. */
	private static void wings(ClientLevel level, LocalPlayer p, RandomSource r) {
		double yaw = Math.toRadians(p.yBodyRot);
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double rx = -Math.cos(yaw);
		double rz = -Math.sin(yaw);

		double flap = Math.sin(p.tickCount * 0.12) * Math.toRadians(12.0);
		double baseY = p.getY() + (p.isCrouching() ? 1.1 : 1.35);

		for (int side = -1; side <= 1; side += 2) {
			for (int n = 0; n < 9; n++) {
				int k = r.nextInt(FEATHERS);
				// feather k points up-and-out; k = 0 is the top one, k = 5 the lowest
				double theta = Math.toRadians(15.0 + k * 17.0) + flap;
				double maxLen = 1.9 - k * 0.2;
				double len = maxLen * (0.15 + 0.85 * r.nextDouble());
				double out = Math.sin(theta) * len;
				double up = Math.cos(theta) * len * 0.95;
				double back = 0.16 + len * 0.22;

				double x = p.getX() + rx * side * (0.14 + out) - fx * back;
				double z = p.getZ() + rz * side * (0.14 + out) - fz * back;
				double y = baseY + up;
				level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0, 0.0, 0.0);
			}
		}
	}

	/** Every now and then a bright streak crosses the sky above the player. */
	private static void shootingStar(ClientLevel level, LocalPlayer p, RandomSource r) {
		if (r.nextInt(240) != 0) return;
		double ang = r.nextDouble() * Math.PI * 2.0;
		double d = 12.0 + r.nextDouble() * 10.0;
		double sx = p.getX() + Math.cos(ang) * d;
		double sz = p.getZ() + Math.sin(ang) * d;
		double sy = p.getY() + 18.0 + r.nextDouble() * 8.0;

		double dirAng = ang + Math.PI / 2.0 + (r.nextDouble() - 0.5);
		double dx = Math.cos(dirAng);
		double dz = Math.sin(dirAng);
		double dy = -0.35;

		for (int i = 0; i < 24; i++) {
			double t = i * 0.7;
			level.addParticle(ParticleTypes.END_ROD,
					sx + dx * t, sy + dy * t, sz + dz * t,
					dx * 0.35, dy * 0.35, dz * 0.35);
		}
	}
}

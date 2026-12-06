package dev.pulsevisual.fx;

import dev.pulsevisual.module.Modules;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.random.Random;

public final class Effects {
	private static final Random RNG = Random.create();
	private static boolean fullbrightWasOn;

	private Effects() {}

	public static void init() {
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient() && Modules.HIT_PARTICLES.isEnabled() && world instanceof ClientWorld cw) {
				spawnHit(cw, entity);
			}
			return ActionResult.PASS;
		});
		ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);
	}

	private static void spawnHit(ClientWorld world, Entity target) {
		double x = target.getX();
		double y = target.getBodyY(0.5);
		double z = target.getZ();

		for (int i = 0; i < 14; i++) {
			double vx = (RNG.nextDouble() - 0.5) * 0.5;
			double vy = (RNG.nextDouble() - 0.2) * 0.4;
			double vz = (RNG.nextDouble() - 0.5) * 0.5;
			world.addParticleClient(ParticleTypes.END_ROD, x, y, z, vx, vy, vz);
		}
		for (int i = 0; i < 10; i++) {
			double vx = (RNG.nextDouble() - 0.5) * 0.7;
			double vy = RNG.nextDouble() * 0.5;
			double vz = (RNG.nextDouble() - 0.5) * 0.7;
			world.addParticleClient(new DustParticleEffect(i % 2 == 0 ? 0x8A5CFF : 0x4DE3FF, 1.2f), x, y, z, vx, vy, vz);
		}
		for (int i = 0; i < 6; i++) {
			world.addParticleClient(ParticleTypes.CRIT, x, y, z,
				(RNG.nextDouble() - 0.5) * 0.8, RNG.nextDouble() * 0.6, (RNG.nextDouble() - 0.5) * 0.8);
		}
	}

	private static void tick(MinecraftClient mc) {
		ClientPlayerEntity player = mc.player;
		ClientWorld world = mc.world;
		if (player == null || world == null) return;

		if (Modules.STEP_TRAIL.isEnabled()
			&& player.isOnGround()
			&& player.getVelocity().horizontalLengthSquared() > 0.003) {
			for (int i = 0; i < 2; i++) {
				double ox = (RNG.nextDouble() - 0.5) * 0.4;
				double oz = (RNG.nextDouble() - 0.5) * 0.4;
				int color = ((player.age + i) % 6 < 3) ? 0x8A5CFF : 0x4DE3FF;
				world.addParticleClient(new DustParticleEffect(color, 1.0f),
					player.getX() + ox, player.getY() + 0.05, player.getZ() + oz, 0, 0.01, 0);
			}
		}

		if (Modules.FULLBRIGHT.isEnabled()) {
			StatusEffectInstance cur = player.getStatusEffect(StatusEffects.NIGHT_VISION);
			if (cur == null || cur.getDuration() < 400) {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0, false, false, false));
			}
			fullbrightWasOn = true;
		} else if (fullbrightWasOn) {
			player.removeStatusEffect(StatusEffects.NIGHT_VISION);
			fullbrightWasOn = false;
		}
	}
}

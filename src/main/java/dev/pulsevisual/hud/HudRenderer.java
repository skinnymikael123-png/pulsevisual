package dev.pulsevisual.hud;

import dev.pulsevisual.module.Module;
import dev.pulsevisual.module.Modules;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HudRenderer {
	private static final int BG = 0xB0101018;
	private static final int TEXT = 0xFFE6E6F0;
	private static final int COLOR_A = 0xFF8A5CFF; // purple
	private static final int COLOR_B = 0xFF4DE3FF; // cyan
	private static float gap = 3f;

	private HudRenderer() {}

	public static void init() {
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.MISC_OVERLAYS,
			Identifier.of("pulsevisual", "hud"),
			HudRenderer::render);

		// Hide the vanilla crosshair while our own is enabled.
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (ctx, tick) -> {
			if (Modules.CROSSHAIR.isEnabled()) return;
			original.render(ctx, tick);
		});
	}

	/** Animated purple <-> cyan accent colour. */
	public static int accent(float offset) {
		float time = (System.currentTimeMillis() % 4000L) / 4000f;
		float t = (MathHelper.sin((time + offset) * MathHelper.TAU) + 1f) / 2f;
		return lerp(COLOR_A, COLOR_B, t);
	}

	private static int lerp(int a, int b, float t) {
		int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
		int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	private static void render(DrawContext ctx, RenderTickCounter tick) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) return;
		TextRenderer tr = mc.textRenderer;
		int w = ctx.getScaledWindowWidth();
		int h = ctx.getScaledWindowHeight();

		if (Modules.WATERMARK.isEnabled()) drawWatermark(ctx, tr, mc);
		drawInfo(ctx, tr, mc);
		if (Modules.ARRAYLIST.isEnabled()) drawArrayList(ctx, tr, w);
		if (Modules.CROSSHAIR.isEnabled()) drawCrosshair(ctx, mc, w, h);
	}

	private static void drawWatermark(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
		String brand = "Pulse";
		String rest = " | " + mc.player.getName().getString();
		int x = 4, y = 4;
		int bw = tr.getWidth(brand) + tr.getWidth(rest) + 10;

		ctx.fill(x, y, x + bw, y + 14, BG);
		for (int i = 0; i < bw; i++) {
			ctx.fill(x + i, y, x + i + 1, y + 1, accent(i / (float) bw));
		}
		int cx = x + 5;
		for (int i = 0; i < brand.length(); i++) {
			String c = String.valueOf(brand.charAt(i));
			ctx.drawTextWithShadow(tr, c, cx, y + 4, accent(i * 0.12f));
			cx += tr.getWidth(c);
		}
		ctx.drawTextWithShadow(tr, rest, cx, y + 4, TEXT);
	}

	private static void drawInfo(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
		List<String> lines = new ArrayList<>();
		if (Modules.COORDS.isEnabled()) {
			lines.add(String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
				mc.player.getX(), mc.player.getY(), mc.player.getZ()));
		}
		if (Modules.FPS.isEnabled()) {
			lines.add("FPS  " + mc.getCurrentFps());
		}
		if (lines.isEmpty()) return;

		int x = 4;
		int y = Modules.WATERMARK.isEnabled() ? 22 : 4;
		int bw = 0;
		for (String s : lines) bw = Math.max(bw, tr.getWidth(s));
		bw += 10;
		int bh = lines.size() * 11 + 3;

		ctx.fill(x, y, x + bw, y + bh, BG);
		ctx.fill(x, y, x + 1, y + bh, accent(0f));
		int ty = y + 3;
		for (String s : lines) {
			ctx.drawTextWithShadow(tr, s, x + 5, ty, TEXT);
			ty += 11;
		}
	}

	private static void drawArrayList(DrawContext ctx, TextRenderer tr, int w) {
		List<Module> active = new ArrayList<>();
		for (Module m : Modules.ALL) {
			if (m.isEnabled()) active.add(m);
		}
		active.sort((a, b) -> Integer.compare(tr.getWidth(b.name), tr.getWidth(a.name)));

		int y = 4;
		int i = 0;
		for (Module m : active) {
			int tw = tr.getWidth(m.name);
			int left = w - 2 - tw - 7;
			int color = accent(i * 0.08f);
			ctx.fill(left, y, w - 2, y + 11, BG);
			ctx.fill(w - 2, y, w, y + 11, color);
			ctx.drawTextWithShadow(tr, m.name, left + 3, y + 2, color);
			y += 11;
			i++;
		}
	}

	private static void drawCrosshair(DrawContext ctx, MinecraftClient mc, int w, int h) {
		int cx = w / 2;
		int cy = h / 2;

		boolean moving = mc.player.getVelocity().horizontalLengthSquared() > 0.003;
		float cooldown = mc.player.getAttackCooldownProgress(0f);
		float target = 3f + (moving ? 2f : 0f) + (1f - cooldown) * 4f;
		gap += (target - gap) * 0.25f;

		int g = Math.round(gap);
		int len = 5;
		int color = mc.targetedEntity != null ? 0xFFFF4D4D : accent(0f);
		int outline = 0xAA000000;

		arm(ctx, cx - g - len, cy, cx - g, cy + 1, color, outline);
		arm(ctx, cx + g + 1, cy, cx + g + 1 + len, cy + 1, color, outline);
		arm(ctx, cx, cy - g - len, cx + 1, cy - g, color, outline);
		arm(ctx, cx, cy + g + 1, cx + 1, cy + g + 1 + len, color, outline);
		ctx.fill(cx, cy, cx + 1, cy + 1, color);
	}

	private static void arm(DrawContext ctx, int x1, int y1, int x2, int y2, int color, int outline) {
		ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, outline);
		ctx.fill(x1, y1, x2, y2, color);
	}
}

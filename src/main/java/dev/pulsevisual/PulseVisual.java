package dev.pulsevisual;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.pulsevisual.fx.Effects;
import dev.pulsevisual.hud.HudRenderer;
import dev.pulsevisual.module.Config;
import dev.pulsevisual.module.Module;
import dev.pulsevisual.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class PulseVisual implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Config.load();
		HudRenderer.init();
		Effects.init();
		registerCommands();
	}

	private static void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommandManager.literal("pulse")
				.then(ClientCommandManager.literal("list").executes(ctx -> {
					for (Module m : Modules.ALL) {
						ctx.getSource().sendFeedback(Text.literal(
							(m.isEnabled() ? "\u00a7a[ON]  " : "\u00a77[OFF] ") + "\u00a7f" + m.name + " \u00a78(" + m.category + ")"));
					}
					return 1;
				}))
				.then(ClientCommandManager.literal("toggle")
					.then(ClientCommandManager.argument("module", StringArgumentType.word())
						.suggests((c, b) -> CommandSource.suggestMatching(Modules.names(), b))
						.executes(ctx -> {
							String name = StringArgumentType.getString(ctx, "module");
							Module m = Modules.find(name);
							if (m == null) {
								ctx.getSource().sendFeedback(Text.literal("\u00a7cUnknown module: " + name));
								return 0;
							}
							m.toggle();
							ctx.getSource().sendFeedback(Text.literal(
								"\u00a7f" + m.name + ": " + (m.isEnabled() ? "\u00a7aON" : "\u00a7cOFF")));
							return 1;
						})))));
	}
}

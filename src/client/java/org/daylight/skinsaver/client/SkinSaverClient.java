package org.daylight.skinsaver.client;

import io.github.notenoughupdates.moulconfig.common.IMinecraft;
import io.github.notenoughupdates.moulconfig.managed.ManagedConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.daylight.skinsaver.SkinSaver;
import org.daylight.skinsaver.client.commands.SkinSaverCommands;
import org.daylight.skinsaver.client.config.SkinSaverConfig;
import org.daylight.skinsaver.client.keybinds.ModKeyBindings;
import org.daylight.skinsaver.client.data.PlayerCache;
import org.daylight.skinsaver.client.ui.SkinSaverScreen;

import java.io.File;

public class SkinSaverClient implements ClientModInitializer {
	private static final Logger log = LogManager.getLogger(SkinSaver.MOD_ID);
	private static final Minecraft mc = Minecraft.getInstance();
	private static ManagedConfig<SkinSaverConfig> managedConfig;

	private static final PlayerCache PLAYER_CACHE = new PlayerCache();

	@Override
	public void onInitializeClient() {
		loadConfig();
		ModKeyBindings.register();
		SkinSaverCommands.register();
		registerEvents();

//		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(SkinSaver.MOD_ID, "overlay1"), (graphics, deltaTracker) -> {
//			if(client.screen instanceof EditHudScreen) return;
//			COMMISSION_OVERLAY.render(graphics, 0, 0, deltaTracker.getGameTimeDeltaPartialTick(false));
//		});
	}

	private void registerEvents() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			PLAYER_CACHE.clear();
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level != null && client.level.getGameTime() % 40 == 0) { // 40 тиков = 2 сек
				PLAYER_CACHE.update(client.level.players());
				if(mc.screen instanceof SkinSaverScreen skinSaverScreen) skinSaverScreen.refreshList();
			}
		});
	}

	public static PlayerCache getPlayerCache() {
		return PLAYER_CACHE;
	}

	public static void openConfigScreen() {
		Minecraft.getInstance().execute(() -> {
			IMinecraft.INSTANCE.openWrappedScreen(managedConfig.getEditor());
		});
	}

	public static void openEditUiScreen() {
		Minecraft.getInstance().execute(() -> {
			Minecraft client = Minecraft.getInstance();
			if (client.screen instanceof KeyBindsScreen) return;

//			EditHudScreen editHudScreen = new EditHudScreen(Minecraft.getInstance().screen);
//			client.setScreen(editHudScreen);
		});
	}

	private void loadConfig() {
		File configFile = new File("config/skinsaver.json");
		managedConfig = ManagedConfig.create(configFile, SkinSaverConfig.class);
	}

	public static SkinSaverConfig getConfig() {
		return managedConfig.getInstance();
	}
}

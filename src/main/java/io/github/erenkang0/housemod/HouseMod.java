package io.github.erenkang0.housemod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for House Mod.
 *
 * <p>The mod is entirely server-side: it hooks into Fabric's command
 * registration event and adds the {@code /house} command. Because all of the
 * work happens through commands and vanilla blocks, the mod needs no custom
 * items, models, or textures and runs on both single-player worlds and
 * dedicated servers.</p>
 */
public class HouseMod implements ModInitializer {
	public static final String MOD_ID = "housemod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.initialize();
		WandHandler.register();

		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> HouseCommand.register(dispatcher));

		LOGGER.info("House Mod loaded — /house to build, /house wand for the Builder's Wand.");
	}
}

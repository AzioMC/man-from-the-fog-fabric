package dev.azio.man;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric 1.21.11 rebuild of "The Man From The Fog" by M Productions (MIT).
 * Models, textures and sounds are from the original mod; the code is a fresh rewrite of its mechanics.
 */
public class ManMod implements ModInitializer {
	public static final String MODID = "man";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	@Override
	public void onInitialize() {
		ManConfig.load();
		ManSounds.init();
		ManEntities.init();

		ServerTickEvents.END_SERVER_TICK.register(ManDirector::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ManCommands.register(dispatcher));

		// jumpscare sound when the chasing Man kills a player
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player && source.getEntity() instanceof AggressiveManEntity) {
				player.level().playSound(null, player.blockPosition(), ManSounds.JUMPSCARE, SoundSource.HOSTILE, 1.0F, 1.0F);
			}
		});
	}
}

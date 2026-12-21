package dev.azio.man;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Settings, saved to config/man_from_the_fog.json. Same options as the original mod where they apply. */
public class ManConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ManConfig instance = new ManConfig();

	/** enable spawning of the man */
	public boolean enableSpawning = true;
	/** minimum / maximum ticks between spawns (while a player is on the surface) */
	public double minSpawnRate = 5000;
	public double maxSpawnRate = 20000;
	/** ticks until the man gets closer when not looked at / until he starts chasing */
	public double stage1SpawnRate = 600;
	public double stage2SpawnRate = 900;
	/** min / max ticks a chase lasts before he vanishes */
	public double minChaseDuration = 400;
	public double maxChaseDuration = 1000;
	/** a player closer than this (blocks) makes the stalking man vanish */
	public double vanishDistance = 30;
	public boolean spawnAtDay = true;
	/** which dimensions he can appear in */
	public boolean spawnInOverworld = true;
	public boolean spawnInNether = true;
	public boolean spawnInEnd = true;
	public boolean spawnInOtherDimensions = true;
	public boolean climbing = true;
	public boolean darknessEffect = true;
	public double darknessEffectDuration = 150;
	/** break doors and glass while chasing */
	public boolean breakBlocks = true;
	/** max hardness of blocks he breaks, -1 disables */
	public double blockHardness = 2.0;
	/** max hardness when he has lost sight of the player */
	public double blockHardnessSearch = 5.0;
	/** ticks he needs per block */
	public double blockBreakTimer = 10;
	public boolean lightnings = true;
	public boolean spawnSounds = true;
	/** if true, looking at the man always makes him chase (no 50% chance to vanish) */
	public boolean oldStalkMechanic = false;

	public static ManConfig get() {
		return instance;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("man_from_the_fog.json");
		try {
			if (Files.exists(path)) {
				ManConfig loaded = GSON.fromJson(Files.readString(path), ManConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
			Files.writeString(path, GSON.toJson(instance));
		} catch (IOException | RuntimeException e) {
			ManMod.LOGGER.warn("Could not read/write man_from_the_fog.json, using defaults", e);
		}
	}
}

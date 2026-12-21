package dev.azio.man;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Drives the whole encounter, per player:
 * spawn timer -> stalker appears far away -> (not looked at) gets closer after stage 1 ->
 * starts chasing after stage 2. Looking at him: 50% he vanishes, 50% he starts chasing.
 */
public final class ManDirector {
	private static final Map<UUID, PlayerState> STATES = new HashMap<>();

	private static final class PlayerState {
		int spawnTimer;
		int resetAt = -1;
		int ring;
		int cacheAge = 99;
		List<StalkerManEntity> stalkers = new ArrayList<>();
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
				continue;
			}
			ServerLevel level = (ServerLevel) player.level();
			if (!dimensionAllowed(level)) {
				continue;
			}
			tickPlayer(level, player);
		}
	}

	private static void tickPlayer(ServerLevel level, ServerPlayer player) {
		ManConfig c = ManConfig.get();
		PlayerState st = STATES.computeIfAbsent(player.getUUID(), k -> new PlayerState());
		if (st.resetAt < 0) {
			st.resetAt = rollReset(c);
		}

		if (++st.cacheAge >= 5) {
			st.cacheAge = 0;
			st.stalkers = new ArrayList<>(level.getEntitiesOfClass(StalkerManEntity.class,
					AABB.ofSize(player.position(), 400, 400, 400)));
		}
		st.stalkers.removeIf(Entity::isRemoved);

		// in the Overworld the spawn timer only runs on the surface; in other dimensions it always runs
		boolean outdoors = level.dimension() != Level.OVERWORLD
				|| player.getY() + 2 >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.getBlockX(), player.getBlockZ());
		if (outdoors) {
			st.spawnTimer++;
		}
		if (st.spawnTimer >= st.resetAt) {
			st.spawnTimer = 0;
			st.resetAt = rollReset(c);
			trySpawnNaturally(level, player, c);
			st.cacheAge = 99;
		}

		if (st.stalkers.isEmpty()) {
			st.ring = 0;
			return;
		}
		if (!c.oldStalkMechanic) {
			st.ring++;
		}

		for (StalkerManEntity stalker : new ArrayList<>(st.stalkers)) {
			if (isLookingAt(player, stalker)) {
				onSpotted(level, player, stalker, st, c);
				return;
			}
		}

		StalkerManEntity nearest = nearest(st.stalkers, player);
		if (nearest == null) {
			return;
		}
		if (st.ring == (int) c.stage1SpawnRate) {
			nearest.discard();
			spawnStalkerAround(level, player, 35, 40);
			if (c.spawnSounds) {
				spawnSound(level, player);
			}
			st.cacheAge = 99;
		} else if (st.ring >= (int) c.stage2SpawnRate) {
			convertToChaser(level, player, nearest, c);
			st.ring = 0;
			st.cacheAge = 99;
		} else if (st.ring > 0 && st.ring % 300 == 0) {
			whisper(level, player);
		}
	}

	private static void onSpotted(ServerLevel level, ServerPlayer player, StalkerManEntity stalker, PlayerState st, ManConfig c) {
		st.ring = 0;
		st.cacheAge = 99;
		if (c.oldStalkMechanic || ThreadLocalRandom.current().nextBoolean()) {
			level.playSound(null, player.blockPosition(), ManSounds.LOOK, SoundSource.HOSTILE, 1.0F, 1.0F);
			convertToChaser(level, player, stalker, c);
		} else {
			level.sendParticles(ParticleTypes.LARGE_SMOKE, stalker.getX(), stalker.getY(), stalker.getZ(), 10, 0.0, 2.0, 0.0, 0.5);
			stalker.discard();
		}
	}

	private static boolean isLookingAt(ServerPlayer player, StalkerManEntity stalker) {
		Vec3 toMan = stalker.getEyePosition().subtract(player.getEyePosition());
		double dist = toMan.length();
		if (dist > 100.0 || dist < 0.5) {
			return false;
		}
		double dot = player.getViewVector(1.0F).dot(toMan.scale(1.0 / dist));
		double limit = Math.cos(Math.atan2(1.0, dist));
		return dot > limit && player.hasLineOfSight(stalker);
	}

	private static void convertToChaser(ServerLevel level, ServerPlayer player, StalkerManEntity stalker, ManConfig c) {
		AggressiveManEntity chaser = spawn(level, ManEntities.AGGRESSIVE, stalker.getX(), stalker.getY(), stalker.getZ(), stalker.getYRot());
		stalker.discard();
		if (chaser != null) {
			chaser.setTarget(player);
		}
		if (c.darknessEffect) {
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, (int) c.darknessEffectDuration, 1, false, false));
		}
	}

	private static void trySpawnNaturally(ServerLevel level, ServerPlayer player, ManConfig c) {
		if (!c.enableSpawning) {
			return;
		}
		if (!c.spawnAtDay && level.dimension() == Level.OVERWORLD && !isNight(level)) {
			return;
		}
		AABB box = AABB.ofSize(player.position(), 400, 400, 400);
		if (!level.getEntitiesOfClass(StalkerManEntity.class, box).isEmpty()
				|| !level.getEntitiesOfClass(AggressiveManEntity.class, box).isEmpty()) {
			return;
		}
		if (spawnStalkerAround(level, player, 35, 99) != null) {
			if (c.spawnSounds) {
				spawnSound(level, player);
			}
		}
	}

	private static boolean dimensionAllowed(ServerLevel level) {
		ManConfig c = ManConfig.get();
		if (level.dimension() == Level.OVERWORLD) {
			return c.spawnInOverworld;
		}
		if (level.dimension() == Level.NETHER) {
			return c.spawnInNether;
		}
		if (level.dimension() == Level.END) {
			return c.spawnInEnd;
		}
		return c.spawnInOtherDimensions;
	}

	/** A spot where the Man can stand: solid ground below, 3 blocks of headroom. Works under roofs (Nether) and in caves. */
	private static int findStandY(ServerLevel level, int x, int z, int refY) {
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (Math.abs(top - refY) <= 48 && isStandable(level, x, top, z)) {
			return top;
		}
		int highest = Math.min(level.getMaxY() - 4, refY + 16);
		int lowest = Math.max(level.getMinY() + 1, refY - 32);
		for (int y = highest; y >= lowest; y--) {
			if (isStandable(level, x, y, z)) {
				return y;
			}
		}
		return Integer.MIN_VALUE;
	}

	private static boolean isStandable(ServerLevel level, int x, int y, int z) {
		BlockPos feet = new BlockPos(x, y, z);
		return level.getBlockState(feet.below()).isSolid()
				&& level.getFluidState(feet.below()).isEmpty()
				&& !level.getBlockState(feet).blocksMotion()
				&& !level.getBlockState(feet.above()).blocksMotion()
				&& !level.getBlockState(feet.above(2)).blocksMotion();
	}

	private static boolean isNight(ServerLevel level) {
		long t = level.getDayTime() % 24000L;
		return t >= 13000L && t < 23000L;
	}

	/** Spawns the standing Man 'minDist'..'maxDist' blocks from the player, on the surface, facing the player. */
	public static StalkerManEntity spawnStalkerAround(ServerLevel level, ServerPlayer player, double minDist, double maxDist) {
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		for (int attempt = 0; attempt < 16; attempt++) {
			double angle = rnd.nextDouble() * Math.PI * 2.0;
			double dist = minDist + rnd.nextDouble() * (maxDist - minDist);
			int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
			int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
			if (!level.hasChunk(x >> 4, z >> 4)) {
				continue;
			}
			int y = findStandY(level, x, z, player.getBlockY());
			if (y == Integer.MIN_VALUE) {
				continue;
			}
			float yaw = (float) Math.toDegrees(Math.atan2(-(player.getX() - (x + 0.5)), player.getZ() - (z + 0.5)));
			StalkerManEntity man = spawn(level, ManEntities.STALKER, x + 0.5, y, z + 0.5, yaw);
			if (man != null) {
				return man;
			}
		}
		return null;
	}

	/** Spawns a chasing Man near the player already hunting them (used by /man chase). */
	public static AggressiveManEntity spawnChaserAround(ServerLevel level, ServerPlayer player, double dist) {
		double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
		int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
		int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
		if (!level.hasChunk(x >> 4, z >> 4)) {
			return null;
		}
		int y = findStandY(level, x, z, player.getBlockY());
		if (y == Integer.MIN_VALUE) {
			return null;
		}
		AggressiveManEntity man = spawn(level, ManEntities.AGGRESSIVE, x + 0.5, y, z + 0.5, 0.0F);
		if (man != null) {
			man.setTarget(player);
		}
		return man;
	}

	private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z, float yaw) {
		T entity = type.create(level, EntitySpawnReason.MOB_SUMMONED);
		if (entity == null) {
			return null;
		}
		entity.setPos(x, y, z);
		entity.setYRot(yaw);
		entity.setYHeadRot(yaw);
		level.addFreshEntity(entity);
		return entity;
	}

	/** Removes the Man with the vanish sound and (optionally) a harmless lightning flash. */
	public static void vanish(ServerLevel level, Entity man, boolean withEffects) {
		if (withEffects) {
			level.playSound(null, man.blockPosition(), ManSounds.VANISH, SoundSource.HOSTILE, 1.0F, 1.0F);
			if (ManConfig.get().lightnings) {
				LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
				if (bolt != null) {
					bolt.setPos(man.getX(), man.getY(), man.getZ());
					bolt.setVisualOnly(true);
					level.addFreshEntity(bolt);
				}
			}
		}
		man.discard();
		for (ServerPlayer p : level.players()) {
			PlayerState st = STATES.get(p.getUUID());
			if (st != null) {
				st.ring = 0;
				st.cacheAge = 99;
			}
		}
	}

	private static StalkerManEntity nearest(List<StalkerManEntity> list, ServerPlayer player) {
		return list.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(player))).orElse(null);
	}

	private static int rollReset(ManConfig c) {
		double min = Math.min(c.minSpawnRate, c.maxSpawnRate);
		double max = Math.max(c.minSpawnRate, c.maxSpawnRate);
		return (int) Math.max(1, min + ThreadLocalRandom.current().nextDouble() * (max - min));
	}

	private static void spawnSound(ServerLevel level, ServerPlayer player) {
		int i = ThreadLocalRandom.current().nextInt(ManSounds.SPAWN.length);
		SoundEvent sound = ManSounds.SPAWN[i];
		float pitch = i < 3 ? 0.5F : 1.0F;
		level.playSound(null, player.blockPosition(), sound, SoundSource.HOSTILE, 3.0F, pitch);
	}

	private static void whisper(ServerLevel level, ServerPlayer player) {
		SoundEvent sound = ManSounds.WHISPER[ThreadLocalRandom.current().nextInt(ManSounds.WHISPER.length)];
		level.playSound(null, player.blockPosition(), sound, SoundSource.AMBIENT, 1.0F, 1.0F);
	}

	private ManDirector() {}
}

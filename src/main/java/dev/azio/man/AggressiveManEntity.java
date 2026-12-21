package dev.azio.man;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The chasing version of the Man: ignores line of sight, climbs, breaks weak blocks, and vanishes when the chase ends. */
public class AggressiveManEntity extends Monster {
	private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData.defineId(AggressiveManEntity.class, EntityDataSerializers.BOOLEAN);
	private int loopTimer;
	private int breakTimer;
	private int chaseTicks;
	private int idleTicks;
	private final int chaseLimit;

	public AggressiveManEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 0;
		this.setPersistenceRequired();
		ManConfig c = ManConfig.get();
		double min = Math.min(c.minChaseDuration, c.maxChaseDuration);
		double max = Math.max(c.minChaseDuration, c.maxChaseDuration);
		this.chaseLimit = (int) (min + ThreadLocalRandom.current().nextDouble() * (max - min));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_CLIMBING, false);
	}

	/** True while he is climbing a wall (the client shows the climb animation). */
	public boolean isClimbingAnimation() {
		return this.entityData.get(DATA_CLIMBING);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MOVEMENT_SPEED, 0.35)
				.add(Attributes.MAX_HEALTH, 300.0)
				.add(Attributes.ARMOR, 0.0)
				.add(Attributes.ATTACK_DAMAGE, 15.0)
				.add(Attributes.FOLLOW_RANGE, 200.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 200.0F));
	}

	@Override
	public boolean removeWhenFarAway(double distanceSqr) {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypes.FALL)) {
			return false;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean onClimbable() {
		return (ManConfig.get().climbing && this.getTarget() != null && this.horizontalCollision) || super.onClimbable();
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		ManConfig c = ManConfig.get();

		if (++this.loopTimer >= 105) {
			this.loopTimer = 0;
			serverLevel.playSound(null, this.blockPosition(), ManSounds.LOOP, SoundSource.HOSTILE, 1.0F, 1.0F);
		}

		if (this.isInWater()) {
			Vec3 v = this.getDeltaMovement();
			this.setDeltaMovement(v.x, Math.max(v.y, 0.0) + 0.03, v.z);
		}

		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			this.setAggressive(false);
			this.entityData.set(DATA_CLIMBING, false);
			if (++this.idleTicks > 100) {
				ManDirector.vanish(serverLevel, this, true);
			}
			return;
		}
		this.idleTicks = 0;
		this.setAggressive(true);
		this.entityData.set(DATA_CLIMBING, c.climbing && this.horizontalCollision && !this.onGround());

		// he never loses you: a small push straight toward the target on top of normal pathfinding
		Vec3 v = this.getDeltaMovement();
		this.setDeltaMovement(v.x + Math.signum(target.getX() - this.getX()) * 0.02, v.y,
				v.z + Math.signum(target.getZ() - this.getZ()) * 0.02);

		if (++this.chaseTicks >= this.chaseLimit) {
			ManDirector.vanish(serverLevel, this, true);
			return;
		}

		if (++this.breakTimer >= Math.max(1, (int) c.blockBreakTimer)) {
			this.breakTimer = 0;
			this.breakInFront(serverLevel, target, c);
		}
	}

	private void breakInFront(ServerLevel level, LivingEntity target, ManConfig c) {
		Vec3 dir = Vec3.directionFromRotation(0.0F, this.getYRot());
		int dx = (int) Math.round(dir.x);
		int dz = (int) Math.round(dir.z);
		if (dx == 0 && dz == 0) {
			return;
		}
		double limit = this.hasLineOfSight(target) ? c.blockHardness : c.blockHardnessSearch;
		for (int dy = 0; dy < 3; dy++) {
			this.tryBreak(level, this.blockPosition().offset(dx, dy, dz), limit, c);
		}
	}

	private void tryBreak(ServerLevel level, BlockPos pos, double limit, ManConfig c) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || !state.getFluidState().isEmpty()) {
			return;
		}
		float hardness = state.getDestroySpeed(level, pos);
		if (hardness < 0.0F) {
			return;
		}
		String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		boolean doorOrGlass = c.breakBlocks && (state.is(BlockTags.DOORS) || path.contains("glass"));
		boolean weak = limit >= 0.0 && hardness <= limit;
		if (doorOrGlass || weak) {
			level.destroyBlock(pos, false, this);
		}
	}
}

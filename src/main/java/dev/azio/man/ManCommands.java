package dev.azio.man;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * /man stalker  - spawn the standing Man ~40 blocks away (he then follows the normal stalking stages)
 * /man chase    - spawn a chasing Man that hunts you right now
 * /man clear    - remove every Man near you
 */
public final class ManCommands {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("man")
				.requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
				.then(Commands.literal("stalker").executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					ServerLevel level = (ServerLevel) player.level();
					boolean ok = ManDirector.spawnStalkerAround(level, player, 40, 45) != null;
					return report(ctx.getSource(), ok, "The Man is watching you...", "Could not find a spot to spawn him.");
				}))
				.then(Commands.literal("chase").executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					ServerLevel level = (ServerLevel) player.level();
					boolean ok = ManDirector.spawnChaserAround(level, player, 25) != null;
					return report(ctx.getSource(), ok, "Run.", "Could not find a spot to spawn him.");
				}))
				.then(Commands.literal("clear").executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					ServerLevel level = (ServerLevel) player.level();
					AABB box = AABB.ofSize(player.position(), 600, 600, 600);
					int n = 0;
					for (Entity e : level.getEntitiesOfClass(StalkerManEntity.class, box)) {
						e.discard();
						n++;
					}
					for (Entity e : level.getEntitiesOfClass(AggressiveManEntity.class, box)) {
						e.discard();
						n++;
					}
					final int removed = n;
					ctx.getSource().sendSuccess(() -> Component.literal("Removed " + removed + " Man entities."), true);
					return removed;
				})));
	}

	private static int report(CommandSourceStack source, boolean ok, String success, String failure) {
		if (ok) {
			source.sendSuccess(() -> Component.literal(success), true);
			return 1;
		}
		source.sendFailure(Component.literal(failure));
		return 0;
	}

	private ManCommands() {}
}

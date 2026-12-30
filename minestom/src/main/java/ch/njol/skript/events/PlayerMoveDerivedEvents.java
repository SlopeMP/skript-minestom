package ch.njol.skript.events;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.Event;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

/**
 * Listens to {@link PlayerMoveEvent} to fire derived upstream Skript events
 * ({@link PlayerStepEvent} and {@link PlayerJumpEvent}).
 */
public final class PlayerMoveDerivedEvents {

	private static final double JUMP_DY_THRESHOLD = 0.05;

	private PlayerMoveDerivedEvents() {}

	public static void listen(EventNode<Event> node) {
		node.addListener(PlayerMoveEvent.class, event -> {
			Player player = event.getPlayer();
			Instance instance = player.getInstance();
			if (instance == null) return;

			Pos oldPos = player.getPosition();
			Pos newPos = event.getNewPosition();

			// Detect jump: player was on ground, left ground, not flying, and moved upward.
			if (player.isOnGround() && !event.isOnGround() && !player.isFlying()
				&& newPos.y() > oldPos.y() + JUMP_DY_THRESHOLD) {
				Bukkit.getPluginManager().callEvent(new PlayerJumpEvent(event));
				if (event.isCancelled()) return;
				newPos = event.getNewPosition();
			}

			// Detect step onto a new block (at feet if non-air, else directly beneath feet when on ground).
			SteppedBlock next = resolveSteppedBlock(instance, newPos, event.isOnGround());
			if (next == null) return;
			SteppedBlock previous = resolveSteppedBlock(instance, oldPos, player.isOnGround());
			if (previous != null && previous.pos().equals(next.pos())) return;

			Bukkit.getPluginManager().callEvent(new PlayerStepEvent(event, next.block(), next.pos()));
		});
	}

	private static @Nullable SteppedBlock resolveSteppedBlock(Instance instance, Pos pos, boolean onGround) {
		if (!instance.isChunkLoaded(pos)) return null;
		int fx = (int) Math.floor(pos.x());
		int fy = (int) Math.floor(pos.y());
		int fz = (int) Math.floor(pos.z());
		BlockVec feetPos = new BlockVec(fx, fy, fz);
		Block feetBlock = instance.getBlock(feetPos);
		if (!feetBlock.air()) {
			return new SteppedBlock(feetPos, feetBlock);
		}
		if (!onGround) return null;
		int by = (int) Math.floor(pos.y() - 0.01);
		if (by == fy) by = fy - 1;
		BlockVec belowPos = new BlockVec(fx, by, fz);
		Block belowBlock = instance.getBlock(belowPos);
		if (belowBlock.air()) return null;
		return new SteppedBlock(belowPos, belowBlock);
	}

	private record SteppedBlock(BlockVec pos, Block block) {}

}

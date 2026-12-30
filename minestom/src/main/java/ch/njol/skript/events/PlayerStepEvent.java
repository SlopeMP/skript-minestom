package ch.njol.skript.events;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

/**
 * Synthetic event fired when a player steps onto a new block (derived from {@link PlayerMoveEvent}).
 * Cancelling this event cancels the underlying {@link PlayerMoveEvent}.
 */
public class PlayerStepEvent extends Event implements Cancellable {

	private static final HandlerList HANDLERS = new HandlerList();

	static {
		EventValues.registerEventValue(EventValue.simple(PlayerStepEvent.class, Player.class, PlayerStepEvent::getPlayer));
		EventValues.registerEventValue(EventValue.simple(PlayerStepEvent.class, Instance.class, from -> from.getPlayer().getInstance()));
		EventValues.registerEventValue(EventValue.simple(PlayerStepEvent.class, Block.class, PlayerStepEvent::getBlock));
		EventValues.registerEventValue(EventValue.simple(PlayerStepEvent.class, BlockVec.class, PlayerStepEvent::getBlockPosition));
		EventValues.registerEventValue(EventValue.builder(PlayerStepEvent.class, Pos.class)
			.getter(from -> from.moveEvent.getPlayer().getPosition())
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerStepEvent.class, Pos.class)
			.getter(from -> from.moveEvent.getNewPosition())
			.time(EventValue.Time.FUTURE)
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.moveEvent.setNewPosition(value))
			.build());
	}

	private final PlayerMoveEvent moveEvent;
	private final Block block;
	private final BlockVec blockPosition;

	public PlayerStepEvent(PlayerMoveEvent moveEvent, Block block, BlockVec blockPosition) {
		this.moveEvent = moveEvent;
		this.block = block;
		this.blockPosition = blockPosition;
	}

	public PlayerMoveEvent getMoveEvent() {
		return moveEvent;
	}

	public Player getPlayer() {
		return moveEvent.getPlayer();
	}

	public Block getBlock() {
		return block;
	}

	public BlockVec getBlockPosition() {
		return blockPosition;
	}

	@Override
	public boolean isCancelled() {
		return moveEvent.isCancelled();
	}

	@Override
	public void setCancelled(boolean cancel) {
		moveEvent.setCancelled(cancel);
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}

}

package ch.njol.skript.events;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.instance.Instance;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

/**
 * Synthetic event fired when a player jumps off the ground (derived from {@link PlayerMoveEvent}).
 * Cancelling this event cancels the underlying {@link PlayerMoveEvent}.
 */
public class PlayerJumpEvent extends Event implements Cancellable {

	private static final HandlerList HANDLERS = new HandlerList();

	static {
		EventValues.registerEventValue(EventValue.simple(PlayerJumpEvent.class, Player.class, PlayerJumpEvent::getPlayer));
		EventValues.registerEventValue(EventValue.simple(PlayerJumpEvent.class, Instance.class, from -> from.getPlayer().getInstance()));
		EventValues.registerEventValue(EventValue.builder(PlayerJumpEvent.class, Pos.class)
			.getter(from -> from.moveEvent.getPlayer().getPosition())
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerJumpEvent.class, Pos.class)
			.getter(from -> from.moveEvent.getNewPosition())
			.time(EventValue.Time.FUTURE)
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.moveEvent.setNewPosition(value))
			.build());
	}

	private final PlayerMoveEvent moveEvent;

	public PlayerJumpEvent(PlayerMoveEvent moveEvent) {
		this.moveEvent = moveEvent;
	}

	public PlayerMoveEvent getMoveEvent() {
		return moveEvent;
	}

	public Player getPlayer() {
		return moveEvent.getPlayer();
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

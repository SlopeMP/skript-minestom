package ch.njol.skript.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired when the server is shutting down, before Skript disables scripts.
 */
public class ServerStopEvent extends Event {

	private static final HandlerList HANDLERS = new HandlerList();

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}

}
